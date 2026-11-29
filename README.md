# Java and Spring pairing practice

Start with [Day 1](day-01/EXERCISES.md). Each day has a Java module and a Spring module. Open the root `pom.xml` in your IDE to import all sixteen modules. Set both the project SDK and the Maven runner to **JDK 21**.

| Day | Java lesson and challenge | Spring exercise |
| --- | --- | --- |
| [1](day-01/EXERCISES.md) | [Java basics, complexity and binary search](day-01/LESSON.md) | [Constructor injection and a direct unit test](day-01/spring/exercise.md) |
| [2](day-02/EXERCISES.md) | [Stacks, queues and delimiter matching](day-02/LESSON.md) | [Bean configuration and Mockito](day-02/spring/exercise.md) |
| [3](day-03/EXERCISES.md) | [Hash tables and transaction grouping](day-03/LESSON.md) | [GET endpoint and MVC slice test](day-03/spring/exercise.md) |
| [4](day-04/EXERCISES.md) | [Comparators and stable mergesort](day-04/LESSON.md) | [POST request validation](day-04/spring/exercise.md) |
| [5](day-05/EXERCISES.md) | [Partitioning and top-K with a heap](day-05/LESSON.md) | [Repository queries with JPA and H2](day-05/spring/exercise.md) |
| [6](day-06/EXERCISES.md) | [Binary search trees and time-range queries](day-06/LESSON.md) | [HTTP exception handling](day-06/spring/exercise.md) |
| [7](day-07/EXERCISES.md) | [Union-Find and connectivity events](day-07/LESSON.md) | [Configuration binding and integration tests](day-07/spring/exercise.md) |
| [8](day-08/EXERCISES.md) | [Pairing mocks and system-design patterns](day-08/LESSON.md) | [Transfer HTTP mapping and MockMvc](day-08/spring/idempotent-transfer-http-mapping.md) |

## Work through a day

1. Open the day’s `EXERCISES.md` for the session order. Read `LESSON.md` for the concepts and worked examples. On Day 8, complete the two coding mocks before opening the lesson. The [practice drills](day-08/java/exercise.md#practice-drills) and Spring companion are optional.
2. Find the contracts in the day's Java and Spring exercise briefs. Days 1 and 2 ask you to create classes. Later days supply skeletons. Write tests against the practice classes.
3. If you get stuck, open `HINTS.md` at the relevant exercise and read one level.
4. Record your results in `REVIEW.md`. Then open `SOLUTIONS.md` for the reasoning and links to the reference code.

## Run tests

From the repository root, run the following commands. The Maven wrapper downloads Maven and the required dependencies on first use.

```sh
# Run the setup tests and any practice tests you have written.
./mvnw test

# Work on a single module.
./mvnw -pl day-03/java test

# Run the supplied reference checks for one day.
./mvnw -pl day-03/java,day-03/spring -Dtest='*ReferenceCheck' test

# Run every reference check.
./mvnw -Dtest='*ReferenceCheck' test
```

On Windows PowerShell, replace `./mvnw` with `.\mvnw.cmd`. The same test commands also work inside an individual module without `-pl`. Setup tests check the supplied starter. A passing reference suite checks the supplied answer. Use your own tests or the optional exercise checks to verify your implementation.

## Ask a technical question

Open the extracted repository in Codex to use the [technical explanation skill](.agents/skills/explain-technical-concepts/SKILL.md). For example, ask “Why does Day 4 take the left item when priorities tie?” or “Give me one hint for Day 3’s conflicting transaction IDs.” Mention the day and whether you want a hint, a trace, or a full explanation.

[Original training materials in Google Drive](https://drive.google.com/drive/folders/1mJPS5-hY8xx1x45zlcLtXH7fFfk8S2p-)
