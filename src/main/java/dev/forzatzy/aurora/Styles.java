package dev.forzatzy.aurora;

import java.util.Arrays;

final class Styles {
   static final int BACK = 260096;
   static final int AURA = 252;
   static final int EXT = 65536;
   static final int COUNT = 124800;
   static final String[] EXTRA = new String[]{"", "", "", "", "", "Lightning V2", "Water Void", "Cherry Fall"};
   static final int[] B = Retired.remaining(new int[]{31, 32, 33, 34, 35, 11, 12, 13, 14, 15, 16, 17});
   static final int[] A = new int[]{36, 37, 38, 2, 3, 4, 5, 6, 7};

   static int[][] all() {
      int[][] var0 = PetCodec.menu(Sets.GROUPS);
      var0[0] = A;
      var0[5] = B;
      return var0;
   }

   static String[] names(String[] var0) {
      String[] var1 = Arrays.copyOf(var0, 39);
      System.arraycopy(EXTRA, 0, var1, 31, 8);
      return var1;
   }

   static int bits(int var0) {
      if (var0 >= 31 && var0 <= 35) {
         return 131072 | 1 << 11 + var0 - 31;
      } else if (var0 >= 36 && var0 <= 38) {
         return 128 | 1 << 2 + var0 - 36;
      } else {
         return var0 >= 0 && var0 <= 30 ? 1 << var0 : 0;
      }
   }

   static int item(int var0) {
      if (var0 == 0) {
         return -1;
      } else {
         int var1 = Integer.numberOfTrailingZeros(var0);
         if ((var0 & var0 - 1) == 0) {
            return var1;
         } else if (var1 >= 11 && var1 <= 15 && var0 == (131072 | 1 << var1)) {
            return var1 + 20;
         } else {
            return var1 >= 2 && var1 <= 4 && var0 == (128 | 1 << var1) ? var1 + 34 : -2;
         }
      }
   }

   static boolean active(int var0, int var1) {
      return var1 >= 0 && var1 < 39 && (var0 & Sets.groupMask(var1)) == bits(var1);
   }

   static int first(int var0) {
      int var1 = Integer.numberOfTrailingZeros(var0);
      return var1 > 30 ? 2 : item(var0 & Sets.groupMask(var1));
   }

   static int count(int var0) {
      return Integer.bitCount(var0 & 2147223299) + Integer.signum(var0 & 260096) + Integer.signum(var0 & 252);
   }

   static boolean extended(int var0) {
      return Integer.bitCount(var0 & 252) > 1 || Integer.bitCount(var0 & 260096) > 1;
   }

   static int visible(int var0, int var1) {
      var0 = Retired.clean(var0);
      int var2 = item(var0 & 252);
      int var3 = item(var0 & 260096);
      return var0 & var1 & -260349 | (var2 >= 0 && Purse.has(var2) ? bits(var2) : 0) | (var3 >= 0 && Purse.has(var3) ? bits(var3) : 0);
   }

   static int originalAura(int var0) {
      return item(var0 & 252) >= 36 ? var0 & -253 : var0;
   }

   static int group(int var0) {
      return var0 <= 35 ? 5 : 0;
   }

   static int side(int var0) {
      return (var0 < 11 || var0 > 17) && (var0 < 31 || var0 > 35) ? 0 : 11;
   }

   static int back(int var0) {
      int var1 = item(var0 & 260096);
      return var1 >= 31 ? var1 - 13 : var1;
   }

   static int code(int var0, boolean var1) {
      if (!PetCodec.valid(var0)) {
         return -1;
      } else {
         int var2 = 0;

         for (int var3 = 0; var3 < 6; var3++) {
            int[] var4 = var3 == 0 ? A : (var3 == 5 ? B : (var3 == 4 ? PetCodec.PET_IDS : Sets.GROUPS[var3]));
            int var5 = 0;

            for (int var6 = 0; var6 < var4.length; var6++) {
               if (active(var0, var4[var6])) {
                  var5 = var6 + 1;
                  break;
               }
            }

            if (var3 == 4 && var5 > 0 && var1) {
               var5 += 7;
            }

            var2 = var2 * (var3 == 4 ? 15 : var4.length + 1) + var5;
         }

         return 65536 + var2;
      }
   }

   static int decode(int var0) {
      int var1 = var0 - 65536;
      int var2 = 0;
      if (var1 >= 0 && var1 < 124800) {
         for (int var3 = 5; var3 >= 0; var3--) {
            int[] var4 = var3 == 0 ? A : (var3 == 5 ? B : (var3 == 4 ? PetCodec.PET_IDS : Sets.GROUPS[var3]));
            int var5 = var3 == 4 ? 15 : var4.length + 1;
            int var6 = var1 % var5;
            var1 /= var5;
            if (var3 == 4 && var6 > 7) {
               var6 -= 7;
            }

            if (var6 != 0) {
               var2 |= bits(var4[var6 - 1]);
            }
         }

         return var2;
      } else {
         return 0;
      }
   }

   static boolean right(int var0) {
      return var0 >= 65536 ? (var0 - 65536) / 13 % 15 >= 8 : var0 >= 34304;
   }

   static byte[] packet(Outfit var0, int var1, int var2) {
      int var3 = var1 - 65536;
      if (var3 >= 0 && var3 < 124800) {
         byte[] var4 = var0.pack();
         int var5 = var4.length;
         byte[] var6 = Arrays.copyOf(var4, var5 + 3);
         var6[var5] = (byte)var3;
         var6[var5 + 1] = (byte)Math.clamp((long)var2, 0, 160);
         var6[var5 + 2] = -1;
         var6[1] |= (byte)(var3 >> 8 << 2);
         var6[2] |= (byte)(var3 >> 14 << 5);
         return var6;
      } else {
         throw new IllegalArgumentException();
      }
   }

   static int effect(byte[] var0) {
      return 65536 + (var0[var0.length - 3] & 0xFF | (var0[1] & 252) << 6 | (var0[2] & 224) << 9);
   }

   static Outfit read(byte[] var0) {
      int var1 = effect(var0);
      if (var1 < 190336 && extended(decode(var1))) {
         byte[] var2 = Arrays.copyOf(var0, var0.length - 3);
         var2[1] = (byte)(var2[1] & 3);
         var2[2] = (byte)(var2[2] & 31);
         return Outfit.read(var2);
      } else {
         return null;
      }
   }
}
