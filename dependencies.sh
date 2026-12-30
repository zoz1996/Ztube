set -eu
mkdir -p lib/arm64-v8a assets
for i in library ffmpeg; do
 curl -fLsS https://repo.maven.apache.org/maven2/io/github/junkfood02/youtubedl-android/$i/0.18.1/$i-0.18.1.aar -o $i.aar
 unzip -jo $i.aar 'jni/arm64-v8a/*' -d lib/arm64-v8a
done
mv lib/arm64-v8a/*.zip.so assets/
curl -fLsS https://github.com/yt-dlp/yt-dlp/releases/download/2026.12.12/yt-dlp -o assets/yt-dlp
curl -fLsS https://repo.maven.apache.org/maven2/org/eclipse/jdt/ecj/3.38.0/ecj-3.38.0.jar -o ecj.jar
sha256sum -c checksums
