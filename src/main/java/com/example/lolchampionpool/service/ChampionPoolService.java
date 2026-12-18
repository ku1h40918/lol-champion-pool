package com.example.lolchampionpool.service;

import com.example.lolchampionpool.dto.Champion;
import com.example.lolchampionpool.dto.RuneSet;
import com.example.lolchampionpool.mapper.ChampionPoolMapper;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ChampionPoolService {
    private final ChampionPoolMapper mapper;

    public ChampionPoolService(ChampionPoolMapper mapper) {
        this.mapper = mapper;
    }

    public List<Champion> findChampions(String username) {
        return mapper.findChampions(username);
    }

    public Champion registerChampion(String username, String name) {
        String championName = requiredText(name, "チャンピオン名");
        try {
            Champion champion = mapper.insertChampion(username, championName);
            if (champion == null) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "ユーザーが見つかりません");
            }
            return champion;
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "このチャンピオンは登録済みです", e);
        }
    }

    public Champion updateChampion(String username, long championId, String name) {
        String championName = requiredText(name, "チャンピオン名");
        try {
            Champion champion = mapper.updateChampion(username, championId, championName);
            if (champion == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "チャンピオンが見つかりません");
            }
            return champion;
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "このチャンピオンは登録済みです", e);
        }
    }

    public void deleteChampion(String username, long championId) {
        try {
            if (mapper.deleteChampion(username, championId) == 0) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "チャンピオンが見つかりません");
            }
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "先にルーンセットを削除してください", e);
        }
    }

    public List<RuneSet> findRuneSets(String username, long championId) {
        if (!mapper.ownsChampion(username, championId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "チャンピオンが見つかりません");
        }
        return mapper.findRuneSets(username, championId);
    }

    public RuneSet registerRuneSet(String username, long championId, String name,
                                   String opponentName, String runes, String notes) {
        RuneSet runeSet = mapper.insertRuneSet(username, championId,
                requiredText(name, "セット名"),
                optionalText(opponentName),
                requiredText(runes, "ルーン構成"),
                optionalText(notes));
        if (runeSet == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "チャンピオンが見つかりません");
        }
        return runeSet;
    }

    public RuneSet updateRuneSet(String username, long championId, long runeSetId, String name,
                                 String opponentName, String runes, String notes) {
        RuneSet runeSet = mapper.updateRuneSet(username, championId, runeSetId,
                requiredText(name, "セット名"),
                optionalText(opponentName),
                requiredText(runes, "ルーン構成"),
                optionalText(notes));
        if (runeSet == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "ルーンセットが見つかりません");
        }
        return runeSet;
    }

    public void deleteRuneSet(String username, long championId, long runeSetId) {
        if (mapper.deleteRuneSet(username, championId, runeSetId) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "ルーンセットが見つかりません");
        }
    }

    private static String requiredText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, label + "を入力してください");
        }
        return value.strip();
    }

    private static String optionalText(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
