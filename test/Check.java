package dev.forzatzy.aurora;
import java.nio.file.*;
import java.util.*;
public class Check {
 public static void main(String[] args)throws Exception{
  Path d=Files.createTempDirectory("jjth-test");
  UUID u=UUID.randomUUID();
  String sample="JJTHTEAM"+"A".repeat(16);
  String[] ref={null};
  assert "retry".equals(Rewards.redeem(d,u,sample,(c,a,r)->{ref[0]=r;throw new java.io.IOException();}));
  assert "credited".equals(Rewards.redeem(d,u,sample,(c,a,r)->{assert r.equals(ref[0]);return "reward "+r;}));
  assert "claimed".equals(Rewards.redeem(d,u,sample,(c,a,r)->{throw new AssertionError();}));
  int bal=999999;
  for(int i=0;i<52;i++){
   assert "bought".equals(Rewards.buy(d,u,i));
   assert "owned".equals(Rewards.buy(d,u,i));
   bal-=i<21?70:i<42?75:100;
  }
  for(int i=0;i<39;i++){
   String s=Bank.transact(d,u,"buy "+i,false);bal-=100;
   assert s.startsWith("bought "+bal+" "):s;
   assert Bank.transact(d,u,"buy "+i,false).contains(" "+bal+" ");
  }
  assert Rewards.owned(d,u)==(1L<<52)-1;
  assert "poor".equals(Rewards.buy(d,UUID.randomUUID(),0));
  System.out.println("91 prices, repeat purchases, receipt recovery, account isolation and duplicate claim passed.");
  for(Path f:Files.list(d).toList()) Files.delete(f);Files.delete(d);
 }
}
