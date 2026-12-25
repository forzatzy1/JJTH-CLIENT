package dev.forzatzy.aurora;
import java.nio.file.*;
import java.util.Locale;
import java.io.IOException;

final class ThemeMenu {
 static final String[] THEMES={"krama","angkor","winter"};
 static int theme=read();
 static int read(){
  try{
   Path p=Coins.dir().resolve("menu-theme.txt");
   if(Files.isRegularFile(p)&&Files.size(p)<64){
    String s=Files.readString(p).strip().toLowerCase(Locale.ROOT).replace(' ','_').replace('-','_');
    for(int i=0;i<3;i++)if(THEMES[i].equals(s))return i;
   }
  }catch(IOException|RuntimeException|LinkageError ignored){}
  return 0;
 }
 static void persist(){
  Path tmp=null;
  try{
   Path dir=Files.createDirectories(Coins.dir()),dst=dir.resolve("menu-theme.txt");
   tmp=Files.createTempFile(dir,"menu-theme-",".tmp");
   Files.writeString(tmp,THEMES[theme]+"\n");
   try{Files.move(tmp,dst,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
   catch(AtomicMoveNotSupportedException e){Files.move(tmp,dst,StandardCopyOption.REPLACE_EXISTING);}
  }catch(IOException|RuntimeException|LinkageError e){System.err.println("[JJTH] Unable to save the selected menu theme.");}
  finally{if(tmp!=null)try{Files.deleteIfExists(tmp);}catch(Exception ignored){}}
 }
 static double scale(int w,int h){return Math.min(w/1510.,h/900.);}
 static Garden.Rect bar(int w,int h){
  double s=scale(w,h);return new Garden.Rect(w-426*s,22*s,400*s,52*s);
 }
 static int hit(TitleEmotes e,double x,double y,int w,int h){
  Garden.Rect r=bar(w,h);
  if(!e.open&&r.hit(x,y)){
   double pos=(x-r.x())/r.w();return pos<.404?22:pos<.725?20:21;
  }
  if(theme==0&&!e.open&&!e.playing()){
   return Garden.hover((int)x,(int)y,w,h)<0&&Storm.ready()?23:-1;
  }
  return e.hit(x,y,w,h);
 }
 static boolean act(TitleEmotes e,int id){
  if(id==23&&theme==0&&!e.open){Storm.strike();return true;}
  if(!e.open&&id>=20&&id<=22){
   e.hot=id;int next=id==22?0:id-19;
   if(next!=theme){Storm.reset();theme=next;Seasons.winter=next==2;persist();}
   return true;
  }
  return e.act(id);
 }
 static Garden.Rect button(int id,int w,int h){
  double s=scale(w,h),x=.053*w,y=h*.5-93*s;
  double bw=458*s,bh=64*s;
  y+=(id==2?4:id>=3?id-1:id)*78*s;
  return new Garden.Rect(Math.round(x),Math.round(y),Math.max(1,Math.round(bw)),Math.max(1,Math.round(bh)));
 }
 static void sprite(Garden g,int u,int v,int sw,int sh,double x,double y,double w,double h,int c){
  g.out.quad(8,u,v,sw,sh,x,y,w,0,0,h,c);
 }
 static void menu(Garden g,int hover,double[] blends,boolean paused,int disabled,boolean overlay){
  if(overlay)return;
  int t=theme;double s=scale(g.w,g.h);
  Garden.Rect main=button(0,g.w,g.h);
  double cx=main.x()+main.w()/2.;
  sprite(g,1910,2,120,500,0,0,main.x()+660*s,g.h,0xffffffff);
  double logoH=320*s,logoW=logoH*1266/1243,ly=main.y()-(348+3*Math.sin(g.theta*2))*s;
  if(t==0){
   double d=342*s;
   sprite(g,1734,1738,300,300,cx-d/2,main.y()-324*s,d,d,-1);
  }else if(t==1){sprite(g,0,2490,328,328,cx-logoH/2,ly,logoH,logoH,-1);
  }else{
  g.out.quad(3,0,0,1266,1243,cx-logoW/2,ly,logoW,0,0,logoH,0xffffffff);
  g.glint(cx-.165*logoW,ly+logoH*.85,17*s,.35+.5*Math.pow(Math.cos(g.theta*3),12));
  g.glint(cx+.225*logoW,ly+logoH*.51,13*s,.27+.6*Math.pow(Math.sin(g.theta*4),14));
  }
  for(int i=0;i<5;i++){
   int id=i==4?2:i>=2?i+1:i;
   Garden.Rect r=button(id,g.w,g.h);
   boolean off=(disabled&(1<<id))!=0;
   double b=off?0:Math.clamp(blends[id],0,1);
   double bx=r.x()-5*s,by=r.y()-4*s-b*1.5*s,bw=r.w()+10*s,bh=r.h()+8*s;
   int v=i==4?2048+t*144:(4*t+i)*144;
   sprite(g,0,v,936,144,bx,by,bw,bh,off?0xff8a9298:0xffffffff);
   if(b>.001)sprite(g,944,v,936,144,bx,by,bw,bh,Garden.alpha(0xffffff,b));
  }
  Garden.Rect bar=bar(g.w,g.h);
  sprite(g,0,1728+t*104,800,104,bar.x(),bar.y(),bar.w(),bar.h(),0xffffffff);
  int hot=g.controls==null?-1:g.controls.hot;
  if(hot>=20&&hot<=22){
   int p=hot==22?0:hot-19;
   if(p!=t){double a=p==0?44:p==1?190:304;g.fill(bar.x()+a*s,bar.y()+40*s,(p==0?75:p==1?84:74)*s,2*s,0x99fff6eb);}
  }
  sprite(g,820,1728+t*96,656,96,cx-164*s,main.y()+390*s,328*s,48*s,-1);
 }
 static boolean moon(Garden g){
  if(theme!=0)return false;
  Storm.sky(g,g.t,-1);return true;
 }
}
