package dev.forzatzy.aurora;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Objects;
import java.util.UUID;
import javax.imageio.ImageIO;

final class PetSides {
   static final String[] options = new String[]{"Left", "Right"};
   static final BufferedImage[] icons = new BufferedImage[6];
   static UUID owner;
   static Path path;
   static int flags;

   static void load() {
      if (!Objects.equals(Purse.owner, owner)) {
         owner = Purse.owner;
         flags = 0;
         path = null;
         if (owner != null) {
            path = Coins.dir().resolve(owner + "-pet-sides.txt");

            try {
               if (Files.isRegularFile(path)) {
                  flags = Integer.parseInt(Files.readString(path).trim()) & 2113929728;
               }
            } catch (NumberFormatException | IOException var1) {
               Loadout.warning = "Could not load pet sides.";
            }
         }
      }
   }

   static boolean right(int var0) {
      load();
      return (flags & 1 << var0) != 0;
   }

   static int encoded(int var0) {
      return (var0 & 2113929728) == 0 ? Sets.encode(var0) : PetCodec.encode(var0, right(Integer.numberOfTrailingZeros(var0 & 2113929728)));
   }

   static void choose(Panel var0, int var1, int var2) {
      load();
      if (var2 == 1) {
         flags |= 1 << var1;
      } else {
         flags &= ~(1 << var1);
      }

      if (path != null) {
         try {
            Files.createDirectories(path.getParent());
            Path var3 = path.resolveSibling(path.getFileName() + ".tmp");
            Files.writeString(var3, Integer.toString(flags));
            Files.move(var3, path, StandardCopyOption.REPLACE_EXISTING);
         } catch (IOException var4) {
            Loadout.warning = "Pet moved, but the side could not be saved.";
         }
      }

      Link.updated();
      var0.dirty = true;
   }

   static void control(Panel var0, int var1) {
      var0.box(495, 424, 293, 76, 13, 794679);
      var0.text("Pet position", 508, 446, 14, 8709631, true);
      var0.endText(var1 < 28 && var1 != 9 ? "Walking" : "Flying", 773, 446, 13, 11914209);
      var0.segment(504, 456, 275, options, right(var1) ? 1 : 0, var2 -> choose(var0, var1, var2));
   }

   static BufferedImage icon(int var0) {
      int var1 = var0 - 25;
      if (icons[var1] == null) {
         try (InputStream var2 = PetSides.class.getResourceAsStream("/assets/jjth/companions/pet" + var1 + ".png")) {
            icons[var1] = ImageIO.read(Objects.requireNonNull(var2));
         } catch (IOException var7) {
            throw new UncheckedIOException(var7);
         }
      }

      return icons[var1];
   }

   static String[] names(String[] var0) {
      String[] var1 = Arrays.copyOf(var0, 31);
      System.arraycopy(Companion.names, 0, var1, 25, 6);
      return var1;
   }
}
