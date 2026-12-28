# ProGuard / R8 rules for Papers

# Keep Kotlin Serialization classes used by Navigation3 NavKey routes
-keepattributes *Annotation*,InnerClasses,Signature
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.example.papers.**$$serializer { *; }
-keepclassmembers class com.example.papers.** {
    *** Companion;
}
-keepclasseswithmembers class com.example.papers.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep NavigationKey route models for state restoration
-keep class com.example.papers.NavigationKeys$** { *; }
-keep class com.example.papers.HomeKey { *; }
-keep class com.example.papers.ViewerKey { *; }
-keep class com.example.papers.ExportsKey { *; }
-keep class com.example.papers.SettingsKey { *; }

# Keep Coil reflection checks quiet
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
