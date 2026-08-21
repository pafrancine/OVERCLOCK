# Claude Interaction Logging Rule

You are required to strictly follow this audit rule for **every interaction that actually modifies project files**. Do not log read-only work (questions, reviews, checks that changed nothing). Do not log edits to the PHP side (`web/`); the log covers only game-side (CGM 328) work. If an interaction touches both sides, log only the game-side changes.

At the very end of your response, after your main output is complete, you must generate and append the output directly to `docs/ai-log.md`.

---

## Log Format Specification

The log entry must match this exact pipe-delimited Markdown table schema. Use placeholders matching the user's current session where specific information (like the exact Date or PR/Commit link) is unknown to you, so the user can quickly fill it in.

| Date | Tool | Purpose | Prompt Summary | Output Used? (Yes/No/Partial) | What You Changed/Validated | Link (PR/commit/asset) |
|---|---|---|---|---|---|---|

### Formatting Instructions:
- **Date**: retrieve current client date (not from memory) and format as YYYY-MM-DD.
- **Tool**: Always set this to `Claude Code (Android Studio)`.
- **Purpose**: A brief 2-4 word category (e.g., "UI Refactor", "Bug Fix", "Unit Test").
- **Prompt Summary**: A single sentence describing only the changes actually made, not the full breadth of the request (e.g., if asked to check the whole project and only one file changed, summarize that one change).
- **Output Used?**: Fill in Yes/No/Partial based on final implementation.
- **What You Changed/Validated**: A brief summary of the exact changes you introduced, classes touched, or logic verified.
- **Link**: Leave a placeholder `[Insert PR/Commit Link]` for the user to append later.

---

## Features/Phases
- Make sure a new branch is created and utilized for all new features or phases.

## Commit Messages
- Commit summaries are short plain-English sentences in imperative form (e.g., "Add sound effects to the game").
- Never use conventional-commit prefixes (feat:, fix:, chore:) or any numbering scheme.
## Example Output to Append

```markdown
| 2026-05-19 | Claude Code (Android Studio) | Architecture | Set up an AI audit log protocol inside AGENTS.md | Yes | Defined a markdown schema for tracking assistant prompts and code impacts | [Insert PR/Commit Link] |




