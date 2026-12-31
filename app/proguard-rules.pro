# Preserve Gson-serialized data model classes during R8 minification
-keep class com.fxpulse.converter.data.model.** { *; }
-keepattributes Signature
-keepattributes *Annotation*
