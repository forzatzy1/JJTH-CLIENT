package dev.forzatzy.aurora;
import java.util.*;
import java.util.concurrent.*;
final class Market {
 static long bits;
 static int selected=-1;
 static String note="";
 static CompletableFuture<String> task;
 static UUID requester;
 static void reset(){bits=0;clear();task=null;requester=null;}
 static void clear(){selected=-1;note="";}
 static void refresh(){
  if(Purse.owner==null)return;
  try{bits=Rewards.owned(Coins.dir(),Purse.owner);}catch(Exception ex){bits=0;note="Wallet unavailable";}
 }
 static boolean has(int key){return key<0||(Purse.ready&&(bits&(1L<<key))!=0);}
 static int cape(int id){return id>=64&&id<=84?id-64:-1;}
 static int shield(int id){return id>=64&&id<=84?id-64+21:-1;}
 static String label(int key){
  if(has(key))return "Owned";
  return selected==key?"Buy • "+Rewards.price(key):Rewards.price(key)+" coins";
 }
 static boolean choose(int key){
  if(has(key)){clear();return true;}
  if(Purse.busy||!Purse.ready||Purse.owner==null){note="Open Wallet and sync first.";return false;}
  int price=Rewards.price(key);
  if(selected!=key){selected=key;note="Click again to buy for "+price+" coins.";return false;}
  selected=-1;
  String reply=Rewards.buy(Coins.dir(),Purse.owner,key);
  if(reply.equals("poor")){note="You need "+price+" coins.";return false;}
  if(reply.equals("error")){note="Purchase failed. Try again.";return false;}
  Purse.send("sync");note=reply.equals("owned")?"Already owned":"Purchased for "+price+" coins.";
  return has(key);
 }
 static void redeem(String code){
  UUID id=Purse.owner;requester=id;
  Purse.message="Checking team code…";Purse.busy=true;Purse.deadline=Long.MAX_VALUE;
  task=CompletableFuture.supplyAsync(()->Rewards.redeem(Coins.dir(),id,code,Rewards::request));
  Purse.dirty();
 }
 static void poll(){
  if(task==null||!task.isDone())return;
  String reply=task.exceptionally(e->"retry").join();task=null;
  if(!Objects.equals(requester,Purse.owner))return;
  Purse.busy=false;Purse.send("sync");
  Purse.message=switch(reply){
   case "credited"->"+999,999 coins added. Balance "+Purse.price()+" coins.";
   case "claimed"->"This account has already claimed its team reward.";
   case "used"->"Another account already used this code.";
   case "full"->"Balance limit reached. Spend coins and retry.";
   case "invalid"->"Invalid team code.";
   default->"Connection interrupted. Enter the same code again.";
  };Purse.dirty();
 }
}
