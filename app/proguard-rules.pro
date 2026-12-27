# ProGuard / R8 rules for 8BPL
-keepattributes *Annotation*

# Keep all data models, SyncManager (including DiscoveryBeacon/SyncUiState/SyncRole), UpdateChecker, and TournamentEngine intact
-keep class com.suhag.poolleague.data.** { *; }
-keepclassmembers class com.suhag.poolleague.data.** { *; }
-keep class com.suhag.poolleague.data.SyncManager$** { *; }
-keepclassmembers class com.suhag.poolleague.data.SyncManager$** { *; }
-keep,includedescriptorclasses class com.suhag.poolleague.data.**$$serializer { *; }
-keepclassmembers class com.suhag.poolleague.data.**$Companion {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep class com.suhag.poolleague.ui.util.** { *; }
-keep,includedescriptorclasses class com.suhag.poolleague.ui.util.**$$serializer { *; }
-keepclassmembers class com.suhag.poolleague.ui.util.**$Companion {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep kotlinx.serialization runtime annotations and serializer lookup
-keepattributes RuntimeVisibleAnnotations,AnnotationDefault,Signature,InnerClasses,EnclosingMethod
-keepclassmembers class * {
    @kotlinx.serialization.SerialName <fields>;
}
