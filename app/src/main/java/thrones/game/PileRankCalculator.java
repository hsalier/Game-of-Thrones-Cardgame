package thrones.game;
import ch.aplu.jcardgame.*;
import java.util.List;

public class PileRankCalculator {

    public int[] calculateRanks(Hand pile) {
        List<Card> cards = pile.getCardList();
        if (cards.isEmpty()) return new int[]{0, 0};

        int attack = 0, defence = 0;
        Suit lastEffect = Suit.HEARTS;
        int lastRank = 0;

        for (int i = 0; i < cards.size(); i++) {
            Suit suit = (Suit) cards.get(i).getSuit();
            int rank = ((Rank) cards.get(i).getRank()).getScoreValue();
            boolean doubled = (i > 0) && lastRank == rank;
            int delta = doubled ? rank * 2 : rank;

            if (suit == Suit.HEARTS) {
                attack = rank; defence = rank;
                lastEffect = Suit.HEARTS;
                lastRank = rank;
            } else if (suit == Suit.CLUBS) {
                attack += delta;
                lastEffect = Suit.CLUBS;
                lastRank = rank;
            } else if (suit == Suit.SPADES) {
                defence += delta;
                lastEffect = Suit.SPADES;
                lastRank = rank;
            } else if (suit == Suit.DIAMONDS) {
                if (lastEffect == Suit.CLUBS) {
                    attack = Math.max(0, attack - delta);
                    lastRank = rank;
                } else if (lastEffect == Suit.SPADES) {
                    defence = Math.max(0, defence - delta);
                    lastRank = rank;
                }
            }
        }
        return new int[]{attack, defence};
    }
}
