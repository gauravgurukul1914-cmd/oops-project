package com.campus.esports.factory;

import com.campus.esports.model.TournamentFormat;
import com.campus.esports.strategy.BattleRoyaleLobbyGenerator;
import com.campus.esports.strategy.BattleRoyaleScoringStrategy;
import com.campus.esports.strategy.BracketGenerator;
import com.campus.esports.strategy.KnockoutScoringStrategy;
import com.campus.esports.strategy.LeagueScoringStrategy;
import com.campus.esports.strategy.RoundRobinGenerator;
import com.campus.esports.strategy.ScoringStrategy;
import com.campus.esports.strategy.SingleEliminationGenerator;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * Factory providing format-specific {@link ScoringStrategy} and {@link BracketGenerator}
 * implementations based on {@link TournamentFormat}.
 */
@Component
public class StrategyFactory {

    private final Map<TournamentFormat, ScoringStrategy> scoringStrategies;
    private final Map<TournamentFormat, BracketGenerator> bracketGenerators;

    /**
     * Registers all format strategies into immutable enum dispatch maps.
     *
     * @param knockoutScoring    knockout scoring strategy
     * @param leagueScoring      league scoring strategy
     * @param battleRoyaleScoring battle royale scoring strategy
     * @param singleElimination  single-elimination generator
     * @param roundRobin         round-robin generator
     * @param battleRoyaleLobby  battle royale lobby generator
     */
    public StrategyFactory(
            KnockoutScoringStrategy knockoutScoring,
            LeagueScoringStrategy leagueScoring,
            BattleRoyaleScoringStrategy battleRoyaleScoring,
            SingleEliminationGenerator singleElimination,
            RoundRobinGenerator roundRobin,
            BattleRoyaleLobbyGenerator battleRoyaleLobby) {

        EnumMap<TournamentFormat, ScoringStrategy> scoringMap = new EnumMap<>(TournamentFormat.class);
        scoringMap.put(TournamentFormat.KNOCKOUT, knockoutScoring);
        scoringMap.put(TournamentFormat.LEAGUE, leagueScoring);
        scoringMap.put(TournamentFormat.BATTLE_ROYALE, battleRoyaleScoring);
        this.scoringStrategies = Map.copyOf(scoringMap);

        EnumMap<TournamentFormat, BracketGenerator> generatorMap = new EnumMap<>(TournamentFormat.class);
        generatorMap.put(TournamentFormat.KNOCKOUT, singleElimination);
        generatorMap.put(TournamentFormat.LEAGUE, roundRobin);
        generatorMap.put(TournamentFormat.BATTLE_ROYALE, battleRoyaleLobby);
        this.bracketGenerators = Map.copyOf(generatorMap);
    }

    /**
     * Returns the {@link ScoringStrategy} matching the supplied tournament format.
     *
     * @param format tournament format enum
     * @return corresponding scoring strategy
     */
    public ScoringStrategy getScoringStrategy(TournamentFormat format) {
        Objects.requireNonNull(format, "TournamentFormat must not be null.");
        ScoringStrategy strategy = scoringStrategies.get(format);
        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported scoring format: " + format);
        }
        return strategy;
    }

    /**
     * Returns the {@link BracketGenerator} matching the supplied tournament format.
     *
     * @param format tournament format enum
     * @return corresponding schedule generator
     */
    public BracketGenerator getBracketGenerator(TournamentFormat format) {
        Objects.requireNonNull(format, "TournamentFormat must not be null.");
        BracketGenerator generator = bracketGenerators.get(format);
        if (generator == null) {
            throw new IllegalArgumentException("Unsupported bracket format: " + format);
        }
        return generator;
    }
}
