# Placement DSA — AI-Powered Daily Practice & Academic Paper Generator

> **Tagline:** Practice Smart. Get Guided. Prepare Better.  
> **Core Philosophy:** "Don't Give Students the Answer. Guide Them to Discover It."

**Placement DSA** is a complete, production-ready, full-stack web application designed for college students preparing for campus placements, technical interviews, and academic examinations.

---

## 🚀 Key Modules & Features

1. **Daily DSA Challenge & 20+ Problem Catalogue**:
   - Curated problem sets across Arrays, Strings, Linked Lists, Stacks, Queues, Binary Search, Trees, Graphs, and Dynamic Programming.
   - Comprehensive constraints, test cases, and starter templates in Java, Python, and C++.
   - Solved status, accuracy, and streak tracking.

2. **5-Level Progressive AI Hint Engine**:
   - Guided discovery without spoilers:
     - **Hint 1:** Understand the Problem
     - **Hint 2:** Think About Approach
     - **Hint 3:** Choose Data Structure
     - **Hint 4:** Improve Your Approach
     - **Hint 5:** Pseudocode
     - **Full Solution Reveal**

3. **Split-Screen Coding Playground & AI Code Review**:
   - Controlled test-case evaluation with detailed output, runtime, memory, and time/space complexity analysis.
   - Interactive AI Code Review analyzing algorithmic efficiency, edge-case vulnerability, and optimal alternative approaches.

4. **10 Company-Specific Preparation Tracks**:
   - Targeted preparation paths for **Amazon, Microsoft, Google, Adobe, Flipkart, TCS, Infosys, Wipro, Accenture, Capgemini**.
   - Topic weightage breakdown (e.g., Arrays 85%, Trees 62%, DP 41%) and recommended 4-week roadmaps.

5. **Aptitude Assessment Hub**:
   - Quantitative Aptitude (Profit & Loss, Time & Work, Speed & Distance, Probability).
   - Logical Reasoning (Series, Blood Relations, Coding-Decoding, Syllogisms).
   - Verbal Ability (Grammar, Vocabulary, Sentence Correction).
   - Timed online exam interface with automated scoring, accuracy calculation, and step-by-step solutions.

6. **AI Mock Interview Room**:
   - Configurable by company (e.g. Microsoft, Amazon) and round (Technical, DSA, HR, Comprehensive).
   - Interactive questions with candidate response submission.
   - Instant scorecard evaluation: Technical Knowledge, Problem Solving, Communication, and Overall Performance.

7. **AI Academic Paper Generator (Major Module)**:
   - **4-Step Intuitive Wizard**:
     - *Step 1:* Academic Level (Undergraduate, Postgraduate, Diploma) & Subject/Topic.
     - *Step 2:* Difficulty (Easy, Medium, Hard), Paper Type (Practice, Mid-Term, Quiz, Question Bank), and Questions/Marks.
     - *Step 3:* Question Types (MCQ, Short Answer, Long Answer, Coding) and Citation Standards (IEEE, APA, MLA).
     - *Step 4:* Review & Animated AI Generation.
   - **Document Preview & Examination Print Layout**: Print directly or save as clean PDF with university header, instructions, and sections.
   - **Answer Key Toggle**: Instant solutions and marking schemes for faculty or self-study.
   - **Partial Question Customizer**: Refine individual questions (e.g., "Make Q5 harder", "Replace Q3 with a coding scenario") without regenerating the entire paper.
   - **Paper History**: Access, review, or delete generated papers.

8. **Placement Progress & Skill Analytics**:
   - Overall Readiness Index score.
   - Chart.js visualizations: Weekly Activity Bar Chart, Difficulty Breakdown Donut Chart, and Topic Mastery Radar Chart.
   - 7-Day Personalized AI Study Recommendation Roadmap.

9. **Student Placement Portfolio**:
   - Public/Shareable profile showcasing verified problems solved, streak, accuracy, badges, and top skills.
   - Print/PDF export for placement drives.

10. **Admin & Faculty Console**:
    - Manage students, toggle active status, add/edit/delete DSA problems and company tracks, and moderate AI-generated academic papers.

---

## 🛠️ Technology Stack

- **Backend:** Java 17, Spring Boot 3.4.3, Spring MVC, Spring Data JPA, Hibernate, Spring Security (Role-based: `ROLE_STUDENT`, `ROLE_ADMIN`).
- **Frontend:** HTML5, CSS3, JavaScript (ES6+), Thymeleaf, Bootstrap 5.3, Bootstrap Icons, Chart.js.
- **Database:** Explicit local persistent H2 file database (`./data/placement_dsa_db.mv.db`), plus independent MySQL 8 production profiles (`mysql` / `prod`). See [DATABASE_CONFIGURATION_AND_BACKUP.md](docs/DATABASE_CONFIGURATION_AND_BACKUP.md) for backup & restore instructions.
- **AI Architecture:** Modular provider architecture supporting Google Gemini / OpenAI runtime APIs, backed by a built-in Intelligent Fallback Rule & Knowledge Engine (ensures 100% functionality with zero external API dependencies).

---

## 📦 Quick Start & Setup Instructions

### Prerequisites
- **JDK 17** installed and configured in `JAVA_HOME`.
- **Maven 3.9+** (or use the included local Maven in `./maven/apache-maven-3.9.9/bin/mvn.cmd`).
- *(Optional)* **MySQL 8** (if connecting to a live MySQL server).

### Importing & Running in Eclipse IDE (Windows / Cross-Platform)

1. Ensure **JDK 17** and **Lombok** (`setup-lombok-for-eclipse.bat` if needed) are configured in Eclipse.
2. Open Eclipse -> **File** -> **Import...** -> **Maven** -> **Existing Maven Projects**.
3. Browse to the extracted project root folder (`finalproject/` containing `pom.xml`) and click **Finish**.
4. Right-click the project -> **Maven** -> **Update Project...** (check *Force Update of Snapshots/Releases* if needed).
5. Configure environment variables (`GMAIL_USERNAME`, `GMAIL_APP_PASSWORD`) in **Run Configurations -> Java Application -> Environment** or create a `.env` file from `.env.example` (never commit real secrets).
6. Run `com.placement.dsa.DsaApplication` as **Java Application** or **Spring Boot App** and visit `http://localhost:8081`.

### Running from Command Line (Maven Wrapper)

1. Open PowerShell or Command Prompt in the project root directory:
   ```powershell
   .\mvnw.cmd clean test
   .\mvnw.cmd spring-boot:run
   ```

3. Open your browser and navigate to:
   ```text
   http://localhost:8081
   ```

---

## 🔑 Demo Accounts

The application automatically seeds realistic data on first startup:

| Role | Username / Email | Password | Description |
|---|---|---|---|
| **Student** | `student` / `student@placementdsa.com` | `student123` | Active student with 12-day streak, 24 solved problems, portfolio |
| **Admin** | `admin` / `admin@placementdsa.com` | `admin123` | System administrator with full management access |

---

## 📂 Project Structure

```text
placement-dsa/
├── pom.xml
├── README.md
├── src/
│   ├── main/
│   │   ├── java/com/placement/dsa/
│   │   │   ├── DsaApplication.java
│   │   │   ├── ai/               # AI Providers (Gemini, Fallback Knowledge Engine, Prompt Templates)
│   │   │   ├── config/           # Security, DataInitializer seeder
│   │   │   ├── controller/       # Web & REST Controllers (Auth, Problems, Submissions, Papers, Admin)
│   │   │   ├── dto/              # Request / Response DTOs
│   │   │   ├── entity/           # JPA Entities (User, Problem, Submission, Paper, Aptitude, MockInterview)
│   │   │   ├── exception/        # Custom exceptions and GlobalExceptionHandler
│   │   │   ├── repository/       # Spring Data JPA Repositories
│   │   │   ├── security/         # CustomUserDetailsService, SecurityConfig
│   │   │   └── service/          # Core Business Services & Implementations
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── static/
│   │       │   ├── css/style.css
│   │       │   └── js/ (main.js, coding-playground.js, paper-generator.js)
│   │       └── templates/        # Thymeleaf Templates
│   │           ├── fragments/layout.html
│   │           ├── auth/ (login.html, register.html)
│   │           ├── admin/ (dashboard.html, users.html, problems.html, companies.html, papers.html)
│   │           ├── index.html, dashboard.html, problems.html, solve.html
│   │           ├── companies.html, company-details.html
│   │           ├── aptitude.html, aptitude-test.html, aptitude-result.html
│   │           ├── mock-interview.html, mock-interview-room.html
│   │           ├── paper-generator.html, paper-preview.html, saved-papers.html
│   │           ├── progress.html, portfolio.html, error.html
```

---

## 🎓 Academic Integrity Statement

> "AI-generated practice questions and academic papers are provided for drafting, concept discovery, and self-assessment. Students are responsible for reviewing and verifying generated content in compliance with their institution's academic integrity and AI-use policies."
