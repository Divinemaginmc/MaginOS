# Device smoke test

connectedDebugAndroidTest exit: 

## Instrumentation summary
```
> Task :app:mergeLibDexDebugAndroidTest FROM-CACHE
> Task :app:mergeDebugAndroidTestJniLibFolders
> Task :app:mergeDebugAndroidTestNativeLibs NO-SOURCE
> Task :app:stripDebugAndroidTestDebugSymbols NO-SOURCE
> Task :app:validateSigningDebugAndroidTest
> Task :app:writeDebugAndroidTestSigningConfigVersions
> Task :app:mergeExtDexDebugAndroidTest
> Task :app:kspDebugKotlin

> Task :app:compileDebugKotlin
w: file:///home/runner/work/MaginOS/MaginOS/app/src/main/java/io/github/divinemaginmc/maginos/home/HomeScreen.kt:378:30 Parameter 'reduced' is never used
w: file:///home/runner/work/MaginOS/MaginOS/app/src/main/java/io/github/divinemaginmc/maginos/home/HomeScreen.kt:758:5 Parameter 'reducedMotion' is never used
w: file:///home/runner/work/MaginOS/MaginOS/app/src/main/java/io/github/divinemaginmc/maginos/search/SearchOverlay.kt:21:5 Parameter 'query' is never used
w: file:///home/runner/work/MaginOS/MaginOS/app/src/main/java/io/github/divinemaginmc/maginos/search/SearchOverlay.kt:22:5 Parameter 'sections' is never used
w: file:///home/runner/work/MaginOS/MaginOS/app/src/main/java/io/github/divinemaginmc/maginos/search/SearchOverlay.kt:23:5 Parameter 'onQueryChange' is never used
w: file:///home/runner/work/MaginOS/MaginOS/app/src/main/java/io/github/divinemaginmc/maginos/search/SearchOverlay.kt:24:5 Parameter 'onLaunch' is never used
w: file:///home/runner/work/MaginOS/MaginOS/app/src/main/java/io/github/divinemaginmc/maginos/search/SearchOverlay.kt:25:5 Parameter 'onDismiss' is never used
w: file:///home/runner/work/MaginOS/MaginOS/app/src/main/java/io/github/divinemaginmc/maginos/search/SearchOverlay.kt:26:5 Parameter 'askMaginEnabled' is never used
w: file:///home/runner/work/MaginOS/MaginOS/app/src/main/java/io/github/divinemaginmc/maginos/search/SearchOverlay.kt:27:5 Parameter 'onOpenSettings' is never used

> Task :app:processDebugJavaRes
> Task :app:mergeDebugJavaResource
> Task :app:compileDebugJavaWithJavac
> Task :app:bundleDebugClassesToCompileJar
> Task :app:dexBuilderDebug
> Task :app:kspDebugAndroidTestKotlin
> Task :app:mergeDebugGlobalSynthetics
> Task :app:mergeProjectDexDebug
> Task :app:packageDebug
> Task :app:createDebugApkListingFileRedirect
> Task :app:compileDebugAndroidTestKotlin
> Task :app:processDebugAndroidTestJavaRes
> Task :app:mergeDebugAndroidTestJavaResource
> Task :app:compileDebugAndroidTestJavaWithJavac
> Task :app:dexBuilderDebugAndroidTest
> Task :app:mergeDebugAndroidTestGlobalSynthetics FROM-CACHE
> Task :app:mergeProjectDexDebugAndroidTest
> Task :app:packageDebugAndroidTest
> Task :app:createDebugAndroidTestApkListingFileRedirect
[EmulatorConsole]: Failed to start Emulator console for 5554

> Task :app:connectedDebugAndroidTest
Starting 6 tests on emulator-5554 - 14

Finished 6 tests on emulator-5554 - 14
gradle/actions: Writing build results to /home/runner/work/_temp/.gradle-actions/build-results/run-1797128582842.json

BUILD SUCCESSFUL in 3m 59s
70 actionable tasks: 65 executed, 5 from cache
Configuration cache entry stored.
```

## FATAL EXCEPTION
```
```

## Crashes after am start
```
```
