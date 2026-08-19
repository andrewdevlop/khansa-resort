# Keep Moshi/Retrofit DTOs (used by reflection when backend is wired up)
-keep class com.tera.hoteltv.data.remote.dto.** { *; }
-keepclassmembers class ** {
    @com.squareup.moshi.Json <fields>;
}
