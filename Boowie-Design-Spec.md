# Boowie — Полная дизайн-спецификация для разработки
> Аудиоплеер для Android, написанный на Kotlin + Jetpack Compose  
> Версия: 1.0 | Архитектура: MVVM + Clean Architecture + Hilt

---

## СОДЕРЖАНИЕ

1. [Цветовая палитра](#1-цветовая-палитра)
2. [Типографика](#2-типографика)
3. [Общие компоненты](#3-общие-компоненты)
4. [Структура навигации](#4-структура-навигации)
5. [Экран: Главная / Библиотека](#5-экран-главная--библиотека)
6. [Экран: Плеер](#6-экран-плеер)
7. [Диалоги](#7-диалоги)
8. [Нижний нав-бар](#8-нижний-нав-бар)
9. [Архитектура проекта](#9-архитектура-проекта)
10. [Зависимости Gradle](#10-зависимости-gradle)
11. [Порядок пошагового кодинга](#11-порядок-пошагового-кодинга)

---

## 1. ЦВЕТОВАЯ ПАЛИТРА

Тема называется **Fantasy Nature**. Это тёмная тема по умолчанию. Палитра строится на трёх семействах:

### Stone (Камень) — основные поверхности
```
Stone900 = #1C1A18   ← главный фон приложения (самый тёмный)
Stone800 = #2D2A26   ← фон карточек, поверхностей
Stone700 = #3E3A34   ← фон hover/pressed состояний, разделители
Stone600 = #504B44   ← неактивные иконки нав-бара
Stone400 = #857D73   ← подписи, второстепенный текст
Stone200 = #BFB8AF   ← вторичные иконки в шапке
Stone100 = #DDD8D2   ← основной текст на тёмных поверхностях
Stone50  = #F2EFE9   ← заголовки, главный текст плеера
```

### Gold (Золото) — основной акцент
```
Gold500 = #CFA048   ← логотип, название приложения
Gold400 = #D9B060   ← кнопка Play/Pause, активные элементы нав-бара, прогресс-бар
Gold300 = #E4C47E   ← ползунок (thumb) слайдера
Gold200 = #EDD8A8   ← светлый текст на золотых кнопках
Gold100 = #F6EDD3   ← очень светлый акцент
```

### Ivy (Плющ) — второстепенный акцент (таймер сна, зелёное)
```
Ivy700 = #2A4030   ← фон баннера таймера сна, фон активной кнопки сна
Ivy600 = #3A5A42   ← граница активных зелёных элементов
Ivy500 = #4E7A5A   ← индикатор в BadgedBox
Ivy400 = #6A9E74   ← иконка и текст таймера сна в активном состоянии
Ivy200 = #A8CEB0   ← текст внутри баннера таймера
Ivy100 = #D4EAD8   ← светлый зелёный для светлой темы (не используется в v1)
```

### Семантические цвета
```
ErrorRed    = #C0392B   ← кнопка удаления, ошибки
SuccessGreen = Ivy500
```

### Где использовать каждый цвет
| Элемент | Цвет |
|---|---|
| Фон Activity / Scaffold | Stone900 |
| Фон карточки книги | Stone800 |
| Разделитель / track слайдера | Stone700 |
| Неактивный текст / подписи | Stone400 |
| Основной текст | Stone100 |
| Заголовок плеера (название книги) | Stone50 |
| Кнопка Play, прогресс | Gold400 |
| Логотип "Boowie" | Gold400–500 |
| Ползунок слайдера (thumb) | Gold300 |
| Таймер сна (иконки, текст) | Ivy400 |
| Фон баннера таймера | Ivy700 |
| Ошибки, удаление | ErrorRed |

---

## 2. ТИПОГРАФИКА

Используется системный шрифт (не подключаем кастомный в v1). В `MaterialTheme` задаём размеры:

```
headlineLarge  = 28sp, SemiBold, lineHeight 34sp
headlineMedium = 22sp, SemiBold, lineHeight 28sp  ← заголовок раздела
headlineSmall  = 18sp, Medium,   lineHeight 24sp  ← название книги в плеере
titleLarge     = 16sp, Medium,   lineHeight 22sp
titleMedium    = 14sp, Medium,   lineHeight 20sp  ← заголовок шапки плеера
bodyLarge      = 16sp, Normal,   lineHeight 24sp
bodyMedium     = 14sp, Normal,   lineHeight 20sp  ← автор книги, диалоги
bodySmall      = 12sp, Normal                     ← текст баннера, подписи
labelSmall     = 11sp, Medium                     ← метки нав-бара, время слайдера
```

---

## 3. ОБЩИЕ КОМПОНЕНТЫ

Это компоненты, которые повторяются на нескольких экранах. Выносим в отдельные файлы.

---

### 3.1 IconSquareButton

Скруглённая квадратная кнопка-иконка. Используется в шапке плеера (назад, таймер сна).

**Внешний вид:**
- Размер: 36×36 dp
- Форма: RoundedCornerShape(10.dp)
- Фон по умолчанию: Stone800
- Нет стандартного ripple — используем clickable с MutableInteractionSource(indication = null)
- Иконка внутри: 16×16 dp, цвет Stone100

**Варианты состояний:**
- Обычный: фон Stone800, иконка Stone200
- Активный (таймер сна включён): фон Ivy700, иконка Ivy400

**Параметры Composable:**
```
onClick: () -> Unit
containerColor: Color = Stone800
content: @Composable () -> Unit
```

---

### 3.2 BookCover (маленькая, в списке)

Обложка книги в карточке списка.

**Внешний вид:**
- Размер: 72×72 dp в HomeScreen, 38×38 dp в мини-плеере
- Форма: RoundedCornerShape(10.dp)
- Если `coverPath != null` → загружаем через Coil `AsyncImage`, ContentScale.Crop
- Если `coverPath == null` → фон Stone700, иконка `Icons.Default.MenuBook` 32dp цвета Gold400, центрирована

---

### 3.3 ExtraButton (доп. кнопки плеера)

Карточка дополнительной функции в ряду плеера (Главы / Скорость / Сон / Заметка).

**Внешний вид:**
- Layout: Column, горизонтальный Arrangement.spacedBy(5.dp)
- Форма: RoundedCornerShape(12.dp)
- Padding: horizontal 8.dp, vertical 10.dp
- Фон по умолчанию: Stone800
- Иконка сверху: 18×18 dp, цвет Stone400
- Подпись снизу: 10sp, Stone400
- Занимает одинаковую долю строки: `Modifier.weight(1f)`

**Варианты:**
- Обычный: фон Stone800, иконка Stone400, текст Stone400
- Активный (таймер включён): фон Ivy700, иконка Ivy400, текст Ivy400
- Скорость: текст не иконка, а `Text("1.25×")` Gold400, 14sp Bold

**Параметры:**
```
modifier: Modifier
label: String
onClick: () -> Unit
labelColor: Color = Stone400
containerColor: Color = Stone800
content: @Composable ColumnScope.() -> Unit   ← иконка или текст
```

---

### 3.4 ProgressBar (мини, в карточке)

Горизонтальный прогресс-бар в карточке книги.

**Внешний вид:**
- `LinearProgressIndicator`
- Высота: 4 dp (через Modifier.height(4.dp))
- Форма track: RoundedCornerShape(2.dp) через clip
- Цвет заполненной части: Gold400
- Цвет фона (track): Stone700
- Значение: `audiobook.progressFraction` (0f..1f)

---

## 4. СТРУКТУРА НАВИГАЦИИ

Приложение использует **Jetpack Navigation Compose** с одним NavHost в MainActivity.

### Маршруты
```
"home"              → HomeScreen
"player/{audiobookId}"  → PlayerScreen (аргумент Long)
```

### Файл: AppNavigation.kt
```kotlin
sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Player : Screen("player/{audiobookId}") {
        fun createRoute(id: Long) = "player/$id"
    }
}
```

### Переходы между экранами
- HomeScreen → PlayerScreen: нажатие на карточку книги или на мини-плеер
- PlayerScreen → HomeScreen: кнопка "назад" в шапке плеера (`navController.popBackStack()`)

### Нижний нав-бар
Нав-бар рисуется внутри каждого экрана (не в NavHost), чтобы на каждом экране был свой активный пункт. Это позволяет управлять его видимостью и состоянием независимо.

---

## 5. ЭКРАН: ГЛАВНАЯ / БИБЛИОТЕКА

**Файл:** `HomeScreen.kt`  
**ViewModel:** `HomeViewModel.kt`

---

### 5.1 Общий Layout

```
Scaffold(
  topBar = TopAppBar,
  floatingActionButton = FAB,
  content = Box {
    когда isLoading   → CircularProgressIndicator по центру
    когда список пуст → EmptyLibraryPlaceholder по центру
    иначе             → AudiobookList + MiniPlayerBar
  }
)
BottomNavBar внизу (активен пункт "Главная")
```

---

### 5.2 TopAppBar

**Внешний вид:**
- `containerColor` = Stone900 (сливается с фоном)
- Левая часть: иконка Headphones (24dp, Gold400) + текст "Boowie" (headlineSmall, Gold400)
- Правая часть: кнопка поиска — скруглённый квадрат Stone800, иконка Search 16dp Stone200

**Код иконки логотипа:**
Используем `Icons.Default.Headphones`, tint = Gold400

---

### 5.3 Переключатель вкладок (NavTabs)

Три вкладки под TopAppBar: **Библиотека | Недавние | Закладки**

**Внешний вид:**
- Обёртка: Row, фон Stone800, RoundedCornerShape(12.dp), padding 3.dp, gap 3.dp
- Каждая вкладка: `Modifier.weight(1f)`, textAlign Center, padding 6.dp, RoundedCornerShape(9.dp)
- Активная: фон Stone700, текст Gold300, fontWeight Medium
- Неактивная: прозрачный фон, текст Stone400

> В v1 реализуем только вкладку "Библиотека". Остальные — заглушки (нажатие ничего не делает).

---

### 5.4 Секция "Продолжить чтение"

Заголовок секции:
- Текст: "ПРОДОЛЖИТЬ ЧТЕНИЕ" или "МОЯ БИБЛИОТЕКА"
- Стиль: 12sp, Stone400, letterSpacing 0.8.sp, textTransform uppercase
- Padding: horizontal 20.dp, bottom 8.dp

---

### 5.5 Список книг (LazyColumn)

**Параметры LazyColumn:**
```
contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
verticalArrangement = Arrangement.spacedBy(12.dp)
```

Каждый элемент — карточка `AudiobookCard`. Используем `key = { it.id }` для плавной анимации.

---

### 5.6 AudiobookCard

**Внешний вид карточки:**
- `Card` с `RoundedCornerShape(16.dp)`
- `containerColor` = Stone800
- `elevation` = 2.dp
- Внутренний padding: 12.dp со всех сторон
- Layout: Row, verticalAlignment = Center

**Содержимое Row (слева направо):**

1. **Обложка (BookCover)** — 72×72 dp, RoundedCornerShape(10.dp)

2. **Информация (Column)** — weight(1f), minWidth 0
   - Название книги: titleMedium, Stone100, maxLines=2, Ellipsis
   - Автор: bodyMedium, Stone400, maxLines=1, Ellipsis, marginTop 2.dp
   - Прогресс-бар (LinearProgressIndicator): marginTop 8.dp, высота 4dp, Gold400/Stone700
   - Оставшееся время: labelSmall, Stone400, marginTop 4.dp
     - Если `progressMs > 0` → "Осталось X ч Y м"
     - Если `progressMs == 0` → общая длительность "X ч Y м"

3. **Кнопка Play** — 30×30 dp, фон Stone700, RoundedCornerShape(8.dp)
   - Иконка `Icons.Default.PlayArrow` 14dp, Gold400

4. **Кнопка удаления** — `IconButton`, иконка Delete 20dp, Stone400
   - При нажатии показывает `AlertDialog` с подтверждением

**Нажатие на карточку:** вызов `onOpenPlayer(audiobook.id)` → переход на PlayerScreen

**Анимация появления:** `Modifier.animateItem()` на каждом элементе LazyColumn

---

### 5.7 FAB (FloatingActionButton)

**Внешний вид:**
- Позиция: bottomEnd (по умолчанию в Scaffold)
- Форма: CircleShape (круглый)
- `containerColor` = Gold400
- `contentColor` = Stone900
- Иконка: `Icons.Default.Add`, 22dp

**Действие при нажатии:**
Открывает системный SAF (Storage Access Framework) для выбора аудио-файла:
```kotlin
filePicker.launch(arrayOf(
    "audio/mpeg", "audio/mp4", "audio/aac",
    "audio/ogg", "audio/wav", "audio/amr-wb"
))
```

После выбора файла → `viewModel.onFilePicked(uri)` → читаем метаданные через `MediaMetadataRetriever` → сохраняем в Room.

---

### 5.8 MiniPlayerBar (мини-плеер)

Показывается над нав-баром когда есть активная книга в плеере.

**Внешний вид:**
- Margin: horizontal 16.dp, bottom = высота нав-бара + 8.dp
- Фон: Stone800, RoundedCornerShape(14.dp), border 0.5dp Stone700
- Padding: horizontal 12.dp, vertical 10.dp
- Layout: Row, verticalAlignment = Center, gap 10.dp

**Содержимое Row:**
1. Обложка 38×38 dp, RoundedCornerShape(8.dp)
2. Column (weight 1f):
   - Название: 12sp, Stone100, maxLines=1, Ellipsis
   - Подзаголовок: "Глава X · Автор", 10sp, Stone400
   - Мини прогресс-бар: высота 2dp, Gold400, margin top 6.dp
3. Кнопка Play: 34×34 dp, Gold400, RoundedCornerShape(10.dp), иконка PlayArrow 14dp Stone900

**Нажатие на мини-плеер:** переход на PlayerScreen с текущей книгой

---

### 5.9 EmptyLibraryPlaceholder

Показывается когда список книг пуст.

**Внешний вид (по центру экрана):**
- Иконка Headphones 80dp, Gold400 с alpha 0.5f
- Текст "Библиотека пуста", headlineSmall, Stone400, marginTop 16.dp
- Подсказка "Нажмите + чтобы добавить первую аудиокнигу", bodyMedium, Stone400 alpha 0.6f, marginTop 8.dp
- `OutlinedButton` "Добавить книгу" с иконкой Add, contentColor Gold400, marginTop 24.dp

---

### 5.10 Диалог удаления книги

Появляется при нажатии на иконку удаления в карточке.

```
AlertDialog:
  title = "Удалить книгу?"
  text  = "«{название}» будет удалена из библиотеки. Файл останется на устройстве."
  confirmButton = TextButton("Удалить"), color ErrorRed
  dismissButton = TextButton("Отмена")
```

---

### 5.11 Snackbar (ошибки)

Появляется внизу если произошла ошибка при добавлении файла.

- Текст ошибки из `uiState.errorMessage`
- Action кнопка: "OK" → `viewModel.clearError()`
- Позиция: Modifier.align(Alignment.BottomCenter), padding 16.dp

---

### 5.12 HomeViewModel

**UiState:**
```kotlin
data class HomeUiState(
    val audiobooks: List<Audiobook> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)
```

**Методы:**
```
onFilePicked(uri: Uri)       ← вызывается после выбора файла SAF
deleteAudiobook(id: Long)    ← удаление из Room
clearError()                 ← сброс errorMessage
```

**Извлечение метаданных файла:**
1. `ContentResolver.query()` → получить display name (имя файла без расширения = заголовок)
2. `MediaMetadataRetriever` → получить METADATA_KEY_DURATION и METADATA_KEY_TITLE
3. Если в теге есть TITLE — используем его, иначе имя файла

---

## 6. ЭКРАН: ПЛЕЕР

**Файл:** `PlayerScreen.kt`  
**ViewModel:** `PlayerViewModel.kt`

---

### 6.1 Общий Layout

```
Box(fillMaxSize, background Stone900) {

  Column(fillMaxSize) {
    Spacer(statusBarsPadding)    ← отступ от системной строки статуса
    PlayerTopBar
    Spacer(20.dp)
    BookCoverLarge
    Spacer(20.dp)
    BookMeta
    Spacer(20.dp)
    SeekBar
    Spacer(16.dp)
    PlaybackControls
    Spacer(16.dp)
    ExtrasRow
    Spacer(12.dp)
    SleepTimerBanner (AnimatedVisibility)
    Spacer(weight 1f)            ← толкает нав-бар вниз
    BottomNavBar
  }

}
```

Экран не использует `Scaffold`. Нет TopAppBar из Material — рисуем собственную шапку.

---

### 6.2 PlayerTopBar

**Layout:** Row, fillMaxWidth, horizontal padding 20.dp, SpaceBetween, verticalAlignment Center

**Левая кнопка (назад):**
- `IconSquareButton` (36×36, Stone800, RoundedCornerShape(10.dp))
- Иконка: `Icons.Default.ArrowBackIosNew` 16dp, Stone100
- Действие: `onBack()` → `navController.popBackStack()`

**Центральный текст:**
- "Воспроизведение"
- Стиль: titleMedium, Stone200

**Правая кнопка (таймер сна):**
- `IconSquareButton`, меняет цвет от состояния:
  - Обычный: containerColor = Stone800, иконка Stone200
  - Активный: containerColor = Ivy700, иконка Ivy400
- Иконка: `Icons.Outlined.Bedtime` 16dp
- Действие: `viewModel.showSleepTimerDialog()`

---

### 6.3 BookCoverLarge (обложка плеера)

**Размер:** 200×200 dp

**Контейнер:**
- `Box(contentAlignment = Alignment.BottomCenter)` — чтобы бейдж "Играет" выходил за нижний край
- Внутренний Box 200×200: `RoundedCornerShape(24.dp)`, фон = `Brush.linearGradient(Ivy700→Ivy500→Ivy400)`
- Если есть обложка: `AsyncImage` ContentScale.Crop fillMaxSize
- Если нет: `Icons.Default.Headphones` 72dp Gold400 по центру

**Анимация масштаба:**
```kotlin
val scale by animateFloatAsState(
    targetValue = if (isPlaying) 1f else 0.93f,
    animationSpec = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessLow
    )
)
Modifier.scale(scale)
```
При старте воспроизведения обложка "вырастает" с пружинной анимацией. При паузе — уменьшается.

**Бейдж "Играет" (PlayingBadge):**

Появляется только когда `isPlaying == true`. Использует `AnimatedVisibility(enter = scaleIn() + fadeIn(), exit = scaleOut() + fadeOut())`.

- `offset(y = 8.dp)` — чтобы бейдж перекрывал нижний край обложки
- Форма: RoundedCornerShape(20.dp) — таблетка
- Фон: Gold400
- Padding: horizontal 12.dp, vertical 5.dp
- Layout Row: `EqualizerBars()` + Text("Играет") 11sp Stone900

**EqualizerBars (анимированный эквалайзер):**

5 вертикальных прямоугольников в Row, gap 2.dp. Каждый анимируется независимо:
- Ширина: 3.dp
- Форма: RoundedCornerShape(2.dp)
- Цвет: Stone900
- Базовые высоты: [8, 14, 6, 12, 5] dp
- Максимальные высоты: база + 7 dp
- Анимация: `InfiniteTransition` → `animateFloat`, `tween(420 + phase, FastOutSlowInEasing)`, `RepeatMode.Reverse`
- Фазы (задержки): [0, 200, 400, 100, 300] мс → делает эффект "живого" эквалайзера

---

### 6.4 BookMeta (название и автор)

**Layout:** Column, horizontalAlignment Center, padding horizontal 24.dp

**Название книги:**
- fontSize 20sp
- color Stone50
- style headlineMedium
- textAlign Center
- maxLines = 2, overflow = Ellipsis

**Автор:**
- style bodyMedium
- color Stone400
- textAlign Center
- marginTop 4.dp

---

### 6.5 SeekBar (слайдер прогресса)

**Layout:** Column, modifier = padding(horizontal = 24.dp)

**Slider:**
```kotlin
Slider(
    value = displayFraction,           // 0f..1f
    onValueChange = { dragging = true; dragValue = it },
    onValueChangeFinished = { onSeek(dragValue); dragging = false },
    colors = SliderDefaults.colors(
        thumbColor = Gold300,
        activeTrackColor = Gold400,
        inactiveTrackColor = Stone700,
        activeTickColor = Color.Transparent,    // убираем тики
        inactiveTickColor = Color.Transparent,
    )
)
```

**Логика drag:**
```
var dragging: Boolean = false
var dragValue: Float = 0f
val displayFraction = if (dragging) dragValue else state.progressFraction
```
Пока пользователь тянет — показываем dragValue. После отпускания — `onSeek(dragValue)` → `service.seekTo(position)`.

**Временные метки (Row ниже слайдера):**
- `offset(y = -8.dp)` — поднимаем вплотную к слайдеру
- Левый текст: текущее время `formatDuration(currentPositionMs)`, labelSmall, Stone400
- Правый текст: общая длительность `formatDuration(durationMs)`, labelSmall, Stone400

**Формат времени:**
```
fun formatDuration(ms: Long): String
  если < 1 часа  → "M:SS"   например "4:27"
  если >= 1 часа → "H:MM:SS" например "3:14:22"
```

---

### 6.6 PlaybackControls (кнопки управления)

**Layout:** Row, fillMaxWidth, SpaceEvenly, verticalAlignment Center

**Кнопки (слева направо):**

1. **SkipPrevious** — `Icons.Default.SkipPrevious`, 28dp, Stone200, 44×44dp, RoundedCornerShape(12.dp)
   В v1 — заглушка (ничего не делает)

2. **Replay10** — `Icons.Default.Replay10`, 32dp, Stone200
   Действие: `service.skipBackward(10_000L)` — перемотка назад на 10 секунд

3. **Play/Pause (центральная кнопка):**
   - Размер: 64×64 dp
   - Форма: RoundedCornerShape(20.dp) — КВАДРАТ со скруглёнными углами (не круг!)
   - Фон: Gold400
   - Иконка: PlayArrow или Pause, 32dp, Stone900
   - Анимация scale: `animateFloatAsState(if isPlaying 1f else 0.92f, spring(StiffnessMedium))`
   - Ripple отключён (MutableInteractionSource + indication = null)

4. **Forward30** — `Icons.Default.Forward30`, 32dp, Stone200
   Действие: `service.skipForward(30_000L)` — перемотка вперёд на 30 секунд

5. **SkipNext** — `Icons.Default.SkipNext`, 28dp, Stone200
   В v1 — заглушка

---

### 6.7 ExtrasRow (дополнительные функции)

**Layout:** Row, fillMaxWidth, Arrangement.spacedBy(10.dp), padding horizontal 16.dp

Четыре `ExtraButton` с `Modifier.weight(1f)`:

#### Кнопка "Главы"
- Иконка: `Icons.Default.FormatListBulleted`, Stone400
- Подпись: "Главы", Stone400
- В v1: заглушка

#### Кнопка "Скорость"
- Вместо иконки: Text со значением скорости
  - Текст: "1×", "1.25×", "1.5×" и т.д.
  - Цвет: Gold400, 14sp, Medium weight
- Подпись: "Скорость", Gold400
- Нажатие: `viewModel.showSpeedDialog()`

Форматирование значения скорости:
```kotlin
val txt = if (playbackSpeed % 1f == 0f) 
    "${playbackSpeed.toInt()}×"   // "1×", "2×"
else 
    "${playbackSpeed}×"            // "1.25×", "1.5×"
```

#### Кнопка "Сон" (Sleep Timer)
- Иконка: `Icons.Outlined.Bedtime`
- Подпись:
  - Если таймер НЕ активен: "Сон"
  - Если таймер АКТИВЕН: обратный отсчёт "28:44"
- Цвета:
  - Не активен: фон Stone800, иконка Stone400, текст Stone400
  - Активен: фон Ivy700, иконка Ivy400, текст Ivy400
- Нажатие: `viewModel.showSleepTimerDialog()`

#### Кнопка "Заметка"
- Иконка: `Icons.Outlined.MicNone`
- Подпись: "Заметка", Stone400
- В v1: заглушка

---

### 6.8 SleepTimerBanner (баннер таймера сна)

Показывается только когда `isSleepTimerActive == true`.

**Анимация появления/скрытия:**
```kotlin
AnimatedVisibility(
    visible = isSleepTimerActive,
    enter = expandVertically() + fadeIn(),
    exit = shrinkVertically() + fadeOut()
)
```

**Внешний вид:**
- Layout: Row, fillMaxWidth, padding horizontal 16.dp
- Внутри: clip(RoundedCornerShape(12.dp)), background Ivy700
- Padding внутри: horizontal 12.dp, vertical 9.dp

**Содержимое Row:**
1. `Icons.Outlined.Bedtime` 14dp, Ivy400
2. Spacer(8.dp)
3. Text "Стоп через {formatTimerCountdown(remainingMs)}", bodySmall, Ivy200, weight(1f)
4. Text "Отменить", bodySmall, Ivy400, Modifier.clickable → `viewModel.cancelSleepTimer()`

**Формат обратного отсчёта:** та же `formatDuration()` — "M:SS" или "H:MM:SS"

---

### 6.9 PlayerViewModel

**UiState:**
```kotlin
data class PlayerUiState(
    val playerState: PlayerState = PlayerState(),
    val isServiceBound: Boolean = false,
    val showSleepTimerDialog: Boolean = false,
    val showSpeedDialog: Boolean = false,
    val isLoading: Boolean = true,
)

data class PlayerState(
    val audiobook: Audiobook? = null,
    val isPlaying: Boolean = false,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val sleepTimerRemainingMs: Long = 0L,
    val isSleepTimerActive: Boolean = false,
)
```

**Методы:**
```
init(audiobookId: Long)         ← запустить сервис + загрузить книгу + начать играть
togglePlayPause()
seekTo(fraction: Float)         ← fraction 0f..1f → позиция в мс
skipForward()                   ← +30 сек
skipBackward()                  ← -10 сек
setSpeed(speed: Float)
showSleepTimerDialog()
hideSleepTimerDialog()
startSleepTimer(minutes: Int)
cancelSleepTimer()
showSpeedDialog()
hideSpeedDialog()
```

**Поллинг позиции:**
Каждые 500мс через корутину обновляем `currentPositionMs` из сервиса (пока `isPlaying == true`).

**Автосохранение прогресса:**
Сервис сохраняет позицию в Room каждые 5 секунд во время воспроизведения + при `onDestroy()`.

---

## 7. ДИАЛОГИ

---

### 7.1 SleepTimerDialog (диалог таймера сна)

**Внешний вид:**
- `AlertDialog`
- `containerColor` = Stone800
- `shape` = RoundedCornerShape(20.dp)
- Иконка вверху: `Icons.Outlined.Bedtime` 28dp, Ivy400
- Заголовок: "Таймер сна", Stone100, headlineSmall

**Содержимое text:**

Если таймер УЖЕ активен — сверху показываем:
- `OutlinedButton` "Отменить таймер", fillMaxWidth, contentColor ErrorRed, RoundedCornerShape(12.dp)
- `HorizontalDivider`, color Stone700, vertical padding 8.dp

После (всегда):
- Text "Остановить через:", bodySmall, Stone400
- Spacer(4.dp)
- Список `TextButton` для каждого варианта из `SLEEP_TIMER_OPTIONS`:
  - Значения: [5, 10, 15, 30, 45, 60] минут
  - Текст: "5 минут", "10 минут" и т.д.
  - Stone100
  - fillMaxWidth

**Кнопки диалога:**
- confirmButton: пустой ({}), варианты выбираются через список
- dismissButton: TextButton "Отмена", Stone400

---

### 7.2 SpeedDialog (диалог скорости воспроизведения)

**Внешний вид:**
- Аналогичный стиль: Stone800, RoundedCornerShape(20.dp)
- Заголовок: "Скорость воспроизведения" или просто "Скорость"

**Содержимое:**

Список доступных скоростей из `PLAYBACK_SPEEDS`:
```
[0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f]
```

Каждая строка:
- Row: `RadioButton` + Text("${speed}×")
- Для 1.0f: добавляем Text(" (обычная)", Stone400) рядом
- Активная: RadioButton selectedColor = Gold400, текст Gold400
- Неактивная: RadioButton unselectedColor = Stone600, текст Stone100
- Строка кликабельна целиком: `Modifier.clickable { onSelect(speed) }`

**Кнопки диалога:**
- confirmButton: пустой
- dismissButton: TextButton "Закрыть", Stone400

---

## 8. НИЖНИЙ НАВ-БАР

Рисуется вручную как `Row` внутри Column каждого экрана (не через `NavigationBar` из Material3).

**Layout:**
```
Row(
    modifier = Modifier
        .fillMaxWidth()
        .background(Stone900)
        .padding(top = 8.dp, bottom = 16.dp)  // нижний padding для жестовой навигации
)
```

**4 пункта:**
| Route | Иконка | Подпись |
|---|---|---|
| home | Icons.Default.Home | Главная |
| player | Icons.Default.Headphones | Плеер |
| notes | Icons.Default.EditNote | Заметки |
| profile | Icons.Default.AccountCircle | Профиль |

**Каждый пункт:**
```
Column(weight(1f), horizontalAlignment Center, verticalArrangement spacedBy 3.dp) {
    Icon(22dp, tint = if active Gold400 else Stone600)
    Text(10sp, color = if active Gold400 else Stone600)
}
```

**Активный пункт определяется параметром `currentRoute: String`:**
- HomeScreen вызывает `BottomNavBar("home")`
- PlayerScreen вызывает `BottomNavBar("player")`

---

## 9. АРХИТЕКТУРА ПРОЕКТА

### Структура пакетов
```
com.boowie/
├── BowieApp.kt                    ← @HiltAndroidApp
├── MainActivity.kt                ← @AndroidEntryPoint, setContent
│
├── domain/                        ← ЧИСТЫЙ KOTLIN, нет Android-зависимостей
│   ├── model/
│   │   ├── Audiobook.kt           ← data class + вычисляемые поля
│   │   └── PlayerState.kt         ← data class + константы
│   ├── repository/
│   │   └── AudiobookRepository.kt ← interface (Flow<List<Audiobook>>, suspend fun)
│   └── usecase/
│       └── AudiobookUseCases.kt   ← GetAll, GetById, Add, Update, SaveProgress, Delete
│
├── data/
│   ├── local/
│   │   └── db/
│   │       ├── BowieDatabase.kt   ← @Database Room
│   │       ├── AudiobookEntity.kt ← @Entity
│   │       ├── AudiobookDao.kt    ← @Dao с Flow
│   │       └── AudiobookMapper.kt ← fun Entity.toDomain() / fun Audiobook.toEntity()
│   └── repository/
│       └── AudiobookRepositoryImpl.kt ← реализует AudiobookRepository
│
├── service/
│   └── AudioPlayerService.kt      ← MediaSessionService + ExoPlayer + sleep timer
│
├── di/
│   └── AppModule.kt               ← DatabaseModule + RepositoryModule (Hilt)
│
└── presentation/
    ├── theme/
    │   ├── Color.kt               ← Stone*, Gold*, Ivy* константы
    │   └── Theme.kt               ← BowieTheme() + MaterialTheme
    ├── navigation/
    │   └── AppNavigation.kt       ← NavHost, sealed class Screen
    ├── util/
    │   └── FormatUtils.kt         ← formatDuration(), formatTimerCountdown()
    ├── home/
    │   ├── HomeScreen.kt
    │   └── HomeViewModel.kt
    └── player/
        ├── PlayerScreen.kt
        └── PlayerViewModel.kt
```

---

### Модель данных Audiobook

```kotlin
data class Audiobook(
    val id: Long = 0,
    val title: String,
    val author: String,
    val filePath: String,          // URI.toString() — путь к файлу
    val coverPath: String? = null, // путь к обложке или null
    val durationMs: Long = 0L,
    val progressMs: Long = 0L,
    val addedAt: Long = System.currentTimeMillis(),
) {
    // Вычисляемые поля (не хранятся в БД)
    val progressFraction: Float
        get() = if (durationMs > 0) (progressMs / durationMs.toFloat()).coerceIn(0f, 1f) else 0f

    val isFinished: Boolean
        get() = progressFraction >= 0.98f
}
```

---

### AudioPlayerService

Наследует `MediaSessionService` (из Media3). Запускается как Foreground Service.

**Ключевые возможности:**
- ExoPlayer с `AudioAttributes(CONTENT_TYPE_SPEECH, USAGE_MEDIA)`
- `handleAudioFocus = true` — автопауза при звонке
- `handleAudioBecomingNoisy = true` — автопауза при отключении наушников
- Уведомление создаётся автоматически через MediaSession
- Автосохранение позиции каждые 5 секунд через корутину
- Итоговое сохранение при `onDestroy()`

**Публичные методы сервиса:**
```kotlin
fun playUri(uri: String, startPositionMs: Long = 0L)
fun togglePlayPause()
fun seekTo(positionMs: Long)
fun skipForward(deltaMs: Long = 30_000L)
fun skipBackward(deltaMs: Long = 10_000L)
fun setSpeed(speed: Float)
fun getCurrentPosition(): Long
fun getDuration(): Long
fun isPlaying(): Boolean
fun getSpeed(): Float
fun addPlayerListener(listener: Player.Listener)
fun removePlayerListener(listener: Player.Listener)
fun startSleepTimer(durationMs: Long, onFinish: () -> Unit)
fun cancelSleepTimer()
var currentBookId: Long
```

---

## 10. ЗАВИСИМОСТИ GRADLE

`app/build.gradle.kts`:

```kotlin
// Compose BOM (версии совместимых библиотек)
val composeBom = platform("androidx.compose:compose-bom:2024.12.01")

// Compose
implementation("androidx.compose.ui:ui")
implementation("androidx.compose.ui:ui-graphics")
implementation("androidx.compose.ui:ui-tooling-preview")
implementation("androidx.compose.material3:material3")
implementation("androidx.compose.material:material-icons-extended")

// Core
implementation("androidx.core:core-ktx:1.15.0")
implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
implementation("androidx.activity:activity-compose:1.9.3")

// Navigation
implementation("androidx.navigation:navigation-compose:2.8.5")

// Hilt (DI)
implementation("com.google.dagger:hilt-android:2.52")
ksp("com.google.dagger:hilt-compiler:2.52")
implementation("androidx.hilt:hilt-navigation-compose:1.2.0")

// Room (БД)
implementation("androidx.room:room-runtime:2.6.1")
implementation("androidx.room:room-ktx:2.6.1")
ksp("androidx.room:room-compiler:2.6.1")

// DataStore (настройки — для будущих версий)
implementation("androidx.datastore:datastore-preferences:1.1.1")

// Media3 / ExoPlayer (аудио)
implementation("androidx.media3:media3-exoplayer:1.4.1")
implementation("androidx.media3:media3-session:1.4.1")
implementation("androidx.media3:media3-common:1.4.1")

// Coil (загрузка изображений обложек)
implementation("io.coil-kt:coil-compose:2.7.0")

// Coroutines
implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
```

`minSdk = 26` (Android 8.0 Oreo) — требуется для `startForegroundService()`.

Плагины в `libs.versions.toml`:
```toml
android-application = "com.android.application:8.7.3"
kotlin-android       = "org.jetbrains.kotlin.android:2.0.21"
kotlin-compose       = "org.jetbrains.kotlin.plugin.compose:2.0.21"
hilt                 = "com.google.dagger.hilt.android:2.52"
ksp                  = "com.google.devtools.ksp:2.0.21-1.0.28"
```

---

## 11. ПОРЯДОК ПОШАГОВОГО КОДИНГА

Рекомендуемый порядок для постепенного освоения. Каждый шаг даёт работающий результат.

---

### Шаг 1 — Тема и цвета
**Файлы:** `Color.kt`, `Theme.kt`

Создаём все цветовые константы (Stone, Gold, Ivy). Настраиваем `darkColorScheme` и `BowieTheme`. Запускаем приложение — должен показаться тёмный фон.

**Что изучаем:** MaterialTheme, ColorScheme, Composable.

---

### Шаг 2 — Domain layer
**Файлы:** `Audiobook.kt`, `PlayerState.kt`, `AudiobookRepository.kt`, `AudiobookUseCases.kt`

Чистый Kotlin, никаких Android-классов. Пишем модели и интерфейс репозитория.

**Что изучаем:** data class, computed properties, interface, suspend fun, Flow.

---

### Шаг 3 — Room (БД)
**Файлы:** `AudiobookEntity.kt`, `AudiobookDao.kt`, `BowieDatabase.kt`, `AudiobookMapper.kt`

Создаём таблицу, DAO с Flow-запросом, маппер.

**Что изучаем:** @Entity, @Dao, @Database, Flow из Room, extension functions.

---

### Шаг 4 — Hilt (DI)
**Файлы:** `AppModule.kt`, `BowieApp.kt`, обновляем `MainActivity.kt`

Добавляем `@HiltAndroidApp`, `@AndroidEntryPoint`, создаём модули.

**Что изучаем:** @Provides, @Binds, @Singleton, @InstallIn(SingletonComponent).

---

### Шаг 5 — Repository
**Файл:** `AudiobookRepositoryImpl.kt`

Реализуем интерфейс через DAO + mapper.

**Что изучаем:** `@Inject constructor`, `Flow.map {}`.

---

### Шаг 6 — Навигация
**Файл:** `AppNavigation.kt`, обновляем `MainActivity.kt`

`NavHost` с двумя маршрутами. Пока оба экрана — заглушки с Text("Home") и Text("Player").

**Что изучаем:** NavController, composable(), navArgument, NavType.

---

### Шаг 7 — HomeScreen + ViewModel
**Файлы:** `HomeViewModel.kt`, `HomeScreen.kt`

Сначала рисуем UI со статичными данными, потом подключаем ViewModel.

Порядок внутри шага:
1. `TopAppBar` с логотипом
2. `NavTabs` (три вкладки)
3. Пустое состояние `EmptyLibraryPlaceholder`
4. Карточка книги `AudiobookCard` со статичными данными
5. `LazyColumn` со списком
6. `FAB` + SAF для выбора файла
7. Подключение `HomeViewModel` → `StateFlow` → `collectAsStateWithLifecycle`

**Что изучаем:** LazyColumn, animateItem, collectAsStateWithLifecycle, rememberLauncherForActivityResult.

---

### Шаг 8 — AudioPlayerService
**Файл:** `AudioPlayerService.kt`, обновляем `AndroidManifest.xml`

Создаём сервис, регистрируем в манифесте с `foregroundServiceType="mediaPlayback"`.

**Что изучаем:** MediaSessionService, ExoPlayer, AudioAttributes, Foreground Service, корутины в сервисе.

---

### Шаг 9 — PlayerScreen + ViewModel
**Файлы:** `PlayerViewModel.kt`, `PlayerScreen.kt`

Порядок внутри шага:
1. `PlayerTopBar` с кнопками
2. `BookCoverLarge` (статичный, без анимации)
3. `BookMeta`
4. `SeekBar` (слайдер)
5. `PlaybackControls` (кнопки)
6. Подключение `PlayerViewModel` → связь с сервисом
7. Анимация обложки (scale)
8. `EqualizerBars` (анимированный эквалайзер)
9. `ExtrasRow`
10. `SleepTimerBanner`

**Что изучаем:** animateFloatAsState, spring, InfiniteTransition, AnimatedVisibility, ServiceConnection.

---

### Шаг 10 — Диалоги
**Файл:** дополняем `PlayerScreen.kt`

`SleepTimerDialog` + `SpeedDialog`. Проверяем весь flow: выбрать скорость → слышим изменение → показывается в кнопке ExtrasRow.

**Что изучаем:** AlertDialog, RadioButton, условный рендер через `if (showDialog)`.

---

### Шаг 11 — MiniPlayerBar и навигация между экранами
**Файл:** дополняем `HomeScreen.kt`

Добавляем мини-плеер. Проверяем переход Home → Player → Home.

---

### Шаг 12 — Полировка
- Форматирование времени `formatDuration()`
- `enableEdgeToEdge()` в MainActivity + `statusBarsPadding()` / `navigationBarsPadding()`
- Проверка разрешений (READ_MEDIA_AUDIO на API 33+, READ_EXTERNAL_STORAGE на < 33)
- Тест: добавить книгу → начать играть → свернуть приложение → уведомление показывается → вернуться → прогресс сохранён

---

## БЫСТРАЯ ШПАРГАЛКА ПО СТИЛЯМ

| Что | Значение |
|---|---|
| Фон приложения | `Stone900 = Color(0xFF1C1A18)` |
| Фон карточки | `Stone800 = Color(0xFF2D2A26)` |
| Акцент (кнопки, прогресс) | `Gold400 = Color(0xFFD9B060)` |
| Ползунок слайдера | `Gold300 = Color(0xFFE4C47E)` |
| Таймер сна активный | `Ivy400/Ivy700` |
| Основной текст | `Stone100` |
| Вторичный текст | `Stone400` |
| Разделители / track | `Stone700` |
| Логотип "Boowie" | `Gold400–500` |
| Угол карточки книги | `16.dp` |
| Угол мини-кнопок | `10.dp` |
| Угол обложки плеера | `24.dp` |
| Угол кнопки Play (плеер) | `20.dp` |
| Угол доп. кнопок | `12.dp` |
| Угол диалогов | `20.dp` |
| Размер обложки (плеер) | `200×200 dp` |
| Размер обложки (список) | `72×72 dp` |
| Размер обложки (мини) | `38×38 dp` |
| Кнопка Play (плеер) | `64×64 dp, RoundedCornerShape(20.dp)` |
| Кнопка в шапке | `36×36 dp, RoundedCornerShape(10.dp)` |
