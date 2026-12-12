lint_exit=1

### ALL ERRORS
```
app/src/main/res/values/themes.xml:12: Error: android:windowLightNavigationBar requires API level 27 (current min is 26) [NewApi]
app/src/main/res/xml/backup_rules.xml:7: Error: cache/ is not in an included path [FullBackupContent]
app/src/main/res/xml/backup_rules.xml:8: Error: . is not in an included path [FullBackupContent]
app/src/main/res/xml/data_extraction_rules.xml:9: Error: Unexpected domain cache, expected one of file, database, sharedpref, external, root, device_file, device_database, device_sharedpref, device_root [FullBackupContent]
app/src/main/res/xml/data_extraction_rules.xml:9: Error: . is not in an included path [FullBackupContent]
app/src/main/res/xml/data_extraction_rules.xml:10: Error: . is not in an included path [FullBackupContent]
app/src/main/res/xml/data_extraction_rules.xml:14: Error: Unexpected domain cache, expected one of file, database, sharedpref, external, root, device_file, device_database, device_sharedpref, device_root [FullBackupContent]
app/src/main/res/xml/data_extraction_rules.xml:14: Error: . is not in an included path [FullBackupContent]
app/src/main/res/xml/data_extraction_rules.xml:15: Error: . is not in an included path [FullBackupContent]
```

### ALL WARNINGS
```
app/build.gradle.kts:83: Warning: Unknown issue id "IconDuplicate". Did you mean 'IconDuplicates' (Duplicated icons under different names) ? [UnknownIssueId]
app/build.gradle.kts:83: Warning: Unknown issue id "IconDuplicate". Did you mean 'IconDuplicates' (Duplicated icons under different names) ? [UnknownIssueId]
app/src/main/java/io/github/divinemaginmc/maginos/launcher/HomeRoleController.kt:23: Warning: Field requires API level 29 (current min is 26): android.app.role.RoleManager#ROLE_HOME [InlinedApi]
app/src/main/res/mipmap-anydpi-v26: Warning: This folder configuration (v26) is unnecessary; minSdkVersion is 26. Merge all the resources in this folder into mipmap-anydpi. [ObsoleteSdkInt]
app/src/main/res/values/colors.xml:5: Warning: The resource R.color.genesis_surface appears to be unused [UnusedResources]
app/src/main/res/values/colors.xml:6: Warning: The resource R.color.genesis_surface_raised appears to be unused [UnusedResources]
app/src/main/res/values/colors.xml:7: Warning: The resource R.color.genesis_text appears to be unused [UnusedResources]
app/src/main/res/values/colors.xml:8: Warning: The resource R.color.genesis_text_secondary appears to be unused [UnusedResources]
app/src/main/res/values/colors.xml:9: Warning: The resource R.color.genesis_aurora_blue appears to be unused [UnusedResources]
app/src/main/res/values/colors.xml:10: Warning: The resource R.color.genesis_crystal_mint appears to be unused [UnusedResources]
app/src/main/res/values/colors.xml:11: Warning: The resource R.color.genesis_atmospheric_violet appears to be unused [UnusedResources]
app/src/main/res/values/colors.xml:12: Warning: The resource R.color.genesis_ink appears to be unused [UnusedResources]
app/src/main/res/font/jetbrains_mono.xml:2: Warning: The resource R.font.jetbrains_mono appears to be unused [UnusedResources]
app/src/main/res/font/manrope.xml:2: Warning: The resource R.font.manrope appears to be unused [UnusedResources]
app/src/main/res/values/themes.xml:32: Warning: The resource R.style.Theme_MaginOS_Splash appears to be unused [UnusedResources]
```
