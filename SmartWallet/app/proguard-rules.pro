# AppFunctions Proguard Rules
-keep class dev.alimansour.smartwallet.functions.** { *; }
-keepclassmembers class * {
    @androidx.appfunctions.AppFunctionDeclaration *;
}
