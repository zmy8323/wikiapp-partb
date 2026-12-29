package com.bit235.wikiapp.repository;

import com.bit235.wikiapp.model.Article;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Reads and writes the articles table. */
public interface ArticleRepository extends JpaRepository<Article, Long> {

    /** Newest first, used by the articles page and the admin console. */
    List<Article> findAllByOrderByCreatedDateDescIdDesc();

    /** The six newest articles for the home page. */
    List<Article> findTop6ByOrderByCreatedDateDescIdDesc();

    /** Articles that belong to one category. */
    List<Article> findByCategoryIdOrderByCreatedDateDescIdDesc(Long categoryId);

    long countByCategoryId(Long categoryId);

    boolean existsByTitleIgnoreCase(String title);
}
