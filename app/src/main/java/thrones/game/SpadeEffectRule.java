package thrones.game;

public class SpadeEffectRule extends EffectCardRule {
    @Override
    protected void applyEffect(int effectAmount, PileRank pileRank) {
        pileRank.increaseDefence(effectAmount);
    }
}