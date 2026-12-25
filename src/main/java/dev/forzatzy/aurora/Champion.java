package dev.forzatzy.aurora;
import static java.lang.Math.*;
import static dev.forzatzy.aurora.Storm.*;

// Coordinates are measured in skin pixels, with positive z pointing towards the camera.
final class Champion {
 record V(double x,double y,double z){
  V plus(V a){return new V(x+a.x,y+a.y,z+a.z);}
  V sub(V a){return new V(x-a.x,y-a.y,z-a.z);}
  V mul(double s){return new V(x*s,y*s,z*s);}
  V cross(V a){return new V(y*a.z-z*a.y,z*a.x-x*a.z,x*a.y-y*a.x);}
  V unit(){return mul(1/max(.00001,sqrt(x*x+y*y+z*z)));}
  V rotate(double yaw,double pitch,double roll){
   double v=y*cos(pitch)-z*sin(pitch),d=z*cos(pitch)+y*sin(pitch),u=x*cos(yaw)+d*sin(yaw);
   return new V(u*cos(roll)-v*sin(roll),u*sin(roll)+v*cos(roll),d*cos(yaw)-x*sin(yaw));
  }
 }
 static final V X=new V(1,0,0),Y=new V(0,1,0),Z=new V(0,0,1);
 final Garden g;final boolean slim;
 final double t,atk,hit,walk,step,advance,s,x,y,lift,slam,breath,yaw;
 Champion(Garden scene,boolean slim,double time,double strike){
  g=scene;this.slim=slim;t=time;atk=strike;hit=atk-HIT;
  advance=pow(clamp1(t/ARRIVE),1.45)*(.94+.06*ease((t-4.5)/2.3));
  walk=1-ease((t-ARRIVE+.72)/.72);step=t*PI/.425;
  lift=ease(atk/.32)*(1-ease((atk-.32)/.215));
  slam=ease((atk-.35)/.19)*(1-ease((atk-.79)/.81));
  breath=sin(t*2.75)*.16;
  s=min(g.h/905.,g.w/1490.)*mix(2.63,19.75,advance);
  x=mix(.55,.685,advance)*g.w+s*(.38*sin(step)*walk-1.8*slam);
  y=g.h*mix(.718,.886,advance)+s*.18*walk*cos(step*2);
  yaw=-.21+.14*walk*sin(step)+.12*lift-.25*slam;
 }
 double px(V p){return x+s*p.x;}
 double py(V p){return y+s*(.993*p.y+.118*p.z);}
 double depth(V p){return .993*p.z-.118*p.y;}
 void face(int u,int v,int w,int h,V a,V dx,V dy,int c){
  g.out.quad(2,u,v,w,h,px(a),py(a),s*dx.x,py(dx)-y,s*dy.x,py(dy)-y,c);
 }
 // Face UV layout follows each skin cuboid, including the jacket, hat and sleeves.
 void box(V center,V r,V d,V f,int u,int v,int W,int H,int D,int start,int rows,boolean layer){
  V a=center.sub(r.plus(d).plus(f).mul(.5));
  if((!layer||start==0)&&depth(d)<-.001)face(u+D,v,W,D,a,r,f,0xfffff3ee);
  if((!layer||start+rows==H)&&depth(d)>.001)face(u+D+W,v,W,D,a.plus(d).plus(f),r,f.mul(-1),0xff96636d);
  if(depth(r)<-.001)face(u,v+D+start,D,rows,a,f,d,0xffce8888);
  else if(depth(r)>.001)face(u+D+W,v+D+start,D,rows,a.plus(r).plus(f),f.mul(-1),d,0xffda9998);
  if(depth(f)>0)face(u+D,v+D+start,W,rows,a.plus(f),r,d,-1);
  else face(u+2*D+W,v+D+start,W,rows,a.plus(r),r.mul(-1),d,0xffab8391);
 }
 void body(V p,double yrot,double pitch,double roll,int w,int h,int d,int u,int v,int ou,int ov,double extra){
  V r=X.rotate(yrot,pitch,roll),down=Y.rotate(yrot,pitch,roll),f=Z.rotate(yrot,pitch,roll);
  box(p,r.mul(w),down.mul(h),f.mul(d),u,v,w,h,d,0,h,false);
  box(p,r.mul(w+extra),down.mul(h+extra),f.mul(d+extra),ou,ov,w,h,d,0,h,true);
 }
 void panel(V a,V dx,V dy,int color){
  g.out.quad(1,249,701,4,4,px(a),py(a),s*dx.x,py(dx)-y,s*dy.x,py(dy)-y,color);
 }
 void band(V mid,V r,V d,V f,double width,double high,double deep,int front,int side,int edge){
  r=r.mul(width);d=d.mul(high);f=f.mul(deep);
  var a=mid.sub(r.plus(d).plus(f).mul(.5));
  if(depth(d)<0)panel(a,r,f,edge);else panel(a.plus(d),r,f,side);
  if(depth(r)<0)panel(a,f,d,side);else panel(a.plus(r),f,d,side);
  panel(depth(f)>0?a.plus(f):a,r,d,front);
 }
 void joint(V from,V to,int w,int u,int v,int ou,int ov,int start){
  V axis=to.sub(from),d=axis.unit(),f=X.rotate(yaw,0,0).cross(d).unit(),r=d.cross(f),mid=from.plus(to).mul(.5);
  box(mid,r.mul(w),axis.plus(d.mul(.94)),f.mul(4),u,v,w,12,4,start,6,false);
  box(mid,r.mul(w+.35),axis.plus(d.mul(1.03)),f.mul(4.35),ou,ov,w,12,4,start,6,true);
 }
 void leg(int side,double hip){
  double stride=cos(step)*walk*side,up=max(0,side*sin(step))*walk;
  int u=side<0?0:16,v=side<0?16:48;
  double pitch=.48*stride-.18*slam;
  V joint=new V(side*2.04,hip,0),axis=Y.rotate(yaw,pitch,side*.075*slam);
  body(joint.plus(axis.mul(5.98)),yaw,pitch,side*.075*slam,4,12,4,u,v,0,side<0?32:48,.24);
 }
 void scarf(V p,boolean wrap){
  if(wrap){
   double xx=px(p),yy=py(p);
   g.out.quad(8,1911,530,29,16,xx-5*s,yy-1.65*s,10.3*s,.56*s,0,2.36*s,0xffffddc7);
   g.out.quad(8,1940,530,27,14,xx-4.45*s,yy-.59*s,9.12*s,-.66*s,.26*s,1.96*s,0xffffebdf);
   return;
  }
  for(int k=0;k<2;k++){
   double ox=px(p)+s*2.9,oy=py(p);
   for(int i=0;i<16;i++){
    double j=(i+1)/16.,amp=j*(1+.32*sin(t*1.72)),len=(k==0?13.4:18.6)+2*walk-2*slam;
    double nx=px(p)+s*(2.9+j*len),ny=py(p)+s*j*(k==0?4.8:-1.7)+s*amp*(sin(j*6.6-t*4.8+k)*1.22+cos(j*10-t*3.4)*.83+5*slam);
    double width=s*(k==0?1.25:2.13)*(1-.24*j);
    g.out.quad(8,1910+i*5,530,5,16,ox,oy,nx-ox+s*.04,ny-oy,0,width,k==0?0xffa3818d:0xfffff3e8);
    ox=nx;oy=ny;
   }
   for(int q=0;q<4;q++)line(g,ox,oy+q*s*.43,ox+s*.91,oy+q*s*.43+s*.37*sin(q+t*5),s*.12,0xffd84338);
  }
 }
 void arm(V shoulder,V elbow,V hand,int side){
  int u=side<0?40:32,v=side<0?16:48,ou=side<0?40:48,ov=side<0?32:48;
  joint(shoulder,elbow,slim?3:4,u,v,ou,ov,0);joint(elbow,hand,slim?3:4,u,v,ou,ov,6);
 }
 void line2(double x1,double y1,double x2,double y2,double w,int c){line(g,x1,y1,x2,y2,w,c);}
 void shaft(double x0,double y0,double a,double from,double to,double across,double width,int c){
  double co=cos(a)*s,si=sin(a)*s;
  line2(x0+from*co-across*si,y0+from*si+across*co,x0+to*co-across*si,y0+to*si+across*co,s*width,c);
 }
 // Fallback for offline renderers and unavailable item registries.
 void steel(double x0,double y0,double a,double length,boolean mace){
  double r=length/s;
  shaft(x0,y0,a,-.5*r,.5*r,0,1.02,0xff1b1623);shaft(x0,y0,a,-.5*r,.5*r,-.07,.65,0xff725263);
  shaft(x0,y0,a,-.49*r,.43*r,-.29,.15,0xffe49570);
  for(double j=-.45;j<.32;j+=.19)shaft(x0,y0,a,j*r,j*r+.55,0,1.17,0xffd99366);
  if(!mace){
   for(int i=0;i<8;i++){
    double f=i/8.,d=(1-f)*2.1+.22;
    shaft(x0,y0,a,r*.29+f*.21*r,r*.29+(f+.13)*.21*r,0,d,0xff4a394c);
    shaft(x0,y0,a,r*.29+f*.21*r,r*.29+(f+.13)*.21*r,-d*.37,d*.23,0xffd6c2db);
   }
   return;
  }
  double q=r*.297;
  int[] metal={0xff3f3142,0xffd2d5ed,0xff9da2bf,0xff44435f,0xff6d738f,0xff343346,0xffb2bdd5,0xffe9e6fd,0xff5e576d};
  for(int i=0;i<9;i++){
   double w=(i==0||i==8)?5.8:(i==1||i==2||i==6||i==7)?7.37:6.3;
   shaft(x0,y0,a,q-3.15+i*.7,q-2.42+i*.7,0,w,metal[i]);
   shaft(x0,y0,a,q-3.15+i*.7,q-2.42+i*.7,-w*.39,w*.18,0xff534766);
   shaft(x0,y0,a,q-3.15+i*.7,q-2.42+i*.7,w*.44,w*.118,0xfffee6dc);
  }
  shaft(x0,y0,a,q-1.45,q+1.45,0,3.2,0xff31314a);
  shaft(x0,y0,a,q-1,q+1,0,2.1,0xff8394c9);shaft(x0,y0,a,q-.5,q+.5,0,1.05,0xffefe8ff);
 }
 void item(int i,double x0,double y0,double a,double length){
  if(!renderItem(g,i,x0,y0,a,length))steel(x0,y0,a,length,i==0);
 }
 void sparks(double xx,double yy,boolean impact){
  double power=impact?exp(-hit*5):(.23+.77*walk)*(.75+.25*cos(t*38));
  g.glow(xx,yy,(impact?33:10)*s,color(0xff4810,power));
  g.glow(xx,yy,(impact?16:4)*s,color(0xffef90,power));
  haze(g,xx,yy+1.8*s,(impact?16:4)*s,7*s,color(0xff771d,power*.64));
  for(int i=0;i<(impact?54:19);i++){
   double dur=impact?.35+.52*rand(i):.19+.22*rand(i),age=impact?hit/dur:frac(t/dur+rand(i+1));
   if(age<0||age>1||(!impact&&walk<.01&&i>3))continue;
   double dx=(impact?rand(i+122)*2-1:rand(i+122)*1.45-.45)*(impact?16:6),dy=(impact?32:9)*rand(i+823);
   double u=xx+dx*age*s,v=yy-s*dy*age*(1-age)+s*(rand(i+7)-.5)*age*3;
   double f=(impact?.052:.10);
   line2(u,v,u-s*f*dx,v+f*s*dy*(1-2*age),s*(.061+rand(i+18)*.11),color(i%3==0?0xffd574:0xff7825,(1-age*age)*(impact?1:.4+walk)));
  }
 }
 void shock(double u,double v){
  if(hit<0||hit>.94)return;
  double k=hit/.94,fade=(1-k)*(1-k);
  if(hit<.18)g.fill(0,0,g.w,g.h,color(0xffe2ca,.3*exp(-21*hit)));
  for(int i=0;i<38;i++){
   double a=PI*i/19,b=a+PI/19,r=s*(1+19*sqrt(k));
   line2(u+r*cos(a),v+r*.18*sin(a),u+r*cos(b),v+r*.18*sin(b),s*.25*fade,color(0xffae71,fade));
  }
  for(int i=0;i<9;i++)bolt(g,u,v,(rand(i+16)-.5)*s*31,(rand(i+52)-.5)*s*7,fade,i*18,6,s*.10);
  sparks(u,v,true);
 }
 void pose(){
  double hip=-12+.52*walk*abs(cos(step))+3.3*slam-.3*lift,top=hip-11.62+1.8*slam+breath;
  V neck=new V(-1.8*slam,top,1.8+3.4*slam);
  haze(g,x,y+.15*s,24*s,4.4*s,0xec100711);
  for(int side:new int[]{-1,1}){
   double u=x+s*side*2.55;
   haze(g,u,y,8*s,1.72*s,0xff050308);
   haze(g,u,y+4*s,6.5*s,11.5*s,0xaf180f20);
  }
  haze(g,x,y-16*s,35*s,39*s,0x68ff3014);
  scarf(neck,false);
  V trailing=new V(7.03+.53*sin(step)*walk,top+11.28-.43*walk,1.5);
  V grip=new V(-5.25-lift*1.32-slam*3.7,top+4.75-7.35*lift+3.14*slam+.25*walk*sin(step),5+1.8*slam);
  double tx=px(trailing),ty=py(trailing);
  double ang=1.079+.061*walk*sin(step)+.04*sin(t*1.84);
  arm(new V(5.05,top+.84,-.35),new V(6.34,top+5.8,.43),trailing,1);
  // Use the same vanilla item stack renderer as the mace. Keep the shaft
  // through the palm while the shoulder bobs and the point trails on stone.
  double length=20*.85*s,handY=ty-.70*s;
  double tipReach=min(.88*length,max(.63*length,(y-handY)/sin(ang)));
  double offset=tipReach-.5*length;
  item(1,tx+cos(ang)*offset,handY+sin(ang)*offset,ang,length);
  double tipY=handY+sin(ang)*tipReach;
  if(walk>.03&&abs(tipY-y)<.57*s)sparks(tx+cos(ang)*tipReach,y,false);
  int front=cos(step)*walk>.24?1:-1;
  leg(-front,hip);leg(front,hip);
  body(new V(-.92*slam,(top+hip)/2,1.2*slam),yaw,-.35*slam,-.13*slam,8,12,4,16,16,16,32,.35);
  body(new V(-.78-2.1*slam,top-4.12+.63*slam,1.22+3.75*slam),yaw+.094+.13*sin(t*1.22)-.15*lift,-.085+.09*lift-.46*slam+.039*sin(step)*walk,.022*cos(t*1.54),8,8,8,0,0,32,0,.64);
  scarf(neck,true);
  arm(new V(-5.1-1.66*slam,top+.99,1+2.45*slam),new V(-6.72-lift*1.02-slam*1.97,top+6.97-3.73*lift,3.55+1.6*slam),grip,-1);
  double mx=px(grip),my=py(grip);
  double a=mix(-2.066+.025*sin(t*2)-.054*walk*cos(step),-1.788,lift);
  a=mix(a,-PI-asin(clamp1((y-my-3.58*s)/(11.76*s))),slam);
  double ux=mx+cos(a)*11.76*s,uy=my+sin(a)*11.76*s;
  if(atk>.35&&atk<.55)for(int j=1;j<7;j++){
   double q=a+.12*j;
   line2(mx+cos(q)*9*s,my+sin(q)*9*s,mx+cos(q)*14.5*s,my+sin(q)*14.5*s,s*1.3,color(0xffbe86,.055*(7-j)));
  }
  g.glow(ux,uy,12*s,0x50e8878c);
  double reach=mix(3.65,5.73,slam);item(0,mx+cos(a)*reach*s,my+sin(a)*reach*s,a,mix(15.9,18.7,slam)*s);
  if(hit>=0&&hit<.94)shock(.685*g.w-18.43*s,y);
 }
}
