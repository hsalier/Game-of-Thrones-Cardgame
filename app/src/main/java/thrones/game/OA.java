package thrones.game;

import ch.aplu.jcardgame.Card;

//Legal bot considerations for Opponent Attack
//pass if move increases opponents attack
public class OA implements BotStrategy{
    @Override
    public boolean appliesTo(Card card, boolean isTeamPile) {
        //if card is clubs and is opponents pile
        return ( (Suit)card.getSuit() ).isAttack() && !isTeamPile;
    }

    //must pass
    @Override
    public boolean shouldPlay() {
        return false;
    }
}
