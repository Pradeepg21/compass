# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in C:\Users\91740\AppData\Local\Android\Sdk/tools/proguard/proguard-android.txt
# You can edit the include path and order by changing the proguardFiles
# directive in build.gradle.

# Keep Compose internal members
-keepclassmembers class  * {
    @androidx.compose.runtime.Composable *;
}

# Keep Sensor related classes if needed (though usually fine)
-keep class android.hardware.Sensor { *; }
-keep class android.hardware.SensorManager { *; }
-keep class android.hardware.SensorEvent { *; }
-keep class android.hardware.SensorEventListener { *; }
