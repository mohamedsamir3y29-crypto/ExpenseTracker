# 💰 Expense Tracker — تطبيق إدارة المصروفات

تطبيق Android مبني بلغة **Kotlin** و **Jetpack Compose**، بيساعد المستخدم يسجّل دخله ومصروفاته ويتابع رصيده وإحصائياته، وكل البيانات محفوظة على الموبايل نفسه (من غير إنترنت أو سيرفر).

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF)
![Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4)
![Room](https://img.shields.io/badge/Database-Room-orange)

---

## 📌 فكرة المشروع (Overview)

ناس كتير مش عارفة فلوسها بتروح فين. التطبيق ده بيحل المشكلة دي بطريقة بسيطة:

- تسجيل أي دخل أو مصروف في ثواني مع التصنيف والتاريخ وملاحظة.
- رصيد حالي واضح، وإجمالي الدخل والمصروفات.
- إحصائيات بالأسبوع / الشهر / السنة، وتوزيع المصروفات حسب التصنيف.

## ✨ المميزات (Key Features)

- 📊 **الشاشة الرئيسية:** الرصيد الحالي، الدخل والمصروفات، أحدث العمليات، وأزرار سريعة.
- ➕ **إضافة وتعديل وحذف** العمليات مع تصنيفات جاهزة.
- 🗂️ **سجل العمليات** مجمّع بالشهر مع بحث وفلتر (الكل / دخل / مصروف).
- 📈 **الإحصائيات:** رسم بياني للمصروفات عبر الزمن + توزيع حسب التصنيف.
- 🎯 **ميزانية شهرية** مع شريط تقدّم.
- 🌙 **الوضع الليلي (Dark Mode).**
- 📤 **تصدير البيانات CSV**، وحذف كل البيانات، وشاشة About.
- 🌍 دعم **اللغة العربية** (RTL).

## 📱 لقطات الشاشة (Screenshots)

| الرئيسية | العمليات |
|:---:|:---:|
| <img src="docs/screenshots/home.png" width="260"> | <img src="docs/screenshots/transactions.png" width="260"> |

| إضافة عملية | الإحصائيات |
|:---:|:---:|
| <img src="docs/screenshots/add-transaction.png" width="260"> | <img src="docs/screenshots/statistics.png" width="260"> |

## 🛠️ التقنيات (Tech Stack)

| الجزء | التقنية |
|---|---|
| اللغة | Kotlin |
| واجهة المستخدم | Jetpack Compose + Material 3 |
| التنقل | Navigation Compose |
| إدارة الحالة | ViewModel + StateFlow |
| قاعدة البيانات | Room (محلية على الجهاز) |
| الإعدادات | SharedPreferences |
| البناء | Gradle (KSP) |

## 🗂️ هيكل المشروع

```
app/src/main/java/com/example/expensetracker/
├── data/   → Models, Database (Room), Stats, Settings
├── ui/     → الشاشات (Home, Transactions, Add, Statistics, More) + Theme
├── MainActivity.kt
└── MainViewModel.kt
```

## 🚀 خطوات التشغيل (Getting Started)

1. اعمل Clone للمشروع:
   ```bash
   git clone https://github.com/YOUR_USERNAME/ExpenseTracker.git
   ```
2. افتح المشروع في **Android Studio**، واستنى لما الـ Gradle Sync يخلص.
3. وصّل موبايل Android (وفعّل USB Debugging) أو شغّل Emulator، وبعدين اضغط **Run ▶**.

## 👥 فريق العمل

| الاسم | الدور |
|---|---|
| محمد سمير أحمد أحمد | تصميم وتنفيذ التطبيق |

---

**المقرر:** Mobile App Development — د. محمد كاظم | **المعيد:** م/ رحمه خالد
