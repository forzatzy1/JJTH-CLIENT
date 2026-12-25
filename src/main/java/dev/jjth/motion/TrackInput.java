package dev.jjth.motion;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;

public final class TrackInput {
   private TrackInput() {
   }

   public static InputStream open(Class<?> var0, String var1) throws IOException {
      InputStream var2 = var0.getResourceAsStream(var1);
      if (var2 == null) {
         throw new FileNotFoundException(var1);
      } else {
         ByteArrayInputStream var32;
         try (DataInputStream var3 = new DataInputStream(new BufferedInputStream(var2))) {
            int var4 = var3.readInt();
            if (var4 != 1246380850) {
               throw new IOException("Unknown JJTH clip format");
            }

            int var5 = var3.readInt();
            int var6 = var3.readInt();
            int var7 = var3.readInt();
            if (var5 < 2 || var5 > 1000 || var6 < 0 || var6 > 256 || var7 < 64 || var7 > 65536) {
               throw new IOException("Invalid motion header");
            }

            int[] var8 = new int[var5];
            int var9 = 0;

            for (int var10 = 0; var10 < var5; var10++) {
               var8[var10] = var3.readUnsignedShort();
               if (var8[var10] > var6) {
                  throw new IOException("Invalid prop count");
               }

               var9 += var8[var10];
            }

            int var30 = 24 + 13 * var6;
            int var11 = var30 * var5;
            byte[] var12 = new byte[var30];
            byte[] var13 = new byte[4 * var11];
            var3.readFully(var12);
            var3.readFully(var13);
            if (var3.read() != -1) {
               throw new IOException("Trailing packed data");
            }

            int[] var14 = new int[var5];
            ByteBuffer var15 = ByteBuffer.allocate(12 + 100 * var5 + var9 * 52);
            var15.putInt(1246385153).putInt(var5).putInt(var6);
            int var16 = 0;

            for (int var17 = 12; var16 < var5; var16++) {
               var14[var16] = var17;
               var15.putInt(var17 + 96, var8[var16]);
               var17 += 100 + 52 * var8[var16];
            }

            for (int var31 = 0; var31 < var30; var31++) {
               byte var33 = var12[var31];
               int var18 = 0;
               int var19 = 0;
               if (var33 < 0 || var33 > 2) {
                  throw new IOException("Invalid motion predictor");
               }

               int var20 = var31 < 24 ? -1 : (var31 - 24) / 13;
               boolean var21 = var31 >= 24 && (var31 - 24) % 13 == 12;
               float var22 = var31 < 24 ? 2.4414062E-4F : 1.0F / var7;
               int var23 = (var31 < 24 ? var31 : var31 + 1) * 4;
               int var24 = 0;

               for (int var25 = var31 * var5; var24 < var5; var25++) {
                  int var26 = var13[var25] & 255 | (var13[var25 + var11] & 255) << 8 | (var13[var25 + var11 * 2] & 255) << 16 | var13[var25 + var11 * 3] << 24;
                  int var27 = var26 >>> 1 ^ -(var26 & 1);
                  if (var33 == 2) {
                     var27 = var19 += var27;
                  }

                  var18 = var33 == 0 ? var27 : var18 + var27;
                  if (var20 < var8[var24]) {
                     if (var21) {
                        var15.putInt(var14[var24] + var23, var18);
                     } else {
                        var15.putFloat(var14[var24] + var23, var18 * var22);
                     }
                  }

                  var24++;
               }
            }

            var32 = new ByteArrayInputStream(var15.array());
         }

         return var32;
      }
   }
}
