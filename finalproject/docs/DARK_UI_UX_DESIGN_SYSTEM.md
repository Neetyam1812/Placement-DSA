# Dark UI/UX Design System Specification
## Placement DSA — Premium Futuristic Dark Dashboard & AI-Inspired Experience

---

## 1. Executive Summary & Design Vision

The **Placement DSA** design system has been completely redesigned into a high-production, futuristic dark dashboard aesthetic inspired by modern enterprise developer tools and AI interfaces. 

### Core Aesthetic Pillars
1. **Atmospheric Depth:** Deep purple-to-indigo canvas (`#100B24`) illuminated by subtle ambient radial gradient light orbs drifting softly in the background.
2. **Glassmorphism Surfaces:** Translucent panels (`rgba(255, 255, 255, 0.06)`) elevated with 14–16px backdrop blur and micro-subtle light borders (`rgba(255, 255, 255, 0.10)`).
3. **Vibrant Glowing Accents:** High-energy neon cyan (`#22D3EE`), electric violet (`#A855F7`), magenta (`#EC4899`), and primary purple (`#8B5CF6`) providing clear visual affordance and status indications.
4. **Legibility & Strict Separation:** Crisp `#F8FAFC` primary text and `#B8B4CC` secondary text across the dashboard, with a strict architectural separation for academic examination papers, which preserve a clean, white, print-ready document format.

---

## 2. Color System & Design Tokens

| Token Name | Hex / RGBA Value | Role & Usage |
|:---|:---|:---|
| `--bg-main` | `#100B24` | Primary body background; deep cosmic purple |
| `--bg-secondary` | `#191333` | Sidebar background, secondary container canvas |
| `--dashboard-surface` | `#211A3A` | Dashboard cards, surface panels |
| `--glass-surface` | `rgba(255, 255, 255, 0.06)` | Translucent card background with backdrop blur |
| `--glass-border` | `rgba(255, 255, 255, 0.10)` | Subtle 1px borders providing crisp panel separation |
| `--glass-border-focus` | `rgba(34, 211, 238, 0.50)` | Neon focus ring for accessible keyboard navigation |
| `--neon-cyan` | `#22D3EE` | Primary brand accent, glowing links, solved problem badges |
| `--primary-purple` | `#8B5CF6` | Vibrant brand purple, primary interactive elements |
| `--electric-violet` | `#A855F7` | Accuracy indicators, secondary brand highlights |
| `--magenta` | `#EC4899` | Streak indicator, high-priority notifications |
| `--royal-blue` | `#3B82F6` | Placement readiness gradients, action buttons |
| `--text-primary` | `#F8FAFC` | Primary headings, prominent values, active link text |
| `--text-secondary` | `#B8B4CC` | Subheadings, description copy, metadata |
| `--text-muted` | `#8E8AAB` | Timestamps, minor labels, disabled states |
| `--success` | `#10B981` | Accepted submissions, test passes |
| `--warning` | `#F59E0B` | Medium difficulty, pending evaluations |
| `--error` | `#EF4444` | Hard difficulty, syntax/runtime errors |

---

## 3. Typography Hierarchy

The typography scale utilizes **Inter** for clean readability in user interface elements and **JetBrains Mono** for code snippets and algorithmic complexity bounds.

```css
h1, .h1 { font-size: 2.25rem; font-weight: 800; letter-spacing: -0.035em; color: #F8FAFC; }
h2, .h2 { font-size: 1.875rem; font-weight: 700; letter-spacing: -0.03em; color: #F8FAFC; }
h3, .h3 { font-size: 1.5rem;   font-weight: 700; letter-spacing: -0.025em; color: #F8FAFC; }
h4, .h4 { font-size: 1.25rem;  font-weight: 600; letter-spacing: -0.02em; color: #F8FAFC; }
p       { font-size: 0.9375rem; color: #B8B4CC; line-height: 1.65; }
code    { font-family: 'JetBrains Mono', monospace; font-size: 0.875rem; }
```

---

## 4. Layout Architecture

### A. Compact Dark Glass Header (`.navbar-custom`)
- Height: 64px compact header.
- Left: Brand logo with glowing gradient icon (`Placement DSA`).
- Center: Context pill badge (`AI Placement Studio`) providing subtle reassurance of active AI guidance.
- Right: Student profile avatar with glowing gradient ring, name dropdown, My Profile link, and Logout button.
- Architectural rule: Primary navigation links are omitted from the header for authenticated students, designating the sidebar as the single source of truth.

### B. Dark Glass Sidebar (`.sidebar`)
- Surface: `#191333` with `backdrop-filter: blur(16px)`.
- Width: 270px fixed width on desktop with smooth vertical scrolling.
- Categorized navigation groups:
  1. **Learn:** Dashboard (`/dashboard`), Daily Challenge (`/daily-challenge`), Code Practice (`/daily-challenge`).
  2. **Practice:** Aptitude Tests (`/aptitude`), Mock Interview (`/mock-interview`).
  3. **Placement:** Companies (`/companies`), Student Portfolio (`/portfolio`).
  4. **Resources & AI:** Academic Paper Generator (`/paper-generator`), Saved Papers (`/my-papers`).
  5. **Growth & Analytics:** Placement Analytics (`/progress`).
  6. **Account:** Profile (`/portfolio`).
- Active link styling: `linear-gradient(90deg, rgba(139, 92, 246, 0.22), rgba(34, 211, 238, 0.12))`, 3px neon cyan left border, and ambient cyan glow (`box-shadow: 0 0 16px rgba(34, 211, 238, 0.22)`).

---

## 5. Dashboard Component Architecture

### A. Ambient Greeting Hero Banner
- Personalized student greeting with time-of-day awareness (`Good Morning / Afternoon / Evening, Student 👋`).
- Placement Target Badge (`Target: Tier-1 SDE`, `2026 Season`).
- Quick actions: Direct triggers to Today's Challenge and Exam Studio.

### B. The 4 Key Statistics Cards
1. **Streak Card (`.card-stat-streak`):** 
   - Magenta/orange flame glow, subtle radial ambient light.
   - Animated flame icon (`🔥`) with continuous breathing pulse.
2. **Problems Solved Card (`.card-stat-solved`):**
   - Neon cyan accent glow, checkmark icon (`✓`).
   - Counter showing verified solved problems across topics.
3. **Accuracy Card (`.card-stat-accuracy`):**
   - Electric violet accent glow with target icon (`🎯`).
   - First-pass submission success rate indicator.
4. **Placement Readiness Card (`.card-stat-readiness`):**
   - Royal blue and neon cyan gradient border.
   - Comprehensive placement readiness metric calibrated by company standards.

### C. Today's Challenge Section (`.card-today-challenge`)
- Glowing cyan/purple border with deep glass card fill.
- Problem metadata tags (difficulty, category topics, hiring companies).
- Optimal complexity targets (`Time: O(n)`, `Space: O(n)`).
- Action button with vibrant cyan gradient (`.btn-brand-primary`).

### D. Continue Learning & Recent Activity
- Glass cards with subtle list dividers (`rgba(255, 255, 255, 0.08)`).
- Practice buttons triggering topical challenge workflows.
- Dynamic timeline milestones displaying recent submissions.

---

## 6. Critical Architectural Requirement: Clean White Academic Paper Layout

To satisfy institutional academic standards and pristine physical printing requirements, the generated examination paper is strictly isolated from the dark website theme:

```css
.paper-document {
    background-color: #FFFFFF !important;
    color: #0F172A !important;
    border: 1px solid #CBD5E1 !important;
    box-shadow: 0 16px 40px rgba(0, 0, 0, 0.45) !important;
    padding: 60px 70px !important;
    max-width: 880px !important;
    margin: 0 auto !important;
    backdrop-filter: none !important;
}

.paper-document h1, .paper-document h2, .paper-document h3,
.paper-document h4, .paper-document h5, .paper-document h6,
.paper-document .text-dark, .paper-document strong {
    color: #0F172A !important;
}

.paper-document .table td, .paper-document .table th {
    color: #0F172A !important;
    border-color: #0F172A !important;
    background-color: transparent !important;
}
```

### Print Media Guarantee (`@media print`):
- Navigation bar, sidebar, action buttons, alerts, and footer are completely suppressed (`display: none !important;`).
- Margins and padding adapt to standard 8.5" x 11" and A4 dimensions.
- Zero toner/ink waste on dark backgrounds; strictly pure white canvas with solid black ink.

---

## 7. Accessibility & Performance Verification
- **Contrast Ratios:** All text elements exceed WCAG AA (4.5:1 for body, 3:1 for large text) and WCAG AAA where cyan/violet accents are applied.
- **Keyboard Navigation:** High-contrast 2px cyan focus rings on `:focus-visible`.
- **Motion Accessibility:** Complete override via `@media (prefers-reduced-motion: reduce)`.
