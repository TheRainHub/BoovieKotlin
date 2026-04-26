# Boowie UI Components - Quick Start Guide

## 🎨 Design System Setup Complete!

Ваша дизайн-система Boowie готова к использованию! Она основана на Apple Design System с темой "Fantasy Nature" (камень, золото, плющ).

## 📁 Структура файлов

```
app/src/main/java/com/example/boovie/
├── ui/
│   ├── theme/
│   │   ├── Color.kt          # Цветовая палитра
│   │   ├── Type.kt           # Типографика
│   │   ├── Shape.kt          # Радиусы и формы
│   │   └── Theme.kt          # Главная тема
│   ├── components/
│   │   ├── Buttons.kt        # Кнопки
│   │   ├── Cards.kt          # Карточки
│   │   ├── Navigation.kt     # Навигация
│   │   └── Progress.kt       # Прогресс-бары
│   └── screens/
│       └── HomeScreen.kt     # Пример экрана
└── MainActivity.kt           # Точка входа
```

## 🚀 Быстрый старт

### 1. Использование кнопок

```kotlin
// Основная кнопка (зеленая)
BowiePrimaryButton(
    text = "Listen Now",
    onClick = { /* действие */ }
)

// Вторичная кнопка (золотая)
BowieSecondaryButton(
    text = "Edit",
    onClick = { /* действие */ }
)

// Темная кнопка
BowieDarkButton(
    text = "Cancel",
    onClick = { /* действие */ }
)

// Иконка-кнопка
BowieIconButton(onClick = { /* действие */ }) {
    Icon(Icons.Default.Add, contentDescription = "Add")
}
```

### 2. Использование карточек

```kotlin
// Стандартная карточка
BowieCard {
    Text("Заголовок", style = MaterialTheme.typography.titleMedium)
    Text("Описание", style = MaterialTheme.typography.bodyMedium)
}

// Карточка с прогрессом
BowieProductCard(
    title = "The Hobbit",
    subtitle = "J.R.R. Tolkien",
    badge = "19 Ch",
    progress = 0.45f,
    onClick = { /* действие */ }
) {
    // Дополнительный контент
}

// Стеклянная карточка
BowieGlassCard {
    Text("Прозрачный контент")
}
```

### 3. Использование навигации

```kotlin
// Верхняя панель
BowieTopBar(
    title = "My Library",
    subtitle = "12 audiobooks",
    actions = {
        BowieIconButton(onClick = { /* действие */ }) {
            Icon(Icons.Default.Add, contentDescription = "Add")
        }
    }
)

// Компактная верхняя панель
BowieCompactTopBar(
    title = "Now Playing",
    navigationIcon = {
        BowieIconButton(onClick = { /* назад */ }) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
        }
    }
)

// Заголовок секции
BowieSectionHeader(
    title = "Recent Books",
    action = {
        Text("See All", color = Gold)
    }
)
```

### 4. Прогресс-бары

```kotlin
// Простой прогресс-бар
BowieProgressBar(
    progress = 0.65f,
    modifier = Modifier.fillMaxWidth()
)

// Прогресс-бар с эффектом свечения
BowieGlowProgressBar(
    progress = 0.45f
)

// Слайдер для аудио
BowieProgressSlider(
    position = currentPosition,
    duration = totalDuration,
    onSeek = { newPosition -> /* seek */ }
)
```

### 5. Использование цветов

```kotlin
// Фоны
Box(modifier = Modifier.background(BackgroundPrimary))
Box(modifier = Modifier.background(BackgroundCard))

// Текст
Text("Заголовок", color = TextPrimary)
Text("Подзаголовок", color = TextSecondary)
Text("Описание", color = TextMuted)

// Акценты
Box(modifier = Modifier.background(OliveGreen))  // Зеленый
Box(modifier = Modifier.background(Gold))        // Золотой
```

### 6. Типографика

```kotlin
// Большие заголовки
Text(
    text = "Hero Title",
    style = MaterialTheme.typography.displayLarge
)

// Заголовки секций
Text(
    text = "Section Title",
    style = MaterialTheme.typography.headlineMedium
)

// Заголовки карточек
Text(
    text = "Card Title",
    style = MaterialTheme.typography.titleMedium
)

// Основной текст
Text(
    text = "Body text",
    style = MaterialTheme.typography.bodyLarge
)

// Метки кнопок
Text(
    text = "Button Label",
    style = MaterialTheme.typography.labelLarge
)
```

## 🎯 Примеры экранов

### Экран библиотеки (HomeScreen)

Уже реализован в `HomeScreen.kt` - демонстрирует:
- Верхнюю панель с заголовком
- Список карточек книг
- Прогресс-бары
- Кнопки действий

### Создание нового экрана

```kotlin
@Composable
fun MyScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        BackgroundPrimary,
                        BackgroundSecondary,
                        BackgroundPrimary
                    )
                )
            )
    ) {
        Column {
            BowieTopBar(
                title = "My Screen",
                subtitle = "Subtitle"
            )
            
            // Ваш контент здесь
        }
    }
}
```

## 🎨 Цветовая палитра

| Название | Hex | Использование |
|----------|-----|---------------|
| StoneBlack | `#1A1F1A` | Основной фон |
| OliveGreen | `#6B8E23` | Основной акцент |
| Gold | `#D4B896` | Вторичный акцент |
| TextPrimary | `#F5F5F7` | Основной текст |
| TextSecondary | `#D4B896` | Вторичный текст |
| TextMuted | `#9CA3AF` | Приглушенный текст |
| Error | `#C97A71` | Ошибки |

## 📐 Spacing Scale

- **4dp** - Микро-отступы
- **8dp** - Малые отступы
- **12dp** - Средние отступы
- **16dp** - Стандартные отступы
- **20dp** - Большие отступы
- **24dp** - Отступы секций

## 🔄 Border Radius

- **5dp** - Tiny (маленькие бейджи)
- **8dp** - Small (компактные кнопки)
- **12dp** - Medium (стандартные элементы)
- **16dp** - Card (карточки)
- **20dp** - Large Card (большие карточки)
- **50%** - Circular (круглые кнопки)

## 📱 Следующие шаги

1. **Создайте экран плеера** - используйте `BowieProgressSlider` и `BowieLargeIconButton`
2. **Добавьте модальные окна** - используйте `BowieGlassCard` для оверлеев
3. **Реализуйте навигацию** - используйте Jetpack Navigation Compose
4. **Добавьте анимации** - используйте `AnimatedVisibility` и `animateContentSize`

## 🎯 Принципы дизайна

1. **Минимализм** - UI элементы остаются визуально тонкими
2. **Точная типографика** - Плотные метрики и контролируемый трекинг
3. **Капсульная геометрия** - Фирменные pill-формы для действий
4. **Темная тема** - Всегда используем темную тему для погружения
5. **Органические акценты** - Оливковый зеленый для природы, золото для тепла

## 📚 Дополнительные ресурсы

- `DESIGN.md` - Полная документация Apple Design System
- `BOOWIE_DESIGN_SYSTEM.md` - Детальная документация Boowie
- Примеры использования в `HomeScreen.kt`

---

**Готово к использованию!** 🎉

Все компоненты следуют Apple Design System и адаптированы под тему "Fantasy Nature" для Boowie.
