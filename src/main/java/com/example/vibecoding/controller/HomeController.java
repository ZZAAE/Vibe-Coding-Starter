package com.example.vibecoding.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {

    public record DevTool(
            String name,
            String icon,
            String homepageUrl,
            String summary,
            List<String> features,
            String howToUse,
            String reasonToUse
    ) {}

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("tools", buildTools());
        model.addAttribute("workflow", buildWorkflow());
        model.addAttribute("tips", buildTips());
        return "index";
    }

    private List<DevTool> buildTools() {
        return List.of(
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
                ),
                new DevTool(
                        "Cursor",
                        "✏️",
                        "https://www.cursor.com",
                        "AI가 내장된 코드 에디터. VS Code 기반으로 자연스럽게 AI와 코딩한다.",
                        List.of(
                                "Composer: 멀티 파일 편집 및 코드 생성",
                                "Chat: 코드베이스를 이해하는 인라인 대화",
                                "Tab 자동완성: 문맥 기반 코드 예측"
                        ),
                        "VS Code처럼 사용하면 된다. Cmd+K로 인라인 편집, Cmd+L로 채팅 패널을 연다.",
                        "VS Code 환경 그대로 AI 기능을 추가하고 싶을 때, 빠른 코드 생성과 편집이 필요할 때 적합하다."
                ),
                new DevTool(
                        "GitHub Copilot",
                        "🐙",
                        "https://github.com/features/copilot",
                        "GitHub이 만든 AI 페어 프로그래머. IDE에 플러그인으로 설치해 사용한다.",
                        List.of(
                                "인라인 코드 자동완성 및 제안",
                                "Copilot Chat: 코드 설명, 디버깅, 리팩토링",
                                "VS Code, JetBrains, Neovim 등 다양한 IDE 지원"
                        ),
                        "VS Code에서 GitHub Copilot 확장을 설치하고 GitHub 계정으로 로그인한다.",
                        "이미 GitHub을 사용 중이고 기존 에디터 환경을 바꾸고 싶지 않을 때, 팀 단위로 도입할 때 적합하다."
                ),
                new DevTool(
                        "Claude Code",
                        "🧠",
                        "https://claude.ai/code",
                        "Anthropic의 Claude 모델 기반 터미널 AI 에이전트. 코드베이스 전체를 이해하고 작업한다.",
                        List.of(
                                "터미널에서 자연어로 코드 작업 지시",
                                "파일 읽기·쓰기·실행 등 에이전트 작업 수행",
                                "Git 작업, 테스트 실행 등 자동화"
                        ),
                        "npm으로 설치 후 프로젝트 디렉토리에서 `claude` 명령어로 실행한다.",
                        "터미널 기반 작업이 많을 때, 코드베이스 전체를 맥락으로 AI에게 복잡한 작업을 위임하고 싶을 때 유용하다."
                ),
                new DevTool(
                        "Devin / Windsurf",
                        "🌊",
                        "https://windsurf.com",
                        "자율 AI 소프트웨어 엔지니어(Devin)와 AI 흐름 기반 에디터(Windsurf)를 제공하는 Cognition의 통합 플랫폼.",
                        List.of(
                                "Devin: 독립적으로 작업을 계획하고 실행하는 AI 에이전트",
                                "Windsurf Editor: Cascade AI로 멀티 파일 작업 흐름 지원",
                                "터미널·브라우저·코드 편집을 AI가 자율 수행"
                        ),
                        "Windsurf 에디터를 설치하거나 Devin 웹 인터페이스에서 작업을 지시한다.",
                        "반복적인 엔지니어링 작업을 AI에게 완전히 위임하고 싶을 때, 자율 에이전트 방식으로 개발하고 싶을 때 적합하다."
                )
        );
    }

    private List<String> buildWorkflow() {
        return List.of(
                "1단계: 요구사항 정의 - 만들고 싶은 기능을 명확히 설명한다",
                "2단계: AI 도구 선택 - 작업에 적합한 AI 도구를 선택한다",
                "3단계: 프롬프트 작성 - 구체적인 프롬프트로 AI에게 코드 생성을 요청한다",
                "4단계: 코드 검토 - AI가 생성한 코드를 이해하고 검토한다",
                "5단계: 테스트 & 수정 - 실행해보고 문제가 있으면 AI와 함께 수정한다"
        );
    }

    private List<String> buildTips() {
        return List.of(
                "프롬프트는 구체적일수록 좋다. 원하는 결과물을 명확히 설명하라",
                "AI가 생성한 코드를 그냥 복붙하지 말고 반드시 이해하고 사용하라",
                "에러가 나면 에러 메시지 전체를 AI에게 공유하면 빠르게 해결된다",
                "작은 단위로 나눠서 AI에게 요청할수록 결과물 품질이 높아진다",
                "AI 도구마다 강점이 다르므로 작업 특성에 맞는 도구를 선택하라"
        );
    }
}
