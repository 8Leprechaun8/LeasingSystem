package ru.bell.security.mapper.impl;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import ru.bell.security.dto.SecurityUser;
import ru.bell.security.dto.UserDto;
import ru.bell.security.entity.User;
import ru.bell.security.entity.UserRole;
import ru.bell.security.mapper.UserMapper;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class UserMapperImpl implements UserMapper {

    @Override
    public UserDetails userDtoToUserDetails(UserDto userDto) {
        if (userDto == null) {
            return null;
        }
        User user = new User(UUID.randomUUID(), userDto.getUsername(),
                userDto.getPassword(), true, Set.of(UserRole.ROLE_USER));
        SecurityUser securityUser = new SecurityUser(user);
        return securityUser;
    }

    @Override
    public User userDetailsToUser(UserDetails userDetails) {
        if (userDetails == null) {
            return null;
        }
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setActive(userDetails.isEnabled());
        user.setUsername(userDetails.getUsername());
        user.setPassword(userDetails.getPassword());
        user.setUserRoleSet(userDetails.getAuthorities().stream()
                .map(grantedAuthority ->
                        stringToUserRole(grantedAuthority.getAuthority()))
                .collect(Collectors.toSet()));
        return user;
    }

    private UserRole stringToUserRole(String stringUserRole) {
        switch (stringUserRole) {
            case "ROLE_USER":
                return UserRole.ROLE_USER;
            case "ROLE_ADMIN":
                return UserRole.ROLE_ADMIN;
            default:
                return UserRole.ROLE_USER;
        }
    }
}
