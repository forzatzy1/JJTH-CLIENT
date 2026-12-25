package dev.forzatzy.aurora;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Disconnect;
import net.minecraft.class_10055;
import net.minecraft.class_1297;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_746;

public final class Link implements ClientModInitializer {
   private static final Map<UUID, Link.Peer> others = new HashMap<>();
   private static final int[] hidden = Locker.initial(-1);
   private static byte[] sent;
   private static byte[] confirmed;
   private static long sentAt;
   private static boolean fabric;
   private static UUID local;
   public static boolean marked(UUID id){return id!=null&&(id.equals(local)?Aurora.locker.share:Aurora.locker.showOthers&&others.containsKey(id));}
   private static class_638 world;
   private static Link.Snapshot cached;

   static UUID who(class_10055 var0) {
      class_638 var1 = class_310.method_1551().field_1687;
      class_1297 var2 = var1 == null ? null : var1.method_8469(var0.field_53528);
      return var2 == null ? null : var2.method_5667();
   }

   static Link.Peer peer(class_10055 var0) {
      return Aurora.locker.showOthers && !others.isEmpty() ? others.get(who(var0)) : null;
   }

   static int effect(class_10055 var0) {
      class_746 var1 = class_310.method_1551().field_1724;
      if (var1 != null && !var0.field_53333 && !var0.field_53542) {
         if (var0.field_53528 == var1.method_5628()) {
            return Loadout.encoded();
         } else {
            Link.Peer var2 = peer(var0);
            return var2 == null ? -1 : var2.particle();
         }
      } else {
         return -1;
      }
   }

   static void drop(UUID var0) {
      if (others.remove(var0) != null) {
         ClothArt.release(var0);
      }
   }

   static void receive(UUID var0, byte[] var1, long var2) {
      if (var0 != null && !var0.equals(local)) {
         Outfit var4 = Wire.validate(var1);
         if (var4 != null && Wire.visible(var1)) {
            Link.Peer var5 = others.get(var0);
            if (var5 != null) {
               boolean var6 = Arrays.equals(var5.outfit.rgb(), var4.rgb());
               if (!var6) {
                  ClothArt.release(var0);
               } else if (Festival.comparable(var5.outfit.play(), var5.began(), var1, var2) == var4.play()
                  && Arrays.equals(var5.outfit.look(), var4.look())
                  && var5.particle() == Wire.effect(var1)) {
                  return;
               }
            }

            boolean var11 = var5 != null
               && Festival.comparable(var5.outfit.play(), var5.began(), var1, var2) == var4.play()
               && var5.outfit.look()[3] == var4.look()[3];
            long var7 = Wire.ticks(var1) * 50L + Math.clamp(var2, 0L, 10000L);
            long var9 = var11 ? var5.began : System.nanoTime() - var7 * 1000000L;
            others.put(var0, new Link.Peer(var4, var9, Wire.effect(var1)));
         } else {
            drop(var0);
         }
      }
   }

   static Link.Snapshot snapshot() {
      boolean var0 = Aurora.locker.share;
      int[] var1 = var0 ? Aurora.locker.wearable() : hidden;
      int var2 = var0 ? Festival.sequence(Aurora.playId()) : 0;
      int var3 = var0 ? Loadout.encoded() : -1;
      byte[] var4 = Locker.custom(var1) ? ClothArt.own() : null;
      if (cached == null
         || cached.sharing != var0
         || cached.particle != var3
         || cached.outfit.play() != var2
         || cached.outfit.rgb() != var4
         || !Arrays.equals(cached.outfit.look(), var1)) {
         cached = new Link.Snapshot(new Outfit((int[])var1.clone(), var4, var2), var3, var0);
      }

      return cached;
   }

   static void updated() {
      cached = null;
      sent = null;
   }

   static boolean shared() {
      return fabric ? confirmed != null : Community.connected();
   }

   static boolean fabric() {
      return fabric;
   }

   static int count() {
      return others.size();
   }

   static void clear() {
      for (UUID var1 : List.copyOf(others.keySet())) {
         drop(var1);
      }

      cached = null;
      confirmed = null;
      sent = null;
      sentAt = 0L;
   }

   private static void reset() {
      Community.stop();
      clear();
      fabric = false;
      local = null;
      world = null;
      EmoteCamera.leave();
      Purse.reset();
   }

   public void onInitializeClient() {
      Purse.register();
      ClientPlayNetworking.registerGlobalReceiver(Relay.Share.TYPE, (var0, var1) -> {
         if (fabric) {
            if (var0.who().equals(var1.player().method_5667())) {
               if (Arrays.equals(sent, var0.data())) {
                  confirmed = sent;
               }
            } else {
               receive(var0.who(), var0.data(), 0L);
            }
         }
      });
      ClientPlayConnectionEvents.DISCONNECT.register((Disconnect)(var0, var1) -> reset());
      ClientTickEvents.END_CLIENT_TICK.register(Link::tick);
   }

   static void tick(class_310 var0) {
      DesktopBrand.tick();
      Purse.tick();
      if (var0.field_1724 != null && var0.field_1687 != null && var0.method_1562() != null) {
         UUID var1 = var0.field_1724.method_5667();
         boolean var2 = ClientPlayNetworking.canSend(Relay.Upload.TYPE);
         if (!var1.equals(local) || var2 != fabric || world != var0.field_1687) {
            Community.stop();
            clear();
            local = var1;
            world = var0.field_1687;
            fabric = var2;
         }

         boolean var3 = var0.field_1755 instanceof Wardrobe;
         boolean var4 = var3 && ((Wardrobe)var0.field_1755).emote >= 0;
         if (!var4) {
            EmoteCamera.observe(Aurora.active());
         }

         Link.Snapshot var5 = cached;
         Link.Snapshot var6 = var4 && Aurora.locker.share ? cached : snapshot();
         if (!fabric) {
            if (!var0.method_1542()) {
               Community.tick(var0, var1, var6);
            }
         } else if (var6 != null) {
            long var7 = System.nanoTime();
            if (var6 != var5) {
               sent = null;
            }

            if (var7 - sentAt >= 170000000L || sentAt == 0L) {
               if (sent == null || sent != confirmed && var7 - sentAt >= 1400000000L) {
                  sent = var6.packet();
                  sentAt = var7;
                  ClientPlayNetworking.send(new Relay.Upload(sent));
               }
            }
         }
      } else {
         if (local != null) {
            reset();
         }
      }
   }

   static int peerSequence(class_10055 var0) {
      Link.Peer var1 = peer(var0);
      return var1 == null ? -1 : var1.outfit().play();
   }

   record Peer(Outfit outfit, long began, int particle) {
   }

   record Snapshot(Outfit outfit, int particle, boolean sharing) {
      byte[] packet() {
         return Wire.encode(this.outfit, this.particle, this.outfit.look()[3] < 0 ? 0 : (int)(Aurora.elapsed() * 20.0F), this.sharing);
      }
   }
}
