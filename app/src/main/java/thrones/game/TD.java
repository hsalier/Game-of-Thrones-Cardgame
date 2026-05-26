package thrones.game;

import ch.aplu.jcardgame.Card;

public class TD implements BotStrategy{
    @Override
    public boolean appliesTo(Card card, boolean isTeamPile) {
        //if card is spades and is team pile
        return ( (Suit)card.getSuit() ).isDefence() && isTeamPile;
    }

    //legal bot should play
    @Override
    public boolean shouldPlay() {
        return true;
    }
}
