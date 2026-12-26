# learning-spring-boot

Multi-module Maven parent project for learning Spring Boot topics. Every child module automatically inherits the common dependencies and compiler setup from the root [pom.xml](pom.xml).

## What Every Child Module Inherits Automatically

- Spring Boot `4.2.1` (and full version management for Spring Boot starters, Hibernate, PostgreSQL, etc.)
- Java `21` release target & UTF-8 encoding
- `spring-boot-starter`
- `lombok` (with annotation processing configured for JDK 23+)
- `spring-boot-starter-test` (`test` scope)

> **Why aren't `spring-boot-starter-data-jpa` / `postgresql` / `spring-boot-starter-webmvc` enabled in the parent?**
> Putting `spring-boot-starter-data-jpa` in the parent forces every module (even a plain `basics` module) to configure a database URL or fail on startup. Because `spring-boot-starter-parent` already manages their versions, you can add them only to the modules that need them without specifying a `<version>`.

## How to Add a New Module

1. Create the module directory and standard Maven folders (for example, `basics`):

   ```text
   learning-spring-boot/
   ├── basics/
   │   ├── pom.xml
   │   └── src/
   │       ├── main/
   │       │   ├── java/com/learning/basics/BasicsApplication.java
   │       │   └── resources/application.properties
   │       └── test/
   │           └── java/com/learning/basics/
   └── pom.xml
   ```

2. Create `basics/pom.xml` (no need to re-declare common dependencies):

   ```xml
   <?xml version="1.0" encoding="UTF-8"?>
   <project xmlns="http://maven.apache.org/POM/4.0.0"
   	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
   	xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
   	<modelVersion>4.0.0</modelVersion>

   	<parent>
   		<groupId>com.learning</groupId>
   		<artifactId>learning-spring-boot</artifactId>
   		<version>0.0.1-SNAPSHOT</version>
   	</parent>

   	<artifactId>basics</artifactId>

   	<!-- Only needed if you want to run this module with `mvn spring-boot:run` or build a fat JAR -->
   	<build>
   		<plugins>
   			<plugin>
   				<groupId>org.springframework.boot</groupId>
   				<artifactId>spring-boot-maven-plugin</artifactId>
   			</plugin>
   		</plugins>
   	</build>
   </project>
   ```

3. Register the module inside `<modules>` in the root [pom.xml](pom.xml):

   ```xml
   <modules>
   	<module>basics</module>
   </modules>
   ```

4. *(Optional)* For a topic-specific module like `hibernate-orm`, add only the extra dependencies it needs — **no `<version>` required**:

   ```xml
   <dependencies>
   	<dependency>
   		<groupId>org.springframework.boot</groupId>
   		<artifactId>spring-boot-starter-data-jpa</artifactId>
   	</dependency>
   	<dependency>
   		<groupId>org.postgresql</groupId>
   		<artifactId>postgresql</artifactId>
   		<scope>runtime</scope>
   	</dependency>
   </dependencies>
   ```

## Useful Maven Commands

Run these from `/Volumes/SSD/learning-spring-boot`:

```bash
# Compile all modules
mvn compile

# Run a specific Spring Boot module
mvn -pl basics spring-boot:run

# Run tests for a specific module
mvn -pl basics test
```
