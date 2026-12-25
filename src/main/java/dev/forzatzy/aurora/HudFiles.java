package dev.forzatzy.aurora;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import static java.nio.file.LinkOption.NOFOLLOW_LINKS;
public final class HudFiles{
 static String rename(String s){return s.replaceFirst("(?i)^oneconfig(?=([._-]|$))","JJTH HUD");}
 static void copy(Path source, Path dest, boolean full)throws IOException{
  if(!Files.isDirectory(source,NOFOLLOW_LINKS)||Files.isSymbolicLink(dest))return;
  try(var entries=Files.newDirectoryStream(source)){
   for(Path p:entries){
    String name=p.getFileName().toString(),next=rename(name);
    if(Files.isSymbolicLink(p))continue;
    Path target=dest.resolve(next);
    if(Files.isDirectory(p,NOFOLLOW_LINKS)){
     if(full||p.getNameCount()<6)copy(p,target,full);
    }else if((full||!name.equals(next)&&name.endsWith(".json"))&&Files.isRegularFile(p,NOFOLLOW_LINKS)&&!Files.exists(target,NOFOLLOW_LINKS)){
     Files.createDirectories(dest);
     if(name.endsWith(".json")&&Files.size(p)<8388608){
      String s=Files.readString(p).replaceAll("(?i)oneconfig(?=(-custom-themes|-migrations)?\\.json)","JJTH HUD")
        .replace("\"OneConfig\"","\"JJTH HUD\"").replace("OneConfig HUD","JJTH HUD").replace("OneConfig Menu","JJTH HUD Menu").replace("OneConfig ","JJTH HUD ").replace(" OneConfig\""," JJTH HUD\"");
      Files.writeString(target,s,StandardOpenOption.CREATE_NEW);
     }else Files.copy(p,target);
    }
   }
  }
 }
 public static void init(){
  Path dest=Path.of("JJTH HUD"),flag=dest.resolve(".imported-v1");
  if(Files.exists(flag,NOFOLLOW_LINKS)||Files.isSymbolicLink(dest))return;
  try{
   Files.createDirectories(dest);
   for(String n:List.of("oneconfig","OneConfig"))copy(Path.of(n),dest,true);
   for(String n:List.of("config","profiles"))copy(Path.of(n),Path.of(n),false);
   Files.createFile(flag);
  }catch(IOException|RuntimeException ex){System.err.println("[JJTH HUD] Settings import incomplete: "+ex);}
 }
}
