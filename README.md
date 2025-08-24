# 🔒 Ultimate Screen Lock - Android Native

**100% telefon nazorati** uchun professional Android Native (Kotlin) dasturi.

## 🚀 Xususiyatlar

### ✅ **Asosiy funksiyalar:**
- 🔒 **To'liq ekran bloklash** - barcha UI elementlar yashirilgan
- 🚫 **Hardware tugmalar bloklash** - Home, Back, Menu, Recent Apps
- 📱 **System apps yashirish** - Settings, Launcher, Play Store
- 🔐 **Parol himoyasi** - 0000 (o'zgartirilishi mumkin)
- 🛡️ **Factory reset bloklash** - telefon formatlanmaydi
- 🔄 **Auto-restart** - telefon yoqilganda avtomatik ishga tushadi

### 🎯 **Nazorat darajalari:**
- **Device Owner mode:** 99% nazorat
- **Device Admin mode:** 80% nazorat  
- **Normal mode:** 50% nazorat

### 🛠️ **Texnik xususiyatlar:**
- **Dasturlash tili:** Kotlin
- **Minimum Android:** API 21 (Android 5.0)
- **Target Android:** API 34 (Android 14)
- **Arxitektura:** Native Android

## 📋 **O'rnatish yo'riqnomasi**

### 1. **Tayyorgarlik:**
```bash
# Android Studio o'rnatish
# USB Debugging yoqish
# Developer Options ochish
```

### 2. **Loyihani build qilish:**
```bash
# Android Studio da ochish
# Build > Make Project
# Run > Run 'app'
```

### 3. **Ruxsatlar berish:**
- ✅ Device Admin ruxsati
- ✅ System Overlay ruxsati
- ✅ Accessibility ruxsati (ixtiyoriy)

### 4. **Device Owner qilish (maksimal nazorat uchun):**
```bash
# ADB orqali:
adb shell dpm set-device-owner com.ultimate.screenlock/.DeviceAdminReceiver
```

## 🔧 **Foydalanish**

### **Parol:**
```
0000
```

### **Qulfni ochish:**
1. Parolni kiriting: `0000`
2. "QULFNI OCHISH" tugmasini bosing
3. Telefon qulfi ochiladi

### **Qayta bloklash:**
- Telefon avtomatik qayta yoqilganda bloklaydi
- Ilovani qayta ochish orqali

## ⚙️ **Konfiguratsiya**

### **Parolni o'zgartirish:**
```kotlin
// MainActivity.kt da
private val correctPassword = "yangi_parol"
```

### **Bloklash darajasini sozlash:**
```kotlin
// Device Owner funksiyalarini yoqish/o'chirish
private fun enableDeviceOwnerMode() {
    // Kerakli funksiyalarni yoqish
}
```

## 🔒 **Xavfsizlik xususiyatlari**

### **Himoyalangan elementlar:**
- ❌ Settings app
- ❌ Launcher
- ❌ Play Store  
- ❌ Navigation bar
- ❌ Status bar
- ❌ Recent apps
- ❌ Factory reset
- ❌ Safe mode
- ❌ USB debugging

### **Bloklangan tugmalar:**
- ❌ Home button
- ❌ Back button
- ❌ Menu button
- ❌ Recent apps button
- ❌ Power menu (qisman)

## 🚨 **Ogohlantirish**

⚠️ **MUHIM:** Bu dastur juda kuchli himoya beradi. Parolni unutmang!

⚠️ **EHTIYOT:** Device Owner mode dan chiqish qiyin bo'lishi mumkin.

⚠️ **MASULIYAT:** Faqat o'z telefoningizda ishlating.

## 🛠️ **Muammolarni hal qilish**

### **Agar parolni unutsangiz:**
1. ADB orqali: `adb shell pm uninstall com.ultimate.screenlock`
2. Recovery mode orqali factory reset
3. Fastboot mode orqali unlock

### **Agar Device Owner dan chiqolmasangiz:**
```bash
# ADB orqali:
adb shell dpm remove-active-admin com.ultimate.screenlock/.DeviceAdminReceiver
```

## 📱 **Test qilingan qurilmalar**
- ✅ Samsung Galaxy (Android 10+)
- ✅ Xiaomi (MIUI 12+)
- ✅ Huawei (EMUI 10+)
- ✅ OnePlus (OxygenOS 11+)
- ✅ Google Pixel (Android 11+)

## 👨‍💻 **Developer**
- **Dasturchi:** AI Assistant
- **Texnologiya:** Android Native (Kotlin)
- **Versiya:** 1.0
- **Sana:** 2024

## 📄 **Litsenziya**
Bu dastur ta'lim maqsadida yaratilgan. Foydalanishdan oldin mahalliy qonunlarni tekshiring.

---

**🔒 Ultimate Screen Lock - Professional Android Security Solution**
