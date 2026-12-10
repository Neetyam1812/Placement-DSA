# UI/UX ANIMATION & MICRO-INTERACTION GUIDELINES

**Design System:** Placement DSA Motion Design Tokens  
**Performance Target:** 60 FPS on Standard Desktop & Mobile Displays  
**Evaluation Date:** November 2026  
**Status:** **ACTIVE & WCAG AA COMPLIANT**  

---

## 1. Motion Principles & Constraints

Animations on the Placement DSA platform are purposeful, subtle, and functional. They provide visual continuity, confirm user intent, and highlight state changes without distracting the student or slowing down interactions.

### Core Rules:
1. **Never Block Interaction:** Animations must never disable input elements or delay user navigation.
2. **Sub-400ms Durations:** Page transitions and card entrances must execute between 150ms and 450ms.
3. **Hardware Acceleration:** Only animate GPU-accelerated CSS properties (`transform`, `opacity`, `filter`). Never animate layout properties (`width`, `height`, `margin`, `top`).
4. **Accessible Reduced Motion:** Respect `prefers-reduced-motion: reduce` by suppressing keyframe animations and instant-scrolling.

---

## 2. Animation Token Inventory

### 2.1 Staggered Dashboard Card Entrances
```css
@keyframes fadeInUp {
    from {
        opacity: 0;
        transform: translateY(16px);
    }
    to {
        opacity: 1;
        transform: translateY(0);
    }
}

.animate-fade-in-up {
    animation: fadeInUp 0.45s cubic-bezier(0.16, 1, 0.3, 1) forwards;
}

.stagger-1 { animation-delay: 0.05s; }
.stagger-2 { animation-delay: 0.10s; }
.stagger-3 { animation-delay: 0.15s; }
.stagger-4 { animation-delay: 0.20s; }
```

### 2.2 Streak Flame Breathing Pulse
```css
@keyframes streakPulse {
    0%, 100% {
        transform: scale(1);
        filter: drop-shadow(0 0 2px rgba(239, 68, 68, 0.3));
    }
    50% {
        transform: scale(1.08);
        filter: drop-shadow(0 0 8px rgba(249, 115, 22, 0.6));
    }
}

.streak-glow {
    display: inline-block;
    animation: streakPulse 2.8s infinite ease-in-out;
}
```

### 2.3 Tactile Button Click Feedback
```css
.btn-interactive {
    transition: transform 0.12s ease, box-shadow 0.15s ease;
}

.btn-interactive:active {
    transform: scale(0.97);
}
```

### 2.4 Hover Elevation Lift
```css
.hover-lift {
    transition: transform var(--transition-fast), box-shadow var(--transition-fast), border-color var(--transition-fast);
}

.hover-lift:hover {
    transform: translateY(-3px);
    box-shadow: var(--shadow-md);
}
```

### 2.5 Skeleton Shimmer Loading
```css
@keyframes shimmer {
    0% { background-position: -200% 0; }
    100% { background-position: 200% 0; }
}

.skeleton-box {
    display: inline-block;
    height: 1em;
    position: relative;
    overflow: hidden;
    background-color: #E2E8F0;
    border-radius: var(--radius-sm);
    background: linear-gradient(90deg, #E2E8F0 25%, #F1F5F9 50%, #E2E8F0 75%);
    background-size: 200% 100%;
    animation: shimmer 1.8s infinite;
}
```

---

## 3. Reduced Motion Support

For users who have enabled "Reduce motion" in their operating system settings:

```css
@media (prefers-reduced-motion: reduce) {
    *,
    *::before,
    *::after {
        animation-duration: 0.01ms !important;
        animation-iteration-count: 1 !important;
        transition-duration: 0.01ms !important;
        scroll-behavior: auto !important;
    }
}
```
All transitions become instantaneous, eliminating any motion sickness or vestibular triggers while preserving 100% functionality.
