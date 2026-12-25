package dev.forzatzy.aurora;
import java.nio.file.*;
import java.nio.channels.*;
import java.util.*;
import java.io.*;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;

/** Account-scoped purchases and a recoverable one-time team grant. */
final class Rewards {
 static final int GRANT=999999;
 static boolean team(String value){return value.matches("JJTHTEAM[A-HJ-NP-Z2-9]{16}");}
 static String request(String code,String account,String receipt)throws Exception{
  HttpRequest req=HttpRequest.newBuilder(URI.create("https://jjth-team.heab-seangho-0853.chatgpt.site/claim"))
   .header("Content-Type","application/octet-stream").timeout(Duration.ofSeconds(15))
   .POST(HttpRequest.BodyPublishers.ofString(code+"\n"+account+"\n"+receipt)).build();
  try(HttpClient http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(6)).build()){
   var result=http.send(req,HttpResponse.BodyHandlers.ofString());
   if(result.statusCode()!=200)throw new IOException();
   return result.body();
  }
 }
 interface Remote {String claim(String code,String account,String receipt)throws Exception;}
 static Properties read(Path f)throws IOException{
  var props=new Properties();
  if(Files.exists(f))try(var in=Files.newInputStream(f)){props.load(in);}
  return props;
 }
 static int price(int key){
  if(key>=0&&key<21)return 70;
  if(key>=21&&key<42)return 75;
  if(key>=42&&key<52)return 100;
  throw new IllegalArgumentException();
 }
 static long owned(Path dir,UUID id)throws IOException{
  return Long.parseLong(read(dir.resolve("coins.properties")).getProperty("store."+id,"0"));
 }
 static synchronized String buy(Path dir,UUID id,int key){
  try(var ch=FileChannel.open(dir.resolve("coins.lock"),StandardOpenOption.CREATE,StandardOpenOption.WRITE);var lock=ch.lock()){
   Path f=dir.resolve("coins.properties");var p=read(f);
   String owner="account."+id,flag="store."+id;
   String[] fields=p.getProperty(owner,"0,0,-1").split(",");
   int balance=Integer.parseInt(fields[0]),cost=price(key);
   long bits=Long.parseLong(p.getProperty(flag,"0"));
   if((bits&(1L<<key))!=0)return "owned";
   if(balance<cost)return "poor";
   fields[0]=Integer.toString(balance-cost);
   p.setProperty(owner,String.join(",",fields));
   p.setProperty(flag,Long.toString(bits|(1L<<key)));Bank.save(f,p);return "bought";
  }catch(Exception e){return "error";}
 }
 static String redeem(Path dir,UUID id,String code,Remote remote){
  if(!team(code))return "invalid";
  try{
   Files.createDirectories(dir);
   String ticket=Bank.hash(code), receipt;
   Path f=dir.resolve("coins.properties");
   String acct="account."+id,pending="pending."+id+"."+ticket,done="team."+id;
   try(var ch=FileChannel.open(dir.resolve("coins.lock"),StandardOpenOption.CREATE,StandardOpenOption.WRITE);var lock=ch.lock()){
    var p=read(f);
    if(p.containsKey(done))return "claimed";
    if(Integer.parseInt(p.getProperty(acct,"0,0,-1").split(",")[0])>999999999-GRANT)return "full";
    receipt=p.getProperty(pending);
    if(receipt==null){receipt=UUID.randomUUID().toString().replace("-","");p.setProperty(pending,receipt);Bank.save(f,p);}
   }
   String reply=remote.claim(code,Bank.hash("jjth-team-1/"+id),receipt);
   boolean accepted=reply.equals("reward "+receipt);
   if(!accepted&&!Set.of("invalid","used","claimed").contains(reply))return "retry";
   try(var ch=FileChannel.open(dir.resolve("coins.lock"),StandardOpenOption.CREATE,StandardOpenOption.WRITE);var lock=ch.lock()){
    var p=read(f);
    if(p.containsKey(done))return "claimed";
    if(!receipt.equals(p.getProperty(pending)))return "retry";
    if(!accepted){p.remove(pending);Bank.save(f,p);return reply;}
    String[] fields=p.getProperty(acct,"0,0,-1").split(",");
    int balance=Integer.parseInt(fields[0]);
    if(balance>999999999-GRANT)return "full";
    fields[0]=Integer.toString(balance+GRANT);
    p.setProperty(acct,String.join(",",fields));p.setProperty(done,ticket);p.remove(pending);
    Bank.save(f,p);return "credited";
   }
  }catch(Exception e){return "retry";}
 }
}
