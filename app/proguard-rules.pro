# Keep Gson/Retrofit annotations & generic signatures
-keepattributes Signature
-keepattributes *Annotation*
-keepattributes EnclosingMethod
-keepattributes InnerClasses

# Keep all network, data, and model DTO classes and fields for Gson deserialization
-keep class com.ehsaan.play.core.network.** { *; }
-keep class com.ehsaan.play.core.model.** { *; }
-keep class com.ehsaan.play.data.** { *; }
-keep class com.ehsaan.play.feature.person.PersonEntity { *; }
-keep class com.ehsaan.play.feature.search.SearchItem { *; }
-keep class com.ehsaan.play.feature.setting.ExportData { *; }

# Gson
-keep class com.google.gson.** { *; }
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer

# Retrofit
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-dontwarn retrofit2.**
-dontwarn okhttp3.**
-dontwarn okio.**
