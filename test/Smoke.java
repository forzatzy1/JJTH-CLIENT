package dev.forzatzy.aurora;
import java.util.*;
public class Smoke {
 public static void main(String[] args)throws Exception{
  System.out.println("Capes "+Locker.PRINTS.length+" "+Locker.PRINTS[64]+" ... "+Locker.PRINTS[84]);
  int n=0;
  for(int i=-1;i<39;i++){
   if(i>=31&&i<36)continue;
   for(int p=-1;p<10;p++)for(int sh=63;sh<=84;sh++){
    int bits=i<0?0:Styles.bits(i),code=Sets.encode(bits);
    var o=new Outfit(new int[]{64,2,10,-1,60,75},null,Festival.pack(0,p,sh));
    var b=Wire.encode(o,code,0,true);
    var r=Wire.validate(b);
    assert r!=null && r.play()==o.play() && Sets.decode(Wire.effect(b))==bits:i+" "+p+" "+sh+" "+code+" "+(r==null?-1:r.play());
    n++;
   }
  }
  for(int i=0;i<10;i++)Spirit.get(i);
  for(int i=0;i<16;i++)Companion.get(i).draw((v,a,b,c,e,color,x,y,z)->{assert Float.isFinite(v[a]);},new PetFollow.Frame(.4f,1,0,0,0,0,0,1,1));
  for(int i=0;i<7;i++)new Model(i);
  System.out.println(n+" sync variations passed. 16 pet models, 10 spirit animations, 7 back models loaded");
 }
}
