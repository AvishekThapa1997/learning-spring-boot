# Maven: `<dependencyManagement>` vs `<dependencies>` (Spring Boot `4.2.1` & AspectJ Example)

Notes on how `spring-boot-starter-parent`, `spring-boot-dependencies`, and `spring-boot-starter-aspectj` relate to each other in Maven, and the difference between `<dependencyManagement>` and `<dependencies>`.

---

## 1. The Question

When adding AspectJ in a Spring Boot `4.2.1` project:

* You add `spring-boot-starter-aspectj` to your `pom.xml` — and inside `spring-boot-starter-aspectj-4.2.1.pom`, `aspectjweaver` and its version (`1.9.27`) are listed.
* Your project also inherits from `spring-boot-starter-parent`, whose parent is `spring-boot-dependencies` — and inside `spring-boot-dependencies-4.2.1.pom`, AspectJ and its version (`1.9.27`) are **also** listed.

How are these related, and why does AspectJ appear in both places?

---

## 2. The Big Picture

They serve **two different roles** in Maven, connected through how Maven resolves versions:

```text
Your pom.xml
 ├── <parent> ──► spring-boot-starter-parent:4.2.1
 │                  └── <parent> ──► spring-boot-dependencies:4.2.1
 │                                     ├── <properties>: aspectj.version = 1.9.27
 │                                     └── <dependencyManagement> (rules only — nothing added to classpath)
 │                                           ├── spring-boot-starter-aspectj:4.2.1
 │                                           ├── aspectjweaver:1.9.27
 │                                           ├── aspectjrt:1.9.27
 │                                           └── aspectjtools:1.9.27
 │
 └── <dependencies> ──► spring-boot-starter-aspectj (no <version> needed; from parent)
                          └── <dependencies> (actual JARs added to classpath)
                                ├── spring-boot-starter:4.2.1
                                ├── spring-aop:7.1.1
                                └── aspectjweaver:1.9.27
```

---

## 3. What Each Real POM File Actually Contains

### A. `spring-boot-starter-parent-4.2.1.pom`

File: `~/.m2/repository/org/springframework/boot/spring-boot-starter-parent/4.2.1/spring-boot-starter-parent-4.2.1.pom`

It declares `spring-boot-dependencies` as its `<parent>`, passing all managed versions down to your project (along with plugin and build defaults like Java version, encoding, and `spring-boot-maven-plugin` configuration):

```xml
<parent>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-dependencies</artifactId>
  <version>4.2.1</version>
</parent>
<artifactId>spring-boot-starter-parent</artifactId>
<packaging>pom</packaging>
```

### B. `spring-boot-dependencies-4.2.1.pom`

File: `~/.m2/repository/org/springframework/boot/spring-boot-dependencies/4.2.1/spring-boot-dependencies-4.2.1.pom`

Acts as a **BOM (Bill of Materials) / version catalog**. It defines the version property once and lists the artifacts inside **`<dependencyManagement>`**:

```xml
<properties>
  <aspectj.version>1.9.27</aspectj.version>
</properties>

<dependencyManagement>
  <dependencies>
    <dependency>
      <groupId>org.aspectj</groupId>
      <artifactId>aspectjrt</artifactId>
      <version>${aspectj.version}</version>
    </dependency>
    <dependency>
      <groupId>org.aspectj</groupId>
      <artifactId>aspectjtools</artifactId>
      <version>${aspectj.version}</version>
    </dependency>
    <dependency>
      <groupId>org.aspectj</groupId>
      <artifactId>aspectjweaver</artifactId>
      <version>${aspectj.version}</version>
    </dependency>
    <!-- ... -->
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-aspectj</artifactId>
      <version>4.2.1</version>
    </dependency>
  </dependencies>
</dependencyManagement>
```

Important: **nothing here is downloaded or added to your classpath automatically.** It only tells Maven: *"if any of these artifacts is used, prefer this version."*

### C. `spring-boot-starter-aspectj-4.2.1.pom`

File: `~/.m2/repository/org/springframework/boot/spring-boot-starter-aspectj/4.2.1/spring-boot-starter-aspectj-4.2.1.pom`

This POM has **no `<parent>`** and lists its dependencies inside **`<dependencies>`** (not `<dependencyManagement>`):

```xml
<groupId>org.springframework.boot</groupId>
<artifactId>spring-boot-starter-aspectj</artifactId>
<version>4.2.1</version>

<dependencies>
  <dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter</artifactId>
    <version>4.2.1</version>
    <scope>compile</scope>
  </dependency>
  <dependency>
    <groupId>org.springframework</groupId>
    <artifactId>spring-aop</artifactId>
    <version>7.1.1</version>
    <scope>compile</scope>
  </dependency>
  <dependency>
    <groupId>org.aspectj</groupId>
    <artifactId>aspectjweaver</artifactId>
    <version>1.9.27</version>
    <scope>compile</scope>
  </dependency>
</dependencies>
```

This is what **actually pulls `aspectjweaver` (and `spring-aop` and `spring-boot-starter`) onto your classpath**.

---

## 4. Why `spring-boot-starter-aspectj` Still Hardcodes Versions

`spring-boot-starter-aspectj-4.2.1.pom` is a **standalone published POM** generated during Spring Boot's build (it also carries Gradle metadata comments at the top).

Maven requires published POMs to specify concrete versions on their `<dependencies>` because a consumer might:

* Use `spring-boot-starter-aspectj` **without** `spring-boot-starter-parent`
* Consume it from **Gradle** or another build tool

At Spring Boot release time, those concrete versions (`1.9.27`, `7.1.1`, `4.2.1`) are stamped from the same curated release set as `spring-boot-dependencies`.

---

## 5. `<dependencyManagement>` vs `<dependencies>`

| | `<dependencies>` | `<dependencyManagement>` |
|---|---|---|
| **Adds JARs to classpath?** | Yes (and pulls in transitive deps) | No |
| **Downloads the artifact?** | Yes | No |
| **Purpose** | Declare what your project actually needs | Centralize and lock versions, scope, or exclusions |
| **Inherited by child POMs?** | Yes — every child gets those JARs automatically | Yes — children inherit the *rules*, and only get a JAR if they list it in their own `<dependencies>` |
| **Overrides transitive versions?** | Only if declared directly (nearest wins) | Yes — takes precedence over versions in transitive dependency POMs |

### Concrete Example with `aspectjweaver`

```xml
<dependencyManagement>
    <dependencies>
        <!-- Rule only: aspectjweaver is NOT added to your app because of this -->
        <dependency>
            <groupId>org.aspectj</groupId>
            <artifactId>aspectjweaver</artifactId>
            <version>1.9.27</version>
        </dependency>
    </dependencies>
</dependencyManagement>

<dependencies>
    <!-- Actual dependency: no <version> needed, Maven looks it up above -->
    <dependency>
        <groupId>org.aspectj</groupId>
        <artifactId>aspectjweaver</artifactId>
    </dependency>
</dependencies>
```

* Only in `<dependencyManagement>` → **not** on classpath.
* In both (or pulled in transitively via `spring-boot-starter-aspectj`) → **on** classpath, using the managed version.

---

## 6. How Maven Resolves the Version (Who Wins?)

Your project's inherited `<dependencyManagement>` (from `spring-boot-starter-parent` → `spring-boot-dependencies`) takes **precedence** over versions declared inside transitive dependency POMs:

1. **Default setup:**
   * `spring-boot-dependencies` manages `aspectjweaver:1.9.27`.
   * `spring-boot-starter-aspectj` depends on `aspectjweaver:1.9.27`.
   * Both agree → `1.9.27` is used.
2. **Overriding via property in your `pom.xml`:**
   ```xml
   <properties>
       <aspectj.version>1.9.28</aspectj.version>
   </properties>
   ```
   Maven replaces the `1.9.27` declared inside `spring-boot-starter-aspectj` with `1.9.28` because your inherited `<dependencyManagement>` uses `${aspectj.version}`.
3. **Using other AspectJ artifacts (`aspectjrt`, `aspectjtools`):**
   `spring-boot-starter-aspectj` does **not** pull them in, so they aren't on your classpath. If you ever need them, add them to `<dependencies>` without a `<version>` — `spring-boot-dependencies` already manages both at `1.9.27`.
4. **Without `spring-boot-starter-parent`:**
   You must specify `<version>4.2.1</version>` on `spring-boot-starter-aspectj` yourself, and Maven falls back to the `1.9.27` declared inside the starter's POM.

---

## 7. Using `<dependencyManagement>` and `<dependencies>` in the Same `pom.xml`

Yes, you can put **both** sections in the same `pom.xml` — it is very common even in single-module Spring Boot projects.

### Common Reasons

1. **Importing another BOM** (e.g., Spring Cloud) alongside `spring-boot-starter-parent`:
   ```xml
   <dependencyManagement>
       <dependencies>
           <dependency>
               <groupId>org.springframework.cloud</groupId>
               <artifactId>spring-cloud-dependencies</artifactId>
               <version>2025.0.0</version>
               <type>pom</type>
               <scope>import</scope>
           </dependency>
       </dependencies>
   </dependencyManagement>

   <dependencies>
       <dependency>
           <groupId>org.springframework.cloud</groupId>
           <artifactId>spring-cloud-starter-openfeign</artifactId>
       </dependency>
   </dependencies>
   ```
2. **Pinning or overriding a transitive dependency version** (e.g., for a security patch) without promoting it to a direct dependency in `<dependencies>`.
3. **Centralizing version/exclusion rules** in one place (for the current module or for child modules if it's a parent POM).

### Precedence Rule in the Same `pom.xml`

If the same artifact appears in **both** `<dependencyManagement>` and `<dependencies>` inside the same `pom.xml`:

* **Explicit `<version>` in `<dependencies>` wins** over `<dependencyManagement>`.
* **Omit `<version>` in `<dependencies>`** if you want Maven to use the version from `<dependencyManagement>`.

---

## 8. Quick Summary

* **`<dependencyManagement>`** = *"If you use it, use this version."* (rules, no JARs added)
* **`<dependencies>`** = *"Actually put this JAR on my classpath."*
* **`spring-boot-dependencies`** manages versions (`aspectj.version = 1.9.27`); **`spring-boot-starter-parent`** lets you inherit them; **`spring-boot-starter-aspectj`** actually brings `aspectjweaver` onto your classpath.
* You can safely use **both** `<dependencyManagement>` and `<dependencies>` in the same `pom.xml`.
