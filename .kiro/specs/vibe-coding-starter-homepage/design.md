# 설계 문서

## 개요

Vibe Coding Starter 홈페이지는 Spring Boot + Thymeleaf 기반의 단일 페이지 정적 웹사이트다. DB·인증·REST API 없이 HomeController 하나가 정적 데이터를 Model에 담아 index.html로 전달하고, Thymeleaf가 서버 사이드 렌더링(SSR)으로 HTML을 생성한다. 배포 대상은 로컬 개발 서버(`http://localhost:8080`)이며, 외부 의존성은 없다.

---

## 아키텍처

```
Browser
  └─── GET /
        │
        ▼
  DispatcherServlet (Spring MVC)
        │
        ▼
  HomeController
    ├── DevTool 리스트 (5개) ─┐
    ├── workflow 리스트       │ Model에 담음
    └── tips 리스트          ─┘
        │
        ▼
  Thymeleaf 엔진
    ├── index.html
    │     ├── th:replace → fragments/header.html
    │     ├── Hero 섹션
    │     ├── 도구 카드 그리드 (th:each)
    │     ├── Workflow 섹션
    │     ├── Tips 섹션
    │     └── th:replace → fragments/footer.html
        │
        ▼
  렌더링된 HTML 응답
```

**데이터 흐름 요약:**
1. 브라우저가 `GET /` 요청
2. `HomeController.index()` 실행 → Model에 tools/workflow/tips 담기
3. Thymeleaf가 `index.html` 렌더링 (fragment 포함)
4. 완성된 HTML을 브라우저에 응답

---

## 컴포넌트 및 인터페이스

### 1. DevTool (Java Record)

`HomeController.java` 내부에 `static record`로 정의한다. DTO 파일을 별도로 생성하지 않는다.

```java
public record DevTool(
    String name,          // 도구 이름 (예: "Kiro")
    String icon,          // 아이콘 배지 텍스트/이모지 (예: "🤖")
    String homepageUrl,   // 공식 홈페이지 URL
    String summary,       // 한 줄 요약
    List<String> features,    // 주요 기능 목록
    String howToUse,      // 사용법 요약
    String reasonToUse    // 사용하는 이유
) {}
```

### 2. HomeController

```java
@Controller
public class HomeController {

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("tools", buildTools());
        model.addAttribute("workflow", buildWorkflow());
        model.addAttribute("tips", buildTips());
        return "index";
    }

    private List<DevTool> buildTools() { /* 5개 DevTool 객체 반환 */ }
    private List<String> buildWorkflow() { /* 워크플로우 단계 문자열 리스트 반환 */ }
    private List<String> buildTips() { /* 팁 문자열 리스트 반환 */ }
}
```

**도구 목록 (5개):**

| 이름 | 아이콘 | 공식 URL |
|------|--------|----------|
| Kiro | 🤖 | https://kiro.dev |
| Cursor | ✏️ | https://www.cursor.com |
| GitHub Copilot | 🐙 | https://github.com/features/copilot |
| Claude Code | 🧠 | https://claude.ai/code |
| Devin / Windsurf | 🌊 | https://windsurf.com |

### 3. Thymeleaf 템플릿 구조

```
templates/
  index.html              ← 메인 페이지
  fragments/
    header.html           ← 네비게이션 바
    footer.html           ← 푸터
```

**header.html 인터페이스:**
- `th:fragment="header"` 선언
- 사이트 이름 텍스트: "Vibe Coding Starter"
- 네비게이션 링크: 도구 소개, 워크플로우, 팁

**footer.html 인터페이스:**
- `th:fragment="footer"` 선언
- 저작권 문구 및 사이트 설명

**index.html 주요 섹션:**

```html
<html xmlns:th="http://www.thymeleaf.org">
<head>
  <link th:href="@{/css/style.css}" rel="stylesheet">
</head>
<body>
  <!-- 헤더 -->
  <div th:replace="~{fragments/header :: header}"></div>

  <!-- Hero 섹션 -->
  <section class="hero"> ... </section>

  <!-- 도구 카드 그리드 -->
  <section id="tools">
    <div class="tool-card" th:each="tool : ${tools}">
      <span class="icon-badge" th:text="${tool.icon}"></span>
      <h3 th:text="${tool.name}"></h3>
      <p th:text="${tool.summary}"></p>
      <ul>
        <li th:each="f : ${tool.features}" th:text="${f}"></li>
      </ul>
      <p th:text="${tool.howToUse}"></p>
      <p th:text="${tool.reasonToUse}"></p>
      <a th:href="${tool.homepageUrl}" target="_blank">공식 홈페이지 →</a>
    </div>
  </section>

  <!-- Workflow 섹션 -->
  <section id="workflow">
    <li th:each="step : ${workflow}" th:text="${step}"></li>
  </section>

  <!-- Tips 섹션 -->
  <section id="tips">
    <li th:each="tip : ${tips}" th:text="${tip}"></li>
  </section>

  <!-- 푸터 -->
  <div th:replace="~{fragments/footer :: footer}"></div>
</body>
</html>
```

### 4. StyleSheet (static/css/style.css)

CSS Custom Properties로 색상 팔레트를 정의하고 카드 UI와 반응형 레이아웃을 구성한다.

```css
:root {
  --bg:      #1e1e1e;
  --surface: #252526;
  --accent:  #007acc;
  --text:    #d4d4d4;
  --border:  #3c3c3c;
  --muted:   #858585;
}

/* 카드 hover 효과 */
.tool-card:hover {
  border-color: var(--accent);
  box-shadow: 0 0 8px rgba(0, 122, 204, 0.3);
}

/* 반응형: 768px 이하에서 1열 */
@media (max-width: 768px) {
  .tools-grid { grid-template-columns: 1fr; }
}
```

---

## 데이터 모델

### DevTool 인스턴스 예시 (Kiro)

```java
new DevTool(
    "Kiro",
    "🤖",
    "https://kiro.dev",
    "AI 에이전트 기반 IDE. Specs, Steering, Hooks로 구조적 개발을 지원한다.",
    List.of(
        "Specs: 요구사항 → 설계 → 태스크 자동 생성",
        "Steering: 프로젝트 규칙 파일로 AI 가이드",
        "Hooks: 파일 저장 등 이벤트에 자동 반응"
    ),
    "AWS Builder ID로 로그인 후 프로젝트 폴더를 열고 Spec을 작성한다.",
    "구조화된 AI 개발 워크플로우를 원할 때, 팀 규칙을 AI에게 일관되게 적용하고 싶을 때 유용하다."
)
```

### Model 속성 요약

| 속성명 | 타입 | 설명 |
|--------|------|------|
| `tools` | `List<DevTool>` | AI 개발 도구 5개 |
| `workflow` | `List<String>` | 바이브 코딩 워크플로우 단계 |
| `tips` | `List<String>` | 바이브 코딩 팁 목록 |

---

## 정확성 속성 (Correctness Properties)

*속성(Property)이란 시스템의 모든 유효한 실행에서 성립해야 하는 특성 또는 동작으로, 사람이 읽는 명세와 기계가 검증하는 정확성 보증 사이의 다리 역할을 한다.*

### 프리워크 분석 결과

prework 분석 결과, 이 기능의 대부분의 동작은 결정론적이고 고정된 정적 데이터를 반환하므로 property 테스트보다 example 기반 테스트가 더 적합하다. 단, 아래 두 가지는 "모든 DevTool에 대해" 성립해야 하는 보편적 속성으로 property 테스트가 유의미하다.

---

### Property 1: 도구 카드 정보 렌더링 완전성

*For any* DevTool in the tools list, the rendered HTML page SHALL contain that tool's name and summary text.

**Validates: Requirements 3.4**

---

### Property 2: 도구 카드 링크 정확성

*For any* DevTool in the tools list, the rendered HTML page SHALL contain an anchor tag whose href matches that tool's homepageUrl.

**Validates: Requirements 3.5**

---

> **PBT 적용 판단:** 이 기능은 주로 정적 데이터를 반환하는 단순 MVC 패턴이다. CSS 렌더링, Fragment 포함 여부, HTTP 상태 코드 등 대부분의 검증은 결정론적이어서 example 테스트로 충분하다. 다만, DevTool 리스트를 순회하는 렌더링 로직(Property 1, 2)은 리스트의 임의 항목에 대해 동일하게 작동해야 하므로 property 관점으로 검증한다. 실제 구현에서는 MockMvc로 렌더링된 HTML을 파싱하여 각 DevTool의 데이터가 포함되어 있는지를 반복 확인한다.

---

## 오류 처리

| 시나리오 | 처리 방식 |
|----------|-----------|
| 존재하지 않는 경로 요청 | Spring Boot 기본 에러 페이지 응답 (별도 처리 불필요) |
| DevTool 필드 null | Java record는 생성자 인자 누락 시 컴파일 오류로 방지 |
| CSS 파일 누락 | 브라우저에서 스타일 없이 HTML만 렌더링 (기능 오류 없음) |
| Thymeleaf 템플릿 누락 | Spring이 TemplateInputException 발생, 500 에러 반환 |

---

## 테스트 전략

### 이중 테스트 접근

이 프로젝트는 단순 MVC + 정적 데이터 구조이므로 **Example 기반 단위 테스트**를 중심으로 한다. Property 기반 테스트는 DevTool 렌더링 완전성 검증에만 제한적으로 적용한다.

### 단위 테스트 (`@WebMvcTest`)

`HomeControllerTest.java`에서 Web 레이어만 격리하여 테스트한다.

```java
@WebMvcTest(HomeController.class)
class HomeControllerTest {

    @Autowired MockMvc mockMvc;

    @Test
    void getRoot_returns200AndIndexView() throws Exception {
        mockMvc.perform(get("/"))
               .andExpect(status().isOk())
               .andExpect(view().name("index"));
    }

    @Test
    void getRoot_modelContainsToolsOfSize5() throws Exception {
        MvcResult result = mockMvc.perform(get("/")).andReturn();
        List<?> tools = (List<?>) result.getModelAndView().getModel().get("tools");
        assertThat(tools).hasSize(5);
    }

    @Test
    void getRoot_modelContainsWorkflowAndTips() throws Exception {
        MvcResult result = mockMvc.perform(get("/")).andReturn();
        assertThat(result.getModelAndView().getModel()).containsKeys("workflow", "tips");
    }
}
```

### Property 검증 테스트

Property 1, 2는 tools 리스트를 순회하며 각 DevTool의 데이터가 렌더링된 HTML에 포함되는지 확인한다.

```java
// Property 1 & 2: 각 DevTool의 name, summary, homepageUrl이 렌더링 HTML에 포함됨
@Test
void allToolsAreRenderedInHtml() throws Exception {
    // Feature: vibe-coding-starter-homepage, Property 1: 도구 카드 정보 렌더링 완전성
    // Feature: vibe-coding-starter-homepage, Property 2: 도구 카드 링크 정확성
    MvcResult result = mockMvc.perform(get("/")).andReturn();
    String html = result.getResponse().getContentAsString(StandardCharsets.UTF_8);
    List<HomeController.DevTool> tools =
        (List<HomeController.DevTool>) result.getModelAndView().getModel().get("tools");

    for (HomeController.DevTool tool : tools) {
        assertThat(html).contains(tool.name());
        assertThat(html).contains(tool.summary());
        assertThat(html).contains(tool.homepageUrl());
    }
}
```

### contextLoads 테스트

기존 `VibecodingApplicationTests.contextLoads()`가 애플리케이션 컨텍스트 로딩을 검증한다.

### 테스트 실행

```bash
./gradlew test
```

모든 테스트가 통과해야 한다.
