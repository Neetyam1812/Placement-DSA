# Initial Project Audit Report — Placement DSA

**Date:** November 20, 2026  
**Auditor:** Senior Full-Stack Software Engineer & System Architect  
**Project:** Placement DSA Daily Problem with Guidance Hint  
**Application Base URL:** `http://localhost:8081`  

---

## 1. Executive Summary

A comprehensive architectural and source-code inspection of the **Placement DSA** platform was conducted prior to executing the master upgrade tasks. The primary objectives of this audit were:
1. Identify the application entry point, components, and module hierarchy.
2. Inspect the logged-in navigation header structure and diagnose duplication.
3. Trace the end-to-end Academic Paper Generator pipeline (frontend, DTOs, controllers, services, AI engine).
4. Profile database entities, JPA repositories, and security configurations.
5. Benchmark baseline test execution and record all compiler/runtime anomalies.

---

## 2. Technology Stack Verification

| Component | Target / Assumption | Actual Inspected Environment | Status |
|---|---|---|---|
| **Runtime & JDK** | Java 17 | OpenJDK 17.0.12 (Eclipse Adoptium) | **MATCH / VERIFIED** |
| **Framework** | Spring Boot 3.x | Spring Boot 3.4.3 | **MATCH / VERIFIED** |
| **Persistence** | Spring Data JPA / Hibernate 6.x | Spring Data JPA 3.4.3, Hibernate ORM 6.6.8.Final | **MATCH / VERIFIED** |
| **Database** | MySQL 8 (Prod) / H2 (Test) | MySQL 8.0 `placement_dsa_db` / H2 `mem:placement_dsa_db` | **MATCH / VERIFIED** |
| **Security** | Spring Security 6.x | Spring Security 6.4.3 with Session-based Auth & CSRF | **MATCH / VERIFIED** |
| **Template Engine** | Thymeleaf 3.x | Thymeleaf with Spring Security Extras | **MATCH / VERIFIED** |
| **Frontend Assets** | Bootstrap 5, Vanilla JS, CSS3 | Bootstrap 5.3.2, Chart.js 4.4.1, Inter Fonts | **MATCH / VERIFIED** |
| **Build Tool** | Apache Maven 3.9+ | Maven Wrapper (`mvnw.cmd`) 3.9.9 | **MATCH / VERIFIED** |

---

## 3. Architecture & Entry Point Identification

- **Application Entry Point:** `src/main/java/com/placement/dsa/DsaApplication.java` annotated with `@SpringBootApplication`.
- **Port & Context Configuration:** `server.port=8081` configured in `src/main/resources/application.properties`.
- **Navigation Fragments:** `src/main/resources/templates/fragments/layout.html` containing `navbar`, `sidebar(activeTab)`, `footer`, `head(title)`, and `scripts`.
- **Main Web Controller:** `src/main/java/com/placement/dsa/controller/WebController.java` serving endpoints (`/`, `/dashboard`, `/daily-challenge`, `/problems`, `/companies`, `/aptitude`, `/mock-interview`, `/paper-generator`, `/my-papers`, `/progress`, `/portfolio`, legal pages).

---

## 4. Key Findings & Baseline Diagnostics

### 4.1 Header Navigation Clutter & Duplication
- **Inspected Root Cause:** In `fragments/layout.html`, the authenticated navbar previously housed a generic "Practice" menu alongside a crowded "AI Tools" and "Placement" dropdown. Sub-links directly replicated primary navigation destinations found in the dashboard cards and sidebar.
- **Remediation Strategy:** Replace unstructured dropdowns with five clear, mutually exclusive academic groupings:
  1. `Dashboard` (`/dashboard`)
  2. `Learn` (Daily Challenge `/daily-challenge`, Problem Catalogue `/problems`)
  3. `Practice` (Aptitude Tests `/aptitude`, Mock Interview `/mock-interview`)
  4. `Placement` (Companies `/companies`, Student Portfolio `/portfolio`)
  5. `Resources` (Paper Generator `/paper-generator`, Saved Papers `/my-papers`)
  6. `Progress` (`/progress`)
  7. `Profile & Account` (`/portfolio`, `/logout`)

### 4.2 Academic Paper Generator Disconnect
- **Inspected Root Cause:** The existing generator was treating "Academic Paper" strictly as an examination question paper (generating questions: Section A MCQs, Section B Short Answer, Section C Coding). When students requested an academic research paper, it generated question lists instead of structured scholarly literature (Title, Abstract, Keywords, Introduction, Main Body Sections, Discussion, Conclusion, References).
- **Prompt Construction:** `PromptTemplates.buildPaperPrompt` requested examination questions instead of a publication-grade research paper.
- **DTOs & Entity Mappings:** `AcademicPaper` entity and `PaperResponseDto` lacked dedicated persistent fields for `abstractText`, `keywords`, `introduction`, `sectionsJson`, `discussion`, `conclusion`, `language`, and `wordCount`.

---

## 5. Baseline Test & Build Status

- **Baseline Automated Tests:** 74 tests executed via Maven Surefire plugin.
- **Failures:** 0
- **Errors:** 0
- **Build Status:** BUILD SUCCESS.
