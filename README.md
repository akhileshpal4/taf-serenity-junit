# TAF Serenity JUnit Automation Framework

## Overview
This is a comprehensive test automation framework built using:
- **Serenity BDD 4.2.0** for reporting and test orchestration
- **JUnit 5** for test execution and parameterized testing
- **Selenium WebDriver 4.15.0** for UI automation
- **REST Assured 5.5.0** for API testing
- **Jackson 2.17.2** for JSON processing
- **Lombok 1.18.38** for reducing boilerplate code
- **Java 21** as the runtime

## Project Structure
```
src/test/java/com/akhilesh/test/
├── common/          # Base test classes and shared configurations
├── dataobjects/     # Test context and data objects with Lombok
│   ├── api/         # API test context classes
│   ├── common/      # Common test context classes
│   └── ui/          # UI test context classes
├── endpoints/       # API endpoint definitions and implementations
├── extensions/      # JUnit 5 extensions for test processing
├── pages/          # Page Object Model classes for UI automation
├── steps/          # Step definition classes
│   ├── api/         # API step definitions
│   └── ui/          # UI step definitions
├── testcases/      # Test classes
│   ├── api/         # API test classes with parameterized tests
│   ├── common/      # Common test base classes
│   └── ui/          # UI test classes
└── utils/          # Utility classes and controllers

src/test/resources/
├── serenity.conf    # Environment and WebDriver configuration
└── testdata/        # Test data in JSON format
    ├── dev/         # Development environment data
    ├── uat/         # UAT environment data
    └── preprod/     # Pre-production environment data
```

## Features

### Core Framework Features
- **Parameterized Testing**: Data-driven tests using JSON test data with TestContext classes
- **Environment Management**: Support for dev, uat, preprod environments
- **Cross-browser Support**: Chrome and Edge WebDriver configurations
- **Parallel Execution**: JUnit 5 parallel test execution support
- **Comprehensive Reporting**: Serenity BDD detailed HTML reports
- **Test Data Management**: Environment-specific JSON test data with Lombok data objects

### API Testing Features
- REST Assured integration with custom timeout configurations
- Endpoint abstraction with reusable API classes
- Response validation and error handling
- Parameterized API tests with test context data

### UI Testing Features
- Page Object Model with Selenium WebDriver
- Cross-browser testing (Chrome, Edge)
- Automated browser management with WebDriver options

## Prerequisites
- **Java 21** or higher
- **Chrome and/or Edge browser** installed
- **Gradle** (included via wrapper)

## Running Tests

### Basic Commands

**Run all tests:**
```bash
./gradlew clean test
```

**Run only API tests:**
```bash
./gradlew clean test --tests "*api*"
```

**Run only UI tests:**
```bash
./gradlew clean test --tests "*ui*"
```

**Run tests for specific environment:**
```bash
./gradlew clean test -Denvironment=uat
```

**Run tests with specific tags:**
```bash
./gradlew clean test -Dtags="Priority-1"
```

**Generate Serenity reports:**
```bash
./gradlew aggregate
```

### Environment Configuration

The framework supports multiple environments configured in `serenity.conf`:
- **default**: Uses reqres.in API and petstore.swagger.io
- **dev**: Development environment endpoints
- **uat**: User Acceptance Testing environment
- **preprod**: Pre-production environment

Each environment has its own:
- API base URLs
- RestAssured timeout configurations (150 seconds)
- Environment-specific test data

### Browser Configuration

**Default browser configuration (Chrome):**
- Auto-download enabled
- Starts maximized
- Accepts insecure certificates
- Headless mode available

**Edge browser support:**
- Similar configurations as Chrome
- Cross-browser testing capabilities

## Test Data Management

### JSON Test Data Structure
Test data is organized by environment and follows a consistent structure:

```json
[
  {
    "name": "Test case description",
    "tag": "Priority-1",
    "httpMethod": "GET",
    "petId": "1",
    "statusCode": 200,
    "expectedPetPetIdResponse": {
      "id": 1,
      "name": "doggie",
      "status": "available"
    }
  }
]
```

### TestContext Classes
- Use Lombok annotations (`@Data`, `@EqualsAndHashCode`)
- Jackson annotations for JSON processing (`@JsonIgnoreProperties`)
- Extend base context classes for shared functionality
- Environment-specific test data loading

## Adding New Tests

### API Tests
1. **Create endpoint class** in `endpoints/` package extending `AbstractEndpoint`
2. **Create test context** in `dataobjects/api/` with Lombok annotations
3. **Create step definitions** in `steps/api/` package
4. **Create parameterized test class** in `testcases/api/` extending `BaseApiTest`
5. **Add test data** to appropriate environment folders (Positive/Negative JSON files)

Example test class structure:
```java
@ExtendWith(SerenityJUnit5Extension.class)
public class PetPetIdFuncTest extends BaseApiTest {
    
    @ParameterizedTest(name = "{0}")
    @MethodSource(TEST_DS_POSITIVE)
    void testPositiveScenarios(ApiTestContext context) {
        // Test implementation
    }
    
    @ParameterizedTest(name = "{0}")
    @MethodSource(TEST_DS_NEGATIVE)
    void testNegativeScenarios(ApiTestContext context) {
        // Test implementation
    }
}
```

### UI Tests
1. **Create page object** in `pages/` package using Page Object Model
2. **Create UI context** in `dataobjects/ui/` with test data structure
3. **Create step definitions** in `steps/ui/` package
4. **Create test class** in `testcases/ui/` package
5. **Add test data** to appropriate environment folder

## Project Configuration

### Gradle Dependencies
- Serenity BDD with JUnit 5 integration
- Selenium WebDriver with Chrome/Edge support
- REST Assured for API testing
- Jackson for JSON processing
- Lombok for code generation
- JUnit Platform Suite API for test organization

### Build Features
- Java 21 toolchain
- Duplicate resource handling
- Parallel test execution
- Comprehensive test reporting
- Environment property management

## Reports
After test execution, Serenity generates detailed HTML reports in:
- `target/site/serenity/` - Comprehensive test reports with screenshots and logs
- Interactive reports with test execution details, timings, and results

## Troubleshooting

### Common Issues
1. **Environment property undefined**: Ensure all properties are defined in each environment section of `serenity.conf`
2. **Jackson annotation errors**: Verify Jackson dependencies are properly configured in `build.gradle`
3. **Gradle path null pointer**: Clean build directory and refresh Gradle dependencies
4. **Duplicate serenity.conf**: Resolved with `duplicatesStrategy = DuplicatesStrategy.EXCLUDE`

### Dependency Management
The framework uses explicit dependency versions and BOM (Bill of Materials) for consistent library versions across all modules.
