set -eu
export PATH="$PWD/android-15:$PATH"
mkdir -p classes dex
python prep.py
java -jar ecj.jar -8 -proc:none -encoding UTF-8 -nowarn -classpath android.jar -d classes Main.java Player.java LibraryView.java Names.java Vinyl.java Palette.java Glyph.java
d8 --min-api 29 --lib android.jar --output dex classes/iq/zaid/laqta/*.class
aapt package -f -M AndroidManifest.xml -S res -A assets -I android.jar -F base.apk
zip -q -r base.apk lib
zip -qj base.apk dex/classes.dex
zipalign -f 4 base.apk aligned.apk
if [ ! -e local.jks ]; then
openssl rand -hex 24 > password
keytool -genkeypair -alias laqta -keystore local.jks -storepass:file password -keyalg RSA -keysize 3072 -validity 9000 -dname CN=Ztube
fi
apksigner sign --ks local.jks --ks-pass file:password --out Ztube.apk aligned.apk
apksigner verify -v Ztube.apk
aapt dump badging Ztube.apk |head -14
