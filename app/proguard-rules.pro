# Keep WorkManager workers (instantiated by class name).
-keep class * extends androidx.work.ListenableWorker { <init>(...); }
# Keep line numbers for readable local stack traces (no crash reporting is sent anywhere).
-keepattributes SourceFile,LineNumberTable
