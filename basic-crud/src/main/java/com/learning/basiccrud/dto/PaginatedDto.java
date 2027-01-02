package com.learning.basiccrud.dto;

import java.util.Collection;
import java.util.List;

public record PaginatedDto<D>(Collection<D> data, int currentPage, int count, boolean hasNext, boolean hasPrevious) {
}
