package dev.forzatzy.aurora;

import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_315;
import net.minecraft.class_332;
import net.minecraft.class_4063;
import net.minecraft.class_437;

public final class Wardrobe extends class_437 {
   static final String[] TABS = Extras.plus(new String[]{"Capes", "Animation", "Emotes", "Display", "Performance", "Controls", "Extra"}, "Particles");
   static final String[] BLURB = Extras.plus(
      new String[]{
         "Select a cape to wear it on your skin.",
         "Set how your cape moves and catches the light.",
         "Choose a gesture to preview and play.",
         "Choose what you see and share.",
         "Tune the game and cape rendering.",
         "Shortcuts for your wardrobe.",
         "Manage saved looks and redeem JJTH coins."
      },
      "Preview, buy and equip a particle effect."
   );
   static final String[] FILTERS = new String[]{"Studio", "Classic", "Custom"};
   static final String[] MODES = new String[]{"Still", "Wave", "Shimmer", "Pulse"};
   static final String[] INFO = new String[]{
      "A fixed drape without motion.",
      "Soft folds follow your movement.",
      "A band of light travels across the fabric.",
      "Colors brighten and fade in a gentle rhythm."
   };
   static final BufferedImage[] art = new BufferedImage[85];
   final Panel p = new Panel();
   int tab = 0;
   int group;
   int page;
   int emote = -1;
   boolean drag;
   boolean plain;
   boolean edit;
   boolean shared;
   boolean gameChanged;
   boolean initial;
   float angle = 180.0F;
   String note = "";
   String code = "";
   int oldFps;
   int oldDistance;
   int oldQuality;
   boolean oldVsync;
   boolean oldShadows;
   boolean oldReduce;
   class_4063 oldCloud;
   static final int X = 188;

   public Wardrobe() {
      super(class_2561.method_43470("JJTH Client"));
   }

   public boolean method_25421() {
      return false;
   }

   protected void method_25426() {
      this.p.setup(this.field_22789, this.field_22790, this.field_22787.method_22683().method_4495());
      if (!this.initial) {
         this.locate();
         this.initial = true;
         class_315 var1 = this.field_22787.field_1690;
         this.oldFps = (Integer)var1.method_42524().method_41753();
         this.oldDistance = (Integer)var1.method_42503().method_41753();
         this.oldCloud = (class_4063)var1.method_42528().method_41753();
         this.oldShadows = (Boolean)var1.method_42435().method_41753();
         this.oldVsync = (Boolean)var1.method_42433().method_41753();
         this.oldQuality = Aurora.locker.quality;
         this.oldReduce = Aurora.locker.reduce;
      }
   }

   private int cape() {
      return Aurora.locker.get(0);
   }

   private int length() {
      return Shop.length(this);
   }

   private int start() {
      return (this.group == 0 ? 0 : (this.group == 1 ? 13 : 63)) + this.page * 8;
   }

   private int pages() {
      return (this.length() + 7) / 8;
   }

   private void locate() {
      Shop.locate(this);
   }

   void go(int var1) {
      ItemPage.exit();
      this.tab = var1;
      this.edit = false;
      this.code = "";
      this.note = "";
      this.drag = false;
      this.plain = false;
      if (var1 == 2) {
         this.angle = 0.0F;
      } else if (var1 < 2) {
         this.angle = 180.0F;
      }

      this.p.dirty = true;
      Extras.change(this);
   }

   private void turn(int var1) {
      Shop.turn(this, var1);
   }

   void pick(int var1) { this.p.dirty=true;if(!Market.choose(Market.cape(var1)))return;
      if (var1 == 63 && ClothArt.own() == null) {
         this.note = "Drop a PNG or JPG here first.";
      } else {
         Aurora.locker.pick(var1);
         this.plain = false;
         this.note = "";
         this.angle = 180.0F;
         this.p.dirty = true;
      }
   }

   void cycle(int var1) {
      Aurora.locker.cycle(var1);
      this.locate();
      this.plain = false;
      this.note = "";
      this.angle = 180.0F;
      this.p.dirty = true;
   }

   void play(int var1) {
      this.emote = var1;
      Aurora.locker.set(3, var1);
      Aurora.play();
      this.angle = 0.0F;
      this.plain = false;
      this.p.dirty = true;
   }

   private void change(int var1, int var2) {
      Aurora.locker.set(var1, var2);
      this.plain = false;
      this.p.dirty = true;
   }

   void heading(String var1, int var2, int var3) {
      this.p.text(var1, var2, var3, 15, 11052479, true);
   }

   void separator(int var1, int var2, int var3) {
      this.p.box(var1, var2, var3, 1, 0, 3157568);
   }

   void arrow(int var1, int var2, int var3, Runnable var4) {
      Closet.arrow(this, var1, var2, var3, var4);
   }

   void frame() {
      Closet.frame(this);
   }

   void capes() {
      Shop.capes(this);
   }

   void baseCustom() {
      this.p.card(188, 169, 600, 525);
      if (art[63] == null) {
         art[63] = ClothArt.thumbnail(63);
      }

      if (art[63] != null) {
         this.p.thumbnail(art[63], 417, 196, 142, 227, false);
      } else {
         this.p.box(417, 196, 142, 227, 12, 2762046);
         this.p.line(12953599, 4.0F, 488, 291, 488, 342);
         this.p.line(12953599, 4.0F, 469, 311, 488, 291, 507, 311);
         this.p.line(12953599, 3.0F, 462, 344, 462, 356, 514, 356, 514, 344);
      }

      this.p.center("Drop a PNG or JPG here", 488, 464, 24, 15987199, true, 530);
      this.p.center("Use a 5:8 portrait image up to 8 MB for the best fit.", 488, 500, 16, 11052479, false, 570);
      this.p.center("A new image replaces the custom cape in all three looks.", 488, 531, 15, 11052479, false, 570);
      this.p
         .center(
            Aurora.locker.share ? "Your resized design is shared when worn on JJTH servers." : "Sharing is off. Your image stays on this device.",
            488,
            559,
            15,
            12953599,
            false,
            560
         );
      if (art[63] != null) {
         this.p.button(382, 595, 212, 46, this.cape() == 63 ? "Remove cape" : "Wear my image", true, () -> this.pick(this.cape() == 63 ? -1 : 63));
      }

      if (!this.note.isEmpty()) {
         this.p.center(this.note, 488, 667, 15, 15987199, false, 555);
      }
   }

   private boolean back() {
      return Math.cos(Math.toRadians(this.angle)) < 0.0;
   }

   void preview() {
      this.p.card(811, 122, 377, 578);
      Lotus.header(this.p, "Live preview", 835, 156, 19, 15987199, true);
      this.p.segment(1003, 139, 165, new String[]{"Front", "Back"}, this.back() ? 1 : 0, var1 -> this.angle = var1 * 180);
      this.p.gradient(824, 190, 351, 407, 1315615, 2367540);
      Azure.base(this.p, 999, 552, 103, 15, 4405087, 1.6F);
      Azure.base(this.p, 999, 552, 83, 11, 5521524, 1.0F);
      Lotus.caption(
         this.p, this.field_22787.field_1724 == null ? "" : this.field_22787.field_1724.method_5477().getString(), 999, 212, 14, 11052479, false, 295
      );
      Lotus.caption(this.p, "Drag to rotate", 999, 577, 13, 11052479, false, 266);
      Lotus.caption(
         this.p,
         Extras.caption(
            this.tab == 2 && this.emote >= 0
               ? Locker.DANCES[this.emote]
               : (this.plain ? "Skin only" : (this.cape() < 0 ? "No cape" : Locker.PRINTS[this.cape()])),
            this
         ),
         999,
         628,
         20,
         15987199,
         true,
         318
      );
      this.p.button(834, 651, 151, 34, this.plain ? "Show cape" : "Skin only", this.plain, () -> this.plain = !this.plain);
      if (this.tab == 2 && this.emote >= 0) {
         this.p.button(1001, 651, 160, 34, "Stop emote", true, () -> {
            this.emote = -1;
            Aurora.locker.stop();
         });
      } else {
         this.p.button(1001, 651, 160, 34, this.cape() < 0 ? "Choose cape" : "Remove cape", true, () -> {
            if (this.cape() < 0) {
               this.go(0);
               this.group = this.page = 0;
            } else {
               this.pick(-1);
            }
         });
      }

      Shop.actions(this);
   }

   void motion() {
      this.heading("CAPE EFFECT", 190, 139);
      this.p.card(188, 169, 600, 143);
      this.p.segment(209, 195, 558, MODES, Aurora.locker.get(1), var1x -> this.change(1, var1x));
      this.p.text(INFO[Aurora.locker.get(1)], 212, 267, 16, 11052479, false);
      this.heading("MOVEMENT", 190, 349);
      this.p.card(188, 376, 600, 315);
      this.p
         .slider(
            "Animation speed",
            String.format(Locale.ROOT, "%.1f×", Aurora.locker.get(2) * 0.1),
            214,
            410,
            548,
            (Aurora.locker.get(2) - 3) / 17.0,
            var1x -> this.change(2, 3 + (int)Math.round(var1x * 17.0))
         );
      this.separator(212, 468, 552);
      this.p
         .slider(
            "Cloth movement", Aurora.locker.get(4) + "%", 214, 497, 548, Aurora.locker.get(4) / 100.0, var1x -> this.change(4, (int)Math.round(var1x * 100.0))
         );
      this.separator(212, 554, 552);
      this.p
         .slider(
            "Light intensity", Aurora.locker.get(5) + "%", 214, 583, 548, Aurora.locker.get(5) / 100.0, var1x -> this.change(5, (int)Math.round(var1x * 100.0))
         );
      String var1 = this.cape() < 0
         ? "Choose a cape to see the effect."
         : (
            Aurora.locker.reduce
               ? "Reduced motion is on. Change it in Display."
               : (Aurora.locker.get(1) < 2 ? "Use Shimmer or Pulse for lighting." : "Changes apply to this look.")
         );
      this.p.text(var1, 214, 656, 14, 12953599, false);
   }

   void emotes() {
      Extras.emotes(this);
   }

   void row(int var1, int var2, String var3, String var4, boolean var5, Runnable var6) {
      this.p.text(var3, var1, var2 - (var4.isEmpty() ? 0 : 11), 18, 15987199, true);
      if (!var4.isEmpty()) {
         this.p.text(var4, var1, var2 + 16, 15, 11052479, false);
      }

      this.p.switcher(1107, var2 - 15, var5, var6);
   }

   void display() {
      SharingPanel.draw(this);
   }

   void undoGame() {
      Stats.undo(this);
      class_315 var1 = this.field_22787.field_1690;
      var1.method_42524().method_41748(this.oldFps);
      var1.method_42503().method_41748(this.oldDistance);
      var1.method_42528().method_41748(this.oldCloud);
      var1.method_42435().method_41748(this.oldShadows);
      var1.method_42433().method_41748(this.oldVsync);
      Aurora.locker.quality = this.oldQuality;
      Aurora.locker.reduce = this.oldReduce;
      this.gameChanged = true;
   }

   void performance() {
      class_315 var1 = this.field_22787.field_1690;
      this.p.card(188, 117, 654, 178);
      this.p.text("Graphics (cape detail)", 215, 149, 18, 15987199, true);
      this.p.segment(436, 132, 381, new String[]{"Performance", "Balanced", "Pretty"}, Aurora.locker.quality, var0 -> Aurora.locker.quality = var0);
      this.p.text("Profile", 215, 202, 18, 15987199, true);
      this.p.segment(661, 185, 156, new String[]{"Chill", "PvP"}, Aurora.locker.reduce ? 1 : 0, var0 -> Aurora.locker.reduce = var0 == 1);
      Stats.boost(
         this,
         215,
         255,
         "FPS boost",
         "Lower cape detail and turn off entity shadows.",
         Aurora.locker.quality == 0 && !(Boolean)var1.method_42435().method_41753(),
         () -> {
            boolean var2x = Aurora.locker.quality == 0 && !(Boolean)var1.method_42435().method_41753();
            Aurora.locker.quality = var2x ? 1 : 0;
            var1.method_42435().method_41748(var2x);
            this.gameChanged = true;
         }
      );
      this.heading("GAME SETTINGS", 191, 332);
      this.p.card(188, 355, 1000, 350);
      int var2 = (Integer)var1.method_42503().method_41753();
      int var3 = (Integer)var1.method_42524().method_41753();
      this.p.slider("Render distance", var2 + " chunks", 215, 383, 948, (var2 - 2) / 30.0, var2x -> {
         var1.method_42503().method_41748(2 + (int)Math.round(30.0 * var2x));
         this.gameChanged = true;
      });
      this.p.slider("Max FPS", var3 >= 260 ? "Unlimited" : var3 + " FPS", 215, 455, 948, (var3 - 10) / 250.0, var2x -> {
         var1.method_42524().method_41748(10 + (int)Math.round(25.0 * var2x) * 10);
         this.gameChanged = true;
      });
      this.p.text("Clouds", 215, 535, 18, 15987199, true);
      class_4063[] var4 = new class_4063[]{class_4063.field_18162, class_4063.field_18163, class_4063.field_18164};
      this.p.segment(925, 518, 240, new String[]{"Off", "Fast", "Fancy"}, Arrays.asList(var4).indexOf(var1.method_42528().method_41753()), var3x -> {
         var1.method_42528().method_41748(var4[var3x]);
         this.gameChanged = true;
      });
      this.separator(215, 566, 948);
      this.row(215, 592, "Entity shadows", "", (Boolean)var1.method_42435().method_41753(), () -> {
         var1.method_42435().method_41748(!(Boolean)var1.method_42435().method_41753());
         this.gameChanged = true;
      });
      this.separator(215, 621, 948);
      this.row(215, 650, "VSync", "Turning this off may cause screen tearing.", (Boolean)var1.method_42433().method_41753(), () -> {
         var1.method_42433().method_41748(!(Boolean)var1.method_42433().method_41753());
         this.gameChanged = true;
      });
      Stats.settings(this);
   }

   void controls() {
      String[][] var1 = new String[][]{
         {"Key bindings", "J"},
         {"Rotate the player", "Drag the preview"},
         {"Browse cape pages", "Scroll   /   Page Up or Down"},
         {"Select a cape or emote", "1  –  8"},
         {"Compare with your skin", "R"},
         {"Switch menu sections", "Up   /   Down"},
         {"See your cape in game", "F5"},
         {"Import a cape", "Drop a PNG or JPG on Capes"}
      };
      this.heading("KEYBOARD & MOUSE", 191, 140);
      this.p.card(188, 166, 1000, 528);

      for (int var2 = 0; var2 < var1.length; var2++) {
         int var3 = 199 + var2 * 66;
         this.p.text(var1[var2][0], 214, var3, 18, 15987199, true);
         this.p.endText(var1[var2][1], 1160, var3, 16, 12953599);
         if (var2 < var1.length - 1) {
            this.separator(214, var3 + 33, 945);
         }
      }

      Extras.binds(this);
   }

   void redeem() {
      Extras.redeem(this);
   }

   void extra() {
      this.heading("SAVED LOOKS", 191, 142);

      for (int var1 = 0; var1 < 3; var1++) {
         int var2 = var1;
         int var3 = 188 + 338 * var1;
         int var4 = Aurora.locker.slots[var1][0];
         boolean var5 = Aurora.locker.slot == var1;
         boolean var6 = this.p.zone(var3, 168, 324, 199, () -> this.cycle(var2 - Aurora.locker.slot));
         this.p.box(var3, 168, 324, 199, 21, var5 ? 9722367 : 2960189);
         this.p.box(var3 + 2, 170, 320, 195, 19, var6 ? 3287365 : 1776168);
         if (var4 >= 0) {
            if (art[var4] == null) {
               art[var4] = Dragon.thumb(var4);
            }

            this.p.thumbnail(art[var4], var3 + 18, 191, 94, 151, var4 >= 13 && var4 < 63);
         }

         this.p.text("Look " + (var1 + 1), var3 + 133, 231, 20, 15987199, true);
         this.p.center(var4 >= 0 ? Locker.PRINTS[var4] : "No cape", var3 + 216, 269, 16, 11052479, false, 174);
         this.p.text(var5 ? "Selected" : "Switch", var3 + 133, 312, 15, 12953599, true);
      }

      Extras.rewards(this);
   }

   void footer() {
      this.separator(188, 720, 1000);
      this.arrow(188, 742, -1, () -> this.cycle(-1));
      this.arrow(330, 742, 1, () -> this.cycle(1));
      this.p.center("Look " + (Aurora.locker.slot + 1), 276, 759, 16, 15987199, true, 98);
      String var1 = Aurora.locker.error
         ? "Save failed"
         : (this.field_22787.method_1542() ? "Singleplayer" : (this.shared && Aurora.locker.share ? "Sharing enabled" : "Local only"));
      this.p.dot(393, 759, 4, this.shared && Aurora.locker.share && !this.field_22787.method_1542() ? 6352845 : 8420759);
      this.p.text(var1, 407, 759, 15, Aurora.locker.error ? 16742269 : 11052479, false);
      this.p.button(1054, 737, 134, 44, "Done", true, this::method_25419);
      Extras.footer(this);
   }

   public void method_25420(class_332 var1, int var2, int var3, float var4) {
      if (!LiveLayout.background(this, var1, var2, var3, var4)) {
         var1.method_25294(0, 0, this.field_22789, this.field_22790, -2096099558);
      }
   }

   public void method_25394(class_332 var1, int var2, int var3, float var4) {
      if (!LiveLayout.draw(this, var1, var2, var3, var4)) {
         this.p.move(var2, var3);
         if (Link.shared() != this.shared) {
            this.shared = Link.shared();
            this.p.dirty = true;
         }

         if (this.emote >= 0 && Aurora.elapsed() > Moves.previewLength()) {
            Aurora.play();
         }

         if (this.p.dirty) {
            this.p.start();
            this.frame();
            switch (this.tab) {
               case 0:
                  this.capes();
                  break;
               case 1:
                  this.motion();
                  break;
               case 2:
                  this.emotes();
                  break;
               case 3:
                  this.display();
                  break;
               case 4:
                  this.performance();
                  break;
               case 5:
                  this.controls();
                  break;
               case 6:
                  this.extra();
            }

            if (Extras.allow(this.tab) <= 2) {
               Shop.preview(this);
            }

            this.footer();
            this.p.finish();
         }

         this.p.draw(var1);
         Gallery.reset();
         Extras.players(this, var1);
         if (Extras.allow(this.tab) <= 2) {
            this.p.player(var1, 829, 228, 340, 332, this.angle, this.plain);
         }
      }
   }

   public void method_29638(List<Path> var1) {
      CapeEditor.drop(this, var1);
   }

   public boolean method_25402(class_11909 var1, boolean var2) {
      if (LiveLayout.click(this, var1, var2)) {
         return true;
      } else if (var1.method_74245() != 0) {
         return false;
      } else {
         this.p.move(var1.comp_4798(), var1.comp_4799());
         if (this.edit && !this.p.over(215, 569, 411, 54)) {
            this.edit = false;
            this.p.dirty = true;
         }

         if (this.p.tap()) {
            return true;
         } else {
            if (Extras.allow(this.tab) <= 2 && this.p.over(820, 190, 361, 407)) {
               this.drag = true;
            }

            return true;
         }
      }
   }

   public boolean baseUp(class_11909 var1) {
      this.drag = false;
      this.p.end();
      return true;
   }

   public boolean baseDrag(class_11909 var1, double var2, double var4) {
      this.p.move(var1.comp_4798(), var1.comp_4799());
      if (var1.method_74245() == 0 && !this.p.sliding() && this.drag) {
         boolean var6 = this.back();
         this.angle = (float)((this.angle + var2 * 900.0 / this.field_22789) % 360.0);
         if (var6 != this.back()) {
            this.p.dirty = true;
         }
      }

      return true;
   }

   public boolean baseScroll(double var1, double var3, double var5, double var7) {
      if (this.tab == 0 && var7 != 0.0) {
         this.turn(var7 > 0.0 ? -1 : 1);
      }

      return true;
   }

   public boolean method_25400(class_11905 var1) {
      if (ItemPage.type(this, var1.comp_4793())) {
         return true;
      } else {
         if (this.edit && this.code.length() < 32 && Character.isValidCodePoint(var1.comp_4793()) && var1.comp_4793() < 128) {
            char var2 = (char)var1.comp_4793();
            if (Character.isLetterOrDigit(var2) || var2 == '-') {
               this.code = this.code + Character.toUpperCase(var2);
            }

            this.p.dirty = true;
         }

         return true;
      }
   }

   public boolean baseKey(class_11908 var1) {
      int var2 = var1.comp_4795();
      if (this.edit) {
         if (var2 == 256) {
            this.edit = false;
         }

         if (var2 == 259 && !this.code.isEmpty()) {
            this.code = this.code.substring(0, this.code.length() - 1);
         }

         if (var2 == 257) {
            this.redeem();
         }

         if (var2 == 86 && (var1.comp_4797() & 2) != 0) {
            String var4 = this.field_22787.field_1774.method_1460().strip();
            this.code = var4.substring(0, Math.min(32, var4.length()));
         }

         this.p.dirty = true;
         return true;
      } else if (var2 != 256 && var2 != Prefs.key && var2 != 257) {
         if (var2 == 264 || var2 == 258) {
            this.go((this.tab + 1) % 9);
         }

         if (var2 == 265) {
            this.go((this.tab + 8) % 9);
         }

         if (var2 == 267 && this.tab == 0) {
            this.turn(1);
         }

         if (var2 == 266 && this.tab == 0) {
            this.turn(-1);
         }

         if (var2 == 82 && Extras.allow(this.tab) <= 2) {
            this.plain = !this.plain;
         }

         if (var2 == 263) {
            this.angle -= 15.0F;
         }

         if (var2 == 262) {
            this.angle += 15.0F;
         }

         if (var2 >= 49 && var2 <= 56) {
            int var3 = var2 - 49;
            if (this.tab == 0 && this.page * 8 + var3 < this.length()) {
               Shop.keyPick(this, this.start() + var3);
            }

            if (this.tab == 2) {
               this.play(var3);
            }
         }

         this.p.dirty = true;
         return true;
      } else {
         this.method_25419();
         return true;
      }
   }

   public void method_25419() {
      if (this.emote >= 0 && Aurora.locker.get(3) >= 0) {
         Aurora.play();
      }

      PauseCard.finish(this);
   }

   public void method_25432() {
      LiveLayout.removed(this);
      ItemPage.exit();
      Aurora.locker.save();
      if (this.gameChanged) {
         this.field_22787.field_1690.method_1640();
      }

      this.p.release();
      Gallery.reset();
   }

   void custom() {
      CapeEditor.show(this);
   }

   public boolean method_25406(class_11909 var1) {
      return LiveLayout.up(this, var1) ? true : Pvp.up(this, var1);
   }

   public boolean method_25403(class_11909 var1, double var2, double var4) {
      return LiveLayout.move(this, var1, var2, var4) ? true : Pvp.drag(this, var1, var2, var4);
   }

   public boolean method_25401(double var1, double var3, double var5, double var7) {
      return LiveLayout.scroll(this, var1, var3, var5, var7) ? true : Pvp.scroll(this, var1, var3, var5, var7);
   }

   public boolean method_25404(class_11908 var1) {
      return LiveLayout.key(this, var1) ? true : Pvp.key(this, var1);
   }
}
