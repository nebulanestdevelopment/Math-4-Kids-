# Reglas R8 / ProGuard para MateKids 4° (Play Store Release)
-keepattributes Signature,InnerClasses,EnclosingMethod
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Room & SQLite
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Modelos de dominio
-keepclassmembers class com.example.domain.model.** { *; }
