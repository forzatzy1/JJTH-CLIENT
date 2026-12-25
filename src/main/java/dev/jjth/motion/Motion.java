package dev.jjth.motion;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.Locale;
import net.minecraft.class_10055;
import net.minecraft.class_1113;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_591;
import net.minecraft.class_630;

public final class Motion {
   static final int TOTAL = Catalog.NAMES.length;
   static boolean sound = true;
   static int rate = 0;
   static int last = 0;
   static volatile Motion.Clip current;
   static class_1113 playing;

   static float speed() {
      return rate == 1 ? 0.75F : (rate == 2 ? 1.25F : 1.0F);
   }

   static class_2960 id(String var0) {
      return class_2960.method_60655("jjthmotion", var0);
   }

   static String number(int var0) {
      return String.format(Locale.ROOT, "%02d", var0);
   }

   static void silence() {
      if (playing != null) {
         class_310.method_1551().method_1483().method_4870(playing);
         playing = null;
      }
   }

   static void stop() {
      current = null;
      silence();
   }

   static void rotate(class_630 var0, float[] var1, int var2) {
      var0.field_3654 = -var1[var2] * (float) (Math.PI / 180.0);
      var0.field_3675 = -var1[var2 + 1] * (float) (Math.PI / 180.0);
      var0.field_3674 = var1[var2 + 2] * (float) (Math.PI / 180.0);
   }

   static void animate(class_591 var0, Motion.Clip var1, float var2) {
      int var3 = (int)var2;
      float[] var4 = new float[24];
      float[] var5 = var1.frames[var3].bones;
      float[] var6 = var1.frames[var3 + 1].bones;

      for (int var7 = 0; var7 < var4.length; var7++) {
         var4[var7] = var5[var7] + (var6[var7] - var5[var7]) * (var2 - var3);
      }

      class_630 var20 = var0.method_63512();
      rotate(var20, var4, 3);
      double var8 = var20.field_3654;
      double var10 = var20.field_3675;
      double var12 = var20.field_3674;
      double var14 = 12.0 * Math.sin(var8) * Math.sin(var10);
      double var16 = 12.0 * Math.cos(var8);
      double var18 = 12.0 * Math.sin(var8) * Math.cos(var10);
      var20.field_3657 = (float)(-var4[0] - Math.cos(var12) * var14 + Math.sin(var12) * var16);
      var20.field_3656 = (float)(12.0F - var4[1] - Math.sin(var12) * var14 - Math.cos(var12) * var16);
      var20.field_3655 = (float)(var4[2] - var18);
      rotate(var0.field_3391, var4, 6);
      rotate(var0.field_3398, var4, 9);
      rotate(var0.field_3401, var4, 12);
      rotate(var0.field_27433, var4, 15);
      rotate(var0.field_3392, var4, 18);
      rotate(var0.field_3397, var4, 21);
   }

   static final class Clip {
      final Motion.Frame[] frames;
      final int owner;
      final float speed = Motion.speed();
      private final ThreadLocal<Motion.Clip.Sample> local = ThreadLocal.withInitial(Motion.Clip.Sample::new);
      long started;

      float sample(class_10055 var1, boolean var2) {
         Motion.Clip.Sample var3 = this.local.get();
         long var4 = System.nanoTime();
         if (var1 == var3.state && var2 != var3.props && var4 - var3.when < 12000000L) {
            var3.state = null;
            return var3.tick;
         } else {
            var3.when = var4;
            var3.state = var1;
            var3.props = var2;
            return var3.tick = (float)(var4 - this.started) * 6.0E-8F * this.speed;
         }
      }

      Clip(int var1, int var2) throws IOException {
         this.owner = var2;

         try (DataInputStream var3 = new DataInputStream(
               new BufferedInputStream(TrackInput.open(Motion.class, "/assets/jjthmotion/tracks/" + Motion.number(var1) + ".bin"))
            )) {
            if (var3.readInt() != 1246385153) {
               throw new IOException("Invalid animation");
            }

            int var4 = var3.readInt();
            var3.readInt();
            if (var4 < 2 || var4 > 1000 || var4 != Math.round(Catalog.SECONDS[var1] * 60.0F) + 1) {
               throw new IOException("Invalid length");
            }

            this.frames = new Motion.Frame[var4];

            for (int var5 = 0; var5 < var4; var5++) {
               this.frames[var5] = new Motion.Frame(var3);
            }

            if (var3.read() != -1) {
               throw new IOException("Trailing motion data");
            }
         }
      }

      private static final class Sample {
         class_10055 state;
         boolean props;
         long when;
         float tick;
      }
   }

   static final class Frame {
      final float[] bones = new float[24];
      final float[] boxes;
      final int[] colors;

      Frame(DataInputStream var1) throws IOException {
         for (int var2 = 0; var2 < this.bones.length; var2++) {
            this.bones[var2] = var1.readFloat();
            if (!Float.isFinite(this.bones[var2])) {
               throw new IOException("Invalid motion data");
            }
         }

         int var5 = var1.readInt();
         if (var5 >= 0 && var5 <= 256) {
            this.boxes = new float[var5 * 12];
            this.colors = new int[var5];

            for (int var3 = 0; var3 < var5; var3++) {
               for (int var4 = var3 * 12; var4 < var3 * 12 + 12; var4++) {
                  this.boxes[var4] = var1.readFloat();
               }

               this.colors[var3] = var1.readInt();
            }
         } else {
            throw new IOException("Incorrect shape count");
         }
      }
   }
}
