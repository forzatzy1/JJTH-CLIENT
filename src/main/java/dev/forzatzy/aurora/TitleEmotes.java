package dev.forzatzy.aurora;

import java.util.concurrent.ThreadLocalRandom;

final class TitleEmotes {
   static final int OPEN = 8;
   static final int STOP = 9;
   static final int PREV = 10;
   static final int NEXT = 11;
   static final int CLOSE = 12;
   final double[] faces = new double[288];
   int count;
   double elapsed;
   static final int[] catalogue = new int[]{8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 0, 1, 2, 3, 4, 5, 6, 7, -1};
   static final double TURN = 0.245;
   int move = -1;
   int page;
   int shortcut = 77;
   int hot = -1;
   boolean open;
   double walk;
   double age;

   TitleEmotes(double var1) {
      this.walk = var1;
   }

   boolean playing() {
      return this.move >= 0;
   }

   int item(int var1) {
      return catalogue[this.page * 8 + var1];
   }

   void select(int var1) {
      if (var1 < 0) {
         var1 = ThreadLocalRandom.current().nextInt(23);
      }

      if (var1 < 23) {
         this.move = var1;
         this.age = 0.245;
         this.open = false;
         this.hot = -1;
      }
   }

   void stop() {
      this.move = -1;
      this.age = 0.0;
      this.hot = -1;
      this.open = false;
   }

   void advance(double var1) {
      if (this.open) {
         this.elapsed += var1;
      } else if (!this.playing()) {
         if (this.hot != 8) {
            this.walk = (this.walk + var1) % 12.0;
         }
      } else {
         this.age += var1;
         double var3 = MenuMoves.duration(this.move) + 0.49;
         if (this.age >= var3) {
            double var5 = this.age - var3;
            this.stop();
            this.walk = (this.walk + var5) % 12.0;
         }
      }
   }

   double across() {
      double var1 = (this.walk + 1.92) % 12.0;
      double var3 = Runner.travel(var1 % 6.0);
      return var1 < 6.0 ? var3 : 1.0 - var3;
   }

   double center(int var1) {
      return var1 * (0.447 + 0.342 * this.across());
   }

   void face(double var1, double var3, double var5, double var7, double var9, double var11) {
      if (!this.open && this.count + 6 <= this.faces.length) {
         this.faces[this.count++] = var1;
         this.faces[this.count++] = var3;
         this.faces[this.count++] = var5;
         this.faces[this.count++] = var7;
         this.faces[this.count++] = var9;
         this.faces[this.count++] = var11;
      }
   }

   boolean onSkin(double var1, double var3, double var5) {
      for (int var7 = 0; var7 < this.count; var7 += 6) {
         double var8 = var1 - this.faces[var7];
         double var10 = var3 - this.faces[var7 + 1];
         double var12 = this.faces[var7 + 2];
         double var14 = this.faces[var7 + 3];
         double var16 = this.faces[var7 + 4];
         double var18 = this.faces[var7 + 5];
         if (!(Math.abs(var8 - (var12 + var16) * 0.5) > (Math.abs(var12) + Math.abs(var16)) * 0.5 + var5)
            && !(Math.abs(var10 - (var14 + var18) * 0.5) > (Math.abs(var14) + Math.abs(var18)) * 0.5 + var5)) {
            double var20 = var12 * var18 - var14 * var16;
            double var22 = var8 * var18 - var10 * var16;
            double var24 = var10 * var12 - var8 * var14;
            double var26 = var5 * Math.hypot(var16, var18);
            double var28 = var5 * Math.hypot(var12, var14);
            if (var22 >= -var26 && var22 <= var20 + var26 && var24 >= -var28 && var24 <= var20 + var28) {
               return true;
            }
         }
      }

      return false;
   }

   Dial dial(int var1, int var2) {
      return new Dial(var1, var2, false, this.playing());
   }

   Garden.Rect bounds(int var1, int var2, int var3) {
      return this.dial(var2, var3).bounds(var1);
   }

   int hit(double var1, double var3, int var5, int var6) {
      if (this.open) {
         return this.dial(var5, var6).hit(var1, var3);
      } else {
         return this.onSkin(var1, var3, Math.max(1.0, Math.min(var5 / 1600.0, var6 / 900.0) * 4.0)) ? 8 : -1;
      }
   }

   boolean act(int var1) {
      this.hot = -1;
      if (var1 == 8) {
         this.open = !this.open;
         this.elapsed = 0.0;
         return true;
      } else if (var1 == -2) {
         return true;
      } else if (var1 == 9 && this.playing()) {
         this.stop();
         return true;
      } else if (!this.open) {
         return false;
      } else if (var1 == 10 || var1 == 11) {
         this.page = Math.floorMod(this.page + (var1 == 10 ? -1 : 1), 3);
         return true;
      } else if (var1 >= 0 && var1 < 8) {
         boolean var2 = !this.playing();
         this.select(this.item(var1));
         if (var2) {
            this.age = 0.0;
         }

         return true;
      } else {
         this.open = false;
         return true;
      }
   }

   boolean key(int var1) {
      if (var1 == this.shortcut) {
         return this.act(8);
      } else if (var1 == 256) {
         return this.open ? this.act(12) : this.act(9);
      } else if (var1 == 32 && this.playing()) {
         return this.act(9);
      } else if (!this.open) {
         return false;
      } else if (var1 == 263 || var1 == 266) {
         return this.act(10);
      } else if (var1 == 262 || var1 == 267) {
         return this.act(11);
      } else {
         return var1 >= 49 && var1 <= 56 ? this.act(var1 - 49) : var1 == 257 || var1 == 335 || var1 == 32 || var1 == 258 || var1 == 264 || var1 == 265;
      }
   }

   void character(Garden var1, String var2, boolean var3) {
      this.count = 0;
      if (!this.open) {
         if (this.hot == 8) {
            ;
         }

         if (!this.playing()) {
            Runner.draw(var1, var2, var3, this.walk, 1.0);
         } else {
            double var4 = MenuMoves.duration(this.move) + 0.245;
            if (!(this.age < 0.245) && !(this.age > var4)) {
               new MenuMoves(this.move, this.age - 0.245, var3, false)
                  .draw(var1, this.center(var1.w), Runner.ground(var1, this.across()), var1.unit * 6.82, var2);
            } else {
               double var6 = this.age < 0.245 ? 1.0 - Garden.ease(this.age / 0.245) : Garden.ease((this.age - var4) / 0.245);
               Runner.draw(var1, var2, var3, this.walk, var6);
            }
         }
      }
   }

   void overlay(Garden var1, boolean var2) {
      if (this.open) {
         this.dial(var1.w, var1.h).draw(var1, catalogue, this.page, this.hot, this.move, var2, null, this.elapsed);
      } else if (this.hot == 8) {
         ;
      }
   }
}
