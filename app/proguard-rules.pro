# ProGuard / R8 rules for 8BPL
-keepattributes *Annotation*

# Keep all data models, SyncManager, DiscoveryBeacon, and TournamentEngine intact
-keep class com.suhag.poolleague.data.** { *; }
-keepclassmembers class com.suhag.poolleague.data.** { *; }
-keep,includedescriptorclasses class com.suhag.poolleague.data.**$$serializer { *; }
-keepclassmembers class com.suhag.poolleague.data.**$Companion {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep kotlinx.serialization runtime annotations and serializer lookup
-keepattributes RuntimeVisibleAnnotations,AnnotationDefault,Signature,InnerClasses,EnclosingMethod
-keepclassmembers class * {
    @kotlinx.serialization.SerialName <fields>;
}
