# CambiApp 🇻🇪

[**Español**](#español) | [**English**](#english)

---

<a name="español"></a>
# Español 🇪🇸

Calculadora de divisas para Venezuela que proporciona tasas de USD BCV, EUR BCV y USDT P2P en tiempo real. 

Construida con **Kotlin + Jetpack Compose + Material 3 + Clean Architecture**.

## ✨ Características
- **Tasas en tiempo real:** Obtiene datos actualizados del BCV y Binance.
- **Sistema de Fallback:** Si la API principal falla, realiza scraping directo del BCV para garantizar disponibilidad.
- **Caché Offline:** Acceso a las últimas tasas guardadas mediante Room Database.
- **Widget de Pantalla:** Visualiza las tasas rápidamente desde tu launcher (Jetpack Glance).
- **Actualización Automática:** Sincronización en segundo plano cada 2 horas (WorkManager).
- **Interfaz Moderna:** Diseño limpio, minimalista y con soporte para modo oscuro.

## 🛠️ Tecnologías
- **UI:** Jetpack Compose, Material 3
- **Arquitectura:** Clean Architecture + MVVM
- **Inyección de Dependencias:** Hilt
- **Red:** Ktor Client
- **Parsing:** JSoup (Scraping BCV), Kotlinx Serialization
- **Base de Datos:** Room
- **Background Tasks:** WorkManager

## 📊 Fuentes de Datos
| Tasa | Fuente Primaria | Fallback |
|------|----------------|----------|
| **USD / EUR BCV** | `ve.dolarapi.com` | Scraping `bcv.org.ve` |
| **USDT P2P** | Binance P2P API | Scraping alternativo |

## 🚀 Instalación
1. Clona el repositorio.
2. Abre el proyecto en **Android Studio Ladybug (2024.2.1+)**.
3. Sincroniza Gradle.
4. Ejecuta en un dispositivo o emulador con **API 26+**.

---

<a name="english"></a>
# English 🇺🇸

Currency calculator for Venezuela providing real-time USD BCV, EUR BCV, and USDT P2P rates.

Built with **Kotlin + Jetpack Compose + Material 3 + Clean Architecture**.

## ✨ Features
- **Real-time Rates:** Fetches up-to-date data from BCV and Binance.
- **Fallback System:** If the primary API fails, it performs direct scraping from the BCV website to ensure availability.
- **Offline Cache:** Access the latest saved rates via Room Database.
- **Home Screen Widget:** View rates quickly from your launcher using Jetpack Glance.
- **Automatic Refresh:** Background synchronization every 2 hours via WorkManager.
- **Modern UI:** Clean, minimalist design with Dark Mode support.

## 🛠️ Tech Stack
- **UI:** Jetpack Compose, Material 3
- **Architecture:** Clean Architecture + MVVM
- **Dependency Injection:** Hilt
- **Networking:** Ktor Client
- **Parsing:** JSoup (BCV Scraping), Kotlinx Serialization
- **Database:** Room
- **Background Tasks:** WorkManager

## 📊 Data Sources
| Rate | Primary Source | Fallback |
|------|----------------|----------|
| **USD / EUR BCV** | `ve.dolarapi.com` | `bcv.org.ve` Scraping |
| **USDT P2P** | Binance P2P API | Alternative Scraping |

## 🚀 Setup
1. Clone the repository.
2. Open the project in **Android Studio Ladybug (2024.2.1+)**.
3. Sync Gradle.
4. Run on a device or emulator with **API 26+**.

---

## 🏛️ Architecture Overview

```mermaid
graph TD
    UI(Compose UI) --> VM(ViewModel)
    VM --> UC(Use Cases)
    UC --> REPO(Repository Interface)
    REPO --> IMPL(Repository Implementation)
    IMPL --> API(Remote API / Scraping)
    IMPL --> DB(Local Room DB)
```

---
**Disclaimer:** *Esta aplicación es una herramienta informativa. Los datos son obtenidos de fuentes públicas y pueden variar.*
