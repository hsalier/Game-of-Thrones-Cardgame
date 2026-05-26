package thrones.game;

import ch.aplu.jcardgame.Card;

public class TM implements BotStrategy{
    @Override
    public boolean appliesTo(Card card, boolean isTeamPile) {
        //if card is diamonds and is team pile
        return ( (Suit)card.getSuit() ).isAttack() && !isTeamPile;
    }

    //must pass
    @Override
    public boolean shouldPlay() {
        return false;
    }
}
