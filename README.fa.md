<div dir="rtl">

<p align="center">
  <img width="200" alt="LogoCheghad" src="https://github.com/user-attachments/assets/7488ac10-8447-4dc9-bd53-6630f9c6d9ad" />
</p>
<h1 align="center">چقد</h1>

<p align="center">
  <a href="https://github.com/mmdparsa-dev/Cheghad/releases">
    <img alt="GitHub Release" src="https://img.shields.io/github/v/release/mmdparsa-dev/Cheghad?style=for-the-badge&logo=github&color=181717" />
  </a>
  <a href="https://github.com/mmdparsa-dev/Cheghad/blob/main/LICENSE">
    <img alt="GitHub License" src="https://img.shields.io/github/license/mmdparsa-dev/Cheghad?style=for-the-badge&color=30363D" />
  </a>
  <a href="https://kotlinlang.org/">
    <img alt="100% Kotlin" src="https://img.shields.io/badge/100%25-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" />
  </a>
  <a href="https://developer.android.com/jetpack/compose">
    <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" />
  </a>
  <a href="https://m3.material.io/">
    <img alt="Material 3" src="https://img.shields.io/badge/Material%203-Expressive-6750A4?style=for-the-badge&logo=materialdesign&logoColor=white" />
  </a>
</p>

<p align="center">
  <b>یه اپ سبک و متن‌باز اندرویدی برای دیدن سریع قیمت ارز و سکه.</b>
</p>

<p align="center">
  <a href="#چقد-اصلاً-چیه">فارسی</a>
  •
  <a href="README.md">English</a>
</p>

---

### چقد اصلاً چیه؟

«چقد» یه اپ اندرویدی ساده و سبکه که باهاش می‌تونی سریع قیمت ارز و سکه رو ببینی. اپ رو با **Kotlin** و **Jetpack Compose** و طراحی **Material 3 Expressive** ساختم تا کار باهاش راحت و روون باشه.

آخرین قیمت‌ها هم روی گوشی ذخیره می‌شن؛ پس اگه اینترنت قطع بود یا خوب کار نمی‌کرد، باز هم می‌تونی نرخ‌های اخیر رو نگاه کنی.

---

### چی داره؟

- **ظاهر و حس‌و‌حال**
  - طراحی با Material 3 Expressive
  - تم روشن و تیره
  - نمودار برای دیدن روند قیمت‌ها
  - جا شدن تمیز روی سایزهای مختلف صفحه

- **بدون نت هم کار می‌کنه**
  - ذخیره قیمت‌ها تو دیتابیس محلی با Room3
  - دیدن آخرین داده‌ها وقتی آفلاینی

- **آپدیت قیمت‌ها**
  - گرفتن قیمت‌ها از API با Retrofit
  - کارهای پس‌زمینه با Coroutines تا رابط کاربری گیر نکنه

- **هشدار و یادآور**
  - گذاشتن آلارم برای قیمت‌هایی که برات مهمن
  - یادآوری برای پیگیری نرخ‌ها

- **سبک و اوپن‌سورس**
  - کد تمیز و سبک با Compose
  - کاملاً متن‌باز؛ هرکی خواست می‌تونه کد رو ببینه، ایراد بگیره یا بهترش کنه

- **اندروید تی‌وی و نمایشگرهای بزرگ**
  - چیدمان مخصوص و بهینه برای تلویزیون
  - ناوبری کامل با کنترل تلویزیون (D-pad)
  - سازگار با گوشی، تبلت و تلویزیون
---

### با چی ساخته شده؟

| چی؟ | به چه درد می‌خوره؟ |
| ------------------------- | ----------------------- |
| **Kotlin** | زبان اصلی کدنویسی |
| **Jetpack Compose** | ساخت صفحه‌ها و UI |
| **Material 3 Expressive** | استایل و کامپوننت‌ها |
| **Room3** | نگه داشتن داده روی گوشی |
| **Retrofit** | حرف زدن با سرور و گرفتن نرخ‌ها |
| **Kotlin Coroutines** | کارهای ناهمزمان و بی‌دردسر |
| **Gradle** | بیلد کردن پروژه |

---

### نصب

فایل نصبی آخرین نسخه رو مستقیم از بخش **Releases** بردار:

[دانلود آخرین نسخه](https://github.com/mmdparsa-dev/Cheghad/releases)

یا 

[<img width="250" alt="دریافت از کافه بازار" src="https://github.com/user-attachments/assets/4cd0ebc7-de67-461a-a4a3-d8e72e3d6f87" />](https://cafebazaar.ir/app/com.mmdparsadev.cheghad)
[<img width="250" alt="دریافت از مایکت" src="https://github.com/user-attachments/assets/34619a6f-7c82-4126-94e1-bd2eb202b7f5" />](https://myket.ir/app/com.mmdparsadev.cheghad)
 
---

### بیلد گرفتن تو Android Studio

ریپو رو کلون کن:

```bash
git clone https://github.com/mmdparsa-dev/Cheghad.git
```

بعدش:

1. پروژه رو تو **Android Studio** باز کن.
2. وایسا Gradle وابستگی‌ها رو Sync کنه.
3. گوشی وصل کن یا شبیه‌ساز رو بیار بالا.
4. Run رو بزن و تمام.

---

### کمک و مشارکت

اگه دوست داری توی توسعه پروژه دست به کد بشی، یه سر به [CONTRIBUTING.md](CONTRIBUTING.md) بزن.

---

### پیش‌نمایش
<p align="center">
  <img src="https://github.com/user-attachments/assets/5b081f54-55c8-4271-b2e3-6b3442b388f7" width="250" alt="ScreenShot 1" />
  <img src="https://github.com/user-attachments/assets/23b47e9d-c5a1-4503-b397-c1cce637ff0e" width="250" alt="ScreenShot 2" />
  <img src="https://github.com/user-attachments/assets/1ea6d60a-a169-488f-8df2-c9498fb86b27" width="250" alt="ScreenShot 3" />
</p>

<p align="center">
  <img src="https://github.com/user-attachments/assets/4bbcb40b-46fa-4318-8a91-e6e988a35518" width="250" alt="ScreenShot 4" />
  <img src="https://github.com/user-attachments/assets/0e8cf18b-58a2-45fe-b324-09598167ad68" width="250" alt="ScreenShot 5" />
  <img src="https://github.com/user-attachments/assets/caed6954-9160-4708-b092-8218d9a07c2b" width="250" alt="ScreenShot 6" />
</p>

<p align="center">
  <img src="https://github.com/user-attachments/assets/23f11004-e124-4bb5-bff6-7097fcad23e3" width="250" alt="ScreenShot 7" />
  <img src="https://github.com/user-attachments/assets/5976a702-2df4-42d7-9e94-d4eae88a9cb2" width="250" alt="ScreenShot 8" />
  <img src="https://github.com/user-attachments/assets/582ec5f5-c915-4cab-ad7b-5217a2ef7443" width="250" alt="ScreenShot 9" />
</p>

---

## پیش نمایش تلویزیون

<p align="center">
  <img src="https://github.com/user-attachments/assets/83351610-18b1-43b9-b43f-1220676804ed" width="260" alt="TV ScreenShot 1" />
  <img src="https://github.com/user-attachments/assets/86712b22-7d29-46bb-a80b-015d461f4ac1" width="260" alt="TV ScreenShot 2" />
  <img src="https://github.com/user-attachments/assets/a65f5d2e-df23-493b-b17b-349762b71398" width="260" alt="TV ScreenShot 3" />
</p>

<p align="center">
  <img src="https://github.com/user-attachments/assets/2b225feb-c9ca-42ce-afce-ad9f8d200eb0" width="260" alt="TV ScreenShot 4" />
  <img src="https://github.com/user-attachments/assets/7e118a6c-0a77-4603-9b5b-06f9cf8831c0" width="260" alt="TV ScreenShot 5" />
  <img src="https://github.com/user-attachments/assets/aa11e16c-ced6-4ff2-8008-37150b743f9f" width="260" alt="TV ScreenShot 6" />
</p>

<p align="center">
  <img src="https://github.com/user-attachments/assets/18c5c4f6-dd32-4bf6-8224-bfc967968d81" width="260" alt="TV ScreenShot 7" />
  <img src="https://github.com/user-attachments/assets/c28f86b7-0661-4cbc-8a07-53d93894215e" width="260" alt="TV ScreenShot 8" />
  <img src="https://github.com/user-attachments/assets/aa0b2f11-ba25-4b8b-a84e-7143a15efbda" width="260" alt="TV ScreenShot 9" />
</p>
---


### لایسنس

این پروژه تحت لایسنس **MIT** منتشر شده. برای جزئیات بیشتر [LICENSE](LICENSE) رو ببین.
و این پروژه تحت لایسنس **WTFPL** هم منتشر شده. برای جزئیات بیشتر [LICENSE](LICENCE-WTFPL) رو ببین.
