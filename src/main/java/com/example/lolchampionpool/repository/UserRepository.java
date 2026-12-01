package com.example.lolchampionpool.repository;

import com.example.lolchampionpool.mapper.UserMapper;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepository {
    private final UserMapper userMapper;

    public UserRepository(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public void insertUser(String username, String passwordHash) {
        userMapper.insertUser(username, passwordHash);
    }
}