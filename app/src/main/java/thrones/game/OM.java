package thrones.game;

import ch.aplu.jcardgame.Card;

public class OM implements BotStrategy{
    @Override
    public boolean appliesTo(Card card, boolean isTeamPile) {
        //card is diamond and not teams pile
        return ( (Suit)card.getSuit() ).isMagic() && !isTeamPile;
    }

    //legal bot should play
    @Override
    public boolean shouldPlay() {
        return true;
    }
}
