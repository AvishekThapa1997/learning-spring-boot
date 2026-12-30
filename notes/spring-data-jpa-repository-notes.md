# Spring Data JPA `JpaRepository` — Complete Notes

This note covers the **`JpaRepository` interface hierarchy**, **how to use it**, **derived query methods (query by method name)**, **sorting**, and **pagination**, with examples modeled on the `hibernate-demo` module (`Student`, `Department`, `StudentProfile`, and `skills`).

---

## 1. What Is `JpaRepository`?

`JpaRepository<T, ID>` is Spring Data JPA's primary repository interface. You only declare an **interface** — you do **not** write an implementation class.

- `T` = the entity type (e.g., `Student`, `Department`)
- `ID` = the type of the entity's `@Id` field (e.g., `Long`)

At startup, Spring Data generates a proxy backed by `SimpleJpaRepository` (which uses JPA's `EntityManager` under the hood) and registers it as a Spring bean ready for constructor injection.

> **Why it replaces boilerplate DAOs:** Instead of writing `BaseRepository`, `ICrudRepository`, `StudentRepositoryImpl`, and `DepartmentRepositoryImpl` by hand, extending `JpaRepository<Student, Long>` gives you CRUD, batching, flushing, sorting, and pagination out of the box.

---

## 2. `JpaRepository` Interface Hierarchy

*(Spring Data JPA 3.x / 4.x — used by Spring Boot 3.x and 4.x)*

```mermaid
flowchart TD
    Repo["Repository&lt;T, ID&gt;\n(Marker interface)"]
    Crud["CrudRepository&lt;T, ID&gt;\n(save, findById, delete, count...)"]
    Paging["PagingAndSortingRepository&lt;T, ID&gt;\n(findAll(Sort), findAll(Pageable))"]
    ListCrud["ListCrudRepository&lt;T, ID&gt;\n(returns List&lt;T&gt; instead of Iterable&lt;T&gt;)"]
    ListPaging["ListPagingAndSortingRepository&lt;T, ID&gt;\n(findAll(Sort) returns List&lt;T&gt;)"]
    QBE["QueryByExampleExecutor&lt;T&gt;\n(findOne/findAll with Example&lt;T&gt;)"]
    Jpa["JpaRepository&lt;T, ID&gt;\n(flush, saveAndFlush, batch delete, getReferenceById)"]

    Repo --> Crud
    Repo --> Paging
    Crud --> ListCrud
    Paging --> ListPaging
    ListCrud --> Jpa
    ListPaging --> Jpa
    QBE --> Jpa
```

### Role of Each Interface

| Interface | Package | What It Adds / Changes |
| --- | --- | --- |
| `Repository<T, ID>` | `org.springframework.data.repository` | Empty **marker interface**. Tells Spring Data "this is a repository" and captures domain/ID types. Lets you expose only selected methods if you want a restricted repository. |
| `CrudRepository<T, ID>` | `org.springframework.data.repository` | Basic CRUD: `save`, `saveAll`, `findById`, `existsById`, `findAll`, `findAllById`, `count`, `deleteById`, `delete`, `deleteAll`. Returns `Iterable<T>` for multi-item methods. |
| `ListCrudRepository<T, ID>` | `org.springframework.data.repository` | Extends `CrudRepository` and narrows `saveAll`, `findAll`, and `findAllById` to return **`List<T>`** instead of `Iterable<T>`. |
| `PagingAndSortingRepository<T, ID>` | `org.springframework.data.repository` | Adds `findAll(Sort)` and `findAll(Pageable)`. *(Does **not** extend `CrudRepository` since Spring Data 3.0.)* |
| `ListPagingAndSortingRepository<T, ID>` | `org.springframework.data.repository` | Extends `PagingAndSortingRepository` and narrows `findAll(Sort)` to return **`List<T>`**. |
| `QueryByExampleExecutor<T>` | `org.springframework.data.repository.query` | Adds dynamic matching via `Example<T>` (`findOne`, `findAll`, `count`, `exists` with `Example`). |
| `JpaRepository<T, ID>` | `org.springframework.data.jpa.repository` | JPA-specific features: `flush()`, `saveAndFlush()`, `saveAllAndFlush()`, `deleteAllInBatch()`, `deleteAllByIdInBatch()`, `getReferenceById()` (lazy proxy). |

### Which Interface Should You Extend?

- **In most Spring Boot + JPA apps:** extend **`JpaRepository<T, ID>`**.
- **If you want a minimal/read-only repository:** extend `Repository<T, ID>` and declare only the exact methods you want callers to use (e.g., only `findById` and `findAll`).
- **If you aren't using JPA-specific features** (like `flush` / batch delete): `ListCrudRepository` + `ListPagingAndSortingRepository` also work.

---

## 3. How to Use `JpaRepository`

### Step 1: Define the Repository Interface

```java
package com.learning.repository.student;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.learning.entity.Student;

public interface JpaIStudentRepository extends JpaRepository<Student, Long> {
    // Built-in CRUD, sorting, and pagination methods are already inherited.
    // Add custom query methods here:
    Optional<Student> findByEmail(String email);
    List<Student> findAllByDepartmentId(Long departmentId);
}
```

### Step 2: Inject It into a `@Service`

```java
@Service
public class StudentServiceImpl implements IStudentService {

    private final JpaIStudentRepository studentRepository;

    public StudentServiceImpl(JpaIStudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Override
    @Transactional
    public void save(Student student) {
        studentRepository.save(student); // persist (new) or merge (existing)
    }

    @Override
    @Transactional
    public Student findById(Long id) {
        return studentRepository.findById(id)
            .orElseThrow(() -> new StudentNotFoundException(id));
    }

    @Override
    @Transactional
    public void remove(Long id) {
        Student student = studentRepository.findById(id)
            .orElseThrow(() -> new StudentNotFoundException(id));
        studentRepository.delete(student);
    }
}
```

### Common Built-In Methods Cheat Sheet

| Method | Behavior / Notes |
| --- | --- |
| `save(entity)` | Calls `persist()` if ID is `null`/new, or `merge()` if detached/existing. |
| `saveAndFlush(entity)` | Saves and immediately flushes SQL to the database inside the current transaction. |
| `saveAll(entities)` | Saves a collection of entities in a single call. |
| `findById(id)` | Returns `Optional<T>`. Executes SQL immediately. |
| `getReferenceById(id)` | Returns a lazy **proxy** without hitting the DB until a non-ID field is accessed (good for setting foreign keys, e.g., `student.setDepartment(deptRepo.getReferenceById(deptId))`). |
| `findAll()` | Returns `List<T>` (never `null`; empty list if no rows). |
| `findAll(Sort sort)` | Returns `List<T>` ordered by `sort`. |
| `findAll(Pageable pageable)` | Returns `Page<T>` with slice data + total count. |
| `existsById(id)` | Checks existence (`boolean`) without loading the whole entity. |
| `count()` | Returns total row count (`long`). |
| `delete(entity)` / `deleteById(id)` | Deletes row(s). Note: `deleteById` does **not** throw a custom not-found exception if the ID is missing — fetch first if you want `StudentNotFoundException`. |
| `deleteAllInBatch(entities)` | Single `DELETE ... WHERE id IN (...)` query (bypasses JPA lifecycle callbacks and cascades). |
| `flush()` | Synchronizes pending persistence context changes to the DB. |

### Overriding Built-In Methods (e.g., to Add `@EntityGraph`)

You can override inherited methods like `findAll()` just to attach `@EntityGraph` without writing any JPQL:

```java
@Override
@EntityGraph(attributePaths = { "skills", "department", "profile" })
List<Student> findAll();
```

And the same works for `findAll(Sort)`:

```java
@Override
@EntityGraph(attributePaths = { "skills", "department", "profile" })
List<Student> findAll(Sort sort);
```

### Return Type Best Practice: `Optional<T>` vs Collections

| Query Kind | Good Return Type | Why |
| --- | --- | --- |
| Single item (`findById`, `findByEmail`) | `Optional<Student>` | Item may or may not exist. |
| Multiple items (`findAll`, `findAllByDepartmentId`, `findSkillsByStudentId`) | `List<Student>` / `Set<String>` | Empty collection already means "no results." Spring Data **never** returns `null` for collection queries. Avoid `Optional<List<T>>` / `Optional<Set<T>>`. |

---

## 4. Derived Query Methods (Query Based on Method Name)

Spring Data parses your repository method name and generates the JPQL automatically at startup.

### Anatomy of a Method Name

```
<Prefix><OptionalSubject>By<Property><Keyword><And/Or...><OrderBy<Property><Asc|Desc>>
```

Example:

```java
List<Student> findTop5ByDepartmentIdAndAgeGreaterThanEqualOrderByNameAsc(Long departmentId, Integer minAge);
//            └─┬─┘    └────┬───────┘ └┬┘ └─┬───────────────┘ └───┬──────┘
//           Subject    Predicate 1   Op   Predicate 2         Sorting
```

### Supported Prefixes (Subjects)

| Prefix | Example | Return Type |
| --- | --- | --- |
| `find...By` / `read...By` / `get...By` / `query...By` | `findByEmail(String email)` | `Optional<Student>`, `List<Student>`, `Student` |
| `count...By` | `countByDepartmentId(Long id)` | `long` |
| `exists...By` | `existsByEmail(String email)` | `boolean` |
| `delete...By` / `remove...By` | `deleteByEmail(String email)` | `void` or `long` (rows deleted) |
| `findDistinct...By` | `findDistinctByAge(Integer age)` | `List<Student>` |
| `findFirst<N>...By` / `findTop<N>...By` | `findTop3ByOrderByAgeDesc()` | `List<Student>` / `Optional<Student>` |

### Common Condition Keywords with Examples

| Keyword | Method Example | Generated JPQL Condition |
| --- | --- | --- |
| *(none)* / `Is` / `Equals` | `findByEmail(String email)` | `WHERE s.email = :email` |
| `Not` | `findByAgeNot(Integer age)` | `WHERE s.age <> :age` |
| `And` | `findByNameAndAge(String name, Integer age)` | `WHERE s.name = :name AND s.age = :age` |
| `Or` | `findByNameOrEmail(String name, String email)` | `WHERE s.name = :name OR s.email = :email` |
| `Between` | `findByAgeBetween(int min, int max)` | `WHERE s.age BETWEEN :min AND :max` |
| `LessThan` / `LessThanEqual` | `findByAgeLessThan(int age)` | `WHERE s.age < :age` |
| `GreaterThan` / `GreaterThanEqual` | `findByAgeGreaterThanEqual(int age)` | `WHERE s.age >= :age` |
| `Like` / `NotLike` | `findByNameLike(String pattern)` | `WHERE s.name LIKE :pattern` *(caller passes `%`)* |
| `Containing` | `findByNameContaining(String text)` | `WHERE s.name LIKE %:text%` |
| `StartingWith` / `EndingWith` | `findByEmailEndingWith(String domain)` | `WHERE s.email LIKE %:domain` |
| `IgnoreCase` | `findByNameContainingIgnoreCase(String text)` | `WHERE UPPER(s.name) LIKE UPPER(%:text%)` |
| `IsNull` / `IsNotNull` | `findByDepartmentIsNull()` | `WHERE s.department IS NULL` |
| `In` / `NotIn` | `findByAgeIn(List<Integer> ages)` | `WHERE s.age IN (:ages)` |
| `True` / `False` | `findByIsMonitorTrue()` | `WHERE s.isMonitor = true` |

### Traversing Nested / Related Properties

Use the exact Java field names from your entity (`@ManyToOne`, `@Embedded`, `@OneToOne`):

```java
// Student.department.id
List<Student> findAllByDepartmentId(Long departmentId);

// Student.department.code
List<Student> findAllByDepartmentCode(String code);

// Student.currentAddress.country (@Embedded Address)
List<Student> findAllByCurrentAddressCountry(String country);

// Student.profile.bio (@OneToOne StudentProfile)
List<Student> findAllByProfileBioContainingIgnoreCase(String keyword);
```

*(If there is an ambiguity between a field name like `departmentId` vs `department.id`, use `_` to disambiguate: `findAllByDepartment_Id(Long id)`.)*

### Common Gotcha: Always Include `By` Before `OrderBy`

```java
// WRONG — Spring Data splits on the FIRST "By", parsing this as:
//   findAllOrder  By  Id  -> expects WHERE id = ? parameter!
List<Department> findAllOrderById();
// Error: No parameter available for part id SIMPLE_PROPERTY

// CORRECT — include "By" before "OrderBy"
List<Department> findAllByOrderById();
List<Department> findAllByOrderByIdAsc();
List<Department> findAllByOrderByIdDesc();
```

### When to Use `@Query` (JPQL) Instead

Method names get unreadable past 2–3 conditions or when you need joins/projections. Switch to `@Query`:

```java
// Select collection elements (JPQL does NOT support SELECT * — select the alias!)
@Query("SELECT sk FROM Student s JOIN s.skills sk WHERE s.id = :id ORDER BY sk")
LinkedHashSet<String> findSkillsByStudentId(Long id);

// Join across a mapped relationship (always join via the field, e.g., d.students)
@Query("SELECT d FROM Department d JOIN d.students s WHERE s.id = :studentId")
Optional<Department> findByStudentId(Long studentId);
```

> **JPQL reminders:**
> - **No `SELECT *`:** JPQL queries Java entities/aliases, not table columns. Use `SELECT s`, `SELECT sk`, or `SELECT d`. *(The only place `*` is allowed is `COUNT(*)`.)*
> - **Always join via the mapped association** (`JOIN d.students s`), not an unrelated entity (`JOIN Student s`), which causes a cross join.
> - **`ORDER BY` must sort by what varies:** In `WHERE s.id = :id`, `ORDER BY s.id` does nothing because every row has the same student ID — use `ORDER BY sk` to sort skill names alphabetically.
> - **Watch `Set` vs `List`:** Plain `HashSet` does not guarantee preserving SQL `ORDER BY` order; use `List<String>` (or `LinkedHashSet<String>`).

---

## 5. Sorting

There are **3 main ways** to sort in Spring Data JPA.

### A. Fixed Sorting via Method Name (`OrderBy...Asc` / `Desc`)

Best when the sort order never changes.

```java
// Single field (default is ASC)
List<Department> findAllByOrderByIdAsc();
List<Student> findAllByDepartmentIdOrderByIdDesc(Long departmentId);

// Multiple fields: age DESC, then name ASC
List<Student> findAllByDepartmentIdOrderByAgeDescNameAsc(Long departmentId);
```

### B. Fixed Sorting via `@Query` (`ORDER BY`)

Best when you already have custom JPQL.

```java
@Query("SELECT s FROM Student s WHERE s.department.id = :deptId ORDER BY s.name ASC, s.id ASC")
List<Student> findStudentsInDeptSorted(Long deptId);
```

### C. Dynamic Sorting via `Sort` Parameter

Best when the sort field or direction is chosen at runtime (CLI menu choice, UI table header, REST query param `?sort=name,desc`).

> **Import check:** Always import `org.springframework.data.domain.Sort` (not `DataWebProperties.Sort`).

```java
// Repository
List<Student> findAllByDepartmentId(Long departmentId, Sort sort);

@Query("SELECT s FROM Student s WHERE s.department.id = :deptId")
List<Student> findByDept(Long deptId, Sort sort);
```

Calling with `Sort`:

```java
// Ascending by name
studentRepository.findAll(Sort.by("name").ascending());

// Descending by multiple fields
studentRepository.findAll(Sort.by(Sort.Direction.DESC, "age", "name"));

// Chained mixed directions: age DESC, then name ASC
Sort sort = Sort.by("age").descending().and(Sort.by("name").ascending());
studentRepository.findAllByDepartmentId(1L, sort);

// Type-safe (avoids hardcoding field name strings)
Sort typedSort = Sort.sort(Student.class).by(Student::getAge).descending()
    .and(Sort.sort(Student.class).by(Student::getName).ascending());
studentRepository.findAll(typedSort);

// No sorting
studentRepository.findAll(Sort.unsorted());
```

---

## 6. Pagination (`Pageable`, `PageRequest`, `Page`, `Slice`)

Pagination fetches data in chunks using SQL `LIMIT` and `OFFSET` instead of loading an entire table at once.

> **Important:** Page numbers in Spring Data are **0-based**!
> - `page = 0` → first page
> - `page = 1` → second page

### `Page<T>` vs `Slice<T>` vs `List<T>`

`Page<T>` **extends** `Slice<T>` — so `Page<T>` has everything `Slice<T>` has, plus the total count / total pages metadata (which requires an extra `COUNT(*)` query).

| Feature | `Page<T>` | `Slice<T>` | `List<T>` |
| --- | --- | --- | --- |
| **Inheritance** | `Page<T> extends Slice<T>` | Root paging slice interface | Standard Java `List` |
| **SQL queries executed** | **2 queries**: `SELECT ... LIMIT size OFFSET offset` + `SELECT COUNT(*)` | **1 query**: `SELECT ... LIMIT (size + 1) OFFSET offset` (drops the extra row before returning) | **1 query**: `SELECT ... LIMIT size OFFSET offset` |
| **Knows `hasNext()` / `hasPrevious()`?** | Yes | Yes | No |
| **Knows `getNumber()`, `getSize()`, `getContent()`?** | Yes | Yes | No |
| **Knows `getTotalElements()` / `getTotalPages()`?** | **Yes** | **No** | No |
| **Performance on huge tables** | Slower (`COUNT(*)` can be expensive on millions of rows) | Faster (avoids `COUNT(*)`) | Fastest (no extra row, no count) |
| **Best for** | Numbered pagination UI (`Page 1 of 10`, jump to page N) | Infinite scroll, "Load More", Next/Previous-only pagination | Fixed top-N slice when caller doesn't need navigation metadata |

> **How `Slice` knows `hasNext()` without `COUNT(*)`:** If you ask for page size `5`, Spring Data actually queries **`LIMIT 6`**.
> - If **6** rows come back → `hasNext()` is `true`, and it returns only the first **5**.
> - If **5 or fewer** rows come back → `hasNext()` is `false`.

**Quick rule of thumb:**
- Need *"Page 2 of 20 (Total: 98)"* or *"Jump to page 15"* → use **`Page<T>`**.
- Only need *"Next / Previous"* or *"Load More"* (like infinite scroll) → use **`Slice<T>`**.

### Example 1: Basic Pagination with `Page<T>`

```java
// Repository
public interface JpaIStudentRepository extends JpaRepository<Student, Long> {
    Page<Student> findAllByOrderById(Pageable pageable);
}

// Service
@Transactional
public Page<Student> findAllStudents(int page, int size) {
    Pageable pageable = PageRequest.of(page, size); // page is 0-based
    return studentRepository.findAllByOrderById(pageable);
}

// Inspecting Page<Student> metadata
Page<Student> studentPage = studentService.findAllStudents(0, 5);

List<Student> rows      = studentPage.getContent();       // students on this page (max 5)
int currentPage         = studentPage.getNumber() + 1;    // 1-based for display
int totalPages          = studentPage.getTotalPages();
long totalStudents      = studentPage.getTotalElements();
boolean hasNext         = studentPage.hasNext();
boolean hasPrevious     = studentPage.hasPrevious();
boolean isFirst         = studentPage.isFirst();
boolean isLast          = studentPage.isLast();
```

### Example 2: Pagination with `Slice<T>` (No `COUNT` Query)

```java
// Repository
Slice<Student> findAllByDepartmentId(Long departmentId, Pageable pageable);

// Service / Caller
Pageable pageable = PageRequest.of(0, 5, Sort.by("name").ascending());
Slice<Student> slice = studentRepository.findAllByDepartmentId(1L, pageable);

List<Student> rows = slice.getContent();
if (slice.hasNext()) {
    Pageable next = slice.nextPageable();
    // fetch next slice...
}
```

### Example 3: Combining Pagination + Dynamic `Sort`

```java
Pageable pageable = PageRequest.of(
    0,                                          // page index (0-based)
    5,                                          // page size
    Sort.by("age").descending().and(Sort.by("name").ascending())
);

Page<Student> page = studentRepository.findAll(pageable);
```

### Example 4: `Pageable` with Custom `@Query`

You can add a `Pageable` parameter to `@Query` methods — Spring Data generates the `COUNT` query automatically (or you can provide an explicit `countQuery`):

```java
@Query(
    value = "SELECT s FROM Student s WHERE s.department.id = :deptId",
    countQuery = "SELECT COUNT(s) FROM Student s WHERE s.department.id = :deptId"
)
Page<Student> findByDepartmentPaged(Long deptId, Pageable pageable);
```

### Example 5: Critical Gotcha — Pagination + Collection `@EntityGraph` (`HHH90003004`)

When you combine `Pageable` **directly** with a collection fetch (`@EntityGraph(attributePaths = { "skills" })` or `JOIN FETCH s.skills`), Hibernate logs:

```text
HHH90003004: firstResult/maxResults specified with collection fetch; applying in memory
```

Because joining `students` with `students_skills` multiplies rows, SQL `LIMIT 5` would cut a student's skills in half. So Hibernate **loads the entire table into memory** and paginates in Java — dangerous for large tables!

**Recommended production fix — Two-step pagination (ID page + fetch graph):**

```java
// Repository
@Query("SELECT s.id FROM Student s")
Page<Long> findAllIds(Pageable pageable);

@EntityGraph(attributePaths = { "skills", "department", "profile" })
List<Student> findAllByIdIn(List<Long> ids, Sort sort);
```

```java
// Service
@Override
@Transactional
public Page<Student> findAll(int page, int size) {
    Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());

    // Step 1: True SQL LIMIT/OFFSET on IDs only (no collection join!)
    Page<Long> idPage = studentRepository.findAllIds(pageable);
    if (idPage.isEmpty()) {
        return new PageImpl<>(List.of(), pageable, idPage.getTotalElements());
    }

    // Step 2: Fetch ONLY this page's entities + lazy associations in 1 query
    List<Student> students = studentRepository.findAllByIdIn(idPage.getContent(), pageable.getSort());
    return new PageImpl<>(students, pageable, idPage.getTotalElements());
}
```

This gives you:
- True SQL `LIMIT` / `OFFSET` pagination
- Zero `HHH90003004` in-memory pagination warnings
- Zero `LazyInitializationException` when reading `skills`, `department`, or `profile` outside the transaction
- Complete `Page<Student>` metadata (`totalElements`, `totalPages`, `hasNext`, `hasPrevious`)

---

## 7. Quick Reference & Common Pitfalls

| Pitfall | Fix |
| --- | --- |
| `findAllOrderById()` throws `No parameter available for part id` | Always put `By` before `OrderBy` → `findAllByOrderByIdAsc()`. |
| Wrapping collections in `Optional<List<T>>` / `Optional<Set<T>>` | Return `List<T>` or `Set<T>` directly (Spring Data returns empty collection, never `null`). |
| Using `SELECT *` in `@Query` (JPQL) | JPQL doesn't support `SELECT *`; select the alias (`SELECT s`, `SELECT sk`). |
| `JOIN Student s` without a relationship path | Use `JOIN d.students s` to avoid a cross join. |
| Sorting `findSkillsByStudentId` with `ORDER BY s.id` | Every row has the same student ID — use `ORDER BY sk` with `List<String>` / `LinkedHashSet<String>`. |
| Importing `DataWebProperties.Sort` by mistake | Always import `org.springframework.data.domain.Sort`. |
| Forgetting page numbers are 0-based | Pass `0` for page 1; display `page.getNumber() + 1` to users. |
| `Pageable` + collection `@EntityGraph` (`skills`) | Causes in-memory pagination (`HHH90003004`); use the two-step ID-page + `findAllByIdIn` pattern. |
| `LazyInitializationException` in CLI / non-web apps | Fetch needed associations with `@EntityGraph` / `JOIN FETCH` inside `@Transactional` before returning to the caller. |
