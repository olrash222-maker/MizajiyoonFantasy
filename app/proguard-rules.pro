# Stage 1 ProGuard/R8 Review Notes:
# 1. `-keep class com.mizajiyoon.fantasy.data.** { *; }` is overly broad; it keeps repositories,
#    API services, and helpers instead of only Gson/Firestore data models. Narrow this after verifying release builds.
# 2. If any Firestore models use reflection (toObject) outside `data`, add explicit keep rules for their constructors/fields.
# 3. Broad `-dontwarn` rules for okhttp3/okio/retrofit2 can hide genuine missing-dependency warnings in R8.

# Keep FPL Gson data models and serialized field names
-keepattributes Signature, *Annotation*
-keep class com.mizajiyoon.fantasy.data.** { *; }

# Keep Retrofit service interfaces
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation

# Keep Gson annotations
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# OkHttp / Retrofit
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn retrofit2.**
