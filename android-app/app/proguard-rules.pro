-keep class com.hyperflow.operator.** { *; }
-keepclassmembers class com.hyperflow.operator.** { *; }
-keep interface com.hyperflow.operator.** { *; }

# Preserve line numbers for debugging
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
