package com.bit235.wikiapp.config;

import com.bit235.wikiapp.model.Article;
import com.bit235.wikiapp.model.Category;
import com.bit235.wikiapp.repository.ArticleRepository;
import com.bit235.wikiapp.repository.CategoryRepository;
import com.bit235.wikiapp.service.AdminService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * Fills the in-memory H2 database on start-up so the marker has content to look
 * at without creating anything first. Passwords are stored as BCrypt hashes.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final AdminService adminService;
    private final CategoryRepository categoryRepository;
    private final ArticleRepository articleRepository;

    public DataSeeder(AdminService adminService, CategoryRepository categoryRepository,
                      ArticleRepository articleRepository) {
        this.adminService = adminService;
        this.categoryRepository = categoryRepository;
        this.articleRepository = articleRepository;
    }

    @Override
    public void run(String... args) {
        seedAdmins();
        seedContent();
    }

    private void seedAdmins() {
        // Main account used in the demonstration, same credentials as Part A
        adminService.create("mingyu", "123");
        // Test record asked for by the brief: username 1, password 1, stored as a hash
        adminService.create("1", "1");
    }

    private void seedContent() {
        if (categoryRepository.count() > 0) {
            return;
        }

        Category history = categoryRepository.save(new Category("History",
                "Events, people and places from the past."));
        Category science = categoryRepository.save(new Category("Science",
                "Living things, matter and the way the physical world behaves."));
        Category technology = categoryRepository.save(new Category("Technology",
                "Computing, software and the systems built on them."));
        Category arts = categoryRepository.save(new Category("Arts",
                "Books, film, music and visual work."));

        List<Article> articles = List.of(
                new Article("American Revolution",
                        "The American Revolution was an ideological and political revolution that occurred in "
                        + "British America between 1765 and 1791. The Americans in the Thirteen Colonies formed "
                        + "independent states that defeated the British in the American Revolutionary War, gaining "
                        + "independence from the British Crown and establishing the United States as the first "
                        + "nation-state founded on Enlightenment principles of liberal democracy.",
                        LocalDate.of(2023, 3, 20), history),
                new Article("Ants",
                        "Ants are eusocial insects of the family Formicidae and, along with the related wasps "
                        + "and bees, belong to the order Hymenoptera. Ants evolved from vespoid wasp ancestors in "
                        + "the Cretaceous period and diversified after the rise of flowering plants. More than "
                        + "13,800 of an estimated total of 22,000 species have been classified.",
                        LocalDate.of(2023, 4, 2), science),
                new Article("Object-oriented programming",
                        "Object-oriented programming (OOP) is a programming paradigm based on the concept of "
                        + "objects, which can contain data and code: data in the form of fields, and code in the "
                        + "form of procedures. A common way to think about it is that the data and the methods "
                        + "that use it live in the same class, and a class can be instantiated many times.",
                        LocalDate.of(2023, 5, 9), technology),
                new Article("Ada Lovelace",
                        "Ada Lovelace worked on Charles Babbage's Analytical Engine and wrote the notes that "
                        + "describe an algorithm for computing Bernoulli numbers. The notes are often treated as "
                        + "the first published program, and they include a remark that the engine could compose "
                        + "music if the relationships between sounds were worked out.",
                        LocalDate.of(2023, 6, 15), history),
                new Article("Photosynthesis",
                        "Photosynthesis is the process by which green plants, algae and some bacteria turn light "
                        + "energy into chemical energy. Carbon dioxide and water are converted into glucose and "
                        + "oxygen, and the oxygen released is what made an oxygen atmosphere possible.",
                        LocalDate.of(2023, 7, 1), science),
                new Article("Melbourne tram network",
                        "The Melbourne tram network is the largest urban tram network in the world, with more "
                        + "than 250 kilometres of track. The first lines opened in 1906 and the network has run "
                        + "continuously since then, which is why the older W-class trams still appear on some "
                        + "routes.",
                        LocalDate.of(2023, 8, 12), technology)
        );
        articleRepository.saveAll(articles);
    }
}
