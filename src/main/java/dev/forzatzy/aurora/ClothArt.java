package dev.forzatzy.aurora;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.FileImageInputStream;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.class_10055;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_2960;
import net.minecraft.class_310;

final class ClothArt {
   static final Path location = FabricLoader.getInstance().getConfigDir().resolve("forzatzy-aurora/cape.png");
   static final UUID LOCAL = new UUID(0L, 0L);
   private static final Map<UUID, class_2960> dynamic = new HashMap<>();
   private static final class_2960[] panel = new class_2960[63];
   private static byte[] mine;
   private static boolean checked;

   static InputStream asset(String var0) throws IOException {
      return Files.newInputStream(
         (Path)((ModContainer)FabricLoader.getInstance().getModContainer("jjth_client").orElseThrow()).findPath("assets/forzatzy_aurora/" + var0).orElseThrow()
      );
   }

   static BufferedImage thumbnail(int var0) {
      if (var0 != 63) {
         try {
            BufferedImage var10;
            try (InputStream var9 = asset("textures/cape" + var0 + ".png")) {
               var10 = ImageIO.read(var9);
            }

            return var10;
         } catch (IOException var8) {
            return null;
         }
      } else {
         byte[] var1 = own();
         if (var1 == null) {
            return null;
         } else {
            BufferedImage var2 = new BufferedImage(80, 128, 1);
            int var3 = 0;

            for (int var4 = 0; var3 < 128; var3++) {
               for (int var5 = 0; var5 < 80; var5++) {
                  var2.setRGB(var5, var3, (var1[var4++] & 255) << 16 | (var1[var4++] & 255) << 8 | var1[var4++] & 255);
               }
            }

            return var2;
         }
      }
   }

   static class_2960 builtin(int var0) {
      if (panel[var0] != null) {
         return panel[var0];
      } else {
         try {
            class_2960 var4;
            try (InputStream var1 = asset("textures/cape" + var0 + ".png")) {
               class_1043 var2 = new class_1043(() -> "Aurora cape " + var0, class_1011.method_4309(var1));
               class_2960 var3 = class_2960.method_60655("forzatzy_aurora", "fabric/" + var0);
               class_310.method_1551().method_1531().method_4616(var3, var2);
               var4 = panel[var0] = var3;
            }

            return var4;
         } catch (IOException var7) {
            return null;
         }
      }
   }

   static byte[] own() {
      if (!checked) {
         checked = true;
         if (Files.isRegularFile(location)) {
            load(location, false);
         }
      }

      return mine;
   }

   static BufferedImage fit(Path var0) throws IOException {
      if (Files.isRegularFile(var0) && Files.size(var0) <= 8388608L) {
         BufferedImage var15;
         try (FileImageInputStream var1 = new FileImageInputStream(var0.toFile())) {
            Iterator var2 = ImageIO.getImageReaders(var1);
            if (!var2.hasNext()) {
               throw new IOException();
            }

            ImageReader var3 = (ImageReader)var2.next();

            try {
               String var4 = var3.getFormatName();
               if (!var4.equalsIgnoreCase("png") && !var4.equalsIgnoreCase("jpeg")) {
                  throw new IOException();
               }

               var3.setInput(var1, true, true);
               int var5 = var3.getWidth(0);
               int var6 = var3.getHeight(0);
               if (var5 < 1 || var6 < 1 || var5 > 4096 || var6 > 4096) {
                  throw new IOException();
               }

               BufferedImage var7 = var3.read(0);
               BufferedImage var8 = new BufferedImage(80, 128, 1);
               Graphics2D var9 = var8.createGraphics();
               var9.setPaint(new GradientPaint(0.0F, 0.0F, new Color(1582418), 80.0F, 128.0F, new Color(463396)));
               var9.fillRect(0, 0, 80, 128);
               double var10 = Math.min(80.0 / var5, 128.0 / var6);
               int var12 = Math.max(1, (int)Math.round(var5 * var10));
               int var13 = Math.max(1, (int)Math.round(var6 * var10));
               var9.setRenderingHint(
                  RenderingHints.KEY_INTERPOLATION,
                  var10 >= 1.0 ? RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR : RenderingHints.VALUE_INTERPOLATION_BICUBIC
               );
               var9.drawImage(var7, (80 - var12) / 2, (128 - var13) / 2, var12, var13, null);
               var9.dispose();
               var3.dispose();
               var15 = var8;
            } catch (Throwable var17) {
               var3.dispose();
               throw var17;
            }
         }

         return var15;
      } else {
         throw new IOException();
      }
   }

   static boolean load(Path var0, boolean var1) {
      try {
         BufferedImage var3 = fit(var0);
         if (var1) {
            Files.createDirectories(location.getParent());
            Path var2 = Files.createTempFile(location.getParent(), "import-", ".png");

            try {
               if (!ImageIO.write(var3, "png", var2.toFile())) {
                  throw new IOException();
               }

               Files.move(var2, location, StandardCopyOption.REPLACE_EXISTING);
            } finally {
               Files.deleteIfExists(var2);
            }
         }

         byte[] var4 = new byte[30720];
         int var5 = 0;

         for (int var6 = 0; var6 < 128; var6++) {
            for (int var7 = 0; var7 < 80; var7++) {
               int var8 = var3.getRGB(var7, var6);
               var4[var5++] = (byte)(var8 >> 16);
               var4[var5++] = (byte)(var8 >> 8);
               var4[var5++] = (byte)var8;
            }
         }

         release(LOCAL);
         mine = var4;
         checked = true;
         Link.updated();
         return true;
      } catch (RuntimeException | IOException var12) {
         return false;
      }
   }

   static void release(UUID var0) {
      Wings.release(var0);
      class_2960 var1 = dynamic.remove(var0);
      if (var1 != null) {
         class_310.method_1551().method_1531().method_4615(var1);
      }
   }

   static class_2960 get(class_10055 var0, int var1) {
      if (var1 != 63) {
         return builtin(var1);
      } else {
         Link.Peer var4 = Gallery.preview(var0) ? null : Link.peer(var0);
         UUID var3 = var4 == null ? LOCAL : Link.who(var0);
         if (dynamic.containsKey(var3)) {
            return dynamic.get(var3);
         } else {
            byte[] var2 = var4 == null ? own() : var4.outfit().rgb();
            if (var2 == null) {
               return null;
            } else {
               class_1011 var7 = new class_1011(80, 128, false);
               int var8 = 0;

               for (int var9 = 0; var9 < 128; var9++) {
                  for (int var10 = 0; var10 < 80; var10++) {
                     var7.method_61941(var10, var9, 0xFF000000 | (var2[var8++] & 255) << 16 | (var2[var8++] & 255) << 8 | var2[var8++] & 255);
                  }
               }

               class_2960 var13 = class_2960.method_60655("forzatzy_aurora", "custom/" + var3);
               class_310.method_1551().method_1531().method_4616(var13, new class_1043(() -> "JJTH Client fabric", var7));
               dynamic.put(var3, var13);
               return var13;
            }
         }
      }
   }
}
