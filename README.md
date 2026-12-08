# PathFinder

A web app for learning how search algorithms work. Build a grid map, run a
search, and replay it step by step to see which cells each algorithm explores
and which path it finds. The Java backend runs every search; the React frontend
draws it and replays it.

## Features

- BFS, DFS, Dijkstra, and A* search
- Bidirectional search, for every algorithm except DFS
- Six terrain types, from pavement to sand, with costs from the Pandolf walking-effort equation
- Four height levels: walking uphill costs more and gentle downhill costs less, using Minetti's slope equation
- Random maps and mazes generated from a seed; the same seed always gives the same map
- Step-by-step replay showing cells visited, path length, and path cost
- Edit the map by hand, and save or load it as a file

## Tech

- **Backend:** Java 26 (Eclipse Temurin 26.0.2), Spring Boot 4.1.1, Maven 3.9.9 (wrapper), JUnit 6.1.3
- **Frontend:** Node.js 24, React 19.3, TypeScript 6.0, Vite 8.3

## Quick start

You need JDK 26 and Node.js 24. First start the backend, in its own terminal:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Then start the frontend, in a second terminal:

```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:5173. On macOS or Linux, use `./mvnw` instead of
`.\mvnw.cmd`. For full steps and troubleshooting, see
[docs/how-to-run.md](docs/how-to-run.md).

## Tests

```powershell
cd backend
.\mvnw.cmd -B clean verify
```

This builds the backend, runs all the tests, and checks the Javadoc. It should
end with `BUILD SUCCESS`.

## Documentation

| Document | What it covers |
|---|---|
| [Requirements](docs/requirements.md) | Use cases, rules, and limitations |
| [Design rationale](docs/design-rationale.md) | Patterns, SOLID and GRASP, and data structures |
| [UML class diagram](docs/UML/UML.md) | The backend classes and how they relate |
| [Architecture decisions](docs/Architecture%20Decision%20Record/) | One record per design decision |
| [Team and contributions](docs/team.md) | Members, who did what, and the project phases |
| [AI assistance and sources](docs/ai-assistance-log.md) | How AI was used, and code taken from other sources |
| [How to run](docs/how-to-run.md) | Full setup, tests, and troubleshooting |
| [Backend](backend/README.md) and [frontend](frontend/README.md) READMEs | How the code in each part is organized |

## Team

Arshia Farvard, Arshia Azarbad, Gleb Gulid, and Parneet Kreer, for CSSD 2101
(Object-Oriented Programming) at York University. See [docs/team.md](docs/team.md).

UI design: [Figma](https://www.figma.com/design/KdIMwH14aNzKtXz79nGLHW/PathFinder-Visualizer?node-id=0-1&t=19NbLcA4ynZ4csR8-1)
