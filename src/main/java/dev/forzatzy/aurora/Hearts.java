package dev.forzatzy.aurora;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import javax.imageio.ImageIO;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.class_2960;
import net.minecraft.class_4587;

final class Hearts {
   static final BufferedImage art;
   static final BufferedImage icon = Sprites.tile(256);
   static final Dragon.Skin skin = new Dragon.Skin("floating_hearts");
   static final int[] source;

   static int fill(double var0) {
      return Math.clamp((long)((int)Math.round((Math.abs(var0 % 6.0 - 3.0) - 0.6) * 5.5)), 0, 10);
   }

   static void draw(class_4587 var0, class_11659 var1, double var2, float var4) {
      class_2960 var5 = skin.push(0, art);
      int var6 = Aurora.locker.reduce ? 5 : fill(var2);
      var1.method_73483(
         var0,
         class_12249.method_76002(var5),
         (var4x, var5x) -> {
            Effects.Sprites var6x = new Effects.Sprites(var4x, var5x);

            for (int var7 = 0; var7 < 5; var7++) {
               int var8 = Math.min(2, Math.max(0, var6 - 2 * var7));
               float var9 = 0.009F * (float)Math.sin(var2 * 3.14159265 - var7 * 0.56);

               for (int var10 = 0; var10 < 4; var10++) {
                  int var11 = var10 != 1 && var10 != 2 ? 0 : 1;
                  int var12 = var10 >= 2 ? 1 : 0;
                  float var13 = (var7 - 2) * 0.154F + (var11 - 0.5F) * 0.145F;
                  float var14 = var9 + (var12 - 0.5F) * 0.145F;
                  Effects.vertex(
                     var5x,
                     var4x,
                     var13 * var6x.rx + var14 * var6x.dx,
                     var4 + var13 * var6x.ry + var14 * var6x.dy,
                     var13 * var6x.rz + var14 * var6x.dz,
                     (source[var8] + 256 * var11) / 1400.0F,
                     (35 + 256 * var12) / 320.0F,
                     255
                  );
               }
            }
         }
      );
   }

   static {
      try (InputStream var0 = Hearts.class.getResourceAsStream("/assets/jjth/gear/hearts.png")) {
         BufferedImage var1 = ImageIO.read(var0);
         art = new BufferedImage(1400, 320, 2);
         Graphics2D var2 = art.createGraphics();
         var2.drawImage(var1, 0, 0, null);
         var2.dispose();
         var2 = icon.createGraphics();
         var2.drawImage(var1, 0, 0, 256, 256, 307, 35, 563, 291, null);
         var2.dispose();
      } catch (IOException var5) {
         throw new UncheckedIOException(var5);
      }

      source = new int[]{844, 580, 307};
   }
}
