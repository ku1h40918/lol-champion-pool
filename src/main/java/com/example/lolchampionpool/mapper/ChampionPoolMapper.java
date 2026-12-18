package com.example.lolchampionpool.mapper;

import com.example.lolchampionpool.dto.Champion;
import com.example.lolchampionpool.dto.RuneSet;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ChampionPoolMapper {

    @Select("""
            SELECT c.champion_id, c.name, c.created_at
            FROM champions c
            JOIN users u ON u.user_id = c.user_id
            WHERE u.username = #{username}
            ORDER BY c.champion_id
            """)
    List<Champion> findChampions(@Param("username") String username);

    @Select(value = """
            INSERT INTO champions (user_id, name)
            SELECT user_id, #{name}
            FROM users
            WHERE username = #{username}
            RETURNING champion_id, name, created_at
            """, affectData = true)
    @Options(useCache = false, flushCache = Options.FlushCachePolicy.TRUE)
    Champion insertChampion(@Param("username") String username, @Param("name") String name);

    @Select(value = """
            UPDATE champions c
            SET name = #{name}
            FROM users u
            WHERE c.champion_id = #{championId} AND c.user_id = u.user_id AND u.username = #{username}
            RETURNING c.champion_id, c.name, c.created_at
            """, affectData = true)
    @Options(useCache = false, flushCache = Options.FlushCachePolicy.TRUE)
    Champion updateChampion(@Param("username") String username,
                            @Param("championId") long championId,
                            @Param("name") String name);

    @Delete("""
            DELETE FROM champions c
            USING users u
            WHERE c.champion_id = #{championId} AND c.user_id = u.user_id AND u.username = #{username}
            """)
    int deleteChampion(@Param("username") String username, @Param("championId") long championId);

    @Select("""
            SELECT EXISTS (
                SELECT 1
                FROM champions c
                JOIN users u ON u.user_id = c.user_id
                WHERE c.champion_id = #{championId} AND u.username = #{username}
            )
            """)
    boolean ownsChampion(@Param("username") String username, @Param("championId") long championId);

    @Select("""
            SELECT r.rune_set_id, r.champion_id, r.name, r.opponent_name,
                   r.runes, r.notes, r.created_at
            FROM rune_sets r
            JOIN champions c ON c.champion_id = r.champion_id
            JOIN users u ON u.user_id = c.user_id
            WHERE c.champion_id = #{championId} AND u.username = #{username}
            ORDER BY r.rune_set_id
            """)
    List<RuneSet> findRuneSets(@Param("username") String username,
                              @Param("championId") long championId);

    @Select(value = """
            INSERT INTO rune_sets (champion_id, name, opponent_name, runes, notes)
            SELECT c.champion_id, #{name}, #{opponentName}, #{runes}, #{notes}
            FROM champions c
            JOIN users u ON u.user_id = c.user_id
            WHERE c.champion_id = #{championId} AND u.username = #{username}
            RETURNING rune_set_id, champion_id, name, opponent_name, runes, notes, created_at
            """, affectData = true)
    @Options(useCache = false, flushCache = Options.FlushCachePolicy.TRUE)
    RuneSet insertRuneSet(@Param("username") String username,
                          @Param("championId") long championId,
                          @Param("name") String name,
                          @Param("opponentName") String opponentName,
                          @Param("runes") String runes,
                          @Param("notes") String notes);

    @Select(value = """
            UPDATE rune_sets r
            SET name = #{name}, opponent_name = #{opponentName}, runes = #{runes}, notes = #{notes}
            FROM champions c
            JOIN users u ON u.user_id = c.user_id
            WHERE r.rune_set_id = #{runeSetId} AND r.champion_id = c.champion_id
              AND c.champion_id = #{championId} AND u.username = #{username}
            RETURNING r.rune_set_id, r.champion_id, r.name, r.opponent_name,
                      r.runes, r.notes, r.created_at
            """, affectData = true)
    @Options(useCache = false, flushCache = Options.FlushCachePolicy.TRUE)
    RuneSet updateRuneSet(@Param("username") String username,
                          @Param("championId") long championId,
                          @Param("runeSetId") long runeSetId,
                          @Param("name") String name,
                          @Param("opponentName") String opponentName,
                          @Param("runes") String runes,
                          @Param("notes") String notes);

    @Delete("""
            DELETE FROM rune_sets r
            USING champions c, users u
            WHERE r.rune_set_id = #{runeSetId} AND r.champion_id = c.champion_id
              AND c.champion_id = #{championId} AND u.user_id = c.user_id AND u.username = #{username}
            """)
    int deleteRuneSet(@Param("username") String username,
                      @Param("championId") long championId,
                      @Param("runeSetId") long runeSetId);
}
