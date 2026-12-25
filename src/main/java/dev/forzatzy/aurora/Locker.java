package dev.forzatzy.aurora;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

final class Locker {
   static final String[] PRINTS = Sets.add(
      Sets.add(
         Sets.add(
            Sets.add(
               Sets.add(
                  Sets.add(
                     Sets.add(
                        Sets.add(
                           Sets.add(
                              Sets.add(
                                 Sets.add(
                                    Sets.add(
                                       Sets.add(
                                          Sets.add(
                                             Sets.add(
                                                Sets.add(
                                                   Sets.add(
                                                      Sets.add(
                                                         Sets.add(
                                                            Sets.add(
                                                               Sets.add(
                                                                  new String[]{
                                                                     "Blue Pulse",
                                                                     "Spellblade",
                                                                     "Ice Crest",
                                                                     "Runeblade",
                                                                     "Glyphs",
                                                                     "Sunweave",
                                                                     "Aether",
                                                                     "Solstice",
                                                                     "Moonrise",
                                                                     "Fire Drake",
                                                                     "Scarlet",
                                                                     "Redstone",
                                                                     "JJTH Frost",
                                                                     "Migrator",
                                                                     "Vanilla",
                                                                     "Pan",
                                                                     "Founder's",
                                                                     "Common",
                                                                     "Cherry Blossom",
                                                                     "15th Anniversary",
                                                                     "Purple Heart",
                                                                     "Follower's",
                                                                     "Progress Pride",
                                                                     "Snow Golem",
                                                                     "Aurora",
                                                                     "Hero",
                                                                     "Twisted",
                                                                     "Moonlight Trail",
                                                                     "Crafter",
                                                                     "Builder",
                                                                     "Zombie Horse",
                                                                     "Copper",
                                                                     "Mojang Office",
                                                                     "Home",
                                                                     "Menace",
                                                                     "Yearn",
                                                                     "MC Experience",
                                                                     "MCC 15th Year",
                                                                     "MINECON 2011",
                                                                     "MINECON 2012",
                                                                     "MINECON 2013",
                                                                     "MINECON 2015",
                                                                     "MINECON 2016",
                                                                     "Mojang Classic",
                                                                     "Mojang",
                                                                     "Mojang Studios",
                                                                     "Realms MapMaker",
                                                                     "Mojira Moderator",
                                                                     "Translator",
                                                                     "Cobalt",
                                                                     "Scrolls Champion",
                                                                     "Prismarine",
                                                                     "Turtle",
                                                                     "Bacon",
                                                                     "Millionth Customer",
                                                                     "dB",
                                                                     "Snowman",
                                                                     "Spade",
                                                                     "Birthday",
                                                                     "Valentine",
                                                                     "Oxeye",
                                                                     "Blueprint",
                                                                     "Test",
                                                                     "My image"
                                                                  },
                                                                  "ForzaTzy"
                                                               ),
                                                               "Sakura"
                                                            ),
                                                            "Ink Katana"
                                                         ),
                                                         "Sasuke"
                                                      ),
                                                      "Gojo"
                                                   ),
                                                   "Emerald Ascent"
                                                ),
                                                "Crimson Blade"
                                             ),
                                             "Inosuke"
                                          ),
                                          "Tanjiro"
                                       ),
                                       "Zenitsu"
                                    ),
                                    "Luffy"
                                 ),
                                 "Verdant Dream"
                              ),
                              "Violet Moon"
                           ),
                           "Yin Yang"
                        ),
                        "Frost Jian"
                     ),
                     "Azure Bloom"
                  ),
                  "Scarlet Bloom"
               ),
               "Phoenix Song"
            ),
            "Nine Spirits"
         ),
         "Starlit Chimes"
      ),
      "Galaxy Scythe"
   );
   static final String[] DANCES = Names.dances(new String[]{"Wave", "Dance", "Dab", "Cheer", "Salute", "Float", "Bow", "Shuffle"});
   static final int CUSTOM = 63;
   static final int CAPE = 0;
   static final int STYLE = 1;
   static final int SPEED = 2;
   static final int EMOTE = 3;
   static final int SWAY = 4;
   static final int SHINE = 5;
   static final int[] MAX = Sets.limits(Names.max(new int[]{63, 3, 20, 7, 100, 100}));
   static final String[] KEYS = new String[]{"cape", "effect", "speed", "emote", "wave", "light"};
   final int[][] slots = new int[][]{initial(2), initial(9), initial(13)};
   int slot = 0;
   int quality = 1;
   boolean error;
   boolean redeemed;
   boolean reduce;
   boolean showOthers = true;
   boolean share = true;
   private final Path file;

   static int[] initial(int var0) {
      return new int[]{var0, 2, 10, -1, 60, 75};
   }

   Locker(Path var1) {
      this.file = var1;
      if (Files.exists(var1)) {
         try (InputStream var2 = Files.newInputStream(var1)) {
            Properties var3 = new Properties();
            var3.load(var2);
            this.slot = Math.clamp((long)Integer.parseInt(var3.getProperty("selected", "0")), 0, 2);
            this.quality = Math.clamp((long)Integer.parseInt(var3.getProperty("quality", "1")), 0, 2);
            this.redeemed = Boolean.parseBoolean(var3.getProperty("redeemed"));
            this.reduce = Boolean.parseBoolean(var3.getProperty("reduce"));
            this.share = Boolean.parseBoolean(AutoSharing.value(var3, "share", "true"));
            this.showOthers = Boolean.parseBoolean(AutoSharing.value(var3, "others", "true"));

            for (int var4 = 0; var4 < this.slots.length; var4++) {
               for (int var5 = 0; var5 < KEYS.length; var5++) {
                  if (var5 != 3) {
                     int var6 = Integer.parseInt(var3.getProperty(var4 + "." + KEYS[var5], this.slots[var4][var5] + ""));
                     if (valid(var5, var6)) {
                        this.slots[var4][var5] = var6;
                     }
                  }
               }
            }
         } catch (Exception var9) {
            this.error = true;
         }
      }
   }

   static boolean valid(int var0, int var1) {
      return var1 <= MAX[var0] && var1 >= (var0 != 0 && var0 != 3 ? (var0 == 2 ? 3 : 0) : -1);
   }

   static boolean custom(int[] var0) {
      return var0[0] == 63;
   }

   int[] look() {
      return this.slots[this.slot];
   }

   int[] wearable(){int[] orig=look();if(Market.has(Market.cape(orig[0])))return orig;int[] v=orig.clone();v[0]=-1;return v;}
   int get(int var1) { if(var1==0)return wearable()[0];
      return this.look()[var1];
   }

   void stop() {
      this.look()[3] = -1;
   }

   void set(int var1, int var2) {
      if (!valid(var1, var2)) {
         throw new IllegalArgumentException();
      } else {
         this.look()[var1] = var2;
      }
   }

   void pick(int var1) {
      this.set(0, var1);
      this.save();
   }

   void cycle(int var1) {
      this.stop();
      this.slot = Math.floorMod(this.slot + var1, this.slots.length);
      this.save();
   }

   void save() {
      try {
         Properties var1 = new Properties();
         AutoSharing.mark(var1);
         var1.setProperty("selected", this.slot + "");
         var1.setProperty("redeemed", this.redeemed + "");
         var1.setProperty("quality", this.quality + "");
         var1.setProperty("reduce", this.reduce + "");
         var1.setProperty("share", this.share + "");
         var1.setProperty("others", this.showOthers + "");

         for (int var2 = 0; var2 < this.slots.length; var2++) {
            for (int var3 = 0; var3 < KEYS.length; var3++) {
               if (var3 != 3) {
                  var1.setProperty(var2 + "." + KEYS[var3], this.slots[var2][var3] + "");
               }
            }
         }

         Files.createDirectories(this.file.getParent());
         Path var15 = Files.createTempFile(this.file.getParent(), "aurora", ".tmp");

         try {
            try (OutputStream var16 = Files.newOutputStream(var15)) {
               var1.store(var16, "Aurora 5");
            }

            Files.move(var15, this.file, StandardCopyOption.REPLACE_EXISTING);
            this.error = false;
         } finally {
            Files.deleteIfExists(var15);
         }
      } catch (IOException var14) {
         this.error = true;
      }
   }
}
