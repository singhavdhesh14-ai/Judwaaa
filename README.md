# My Space (personal use)

## Build
1. Android Studio mein folder kholo, Gradle sync.
2. Build > Build APK. Bina engine ke UI chalega, par clone install/launch fail hoga (toast aayega).

## Engine jodna (clone ko asli mein chalane ke liye)
1. Koi open-source virtual-app engine (BlackBox ya VirtualApp fork) download karo. License check karo.
2. Folder `engine/` naam se project mein rakho.
3. `settings.gradle.kts` mein `include(":engine")` uncomment karo.
4. `app/build.gradle.kts` mein `implementation(project(":engine"))` uncomment karo.
5. Engine ke stub activities/services/providers `AndroidManifest.xml` mein copy karo.
6. `Engine.kt` mein commented lines uncomment karo aur `ready = true` lagao.
   Method ke naam engine version ke hisaab se alag ho sakte hain, library ka README dekho.

## Dhyan
- Android 12 ya neeche par best chalta hai. Naye versions par kuch clones fail honge.
- Banking/payment apps clone mein nahi chalengi.

## PC ke bina APK (GitHub Actions)
1. github.com par free account, naya repository banao.
2. Is folder ki saari files (hidden `.github` folder samet) repo ke root mein upload karo.
3. Repo ke "Actions" tab mein "Build APK" chalega (5-8 min).
4. Complete hone par run kholo, neeche "Artifacts" se APK zip download karo.
