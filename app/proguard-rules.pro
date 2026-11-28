# PreViz release rules (R8)
# ZXing reads and draws the brush QR codes; keep the reader classes it loads by name
-keep class com.google.zxing.** { *; }
-dontwarn com.google.zxing.**
# CameraX is reflective in places
-dontwarn androidx.camera.**
# Keep line numbers so crash reports stay readable
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
