assemble_exit=0

## APK
```
11M app/build/outputs/apk/debug/app-debug.apk
```

## aapt2 badging
```
package: name='io.github.divinemaginmc.maginos' versionCode='1' versionName='0.1.0-debug' platformBuildVersionName='15' platformBuildVersionCode='35' compileSdkVersion='35' compileSdkVersionCodename='15'
targetSdkVersion:'35'
uses-permission: name='io.github.divinemaginmc.maginos.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION'
application: label='Magin OS' icon='res/mipmap-anydpi-v21/ic_launcher.xml'
launchable-activity: name='io.github.divinemaginmc.maginos.launcher.MaginHomeActivity'  label='' icon=''
feature-group: label=''
native-code: 'arm64-v8a' 'armeabi-v7a' 'x86' 'x86_64'
```

## manifest: activities + intent filters
```
E: queries (line=32)
E: action (line=34)
A: http://schemas.android.com/apk/res/android:name(0x01010003)="android.intent.action.MAIN" (Raw: "android.intent.action.MAIN")
E: category (line=36)
A: http://schemas.android.com/apk/res/android:name(0x01010003)="android.intent.category.LAUNCHER" (Raw: "android.intent.category.LAUNCHER")
E: uses-permission (line=56)
A: http://schemas.android.com/apk/res/android:dataExtractionRules(0x0101063e)=@0x7f0d0001
E: activity (line=83)
E: intent-filter (line=93)
E: action (line=94)
A: http://schemas.android.com/apk/res/android:name(0x01010003)="android.intent.action.MAIN" (Raw: "android.intent.action.MAIN")
E: category (line=96)
A: http://schemas.android.com/apk/res/android:name(0x01010003)="android.intent.category.HOME" (Raw: "android.intent.category.HOME")
E: category (line=97)
A: http://schemas.android.com/apk/res/android:name(0x01010003)="android.intent.category.DEFAULT" (Raw: "android.intent.category.DEFAULT")
E: intent-filter (line=99)
E: action (line=100)
A: http://schemas.android.com/apk/res/android:name(0x01010003)="android.intent.action.MAIN" (Raw: "android.intent.action.MAIN")
E: category (line=102)
A: http://schemas.android.com/apk/res/android:name(0x01010003)="android.intent.category.LAUNCHER" (Raw: "android.intent.category.LAUNCHER")
E: intent-filter (line=106)
E: action (line=107)
A: http://schemas.android.com/apk/res/android:name(0x01010003)="io.github.divinemaginmc.maginos.action.SETTINGS" (Raw: "io.github.divinemaginmc.maginos.action.SETTINGS")
E: category (line=109)
A: http://schemas.android.com/apk/res/android:name(0x01010003)="android.intent.category.DEFAULT" (Raw: "android.intent.category.DEFAULT")
E: activity (line=114)
E: activity (line=126)
E: activity (line=130)
E: intent-filter (line=160)
E: action (line=161)
A: http://schemas.android.com/apk/res/android:name(0x01010003)="androidx.profileinstaller.action.INSTALL_PROFILE" (Raw: "androidx.profileinstaller.action.INSTALL_PROFILE")
E: intent-filter (line=163)
E: action (line=164)
A: http://schemas.android.com/apk/res/android:name(0x01010003)="androidx.profileinstaller.action.SKIP_FILE" (Raw: "androidx.profileinstaller.action.SKIP_FILE")
E: intent-filter (line=166)
E: action (line=167)
A: http://schemas.android.com/apk/res/android:name(0x01010003)="androidx.profileinstaller.action.SAVE_PROFILE" (Raw: "androidx.profileinstaller.action.SAVE_PROFILE")
E: intent-filter (line=169)
E: action (line=170)
A: http://schemas.android.com/apk/res/android:name(0x01010003)="androidx.profileinstaller.action.BENCHMARK_OPERATION" (Raw: "androidx.profileinstaller.action.BENCHMARK_OPERATION")
```

## signature
```
V2 Signer: certificate DN: C=US, O=Android, CN=Android Debug
V2 Signer: certificate SHA-256 digest: bbb9aba892f4152a56381d32a89e57cdc81371b5483203f269beb918dc3c737c
V2 Signer: certificate SHA-1 digest: 342f7259c55fedb384bda044b94a39cc3cbfb0f9
V2 Signer: certificate MD5 digest: 93187317b6e67952bbd17087fffca285
```

## permissions declared
```
io.github.divinemaginmc.maginos.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION
```

## DEX classes (top-level packages)
```
classes.dex 18128948
classes10.dex 7277184
classes2.dex 42144
classes3.dex 98236
classes4.dex 1104
classes5.dex 121840
classes6.dex 254248
classes7.dex 75552
classes8.dex 205132
classes9.dex 6644
```

## asset inventory
```
res/drawable-anydpi-v21/ic_call_answer.xml
res/drawable-anydpi-v21/ic_call_answer_low.xml
res/drawable-anydpi-v21/ic_call_answer_video.xml
res/drawable-anydpi-v21/ic_call_answer_video_low.xml
res/drawable-anydpi-v21/ic_call_decline.xml
res/drawable-anydpi-v21/ic_call_decline_low.xml
res/drawable-hdpi-v4/ic_call_answer.png
res/drawable-hdpi-v4/ic_call_answer_low.png
res/drawable-hdpi-v4/ic_call_answer_video.png
res/drawable-hdpi-v4/ic_call_answer_video_low.png
res/drawable-hdpi-v4/ic_call_decline.png
res/drawable-hdpi-v4/ic_call_decline_low.png
res/drawable-hdpi-v4/notification_bg_low_normal.9.png
res/drawable-hdpi-v4/notification_bg_low_pressed.9.png
res/drawable-hdpi-v4/notification_bg_normal.9.png
res/drawable-hdpi-v4/notification_bg_normal_pressed.9.png
res/drawable-hdpi-v4/notification_oversize_large_icon_bg.png
res/drawable-hdpi-v4/notify_panel_notification_icon_bg.png
res/drawable-ldpi-v4/ic_call_answer.png
res/drawable-ldpi-v4/ic_call_answer_low.png
res/drawable-ldpi-v4/ic_call_answer_video.png
res/drawable-ldpi-v4/ic_call_answer_video_low.png
res/drawable-ldpi-v4/ic_call_decline.png
res/drawable-ldpi-v4/ic_call_decline_low.png
res/drawable-mdpi-v4/ic_call_answer.png
res/drawable-mdpi-v4/ic_call_answer_low.png
res/drawable-mdpi-v4/ic_call_answer_video.png
res/drawable-mdpi-v4/ic_call_answer_video_low.png
res/drawable-mdpi-v4/ic_call_decline.png
res/drawable-mdpi-v4/ic_call_decline_low.png
res/drawable-mdpi-v4/notification_bg_low_normal.9.png
res/drawable-mdpi-v4/notification_bg_low_pressed.9.png
res/drawable-mdpi-v4/notification_bg_normal.9.png
res/drawable-mdpi-v4/notification_bg_normal_pressed.9.png
res/drawable-mdpi-v4/notify_panel_notification_icon_bg.png
res/drawable-nodpi-v4/genesis_core.webp
res/drawable-nodpi-v4/ic_launcher_foreground.webp
res/drawable-nodpi-v4/ic_launcher_monochrome.webp
res/drawable-nodpi-v4/icon_absolution.webp
res/drawable-nodpi-v4/icon_magin_ground.webp
```
