# Proguard rules for Namaz-Time
-keepclassmembers class * {
    @androidx.compose.runtime.Composable *;
}
-keep class com.nabiul.namaztime.data.model.** { *; }
