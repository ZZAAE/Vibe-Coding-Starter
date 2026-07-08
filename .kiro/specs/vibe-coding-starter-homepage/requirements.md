# 요구사항 문서

## 소개

"Vibe Coding Starter"는 AI 개발 도구(Kiro, Cursor, GitHub Copilot, Claude Code, Devin/Windsurf)를 한국어로 소개하는 정적 웹사이트이다. Spring Boot + Thymeleaf 기반으로 구현하며, DB·인증·REST API 없이 단일 HomeController가 정적 데이터를 Model에 담아 뷰에 전달한다. VS Code Dark Theme 스타일의 반응형 UI로 한국인 주니어 개발자가 AI 도구의 차이를 한눈에 파악할 수 있도록 한다.

---

## 용어 정의

- **System**: 본 Spring Boot + Thymeleaf 웹 애플리케이션 전체
- **HomeController**: 루트 경로(`/`) 요청을 처리하고 뷰 데이터를 Model에 담는 Spring MVC 컨트롤러
- **DevTool**: 소개할 AI 개발 도구 1개를 표현하는 자바 record (name, icon, homepageUrl, summary, features, howToUse, reasonToUse 필드 포함)
- **ToolCard**: index.html에서 DevTool 1개를 시각적으로 표현하는 카드 UI 요소
- **Thymeleaf_Template**: Thymeleaf 엔진이 처리하는 HTML 파일 (index.html, header.html, footer.html)
- **Fragment**: `th:fragment` 속성으로 선언되어 다른 템플릿에 `th:replace`로 포함되는 재사용 가능한 HTML 조각
- **StyleSheet**: `static/css/style.css`에 위치하는 CSS 파일
- **WebMvcTest**: `@WebMvcTest`를 사용해 Web 레이어만 격리하여 테스트하는 단위 테스트

---

## 요구사항

### 요구사항 1: HomeController 및 DevTool 데이터 구조

**사용자 스토리:** 개발자로서, 브라우저에서 루트 URL에 접속했을 때 AI 개발 도구 목록이 담긴 페이지를 받아보고 싶다. 그래야 별도 API 없이 정적 데이터로 도구 소개 페이지를 확인할 수 있다.

#### 인수 기준

1. THE HomeController SHALL 루트 경로(`/`)에 대한 GET 요청을 처리하고 뷰 이름 `"index"`를 반환한다.
2. WHEN HomeController가 요청을 처리할 때, THE HomeController SHALL `DevTool` 객체 5개(Kiro, Cursor, GitHub Copilot, Claude Code, Devin/Windsurf)를 포함하는 리스트를 Model 속성 `tools`에 담는다.
3. WHEN HomeController가 요청을 처리할 때, THE HomeController SHALL AI 개발 워크플로우 단계 문자열 리스트를 Model 속성 `workflow`에 담는다.
4. WHEN HomeController가 요청을 처리할 때, THE HomeController SHALL 바이브 코딩 팁 문자열 리스트를 Model 속성 `tips`에 담는다.
5. THE DevTool record SHALL `name`, `icon`, `homepageUrl`, `summary`, `features`, `howToUse`, `reasonToUse` 필드를 가진다.
6. IF `DevTool` 생성 시 필수 필드(name, icon, homepageUrl, summary)가 누락되면, THEN THE System SHALL 컴파일 오류로 이를 방지한다.

---

### 요구사항 2: Thymeleaf 레이아웃 조각(Fragment)

**사용자 스토리:** 개발자로서, 헤더와 푸터를 별도 파일로 분리하고 싶다. 그래야 여러 페이지에서 동일한 레이아웃 요소를 재사용하고 유지보수성을 높일 수 있다.

#### 인수 기준

1. THE Thymeleaf_Template `fragments/header.html` SHALL `th:fragment="header"` 속성을 가진 HTML 요소를 포함한다.
2. THE Thymeleaf_Template `fragments/header.html` SHALL 사이트 이름("Vibe Coding Starter")과 네비게이션 링크를 표시한다.
3. THE Thymeleaf_Template `fragments/footer.html` SHALL `th:fragment="footer"` 속성을 가진 HTML 요소를 포함한다.
4. THE Thymeleaf_Template `fragments/footer.html` SHALL 저작권 문구 및 사이트 설명을 표시한다.
5. WHEN `index.html`이 렌더링될 때, THE System SHALL `th:replace`를 통해 header Fragment와 footer Fragment를 포함한다.

---

### 요구사항 3: index.html 메인 페이지 렌더링

**사용자 스토리:** 사용자로서, 홈페이지에 접속했을 때 Hero 섹션, AI 도구 카드 그리드, 워크플로우 섹션, 팁 섹션을 한 페이지에서 확인하고 싶다. 그래야 AI 개발 도구 전반을 한눈에 파악할 수 있다.

#### 인수 기준

1. WHEN 브라우저에서 `http://localhost:8080`에 접속할 때, THE System SHALL HTTP 200 응답을 반환한다.
2. THE Thymeleaf_Template `index.html` SHALL Hero 섹션(사이트 제목, 부제목, 설명 텍스트)을 포함한다.
3. WHEN `index.html`이 렌더링될 때, THE System SHALL `th:each`를 사용하여 Model의 `tools` 리스트를 순회하며 ToolCard를 5개 렌더링한다.
4. THE ToolCard SHALL `DevTool`의 `name`, `icon`, `summary`, `features`, `howToUse`, `reasonToUse` 정보를 표시한다.
5. THE ToolCard SHALL `DevTool`의 `homepageUrl`로 연결되는 외부 링크를 포함한다.
6. THE Thymeleaf_Template `index.html` SHALL Model의 `workflow` 리스트를 사용한 워크플로우 섹션을 포함한다.
7. THE Thymeleaf_Template `index.html` SHALL Model의 `tips` 리스트를 사용한 팁 섹션을 포함한다.

---

### 요구사항 4: VS Code Dark Theme 스타일 및 반응형 CSS

**사용자 스토리:** 사용자로서, VS Code Dark Theme 스타일의 어두운 배경과 카드 UI로 구성된 페이지를 보고 싶다. 그래야 개발자 친화적인 분위기에서 모바일과 데스크탑 모두에서 편안하게 읽을 수 있다.

#### 인수 기준

1. THE StyleSheet SHALL CSS 변수로 색상 팔레트(`--bg: #1e1e1e`, `--surface: #252526`, `--accent: #007acc`, `--text: #d4d4d4`)를 정의한다.
2. THE StyleSheet SHALL ToolCard에 hover 시 시각적 효과(예: border-color 또는 box-shadow 변화)를 적용한다.
3. THE StyleSheet SHALL AI 도구를 구분하는 아이콘 배지 스타일을 정의한다.
4. WHEN 뷰포트 너비가 768px 이하일 때, THE StyleSheet SHALL 카드 그리드를 1열 레이아웃으로 전환하는 미디어 쿼리를 포함한다.
5. THE StyleSheet SHALL `static/css/style.css` 경로에 위치하며 `index.html`에서 `<link>` 태그로 참조된다.

---

### 요구사항 5: HomeController 단위 테스트

**사용자 스토리:** 개발자로서, HomeController의 동작을 자동화된 테스트로 검증하고 싶다. 그래야 코드 변경 후에도 뷰 이름, Model 속성, 데이터 크기가 올바른지 빠르게 확인할 수 있다.

#### 인수 기준

1. THE WebMvcTest SHALL `@WebMvcTest(HomeController.class)`로 Web 레이어만 격리하여 테스트한다.
2. WHEN GET `/` 요청을 보낼 때, THE WebMvcTest SHALL HTTP 응답 상태가 200임을 확인한다.
3. WHEN GET `/` 요청을 보낼 때, THE WebMvcTest SHALL 반환 뷰 이름이 `"index"`임을 확인한다.
4. WHEN GET `/` 요청을 보낼 때, THE WebMvcTest SHALL Model에 `tools`, `workflow`, `tips` 속성이 존재함을 확인한다.
5. WHEN GET `/` 요청을 보낼 때, THE WebMvcTest SHALL `tools` 리스트의 크기가 5임을 확인한다.
6. WHEN `./gradlew test`를 실행할 때, THE System SHALL `contextLoads` 테스트와 HomeController 단위 테스트를 포함한 모든 테스트가 통과한다.
