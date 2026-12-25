package dev.forzatzy.aurora;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;

final class Azure {
   static final BufferedImage image = read();

   static BufferedImage read() {
      try {
         BufferedImage var1;
         try (InputStream var0 = Azure.class.getResourceAsStream("/assets/jjth/gear/azure.png")) {
            var1 = var0 == null ? null : ImageIO.read(var0);
         }

         return var1;
      } catch (IOException var5) {
         return null;
      }
   }

   static int feet() {
      return 394 + Math.round(Layers.fit(155.14018F));
   }

   static void base(Panel var0, int var1, int var2, int var3, int var4, int var5, float var6) {
      if (image == null) {
         var0.ring(var1, var2, var3, var4, var5, var6);
      } else if (var3 == 103 && Aurora.locker.reduce) {
         Graphics2D var7 = (Graphics2D)var0.g.create();

         try {
            var7.clipRect(826, 190, 347, 407);
            var7.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            int var8 = feet();
            int var9 = Math.clamp((long)Math.round((576 - var8) / 0.41F), 74, 106);
            int var10 = var8 - Math.round(var9 * 0.586F);
            var7.drawImage(image, var1 - 139, var10, 278, var9, null);
         } finally {
            var7.dispose();
         }
      }
   }
}
