package dev.forzatzy.aurora;

import java.util.Locale;
import java.util.UUID;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.class_310;

final class Purse {
   static int balance;
   static int owned;
   static int active = -1;
   static UUID owner;
   static boolean server;
   static boolean ready;
   static boolean busy;
   static long seq = System.currentTimeMillis();
   static long deadline;
   static String message = "";

   static class_310 mc() {
      return class_310.method_1551();
   }

   static void register() {
      ClientPlayNetworking.registerGlobalReceiver(Coins.Reply.ID, (var0, var1) -> {if(server)response(var0.text());});
   }

   static void reset() {
      Market.reset();owner = null;
      seq++;
      server = false;
      busy = false;
      ready = false;
      message = "";
      owned = 0;
      WalletBits.high = 0;
      balance = 0;
      active = -1;
   }

   static void tick() {
      class_310 var0 = mc();
      if (var0.field_1724 != null && var0.field_1687 != null && var0.method_1562() != null) {
         UUID var1=var0.method_1548().method_44717(); if(var1==null)var1=var0.field_1724.method_5667();
         boolean var2 = false;
         if (!var1.equals(owner) || server != var2) {
            reset();
            owner = var1;
            server = var2;
            Prefs.load(var1);
            send("sync");
         }

         Market.poll();if (busy && System.currentTimeMillis() > deadline) {
            busy = false;
            ready = false;
            message = "No reply. Click Sync to check your balance.";
            dirty();
         }
      }
   }

   static void dirty() {
      if (mc().field_1755 instanceof Wardrobe var0) {
         var0.p.dirty = true;
      }
   }

   static int equipped() {
      return ready ? active : -1;
   }

   static boolean has(int var0) {
      return WalletBits.has(var0);
   }

   static String price() {
      return ready ? String.format(Locale.US, "%,d", balance) : "—";
   }

   static void send(String var0) {
      if (owner != null && !busy) {
         if (!ready && !var0.equals("sync")) {
            message = "Sync your wallet first.";
            dirty();
         } else if(var0.startsWith("redeem ")&&Rewards.team(var0.substring(7))){Market.redeem(var0.substring(7));} else if (var0.startsWith("redeem ") && !Bank.accepts(var0.substring(7))) {
            message = "Invalid or retired JJTH code.";
            dirty();
         } else {
            seq++;
            busy = true;
            deadline = System.currentTimeMillis() + 6500L;
            message = "Updating balance…";
            dirty();
            if (server) {
               try {
                  ClientPlayNetworking.send(new Coins.Request(seq + ":" + var0));
               } catch (Exception var2) {
                  response(seq + ":error");
               }
            } else {
               response(seq + ":" + Bank.transact(Coins.dir(), owner, var0, Aurora.locker.redeemed));
            }
         }
      }
   }

   static void response(String var0) {
      String var1 = seq + ":";
      if (busy && var0.startsWith(var1)) {
         busy = false;
         String var2 = var0.substring(var1.length());
         if (var2.equals("busy")) {
            message = "Please wait a moment and try again.";
            dirty();
         } else if (!var2.matches(
            "(ok|credited|bonus|full|used|bought|equipped|off|invalid|poor|locked) [0-9]{1,9} ([0-9]{1,11}|[0-4][0-9]{11}|5[0-3][0-9]{10}|54[0-8][0-9]{9}|549[0-6][0-9]{8}|5497[0-4][0-9]{7}|54975[0-4][0-9]{6}|549755[0-7][0-9]{5}|5497558[0-0][0-9]{4}|54975581[0-2][0-9]{3}|549755813[0-7][0-9]{2}|5497558138[0-7][0-9]{1}|54975581388[0-6][0-9]{0}|549755813887) (-1|[0-9]|[12][0-9]|3[0-8])"
         )) {
            ready = false;
            message = "Could not update wallet. Click Sync to retry.";
            dirty();
         } else {
            String[] var3 = var2.split(" ");
            balance = Integer.parseInt(var3[1]);
            owned = WalletBits.parse(var3[2]);
            active = Integer.parseInt(var3[3]);
            ready = true;Market.refresh();
            String var10000 = var3[0];
            Loadout.receipt(var3[0]);
            String var4 = var10000;

            message = switch (var4) {
               case "bonus" -> "+100,000,000 coins added. Balance " + price() + " coins.";
               case "full" -> "Balance limit reached. Your code is still unused.";
               case "credited" -> "+100 coins added. Balance " + price() + " coins.";
               case "used" -> "This code has already been redeemed.";
               case "poor" -> "You need 100 coins. Redeem a code in Extra.";
               case "bought" -> "Purchased and equipped. 100 coins spent.";
               case "equipped" -> "Particle equipped.";
               case "off" -> "Particles turned off.";
               case "ok" -> "Wallet synced.";
               default -> "Check your code and try again.";
            };
            dirty();
         }
      }
   }
}
