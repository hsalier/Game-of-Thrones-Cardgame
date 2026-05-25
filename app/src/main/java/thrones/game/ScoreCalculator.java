package thrones.game;

import ch.aplu.jcardgame.*;

import java.util.HashMap;
import java.util.Map;
// i think singleton NOT strategy
public class ScoreCalculator {

    public Map<Team, Integer> calculateScores(Team northTeam, Team southTeam, Hand[] piles, int[] northRanks, int[] southRanks){

        Rank northCharRank = (Rank) piles[Pile.NORTH.ordinal()].getCardList().get(0).getRank();
        Rank southCharRank = (Rank) piles[Pile.SOUTH.ordinal()].getCardList().get(0).getRank();

        Map<Team, Integer> results = new HashMap<>();
        results.put(northTeam, 0);
        results.put(southTeam, 0);

        //North Attacking South
        Team winner = northRanks[0] > southRanks[1] ? northTeam: southTeam;
        results.put(winner, results.get(winner) + southCharRank.getScoreValue());

        //South Attacking North
        winner = southRanks[0] > northRanks[1] ? southTeam: northTeam;
        results.put(winner, results.get(winner) + northCharRank.getScoreValue());

        return results;
    }
}
