package dev.forzatzy.aurora;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

public final class DiscordSetup {
   static final String RESOURCE = "jjth/discord.properties";
   static final String DEFAULT_ASSET = "jjth_logo";

   static boolean valid(String var0) {
      return var0 != null && var0.matches("[1-9][0-9]{16,19}") && validNumber(var0);
   }

   static boolean validNumber(String var0) {
      try {
         Long.parseUnsignedLong(var0);
         return true;
      } catch (NumberFormatException var2) {
         return false;
      }
   }

   static boolean asset(String var0) {
      return var0 != null && var0.matches("[a-z0-9_-]{1,128}");
   }

   static Path export(Path var0, Path var1, String var2, String var3) throws IOException {
      if (valid(var2) && asset(var3)) {
         Files.createDirectories(var1);
         Path var4 = Files.createTempFile(var1, "jjth-", ".tmp");

         try {
            try (
               ZipFile var5 = new ZipFile(var0.toFile());
               ZipOutputStream var6 = new ZipOutputStream(new BufferedOutputStream(Files.newOutputStream(var4)));
            ) {
               if (var5.getEntry("dev/forzatzy/aurora/DiscordSetup.class") == null || var5.getEntry("fabric.mod.json") == null) {
                  throw new IOException("JJTH Client JAR not found.");
               }

               var6.setLevel(1);

               for (ZipEntry var8 : Collections.list(var5.entries())) {
                  if (!var8.getName().equals("jjth/discord.properties")) {
                     var6.putNextEntry(new ZipEntry(var8.getName()));

                     try (InputStream var9 = var5.getInputStream(var8)) {
                        var9.transferTo(var6);
                     }

                     var6.closeEntry();
                  }
               }

               var6.putNextEntry(new ZipEntry("jjth/discord.properties"));
               var6.write(("applicationId=" + var2 + "\nasset=" + var3 + "\n").getBytes(StandardCharsets.US_ASCII));
               var6.closeEntry();
            }

            String var29 = "JJTH-Client-V1.0.0-Winter-Emotes-Discord-Fabric-1.21.11";

            for (int var30 = 0; var30 < 999; var30++) {
               try {
                  return Files.move(var4, var1.resolve(var29 + (var30 == 0 ? "" : "-" + var30) + ".jar"));
               } catch (FileAlreadyExistsException var25) {
               }
            }

            throw new IOException("Export directory full.");
         } finally {
            Files.deleteIfExists(var4);
         }
      } else {
         throw new IllegalArgumentException("Enter a public numeric application ID and a valid asset key.");
      }
   }

   public static void main(String[] var0) throws Exception {
      if (var0.length >= 1 && var0.length <= 2 && valid(var0[0])) {
         Path var1 = Path.of(DiscordSetup.class.getProtectionDomain().getCodeSource().getLocation().toURI());
         System.out.println(export(var1, Path.of("JJTH-Export"), var0[0], var0.length == 2 ? var0[1] : "jjth_logo").toAbsolutePath());
      } else {
         System.out.println("JJTH Client is configured for Discord. Install the JAR in the Fabric mods folder.");
         System.out.println("Optional command line: java -jar <mod.jar> <public-application-id> [logo_asset_key]");
      }
   }
}
