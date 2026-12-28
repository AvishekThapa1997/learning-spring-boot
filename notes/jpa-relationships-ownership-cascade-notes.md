# JPA Relationships --- Ownership, Foreign Keys, Bidirectional Mapping and Cascading

This note uses the `Student`--`Department` relationship from the
`hibernate-demo` project.

## 1. Relationship and database structure

Business rules: - One Department can have many Students. - Each Student
belongs to one Department. - A Student may optionally have no
Department.

This is One-to-Many from Department to Student and Many-to-One from
Student to Department.

**departments**

    id name          code
  ---- ------------- ------
     1 Engineering   ENG
     2 Mathematics   MAT
     3 Physics       PHY

**students**

     id name      department_id
  ----- ------- ---------------
    101 Rahul                 1
    102 Amit                  1
    103 Priya                 2
    104 Neha                  3
    105 Ravi                  1

`students.department_id` is a foreign key referencing `departments.id`.
Multiple students can reference the same department.

## 2. Which table contains the foreign key?

For a conventional One-to-Many relationship, the foreign key normally
resides on the Many side. Here, the `students` table contains
`department_id`.

``` java
// Student.java
@ManyToOne
@JoinColumn(name = "department_id")
private Department department;
```

-   `@ManyToOne` describes relationship cardinality.
-   `@JoinColumn(name = "department_id")` specifies the foreign-key
    column.
-   Since this mapping is on Student, Hibernate maps the FK in the
    `students` table.

The Java field name (`department`) does not determine the database
column name. `@JoinColumn` does.

> The Many-side rule is useful for One-to-Many relationships. Do not
> blindly generalize it to One-to-One or Many-to-Many relationships.

## 3. What does owning side mean?

The **owning side** is the entity mapping responsible for managing the
relationship's foreign key in the database.

Student is the owning side because its mapping contains `@JoinColumn`:

``` java
// Student.java
@ManyToOne
@JoinColumn(name = "department_id")
private Department department;
```

When we execute:

``` java
student.setDepartment(department);
```

we change the owning-side relationship. Hibernate can detect this and
generate SQL similar to:

``` sql
UPDATE students
SET department_id = 2
WHERE id = 101;
```

Ownership does not mean Student owns the Department entity or controls
its lifecycle. It identifies which mapping controls the database
relationship.

## 4. What is the inverse side? Understanding mappedBy

We can navigate from Department to its Students:

``` java
// Department.java
@OneToMany(mappedBy = "department")
private List<Student> students = new ArrayList<>();
```

This makes Department the **inverse side**.

`mappedBy` tells Hibernate that this collection represents the
relationship already managed by the `department` field in Student.

Without `mappedBy`, Hibernate may interpret the collection as a separate
association and create an additional join table.

Why `mappedBy = "department"`? Because `department` is the Java field
name in Student, not the database column name.

  Name              Meaning
  ----------------- -----------------------------
  `department`      Java field in Student
  `department_id`   Database foreign-key column

**Remember:** `mappedBy` references the owning-side Java property, not
the database column.

## 5. Why update both sides of a bidirectional relationship?

A bidirectional relationship has two Java references:

``` java
// Student.java
private Department department;

// Department.java
private List<Student> students;
```

Ideally, both should agree:

``` java
student.getDepartment() == department;
department.getStudents().contains(student);
```

### Update only the owning side

``` java
student.setDepartment(department);
```

Student references Department and Hibernate can update the database FK.
However, Department's in-memory collection might not contain Student.

### Update only the inverse side

``` java
department.getStudents().add(student);
```

Department's collection contains Student, but Student's Department
reference might still be `null`. Hibernate does not use this
inverse-side change to determine the FK value.

### Update both sides

``` java
student.setDepartment(department);
department.getStudents().add(student);
```

Now both Java references agree.

Hibernate does not automatically synchronize both Java references when
one side changes. The persistence context tracks managed entity changes
and synchronizes them with the database; it does not automatically
maintain every reference in a bidirectional Java object graph.

### Recommended helper method

In `Department.java`:

``` java
public void addStudent(Student student) {
    students.add(student);
    student.setDepartment(this);
}
```

Usage:

``` java
department.addStudent(student);
```

This keeps both sides synchronized.

## 6. Understanding cascade operations

Ownership and cascading are independent concepts.

-   **Cascade:** Which related entities should receive the same
    persistence operation?
-   **Ownership:** Which entity mapping determines the foreign-key
    value?

### CascadeType.PERSIST from Department to Students

``` java
// Department.java
@OneToMany(
    mappedBy = "department",
    cascade = CascadeType.PERSIST
)
private List<Student> students = new ArrayList<>();
```

Example:

``` java
Department department = new Department("Engineering", "ENG");
Student student = new Student("Rahul", "rahul@gmail.com", 22);

department.addStudent(student);
entityManager.persist(department);
```

What happens: 1. Hibernate persists Department. 2. `CascadeType.PERSIST`
propagates the persist operation to Student. 3. Hibernate inserts
Department and Student. 4. Student's `department_id` references the
generated Department ID.

Conceptually:

``` sql
INSERT INTO departments (name, code)
VALUES ('Engineering', 'ENG');

INSERT INTO students (name, email, age, department_id)
VALUES ('Rahul', 'rahul@gmail.com', 22, 1);
```

Department is the inverse side, but it can still initiate cascading.
Cascade does not require an entity to own the relationship.

### CascadeType.PERSIST from Student to Department

``` java
// Student.java
@ManyToOne(cascade = CascadeType.PERSIST)
@JoinColumn(name = "department_id")
private Department department;
```

Example:

``` java
Student student = new Student("Rahul", "rahul@gmail.com", 22);
Department department = new Department("Engineering", "ENG");

student.setDepartment(department);
entityManager.persist(student);
```

Hibernate persists Student and cascades PERSIST to the new Department.
The generated Department ID is then used for Student's FK. Student
remains the owning side.

### Where should CascadeType.PERSIST be configured?

  -----------------------------------------------------------------------
  Operation                           Cascade configuration
  ----------------------------------- -----------------------------------
  Persist Department and its new      `PERSIST` on `Department.students`
  Students                            

  Persist Student and its new         `PERSIST` on `Student.department`
  Department                          

  Support both directions             `PERSIST` on both sides, if
                                      genuinely required
  -----------------------------------------------------------------------

### Recommendation for Student--Department

Department is an independent entity shared by many Students. A sensible
starting mapping is:

``` java
// Student.java
@ManyToOne
@JoinColumn(name = "department_id")
private Department department;
```

``` java
// Department.java
@OneToMany(
    mappedBy = "department",
    cascade = CascadeType.PERSIST
)
private List<Student> students = new ArrayList<>();
```

This supports creating a Department together with new Students without
automatically creating a Department whenever a Student is created.

Avoid adding `CascadeType.ALL` without considering each operation,
especially REMOVE. Deleting a Student should not accidentally delete a
shared Department.

## 7. Why does saving a Student with a new Department cause TransientPropertyValueException?

Consider:

``` java
Student student = new Student("Rahul", "rahul@gmail.com", 22);
Department department = new Department("Engineering", "ENG");

student.setDepartment(department);
entityManager.persist(student);
```

Without `CascadeType.PERSIST` on `Student.department`, Hibernate sees
that Student references a transient Department---one that has never been
persisted. Hibernate cannot insert a valid FK to an unsaved entity.

This can produce:

``` text
TransientPropertyValueException:
Persistent instance of Student references an unsaved transient instance of Department
```

### Existing Department

Fetch it first:

``` java
Department department =
    entityManager.find(Department.class, departmentId);

student.setDepartment(department);
entityManager.persist(student);
```

No cascade is required. Department is managed, so Hibernate uses its
existing ID.

Alternatively:

``` java
Department department =
    entityManager.getReference(Department.class, departmentId);
```

This obtains a managed reference without necessarily loading the
Department's full state immediately.

### New Department

Persist it explicitly:

``` java
entityManager.persist(department);
student.setDepartment(department);
entityManager.persist(student);
```

Alternatively, use `CascadeType.PERSIST` on Student's Department
association if this is intentional application behaviour.

**Important:** An entity referencing another entity does not
automatically mean that the referenced entity should be inserted. The
business operation should determine whether the related entity is new or
existing.

## 8. Experiment: Creating ten Students for an existing Department

``` java
@Override
@Transactional
public void update(Long id) {
    Department department = findById(id);

    List<Student> students = new ArrayList<>();

    for (int i = 0; i < 10; i++) {
        Student student = new Student(
            "Test Student " + i,
            "test_student" + i + "@yopmail.com",
            29
        );

        student.setDepartment(department);
        students.add(student);
    }

    department.setStudents(students);
}
```

Assuming Department is managed and its collection has
`CascadeType.PERSIST`, the new Students can be persisted through
cascading.

### What if `student.setDepartment(department)` is removed?

Students may still be persisted because Department's collection has
`CascadeType.PERSIST`. However, their `department_id` can be `NULL`.

Why? - `Department.students` is the inverse side. - Cascade propagates
persistence. - `Student.department` controls the foreign key. - The
Student's `department` field is null.

Therefore, persistence and relationship assignment are separate
operations.

### Better implementation

``` java
@Override
@Transactional
public void update(Long id) {
    Department department = findById(id);

    for (int i = 0; i < 10; i++) {
        Student student = new Student(
            "Test Student " + i,
            "test_student" + i + "@yopmail.com",
            29
        );

        department.addStudent(student);
    }
}
```

This assumes the helper method updates both sides and Department has
`CascadeType.PERSIST`.

Because Department is managed, you do not need to call `persist()` on it
again. Hibernate tracks its changes in the persistence context.

## 9. What happens when we replace the collection?

Suppose a Department already has five Students:

``` java
department.setStudents(newStudents);
```

A typical setter replaces the collection reference. The five old
Students disappear from the Java collection, but this does not
automatically mean their database records are deleted.

With the mapping below and without `orphanRemoval = true`:

``` java
@OneToMany(
    mappedBy = "department",
    cascade = CascadeType.PERSIST
)
private List<Student> students;
```

-   The old Student records remain in the database.
-   Their `department_id` values can remain unchanged.
-   The Java collection now contains the new list.

Java collection state and database state are not always identical.

Prefer an `addStudent()` helper when the intention is to add students
rather than replace the entire collection.

## 10. CascadeType.REMOVE vs ON DELETE SET NULL

Suppose Engineering is deleted, but Students should remain and their
`department_id` should become `NULL`.

This is not a cascading delete requirement.

### Database-level approach

``` sql
FOREIGN KEY (department_id)
REFERENCES departments(id)
ON DELETE SET NULL
```

PostgreSQL clears the foreign-key values when the Department is deleted.

  -----------------------------------------------------------------------
  Behaviour                           Result
  ----------------------------------- -----------------------------------
  `CascadeType.REMOVE`                Deletes related Students

  `ON DELETE SET NULL`                Preserves Students and clears their
                                      foreign keys
  -----------------------------------------------------------------------

The Student foreign-key column must allow NULL.

### Persistence-context consideration

Database-level operations do not automatically synchronize
already-loaded Hibernate entities.

If PostgreSQL changes `department_id` directly, an already-loaded
Student object may still hold its old Department reference. Database
state and persistence-context state can temporarily differ. Depending on
the operation, application-level relationship updates or
persistence-context clearing/refreshing may be needed.

## 11. Understanding lazy loading

The Department mapping:

``` java
@OneToMany(mappedBy = "department")
private List<Student> students;
```

uses `FetchType.LAZY` by default.

``` java
Department department =
    entityManager.find(Department.class, 1L);
```

Hibernate fetches the Department but generally postpones loading its
Students.

``` java
List<Student> students = department.getStudents();
```

This returns the collection reference. The collection may still be
uninitialized.

When you execute:

``` java
students.size();
```

Hibernate generally initializes the collection if it has not already
been loaded.

Conceptually:

``` sql
SELECT *
FROM departments
WHERE id = 1;

SELECT *
FROM students
WHERE department_id = 1;
```

Getting a collection reference is not necessarily the same as loading
the collection data.

Lazy loading postpones fetching until the collection is actually
accessed. It generally requires an active persistence context. Accessing
an uninitialized lazy collection after the EntityManager has closed can
cause `LazyInitializationException`.

### What happens when we add a Student?

``` java
department.getStudents().add(student);
```

With a normal Hibernate lazy List collection, adding to an uninitialized
collection generally initializes it first, potentially fetching all
existing Students.

If you only want to assign a Department to a new Student:

``` java
student.setDepartment(department);
```

You do not need to load the Department's entire student collection.

## 12. Final mental model

  -----------------------------------------------------------------------
  Concept                             Responsibility
  ----------------------------------- -----------------------------------
  `@ManyToOne`                        Defines relationship cardinality

  `@OneToMany`                        Defines collection side of
                                      relationship

  `@JoinColumn`                       Defines the FK mapping

  `mappedBy`                          Identifies the owning-side Java
                                      property

  Owning side                         Controls the database
                                      relationship/FK value

  Inverse side                        Provides the opposite navigation

  Cascade                             Propagates persistence operations

  Persistence Context                 Tracks managed entities and
                                      synchronizes changes with the
                                      database

  Lazy Loading                        Delays loading related data

  Helper method                       Keeps both Java references
                                      consistent
  -----------------------------------------------------------------------

### Five rules worth remembering

1.  For Student--Department, the FK belongs in the Student table because
    Student is the many side.
2.  Student owns the relationship because it contains `@JoinColumn`.
3.  Department uses `mappedBy = "department"` to refer to the
    owning-side Java field.
4.  Both Java references should be updated to keep a bidirectional
    object graph consistent.
5.  Cascade controls operation propagation; it does not determine
    ownership or automatically establish the relationship.

**Most important takeaway:** Ownership, cascading, and bidirectional
synchronization are three different things. Understanding them
separately makes JPA relationship mappings much easier to reason about.
