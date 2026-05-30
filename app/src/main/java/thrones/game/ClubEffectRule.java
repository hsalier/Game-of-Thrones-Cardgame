package thrones.game;

public class ClubEffectRule extends EffectCardRule {
    @Override
    protected void applyEffect(int effectAmount, PileRank pileRank) {
        pileRank.increaseAttack(effectAmount);
    }
}