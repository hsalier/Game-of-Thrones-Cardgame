package thrones.game;

import ch.aplu.jcardgame.*;
// i think singleton NOT strategy
public class ScoreCalculator {
    public int[] calculateScore(Hand[] piles, int[] northRanks, int[] southRanks, int startingPlayer, int nbPlayers){
        int[] scoreDeltas = new int[nbPlayers];

        Rank northCharRank = (Rank) piles[Pile.NORTH.ordinal()].getCardList().get(0).getRank();
        Rank southCharRank = (Rank) piles[Pile.SOUTH.ordinal()].getCardList().get(0).getRank();

        //North Attacking South
        //0 if norths attack > souths defence else 1
        int northWinnerOffset = northRanks[0] > southRanks[1] ? 0: 1;
        awardPoints(scoreDeltas, startingPlayer, northWinnerOffset, southCharRank, nbPlayers);

        //South Attacking North
        //1 if souths attack > norths defence else 0
        int southWinnerOffset = southRanks[0] > northRanks[1] ? 1: 0;
        awardPoints(scoreDeltas, startingPlayer, southWinnerOffset, northCharRank, nbPlayers);

        return scoreDeltas;
    }

    //helper function to get outcome of an attack on an opponent and award points to whoever wins
    private void awardPoints(int[] scoreDeltas, int startingPlayer, int teamOffset, Rank capturedCharRank, int nbPlayers){
        //defeated character cards rank as points
        int points = capturedCharRank.getScoreValue();

        //team offset = 0 -> NORTH wins *** team offset = 1 -> SOUTH wins.
        //give score to each player in the winning team
        //MAYBE ADD A TEAM CLASS as opposed to giving points to each player in the team??
        scoreDeltas[(startingPlayer + teamOffset) % nbPlayers] += points;
        scoreDeltas[(startingPlayer + teamOffset + 2) % nbPlayers] += points;
    }
}
