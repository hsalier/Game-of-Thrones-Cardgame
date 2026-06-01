package thrones.game;

import ch.aplu.jcardgame.*;
import java.util.Optional;

public class HumanPlayer extends Player{
    private final GameUI gameUI;

    //construct
    public HumanPlayer(int playerIndex, GameUI gameUI){
        super(playerIndex);
        this.gameUI = gameUI;
    }

    @Override
    public Optional<Card> selectCard(Hand hand, boolean isCharacter) {
        return gameUI.waitForCardSelection(playerIndex, isCharacter);
    }

    @Override
    public int selectPile(Hand[] piles) {
        return gameUI.waitForPileSelection();
    }
}
