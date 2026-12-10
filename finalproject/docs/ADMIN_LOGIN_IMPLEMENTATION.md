# Administrator Identity & Login Flow Architecture

## 1. Overview

The **Placement DSA** platform features a unified, secure login system accommodating both Students and Platform Administrators through a single standard endpoint (`/login`).

This document details the visual identity display, security architecture, role-based routing, and prevention of credential leakage or bypass mechanisms.

---

## 2. Administrator Identity Display on Login Screen

To assist administrators and evaluators without compromising system security, the login screen displays a clear, professional identity badge informing authorized personnel of the administrator account name:

```
+-------------------------------------------------------------------+
|  [ Shield Icon ]  Administrator Account: admin (or admin@placementdsa.com) |
+-------------------------------------------------------------------+
```

### Key Security & UI Design Principles:
1. **Zero Password Display**: The administrator password is never rendered, hinted, or stored in HTML markup.
2. **Zero Prefilled Fields**: Form inputs (`username` and `password`) start completely empty.
3. **Zero One-Click Login Bypasses**: No "Login as Admin" demo button exists. All authentication requests must pass through standard Spring Security authentication filters with BCrypt hash verification.
4. **Standard Password Manager Support**: Form fields provide standard `autocomplete="username"` and `autocomplete="current-password"` attributes so legitimate browser password managers can safely function.

---

## 3. Spring Security Architecture & Role-Based Routing

Both students and administrators submit their credentials to the standard `/login` processing pipeline (`POST /login`).

### A. Security Configuration (`SecurityConfig.java`)
```java
@Bean
public SecurityFilterChain filterChain(HttpSecurity http, CustomAuthenticationSuccessHandler successHandler) throws Exception {
    http
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/admin/**").hasRole("ADMIN")
            .requestMatchers("/dashboard/**", "/practice/**", "/assessments/**", "/portfolio/**").hasRole("STUDENT")
            .requestMatchers("/", "/login", "/register", "/verify-email", "/forgot-password", "/verify-reset-code", "/reset-password", "/css/**", "/js/**", "/images/**").permitAll()
            .anyRequest().authenticated()
        )
        .formLogin(form -> form
            .loginPage("/login")
            .loginProcessingUrl("/login")
            .successHandler(successHandler)
            .failureUrl("/login?error=true")
            .permitAll()
        )
        .logout(logout -> logout
            .logoutUrl("/logout")
            .logoutSuccessUrl("/login?logout=true")
            .invalidateHttpSession(true)
            .deleteCookies("JSESSIONID")
            .permitAll()
        );
    return http.build();
}
```

### B. Custom Authentication Success Handler (`CustomAuthenticationSuccessHandler.java`)
Upon successful password authentication, the handler evaluates the user's granted authorities:
```java
Set<String> roles = AuthorityUtils.authorityListToSet(authentication.getAuthorities());

if (roles.contains("ROLE_ADMIN")) {
    response.sendRedirect(request.getContextPath() + "/admin/dashboard");
} else {
    response.sendRedirect(request.getContextPath() + "/dashboard");
}
```

- **Administrator Accounts (`ROLE_ADMIN`)**: Automatically directed to the administrative control center (`/admin/dashboard`).
- **Student Accounts (`ROLE_STUDENT`)**: Directed to the personalized learning dashboard (`/dashboard`).

---

## 4. Default Seed Administrator Configuration

During database initialization (`DataInitializer.java`), the system guarantees the presence of a default administrative account if none exists:

- **Username**: `admin`
- **Email**: `admin@placementdsa.com`
- **Assigned Role**: `ROLE_ADMIN`
- **Password Storage**: Hashed using BCrypt (`BCryptPasswordEncoder` with strength 10).
- **Account State**: `enabled = true`

---

## 5. Verification and Test Results

Automated test cases in `AuthenticationSecurityTest.java` validate this architecture:
1. `testAdminLogin_RedirectsToAdminDashboard()`: Verifies that authenticating with administrator credentials routes directly to `/admin/dashboard`.
2. `testStudentLogin_RedirectsToStudentDashboard()`: Verifies that authenticating with student credentials routes directly to `/dashboard`.
3. `testAdminRoutes_ForbiddenForStudents()`: Verifies that a student attempting to access `/admin/**` receives HTTP 403 Forbidden.
4. `testLoginPage_DisplaysAdminIdentityWithoutPrefill()`: Verifies the presence of the identity label while ensuring input values remain empty.
