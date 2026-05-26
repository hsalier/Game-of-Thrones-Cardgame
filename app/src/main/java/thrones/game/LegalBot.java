package thrones.game;

import ch.aplu.jcardgame.*;
import java.util.*;

public class LegalBot extends BotPlayer{
    private List<BotStrategy> considerations;

    //class constructor for legal bot
    public LegalBot(int playerIndex, List<BotStrategy> considerations){
        super(playerIndex);
        this.considerations = considerations;
    }

    @Override
    protected CardPileSelection playTurn(Hand hand) {
        //check for non heart cards in hand
        List<Card> effectCards = getCardsByType(hand, false);
        if(effectCards.isEmpty()){
            //pass, no playable cacrds
            return new CardPileSelection();
        }

        //pick random non heart card and pile
        Card card = effectCards.get(random.nextInt(effectCards.size()));
        int pileIndex = pickRandomPile();

        //check if is magic card on heart card
        if(isMagicOnCharacter(card, piles[pileIndex])){
            //if true->pass
            return new CardPileSelection();
        }

        //check all considerations
        boolean teamPile = isTeamPile(pileIndex);
        for(BotStrategy consideration: considerations) {
            if(consideration.appliesTo(card, teamPile)){
                if (consideration.shouldPlay()) {
                    return new CardPileSelection(Optional.of(card), pileIndex);
                } else {
                    //pass
                    return new CardPileSelection();
                }
            }
        }

        //no considerations matched pass
        return new CardPileSelection();
    }
}
