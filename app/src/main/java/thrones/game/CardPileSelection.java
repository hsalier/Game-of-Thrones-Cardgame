package thrones.game;

import ch.aplu.jcardgame.Card;
import org.checkerframework.checker.units.qual.C;

import java.util.Optional;

//bot classes use to select card and pile: legal pot->randomly smart bot->strategically
public class CardPileSelection {
    private final Optional<Card> card;
    private final int pileIndex;

    //constructor overloading
    //regular constructor - for regualr move
    public CardPileSelection(Optional<Card> card, int pileIndex){
        this.card = card;
        this.pileIndex = pileIndex;
    }

    //constructor when bot passes
    public CardPileSelection(){
        this.card = Optional.empty();
        this.pileIndex = -1;
    }

    //getter for card
    public Optional<Card> getCard(){
        return card;
    }
    //getter for pileindex
    public int getPileIndex(){
        return  pileIndex;
    }

    //check if bot passed
    public boolean isPass(){
        return card.isEmpty();
    }
}
