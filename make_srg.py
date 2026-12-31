"""Create local official-name → Forge SRG-member mappings, from verified upstream sources.
Do not redistribute Minecraft's original mappings or game artifacts.
"""
from pathlib import Path
import zipfile,re,json
lines=Path('named-to-obf.tiny').read_text().splitlines()[1:]
cls={x.split('\t')[1]:x.split('\t')[2] for x in lines if x.startswith('c\t')}
raw=zipfile.ZipFile(next(Path('forge-deps').glob('mcp_config*.zip'))).read('config/joined.tsrg').decode().splitlines()
fields={};methods={};owner=None
for l in raw[1:]:
 if not l.startswith('\t'): owner=l.split()[0]
 elif not l.startswith('\t\t'):
  p=l.split()
  if len(p)==3: fields[owner,p[0]]=p[1]
  elif len(p)==4: methods[owner,p[0],p[1]]=p[2]

def od(desc):return re.sub(r'L([^;]+);',lambda m:'L'+cls.get(m[1],m[1])+';',desc)
allm={};allf={};srg=[];tiny=['tiny\t2\t0\tofficial\tsrg'];c=None;oc=None;counts=[0,0]
for l in lines:
 t=l.split('\t')
 if l.startswith('c\t'):
  c=t[1];oc=t[2];tiny.append(f'c\t{c}\t{c}');srg.append(f'CL: {c} {c}')
 elif l.startswith('\tf\t'):
  desc,n,o=t[2:5];sr=fields.get((oc,o))
  if sr is None or sr==n:continue
  allf[c,n]=sr;tiny.append(f'\tf\t{desc}\t{n}\t{sr}');srg.append(f'FD: {c}/{n} {c}/{sr}');counts[0]+=1
 elif l.startswith('\tm\t'):
  desc,n,o=t[2:5];sr=methods.get((oc,o,od(desc)))
  if sr is None or sr==n or n.startswith('<'):continue
  allm[c,n,desc]=sr;tiny.append(f'\tm\t{desc}\t{n}\t{sr}');srg.append(f'MD: {c}/{n} {desc} {c}/{sr} {desc}');counts[1]+=1
Path('official-to-srg.srg').write_text('\n'.join(srg)+'\n')
Path('official-to-srg.tiny').write_text('\n'.join(tiny)+'\n')
print('Mapped fields, methods',counts)
# Save exact hook member mappings for review, resolving inherited vanilla members by own declared parent.
requests={
 'net/minecraft/world/level/dimension/end/EndDragonFight':{'fields':['level','portalLocation','dragonKilled','previouslyKilled'],'methods':['setDragonKilled','spawnNewGateway']},
 'net/minecraft/server/level/ServerPlayerGameMode':{'fields':['level','player','isDestroyingBlock','destroyPos'],'methods':['getGameModeForPlayer','isCreative','handleBlockBreakAction','tick']},
 'net/minecraft/world/entity/item/FallingBlockEntity':{'fields':['blockData'],'methods':['tick']},
 'net/minecraft/world/entity/Entity':{'methods':['spawnAtLocation']},
 'net/minecraft/world/level/Level':{'methods':['setBlockAndUpdate']}}
for k,v in requests.items():
 print(k, {f:allf[k,f] for f in v.get('fields',[])}, [(n,d,s) for (o,n,d),s in allm.items() if o==k and n in v.get('methods',[])])
