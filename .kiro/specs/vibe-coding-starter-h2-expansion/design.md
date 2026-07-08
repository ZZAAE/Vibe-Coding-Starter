# Design Document: Vibe Coding Starter — H2 확장

## Overview

1차 정적 구현에서 `HomeController`에 하드코딩되어 있던 AI 개발 도구 데이터를 H2 인메모리 데이터베이스로 이전하고, Spring Data JPA를 통해 조회한다. 신규 페이지로 상세 페이지(`/tools/{slug}`)와 비교 페이지(`/compare`)를 추가하며, 기존 VS Code Dark Theme 디자인을 유지한다.

변경 범위를 최소화하기 위해 Service → Repository → Entity의 전통적인 레이어 구조를 도입하되, REST API나 복잡한 비즈니스 로직 없이 순수 조회(Read-Only)만 구현한다.

---

## Architecture

```
Browser
  │
  ▼
[HomeController]  ─────────────────────────────▶ index.html
[ToolController]  ── /tools/{slug} ──▶ detail.html
                  ── /compare      ──▶ compare.html
        │
        ▼
[DevToolService]
        │
        ▼
[DevToolRepository]  (Spring Data JPA)
        │
        ▼
[H2 In-Memory DB]  ◀── data.sql (startup seed)
```

- **No REST API** — 모든 응답은 Thymeleaf 템플릿 렌더링
- **Read-Only** — INSERT는 `data.sql` 초기 데이터로만 처리, 런타임 쓰기 없음
- **Single Schema** — `dev_tool` 테이블 하나와 `dev_tool_features` 컬렉션 테이블

---

## Components and Interfaces

### 1. DevTool (Entity)

`com.example.vibecoding.entity.DevTool`

```java
@Entity
@Table(name = "dev_tool")
public class DevTool {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String slug;           // URL 식별자 (kiro, cursor, ...)

    private String name;           // 표시 이름
    private String iconText;       // 이모지 아이콘
    private String homepageUrl;    // 공식 홈페이지
    private String category;       // 카테고리 (IDE, CLI Tool, ...)

    @Column(length = 500)
    private String summary;        // 한 줄 요약

    @Column(length = 1000)
    private String howToUse;       // 사용법

    @Column(length = 1000)
    private String reasonToUse;    // 이럴 때 쓰세요

    @Column(length = 500)
    private String bestFor;        // 주요 대상 (비교 테이블용)

    @Column(length = 500)
    private String caution;        // 주의 사항

    @ElementCollection
    private List<String> features; // 주요 기능 목록
}
```

### 2. DevToolRepository

`com.example.vibecoding.repository.DevToolRepository`

```java
public interface DevToolRepository extends JpaRepository<DevTool, Long> {
    Optional<DevTool> findBySlug(String slug);
}
```

`findAll()` — `JpaRepository` 상속으로 자동 제공  
`findBySlug(String slug)` — slug 기반 단건 조회

### 3. DevToolService

`com.example.vibecoding.service.DevToolService`

```java
@Service
public class DevToolService {
    // getAllTools(): name 기준 오름차순 정렬
    public List<DevTool> getAllTools();

    // getToolBySlug(): 없으면 NoSuchElementException
    public DevTool getToolBySlug(String slug);
}
```

### 4. HomeController (수정)

- `@Autowired DevToolService` 주입
- `GET /` → `devToolService.getAllTools()` 호출 후 `model.addAttribute("tools", ...)`
- 기존 `buildTools()` 정적 메서드 및 내부 `DevTool` record 제거
- `buildWorkflow()`, `buildTips()` 정적 데이터는 유지

### 5. ToolController (신규)

`com.example.vibecoding.controller.ToolController`

```java
@Controller
public class ToolController {
    // GET /tools/{slug} → detail.html
    @GetMapping("/tools/{slug}")
    public String detail(@PathVariable String slug, Model model) { ... }

    // GET /compare → compare.html
    @GetMapping("/compare")
    public String compare(Model model) { ... }
}
```

- `detail`: `getToolBySlug(slug)` 호출. `NoSuchElementException` → `@ExceptionHandler`로 404 처리
- `compare`: `getAllTools()` 호출

### 6. Thymeleaf 템플릿

| 파일 | 용도 |
|------|------|
| `templates/index.html` | 메인 — 카드 그리드, DB 데이터, 상세 링크 추가 |
| `templates/detail.html` | 상세 — 단일 도구의 모든 필드 표시 |
| `templates/compare.html` | 비교 — 모든 도구 테이블 |
| `templates/fragments/header.html` | 수정 — `/`, `/compare` 링크 추가 |

---

## Data Models

### dev_tool 테이블

| 컬럼 | 타입 | 제약 |
|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT |
| slug | VARCHAR(255) | UNIQUE, NOT NULL |
| name | VARCHAR(255) | |
| icon_text | VARCHAR(50) | |
| homepage_url | VARCHAR(500) | |
| category | VARCHAR(100) | |
| summary | VARCHAR(500) | |
| how_to_use | VARCHAR(1000) | |
| reason_to_use | VARCHAR(1000) | |
| best_for | VARCHAR(500) | |
| caution | VARCHAR(500) | |

### dev_tool_features 테이블 (`@ElementCollection`)

| 컬럼 | 타입 |
|------|------|
| dev_tool_id | BIGINT (FK → dev_tool.id) |
| features | VARCHAR(255) |

### 초기 데이터 (5개 도구)

| slug | name | category |
|------|------|----------|
| kiro | Kiro | AI 에이전트 IDE |
| cursor | Cursor | AI 코드 에디터 |
| github-copilot | GitHub Copilot | AI 코드 보조 |
| claude-code | Claude Code | AI 터미널 에이전트 |
| windsurf | Windsurf | AI 흐름 에디터 |

---

## Error Handling

### 슬러그 미존재 (404)

`ToolController`에 `@ExceptionHandler(NoSuchElementException.class)` 메서드를 정의한다.

```java
@ExceptionHandler(NoSuchElementException.class)
@ResponseStatus(HttpStatus.NOT_FOUND)
public String handleNotFound(NoSuchElementException ex, Model model) {
    model.addAttribute("errorMessage", "요청한 도구를 찾을 수 없습니다.");
    return "detail"; // detail.html 내 오류 영역 표시
}
```

`detail.html`에 `th:if` 조건으로 정상/오류 분기:
- `tool`이 null인 경우 → 한국어 오류 메시지와 "← 목록으로" 링크 표시
- `tool`이 있는 경우 → 정상 상세 콘텐츠 표시

### 데이터베이스 미연결

H2 인메모리 DB는 애플리케이션 시작 시 자동 초기화되므로 런타임 연결 오류는 발생하지 않는다. `data.sql` 오류 시 Spring Boot가 시작 단계에서 예외를 던져 빠른 피드백을 제공한다.

---

## Testing Strategy

### 이 프로젝트는 Property-Based Testing이 적합하지 않음

- **UI 렌더링 중심 애플리케이션** — Thymeleaf 템플릿 렌더링 검증
- **간단한 CRUD (Read-Only)** — 복잡한 비즈니스 로직 없음
- **Spring Boot + H2 통합 테스트**로 충분

따라서 **Correctness Properties 섹션을 생략**하고 아래 테스트 전략을 따른다.

### Unit Tests

- `DevToolService.getAllTools()` → Repository Mock으로 검증
- `DevToolService.getToolBySlug()` → 존재하는 slug, 존재하지 않는 slug 케이스

### Integration Tests

- **Controller 통합 테스트** (`@WebMvcTest` or `@SpringBootTest`)
  - `GET /` → 200 OK, tools 목록 응답
  - `GET /tools/kiro` → 200 OK, tool 상세 응답
  - `GET /tools/invalid-slug` → 404 Not Found
  - `GET /compare` → 200 OK, tools 목록 응답

- **H2 + JPA 통합 테스트**
  - `data.sql` 실행 후 5개 레코드 존재 확인
  - `findBySlug("kiro")` → 정상 조회
  - `findAll()` → 5개 반환, 이름 순 정렬 확인

### 수동 검증 (Manual QA)

- 브라우저에서 `/` 접근 → 5개 카드 표시
- 각 카드 클릭 → `/tools/{slug}` 상세 페이지 이동
- "비교 보기" 링크 → `/compare` 테이블 표시
- 모바일 뷰포트에서 반응형 확인

---

## Design Decisions

### 왜 Service 계층을 추가했는가?

1차에서는 Controller에 정적 데이터를 하드코딩했지만, 2차에서는 DB 조회가 필요하므로 Repository를 직접 Controller에 주입하는 것보다 Service를 통해 추상화하는 것이 관례적이고 확장성이 좋다. 단, 비즈니스 로직 없이 단순 위임만 수행한다.

### 왜 `@ElementCollection`을 사용하는가?

`features` 필드는 단순 문자열 리스트로, 별도 엔티티를 만들 필요가 없다. `@ElementCollection`은 JPA가 자동으로 조인 테이블(`dev_tool_features`)을 생성하여 관리해주므로 코드가 간결하다.

### 왜 REST API를 제공하지 않는가?

요구사항에서 명시적으로 제외되었으며, Thymeleaf 서버 렌더링만으로 충분하다. 추후 필요 시 `@RestController` 추가로 확장 가능하다.

### 왜 H2 Console을 활성화하는가?

개발 중 DB 상태를 직접 확인하기 위해 `/h2-console` 엔드포인트를 활성화한다. 프로덕션 배포 시에는 비활성화해야 한다.

---

## 구현 순서 요약

1. `build.gradle` — JPA, H2 의존성 추가
2. `application.properties` — H2, JPA 설정
3. `DevTool` Entity 생성
4. `DevToolRepository` 생성
5. `DevToolService` 생성
6. `data.sql` — 5개 도구 INSERT
7. `HomeController` — DB 조회로 변경
8. `ToolController` + `detail.html` — 상세 페이지
9. `compare.html` — 비교 페이지
10. `style.css` — 상세/비교 페이지 스타일 추가
11. `header.html` — 비교 페이지 링크 추가
12. 실행 확인 체크포인트
