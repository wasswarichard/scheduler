Class Scheduling System: Architecture, Integration, and Best Practices

Overview
- Java (Orchestrator): Manages data models, JSON serialization, process I/O, and end-to-end flow. Key classes:
  - Models: Course, Lecture, Room, TimeSlot, Assignment, Schedule, SchedulingProblem, ValidationResult, Violation (Java records)
  - Utilities: JsonUtil (Jackson-based), CommandRunner/DefaultCommandRunner (process exec), HaskellGAClient, PrologValidator
- Haskell (Genetic Algorithm): Reads SchedulingProblem JSON from stdin and outputs a candidate Schedule JSON to stdout. File: haskell/Main.hs
- Prolog (Constraint Validator): Reads Prolog facts from stdin, validates constraints, and outputs a JSON ValidationResult to stdout. File: prolog/validator.pl

Data Model (JSON) Examples
SchedulingProblem
{
  "courses": [ {"id": "C1", "name": "Algorithms"} ],
  "lectures": [ {"id": "L1", "courseId": "C1", "title": "Intro", "enrollment": 50} ],
  "rooms": [ {"id": "R1", "name": "Room A", "capacity": 60} ],
  "timeSlots": [ {"id": "T1", "day": "MON", "start": "09:00", "end": "10:00"} ]
}

Schedule
{
  "assignments": [ {"lectureId": "L1", "roomId": "R1", "timeSlotId": "T1"} ],
  "score": 0.5
}

ValidationResult
{
  "valid": false,
  "violations": [
    {"code": "capacity_exceeded", "message": "...", "lectureId": "L1", "roomId": "R1", "timeSlotId": "T1"}
  ]
}

Prolog Facts (Java -> Prolog)
PrologValidator.toFacts(problem, schedule) emits facts like:
room('R1', 60).
lecture('L1', 'C1', 50).
timeslot('T1', 'MON', '09:00', '10:00').
assignment('L1', 'R1', 'T1').

Prolog Constraints Implemented
- Capacity: Enrollment must not exceed room capacity (code: capacity_exceeded)
- Room double booking: No two different lectures in the same room and time slot (code: room_double_booked)
- Same course overlap: Lectures of the same course must not overlap in the same time slot (code: same_course_overlap)
Each violation returns a dict with code, message, lectureId, roomId, timeSlotId; Prolog produces a JSON object {valid, violations}.

Java Usage Examples
- Haskell GA invocation
CommandRunner runner = new DefaultCommandRunner();
HaskellGAClient ga = new HaskellGAClient(runner, List.of("haskell/ga-exec"), Duration.ofSeconds(10));
Schedule schedule = ga.generate(problem);

- Prolog Validator invocation
CommandRunner runner = new DefaultCommandRunner();
PrologValidator validator = new PrologValidator(
  runner,
  List.of("swipl", "-q", "-s", "prolog/validator.pl", "-t", "main"),
  Duration.ofSeconds(10)
);
ValidationResult result = validator.validate(problem, schedule);

Haskell GA Implementation Notes (haskell/Main.hs)
- Defines data types mirroring Java records (Course, Lecture, Room, TimeSlot, SchedulingProblem, Assignment, Schedule) with Aeson instances
- Reads SchedulingProblem from stdin (JSON), produces a trivial but valid Schedule for scaffolding
- Replace makeSchedule with real GA:
  - Chromosome: array/vector of (lectureId -> (roomId, timeSlotId)) gene mappings
  - Initialization: random valid or heuristic-based assignments
  - Fitness: negative weighted sum of constraint violations + soft preferences; optionally call Prolog to score, or re-implement constraint checks in Haskell for speed
  - Selection/crossover/mutation: standard GA operators; use tournament or roulette selection
  - Termination: max generations or plateau; output best Schedule with score

Prolog Validator (prolog/validator.pl)
- Reads facts from stdin and asserts them into dynamic predicates
- Collects violations per the rules above and prints JSON using json_write_dict
- Entry goal: main/0

Note on Prolog file directives
- If using SWI-Prolog, ensure directive syntax is with a single colon-dash (:-). If your local file shows ::- due to encoding or editor issues, replace with :-
  - :- module(validator, [main/0]).
  - :- use_module(library(readutil)).
  - :- use_module(library(http/json)).
  - :- dynamic room/2. etc.

Process Communication & Error Handling Best Practices
- Always set timeouts (see DefaultCommandRunner and client classes)
- Capture stdout and stderr; treat non-zero exit codes and blank outputs as errors
- Use stable, versioned I/O formats (JSON for GA, JSON for validator output, facts for validator input)
- Escape single quotes in facts (PrologValidator.esc)
- Validate inputs early; keep IDs consistent across components
- Prefer absolute/explicit commands via configuration (see src/main/resources/application.properties)

Scalability & Extensibility
- Encapsulate process calls behind interfaces (CommandRunner) to facilitate mocking and later migration to IPC/HTTP
- For larger problems:
  - Consider running Haskell GA as a long-lived service (HTTP/JSON) to amortize start-up
  - Pre-index lectures/rooms/time slots, and precompute compatible sets to prune search space
  - Offload pure constraint checks to Haskell during fitness to reduce roundtrips; keep Prolog as authoritative validator
- Extensible constraints: add new predicates in Prolog and corresponding codes/messages; deprecate softly by keeping backward compatibility in JSON schema

End-to-End Flow (Recommended)
1) Java serializes SchedulingProblem -> JSON
2) Java invokes Haskell GA (stdin = problem JSON) -> receives Schedule JSON
3) Java converts problem + schedule -> Prolog facts and invokes Prolog -> receives ValidationResult JSON
4) If invalid, iterate GA or adjust constraints/weights; if valid, persist/display

Configuration
See src/main/resources/application.properties for example entries:
- app.haskell.ga.command=haskell/ga-exec
- app.prolog.validator.command=swipl -q -s prolog/validator.pl -t main
- app.process.timeout.seconds=10

Testing Strategy
- Unit tests for JSON round-trips, GA client, Prolog validator, and fact generation (see src/test/...)
- Integration-like test using fakes to simulate external processes, enabling CI without Haskell/SWI-Prolog installations
- For full-system tests, add profiles that execute real Haskell/Prolog binaries if available in the environment

Troubleshooting
- If Prolog fails to start: verify SWI-Prolog is installed and directive syntax uses :- not ::-
- If GA fails: ensure haskell/Main.hs is built/executable and its command path is correct
- If JSON parsing fails: echo/print the exact stdout/stderr for diagnostics; ensure schemas match
