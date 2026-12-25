package dev.forzatzy.aurora;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Objects;
import java.util.Properties;
import java.util.UUID;
import net.minecraft.class_10055;
import net.minecraft.class_310;

final class Loadout {
   static final int SHIELD = Integer.MIN_VALUE;
   private static UUID owner;
   private static boolean server;
   private static boolean needsInitial;
   private static int layers;
   private static int shields;
   private static Path file;
   private static final int[] skins = new int[]{64, 64, 64};
   static String warning = "";

   private static void sync() {
      if (Objects.equals(owner, Purse.owner) && server == Purse.server) {
         if (needsInitial && Purse.ready) {
            layers = Retired.clean(Sets.persisted(Purse.active < 0 ? 0 : Styles.bits(Purse.active)));
            needsInitial = false;
         }
      } else {
         owner = Purse.owner;
         server = Purse.server;
         file = null;
         Arrays.fill(skins, 64);
         shields = 0;
         layers = Retired.clean(Sets.persisted(0));
         needsInitial = !Purse.ready;
         warning = "";
         if (owner != null) {
            file = Coins.dir().resolve("outfit-" + owner + (server ? "-server" : "") + ".properties");
            int var0 = Purse.equipped();
            layers = Retired.clean(Sets.persisted(var0 < 0 ? 0 : Styles.bits(var0)));

            try {
               if (Files.isRegularFile(file)) {
                  Properties var1 = new Properties();

                  try (InputStream var2 = Files.newInputStream(file)) {
                     var1.load(var2);
                  }

                  int var8 = Integer.parseInt(var1.getProperty("effects", "0"));
                  if (var8 >= 0
                     && var8 <= Integer.MAX_VALUE
                     && Styles.count(var8 & 260096) <= 1
                     && Styles.count(var8 & 263424) <= 1
                     && Styles.count(var8 & 252) <= 1) {
                     layers = Retired.clean(Sets.persisted(var8));
                     needsInitial = false;
                  }

                  shields = Integer.parseInt(var1.getProperty("shields", "0")) & 7;

                  for (int var3 = 0; var3 < 3; var3++) {
                     int var4 = Integer.parseInt(var1.getProperty("skin" + var3, "64"));
                     if (var4 >= 64 && var4 <= 84) {
                        skins[var3] = var4;
                     }
                  }
               }
            } catch (Exception var7) {
               warning = "Could not read your previous outfit.";
            }
         }
      }
   }

   private static void save() {
      if (file != null) {
         try {
            Files.createDirectories(file.getParent());
            Path var0 = file.resolveSibling(file.getFileName() + ".tmp");
            Files.writeString(var0, "effects=" + layers + "\nshields=" + shields + "\nskin0=" + skins[0] + "\nskin1=" + skins[1] + "\nskin2=" + skins[2] + "\n");
            Files.move(var0, file, StandardCopyOption.REPLACE_EXISTING);
            warning = "";
         } catch (IOException var1) {
            warning = "Outfit changed but could not be saved.";
         }

         Link.updated();
      }
   }

   static int mask() {
      sync();
      return ((shields & 1 << Aurora.locker.slot) == 0 || !Market.has(Market.shield(skins[Aurora.locker.slot])) ? 0 : Integer.MIN_VALUE) | (Purse.ready ? Styles.visible(layers, Purse.owned) : 0);
   }

   static int encoded() {
      return PetSides.encoded(mask() & 2147483647);
   }

   static int shieldId() {
      return (mask() & -2147483648) != 0 && Market.has(Market.shield(skins[Aurora.locker.slot])) ? skins[Aurora.locker.slot] : -1;
   }

   static void shield(int var0) {
      sync();
      if (owner != null) {
         int var1 = Aurora.locker.slot;
         if (var0 == -1) {
            shields &= ~(1 << var1);
         } else if (var0 >= 64 && var0 <= 84) {
            skins[var1] = var0;
            shields |= 1 << var1;
         }

         save();
      }
   }

   static void receipt(String var0) {
      sync();
      if ((var0.equals("bought") || var0.equals("equipped")) && Purse.active >= 0 && Purse.active < 39 && Purse.has(Purse.active)) {
         layers = Sets.with(layers, Purse.active);
         Festival.accepted(Purse.active);
         save();
      }
   }

   static void select(int var0) {
      if (!Purse.busy && Purse.ready && Purse.owner != null) {
         if (Styles.active(mask(), var0)) {
            layers = layers & ~Styles.bits(var0);
            save();
            Purse.message = Effects.NAMES[var0] + " removed.";
         } else {
            Purse.send((Purse.has(var0) ? "wear " : "buy ") + var0);
         }
      }
   }

   static int visible(class_10055 var0) {
      if (!Gallery.preview(var0)) {
         return Retired.clean(Sets.decode(Link.effect(var0)));
      } else {
         int var1 = mask();
         if (class_310.method_1551().field_1755 instanceof Wardrobe var2) {
            if (var2.plain) {
               return Retired.clean(0);
            }

            if (var2.tab == 7 && Shop.tryOn) {
               var1 = Sets.with(var1, Extras.selected);
            }
         }

         return Retired.clean(var1);
      }
   }
}
