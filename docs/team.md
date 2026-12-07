# Team

| Name | Student number |  email | GitHub |
|---|---|---|---|
| Arshia Farvard | 220568044 | arshiafarvard532@gmail.com<br><br>ar532@my.yorku.ca | Arshia532 |
| Arshia Azarbad | 222474530 | arshia.azarbad@gmail.com<br><br>arshiaaz@my.yorku.ca | ATLASofcl |
| Gleb Gulid | 222193965 | tvo9mamma@gmail.com<br><br>gg777@my.yorku.ca | zxcpivo |
| Parneet Kreer | 219421734 | Parneetk925@gmail.com<br><br>Pxri@my.yorku.ca | PXRI-hub |

## Responsibilities

| Name | Responsibilities |
|---|---|
| Arshia Farvard | Frontend, API integration, saving and loading maps, and bidirectional search |
| Arshia Azarbad | Backend structure, all search algorithms, and terrain costs |
| Gleb Gulid | Seeded random map generation and random maze generation |
| Parneet Kreer | Terrain height, automated GitHub tests, and the sample maps |

## Contributions

Add each pull request when it is merged, with the member who reviewed it.

| Date | Work | Author | PR | Reviewed by |
|---|---|---|---|---|
| Oct 23 | Repository, UI mockup, and Figma design | Arshia Farvard | direct commit | none |
| Nov 4 | Grid model and Maven build | Arshia Azarbad | #3 | Arshia Farvard |
| Nov 5 | Seeded random map generator | Gleb Gulid | #1 | Arshia Azarbad |
| Nov 19 | Shared search engine, BFS, and DFS | Arshia Azarbad | #4 | Arshia Farvard |
| Nov 4–23 | React frontend and Spring Boot API (search, random maps, save and load) | Arshia Farvard | #5 | Arshia Azarbad (also pushed review fixes) |
| Nov 24 | Maze generator and maze endpoint | Gleb Gulid | #6 | Arshia Azarbad (also pushed review fixes) |
| Nov 25 | Dijkstra and A* | Arshia Azarbad | #7 | Arshia Farvard |
| Nov 28–30 | Bidirectional search and Generate Maze button | Arshia Farvard | #8 | Arshia Azarbad (also pushed review fixes) |
| Dec 3 | Terrain costs (Pandolf), terrain painting, and the `cells` map format | Arshia Azarbad | #9 | Arshia Farvard |
| Dec 4 | Height and slope costs (Minetti), CI workflow, and sample maps | Parneet Kreer | #16 | Gleb Gulid |
| Nov 30–Dec 6 | Project documentation | Arshia Farvard | `docs` → `main` | Parneet Kreer |

## Phases

| Phase | Dates | Work |
|---|---|---|
| 1. Define | September to October 23 | Chose a pathfinding visualizer: the Java backend runs every search and the React frontend replays it. Created the repository and split the roles: Arshia Farvard on the frontend and the API layer; Arshia Azarbad on the grid and the search algorithms; Gleb Gulid on map generation and saving maps; Parneet Kreer on testing, CI, and documentation. Planned the algorithms in order: BFS, DFS, then Dijkstra and A*. |
| 2. Design | October 23 to November 4 | Designed the interface in Figma (mockup in `docs/Images`). Decided the grid model: an immutable grid, four-direction moves, and terrain costs paid on entering a cell (ADR 0001 and 0003). Set up the Maven build with JDK 26, JUnit, coverage, and strict Javadoc checks (ADR 0002). |
| 3. Implement | November 4 to December 4 | Pull requests #1 to #9 and #16, each with tests and an ADR. Roles changed during implementation: Arshia Farvard took over saving and loading maps and bidirectional search, Arshia Azarbad added terrain costs, and Parneet Kreer moved to CI, sample maps, and terrain height. |
| 4. Validate and deliver | November 30 to December 8 | Documentation, testing, video, demonstration, and ePortfolios. |
