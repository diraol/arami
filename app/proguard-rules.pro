# Arami Launcher - ProGuard/R8 Rules

# Keep line numbers for debugging stack traces
-keepattributes SourceFile,LineNumberTable
-keepattributes *Annotation*
-keepattributes Signature

# === Kotlin ===
-dontwarn kotlin.**
-keep class kotlin.Metadata { *; }

# Kotlin Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembernames class kotlinx.** { volatile <fields>; }
-dontwarn kotlinx.**

# === Jetpack Compose ===
-keep class androidx.compose.runtime.** { *; }
-dontwarn androidx.compose.runtime.**

# === Hilt / Dagger ===
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.** { *; }
-keep @dagger.hilt.android.lifecycle.HiltViewModel class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}
-keep @dagger.Module class *
-keep @dagger.hilt.InstallIn class *

# === Room ===
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao class *
-dontwarn androidx.room.paging.**
-keep class br.eng.diraol.arami.core.data.local.database.entity.** { *; }

# === DataStore ===
-keep class androidx.datastore.*.** { *; }

# === Android System Services ===
-keep class br.eng.diraol.arami.core.systemapi.notification.AramiNotificationListener { *; }
-keep class * extends android.service.notification.NotificationListenerService { *; }
-keep class * extends android.accessibilityservice.AccessibilityService { *; }

# === Arami Domain Models & System API ===
-keep class br.eng.diraol.arami.core.domain.model.** { *; }
-keep class br.eng.diraol.arami.core.systemapi.** { *; }

# === Enums ===
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
    *;
}

# === Parcelable ===
-keepclassmembers class * implements android.os.Parcelable {
    public static final ** CREATOR;
}

# === Remove Logging (Release) ===
-assumenosideeffects class android.util.Log {
    public static *** v(...);
    public static *** d(...);
    public static *** i(...);
    public static *** w(...);
}

# === Keep Native Methods ===
-keepclasseswithmembernames class * {
    native <methods>;
}
