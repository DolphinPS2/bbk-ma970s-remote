# Пульт для BBK MA-970S (RC-58) — 3D IR Remote Control

Полнофункциональный 3D ИК-пульт дистанционного управления для 5.1-акустической системы **BBK MA-970S** (полная замена штатного пульта **BBK RC-58**) для смартфонов Android со встроенным ИК-передатчиком (POCO / Xiaomi / Redmi / Huawei и др.).

<p align="center">
  <a href="https://github.com/DolphinPS2/bbk-ma970s-remote/raw/main/releases/remote-for-bbk-ma970s-v2.3-release.apk"><img src="https://img.shields.io/badge/Download-Android_APK-3DDC84?style=for-the-badge&logo=android&logoColor=black" alt="Download Android APK"/></a>
  <a href="#user-content-ir-codes"><img src="https://img.shields.io/badge/Protocol-NEC_38kHz-0078D6?style=for-the-badge" alt="Protocol NEC 38kHz"/></a>
  <a href="https://github.com/DolphinPS2/bbk-ma970s-remote/releases"><img src="https://img.shields.io/badge/All-Releases-2ea44f?style=for-the-badge&logo=github&logoColor=white" alt="All Releases"/></a>
</p>


<p align="center">
  <img src="docs/screenshots/screen_main.png" width="320" alt="Пульт для BBK MA-970S 3D UI">
</p>

## Основные возможности

- **Все 17 из 17 оригинальных ИК-команд:** Питание (Standby), Вход (Input), Режим (5.1 / 2.1), Без звука (Mute), Сброс (Default), Громкость (±), Бас (±5), Высокие частоты (±5), Тыловые каналы (Surround), Центральный канал (Center) и Сабвуфер (Subwoofer).
- **Эргономика управления одной рукой:** Ежедневные клавиши (`ПИТАНИЕ`, `СТАРТ`, `ГРОМКОСТЬ ▲/▼`) расположены в нижней зоне под большой палец, а редкие системные настройки — в верхней части экрана.
- **Объёмный 3D-интерфейс и 12 тем оформления:** Кнопки с 3D-фасками, пружинной анимацией нажатия, тактильным виброоткликом и неоновой AMOLED-подсветкой. VFD-дисплей со световым переливом и инерционным 3D-барабаном выбора тем (переключение также работает лёгким встряхиванием смартфона).
- **Полноэкранный Таймер сна и Будильник:**
  - Автоматическое выключение акустики через 30–180 минут с опцией плавного снижения громкости перед сном.
  - Утренний будильник (по таймеру или точному времени) на включение акустики без резкого скачка громкости.
- **Умные сценарии и «Комендантский час» (23:00 – 07:00):**
  - Кнопка **«СТАРТ +5/+5/+2»** автоматически выставляет любимый профиль тембра (`BASS +5`, `TREBLE +5`, `VOL +2`).
  - Ночной режим **«Комендантский час»** ограничивает громкость до уровня `1` в ночное время и блокирует случайное повышение звука.

<a name="ir-codes"></a>

## Карта ИК-кодов (NEC, 38 кГц, адрес `0x42BD`, MSB first)

| Функция | Код (Hex) | Функция | Код (Hex) |
| :--- | :---: | :--- | :---: |
| **STANDBY (Питание)** | `0x50` | **BASS + / −** | `0x90` / `0xD0` |
| **INPUT (Вход)** | `0x08` | **TREBLE + / −** | `0x88` / `0xC8` |
| **MODE (5.1 / 2.1)** | `0x48` | **SURR + / −** | `0x40` / `0x20` |
| **MUTE (Без звука)** | `0x60` | **CENTER + / −** | `0xC0` / `0xA0` |
| **DEFAULT (Сброс)** | `0x00` | **SUB + / −** | `0xB0` / `0x10` |
| **VOLUME ▲ / ▼** | `0xE0` / `0x68` | | |

## Сборка из исходников (без Android Studio)

Проект собирается консольно с помощью стандартных утилит Android SDK (`aapt2`, `javac 8`, `d8`, `zipalign`, `apksigner`):

```bash
./build.sh
```

Готовый подписанный APK находится в разделе [Releases](../../releases) (`releases/remote-for-bbk-ma970s-v2.3-release.apk`).

## Правовая информация

Независимый open-source проект, созданный для обеспечения совместимости с аудиосистемой BBK MA-970S. Не является официальным продуктом компании BBK Electronics.
