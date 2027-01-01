# Keep kotlinx.serialization generated serializers intact
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.SerializationKt
-keep,includedescriptorclasses class com.shoppinglist.app.wear.data.**$$serializer { *; }
-keepclassmembers class com.shoppinglist.app.wear.data.** {
    *** Companion;
}
