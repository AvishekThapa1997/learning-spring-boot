# JPA and Hibernate — Learning Notes

These notes summarize the concepts covered so far while learning JPA with Hibernate as the persistence provider in Spring Boot. They intentionally focus on the topics already discussed.

## 1. JPA vs Hibernate

**JPA (Jakarta Persistence)** is a Java specification. It defines standard APIs and annotations for mapping Java objects to relational tables and managing persistence.

Examples:
- `EntityManager`
- `EntityManagerFactory`
- `@Entity`
- `@Id`
- `@GeneratedValue`
- `@Column`
- `@PersistenceContext`

**Hibernate ORM** is an implementation of the JPA specification. It implements the persistence behaviour behind APIs such as `EntityManager`, including ORM mapping, SQL generation, entity state tracking, dirty checking, and JDBC interaction.

| JPA | Hibernate |
|---|---|
| Specification and standard API | ORM implementation |
| Defines `EntityManager` | Implements its behaviour |
| Defines mapping annotations | Interprets mappings and performs persistence work |
| Defines persistence-context semantics | Implements the persistence context |

In this project, we use JPA APIs with Hibernate as the provider. Hibernate's native `Session` API is not our primary learning path.

## 2. EntityManagerFactory

`EntityManagerFactory` is the JPA factory responsible for creating `EntityManager` instances.

In Spring Boot, the framework configures the factory from the application's JPA and database configuration. Application code normally does not create it manually.

### Responsibilities

The factory represents a configured persistence unit and manages the infrastructure needed to create EntityManagers. This includes entity metadata, mapping configuration, and provider services used by Hibernate.

Hibernate uses that infrastructure when performing persistence operations.

### Why is it shared?

- Creating an EntityManagerFactory is relatively expensive.
- It is designed to be shared by the application.
- It is thread-safe.
- It creates or coordinates multiple EntityManager instances.

Usually, an application has one EntityManagerFactory per persistence unit, rather than one per request or transaction.

### Does it hold a dedicated database connection for every EntityManager?

No. Database connections are normally obtained through a connection pool. The factory is not a pool of permanently assigned JDBC connections, nor does every EntityManager permanently own one connection.

### Does EntityManagerFactory generate SQL?

Not directly for each operation. Application code calls JPA APIs through EntityManager. Hibernate, as the provider, translates persistence operations into SQL and uses JDBC to communicate with the database.

## 3. EntityManager

`EntityManager` is the JPA API used to interact with the persistence context.

Common operations:

```java
entityManager.persist(student);
entityManager.find(Student.class, id);
entityManager.remove(student);
```

It provides operations to persist, find, and remove entities, and to manage entity state within a persistence context.

### EntityManager is stateful

An EntityManager is associated with a persistence context. That context contains state such as:

- Managed entity instances.
- Entity identity information.
- State snapshots used for dirty checking.
- Pending persistence changes, including inserts, updates, and deletes.

Therefore, EntityManager is not just a stateless utility object.

### Why not share one actual EntityManager globally?

EntityManager is **not thread-safe**. Concurrent requests must not share the same actual EntityManager. Otherwise, their managed entities, pending changes, flush operations, and lifecycle operations could interfere with one another.

The common transaction-scoped model gives each transaction its own persistence context and associated EntityManager.

| EntityManagerFactory | EntityManager |
|---|---|
| Factory for EntityManagers | Performs persistence operations |
| Expensive to create | Created by the factory |
| Thread-safe | Not thread-safe |
| Shared at application/persistence-unit level | Normally associated with a transaction-scoped persistence context |
| Represents persistence-unit infrastructure | Works with stateful entity-management context |

## 4. Persistence Context

A **Persistence Context** is an in-memory context in which entity instances are managed by JPA.

It is more than a cache. It:
- Tracks which entity instances are managed.
- Maintains entity identity within the context.
- Tracks changes to managed entities.
- Coordinates synchronization of changes with the database.

### 4.1 First-level cache and entity identity

Suppose both calls run within the same persistence context:

```java
Student first = entityManager.find(Student.class, 10L);
Student second = entityManager.find(Student.class, 10L);
```

If the entity is already managed in that context, the second lookup returns the same managed Java object.

```java
first == second // true
```

Within one persistence context, one managed entity instance represents a given entity type and primary-key identity.

Conceptually:

```text
(Entity type, Primary key) -> Managed entity instance
```

This guarantee is local to one persistence context. Two different persistence contexts can contain different Java objects representing the same database row.

### 4.2 Query results become managed

If a query returns 100 entity instances, those returned entities become managed by the persistence context, assuming the query is executed in a context that manages them.

**Managed does not mean modified.** An entity can be managed and remain unchanged. Hibernate does not issue an UPDATE for every managed entity.

### 4.3 Dirty checking

Hibernate tracks changes to managed entities.

A simplified description of the common snapshot-based mechanism:

1. Hibernate has a snapshot of an entity's persistent state.
2. Application code changes a managed entity.
3. At flush time, Hibernate checks the current state against the snapshot.
4. If persistent state changed, Hibernate schedules or executes an UPDATE as appropriate.
5. If nothing changed, no UPDATE is needed for that entity.

Example:

```java
Student student = entityManager.find(Student.class, 10L);
student.setEmail("new-email@example.com");
```

If `student` is managed and the change occurs within a transaction, an explicit `update()` call is generally not required. Hibernate detects the change and synchronizes it during flush.

This is **dirty checking**.

> Note: Snapshot-based comparison is the common conceptual model. Hibernate also supports optimizations such as bytecode-enhanced dirty tracking.

### 4.4 Large persistence contexts

A persistence context containing many entities can consume memory and increase flush work.

For large batch operations, a common strategy is to periodically flush and clear:

```java
entityManager.flush();
entityManager.clear();
```

- `flush()` synchronizes pending changes with the database.
- `clear()` detaches all managed entities from the persistence context.

This is a batch-processing technique, not something to add indiscriminately to ordinary application code.

## 5. Entity Lifecycle States

JPA defines four main entity lifecycle states: **Transient, Managed, Detached, and Removed**.

### 5.1 Transient

A newly created Java object is transient until it becomes managed.

```java
Student student = new Student();
student.setName("Alex");
```

Even if the class has `@Entity`, creating an object with `new` does not automatically make it managed.

- It is not associated with a persistence context.
- Changes are not automatically tracked by JPA.
- No automatic INSERT is scheduled merely because the object exists.

### 5.2 Managed

An entity is managed when associated with a persistence context.

```java
entityManager.persist(student);

Student student = entityManager.find(Student.class, 10L);
```

- It is associated with a persistence context.
- Changes to persistent fields can be detected through dirty checking.
- Changes can be synchronized with the database during flush.

### 5.3 Detached

A detached entity is no longer associated with a persistence context.

The Java object still exists and can be read or modified as an ordinary Java object, but changes are no longer automatically tracked by the former persistence context.

An entity can become detached when:
- A transaction-scoped persistence context ends.
- `entityManager.detach(entity)` is called.
- `entityManager.clear()` is called.

```java
entityManager.detach(student); // Detach one entity.
entityManager.clear();         // Detach all managed entities.
```

### 5.4 Removed

Calling `remove()` on a managed entity marks it for deletion:

```java
entityManager.remove(student);
```

- The entity enters the removed state.
- The Java object still exists in memory.
- DELETE is synchronized with the database during flush.
- The object can still be accessed as a Java object, but it is marked for removal.

#### Can removal be reversed?

If the entity is removed but the DELETE has not yet been flushed, calling `persist()` can make it managed again and cancel the pending removal.

Do not assume that calling `persist()` after the DELETE has already been flushed restores the original row.

### 5.5 Lifecycle summary

| State | Associated with persistence context? | Changes automatically tracked? |
|---|---:|---:|
| Transient | No | No |
| Managed | Yes | Yes |
| Detached | No | No |
| Removed | Yes, in removed state | Scheduled for deletion |

## 6. Transaction-Scoped Persistence Context

In the common Spring/JPA transaction-scoped model, a persistence context is associated with a transaction.

```text
Transaction A
    |
    EntityManager A
    |
    Persistence Context A

Transaction B
    |
    EntityManager B
    |
    Persistence Context B
```

The two transactions can manage separate Java objects representing the same database row.

### Why not use one global persistence context?

A global context shared by concurrent requests would create unsafe shared mutable state. EntityManager is not thread-safe, so concurrent operations could interfere with entity state, dirty checking, pending changes, and flush operations.

Transaction-scoped contexts isolate in-memory entity-management state for independent transactions.

### Does this solve all concurrency problems?

No. Separate persistence contexts do not automatically prevent database-level race conditions.

For example, two transactions can both read the same row and later attempt to update it. Handling such conflicts requires appropriate database isolation and/or locking strategies, such as optimistic or pessimistic locking.

## 7. `@PersistenceContext`

In a Spring repository, we commonly write:

```java
@Repository
public class StudentRepositoryImpl {

    @PersistenceContext
    private EntityManager entityManager;
}
```

`@PersistenceContext` is used to inject an EntityManager reference.

### How does this differ from creating an EntityManager manually?

In plain JPA, application code can create the factory and then request an EntityManager from it:

```java
EntityManagerFactory factory =
        Persistence.createEntityManagerFactory("myPersistenceUnit");

EntityManager entityManager = factory.createEntityManager();
```

In a Spring Boot application, Spring configures the EntityManagerFactory and `@PersistenceContext` supplies an EntityManager reference through Spring's transaction-aware mechanism. This is why application repository code normally does not call `createEntityManager()` itself.

### Why can the same injected field work across transactions?

In Spring's usual transaction-scoped arrangement, the injected reference is a **shared proxy**, not one actual EntityManager concurrently shared by all requests.

Conceptually:

```text
StudentRepositoryImpl
        |
        v
Shared EntityManager Proxy
        |
        +---- Transaction A -> Actual EntityManager A
        |
        +---- Transaction B -> Actual EntityManager B
```

The proxy delegates operations to the EntityManager associated with the current transaction.

Therefore:
- The repository can have one injected `entityManager` field.
- Different transactions can use different actual EntityManager instances.
- Each transaction can have its own persistence context.

The proxy mechanism is related to Spring infrastructure and AOP-style interception. Its implementation will be revisited when learning Spring AOP.

**Important:** This does not mean a new EntityManager is created for every method call. Calls within the same transaction use the transaction-associated EntityManager.

## 8. `@Transactional` and JPA

`@Transactional` declares that a method should execute within a Spring-managed transaction.

Example:

```java
@Service
public class StudentService {

    private final IStudentRepository studentRepository;

    public StudentService(IStudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Transactional
    public void save(Student student) {
        studentRepository.save(student);
    }
}
```

### How would we manage the transaction without Spring?

With plain JPA in a Java SE application using a resource-local transaction, we manage the transaction through the `EntityTransaction` API obtained from the EntityManager:

```java
EntityManager entityManager = entityManagerFactory.createEntityManager();
EntityTransaction transaction = entityManager.getTransaction();

try {
    transaction.begin();

    entityManager.persist(student);

    transaction.commit();
} catch (RuntimeException exception) {
    if (transaction.isActive()) {
        transaction.rollback();
    }
    throw exception;
} finally {
    entityManager.close();
}
```

What each operation does:

- `entityManager.getTransaction()` obtains the resource-local transaction associated with that EntityManager.
- `transaction.begin()` starts the transaction.
- `entityManager.persist(student)` makes the entity managed and schedules/persists it within the transaction.
- `transaction.commit()` commits the transaction. Pending changes are flushed as part of committing.
- `transaction.rollback()` rolls back the transaction if an error occurs while it is active.
- `entityManager.close()` closes the EntityManager and releases its persistence context and resources.

This is the manual transaction-management approach. In a Spring application, `@Transactional` lets Spring's transaction infrastructure manage the transaction boundary, so application code usually does not call `begin()`, `commit()`, or `rollback()` itself.

> This example is for a Java SE, resource-local JPA setup. In a container-managed/JTA environment, transaction management is different; application code does not normally control the transaction with `EntityTransaction`.

### 8.1 What happens conceptually?

When a Spring-managed call enters a transactional method:

1. Spring's transaction infrastructure intercepts the call.
2. It starts a transaction or participates in an existing one, depending on transaction configuration.
3. The transaction is associated with the appropriate persistence context and EntityManager.
4. Repository operations use that EntityManager.
5. At transaction completion, pending persistence changes are flushed as needed.
6. The transaction is committed or rolled back.

The detailed interception mechanism will be covered with Spring AOP.

### 8.2 How do the concepts relate?

| Concept | Responsibility |
|---|---|
| `@Transactional` | Defines a transactional boundary |
| EntityManager | Provides operations to work with entities |
| Persistence Context | Tracks managed entities and their state |
| Hibernate | Implements ORM behaviour and synchronizes persistence changes |
| Database transaction | Provides database commit/rollback semantics |

Conceptual flow:

```text
@Transactional
      |
      v
Spring transaction infrastructure
      |
      v
Transaction-associated EntityManager
      |
      v
Persistence Context
      |
      v
Hibernate ORM
      |
      v
JDBC / Database
```

### 8.3 Why do writes need a transaction?

Operations such as `persist()` and `remove()` need transaction participation so database changes can be committed or rolled back.

For a managed entity, changing a field can be detected by dirty checking. The change is synchronized with the database when the persistence context is flushed within the transaction.

A transaction provides the unit of work in which these changes are coordinated.

### 8.4 Does every database query require an explicit `@Transactional`?

No. A SELECT can execute without an explicitly declared application-level transaction. However, a transaction is often useful when multiple reads must form one consistent business operation or when lazy-loaded state must be accessed while the persistence context is available.

Write operations such as `persist()` and `remove()` require an active transaction for normal transactional persistence.

Spring Data repository methods may have their own transaction configuration. A custom repository that directly uses EntityManager should not assume it automatically receives the same transaction behaviour as a Spring Data repository method. Define the appropriate service-level transaction boundary.

## 9. Experiment: `GenerationType.IDENTITY` and Dirty Checking

We tested:

```java
@Transactional
public void save(Student student) {
    studentRepository.save(student);
    student.setEmail("student_52@yopmail.com");
}
```

The repository's `save()` implementation calls:

```java
entityManager.persist(student);
```

Observed SQL:

```sql
insert into students (...) values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?);

update students
set age=?,
    country=?,
    state=?,
    email=?,
    is_monitor=?,
    name=?,
    permanent_country=?,
    permanent_state=?,
    updated_at=?
where id=?;
```

### Why did both INSERT and UPDATE happen?

1. `persist(student)` makes the transient entity managed.
2. With `GenerationType.IDENTITY`, Hibernate generally needs to execute the INSERT early to obtain the database-generated primary key.
3. The application then changes the email on the managed entity.
4. Hibernate detects the change through dirty checking.
5. During flush, Hibernate executes an UPDATE to synchronize the changed entity state.

### Why did the UPDATE include more than the email column?

Hibernate's generated UPDATE can include multiple mapped updateable columns, even when the application changed only one property.

`@DynamicUpdate` can change SQL generation so that Hibernate includes only columns considered changed. It has trade-offs and should not be added automatically without a reason.

### Important nuance

The exact timing of SQL execution depends on the identifier strategy and provider behaviour. `IDENTITY` commonly requires an early INSERT to obtain the generated identifier. Do not assume every identifier strategy has identical INSERT timing.

## 10. Quick Revision

- JPA is a specification; Hibernate is an implementation.
- EntityManagerFactory is shared, expensive to create, and thread-safe.
- EntityManager is stateful and not thread-safe.
- EntityManager is used to interact with a persistence context.
- A persistence context manages entity instances, identity, lifecycle, and change tracking.
- The persistence context acts as the first-level cache, but it is more than a cache.
- Within one persistence context, one managed object represents a given entity type and primary-key identity.
- Managed does not mean modified.
- Dirty checking detects changes to managed entities and synchronizes them during flush.
- Transient, Managed, Detached, and Removed are the four main entity lifecycle states.
- `detach()` detaches one entity; `clear()` detaches all managed entities.
- `flush()` synchronizes pending changes with the database; it does not itself commit the transaction.
- In the common Spring transaction-scoped model, each transaction has its own persistence context.
- `@PersistenceContext` injects an EntityManager reference that Spring commonly implements through a shared proxy.
- `@Transactional` defines a transaction boundary; it does not itself perform ORM mapping or dirty checking.
- `GenerationType.IDENTITY` commonly causes Hibernate to execute INSERT early to obtain the generated identifier.
