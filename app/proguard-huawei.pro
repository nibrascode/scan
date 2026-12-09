# HUAWEI AppGallery flavor only (applied through productFlavors.huawei.proguardFile).
# Rules recommended by Huawei for HMS Core / AppGallery Kit: the HMS SDKs and the AppGallery update SDK must
# never be obfuscated or stripped, otherwise checkAppUpdate fails (rtnCode 7 "Obfuscation is not excluded").
# https://developer.huawei.com/consumer/en/doc/development/AppGallery-connect-Guides/appgallerykit-preparation

-ignorewarnings
-keepattributes *Annotation*
-keepattributes Exceptions
-keepattributes InnerClasses
-keepattributes EnclosingMethod
-keepattributes Signature
-keepattributes SourceFile,LineNumberTable
-keep class com.hianalytics.android.**{*;}
-keep class com.huawei.updatesdk.**{*;}
-keep class com.huawei.hms.**{*;}
-keep class com.huawei.agconnect.**{*;}
-keep class com.huawei.hmf.**{*;}
-keep class com.huawei.openalliance.**{*;}

# App-side classes that talk to HMS.
-keep class com.nibras.scan.billing.HuaweiBilling{*;}
-keep class com.nibras.scan.billing.HuaweiAppUpdate{*;}
