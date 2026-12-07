====================================================================
ПАСПОРТ ПРОЕКТА: BBK CINEMA 3D PRO v2.2 RELEASE (BBK MA-970S / RC-58)
====================================================================
- ОС ПК:          EndeavourOS Linux (Arch-based, user: dolphin, host: DPS2Titan)
- Корень проекта: /run/media/dolphin/SeaGate/bbk-rc58
- Android SDK:    /run/media/dolphin/SeaGate/android-sdk (build-tools 34.0.0, android-34)
- Смартфон:       Poco F4 GT / Redmi K50 Gaming (ingres), Evolution X 17, AMOLED 120Hz, ИК /dev/lirc0
- Сборка/деплой:  cd /run/media/dolphin/SeaGate/bbk-rc58 && ./build.sh
- Правило вывода: Все файлы разбиты на компактные модули. В чате выдавать по 1-2 коротких блока за раз.

[МОДУЛЬНАЯ СТРУКТУРА ПРОЕКТА]
/run/media/dolphin/SeaGate/bbk-rc58/
├── build.sh                                 -> Консольная сборка (aapt2 + javac 8 + d8 + zipalign + apksigner) и деплой
├── AndroidManifest.xml                      -> Манифест (ru.diy.bbkrc58, TRANSMIT_IR, VIBRATE, WAKE_LOCK)
├── release_keystore/                        -> Постоянный релизный ключ (release.jks + KEYSTORE_INFO.txt)
├── debug.keystore                           -> Ключ подписи (pass: android)
├── bbk-rc58.apk                             -> Актуальный подписанный APK (v2.1 Final)
├── PROJECT_LOG.txt                          -> Главный паспорт и карта модулей
├── RC58_CODES.txt                           -> Таблица 17/17 подтверждённых ИК-кодов (0x42BD, 38 кГц)
├── docs/                                    -> Копии паспорта и таблицы кодов
├── releases/                                -> Эталонные релизы (v1.0-gold, v2.0-3d-pro, v2.1-final)
├── archive/                                 -> Исходные дампы и архивы
├── res/                                     -> Адаптивная неоново-аметистовая иконка (mipmap-anydpi-v26)
└── src/ru/diy/bbkrc58/
    ├── Rc58Codes.java                       -> [Модуль 1] Константы 17 кодов NEC
    ├── ThemeManager.java                    -> [Модуль 2] Палитры 12 русских 3D-скинов
    ├── UiAnim.java                          -> [Модуль 3] Пружинная 3D-физика и AMOLED-вспышки кнопок
    ├── UiFactory.java                       -> [Модуль 4] 3D-фаски, углубления и векторные иконки
    ├── VfdHeaderView.java                   -> [Модуль 5] VFD-дисплей, Shader-перелив, двусторонний 3D-барабан
    ├── RemoteDeckView.java                  -> [Модуль 6] Эргономичная раскладка под одну руку + Старт + Комендантский час
    ├── SleepModalView.java                  -> [Модуль 7] Полноэкранный Таймер сна (до 3ч + затухание) и Будильник (3x3 + время)
    ├── SoundMacroEngine.java                -> [Модуль 8] Секвенсор макросов (Старт +5/+5/+2, Ночь MAX=1, Коменд. час 23-07)
    ├── ShakeDetector.java                   -> [Модуль 9] Смена скинов встряхиванием
    └── MainActivity.java                    -> [Модуль 10] Связующий каркас, WakeLock и ИК-передатчик
====================================================================

[ЖУРНАЛ ПУБЛИКАЦИИ И ДИСТРИБУЦИИ]
- 2026-12-08: Релиз v2.2 опубликован на GitHub: https://github.com
- 2026-12-08: Полные бэкапы (с release_keystore/) сохранены в:
              1) /run/media/dolphin/SeaGate/bbk-rc58-FULL-BACKUP
              2) ~/bbk-rc58-FULL-BACKUP
- 2026-12-08: Подготовлен пакет для RuStore в папке store_assets/rustore/:
              * icon_512x512.png (иконка магазина 512x512)
              * PRIVACY_POLICY.md (опубликована в репозитории GitHub)
              * Описание и дисклеймер в docs/STORE_LISTING.md
              * Релизный APK: releases/remote-for-bbk-ma970s-v2.2-release.apk
====================================================================
- 2026-12-08: Витрина GitHub полностью оформлена (живой скриншот, MIT LICENSE, Topics, Privacy Policy):
              https://github.com/DolphinPS2/bbk-ma970s-remote
- 2026-12-08: Подготовлен готовый пост с разметкой для 4PDA в docs/4PDA_POST.txt
====================================================================
