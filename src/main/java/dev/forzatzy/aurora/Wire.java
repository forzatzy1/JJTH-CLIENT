package dev.forzatzy.aurora;

final class Wire {
   static final int EXTRA = 3;

   static int limit(int var0) {
      return var0 + 3;
   }

   static Outfit validate(byte[] var0) {
      return Sets.validate(var0);
   }

   static byte[] encode(Outfit var0, int var1, int var2, boolean var3) {
      return Sets.packet(var0, var1, var2, var3);
   }

   static byte[] age(byte[] var0, long var1) {
      if (var0[3] < 0) {
         return var0;
      } else {
         long var3 = Math.max(0L, System.nanoTime() - var1) / 50000000L + ticks(var0);
         if (var3 == ticks(var0)) {
            return var0;
         } else {
            byte[] var5 = (byte[])var0.clone();
            var5[var5.length - 2] = (byte)Math.min(160L, var3);
            if (var3 >= 160L) {
               var5[3] = -1;
            }

            return var5;
         }
      }
   }

   static boolean visible(byte[] var0) {
      return var0.length > 0 && (var0[var0.length - 1] & 1) == 1;
   }

   static int effect(byte[] var0) {
      return Sets.effect(var0);
   }

   static int ticks(byte[] var0) {
      return Byte.toUnsignedInt(var0[var0.length - 2]);
   }
}
