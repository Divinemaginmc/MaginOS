lint_exit=1

### ALL ERRORS
```
app/src/main/res/xml/backup_rules.xml:11: Error: . is not in an included path [FullBackupContent]
app/src/main/res/xml/backup_rules.xml:12: Error: cache/ is not in an included path [FullBackupContent]
app/src/main/res/xml/data_extraction_rules.xml:12: Error: . is not in an included path [FullBackupContent]
app/src/main/res/xml/data_extraction_rules.xml:13: Error: cache/ is not in an included path [FullBackupContent]
app/src/main/res/xml/data_extraction_rules.xml:17: Error: . is not in an included path [FullBackupContent]
app/src/main/res/xml/data_extraction_rules.xml:18: Error: cache/ is not in an included path [FullBackupContent]
```

### ALL WARNINGS
```
app/src/main/java/io/github/divinemaginmc/maginos/launcher/HomeRoleController.kt:23: Warning: Field requires API level 29 (current min is 26): android.app.role.RoleManager#ROLE_HOME [InlinedApi]
app/src/main/res/font/jetbrains_mono.xml:2: Warning: The resource R.font.jetbrains_mono appears to be unused [UnusedResources]
app/src/main/res/font/manrope.xml:2: Warning: The resource R.font.manrope appears to be unused [UnusedResources]
app/src/main/res/values/themes.xml:31: Warning: The resource R.style.Theme_MaginOS_Splash appears to be unused [UnusedResources]
app/src/main/res/mipmap-xxxhdpi/ic_launcher.png: Warning: The following images appear both as density independent .xml files and as bitmap files: src/main/res/mipmap-anydpi/ic_launcher.xml, src/main/res/mipmap-hdpi/ic_launcher.png [IconXmlAndPng]
app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.png: Warning: The following images appear both as density independent .xml files and as bitmap files: src/main/res/mipmap-anydpi/ic_launcher_round.xml, src/main/res/mipmap-hdpi/ic_launcher_round.png [IconXmlAndPng]
```
