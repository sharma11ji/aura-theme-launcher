# Aura Launcher ProGuard / R8 Rules
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class com.sharma11ji.auralauncher.model.** {
    *;
}
