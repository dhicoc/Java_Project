package com.example.authservice.config;

import com.example.authservice.domain.model.Role;
import com.example.authservice.domain.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RoleRepository roleRepository;

    @Override
    public void run(String... args) throws Exception {
        if (roleRepository.count() == 0) {
            roleRepository.save(Role.builder().name(Role.RoleName.ROLE_USER).build());
            roleRepository.save(Role.builder().name(Role.RoleName.ROLE_MODERATOR).build());
            roleRepository.save(Role.builder().name(Role.RoleName.ROLE_ADMIN).build());
        }
    }
}
