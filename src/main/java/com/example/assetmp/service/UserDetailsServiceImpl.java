package com.example.assetmp.service;

import com.example.assetmp.dto.LoginUser;
import com.example.assetmp.entity.User;
import com.example.assetmp.mapper.UserMapper;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserMapper userMapper;

    public UserDetailsServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    /**
     * DB の users テーブルからユーザー名で検索し、Spring Security の UserDetails を返す。
     * userId を保持する LoginUser を返すことで Controller での userId 参照を可能にする。
     *
     * @param username ログインフォームから入力されたユーザー名
     * @return LoginUser オブジェクト（userId を含む）
     * @throws UsernameNotFoundException 指定されたユーザー名が存在しない場合
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userMapper.selectByUsername(username);
        if (user == null) {
            // ユーザー名をメッセージに含めない（ユーザー列挙攻撃対策）
            throw new UsernameNotFoundException("認証に失敗しました");
        }
        return new LoginUser(
            user.getId(),
            user.getUsername(),
            user.getPassword(),
            List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );
    }
}
