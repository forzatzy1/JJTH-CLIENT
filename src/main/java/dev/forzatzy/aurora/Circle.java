package dev.forzatzy.aurora;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.atomic.AtomicReferenceArray;
import javax.imageio.ImageIO;

final class Circle {
   static final int COUNT = 150;
   static final AtomicReferenceArray<BufferedImage> frames = new AtomicReferenceArray<>(150);
   static final Thread loader = Thread.ofPlatform().name("JJTH preview").daemon().start(Circle::decode);

   static void decode() {
      try (
         InputStream var0 = Circle.class.getResourceAsStream("/assets/jjth/gear/circle.frames");
         DataInputStream var1 = new DataInputStream(new BufferedInputStream(var0));
      ) {
         for (int var2 = 0; var2 < 150; var2++) {
            int var3 = var1.readInt();
            if (var3 < 1 || var3 > 150000) {
               break;
            }

            BufferedImage var4 = ImageIO.read(new ByteArrayInputStream(var1.readNBytes(var3)));
            BufferedImage var5 = new BufferedImage(296, 112, 3);
            int[] var6 = Dragon.data(var5);
            var4.getRGB(0, 0, 296, 112, var6, 0, 296);

            for (int var7 = 0; var7 < var6.length; var7++) {
               int var8 = var6[var7];
               int var9 = Math.max(0, (var8 >> 16 & 0xFF) - 3);
               int var10 = Math.max(0, (var8 >> 8 & 0xFF) - 7);
               int var11 = Math.max(0, (var8 & 0xFF) - 24);
               int var12 = Math.max(var9, Math.max(var10, var11));
               var6[var7] = var12 < 8 ? 0 : Math.min(255, var12 + var12 / 8) << 24 | var9 << 16 | var10 << 8 | Math.min(255, var11 + var11 / 8);
            }

            BufferedImage var18 = new BufferedImage(296, 106, 3);
            Graphics2D var19 = var18.createGraphics();
            var19.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            var19.drawImage(var5, 0, 0, 296, 106, null);
            var19.dispose();
            frames.set(var2, var18);
         }
      } catch (RuntimeException | IOException var17) {
      }
   }

   static void paint(Graphics2D var0, double var1, int var3) {
      int var4 = (int)Math.floor(var1 * 25.0 + 1.0E-5) % 150;
      BufferedImage var5 = frames.get(var4);
      if (var5 == null) {
         var5 = frames.get(0);
      }

      if (var5 == null) {
         var5 = Azure.image;
      }

      int var6 = Math.clamp((long)Math.round((386 - var3) / 0.41F), 74, 106);
      var0.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
      var0.drawImage(var5, 27, var3 - Math.round(var6 * 0.586F), 296, var6, null);
   }
}
