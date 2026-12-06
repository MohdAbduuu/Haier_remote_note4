# Keep MainActivity and custom XML Views referenced from layouts/manifest
-keep public class com.haier.pearl.remote.MainActivity
-keep public class com.haier.pearl.remote.EvaHeroBgView {
    public <init>(android.content.Context);
    public <init>(android.content.Context, android.util.AttributeSet);
    public <init>(android.content.Context, android.util.AttributeSet, int);
}
-keep public class com.haier.pearl.remote.EvaTempBarView {
    public <init>(android.content.Context);
    public <init>(android.content.Context, android.util.AttributeSet);
    public <init>(android.content.Context, android.util.AttributeSet, int);
}
-keep public class com.haier.pearl.remote.EvaIconView {
    public <init>(android.content.Context);
    public <init>(android.content.Context, android.util.AttributeSet);
    public <init>(android.content.Context, android.util.AttributeSet, int);
}

# Strip debug logs in release if any
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
}
