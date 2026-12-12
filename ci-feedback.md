lint_exit=1
assemble_exit=0
```
62:> Task :app:lintDebug FAILED
63:Lint found 9 errors, 15 warnings. First failure:
65:/home/runner/work/MaginOS/MaginOS/app/src/main/res/values/themes.xml:12: Error: android:windowLightNavigationBar requires API level 27 (current min is 26) [NewApi]
100:* What went wrong:
101:Execution failed for task ':app:lintDebug'.
102:> Lint found errors in the project; aborting build.
115:  Lint found 9 errors, 15 warnings. First failure:
117:  /home/runner/work/MaginOS/MaginOS/app/src/main/res/values/themes.xml:12: Error: android:windowLightNavigationBar requires API level 27 (current min is 26) [NewApi]
```

### lint text report (if produced)
app/build/reports/lint-results-debug.txt
/home/runner/work/MaginOS/MaginOS/app/build.gradle.kts:83: Warning: Unknown issue id "IconDuplicate". Did you mean 'IconDuplicates' (Duplicated icons under different names) ? [UnknownIssueId]
            "IconDuplicate"
             ~~~~~~~~~~~~~
/home/runner/work/MaginOS/MaginOS/app/build.gradle.kts:83: Warning: Unknown issue id "IconDuplicate". Did you mean 'IconDuplicates' (Duplicated icons under different names) ? [UnknownIssueId]
            "IconDuplicate"
             ~~~~~~~~~~~~~

   Explanation for issues of type "UnknownIssueId":
   Lint will report this issue if it is configured with an issue id it does
   not recognize in for example Gradle files or lint.xml configuration files.

/home/runner/work/MaginOS/MaginOS/app/src/main/java/io/github/divinemaginmc/maginos/launcher/HomeRoleController.kt:23: Warning: Field requires API level 29 (current min is 26): android.app.role.RoleManager#ROLE_HOME [InlinedApi]
    const val HOME_ROLE = RoleManager.ROLE_HOME
                          ~~~~~~~~~~~~~~~~~~~~~

   Explanation for issues of type "InlinedApi":
   This check scans through all the Android API field references in the
   application and flags certain constants, such as static final integers and
   Strings, which were introduced in later versions. These will actually be
   copied into the class files rather than being referenced, which means that
   the value is available even when running on older devices. In some cases
   that's fine, and in other cases it can result in a runtime crash or
   incorrect behavior. It depends on the context, so consider the code
   carefully and decide whether it's safe and can be suppressed or whether the
   code needs to be guarded.

   If you really want to use this API and don't need to support older devices
   just set the minSdkVersion in your build.gradle or AndroidManifest.xml
   files.

   If your code is deliberately accessing newer APIs, and you have ensured
   (e.g. with conditional execution) that this code will only ever be called
   on a supported platform, then you can annotate your class or method with
   the @TargetApi annotation specifying the local minimum SDK to apply, such
   as @TargetApi(11), such that this check considers 11 rather than your
   manifest file's minimum SDK as the required API level.

/home/runner/work/MaginOS/MaginOS/app/src/main/res/values/themes.xml:12: Error: android:windowLightNavigationBar requires API level 27 (current min is 26) [NewApi]
        <item name="android:windowLightNavigationBar">false</item>
              ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

   Explanation for issues of type "NewApi":
   This check scans through all the Android API calls in the application and
   warns about any calls that are not available on all versions targeted by
   this application (according to its minimum SDK attribute in the manifest).

   If you really want to use this API and don't need to support older devices
   just set the minSdkVersion in your build.gradle or AndroidManifest.xml
   files.

   If your code is deliberately accessing newer APIs, and you have ensured
   (e.g. with conditional execution) that this code will only ever be called
   on a supported platform, then you can annotate your class or method with
   the @TargetApi annotation specifying the local minimum SDK to apply, such
   as @TargetApi(11), such that this check considers 11 rather than your
   manifest file's minimum SDK as the required API level.

   If you are deliberately setting android: attributes in style definitions,
   make sure you place this in a values-vNN folder in order to avoid running
   into runtime conflicts on certain devices where manufacturers have added
