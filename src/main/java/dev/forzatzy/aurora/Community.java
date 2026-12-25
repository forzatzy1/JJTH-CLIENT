package dev.forzatzy.aurora;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import net.minecraft.class_1297;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_642;

final class Community {
   private static Community.Session current;
   private static final long START = System.nanoTime();
   private static String status = "";

   static long now() {
      return 30000L + (System.nanoTime() - START) / 1000000L;
   }

   static boolean connected() {
      return current != null && current.lastOK != 0L && current.errors == 0;
   }

   static String message() {
      return status;
   }

   static void info(String var0) {
      if (!status.equals(var0)) {
         status = var0;
         Purse.dirty();
      }
   }

   static void stop() {
      Community.Session var0 = current;
      current = null;
      if (var0 != null) {
         for (UUID var2 : var0.shown) {
            Link.drop(var2);
         }

         if (var0.sharing) {
            CompletableFuture var3 = var0.pending;
            Thread.startVirtualThread(() -> {
               if (var3 != null) {
                  var3.handle((var0xx, var1x) -> null).join();
               }

               var0.online.leave();
            });
         }
      }

      info("");
   }

   static void tick(class_310 var0, UUID var1, Link.Snapshot var2) {
      tick(var0, var1, var2, Online::post);
   }

   static void tick(class_310 var0, UUID var1, Link.Snapshot var2, Online.Transport var3) {
      boolean var4 = Aurora.locker.share;
      boolean var5 = Aurora.locker.showOthers;
      if (Prefs.online && (var4 || var5)) {
         class_642 var6 = var0.method_1558();
         if (var6 != null && var6.field_3761 != null && !var6.field_3761.isBlank()) {
            LocalDate var7 = LocalDate.now(ZoneOffset.UTC);
            if (current != null && (!current.day.equals(var7) || !current.server.equals(var6.field_3761) || current.sharing != var4)) {
               stop();
            }

            if (current == null) {
               current = new Community.Session(var6.field_3761, var1, var7, var4, var3);
               info("Connecting to JJTH…");
            }

            Community.Session var8 = current;
            long var9 = now();
            label292:
            if (var8.pending == null) {
               boolean var22 = var4 && var2 != null && var8.published != var2;
               if ((var9 >= var8.due || var22 && var8.errors <= 0) && var9 - var8.lastAttempt >= 165L) {
                  String var25 = var22 ? "push" : (var4 && var2 != null && var9 - var8.lastWrite > 7000L ? "touch" : "pull");
                  HashSet var29 = new HashSet();
                  if (var5) {
                     class_638 var10000 = var0.field_1687;
                     LookRange.include(var0.method_1562(), var29, var1);

                     for (Object var16 : var10000.method_18456()) {
                        if (var16 instanceof class_1297 var30) {
                           UUID var17 = var30.method_5667();
                           if (var17 != null && !var17.equals(var1)) {
                              var29.add(var17);
                           }
                        }
                     }
                  }

                  byte[] var31 = var22 ? var2.packet() : null;
                  var8.op = var25;
                  var8.writing = var2;
                  var8.lastAttempt = var9;
                  CompletableFuture var32 = var8.pending = new CompletableFuture<>();
                  Thread.startVirtualThread(() -> {
                     try {
                        var32.complete(var8.online.sync(var25, var31, var29));
                     } catch (LinkageError | Exception var6x) {
                        var32.completeExceptionally(var6x);
                     }
                  });
               }
            } else if (var8.pending.isDone()) {
               try {
                  try {
                     Online.Result var11 = var8.pending.join();
                     var8.errors = 0;
                     var8.lastOK = var9;
                     if (!var8.op.equals("pull")) {
                        var8.published = var8.writing;
                        var8.lastWrite = var8.lastAttempt;
                     }

                     Map<UUID,Online.Update> var24 = var5 ? var11.peers() : Map.of();

                     for (UUID var14 : var8.shown) {
                        if (!var24.containsKey(var14)) {
                           Link.drop(var14);
                        }
                     }

                     var8.shown.clear();
                     var24.forEach((var1x, var2x) -> {
                        Link.receive(var1x, var2x.data(), var2x.age());
                        var8.shown.add(var1x);
                     });
                     int var28 = var8.shown.size();
                     info(
                        "JJTH online   •   "
                           + (
                              !var5
                                 ? "Sharing only"
                                 : (
                                    var28 == 0
                                       ? "Looks v2   •   Waiting for JJTH players"
                                       : (var28 == 1 ? "Looks v2   •   1 player synced" : "Looks v2   •   " + var28 + " players synced")
                                 )
                           )
                     );
                     var8.due = var9 + (!var5 ? 6800 : (var28 > 0 ? 240 : (var11.total() > 0 ? 750 : 1650)));
                  } catch (CompletionException var20) {
                     var8.errors++;
                     if (var20.getCause() instanceof Online.Failure var12 && (var12.status == 410 || var12.status == 409)) {
                        var8.published = null;
                     }

                     if (var9 - var8.lastOK > 18000L) {
                        for (UUID var26 : var8.shown) {
                           Link.drop(var26);
                        }

                        var8.shown.clear();
                     }

                     var8.due = var9 + Math.min(20000L, 1000L << Math.min(4, var8.errors - 1));
                     info("Looks v2 offline   •   Retrying automatically");
                  }
                  break label292;
               } finally {
                  var8.pending = null;
               }
            }
         } else {
            if (current != null) {
               stop();
            }

            info("Waiting for a multiplayer server address.");
         }
      } else {
         if (current != null) {
            stop();
         }
      }
   }

   private static final class Session {
      final Online online;
      final String server;
      final LocalDate day;
      final Set<UUID> shown = new HashSet<>();
      CompletableFuture<Online.Result> pending;
      long due;
      long lastWrite;
      long lastOK;
      long lastAttempt;
      Link.Snapshot writing;
      Link.Snapshot published;
      int errors;
      boolean sharing;
      String op;

      Session(String var1, UUID var2, LocalDate var3, boolean var4, Online.Transport var5) {
         this.server = var1;
         this.day = var3;
         this.sharing = var4;
         this.online = new Online(Online.group(var1, var3), var2, var5);
      }
   }
}
