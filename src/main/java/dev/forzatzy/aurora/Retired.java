package dev.forzatzy.aurora;

import java.util.Arrays;

final class Retired {
   static int clean(int var0) {
      int var1 = var0 & 260096;
      return Integer.bitCount(var1) > 1 ? var0 & -260097 : var0;
   }

   static int[] remaining(int[] var0) {
      return Arrays.copyOfRange(var0, 5, var0.length);
   }

   static boolean invalidModel(int var0) {
      return var0 < 11 || var0 > 17;
   }
}
