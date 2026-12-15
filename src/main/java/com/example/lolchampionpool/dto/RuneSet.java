package com.example.lolchampionpool.dto;

import java.time.LocalDateTime;

public record RuneSet(long runeSetId, long championId, String name, String opponentName,
                      String runes, String notes, LocalDateTime createdAt) {}
