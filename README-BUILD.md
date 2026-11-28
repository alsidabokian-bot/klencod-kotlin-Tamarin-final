# تمارين (Tamarin) - دليل البناء

## المتطلبات
- Android Studio أو codeassist
- JDK 17
- Android SDK مع API 35

## البناء
1. افتح مجلد المشروع في codeassist.
2. انتظر حتى تكتمل مزامنة Gradle وتنزيل المكتبات.
3. نفّذ `Build > Build APK` أو `./gradlew assembleDebug`.
4. لتشغيل الاختبارات: `./gradlew test`.

## ملاحظة
ملف `gradle-wrapper.jar` غير مرفق. إن لم تقم البيئة بإنشائه تلقائياً، شغّل `gradle wrapper --gradle-version 8.9`.

## الهيكل
- `domain/`: النماذج والتحقق من المدخلات
- `data/`: Room وDataStore والمستودعات
- `workout/`: محرك التدريب والجولات والمؤقت
- `service/`: خدمة المقدمة والإشعار
- `audio/`: الأصوات والنطق العربي
- `ui/`: الشاشات والتصميم والتنقل