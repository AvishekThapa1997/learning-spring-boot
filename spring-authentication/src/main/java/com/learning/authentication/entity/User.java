package com.learning.authentication.entity;

import java.util.HashSet;
import java.util.Set;

import com.learning.authentication.converter.BooleanFieldConverter;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@RequiredArgsConstructor
@Entity
@Table(name = "users")
public class User extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true)
	@NonNull
	private String email;

	@Column(nullable = false)
	@NonNull
	private String password;

	@Column(nullable = false)
	@NonNull
	private String name;

	/* Over UserDetails interface */
	@Column(name = "is_enabled", nullable = false)
	@Convert(converter = BooleanFieldConverter.class)
	private Boolean isEnabled = true;

	@Column(name = "is_account_not_expired", nullable = false)
	@Convert(converter = BooleanFieldConverter.class)
	private Boolean isAccountNotExpired = true;

	@Column(name = "is_account_non_locked")
	@Convert(converter = BooleanFieldConverter.class)
	private Boolean isAccountNonLocked = true;

	@Column(name = "is_credentials_non_expired")
	@Convert(converter = BooleanFieldConverter.class)
	private Boolean isCredentialsNonExpired = true;

	@ManyToMany
	@JoinTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"),
			inverseJoinColumns = @JoinColumn(name = "role_id"))
	private Set<UserRole> roles = new HashSet<>();

}
