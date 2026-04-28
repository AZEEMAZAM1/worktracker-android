# WorkTracker ProGuard / R8 rules

# Firebase Auth
-keepattributes Signature
-keepattributes *Annotation*

# Firebase Firestore — preserve model classes
-keep class com.azeem.worktracker.data.** { *; }
-keepclassmembers class com.azeem.worktracker.data.** { *; }

# Firestore uses reflection for data class deserialization
-keepnames class com.google.firebase.** { *; }
-keep class com.google.firebase.firestore.** { *; }

# Kotlin coroutines
-keepclassmembernames class kotlinx.** {
    volatile <fields>;
}

# Hilt generated components
-keep class dagger.hilt.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager { *; }

# Keep enums
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
