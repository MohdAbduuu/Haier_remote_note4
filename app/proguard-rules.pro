# Keep MainActivity referenced from AndroidManifest.xml
-keep public class com.haier.pearl.remote.MainActivity

# Strip debug logs in release if any
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
}
