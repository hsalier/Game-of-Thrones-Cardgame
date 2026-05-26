package thrones.game;

import ch.aplu.jcardgame.Card;

//Legal bot considerations for Opponent Defence
//pass if move increases opponents defence
public class OD implements BotStrategy{
    @Override
    public boolean appliesTo(Card card, boolean isTeamPile) {
        //if card is spades and is opponent pile
        return ( (Suit)card.getSuit() ).isDefence() && !isTeamPile;
    }

    //legal bot must pass
    @Override
    public boolean shouldPlay() {
        return false;
    }
}
