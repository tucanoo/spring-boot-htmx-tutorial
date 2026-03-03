package com.tucanoo.htmxtutorial.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Registers simple view controllers that don't need a dedicated @Controller class.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        // Maps GET /login to the login.html template.
        // Spring Security handles the POST /login form submission automatically.
        registry.addViewController("/login").setViewName("login");

        // Redirect root to contacts page
        registry.addRedirectViewController("/", "/contacts");
    }
}
