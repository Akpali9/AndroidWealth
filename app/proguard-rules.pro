# This is a configuration file for ProGuard.
# http://proguard.sourceforge.net/index.html#manual/usage.html

-dontusemixedcaseclassnames
-verbose

# Preserve all public and protected classes, and their public and protected members.
-keepclasseswithmembernames class * {
    native <methods>;
}

# Keep Kotlin data classes
-keep class kotlin.** { *; }
-keep class kotlinx.** { *; }

# Keep Room classes
-keep class androidx.room.** { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao class * { *; }

# Keep Hilt classes
-keep class com.google.dagger.hilt.** { *; }
-keep @dagger.hilt.android.HiltAndroidApp class * { *; }

# Keep Jetpack Compose classes
-keep class androidx.compose.** { *; }

# Keep Ktor classes
-keep class io.ktor.** { *; }

# Keep Supabase classes
-keep class io.github.supabase.** { *; }

# Keep serialization classes
-keepclassmembers class ** {
    *** *Companion;
}
-keepclasseswithmembers class ** {
    kotlinx.serialization.KSerializer <methods>;
}

# Keep ViewModel classes
-keep class androidx.lifecycle.ViewModel { *; }
-keepclasseswithmembers class * extends androidx.lifecycle.ViewModel {
    public <init>(...);
}

# Keep our model classes
-keep class com.goalgetter.app.data.model.** { *; }
-keep class com.goalgetter.app.data.repository.** { *; }

# Keep Parcelable implementation
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

# Uncomment this to preserve the line number information for
# debugging stack traces.
-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
-renamesourcefileattribute SourceFile
