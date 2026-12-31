import hashlib,struct,sys,zipfile,pathlib
src=pathlib.Path(sys.argv[1]); dst=pathlib.Path(sys.argv[2]); digest=lambda b:hashlib.sha256(b).hexdigest()
assert digest(src.read_bytes())=='bca74487b0c2335696cd8b0e6f2489377b14fc4b7d7ed697963a0d1e95a061f1'
old=b'1.0.0-beta.3+1.20.1'; new=b'1.0.0-beta.4+1.20.1'
mixin='salad/eggs/mixin/FallingEggMixin.class'
with zipfile.ZipFile(src) as z, zipfile.ZipFile(dst,'w') as out:
 for item in z.infolist():
  b=z.read(item.filename)
  if item.filename==mixin:
   assert b[717:727]==b'\x01\x00\x07require'
   assert b[727:732]==b'\x03\x00\x00\x00\x04'
   # Index 29 is unique Integer 4, used by Redirect.require via annotation.
   assert b.count(b'\x00\x1cI\x00\x1d')==1
   b=b[:731]+b'\x03'+b[732:]
  if item.filename in ('META-INF/MANIFEST.MF','META-INF/mods.toml'):
   assert b.count(old)==1; b=b.replace(old,new)
  out.writestr(item,b)
with zipfile.ZipFile(src) as z,zipfile.ZipFile(dst) as out:
 assert not out.testzip()
 assert z.namelist()==out.namelist()
 diffs=[n for n in z.namelist() if z.read(n)!=out.read(n)]
 assert set(diffs)=={mixin,'META-INF/MANIFEST.MF','META-INF/mods.toml'}
 for n in diffs: print(n,digest(out.read(n)))
 assert [i for i,(a,b) in enumerate(zip(z.read(mixin),out.read(mixin))) if a!=b]==[731]
print('JAR SHA256',digest(dst.read_bytes()))
