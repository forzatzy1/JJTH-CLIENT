package dev.forzatzy.aurora;

import java.lang.System.Logger.Level;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

final class Widgets {
   static final String[] ids = "Armor Battery Biome BlockAbove PlaceCount CCounter Clock Combo Cps CustomImage CustomText Day DigitalClock Direction EntityCounter Facing Fps InGameTime Inventory ItemCounter Lore ItemTracker Keystrokes Lyrics Media Memory MouseStrokes Ping PlayTime PlayerHead PlayerPreview Position PotionEffects Reach ResourcePack Saturation ServerAddress Shader Shape SocialStats Speed Tps Weather"
      .split(" ");
   static final String[] names = "Armor Status|Battery|Biome|Block Above|Block Place Count|C Counter|Clock|Combo|CPS|Custom Image|Custom Text|Day|Digital Clock|Direction|Entity Counter|Facing|FPS|In Game Time|Inventory|Item Counter|Item Lore|Item Tracker|Keystrokes|Lyrics|Media Player|Memory|Mouse Strokes|Ping|Play Time|Player Head|Player Preview|Position|Potion Effects|Reach|Resource Pack|Saturation|Server Address|Shaders|Shape|Social Media Stats|Speed|TPS|Weather"
      .split("[|]");
   static final int n = ids.length;
   static final Map<String, Integer> byName = new HashMap<>();
   static final Widgets.Slot[] slots;
   static final boolean[] active;
   static String message;
   static int available;
   static int enabled;
   static long loaded;
   private static long visible;
   private static long refresh;
   static final boolean[] filtered;

   static void diagnostic(Throwable var0) {
      System.getLogger("JJTH").log(Level.WARNING, "HUD action failed", var0);
      message = "HUD unavailable. Check the game log.";
   }

   static void open() {
      Arrays.fill(slots, null);
      Arrays.fill(active, false);
      message = "";
      loaded = System.nanoTime();

      try {
         EvergreenBridge.connect();
      } catch (RuntimeException | LinkageError var1) {
         diagnostic(var1);
      }

      LiveLayout.bind();
      count();
      if (available == 0) {
         message = "No HUDs loaded. Check Fabric API, Kotlin and PolyCompose.";
      }
   }

   static void sample() {
      long var0 = System.nanoTime();
      if (var0 >= refresh) {
         refresh = var0 + 500000000L;

         try {
            visible = EvergreenBridge.visible();
         } catch (RuntimeException | LinkageError var3) {
            visible = 0L;
            refresh = var0 + 10000000000L;
         }
      }
   }

   static boolean shows(int var0) {
      return (visible & 1L << var0) != 0L;
   }

   static boolean duplicates(int var0) {
      return switch (var0) {
         case 9 -> shows(8);
         case 10 -> shows(22);
         case 11 -> shows(31);
         case 12 -> shows(40);
         case 13 -> shows(15);
         case 14 -> shows(28);
         default -> false;
      };
   }

   static boolean[] performance(boolean[] var0) {
      filtered[0] = var0[0] && !shows(12);
      filtered[1] = var0[1] && !shows(27);
      filtered[2] = var0[2] && !shows(16);
      return filtered;
   }

   static void count() {
      refresh = 0L;
      available = 0;
      enabled = 0;

      for (int var0 = 0; var0 < n; var0++) {
         if (slots[var0] != null) {
            try {
               active[var0] = slots[var0].enabled();
               available++;
               if (active[var0]) {
                  enabled++;
               }
            } catch (RuntimeException | LinkageError var2) {
               active[var0] = false;
               slots[var0] = null;
               diagnostic(var2);
            }
         }
      }
   }

   static void toggle(int var0) {
      if (slots[var0] == null) {
         open();
         if (slots[var0] == null) {
            if (available != 0) {
               message = names[var0] + " is unavailable on this device.";
            }

            return;
         }
      }

      message = "";

      try {
         slots[var0].set(!active[var0]);
      } catch (RuntimeException | LinkageError var2) {
         diagnostic(var2);
      }

      count();
   }

   static {
      for (int var0 = 0; var0 < n; var0++) {
         byName.put(ids[var0] + "Hud", var0);
      }

      slots = new Widgets.Slot[n];
      active = new boolean[n];
      message = "";
      filtered = new boolean[3];
   }

   interface Slot {
      boolean enabled();

      void set(boolean var1);

      int instances();
   }
}
