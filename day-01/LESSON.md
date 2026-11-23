# Day 1 — Java programming model and algorithm analysis

## 15-minute reading · Princeton Algorithms, Part I: §§1.1 and 1.4

Use this note for the Java typing drills and binary-search challenge. The exercise pack contains the tasks and tests.

## Java essentials

* **Methods.** A class groups methods and data. A static method belongs to the class; you can call it without creating an instance. A method declares its return type and parameter types.

```java
public static boolean isEven(int value) {
    return value % 2 == 0;
}
```

* **Types.** An int is a 32-bit signed value. A boolean is true or false.  
* **Strings.** String values are immutable: their contents cannot change. Use StringBuilder when building text through repeated appends.  
* **Arrays.** An int\[\] holds integers. Valid indices are 0 to values.length \- 1. Use values.length, not values.length(). An invalid index causes ArrayIndexOutOfBoundsException.  
* **Loops.** A for loop has an initial value, continuation condition and update. Use an enhanced for loop when you do not need the index.

```java
for (int index = 0; index < values.length; index++) {
    // Read values[index]
}
```

* **Passing arguments.** Java passes argument values by value. For an array, the copied reference points to the same array. A method can change its elements, so respect any no-mutation rule.

## How to analyse an algorithm

Let n be the number of input elements. Count how operations grow with n. This tells you more about scaling than one timing measurement.

The examples below show approximate growth, not exact running times.

| Complexity | Typical example | If n doubles |
| :---- | :---- | :---- |
| O(1) | Fixed operations | About the same |
| O(n) | Full array scan | About 2× the work |
| O(log n) | Halve candidates repeatedly | About one more step |
| O(n²) | Two full nested loops | About 4× the work |

Worst-case time describes the most work for a valid input of size n. Extra space counts temporary memory, excluding input and output. A few integer variables use O(1) extra space.

## Why binary search works

Binary search requires a sorted array. Compare the target with the middle element. Sorted order lets you discard the half that cannot contain it.

1. Search for 22 in \[4, 9, 13, 22, 31\]. The middle value is 13 at index 2. Discard indices 0–2.  
2. Search indices 3–4. The middle value is 22 at index 3. Return 3.  
* **Invariant.** A condition that stays true after each step. Here, if the target exists, a matching index remains in the current search interval.  
* **Progress.** Each failed comparison removes the inspected position and the half that cannot match. The interval becomes smaller.  
* **Termination.** Stop when a match is found or no candidate indices remain.

Iterative binary search takes O(log n) worst-case time and O(1) extra space.

## Day 1 rules

* **Sorted input.** The array is already sorted. Checking the whole array costs O(n) and would make an O(log n) lookup slower.  
* **Null input.** Throw IllegalArgumentException for a null array.  
* **Missing target.** Return \-1 if the target is absent.  
* **No mutation.** Do not change the input array.  
* **Duplicates.** The core search may return any matching index. The extension must return the first index, still in O(log n) time.

## Cases to test

* Empty and single-element arrays; null input.  
* Missing values; matches at the first and last positions.  
* Duplicates, negative values and integer limits.  
* Check that the input array stays unchanged.

Source: Princeton Algorithms, 4th Edition — §1.1 Programming Model and §1.4 Analysis of Algorithms. The test and null-input rules are adapted to this interview exercise.
