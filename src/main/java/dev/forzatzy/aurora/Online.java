package dev.forzatzy.aurora;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpClient.Version;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

final class Online {
   static final URI ENDPOINT = URI.create("https://jjth-looks.heab-seangho-0853.chatgpt.site/v2/sync");
   static final HexFormat hex = HexFormat.of();
   static final SecureRandom rng = new SecureRandom();
   final String group;
   final String me;
   final String nonce = hex.formatHex(random(16));
   final UUID player;
   final Online.Transport transport;
   private final Map<UUID, Online.Art> art = new HashMap<>();
   private byte[] lastPixels;
   private String sealed = "";

   static String post(String var0) throws Exception {
      HttpRequest var1 = HttpRequest.newBuilder(ENDPOINT)
         .timeout(Duration.ofSeconds(6L))
         .header("Content-Type", "application/octet-stream")
         .header("User-Agent", "JJTH-Client/1.0.0")
         .POST(BodyPublishers.ofString(var0, StandardCharsets.US_ASCII))
         .build();
      HttpResponse var2 = Online.Client.HTTP.send(var1, BodyHandlers.ofString(StandardCharsets.US_ASCII));
      if (var2.statusCode() != 200) {
         throw new Online.Failure(var2.statusCode());
      } else if (((String)var2.body()).length() > 42000) {
         throw new IOException("Invalid length");
      } else {
         return (String)var2.body();
      }
   }

   static byte[] digest(String var0) {
      try {
         return MessageDigest.getInstance("SHA-256").digest(var0.getBytes(StandardCharsets.UTF_8));
      } catch (NoSuchAlgorithmException var2) {
         throw new IllegalStateException(var2);
      }
   }

   static String tag(String var0) {
      return hex.formatHex(digest(var0), 0, 16);
   }

   static String group(String var0, LocalDate var1) {
      var0 = LookNet.host(var0);
      String var2 = var0.trim().toLowerCase(Locale.ROOT).replaceFirst(":25565$", "").replaceFirst("[.]$", "");
      return tag("jjth/1/" + var1 + "/" + var2);
   }

   static String actor(String var0, UUID var1) {
      return tag(var0 + "/" + var1);
   }

   static byte[] random(int var0) {
      byte[] var1 = new byte[var0];
      rng.nextBytes(var1);
      return var1;
   }

   static Cipher cipher(String var0, UUID var1, byte[] var2, int var3) throws Exception {
      Cipher var4 = Cipher.getInstance("AES/GCM/NoPadding");
      var4.init(var3, new SecretKeySpec(digest("jjth/1/art/" + var0 + "/" + var1), "AES"), new GCMParameterSpec(128, var2));
      return var4;
   }

   static String seal(String var0, UUID var1, byte[] var2) throws Exception {
      byte[] var3 = random(12);
      byte[] var4 = new byte[12 + var2.length + 16];
      System.arraycopy(var3, 0, var4, 0, 12);
      cipher(var0, var1, var3, 1).doFinal(var2, 0, var2.length, var4, 12);
      return Base64.getEncoder().encodeToString(var4);
   }

   static byte[] open(String var0, UUID var1, String var2) throws Exception {
      if (var2.length() != 41000) {
         throw new IOException();
      } else {
         byte[] var3 = Base64.getDecoder().decode(var2);
         if (var3.length != 30748) {
            throw new IOException();
         } else {
            return cipher(var0, var1, Arrays.copyOf(var3, 12), 2).doFinal(var3, 12, var3.length - 12);
         }
      }
   }

   Online(String var1, UUID var2, Online.Transport var3) {
      this.group = var1;
      this.player = var2;
      this.me = actor(var1, var2);
      this.transport = var3;
   }

   String command(String var1) {
      return var1 + "\n" + this.group + "\n" + this.me + "\n" + this.nonce;
   }

   void leave() {
      try {
         this.transport.send(this.command("leave"));
      } catch (Exception var2) {
      }
   }

   Online.Result sync(String var1, byte[] var2, Set<UUID> var3) throws Exception {
      return LookNet.sync(this, var1, var2, var3);
   }

   record Art(String tag, byte[] pixels) {
   }

   private static class Client {
      static final HttpClient HTTP = HttpClient.newBuilder()
         .followRedirects(Redirect.NEVER)
         .connectTimeout(Duration.ofSeconds(4L))
         .version(Version.HTTP_1_1)
         .build();
   }

   static final class Failure extends IOException {
      final int status;

      Failure(int var1) {
         this.status = var1;
      }
   }

   record Result(Map<UUID, Online.Update> peers, int total) {
   }

   interface Transport {
      String send(String var1) throws Exception;
   }

   record Update(byte[] data, int age) {
   }
}
