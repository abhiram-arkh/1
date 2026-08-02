# Fusion Pro Video ProGuard Rules

# Keep Hilt classes
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ComponentSupplier { *; }

# Keep CameraX classes
-keep class androidx.camera.** { *; }

# Keep Room database classes
-keep class com.fusion.provideo.database.** { *; }
-keepclassmembers class * extends androidx.room.RoomDatabase {
    @androidx.room.Dao *;
}

# Keep model classes
-keep class com.fusion.provideo.domain.model.** { *; }

# Keep Kotlin coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# Keep Compose
-keep class androidx.compose.** { *; }
