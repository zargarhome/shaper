# Shaper (شیپر)

یک بازی اندرویدی حفظ تعادل و چیدن اشکال هندسی با کنترل روان، مراحل متنوع و چالش‌برانگیز (الاکلنگ، باد، سکوی متحرک و باریک)، حالت بی‌نهایت و جدول امتیازات محلی با پشتیبانی کامل از زبان **فارسی (RTL)** و **English**.

---

## کامپایل در GitHub Actions

### ۱. ساخت نسخه Debug (خودکار)
با هر Push به مخزن، فایل `.github/workflows/build.yml` اجرا می‌شود و خروجی `shaper-debug-apk` را در تب **Actions → Artifacts** قرار می‌دهد.

### ۲. ساخت نسخه Release امضاشده (APK / AAB)
در تب **Actions**، گزینه **Build Release APK / AAB** را انتخاب کرده و **Run workflow** را بزنید. در فرم بازشده می‌توانید انتخاب کنید:
- **`keystore_mode`**:
  - `use_secrets` — استفاده از Keystore قبلی شما که در GitHub Secrets ذخیره شده است.
  - `generate_new` — ساخت خودکار یک Keystore جدید با `alias = upload` و دانلود فایل‌های پشتیبان از Artifact (برای ۳ روز نگه داشته می‌شود؛ حتماً دانلود و در جای امن ذخیره کنید).
- **`build_format`**: انتخاب `apk`، `aab` (مخصوص کافه‌بازار / گوگل‌پلی) یا `both`.
- **`create_release`** و **`release_tag`**: انتشار خودکار فایل‌های نهایی در **GitHub Releases** (مثلاً `v1.0.0`).

#### افزودن Keystore موجود به GitHub Secrets
برای امنیت رمزها، GitHub Actions اجازه وارد کردن رمز به‌صورت مخفی در فرم اجرا را نمی‌دهد؛ پس اگر Keystore خود را دارید، در **Settings → Secrets and variables → Actions** این ۳ مقدار را اضافه کنید (`keyAlias` باید `upload` باشد):
- `RELEASE_KEYSTORE_BASE64` — خروجی Base64 فایل `.jks`
- `STORE_PASSWORD` — رمز keystore
- `KEY_PASSWORD` — رمز کلید `upload`

تبدیل فایل `.jks` به Base64:
- **Linux / macOS**: `base64 -w 0 my-upload-key.jks` (یا در macOS: `base64 -i my-upload-key.jks | tr -d '\n'`)
- **Windows (PowerShell)**: `[Convert]::ToBase64String([IO.File]::ReadAllBytes("my-upload-key.jks"))`

---

## ساخت محلی (Local Build)

```bash
gradle :app:assembleDebug
# یا در صورت وجود gradlew:
./gradlew :app:assembleDebug
```

خروجی APK در مسیر `app/build/outputs/apk/debug/app-debug.apk` ساخته می‌شود.

## زبان‌ها
- پشتیبانی کامل از **فارسی (RTL)** با فونت **Vazirmatn** و **English** با فونت‌های **Fredoka / Outfit**.
- تغییر لحظه‌ای زبان از دکمه `فا / EN` بالای صفحه اصلی یا بخش **تنظیمات** (و همچنین تنظیمات زبان هر برنامه در اندروید ۱۳ به بالا).

---

## برنامک ایتا (Eitaa Mini App)

نسخه مستقل وب‌اپ بازی (مناسب اجرای مستقیم داخل پیام‌رسان **ایتا**) در پوشه `eitaa-miniapp/` قرار دارد و مستقیماً از SDK رسمی ایتا (`https://developer.eitaa.com/eitaa-web-app.js`) استفاده می‌کند (شامل تمام‌صفحه کردن برنامک، دکمه بازگشت ایتا، لرزش لمسی و دریافت نام کاربر).

### راه‌اندازی و ثبت در ایتا
1. در مخزن GitHub به مسیر **Settings → Pages** بروید و **Source** را روی **GitHub Actions** قرار دهید. با هر Push، فایل `.github/workflows/eitaa-pages.yml` برنامک را به‌صورت خودکار روی HTTPS منتشر می‌کند.
2. آدرس نهایی `https://<username>.github.io/<repo>/` را در ربات **`@myminiapp_app`** در ایتا ثبت کنید.

