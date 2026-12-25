package dev.forzatzy.aurora;

import java.util.Arrays;

final class PetCodec {
   static final int PETS = 2113929728;
   static final int ADDED = 2113929216;
   static final int START = 9216;
   static final int HALF = 25088;
   static final int RIGHT = 34304;
   static final int END = 59392;
   static final int[] PET_IDS = new int[]{25, 26, 27, 28, 29, 30, 9};
   static final int[] POS = new int[]{0, 1, 2, 3, 5};

   static int[][] menu(int[][] var0) {
      int[][] var1 = (int[][])var0.clone();
      var1[4] = PET_IDS;
      return var1;
   }

   static boolean valid(int var0) {
      return var0 >= 0
         && Integer.bitCount(var0 & 2113929728) <= 1
         && Styles.item(var0 & 252) >= -1
         && Integer.bitCount(var0 & 263424) <= 1
         && Integer.bitCount(var0 & 33030145) <= 1
         && Styles.item(var0 & 260096) >= -1;
   }

   static int encode(int var0, boolean var1) {
      if (Styles.extended(var0)) {
         return Styles.code(var0, var1);
      } else if (!valid(var0)) {
         return -1;
      } else {
         int var2 = Integer.numberOfTrailingZeros(var0 & 2113929728);
         if (var2 != 32 && (var2 != 9 || var1)) {
            int var3 = var2 == 9 ? 6 : var2 - 25;

            for (int var7 : POS) {
               int[] var8 = Sets.GROUPS[var7];
               int var9 = 0;

               for (int var10 = 0; var10 < var8.length; var10++) {
                  if ((var0 & 1 << var8[var10]) != 0) {
                     var9 = var10 + 1;
                     break;
                  }
               }

               var3 = var3 * (var8.length + 1) + var9;
            }

            return var3 + (var1 ? 34304 : 9216);
         } else {
            return Sets.encode(var0);
         }
      }
   }

   static int decode(int var0) {
      if (var0 >= 65536) {
         return Styles.decode(var0);
      } else if (var0 >= 59392) {
         return 0;
      } else {
         int var1 = (var0 - 9216) % 25088;
         int var2 = 0;

         for (int var3 = POS.length - 1; var3 >= 0; var3--) {
            int[] var4 = Sets.GROUPS[POS[var3]];
            int var5 = var1 % (var4.length + 1);
            var1 /= var4.length + 1;
            if (var5 != 0) {
               var2 |= 1 << var4[var5 - 1];
            }
         }

         return var2 | 1 << PET_IDS[var1];
      }
   }

   static byte[] packet(Outfit var0, int var1, int var2) {
      if (var1 >= 65536) {
         return Styles.packet(var0, var1, var2);
      } else if (var1 >= 59392) {
         throw new IllegalArgumentException();
      } else {
         byte[] var3 = var0.pack();
         int var4 = var3.length;
         byte[] var5 = Arrays.copyOf(var3, var4 + 3);
         if (var1 >= 34304) {
            var5[1] |= -128;
            var1 -= 25088;
         }

         int var6 = var1 - 2048;
         var5[var4] = (byte)var6;
         var5[var4 + 1] = (byte)Math.clamp((long)var2, 0, 160);
         var5[var4 + 2] = (byte)(3 + 2 * (var6 >>> 8));
         return var5;
      }
   }

   static int effect(byte[] var0) {
      if (var0[var0.length - 1] == -1) {
         return Styles.effect(var0);
      } else {
         int var1 = var0.length - 3;
         return 2048 + ((var0[var1 + 2] & 0xFF) - 3 >>> 1 << 8) + (var0[var1] & 0xFF) + (var0[1] < 0 ? 25088 : 0);
      }
   }

   static Outfit validate(byte[] var0) {
      int var1 = var0.length - 3;
      if ((var1 == Outfit.BASE || var1 == Outfit.MAX) && (var0[var1 + 2] & 1) != 0 && (var0[var1 + 1] & 255) <= 160) {
         if (var0[var1 + 2] == -1) {
            return Styles.read(var0);
         } else {
            int var2 = effect(var0);
            if (var2 >= 9216 && var2 < 59392 && encode(decode(var2), var0[1] < 0) == var2) {
               byte[] var3 = Arrays.copyOf(var0, var1);
               var3[1] = (byte)(var3[1] & 127);
               return Outfit.read(var3);
            } else {
               return null;
            }
         }
      } else {
         return null;
      }
   }
}
