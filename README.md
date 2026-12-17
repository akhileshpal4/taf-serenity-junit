# TAF Serenity JUnit

A Java-based test automation framework for API and browser-based UI testing. It uses Serenity BDD with JUnit Jupiter, REST Assured, Selenium WebDriver, Jackson, and Gradle.

## What is covered

- **API:** Parameterized positive and negative checks for Swagger Petstore's `GET /pet/{petId}`, a Petstore security/non-functional case, and positive GET, POST, PUT, and DELETE scenarios against HTTPBin.
- **UI:** A parameterized GreenKart purchase flow that checks product quantities, checkout, country selection, and the order confirmation.
- **Unit tests:** Framework utilities for environment handling, test data, serialization, tags, and related helpers.

Test data is stored as JSON arrays and deserialized into API or UI test contexts. Data-driven scenarios can be tagged and filtered; framework extensions process test/context tags and report them through Serenity.

## Requirements

- Java 21
- Gradle is provided by the wrapper.
- Chrome and a compatible WebDriver for local UI runs. WebDriver auto-download is disabled; provide the driver through your local setup.
- Network access to the configured test applications and APIs.

## Run tests

Use `./gradlew` on macOS/Linux or `gradlew.bat` on Windows:

```shell
# Run functional API and UI test cases; Serenity aggregation follows the test task.
./gradlew clean test

# Run the framework's browser-free unit tests.
./gradlew unitTest

# Run both functional and unit tests.
./gradlew clean test unitTest

# Select an environment (the Gradle project default is uat).
./gradlew test -Denvironment=uat

# Filter data-driven cases by their data tag, or tests by JUnit tag.
./gradlew test -DdataTags=Priority-1
./gradlew test -Dtags=SomeJUnitTag

# Run a specific test class.
./gradlew test --tests "*PetPetIdFuncTest"
```

In the Windows examples, replace `./gradlew` with `gradlew.bat`. The `test` task is restricted to `testcases`; `unitTest` runs the separate `unittest` package.

## Environments and test data

Serenity environment configuration is in `src/test/resources/serenity.conf`. The Gradle project defaults to `uat`; override it with `-Denvironment=<name>`. Test data is resolved from `src/test/resources/testdata/<environment>/` using the test package and class name.

Currently tracked data is available for:

- **Petstore:** `dev`, `uat`, and `preprod` (positive, negative, and security cases).
- **HTTPBin:** `uat` (GET, POST, PUT, and DELETE).
- **GreenKart:** `uat` (single- and multiple-product purchases).

Although `prod` is recognized as an environment by the framework, no production test data is currently included. Ensure test data exists for the selected environment and that the relevant external service is available.

## Project layout

```text
src/test/java/com/akhilesh/test/
├── common/       # Shared test and tag constants
├── dataobjects/  # API/UI contexts and test tag models
├── endpoints/    # API endpoint abstractions, implementations, and response models
├── extensions/   # JUnit/Serenity tag and execution extensions
├── pages/        # UI page objects
├── steps/        # API and UI test steps
├── testcases/    # API and UI functional tests
├── unittest/     # Framework unit tests
└── utils/        # Environment, data, browser, serialization, and other helpers

src/test/resources/
├── serenity.conf
├── config.properties
└── testdata/     # Environment-specific JSON scenarios
```

The Java sources are under `src/test/java`, including the framework and its tests. Dependencies, Java version, test tasks, and Serenity Gradle configuration are defined in `build.gradle` and `gradle.properties`.

## Reports

The functional `test` task triggers Serenity report aggregation. The HTML report is generated at `target/site/serenity/index.html`.

## Jenkins

An optional Jenkins pipeline and its job/settings examples are in `config/pipelines/` and `config/settings/`. The pipeline uses a Jenkins shared library and Java 21; configure those in Jenkins before using it.

## Adding a data-driven test

1. Define an API or UI context under `dataobjects/`.
2. Add or reuse endpoint/page and step classes.
3. Add a parameterized test under `testcases/`.
4. Add a JSON array under `src/test/resources/testdata/<environment>/`, following the test package and class naming used by the existing data files.
