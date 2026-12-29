package com.bit235.wikiapp;

import com.bit235.wikiapp.model.Article;
import com.bit235.wikiapp.model.Category;
import com.bit235.wikiapp.service.ArticleService;
import com.bit235.wikiapp.service.CategoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Article rules: trimming, the length limits, duplicate titles and deletion.
 * @Transactional rolls each test back, so the seeded content is untouched.
 */
@SpringBootTest
@Transactional
class ArticleServiceTest {

    @Autowired
    private ArticleService articleService;

    @Autowired
    private CategoryService categoryService;

    private Long firstCategoryId() {
        return categoryService.findAll().get(0).getId();
    }

    @Test
    void createTrimsFieldsAndStampsTodaysDate() {
        Article article = articleService.create("  A new page  ",
                "  This text is long enough to pass the twenty character rule.  ", firstCategoryId());

        assertEquals("A new page", article.getTitle());
        assertEquals(LocalDate.now(), article.getCreatedDate());
        assertTrue(article.getBody().startsWith("This text"));
    }

    @Test
    void blankTitleIsRejected() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> articleService.create("   ", "This text is long enough to pass the rule.", firstCategoryId()));
        assertEquals("Title is required.", error.getMessage());
    }

    @Test
    void shortBodyIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> articleService.create("Short body", "too short", firstCategoryId()));
    }

    @Test
    void duplicateTitleIsRejected() {
        articleService.create("Unique title one", "This text is long enough to pass the rule.", firstCategoryId());
        assertThrows(IllegalArgumentException.class,
                () -> articleService.create("unique title ONE", "This text is long enough to pass the rule.", firstCategoryId()));
    }

    @Test
    void categoryIsRequired() {
        assertThrows(IllegalArgumentException.class,
                () -> articleService.create("No category", "This text is long enough to pass the rule.", null));
    }

    @Test
    void deleteRemovesTheArticle() {
        Article article = articleService.create("Page to remove",
                "This text is long enough to pass the rule.", firstCategoryId());
        Long before = (long) articleService.findAll().size();

        articleService.delete(article.getId());

        assertEquals(before - 1, articleService.findAll().size());
        assertFalse(articleService.findAll().stream().anyMatch(a -> a.getId().equals(article.getId())));
    }

    @Test
    void previewIsCutAtAboutOneHundredFortyCharacters() {
        Article article = articleService.create("Long page",
                "word ".repeat(60), firstCategoryId());

        assertTrue(article.getPreview().length() <= 143);
        assertTrue(article.getPreview().endsWith("..."));
    }
}
