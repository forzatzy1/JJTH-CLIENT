package dev.forzatzy.aurora;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.IntConsumer;
import net.minecraft.class_11908;
import net.minecraft.class_11909;

final class Pvp {
   static final int X = 188;
   static final int Y = 177;
   static final int all = 32767;
   static int sel = 3;
   static int group = 8;
   static int startX;
   static int startY;
   static int rx;
   static int ry;
   static int mode;
   static int[] xs = new int[15];
   static int[] ys = new int[15];
   static Hud.Part[] before;
   static Hud.Part clipboard;
   static final Deque<Hud.Part[]> undo = new ArrayDeque<>();
   static final Deque<Hud.Part[]> redo = new ArrayDeque<>();
   static boolean gallery = true;

   static void nav(Panel var0, int var1, int var2, int var3, int var4) {
      if (var1 != 8) {
         Extras.nav(var0, var1, var2, var3 - 2, var4);
      } else {
         for (int var8 : new int[]{-1, 1}) {
            var0.line(
               var4,
               1.9F,
               var2 - 7 * var8,
               var3 + 5,
               var2 + 7 * var8,
               var3 - 11,
               var2 + 10 * var8,
               var3 - 12,
               var2 + 10 * var8,
               var3 - 8,
               var2 - 5 * var8,
               var3 + 6
            );
            var0.line(var4, 2.0F, var2 - 9 * var8, var3 + 1, var2 - 2 * var8, var3 + 7);
            var0.line(var4, 2.7F, var2 - 6 * var8, var3 + 5, var2 - 9 * var8, var3 + 8);
         }
      }
   }

   static void profiles(Panel var0, int var1, int var2, int var3, String[] var4, int var5, IntConsumer var6, Wardrobe var7) {
      if (var7.tab != 8) {
         var0.segment(var1, var2, var3, var4, var5, var6);
      } else {
         Hud.load();
         if (gallery) {
            ItemInspector.profiles(var0, 763, var2, 364, HudShelf.filters, HudShelf.filter, var1x -> {
               HudShelf.select(var1x);
               var0.dirty = true;
            });
         } else {
            var0.segment(789, var2, 338, new String[]{"Layout 1", "Layout 2", "Layout 3"}, Hud.profile, var1x -> {
               if (var1x != Hud.profile) {
                  release();
                  Hud.profile = var1x;
                  undo.clear();
                  redo.clear();
                  Hud.save();
                  var0.dirty = true;
               }
            });
         }
      }
   }

   static void remember(Hud.Part[] var0) {
      undo.push(var0);
      if (undo.size() > 60) {
         undo.removeLast();
      }

      redo.clear();
      Hud.save();
   }

   static void edit(Runnable var0) {
      Hud.Part[] var1 = Hud.copy(Hud.parts());
      var0.run();
      remember(var1);
   }

   static void history(boolean var0) {
      release();
      Deque var1 = var0 ? redo : undo;
      Deque var2 = var0 ? undo : redo;
      if (!var1.isEmpty()) {
         var2.push(Hud.copy(Hud.parts()));
         Hud.layouts[Hud.profile] = (Hud.Part[])var1.pop();
         Hud.save();
      }
   }

   static void toggleAll() {
      boolean var0 = false;

      for (Hud.Part var4 : Hud.parts()) {
         var0 |= var4.visible;
      }

      boolean var5 = !var0;
      edit(() -> {
         for (Hud.Part var4x : Hud.parts()) {
            var4x.visible = var5;
         }
      });
   }

   static boolean selected(int var0) {
      return (group & 1 << var0) != 0;
   }

   static void only(int var0) {
      sel = var0;
      group = 1 << var0;
   }

   static void each(boolean var0, IntConsumer var1) {
      for (int var2 = 0; var2 < 15; var2++) {
         if (selected(var2) && (var0 || !Hud.part(var2).locked)) {
            var1.accept(var2);
         }
      }
   }

   static void toggle(boolean var0) {
      boolean var1 = var0 ? !Hud.part(sel).locked : !Hud.part(sel).visible;
      edit(() -> each(true, var2 -> {
         if (var0) {
            Hud.part(var2).locked = var1;
         } else {
            Hud.part(var2).visible = var1;
         }
      }));
   }

   static void reset() {
      edit(() -> each(false, var0 -> Hud.parts()[var0] = new Hud.Part(var0)));
   }

   static void scale(int var0) {
      if (var0 != 0 && sel != 7 && !Hud.part(sel).locked) {
         edit(() -> each(false, var1 -> {
            if (var1 != 7) {
               Hud.part(var1).scale = Math.clamp((long)(Hud.part(var1).scale + var0), 50, 200);
            }
         }));
      }
   }

   static void move(int var0, int var1, int var2) {
      if (var0 != 7) {
         Hud.Part var3 = Hud.part(var0);
         var3.x = Math.round(Hud.bounded(var1, 656.0F, Hud.half(var0, true) + 1));
         var3.y = Math.round(Hud.bounded(var2, 369.0F, Hud.half(var0, false) + 1));
      }
   }

   static void nudge(int var0, int var1) {
      edit(() -> each(false, var2 -> move(var2, Hud.pos(var2, true) + var0, Hud.pos(var2, false) + var1)));
   }

   static void align(int var0) {
      edit(
         () -> each(false, var1 -> move(var1, var0 < 0 ? Hud.half(var1, true) + 5 : (var0 == 0 ? 328 : 656 - Hud.half(var1, true) - 5), Hud.pos(var1, false)))
      );
   }

   static int snapTo(int var0, int var1, boolean var2) {
      if (!Hud.snap) {
         return var1;
      } else {
         int var3 = var2 ? 656 : 369;
         int var4 = Hud.half(var0, var2) + 5;
         if (Math.abs(var1 - var3 / 2) < 6) {
            return var3 / 2;
         } else if (var1 <= var4 + 4) {
            return var4;
         } else if (var1 >= var3 - var4 - 4) {
            return var3 - var4;
         } else {
            for (int var5 = 0; var5 < 15; var5++) {
               if (var5 != 7 && !selected(var5) && Hud.part(var5).visible) {
                  int var6 = Hud.pos(var5, var2);
                  int var7 = Hud.half(var0, var2) + Hud.half(var5, var2) + 5;
                  if (Math.abs(var1 - var6) < 4) {
                     return var6;
                  }

                  if (Math.abs(var1 - var6 - var7) < 4) {
                     return var6 + var7;
                  }

                  if (Math.abs(var1 - var6 + var7) < 4) {
                     return var6 - var7;
                  }
               }
            }

            return var1;
         }
      }
   }

   static void start(Panel var0, int var1, boolean var2) {
      release();
      startX = rx = var0.mx - 188;
      startY = ry = var0.my - 177;
      if (var1 < 0) {
         mode = 3;
      } else {
         if (selected(var1) && var1 != 7) {
            sel = var1;
         } else {
            only(var1);
         }

         if (var1 != 7 && !Hud.part(var1).locked) {
            for (int var3 = 0; var3 < 15; var3++) {
               xs[var3] = Hud.pos(var3, true);
               ys[var3] = Hud.pos(var3, false);
            }

            mode = var2 ? 2 : 1;
            before = Hud.copy(Hud.parts());
         }
      }
   }

   static void motion(int var0, int var1) {
      rx = Math.clamp((long)var0, 0, 656);
      ry = Math.clamp((long)var1, 0, 369);
      if (mode == 3) {
         if (Math.abs(rx - startX) + Math.abs(ry - startY) >= 4) {
            int var5 = 0;

            for (int var6 = 0; var6 < 15; var6++) {
               if (var6 != 7
                  && Hud.part(var6).visible
                  && !Hud.part(var6).locked
                  && Hud.pos(var6, true) >= Math.min(startX, rx)
                  && Hud.pos(var6, true) <= Math.max(startX, rx)
                  && Hud.pos(var6, false) >= Math.min(startY, ry)
                  && Hud.pos(var6, false) <= Math.max(startY, ry)) {
                  var5 |= 1 << var6;
               }
            }

            if (var5 != 0) {
               group = var5;
               sel = Integer.numberOfTrailingZeros(var5);
            }
         }
      } else if (mode == 2) {
         int var4 = Math.round(200.0F * (rx - startX + ry - startY) / (1.36F * (Hud.widths[sel] + Hud.heights[sel])));
         each(false, var1x -> {
            if (var1x != 7) {
               Hud.part(var1x).scale = Math.clamp((long)(before[var1x].scale + var4), 50, 200);
            }
         });
      } else if (mode == 1) {
         int var2 = snapTo(sel, xs[sel] + rx - startX, true) - xs[sel];
         int var3 = snapTo(sel, ys[sel] + ry - startY, false) - ys[sel];
         each(false, var2x -> move(var2x, xs[var2x] + var2, ys[var2x] + var3));
      }
   }

   static void release() {
      if (before != null) {
         boolean var0 = false;

         for (int var1 = 0; var1 < 15; var1++) {
            var0 |= !before[var1].data().equals(Hud.part(var1).data());
         }

         if (var0) {
            remember(before);
         }
      }

      mode = 0;
      before = null;
   }

   static boolean drag(Wardrobe var0, class_11909 var1, double var2, double var4) {
      if (var0.tab == 8 && mode != 0) {
         Panel var6 = var0.p;
         var6.move(var1.comp_4798(), var1.comp_4799());
         motion(var6.mx - 188, var6.my - 177);
         var6.dirty = true;
         return true;
      } else {
         return CapeEditor.drag(var0, var1, var2, var4);
      }
   }

   static boolean up(Wardrobe var0, class_11909 var1) {
      if (var0.tab == 8 && mode != 0) {
         release();
         var0.p.dirty = true;
         return true;
      } else {
         return CapeEditor.up(var0, var1);
      }
   }

   static boolean scroll(Wardrobe var0, double var1, double var3, double var5, double var7) {
      if (ItemPage.scroll(var0, var7)) {
         return true;
      } else if (var0.tab != 8) {
         return Extras.scroll(var0, var1, var3, var5, var7);
      } else if (gallery) {
         if (var7 != 0.0) {
            HudShelf.scroll(var7 > 0.0 ? -1 : 1);
            var0.p.dirty = true;
         }

         return true;
      } else {
         var0.p.move(var1, var3);
         if (var7 != 0.0 && var0.p.over(188, 177, 656, 369)) {
            scale(var7 > 0.0 ? 5 : -5);
            var0.p.dirty = true;
         }

         return true;
      }
   }

   static boolean key(Wardrobe var0, class_11908 var1) {
      if (ItemPage.keyboard(var0, var1.comp_4795())) {
         return true;
      } else if (var0.tab != 8) {
         return Extras.key(var0, var1);
      } else if (gallery) {
         int var7 = var1.comp_4795();
         var0.p.dirty = true;
         if (var7 != 266 && var7 != 267 && var7 != 268 && var7 != 269) {
            return Extras.key(var0, var1);
         } else {
            HudShelf.scroll(switch (var7) {
               case 266 -> -3;
               case 267 -> 3;
               case 268 -> -100;
               default -> 100;
            });
            return true;
         }
      } else if (var1.comp_4795() == 256) {
         release();
         gallery = true;
         var0.p.dirty = true;
         return true;
      } else {
         int var2 = var1.comp_4795();
         int var3 = var1.comp_4797();
         int var4 = (var3 & 1) != 0 ? 8 : 1;
         var0.p.dirty = true;
         if ((var3 & 10) == 0) {
            if (var2 != Prefs.key && var2 != Prefs.quick) {
               switch (var2) {
                  case 45:
                  case 333:
                     scale(-5);
                     break;
                  case 61:
                  case 334:
                     scale(5);
                     break;
                  case 72:
                     toggle(false);
                     break;
                  case 76:
                     toggle(true);
                     break;
                  case 261:
                     edit(() -> each(false, var0x -> Hud.part(var0x).visible = false));
                     break;
                  case 262:
                     nudge(var4, 0);
                     break;
                  case 263:
                     nudge(-var4, 0);
                     break;
                  case 264:
                     nudge(0, var4);
                     break;
                  case 265:
                     nudge(0, -var4);
                     break;
                  default:
                     return Extras.key(var0, var1);
               }

               return true;
            } else {
               return Extras.key(var0, var1);
            }
         } else {
            switch (var2) {
               case 65:
                  int var5 = 0;

                  for (int var6 = 0; var6 < 15; var6++) {
                     if (Hud.part(var6).visible && !Hud.part(var6).locked && var6 != 7) {
                        var5 |= 1 << var6;
                     }
                  }

                  if (var5 != 0) {
                     group = var5;
                     sel = Integer.numberOfTrailingZeros(var5);
                  }
                  break;
               case 66:
               case 68:
               case 69:
               case 70:
               case 71:
               case 73:
               case 74:
               case 75:
               case 76:
               case 77:
               case 78:
               case 79:
               case 80:
               case 81:
               case 83:
               case 84:
               case 85:
               case 87:
               default:
                  return Extras.key(var0, var1);
               case 67:
               case 88:
                  clipboard = new Hud.Part(Hud.part(sel));
                  if (var2 == 88) {
                     edit(() -> each(false, var0x -> Hud.part(var0x).visible = false));
                  }
                  break;
               case 72:
                  toggleAll();
                  break;
               case 82:
                  reset();
                  break;
               case 86:
                  if (clipboard != null) {
                     edit(() -> each(false, var0x -> {
                        if (var0x != 7) {
                           Hud.Part var1x = new Hud.Part(clipboard);
                           var1x.locked = false;
                           var1x.visible = true;
                           Hud.parts()[var0x] = var1x;
                        }
                     }));
                  }
                  break;
               case 89:
                  history(true);
                  break;
               case 90:
                  history((var3 & 1) != 0);
            }

            return true;
         }
      }
   }

   static void page(Wardrobe var0) {
      if (gallery) {
         HudShelf.draw(var0.p);
      } else {
         HudView.page(var0.p);
      }
   }
}
