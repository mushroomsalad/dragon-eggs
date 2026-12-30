# Reproduction on Linux

Use an empty directory, JDK 25, Python 3, curl, unzip and zip. Only original mod code, test helpers and pack assets are distributed. Use your own Minecraft installation and follow its license. The build scripts use Fabric Loader 0.20.1 and require Fabric API 0.170.1+26.4.1 or later compatible release for gameplay. The 26.4.1 port queries the sniffer egg’s registered block sound set rather than the old SoundType API.

```
python deps.py
unzip -p server.jar META-INF/versions/26.4.1/server-26.4.1.jar > game.jar
unzip -qo server.jar 'META-INF/libraries/*'
curl -fsSL https://meta.fabricmc.net/v2/versions/loader/26.4.1 -o loaders.json
python download.py
bash build.sh
source build.sh
java -cp "out:$CP" Odds.java
```
