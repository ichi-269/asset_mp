package com.example.assetmp.service;

import com.example.assetmp.entity.User;
import com.example.assetmp.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserDetailsServiceImplTest {

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserDetailsServiceImpl userDetailsService;

    @Test
    void loadUserByUsername_存在するユーザー_UserDetailsを返す() {
        User user = new User();
        user.setId(1L);
        user.setUsername("user1");
        user.setPassword("$2a$10$hashedpassword");
        when(userMapper.selectByUsername("user1")).thenReturn(user);

        UserDetails result = userDetailsService.loadUserByUsername("user1");

        assertThat(result.getUsername()).isEqualTo("user1");
        assertThat(result.getPassword()).isEqualTo("$2a$10$hashedpassword");
        assertThat(result.getAuthorities()).hasSize(1);
        assertThat(result.getAuthorities().iterator().next().getAuthority()).isEqualTo("ROLE_USER");
    }

    @Test
    void loadUserByUsername_存在しないユーザー_UsernameNotFoundExceptionをスロー() {
        when(userMapper.selectByUsername("unknown")).thenReturn(null);

        assertThrows(
            UsernameNotFoundException.class,
            () -> userDetailsService.loadUserByUsername("unknown")
        );
    }

    @Test
    void loadUserByUsername_例外メッセージにユーザー名を含まない() {
        when(userMapper.selectByUsername("attacker")).thenReturn(null);

        UsernameNotFoundException ex = assertThrows(
            UsernameNotFoundException.class,
            () -> userDetailsService.loadUserByUsername("attacker")
        );
        assertThat(ex.getMessage()).doesNotContain("attacker");
    }
}
