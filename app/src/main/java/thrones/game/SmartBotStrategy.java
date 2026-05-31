package thrones.game;

import ch.aplu.jcardgame.Card;

import java.util.List;

public interface SmartBotStrategy {
    CardPileSelection selectMove(SmartBot bot, List<Card> effectCards);

    default boolean shouldEnterMinimalModeOnPass() {
        return true;
    }
}