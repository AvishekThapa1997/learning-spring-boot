# Spring Core: Profiles, Lazy Initialization, and Circular Dependencies

This module continues the `spring-ioc-banking` learning project using **Spring Framework Core**, Java 21, and Maven. It does not use Spring Boot or Spring MVC.

## 1. Conditional bean registration with profiles

### Why profiles are useful

An application may need different implementations of the same interface in different environments.

| Active profile | Repository implementation |
|---|---|
| `dev` | `InMemoryAccountRepository` |
| `prod` | `DatabaseAccountRepository` |

Registering both implementations can make injection by the `AccountRepository` interface ambiguous.

### `@Profile`

Spring Framework provides `@Profile` to register a bean only when a matching profile is active.

```java
@Repository
@Profile("dev")
public class InMemoryAccountRepository implements AccountRepository {
    // ...
}
```

```java
@Repository
@Profile("prod")
public class DatabaseAccountRepository implements AccountRepository {
    // ...
}
```

`@Profile` controls whether a bean definition is eligible for registration. It does not switch implementations dynamically after the context has started.

### Activating a profile programmatically

For a standalone Spring Core application, activate the profile before refreshing the context.

**File:** `src/main/java/com/learning/ProfileExampleApplication.java`

```java
package com.learning;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackages = "com.learning.repository")
public class ProfileExampleApplication {

    public static void main(String[] args) {
        try (var context = new AnnotationConfigApplicationContext()) {
            context.getEnvironment().setActiveProfiles("dev");
            context.register(ProfileExampleApplication.class);
            context.refresh();
        }
    }
}
```

Change `"dev"` to `"prod"` to test the database implementation.

The order matters:

1. Create the context.
2. Set the active profile.
3. Register the configuration.
4. Refresh the context.

During refresh, Spring processes configuration and component scanning, evaluates profile conditions, registers eligible bean definitions, and creates eager singleton beans.

Setting the active profile after `refresh()` does not make Spring re-evaluate the already-processed bean definitions or replace existing beans.

### `@Profile` versus `@Conditional`

`@Profile` is a specialized condition for environment/profile-based selection.

Spring Framework also provides `@Conditional`, which allows custom matching logic through a class implementing `Condition`. For example, a custom condition could inspect a property such as `bank.repository`.

Custom `Condition` implementations were intentionally deferred in this module. Spring Boot provides convenient conditional annotations such as:

- `@ConditionalOnProperty`
- `@ConditionalOnMissingBean`
- `@ConditionalOnClass`
- `@ConditionalOnBean`

These are Spring Boot features built on Spring Framework's conditional registration mechanism.

**Remember:** `@Profile` belongs to Spring Framework Core. Spring Boot makes profile configuration more convenient, but profiles are not a Spring Boot-only feature. Spring MVC uses the underlying Spring container; it does not independently provide this mechanism.

---

## 2. Lazy bean initialization

### Default behavior: eager singleton initialization

By default, Spring eagerly creates non-lazy singleton beans while initializing the application context.

A bean can therefore be constructed during `context.refresh()` even if application code never calls `context.getBean()` for it.

### Experiment: observe eager initialization

**File:** `src/main/java/com/learning/lazy/LazyBeanDemo.java`

```java
package com.learning.lazy;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

@Component
public class LazyBeanDemo {

    public LazyBeanDemo() {
        System.out.println("LazyBean Demo Constructor called");
    }

    @PostConstruct
    public void initialize() {
        System.out.println("LazyBean initialized");
    }

    @PreDestroy
    public void destroy() {
        System.out.println("LazyBean destroyed");
    }
}
```

**File:** `src/main/java/com/learning/lazy/LazyBeanDemoApplication.java`

```java
package com.learning.lazy;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackages = "com.learning.lazy")
public class LazyBeanDemoApplication {

    public static void main(String[] args) {
        try (var context = new AnnotationConfigApplicationContext(
                LazyBeanDemoApplication.class)) {
            System.out.println("Spring context initialized");
        }
    }
}
```

Without `@Lazy`, the constructor and `@PostConstruct` run before `Spring context initialized`. The `@PreDestroy` callback runs when the context closes.

### Applying `@Lazy`

Add `@Lazy` to the bean:

```java
@Component
@Lazy
public class LazyBeanDemo {
    // ...
}
```

Spring registers the bean definition but does not instantiate this singleton during context refresh, provided no eager bean requires it.

If application code later requests it:

```java
context.getBean(LazyBeanDemo.class);
```

Spring creates it at that point and invokes its initialization callbacks.

If the lazy bean is never instantiated, its constructor and initialization callbacks do not run, and there is no instantiated bean for Spring to invoke a destruction callback on.

### An eager bean depends on a lazy bean

Consider an eager singleton that directly requires the lazy bean through constructor injection:

```java
@Component
public class LazyDemoService {

    private final LazyBeanDemo lazyBeanDemo;

    public LazyDemoService(LazyBeanDemo lazyBeanDemo) {
        this.lazyBeanDemo = lazyBeanDemo;
        System.out.println("LazyDemoService constructor called");
    }
}
```

Even though `LazyBeanDemo` has `@Lazy`, Spring must resolve that dependency while creating the eager `LazyDemoService`. Consequently, Spring creates `LazyBeanDemo` during context initialization.

**Key principle:** Class-level `@Lazy` delays normal eager creation, but it does not prevent an eager dependent bean from triggering creation of that dependency.

### Deferring dependency resolution

There are two useful approaches.

**A. `@Lazy` at the injection point**

Spring can inject a lazy-resolution proxy. The target bean is resolved when the proxy is first used.

**B. `ObjectProvider<T>`**

Spring injects a provider, and application code explicitly requests the dependency when needed:

```java
@Component
public class LazyDemoService {

    private final ObjectProvider<LazyBeanDemo> beanProvider;

    public LazyDemoService(ObjectProvider<LazyBeanDemo> beanProvider) {
        this.beanProvider = beanProvider;
    }

    public void execute() {
        LazyBeanDemo bean = beanProvider.getObject();
        // Use bean
    }
}
```

`ObjectProvider` does not change the bean's scope. It defers the lookup. For a singleton bean, repeated `getObject()` calls return the same singleton instance; for a prototype bean, each lookup normally returns a new instance.

---

## 3. Circular dependencies

### What is a circular dependency?

A circular dependency exists when beans depend on each other, directly or through a chain of other beans.

For example:

- `ServiceA` requires `ServiceB`.
- `ServiceB` requires `ServiceA`.

### Constructor-based circular dependency

**File:** `src/main/java/com/learning/circular/ServiceA.java`

```java
package com.learning.circular;

import org.springframework.stereotype.Component;

@Component
public class ServiceA {

    private final ServiceB serviceB;

    public ServiceA(ServiceB serviceB) {
        this.serviceB = serviceB;
        System.out.println("ServiceA constructor called");
    }
}
```

**File:** `src/main/java/com/learning/circular/ServiceB.java`

```java
package com.learning.circular;

import org.springframework.stereotype.Component;

@Component
public class ServiceB {

    private final ServiceA serviceA;

    public ServiceB(ServiceA serviceA) {
        this.serviceA = serviceA;
        System.out.println("ServiceB constructor called");
    }
}
```

**File:** `src/main/java/com/learning/circular/CircularDependencyApplication.java`

```java
package com.learning.circular;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackages = "com.learning.circular")
public class CircularDependencyApplication {

    public static void main(String[] args) {
        try (var context = new AnnotationConfigApplicationContext(
                CircularDependencyApplication.class)) {
            System.out.println("Spring context initialized");
        }
    }
}
```

The context fails during initialization because neither constructor can be called without first resolving the other bean.

The dependency sequence is:

1. Spring starts creating `ServiceA`.
2. Its constructor requires `ServiceB`.
3. Spring starts creating `ServiceB`.
4. Its constructor requires `ServiceA`.
5. `ServiceA` has not completed construction, so Spring cannot supply it as the constructor argument.

Java allocates memory and initializes fields to default values as part of object creation, but that does not mean the object has completed construction or is ready to be used. Constructor injection requires the dependency before the dependent constructor can execute.

### Setter-based circular dependency

Setter injection changes the construction sequence. Spring can instantiate an object before supplying its setter dependencies.

For example:

```java
@Component
public class ServiceA {

    private ServiceB serviceB;

    public ServiceA() {
        System.out.println("ServiceA constructor called");
    }

    @Autowired
    public void setServiceB(ServiceB serviceB) {
        this.serviceB = serviceB;
        System.out.println("ServiceB injected into ServiceA");
    }
}
```

`ServiceB` uses the corresponding pattern with a `ServiceA` field and an `@Autowired` setter.

In the experiment, both constructors ran, followed by both setter methods, and the context initialized successfully.

For eligible singleton beans, Spring can resolve certain setter- or field-injection cycles using early singleton references. This is not guaranteed for every circular dependency: scope, proxying, and bean initialization details matter.

### `ObjectProvider` as another way to defer a dependency

Instead of directly requiring the other bean in the constructor, a bean can receive an `ObjectProvider`:

```java
@Component
public class ServiceA {

    private final ObjectProvider<ServiceB> serviceBProvider;

    public ServiceA(ObjectProvider<ServiceB> serviceBProvider) {
        this.serviceBProvider = serviceBProvider;
    }

    public void execute() {
        ServiceB serviceB = serviceBProvider.getObject();
        // Use ServiceB
    }
}
```

This avoids immediately resolving `ServiceB` while constructing `ServiceA`. The provider lookup happens later, when `getObject()` is called.

This can break an immediate constructor dependency cycle, but it does not automatically make every circular design safe. The dependency must be requested at a time when the target bean can be resolved.

### Why avoiding circular dependencies is usually better

Although Spring can resolve some setter/field-based cycles, a circular dependency often indicates excessive coupling or unclear responsibilities.

Consider whether:

- One service is doing too much.
- Both services should depend on a smaller shared abstraction.
- A third service should coordinate the workflow.
- One dependency can be replaced with an event or another explicit boundary.

**Engineering principle:** Do not use framework mechanisms merely to work around a dependency cycle before questioning why the cycle exists. Prefer a design with clear, one-directional dependencies.

Spring Boot rejects circular references by default. This encourages applications to avoid cycles rather than relying on framework workarounds.

---

## 4. Key takeaways

| Topic | Main point |
|---|---|
| `@Profile` | Registers beans only when the matching profile is active. |
| Profile activation | Set the active profile before refreshing the context. |
| `@Conditional` | Spring Core mechanism for custom conditional registration; custom implementation deferred. |
| Eager singleton | Created during context initialization by default. |
| `@Lazy` | Defers bean instantiation until requested, unless an eager dependency triggers it. |
| `ObjectProvider` | Defers dependency lookup until `getObject()` is called. |
| Constructor circular dependency | Cannot be resolved because each constructor requires the other bean first. |
| Setter/field circular dependency | Spring can resolve certain singleton cycles through early references. |
| Design guidance | Prefer removing circular dependencies through better separation of responsibilities. |

## 5. Learning boundary

This module focused on Spring Framework Core concepts relevant to understanding the container:

- Profiles and environment-based bean selection.
- Lazy initialization and deferred dependency resolution.
- Circular dependencies and Spring's singleton creation behavior.

Custom `Condition` implementations and Spring Boot's `@ConditionalOn...` annotations are intentionally left for the Spring Boot learning phase.
