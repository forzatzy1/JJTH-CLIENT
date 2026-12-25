package dev.forzatzy.aurora;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_2960;
import net.minecraft.class_3222;
import net.minecraft.class_8710;
import net.minecraft.class_9129;
import net.minecraft.class_9139;
import net.minecraft.class_8710.class_9154;

final class Coins {
   static final Map<UUID, Long> requests = Collections.synchronizedMap(new LinkedHashMap<UUID, Long>() {
      @Override
      protected boolean removeEldestEntry(Entry<UUID, Long> var1) {
         return this.size() > 2048;
      }
   });

   static Path dir() {
      return FabricLoader.getInstance().getConfigDir().resolve("jjth");
   }

   static void register() {
      PayloadTypeRegistry.playC2S().register(Coins.Request.ID, Coins.Request.CODEC);
      PayloadTypeRegistry.playS2C().register(Coins.Reply.ID, Coins.Reply.CODEC);
      ServerPlayNetworking.registerGlobalReceiver(Coins.Request.ID, (var0, var1) -> {
         class_3222 var2 = var1.player();
         if (ServerPlayNetworking.canSend(var2, Coins.Reply.ID)) {
            UUID var3 = var2.method_5667();
            String[] var4 = var0.text.split(":", 2);
            if (var4.length == 2 && var4[0].matches("[0-9]{1,18}")) {
               long var5 = System.currentTimeMillis();
               long var7 = requests.getOrDefault(var3, var5 - 1600L);
               boolean var9 = var7 > var5;
               if (!var9) {
                  requests.put(var3, Math.max(var5 - 1600L, var7) + 170L);
               }

               String var10 = var9 ? "busy" : Bank.transact(dir(), var3, var4[1], false);
               ServerPlayNetworking.send(var2, new Coins.Reply(var4[0] + ":" + var10));
            }
         }
      });
   }

   record Reply(String text) implements class_8710 {
      static final class_9154<Coins.Reply> ID = new class_9154(class_2960.method_60655("jjth", "wallet_reply_v1"));
      static final class_9139<class_9129, Coins.Reply> CODEC = class_9139.method_56438(
         (var0, var1) -> var1.method_10813(var0.text.getBytes(StandardCharsets.US_ASCII)),
         var0 -> new Coins.Reply(new String(var0.method_10803(112), StandardCharsets.US_ASCII))
      );

      public class_9154<Coins.Reply> method_56479() {
         return ID;
      }
   }

   record Request(String text) implements class_8710 {
      static final class_9154<Coins.Request> ID = new class_9154(class_2960.method_60655("jjth", "wallet_request_v1"));
      static final class_9139<class_9129, Coins.Request> CODEC = class_9139.method_56438(
         (var0, var1) -> var1.method_10813(var0.text.getBytes(StandardCharsets.US_ASCII)),
         var0 -> new Coins.Request(new String(var0.method_10803(112), StandardCharsets.US_ASCII))
      );

      public class_9154<Coins.Request> method_56479() {
         return ID;
      }
   }
}
