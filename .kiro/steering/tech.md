# Technology Stack

사용 기술:
- Java 17
- Spring Boot
- Spring Web
- Thymeleaf
- HTML
- CSS
- Gradle

사용하지 않을 기술:
- React
- Vue
- JPA
- MyBatis
- Spring Security
- REST API
- 외부 API
- 복잡한 JavaScript
- 복잡한 애니메이션 라이브러리

DB 정책:
- 1차 구현에서는 DB를 사용하지 않는다.
- 개발 도구 데이터는 HomeController에서 정적 데이터로 Model에 전달한다.
- H2는 추후 확장 단계에서만 고려한다.

Thymeleaf 정책:
- 메인 페이지는 index.html 하나로 구성한다.
- 반복되는 레이아웃은 fragments/header.html, fragments/footer.html로 분리한다.
- 개발 도구 목록은 th:each로 렌더링한다.
- Controller는 화면 반환과 정적 데이터 전달만 담당한다.

디자인 정책:
- VS Code Dark Theme 느낌의 어두운 배경을 사용한다.
- 색상은 과하게 화려하지 않게 유지한다.
- 카드 UI를 사용한다.
- 텍스트는 짧고 명확하게 작성한다.
- 모바일에서도 읽을 수 있도록 반응형 CSS를 작성한다.