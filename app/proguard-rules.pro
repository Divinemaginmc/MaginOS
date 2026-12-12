# Magin OS — ProGuard / R8 configuration
# Keep Room-generated implementations (referenced reflectively by name in some paths).
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Keep launcher activity entry points referenced from the manifest.
-keep class io.github.divinemaginmc.maginos.launcher.MaginHomeActivity { *; }
-keep class io.github.divinemaginmc.maginos.launcher.MaginLauncherApp { *; }

# Compose runtime metadata
-keepclassmembers class * {
    @androidx.compose.runtime.Composable <methods>;
}
