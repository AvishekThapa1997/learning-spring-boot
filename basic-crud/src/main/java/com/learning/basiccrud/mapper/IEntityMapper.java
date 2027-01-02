package com.learning.basiccrud.mapper;

import com.learning.basiccrud.entity.BaseEntity;

public interface IEntityMapper<E extends BaseEntity, Request, Response> {

	E toEntity(Request r);

	Response toResponse(E e);

}
