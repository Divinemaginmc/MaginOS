# Device smoke test

connectedDebugAndroidTest exit: 

## Instrumentation summary
```
> Task :app:createDebugAndroidTestApkListingFileRedirect
[EmulatorConsole]: Failed to start Emulator console for 5554

> Task :app:connectedDebugAndroidTest
Starting 0 tests on emulator-5554 - 14

Finished 0 tests on emulator-5554 - 14

> Task :app:connectedDebugAndroidTest FAILED
Test run failed to complete. Instrumentation run failed due to Process crashed.
Logcat of last crash: 
Process: io.github.divinemaginmc.maginos, PID: 6314
java.lang.RuntimeException: Can't create handler inside thread Thread[DefaultDispatcher-worker-1,5,main] that has not called Looper.prepare()
	at android.os.Handler.<init>(Handler.java:227)
	at android.os.Handler.<init>(Handler.java:129)
	at android.content.pm.LauncherApps.addCallbackLocked(LauncherApps.java:1734)
	at android.content.pm.LauncherApps.registerCallback(LauncherApps.java:1677)
	at android.content.pm.LauncherApps.registerCallback(LauncherApps.java:1664)
	at io.github.divinemaginmc.maginos.data.repo.AppRepository$observeChanges$1.invokeSuspend(AppRepository.kt:249)
	at io.github.divinemaginmc.maginos.data.repo.AppRepository$observeChanges$1.invoke(Unknown Source:8)
	at io.github.divinemaginmc.maginos.data.repo.AppRepository$observeChanges$1.invoke(Unknown Source:4)
	at kotlinx.coroutines.flow.ChannelFlowBuilder.collectTo$suspendImpl(Builders.kt:316)
	at kotlinx.coroutines.flow.ChannelFlowBuilder.collectTo(Unknown Source:0)
	at kotlinx.coroutines.flow.CallbackFlowBuilder.collectTo(Builders.kt:330)
	at kotlinx.coroutines.flow.internal.ChannelFlow$collectToFun$1.invokeSuspend(ChannelFlow.kt:56)
	at kotlin.coroutines.jvm.internal.BaseContinuationImpl.resumeWith(ContinuationImpl.kt:33)
	at kotlinx.coroutines.DispatchedTask.run(DispatchedTask.kt:104)
	at kotlinx.coroutines.scheduling.CoroutineScheduler.runSafely(CoroutineScheduler.kt:584)
	at kotlinx.coroutines.scheduling.CoroutineScheduler$Worker.executeTask(CoroutineScheduler.kt:811)
	at kotlinx.coroutines.scheduling.CoroutineScheduler$Worker.runWorker(CoroutineScheduler.kt:715)
	at kotlinx.coroutines.scheduling.CoroutineScheduler$Worker.run(CoroutineScheduler.kt:702)
	Suppressed: kotlinx.coroutines.internal.DiagnosticCoroutineContextException: [StandaloneCoroutine{Cancelling}@c2d99c1, Dispatchers.Default]

gradle/actions: Writing build results to /home/runner/work/_temp/.gradle-actions/build-results/run-1797128249936.json

FAILURE: Build failed with an exception.

* What went wrong:
Execution failed for task ':app:connectedDebugAndroidTest'.
> There were failing tests. See the report at: file:///home/runner/work/MaginOS/MaginOS/app/build/reports/androidTests/connected/debug/index.html

* Try:
> Run with --stacktrace option to get the stack trace.
> Run with --info or --debug option to get more log output.
> Run with --scan to get full insights.
> Get more help at https://help.gradle.org.

BUILD FAILED in 3m 27s
70 actionable tasks: 65 executed, 5 from cache
Configuration cache entry stored.
```

## FATAL EXCEPTION
```
```

## Crashes after am start
```
```
