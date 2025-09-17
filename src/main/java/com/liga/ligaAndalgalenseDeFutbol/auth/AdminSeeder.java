package com.liga.ligaAndalgalenseDeFutbol.auth;

import com.liga.ligaAndalgalenseDeFutbol.auth.model.AppUser;
import com.liga.ligaAndalgalenseDeFutbol.auth.model.Role;
import com.liga.ligaAndalgalenseDeFutbol.auth.repo.UserRepository;
import com.liga.ligaAndalgalenseDeFutbol.auth.repo.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class AdminSeeder implements CommandLineRunner {

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepo;
    private final RoleRepository roleRepo;

    @Override
    public void run(String... args) {
        // 1) Asegurar roles
        Role adminRole = roleRepo.findByName("ADMIN")
                .orElseGet(() -> roleRepo.save(Role.builder().name("ADMIN").build()));
        Role userRole = roleRepo.findByName("USER")
                .orElseGet(() -> roleRepo.save(Role.builder().name("USER").build()));

        // 2) Asegurar usuario admin
        Optional<AppUser> maybe = userRepo.findByUsername("admin");
        if (maybe.isEmpty()) {
            AppUser admin = AppUser.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123")) // <- cambialo luego
                    .enabled(true)
                    .roles(Set.of(adminRole))
                    .build();
            userRepo.save(admin);
            log.info("AdminSeeder: usuario 'admin' creado con rol ADMIN");
        } else {
            // si ya existe pero sin rol ADMIN, lo arreglamos
            AppUser admin = maybe.get();
            if (admin.getRoles() == null || admin.getRoles().stream().noneMatch(r -> "ADMIN".equals(r.getName()))) {
                admin.getRoles().add(adminRole);
                userRepo.save(admin);
                log.info("AdminSeeder: rol ADMIN agregado al usuario 'admin'.");
            }
        }
    }
}
