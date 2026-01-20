# Simple TODO Service

## Service Description

This service provides a RESTful API for managing **TODO items** with lifecycle and status management based on due dates.

Each TODO item contains the following attributes:
* **Id** - numeric identifier
* **Description** – free-text description of the task
* **Status** – one of:
    * `NOT_DONE`
    * `DONE`
    * `PAST_DUE`
* **Creation date-time** – timestamp when the item was created
* **Due date-time** – deadline for completing the item (optional)
* **Completed date-time** – timestamp when the item was marked as done (nullable)

### Functional Scope

The service exposes REST endpoints that allow clients to:
* Create a new TODO list
* Create a new TODO item with `NOT_DONE` status
* Update the description of an existing TODO item
* Mark a TODO item as **done**
* Mark a TODO item as **not done**
* Retrieve:
  * all TODO lists 
  * all TODO items that are **not done**
  * all TODO items
  * details of a specific TODO item by its identifier

### Business Rules
* The service automatically evaluates item due dates and updates the status to **`PAST_DUE`** when the due date-time is exceeded
* The past due dates evaluation is performed every 30 seconds, and controllable with SCHEDULING_MARK_PAST_DUE_FIXED_DELAY_MS environment variable
* Items with status **`PAST_DUE`** are **read-only** and cannot be modified via the REST API
* **PAST_DUE** status transitions is strictly controlled by the service and cannot be set directly by clients
* When an item as marked as `DONE`, the **completed date-time** should be set
* When an item as marked as `NOT_DONE`, the **completed date-time** should be unset
* Date-time values are handled in UTC

## Tech Stack

### Runtime Environment
- **Java 25+**

### Persistence
- **H2** - in-memory database
- **Liquibase** - database migration tool 

### Key frameworks / libraries
- **Spring Boot**
- **Spring Web**
- **Spring JPA**
- **Spring Test**
- **JUnit**
- **Hibernate**
- **Hibernate Validator**
- **Liquibase**
- **MapStruct**
- **Lombok**

### Build Tool
- **Maven**

## Build the Service

To compile the application and package it as a JAR:
```bash
mvn clean package
```
The resulting artifact will be located in the target/ directory.

Run Automatic Tests
To execute all unit and integration tests:
```bash
mvn test
```

To run tests as part of the full build:
```bash
mvn clean verify
```

## Run the Service Locally
Option 1: Using Maven
```bash
mvn spring-boot:run
```
Option 2: Running the JAR
```bash
java -jar target/simple-todo-0.0.1-SNAPSHOT.jar
```
Option 3: Running the Docker container
```bash
docker build -t simplesystem/simpletodo:0.0.1 .
docker run --rm -p 8080:8080 simplesystem/simpletodo:0.0.1
```

## Configuration
Default configuration is located in: `src/main/resources/application.properties`
The `SCHEDULING_MARK_PAST_DUE_FIXED_DELAY_MS` environment variable controls the frequency of background job execution. 
The job marks TODO items as PAST_DUE if their `dueAt` date is set and less than the current time.

## Manual testing
In order to test application locally, you can use the [test-local.rest](test-local.rest) file,
which contains multiple REST requests, intended to be run sequentially one after the other.
