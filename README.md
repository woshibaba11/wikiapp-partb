# MP Wiki — BIT235 Assessment 2 Part B

**Student:** Weisheng He (S1580664)
**Course:** BIT 235 Object Oriented Programming (Java OOP)
**Project:** Wiki Content Management and Admin Console (Spring Boot MVC + Thymeleaf)

MP Wiki extends the Part A login system into a small wiki-style web application.
Guests can read articles and categories, signed-in members get a personal home page,
and administrators can manage articles (full CRUD), categories and administrator accounts.

---

## 1. How to run

Requirements: **Java 21** (the project was built with Spring Boot 4.0.9 + Maven).

```powershell
# Windows (from the project root, the folder that contains mvnw.cmd)
.\mvnw.cmd spring-boot:run
```

```bash
# macOS / Linux
./mvnw spring-boot:run
```

Then open <http://localhost:8080> in a browser.

The application uses an embedded **H2 file database** at `./data/wiki.mv.db`.
The file and the starter data are created automatically on the first start,
so the marker/lecturer does not need to install MySQL or run any SQL script.

> If you prefer an IDE: open this folder in VS Code, open the integrated terminal and run
> `.\mvnw.cmd spring-boot:run`. The Spring Boot Dashboard extension can also start `WikiappApplication`.

### Seeded accounts

| Username | Password | Role | Purpose |
|---|---|---|---|
| `Admin` | `admin123` | Administrator | Main admin account |
| `1` | `1` | Administrator | Test record required by the assignment brief (password stored as a hash) |
| `Daniel`, `Eric`, `Richard`, `Shupeng` | `admin123` | Administrator | Demo administrators for the Manage accounts page |
| `Paul` | `paul1234` | Member | Demo registered member (read-only access to admin pages) |

New members can also register themselves at `/register`; new administrators can be added at
`/admin/register` after signing in.

---

## 2. Features

### Public pages
- **Login page** (`/login`) with username, password, "Remember me" and a link to register.
- **Register page** (`/register`) — creates a community member account.
- **Home** (`/home`) — greeting card and a preview of the three most recent articles
  (category, title, first ~140 characters, "Read more" link).
- **Articles** (`/articles`) — searchable list of all articles with category filter pills.
- **Single article** (`/articles/{id}`) — title, created date, category link and full content.
- **Categories** (`/categories`) — grid of categories.
- **Single category** (`/categories/{name}`) — all articles in that category.

### Admin console (only for signed-in administrators)
- **Dashboard** (`/admin`) — table of all articles with **Edit / Delete** actions and shortcuts to
  create/delete articles and categories, manage users and add admins.
- **Create article** (`/admin/articles/new`) — title, category (existing or new), content.
- **Edit article** (`/admin/articles/{id}/edit`).
- **Delete articles** (`/admin/articles/delete`) → **confirmation page**
  (`/admin/articles/{id}/delete`) → `POST` delete.
- **Create category** (`/admin/categories/new`) and **Delete categories** (`/admin/categories/delete`
  — a category that still contains articles cannot be deleted).
- **Manage accounts** (`/admin/users`) — lists administrators and registered members;
  the current account cannot delete itself.
- **Add Admin** (`/admin/register`) and **Delete account confirmation** (`/admin/users/{username}/delete`).

### Security and validation
- **Password hashing:** PBKDF2-HMAC-SHA256 with a random 16-byte salt per password (120,000 iterations).
  Passwords are never stored or compared as plain text.
- **Sessions:** after login the username and role are stored in the HTTP session;
  `AdminAuthInterceptor` checks `/admin` and `/admin/**` on every request.
  Guests are redirected to `/login`, signed-in members to `/forbidden`.
- **SQL injection:** every SQL statement uses `?` placeholders via `JdbcTemplate`.
- **XSS:** all user content is rendered with Thymeleaf `th:text`, which HTML-escapes the output.
- **HTML validation:** `required`, `minlength`, `maxlength`, `pattern` on all forms.
- **JavaScript validation:** `static/js/app.js` checks password confirmation, article fields,
  the "new category" field and shows confirmation dialogs before saving/deleting.
- **Server-side validation:** the Service layer validates everything again (blank fields, lengths,
  duplicates, unknown categories, deleting a category in use, deleting the current admin, ...).

### JUnit tests
`src/test/java/com/bit235/wikiapp/service` contains 31 tests:

| Test class | What it covers |
|---|---|
| `PasswordHasherTest` | Hashing, salting, matching, malformed stored hashes |
| `AuthServiceTest` | Login validation, test record `1/1`, roles, hashed storage, registration rules |
| `ArticleServiceTest` | Article creation/update/delete, validation, search, excerpt length |
| `CategoryServiceTest` | Category creation, duplicate names, protected delete, article counts |
| `AdminServiceTest` | Admin/member listing, delete rules (current account protected) |

Run them with:

```powershell
.\mvnw.cmd test
```

---

## 3. Architecture (MVC layering)

```
src/main/java/com/bit235/wikiapp
├── WikiappApplication.java        Spring Boot entry point
├── config
│   ├── AdminAuthInterceptor.java  session check for /admin/**
│   ├── WebConfig.java             registers the interceptor
│   ├── GlobalModelAttributes.java adds currentUser / isAdmin to every view
│   └── DataInitializer.java       seeds H2 on first start
├── controller
│   ├── HomeController.java        /, /home, /forbidden
│   ├── LoginController.java       /login, /logout
│   ├── RegistrationController.java /register
│   ├── ArticleController.java     /articles, /articles/{id}
│   ├── CategoryController.java    /categories, /categories/{name}
│   └── AdminController.java       /admin/** (CRUD + account management)
├── model
│   ├── Admin.java  User.java  Category.java  Article.java
├── repository
│   ├── AdminRepository.java  UserRepository.java
│   ├── CategoryRepository.java  ArticleRepository.java
├── service
│   ├── PasswordHasher.java  AuthService.java  AdminService.java
│   ├── ArticleService.java  CategoryService.java
```

Request flow example (create article):
`article-form.html` → `AdminController.createArticle()` → `ArticleService.createArticle()`
→ `CategoryService` (resolve/create category) → `ArticleRepository.save()` (JdbcTemplate + H2)
→ redirect to `/admin`.

Templates live in `src/main/resources/templates` (Thymeleaf fragments for `<head>`, navigation,
flash messages and footer in `fragments.html`), static resources in
`src/main/resources/static/{css,js,images}`.

### Database schema

```
admins     (id PK, username UNIQUE, password_hash, role, created_at)
users      (id PK, username UNIQUE, password_hash, created_at)
categories (id PK, name UNIQUE)
articles   (id PK, title, content, category_id FK -> categories(id), created_at)
```

One category contains many articles; each article belongs to exactly one category.
Schema is in `src/main/resources/schema.sql` and runs automatically.

---

## 4. Routes summary

| Method | URL | Access | Description |
|---|---|---|---|
| GET | `/` | Guest | Redirect to `/login` (or `/home` when signed in) |
| GET/POST | `/login` | Guest | Login form / check password hash |
| GET | `/logout` | Signed in | Invalidate session |
| GET/POST | `/register` | Guest | Register a member account |
| GET | `/home` | Public | Home page + recent article previews |
| GET | `/articles` | Public | All articles (search `q=`) |
| GET | `/articles/{id}` | Public | Single article |
| GET | `/categories` | Public | All categories |
| GET | `/categories/{name}` | Public | Articles in one category |
| GET | `/admin` | Admin | Manage articles dashboard |
| GET/POST | `/admin/articles/new`, `/admin/articles` | Admin | Create article |
| GET/POST | `/admin/articles/{id}/edit`, `/admin/articles/{id}` | Admin | Update article |
| GET | `/admin/articles/delete` | Admin | Delete list |
| GET/POST | `/admin/articles/{id}/delete` | Admin | Confirm + delete article |
| GET/POST | `/admin/categories/new`, `/admin/categories` | Admin | Create category |
| GET | `/admin/categories/delete` | Admin | Delete categories list |
| POST | `/admin/categories/{id}/delete` | Admin | Delete empty category |
| GET | `/admin/users` | Admin | Manage accounts |
| GET/POST | `/admin/register` | Admin | Add administrator |
| GET/POST | `/admin/users/{username}/delete` | Admin | Confirm + delete account |

---

Web Master: **Weisheng He** (S1580664)