package thrones.game;

import ch.aplu.jcardgame.Card;
import ch.aplu.jcardgame.Hand;

import java.util.List;
import java.util.Optional;

public class MinimalPlayStrategy implements SmartBotStrategy {
    private static final int PRIORITY_DIAMOND_TO_OPPONENT = 0;
    private static final int PRIORITY_CLUB_TO_OWN = 1;
    private static final int PRIORITY_SPADE_TO_OWN = 2;

    @Override
    public CardPileSelection selectMove(SmartBot bot, List<Card> effectCards) {
        ScoredMove bestMove = null;

        for (Card card : effectCards) {
            Suit suit = (Suit) card.getSuit();

            if (suit.isMagic()) {
                int pileIndex = bot.getOpponentPileIndex();
                Hand pile = bot.getPile(pileIndex);

                if (!bot.isMagicOnCharacter(card, pile)) {
                    int effect = bot.getMinimalEffect(card, pile);
                    ScoredMove candidate = new ScoredMove(
                            new CardPileSelection(Optional.of(card), pileIndex),
                            effect,
                            PRIORITY_DIAMOND_TO_OPPONENT
                    );

                    bestMove = ScoredMove.chooseSmallestEffect(bestMove, candidate);
                }
            }

            if (suit.isAttack()) {
                int pileIndex = bot.getTeamPileIndex();
                Hand pile = bot.getPile(pileIndex);

                int effect = bot.getMinimalEffect(card, pile);
                ScoredMove candidate = new ScoredMove(
                        new CardPileSelection(Optional.of(card), pileIndex),
                        effect,
                        PRIORITY_CLUB_TO_OWN
                );

                bestMove = ScoredMove.chooseSmallestEffect(bestMove, candidate);
            }

            if (suit.isDefence()) {
                int pileIndex = bot.getTeamPileIndex();
                Hand pile = bot.getPile(pileIndex);

                int effect = bot.getMinimalEffect(card, pile);
                ScoredMove candidate = new ScoredMove(
                        new CardPileSelection(Optional.of(card), pileIndex),
                        effect,
                        PRIORITY_SPADE_TO_OWN
                );

                bestMove = ScoredMove.chooseSmallestEffect(bestMove, candidate);
            }
        }

        if (bestMove == null) {
            return new CardPileSelection();
        }

        return bestMove.getSelection();
    }

    @Override
    public boolean shouldEnterMinimalModeOnPass() {
        return false;
    }
}