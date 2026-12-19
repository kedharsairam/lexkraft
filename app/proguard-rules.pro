# kotlinx.serialization keeps generated serializers reachable through reflection
# on the companion; without these R8 strips them and curve loading fails at
# runtime in a release build only — the worst place to discover it.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**

-keepclassmembers class com.kedharsairam.lexkraft.core.coverage.** {
    *** Companion;
}
-keepclasseswithmembers class com.kedharsairam.lexkraft.core.coverage.** {
    kotlinx.serialization.KSerializer serializer(...);
}
