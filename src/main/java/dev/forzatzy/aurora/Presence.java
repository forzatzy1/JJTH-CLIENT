package dev.forzatzy.aurora;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.JarURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

final class Presence {
   static String id = "";
   static String logo = "jjth_logo";
   static boolean enabled = true;
   static boolean packaged;
   private static volatile Presence.Session current;
   private static volatile String status = "";
   private static volatile String notice = "";
   private static volatile long until;
   private static volatile boolean exporting;
   private static String lastLabel = "";
   private static final long launch = System.currentTimeMillis() / 1000L;

   static Path config() {
      return Coins.dir().resolve("discord.properties");
   }

   static void start() {
      Properties var0 = new Properties();
      Properties var1 = new Properties();

      try (InputStream var2 = Presence.class.getResourceAsStream("/jjth/discord.properties")) {
         if (var2 != null) {
            var0.load(var2);
         }
      } catch (Exception var10) {
      }

      try (InputStream var11 = Files.newInputStream(config())) {
         var1.load(var11);
      } catch (Exception var8) {
      }

      String var12 = var0.getProperty("applicationId", "");
      packaged = DiscordSetup.valid(var12);
      String var3 = packaged ? var12 : var1.getProperty("applicationId", "");
      id = DiscordSetup.valid(var3) ? var3 : "";
      String var4 = (packaged ? var0 : var1).getProperty("asset", "jjth_logo");
      logo = DiscordSetup.asset(var4) ? var4 : "jjth_logo";
      enabled = Boolean.parseBoolean(var1.getProperty("enabled", "true"));
      restart();
   }

   static void restart() {
      Presence.Session var0 = current;
      current = null;
      if (var0 != null) {
         CompletableFuture.runAsync(var0::stop);
      }

      if (!id.isEmpty() && enabled) {
         status = "Starting Discord…";
         Presence.Session var1 = new Presence.Session(id, logo);
         current = var1;
         Thread var2 = new Thread(var1, "JJTH Discord");
         var2.setDaemon(true);
         var2.start();
      } else {
         status = "";
      }
   }

   static void save() {
      try {
         Path var0 = config();
         Files.createDirectories(var0.getParent());
         Properties var1 = new Properties();
         var1.setProperty("enabled", enabled + "");
         if (!packaged) {
            var1.setProperty("applicationId", id);
            var1.setProperty("asset", logo);
         }

         Path var2 = Files.createTempFile(var0.getParent(), "discord", ".tmp");

         try {
            try (OutputStream var3 = Files.newOutputStream(var2)) {
               var1.store(var3, "JJTH Client Discord Rich Presence");
            }

            Files.move(var2, var0, StandardCopyOption.REPLACE_EXISTING);
         } finally {
            Files.deleteIfExists(var2);
         }
      } catch (IOException var14) {
         message("Could not save Discord settings");
      }

      restart();
   }

   static void message(String var0) {
      notice = var0;
      until = System.nanoTime() + 12000000000L;
   }

   static void paste(String var0) {
      String var1 = var0 == null ? "" : var0.strip();
      if (!DiscordSetup.valid(var1)) {
         message("Copy a numeric application ID first");
      } else {
         id = var1;
         enabled = true;
         notice = "";
         save();
      }
   }

   static Path installed() throws Exception {
      try {
         URL var0 = DiscordSetup.class.getProtectionDomain().getCodeSource().getLocation();
         if ("file".equals(var0.getProtocol()) && Files.isRegularFile(Path.of(var0.toURI()))) {
            return Path.of(var0.toURI());
         }
      } catch (Exception var2) {
      }

      Path var3 = (Path)((ModContainer)FabricLoader.getInstance().getModContainer("jjth_client").orElseThrow()).findPath("fabric.mod.json").orElseThrow();
      JarURLConnection var1 = (JarURLConnection)var3.toUri().toURL().openConnection();
      var1.setUseCaches(false);
      return Path.of(var1.getJarFileURL().toURI());
   }

   static void export() {
      if (!exporting && !id.isEmpty()) {
         exporting = true;
         String var0 = id;
         String var1 = logo;
         CompletableFuture.runAsync(() -> {
            try {
               Path var2 = FabricLoader.getInstance().getGameDir().resolve("JJTH-Export");
               DiscordSetup.export(installed(), var2, var0, var1);
               message("Saved in game folder / JJTH-Export");
            } catch (LinkageError | Exception var6) {
               message("Export failed. Check the game folder.");
            } finally {
               exporting = false;
            }
         });
      }
   }

   static String label() {
      if (exporting) {
         return "Saving configured JAR…";
      } else if (!notice.isEmpty() && System.nanoTime() < until) {
         return notice;
      } else if (id.isEmpty()) {
         return "Copy your Discord application ID to enable Rich Presence";
      } else {
         return enabled ? status : "Discord sharing disabled";
      }
   }

   static void refresh() {
   }

   static void controls(Wardrobe var0) {
   }

   static final class Session implements Runnable {
      final String app;
      final String image;
      volatile DiscordIPC socket;

      Session(String var1, String var2) {
         this.app = var1;
         this.image = var2;
      }

      void stop() {
         DiscordIPC var1 = this.socket;
         if (var1 != null) {
            try {
               var1.close();
            } catch (IOException var3) {
            }
         }
      }

      void state(String var1) {
         if (this == Presence.current) {
            Presence.status = var1;
         }
      }

      @Override
      public void run() {
         while (this == Presence.current) {
            byte var1 = 6;

            try (DiscordIPC var2 = DiscordIPC.connect()) {
               this.socket = var2;
               if (this != Presence.current) {
                  return;
               }

               this.state("Connecting to Discord…");
               var2.play(this.app, this.image, Presence.launch, () -> this.state("Connected to Discord"));
            } catch (DiscordIPC.Rejected var16) {
               this.state("Discord rejected the activity");
               var1 = 45;
            } catch (IOException var17) {
               this.state("Waiting for Discord desktop");
            } catch (LinkageError | RuntimeException var18) {
               this.state("Discord unavailable");
               return;
            } finally {
               this.socket = null;
            }

            if (this != Presence.current) {
               return;
            }

            try {
               Thread.sleep(var1 * 1000L);
            } catch (InterruptedException var13) {
               return;
            }
         }
      }
   }
}
