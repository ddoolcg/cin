-optimizationpasses 5
-dontusemixedcaseclassnames
-dontskipnonpubliclibraryclasses
-dontpreverify
-verbose
-ignorewarnings
-optimizations !code/simplification/arithmetic,!field/*,!class/merging/*
-keep class com.google.** { *; }
-keep class android.support.v4.** { *; }
-keep interface android.support.v4.app.** { *; }
-keep public class * extends android.support.v4.**
-keep public class * extends android.app.Fragment
-keep public class * extends android.app.backup.BackupAgentHelper
-keep public class * extends android.preference.Preference
-keep public class * extends android.app.Activity
-keep public class * extends android.view.View
-keepattributes *Annotation*,Signature,Exceptions,InnerClasses,SourceFile,LineNumberTable
-keep class **.bean.** { *; }
-keep class androidx.constraintlayout.solver.** {*;}
#第三方SDK
-keep class com.tencent.** { *; }
-keep class cn.qssq666.** { *; }
-keep class devin.com.picturepicker.** { *; }
-keep class com.umeng.** { *; }
-keep class com.iflytek.**{*;}
-dontwarn cn.jiguang.**
-keep class cn.jiguang.** { *; }
-dontwarn cn.jpush.**
-keep class cn.jpush.** { *; }
#日历
-keep class com.lcg.comment.view.calenderGroup.** { *; }
-keep class com.haibin.calendarview.** { *; }
-keep class tv.danmaku.ijk.media.player.** { *; }
#第三方SDK end
-keepclasseswithmembernames class * {
native <methods>;
}

-keepclasseswithmembers class * {
public <init>(android.content.Context, android.util.AttributeSet);
}

-keepclasseswithmembers class * {
public <init>(android.content.Context, android.util.AttributeSet, int);
}

-keepclassmembers  class * extends android.app.Activity {
   public void *(android.view.View);
   <fields>;
}

-keepclassmembers enum * {
public static **[] values();
public static ** valueOf(java.lang.String);
}

-keep class * implements android.os.Parcelable {
  public static final android.os.Parcelable$Creator *;
}

-keepclassmembers class * {
   public <init>(org.json.JSONObject);
}
#ListActivity.ListViewModel 使用 start
-keepclassmembers class * {
   public <init>(com.lcg.mylibrary.BaseActivity);
   <init>(com.lcg.mylibrary.BaseActivity);
}
#ListActivity.ListViewModel 使用 end
#glide start
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep public class * extends com.bumptech.glide.module.AppGlideModule
-keep public enum com.bumptech.glide.load.ImageHeaderParser$** {
  **[] $VALUES;
  public *;
}
-dontwarn com.bumptech.glide.**
#glide end
#协程 start
# ServiceLoader support
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepnames class kotlinx.coroutines.android.AndroidExceptionPreHandler {}
-keepnames class kotlinx.coroutines.android.AndroidDispatcherFactory {}

# Most of volatile fields are updated with AFU and should not be mangled
-keepclassmembernames class kotlinx.** {
volatile <fields>;
}
#协程 end
#eventbus start
-keepattributes *Annotation*
-keepclassmembers class * {
@org.greenrobot.eventbus.Subscribe <methods>;
}
-keep enum org.greenrobot.eventbus.ThreadMode { *; }

# And if you use AsyncExecutor:
-keepclassmembers class * extends org.greenrobot.eventbus.util.ThrowableFailureEvent {
<init>(java.lang.Throwable);
}
#eventbus end
#支付宝SDK start
-dontwarn android.net.**
-keep class android.net.SSLCertificateSocketFactory{*;}
#支付宝SDK end
# OrmLite start
-keep class com.j256.**
-keepclassmembers class com.j256.** { *; }
-keep enum com.j256.**
-keepclassmembers enum com.j256.** { *; }
-keep interface com.j256.**
-keepclassmembers interface com.j256.** { *; }
-keep class **.db.** { *; }
#OrmLite end
#高德 satrt
#3D 地图 V5.0.0之前：
-keep class com.amap.api.**{*;}
-keep class com.autonavi.**{*;}
-keep class com.loc.**{*;}
-keep class  android.telephony.TelephonyManager.**{*;}
#高德end
#百家云 start
#百家云混淆规则
-keep class tv.danmaku.ijk.media.bjplayer.** { *; }
-keep class com.tencent.**{*;}
-keep class de.mindpipe.android.logging.log4j.**{*;}
-keep class org.apache.log4j.**{*;}
-dontwarn com.baijiahulian.**
-dontwarn com.bjhl.**
-keep class com.baijiahulian.**{*;}
-keep class com.bjhl.**{*;}
-keep class com.baijia.**{*;}
-keep class com.baijiayun.**{*;}
-keep class org.webrtc.**{*;}
# RxJava混淆规则
-dontwarn sun.misc.**
-keepclassmembers class rx.internal.util.unsafe.*ArrayQueue*Field* {
    long producerIndex;
    long consumerIndex;
}
-keepclassmembers class rx.internal.util.unsafe.BaseLinkedQueueProducerNodeRef {
    rx.internal.util.atomic.LinkedQueueNode producerNode;
}
-keepclassmembers class rx.internal.util.unsafe.BaseLinkedQueueConsumerNodeRef {
    rx.internal.util.atomic.LinkedQueueNode consumerNode;
}
#百家云 end
#-printmapping mapping.txt
#阿里热更新 start
#-applymapping ../bakApk/app-tbox-1.4.0-mapping.txt
#hotfix
-keep class com.taobao.sophix.**{*;}
-keep class com.ta.utdid2.device.**{*;}
-dontwarn com.alibaba.sdk.android.utils.**
#防止inline
-dontoptimize
-keepclassmembers class com.lcg.ycjy.MyApplication {
    public <init>();
}
-keep class com.lcg.ycjy.SophixStubApplication$RealApplicationStub
#阿里热更新 end
#oss start
-keep class com.alibaba.sdk.android.oss.** { *; }
-dontwarn okio.**
-dontwarn org.apache.commons.codec.binary.**
#oss end
#阿里播放器start
-keep class com.alivc.**{*;}
-keep class com.aliyun.**{*;}
-keep class com.cicada.**{*;}
-dontwarn com.alivc.**
-dontwarn com.aliyun.**
-dontwarn com.cicada.**
#阿里播放器end
#图片剪裁库start
-dontwarn com.yalantis.ucrop**
-keep class com.yalantis.ucrop** { *; }
-keep interface com.yalantis.ucrop** { *; }
#阿里播放器end