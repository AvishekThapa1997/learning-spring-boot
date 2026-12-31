package com.ecommerce.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "order_statuses")
@Getter
@Setter
@NoArgsConstructor
public class OrderStatus {

    @Id
    private Integer id;

    @Column(name = "status_name", nullable = false, unique = true)
    private String statusName;

    @Column(name = "description", nullable = false)
    private String description;
}
