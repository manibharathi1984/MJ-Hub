#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT

# Once imported, the app sources live in this repository and builds need no source-repo token.
if [[ -d "$ROOT/modules/player/src/main" && -d "$ROOT/modules/files/src/main" && -d "$ROOT/modules/gallery/src/main" && -x "$ROOT/gradlew" ]]; then
  echo "MJ app modules are already vendored in MJ-Hub; normalizing Android manifest namespaces."
  python3 - "$ROOT" <<'PY'
import pathlib, sys, xml.etree.ElementTree as ET
root = pathlib.Path(sys.argv[1])
ET.register_namespace("android", "http://schemas.android.com/apk/res/android")
for module in ("player", "files", "gallery"):
    manifest = root / "modules" / module / "src/main/AndroidManifest.xml"
    tree = ET.parse(manifest)
    tree.write(manifest, encoding="utf-8", xml_declaration=True)
PY
  exit 0
fi


# MJPlayer and FileManager are public source repositories. No PAT or repository secret is required.
git clone --depth 1 https://github.com/manibharathi1984/MJPlayer.git "$WORK/MJPlayer"
git clone --depth 1 https://github.com/manibharathi1984/FileManager.git "$WORK/FileManager"

rm -rf "$ROOT/modules"
mkdir -p "$ROOT/modules/player" "$ROOT/modules/files" "$ROOT/modules/gallery"
cp -a "$WORK/MJPlayer/app/." "$ROOT/modules/player/"
cp -a "$WORK/FileManager/MJApp/app/." "$ROOT/modules/files/"
cp -a "$WORK/FileManager/MJGallery/app/." "$ROOT/modules/gallery/"

cp "$WORK/MJPlayer/gradlew" "$ROOT/gradlew"
cp "$WORK/MJPlayer/gradlew.bat" "$ROOT/gradlew.bat"
cp -a "$WORK/MJPlayer/gradle/." "$ROOT/gradle/"
chmod +x "$ROOT/gradlew"

python3 - "$ROOT" <<'PY'
import pathlib, sys, xml.etree.ElementTree as ET
root = pathlib.Path(sys.argv[1])
A = "{http://schemas.android.com/apk/res/android}"
ET.register_namespace("android", "http://schemas.android.com/apk/res/android")
for module in ("player", "files", "gallery"):
    manifest = root / "modules" / module / "src/main/AndroidManifest.xml"
    tree = ET.parse(manifest)
    m = tree.getroot()
    app = m.find("application")
    if app is not None:
        for child in list(app):
            if child.tag == "activity":
                for intent in list(child.findall("intent-filter")):
                    actions = [x.get(A+"name") for x in intent.findall("action")]
                    cats = [x.get(A+"name") for x in intent.findall("category")]
                    if "android.intent.action.MAIN" in actions and "android.intent.category.LAUNCHER" in cats:
                        child.remove(intent)
        for key in list(app.attrib):
            del app.attrib[key]
    tree.write(manifest, encoding="utf-8", xml_declaration=True)
PY

cat > "$ROOT/modules/player/build.gradle.kts" <<'EOF'
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.devtools.ksp)
}
android {
    namespace = "com.example"
    compileSdk = 37
    defaultConfig { minSdk = 24 }
    buildFeatures { compose = true; buildConfig = true }
    buildTypes {
        debug {
            val lastfmKey = System.getenv("LASTFM_API_KEY")?.takeIf { it.isNotBlank() } ?: ""
            buildConfigField("String", "LASTFM_API_KEY", "\\"$lastfmKey\\"")
        }
        release {
            val lastfmKey = System.getenv("LASTFM_API_KEY")?.takeIf { it.isNotBlank() } ?: ""
            buildConfigField("String", "LASTFM_API_KEY", "\\"$lastfmKey\\"")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}
dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.room.runtime)
    implementation(libs.coil.compose)
    implementation(libs.reorderable)
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.exoplayer.hls)
    implementation(libs.androidx.media3.session)
    implementation(libs.androidx.media3.inspector)
    implementation(libs.androidx.media3.ui)
    implementation(libs.androidx.media3.cast)
    implementation(libs.androidx.media3.effect)
    implementation(libs.androidx.palette)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.coroutines.core)
    ksp(libs.androidx.room.compiler)
}
EOF

cat > "$ROOT/modules/files/build.gradle.kts" <<'EOF'
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
}
android {
    namespace = "com.mj.app"
    compileSdk = 37
    defaultConfig { minSdk = 26 }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.documentfile)
}
EOF

cat > "$ROOT/modules/gallery/build.gradle.kts" <<'EOF'
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
}
android {
    namespace = "com.mj.gallery"
    compileSdk = 37
    defaultConfig { minSdk = 26 }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.activity.compose)
    implementation(libs.coil.compose)
}
EOF
