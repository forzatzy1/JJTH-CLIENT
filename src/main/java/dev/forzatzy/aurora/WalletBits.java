package dev.forzatzy.aurora;

final class WalletBits {
   static int high;

   static int parse(String var0) {
      long var1 = Long.parseLong(var0);
      high = (int)(var1 >>> 31);
      return (int)(var1 & 2147483647L);
   }

   static boolean has(int var0) {
      return var0 >= 0 && var0 <= 38 && (var0 >= 31 ? (high & 1 << var0 - 31) != 0 : (Purse.owned & 1 << var0) != 0);
   }
}
