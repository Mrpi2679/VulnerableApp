# AGENTS.md

## Architecture tests

The project enforces its architecture and coding conventions with
[ArchUnit](https://www.archunit.org/) and
[Taikai](https://github.com/Enofex/taikai). The rules are defined in
`src/test/java/org/sasanlabs/ArchitectureTest.java` and applied to the
`org.sasanlabs` packages.

Architecture tests run as part of the normal `test` and `build` tasks, so a
violation fails the build in CI. Before submitting changes, run:

```bash
./gradlew test
```

To run only the architecture test:

```bash
./gradlew test --tests org.sasanlabs.ArchitectureTest
```

On Windows, use `gradlew.bat` instead of `./gradlew`. The CI workflow runs
`./gradlew clean build --no-daemon`, which also executes the architecture test.

Contributors and AI coding agents must ensure the architecture tests pass.
Do not bypass, disable, or exclude rules without documenting the reason in
`ArchitectureTest` (and, where appropriate, in the pull request). Known legacy
exceptions are listed in that class together with their justification.
