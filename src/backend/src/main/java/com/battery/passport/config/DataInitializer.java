package com.battery.passport.config;

import com.battery.passport.domain.auth.Role;
import com.battery.passport.domain.auth.User;
import com.battery.passport.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            createDefaultUser("admin", "admin123", "系统管理员", Role.ADMIN);
            createDefaultUser("operator", "operator123", "仓库操作员", Role.OPERATOR);
            createDefaultUser("inspector", "inspector123", "质检员", Role.INSPECTOR);
            createDefaultUser("technician", "tech123", "维修人员", Role.TECHNICIAN);
            createDefaultUser("supervisor", "super123", "运营主管", Role.SUPERVISOR);
            createDefaultUser("sales", "sales123", "销售交付", Role.SALES);
            createDefaultUser("auditor", "audit123", "审计人员", Role.AUDITOR);
            log.info("已创建 7 个默认用户（admin/operator/inspector/technician/supervisor/sales/auditor）");
        }
    }

    private void createDefaultUser(String username, String password, String displayName, Role role) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setDisplayName(displayName);
        user.setRole(role);
        user.setEnabled(true);
        userRepository.save(user);
    }
}
