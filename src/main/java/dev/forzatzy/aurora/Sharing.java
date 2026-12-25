package dev.forzatzy.aurora;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

final class Sharing<P> {
   private final Map<UUID, Sharing.Worn> looks = new HashMap<>();
   private final Sharing.View<P> view;

   Sharing(Sharing.View<P> var1) {
      this.view = var1;
   }

   private void deliver(P var1, UUID var2, byte[] var3) {
      if (this.view.supports((P)var1)) {
         this.view.send((P)var1, var2, var3);
      }
   }

   void upload(P var1, byte[] var2, long var3) {
      UUID var5 = this.view.id((P)var1);
      Sharing.Worn var6 = this.looks.get(var5);
      if (var6 == null || var3 - var6.when >= 150000000L) {
         if (Wire.validate(var2) != null) {
            this.looks.put(var5, new Sharing.Worn(var2, var3));
            this.deliver((P)var1, var5, var2);
            if (var6 == null) {
               for (Object var8 : this.view.visible((P)var1)) {
                  this.start((P)var8, (P)var1);
               }
            }

            if (var6 == null || !Arrays.equals(var2, var6.data)) {
               for (Object var10 : this.view.viewers((P)var1)) {
                  if (var10 != var1) {
                     this.deliver((P)var10, var5, var2);
                  }
               }
            }
         }
      }
   }

   void start(P var1, P var2) {
      UUID var3 = this.view.id((P)var1);
      Sharing.Worn var4 = this.looks.get(var3);
      if (var4 != null && var1 != var2) {
         byte[] var5 = var4.data;
         if (var5[3] >= 0 && System.nanoTime() - var4.when > 8000000000L) {
            var5 = (byte[])var5.clone();
            var5[3] = -1;
         }

         this.deliver((P)var2, var3, Wire.age(var5, var4.when));
      }
   }

   void stop(P var1, P var2) {
      UUID var3 = this.view.id((P)var1);
      if (this.looks.containsKey(var3) && var1 != var2) {
         this.deliver((P)var2, var3, new byte[0]);
      }
   }

   void left(P var1) {
      this.looks.remove(this.view.id((P)var1));
   }

   void clear() {
      this.looks.clear();
   }

   interface View<P> {
      UUID id(P var1);

      boolean supports(P var1);

      Collection<P> viewers(P var1);

      Collection<P> visible(P var1);

      void send(P var1, UUID var2, byte[] var3);
   }

   private record Worn(byte[] data, long when) {
   }
}
