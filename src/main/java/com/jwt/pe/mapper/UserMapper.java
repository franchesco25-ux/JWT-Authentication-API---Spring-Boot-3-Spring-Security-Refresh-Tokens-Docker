package com.jwt.pe.mapper;

import com.jwt.pe.dto.request.RegisterRequest;
import com.jwt.pe.model.User;

@org.mapstruct.Mapper(componentModel = "spring")
public interface UserMapper {

    User toUser(RegisterRequest registerRequest);
}
