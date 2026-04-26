# Boowie Design System

## Overview
Boowie's design system is inspired by Apple's precision editorial system, adapted for a "Fantasy Nature" audiobook player aesthetic. The theme combines stone textures, warm gold accents, and organic olive green tones.

## Color Palette

### Primary Colors
- **Stone Black** (`#1A1F1A`) - Primary background, deep stone aesthetic
- **Olive Green** (`#6B8E23`) - Primary nature accent for interactive elements
- **Gold** (`#D4B896`) - Secondary accent for highlights and emphasis

### Surface Colors
- **Background Primary** (`#1A1F1A`) - Main app background
- **Background Card** (`#2A2F25`) - Card and elevated surface background
- **Stone Surface** (`#2F342F`) - Elevated UI elements

### Text Colors
- **Text Primary** (`#F5F5F7`) - Primary text (Apple pale gray)
- **Text Secondary** (`#D4B896`) - Secondary text (gold)
- **Text Muted** (`#9CA3AF`) - Tertiary/muted text

### Semantic Colors
- **Error** (`#C97A71`) - Error states and delete actions
- **Success** (`#6B8E23`) - Success states (olive green)
- **Warning** (`#D4B896`) - Warning states (gold)

## Typography

### Font System
Using system SansSerif fonts (similar to SF Pro Display/Text on iOS)

### Scale
- **Display Large**: 56sp, SemiBold - Hero sections
- **Display Medium**: 48sp, SemiBold - Major headings
- **Display Small**: 40sp, SemiBold - Section headers
- **Headline Large**: 32sp, SemiBold - Subsection headers
- **Headline Medium**: 28sp, SemiBold - Card titles
- **Title Large**: 21sp, SemiBold - Prominent labels
- **Body Large**: 17sp, Normal - Main content
- **Body Medium**: 14sp, Normal - Secondary content
- **Label Large**: 14sp, SemiBold - Buttons
- **Label Small**: 10sp, SemiBold - Micro UI

### Principles
- Tight line heights for display scales (Apple-style compression)
- Negative letter spacing for larger sizes
- SemiBold (600) as primary emphasis weight

## Spacing System

Base unit: **8dp**

Common spacing values:
- 4dp - Micro spacing
- 8dp - Small spacing
- 12dp - Medium spacing
- 16dp - Standard padding
- 20dp - Large padding
- 24dp - Section padding

## Border Radius Scale

### Standard Shapes
- **Tiny**: 5dp - Small badges
- **Small**: 8dp - Compact buttons
- **Medium**: 12dp - Standard controls
- **Card**: 16dp - Cards and panels
- **Large Card**: 20dp - Featured cards
- **Module**: 28dp - Large modules
- **Spotlight**: 32dp - Hero modules

### Special Shapes
- **Capsule Small**: 18dp - Small pill buttons
- **Capsule Medium**: 24dp - Medium pill buttons
- **Capsule Large**: 56dp - Large pill buttons
- **Circular**: 50% - Icon buttons and controls

## Components

### Buttons
- **BowiePrimaryButton** - Olive green fill, primary actions
- **BowieSecondaryButton** - Gold fill, secondary actions
- **BowieDarkButton** - Stone fill, tertiary actions
- **BowieOutlinedButton** - Glass effect, subtle actions
- **BowieIconButton** - 44dp circular, icon-only actions
- **BowieLargeIconButton** - 72dp circular, prominent icon actions

### Cards
- **BowieCard** - Standard card with subtle border
- **BowieLargeCard** - Featured card with gold border
- **BowieGlassCard** - Translucent glass effect card
- **BowieProductCard** - Audiobook card with progress
- **BowieGradientCard** - Card with gradient background

### Navigation
- **BowieTopBar** - Main app bar with title and actions
- **BowieCompactTopBar** - Compact navigation bar
- **BowieHeaderSection** - Large section header
- **BowieSectionHeader** - Subsection header with optional action
- **BowieBottomBar** - Bottom navigation bar

### Progress & Controls
- **BowieProgressBar** - Linear progress indicator
- **BowieGlowProgressBar** - Progress bar with glow effect
- **BowieSlider** - Standard slider control
- **BowieProgressSlider** - Audio progress slider with time labels

## Design Principles

### Apple-Inspired Guidelines
1. **Restrained Chrome** - UI elements stay visually thin, letting content shine
2. **Precision Typography** - Tight metrics and controlled tracking
3. **Capsule Geometry** - Signature pill shapes for actions
4. **Binary Rhythm** - Alternating dark and light sections
5. **Minimal Depth** - Contrast and surface separation over heavy shadows

### Boowie-Specific
1. **Fantasy Nature** - Stone, gold, and ivy aesthetic throughout
2. **Dark-First** - Always use dark theme for immersive experience
3. **Organic Accents** - Olive green for nature, gold for warmth
4. **Readable Density** - Balance information density with readability

## Usage Examples

### Creating a Button
```kotlin
BowiePrimaryButton(
    text = "Listen Now",
    onClick = { /* action */ }
)
```

### Creating a Card
```kotlin
BowieCard {
    Text("Card Title", style = MaterialTheme.typography.titleMedium)
    Text("Card content", style = MaterialTheme.typography.bodyMedium)
}
```

### Using Colors
```kotlin
Box(
    modifier = Modifier.background(BackgroundCard)
) {
    Text("Text", color = TextPrimary)
}
```

## Accessibility

- Minimum touch target: 44dp (following Apple guidelines)
- Text contrast ratios meet WCAG AA standards
- Focus indicators use Gold accent color
- All interactive elements have clear visual feedback

## References

- Apple Design System (DESIGN.md)
- Material Design 3
- Original Boowie React Native design (Fantasy Nature theme)
