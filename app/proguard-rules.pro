# Jetpack Compose Keep Rules
-keep class androidx.compose.** { *; }
-keepclassmembers class * extends androidx.compose.ui.node.LayoutNode { *; }

# AndroidX Room Database Keep Rules
-keep class * extends androidx.room.RoomDatabase { *; }
-keep class *_Impl { *; }
-dontwarn androidx.room.paging.**
-keepclassmembers class * {
    @androidx.room.Dao *;
    @androidx.room.Entity *;
}
-keep class com.example.skytracker.data.database.** { *; }

# AndroidX DataStore & WorkManager
-keep class androidx.datastore.** { *; }
-keep class androidx.work.** { *; }

# Kotlin Coroutines & Reflection
-keepclassmembers class * {
    @kotlin.jvm.JvmField *;
}
-keep class org.json.** { *; }

# Pure Kotlin Astronomy Module Data Models
-keep class com.example.skytracker.astronomy.model.** { *; }
-keep class com.example.skytracker.astronomy.provider.** { *; }
-keep class com.example.skytracker.astronomy.core.** { *; }
-keep class com.example.skytracker.astronomy.sensor.** { *; }
