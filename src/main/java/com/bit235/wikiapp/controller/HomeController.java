package com.bit235.wikiapp.controller;

import com.bit235.wikiapp.service.ArticleService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Public pages: home and the two list pages. */
@Controller
public class HomeController {

    private final ArticleService articleService;

    public HomeController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @GetMapping({"/", "/home"})
    public String home(Model model) {
        model.addAttribute("articles", articleService.findRecent());
        return "home";
    }

    @GetMapping("/articles")
    public String articles(Model model) {
        model.addAttribute("articles", articleService.findAll());
        return "articles";
    }
}
