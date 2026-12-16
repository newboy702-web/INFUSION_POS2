# ProGuard / R8 optimization keep rules for INFUSION_POS

# Keep POS Data Models & Entities
-keep class com.example.infusion_pos.shared.models.** { *; }
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# Room Database keep rules
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Apache POI (Excel Exporter) & Log4j Optional Dependencies
-keep class org.apache.poi.** { *; }
-dontwarn org.apache.poi.**
-dontwarn com.zaxxer.sparsebitset.**
-dontwarn org.apache.commons.compress.**
-dontwarn java.awt.**
-dontwarn javax.swing.**
-dontwarn javax.xml.stream.**
-dontwarn net.sf.saxon.**
-dontwarn org.osgi.framework.**
-dontwarn aQute.bnd.annotation.**
-dontwarn org.apache.logging.log4j.**

# Firebase Firestore & Play Services
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

# jBCrypt Password Hashing
-keep class org.mindrot.jbcrypt.** { *; }

# Glance AppWidget & WorkManager
-keep class androidx.glance.** { *; }
-keep class androidx.work.** { *; }
