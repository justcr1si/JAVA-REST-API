package com.work.work.service;

import com.work.work.entity.User;
import com.work.work.entity.dto.user.UserCreateDto;
import com.work.work.entity.dto.user.UserDto;
import com.work.work.entity.dto.user.UserMapper;
import com.work.work.entity.repo.UserRepository;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserDto create(UserCreateDto dto) {
        if (users.existsByUsername(dto.username())) {
            throw new EntityExistsException("User already exists: " + dto.username());
        }
        User user = new User();
        user.setUsername(dto.username());
        user.setPassword(passwordEncoder.encode(dto.password()));

        return UserMapper.toDto(users.save(user));
    }

    @Transactional
    public Page<UserDto> list(String q, Pageable pageable) {
        Page<User> page;

        if (q != null && !q.isBlank()) {
            page = users.findByUsernameContainingIgnoreCase(q, pageable);
        } else {
            page = users.findAll(pageable);
        }
        return page.map(UserMapper::toDto);
    }

    @Transactional
    public UserDto get(Long userId) {
        User u = users.findById(userId).orElseThrow(() -> new EntityNotFoundException("User not found: " + userId));
        return UserMapper.toDto(u);
    }

    @Transactional
    public UserDto update(Long userId, UserCreateDto dto) {
        User u = users.findById(userId).orElseThrow(() -> new EntityNotFoundException("User not found: " + userId));

        if (dto.username() != null) u.setUsername(dto.username());
        if (dto.password() != null) u.setPassword(dto.password());

        return UserMapper.toDto(u);
    }

    @Transactional
    public void delete(Long userId) {
        users.deleteById(userId);
    }
}
