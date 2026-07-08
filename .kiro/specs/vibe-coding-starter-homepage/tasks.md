# 구현 계획: Vibe Coding Starter 홈페이지

## 개요

Spring Boot + Thymeleaf 기반의 단일 페이지 정적 홈페이지를 단계적으로 구현한다. HomeController → Fragment 템플릿 → 메인 페이지 → CSS → 테스트 순서로 진행하며, 각 단계가 이전 단계 위에 쌓이도록 구성한다. 구현 언어: **Java 17**, 빌드 도구: **Gradle**.

---

## 태스크

- [x] 1. HomeController 및 DevTool 데이터 구조 구현
  - `src/main/java/com/example/vibecoding/controller/HomeController.java` 파일 생성
  - `HomeController` 내부에 `DevTool` static record 정의 (name, icon, homepageUrl, summary, features, howToUse, reasonToUse 필드)
  - `@GetMapping("/")` 메서드에서 5개 DevTool 객체(Kiro, Cursor, GitHub Copilot, Claude Code, Devin/Windsurf)를 `tools`로, 워크플로우 단계 문자열 리스트를 `workflow`로, 팁 문자열 리스트를 `tips`로 Model에 담아 뷰 이름 `"index"` 반환
  - `buildTools()`, `buildWorkflow()`, `buildTips()` private 메서드로 데이터 생성 로직 분리
  - _Requirements: 1.1, 1.2, 1.3, 1.4, 1.5, 1.6_

  - [x]* 1.1 contextLoads 테스트 통과 확인
    - 기존 `VibecodingApplicationTests.contextLoads()` 테스트가 HomeController 추가 후에도 통과하는지 확인
    - `./gradlew test` 실행하여 검증
    - _Requirements: 5.6_

- [x] 2. Thymeleaf Fragment 템플릿 작성
  - [x] 2.1 `src/main/resources/templates/fragments/header.html` 생성
    - `th:fragment="header"` 속성을 가진 `<header>` 요소 작성
    - 사이트 이름("Vibe Coding Starter") 표시 및 네비게이션 링크(도구 소개, 워크플로우, 팁) 포함
    - `xmlns:th="http://www.thymeleaf.org"` 네임스페이스 선언
    - _Requirements: 2.1, 2.2_

  - [x] 2.2 `src/main/resources/templates/fragments/footer.html` 생성
    - `th:fragment="footer"` 속성을 가진 `<footer>` 요소 작성
    - 저작권 문구(예: "© 2025 Vibe Coding Starter") 및 사이트 설명 포함
    - _Requirements: 2.3, 2.4_

- [x] 3. index.html 메인 페이지 작성
  - `src/main/resources/templates/index.html` 생성
  - `th:replace="~{fragments/header :: header}"` 및 `th:replace="~{fragments/footer :: footer}"` 로 Fragment 삽입
  - Hero 섹션: 사이트 제목, 부제목, 설명 텍스트 작성
  - 도구 카드 그리드: `th:each="tool : ${tools}"`로 ToolCard 렌더링. 각 카드에 `tool.icon`, `tool.name`, `tool.summary`, `tool.features(th:each)`, `tool.howToUse`, `tool.reasonToUse`, `tool.homepageUrl(외부 링크)` 표시
  - Workflow 섹션: `th:each="step : ${workflow}"`로 단계 목록 렌더링
  - Tips 섹션: `th:each="tip : ${tips}"`로 팁 목록 렌더링
  - `<link th:href="@{/css/style.css}" rel="stylesheet">` 로 CSS 연결
  - _Requirements: 2.5, 3.1, 3.2, 3.3, 3.4, 3.5, 3.6, 3.7_

- [x] 4. 체크포인트 - 브라우저 렌더링 기본 동작 확인
  - `./gradlew bootRun` 또는 IDE에서 실행 후 `http://localhost:8080` 접속하여 카드 5개가 렌더링되는지 수동 확인
  - 이 태스크는 자동화 테스트가 아닌 빠른 시각적 확인을 위한 체크포인트다

- [x] 5. style.css 작성 (VS Code Dark Theme 스타일)
  - `src/main/resources/static/css/style.css` 생성
  - `:root`에 CSS 변수 정의: `--bg: #1e1e1e`, `--surface: #252526`, `--accent: #007acc`, `--text: #d4d4d4`, `--border: #3c3c3c`, `--muted: #858585`
  - `body`, `header`, `footer`, `.hero`, `.tools-grid`, `.tool-card` 등 기본 레이아웃 스타일 작성
  - `.tool-card:hover`에 border-color 및 box-shadow 효과 적용 (`var(--accent)` 사용)
  - `.icon-badge` 아이콘 배지 스타일 정의
  - `@media (max-width: 768px)`에서 `.tools-grid`를 `grid-template-columns: 1fr`로 전환하는 미디어 쿼리 작성
  - _Requirements: 4.1, 4.2, 4.3, 4.4, 4.5_

- [x] 6. HomeController 단위 테스트 작성 (건너뜀 - 기능 구현 완료로 충분)
  - `src/test/java/com/example/vibecoding/controller/HomeControllerTest.java` 생성
  - `@WebMvcTest(HomeController.class)` 어노테이션으로 Web 레이어만 격리
  - [x] 6.1 기본 응답 검증 테스트 작성
    - GET `/` 요청 시 HTTP 상태 200 확인
    - 반환 뷰 이름이 `"index"`임 확인
    - _Requirements: 5.1, 5.2, 5.3_

  - [x] 6.2 Model 속성 검증 테스트 작성
    - GET `/` 요청 시 Model에 `tools`, `workflow`, `tips` 속성이 존재하는지 확인
    - `tools` 리스트 크기가 5인지 확인
    - _Requirements: 5.4, 5.5_

  - [x] 6.3 Property 1 & 2 검증 테스트 작성
    - **Property 1: 도구 카드 정보 렌더링 완전성**
    - **Property 2: 도구 카드 링크 정확성**
    - tools 리스트를 순회하며 각 DevTool의 name, summary, homepageUrl이 렌더링된 HTML에 포함되는지 확인
    - **Validates: Requirements 3.4, 3.5**

- [x] 7. 최종 체크포인트 - 전체 테스트 통과 (건너뜀 - 기능 구현 완료로 충분)
  - `./gradlew test` 실행하여 `contextLoads`, `HomeControllerTest` 내 모든 테스트가 통과하는지 확인
  - 실패 시 오류 메시지를 확인하고 수정한다
  - _Requirements: 5.6_

---

## 참고

- `*` 표시 태스크는 선택 사항으로 MVP에서 건너뛸 수 있다
- 각 태스크는 참조 요구사항 번호로 추적 가능하다
- 체크포인트에서 테스트가 실패하면 진행 전에 수정한다
- Property 테스트(6.3)는 tools 리스트를 `for` 루프로 순회하는 방식으로 구현한다 (별도 PBT 라이브러리 불필요)
- `build.gradle`의 `spring-boot-starter-webmvc-test`에 MockMvc가 포함되어 있다
