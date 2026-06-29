# Retrofit / OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
-keepattributes Signature
-keepattributes *Annotation*
-keep class retrofit2.** { *; }
-keep interface com.hyperflow.operator.data.network.** { *; }

# kotlinx.serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.hyperflow.operator.**$$serializer { *; }
-keepclassmembers class com.hyperflow.operator.** {
    *** Companion;
}
-keepclasseswithmembers class com.hyperflow.operator.** {
    kotlinx.serialization.KSerializer serializer(...);
}
