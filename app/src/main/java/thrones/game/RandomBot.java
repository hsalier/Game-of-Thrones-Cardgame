package thrones.game;

import ch.aplu.jcardgame.Card;
import ch.aplu.jcardgame.Hand;

import java.util.List;
import java.util.Optional;

public class RandomBot extends BotPlayer {
    public RandomBot(int playerIndex) {
        super(playerIndex);
    }

    @Override
    protected CardPileSelection playTurn(Hand hand) {
        List<Card> effectCards = getCardsByType(hand, false);
        if (effectCards.isEmpty()) {
            return new CardPileSelection();
        }
        Card card = effectCards.get(random.nextInt(effectCards.size()));
        int pileIndex = pickRandomPile();
        return new CardPileSelection(Optional.of(card), pileIndex);
    }
}
