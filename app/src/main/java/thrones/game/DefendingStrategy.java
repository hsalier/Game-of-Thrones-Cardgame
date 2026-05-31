package thrones.game;

import ch.aplu.jcardgame.Card;
import ch.aplu.jcardgame.Hand;

import java.util.List;
import java.util.Optional;

public class DefendingStrategy implements SmartBotStrategy {
    private static final int PRIORITY_INCREASE_OWN_DEFENCE = 0;
    private static final int PRIORITY_DECREASE_OPPONENT_ATTACK = 1;

    @Override
    public CardPileSelection selectMove(SmartBot bot, List<Card> effectCards) {
        ScoredMove bestMove = null;

        for (Card card : effectCards) {
            Suit suit = (Suit) card.getSuit();

            if (suit.isDefence()) {
                int pileIndex = bot.getTeamPileIndex();
                Hand pile = bot.getPile(pileIndex);

                int effect = bot.simulateEffect(card, pile, GameOfThrones.DEFENCE_RANK_INDEX);
                ScoredMove candidate = new ScoredMove(
                        new CardPileSelection(Optional.of(card), pileIndex),
                        effect,
                        PRIORITY_INCREASE_OWN_DEFENCE
                );

                bestMove = ScoredMove.chooseLargerEffect(bestMove, candidate);
            }

            if (suit.isMagic()) {
                int pileIndex = bot.getOpponentPileIndex();
                Hand pile = bot.getPile(pileIndex);

                if (!bot.isMagicOnCharacter(card, pile)) {
                    int effect = bot.simulateEffect(card, pile, GameOfThrones.ATTACK_RANK_INDEX);

                    if (effect > 0) {
                        ScoredMove candidate = new ScoredMove(
                                new CardPileSelection(Optional.of(card), pileIndex),
                                effect,
                                PRIORITY_DECREASE_OPPONENT_ATTACK
                        );

                        bestMove = ScoredMove.chooseLargerEffect(bestMove, candidate);
                    }
                }
            }
        }

        if (bestMove == null || bestMove.getEffect() <= 0) {
            return new CardPileSelection();
        }

        return bestMove.getSelection();
    }
}