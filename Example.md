
# Programming Paradigms — Project Report (Style 3)

> **Course:** Programming Paradigms (SS 2025)  
> **Submission directory:** `project/` (place this report as `report.md` or export to PDF)  
> **Style chosen:** **Style 3 — Mixed declarative + imperative with interaction**

---

## 1) Admin

- **Group number:** `<fill in>`
- **Members:**
    - `<Name 1> (<role/primary tasks>)`
    - `<Name 2>`
    - `<Name 3>`
    - `<Name 4>`

---

## 2) Project Idea (Overview)

**One-paragraph pitch:** What problem are you solving? Who is the user? What is the core value?  
**Scope:** Briefly list the main features you implemented.  
**Why Style 3?** Summarize why splitting parts across declarative (e.g., Haskell/Prolog) and imperative (e.g., Python/Java/C++) made sense for this problem.

> Tip: Keep this concise (½–1 page).

---

## 3) Architecture & Project Structure

### 3.1 High-level architecture diagram
Describe how parts interact. Include a simple diagram (ASCII or embed an image). Show:
- Which components are **declarative** and which are **imperative**.
- How data flows between them (e.g., via CLI calls, FFI, sockets, files, HTTP, shared libraries).

### 3.2 Repository layout
```
project/
  ├─ README.md
  ├─ report.md (this file)
  ├─ scripts/               # automation (build/run/test)
  ├─ imperative/            # e.g., Python/Java/C++ sources
  ├─ declarative/           # e.g., Haskell/Prolog sources
  ├─ integration/           # glue code (if separate)
  ├─ tests/                 # unit/integration tests
  └─ assets/                # sample inputs/outputs
```

### 3.3 Interfaces and data formats
- API/CLI contracts between parts (commands, flags, exit codes, JSON schemas, file formats).
- Error handling and fallback logic.

---

## 4) Language Choices (Answer Q1)

**Prompt to answer:** *Why did you select the programming languages you used?*

Discuss both **technical** and **paradigm** reasons. Connect to the course lectures (suggested hooks):
- **Compilation & Interpretation:** How are your parts built and executed? (e.g., compiled Haskell vs. interpreted Python; build tooling; runtime implications)
- **Syntax & Semantics:** Where did declarative syntax simplify problem constraints or search? Where did imperative control flow help performance/IO?
- **Names & Scope:** Any key design around modules/namespaces, visibility, or avoiding shadowing?
- **Types:** Static vs. dynamic trade-offs; type-driven design in Haskell; use of algebraic data types vs. ad-hoc structures in the imperative part.

Example bullets you can adapt:
- *Declarative (Haskell/Prolog)*: succinct constraint solving / backtracking / purity / strong static types / pattern matching.
- *Imperative (Python/Java/C++)*: ecosystem libraries / performance for IO/GUI/ML / straightforward stateful orchestration.

---

## 5) Most Challenging Parts (Answer Q2)

Be concrete and technical. For each challenge, add **what you tried**, **what failed**, **what worked**, and **what you learned**.

Common Style 3 challenges you might address:
- Cross-language **interoperability** (FFI, process orchestration, encoding issues, performance overhead).
- **Data marshaling** (JSON/protobuf/plain text); choosing a stable schema.
- **Testing across the boundary**: deterministic seeds, golden files, property-based tests in the declarative part.
- **Build & tooling**: cabal/stack vs. pip/maven/gradle; CI runners and caching.
- **Debugging**: tracing in pure code vs. logging in stateful code.

---

## 6) Does it run and behave as expected? (Answer Q3)

- **Expected behavior:** short checklist of features and acceptance criteria.
- **Current status:** ✔️ works / ⚠️ partial / ❌ not working.
- **Known issues/limitations:** timeouts, edge cases, performance bottlenecks.
- **If not fully working:** explain the root cause and any workarounds.

---

## 7) Environment Setup & Running (Scripts + Tests)

> Provide clear, **copy-pasteable** commands. Prefer automation over prose.

### 7.1 Prerequisites
- OS tested: `<e.g., Ubuntu 22.04 / macOS 14 / Windows 11 WSL>`
- Toolchains:
    - Declarative: `<e.g., GHC 9.x / stack or cabal | SWI-Prolog>`
    - Imperative: `<e.g., Python 3.12 + venv | Java 21 | g++ 13>`
- Package managers: `<pip/cabal/stack/maven/gradle>`
- Shell: `<bash/powershell>`

### 7.2 One-shot setup
```bash
# From project/ :
./scripts/setup.sh
```

### 7.3 Build
```bash
./scripts/build.sh
```

### 7.4 Run
```bash
./scripts/run.sh --input assets/sample1.json --mode demo
```

### 7.5 Tests (unit + integration)
```bash
./scripts/test.sh
# or
./scripts/test.sh --filter declarative
./scripts/test.sh --filter imperative
./scripts/test.sh --filter integration
```

> Include some **golden tests** (expected input → output files) to validate cross-language interaction.
> For declarative components, consider **property-based tests** (e.g., QuickCheck) for invariants.

---

## 8) Documentation of Each Part

### 8.1 Declarative component(s)
- **Language & version:** `<Haskell/Prolog + version>`
- **Key modules/predicates:** list and short purpose.
- **Core ideas:** pure functions, ADTs, unification/backtracking, recursion patterns.
- **Complexity/performance notes:** what dominates runtime; how you optimized.

### 8.2 Imperative component(s)
- **Language & version:** `<Python/Java/C++ + version>`
- **Key packages/classes:** list and short purpose.
- **State & side-effects:** how you manage IO, concurrency, or mutation.
- **Complexity/performance notes:** hotspots, caching, parallelism.

### 8.3 Integration glue
- **Interface:** CLI/HTTP/FFI; command examples.
- **Serialization:** schema definition and examples.
- **Error handling:** validation, timeouts, retries.

---

## 9) Contributions

| Member | Main contributions | Secondary contributions | Lines/files/modules |
|-------|---------------------|-------------------------|---------------------|
| `<Name 1>` | `...` | `...` | `...` |
| `<Name 2>` | `...` | `...` | `...` |
| `<Name 3>` | `...` | `...` | `...` |

> Keep this honest and specific (features, modules, tests, docs, CI).

---

## 10) Reflection & Course Links (Optional but recommended)

Tie your work back to lecture topics with short, concrete observations:
- **Compilation vs. Interpretation:** How build/run choices affected dev speed & deployment.
- **Syntax:** Where declarative syntax improved clarity; parsing/ASTs if relevant.
- **Names & Scope:** Module boundaries, encapsulation, avoiding name capture.
- **Types:** Static guarantees vs. runtime checks; how types guided design; interop friction.

---

## 11) Appendix (Short)

- **Command reference** (all CLI flags).
- **Sample inputs/outputs**.
- **Benchmark snapshot** (if any).

---

*End of report*
