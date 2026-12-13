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

# Parcelable CREATOR fields are resolved reflectively by the platform.
-keepclassmembers class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

# Keep annotation defaults used by Room/DataStore at runtime.
-keepattributes *Annotation*, InnerClasses, Signature, EnclosingMethod

# Do not strip the source file/line info: crash reports from an optimized build
# must still be actionable (mapping is kept out of the APK).
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
