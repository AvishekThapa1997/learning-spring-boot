package com.ecommerce.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.ecommerce.dto.OrderFulfillmentAuditDto;
import com.ecommerce.entity.Order;

public interface OrderAuditRepository extends JpaRepository<Order, Integer> {

	@Query("""
			SELECT new com.ecommerce.dto.OrderFulfillmentAuditDto(
				o.id,
				u.email,
				os.statusName,
				o.total,
				pm.id,
				pm.amount,
				s.trackingNumber,
				oi.id,
				p.sku,
				oi.quantity,
				ort.id,
				ort.quantity
			)
			FROM Order o
			JOIN o.user u
			JOIN o.orderStatus os
			LEFT JOIN o.orderItems oi
			LEFT JOIN oi.orderReturn ort
			LEFT JOIN o.payment pm
				ON pm.amount = o.total
			LEFT JOIN o.shipment s
			LEFT JOIN oi.product p
			ORDER BY o.id,oi.id ASC NULLS LAST
			""")
	Slice<OrderFulfillmentAuditDto> generateOrderAuditFulfillment(Pageable pageable);

}
