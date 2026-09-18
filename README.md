# U-Fund: **\_** _replace with your particular fundraising type_ **\_**

# Modify this document to expand any and all sections that are applicable for a better understanding from your users/testers/collaborators (remove this comment and other instructions areas for your FINAL release)

An online U-Fund system built in Java **21** and **\_ _replace with other platform requirements_ \_**

## Team

- Maksim Straus
- Dylan Masters
- Adnan Heganovic
- Ethan Wilson
- Rumesh Gus
- Thomas Wilson

## Prerequisites

- Java **25** (Make sure to have correct JAVA_HOME setup in your environment)
- Maven
- _add any other tech stack requirements_

## How to run it

1. Clone the repository and go to the root directory.
2. Execute `mvn compile exec:java`
3. Open in your browser `http://localhost:8080/`
4. _add any other steps required or examples of how to use/run_

## Known bugs and disclaimers

(It may be the case that your implementation is not perfect.)

Document any known bug or nuisance.
If any shortcomings, make clear what these are and where they are located.

## How to test it

The Maven build script provides hooks for run unit tests and generate code coverage
reports in HTML.

To run tests on all layers together do this:

1. Execute `mvn clean test jacoco:report`
2. Open in your browser the file at `PROJECT_API_HOME/target/site/jacoco/index.html`

To run tests on a single layer do this:

1. Execute `mvn clean test-compile surefire:test@layer jacoco:report@layer` where `layer` is one of `api`, `business`, `persistence`
2. Open in your browser the file at `PROJECT_API_HOME/target/site/jacoco/{api, business, persistence}/index.html`

To run tests on all the layers in isolation do this:

1. Execute `mvn exec:exec@tests-and-coverage`
2. To view the API layer tests open in your browser the file at `PROJECT_API_HOME/target/site/jacoco/api/index.html`
3. To view the Business layer tests open in your browser the file at `PROJECT_API_HOME/target/site/jacoco/business/index.html`
4. To view the Persistence layer tests open in your browser the file at `PROJECT_API_HOME/target/site/jacoco/persistence/index.html`

\*(Consider using `mvn clean verify` to attest you have reached the target threshold for coverage)

## How to generate the Design documentation PDF

1. Access the `PROJECT_DOCS_HOME/` directory
2. Execute `mvn exec:exec@docs`
3. The generated PDF will be in `PROJECT_DOCS_HOME/` directory

## How to setup/run/test program

1. Tester, first obtain the Acceptance Test plan
2. IP address of target machine running the app
3. Execute **\_\_\_\_**
4. ...
5. ...

## License

MIT License

See LICENSE for details.
