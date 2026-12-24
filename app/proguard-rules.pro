# ProGuard rules for 8-Ball Pool League
-keepattributes *Annotation*
-keepclassmembers class com.suhag.poolleague.data.** { *; }
-keep,includedescriptorclasses class com.suhag.poolleague.data.**$$serializer { *; }
-keepclassmembers class com.suhag.poolleague.data.**$Companion {
    kotlinx.serialization.KSerializer serializer(...);
}
