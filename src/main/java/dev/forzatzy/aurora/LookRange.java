package dev.forzatzy.aurora;
import java.util.*;
import java.lang.reflect.*;
final class LookRange {
 // Only match the local player list. Never transmit this list to the relay.
 static void include(Object network,Set<UUID> ids,UUID self){
  if(network==null)return;
  try{
   Object entries=network.getClass().getMethod("method_2880").invoke(network);
   if(!(entries instanceof Collection<?> list))return;
   Method profile=null,id=null;
   for(Object entry:list){
    if(ids.size()>=2048)break;
    if(entry==null)continue;
    if(profile==null)profile=entry.getClass().getMethod("method_2966");
    Object p=profile.invoke(entry);if(p==null)continue;
    if(id==null)try{id=p.getClass().getMethod("id");}catch(NoSuchMethodException old){id=p.getClass().getMethod("getId");}
    if(id.invoke(p) instanceof UUID uid&&!uid.equals(self))ids.add(uid);
   }
  }catch(ReflectiveOperationException|RuntimeException ignored){/* Keep all tracked players on alternate mappings. */}
 }
}
