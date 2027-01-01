package com.ecommerce.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.ecommerce.dto.CustomerOrderSummaryProjection;
import com.ecommerce.entity.User;

public interface CustomerSummaryRepository extends JpaRepository<User, Integer> {

	@Query(value = """
			    WITH order_stats as (
			        SELECT
			            u.id AS user_id,
			            u.email AS customer_email,
			            COUNT(DISTINCT o.id) AS total_orders,
			            COALESCE(SUM(o.total),0) AS gross_order_value,
			            COUNT(p.id) AS total_matched_payments
			        FROM
			            users u
			        LEFT JOIN
			            orders o
			                ON u.id = o.user_id
			        LEFT JOIN
			            payments p
			                ON o.id = p.order_id AND p.amount = o.total
			        GROUP BY u.id, u.email
			    ),
			    item_stats AS (
			        SELECT
			            o.user_id AS user_id,
			            COALESCE(SUM(oi.quantity),0) AS total_units_ordered,
			            COALESCE(SUM(t.quantity),0) AS total_units_returned,
			            COUNT(DISTINCT oi.product_id) AS distinct_products_ordered
			        FROM
			            orders o
			        LEFT JOIN
			            order_items oi
			                ON o.id = oi.order_id
			        LEFT JOIN
			            order_returns t
			                ON oi.id = t.order_item_id
			        GROUP BY o.user_id
			    )
			    SELECT
			        o.user_id as userId,
			        o.customer_email as customerEmail,
			        o.total_orders as totalOrders,
			        o.gross_order_value as grossOrderValue,
			        COALESCE(i.total_units_ordered, 0) as totalUnitsOrdered,
			        COALESCE(i.total_units_returned, 0) as totalUnitsReturned,
			        COALESCE(i.distinct_products_ordered, 0) as distinctProductsOrdered,
			        o.total_matched_payments as totalMatchedPayments
			        FROM
			            order_stats AS o
			        LEFT JOIN
			            item_stats AS i
			                ON o.user_id = i.user_id
			        ORDER BY o.gross_order_value DESC, o.user_id ASC
			""", nativeQuery = true)
	Slice<CustomerOrderSummaryProjection> generateCustomerySummary(Pageable pageable);

}
