package com.learning.entity;

import java.util.Set;

import org.hibernate.annotations.ColumnDefault;

import com.learning.converter.StudentMonitorStatusConverter;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "students")
@Getter
@Setter
@NoArgsConstructor
@RequiredArgsConstructor
@AllArgsConstructor
@ToString
public class Student extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NonNull
	@Column(nullable = false)
	private String name;

	@NonNull
	@Column(nullable = false, unique = true)
	private String email;

	@NonNull
	@Column(nullable = false)
	private Integer age;

	@Column(name = "is_monitor", nullable = false, length = 3)
	@ColumnDefault("'NO'")
	@Convert(converter = StudentMonitorStatusConverter.class)
	private Boolean isMonitor = false;

	@Embedded
	private Address currentAddress;

	@ManyToOne()
	@JoinColumn(name = "department_id")
	private Department department;

	@Embedded
	@AttributeOverrides({ @AttributeOverride(name = "state", column = @Column(name = "permanent_state")),
			@AttributeOverride(name = "country", column = @Column(name = "permanent_country")) })
	private Address permanentAddress;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "students_skills",
			joinColumns = { @JoinColumn(name = "student_id", referencedColumnName = "id") })
	private Set<String> skills;

}
