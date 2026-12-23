# Shaper (شیپر)

یک بازی اندرویدی حفظ تعادل و چیدن اشکال هندسی با کنترل روان، مراحل متنوع و چالش‌برانگیز (الاکلنگ، باد، سکوی متحرک و باریک)، حالت بی‌نهایت و جدول امتیازات محلی با پشتیبانی کامل از زبان **فارسی (RTL)** و **English**.

---

## کامپایل در GitHub Actions

فایل `.github/workflows/build.yml` به‌صورت آماده برای ساخت خودکار فایل APK در گیت‌هاب تنظیم شده است:

1. پروژه را به یک مخزن GitHub ارسال (Push) کنید.
2. وارد تب **Actions** در مخزن شوید و اجرای **Build Android APK** را مشاهده (یا با دکمه **Run workflow** به‌صورت دستی اجرا) کنید.
3. پس از پایان ساخت، فایل **`shaper-debug-apk`** را از بخش **Artifacts** دانلود کنید.

### ساخت نسخه Release (اختیاری)
برای ساخت خودکار APK امضاشده (Release) در GitHub Actions، این سه مقدار را در **Settings → Secrets and variables → Actions** اضافه کنید:
- `RELEASE_KEYSTORE_BASE64` — فایل keystore تبدیل‌شده به Base64
- `STORE_PASSWORD` — رمز keystore
- `KEY_PASSWORD` — رمز کلید `upload`

---

## ساخت محلی (Local Build)

```bash
chmod +x gradlew
./gradlew :app:assembleDebug
```

خروجی APK در مسیر `app/build/outputs/apk/debug/app-debug.apk` ساخته می‌شود.

## زبان‌ها
- پشتیبانی کامل از **فارسی (RTL)** با فونت **Vazirmatn** و **English** با فونت‌های **Fredoka / Outfit**.
- تغییر لحظه‌ای زبان از دکمه `فا / EN` بالای صفحه اصلی یا بخش **تنظیمات** (و همچنین تنظیمات زبان هر برنامه در اندروید ۱۳ به بالا).
