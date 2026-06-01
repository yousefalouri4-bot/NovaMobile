# Kotlin
-keep class kotlin.Metadata { *; }
-keep class kotlin.reflect.** { *; }

# kotlinx.serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class **$Companion {
    kotlinx.serialization.KSerializer serializer(...);
}
-if class **
-keepclasseswithmembers class <1> {
    static <1>$Companion Companion;
}

# Media3 / ExoPlayer
-keep class androidx.media3.** { *; }
-dontwarn androidx.media3.**

# Stremio / Ktor
-dontwarn io.ktor.**
-dontwarn org.slf4j.**

# Compose
-keep class androidx.compose.runtime.** { *; }
