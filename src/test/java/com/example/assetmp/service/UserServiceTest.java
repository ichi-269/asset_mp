package com.example.assetmp.service;

import com.example.assetmp.entity.User;
import com.example.assetmp.exception.DuplicateUsernameException;
import com.example.assetmp.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void register_新規ユーザー_ハッシュ化されたパスワードでINSERT() {
        when(userMapper.existsByUsername("newuser")).thenReturn(false);
        when(passwordEncoder.encode("rawpass")).thenReturn("$2a$10$hashed");

        userService.register("newuser", "rawpass");

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).insert(captor.capture());
        assertThat(captor.getValue().getUsername()).isEqualTo("newuser");
        assertThat(captor.getValue().getPassword()).isEqualTo("$2a$10$hashed");
        assertThat(captor.getValue().getPassword()).doesNotContain("rawpass");
    }

    @Test
    void register_重複ユーザー名_DuplicateUsernameExceptionをスロー() {
        when(userMapper.existsByUsername("dupuser")).thenReturn(true);

        assertThatThrownBy(() -> userService.register("dupuser", "anypass"))
            .isInstanceOf(DuplicateUsernameException.class);

        verify(userMapper, never()).insert(any());
    }
}
