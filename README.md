# Wiki Application - BIT235 Assessment 2 Part B

**Student:** Zhuang Mingyu (S1580570)
**Unit:** BIT235 - Object Oriented Programming (Java OOP)
**Task:** Wiki Content Management and Admin Console

A Spring Boot + Thymeleaf wiki with public pages for articles and categories and an
admin console protected by a session. New accounts can be created from the sign-up
form at `/register`. Data is stored in an in-memory H2 database through Spring Data
JPA, and account passwords are stored as BCrypt hashes.

## Accounts

| Username | Password | Purpose |
| --- | --- | --- |
| `mingyu` | `123` | Main account used in the demonstration |
| `1` | `1` | Test record required by the brief, stored hashed like any other |

## Run

```
mvnw.cmd spring-boot:run        (Windows)
./mvnw spring-boot:run          (macOS / Linux)
```

Open http://127.0.0.1:8080. The H2 database is created in memory on start-up and
filled by `DataSeeder`, so no setup is needed and no database files are required.

Run the tests with:

```
mvnw.cmd test
```

## Pages

| URL | Access | What it shows |
| --- | --- | --- |
| `/home` | public | Six most recent articles with a preview and Read more link |
| `/articles` | public | All articles |
| `/articles/{id}` | public | One article: title, created date, category link, body |
| `/categories` | public | Categories with description and article count |
| `/categories/{id}` | public | Articles in that category |
| `/login` | public | Admin login form |
| `/register` | public | Sign-up form for a new account |
| `/admin/articles` | admin | All articles with Edit and Delete, Create buttons |
| `/admin/articles/new` | admin | Create article form |
| `/admin/articles/{id}/edit` | admin | Edit article form |
| `/admin/articles/{id}/delete` | admin | Delete confirmation page |
| `/admin/categories` | admin | Categories with article counts |
| `/admin/categories/new` | admin | Create category form |
| `/logout` | admin | Ends the session |

`AdminInterceptor` sends any `/admin` request without a session back to `/login`.

## Structure

```
src/main/java/com/bit235/wikiapp
├── WikiappApplication.java
├── config      WebConfig, AdminInterceptor, DataSeeder
├── controller  LoginController, RegisterController, HomeController,
│               ArticleController, AdminArticleController, AdminCategoryController
├── model       Admin, Category, Article
├── repository  AdminRepository, CategoryRepository, ArticleRepository
└── service     AdminService, ArticleService, CategoryService
src/main/resources
├── templates   fragments/layout.html, login, register, home, articles, article,
│               categories, category, admin/*, error
└── static      css/style.css, js/app.js, images/logo.png
```

## Notes

- Validation exists twice on purpose: HTML attributes plus `app.js` stop most bad
  input in the browser, and the service classes repeat the checks so the same
  rules hold for any request.
- Thymeleaf escapes every `${...}` by default, and article text is rendered with
  `th:text`, so stored markup is shown as text rather than executed.
- JPA repository methods are used instead of string SQL, which removes the usual
  route for SQL injection.

Written by the student with AI used as a development support tool, as permitted by
the assessment brief.
