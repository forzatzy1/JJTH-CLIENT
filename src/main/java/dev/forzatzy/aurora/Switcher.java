package dev.forzatzy.aurora;

final class Switcher {
   static Garden.Rect bar(int var0, int var1) {
      double var2 = Math.min(var0 / 1510.0, var1 / 900.0) * 0.735;
      double var4 = Math.max(4.0, 31.0 * var2);
      return new Garden.Rect(var0 - 326.0 * var2 - var4, var4, 326.0 * var2, 50.0 * var2);
   }
}
