package thrones.game;

import ch.aplu.jcardgame.*;
import java.util.Optional;

//used by player instead of passing GoT reference to HumanPlayer
public interface GameUI {
    //wait for card selection
    Optional<Card> waitForCardSelection(int playerIndex, boolean isCharacter);

    //wait for pile selection
    int waitForPileSelection();
}
