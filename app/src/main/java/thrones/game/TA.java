package thrones.game;

import ch.aplu.jcardgame.Card;

public class TA implements BotStrategy{
    @Override
    public boolean appliesTo(Card card, boolean isTeamPile) {
        // if card is clubs and is team pile
        return ( (Suit)card.getSuit() ).isAttack() && isTeamPile;
    }

    //legal bot should play
    @Override
    public boolean shouldPlay() {
        return true;
    }
}
