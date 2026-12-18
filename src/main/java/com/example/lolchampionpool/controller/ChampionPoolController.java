package com.example.lolchampionpool.controller;

import com.example.lolchampionpool.dto.Champion;
import com.example.lolchampionpool.dto.RuneSet;
import com.example.lolchampionpool.service.ChampionPoolService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/champions")
public class ChampionPoolController {
    private final ChampionPoolService championPoolService;

    public ChampionPoolController(ChampionPoolService championPoolService) {
        this.championPoolService = championPoolService;
    }

    @GetMapping
    public List<Champion> champions(Principal principal) {
        return championPoolService.findChampions(principal.getName());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Champion registerChampion(Principal principal, @RequestBody ChampionRequest request) {
        return championPoolService.registerChampion(principal.getName(), request.name());
    }

    @PutMapping("/{championId}")
    public Champion updateChampion(Principal principal, @PathVariable("championId") long championId,
                                   @RequestBody ChampionRequest request) {
        return championPoolService.updateChampion(principal.getName(), championId, request.name());
    }

    @DeleteMapping("/{championId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteChampion(Principal principal, @PathVariable("championId") long championId) {
        championPoolService.deleteChampion(principal.getName(), championId);
    }

    @GetMapping("/{championId}/rune-sets")
    public List<RuneSet> runeSets(Principal principal, @PathVariable("championId") long championId) {
        return championPoolService.findRuneSets(principal.getName(), championId);
    }

    @PostMapping("/{championId}/rune-sets")
    @ResponseStatus(HttpStatus.CREATED)
    public RuneSet registerRuneSet(Principal principal, @PathVariable("championId") long championId,
                                   @RequestBody RuneSetRequest request) {
        return championPoolService.registerRuneSet(principal.getName(), championId,
                request.name(), request.opponentName(), request.runes(), request.notes());
    }

    @PutMapping("/{championId}/rune-sets/{runeSetId}")
    public RuneSet updateRuneSet(Principal principal, @PathVariable("championId") long championId,
                                 @PathVariable("runeSetId") long runeSetId,
                                 @RequestBody RuneSetRequest request) {
        return championPoolService.updateRuneSet(principal.getName(), championId, runeSetId,
                request.name(), request.opponentName(), request.runes(), request.notes());
    }

    @DeleteMapping("/{championId}/rune-sets/{runeSetId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRuneSet(Principal principal, @PathVariable("championId") long championId,
                              @PathVariable("runeSetId") long runeSetId) {
        championPoolService.deleteRuneSet(principal.getName(), championId, runeSetId);
    }

    public record ChampionRequest(String name) {}

    public record RuneSetRequest(String name, String opponentName, String runes, String notes) {}
}
