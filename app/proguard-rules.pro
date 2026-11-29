# ProGuard / R8 rules for Papers

# Keep Kotlin Serialization classes used by Navigation3 NavKey routes
-keepattributes *Annotation*,InnerClasses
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
