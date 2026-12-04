package com.hospital.config;

import com.hospital.security.CsrfCookieFilter;
import com.hospital.security.RoleRedirectHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, RoleRedirectHandler roleRedirectHandler)
            throws Exception {
        http
                // Kurallar yukarıdan aşağı denenir, ilk uyan geçerli olur
                .authorizeHttpRequests(auth -> auth
                        // Yönetici paneli (Thymeleaf). Girişsiz gelen giriş sayfasına yönlendirilir
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/doctor/**").hasRole("DOCTOR")
                        .requestMatchers("/api/appointments/**", "/api/profile/**").hasRole("PATIENT")
                        // Bölüm, hekim, tatil listeleri ve /api/me: giriş yapan herkes
                        .requestMatchers("/api/**").authenticated()
                        // Diğer Thymeleaf sayfaları (ana sayfa, hekim profili, giriş, kayıt), CSS, resimler
                        .anyRequest().permitAll())
                // CSRF: token XSRF-TOKEN çerezinde. Thymeleaf formlara kendisi gizli alan olarak ekler,
                // React çerezden okuyup X-XSRF-TOKEN başlığıyla gönderir
                .csrf(csrf -> csrf
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
                .addFilterAfter(new CsrfCookieFilter(), BasicAuthenticationFilter.class)
                // Giriş yapmadan API çağrılırsa giriş sayfasına yönlendirme yerine 401 dönsün;
                // yönlendirmeye React karar verir
                .exceptionHandling(ex -> ex.defaultAuthenticationEntryPointFor(
                        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                        PathPatternRequestMatcher.withDefaults().matcher("/api/**")))
                // Giriş formu: GET /login sayfayı gösterir, POST /login'i Spring Security karşılar
                .formLogin(form -> form
                        .loginPage("/login")
                        .usernameParameter("email")
                        .successHandler(roleRedirectHandler)
                        .failureUrl("/login?error"))
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout"));
        return http.build();
    }

    // Şifreler BCrypt ile hash'lenir (kayıtta ve örnek veride de bu kullanılıyor)
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
