package com.bit235.wikiapp.service;

import com.bit235.wikiapp.model.Article;
import com.bit235.wikiapp.model.Category;
import com.bit235.wikiapp.repository.ArticleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Article rules and data access. Controllers never call the repository directly,
 * which keeps validation in one place: the browser form and the unit tests hit
 * exactly the same code.
 */
@Service
public class ArticleService {

    private static final int TITLE_MIN = 3;
    private static final int TITLE_MAX = 120;
    private static final int BODY_MIN = 20;

    private final ArticleRepository articleRepository;
    private final CategoryService categoryService;

    public ArticleService(ArticleRepository articleRepository, CategoryService categoryService) {
        this.articleRepository = articleRepository;
        this.categoryService = categoryService;
    }

    public List<Article> findAll() {
        return articleRepository.findAllByOrderByCreatedDateDescIdDesc();
    }

    public List<Article> findRecent() {
        return articleRepository.findTop6ByOrderByCreatedDateDescIdDesc();
    }

    public List<Article> findByCategory(Long categoryId) {
        return articleRepository.findByCategoryIdOrderByCreatedDateDescIdDesc(categoryId);
    }

    public long countInCategory(Long categoryId) {
        return articleRepository.countByCategoryId(categoryId);
    }

    public Article findById(Long id) {
        return articleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No article with id " + id));
    }

    /**
     * Validates the submitted fields and saves a new article.
     *
     * @throws IllegalArgumentException with a readable message for the form
     */
    @Transactional
    public Article create(String title, String body, Long categoryId) {
        String cleanTitle = title == null ? "" : title.trim();
        String cleanBody = body == null ? "" : body.trim();

        if (cleanTitle.isEmpty()) {
            throw new IllegalArgumentException("Title is required.");
        }
        if (cleanTitle.length() < TITLE_MIN || cleanTitle.length() > TITLE_MAX) {
            throw new IllegalArgumentException(
                    "Title must be between " + TITLE_MIN + " and " + TITLE_MAX + " characters.");
        }
        if (cleanBody.isEmpty()) {
            throw new IllegalArgumentException("Article text is required.");
        }
        if (cleanBody.length() < BODY_MIN) {
            throw new IllegalArgumentException("Article text must be at least " + BODY_MIN + " characters.");
        }
        if (categoryId == null) {
            throw new IllegalArgumentException("Choose a category.");
        }
        if (articleRepository.existsByTitleIgnoreCase(cleanTitle)) {
            throw new IllegalArgumentException("An article with that title already exists.");
        }

        Category category = categoryService.findById(categoryId);
        return articleRepository.save(new Article(cleanTitle, cleanBody, LocalDate.now(), category));
    }

    /** Replaces the editable fields of an existing article. */
    @Transactional
    public Article update(Long id, String title, String body, Long categoryId) {
        Article article = findById(id);
        String cleanTitle = title == null ? "" : title.trim();
        String cleanBody = body == null ? "" : body.trim();

        if (cleanTitle.isEmpty() || cleanBody.isEmpty()) {
            throw new IllegalArgumentException("Title and article text are both required.");
        }
        if (cleanTitle.length() > TITLE_MAX) {
            throw new IllegalArgumentException("Title must be 120 characters or fewer.");
        }
        if (articleRepository.existsByTitleIgnoreCase(cleanTitle) && !article.getTitle().equalsIgnoreCase(cleanTitle)) {
            throw new IllegalArgumentException("An article with that title already exists.");
        }

        article.setTitle(cleanTitle);
        article.setBody(cleanBody);
        article.setCategory(categoryService.findById(categoryId));
        return articleRepository.save(article);
    }

    @Transactional
    public void delete(Long id) {
        articleRepository.delete(findById(id));
    }
}
