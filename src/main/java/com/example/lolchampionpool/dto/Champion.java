package com.example.lolchampionpool.dto;

import java.time.LocalDateTime;

public record Champion(long championId, String name, LocalDateTime createdAt) {}
