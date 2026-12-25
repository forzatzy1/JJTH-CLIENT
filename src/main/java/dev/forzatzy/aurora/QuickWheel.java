package dev.forzatzy.aurora;

import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;
import org.joml.Matrix3x2f;

final class QuickWheel extends class_437 implements Garden.Paint, Dial.Actors {
   static int lastPage;
   int page;
   static final int PREV = 10;
   static final int NEXT = 11;
   static final int STOP = 9;
   static final int EDIT = 13;
   private final class_437 parent;
   private final long opened;
   private final Matrix3x2f affine;
   private static final class_2960[] textures = new class_2960[]{
      null, TitleGarden.texture("ornaments"), null, null, TitleGarden.texture("winter_ui"), TitleGarden.texture("emote_dial")
   };
   private class_332 graphics;

   QuickWheel() {
      this(null);
   }

   QuickWheel(class_437 var1) {
      super(class_2561.method_43470("JJTH Emotes"));
      this.page = lastPage;
      this.opened = System.nanoTime();
      this.affine = new Matrix3x2f();
      this.parent = var1;
   }

   public boolean method_25421() {
      return false;
   }

   public void method_25420(class_332 var1, int var2, int var3, float var4) {
   }

   public void method_25432() {
      Gallery.reset();
   }

   public void method_25419() {
      class_310 var1 = class_310.method_1551();
      var1.method_1507(var1.field_1687 == null ? null : this.parent);
   }

   Dial grid() {
      return new Dial(this.field_22789, this.field_22790, true, true);
   }

   @Override
   public void quad(
      int var1, int var2, int var3, int var4, int var5, double var6, double var8, double var10, double var12, double var14, double var16, int var18
   ) {
      int var19 = var1 == 1 ? 1024 : (var1 == 4 ? 2048 : 2048);
      TitleGarden.sprite(this.graphics, this.affine, textures[var1], var19, var19, var2, var3, var4, var5, var6, var8, var10, var12, var14, var16, var18);
   }

   @Override
   public void avatar(Garden var1, int var2, double var3, double var5, double var7, double var9, double var11, boolean var13) {
      int var14 = Math.max(1, (int)Math.round(var9));
      int var15 = Math.max(1, (int)Math.round(var7));
      Gallery.show(this.graphics, (int)Math.round(var3 - var14 * 0.5), (int)Math.round(var5 - var15), var14, var15, 0.0F, true);
      if (Gallery.main != null) {
         int[] var16 = Locker.initial(-1);
         var16[3] = var2;
         Dance.previews.put(Gallery.main, var16);
      }
   }

   public void method_25394(class_332 var1, int var2, int var3, float var4) {
      Dial var5 = this.grid();
      this.graphics = var1;

      try {
         Gallery.reset();
         Garden var6 = new Garden(this, this.field_22789, this.field_22790, Gallery.clock());
         var5.draw(var6, Prefs.slots, this.page, var5.hit(var2, var3), -1, false, this, Aurora.locker.reduce ? 1.0 : (System.nanoTime() - this.opened) * 1.0E-9);
      } finally {
         this.graphics = null;
      }
   }

   void turn(int var1) {
      lastPage = this.page = Math.floorMod(this.page + var1, 3);
   }

   void editor(int var1) {
      Extras.reset();
      Wardrobe var2 = new Wardrobe();
      var2.go(2);
      Extras.ring = this.page;
      Extras.wheel = true;
      if (var1 >= 0) {
         Extras.edit(var2, var1);
      }

      class_310.method_1551().method_1507(var2);
   }

   boolean choose(int var1) {
      if (var1 == -1 || var1 == 12) {
         this.method_25419();
         return true;
      } else if (var1 == -2) {
         return true;
      } else if (var1 == 10 || var1 == 11) {
         this.turn(var1 == 10 ? -1 : 1);
         return true;
      } else if (var1 == 13) {
         this.editor(-1);
         return true;
      } else if (var1 == 9) {
         EmoteCamera.leave();
         Aurora.locker.save();
         class_310.method_1551().method_1507(null);
         return true;
      } else if (var1 >= 0 && var1 < 8) {
         int var2 = Prefs.slots[this.page * 8 + var1];
         if (var2 < 0) {
            this.editor(var1);
            return true;
         } else {
            Aurora.locker.set(3, var2);
            Aurora.play();
            Aurora.locker.save();
            class_310.method_1551().method_1507(null);
            EmoteCamera.begin();
            return true;
         }
      } else {
         return false;
      }
   }

   public boolean method_25402(class_11909 var1, boolean var2) {
      int var3 = this.grid().hit(var1.comp_4798(), var1.comp_4799());
      if (var1.method_74245() == 1 && var3 >= 0 && var3 < 8) {
         this.editor(var3);
         return true;
      } else {
         return var1.method_74245() == 0 && this.choose(var3);
      }
   }

   public boolean method_25404(class_11908 var1) {
      int var2 = var1.comp_4795();
      if (var2 == Prefs.quick || var2 == 256) {
         this.method_25419();
         return true;
      } else if (var2 == Prefs.key) {
         this.editor(-1);
         return true;
      } else if (var2 >= 49 && var2 <= 56) {
         return this.choose(var2 - 49);
      } else if (var2 == 263 || var2 == 266) {
         return this.choose(10);
      } else {
         return var2 != 262 && var2 != 267 ? var2 == 32 && this.choose(9) : this.choose(11);
      }
   }

   public boolean method_25401(double var1, double var3, double var5, double var7) {
      if (var7 != 0.0) {
         this.turn(var7 > 0.0 ? -1 : 1);
      }

      return var7 != 0.0;
   }
}
