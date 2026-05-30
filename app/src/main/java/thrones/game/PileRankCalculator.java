package thrones.game;

import ch.aplu.jcardgame.Card;
import ch.aplu.jcardgame.Hand;
import java.util.List;

public class PileRankCalculator {
    private final EffectCardRule clubRule = new ClubEffectRule();
    private final EffectCardRule spadeRule = new SpadeEffectRule();
    private final EffectCardRule diamondRule = new DiamondEffectRule();

    public int[] calculateRanks(Hand pile) {
        List<Card> cards = pile.getCardList();

        if (cards.isEmpty()) {
            return new int[]{0, 0};
        }

        Card characterCard = cards.get(0);
        int characterRank = ((Rank) characterCard.getRank()).getScoreValue();
        PileRank pileRank = new PileRank(characterRank, characterRank);

        for (int i = 1; i < cards.size(); i++) {
            Card currentCard = cards.get(i);
            Card previousCard = cards.get(i - 1);
            EffectCardRule rule = createEffectRule((Suit) currentCard.getSuit());
            if (rule != null) {
                rule.apply(currentCard, previousCard, pileRank);
            }
        }
        return new int[]{pileRank.getAttack(), pileRank.getDefence()};
    }

    private EffectCardRule createEffectRule(Suit suit) {
        if (suit.isAttack()) {
            return clubRule;
        }
        if (suit.isDefence()) {
            return spadeRule;
        }
        if (suit.isMagic()) {
            return diamondRule;
        }
        return null;
    }
}