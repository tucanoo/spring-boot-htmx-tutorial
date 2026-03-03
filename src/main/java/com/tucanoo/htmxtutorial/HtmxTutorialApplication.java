package com.tucanoo.htmxtutorial;

import com.tucanoo.htmxtutorial.contact.Contact;
import com.tucanoo.htmxtutorial.contact.ContactRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * Main entry point for the HTMX + Spring Boot tutorial application.
 *
 * This is a Contact Manager that demonstrates the key patterns covered in the
 * "Building the Modern JVM Monolith" article: fragment rendering, OOB swaps,
 * CSRF handling, error management, search debouncing, and more.
 */
@SpringBootApplication
public class HtmxTutorialApplication {

    public static void main(String[] args) {
        SpringApplication.run(HtmxTutorialApplication.class, args);
    }

    /**
     * Seeds the in-memory H2 database with sample contacts on startup.
     * This ensures the app has data to display immediately after running.
     */
    @Bean
    CommandLineRunner seedDatabase(ContactRepository contactRepository) {
        return args -> {
            contactRepository.save(new Contact("Alice Johnson", "alice@example.com"));
            contactRepository.save(new Contact("Bob Smith", "bob@example.com"));
            contactRepository.save(new Contact("Carol Williams", "carol@example.com"));
            contactRepository.save(new Contact("David Brown", "david@example.com"));
            contactRepository.save(new Contact("Eve Davis", "eve@example.com"));
        };
    }
}
