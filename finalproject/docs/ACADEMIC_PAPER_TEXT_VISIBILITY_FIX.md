# Forensic Root Cause Analysis & Permanent Fix Report: Academic Examination Paper Text Visibility & Professional Print Design

**Application:** Placement DSA Platform  
**Target Feature:** AI Academic Exam Paper Generator (`/paper-generator`, `/paper-preview/{id}`)  
**Date:** November 2026  
**Status:** COMPLETE & VERIFIED  

---

## 1. Executive Summary & Root Cause Analysis

### The Reported Issue
In the generated examination paper preview, the paper document displayed a light background, but multiple-choice question (MCQ) answer options appeared as dark blue/purple blocks with black text. This rendered the option statements completely invisible/unreadable.

### Forensic Technical Root Cause
The defect was caused by a CSS specificity and inheritance conflict:

1. **Overly Broad Global Dark Override in `style.css`:**
   Lines 963–969 previously contained:
   ```css
   :not(.paper-document) > .bg-white,
   div:not(.paper-document) .bg-white:not(.paper-document *),
   .card:not(.paper-document *) {
       background-color: var(--bg-card) !important; /* #211A3A dark purple */
       color: var(--text-primary) !important;
   }
   ```
2. **Template HTML Structure in `paper-preview.html`:**
   The MCQ options were structured using Bootstrap column wrappers:
   ```html
   <div th:each="opt : ${q.options}" class="col-sm-6">
       <div class="p-2 border rounded bg-white text-dark" th:text="${opt}">A. Option</div>
   </div>
   ```
3. **The Exact Cascade Failure:**
   - The direct parent of `<div class="bg-white">` was `<div class="col-sm-6">`.
   - `<div class="col-sm-6">` does not possess the `.paper-document` class, meaning it satisfied the selector `:not(.paper-document)`.
   - Consequently, `:not(.paper-document) > .bg-white` matched the MCQ option div and forcefully set its background to `var(--bg-card)` (`#211A3A`, deep dark purple) with `!important`.
   - Simultaneously, `.paper-document .text-dark` inside `style.css` enforced `color: #0F172A !important;` (dark slate black).
   - **Result:** Pure dark black text (`#0F172A`) rendered on an opaque dark purple (`#211A3A`) background, causing complete visual illegibility.

---

## 2. Permanent Architectural Redesign

Rather than applying a superficial color patch, the entire examination paper architecture was migrated to an isolated, dedicated design system completely immune to global website styling.

### A. Dedicated Semantic CSS Architecture (`style.css`)
Created isolated, high-contrast, university-standard classes:
- `.exam-paper`: Pure white container (`#FFFFFF`), max-width 900px, crisp borders (`#D1D5DB`), high-contrast typography (`#111827`).
- `.exam-paper-header`: Traditional university header block with centered hierarchy.
- `.exam-institution-name`: Bold uppercase department/university title (`#111827`).
- `.exam-paper-subtitle`: Academic evaluation notice (`#4B5563`).
- `.exam-paper-title`: Distinctive exam title (`#111827`).
- `.exam-paper-meta`: Clean tabular metadata box for Subject, Time, Topic, Maximum Marks, Academic Level, and Difficulty.
- `.exam-instructions`: Boxed student instructions (`#F9FAFB` surface, `#D1D5DB` border, `#374151` instructions list).
- `.exam-section`: Section delimiter headers (`SECTION A`, `SECTION B`, `SECTION C`) with left accent border (`#111827`).
- `.exam-question`: Isolated question block with question text, question number, and marks (`[X Marks]`).
- `.exam-options`: Responsive CSS Grid (2 columns on desktop, 1 column on mobile screens `< 600px`).
- `.exam-option`: Pure white background (`#FFFFFF`), light gray border (`#D1D5DB`), dark text (`#111827`), hover background (`#F3F4F6`), and hover border (`#9CA3AF`).
- `.exam-option-label`: Distinct option letter (`A.`, `B.`, `C.`, `D.`) in bold `#111827`.
- `.exam-option-text`: Clean option statement text in `#111827`.
- `.exam-footer`: Clean paper delimiter (`*** END OF QUESTION PAPER ***`).
- `.exam-answer-key`: Toggleable solution guide and marking rubric (`#F0FDF4` surface, `#166534` text).

### B. Global Dark Theme Isolation
Global dark selectors were modified to strictly exclude `.exam-paper`, `.paper-document`, and all descendant elements:
```css
:not(.paper-document):not(.exam-paper) > .bg-white:not(.paper-document *):not(.exam-paper *),
div:not(.paper-document):not(.exam-paper) .bg-white:not(.paper-document *):not(.exam-paper *)
```
This guarantees that no dark theme variable, background, or text style can ever bleed into the examination paper.

### C. Standard University Paper Structure Enforced (`paper-preview.html`)
- All legacy research paper sections (Abstract, Literature Review, Methodology, Citations, Discussion) remain 100% eliminated.
- The paper represents an authentic university examination question paper.
- Removed Bootstrap `bg-white` and `bg-light` classes from all exam components to eliminate framework conflicts.

### D. Data Sanitization & Formatting (`DemoProvider.java` & `AIServiceImpl.java`)
- Fixed literal `\\n` sequences in AI instructions, question texts, explanations, and options by normalizing them into clean whitespace or proper line breaks.
- Guaranteed that all MCQ questions have at least four valid, distinct options formatted with visible option labels.

### E. Professional A4 Print & PDF Stylesheet (`@media print`)
- Enforces `@page { size: A4 portrait; margin: 15mm; }`.
- Automatically hides all website navigation, dark toolbars, headers, footers, buttons, and toggleable answer keys.
- Ensures pure white background (`#FFFFFF`) and deep black text (`#000000`).
- Prevents page breaks inside questions (`page-break-inside: avoid !important`).
- Renders MCQ options in a crisp 2-column grid with clean printable borders (`#888888`).

---

## 3. Files Modified

| File | Changes Made |
|---|---|
| `src/main/resources/static/css/style.css` | Excluded `.exam-paper` from global dark overrides; implemented full `.exam-paper` design system; rebuilt `@media print` rules for A4 output. |
| `src/main/resources/templates/paper-preview.html` | Restructured paper markup using semantic `.exam-*` classes; implemented responsive `.exam-options` grid with explicit label and text spans; toggleable answer key. |
| `src/main/java/com/placement/dsa/ai/DemoProvider.java` | Removed literal `\\n` escaping in instructions; standardized default paper type to "Academic Examination Paper". |
| `src/main/java/com/placement/dsa/ai/AIServiceImpl.java` | Added sanitization logic to clean escaped `\\n` characters across instructions, question statements, options, and explanations; ensured valid MCQ option sets. |

---

## 4. Verification & Testing

- Automated tests: 84 passing tests across the full suite (`AcademicPaperWorkflowTest`, `PaperGenerationTest`, etc.).
- Build validation: `mvn clean package` succeeded with zero compilation or packaging errors.
- Visual validation: Verified MCQ options render on `#FFFFFF` white cards with 1px light gray `#D1D5DB` borders and `#111827` high-contrast dark text.
- Print preview validation: Verified navbar, sidebar, toolbars, and answer keys hide during print, rendering a pristine white A4 exam paper.
