package thrones.game;

public class DiamondEffectRule extends EffectCardRule {
    @Override
    protected void applyEffect(int effectAmount, PileRank pileRank) {
        pileRank.decreasePreviousAffectedAttribute(effectAmount);
    }
}