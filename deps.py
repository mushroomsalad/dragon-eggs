import urllib.request,hashlib,json
def get(url):
 return urllib.request.urlopen(url).read()
url=next(v["url"] for v in json.loads(get("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"))["versions"] if v["id"]=="26.4.1")
info=json.loads(get(url));json.dump(info,open("info.json","w"));print(info["javaVersion"],info["downloads"],flush=True)
d=info['downloads']['server'];s=get(d["url"]);assert hashlib.sha1(s).hexdigest()==d['sha1'];open("server.jar","wb").write(s)
