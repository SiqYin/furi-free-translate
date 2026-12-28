# Keep kotlinx.serialization generated serializers for our data classes.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class com.siqyin.furitranslate.** {
    *** Companion;
}
-keepclasseswithmembers class com.siqyin.furitranslate.** {
    kotlinx.serialization.KSerializer serializer(...);
}
