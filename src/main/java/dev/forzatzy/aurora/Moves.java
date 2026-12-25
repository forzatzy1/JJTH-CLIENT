package dev.forzatzy.aurora;

import dev.jjth.motion.Bridge;
import net.minecraft.class_10055;
import net.minecraft.class_591;

public final class Moves {
   private static final ThreadLocal<Moves.Time> pulse = ThreadLocal.withInitial(Moves.Time::new);

   public static int id(class_10055 var0) {
      return var0 != null && Aurora.mine(var0) ? Dance.look(var0)[3] : -1;
   }

   public static float tick(class_10055 var0, int var1, boolean var2) {
      Moves.Time var3 = pulse.get();
      long var4 = System.nanoTime();
      int var6 = id(var0);
      if (var0 == var3.state && var6 == var3.id && var3.props != var2 && var4 - var3.now < 15000000L) {
         var3.state = null;
         return var3.sample;
      } else {
         var3.state = var0;
         var3.id = var6;
         var3.now = var4;
         var3.props = var2;
         float var7;
         if (Dance.preview(var0)) {
            var7 = (Dance.small(var0) ? Gallery.clock() : Aurora.elapsed()) * 60.0F % var1;
         } else {
            Link.Peer var8 = Link.peer(var0);
            var7 = var8 == null ? Aurora.elapsed() * 60.0F : (float)(var4 - var8.began()) * 6.0E-8F;
         }

         return var3.sample = var7;
      }
   }

   static void pose(class_591 var0, class_10055 var1) {
      int var2 = id(var1);
      if (var2 < 23 || !Bridge.animate(var2 - 23, var0, var1)) {
         Dance.pose(var0, var1);
      }
   }

   static boolean active() {
      int var0 = Aurora.locker.get(3);
      if (var0 < 23) {
         return Dance.active();
      } else if (var0 < 43 && Aurora.elapsed() < Bridge.duration(var0 - 23)) {
         return true;
      } else {
         Aurora.locker.stop();
         return false;
      }
   }

   static void playSound() {
      ItemScales.load();
      Bridge.audio(ItemScales.sound ? Aurora.locker.get(3) - 23 : -1);
   }

   static void silence() {
      Bridge.audio(-1);
   }

   static float previewLength() {
      int var0 = Aurora.locker.get(3);
      return var0 >= 23 && var0 < 43 ? Bridge.duration(var0 - 23) : 5.95F;
   }

   static double wheelTime(int var0) {
      return var0 < 0 ? 1.0 : (var0 >= 23 ? Bridge.duration(var0 - 23) : MenuMoves.duration(var0));
   }

   static String page(int var0) {
      return var0 + (Extras.wheel ? " / 3" : " / 6");
   }

   static int labelIndex(int var0) {
      return var0 >= 23 ? 23 : var0;
   }

   static void label(Frost var0, Garden var1, double var2, double var4, double var6, int var8, int var9) {
      if (var9 >= 23 && var9 < 43) {
         String var10 = Locker.DANCES[var9].replace("'", "");
         int var11 = 0;

         for (int var12 = 0; var12 < var10.length(); var12++) {
            var11 += Garden.width(var10.charAt(var12)) + 1;
         }

         var1.caption(var10, var2, var4, var6 * Math.min(2.35, 145.0 / Math.max(var11, 1)));
      } else {
         var0.at(var1, var2, var4, var6, var8);
      }
   }

   private static final class Time {
      class_10055 state;
      float sample;
      long now;
      boolean props;
      int id;
   }
}
