# CoolMod (Fabric 1.21.11)

Небольшой, но эффектный мод для Minecraft Fabric **1.21.11** — добавляет **Посох грома (Thunder Staff)**.

## Что делает мод

- Добавляет предмет **Thunder Staff** (`coolmod:thunder_staff`).
- **ПКМ**: бьёт молнией в блок/точку, на которую вы смотрите (дальность ~48 блоков).
- **Ударная волна**: при ударе молнии ближайшие мобы отбрасываются.
- **Shift + ПКМ (Storm Dash)**: рывок вперёд с эффектами Slow Falling и Resistance (удобно для движения/уклонения).
- Во время грозы кулдаун удара молнии уменьшается.
- При использовании даёт короткие бафы (Speed / Fire Resistance на ударе, Resistance / Slow Falling на рывке).
- Эффекты частиц, звуки, сообщения в action bar.
- Крафт: алмаз сверху и 2 blaze rod по центру.

## Крафт

```
 D 
 B 
 B 
```

- `D` — Diamond
- `B` — Blaze Rod

## Требования

- Java 21
- Minecraft 1.21.11
- Fabric Loader >= 0.16.14
- Fabric API

## Сборка

> Версии в `gradle.properties` подобраны под 1.21.11. Если нужно, сверяйте актуальные версии на https://fabricmc.net/develop

```bash
cd /home/solv1x/cool-fabric-mod
JAVA_HOME=/usr/lib/jvm/java-21-openjdk gradle build
```

Готовый jar появится в `build/libs/`.

## Установка

1. Установите Fabric Loader для Minecraft 1.21.11.
2. Положите Fabric API и jar мода в папку `mods`.
3. Запустите игру.

## Текстура

Текстура посоха сделана для мода (16x16). За основу силуэта использован CC0-материал из интернета: `annealed_copper_rod.png` из репозитория [malcolmriley/unused-textures](https://github.com/malcolmriley/unused-textures) (CC0), далее переработан под Thunder Staff.
