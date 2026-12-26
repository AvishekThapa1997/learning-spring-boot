package com.learning.converter;

import java.util.Objects;

import org.springframework.util.StringUtils;

import jakarta.persistence.AttributeConverter;

public class StudentMonitorStatusConverter implements AttributeConverter<Boolean, String> {

	@Override
	public String convertToDatabaseColumn(Boolean attribute) {
		return Objects.nonNull(attribute) && attribute ? "YES" : "NO";
	}

	@Override
	public Boolean convertToEntityAttribute(String dbData) {
		return StringUtils.hasText(dbData) && dbData.equalsIgnoreCase("yes");
	}

}
