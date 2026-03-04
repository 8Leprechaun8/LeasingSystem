package ru.bell.security.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import ru.bell.exception.UserFoundException;

public interface UserDetailsManager extends UserDetailsService {

    void createUser(UserDetails userDetails) throws UserFoundException;
}
