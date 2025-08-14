# Class Scheduling System (Programming Paradigms — Style 3)

A mixed-paradigm project that combines:
- Java/Spring Boot (imperative, orchestrator, REST API)
- Haskell (declarative GA to generate candidate schedules)
- Prolog/SWI‑Prolog (declarative validator for hard constraints)

This README is the professional, submission-ready documentation for the project. For a deeper, report-style write-up, see Example.md and ARCHITECTURE.md.


## 1) Overview
Problem: Generate valid timetables for university lectures given courses, rooms, capacities, and time slots. The system should produce a schedule and verify that it satisfies hard constraints (capacity, double-bookings, overlaps).

Why Style 3: The GA search is well-suited to a declarative/functional language (Haskell) for shaping search and data transformations; hard constraints are naturally expressed and quickly prototyped in Prolog; Java orchestrates IO, REST, JSON, and process management.

Key features:
- REST API to generate, validate, or generate-and-validate schedules
- Haskell GA reads SchedulingProblem JSON from stdin and prints Schedule JSON to stdout
- Prolog validator reads facts from stdin and prints ValidationResult JSON to stdout
- Clear configuration of external commands and timeouts via Spring properties
- Tests with fakes/stubs for external processes to run in CI without Haskell/Prolog


## 2) Architecture (High-level)

Data flow (ASCII):

Client (HTTP) -> Java/Spring (REST) -> Haskell GA (stdin JSON -> stdout JSON) -> Java -> Prolog (stdin facts -> stdout JSON) -> Java -> Client

Boundaries:
- Declarative: Haskell GA (generation), Prolog validator (hard constraints)
- Imperative: Java (models, JSON, REST, orchestration, process I/O)

See ARCHITECTURE.md for JSON and facts examples and detailed design notes.

Repository layout:
- haskell/: Main.hs (GA), ga-exec.sh (wrapper), test.json (sample problem)
- prolog/: validator.pl (constraints), validator_main.pl, validator2.pl (alternatives/variants)
- src/main/java/...: Spring Boot app (controllers, services, models, process clients)
- src/test/java/...: Unit and integration-like tests with fakes
- Example.md: course report scaffold used as guidance (not a strict template)
- ARCHITECTURE.md: deeper technical documentation and practices


## 3) Environment & Prerequisites
- Java 21 (JDK)
- Maven (wrapper included: ./mvnw)
- SWI‑Prolog (swipl) in PATH
- Haskell toolchain: either Stack (recommended) or GHC (runghc) in PATH
- OS: tested on macOS and Linux; Windows via WSL is recommended


## 4) Configuration
Spring properties (src/main/resources/application.properties):
- app.haskell.ga.command = sh haskell/ga-exec.sh
- app.prolog.validator.command = swipl -q -s prolog/validator.pl -t main
- app.process.timeout.seconds = 10
- app.cors.allowed-origin = http://localhost:3000 (default; see AppConfig)

Override via environment variables or command-line:
- -Dapp.haskell.ga.command="/abs/path/to/your/ga-exec"
- -Dapp.prolog.validator.command="swipl -q -s /abs/prolog/validator.pl -t main"
- -Dapp.process.timeout.seconds=30


## 5) Build, Run, Test (Copy-paste)

Build (with tests):
- ./mvnw -q clean verify

Run the backend API:
- ./mvnw spring-boot:run
- Server starts on http://localhost:8080

Run tests only:
- ./mvnw -q test

Optional: Package and run jar:
- ./mvnw -q clean package
- java -jar target/project-0.0.1-SNAPSHOT.jar


## 6) REST API
Base path: /api/schedule (application/json)

Models (JSON):
- SchedulingProblem: { courses: [Course], lectures: [Lecture], rooms: [Room], timeSlots: [TimeSlot] }
- Course: { id: string, name: string }
- Lecture: { id: string, courseId: string, title: string, enrollment: number }
- Room: { id: string, name: string, capacity: number }
- TimeSlot: { id: string, day: string, start: string, end: string }
- Assignment: { lectureId: string, roomId: string, timeSlotId: string }
- Schedule: { assignments: [Assignment], score?: number }
- Violation: { code: string, message: string, lectureId?: string, roomId?: string, timeSlotId?: string }
- ValidationResult: { valid: boolean, violations: [Violation] }
- ValidateRequest: { problem: SchedulingProblem, schedule: Schedule }

Endpoints:
- POST /api/schedule/generate → body: SchedulingProblem → returns: Schedule
- POST /api/schedule/validate → body: ValidateRequest → returns: ValidationResult
- POST /api/schedule/generate-and-validate → body: SchedulingProblem → returns: { schedule, validation }

Example cURL (replace JSON with your problem):
- curl -sS -X POST http://localhost:8080/api/schedule/generate -H 'Content-Type: application/json' --data-binary @haskell/test.json
- curl -sS -X POST http://localhost:8080/api/schedule/validate -H 'Content-Type: application/json' -d '{"problem": { ... }, "schedule": { "assignments": [], "score": 0.0 }}'
- curl -sS -X POST http://localhost:8080/api/schedule/generate-and-validate -H 'Content-Type: application/json' --data-binary @haskell/test.json

For guidance on JSON shape, see ARCHITECTURE.md (Data Model Examples) and haskell/test.json.


## 7) Cross-language Integration
- Generation (Haskell): Java serializes SchedulingProblem JSON and invokes the command in app.haskell.ga.command. The GA reads stdin and writes a Schedule JSON to stdout. See src/main/java/.../ga/HaskellGAClient.java and haskell/Main.hs.
- Validation (Prolog): Java converts (problem, schedule) into Prolog facts and invokes app.prolog.validator.command. The validator prints a ValidationResult JSON to stdout. See src/main/java/.../validation/PrologValidator.java and prolog/validator.pl.
- Wrapper script: haskell/ga-exec.sh uses Stack if available (stack script --resolver lts-21.25 Main.hs) or runghc, providing a frictionless dev setup.


## 8) Constraints (Validator)
Implemented (see prolog/validator.pl and ARCHITECTURE.md):
- Capacity: enrollment must not exceed room capacity (code: capacity_exceeded)
- Room double booking: a room cannot host two different lectures in the same time slot (code: room_double_booked)
- Same course overlap: lectures of the same course cannot overlap in the same time slot (code: same_course_overlap)

Validator output is a JSON ValidationResult with violations (empty if valid).


## 9) Troubleshooting
- Prolog not found: install SWI‑Prolog (swipl) and verify it is in PATH.
- Haskell toolchain not found: install Stack or GHC; or point app.haskell.ga.command to an existing binary.
- Timeout errors: increase -Dapp.process.timeout.seconds or check long-running GA/Prolog commands.
- JSON parsing errors: log stdout/stderr; ensure your JSON matches the models above.
- Windows: prefer WSL for Prolog/Haskell toolchains.


## 10) Development Notes
- CORS: Allowed origin configurable via app.cors.allowed-origin (default http://localhost:3000) in AppConfig.
- Testing: Unit and integration-like tests stub external processes, so mvn test runs without Haskell/Prolog installed. For true end-to-end, run the backend with real toolchains present.
- Extending constraints: add new predicates and codes in Prolog, and keep JSON schema backward compatible.


## 11) Submission Pointers
- Include this README at project root. For the course report, adapt Example.md into report.md or export as PDF.
- Provide sample inputs/outputs in version control (see haskell/test.json). Consider adding “golden tests” for cross-language IO.


## License / Attribution
Academic/course project. If reusing, add license text accordingly and attribute third-party tools (Spring Boot, Jackson, SWI‑Prolog, Haskell/Stack).
