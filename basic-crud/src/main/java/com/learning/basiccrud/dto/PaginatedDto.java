package com.learning.basiccrud.dto;

import java.util.Collection;

public record PaginatedDto<D>(Collection<D> data, Integer currentPage, Integer nextPage, int count, boolean hasNext,
		boolean hasPrevious) {

	public PaginatedDto(Collection<D> data, int currentPage, int count, boolean hasNext, boolean hasPrevious) {
		this(data, currentPage, hasNext ? currentPage + 1 : null, count, hasNext, hasPrevious);
	}
}
