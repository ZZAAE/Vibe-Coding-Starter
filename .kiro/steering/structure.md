# Project Structure

권장 구조:

src/main/java/com/example/vibecoding/
  VibecodingApplication.java
  controller/
    HomeController.java

src/main/resources/
  templates/
    index.html
    fragments/
      header.html
      footer.html

  static/
    css/
      style.css

규칙:
- Controller는 HomeController 하나만 만든다.
- Service 계층은 만들지 않는다.
- Repository 계층은 만들지 않는다.
- Entity 클래스는 만들지 않는다.
- DTO 클래스를 따로 만들지 않는다.
- DB 설정 파일을 만들지 않는다.
- Security 설정을 만들지 않는다.
- REST Controller를 만들지 않는다.
- 화면은 Thymeleaf 템플릿으로 렌더링한다.
- CSS는 static/css/style.css에 작성한다.
- 불필요한 패키지를 만들지 않는다.

목표:
- Spring Boot + Thymeleaf의 기본 MVC 흐름을 체험한다.
- Kiro의 Steering, Specs, Tasks 흐름을 작게 실습한다.
- 과한 아키텍처 없이 작은 정적 홈페이지를 완성한다.