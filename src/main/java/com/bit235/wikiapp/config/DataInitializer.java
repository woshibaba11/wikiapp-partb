package com.bit235.wikiapp.config;

import com.bit235.wikiapp.model.Admin;
import com.bit235.wikiapp.model.Article;
import com.bit235.wikiapp.model.Category;
import com.bit235.wikiapp.model.User;
import com.bit235.wikiapp.repository.AdminRepository;
import com.bit235.wikiapp.repository.ArticleRepository;
import com.bit235.wikiapp.repository.CategoryRepository;
import com.bit235.wikiapp.repository.UserRepository;
import com.bit235.wikiapp.service.PasswordHasher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Seeds the H2 database the first time the application starts.
 * Each block only runs when its table is empty, so restarts never duplicate data.
 *
 * <p>Seeded accounts:</p>
 * <ul>
 *   <li>Admin / admin123      - main administrator</li>
 *   <li>1 / 1                 - test record required by the assignment brief</li>
 *   <li>Daniel, Eric, Richard, Shupeng / admin123 - demo administrators</li>
 *   <li>Paul / paul1234       - registered community member</li>
 * </ul>
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    private final AdminRepository adminRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ArticleRepository articleRepository;
    private final PasswordHasher passwordHasher;

    public DataInitializer(AdminRepository adminRepository,
                           UserRepository userRepository,
                           CategoryRepository categoryRepository,
                           ArticleRepository articleRepository,
                           PasswordHasher passwordHasher) {
        this.adminRepository = adminRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.articleRepository = articleRepository;
        this.passwordHasher = passwordHasher;
    }

    @Override
    public void run(String... args) {
        seedAdministrators();
        seedMembers();
        seedCategoriesAndArticles();
    }

    private void seedAdministrators() {
        if (adminRepository.count() > 0) {
            return;
        }
        addAdmin("Admin", "admin123");
        // Test record requested by the brief: username "1", password "1" (stored hashed).
        addAdmin("1", "1");
        addAdmin("Daniel", "admin123");
        addAdmin("Eric", "admin123");
        addAdmin("Richard", "admin123");
        addAdmin("Shupeng", "admin123");
        logger.info("Seeded 6 administrator accounts (including the test account 1 / 1)");
    }

    private void addAdmin(String username, String rawPassword) {
        // Passwords are hashed exactly like accounts created through the web form.
        Admin admin = new Admin(null, username, passwordHasher.hash(rawPassword), "Admin", LocalDateTime.now());
        adminRepository.save(admin);
    }

    private void seedMembers() {
        if (userRepository.findAll().isEmpty()) {
            userRepository.save(new User(null, "Paul", passwordHasher.hash("paul1234"), LocalDateTime.now()));
            logger.info("Seeded 1 registered member (Paul / paul1234)");
        }
    }

    private void seedCategoriesAndArticles() {
        if (categoryRepository.count() > 0) {
            return;
        }
        Category community = addCategory("Community");
        Category programming = addCategory("Programming");
        Category technology = addCategory("Technology");

        LocalDateTime now = LocalDateTime.now();
        // Inserted oldest first so that "newest first" ordering shows:
        // Welcome to the community, Getting started with Java, A brief history of the web.
        addArticle("A brief history of the web",
                "The World Wide Web began as a way to share information between researchers. "
                        + "Today it connects people, ideas, and services around the globe.",
                technology, now.minusHours(2));
        addArticle("Getting started with Java",
                "Java is a general-purpose programming language built around readable code and a "
                        + "virtual machine that runs on many different platforms.",
                programming, now.minusHours(1));
        addArticle("Welcome to the community",
                "This wiki is a shared place for useful notes, guides, and ideas. "
                        + "Browse the categories or open an article to learn more.",
                community, now);
        logger.info("Seeded 3 categories and 3 starter articles");
    }

    private Category addCategory(String name) {
        Category category = new Category(null, name);
        category.setId(categoryRepository.save(category));
        return category;
    }

    private void addArticle(String title, String content, Category category, LocalDateTime createdAt) {
        articleRepository.save(new Article(null, title, content, category, createdAt));
    }
}