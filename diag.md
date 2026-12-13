# perf APK inspection
```
APK=app/build/outputs/apk/perf/app-perf-unsigned.apk
size: 1.9M
--- files ---
app/build/outputs/apk/perf:
app-perf-unsigned.apk
baselineProfiles
output-metadata.json

app/build/outputs/apk/perf/baselineProfiles:
0
1

app/build/outputs/apk/perf/baselineProfiles/0:
app-perf-unsigned.dm

app/build/outputs/apk/perf/baselineProfiles/1:
app-perf-unsigned.dm
--- badging ---
package: name='io.github.divinemaginmc.maginos' versionCode='1' versionName='0.1.0' platformBuildVersionName='15' platformBuildVersionCode='35' compileSdkVersion='35' compileSdkVersionCodename='15'
minSdkVersion:'26'
targetSdkVersion:'35'
uses-permission: name='io.github.divinemaginmc.maginos.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION'
application-label:'Magin OS'
application-label-af:'Magin OS'
application-label-am:'Magin OS'
application-label-ar:'Magin OS'
application-label-as:'Magin OS'
application-label-az:'Magin OS'
application-label-be:'Magin OS'
application-label-bg:'Magin OS'
--- debuggable? ---
no debuggable attr
--- signing ---
DOES NOT VERIFY
ERROR: Missing META-INF/MANIFEST.MF
--- dexopt profile ---
     7372  1981-01-01 01:01   assets/dexopt/baseline.prof
      915  1981-01-01 01:01   assets/dexopt/baseline.profm
--- mapping ---
app/build/outputs/mapping/perf/resources.txt
app/build/outputs/mapping/perf/seeds.txt
app/build/outputs/mapping/perf/usage.txt
app/build/outputs/mapping/perf/configuration.txt
app/build/outputs/mapping/perf/mapping.txt
```
