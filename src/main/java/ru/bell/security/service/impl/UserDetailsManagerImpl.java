package ru.bell.security.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.bell.exception.UserFoundException;
import ru.bell.security.dto.SecurityUser;
import ru.bell.security.entity.User;
import ru.bell.security.mapper.UserMapper;
import ru.bell.security.repository.UserRepository;
import ru.bell.security.service.UserDetailsManager;

import java.util.Optional;

@Service
public class UserDetailsManagerImpl implements UserDetailsManager {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserDetailsManagerImpl(UserRepository userRepository, UserMapper userMapper,
                                  @Qualifier("bCryptPasswordEncode") PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void createUser(UserDetails userDetails) throws UserFoundException {
        User user = userMapper.userDetailsToUser(userDetails);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        Optional<User> optionalUser = userRepository.findByUsername(user.getUsername());
        if (optionalUser.isPresent()) {
            throw new UserFoundException("В бд найден пользователь");
        }
        userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<User> optionalUser = userRepository.findByUsername(username);
        if (!optionalUser.isPresent()) {
            return null;
        }
        return new SecurityUser(optionalUser.get());
    }
}
