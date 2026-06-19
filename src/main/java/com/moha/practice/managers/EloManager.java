package com.moha.practice.managers;

import com.moha.practice.PracticePlugin;

public class EloManager {

    private final PracticePlugin plugin;
    private static final int K_FACTOR = 32;

    public EloManager(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    public void updateElo(com.moha.practice.models.PlayerStats winner, com.moha.practice.models.PlayerStats loser, com.moha.practice.enums.KitType kit) {
        int winnerElo = getElo(winner, kit);
        int loserElo = getElo(loser, kit);

        double expectedWinner = 1.0 / (1.0 + Math.pow(10, (loserElo - winnerElo) / 400.0));
        double expectedLoser = 1.0 / (1.0 + Math.pow(10, (winnerElo - loserElo) / 400.0));

        int newWinnerElo = (int) (winnerElo + K_FACTOR * (1 - expectedWinner));
        int newLoserElo = (int) (loserElo + K_FACTOR * (0 - expectedLoser));

        setElo(winner, kit, newWinnerElo);
        setElo(loser, kit, newLoserElo);
    }

    private int getElo(com.moha.practice.models.PlayerStats stats, com.moha.practice.enums.KitType kit) {
        switch (kit) {
            case SUMO: return stats.getSumoElo();
            case BEDFIGHT: return stats.getBedfightElo();
            case FIREBALL_FIGHT: return stats.getFireballElo();
            default: return 1000;
        }
    }

    private void setElo(com.moha.practice.models.PlayerStats stats, com.moha.practice.enums.KitType kit, int elo) {
        switch (kit) {
            case SUMO: stats.setSumoElo(elo); break;
            case BEDFIGHT: stats.setBedfightElo(elo); break;
            case FIREBALL_FIGHT: stats.setFireballElo(elo); break;
        }
    }
}
