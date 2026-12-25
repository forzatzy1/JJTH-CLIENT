package dev.forzatzy.aurora;

import java.util.Arrays;

final class Sets {
   static final int DRAGON = 64;
   static final int LAST = 84;
   static final int SHIELD = Integer.MIN_VALUE;
   static final int ALL = Integer.MAX_VALUE;
   static final int HEAD = 263424;
   static final int BACK = 260096;
   static final int AURA = 252;
   static final int SPIRAL = 33030145;
   static final int[][] GROUPS = new int[][]{{2, 3, 4, 5, 6, 7}, {1}, {0, 19, 20, 21, 22, 23, 24}, {8, 10, 18}, {9}, {11, 12, 13, 14, 15, 16, 17}};
   static final int[] from = new int[256];
   static final int[] to = new int[2048];
   static final int EXT = 2048;
   static final int COUNT = 7168;

   static int group(int var0) {
      if (var0 >= 31) {
         return Styles.group(var0);
      } else if (var0 >= 25) {
         return 4;
      } else if (var0 == 0 || var0 >= 19) {
         return 2;
      } else if (var0 == 1) {
         return 1;
      } else if (var0 == 8 || var0 == 10 || var0 == 18) {
         return 3;
      } else if (var0 == 9) {
         return 4;
      } else {
         return var0 >= 11 ? 5 : 0;
      }
   }

   static int groupMask(int var0) {
      if (group(var0) == 4) {
         return 2113929728;
      } else {
         return switch (group(var0)) {
            case 0 -> 252;
            default -> 1 << var0;
            case 2 -> 33030145;
            case 3 -> 263424;
            case 5 -> 260096;
         };
      }
   }

   static int with(int var0, int var1) {
      return var0 & ~groupMask(var1) | Styles.bits(var1);
   }

   static boolean valid(int var0) {
      return PetCodec.valid(var0);
   }

   static int parse(String var0, int var1) {
      return Integer.parseInt(var0.substring(var0.indexOf(32) + 1));
   }

   static int persisted(int var0) {
      return valid(var0) ? var0 : 0;
   }

   static int encode(int var0) {
      if (Styles.extended(var0)) {
         return Styles.code(var0, false);
      } else if ((var0 & 2113929216) != 0) {
         return PetCodec.encode(var0, false);
      } else if (!valid(var0)) {
         return -1;
      } else if (var0 <= 2047) {
         return to[var0];
      } else {
         // Keep the complete pet/shield byte when a back accessory is present.
         int var1 = 0;

         for (int[] var5 : GROUPS) {
            int var6 = 0;

            for (int var7 = 0; var7 < var5.length; var7++) {
               if ((var0 & 1 << var5[var7]) != 0) {
                  var6 = var7 + 1;
                  break;
               }
            }

            var1 = var1 * (var5.length + 1) + var6;
         }

         return var1 + 2048;
      }
   }

   static int decode(int var0) {
      if (var0 >= 9216) {
         return PetCodec.decode(var0);
      } else if (var0 >= 2048 && var0 < 9216) {
         int var6 = var0 - 2048;
         int var2 = 0;

         for (int var3 = GROUPS.length - 1; var3 >= 0; var3--) {
            int[] var4 = GROUPS[var3];
            int var5 = var6 % (var4.length + 1);
            var6 /= var4.length + 1;
            if (var5 != 0) {
               var2 |= 1 << var4[var5 - 1];
            }
         }

         return var2;
      } else if (var0 >= 256 && var0 < 1096) {
         int var1 = (var0 - 256) % 168;
         return 1 << 11 + (var0 - 256) / 168 | (var1 == 167 ? 0 : from[var1]);
      } else {
         return var0 >= -128 && var0 <= 255 ? Math.max(0, from[var0 & 0xFF]) : 0;
      }
   }

   static byte[] packet(Outfit var0, int var1, int var2, boolean var3) {
      if (var3 && var1 >= 9216) {
         return PetCodec.packet(var0, var1, var2);
      } else {
         byte[] var4 = var0.pack();
         int var5 = var4.length;
         byte[] var6 = Arrays.copyOf(var4, var5 + 3);
         int var7 = var3 ? 1 : 0;
         if (!var3) {
            var1 = -1;
         } else if (var1 >= 2048 && var1 < 9216) {
            var1 -= 2048;
            var7 = 3 + 2 * (var1 >>> 8);
         } else if (var1 >= 256 && var1 < 1096) {
            int var8 = var1 - 256;
            var6[Outfit.BASE - 1] = (byte)(var0.play() & 15 | (var8 & 15) << 4);
            var1 = 192 + (var8 >> 4);
         }

         var6[var5] = (byte)var1;
         var6[var5 + 1] = (byte)Math.clamp((long)var2, 0, 160);
         var6[var5 + 2] = (byte)var7;
         return var6;
      }
   }

   static int effect(byte[] var0) {
      if (var0 != null && var0.length >= 4 && (var0[var0.length - 1] & 255) >= 59) {
         return PetCodec.effect(var0);
      } else {
         int var1 = var0.length - 3;
         int var2 = var0[var1] & 255;
         int var3 = var0[var1 + 2] & 255;
         if (var3 >= 3) {
            return 2048 + (var3 - 3 >> 1 << 8) + var2;
         } else {
            return var2 >= 192 && var2 <= 244 ? 256 + 16 * (var2 - 192) + ((var0[Outfit.BASE - 1] & 0xFF) >>> 4) : var0[var1];
         }
      }
   }

   static Outfit validate(byte[] var0) {
      if (var0 != null && var0.length >= 4 && (var0[var0.length - 1] & 255) >= 59) {
         return PetCodec.validate(var0);
      } else if (var0 != null && (var0.length == Outfit.BASE + 3 || var0.length == Outfit.MAX + 3)) {
         int var1 = var0.length - 3;
         int var2 = effect(var0);
         int var3 = var0[var1 + 2] & 255;
         if ((var0[var1 + 1] & 255) > 160) {
            return null;
         } else {
            if (var3 == 0) {
               if (var0[0] != -1 || var0[3] != -1 || var0[var1] != -1) {
                  return null;
               }
            } else if (var3 == 1) {
               if (var2 >= 256 ? var2 >= 1096 : from[var2 & 0xFF] < 0) {
                  return null;
               }
            } else if ((var3 & 1) == 0 || var2 < 2048 || var2 >= 9216 || encode(decode(var2)) != var2) {
               return null;
            }

            return Outfit.read(Arrays.copyOf(var0, var1));
         }
      } else {
         return null;
      }
   }

   static String[] add(String[] var0, String var1) {
      String[] var2 = Arrays.copyOf(var0, var0.length + 1);
      var2[var0.length] = var1;
      return var2;
   }

   static int[] limits(int[] var0) {
      var0[0] = 84;
      return var0;
   }

   static {
      Arrays.fill(from, -1);
      Arrays.fill(to, -2);
      from[255] = 0;
      to[0] = -1;

      for (int var0 = 0; var0 < 10; to[1 << var0] = var0++) {
         from[var0] = 1 << var0;
      }

      int var2 = 10;

      for (int var1 = 1; var1 < 2048; var1++) {
         if (Integer.bitCount(var1 & 252) <= 1 && Integer.bitCount(var1 & 263424) <= 1 && to[var1] == -2) {
            from[var2] = var1;
            to[var1] = (byte)(var2++);
         }
      }

      if (var2 != 167) {
         throw new AssertionError(var2);
      }
   }
}
