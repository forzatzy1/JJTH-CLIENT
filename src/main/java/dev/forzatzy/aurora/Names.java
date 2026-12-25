package dev.forzatzy.aurora;

import java.util.Arrays;

final class Names {
   static final String[] names = new String[]{
      "Sampeah",
      "Double Wave",
      "GG Clap",
      "Big Hug",
      "Who Me",
      "Mace Slam",
      "Dodge This",
      "Sky Kick",
      "Shadow Box",
      "Victory Rush",
      "Ice Shuffle",
      "Robot Lock",
      "Star Roll",
      "Cloud Float",
      "Frost Flip"
   };

   static String[] dances(String[] var0) {
      String[] var1 = Arrays.copyOf(var0, 43);
      System.arraycopy(names, 0, var1, 8, 15);
      var1[23] = "Want A Cat?";
      var1[24] = "Blade Challenge";
      var1[25] = "Cat Cuddle";
      var1[26] = "Cozy Gaming";
      var1[27] = "Doomscrollin'";
      var1[28] = "Flippin' Fancy";
      var1[29] = "Flustered";
      var1[30] = "Guitar Shred";
      var1[31] = "Jumpscare!!";
      var1[32] = "Kick Ups";
      var1[33] = "Web Hangin'";
      var1[34] = "Heads Or Tails";
      var1[35] = "Sparkle Reveal";
      var1[36] = "Broomstick Flight";
      var1[37] = "Blade Drag";
      var1[38] = "Scout Kneel";
      var1[39] = "Howlin'";
      var1[40] = "Bookworm";
      var1[41] = "Anime Furious";
      var1[42] = "Bow Down";
      return var1;
   }

   static int[] max(int[] var0) {
      var0[3] = 42;
      return var0;
   }
}
