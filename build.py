"""JJTH Fabric 1.21.11. Python 3.10+, JDK 21 or later on PATH."""
import io,os,subprocess,sys,urllib.request,zipfile,json,hashlib,shutil
from pathlib import Path
os.chdir(Path(__file__).resolve().parent)
cache=Path('cache');cache.mkdir(exist_ok=True)
def get(name,url,sha=None):
 p=cache/name
 if not p.exists() or (sha and hashlib.sha1(p.read_bytes()).hexdigest()!=sha):
  print('Downloading',name)
  with urllib.request.urlopen(url,timeout=120) as src: data=src.read()
  if sha and hashlib.sha1(data).hexdigest()!=sha:raise ValueError(name)
  p.write_bytes(data)
 return p
mc=cache/'mc.jar'
if not mc.exists():
 info=json.load(open('client.json'))
 original=get('client.jar',info['url'],info['sha1'])
 base='https://maven.fabricmc.net/net/fabricmc/'
 mapper=get('remap.jar',base+'tiny-remapper/0.11.2/tiny-remapper-0.11.2-fat.jar')
 maps=get('maps.jar',base+'intermediary/1.21.11/intermediary-1.21.11-v2.jar')
 tiny=cache/'mappings.tiny'
 tiny.write_bytes(zipfile.ZipFile(maps).read('mappings/mappings.tiny'))
 subprocess.run(['java','-jar',mapper,original,mc,tiny,'official','intermediary','--ignoreConflicts'],check=True)
libs=[mc]+[get(n,*args) for n,args in json.load(open('dependencies.json')).items()]
def extract(archive):
 for n in archive.namelist():
  if n.startswith('META-INF/jars/') and n.endswith('.jar'):
   p=cache/Path(n).name
   if p in libs:continue
   p.write_bytes(archive.read(n));libs.append(p)
   with zipfile.ZipFile(p) as sub:extract(sub)
with zipfile.ZipFile('Tempest.jar') as base:extract(base)
cp=os.pathsep.join(map(str,libs))
classes=Path('classes');shutil.rmtree(classes,ignore_errors=True);classes.mkdir()
sources=sorted(Path('src/main/java').rglob('*.java'))
(cache/'sources').write_text(''.join(p.as_posix()+'\n' for p in sources))
javac=['javac','--release','21','-g:none','-proc:none','-encoding','UTF-8']
subprocess.run(javac+['-cp',cp,'-d',classes,'@cache/sources'],check=True)
# Preserve existing class files outside the feature changes unless --full is requested.
names=set('Rewards Market Purse Extras Locker Loadout Wardrobe Shop Gallery Link Festival Badges WorldBadge TabBadge Sets'.split())
dest=Path('JJTH-Client-V1.0.0-Blood-Moon-Fabric-1.21.11.jar')
replace={}
for root in [classes,Path('src/main/resources')]:
 for f in root.rglob('*'):
  if f.is_file() and (root!=classes or '--full' in sys.argv or f.stem.split('$')[0] in names):
   replace[f.relative_to(root).as_posix()]=f
# Retain the original compressed streams for unchanged textures and nested libraries.
import struct
with zipfile.ZipFile('Tempest.jar') as old,zipfile.ZipFile(dest,'w',compression=zipfile.ZIP_DEFLATED,compresslevel=9) as out:
 for info in old.infolist():
  if info.filename in replace or ('--full' in sys.argv and info.filename.endswith('.class')):continue
  old.fp.seek(info.header_offset)
  h=old.fp.read(30);n,m=struct.unpack_from('<HH',h,26)
  if info.flag_bits&8:out.writestr(info.filename,old.read(info));continue
  info.header_offset=out.fp.tell()
  out.fp.write(h+old.fp.read(n+m+info.compress_size));out.filelist.append(info)
  out.NameToInfo[info.filename]=info;out.start_dir=out.fp.tell()
 for n,p in sorted(replace.items()):out.write(p,n)
with zipfile.ZipFile(dest) as z:
 assert not z.testzip()
print(dest,dest.stat().st_size)
if '--test' in sys.argv:
 cp=str(dest)+os.pathsep+cp
 subprocess.run(javac+['-cp',cp,'-d',cache,'test/Check.java'],check=True)
 subprocess.run(['java','-ea','-cp',str(cache)+os.pathsep+cp,'dev.forzatzy.aurora.Check'],check=True)
 subprocess.run(javac+['-cp',cp,'-d',cache,'test/Smoke.java'],check=True)
 subprocess.run(['java','-ea','-cp',str(cache)+os.pathsep+cp,'dev.forzatzy.aurora.Smoke'],check=True)
