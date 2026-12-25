package dev.forzatzy.aurora;

import java.io.Closeable;
import java.io.DataInput;
import java.io.DataInputStream;
import java.io.DataOutput;
import java.io.DataOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.net.UnixDomainSocketAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.Channels;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

final class DiscordIPC implements Closeable {
   private final Closeable endpoint;
   final DataInput in;
   final DataOutput out;
   private static final Pattern READY = event("READY");
   private static final Pattern ERROR = event("ERROR");
   private static final Pattern ACK = field("cmd", "SET_ACTIVITY");

   private static Pattern event(String var0) {
      return field("evt", var0);
   }

   private static Pattern field(String var0, String var1) {
      return Pattern.compile("\"" + var0 + "\"\\s*:\\s*\"" + var1 + "\"");
   }

   DiscordIPC(RandomAccessFile var1) {
      this.endpoint = var1;
      this.in = var1;
      this.out = var1;
   }

   DiscordIPC(SocketChannel var1) {
      this(var1, Channels.newInputStream(var1), Channels.newOutputStream(var1));
   }

   DiscordIPC(Closeable var1, InputStream var2, OutputStream var3) {
      this.endpoint = var1;
      this.in = new DataInputStream(var2);
      this.out = new DataOutputStream(var3);
   }

   @Override
   public void close() throws IOException {
      this.endpoint.close();
   }

   static DiscordIPC connect() throws IOException {
      if (System.getProperty("os.name", "").startsWith("Windows")) {
         for (int var10 = 0; var10 < 10; var10++) {
            try {
               return new DiscordIPC(new RandomAccessFile("\\\\.\\pipe\\discord-ipc-" + var10, "rw"));
            } catch (IOException var8) {
            }
         }
      } else {
         LinkedHashSet<Path> var0 = new LinkedHashSet();

         for (String var4 : new String[]{"XDG_RUNTIME_DIR", "TMPDIR", "TMP", "TEMP"}) {
            String var5 = System.getenv(var4);
            if (var5 != null && !var5.isBlank() && Path.of(var5).isAbsolute()) {
               var0.add(Path.of(var5));
            }
         }

         var0.add(Path.of("/tmp"));

         for (Path var12 : var0) {
            for (Path var14 : List.of(var12, var12.resolve("app/com.discordapp.Discord"), var12.resolve("snap.discord"))) {
               for (int var15 = 0; var15 < 10; var15++) {
                  Path var6 = var14.resolve("discord-ipc-" + var15);
                  if (Files.exists(var6)) {
                     try {
                        return new DiscordIPC(SocketChannel.open(UnixDomainSocketAddress.of(var6)));
                     } catch (IOException var9) {
                     }
                  }
               }
            }
         }
      }

      throw new FileNotFoundException("Discord desktop is not running.");
   }

   DiscordIPC.Packet read() throws IOException {
      int var1 = Integer.reverseBytes(this.in.readInt());
      int var2 = Integer.reverseBytes(this.in.readInt());
      if (var2 >= 0 && var2 <= 1048576) {
         byte[] var3 = new byte[var2];
         this.in.readFully(var3);
         return new DiscordIPC.Packet(var1, var3);
      } else {
         throw new IOException("Unexpected Discord message length");
      }
   }

   void send(int var1, byte[] var2) throws IOException {
      ByteBuffer var3 = ByteBuffer.allocate(8 + var2.length).order(ByteOrder.LITTLE_ENDIAN);
      var3.putInt(var1).putInt(var2.length).put(var2);
      this.out.write(var3.array());
   }

   void send(int var1, String var2) throws IOException {
      this.send(var1, var2.getBytes(StandardCharsets.UTF_8));
   }

   static String activity(String var0, long var1, int var3) {
      if (!DiscordSetup.asset(var0)) {
         throw new IllegalArgumentException();
      } else {
         String var4 = var3 == 0 ? "\"name\":\"JJTH Client\"," : "";
         String var5 = var3 < 2 ? ",\"assets\":{\"large_image\":\"" + var0 + "\",\"large_text\":\"JJTH Client\"}" : "";
         return "{\"cmd\":\"SET_ACTIVITY\",\"args\":{\"pid\":%d,\"activity\":{%s\"type\":0,\"details\":\"JJTH Client V1.0.0\",\"state\":\"Minecraft 1.21.11\",\n\"timestamps\":{\"start\":%d}%s}},\"nonce\":\"%s\"}\n"
            .strip()
            .formatted(ProcessHandle.current().pid(), var4, var1, var5, UUID.randomUUID());
      }
   }

   void play(String var1, String var2, long var3, Runnable var5) throws IOException {
      if (DiscordSetup.valid(var1) && DiscordSetup.asset(var2)) {
         this.send(0, "{\"v\":1,\"client_id\":\"" + var1 + "\"}");
         boolean var6 = false;
         int var7 = 0;

         while (!Thread.currentThread().isInterrupted()) {
            DiscordIPC.Packet var8 = this.read();
            if (var8.op == 2) {
               throw new DiscordIPC.Rejected();
            }

            if (var8.op == 3) {
               this.send(4, var8.bytes);
            } else if (var8.op == 1) {
               String var9 = new String(var8.bytes, StandardCharsets.UTF_8);
               if (ERROR.matcher(var9).find()) {
                  if (!var6 || var7 >= 2) {
                     throw new DiscordIPC.Rejected();
                  }

                  this.send(1, activity(var2, var3, ++var7));
               } else if (!var6 && READY.matcher(var9).find()) {
                  this.send(1, activity(var2, var3, var7));
                  var6 = true;
               } else if (var6 && ACK.matcher(var9).find()) {
                  var5.run();
               }
            }
         }
      } else {
         throw new IllegalArgumentException();
      }
   }

   record Packet(int op, byte[] bytes) {
   }

   static final class Rejected extends IOException {
   }
}
