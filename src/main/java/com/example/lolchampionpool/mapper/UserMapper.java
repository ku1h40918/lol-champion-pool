package com.example.lolchampionpool.mapper;

import com.example.lolchampionpool.dto.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper {

    @Select("""
            SELECT user_id, username, password, created_at
            FROM users
            WHERE username = #{username}
            """)
    User findByUsername(@Param("username") String username);

    @Insert("""
            INSERT INTO users (username, password)
            VALUES (#{username}, #{password})
            """)
    void insertUser(@Param("username") String username,
                    @Param("password") String password);
}