package com.example.linkbase.mapper;

import com.example.linkbase.model.User;
import org.apache.ibatis.annotations.*;

@Mapper
public interface UserMapper {

    @Select("""
            SELECT *
            FROM users
            WHERE id = #{id}
            """)
    User findById(Long id);

    @Select("""
            SELECT *
            FROM users
            WHERE username = #{username}
            """)
    User findByUsername(String username);

    @Select("""
            SELECT *
            FROM users
            WHERE email = #{email}
            """)
    User findByEmail(String email);

    @Insert("""
            INSERT INTO users (
                username,
                email,
                password
            )
            VALUES (
                #{username},
                #{email},
                #{password}
            )
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id",
            keyColumn = "id")
    int insert(User user);

}