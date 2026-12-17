package training.web;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.config.annotation.web.builders.HttpSecurity; 
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity; 
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer; 
import org.springframework.security.web.SecurityFilterChain; 


@Configuration
public class SecurityConfig{
    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)throws Exception{
        http.csrf(AbstractHttpConfigurer::disable) //關閉 CSRF 防護（若前端為 AJAX/API 呼叫，關閉可避免 403 錯誤）
        .authorizeHttpRequests(auth -> auth.requestMatchers("/member/**", "/", "/index.html", "/*.html", "/*.js", "/*.css").permitAll()
        // 其餘任何請求也暫時放行（依需求調整，若只需開放會員 API，此處可設為 permitAll 或 authenticated）
        .anyRequest().permitAll())
        // 停用預設的 Form 登入表單頁面
        .formLogin(AbstractHttpConfigurer::disable)
        // 停用 HTTP Basic 認證對話框
        .httpBasic(AbstractHttpConfigurer::disable);
        return http.build();

    }
}