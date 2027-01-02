package com.learning.applicationproperties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

// @Component
// public record PaymentGateway(@Value("${payment-gateway.type}") String type,
// @Value("${payment-gateway.retry-count}") Integer retryCount) {

// }
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Component
@ToString
@ConfigurationProperties("payment-property")
public class PaymentProperties {

	private String gateway;

	private Integer retryCount;

}
