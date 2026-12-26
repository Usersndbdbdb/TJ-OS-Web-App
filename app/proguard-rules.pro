# Keep WebView JavaScript interfaces
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# Keep WebClient custom classes
-keep class com.tj.tjosforandroidwebapp.webview.** { *; }

# Keep Material Components & AndroidX UI
-keep class com.google.android.material.button.MaterialButton { *; }
-keep class androidx.swiperefreshlayout.widget.SwipeRefreshLayout { *; }
