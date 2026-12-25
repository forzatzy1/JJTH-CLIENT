package dev.forzatzy.aurora;
import java.util.*;
import javax.crypto.Cipher;
import java.io.IOException;
final class LookNet {
 private static final Map<Online,LookNet> sessions=Collections.synchronizedMap(new WeakHashMap<>());
 private record Art(String tag,byte[] pixels){}
 private final Map<UUID,Art> art=new HashMap<>();
 private byte[] pixels;
 private String image="";
 static String host(String address){
  String host=address.trim().toLowerCase(Locale.ROOT).replaceFirst(":25565$","").replaceFirst("[.]$","");
  if(host.endsWith(".asiapvp.xyz"))return "asiapvp.xyz";
  return host;
 }
 static Online.Result sync(Online o,String action,byte[] packet,Set<UUID> visible)throws Exception{
  return sessions.computeIfAbsent(o,x->new LookNet()).exchange(o,action,packet,visible);
 }
 private Online.Result exchange(Online o,String action,byte[] packet,Set<UUID> visible)throws Exception{
  String cmd=action.equals("pull")?"pull\n"+o.group+"\n"+o.me:o.command(action);
  if(action.equals("push")){
   if(Wire.validate(packet)==null||!Wire.visible(packet))throw new IOException("Invalid look");
   byte[] header=Arrays.copyOf(packet,10);
   System.arraycopy(packet,packet.length-3,header,7,3);
   byte[] next=packet.length==10?null:Arrays.copyOfRange(packet,7,packet.length-3);
   if(!Arrays.equals(pixels,next)){image=next==null?"":Online.seal(o.group,o.player,next);pixels=next;}
   cmd+="\n"+Online.seal(o.group+"/look2",o.player,header)+"\n"+image;
  }
  String reply=o.transport.send(cmd);
  if(!reply.startsWith("JJTH2\n")||reply.length()>42000)throw new IOException("Relay response");
  Map<String,UUID> matches=new HashMap<>();
  for(UUID u:visible)if(!u.equals(o.player))matches.put(Online.actor(o.group,u),u);
  Map<UUID,Online.Update> found=new HashMap<>();
  int total=0,budget=3;
  for(String row:reply.substring(6).split("\n")){
   String[] f=row.split(" ");
   if(f.length!=4||f[1].length()!=52)continue;
   total++;
   UUID id=matches.get(f[0]);if(id==null)continue;
   try{
    int age=Integer.parseInt(f[2]);if(age<0||age>10000)continue;
    byte[] raw=Base64.getDecoder().decode(f[1]);
    if(raw.length!=38)continue;
    byte[] data=Online.cipher(o.group+"/look2",id,Arrays.copyOf(raw,12),Cipher.DECRYPT_MODE).doFinal(raw,12,26);
    if(!Wire.visible(data))continue;
    if(data[0]==63){
     Art a=art.get(id);
     if(a==null||!a.tag.equals(f[3])){
      a=null;
      if(budget-->0&&f[3].matches("[a-f0-9]{32}")){
       try{
        String body=o.transport.send("art\n"+o.group+"\n"+f[0]+"\n"+f[3]);
        a=new Art(f[3],Online.open(o.group,id,body));art.put(id,a);
       }catch(Exception unavailable){if(unavailable instanceof InterruptedException)throw unavailable;}
      }
     }
     if(a==null)data[0]=-1;
     else{
      byte[] joined=new byte[30730];System.arraycopy(data,0,joined,0,7);
      System.arraycopy(a.pixels,0,joined,7,30720);System.arraycopy(data,7,joined,30727,3);data=joined;
     }
    }else art.remove(id);
    if(Wire.validate(data)!=null)found.put(id,new Online.Update(data,age));
   }catch(InterruptedException stop){throw stop;}catch(Exception invalidPeer){/* Isolate malformed rows. */}
  }
  art.keySet().retainAll(found.keySet());
  return new Online.Result(found,total);
 }
}
