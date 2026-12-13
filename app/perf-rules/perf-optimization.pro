# ---------------------------------------------------------------------------
# Magin OS — `perf` variant R8 rules
#
# `perf` exists to measure release-equivalent runtime. These rules add
# optimization on top of the shared proguard-rules.pro; they must never loosen
# the keeps that keep Room, Compose and the entry points working.
# ---------------------------------------------------------------------------

# Aggressive but safe: R8 may inline and remove unused parameters/members.
-allowaccessmodification
-repackageclasses 'io.github.divinemaginmc.maginos.r8'
-mergeinterfacesaggressively

# Strip the remaining logging from hot paths in the optimized build. Errors and
# warnings are kept: an optimized test build should still be diagnosable.
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}

# Kotlin metadata is only needed for reflection we do not perform.
-dontwarn kotlin.Metadata
-dontwarn kotlin.Unit
-dontwarn kotlin.jvm.internal.**

# Room: generated implementations are looked up by name.
-keep class * extends androidx.room.RoomDatabase { <init>(); }
-keep class * implements androidx.room.RoomDatabase_Impl
-keepclassmembers class * {
    @androidx.room.Query <methods>;
    @androidx.room.Insert <methods>;
    @androidx.room.Update <methods>;
    @androidx.room.Delete <methods>;
    @androidx.room.Transaction <methods>;
}

# DataStore preferences keys are values, not reflection targets, but the
# serializer must stay instantiable.
-keep class androidx.datastore.preferences.core.** { *; }

# Keep the Application and every Activity referenced from the manifest.
-keep class io.github.divinemaginmc.maginos.launcher.** { <init>(); }
-keep class io.github.divinemaginmc.maginos.settings.**Activity { <init>(); }

# Compose composables are invoked directly; only keep the runtime scaffolding.
-dontwarn androidx.compose.**

# Coroutines: the exception handler and supervisors are referenced by type.
-keep class kotlinx.coroutines.CoroutineExceptionHandler
-keep class kotlinx.coroutines.android.AndroidExceptionPreHandler

# Enums are serialized by name into preferences in a few places.
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
