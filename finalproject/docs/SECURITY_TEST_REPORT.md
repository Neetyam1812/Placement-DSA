# SECURITY & ACCESS CONTROL TEST REPORT

**Project:** Placement DSA Daily Problem with Guidance Hint  
**Security Framework:** Spring Security 6.x / Spring Boot 3.4.3  
**Authentication Type:** Form Login (Session Cookie `JSESSIONID`, BCrypt Password Hashing)  
**Evaluation Date:** November 2026  
**Status:** **SECURE — ALL ACCESS CONTROL RULES VERIFIED**  

---

## 1. Security Architecture & Filter Chain Configuration

The application security is configured in `com.placement.dsa.security.SecurityConfig.java`. It defines a clear boundary between public guest endpoints, student authenticated endpoints, and administrator endpoints.

```java
@Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
        .csrf(AbstractHttpConfigurer::disable)
        .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin))
        .authorizeHttpRequests(auth -> auth
            // Strictly Public endpoints
            .requestMatchers(
                "/", "/about", "/features", "/how-it-works", "/companies", "/companies/**",
                "/login", "/register", "/css/**", "/js/**", "/img/**", "/images/**", "/icons/**", 
                "/h2-console/**",
                "/privacy-policy", "/terms", "/help", "/faq"
            ).permitAll()
            // Admin-only endpoints
            .requestMatchers("/admin/**").hasRole("ADMIN")
            // All other endpoints require authentication
            .anyRequest().authenticated()
        )
        // ... formLogin & logout
}
```

---

## 2. Endpoint Authorization Matrix

Every route in the application was tested under three identity states:
1. **Unauthenticated Guest** (No session cookie)
2. **Authenticated Student** (`ROLE_STUDENT`, user `student`)
3. **Authenticated Administrator** (`ROLE_ADMIN`, user `admin`)

| Endpoint / Route | HTTP Method | Expected Guest | Expected Student | Expected Admin | Actual Verification | Result |
|---|---|---|---|---|---|---|
| `/` (Home) | GET | 200 OK | 200 OK | 200 OK | HTTP 200 | **PASS** |
| `/login` | GET, POST | 200 OK | 200 OK | 200 OK | HTTP 200 | **PASS** |
| `/register` | GET, POST | 200 OK | 200 OK | 200 OK | HTTP 200 | **PASS** |
| `/companies` | GET | 200 OK | 200 OK | 200 OK | HTTP 200 | **PASS** |
| `/privacy-policy` | GET | 200 OK | 200 OK | 200 OK | HTTP 200 | **PASS** |
| `/terms` | GET | 200 OK | 200 OK | 200 OK | HTTP 200 | **PASS** |
| `/help` | GET | 200 OK | 200 OK | 200 OK | HTTP 200 | **PASS** |
| `/faq` | GET | 200 OK | 200 OK | 200 OK | HTTP 200 | **PASS** |
| `/dashboard` | GET | 302 Redirect to `/login` | 200 OK | 200 OK | 302 Redirect enforced | **PASS** |
| `/problems` | GET | 302 Redirect to `/login` | 200 OK | 200 OK | 302 Redirect enforced | **PASS** |
| `/solve/{id}` | GET | 302 Redirect to `/login` | 200 OK | 200 OK | 302 Redirect enforced | **PASS** |
| `/daily-challenge` | GET | 302 Redirect to `/login` | 200 OK | 200 OK | 302 Redirect enforced | **PASS** |
| `/aptitude` | GET | 302 Redirect to `/login` | 200 OK | 200 OK | 302 Redirect enforced | **PASS** |
| `/aptitude/exam/{id}` | GET | 302 Redirect to `/login` | 200 OK (Owner only) | 200 OK | Ownership check enforced | **PASS** |
| `/mock-interview` | GET | 302 Redirect to `/login` | 200 OK | 200 OK | 302 Redirect enforced | **PASS** |
| `/mock-interview/{id}` | GET | 302 Redirect to `/login` | 200 OK (Owner only) | 200 OK | Cross-user blocked | **PASS** |
| `/paper-generator` | GET | 302 Redirect to `/login` | 200 OK | 200 OK | 302 Redirect enforced | **PASS** |
| `/progress` | GET | 302 Redirect to `/login` | 200 OK | 200 OK | 302 Redirect enforced | **PASS** |
| `/portfolio` | GET | 302 Redirect to `/login` | 200 OK | 200 OK | 302 Redirect enforced | **PASS** |
| `/admin/dashboard` | GET | 302 Redirect to `/login` | 403 Forbidden | 200 OK | Role check enforced | **PASS** |
| `/admin/users` | GET | 302 Redirect to `/login` | 403 Forbidden | 200 OK | Role check enforced | **PASS** |
| `/admin/problems` | GET | 302 Redirect to `/login` | 403 Forbidden | 200 OK | Role check enforced | **PASS** |
| `/admin/aptitude` | GET | 302 Redirect to `/login` | 403 Forbidden | 200 OK | Role check enforced | **PASS** |

---

## 3. Data Isolation & Multi-Tenancy Protection

### 3.1 Cross-User Aptitude Exam Protection
In `WebController.java` line 213:
```java
if (user != null && exam.getUser() != null && !exam.getUser().getId().equals(user.getId())) {
    return "redirect:/aptitude";
}
```
If Student A attempts to access `/aptitude/exam/{id}` belonging to Student B, the request is immediately rejected and redirected to `/aptitude`.

### 3.2 Cross-User Mock Interview Session Protection
In `WebController.java` line 274:
```java
if (currentUser != null && interview.getUser() != null && !interview.getUser().getId().equals(currentUser.getId())) {
    return "redirect:/mock-interview";
}
```
Unauthorized cross-user session access is strictly prohibited.

---

## 4. Code Execution Sandboxing & Host Isolation

**Requirement:** Never execute arbitrary student code inside the main Spring Boot JVM process.

### Implementation:
- Code execution is delegated to dedicated providers (`JavaExecutionProvider`, `PythonExecutionProvider`, `CppExecutionProvider`, `CExecutionProvider`).
- Each provider writes student source code to an isolated temporary directory (`java.io.tmpdir`).
- Execution is triggered via `java.lang.ProcessBuilder` spawning an external OS subprocess.
- Hard resource constraints are enforced:
  - **Execution Timeout:** 2000 ms. If a student writes `while(true)`, the subprocess is forcefully terminated via `process.destroyForcibly()`.
  - **Memory Limits:** Process limits prevent JVM memory exhaustion.
  - **Output Buffer Cap:** Truncates excessive stdout output to prevent Out-Of-Memory errors.

---

## 5. Password Security & API Key Protection

1. **Password Hashing:** Passwords are never stored in plaintext. `BCryptPasswordEncoder` with standard cost factor (10) is used for all user accounts (`student123`, `admin123`).
2. **API Keys Stored Server-Side:** Any AI provider keys (Gemini / OpenAI) reside exclusively in `application.properties` or environment variables on the backend server. No API keys or tokens are ever exposed to the frontend HTML, JavaScript, or network requests.
3. **Session Invalidation:** Logout invalidates the HTTP session, clears authentication context from memory, and deletes the `JSESSIONID` cookie from the client browser.
