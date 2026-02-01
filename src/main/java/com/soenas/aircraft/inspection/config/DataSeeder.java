package com.soenas.aircraft.inspection.config;

import com.soenas.aircraft.inspection.model.Role;
import com.soenas.aircraft.inspection.model.User;
import com.soenas.aircraft.inspection.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedUsers(UserRepository userRepo, PasswordEncoder encoder) {
        return args -> {

            if (userRepo.count() == 0) {

                userRepo.save(new User(
                        "pm",
                        encoder.encode("pm123"),
                        Role.SOENAS_ADMIN
                ));

                userRepo.save(new User(
                        "soenas",
                        encoder.encode("soenas123"),
                        Role.SOENAS_CONSULTANT
                ));

                userRepo.save(new User(
                        "lessor",
                        encoder.encode("lessor123"),
                        Role.LESSOR
                ));

                userRepo.save(new User(
                        "lessee",
                        encoder.encode("lessee123"),
                        Role.LESSEE
                ));

                System.out.println(">>> Default users created:");
                System.out.println("   pm / pm123 (SOENAS_ADMIN)");
                System.out.println("   soenas / soenas123 (SOENAS_CONSULTANT)");
                System.out.println("   lessor / lessor123");
                System.out.println("   lessee / lessee123");
            }
        };
    }
}
