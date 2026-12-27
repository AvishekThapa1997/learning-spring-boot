# Spring Core — External Properties and Configuration

## External properties and configuration

### Properties file location

The project uses:

```text
src/main/resources/bank.properties
```

Example contents:

```properties
bank.initial-balance=1000.00
bank.currency=INR
```

### Classpath and Maven resource copying

During the Maven build, files under `src/main/resources/` are copied to `target/classes/`, preserving their relative directory structure.

For example:

```text
src/main/resources/config/bank.properties
```

becomes:

```text
target/classes/config/bank.properties
```

`target/classes/` is a classpath root at runtime. Therefore, the classpath-relative path is `config/bank.properties`, not `target/classes/config/bank.properties`.

For the current root-level file, the Spring resource location is:

```java
@PropertySource("classpath:bank.properties")
```

If the file were inside `config/`, it would be:

```java
@PropertySource("classpath:config/bank.properties")
```

`classpath:` is Spring's resource-location prefix, not a Java keyword.


### Classpath: detailed walkthrough

The **classpath** is the set of locations that the Java runtime uses to find compiled classes and resources while an application is running. These locations can include directories (such as `target/classes`) and dependency JAR files (such as the Spring JARs downloaded by Maven).

Think of a classpath location as a *root*. A resource path is written relative to that root; it does not include the root directory itself.

#### 1. Start with the project structure

For this example, the relevant files are:

```text
spring-ioc-banking/
├── pom.xml
└── src/
    └── main/
        ├── java/
        │   └── com/
        │       └── learning/
        │           └── config/
        │               └── BankConfig.java
        └── resources/
            ├── bank.properties
            └── config/
                └── payment.properties
```

The two resource files are located at:

- `src/main/resources/bank.properties`
- `src/main/resources/config/payment.properties`

#### 2. Understand what Maven does during the build

When Maven compiles the project, it places compiled Java classes under `target/classes/`. It also copies the contents of `src/main/resources/` into that same output directory, preserving the directory structure beneath `resources/`.

After a build, the relevant output looks like this:

```text
target/
└── classes/                 <-- classpath root
    ├── com/
    │   └── learning/
    │       └── config/
    │           └── BankConfig.class
    ├── bank.properties
    └── config/
        └── payment.properties
```

Notice the mapping:

| Source file | Runtime location | Classpath-relative resource path |
|---|---|---|
| `src/main/resources/bank.properties` | `target/classes/bank.properties` | `bank.properties` |
| `src/main/resources/config/payment.properties` | `target/classes/config/payment.properties` | `config/payment.properties` |

The classpath-relative path excludes `target/classes/`, because `target/classes/` is already the root. This is why the Spring location is `classpath:bank.properties`, not `classpath:target/classes/bank.properties`.

#### 3. Load each file with Spring's `@PropertySource`

For the root-level file:

```java
@PropertySource("classpath:bank.properties")
```

For the file inside the `config` directory:

```java
@PropertySource("classpath:config/payment.properties")
```

The path after `classpath:` is always relative to a classpath root. It mirrors the file's path *under* `src/main/resources/`.

#### 4. Verify resource lookup with Java's ClassLoader

You can also ask the class loader to find a resource. This small example can be placed in a class that runs with the application's normal Maven classpath:

```java
var classLoader = Thread.currentThread().getContextClassLoader();

var resource = classLoader.getResource("bank.properties");

if (resource == null) {
    throw new IllegalStateException("bank.properties was not found on the classpath");
}

System.out.println(resource);
```

The returned URL will typically point to a location similar to:

```text
file:/.../spring-ioc-banking/target/classes/bank.properties
```

The exact absolute path depends on where the project is located. The important part is that the class loader found `bank.properties` relative to a classpath root.

For the nested resource, use:

```java
classLoader.getResource("config/payment.properties");
```

Do not include `src/main/resources/` or `target/classes/` in either lookup path.

#### 5. Common classpath mistakes

- **Including the source folder:** `classpath:src/main/resources/bank.properties` is incorrect. `src/main/resources` is the build-time source location, not part of the runtime resource path.
- **Including the output root:** `classpath:target/classes/bank.properties` is incorrect for the same reason. `target/classes` is the classpath root.
- **Using the wrong nested path:** if the file is at `src/main/resources/config/payment.properties`, the lookup path must include `config/`.
- **Forgetting to rebuild or reload resources:** after adding or moving a resource, run a Maven build (for example, `mvn clean package`) and ensure the file appears under `target/classes/`.

**Mental model:** Maven copies everything *inside* `src/main/resources/` to the classpath output root. At runtime, Java and Spring look up resources using paths relative to that root.

### `@PropertySource`

`@PropertySource` loads a properties file into Spring's `Environment` when the configuration class is processed:

```java
@Configuration
@ComponentScan(basePackages = "com.learning")
@PropertySource("classpath:bank.properties")
public class BankConfig {
}
```

It loads the properties; it does not automatically inject them into application fields.

### Reading properties through `Environment`

The `Environment` API provides programmatic access to configured properties:

```java
Environment environment = context.getEnvironment();

String currency = environment.getProperty("bank.currency");
```

`getProperty(String)` returns a `String` by default.

Spring can also convert a property to a requested type:

```java
BigDecimal initialBalance = environment.getProperty(
        "bank.initial-balance",
        BigDecimal.class
);
```

This retrieves the textual property and converts it to `BigDecimal`.

### Injecting individual properties with `@Value`

`@Value` injects an individual property into a Spring-managed bean.

Field injection:

```java
@Value("${bank.currency}")
private String currency;
```

Constructor parameter injection:

```java
@Service
public class BankingService {
    private final AccountRepository accountRepository;
    private final String currency;
    private final BigDecimal initialBalance;

    public BankingService(
            AccountRepository accountRepository,
            @Value("${bank.currency}") String currency,
            @Value("${bank.initial-balance}") BigDecimal initialBalance) {
        this.accountRepository = accountRepository;
        this.currency = currency;
        this.initialBalance = initialBalance;
    }
}
```

Spring resolves the placeholders from its property sources and converts values to target parameter types when conversion is supported.

For required configuration, constructor injection is preferable: it makes the dependency explicit, makes the value available during construction, and allows the field to be `final`. Field injection happens after object construction, so the injected value is not available inside the constructor.

### Default property values

A placeholder can specify a fallback value:

```java
@Value("${bank.currency:INR}")
private String currency;
```

Here, `INR` is used if `bank.currency` cannot be resolved from the configured property sources.

### Connection to the bean lifecycle

For the bean in our experiment, the relevant lifecycle sequence is:

1. Spring creates the object by invoking its constructor.
2. Spring performs applicable dependency and field-property injection.
3. Spring invokes initialization callbacks such as `@PostConstruct`.

Therefore, a field-injected property is not available inside the constructor, but it is available in `@PostConstruct`. With constructor parameter injection, the value is available immediately inside the constructor.

### Spring Core properties vs Spring Boot YAML

Spring Framework Core supports loading `.properties` files using `@PropertySource`. It does not natively parse YAML through `@PropertySource`; a plain Spring Core application needs additional parsing/configuration for YAML.

Spring Boot provides built-in YAML configuration support. We will cover `application.yml` when we reach Spring Boot.

