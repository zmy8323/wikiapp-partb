package com.bit235.wikiapp;

import com.bit235.wikiapp.model.Category;
import com.bit235.wikiapp.service.CategoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Category rules: trimmed name, unique name, description limit. */
@SpringBootTest
@Transactional
class CategoryServiceTest {

    @Autowired
    private CategoryService categoryService;

    @Test
    void createTrimsTheNameAndKeepsDescription() {
        Category category = categoryService.create("  Sport  ", "  Games and results.  ");

        assertEquals("Sport", category.getName());
        assertEquals("Games and results.", category.getDescription());
    }

    @Test
    void duplicateNameIsRejectedIgnoringCase() {
        categoryService.create("Sport", "Games and results.");
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> categoryService.create("SPORT", "Another description."));
        assertEquals("A category called SPORT already exists.", error.getMessage());
    }

    @Test
    void tooShortOrTooLongNameIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> categoryService.create("A", ""));
        assertThrows(IllegalArgumentException.class, () -> categoryService.create("x".repeat(61), ""));
    }

    @Test
    void longDescriptionIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> categoryService.create("Sport", "x".repeat(301)));
    }
}
