package com.tucanoo.htmxtutorial.contact;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Form-backing object with Bean Validation constraints.
 *
 * When validation fails, the controller re-renders the form fragment with
 * error messages — demonstrating HTMX's server-side error handling pattern.
 * No client-side validation duplication needed.
 */
public class ContactForm {

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Must be a valid email address")
    private String email;

    public ContactForm() {}

    public ContactForm(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    /** Converts this form data into a Contact entity for persistence. */
    public Contact toEntity() {
        return new Contact(this.name, this.email);
    }
}
