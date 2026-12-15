# Дополнения Maniac 2.90

Цель: Minecraft Java 1.20.1 + Forge 47.4.29 + Java 17.

## Пять дополнений

| Дополнение | Закреплённая версия | Сторона |
|---|---:|---|
| [Simple Voice Chat](https://modrinth.com/mod/simple-voice-chat/version/S11m0QIb) | 2.6.22 | Клиент + сервер |
| [AmbientSounds](https://modrinth.com/mod/ambientsounds/version/YOYpWGZg) | 6.3.11 | Только клиент |
| [Sound Physics Remastered](https://modrinth.com/mod/sound-physics-remastered/version/qeWNOzYk) | 1.4.10 Beta | Клиент + сервер |
| [Embeddium](https://modrinth.com/mod/embeddium/version/UTbfe5d1) | 0.3.31 | Только клиент |
| [Oculus](https://modrinth.com/mod/oculus/version/iQ1SwGc3) | 1.8.0 | Только клиент |

Версии закреплены для Minecraft 1.20.1 и Forge, чтобы скрипт не скачивал случайную сборку для другой версии игры. Sound Physics Remastered 1.4.10 для Forge 1.20.1 помечен как Beta.

## Установка на клиент Windows

Скачай папку проекта с GitHub или открой каталог `Maniac-2.90/addons`. Запусти PowerShell в этой папке и выполни:

```powershell
powershell -ExecutionPolicy Bypass -File .\Install-ManiacAddons.ps1 -Side client
```

Скрипт скачивает пять JAR-файлов с Modrinth в `%APPDATA%\.minecraft\mods` и проверяет SHA-1 каждого файла.

## Установка на выделенный сервер

На сервер устанавливаются только моды, поддерживающие серверную сторону:

```powershell
powershell -ExecutionPolicy Bypass -File .\Install-ManiacAddons.ps1 -Side server -TargetModsFolder "D:\MinecraftServer\mods"
```

На сервер попадут Simple Voice Chat и Sound Physics Remastered. Остальные три — клиентские и на выделенный сервер не ставятся.

## Голосовой чат

Simple Voice Chat нужно установить и на сервер, и каждому игроку. Для передачи голоса серверу обычно требуется доступный UDP-порт 24454 (если порт не изменён в конфигурации). Внутри игры меню голосового чата открывается назначенной клавишей V; там доступны выбор микрофона и динамиков/наушников и регулировка громкости игроков. Дальность слышимости задаётся настройкой сервера.

Важно: это отдельное дополнение с собственным голосовым движком, не встроенная собственная аудиосистема Maniac. Сам файл Simple Voice Chat не хранится в GitHub-репозитории; установщик загружает его с Modrinth во время установки.
