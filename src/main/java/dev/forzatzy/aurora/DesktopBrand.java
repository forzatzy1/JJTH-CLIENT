package dev.forzatzy.aurora;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.lang.ref.Reference;
import java.nio.ByteBuffer;
import javax.imageio.ImageIO;
import net.minecraft.class_310;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWImage;
import org.lwjgl.glfw.GLFWImage.Buffer;

final class DesktopBrand {
   private static boolean ready;

   static void tick() {
      EmoteCamera.tick();
      if (ready) {
         Presence.refresh();
      } else {
         ready = true;

         try {
            Presence.start();
         } catch (LinkageError | Exception var3) {
            System.err.println("[JJTH] Discord support is unavailable.");
         }

         try {
            long var0 = class_310.method_1551().method_22683().method_4490();
            if (var0 != 0L) {
               GLFW.glfwSetWindowTitle(var0, "JJTH Client");
               icon(var0);
            }
         } catch (LinkageError | Exception var2) {
            System.err.println("[JJTH] The desktop could not set a custom window icon.");
         }
      }
   }

   static ByteBuffer pixels(int var0) throws Exception {
      ByteBuffer var9;
      try (InputStream var1 = DesktopBrand.class.getResourceAsStream("/assets/jjth/textures/icon" + var0 + ".png")) {
         BufferedImage var2 = ImageIO.read(var1);
         ByteBuffer var3 = ByteBuffer.allocateDirect(var0 * var0 * 4);

         for (int var4 = 0; var4 < var0; var4++) {
            for (int var5 = 0; var5 < var0; var5++) {
               int var6 = var2.getRGB(var5, var4);
               var3.putInt(var6 << 8 | var6 >>> 24);
            }
         }

         var9 = var3.flip();
      }

      return var9;
   }

   static void icon(long var0) throws Exception {
      int[] var2 = new int[]{16, 32, 48, 64, 128, 256};
      ByteBuffer[] var3 = new ByteBuffer[var2.length];
      Buffer var4 = GLFWImage.malloc(var2.length);

      try {
         for (int var5 = 0; var5 < var2.length; var5++) {
            int var6 = var2[var5];
            var3[var5] = pixels(var6);
            GLFWImage var7 = (GLFWImage)var4.get(var5);
            var7.width(var6);
            var7.height(var6);
            var7.pixels(var3[var5]);
         }

         GLFW.glfwSetWindowIcon(var0, var4);
      } finally {
         var4.free();
         Reference.reachabilityFence(var3);
      }
   }
}
