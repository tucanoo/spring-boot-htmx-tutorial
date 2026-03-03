package com.tucanoo.htmxtutorial.contact;

import io.github.wimdeblauwe.htmx.spring.boot.mvc.HxRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.View;
import org.springframework.web.servlet.view.FragmentsRendering;

/**
 * Controller demonstrating all major HTMX + Spring Boot patterns from the article.
 *
 * Each method is annotated with the article concept it demonstrates.
 * The same endpoint can serve both full-page requests (browser navigation) and
 * fragment requests (HTMX-triggered partial updates) using the @HxRequest annotation.
 */
@Controller
@RequestMapping("/contacts")
public class ContactController {

    private final ContactRepository contactRepository;

    public ContactController(ContactRepository contactRepository) {
        this.contactRepository = contactRepository;
    }

    // ========================================================================
    // ARTICLE CONCEPT: The Mental Model — Controllers Return HTML, Not JSON
    // ========================================================================

    /**
     * Full-page load — serves the complete page with layout for browser navigation.
     * This handles the initial page load when a user navigates to /contacts directly.
     */
    @GetMapping
    public String listContacts(Model model) {
        model.addAttribute("contacts", contactRepository.findAll());
        model.addAttribute("contactCount", contactRepository.count());
        model.addAttribute("contactForm", new ContactForm());
        return "contacts/list";
    }

    // ========================================================================
    // ARTICLE CONCEPT: Out-of-Band Swaps — The Killer Feature
    // ========================================================================

    /**
     * Deletes a contact and updates BOTH the table AND the contact count.
     *
     * FragmentsRendering lets the server return multiple HTML fragments in one
     * response. The primary fragment replaces the target, and additional fragments
     * with hx-swap-oob="true" are matched by their id to elements on the page
     * and swapped in place. One HTTP request, multiple DOM updates.
     */
    @HxRequest
    @DeleteMapping("/{id}")
    public View deleteContact(@PathVariable Long id, Model model) {
        contactRepository.deleteById(id);

        model.addAttribute("contactCount", contactRepository.count());

        // Only return the OOB count badge — the delete button's hx-swap="outerHTML"
        // replaces its <tr> with the (empty) primary content, removing the row.
        // The count badge has hx-swap-oob="true" in the template, so HTMX
        // swaps it into #contact-count wherever it appears on the page.
        // One request → row removed + count updated.
        return FragmentsRendering
                .fragment("contacts/list :: contactCount")
                .build();
    }

    // ========================================================================
    // ARTICLE CONCEPT: Error Handling — Return Error Fragments
    // ========================================================================

    /**
     * Creates a new contact with server-side validation.
     *
     * If validation fails, the form fragment is re-rendered with error messages.
     * This is where server-side rendering shines: the error handling is the same
     * code path as a full-page form submission. No API contract, no error-code
     * mapping on the client, no risk of frontend/backend falling out of sync.
     *
     * On success, returns the updated table AND count via OOB swap.
     */
    @HxRequest
    @PostMapping
    public Object createContact(@Valid ContactForm contactForm,
                                BindingResult bindingResult,
                                Model model,
                                HttpServletResponse response) {
        if (bindingResult.hasErrors()) {
            // Re-render the form with validation errors shown inline.
            // The form targets itself (#contact-form-section), so the table stays untouched.
            model.addAttribute("contactForm", contactForm);
            return "contacts/list :: contactForm";
        }

        // Save the new contact
        contactRepository.save(contactForm.toEntity());

        // Reset the form and update the count badge via OOB swap.
        // The HX-Trigger header tells the contact table to re-fetch its content.
        model.addAttribute("contactForm", new ContactForm());
        model.addAttribute("contactCount", contactRepository.count());

        response.setHeader("HX-Trigger", "contactsUpdated");

        return FragmentsRendering
                .fragment("contacts/list :: contactForm")
                .fragment("contacts/list :: contactCount")
                .build();
    }

    // ========================================================================
    // ARTICLE CONCEPT: Search Debouncing
    // ========================================================================

    /**
     * Live search endpoint for the debounced search input.
     *
     * The search input in the template uses:
     *   hx-trigger="keyup changed delay:300ms"
     *
     * - delay:300ms — waits 300ms after the last keyup before firing
     * - changed — only fires if the value actually changed (ignores arrow keys, Shift)
     *
     * This gives proper debouncing with zero client-side JavaScript.
     */
    @HxRequest
    @GetMapping("/search")
    public String searchContacts(@RequestParam(defaultValue = "") String q, Model model) {
        if (q.isBlank()) {
            model.addAttribute("contacts", contactRepository.findAll());
        } else {
            model.addAttribute("contacts", contactRepository.searchByName(q));
        }
        return "contacts/list :: contactTable";
    }

    // ========================================================================
    // ARTICLE CONCEPT: History and the Back Button (hx-push-url)
    // ========================================================================

    /**
     * View a single contact's details.
     *
     * The link in the template uses hx-push-url="true", which pushes the URL
     * /contacts/{id} onto the browser history stack. When the user clicks the
     * back button, HTMX restores the previous page from its cache or re-fetches it.
     */
    @GetMapping("/{id}")
    public String viewContact(@PathVariable Long id, Model model) {
        model.addAttribute("contact",
                contactRepository.findById(id).orElseThrow());
        model.addAttribute("contacts", contactRepository.findAll());
        model.addAttribute("contactCount", contactRepository.count());
        model.addAttribute("contactForm", new ContactForm());
        return "contacts/list";
    }

    /**
     * Fragment version of viewContact for HTMX requests.
     * Returns just the contact detail fragment.
     */
    @HxRequest
    @GetMapping("/{id}")
    public String viewContactFragment(@PathVariable Long id, Model model) {
        model.addAttribute("contact",
                contactRepository.findById(id).orElseThrow());
        return "contacts/list :: contactDetail";
    }
}
