package dev.forzatzy.aurora;

import java.io.BufferedReader;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

final class Bank {
   static final Set<String> valid = load();
   static final int OWNER_CREDIT = 100000000;
   static final String special = ownerHash();

   private static String ownerHash() {
      try (InputStream var0 = Bank.class.getResourceAsStream("/jjth/owner.sha256")) {
         String var1 = new String(var0.readAllBytes(), StandardCharsets.US_ASCII).strip();
         return var1.matches("[0-9a-f]{64}") ? var1 : "";
      } catch (Exception var5) {
         return "";
      }
   }

   static Set<String> load() {
      try {
         Set var2;
         try (BufferedReader var0 = new BufferedReader(new InputStreamReader(Bank.class.getResourceAsStream("/jjth/batch.sha256"), StandardCharsets.US_ASCII))) {
            Set var1 = var0.lines().map(String::strip).collect(Collectors.toUnmodifiableSet());
            if (var1.size() != 100) {
               return Set.of();
            }

            var2 = var1;
         }

         return var2;
      } catch (Exception var5) {
         return Set.of();
      }
   }

   static String hash(String var0) throws GeneralSecurityException {
      return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(var0.getBytes(StandardCharsets.US_ASCII)));
   }

   static String normalize(String var0) {
      return var0.strip().toUpperCase(Locale.ROOT).replaceAll("[\\s-]", "");
   }

   static int reward(String var0, String var1) {
      if (var0.matches("JJTH[A-HJ-NP-Z2-9]{15}DAXIA") && var1.equals(special)) {
         return 100000000;
      } else {
         return var0.matches("JJTH[A-HJ-NP-Z2-9]{20}") && valid.contains(var1) ? 100 : 0;
      }
   }

   static boolean accepts(String var0) {
      String var1 = normalize(var0);

      try {
         return reward(var1, hash(var1)) > 0;
      } catch (GeneralSecurityException var3) {
         return false;
      }
   }

   static void save(Path var0, Properties var1) throws IOException {
      Path var2 = Files.createTempFile(var0.getParent(), "jjth", ".tmp");

      try {
         try (FileOutputStream var3 = new FileOutputStream(var2.toFile())) {
            var1.store(var3, "JJTH coins");
            var3.getFD().sync();
         }

         Files.move(var2, var0, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
      } finally {
         Files.deleteIfExists(var2);
      }
   }

   static synchronized String transact(Path var0, UUID var1, String var2, boolean var3) {
      try {
         Files.createDirectories(var0);
         Path var4 = var0.resolve("coins.properties");

         String var31;
         try (
            FileChannel var5 = FileChannel.open(var0.resolve("coins.lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
            FileLock var6 = var5.lock();
         ) {
            Properties var7 = new Properties();
            if (Files.exists(var4)) {
               try (InputStream var8 = Files.newInputStream(var4)) {
                  var7.load(var8);
               }
            }

            boolean var29 = false;
            String var9 = "account." + var1;
            String[] var10 = var7.getProperty(var9, "0,0,-1").split(",");
            int var11 = Integer.parseInt(var10[0]);
            long var18 = Long.parseLong(var10[1]);
            int var13 = Integer.parseInt(var10[2]);
            if (var11 < 0 || var11 > 999999999 || var18 < 0L || var18 > 549755813887L || var13 < -1 || var13 > 38 || var13 >= 0 && (var18 & 1L << var13) == 0L) {
               throw new IOException();
            }

            String var14 = "invalid";
            if (var2.equals("sync")) {
               var14 = "ok";
            } else if (var2.startsWith("redeem ")) {
               var31 = normalize(var2.substring(7));
               String var16 = hash(var31);
               int var17 = reward(var31, var16);
               if (var17 == 0) {
                  var14 = "invalid";
               } else if (var7.containsKey("used." + var16)) {
                  var14 = "used";
               } else if (var11 > 999999999 - var17) {
                  var14 = "full";
               } else {
                  var7.setProperty("used." + var16, var1.toString());
                  var11 += var17;
                  var29 = true;
                  var14 = var17 == 100000000 ? "bonus" : "credited";
               }
            } else if (var2.matches("(buy|wear) ([0-9]|[12][0-9]|3[0-8])")) {
               int var30 = Sets.parse(var2, var2.length() - 1);
               long var20 = 1L << var30;
               if ((var18 & var20) != 0L) {
                  var13 = var30;
                  var29 = true;
                  var14 = "equipped";
               } else if (var2.startsWith("wear")) {
                  var14 = "locked";
               } else if (var11 < 100) {
                  var14 = "poor";
               } else {
                  var11 -= 100;
                  var18 |= var20;
                  var13 = var30;
                  var29 = true;
                  var14 = "bought";
               }
            } else if (var2.equals("off")) {
               var13 = -1;
               var29 = true;
               var14 = "off";
            }

            if (var29) {
               var7.setProperty(var9, var11 + "," + var18 + "," + var13);
               save(var4, var7);
            }

            var31 = var14 + " " + var11 + " " + var18 + " " + var13;
         }

         return var31;
      } catch (Exception var28) {
         return "error";
      }
   }
}
