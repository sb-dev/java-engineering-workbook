# Day 08 Java

Open this folder as a Maven project with JDK 21. Start with the [Java exercise guide](exercise.md).

```sh
sh ./mvnw test
```

This runs the environment check and any tests you add with normal `*Test` names. It does not call unfinished learner methods or the reference implementations.

Write your code under `training.day08.exercise`. Write your own tests under the matching test package. Each exercise states its API and test cases. Do not replace your imports with `solution` imports to make a test pass.

After your attempt, compare the separate `training.day08.solution` package. Run its checks explicitly:

```sh
sh ./mvnw -Dtest='*ReferenceCheck' test
```

Select one class with `-Dtest=TransferProcessorReferenceCheck` or the class named in the exercise. A passing reference check does not validate your implementation.

The [message history brief](exercises/m2-message-history.md) links to the Maven and standalone browser starters.

All storage in this pack is in memory. Tests cover the stated local behaviour. They do not prove persistence, cross-process coordination or production performance.
