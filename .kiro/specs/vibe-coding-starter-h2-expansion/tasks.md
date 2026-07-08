# Implementation Plan: Vibe Coding Starter — H2 확장

## Overview

1차 정적 구현을 H2 인메모리 DB 기반으로 전환하고, 상세 페이지(`/tools/{slug}`)와 비교 페이지(`/compare`)를 추가한다. 각 태스크는 독립적으로 검증 가능한 작은 단위로 나눴으며, 이전 태스크가 완료된 상태에서 다음 태스크를 진행한다.

---

## Tasks

- [x] 1. build.gradle에 H2와 JPA 의존성 추가
  - `build.gradle`의 `dependencies` 블록에 아래 두 줄을 추가한다
  - `implementation 'org.springframework.boot:spring-boot-starter-data-jpa'`
  - `runtimeOnly 'com.h2database:h2'`
  - 기존 `testImplementation` 항목들은 그대로 유지한다
  - _Requirements: 1.1_

- [x] 2. application.properties에 H2/JPA 설정 추가
  - 기존 `application.properties`에 아래 설정을 추가한다
  - `spring.datasource.url=jdbc:h2:mem:vibecoding`
  - `spring.datasource.driver-class-name=org.h2.Driver`
  - `spring.datasource.username=sa`
  - `spring.datasource.password=`
  - `spring.jpa.hibernate.ddl-auto=create-drop`
  - `spring.jpa.show-sql=true`
  - `spring.h2.console.enabled=true`
  - `spring.sql.init.mode=always`
  - _Requirements: 1.2, 1.3, 1.4, 1.5_

- [ ] 3. DevTool Entity 생성
  - `src/main/java/com/example/vibecoding/entity/DevTool.java` 파일을 신규 생성한다
  - `@Entity`, `@Table(name = "dev_tool")` 어노테이션을 클래스에 적용한다
  - `Long id` 필드: `@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)`
  - `String` 단순 필드: `slug` (`@Column(unique = true, nullable = false)`), `name`, `iconText`, `homepageUrl`, `category`
  - `String` 길이 제한 필드: `summary` (500), `howToUse` (1000), `reasonToUse` (1000), `bestFor` (500), `caution` (500)
  - `List<String> features` 필드: `@ElementCollection` 어노테이션 적용
  - Lombok 없이 기본 생성자, getter/setter를 직접 작성하거나 IDE 자동 생성을 사용한다
  - _Requirements: 2.1, 2.2, 2.3, 2.4, 2.5, 2.6_

- [ ] 4. DevToolRepository 생성
  - `src/main/java/com/example/vibecoding/repository/DevToolRepository.java` 파일을 신규 생성한다
  - `JpaRepository<DevTool, Long>`를 extends하는 인터페이스로 정의한다
  - `Optional<DevTool> findBySlug(String slug)` 메서드 선언 추가
  - _Requirements: 3.1, 3.2, 3.3_

- [ ] 5. DevToolService 생성
  - `src/main/java/com/example/vibecoding/service/DevToolService.java` 파일을 신규 생성한다
  - `@Service` 어노테이션 적용
  - `DevToolRepository`를 `@Autowired`로 주입한다
  - `public List<DevTool> getAllTools()` 메서드 작성:
    - `repository.findAll()` 호출 후 `name` 기준 오름차순 정렬
    - `Comparator.comparing(DevTool::getName)` 사용
  - `public DevTool getToolBySlug(String slug)` 메서드 작성:
    - `repository.findBySlug(slug)` 호출
    - `.orElseThrow(() -> new NoSuchElementException("도구를 찾을 수 없습니다: " + slug))` 체이닝
  - _Requirements: 4.1, 4.2, 4.3, 4.4_

- [ ] 6. data.sql 초기 데이터 작성 (5개 도구, 한국어 설명)
  - `src/main/resources/data.sql` 파일을 신규 생성한다
  - 아래 5개 도구를 `INSERT` 문으로 작성한다 (모든 한국어 설명 포함):
    - `kiro` (Kiro, AI 에이전트 IDE)
    - `cursor` (Cursor, AI 코드 에디터)
    - `github-copilot` (GitHub Copilot, AI 코드 보조)
    - `claude-code` (Claude Code, AI 터미널 에이전트)
    - `windsurf` (Windsurf, AI 흐름 에디터)
  - 각 레코드에 대한 `INSERT INTO dev_tool (...) VALUES (...);` 형식
  - `features`는 별도 `INSERT INTO dev_tool_features (dev_tool_id, features) VALUES (...);` 형식으로 작성 (3~4개씩)
  - _Requirements: 5.1, 5.2, 5.3, 5.4_

- [ ] 7. HomeController 수정 (DB 조회 사용)
  - `HomeController`에서 기존 내부 `DevTool` record 타입과 `buildTools()` 메서드를 삭제한다
  - `DevToolService`를 `@Autowired`로 주입한다
  - `@GetMapping("/")` 메서드에서:
    - `List<DevTool> tools = devToolService.getAllTools();`로 DB 조회
    - `model.addAttribute("tools", tools);` 추가
  - `buildWorkflow()`, `buildTips()`는 그대로 유지
  - _Requirements: 6.1, 6.2, 6.3, 6.4, 6.5_

- [ ] 8. index.html 수정 (DB 데이터 사용, 상세 링크 추가)
  - `index.html`에서 기존 `${tool.icon}` → `${tool.iconText}` 변경
  - `${tool.summary}` → `${tool.summary}` (동일, 확인)
  - 각 tool-card 하단에 `<a th:href="@{/tools/{slug}(slug=${tool.slug})}" class="detail-link">자세히 보기 →</a>` 추가
  - `.detail-link` 스타일은 기존 `.tool-link`와 유사하게 CSS에서 정의
  - _Requirements: 6.2, 6.3, 6.4, 6.5_

- [ ] 9. ToolController 생성 + detail.html 작성
  - `src/main/java/com/example/vibecoding/controller/ToolController.java` 파일을 신규 생성한다
  - `@Controller` 어노테이션 적용
  - `DevToolService` 주입
  - `@GetMapping("/tools/{slug}")` 메서드 작성:
    - `DevTool tool = devToolService.getToolBySlug(slug);`
    - `model.addAttribute("tool", tool);`
    - `return "detail";`
  - `@ExceptionHandler(NoSuchElementException.class)` 메서드 작성:
    - `@ResponseStatus(HttpStatus.NOT_FOUND)` 설정
    - `model.addAttribute("errorMessage", "요청한 도구를 찾을 수 없습니다.");`
    - `return "detail";` (detail.html에서 오류 분기 처리)
  - `src/main/resources/templates/detail.html` 신규 생성:
    - `th:if="${tool != null}"` 조건으로 정상 콘텐츠 표시
    - `th:if="${errorMessage != null}"` 조건으로 오류 메시지 표시
    - 정상 콘텐츠: `iconText`, `name`, `category`, `summary`, `features` (th:each 리스트), `howToUse`, `reasonToUse`, `bestFor`, `caution`, `homepageUrl` (외부 링크)
    - `<a href="/" class="back-link">← 목록으로</a>` 링크 추가
  - _Requirements: 7.1, 7.2, 7.3, 7.4, 7.5_

- [ ] 10. compare.html 작성 (비교 페이지)
  - `ToolController`에 `@GetMapping("/compare")` 메서드 추가:
    - `List<DevTool> tools = devToolService.getAllTools();`
    - `model.addAttribute("tools", tools);`
    - `return "compare";`
  - `src/main/resources/templates/compare.html` 신규 생성:
    - `<table>` 태그로 비교 테이블 작성
    - `<thead>`: 도구 이름 | 카테고리 | 한 줄 요약 | 주요 대상 | 주의 사항 | 공식 홈페이지
    - `<tbody>`: `th:each="tool : ${tools}"` 반복
    - 각 행에 `${tool.name}`, `${tool.category}`, `${tool.summary}`, `${tool.bestFor}`, `${tool.caution}`, `<a th:href="${tool.homepageUrl}" target="_blank">링크</a>` 표시
    - `<a href="/" class="back-link">← 목록으로</a>` 링크 추가
  - _Requirements: 8.1, 8.2, 8.3, 8.4_

- [ ] 11. style.css 보완 (상세/비교 페이지 스타일 추가)
  - 기존 CSS 변수(`--bg`, `--surface`, `--accent`, `--text`, `--border`, `--muted`) 유지
  - `detail.html`용 스타일 추가:
    - `.detail-container`: 최대 너비 800px, 중앙 정렬
    - `.detail-card`: `.tool-card`와 동일한 배경/테두리 적용
    - `.detail-section`: 각 섹션(사용법, 이럴 때 쓰세요 등) 여백 처리
    - `.back-link`: `--accent` 색상의 뒤로가기 링크
  - `compare.html`용 스타일 추가:
    - `.compare-table`: 너비 100%, border-collapse
    - `.compare-table th`: `--surface` 배경, `--accent` 텍스트
    - `.compare-table td`: `--border` 하단 테두리, `--muted` 텍스트
    - `.compare-table tr:hover`: `--surface` 배경 강조
    - `@media (max-width: 768px)` 내 `.compare-wrapper`: `overflow-x: auto` 로 가로 스크롤 처리
  - _Requirements: 10.1, 10.2, 10.3, 10.4, 10.5_

- [ ] 12. header.html 업데이트 (비교 페이지 링크 추가)
  - `header.html`의 `<nav>` 태그 내 링크를 아래와 같이 교체한다:
    - `<a th:href="@{/}">홈</a>`
    - `<a href="#tools">도구 소개</a>` (index.html에서만 동작하는 앵커이므로 유지)
    - `<a th:href="@{/compare}">비교 보기</a>` (신규)
  - _Requirements: 9.1, 9.2, 9.3_

- [ ] 13. 실행 확인 체크포인트
  - 애플리케이션을 `./gradlew bootRun`으로 실행한다 (또는 IDE에서 직접 실행)
  - 아래 항목을 브라우저에서 직접 확인한다:
    - `http://localhost:8080/` → 5개 도구 카드가 정상 표시되는지 확인
    - 각 카드의 "자세히 보기 →" 클릭 → `/tools/{slug}` 상세 페이지 이동 확인
    - `http://localhost:8080/compare` → 비교 테이블 정상 표시 확인
    - `http://localhost:8080/tools/invalid-slug` → 404 페이지 + 한국어 오류 메시지 확인
    - `http://localhost:8080/h2-console` → H2 콘솔 접근 확인 (JDBC URL: `jdbc:h2:mem:vibecoding`)
  - 모든 항목이 정상이면 구현 완료
  - 오류가 있으면 해당 태스크로 돌아가 수정한다

---

## Notes

- 태스크에 `*` 표시가 없으므로 모든 태스크가 필수 구현 항목이다
- 각 태스크는 이전 태스크 완료 후 순서대로 진행한다
- DB는 인메모리(H2)이므로 애플리케이션 재시작 시 `data.sql`이 매번 다시 실행된다
- `detail.html`과 `compare.html`은 header/footer fragment를 `th:replace`로 포함해야 한다
- 이 프로젝트는 UI 렌더링 + Read-Only CRUD 구조이므로 Property-Based Testing 대신 Example/Integration 테스트를 사용한다
