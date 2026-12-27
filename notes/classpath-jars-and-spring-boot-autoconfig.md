# Classpath, JARs, Transitive Dependencies & Spring Bean Discovery

Notes from building the `aop` module and depending on it from `hibernate-demo` in this multi-module Spring Boot (`4.2.1`) project.

---

## 1. Spring Boot 4 Note: AOP Starter Name

In Spring Boot `4.2.1`, the old `spring-boot-starter-aop` artifact has been replaced by:

```xml
<dependency>
	<groupId>org.springframework.boot</groupId>
	<artifactId>spring-boot-starter-aspectj</artifactId>
</dependency>
```

---

## 2. Classpath from Zero (Plain Java, No Maven/Spring)

Forget Spring Boot and Maven for a second — classpath is just a **search list**:

1. **One folder:** If `Hello.class` is inside `/folderA` and your terminal is on `/desktop`, running `java Hello` fails because Java only checks the current folder. You tell Java where to look with `-cp` (**classpath**):
   ```bash
   java -cp /folderA Hello
   ```
2. **Two folders:** If `Hello` uses `Helper` (in `/folderB`), pass **both** folders separated by `:` (macOS/Linux; `;` on Windows):
   ```bash
   java -cp /folderA:/folderB Hello
   ```
3. **A JAR is just a zipped folder:** If `/folderB` is zipped into `helper.jar`, Java can read inside it directly without unzipping:
   ```bash
   java -cp /folderA:/somewhere/helper.jar Hello
   ```
   When someone says **"add `helper.jar` to the classpath"**, they literally mean add it to that `-cp` list.
4. **How Java finds a class inside a JAR:** The package name becomes the exact path (`.` → `/`, add `.class`):
   ```text
   Class name:   com.demo.Helper
   Path in JAR:  com/demo/Helper.class
   ```
   Java opens the JAR's ZIP index and jumps straight to `com/demo/Helper.class` (no random searching).
5. **Multiple JARs (search order):** Java doesn't know ahead of time which JAR has a class. It checks entries **left to right**, and the **first match wins**:
   ```bash
   java -cp app.jar:a.jar:b.jar:c.jar com.demo.Hello
   ```
   If both `b.jar` and `c.jar` contain `com/demo/Helper.class`, Java loads the one from `b.jar` and ignores `c.jar` (*classpath shadowing*).
6. **Maven uses the same classpath under the hood:** Maven passes `target/classes` + resolved `~/.m2/repository` JARs as the classpath to `javac` (`mvn compile`) and `java -cp` (`mvn test` / `mvn spring-boot:run`), saving you from typing a huge `-cp` command by hand.

### Hands-on Playground: `classpath-demo/`

A tiny plain-Java playground with two separate Maven projects (no Spring Boot):
- `classpath-demo/helper/` → defines `com.demo.Helper.greet()` (builds `target/helper-1.0.jar`)
- `classpath-demo/app/` → defines `com.demo.Hello` calling `Helper.greet()`

Manually adding `helper-1.0.jar` to the classpath (no Maven):
```bash
# Compile: tell javac to look inside helper-1.0.jar
javac -cp classpath-demo/helper/target/helper-1.0.jar \
  -d classpath-demo/app/target/classes \
  classpath-demo/app/src/main/java/com/demo/Hello.java

# Run: tell java to look inside BOTH app/target/classes AND helper-1.0.jar
java -cp classpath-demo/app/target/classes:classpath-demo/helper/target/helper-1.0.jar \
  com.demo.Hello
```

### How Maven Automates `-cp` (`mvn install` vs. `npm install`)

You don't type `-cp` with Maven. Instead, `<dependency>` in `pom.xml` tells Maven to build that `-cp` list for you automatically.

To let `app` depend on `helper` without a parent `pom.xml`:
1. **Install `helper` into your local Maven repo:**
   ```bash
   mvn -f classpath-demo/helper/pom.xml install
   ```
   This runs `compile` → `test` → `package`, then copies **two files** into `~/.m2/repository`:
   ```text
   ~/.m2/repository/com/demo/helper/1.0/
   ├── helper-1.0.jar   ← compiled code
   └── helper-1.0.pom   ← helper's pom.xml (so Maven can read its dependencies)
   ```
   Notice the folder path matches `groupId` (`com.demo`) / `artifactId` (`helper`) / `version` (`1.0`).
2. **Add `<dependency>` to `classpath-demo/app/pom.xml`:**
   ```xml
   <dependencies>
   	<dependency>
   		<groupId>com.demo</groupId>
   		<artifactId>helper</artifactId>
   		<version>1.0</version>
   	</dependency>
   </dependencies>
   ```
3. **Compile `app`:**
   ```bash
   mvn -f classpath-demo/app/pom.xml compile
   ```
   Maven maps `com.demo:helper:1.0` → `~/.m2/repository/com/demo/helper/1.0/helper-1.0.jar` and puts that exact JAR on `javac`'s classpath. You can verify it with:
   ```bash
   mvn -f classpath-demo/app/pom.xml compile -X | grep helper-1.0.jar
   ```

> **Common misconception (`npm install` vs. `mvn install`):**
> - **Downloading dependencies** happens automatically on **every** Maven build (`compile`, `test`, `package`, `install`).
> - **`mvn install`** builds **this project** and copies **its own JAR** into `~/.m2/repository` so other local projects can depend on it.
> - **No `mvn uninstall`:** just delete the folder (`rm -rf ~/.m2/repository/com/demo/helper/1.0`). Deleting a local module breaks dependent builds until re-installed; deleting an internet library just makes Maven re-download it on the next build.
> - **Shortcut in multi-module projects:** with a parent `pom.xml` (like this repo's root), `mvn -pl hibernate-demo -am package` builds required sibling modules together without needing `mvn install` first.

---

## 3. Classpath in This Spring Boot Project

The **classpath** is the list of **folders and JAR files** where Java looks for `.class` files and resources (like `application.yaml`):
- `javac` uses it at **compile time**.
- `java` uses it at **runtime**.

Java does **not** search your whole disk — it only searches the entries on the classpath.

### Using this project as an example

In `hibernate-demo/src/main/java/com/learning/runner/TestServiceRunner.java`:

```java
import com.learning.aop.TestService;
```

When compiling `hibernate-demo`, the classpath is a combined list like:

```text
1. hibernate-demo/target/classes         ← your project's own compiled .class files (first entry)
2. aop/target/aop-0.0.1-SNAPSHOT.jar     ← added because of <dependency> in hibernate-demo/pom.xml
3. ~/.m2/.../spring-boot-data-jpa-*.jar
4. ~/.m2/.../hibernate-core-*.jar
5. ...
```

So `hibernate-demo/target/classes` is **one entry** on the classpath (holding your own compiled classes), and the **classpath** is the full list of all entries combined.

### What "add the JAR to the classpath" means

It means adding that JAR to Java's search list. There are two ways:

1. **Command line (`-cp` / `-classpath`)**
   ```bash
   # Entries separated by ':' on macOS/Linux, ';' on Windows
   java -cp hibernate-demo/target/classes:aop/target/aop-0.0.1-SNAPSHOT.jar com.learning.HibernateDemoApplication
   ```
2. **Maven (`pom.xml`)** — what you usually do:
   ```xml
   <dependency>
   	<groupId>com.learning</groupId>
   	<artifactId>aop</artifactId>
   	<version>0.0.1-SNAPSHOT</version>
   </dependency>
   ```
   *(Note: `<scope>runtime</scope>`, like on `postgresql`, skips the compile classpath and only adds the JAR to the runtime classpath.)*

---

## 4. Normal JAR vs. Fat JAR (Executable JAR)

Look at the real file sizes in `aop/target/`:

```text
aop-0.0.1-SNAPSHOT.jar        3.1K   ← normal (thin) JAR
aop-0.0.1-SNAPSHOT-exec.jar   11M    ← fat (executable) JAR
```

### Lamp analogy
- **Normal JAR (`3.1K`)** — just the **lamp** (only your compiled classes like `TestService.class` and `AopApplication.class`). No Spring JARs inside. Meant to be **depended on** by another project.
- **Fat JAR (`11M`)** — the **lamp + all batteries included** (your classes + every dependency JAR it needs + Spring Boot's launcher). You can copy that single file anywhere and run it with `java -jar`.

It's called **"fat"** simply because all dependencies are packed inside it.

### Inside each JAR

**Normal JAR** (`aop-0.0.1-SNAPSHOT.jar`):
```text
aop-0.0.1-SNAPSHOT.jar
└── com/learning/aop/TestService.class        ← right at the top level
```

**Fat JAR** (`aop-0.0.1-SNAPSHOT-exec.jar`):
```text
aop-0.0.1-SNAPSHOT-exec.jar
├── org/springframework/boot/loader/...       ← Spring Boot launcher
└── BOOT-INF/
    ├── classes/
    │   └── com/learning/aop/TestService.class   ← nested inside BOOT-INF/classes/
    ├── lib/
    │   ├── spring-*.jar
    │   ├── aspectjweaver-1.9.27.jar
    │   └── ...
    └── classpath.idx
```

---

## 5. The Two Packaging Errors We Hit (and Why)

### Error 1: `Could not find artifact com.learning:aop:jar:0.0.1-SNAPSHOT`

- **Cause:** Running `mvn -pl hibernate-demo package` (or running `mvn package` inside `hibernate-demo/`) tells Maven to build only `hibernate-demo` and look for `aop` in `~/.m2/repository`. Because `aop` hadn't been installed there, Maven failed.
- **Fix:** Pass `-am` (`--also-make`) so Maven builds required sibling modules too, or run `mvn install` at the root first:
  ```bash
  mvn -pl hibernate-demo -am package
  ```

### Error 2: `package com.learning.aop does not exist`

- **Cause:** By default, `spring-boot-maven-plugin` **overwrites** `aop-0.0.1-SNAPSHOT.jar` with the fat JAR. That moves `TestService.class` into `BOOT-INF/classes/com/learning/aop/TestService.class`. When `javac` compiles `hibernate-demo`, it only looks at the top level for `com/learning/aop/TestService.class` — it doesn't know to look inside `BOOT-INF/classes/`.
- **Fix:** Add `<classifier>exec</classifier>` to `spring-boot-maven-plugin` in `aop/pom.xml`:
  ```xml
  <plugin>
  	<groupId>org.springframework.boot</groupId>
  	<artifactId>spring-boot-maven-plugin</artifactId>
  	<configuration>
  		<classifier>exec</classifier>
  	</configuration>
  </plugin>
  ```
  Now Maven builds **both** JARs:
  - `aop/target/aop-0.0.1-SNAPSHOT.jar` (`3.1K`) — normal library JAR for `hibernate-demo` to depend on.
  - `aop/target/aop-0.0.1-SNAPSHOT-exec.jar` (`11M`) — runnable fat JAR for `java -jar`.

*(Alternative: if a module is purely a shared library and never run standalone, remove `spring-boot-maven-plugin` from its `pom.xml`.)*

---

## 6. Transitive Dependencies

Question: *If `aop-0.0.1-SNAPSHOT.jar` (3.1K) doesn't include `aop`'s own dependencies, how does `hibernate-demo` get them?*

Maven reads `aop/pom.xml` automatically:

```text
hibernate-demo/pom.xml
   └── depends on aop
          └── aop/pom.xml
                 └── depends on spring-boot-starter-aspectj
                        └── aspectjweaver-1.9.27.jar
```

Maven pulls those indirect (**transitive**) dependencies onto `hibernate-demo`'s classpath automatically.

Proof inside `hibernate-demo/target/hibernate-demo-0.0.1-SNAPSHOT.jar` (`BOOT-INF/classpath.idx`):
- `BOOT-INF/lib/aop-0.0.1-SNAPSHOT.jar` (only `aop`'s classes)
- `BOOT-INF/lib/aspectjweaver-1.9.27.jar` (pulled in transitively from `aop/pom.xml`)
- `BOOT-INF/lib/postgresql-42.7.15.jar` (runtime dependency)

This also avoids duplicating shared JARs (like Spring) when multiple modules depend on the same library.

---

## 7. Classpath Inside a JAR (`META-INF/MANIFEST.MF`)

A JAR doesn't use an OS `CLASSPATH` variable — `META-INF/MANIFEST.MF` controls how it runs.

### Normal JAR (`aop-0.0.1-SNAPSHOT.jar`)
The root of the JAR itself is the classpath. (If a plain JAR needed external JARs, they'd be listed in a `Class-Path:` header.)

```text
Manifest-Version: 1.0
Created-By: Maven JAR Plugin 3.5.1
Java-Version: 21
Build-Jdk-Spec: 25
Implementation-Title: aop
Implementation-Version: 0.0.1-SNAPSHOT
```

### Spring Boot fat JAR (`aop-0.0.1-SNAPSHOT-exec.jar`)
Standard Java can't load JARs nested inside another JAR, so Spring Boot adds its own launcher:

```text
Main-Class: org.springframework.boot.loader.launch.JarLauncher
Start-Class: com.learning.aop.AopApplication
Spring-Boot-Version: 4.2.1
Spring-Boot-Classes: BOOT-INF/classes/
Spring-Boot-Lib: BOOT-INF/lib/
Spring-Boot-Classpath-Index: BOOT-INF/classpath.idx
Spring-Boot-Layers-Index: BOOT-INF/layers.idx
```

When you run `java -jar aop-0.0.1-SNAPSHOT-exec.jar`:
1. JVM starts **`JarLauncher`**.
2. `JarLauncher` builds the runtime classpath from **`BOOT-INF/classes/`** + every JAR in **`BOOT-INF/lib/`** (ordered by `BOOT-INF/classpath.idx`).
3. `JarLauncher` calls `main()` on **`Start-Class`** (`com.learning.aop.AopApplication`).

---

## 8. How Spring Discovers Beans (Across Modules & Libraries)

### Case A: Your own modules — `@ComponentScan`

Why was `hibernate-demo` able to create and inject `TestService` from `aop`?

1. `aop-0.0.1-SNAPSHOT.jar` is on `hibernate-demo`'s **runtime classpath** (`BOOT-INF/lib/`).
2. `HibernateDemoApplication` is in package **`com.learning`**.
3. `@SpringBootApplication` includes `@ComponentScan`, which scans **`com.learning` and all sub-packages** across the **entire runtime classpath** (not just `hibernate-demo/src/main/java`).
4. `TestService` is in **`com.learning.aop`** (a sub-package of `com.learning`) and has `@Service`, so Spring discovers it and registers it as a bean.

#### What if `TestService` were in `com.aop` instead?
- **Compile time:** Still **works** (`javac` finds `com/aop/TestService.class` on the classpath).
- **Runtime:** **Fails on startup** with `NoSuchBeanDefinitionException`, because `com.aop` is outside `com.learning.**`.
- **Fix (if needed):**
  ```java
  @SpringBootApplication(scanBasePackages = {"com.learning", "com.aop"})
  public class HibernateDemoApplication { ... }
  ```

> **Key distinction:**
> - **Classpath** makes a class **visible to Java**.
> - **Component scan / Auto-configuration** is what makes Spring **create a bean** for it.

#### Subtle side effect to watch out for
Because `AopApplication` (`@SpringBootApplication`, which includes `@Configuration`) is also in `com.learning.aop`, `HibernateDemoApplication` scans it too when `aop` is a dependency.

### Case B: External libraries — `@EnableAutoConfiguration`

Libraries (like `org.springframework.boot.*`) aren't in `com.learning`, so they don't rely on your `@ComponentScan`.

`@SpringBootApplication` also includes **`@EnableAutoConfiguration`**, which looks inside **every JAR on the classpath** for:

```text
META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports
```

Real example from `spring-boot-hibernate-4.2.1.jar` in this project:

```text
org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration
org.springframework.boot.hibernate.autoconfigure.metrics.HibernateMetricsAutoConfiguration
```

Spring loads those `@AutoConfiguration` classes regardless of package name, evaluates conditions (like `@ConditionalOnClass`, `@ConditionalOnMissingBean`, `@ConditionalOnProperty`), and registers their `@Bean` definitions automatically.

### Which approach should you use?

| Type of module | Best practice | Why |
|---|---|---|
| **Modules inside your own app** (shared root package like `com.learning.*`) | **Component scan** (`@Service`, `@Component`, etc.) | Simple, zero boilerplate. Keep a common root package (or use `scanBasePackages` / `@Import`). |
| **Reusable library / Spring Boot starter** (used by unrelated apps) | **Auto-configuration** (`AutoConfiguration.imports`) | You don't know the consumer's package name, and conditions let users safely override or disable beans. |

For separate learning modules in this repo, keeping each module independent (no cross-module dependency unless intentionally building a shared library) is usually cleanest.

---

## 9. Useful Command Cheat Sheet

### Running `.class` files and Spring Boot apps
```bash
# Standalone class with a main() method (use FQCN without .class)
java -cp aop/target/classes com.learning.aop.ClassName

# Spring Boot apps via Maven
mvn -pl aop spring-boot:run
mvn -pl hibernate-demo spring-boot:run

# Spring Boot apps via packaged fat JAR
java -jar aop/target/aop-0.0.1-SNAPSHOT-exec.jar
java -jar hibernate-demo/target/hibernate-demo-0.0.1-SNAPSHOT.jar
```

### Inspecting JARs
```bash
# List all files inside a JAR (t = table of contents, f = file, v = verbose)
jar tf aop/target/aop-0.0.1-SNAPSHOT.jar
jar tvf classpath-demo/helper/target/helper-1.0.jar
jar tf aop/target/aop-0.0.1-SNAPSHOT-exec.jar | grep TestService
# Alternative if `jar` isn't available:
unzip -l classpath-demo/helper/target/helper-1.0.jar

# Read META-INF/MANIFEST.MF
unzip -p aop/target/aop-0.0.1-SNAPSHOT-exec.jar META-INF/MANIFEST.MF

# Read Spring Boot's ordered runtime classpath inside a fat JAR
unzip -p hibernate-demo/target/hibernate-demo-0.0.1-SNAPSHOT.jar BOOT-INF/classpath.idx

# Inspect a library's auto-configuration imports
unzip -p ~/.m2/repository/org/springframework/boot/spring-boot-hibernate/4.2.1/spring-boot-hibernate-4.2.1.jar \
  META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports

# Inspect a class's fields/methods inside a JAR
javap -cp aop/target/aop-0.0.1-SNAPSHOT.jar -p com.learning.aop.TestService

# Extract a JAR (run inside a temp folder)
jar xf path/to/file.jar
```

### Multi-module Maven commands
```bash
# Package hibernate-demo and any sibling module it depends on
mvn -pl hibernate-demo -am package

# Build & package all modules without running tests
mvn package -DskipTests

# Install all modules into ~/.m2/repository
mvn install

# See the actual JAR path Maven puts on javac's classpath
mvn -f classpath-demo/app/pom.xml compile -X | grep helper-1.0.jar

# "Uninstall" a local artifact from ~/.m2/repository
rm -rf ~/.m2/repository/com/demo/helper/1.0
```
