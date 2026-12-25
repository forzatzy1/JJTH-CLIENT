package dev.forzatzy.aurora;

import java.util.Arrays;

record Outfit(int[] look, byte[] rgb, int play) {
   static final int W = 80;
   static final int H = 128;
   static final int BASE = Locker.KEYS.length + 1;
   static final int PIXELS = 30720;
   static final int MAX = BASE + 30720;

   static Outfit read(byte[] var0) {
      if (var0.length != BASE && var0.length != MAX) {
         return null;
      } else {
         int[] var1 = new int[BASE - 1];

         for (int var2 = 0; var2 < var1.length; var2++) {
            var1[var2] = var0[var2];
            if (!Locker.valid(var2, var1[var2])) {
               return null;
            }
         }

         return Locker.custom(var1) != (var0.length == MAX)
            ? null
            : new Outfit(var1, Locker.custom(var1) ? Arrays.copyOfRange(var0, BASE, MAX) : null, var0[BASE - 1] & 255);
      }
   }

   byte[] pack() {
      byte[] var1 = new byte[Locker.custom(this.look) && this.rgb != null ? MAX : BASE];

      for (int var2 = 0; var2 < this.look.length; var2++) {
         var1[var2] = (byte)this.look[var2];
      }

      if (Locker.custom(this.look) && this.rgb == null) {
         var1[0] = -1;
      }

      var1[BASE - 1] = (byte)this.play;
      if (var1.length == MAX) {
         System.arraycopy(this.rgb, 0, var1, BASE, 30720);
      }

      return var1;
   }
}
