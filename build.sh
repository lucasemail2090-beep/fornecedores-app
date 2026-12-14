#!/bin/bash
set -eu
B="${TOOLS:-$ANDROID_HOME/build-tools/35.0.0}"
J="${PLATFORM:-$ANDROID_HOME/platforms/android-35/android.jar}"
D=$(mktemp -d)
trap 'rm -rf "$D"' EXIT
"$B/aapt" package -m -f -M AndroidManifest.xml -S res -A assets -I "$J" -J "$D" -F "$D/app.apk"
mkdir "$D/classes"
if [ -n "${ECJ:-}" ]; then java -jar "$ECJ" -8 -proc:none -classpath "$J" -d "$D/classes" *.java "$D"/br/app/coladinho/R.java
else javac --release 8 -classpath "$J" -d "$D/classes" *.java "$D"/br/app/coladinho/R.java; fi
"$B/d8" --lib "$J" --min-api 26 --output "$D" "$D"/classes/br/app/coladinho/*.class
zip -qj "$D/app.apk" "$D/classes.dex"
"$B/zipalign" -f 4 "$D/app.apk" "$D/aligned.apk"
"$B/apksigner" sign --ks "$KEYSTORE" --ks-pass env:KS_PASS --out Coladinho.apk "$D/aligned.apk"
"$B/apksigner" verify -v Coladinho.apk
