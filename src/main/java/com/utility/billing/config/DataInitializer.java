package com.utility.billing.config;

import com.utility.billing.entity.AppUser;
import com.utility.billing.enums.Role;
import com.utility.billing.enums.Status;
import com.utility.billing.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {
    private static final String LEGACY_ADMIN_EMAIL = "jolieprincesseishimwe@gmail.com";
    private static final String ADMIN_EMAIL = "chanceregine4@gmail.com";
    private static final String ADMIN_PASSWORD = "wiz12kid";
    private static final String ADMIN_FULL_NAME = "Chance Regine Abijuru";
    private static final String ADMIN_PHONE = "+250798829281";

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        upsertUser(ADMIN_FULL_NAME, ADMIN_EMAIL, ADMIN_PHONE, ADMIN_PASSWORD, Role.ROLE_ADMIN);
    }

    private void upsertUser(String name, String email, String phone, String rawPassword, Role role) {
        AppUser user = userRepository.findByEmail(email)
                .or(() -> userRepository.findByEmail(LEGACY_ADMIN_EMAIL))
                .orElseGet(AppUser::new);
        user.setFullName(name);
        user.setEmail(email);
        user.setPhoneNumber(phone);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setStatus(Status.ACTIVE);
        user.setRole(role);
        user.setEmailVerified(true);
        userRepository.save(user);
    }
}
