package com.learning.basiccrud.converter;

import java.util.Objects;

import jakarta.persistence.AttributeConverter;

public class StudentDeleteFlagConverter implements AttributeConverter<Boolean, Integer> {

	@Override
	public Integer convertToDatabaseColumn(Boolean attribute) {
		return Objects.nonNull(attribute) && attribute ? 1 : 0;
	}

	@Override
	public Boolean convertToEntityAttribute(Integer dbData) {
		return Objects.nonNull(dbData) && dbData == 1;
	}

}
