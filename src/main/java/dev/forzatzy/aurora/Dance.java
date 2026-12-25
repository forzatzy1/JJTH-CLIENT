package dev.forzatzy.aurora;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.class_10055;
import net.minecraft.class_4587;
import net.minecraft.class_591;
import net.minecraft.class_630;
import org.joml.Quaternionf;

final class Dance {
   static final Map<class_10055, int[]> previews = new WeakHashMap<>();
   static final Map<class_10055, Dance.Motion> shots = new WeakHashMap<>();
   static final float[][][] FRAMES = new float[15][][];
   static final boolean[] LOOPS = new boolean[15];

   static boolean preview(class_10055 var0) {
      return Gallery.basePreview(var0) || previews.containsKey(var0);
   }

   static boolean small(class_10055 var0) {
      return previews.containsKey(var0);
   }

   static int[] look(class_10055 var0) {
      int[] var1 = previews.get(var0);
      return var1 == null ? Gallery.baseLook(var0) : var1;
   }

   static int durationTicks(int var0) {
      int var1 = FRAMES[var0].length - 1;
      return LOOPS[var0] ? (120 + var1 - 1) / var1 * var1 : var1;
   }

   static boolean active() {
      int var0 = Aurora.locker.get(3);
      if (var0 < 8) {
         return Aurora.nativeActive();
      } else if (var0 < 23 && !(Aurora.elapsed() * 20.0F >= durationTicks(var0 - 8))) {
         return true;
      } else {
         Aurora.locker.stop();
         return false;
      }
   }

   static float rad(float var0) {
      return var0 * (float) (Math.PI / 180.0);
   }

   static void rotate(class_630 var0, float[] var1, int var2) {
      var0.field_3654 = rad(var1[var2]);
      var0.field_3675 = rad(var1[var2 + 1]);
      var0.field_3674 = rad(var1[var2 + 2]);
   }

   static Dance.Transform center(float[] var0) {
      float var1 = rad(var0[3]);
      float var2 = rad(var0[4]);
      float var3 = rad(var0[5]);
      double var4 = 12.0 * Math.sin(var1) * Math.sin(var2);
      double var6 = 12.0 * Math.cos(var1);
      double var8 = 12.0 * Math.sin(var1) * Math.cos(var2);
      return new Dance.Transform(
         (float)(var0[0] - Math.cos(var3) * var4 + Math.sin(var3) * var6),
         (float)(12.0F - var0[1] - Math.sin(var3) * var4 - Math.cos(var3) * var6),
         (float)(var0[2] - var8),
         var1,
         var2,
         var3
      );
   }

   static Dance.Transform nativeBack(int var0, float var1, boolean var2) {
      float var3 = var2 ? 1.0F : Math.clamp(Math.min(var1 * 5.0F, (6.0F - var1) * 4.0F), 0.0F, 1.0F);
      var3 = var3 * var3 * (3.0F - 2.0F * var3);
      float var4 = var0 == 6 ? (0.55F + 0.4F * (float)Math.sin(3.0F * var1)) * 0.46F * var3 : 0.0F;
      float var5 = var0 == 1 ? 0.2F * (float)Math.sin(6.0 * var1) * var3 : (var0 == 7 ? 0.21F * (float)Math.sin(7.7 * var1) * var3 : 0.0F);
      return new Dance.Transform(0.0F, 0.0F, 0.0F, var4, var5, 0.0F);
   }

   static Dance.Motion sample(class_10055 var0) {
      if (!Aurora.mine(var0)) {
         return null;
      } else {
         int var1 = look(var0)[3];
         if (var1 >= 0 && var1 < 23) {
            Link.Peer var2 = preview(var0) ? null : Link.peer(var0);
            int var3 = var2 == null ? Aurora.playId() : Long.hashCode(var2.began());
            long var4 = System.nanoTime();
            Dance.Motion var6 = shots.get(var0);
            if (var6 != null && var6.id == var1 && var6.play == var3 && var6.age == var0.field_53328 && var4 - var6.at < 50000000L) {
               return var6;
            } else {
               boolean var7 = var1 < 8 ? small(var0) : preview(var0);
               float var8 = var7 ? Gallery.clock() : (var2 == null ? Aurora.elapsed() : (float)(var4 - var2.began()) * 1.0E-9F);
               Dance.Motion var9;
               if (var1 < 8) {
                  if (!var7 && var8 > 6.0F) {
                     return null;
                  }

                  var9 = new Dance.Motion(var1, var3, var0.field_53328, var4, nativeBack(var1, var8, var7), null);
               } else {
                  int var10 = var1 - 8;
                  float[][] var11 = FRAMES[var10];
                  int var12 = var11.length - 1;
                  if (!var7 && var8 * 20.0F >= durationTicks(var10)) {
                     return null;
                  }

                  float var13 = Math.max(0.0F, var8 * 20.0F) % var12;
                  int var14 = (int)var13;
                  float[] var15 = new float[21];

                  for (int var16 = 0; var16 < 21; var16++) {
                     var15[var16] = var11[var14][var16] + (var11[var14 + 1][var16] - var11[var14][var16]) * (var13 - var14);
                  }

                  var9 = new Dance.Motion(var1, var3, var0.field_53328, var4, center(var15), var15);
               }

               shots.put(var0, var9);
               return var9;
            }
         } else {
            return null;
         }
      }
   }

   static void attachCape(class_630 var0, class_4587 var1, class_10055 var2) {
      Dance.Motion var3 = sample(var2);
      if (var3 == null) {
         var0.method_22703(var1);
      } else {
         var3.back.apply(var1);
      }
   }

   static void pose(class_591 var0, class_10055 var1) {
      if (Aurora.mine(var1)) {
         if (look(var1)[3] < 8) {
            Aurora.nativePose(var0, var1);
         } else {
            Dance.Motion var2 = sample(var1);
            if (var2 != null && var2.bones != null) {
               float[] var3 = var2.bones;
               var2.back.apply(var0.method_63512());
               var0.field_3391.field_3654 = var0.field_3391.field_3675 = var0.field_3391.field_3674 = 0.0F;
               rotate(var0.field_3398, var3, 6);
               rotate(var0.field_3401, var3, 9);
               rotate(var0.field_27433, var3, 12);
               rotate(var0.field_3392, var3, 15);
               rotate(var0.field_3397, var3, 18);
            }
         }
      }
   }

   static {
      try {
         try (DataInputStream var0 = new DataInputStream(new BufferedInputStream(Dance.class.getResourceAsStream("/assets/jjth/motion.bin")))) {
            for (int var1 = 0; var1 < 15; var1++) {
               LOOPS[var1] = var0.readBoolean();
               float[][] var2 = FRAMES[var1] = new float[var0.readInt()][21];

               for (float[] var6 : var2) {
                  for (int var7 = 0; var7 < 21; var7++) {
                     var6[var7] = var0.readFloat();
                  }
               }
            }
         }
      } catch (IOException var10) {
         throw new UncheckedIOException(var10);
      }
   }

   static void root(class_591 var0, class_4587 var1, class_10055 var2) {
      if (Moves.id(var2) >= 23) {
         var0.method_63512().method_22703(var1);
      }
   }

   record Motion(int id, int play, float age, long at, Dance.Transform back, float[] bones) {
   }

   record Transform(float x, float y, float z, float pitch, float yaw, float roll) {
      void apply(class_630 var1) {
         var1.field_3657 = this.x;
         var1.field_3656 = this.y;
         var1.field_3655 = this.z;
         var1.field_3654 = this.pitch;
         var1.field_3675 = this.yaw;
         var1.field_3674 = this.roll;
      }

      void apply(class_4587 var1) {
         var1.method_46416(this.x / 16.0F, this.y / 16.0F, this.z / 16.0F);
         var1.method_22907(new Quaternionf().rotationZYX(this.roll, this.yaw, this.pitch));
      }

      Dance.Transform wingPivot(float var1) {
         double var2 = Math.sin(this.yaw) * Math.cos(this.pitch);
         double var4 = -Math.sin(this.pitch);
         double var6 = Math.cos(this.yaw) * Math.cos(this.pitch);
         float var8 = 2.0F + var1;
         return new Dance.Transform(
            (float)(this.x + var8 * (var2 * Math.cos(this.roll) - var4 * Math.sin(this.roll))),
            (float)(this.y + var8 * (var2 * Math.sin(this.roll) + var4 * Math.cos(this.roll))),
            (float)(this.z + var8 * var6 - 2.0),
            this.pitch,
            this.yaw,
            this.roll
         );
      }
   }
}
