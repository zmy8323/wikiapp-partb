package com.bit235.wikiapp.controller;

import com.bit235.wikiapp.model.Category;
import com.bit235.wikiapp.service.ArticleService;
import com.bit235.wikiapp.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The category part of the admin console: list and create. */
@Controller
@RequestMapping("/admin/categories")
public class AdminCategoryController {

    private final CategoryService categoryService;
    private final ArticleService articleService;

    public AdminCategoryController(CategoryService categoryService, ArticleService articleService) {
        this.categoryService = categoryService;
        this.articleService = articleService;
    }

    @GetMapping
    public String list(Model model) {
        List<Category> categories = categoryService.findAll();
        model.addAttribute("categories", categories);
        model.addAttribute("counts", countByCategory(categories));
        return "admin/categories";
    }

    @GetMapping("/new")
    public String newForm() {
        return "admin/category-form";
    }

    @PostMapping
    public String create(@RequestParam String name,
                         @RequestParam(required = false) String description,
                         Model model,
                         RedirectAttributes redirect) {
        try {
            Category saved = categoryService.create(name, description);
            redirect.addFlashAttribute("message", "Category \"" + saved.getName() + "\" was created.");
            return "redirect:/admin/categories";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("name", name);
            model.addAttribute("description", description);
            return "admin/category-form";
        }
    }

    /** Article count per category, used on the admin category list. */
    private Map<Long, Long> countByCategory(List<Category> categories) {
        Map<Long, Long> counts = new HashMap<>();
        for (Category category : categories) {
            counts.put(category.getId(), articleService.countInCategory(category.getId()));
        }
        return counts;
    }
}
