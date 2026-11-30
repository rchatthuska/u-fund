---
geometry: margin=1in
---

# _Cleaning the Lake of America_ Design Documentation

## Team Information

- Team name: Team 1A
- Team members
  - Maksim Straus
  - Dylan Masters
  - Adnan Heganovic
  - Ethan Wilson
  - Rumesh Gus
  - Thomas Wilson

## Executive Summary

Cleaning the Lake of America is a web-based donation and volunteer coordination platform that connects community members with local organizations in need of support. The application allows helpers to browse, search for, and fund needs, while administrators manage and maintain those needs through a dedicated management interface. By providing a centralized system for tracking monetary, physical, and volunteer needs, the platform simplifies the process of matching available community resources with organizations that require assistance.

### Purpose

Cleaning the "Lake of America" is a platform that allows people to support the cleaning of "Lake of America" by fulfilling needs needed to clean the lake. Users can create helper accounts and fulfill needs created by admins. Users can also share needs with each other to encourage others to fulfill needs.

### Glossary and Acronyms

> _**[Sprint 2 & 4]** Provide a table of terms and acronyms._

| Term | Definition  |
| ---- | ----------- |
| SPA  | Single Page |

## Requirements

This section describes the features of the application.

### Definition of MVP

The Minimum Viable Product (MVP) for Cleaning the Lake of America provides the core functionality needed for community members to discover and support charitable needs while allowing managers to administer the needs catalog. Users can browse, search, and view details for available needs, add needs to a funding basket, and fund selected needs. Managers can create, edit, and remove needs through a dedicated management interface. The system also supports user authentication, allowing helpers and managers to log in and access functionality relevant to their roles. Data persistence is provided to maintain needs, user information, and funding basket contents across sessions.

### MVP Features

#### Epic 1: View Cupboard

- View all available needs in a list or grid.
- Search for specific needs.
- View detailed information about a need.
- Access fundraiser and need-specific pages.

#### Epic 2: Manage Cupboard

- Create new needs.
- Edit existing needs.
- Delete fulfilled or outdated needs.
- Manage needs through administrator interfaces and modals.

#### Epic 3: Manage Funding Basket

- Add needs to the funding basket.
- View funding basket contents.
- Search within the funding basket.
- Remove needs from the funding basket.
- Fund needs through the checkout process.
- Persist funding basket contents between sessions.

#### Epic 4: User Authentication

- Log in as a Helper or Manager.
- Create user accounts.
- Change passwords.
- Maintain login state across sessions.
- Log out of the application.

#### Epic 5: User Interface

- Provide consistent layouts across pages.
- Display needs in an intuitive grid-based interface.
- Use confirmation dialogs for important actions.
- Support navigation between application features.

#### Epic 6: Data Persistence

- Persist cupboard data between application restarts.
- Maintain funded and available need information.
- Preserve user and application data across sessions.

### Enhancements

#### Need Card Images

Need cards can now have images. When an admin creates a need, they have the option to upload an image to represent the need. This image will then be visible to all users on the need list page and visible to helpers on the need in their basket.

#### Sharing Needs

Needs now have share button which copy a link to the need to the users clipboard. The link can be shared with others. The link leads to a page dedicated to that need which gives all the information relating to the need, shows the needs image if it has one, and shows which users supported the need and how much they contributed to fulfilling the need.

#### Authentication

Accounts now require a username and password to login. A login request is sent to the backend with a username and password, the password is hashed and an account created if the user is new, if now the password is checked against the existing hash of the user. If the passwords match a JWT is returned to the frontend allowing users to make authorized requests and access data linked to their account like their basket or admin privileges.

## Application Domain

This section describes the application domain.

Every User logs in with a username and password, and the password is stored as a salted hash. The "admin" account is the Manager, who creates, updates, and deletes Needs in the Cupboard. Every other account is a Helper, who browses Needs, adds them to a Funding Basket, and checks out. Each checkout creates one Donation per Need, recording which helper gave how much to which Need.

The main domain entities are Needs and Funding Baskets. A Need represents something that helpers can contribute toward. There are three types of Needs: MonetaryNeed, PhysicalNeed, and VolunteerNeed. Each type tracks its own requirements and how much has already been provided.

Each helper has a Funding Basket that stores the IDs of the Needs they want to fund along with the amount they want to contribute. The same Need can appear in multiple helpers' baskets. The Funding Basket does not directly modify Need objects. During checkout, the selected Needs are updated with the helper's contributions, and the basket is cleared after a successful checkout.

![Domain Model](domain-model.png)

> _**[Sprint 2 & 4]** Provide a high-level overview of the domain for this application. You
> can discuss the more important domain entities and their relationship
> to each other._

## Architecture and Design

This section describes the application architecture.

### Summary

The following Tiers/Layers diagram shows a high-level view of the webapp's architecture.
**NOTE**: detailed diagrams are required in later sections of this document.

![The Tiers & Layers of the Architecture](architecture-tiers-and-layers.png)

The web application is built using the **Presentation** (frontend), **Application** (backend) and **Data** tiers.

The **Presentation tier** is a client-side single-page application (SPA) built with Angular, HTML, CSS and TypeScript. Its _pages_ (Home and Basket) are made of reusable _view components_ such as the need card, the login modal and the toast messages. Components never call the backend directly. They use _client services_ (`NeedService`, `BasketService`, `AuthService`), which send HTTP requests to the REST API. An _interceptor_ adds the logged-in user's token to every request as an `Authorization: Bearer` header, and a _route guard_ keeps logged-out users away from the basket page.

The **Application tier** is a Spring Boot REST API written in Java, organized into three layers:

- The **API layer** contains the REST controllers. Each controller receives HTTP requests, passes the work to a service, and returns a typed `ResponseEntity`. Errors are not handled in each controller. Controllers throw custom exceptions, and a single `ErrorHandler` (`@RestControllerAdvice`) turns them into the right status code with a JSON body such as `{"message": "Need not found"}`.
- The **Business layer** contains the services, which hold the application's rules: for example, a need cannot be added to a basket beyond what is still needed, and checkout funds only what each helper chose. It also contains the model classes: the abstract `Need` and its subclasses `PhysicalNeed`, `MonetaryNeed` and `VolunteerNeed`.
- The **Persistence layer** contains the repositories. Each repository is defined by an interface, and its file-based implementation is the only code that knows how the data is stored.

The **Data tier** stores the application's data in two JSON files: `needs.json` for the cupboard and `fundingbasket.json` for every helper's funding basket. The repositories load each file into memory when the server starts and write it back after every change (see [Data Tier](#data-tier)).`

### Overview of User Interface

This section describes the web interface and flow; this is how the user views and interacts with the web application.

![Replace with your First concept of a layout for a mayor page in the User Interface](draft-layout-ui.png)

### Summary

You will have a login page and login flow. Once you're logged in, you're sent to the main cupboard page.

On the cupboard, you have a search bar and are able to browse/search through all the needs. You can click on them to focus them, or you can click on the funding button directly as a helper, or it's hidden for admins.

Admins don't see the funding button, and don't have a funding bas`ket link in the header. Instead, they have a manage needs header button, which lets them edit needs.

The funding basket page looks similar to the cupboard, but now also has a "fund all needs" button at the top to fund all needs and the "add to funding basket" is now replaced with a "remove from basket" at the bottom.

Admins have a list of all the needs, except now there's an edit button under the needs instead of add to basket which opens a view to edit all the fields of the type, or to delete it.

> (Add low-fidelity mockups prior to initiating your **[Sprint 2]** work so you have a good idea of the user interactions.) Eventually replace with representative screenshots of your high-fidelity results as these become available and finally include future recommendations improvement recommendations for your **[Sprint 4]**

### Presentation Tier

> _**[Sprint 4]** Provide a summary of the Presentation Tier UI of your architecture.
> Describe the types of components in the tier and describe their
> responsibilities. This should be a narrative description, i.e. it has
> a flow or "story line" that the reader can follow._

The Presentation Tier consists of React components responsible for displaying needs, collecting user input, and communicating with backend services. Major UI components include pages such as Home and reusable components such as NeedCard, which present need information and allow users to interact with the system. Service components, including BasketService and MessageService, handle communication with backend APIs and provide feedback to users. Managers can create, edit, and delete needs through management interfaces, while Helpers can browse needs, manage their funding basket, and fund selected needs. Together, these components provide a consistent and responsive user experience while delegating business logic and data management responsibilities to the backend.

> _**[Sprint 4]** You must provide at least **2 sequence diagrams** as is relevant to a particular aspects
> of the design that you are describing. (**For example**, in a shopping experience application you might create a
> sequence diagram of a customer searching for an item and adding to their cart.)
> As these can span multiple tiers, be sure to include the round-trip, starting at an HTTP request from the client-side (frontend), covering steps through the server-side (backend) and reaching data storage
> to help illustrate the end-to-end flow._

![Create Need Sequence Diagram](CreateNeedSequenceDiagram.png)
![Add Need to Funding Basket Sequence Diagram](AddNeedToBasketSequenceDiagram.png)

The following images are the class diagrams of each section of the application layer.

![API Layer Class Diagram](api-layer-class-diagram.png)


![Business Layer Class Diagram](business-layer-class-diagram.png)


![Persistence Layer Class Diagram](persistence-layer-class-diagram.png)


### Application Tier

> _**[Sprint 4]** Provide a summary of this tier of your architecture. This
> section will follow the same instructions that are given for the Presentation
> Tier above._

The Application Tier has three main layers, the API layer, Business Layer, and the Persistence Layer. The API layer contains 
7 different controllers in which help access the cupboard, obtaining amount of helpers that have donated to a need, access to the 
funding basket for helpers, access for helpers to checkout their fulfilled needs, an authentication controller to help with logins,
and a ErrorHandler to throw specific errors for the established controllers. For each controller, the Business layer contains
a service and a model corresponding to each controller (excluding the ErrorHandler), in which the controller respectively utilizes 
the many different services and entities. The services then access the Persistence Layer to access data from the JSONs to bring the 
data back up to the controller. 

![View Need Supporters Sequence Diagram](ViewNeedSupporters.png)
![Checkout And Record Donations Sequence Diagram](CheckoutAndRecordDonations.png)

#### API Layer

The API layer is responsible for handling incoming HTTP requests and returning responses.

**CupboardController**: A Spring `@RestController` mapped to `/cupboard` that exposes six endpoints for Need management:

- `POST /cupboard`: Creates a new Need (400 if name is blank, 409 if name already exists)
- `GET /cupboard/{id}`: Retrieves a Need by ID (404 if not found)
- `GET /cupboard`: Lists all Needs. Fulfilled Needs are included only when the caller is authenticated as the manager
  (confirmed from the Bearer token). Helpers and logged-out users see unfulfilled needs
- `GET /cupboard?name=...`: Searches unfulfilled Needs by name substring (case-insensitive)
- `PUT /cupboard/{id}`: Updates an existing Need (400 on type mismatch, 404 if not found)
- `DELETE /cupboard/{id}`: Deletes a Need (404 if not found)

The controller delegates all operations to `NeedService` and handles HTTP status code responses. It performs input validation (blank name checks) before delegating to the business layer.

**NeedHelpersController**: A Spring '@RestController' mapped to '/needs' that exposes one endpoint for seeing which helpers have donated to a need.

- 'GET /needs/{needId}/helpers': Returns 200 with the list of 'Donation' objects made to the Need. The list is empty if no one has donated to the Need yet. 
   Returns 404 if no Need does not exist.

**FundingBasketController**: A Spring '@RestController' mapped to '/basket' that exposes 5 endpoints for helper basket management.
Callers must be logged in as a helper in order for these endpoints to function properly (otherwise 401):

- `GET /basket`: Lists the Needs in the helper's basket
- `GET /basket/amounts`: Retrieves how much the helper wants to provide to each Need in their basket (Need ID -> Amount)
- `POST /basket/{needId}`: Adds a Need to the helper's basket or adds more to it if it is already in basket (404 if Need is not in basket)
- `DELETE /basket/{needId}`: Removes Need from helper's basket (400 if ID is invalid, 404 if Need is not in basket)
- `GET /basket?name=...`: Searches the helper's basket by name substring (400 if search text is blank)

**AuthController**: A Spring `@RestController` that logs users in. It exposes one endpoint:

- `POST /login`: Takes a `LoginRequest` body (`{"username": ..., "password": ...}`) and returns 200 with a `LoginResponse` (`{"token": ..., "role": ..., "username": ...}`). A blank or missing username throws a `BadRequestException`, which the `ErrorHandler` returns as 400 `{"message": "Username is required"}`.

Following the MVP's minimal authentication, the password is not checked: any non-blank username logs in, and `admin` logs in as the U-Fund manager. The controller only translates between HTTP and `AuthService`. The UI then sends the returned token on every later request as an `Authorization: Bearer` header, and the basket and checkout controllers ask `AuthService` which user that token belongs to.

**LogoutController**: A Spring @RestController that exposes one endpoint for logging out:

- `POST /logout`: Logs a user out by removing session token from Authorization header (401 if the user is not logged in)

**CheckoutController**: A Spring @RestController mapped to /basket that exposes one endpoint for checking out
a funding basket. Caller must be logged in as helper role for endpoint to function (otherwise 401):

- `POST /basket/checkout`: Checks out helper's basket and returns a Message ("Checkout completed" or "Basket is empty"
  if nothing to checkout). Returns 400 if Need in basket can no longer be funded.

**Message**: Assists CheckoutController and is a record in the Controller package.

**ErrorHandler**: A Spring @RestControllerAdvice that converts expections thrown by the controllers into a Message
response with the following matching status codes:

- BadRequestException: 400
- CheckoutService.UnfundableException: 400
- IllegalArgumentException: 400
- NotFoundException: 404
- ConflictException: 409
- IllegalStateException: 409
- UnauthorizedException: 401
- Other exceptions: 500, original error is logged

![API Layer class diagram](api-layer.png)

#### Business Layer

The Business layer contains the application's core logic, sitting between the API layer and the Persistence layer.

**NeedService**: A Spring `@Service` that has all business logic for Needs. It provides:

- `create(Need)`: Creates a Need after checking for duplicate names (returns empty Optional on conflict)
- `get(long id)`: Retrieves a Need by ID
- `list()`: Returns all Needs
- `search(String text)`: Returns Needs whose names contain the given text (case-insensitive)
- `update(Long id, Need)`: Updates an existing Need (returns empty Optional if not found)
- `delete(Long id)`: Deletes a Need (returns false if not found or on error)

**FundingBasketService**: A Spring @Service responsible for all Funding Basket business logic:

- `getBasket(String username)`: Retrieves the Need objects for all IDs in helper's basket, skips Needs that have been declared from cupboard
- `getAmounts(String username)`: Returns map of Need ID to amount of items, dollars, or hours the helper wants to give
- `searchBasket(long helperId, String text)`: Retrieves Need objects for all IDs in the helper’s basket and filters them by name
- `removeNeed(long helperId, long needId)`: Removes a need from the basket and returns whether the removal succeeded
- `addNeed(String username, long needId, Double amount)`: Adds Need to basket or adds more to Need if present in basket
  Returns an empty Optional if Need does not exist. Throws IllegalArgumentException for an invalid amount or fully funded Need
  Throws IllegalStateException if basket already covers everything still needed

**CheckoutService**: A Spring @Service that checks out a helper's basket and updates Needs in cupboard:

- `checkout(String username)`: Funds every need in Helper's basket with the amount the helper chose and then empties basket.
  Returns Result.EMPTY if basket has no Needs and Result.SUCCESS if basket has Needs. If a Need cannot be funded, then a
  UnfundableException is thrown (thrown if Need is not found, already fulfilled, no amount chosen, is in basket twice, chosen amount
  is more than Need still requires.)

- 'checkout' records which helper has fulfilled an amount to a specific Need. A Donation entity is saved for every funded need
through the DonationRepository and then the funding basket is cleared. 

**AuthService**: A Spring @Service that handles logging users in and out and remembers who owns each session token.

- `login(String username)`: Creates session token for user and returns it with their role (returns empty Optional if username is blank)
- `getUsername(String token)`: Finds user that owns a token (returns empty Optional if token is missing or unknown)
- `getRole(String username)`: Returns "maanger" for the username admin and "helper" for anything else
- `logout(String token)`: Removes session token and returns if user was logged i

**NeedFunding**: Working for the Service package as a private utility class, which is used by FundingBasketService
and CheckoutService to properly fund each Need (physical, monetary, volunteer):

- `remaining(Need)`: returns how many items, dollars, or hours are still needed (0 if Need is fulfilled)
- `isValidAmount(Need, double)`: Checks that an amount is allowed (items/hours -> whole numbers)
- `fundedCopy(Need, double)`: Returns new copy of Need with amount added to its funding (monetary funding is capped at target)
- `describe(Need, double)`: Formats an amount as text.

**AuthService**: A Spring `@Service` that logs users in and out and remembers who owns each session token. It provides:

- `login(String username)`: Rejects a blank username (returns an empty `Optional`). Otherwise it trims the name, creates a random UUID token, stores `token → username`, and returns a `LoginResponse` with the token and role.
- `getUsername(String token)`: Returns the username that owns a token, or an empty `Optional` if the token is missing or unknown. The basket and checkout controllers use it to find out whose basket to use.
- `getRole(String username)`: Returns `"manager"` for `admin` and `"helper"` for everyone else.
- `logout(String token)`: Removes the token so it can no longer be used, and returns whether it was logged in.

Sessions are kept in a `ConcurrentHashMap`, because Spring handles several requests at the same time on different threads. They are held in memory only, so restarting the server logs everyone out; funding baskets are stored separately and are kept.

**DonationService**: A Spring '@Service' that has contains the logic for looking up who funded a specific Need. It provides:

- 'getHelpers(long needId)': Returns 'Donation' objects made to the specific Need, in creation order of the Donation objects. Empty list if no donations.

![Business Layer class diagram](business-layer.png)

#### Persistence Layer

The Persistence layer provides data access abstraction, isolating the business logic from the underlying storage mechanism.

**NeedRepository**: An interface defining the persistence contract for Need objects:

- `create(Need)`: Creates and saves a Need, assigning it an ID
- `findById(long id)`: Retrieves a Need by ID
- `findAll()`: Retrieves all Needs
- `findByName(String name)`: Finds a Need by exact name (case-insensitive)
- `findByNameContaining(String text)`: Finds Needs whose names contain the given text
- `update(long id, Need)`: Updates an existing Need (throws IllegalArgumentException on type mismatch)
- `delete(long id)`: Deletes a Need by ID
- `updateAllAtomically(List<Need>)`: Updates multiple Needs together, so all of the updates are saved or none are

**NeedFileRepository**: A Spring `@Repository` that implements `NeedRepository` using JSON file-based persistence.
updateAllAtomically validates each update, writes to a temp file, and moves it to the original so any failed saves
leave the data unchanged.

**FundingBasketRepository**: An interface defining the persistence contract for funding baskets. Each basket belongs to one helper and is identified by their username:

- `getBasket(String username)`: Returns a copy of the Need IDs in the helper's basket (empty if they have none)
- `getAmounts(String username)`: Returns a copy of the amount chosen for each Need in the basket
- `contains(String username, long needId)`: Checks if a Need is in the basket
- `add(String username, long needId, double amount)`: Adds a Need with an amount, or replaces its amount if it is already in the basket
- `remove(String username, long needId)`: Removes a Need and returns whether it was in the basket
- `clear(String username)`: Empties the basket after checkout

**FundingBasketFileRepository**: A Spring `@Repository` that implements `FundingBasketRepository` with a JSON file (see [Data Tier](#data-tier)). It keeps every basket in memory as a `Map<String, Map<Long, Double>>` (username → Need ID → amount) and saves the file after every change, so baskets persist across logouts and server restarts. All methods are `synchronized` so that simultaneous requests cannot corrupt the map or the file, and the read methods return copies so callers cannot change a basket without it being saved.

![Persistence Layer class diagram](persistence-layer.png)

### Data Tier

The Data tier stores the application's persistent data in two JSON files in `ufund-api/data/`. Their locations are set in `application.properties` (`ufund.file` and `ufund.basket.file`), so tests can point the repositories at temporary files instead. Only the persistence layer reads or writes these files; no other layer knows the data is stored in JSON.

| File                 | Repository                    | What it stores                |
| -------------------- | ----------------------------- | ----------------------------- |
| `needs.json`         | `NeedFileRepository`          | The cupboard: every Need      |
| `fundingbasket.json` | `FundingBasketFileRepository` | Every helper's funding basket |

**Cupboard (`needs.json`).** All Needs are stored as one JSON array. Each Need has a `"type"` field (`"physical"`, `"monetary"` or `"volunteer"`), so Jackson knows which subclass of the abstract `Need` class to create when the file is read:

```json
[{"type":"physical","id":16,"name":"Work Gloves","quantityRequired":50,"quantityProvided":0,"unitPrice":4.5}, ...]
```

When the server starts, the whole file is loaded into memory as a `Map<Long, Need>` for fast lookups by ID, and the next free ID is worked out from the highest existing one. After every change (create, update or delete), the whole map is written back to the file. Checkout updates several Needs at once, so it uses `updateAllAtomically`: the new data is first written to a temporary file, which then replaces `needs.json` in one step. Either every Need in the checkout is saved, or none are, and the file is never left half-written.

**Funding baskets (`fundingbasket.json`).** Each helper's basket is stored under their **username**, as a map from Need ID to the amount that helper chose to fund:

```json
{ "alice": { "16": 10.0, "19": 40.0 }, "bob": { "17": 250.0 } }
```

The repository loads the file into memory when the server starts and writes it back after every add, remove or checkout, so a helper's basket is still there after they log out or the server restarts. A Need can only appear once in a basket; adding it again replaces its amount. If the file does not exist yet, every helper starts with an empty basket and the file is created on the first change. If the file is broken, or still uses the old Sprint 1 format (a list of Need IDs), the server refuses to start instead of treating it as empty. This way a damaged file can never be overwritten and every helper's basket lost.

**Login sessions are not stored.** `AuthService` keeps the mapping from session token to username in memory only. After a server restart, every user has to log in again, but their funding baskets are kept.

## OO Design Principles

**Sprint 1**

**Dependency Inversion**: The business layer (`NeedService`) depends on the `NeedRepository` interface rather than the concrete `NeedFileRepository` implementation. This inverts the typical dependency direction: instead of high-level business logic depending on low-level storage details, both depend on an abstraction. This separates the service from the storage mechanism, enabling the persistence layer to be swapped without modifying any business logic. This also makes unit testing easier because we can mock the repository instead of having to access the actual JSON files. If we decide to switch to a database in the future, we can do so while keeping the existing business logic.

![Dependency Inversion Principle](oo-principle-dependency-inversion.png)

**Open/Closed**: The Need entity hierarchy demonstrates this: adding a new type of need requires only creating a new subclass of the abstract `Need` class and registering it in the `@JsonSubTypes` annotation. Each subclass independently implements `isFulfilled()` with its own fulfillment logic, while the controller, service, and repository layers continue to work with the abstract `Need` type without modification. Additionally, dependency injection allows the persistence mechanism to be extended or replaced by implementing the `NeedRepository` interface, without changing the business logic in `NeedService`. This makes it easier for us to expand the application in the future while minimizing changes to existing code. It also reduces the risk of introducing errors into functionality that has already been implemented and tested.

![Open/Closed](open-close-picture.png)

**Sprint 2**

**Single Responisbility**: CupboardController, FundingBasketController, CheckoutController, AuthController, and
LogoutController each handle their respective requests in their own classes. This is also seen within the service package,
where we have authentication in AuthService and checkout functionality in CheckoutService. Another example of this is the newly added Forgot/Change Password functionality, where AuthController handles the incoming request while AuthService handles the logic behind changing the password. By keeping these responsibilities separate, we can make changes to individual features without affecting unrelated functionality.

![Single Responsibility](single-responsibility-picture.png)
![Single Responsibility](single-responsibility-code.png)

**Low Coupling**: Inside of the Service package, they are disconnected from the Controller package and
only take in values like username's, needId's and never ResponseEntity (used in the controller package).
Another example would be how Service's throw exceptions and leaving the ErrorHandler and Controller
to figure out what the HTTP response is. This allows us to make changes to one layer of the application without having to make unnecessary changes to the other layers. It also makes debugging and testing easier because we can focus on individual parts of the application independently.
`
![Low Coupeling](low-coupeling-picture.png)
![Low Coupeling](low-coupeling-code1.png)
![Low Coupeling](low-coupeling-code2.png)

## Static Code Analysis/Future Design Improvements

### Static Code Analysis

During Sprint 4, we ran SonarQube on both the frontend and backend of our application to identify areas of our code that could be improved. The backend had a code coverage of 87.2% with 0.0% code duplication, while the frontend had a reported code coverage of 0.0% with 3.3% code duplication. Neither the frontend nor the backend had any reported security issues. However, SonarQube identified several areas where we could improve the maintainability and reliability of our code.

![SonarQube Overview](sonar-overview.png)

**Issue 1: Missing Assertion in CupboardControllerTest**

SonarQube flagged the loginAsManager() method in CupboardControllerTest.java because it was marked with the @Test annotation but did not contain any assertions. Looking at the code, this method is actually a helper method used to set up the manager role for other tests rather than being a test itself. To resolve this issue, we would remove the @Test annotation from this method while keeping its functionality the same. This would better distinguish our helper methods from our actual unit tests.

![Missing Assertion](sonar-missing-assertion.png)

**Issue 2: Missing Angular Lifecycle Interface**

SonarQube identified multiple components in our frontend that use the ngOnInit() method without implementing the OnInit interface. One example of this is in need-card.ts, where ngOnInit() is used to initialize the selected amount based on the basket amount. Although the method can still function without implementing the interface, adding the OnInit interface would allow TypeScript to check that the lifecycle method is implemented correctly. This would also improve consistency throughout our frontend.

![Missing Lifecycle Interface](sonar-lifecycle-interface.png)

**Issue 3: Cognitive Complexity in Need Management Modal**

The validate() method in need-management-modal.ts was flagged for having a cognitive complexity of 34, which exceeds the allowed value of 15. This method contains multiple nested conditional statements that validate the different fields for monetary, physical, and volunteer needs. To improve this, we could separate the validation for each type of need into its own helper method. This would make the code easier to read, test, and modify when adding or changing validation requirements in the future.

![Frontend Cognitive Complexity](sonar-cognitive-complexity.png)

**Issue 4: Cognitive Complexity in NeedFileRepository**

The updateAllAtomically() method in NeedFileRepository.java was flagged for having a cognitive complexity of 16, which is slightly above the allowed value of 15. This method handles multiple tasks, including validating updated needs, checking for duplicate needs, updating the file, and restoring the original needs if saving fails. To improve this method, we could separate the validation and file handling logic into their own private helper methods while maintaining the existing synchronization and error handling. This would make the method easier to understand and maintain without changing its intended functionality.

![Backend Cognitive Complexity](sonar-repository-complexity.png)

### Future Design Improvements

If our team had additional time to continue working on this application, there are several areas of our design that we would like to improve.

**Database Implementation**: Currently, our application uses JSON files to store its data. In the future, we could replace this method of storage with a database to better handle larger amounts of data and concurrent requests. Since our application already uses repository interfaces, we could implement a new method of storing data while minimizing changes to the business layer.

**Improved Password Recovery**: We could improve our current Forgot/Change Password functionality by adding another form of user verification, such as sending a password reset link or verification code to the user's email. This would help prevent other users from changing the password of an account that does not belong to them.

**Code Refactoring**: Based on our results from SonarQube, we could spend more time separating complex methods into smaller helper methods and removing unnecessary code. This would improve the readability and maintainability of our application and make it easier for future developers to work with our code.

**Improved Frontend Testing**: While our backend has a code coverage of 87.2%, SonarQube reported a frontend code coverage of 0.0%. Given additional time, we could expand our automated frontend tests and configure SonarQube to include the frontend coverage results. This would help us verify that the user interface continues to function correctly as new features are implemented.


## Testing

> _This section will provide information about the testing performed
> and the results of the testing._

### Acceptance Testing

> \_**[Sprint 2 & 4]** Report on the number of user stories that have passed all their
> acceptance criteria tests, the number that have some acceptance
> criteria tests failing, and the number of user stories that
> have not had any testing yet. Highlight the issues found during
> acceptance testing and if there are any concerns.

Sprint 2's 13 stories have been tested and complete. No apparent issues found.
See Acceptance Test Plan.xlsx under etc folder. \_

### Unit Testing and Code Coverage

> _**[Sprint 4]** Discuss your unit testing strategy. Report on the code coverage
> achieved from unit testing of the code base. Discuss the team's
> coverage targets, why you selected those values, and how well your
> code coverage met your targets._

> _**[Sprint 2, 3 & 4]** **Include images of your code coverage report.** If there are any anomalies, discuss
> those._

Code Coverage is showing at 86% coverage. The reason it is lower is due to missed instructions of
non-important methods such hashCode() as in the Need Entity. The user stories for this section are primarily
covered.

![Code Coverage](code_coverage.png)

Checkout and Logout Unit Testing: Added tests for CheckoutController, CheckoutService, and LogoutController to check successful requests, invalid requests, and error handling. After merging the latest main branch changes, mvn clean test completed successfully with 116 tests run, 0 failures, 0 errors, and 0 skipped.

Sprint 3 Code Coverage below

![Code Coverage Sprint 3](sprint-3-thing.png)

Coverage is at 88% but is slightly lowered by missed coverage of non-important methods in Entity.

## Ongoing Rationale

- **2026/09/29: Sprint 1**: Implemented a 3-tier REST API for Need CRUD operations. Chose JSON file-based persistence for simplicity and ease of debugging during early development. Designed a polymorphic Need hierarchy (Monetary, Physical, Volunteer) to support different fulfillment types. Applied Dependency Inversion by having NeedService depend on the NeedRepository interface, enabling future storage swaps without business logic changes.
- **2026/10/22: Sprint 2 - Checkout and Logout**: Implemented backend checkout and logout functionality. Checkout uses separate controller, service, and repository layers to process a helper’s funding basket, update the selected Needs, and clear the basket after a successful checkout. Added methods to save multiple Need updates together and clear the Funding Basket. Wrote unit tests for the checkout and logout controllers and checkout service. After integrating the latest main branch changes, all 116 tests passed.
