package thrones.game;

import ch.aplu.jcardgame.Card;

public abstract class EffectCardRule {

    public final void apply(Card currentCard, Card previousCard, PileRank pileRank) {
        int effectAmount = calculateEffectAmount(currentCard, previousCard);
        applyEffect(effectAmount, pileRank);
    }

    private int calculateEffectAmount(Card currentCard, Card previousCard) {
        int currentValue = ((Rank) currentCard.getRank()).getScoreValue();
        int previousValue = ((Rank) previousCard.getRank()).getScoreValue();
        return currentValue == previousValue ? currentValue * 2 : currentValue;
    }

    protected abstract void applyEffect(int effectAmount, PileRank pileRank);
}