# Requirements Document

## Introduction

"Vibe Coding Starter" 1차 정적 홈페이지를 H2 Database 기반의 조회형 웹사이트로 확장한다.
기존에 HomeController에 하드코딩되어 있던 AI 개발 도구 데이터를 H2 DB로 이동하고,
각 도구의 상세 페이지와 비교 페이지를 추가하여 한국인 개발자에게 더 풍부한 정보를 제공한다.

## Glossary

- **Homepage**: 메인 페이지 (URL: `/`). 모든 개발 도구를 카드 형태로 나열한다.
- **DevTool**: AI 개발 도구 엔티티. H2 DB에 저장된 단일 도구의 모든 정보를 담는다.
- **DevToolRepository**: DevTool 엔티티의 Spring Data JPA 레포지토리 인터페이스.
- **DevToolService**: DevTool 데이터 조회 로직을 담당하는 서비스 클래스.
- **HomeController**: 메인 페이지(`/`)를 반환하는 컨트롤러.
- **ToolController**: 상세 페이지(`/tools/{slug}`)와 비교 페이지(`/compare`)를 반환하는 컨트롤러.
- **DetailPage**: 개별 개발 도구의 상세 정보를 표시하는 페이지 (URL: `/tools/{slug}`).
- **ComparePage**: 모든 개발 도구를 표 형태로 비교하는 페이지 (URL: `/compare`).
- **Slug**: 개발 도구의 URL-friendly 고유 식별자 (예: `kiro`, `cursor`, `github-copilot`).
- **data.sql**: 애플리케이션 시작 시 H2 DB에 초기 데이터를 삽입하는 SQL 파일.
- **System**: 본 Spring Boot + Thymeleaf 웹 애플리케이션 전체.

---

## Requirements

### Requirement 1: 의존성 및 데이터베이스 설정

**User Story:** As a developer, I want to configure H2 and Spring Data JPA dependencies, so that the application can persist and query DevTool data from an in-memory database.

#### Acceptance Criteria

1. THE System SHALL include `spring-boot-starter-data-jpa` and `com.h2database:h2` dependencies in `build.gradle`.
2. THE System SHALL configure H2 as an in-memory database via `application.properties` with `spring.datasource.url=jdbc:h2:mem:vibecoding`.
3. THE System SHALL enable the H2 console at `/h2-console` for local development via `spring.h2.console.enabled=true`.
4. THE System SHALL set `spring.jpa.hibernate.ddl-auto=create-drop` so the schema is created from entity definitions on startup and dropped on shutdown.
5. THE System SHALL set `spring.sql.init.mode=always` so `data.sql` is executed on every startup.

---

### Requirement 2: DevTool 엔티티 생성

**User Story:** As a developer, I want a DevTool JPA entity with all required fields, so that AI development tool data can be stored and retrieved from the database.

#### Acceptance Criteria

1. THE System SHALL define a `DevTool` class annotated with `@Entity` and `@Table(name = "dev_tool")`.
2. THE DevTool entity SHALL have a `Long id` field annotated with `@Id` and `@GeneratedValue(strategy = GenerationType.IDENTITY)`.
3. THE DevTool entity SHALL have the following `String` fields: `name`, `slug`, `iconText`, `homepageUrl`, `category`.
4. THE DevTool entity SHALL have `summary` annotated with `@Column(length = 500)`, `howToUse` annotated with `@Column(length = 1000)`, `reasonToUse` annotated with `@Column(length = 1000)`, `bestFor` annotated with `@Column(length = 500)`, and `caution` annotated with `@Column(length = 500)`.
5. THE DevTool entity SHALL have a `List<String> features` field annotated with `@ElementCollection` for storing multiple feature descriptions.
6. THE DevTool entity SHALL have `slug` annotated with `@Column(unique = true, nullable = false)` to enforce uniqueness.

---

### Requirement 3: DevToolRepository 생성

**User Story:** As a developer, I want a Spring Data JPA repository for DevTool, so that I can query tools by slug and retrieve all tools without writing SQL manually.

#### Acceptance Criteria

1. THE System SHALL define a `DevToolRepository` interface extending `JpaRepository<DevTool, Long>`.
2. THE DevToolRepository SHALL declare a method `Optional<DevTool> findBySlug(String slug)` for slug-based lookup.
3. THE DevToolRepository SHALL inherit `findAll()` from `JpaRepository` for retrieving all tools.

---

### Requirement 4: DevToolService 생성

**User Story:** As a developer, I want a service layer that wraps DevToolRepository calls, so that controllers remain thin and business logic is isolated.

#### Acceptance Criteria

1. THE System SHALL define a `DevToolService` class annotated with `@Service`.
2. THE DevToolService SHALL expose a `List<DevTool> getAllTools()` method that returns all DevTool records ordered by `name` ascending.
3. THE DevToolService SHALL expose a `DevTool getToolBySlug(String slug)` method that returns the matching DevTool or throws a `NoSuchElementException` when no match is found.
4. WHEN `getToolBySlug` is called with a slug that does not exist in the database, THE DevToolService SHALL throw `NoSuchElementException` with a descriptive message.

---

### Requirement 5: 초기 데이터 삽입 (data.sql)

**User Story:** As a developer, I want seed data for 5 AI tools inserted on startup, so that the application is immediately usable without manual data entry.

#### Acceptance Criteria

1. THE System SHALL provide a `src/main/resources/data.sql` file containing `INSERT` statements for the following 5 tools: Kiro (slug: `kiro`), Cursor (slug: `cursor`), GitHub Copilot (slug: `github-copilot`), Claude Code (slug: `claude-code`), Windsurf (slug: `windsurf`).
2. WHEN the application starts, THE System SHALL execute `data.sql` and populate the `dev_tool` table with all 5 records.
3. THE data.sql content SHALL be written in Korean for all descriptive fields (`summary`, `howToUse`, `reasonToUse`, `bestFor`, `caution`).
4. IF the `dev_tool` table already contains data on startup, THE System SHALL NOT insert duplicate records (handled by `create-drop` DDL strategy clearing the table on each restart).

---

### Requirement 6: 메인 페이지 - H2 데이터 조회

**User Story:** As a Korean developer visiting the site, I want the main page to display all AI development tools from the database in card format, so that I can quickly browse available tools.

#### Acceptance Criteria

1. WHEN a user requests `GET /`, THE HomeController SHALL call `DevToolService.getAllTools()` and add the result to the Spring MVC `Model` under the key `tools`.
2. THE System SHALL render `index.html` using Thymeleaf and iterate over the `tools` attribute with `th:each` to display each DevTool as a card.
3. WHEN the database contains 5 tools, THE System SHALL display exactly 5 cards on the main page.
4. THE System SHALL display the following fields per card: `iconText`, `name`, `summary`, and a link to `/tools/{slug}`.
5. THE System SHALL include a "비교 보기" link in the main page navigation pointing to `/compare`.

---

### Requirement 7: 상세 페이지

**User Story:** As a Korean developer, I want to view detailed information about a specific AI tool on its own page, so that I can understand features, usage, and reasons to adopt it.

#### Acceptance Criteria

1. WHEN a user requests `GET /tools/{slug}`, THE ToolController SHALL call `DevToolService.getToolBySlug(slug)` and add the result to the Model under the key `tool`.
2. THE ToolController SHALL render `detail.html` with the resolved `DevTool` object.
3. THE System SHALL display the following fields on the detail page: `name`, `iconText`, `category`, `summary`, `features` (as a list), `howToUse`, `reasonToUse`, `bestFor`, `caution`, and `homepageUrl` as an external link.
4. IF a user requests `/tools/{slug}` with a slug that does not exist, THE ToolController SHALL return HTTP 404 and render a user-friendly error message in Korean.
5. THE detail page SHALL include a "← 목록으로" link pointing back to `/`.

---

### Requirement 8: 비교 페이지

**User Story:** As a Korean developer, I want to compare all AI tools side-by-side in a table, so that I can quickly evaluate which tool suits my needs.

#### Acceptance Criteria

1. WHEN a user requests `GET /compare`, THE ToolController SHALL call `DevToolService.getAllTools()` and add the result to the Model under the key `tools`.
2. THE ToolController SHALL render `compare.html`.
3. THE compare page SHALL display a table where each row represents one tool and columns are: 도구 이름, 카테고리, 한 줄 요약, 주요 대상, 주의 사항, 공식 홈페이지 링크.
4. THE compare page SHALL include a "← 목록으로" link pointing back to `/`.

---

### Requirement 9: 내비게이션 업데이트

**User Story:** As a user, I want consistent navigation across all pages, so that I can easily move between the main page, detail page, and compare page.

#### Acceptance Criteria

1. THE `header.html` fragment SHALL include a navigation link to `/compare` labeled "비교 보기".
2. THE `header.html` fragment SHALL include a navigation link to `/` labeled "홈".
3. WHEN the header fragment is included in `index.html`, `detail.html`, and `compare.html`, THE System SHALL render the navigation consistently on all three pages.

---

### Requirement 10: 디자인 일관성

**User Story:** As a user, I want all pages to share the same VS Code Dark Theme design, so that the site feels cohesive and professional.

#### Acceptance Criteria

1. THE `style.css` SHALL retain the existing CSS variables: `--bg`, `--surface`, `--accent`, `--text`, `--border`, `--muted`.
2. THE `detail.html` page SHALL apply the existing card UI style for the tool information sections.
3. THE `compare.html` page SHALL apply a dark-themed table style using the existing CSS variables.
4. WHILE a user views the site on a mobile device with viewport width less than 768px, THE System SHALL display the compare table with horizontal scroll to preserve readability.
5. THE System SHALL apply responsive CSS so all three pages are readable on both desktop and mobile viewports.
