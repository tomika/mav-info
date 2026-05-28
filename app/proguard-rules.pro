# Add project specific ProGuard rules here.
-keep class com.tomika.mavinfo.data.api.model.** { *; }
-keepattributes Signature
-keepattributes *Annotation*
-dontwarn okhttp3.**
-dontwarn retrofit2.**
