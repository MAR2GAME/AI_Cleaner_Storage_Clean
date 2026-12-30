# Storage Clean release shrink baseline.
# Keep this file brand-neutral where possible so copied shell apps can reuse it.

-repackageclasses com.aicleanerstorage.spaceclean.obf
-adaptclassstrings
-obfuscationdictionary proguard/storageclean-obfuscation-dictionary.txt
-classobfuscationdictionary proguard/storageclean-obfuscation-dictionary.txt
-packageobfuscationdictionary proguard/storageclean-obfuscation-dictionary.txt

# Kotlin, generic signatures, annotations and inner classes are used by Koin,
# Compose, SDK builders, callbacks and reflective platform integrations.
-keepattributes Signature,*Annotation*,InnerClasses,EnclosingMethod,AnnotationDefault

# Room derives the implementation name from WorkDatabase and calls its no-arg constructor.
-keepnames class androidx.work.impl.WorkDatabase
-keep,allowoptimization class androidx.work.impl.WorkDatabase_Impl { public <init>(); }

# Kotlin serialization for type-safe navigation resolves enum and destination
# serial names through Class.forName at runtime.
-keep enum com.aicleanerstorage.spaceclean.base.navigation.MainTab { *; }
-keep class com.aicleanerstorage.spaceclean.base.navigation.AppDestination$* { *; }

# App code that is commonly reached through DI, manifest services, notifications,
# or system callbacks. Avoid keeping feature/skin pages wholesale so R8 can still shrink.
-keep class com.aicleanerstorage.spaceclean.app.MyApp { public <init>(); }
-keep class com.aicleanerstorage.spaceclean.app.MainActivity { public <init>(); }
-keep class com.aicleanerstorage.spaceclean.app.background.AppRuntimeService { public <init>(); }
-keep class com.aicleanerstorage.spaceclean.data.local.notificationcleaner.StorageCleanNotificationListener { public <init>(); }

# Local Trustlook cloud scan AAR. Keep conservatively because it is a binary SDK.
-keep class com.trustlook.** { *; }
