# Quick Answer Kills — Fabric 1.20.1 (v1.2.0)

This revision replaces reflective/proxy-based callback registration with the typed Fabric API callbacks.

## Commands
- `/MrTuux1 om <question>` — broadcasts a question and starts the round.
- `/MrTuux1 ass <answer>` — submits an answer. Answers before 5 seconds or after 30 seconds kill that player.
- `/qa start`, `/qa stop`, `/qa help` — helper commands.

## Build
Use Java 17 and Gradle 8.7. Run `gradle clean build`. The JAR is created at `build/libs/quick-answer-kills-1.2.0.jar`.
