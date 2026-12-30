package com.learning.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@RequiredArgsConstructor
@Entity
@ToString(exclude = { "students" })
@Table(name = "departments")
public class Department extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NonNull
	@Column(nullable = false, unique = true)
	private String name;

	@NonNull
	@Column(unique = true)
	private String code;

	@OneToMany(mappedBy = "department", cascade = CascadeType.PERSIST)
	private List<Student> students = new ArrayList<>();

	public void addStudents(List<Student> students) {
		this.setStudents(students);
		students.forEach(student -> student.setDepartment(this));
	}

}
