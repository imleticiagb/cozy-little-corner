# Room, Coroutines, Coil and kotlinx.serialization ship consumer rules.
# Only project-specific rules live here (research.md §R17).

# Navigation routes are @Serializable classes resolved by their serializer.
-keep @kotlinx.serialization.Serializable class com.diariojaque.navigation.** { *; }
-keepclassmembers class com.diariojaque.navigation.** {
    *** Companion;
    kotlinx.serialization.KSerializer serializer(...);
}

# Enums persisted by name in Room and DataStore must keep their constant names.
-keepclassmembers enum com.diariojaque.** {
    <fields>;
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keepclassmembers enum com.diariojaque.domain.** {
    <fields>;
}
