# Keep Kotlin metadata and annotations required by kotlinx.serialization
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod

# Preserve @Serializable models and their generated serializers
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class * {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.tarot.of.moon.core.domain.**$$serializer { *; }
-keepclassmembers class com.tarot.of.moon.core.domain.** {
    *** Companion;
}

# Preserve Play Billing entry points
-keep class com.android.billingclient.api.** { *; }
