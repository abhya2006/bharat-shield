package com.bharatshield.config;

import com.bharatshield.entity.AuthUser;
import com.bharatshield.repository.AuthUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AuthUserSeeder {
    @Bean
    CommandLineRunner seedAuthUsers(AuthUserRepository repository, PasswordEncoder passwordEncoder) {
        return args -> {
            seed(repository, passwordEncoder, "admin@bharatshield.gov.in", "Platform Admin", "PLATFORM_ADMIN", "MAIN_MODEL", "BHARATSHIELD");
            seed(repository, passwordEncoder, "analyst@bharatshield.gov.in", "Intelligence Analyst", "INTELLIGENCE_ANALYST", "MAIN_MODEL", "BHARATSHIELD");
            seed(repository, passwordEncoder, "engineer@bharatshield.gov.in", "ML Engineer", "ML_ENGINEER", "MAIN_MODEL", "BHARATSHIELD");
            seed(repository, passwordEncoder, "admin@hdfc.com", "HDFC Bank Admin", "BANK_ADMIN", "SUB_MODEL", "HDFC");
            seed(repository, passwordEncoder, "analyst@icici.com", "ICICI Bank Analyst", "BANK_ANALYST", "SUB_MODEL", "ICICI");
            seed(repository, passwordEncoder, "analyst@sbi.co.in", "SBI Bank Analyst", "BANK_ANALYST", "SUB_MODEL", "SBI");
        };
    }

    private void seed(AuthUserRepository repository, PasswordEncoder passwordEncoder, String email,
                      String displayName, String role, String scope, String bankId) {
        if (repository.existsByEmailIgnoreCase(email)) {
            return;
        }
        AuthUser user = new AuthUser();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode("Bharat@123"));
        user.setDisplayName(displayName);
        user.setRole(role);
        user.setAccessScope(scope);
        user.setBankId(bankId);
        repository.save(user);
    }
}
