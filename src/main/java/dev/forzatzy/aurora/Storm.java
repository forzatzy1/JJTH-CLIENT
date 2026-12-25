package dev.forzatzy.aurora;
import static java.lang.Math.*;
import net.minecraft.*;
import org.joml.Matrix3x2f;

final class Storm {
 interface Live {class_332 context();}
 static double last=-1,elapsed,attack=-100;
 static final double ARRIVE=6.8, HIT=.54;
 static boolean ready(){return elapsed>=ARRIVE&&elapsed-attack>1.64;}
 static void strike(){if(ready())attack=elapsed;}
 static class_1113 approach;
 static void reset(){
  last=-1;elapsed=0;attack=-100;
  if(approach!=null){
   try{class_310.method_1551().method_1483().method_4870(approach);}catch(LinkageError|RuntimeException ignored){}
   approach=null;
  }
 }
 static double clamp1(double x){return max(0,min(1,x));}
 static double ease(double x){x=clamp1(x);return x*x*(3-2*x);}
 static double mix(double a,double b,double f){return a+(b-a)*f;}
 static double frac(double a){return a-floor(a);}
 static double rand(int i){return frac(sin(39.1234*i+7.71)*45876.22);}
 static int color(int rgb,double a){return ((int)(255*clamp1(a))<<24)|(rgb&0xffffff);}
 static void line(Garden g,double x,double y,double u,double v,double width,int c){
  double dx=u-x,dy=v-y,f=width/max(.0001,hypot(dx,dy)),wx=-dy*f,wy=dx*f;
  if((c>>>24)==0||width<.01)return;
  g.out.quad(1,249,701,4,4,x-wx/2,y-wy/2,dx,dy,wx,wy,c);
 }
 static void haze(Garden g,double x,double y,double w,double h,int c){
  g.out.quad(1,0,700,96,96,x-w/2,y-h/2,w,0,0,h,c);
 }
 static void bolt(Garden g,double x,double y,double dx,double dy,double power,int seed,int n,double scale){
  double X=x,Y=y;
  for(int i=1;i<=n;i++){
   double z=(double)i/n,u=x+dx*z+(rand(i+seed)-.5)*abs(dy)*.125*sin(z*PI),v=y+dy*z;
   line(g,X,Y,u,v,scale*7,color(0xff8874,power*.19));line(g,X,Y,u,v,scale*1.6,color(0xffeedc,power*(1.15-z*.5)));
   if(n>8&&(i==4||i==7))bolt(g,u,v,dy*(i==4?.27:-.21),dy*.26,power*.62,seed-14,6,scale*.57);
   X=u;Y=v;
  }
 }
 // start, source x, landing x, cloud line, intensity, sound delay, pitch
 static final double PERIOD=14.6;
 static final double[][] STRIKES={
  {.78,.81,.928,.598,1,.18,1.04},
  {3.38,.566,.511,.358,.85,.32,.89},
  {6.12,.982,.844,.553,1.05,.14,.96},
  {9.08,.293,.341,.436,.86,.25,1.09},
  {12.36,.724,.862,.516,.98,.21,.93}
 };
 static void weather(Garden g,double t,double w,double h,double scale){
  for(int k=0;k<STRIKES.length;k++){
   double[] e=STRIKES[k];double dt=(t%PERIOD)-e[0];
   if(dt<0||dt>1.22)continue;
   double glow=e[4]*exp(-3.45*dt);
   double bright=e[4]*(exp(-8.5*dt)+.73*exp(-14*abs(dt-.185)));
   double x=e[1]*w,y=e[3]*h,dx=e[2]*w-x;
   int seed=827+97*k+71*((int)(t/PERIOD)%19);
   if(bright>.022){
    int n=22;
    double ax=x,ay=0;
    for(int j=1;j<=n;j++){
     double f=(double)j/n;
     double bx=x+dx*f+y*sin(f*PI)*(.111*(rand(seed+j)-.5)+.034*sin(12*f+seed));
     double by=y*f;
     double size=scale*(1.22-.64*f);
     line(g,ax,ay,bx,by,14*size,color(0xff6856,bright*.15));
     line(g,ax,ay,bx,by,5.4*size,color(0xffab99,bright*.55));
     line(g,ax,ay,bx,by,2.42*size,color(0xfff9f0,bright*1.55));
     if(j==4||j==7||j==11||j==15){
      double reach=y*(.22+rand(seed+j+901)*.16);
      bolt(g,bx,by,(j%2==0?1:-1)*reach*.84,reach,bright*.83,seed+17*j,11,scale*.82);
     }
     ax=bx;ay=by;
    }
   }
   haze(g,x,.043*h,.58*w,h*.61,color(0xffabc8,glow*.68));
   haze(g,x+dx,y,.26*w,.33*h,color(0xffffcf,glow*.72));
   haze(g,x+dx,.756*h,.08*w,.46*h,color(0xff897d,glow*.37));
   for(int j=0;j<12;j++){
    double cx=x+dx+(rand(seed+j)-.5)*.034*w;
    double cy=h*(.706+.014*j);
    line(g,cx-.019*w,cy,cx+.019*w,cy,scale*1.8,color(0xffd4b1,glow*.33*(1-j/13.)));
   }
   g.fill(0,0,w,h,color(0xffdae3,glow*.088));
  }
 }
 static void thunder(Garden g,double old,double now){
  for(int k=0;k<STRIKES.length;k++){
   double[] e=STRIKES[k];double at=e[0]+e[5];
   if(floor((old-at)/PERIOD)<floor((now-at)/PERIOD))
    sound(g,k%2==0?"stormcrack":"thunder",(float)e[6]);
  }
 }
 static void sky(Garden g,double t,double bang){
  double w=g.w,h=g.h,s=ThemeMenu.scale(g.w,g.h);
  // One fixed backdrop for every frame, including mace strikes.
  g.out.quad(7,0,0,1536,864,0,0,w,0,0,h,-1);
  weather(g,t,w,h,s);
  for(int i=0;i<11;i++){
   double f=frac(rand(i+800)+t*(.009+.007*rand(i+2)));
   haze(g,(f*1.6-.3)*w,h*(.659+.077*rand(i+46)+.009*sin(i+t)),w*.65,h*(.07+.15*rand(i)),color(0xff9890,.095+.14*rand(i+80)));
  }
  for(int i=0;i<52;i++){
   double a=rand(i)*PI*2,k=frac(rand(i+12)-t*(.021+.045*rand(i+120)));
   double x=frac(i*.61803+t*.012+sin(a+t)*.016)*w,y=k*h,d=s*(1+rand(i)*2.5),p=sin(k*PI)*(.58+.36*sin(a+t*4));
   g.glow(x,y,d*7,color(0xff3609,.64*p));
   line(g,x,y,x+.72*d,y-d,d*.74,color(0xffc275,p));
  }
 }
 static void sound(Garden g,String name,float pitch){
  if(!(g.out instanceof Live))return;
  try{
   class_3414 e=class_3414.method_47908(class_2960.method_60655("jjth",name));
   class_1109 effect=class_1109.method_4758(e,pitch);
   if(name.equals("approach"))approach=effect;
   class_310.method_1551().method_1483().method_4873(effect);
  }catch(LinkageError|RuntimeException ignored){}
 }
 static boolean draw(Garden g,String name,boolean slim,int hover,double[] blends,boolean paused,int disabled){
  if(ThemeMenu.theme!=0)return false;
  if(g.controls!=null&&(g.controls.open||g.controls.playing())){reset();return false;}
  double old=elapsed;
  if(last>=0)elapsed+=min(.2,frac((g.t-last+12)/12)*12);
  last=g.t;
  double strike=elapsed-attack,bang=strike-HIT;
  if(old==0&&elapsed>0)sound(g,"approach",1);
  if((int)(old/.425)<(int)(elapsed/.425)&&old<ARRIVE-.01)sound(g,"step",(float)(.96+.08*sin(elapsed*5)));
  thunder(g,old,elapsed);
  if(old<=attack&&elapsed>attack)sound(g,"swing",1);
  if(old<attack+HIT&&bang>=0)sound(g,"slam",1);
  sky(g,elapsed,bang);
  new Champion(g,slim,elapsed,strike).pose();
  ThemeMenu.menu(g,hover,blends,paused,disabled,false);
  return true;
 }
 static class_1799[] weapons;
 static boolean renderItem(Garden g,int id,double x,double y,double a,double scale){
  if(!(g.out instanceof Live live))return false;
  try{
   if(weapons==null){
    weapons=new class_1799[2];
    for(class_1792 item:class_7923.field_41178){
     String key=ItemScales.id(item);
     if(key.equals("minecraft:mace"))weapons[0]=item.method_7854();
     if(key.equals("minecraft:netherite_spear"))weapons[1]=item.method_7854();
    }
   }
   if(weapons[id]==null)return false;
   class_332 c=live.context();
   double rot=a+PI/4,sz=scale/19.80,co=cos(rot)*sz,si=sin(rot)*sz;
   Matrix3x2f m=new Matrix3x2f();
   m.m00=(float)co;m.m01=(float)si;m.m10=(float)-si;m.m11=(float)co;
   m.m20=(float)(x-8*co+8*si);m.m21=(float)(y-8*si-8*co);
   var st=c.method_51448();st.pushMatrix();
   try{st.mul(m);c.method_51427(weapons[id],0,0);}finally{st.popMatrix();}
   return true;
  }catch(LinkageError|RuntimeException e){return false;}
 }
}
