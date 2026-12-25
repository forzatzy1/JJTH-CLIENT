package dev.forzatzy.aurora;

import java.util.ArrayList;
import java.util.Collection;
import java.util.UUID;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStopped;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents.StartTracking;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents.StopTracking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.Disconnect;
import net.minecraft.class_2960;
import net.minecraft.class_3222;
import net.minecraft.class_8710;
import net.minecraft.class_9129;
import net.minecraft.class_9139;
import net.minecraft.class_8710.class_9154;

public final class Relay implements ModInitializer {
   private final Sharing<class_3222> sharing = new Sharing<>(new Sharing.View<class_3222>() {
      public UUID id(class_3222 var1) {
         return var1.method_5667();
      }

      public boolean supports(class_3222 var1) {
         return ServerPlayNetworking.canSend(var1, Relay.Share.TYPE);
      }

      public Collection<class_3222> viewers(class_3222 var1) {
         return PlayerLookup.tracking(var1);
      }

      public Collection<class_3222> visible(class_3222 var1) {
         ArrayList var2 = new ArrayList();

         for (class_3222 var4 : var1.method_51469().method_18456()) {
            if (var1 != var4 && this.viewers(var4).contains(var1)) {
               var2.add(var4);
            }
         }

         return var2;
      }

      public void send(class_3222 var1, UUID var2, byte[] var3) {
         ServerPlayNetworking.send(var1, new Relay.Share(var2, var3));
      }
   });

   public void onInitialize() {
      Coins.register();
      PayloadTypeRegistry.playC2S().register(Relay.Upload.TYPE, Relay.Upload.CODEC);
      PayloadTypeRegistry.playS2C().register(Relay.Share.TYPE, Relay.Share.CODEC);
      ServerPlayNetworking.registerGlobalReceiver(Relay.Upload.TYPE, (var1, var2) -> this.sharing.upload(var2.player(), var1.data, System.nanoTime()));
      EntityTrackingEvents.START_TRACKING.register((StartTracking)(var1, var2) -> {
         if (var1 instanceof class_3222 var3) {
            this.sharing.start(var3, var2);
         }
      });
      EntityTrackingEvents.STOP_TRACKING.register((StopTracking)(var1, var2) -> {
         if (var1 instanceof class_3222 var3) {
            this.sharing.stop(var3, var2);
         }
      });
      ServerPlayConnectionEvents.DISCONNECT.register((Disconnect)(var1, var2) -> this.sharing.left(var1.field_14140));
      ServerLifecycleEvents.SERVER_STOPPED.register((ServerStopped)var1 -> this.sharing.clear());
   }

   record Share(UUID who, byte[] data) implements class_8710 {
      static final class_9154<Relay.Share> TYPE = new class_9154(class_2960.method_60655("jjth", "show_v6"));
      static final class_9139<class_9129, Relay.Share> CODEC = class_9139.method_56438((var0, var1) -> {
         var1.method_10797(var0.who);
         var1.method_10813(var0.data);
      }, var0 -> new Relay.Share(var0.method_10790(), var0.method_10803(Wire.limit(Outfit.MAX))));

      public class_9154<Relay.Share> method_56479() {
         return TYPE;
      }
   }

   record Upload(byte[] data) implements class_8710 {
      static final class_9154<Relay.Upload> TYPE = new class_9154(class_2960.method_60655("jjth", "wear_v6"));
      static final class_9139<class_9129, Relay.Upload> CODEC = class_9139.method_56438(
         (var0, var1) -> var1.method_10813(var0.data), var0 -> new Relay.Upload(var0.method_10803(Wire.limit(Outfit.MAX)))
      );

      public class_9154<Relay.Upload> method_56479() {
         return TYPE;
      }
   }
}
