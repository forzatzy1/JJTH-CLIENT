package dev.forzatzy.aurora;
import java.io.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.*;
import static java.lang.Math.*;
final class Spirit {
 static final Spirit[] all=new Spirit[10];
 static Spirit get(int i){if(all[i]==null)all[i]=new Spirit(i);return all[i];}
 static final int[][] sides={{0,2,3,1},{4,5,7,6},{0,4,6,2},{1,3,7,5},{0,1,5,4},{2,6,7,3}};
 final Bone[] bones;
 final int id;
 BufferedImage icon;
 static float[] read(DataInputStream in,int k)throws IOException{return new float[]{in.readShort()/(float)k,in.readShort()/(float)k,in.readShort()/(float)k};}
 static void matrix(float[] m,float x,float y,float z,double a,double b,double c,float sx,float sy,float sz){
  a=toRadians(a);b=toRadians(b);c=toRadians(c);
  double u=cos(a),v=sin(a),w=cos(b),r=sin(b),p=cos(c),q=sin(c);
  m[0]=(float)(p*w*sx);m[1]=(float)((p*r*v-q*u)*sy);m[2]=(float)((p*r*u+q*v)*sz);m[3]=x;
  m[4]=(float)(q*w*sx);m[5]=(float)((q*r*v+p*u)*sy);m[6]=(float)((q*r*u-p*v)*sz);m[7]=y;
  m[8]=(float)(-r*sx);m[9]=(float)(w*v*sy);m[10]=(float)(w*u*sz);m[11]=z;
 }
 static void point(float[] m,float x,float y,float z,float[] out,int offset){
  for(int j=0;j<3;j++)out[offset+j]=m[4*j]*x+m[4*j+1]*y+m[4*j+2]*z+m[4*j+3];
 }
 static class Bone{
  int parent,gait;
  float[] offset,rot,local=new float[12],world=new float[12],v=new float[9],pts,draw;
  float[][] keys=new float[3][];
  int[] rgb;
  Bone(DataInputStream in)throws IOException{
   parent=in.readByte();gait=in.readByte();offset=read(in,512);rot=read(in,80);
   for(int i=0;i<3;i++){
    float[] k=keys[i]=new float[in.readUnsignedByte()*4];
    for(int j=0;j<k.length;j+=4){k[j]=in.readUnsignedShort();System.arraycopy(read(in,i==1?64:512),0,k,j+1,3);}
   }
   rgb=new int[in.readUnsignedShort()];pts=new float[rgb.length*24];draw=pts.clone();
   for(int i=0;i<rgb.length;i++){
    float[] a=read(in,512),b=read(in,512),o=read(in,512),r=read(in,80);
    matrix(local,o[0],o[1],o[2],r[0],r[1],r[2],1,1,1);
    for(int j=0;j<8;j++)point(local,((j&1)==0?a:b)[0]-o[0],((j&2)==0?a:b)[1]-o[1],((j&4)==0?a:b)[2]-o[2],draw,24*i+3*j);
    rgb[i]=in.readUnsignedByte()<<16|in.readUnsignedByte()<<8|in.readUnsignedByte();
   }
   System.arraycopy(draw,0,pts,0,pts.length);
  }
  void pose(float[] m,float t,float walk,float step){
   for(int i=0;i<3;i++){
    float[] k=keys[i];int l=0;
    while(l+4<k.length&&k[l+4]<=t)l+=4;
    int h=min(k.length-4,l+4);float f=h<=l?0:max(0,(t-k[l])/(k[h]-k[l]));
    for(int j=0;j<3;j++)v[i*3+j]=k.length==0?(i==2?1:0):k[l+1+j]+f*(k[h+1+j]-k[l+1+j]);
   }
   double stride=gait*walk*sin(step);
   matrix(local,offset[0]+v[0],offset[1]+v[1]+(float)max(0,stride)*.92f,offset[2]+v[2]+(float)stride*1.4f,
    rot[0]+v[3]+stride*27,rot[1]+v[4],rot[2]+v[5],v[6],v[7],v[8]);
   for(int j=0;j<12;j++){
    int a=j&12,b=j&3;world[j]=m[a]*local[b]+m[a+1]*local[b+4]+m[a+2]*local[b+8]+(b==3?m[a+3]:0);
   }
   for(int j=0;j<pts.length;j+=3)point(world,pts[j],pts[j+1],pts[j+2],draw,j);
  }
  void emit(Companion.Surface s){
   for(int i=0;i<rgb.length;i++)for(int[] q:sides){
    int o=i*24,a=o+3*q[0],b=o+3*q[1],c=o+3*q[2],d=o+3*q[3];
    float x=draw[b]-draw[a],y=draw[b+1]-draw[a+1],z=draw[b+2]-draw[a+2],u=draw[d]-draw[a],v=draw[d+1]-draw[a+1],w=draw[d+2]-draw[a+2];
    float nx=y*w-z*v,ny=z*u-x*w,nz=x*v-y*u,len=(float)sqrt(nx*nx+ny*ny+nz*nz);
    if(len>1e-10)s.quad(draw,a,b,c,d,rgb[i],nx/len,ny/len,nz/len);
   }
  }
 }
 Spirit(int id){
  this.id=id;
  try(var in=new DataInputStream(new BufferedInputStream(Spirit.class.getResourceAsStream("/assets/jjth/companions/spirit"+id+".bin")))){
   bones=new Bone[in.readUnsignedByte()];for(int i=0;i<bones.length;i++)bones[i]=new Bone(in);
   if(in.read()!=-1)throw new IOException();
  }catch(IOException e){throw new UncheckedIOException(e);}
 }
 static void render(Companion c,Companion.Surface s,PetFollow.Frame frame){
  if(c.id>=6){for(int j=0;j<12;j+=2)c.origin[j]*=-1;get(c.id-6).show(c.origin,s,frame.time(),frame.walk(),frame.step());}
 }
 synchronized void show(float[] m,Companion.Surface s,float time,float walk,float step){
  boolean air=Festival.fly(id);
  float scale=air?.042f:.044f;
  for(int j=0;j<12;j++)if(j%4!=3)m[j]*=scale;
  if(air)m[7]+=.31f;
  else m[7]-=(float)abs(sin(step))*walk*(id==8?.17f:.038f);
  for(Bone b:bones){b.pose(b.parent<0?m:bones[b.parent].world,(time%6)*1000,walk,step);b.emit(s);}
 }
 record Face(float depth,Polygon shape,int color){}
 BufferedImage image(){
  if(icon!=null)return icon;
  var faces=new ArrayList<Face>();float[] m=new float[12];matrix(m,0,0,0,13,-22,0,1,-1,-1);
  show(m,(v,a,b,c,d,rgb,x,y,z)->{
   if(z<0)return;
   Polygon p=new Polygon();for(int k:new int[]{a,b,c,d})p.addPoint(round(v[k]*600),round(v[k+1]*600));
   float l=min(1.15f,.77f+.24f*z-.32f*y-.12f*x);
   faces.add(new Face(v[a+2]+v[c+2],p,min(255,round((rgb>>16)*l))<<16|min(255,round((rgb>>8&255)*l))<<8|min(255,round((rgb&255)*l))));
  },.45f,0,0);
  faces.sort(Comparator.comparingDouble(Face::depth));Rectangle bounds=faces.get(0).shape.getBounds();for(Face f:faces)bounds.add(f.shape.getBounds());
  icon=new BufferedImage(300,240,2);var g=icon.createGraphics();double k=min(288./bounds.width,228./bounds.height);g.translate(150,120);g.scale(k,k);g.translate(-bounds.getCenterX(),-bounds.getCenterY());
  for(Face f:faces){g.setColor(new Color(f.color));g.fill(f.shape);g.draw(f.shape);}g.dispose();return icon;
 }
}
