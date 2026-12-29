package com.bit235.wikiapp.controller;

import com.bit235.wikiapp.model.Article;
import com.bit235.wikiapp.service.ArticleService;
import com.bit235.wikiapp.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * The article part of the admin console: list, create, edit and delete.
 * Every method assumes a logged in admin, because AdminInterceptor has already
 * redirected anyone else to /login.
 */
@Controller
@RequestMapping("/admin/articles")
public class AdminArticleController {

    private final ArticleService articleService;
    private final CategoryService categoryService;

    public AdminArticleController(ArticleService articleService, CategoryService categoryService) {
        this.articleService = articleService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("articles", articleService.findAll());
        return "admin/articles";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("formAction", "/admin/articles");
        return "admin/article-form";
    }

    @PostMapping
    public String create(@RequestParam String title,
                         @RequestParam String body,
                         @RequestParam(required = false) Long categoryId,
                         Model model,
                         RedirectAttributes redirect) {
        try {
            Article saved = articleService.create(title, body, categoryId);
            redirect.addFlashAttribute("message", "Article \"" + saved.getTitle() + "\" was created.");
            return "redirect:/admin/articles";
        } catch (IllegalArgumentException e) {
            // Send the message and what was typed back to the form
            model.addAttribute("error", e.getMessage());
            model.addAttribute("title", title);
            model.addAttribute("body", body);
            model.addAttribute("categoryId", categoryId);
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("formAction", "/admin/articles");
            return "admin/article-form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("article", articleService.findById(id));
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("formAction", "/admin/articles/" + id);
        return "admin/article-form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @RequestParam String title,
                         @RequestParam String body,
                         @RequestParam(required = false) Long categoryId,
                         Model model,
                         RedirectAttributes redirect) {
        try {
            Article saved = articleService.update(id, title, body, categoryId);
            redirect.addFlashAttribute("message", "Article \"" + saved.getTitle() + "\" was saved.");
            return "redirect:/admin/articles";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("article", articleService.findById(id));
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("formAction", "/admin/articles/" + id);
            return "admin/article-form";
        }
    }

    @GetMapping("/{id}/delete")
    public String deleteConfirm(@PathVariable Long id, Model model) {
        model.addAttribute("article", articleService.findById(id));
        return "admin/delete-article";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        Article article = articleService.findById(id);
        articleService.delete(id);
        redirect.addFlashAttribute("message", "Article \"" + article.getTitle() + "\" was deleted.");
        return "redirect:/admin/articles";
    }
}
