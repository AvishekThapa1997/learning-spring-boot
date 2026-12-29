# JPA & Hibernate Fetching Strategies — Complete Notes

This note covers **when** (`FetchType`) and **how** (`FetchMode`, `JOIN FETCH`, `@EntityGraph`, projections) JPA and Hibernate load related entities and collections, using real examples from the `hibernate-demo` project (`Student`, `StudentProfile`, `Department`, and `skills`).

---

## 1. What Is a Fetching Strategy?

A fetching strategy defines two things:

1. **Timing (`FetchType` — JPA standard):** *When* should Hibernate load an association? Immediately with the parent (`EAGER`), or only when accessed (`LAZY`)?
2. **Mechanism (`FetchMode` / JPQL / `@EntityGraph` — Hibernate & Spring Data):** *How* should Hibernate query it? A separate `SELECT`, a `JOIN`, a `SUBSELECT`, or a batched `IN (...)` clause?

> **Golden rule of JPA/Hibernate:** Default to `FetchType.LAZY` on entity mappings (where Hibernate actually honors it) and explicitly fetch only the associations each **query / use case** needs using `JOIN FETCH`, `@EntityGraph`, or a DTO projection.

---

## 2. `FetchType`: `LAZY` vs `EAGER`

| `FetchType` | When SQL Runs | Memory / Query Impact | Typical Risk |
| --- | --- | --- | --- |
| `FetchType.LAZY` | Only when the association is first accessed (inside an open persistence context / session) | Minimal initial query; loads only what is used | `LazyInitializationException` if accessed after the session closes |
| `FetchType.EAGER` | Immediately whenever the parent entity is loaded | Always loads related data even when unused | Over-fetching, unexpected joins, and N+1 queries in JPQL |

### Default `FetchType` by Annotation

| Annotation | Default `FetchType` | Notes |
| --- | --- | --- |
| `@ManyToOne` | **`EAGER`** | Best practice: explicitly set `fetch = FetchType.LAZY` |
| `@OneToOne` | **`EAGER`** | `LAZY` only works reliably on the **owning** side (or with bytecode enhancement / `optional = false`) |
| `@OneToMany` | **`LAZY`** | Collections are almost never safe to make `EAGER` |
| `@ManyToMany` | **`LAZY`** | Keep `LAZY` |
| `@ElementCollection` | **`LAZY`** | Applies to `Student.skills` (`Set<String>`) |
| `@Basic` (columns) | **`EAGER`** | Normal scalar/embedded columns load with the row |

**Quick memory rule:**
- Annotations ending in **`ToOne`** → default **`EAGER`**
- Annotations ending in **`ToMany`** (and `@ElementCollection`) → default **`LAZY`**

### Mapping in `hibernate-demo`

```java
// Student.java
@ManyToOne(fetch = FetchType.LAZY)          // Overridden from default EAGER -> LAZY
@JoinColumn(name = "department_id")
private Department department;

@OneToOne(mappedBy = "student", cascade = CascadeType.PERSIST) // Default EAGER (see Section 5)
private StudentProfile profile;

@ElementCollection                          // Default LAZY
@CollectionTable(
    name = "students_skills",
    joinColumns = @JoinColumn(name = "student_id", referencedColumnName = "id")
)
private Set<String> skills;
```

---

## 3. How `LAZY` Works Under the Hood

When you load a `Student` with `entityManager.find(Student.class, 1L)`:

```sql
SELECT s1_0.id, s1_0.name, s1_0.email, s1_0.age, s1_0.department_id, ...
FROM students s1_0
WHERE s1_0.id = 1;
```

### Single-Valued Association (`@ManyToOne(fetch = FetchType.LAZY)`)
- Because `department_id` is right inside the `students` table:
  - If `department_id IS NULL` → Hibernate sets `student.department = null`.
  - If `department_id = 5` → Hibernate assigns a lightweight **proxy subclass** (`Department$HibernateProxy`) that holds only the ID (`5`). No `SELECT` on `departments` runs yet.
- Calling `student.getDepartment()` returns the proxy without hitting the database.
- Calling `student.getDepartment().getId()` usually does **not** hit the database (Hibernate already knows the FK ID).
- Calling `student.getDepartment().getName()` (or `.getCode()`) **triggers initialization** — Hibernate runs:
  ```sql
  SELECT d1_0.id, d1_0.name, d1_0.code, ...
  FROM departments d1_0
  WHERE d1_0.id = 5;
  ```

### Collection-Valued Association (`@OneToMany`, `@ManyToMany`, `@ElementCollection`)
- Hibernate injects a wrapper collection (`PersistentSet` for `Set`, `PersistentBag` for `List`).
- No query runs until you interact with the collection: `isEmpty()`, `size()`, iteration, `contains()`, `toString()`, etc.
- When accessed on `Student.skills`:
  ```sql
  SELECT s1_0.student_id, s1_0.skills
  FROM students_skills s1_0
  WHERE s1_0.student_id = 1;
  ```

### Hidden Triggers That Initialize Lazy Fields
Even if your business logic never calls `.getName()` or `.isEmpty()`, these silently trigger lazy loading:
- **Lombok `@ToString`:** Calling `System.out.println(student)` or logging `student` calls `getDepartment()`, `getProfile()`, and `getSkills()`.
  - If called **inside** `@Transactional`, it fires extra SQL queries eagerly.
  - If called **outside** `@Transactional`, it throws `LazyInitializationException`.
  - Bidirectional `@ToString` (`Student` prints `profile` and `StudentProfile` prints `student`) causes `StackOverflowError` — exclude at least one side with `@ToString(exclude = "...")` (or exclude lazy associations from `@ToString` on `Student`).
- **JSON serialization (Jackson):** Returning an entity directly from a REST controller invokes every getter, initializing lazy associations (or crashing with `LazyInitializationException`). Use DTOs instead.

---

## 4. `LazyInitializationException` and Detached Entities

Once a `@Transactional` service method finishes, Spring commits the transaction and **closes the Hibernate Session** (`EntityManager` persistence context). Any entity returned from that method is now **detached**.

### Real Example from `hibernate-demo`

```
Error fetching students for department:
Cannot lazily initialize collection of role 'com.learning.entity.Student.skills' with key '1' (no session)
```

Why it happened:
1. `studentService.findAllByDepartmentId(deptId)` returned `List<Student>` with uninitialized `skills` collections.
2. The session closed when the repository/service call ended.
3. `StudentCliRunner.printStudentsTable(...)` then called `student.getSkills()` on the detached `Student` objects.
4. With no open session, Hibernate could not execute SQL to load `students_skills`, so it threw `LazyInitializationException`.

> **Common misconception:** Simply adding `@Transactional` to `StudentServiceImpl.findAllByDepartmentId(...)` does **not** fix this by itself — the session still closes the moment the method returns to `StudentCliRunner`, *before* `printStudentsTable` runs.

### Proper Ways to Fix It
1. **Fetch the needed association in the query** using `@EntityGraph` or `LEFT JOIN FETCH` (recommended).
2. **Return a DTO / projection** containing the exact fields the caller needs.
3. **Call a separate `@Transactional` service method** when the user explicitly requests lazy details (like `findSkillsByStudentId(id)` and `findByStudentsId(studentId)` in the CLI follow-up menu).
4. **Anti-pattern to avoid:** Don't switch collections to `FetchType.EAGER` or rely on Open Session in View (`spring.jpa.open-in-view=true` doesn't even exist in CLI apps and masks N+1 queries in web apps).

---

## 5. The Classic `@OneToOne(mappedBy = ..., fetch = FetchType.LAZY)` Trap

In `hibernate-demo`, the foreign key lives in `student_profile`:

```
students:         id | name  | email       | age | department_id
student_profile:  id | bio   | student_id (FK, UNIQUE, NOT NULL)
```

```java
// Student.java (inverse / non-owning side)
@OneToOne(mappedBy = "student", cascade = CascadeType.PERSIST, fetch = FetchType.LAZY)
private StudentProfile profile;

// StudentProfile.java (owning side)
@OneToOne
@JoinColumn(nullable = false, name = "student_id", unique = true)
private Student student;
```

### Why Hibernate Still Fetches `student_profile` Even With `FetchType.LAZY`

When loading `Student` from `students`:
- There is **no `profile_id` column** in the `students` table.
- A profile is **optional** (a student might not have one).
- Hibernate must set `student.profile` to either **`null`** (no row exists) or a **proxy** (row exists).
- Without querying `student_profile`, Hibernate **cannot tell which one it is**.

So **standard JPA/Hibernate ignores `fetch = FetchType.LAZY` on the inverse (`mappedBy`) side of an optional `@OneToOne`** and immediately queries `student_profile`!

Contrast with `Student.department` (`@ManyToOne(fetch = LAZY)`): `department_id` **is** in the `students` table, so Hibernate knows immediately whether to assign `null` or a proxy — truly lazy.

### Your Options for Bidirectional `@OneToOne`

| Approach | Avoids Extra `SELECT` on `find(Student)`? | Trade-off |
| --- | --- | --- |
| Keep default `EAGER` (`@OneToOne(mappedBy = "student")`) | No | Honest mapping — matches what Hibernate actually does |
| Query `StudentProfile` separately (unidirectional `StudentProfile -> Student`) | Yes | No `student.getProfile()` convenience field on `Student` |
| DTO / JPQL projection for student-only reads | Yes | Doesn't return the `Student` entity |
| `@OneToOne(mappedBy = "student", optional = false, fetch = LAZY)` | Yes | **Only safe if every student always has a profile**; crashes with `EntityNotFoundException` otherwise |
| Move FK to `students` (`profile_id` column) | Yes | Schema change; `Student` becomes the owning side |
| Hibernate bytecode enhancement (`hibernate-enhance-maven-plugin`, `enableLazyInitialization=true`) | Yes | Extra Maven build configuration; IDE-only compiles may skip enhancement |

---

## 6. Hibernate `FetchMode` — *How* Data Is Fetched

While `FetchType` controls **when** data is loaded, Hibernate's `@Fetch(FetchMode.*)` annotation controls **how** SQL is generated.

| `FetchMode` | SQL Strategy | Applies To | Important Behavior |
| --- | --- | --- | --- |
| `FetchMode.SELECT` | Separate `SELECT` query per entity/collection | Single & collection | Default for lazy loading; can cause N+1 |
| `FetchMode.JOIN` | `LEFT OUTER JOIN` in the same query | Single & collection | Applies to `entityManager.find()` / `getById()`. **Ignored by JPQL queries!** |
| `FetchMode.SUBSELECT` | One extra `SELECT ... WHERE parent_id IN (original_subquery)` | Collections only | Loads collections for all fetched parents in 1 query (great with JPQL) |

### `@BatchSize(size = N)` (Hibernate)

Reduces N+1 queries by loading lazy proxies/collections in chunks:

```java
@ElementCollection
@BatchSize(size = 20)
private Set<String> skills;
```

Instead of 100 individual queries for 100 students, Hibernate runs 5 queries:

```sql
SELECT s1_0.student_id, s1_0.skills
FROM students_skills s1_0
WHERE s1_0.student_id IN (?, ?, ?, ..., ?); -- 20 IDs at a time
```

### `FetchType` vs `FetchMode` Cheat Sheet

| Question | Controlled By |
| --- | --- |
| *When* should Hibernate fetch it? | JPA `@...(fetch = FetchType.LAZY \| EAGER)` |
| *How* should Hibernate fetch it? | Hibernate `@Fetch(FetchMode.SELECT \| JOIN \| SUBSELECT)` / `JOIN FETCH` / `@EntityGraph` |

> Note: Setting `@Fetch(FetchMode.JOIN)` on a `LAZY` association **forces it to load eagerly** on `entityManager.find()`, because the join happens in the initial query.

---

## 7. The N+1 Query Problem

Suppose you have 100 students and run:

```sql
SELECT s FROM Student s
```

If an association is **`EAGER`** (like `Student.profile` or an eager `Student.department`):
1. Hibernate executes **1 query** to fetch all 100 rows from `students`:
   ```sql
   SELECT * FROM students;
   ```
2. JPQL **ignores** `FetchType.EAGER` join fetching, so Hibernate then executes **100 extra queries** — one per student:
   ```sql
   SELECT * FROM student_profile WHERE student_id = 1;
   SELECT * FROM student_profile WHERE student_id = 2;
   ...
   SELECT * FROM student_profile WHERE student_id = 100;
   ```

**Total: 1 + N = 101 queries!** (With 2 eager associations, it becomes `1 + 2N`!)

### How to Avoid N+1
- Use **`LEFT JOIN FETCH`** in JPQL.
- Use **`@EntityGraph`** on Spring Data JPA repository methods.
- Use **DTO projections** selecting only the columns you need.
- Use **`@BatchSize`** or **`@Fetch(FetchMode.SUBSELECT)`** when fetching multiple collections.

---

## 8. Query-Level Fetching Solutions (Best Practice)

Keep entity mappings clean and fetch associations **per query**.

### A. `JOIN FETCH` / `LEFT JOIN FETCH` in JPQL

Loads the parent and association in **one SQL query**:

```java
// Inner join — excludes students without skills!
@Query("SELECT s FROM Student s JOIN FETCH s.skills WHERE s.department.id = :id")

// Left join — keeps students even if they have NO skills
@Query("SELECT DISTINCT s FROM Student s LEFT JOIN FETCH s.skills WHERE s.department.id = :id")
Optional<List<Student>> findAllByDepartmentId(Long id);
```

- Prefer **`LEFT JOIN FETCH`** when the association might be empty/null (otherwise rows with no skills or no department disappear!).
- In Hibernate 6+ (Spring Boot 3/4), duplicates from collection join fetches are deduplicated automatically for entity queries, though adding `DISTINCT` is harmless and makes intent clear.
- **Avoid `JOIN FETCH` with pagination (`Pageable`):** Fetching a collection (`@OneToMany`, `@ElementCollection`) with `LIMIT`/`OFFSET` forces Hibernate to load **all** rows into memory and paginate in Java (`HHH90003004: firstResult/maxResults specified with collection fetch`). Instead, fetch page IDs first, then fetch entities with `WHERE s.id IN :ids`.
- **`MultipleBagFetchException`:** You cannot `JOIN FETCH` **two `List` (bag)** associations in the same query. Use `Set` instead of `List`, or split into two queries (Hibernate populates both into the same persistence context).

### B. `@EntityGraph` (Spring Data JPA)

Declares what to fetch per repository method **without writing JPQL**:

```java
// JpaIStudentRepository.java (Spring Data JPA interface)
@EntityGraph(attributePaths = { "skills", "department", "profile" })
Optional<List<Student>> findAllByDepartmentId(Long id);
```

#### Two Important Traps to Remember
1. **Only works automatically on Spring Data JPA interfaces** (like `JpaIStudentRepository extends JpaRepository<...>`). Putting `@EntityGraph` on a manual `EntityManager` repository method (`StudentRepositoryImpl`) does **nothing** — it is silently ignored.
2. **Each path is a separate array element:**
   - Correct: `@EntityGraph(attributePaths = { "department", "profile" })`
   - Wrong: `@EntityGraph(attributePaths = { "department,profile" })`

#### Using `EntityGraph` With Manual `EntityManager`

If you aren't using Spring Data JPA:

```java
EntityGraph<Student> graph = entityManager.createEntityGraph(Student.class);
graph.addAttributeNodes("department", "profile", "skills");

List<Student> students = entityManager
    .createQuery("SELECT s FROM Student s ORDER BY s.id", Student.class)
    .setHint("jakarta.persistence.fetchgraph", graph)
    .getResultList();
```

#### `FETCH` vs `LOAD` Graph Hints
- **`jakarta.persistence.fetchgraph`** (`EntityGraphType.FETCH`, Spring Data default): Attributes in the graph are treated as **`EAGER`**; **all other** attributes are treated as **`LAZY`**.
- **`jakarta.persistence.loadgraph`** (`EntityGraphType.LOAD`): Attributes in the graph are treated as **`EAGER`**; all other attributes keep their **mapped** `FetchType`.

### C. DTO / Constructor Projections

Best when you only need a subset of columns (read-only views, APIs, tables). **Ignores entity fetch strategies completely** — Hibernate never even instantiates the entity or fires extra queries:

```java
@Query("""
    SELECT new com.learning.dto.StudentView(s.id, s.name, s.email, d.name)
    FROM Student s
    LEFT JOIN s.department d
    WHERE s.id = :id
    """)
Optional<StudentView> findViewById(Long id);
```

*(Note: in Spring Data JPA you can also use interface-based projections.)*

### D. Separate On-Demand Queries

Ideal when the user chooses which related detail to load (as in the CLI follow-up menu):

```java
// JpaIStudentRepository.java
@Query("SELECT sk FROM Student s JOIN s.skills sk WHERE s.id = :id")
Optional<Set<String>> findSkillsByStudentId(Long id);

// DepartmentRepository (derived query — returns Department)
Optional<Department> findByStudentsId(Long studentId);
```

---

## 9. JPQL Pitfalls Encountered in `hibernate-demo`

### 1. Missing or Mismatched Alias
- Wrong: `SELECT e FROM Department` → `SemanticException: Could not interpret path expression 'e'`
- Wrong: `SELECT s FROM Student d ORDER BY s.id` → alias mismatch (`d` vs `s`)
- Right: `SELECT e FROM Department e` / `SELECT s FROM Student s ORDER BY s.id`

### 2. `@Query` Defaults to JPQL, Not SQL
- Wrong: `@Query("SELECT s.skills FROM students_skills s WHERE s.student_id = :id")`
  - `students_skills` is a **table name**, not an `@Entity`.
  - `student_id` is a **column name**, not a Java field.
- Right (JPQL): `@Query("SELECT sk FROM Student s JOIN s.skills sk WHERE s.id = :id")`
  - Hibernate derives `ON students.id = students_skills.student_id` from `@CollectionTable` / `@JoinColumn`.
- Right (Native SQL): `@Query(value = "SELECT s.skills FROM students_skills s WHERE s.student_id = :id", nativeQuery = true)`

### 3. Derived Queries Always Select the Repository's Root Entity
- On `JpaRepository<Student, Long>`, `findDepartmentByStudentId(Long)` cannot be derived (wrong root entity + field is `id`, not `studentId`). Use `@Query`, or place the derived query **`findByStudentsId(Long studentId)`** on `JpaRepository<Department, Long>`.

---

## 10. Quick Decision Guide

| Scenario | Recommended Strategy |
| --- | --- |
| Mapping `@ManyToOne` | Always set `fetch = FetchType.LAZY` |
| Mapping `@OneToMany`, `@ManyToMany`, `@ElementCollection` | Keep default `FetchType.LAZY` |
| Mapping optional inverse `@OneToOne(mappedBy = ...)` | Accept default `EAGER` (or move FK / query separately / bytecode enhancement) |
| Need parent + 1 or 2 associations in one method | `@EntityGraph` (Spring Data) or `LEFT JOIN FETCH` (JPQL) |
| Need paginated list with a collection | Fetch IDs page first, then `JOIN FETCH` by `id IN :ids` |
| Need read-only summary / table / REST response | DTO or interface projection |
| Loading details conditionally on demand | Dedicated query method (`findSkillsByStudentId`, `findByStudentsId`) |
| Fighting N+1 on unavoidable lazy collections | `@BatchSize` or `@Fetch(FetchMode.SUBSELECT)` |

### Pitfalls Checklist
- [ ] Did I accidentally leave `@ManyToOne` as default `EAGER`?
- [ ] Does `@ToString` (Lombok) or JSON serialization touch lazy fields?
- [ ] Am I accessing a lazy field/collection *after* `@Transactional` ended?
- [ ] Did I put `@EntityGraph` on a manual `EntityManager` method instead of a Spring Data interface?
- [ ] Did I use `JOIN FETCH` instead of `LEFT JOIN FETCH` when related rows are optional?
- [ ] Did I mix `JOIN FETCH` on a collection with `Pageable`?
- [ ] Did I write table/column names inside a JPQL `@Query` without `nativeQuery = true`?
