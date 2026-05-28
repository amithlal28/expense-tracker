# Add project specific ProGuard rules here.

# Keep Firebase model classes
-keepclassmembers class com.expensetracker.app.data.model.** {
    *;
}

# Keep Kotlin Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep Credential Manager
-if class androidx.credentials.CredentialManager
-keep class androidx.credentials.playservices.** {
    *;
}
