package dev.forzatzy.aurora;
import java.nio.file.*;
final class Festival{
 static final String[] names={"Aria Jellyfish","Bamboo Panda","Chopper","Ember Phoenix","Frost Cerberus","Gilded Firebird","Jade Lion","Mist Shiba","Moonbell Hare","Nimbus Whale"};
 static int selected=-2;
 static boolean pets;
 static String warning="";
 static boolean fly(int n){return n==0||n==3||n==5||n==9;}
 static Path path(){return Coins.dir().resolve("spirit-pet.txt");}
 static int current(){
  if(selected==-2){selected=-1;try{int id=Integer.parseInt(Files.readString(path()).strip());if(id>=0&&id<10)selected=id;}catch(Exception ignored){}}
  return selected>=0&&!Market.has(42+selected)?-1:selected;
 }
 static void select(Panel p,int id){
  selected=id;if(p!=null)p.dirty=true;warning="";
  try{Files.createDirectories(path().getParent());Files.writeString(path(),id+"\n");}catch(Exception ex){warning="Could not save selection";}
 }
 // The existing outfit sequence byte travels over both transports.
 // Eleven pet states and 22 shield states fit in one byte. Keep
 // the local replay counter above that byte for snapshot invalidation.
 static int pack(int play,int pet,int shield){
  int s=shield>=64&&shield<=84?shield-63:0;
  if(s==0&&(play&1)!=0)s=22;
  return 11*s+(pet>=0&&pet<10?pet+1:0);
 }
 static int sequence(int play){return play<<8|pack(play,current(),Loadout.shieldId());}
 static int remote(int value){return value<0||value>252?-1:value%11-1;}
 static int shield(int value){return value>=11&&value<242?63+value/11:-1;}
 static int comparable(int value,long began,byte[] data,long lag){
  if(data[3]<0)return value;
  long age=Wire.ticks(data)*50000000L+Math.clamp(lag,0L,10000L)*1000000L;
  return System.nanoTime()-began-age>430000000L?-1:value;
 }
 static int mask(int original,boolean preview,int player,int entity,int play){
  if(preview&&classic&&Shop.tryOn)return original&Integer.MAX_VALUE;
  int id=preview||player==entity?current():remote(play);
  if(id<0||id>9)return original&Integer.MAX_VALUE;
  return Integer.MIN_VALUE|(1<<(fly(id)?29:27))|id;
 }
 static int model(int id,int mask){return mask<0?6+(mask&15):id;}
 static void types(Panel p,int x,int y,int w,String[] labels,int group,java.util.function.IntConsumer apply){
  if(group!=3)Shop.previous=group;
  p.segment(x+74,y,w-74,new String[]{"Capes","Shields"},group==3?1:0,i->{
   apply.accept(i==1?3:Shop.previous);p.dirty=true;
  });
 }
 static boolean classic;
 static boolean open(Wardrobe w){return w.tab==7&&pets;}
 static void resetTab(){pets=classic=false;}
 static void accepted(int id){if(Sets.group(id)==4&&current()>=0)select(null,-1);}
 static void tabs(Panel p,int x,int y,int w,String[] names,int group,java.util.function.IntConsumer pick,Wardrobe owner){
  classic=!pets&&group==4;
  p.segment(x,y,w,names,pets?4:group,i->{
   pets=i==4;classic=false;
   if(pets){Shop.tryOn=false;owner.plain=false;owner.angle=0;p.dirty=true;}
   else pick.accept(i);
  });
  if(pets||classic)p.segment(610,26,244,new String[]{"Spirit Festival","Classic"},pets?0:1,i->{
   pets=i==0;classic=!pets;owner.plain=false;p.dirty=true;
   if(classic)pick.accept(4);else{Shop.tryOn=false;owner.angle=0;}
  });
 }
 static boolean particles(Wardrobe w){
  if(!open(w))return false;
  Panel p=w.p;
  tabs(p,188,122,600,Shop.GROUP,4,i->{
   int[] pool=Styles.all()[i];int selectedId=Shelves.picked(Loadout.mask(),pool);
   if(pool.length>0)Shop.pick(w,selectedId<0?pool[0]:selectedId);
  },w);
  return capes(w);
 }
 static boolean skip(Wardrobe w,int n){return open(w);}
 static boolean preview(Wardrobe w){
  if(!open(w))return false;
  Panel p=w.p;p.card(811,122,377,578);
  p.center("SPIRIT FESTIVAL",999,163,15,0x86eaff,true,345);
  p.center(current()<0?"Choose a pet":names[selected],999,201,23,0xf4fbff,true,345);
  p.center(!Market.note.isEmpty()?Market.note:warning.isEmpty()?current()<0?"Click a card to equip":fly(selected)?"Flies beside you":"Follows on the ground":warning,999,598,16,0xb8cfe2,false,344);
  p.button(839,632,321,42,"Unequip",false,()->select(p,-1));return true;
 }
 static boolean capes(Wardrobe w){
  if(!open(w))return false;
  Panel p=w.p;
  p.g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
  for(int i=0;i<10;i++){
   int id=i,x=188+i%2*305,y=174+i/2*106;
   boolean on=current()==i,hot=p.zone(x,y,294,96,()->{p.dirty=true;if(Market.choose(id+42))select(p,on?-1:id);});
   Closet.choice(p,x,y,294,96,on,hot);
   p.g.drawImage(Spirit.get(i).image(),x+2,y+4,110,88,null);
   p.text(names[i],x+115,y+35,17,on||hot?0x89ebff:0xf5fbff,true);
   p.text(!Market.has(42+id)?Market.label(42+id):on?"Equipped":fly(id)?"Flying":id==8?"Hopping":"Walking",x+115,y+63,14,!Market.has(42+id)?0xffd369:on?0x77ecc2:0xabc5df,false);
  }
  return true;
 }
}
