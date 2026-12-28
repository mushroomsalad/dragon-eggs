import urllib.request as u, json,hashlib,concurrent.futures,os
def fetch(l):
 name=l['name'];g,a,v=name.split(':');f=f'{a}-{v}.jar';p=g.replace('.','/')+'/'+a+'/'+v+'/'+f
 data=u.urlopen('https://maven.fabricmc.net/'+p).read()
 if 'sha256' in l: assert hashlib.sha256(data).hexdigest()==l['sha256']
 open('lib/'+f,'wb').write(data)
os.makedirs('lib',exist_ok=True)
ls=next(i for i in json.load(open('loaders.json')) if i['loader']['version']=='0.20.1');libs=ls['launcherMeta']['libraries']['common']+[dict(name=ls['loader']['maven'])]
with concurrent.futures.ThreadPoolExecutor(10) as pool:list(pool.map(fetch,libs))
