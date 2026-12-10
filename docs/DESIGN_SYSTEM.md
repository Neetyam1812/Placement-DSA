# PLACEMENT DSA DESIGN SYSTEM SPECIFICATION

**Version:** 2.0.0  
**Stack:** CSS3 Custom Properties, Bootstrap 5.3.2, Thymeleaf, Inter Font  
**Target Architecture:** Modern EdTech / SaaS Web Application  

---

## 1. Color Tokens & Semantic Palette

The design system uses CSS Custom Properties defined on `:root` in `src/main/resources/static/css/style.css`.

### 1.1 Brand Palette

| Token | Hex Value | Role / Usage | Contrast on White |
|---|---|---|---|
| `--primary` | `#101B35` | Deep Navy Blue — Primary branding, navbar, footer background | 15.2:1 (AAA) |
| `--primary-dark` | `#0A1122` | Dark Midnight Navy — Sub-footer, elevated dark containers | 18.1:1 (AAA) |
| `--accent` | `#2563EB` | Royal Blue — Primary action buttons, active states, key links | 4.6:1 (AA) |
| `--accent-hover` | `#1D4ED8` | Deepened Royal Blue — Button hover and active press | 6.4:1 (AA) |
| `--secondary` | `#6366F1` | Indigo Accent — Secondary highlights, badges, AI accents | 4.5:1 (AA) |
| `--secondary-hover`| `#4F46E5` | Deep Indigo — Hover state for secondary elements | 5.8:1 (AA) |

### 1.2 Neutral & Surface Tokens

| Token | Hex Value | Role / Usage |
|---|---|---|
| `--bg-main` | `#F8FAFC` | Main application background (Slate-50) |
| `--surface` | `#FFFFFF` | Card surfaces, modal dialogs, data tables |
| `--surface-alt` | `#F1F5F9` | Table headers, secondary containers, input backings |
| `--text-main` | `#172033` | Primary body and heading text |
| `--text-muted` | `#64748B` | Secondary captions, timestamps, placeholder text |
| `--border-color` | `#E2E8F0` | Subtle divider lines, card borders, form boundaries |
| `--border-hover` | `#CBD5E1` | Interactive border hover state |

### 1.3 Feedback & Semantic States

| State | Token | Hex Value | Badge Style |
|---|---|---|---|
| **Success** | `--success` | `#16A34A` | Background `rgba(22, 163, 74, 0.1)`, Text `#16A34A` |
| **Warning** | `--warning` | `#D97706` | Background `rgba(217, 119, 6, 0.1)`, Text `#D97706` |
| **Error / Danger** | `--danger` | `#DC2626` | Background `rgba(220, 38, 38, 0.1)`, Text `#DC2626` |
| **Info** | `--info` | `#0284C7` | Background `rgba(2, 132, 199, 0.1)`, Text `#0284C7` |

---

## 2. Typography Scale

The application uses Google Fonts: **Inter** for all UI typography and **JetBrains Mono** for algorithmic code presentation.

```css
font-family: 'Inter', -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
```

### 2.1 Type Scale Hierarchy

| Level | Size (Desktop) | Weight | Line Height | CSS Selector / Class |
|---|---|---|---|---|
| **Display Heading** | `2.5rem` (40px) | 800 (ExtraBold) | 1.15 | `h1.display-heading`, `.hero-title` |
| **Page Heading** | `1.75rem` (28px) | 700 (Bold) | 1.25 | `h1`, `h2.page-title` |
| **Section Heading** | `1.25rem` (20px) | 700 (Bold) | 1.35 | `h3`, `h4.section-title` |
| **Card Heading** | `1.0rem` (16px) | 600 (SemiBold) | 1.4 | `h5`, `h6.card-title` |
| **Body (Default)** | `0.9375rem` (15px) | 400 (Regular) | 1.55 | `body`, `p` |
| **Small / Caption** | `0.8125rem` (13px) | 400 / 500 | 1.45 | `.small`, `.text-muted` |
| **Code / Monospace**| `0.875rem` (14px) | 500 (Medium) | 1.5 | `code`, `pre`, `.editor-pane` |

---

## 3. Elevation & Spacing

### 3.1 Shadows
```css
--shadow-sm: 0 1px 2px 0 rgba(0, 0, 0, 0.05);
--shadow-md: 0 4px 6px -1px rgba(0, 0, 0, 0.08), 0 2px 4px -2px rgba(0, 0, 0, 0.05);
--shadow-lg: 0 10px 15px -3px rgba(0, 0, 0, 0.08), 0 4px 6px -4px rgba(0, 0, 0, 0.04);
--shadow-xl: 0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 8px 10px -6px rgba(0, 0, 0, 0.04);
```

### 3.2 Border Radius
```css
--radius-sm: 6px;
--radius-md: 10px;
--radius-lg: 16px;
--radius-xl: 24px;
--radius-full: 9999px;
```

---

## 4. Reusable UI Components

### 4.1 Buttons
- `.btn-brand-primary`: High-priority CTA, solid `#2563EB` with subtle shadow and active press effect.
- `.btn-brand-secondary`: Secondary CTA with `#6366F1`.
- `.btn-outline-primary`: Border 1px `#2563EB` for neutral actions.
- Minimum touch target: `44px × 44px` on touch devices.

### 4.2 Cards
- Standard surface: White `#FFFFFF`, border `1px solid var(--border-color)`, border-radius `1rem` (16px), shadow `var(--shadow-sm)`.
- Hover behavior: Subtle translateY(-2px) with `var(--shadow-md)`.

### 4.3 Difficulty Badges
- **Easy:** `.badge-easy` (Emerald green tint, `#059669`).
- **Medium:** `.badge-medium` (Amber tint, `#D97706`).
- **Hard:** `.badge-hard` (Rose red tint, `#DC2626`).

### 4.4 Form Controls
- Input fields use `padding: 0.625rem 0.875rem`, border `1px solid var(--border-color)`.
- Focus state: `border-color: var(--accent)`, box-shadow `0 0 0 3px rgba(37, 99, 235, 0.15)`.

---

## 5. Reduced Motion & Accessibility

- Global focus indicator:
  ```css
  :focus-visible {
      outline: 2px solid var(--accent);
      outline-offset: 2px;
  }
  ```
- Reduced motion:
  ```css
  @media (prefers-reduced-motion: reduce) {
      *, *::before, *::after {
          animation-duration: 0.01ms !important;
          animation-iteration-count: 1 !important;
          transition-duration: 0.01ms !important;
          scroll-behavior: auto !important;
      }
  }
  ```
