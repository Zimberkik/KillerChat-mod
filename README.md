# KillerChat

Fabric 1.21.4 - remembers players holding an iron sword and sends '<nick> killer' to the chat on a hotkey.

**Minecraft:** 1.21.4 · **Лоадер:** Fabric

## Что делает

- Запоминает игроков с железным мечом
- По клавише пишет в общий чат: <ник> убийца
- Никакой автоматики — решение за тобой

## 📦 Готовый файл

| Куда | Файл |
|---|---|
| `1.21.4-fabric/bin` | `killerchat-1.0.0.jar` |

## 🚀 Установка

1. Поставить **Fabric** для Minecraft **1.21.4**.
2. Для Fabric нужен **Fabric API** в папке `mods`.
3. Кинуть jar из `bin/` в `.minecraft/mods`.

## 🔨 Сборка

```powershell
cd '1.21.4-fabric'
.\gradlew.bat build
```

Готовый jar появится в `build/libs/`.

> Нужен JDK: **21** для Fabric 1.21.x, **8** для Forge 1.16.5 и 1.8.9 (там ещё старый Gradle 4.5).

## 📄 Лицензия

MIT — делай что хочешь, только сохрани копирайт. См. [LICENSE](LICENSE).

---

Часть коллекции **ZimSoft** → [все проекты](https://github.com/Zimberkik)
