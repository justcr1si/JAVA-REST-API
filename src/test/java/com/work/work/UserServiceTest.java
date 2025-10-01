package com.work.work;

import com.work.work.entity.User;
import com.work.work.entity.dto.user.UserCreateDto;
import com.work.work.entity.dto.user.UserDto;
import com.work.work.entity.repo.UserRepository;
import com.work.work.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    public void create_shouldSaveUser_andReturnDto() {
        UserCreateDto userTestDto = new UserCreateDto("Test", "rawPass");

        when(userRepository.existsByUsername("Test")).thenReturn(false);
        when(passwordEncoder.encode("rawPass")).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });

        var result = userService.create(userTestDto);

        assertThat(result.username()).isEqualTo("Test");
        verify(userRepository).save(any(User.class));
        verify(passwordEncoder).encode("rawPass");
    }

    @Test
    public void list_shouldListUsers_andReturnPage() {
        Pageable pageable = PageRequest.of(0, 10);
        User user = new User();
        user.setId(1L);
        user.setUsername("Alice");

        var pageUsers = new PageImpl<>(List.of(user), pageable, 1);

        when(userRepository.findByUsernameContainingIgnoreCase(eq("ali"), eq(pageable))).thenReturn(pageUsers);

        Page<UserDto> page = userService.list("ali", pageable);

        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent().get(0).username()).isEqualTo("Alice");
        verify(userRepository).findByUsernameContainingIgnoreCase("ali", pageable);
        verify(userRepository, never()).findAll((Example<User>) any());
    }

    @Test
    public void get_shouldReturnUserById() {
        User user = new User();
        user.setId(1L);

        userRepository.save(user);

        assertThat(userRepository.findById(1L));
    }

    @Test
    public void update_shouldReturnUserDto() {
        User user = new User();
        user.setId(1L);
        user.setUsername("TestUsername");
        user.setPassword("TestPassword");

        when(userRepository.findById(any(Long.class))).thenReturn(Optional.of(user));

        UserCreateDto userCreateDto = new UserCreateDto("TestUsername2", "TestPassword2");
        UserDto returnUserDto = userService.update(1L, userCreateDto);

        assertThat(returnUserDto.username()).isEqualTo("TestUsername2");
        verify(userRepository).findById(any(Long.class));
    }
}
