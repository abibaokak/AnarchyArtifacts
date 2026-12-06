# AnarchyArtifacts

Плагин для **Paper 1.21.x** (api-version 1.21): 8 сфер и 8 талисманов с
собственными 3D-моделями, пиксельными текстурами и пассивными эффектами.

> Не является копией FunTime / HolyWorld: все модели и текстуры сделаны
> с нуля генератором (`tools/`), ассеты сторонних серверов не используются.

![Сферы](preview/spheres.png)

## Что внутри

| # | Сфера / Талисман | ID |
|---|------------------|----|
| 1 | Страж | `sphere_guardian` / `talisman_guardian` |
| 2 | Император | `sphere_emperor` / `talisman_emperor` |
| 3 | Искатель | `sphere_seeker` / `talisman_seeker` |
| 4 | Охотник | `sphere_hunter` / `talisman_hunter` |
| 5 | Хранитель | `sphere_keeper` / `talisman_keeper` |
| 6 | Анарх | `sphere_anarch` / `talisman_anarch` |
| 7 | Куратор | `sphere_curator` / `talisman_curator` |
| 8 | Варден | `sphere_warden` / `talisman_warden` |

### Сферы

- Предмет `PAPER` с кастомной моделью (`item_model`), куб 16×16×16 с
  рельефными выступающими «пикселями» (48 выступов на сферу).
- Текстура 16×16 пикселей: рисунок строится на четверти 8×8 и зеркалится
  по обеим осям — точная симметрия, 13–20 цветов.
- Работают, пока сфера находится **в руке или во второй руке**
  (`settings.sphere-trigger: HAND`).

### Талисманы

- Предмет `TOTEM_OF_UNDYING` с ванильной моделью и сиянием чар
  (`setEnchantmentGlintOverride(true)`).
- Работают так же — в руке или во второй руке
  (`settings.talisman-trigger: HAND`).

### Эффекты

Броня, сердца, скорость, урон, скорость атаки, сопротивление отбрасыванию,
ночное зрение в Энде, бонус урона по мобам, +10% к дропу «Осколков Энда»
и медленная регенерация. Точные числа для каждого артефакта — в
[`src/main/resources/config.yml`](src/main/resources/config.yml).

Одновременно применяется не больше **1 сферы** и **1 талисмана**
(побеждает предмет с наибольшим `priority`).

### Осколок Энда

`PRISMARINE_SHARD` с собственной моделью. Падает с мобов Энда
(эндермен, шалкер, эндермит, дракон) с базовым шансом 10%,
количество 1–2. Шанс увеличивают артефакты с `end-shard-bonus`.

## Команды

| Команда | Описание | Право |
|---------|----------|-------|
| `/artifacts list` | Список артефактов | `anarchyartifacts.use` |
| `/artifacts give <игрок> <id> [кол-во]` | Выдать артефакт | `anarchyartifacts.give` |
| `/artifacts giveall <игрок>` | Выдать все артефакты | `anarchyartifacts.give` |
| `/artifacts shard <игрок> [кол-во]` | Выдать осколки Энда | `anarchyartifacts.give` |
| `/artifacts reload` | Перезагрузить конфиг | `anarchyartifacts.reload` |

Алиасы: `/art`, `/sphere`, `/talisman`.

## Установка

1. Положите `AnarchyArtifacts-1.0.0.jar` в папку `plugins/`.
2. Подключите ресурспак `AnarchyArtifacts-resourcepack.zip`:
   - либо раздайте его через `server.properties`:
     ```properties
     resource-pack=https://example.com/AnarchyArtifacts-resourcepack.zip
     resource-pack-sha1=<sha1 файла>
     require-resource-pack=false
     ```
   - либо любым плагином раздачи ресурспаков.
3. Перезапустите сервер. Без ресурспака предметы будут работать,
   но кастомные модели не отобразятся.

Актуальная сборка ресурспака: `AnarchyArtifacts-resourcepack.zip`
в корне репозитория.

## Сборка

```bash
# компиляция плагина (нужен paper-api 1.21.x)
javac -encoding UTF-8 -source 21 -target 21 \
      -classpath paper-api-1.21.11.jar -d build/classes $(find src/main/java -name '*.java')
jar --create --file AnarchyArtifacts-1.0.0.jar -C build/classes . -C src/main/resources .

# генерация моделей, текстур и превью
java -Djava.awt.headless=true -cp tools/build PackGen
```

`PackGen` собирает `resourcepack/` и `AnarchyArtifacts-resourcepack.zip`,
а также рендерит превью в `preview/`.

## Структура

```
src/main/java/ru/anarchy/artifacts/   — код плагина
src/main/resources/config.yml         — 16 артефактов и настройки
tools/                                — генератор моделей/текстур/превью
resourcepack/                         — готовые ассеты ресурспака
preview/                              — рендеры для документации
```
