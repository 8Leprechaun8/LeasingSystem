package ru.bell.security.controller;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.bell.exception.UserFoundException;
import ru.bell.security.dto.UserDto;
import ru.bell.security.mapper.UserMapper;
import ru.bell.security.service.UserDetailsManager;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserDetailsManager userDetailsManager;

    private final UserMapper userMapper;

    @Autowired
    public UserController(UserDetailsManager userDetailsManager, UserMapper userMapper) {
        this.userDetailsManager = userDetailsManager;
        this.userMapper = userMapper;
    }

    @Operation(summary = "Регистрация в системе как пользователь (без аутентификации)")
    @PostMapping("/signup")
    public void signUp(@RequestBody UserDto userDto) throws UserFoundException {
        UserDetails userDetails = userMapper.userDtoToUserDetails(userDto);
        userDetailsManager.createUser(userDetails);
    }
}
