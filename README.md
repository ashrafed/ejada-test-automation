<img src="src/main/resources/images/ejada-logo.png" alt="Ejada logo" width="70">

# Ejada Test Automation Framework

**Built for Ejada by Ashraf Ali**, for the Test Automation Assignment of the Testing Center of Excellence.

![Java](https://img.shields.io/badge/Java-25%2B-orange)
![SHAFT Engine](https://img.shields.io/badge/SHAFT%20Engine-10.4-blue)
![Selenium](https://img.shields.io/badge/Selenium-4.55.0-43B02A)
![Appium](https://img.shields.io/badge/Appium%20Java%20Client-11.1.0-662D91)
![REST Assured](https://img.shields.io/badge/REST%20Assured-6.3.0-brightgreen)
![TestNG](https://img.shields.io/badge/TestNG-7.12.0-red)
![Allure](https://img.shields.io/badge/Report-Allure-yellow)

Ejada is one Java framework that tests **APIs, websites and mobile apps**. All three share the same design, configuration file, commands and report.

| Platform | Application under test | Tool | Test runs |
|---|---|---|---|
| API | [Simple Books API](https://github.com/vdespa/introduction-to-postman-course/blob/main/simple-books-api.md) | REST Assured | 23 |
| Web | [SauceDemo](https://www.saucedemo.com) | Selenium | 6 |
| Mobile | [Sauce Labs sample Android app](https://github.com/saucelabs/sample-app-mobile) | Appium | 3 |

## Demo

The checkout test runs in Chrome, then the Allure report opens by itself.

![Checkout test run and Allure report](src/main/resources/images/Demo-run.gif)

## Highlights

- **One framework, three platforms.** Run them together or separately with one parameter.
- **Page Object Model.** Locators and actions are in one place, and tests only call them and check the result.
- **External configuration.** URLs, browser and app are in one file, not in the code.
- **Ready for CI/CD.** Any setting can be passed as a parameter from GitHub Actions, Jenkins or another server.
- **One Allure report** for all platforms. It opens by itself when the run ends.
- **Easy to extend.** New pages, APIs and screens follow the same three steps.

## Quick start

| Tool | Version | Needed for | Check with |
|---|---|---|---|
| Java JDK | 25 or newer | Everything | `java -version` |
| Maven | 3.9 or newer | Everything | `mvn -version` |
| Node.js | 24 LTS | Allure report and Appium | `node -v` |
| Chrome or Firefox | Current | Web tests | |
| Android SDK, emulator and Appium | See [Mobile setup](#mobile-setup) | Mobile tests | `adb devices` |

```bash
git clone https://github.com/ashrafed/ejada-test-automation.git
cd ejada-test-automation
mvn clean test
```

The first run downloads the libraries, so it takes longer. If Appium is not running, the mobile tests are skipped and the API and web tests still run.

## Run the tests

| Goal | Command |
|---|---|
| All platforms | `mvn clean test` |
| API only | `mvn clean test "-DtestType=apis"` |
| Web only | `mvn clean test "-DtestType=web"` |
| Mobile only | `mvn clean test "-DtestType=mobile"` |
| Web on Firefox | `mvn clean test "-DtestType=web" "-DtargetBrowserName=firefox"` |
| Web without a browser window | `mvn clean test "-DtestType=web" "-DheadlessExecution=true"` |
| One class | `mvn clean test "-Dtest=CheckoutTest"` |

In IntelliJ IDEA, open the folder that contains `pom.xml`. Then right-click `tests`, `tests.apis`, `tests.web` or `tests.mobile` and choose **Run**.

## Tech stack and versions

| Tool | Version | Used for |
|---|---|---|
| SHAFT Engine | 10.4.20261227 | Test framework that connects all the tools below |
| Selenium | 4.55.0 | Controls the browser in the web tests |
| Appium Java Client | 11.1.0 | Controls the Android app in the mobile tests |
| REST Assured | 6.3.0 | Sends the API requests |
| TestNG | 7.12.0 | Runs the tests and supplies their data sets |
| Allure Java | 3.2.0 | Records the results |
| Allure CLI | 3.34.1 | Builds the HTML report |
| JsonPath | 3.0.0 | Reads values from JSON responses |
| Maven Compiler Plugin | 3.16.0 | Compiles the code |
| Maven Surefire Plugin | 3.5.6 | Runs the tests from Maven |
| AspectJ Weaver | 1.9.27 | Lets Allure record the steps |

SHAFT Engine is the latest release at the time of writing. Selenium, Appium, REST Assured and Allure come with it, in versions that were released to work together. To update them, change `shaft.version` in `pom.xml`. To see every library, run `mvn dependency:tree`.

## Architecture

```
                 custom.properties
            URLs, browser, app and report
                         |
        +----------------+----------------+
        |                |                |
     ApiBase          WebBase         MobileBase       Setup and cleanup
        |                |                |
    API classes     Page classes    Screen classes     Requests, locators, actions
        |                |                |
    API tests        Web tests      Mobile tests       Test data and assertions
        |                |                |
        +----------------+----------------+
                         |
                   Allure report
```

### Page Object Model

Every platform has the same three layers:

| Layer | API | Web | Mobile |
|---|---|---|---|
| Base: shared setup | `ApiBase` | `WebBase` | `MobileBase` |
| `src/main`: how to do it | `OrdersApi` | `LoginPage` | `LoginScreen` |
| `src/test`: what to check | `OrdersTest` | `LoginTest` | `MobileLoginTest` |

**The page** holds the locators and actions:

```java
private final By loginButton = By.id("login-button");
private final By errorMessage = By.cssSelector("[data-test='error']");

public String getErrorMessage() {
    return driver.element().get().text(errorMessage);
}
```

**The test** calls the page and checks the result:

```java
loginPage.login(testData.get(dataSet + ".username"), testData.get(dataSet + ".password"));
SHAFT.Validations.assertThat().object(loginPage.getErrorMessage())
        .isEqualTo(testData.get(dataSet + ".expectedErrorMessage"))
        .perform();
```

If a button changes on the website, only its page class changes. The tests stay the same.

### Project structure

```
src
├── main
│   ├── java
│   │   ├── apis                 ApiBase, AuthApi, BooksApi, OrdersApi, StatusApi
│   │   ├── web
│   │   │   ├── base             WebBase
│   │   │   ├── login            LoginPage
│   │   │   ├── products         ProductsPage, Product
│   │   │   └── checkout         CartPage, CheckoutPage, OverviewPage, OrderCompletePage
│   │   ├── mobile
│   │   │   ├── base             MobileBase
│   │   │   ├── login            LoginScreen
│   │   │   └── products         ProductsScreen
│   │   └── utils                ReportOpener
│   └── resources
│       ├── images               Ejada logo, demo GIF
│       └── properties           custom.properties
└── test
    ├── java/tests
    │   ├── apis                 AuthTest, BooksTest, OrdersTest, StatusTest
    │   ├── web                  LoginTest, CheckoutTest
    │   └── mobile               MobileLoginTest
    └── resources
        ├── apps                 Android APK
        └── testDataFiles        Test data in JSON (web, mobile)
```

### Design decisions

| Decision | Reason |
|---|---|
| Settings are outside the code | The same tests run on another environment without a code change |
| Each test prepares its own data and session | Tests do not depend on each other or on their order |
| Login data is in JSON, and one test runs once for each data set | A new case needs new data, not a new test |
| The most expensive products are found by reading the prices | The test still works if products or prices change |
| API updates and deletes are followed by a GET | It proves that the change was saved, not only accepted |
| Mobile tests are skipped without Appium | Anyone can run the project, even without an emulator |
| TestNG is fixed at 7.12.0 | IntelliJ IDEA 2026.2 cannot start tests with 7.13.0 |

## Configuration

All settings are in `src/main/resources/properties/custom.properties`:

| Property | Meaning | Default |
|---|---|---|
| `apiBaseUrl` | API under test | `https://simple-books-api.click` |
| `baseURL` | Website under test | `https://www.saucedemo.com` |
| `targetBrowserName` | `chrome` or `firefox` | `chrome` |
| `headlessExecution` | Runs without a browser window | `false` |
| `appiumServer` | Address of the Appium server | `127.0.0.1:4723` |
| `androidApp` | Path of the APK | `src/test/resources/apps/...` |
| `openReportAfterRun` | Opens the report when the run ends | `true` |
| `allure.customLogo` | Logo in the report | `src/main/resources/images/ejada-logo.png` |
| `allure.customTitle` | Title of the report | `Ejada Test Automation Report` |

A value passed in the command replaces the value in the file for that run:

```bash
mvn clean test "-DtestType=apis" "-DapiBaseUrl=https://staging.example.com"
```

## CI/CD

A CI server needs no code change. It runs the same Maven command and passes its own parameters.

**Jenkins.** Create a job with the parameters `TEST_TYPE`, `BROWSER` and `BASE_URL`, then use them in the build step:

```bash
mvn clean test "-DtestType=$TEST_TYPE" "-DtargetBrowserName=$BROWSER" "-DbaseURL=$BASE_URL" "-DheadlessExecution=true" "-DopenReportAfterRun=false"
```

**Mobile in CI.** The server also needs an emulator or a device farm. Pass its address with `-DappiumServer`, as `host:port`.

## Test coverage

### API: 23 tests

| Endpoint | Covered cases |
|---|---|
| GET `/status` | Status is OK, response is JSON |
| GET `/books` | All books, filter by each type, limit, invalid type, limit above the maximum |
| GET `/books/:bookId` | Correct book, book details, book that does not exist |
| POST `/orders` | Valid order, no token, book that does not exist |
| GET `/orders` | The created order is in the list |
| GET `/orders/:orderId` | Correct order, order that does not exist |
| PATCH `/orders/:orderId` | Customer name is changed |
| DELETE `/orders/:orderId` | Order is removed, order that does not exist |
| POST `/api-clients/` | New client, registered email, invalid email |

### Web: 6 test runs

| Scenario | Checks |
|---|---|
| Invalid login, 4 data sets | Error message for wrong credentials, locked user, missing username and missing password |
| Valid login | The products page opens |
| Buy the two most expensive products | Cart content, total before taxes, overview URL, thank you and dispatch messages |

### Mobile: 3 test runs

| Scenario | Checks |
|---|---|
| Valid login | The products screen opens |
| Invalid login, 2 data sets | Error message for wrong credentials and locked user |

## Test report

SHAFT creates one HTML file in `allure-report` after every run, and `ReportOpener` opens it in the default browser on Windows, macOS or Linux. For every test it shows the steps, the screenshots or API requests and responses, and the expected and actual values when a test fails.

## Mobile setup

Do this once:

1. Install [Android Studio](https://developer.android.com/studio). Use an SDK path without spaces, such as `C:\Android\Sdk`.
2. In **Device Manager**, create and start an emulator with API 34 and an x86_64 image.
3. Set `ANDROID_HOME` to the SDK folder and `JAVA_HOME` to the JDK folder. Add `platform-tools` from the SDK to `PATH`.
4. Install Appium and its Android driver, then check the setup:

   ```bash
   npm install -g appium
   appium driver install uiautomator2
   appium driver doctor uiautomator2
   ```

Before each mobile run:

1. Start the emulator and check that `adb devices` lists it.
2. Run `appium` in a separate terminal and keep it open.
3. Run `mvn clean test "-DtestType=mobile"`.

The APK is included in the project, and Appium installs it on the device.

## Extend the framework

The design sets no limit on the number of tests, pages or APIs. Each new feature follows the same steps:

| Step | API | Web | Mobile |
|---|---|---|---|
| 1. Add the class in `src/main` | `UsersApi` in `apis` | `ProfilePage` in `web.profile` | `ProfileScreen` in `mobile.profile` |
| 2. Add the data | In the test | JSON in `testDataFiles/web` | JSON in `testDataFiles/mobile` |
| 3. Add the test in `src/test` | Extends `ApiBase` | Extends `WebBase` | Extends `MobileBase` |

## Troubleshooting

| Problem | Solution |
|---|---|
| `release version 25 not supported` | Maven uses an older Java. Set `JAVA_HOME` to JDK 25 or newer |
| `The Allure report was not created` | Install Node.js, restart the terminal or IDE, and run again |
| Mobile tests are skipped | Start the server with the command `appium` |
| `no Android device is connected` | Start the emulator and check `adb devices` |
| API or web tests fail with a connection error | Check that the URLs in `custom.properties` open in your browser |

---

The Ejada name and logo belong to Ejada.