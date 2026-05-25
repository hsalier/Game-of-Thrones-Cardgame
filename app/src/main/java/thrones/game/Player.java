package thrones.game;

import ch.aplu.jcardgame.*;
import java.util.Optional;

public abstract class Player {
    protected int playerIndex;

    //player constructor
    public Player(int playerIndex){
        this.playerIndex = playerIndex;
    }

    //getter for playerindex
    public int getPlayerIndex(){
        return playerIndex;
    }

    /***abstract methods***/
    //optionally select card from hand(bots need to be able to pass), flag to see if is a character card
    public abstract Optional<Card> selectCard(Hand hand, boolean isCharacter);
    //select which pile to place card onto
    public abstract int selectPile(Hand[] piles);

    //for the smart bot(needs to reset modes between plays)
    public void reset(){};
}
