package com.samjongteamproject02.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 비밀번호 해싱용 PasswordEncoder 빈 등록.
 * - BCrypt: 솔트 자동 포함, 반복 라운드로 보안성 확보.
 * - 회원가입/비밀번호 변경 시 passwordEncoder.encode(rawPw) 사용 필수.
 */
@Configuration
public class PasswordConfig {
    @Bean
    public PasswordEncoder passwordEncoder() { 
        // strength(라운드) 기본값 사용. 필요하면 new BCryptPasswordEncoder(12) 등으로 상향 가능.
        return new BCryptPasswordEncoder(); 
    }
}
