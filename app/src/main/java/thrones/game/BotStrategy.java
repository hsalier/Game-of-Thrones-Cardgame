package thrones.game;

import ch.aplu.jcardgame.Card;

public interface BotStrategy {
    //return bool if the consideration applies this card & pile
    boolean appliesTo(Card card, boolean isTeamPile);

    //if it applies hsould the bot play the card
    boolean shouldPlay();
}
