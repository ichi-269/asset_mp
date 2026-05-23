package com.example.assetmp.mapper;

import com.example.assetmp.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper {

    User selectByUsername(@Param("username") String username);

    boolean existsByUsername(@Param("username") String username);

    void insert(User user);
}
