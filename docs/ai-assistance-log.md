# AI assistance and sources

Required by the course addendum (section 10.2). Add one row for each use of AI.
A member who used none writes "None".

| Member | Tool | What it was used for | How we checked it |
|---|---|---|---|
| Arshia Farvard | Claude (Anthropic) | • Reviewed the project and helped with the documentation <br>• Earlier coding help (Frontend setup and structure)<br>• Drew the UML class diagram | Ran `clean verify` (all backend tests), ran `npm run lint`, and tested by hand in the browser; redid the UML diagram myself and checked it against the code |
| Arshia Azarbad | Claude (Anthropic)<br>Gemini (Google)<br>Codex (OpenAI) | • Firming up design decisions<br>• Planning the order of development work | Compared the suggestions against the ADRs and course requirements before adopting them; confirmed each change with a passing `clean verify` (unit and HTTP tests, Javadoc check) and by trying it in the running app |
| Gleb Gulid | Codex<br>(OpenAI) | * Technical advice on designing the seeded random map and maze generation logic. <br>* Assistance with drafting and refining the Java implementation and tests. | Visually reviewed generated map previews and requested revisions when the output did not match the intended maze behaviour. Ran clean verify to check backend tests and JavaDocs, including tests for seed reproducibility and maze connectivity. |
| Parneet Kreer | Claude (Anthropic) | • Guidance on the approach<br>• Some coding help (height and slope costs) | Ran `clean verify` (JUnit tests with assertions, plus the strict Javadoc check), then tested by hand in the frontend where possible |

`AGENTS.md`, which `CLAUDE.md` includes, holds instructions for AI coding
assistants.

## Other sources

- The frontend started from the Vite React + TypeScript template.
- The Maven wrapper was generated with the official Maven Wrapper plugin.
  Spring Boot, JUnit, and JaCoCo are used as libraries.
- BFS, DFS, Dijkstra, A*, and the maze backtracker are standard algorithms.
  No code or text was adapted from any other source.
