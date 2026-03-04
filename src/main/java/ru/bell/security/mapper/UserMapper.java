package ru.bell.security.mapper;

import org.springframework.security.core.userdetails.UserDetails;
import ru.bell.security.dto.UserDto;
import ru.bell.security.entity.User;

public interface UserMapper {

    UserDetails userDtoToUserDetails(UserDto userDto);

    User userDetailsToUser(UserDetails userDetails);
}
