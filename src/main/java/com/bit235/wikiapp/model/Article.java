package com.bit235.wikiapp.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;

/**
 * One wiki article. The body is stored in a TEXT column and is always rendered
 * with th:text, so anything typed into it is shown as text rather than HTML.
 */
@Entity
@Table(name = "articles")
public class Article {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String body;

    @Column(nullable = false)
    private LocalDate createdDate;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    protected Article() {
        // required by JPA
    }

    public Article(String title, String body, LocalDate createdDate, Category category) {
        this.title = title;
        this.body = body;
        this.createdDate = createdDate;
        this.category = category;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public LocalDate getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDate createdDate) {
        this.createdDate = createdDate;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    /**
     * First part of the body used on the home page and in the admin list.
     * Cut at a word boundary so the preview does not stop mid-word.
     */
    public String getPreview() {
        String text = body == null ? "" : body.strip();
        if (text.length() <= 140) {
            return text;
        }
        String cut = text.substring(0, 140);
        int lastSpace = cut.lastIndexOf(' ');
        if (lastSpace > 100) {
            cut = cut.substring(0, lastSpace);
        }
        return cut + "...";
    }
}
