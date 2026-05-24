package com.pharmacy.config;

import com.pharmacy.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final DataSource dataSource;

    public DatabaseSeeder(UserRepository userRepository, DataSource dataSource) {
        this.userRepository = userRepository;
        this.dataSource = dataSource;
    }

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            System.out.println("🚀 [PharmaCare] Seeding the database with sample dataset...");
            ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
            populator.addScript(new ClassPathResource("import-data.sql"));
            populator.execute(dataSource);
            System.out.println("✅ [PharmaCare] Database seeding completed successfully!");
        } else {
            System.out.println("ℹ️ [PharmaCare] Database already contains data. Skipping seeding.");
        }
    }
}
