# Java IntelliJ Debug Demo

A tiny Gradle Java 21 project showcasing functional programming (predicates, filters, collections) with unit tests, ready to debug in IntelliJ IDEA.

## Prereqs
- JDK 21 installed
- IntelliJ IDEA (Community or Ultimate)

## Project layout
- `src/main/java/demo/fp/Person.java` – immutable record with helper method
- `src/main/java/demo/fp/FilterUtils.java` – functional pipelines: filter, map, predicates
- `src/test/java/demo/fp/FilterUtilsTest.java` – JUnit 5 tests to drive and debug
- `build.gradle` – Gradle config using Java toolchain 21

## Try it in Terminal
```zsh
# from the project root
./gradlew test
```

## Open in IntelliJ and Debug
1. Open the project folder.
2. IntelliJ will detect Gradle; let it import.
3. In `FilterUtilsTest`, set a breakpoint on any line inside the methods under test, e.g., inside `filterAdults` pipeline.
4. Right-click the test class method and choose “Debug tests”.
5. Step through:
   - Step Into to dive into lambdas (use “Smart Step Into” to select a lambda).
   - Evaluate Expression to inspect stream contents: `sample.stream().filter(Person::isAdult).toList()`.
   - Use Watches for `hasTag` predicate.
6. Toggle “Trace Current Stream” (IntelliJ feature) to visualize operations.

## Notes on debugging lambdas and streams
- Prefer small, named predicates (as shown) to make step-through clearer.
- Use `map` to transform to names when inspecting output.
- Enable compiler debug info (already set in `build.gradle`).

## Extend
- Add more predicates: age ranges, composite predicates with `and`/`or`.
- Add property-based tests using jqwik.

