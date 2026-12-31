from pathlib import Path
s=Path('official-to-srg.tiny').read_text()
fields={'level':'Lnet/minecraft/server/level/ServerLevel;','portalLocation':'Lnet/minecraft/core/BlockPos;','dragonKilled':'Z','previouslyKilled':'Z','player':'Lnet/minecraft/server/level/ServerPlayer;','isDestroyingBlock':'Z','destroyPos':'Lnet/minecraft/core/BlockPos;'}
maps={}
for l in Path('mixin-members.srg').read_text().splitlines():
 a=l.split();owner,n=a[1].rsplit('/',1);dest=a[2 if a[0]=='FD:' else 3].rsplit('/',1)[1]
 member=f'\tf\t{fields[n]}\t{n}\t{dest}' if a[0]=='FD:' else f'\tm\t{a[2]}\t{n}\t{dest}'
 maps.setdefault(owner,[]).append(member)
for owner,items in maps.items():s+=f'c\t{owner}\t{owner}\n'+'\n'.join(items)+'\n'
Path('reobf-all.tiny').write_text(s)
