package com.tucanoo.htmxtutorial.contact;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Spring Data JPA repository for Contact entities.
 * The searchByName method supports the live search / debouncing demo.
 */
public interface ContactRepository extends JpaRepository<Contact, Long> {

    /**
     * Case-insensitive search by name.
     * Used by the HTMX search input with debouncing (delay:300ms).
     */
    @Query("SELECT c FROM Contact c WHERE LOWER(c.name) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Contact> searchByName(@Param("query") String query);
}
