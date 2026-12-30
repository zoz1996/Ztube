# Ztube 1.6

تطبيق أندرويد عربي لتنزيل المقاطع العامة المصرّح بحفظها وتشغيل الصوتيات المحلية. يدعم المفضلة والبحث والتشغيل في الخلفية والوضع الليلي وستة ألوان.

من الإعدادات يمكنك تفعيل استمرار الصوت أثناء التصوير. يعتمد تسجيل الصوت عبر الميكروفون على الجهاز وتطبيق الكاميرا.

إعداد وتصميم زيد خالد الصفار © 2026

Android 10+ arm64-v8a. Keep the app open during downloads. Only use on public videos you have permission to save.
GPL-3.0, see assets/LICENSE. No accounts or external backend.
## Build on Linux
Use JDK 21, Android SDK platform 35 (copy android.jar here), Android build tools 35.0.0 (symlink android-15 to the installed tools directory), Python 3, openssl, zip, unzip and Eclipse ECJ 3.38.0 (ecj.jar).
Run bash dependencies.sh then bash build.sh. Keep the generated local.jks and password private for future upgrades. A new signature requires uninstalling a differently signed build.
## Components
https://github.com/yausername/youtubedl-android/tree/0.18.1 (native binaries from Maven Central, see upstream BUILD_PYTHON.md and BUILD_FFMPEG.md)
https://github.com/yt-dlp/yt-dlp/releases/tag/2026.12.12 (standalone Python zip including EJS)

Version 1.2. Open the left music tab and grant audio access. The on-device MediaStore index supplies the list. Select a song to play the filtered list in order. The player uses a foreground service and Android MediaSession. Closing the player stops the service. Audio playback is independent of downloads.

Version 1.3. The launcher opens Songs. Sharing text opens Downloads. Hearts toggle local favorites without deleting files. The trash button requests permanent device deletion for a single song after confirmation. Android 11+ uses the system MediaStore delete dialog, Android 10 retries after recoverable consent.

Version 1.4. New downloads use the original platform title when available, with safe file names and a timestamp fallback. The pencil edits the actual audio file name while retaining the extension. The purple vinyl animation follows playback. Title tests are in tests/Check.java.

Version 1.5 • إعداد زيد خالد الصفار @2026
Settings apply one of six palettes to the player and main interface. Night mode is independent. Both preferences persist. Use the three dots or long-press a song for rename/delete. To check all twelve palette combinations, compile Palette.java and tests/ThemeCheck.java together, then run iq.zaid.laqta.ThemeCheck with assertions enabled.
