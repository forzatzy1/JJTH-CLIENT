package dev.forzatzy.aurora;

import net.minecraft.class_310;

final class SharingPanel {
   static void draw(Wardrobe var0) {
      Panel var1 = var0.p;
      Locker var2 = Aurora.locker;
      var0.heading("MULTIPLAYER", 191, 142);
      var1.card(188, 166, 1000, 274);
      var0.row(215, 212, "Share my look", "Share capes, pets, effects and emotes with nearby JJTH players.", var2.share, () -> {
         var2.share = !var2.share;
         Link.updated();
         var2.save();
         var0.p.dirty = true;
         if (!var2.share && !Link.fabric()) {
            Community.stop();
         }
      });
      var0.separator(214, 257, 947);
      var0.row(215, 302, "Show other players", "See JJTH looks, pets and emotes across your full player render distance.", var2.showOthers, () -> {
         var2.showOthers = !var2.showOthers;
         var2.save();
         var0.p.dirty = true;
      });
      var0.separator(214, 347, 947);
      var0.row(215, 392, "Online sync", "Looks v2 shares temporary IDs and encrypted outfits. Both players need this version.", Prefs.online, () -> {
         Prefs.online = !Prefs.online;
         Prefs.save();
         var0.p.dirty = true;
         if (!Prefs.online) {
            Community.stop();
         }
      });
      var0.heading("PREVIEW & GAMEPLAY", 191, 475);
      var1.card(188, 497, 1000, 82);
      var0.row(215, 537, "Reduced motion", "Keep capes still on your screen. Your saved animation stays unchanged.", var2.reduce, () -> {
         var2.reduce = !var2.reduce;
         var2.save();
         var0.p.dirty = true;
      });
      var1.card(188, 600, 1000, 92);
      var1.text("Connection", 215, 626, 18, 15987199, true);
      class_310 var3 = class_310.method_1551();
      String var4;
      if (var3.method_1542()) {
         var4 = "Singleplayer   •   Open to LAN to share with friends running JJTH.";
      } else if (Link.fabric()) {
         var4 = Link.shared() ? "Connected through Minecraft   •   Direct JJTH sharing" : "Connecting through Minecraft…";
      } else if (!Prefs.online) {
         var4 = "Local only   •   Turn on Online sync on both computers to share on this server.";
      } else if (!var2.showOthers && !var2.share) {
         var4 = "Sharing paused   •   Both player switches are off.";
      } else {
         var4 = Community.message().isEmpty() ? "Connecting to JJTH…" : Community.message();
      }

      var1.label(var4, 215, 662, 16, Link.shared() ? 8578748 : 12953599, false, 0, 932);
   }
}
