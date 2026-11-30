package dk.smartprojectplanner.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Security setup for the app. Right now it only provides the password encoder
 * to check passwords at login
 */
@Configuration
public class SecurityConfig {

    /**
     * The encoder used to hash and check passwords
     * @return BCrypt encoder
     */
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
