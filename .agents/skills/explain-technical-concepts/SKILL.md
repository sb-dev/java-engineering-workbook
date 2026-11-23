---
name: explain-technical-concepts
description: Answer technical questions and explain algorithms, Java behaviour, Spring wiring, and tests. Use when a learner asks how something works, why a result occurs, how two approaches differ, or for a hint while solving an exercise.
---

# Explain technical concepts

Answer the question in the first sentence. Use the learner’s example when possible. Define an unfamiliar term the first time it matters.

## Choose the evidence

- For a course question, open the named day’s lesson and the relevant module’s `exercise.md`. Use the contract to settle input rules, ordering, exceptions, and allowed complexity.
- For a question about actual behaviour, inspect the named class or test. Trace the relevant branch. If execution matters, run the narrowest applicable test. Distinguish an observed result from a prediction.
- For a Spring question, identify who creates the object and how its dependencies arrive. Use the module’s POM, annotations, scan boundaries, profiles and test configuration when these affect the answer.
- For a question outside the course, answer from the relevant code, specification, or versioned documentation. State an assumption if the answer depends on information you do not have.

## Match the answer to the question

- **Concept.** Give the rule, then one small example. For an algorithm, show the state that changes. Explain the condition that remains true if it helps explain correctness.
- **Comparison.** Use one input for both approaches. Explain the result or cost that changes the choice. Define the size variable in any complexity claim.
- **Debugging.** Connect the symptom to a line or configuration choice. Give one check that distinguishes the likely causes. State the expected observation for each relevant outcome.
- **Hint.** Read the matching hints file. Give the smallest clue that advances the learner’s current attempt. Leave the next step for them to try. When they explicitly ask for the solution, use the day’s walkthrough and the actual reference code.

Use a short trace, code fragment, or table only when it makes the mechanism easier to follow. Show what a test establishes and the case it leaves open when the distinction matters. Finish once the question is answered.

For example, if asked why binary search continues after a match in the first-index exercise, trace a duplicate input. Identify which index is saved and which indices can still improve it. If asked only for a hint, ask which half could contain an earlier match.
