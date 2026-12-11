//package com.example.todo;
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.web.SecurityFilterChain;
//
//import static org.springframework.security.config.Customizer.withDefaults;
//
//@Configuration
//class SecurityConfig {
//
//    @Bean
//    SecurityFilterChain configure(HttpSecurity http) throws Exception {
//
////        http
////                // Disable CSRF for H2 console
////                .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))
////
////                // Allow H2 console without auth
////                .authorizeHttpRequests(auth -> auth
////                        .requestMatchers("/h2-console/**").permitAll()
////                        .anyRequest().authenticated()
////                )
////
////                // Allow frames (H2 console UI)
////                .headers(headers -> headers.frameOptions(frame -> frame.disable()))
////
////                // Optional login
////                .formLogin(withDefaults());
//        http
//                .csrf(csrf -> csrf.disable())
//                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
//
//        return http.build();
//    }
//}
