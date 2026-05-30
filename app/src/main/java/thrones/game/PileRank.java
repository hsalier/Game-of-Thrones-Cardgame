package thrones.game;

public class PileRank {
    private int attack;
    private int defence;
    private AffectedAttribute lastAffectedAttribute;

    public PileRank(int attack, int defence) {
        this.attack = attack;
        this.defence = defence;
        this.lastAffectedAttribute = AffectedAttribute.NONE;
    }

    public int getAttack() { return attack; }
    public int getDefence() { return defence; }
    public AffectedAttribute getLastAffectedAttribute() { return lastAffectedAttribute; }

    public void increaseAttack(int amount) {
        attack += amount;
        lastAffectedAttribute = AffectedAttribute.ATTACK;
    }

    public void increaseDefence(int amount) {
        defence += amount;
        lastAffectedAttribute = AffectedAttribute.DEFENCE;
    }

    public void decreasePreviousAffectedAttribute(int amount) {
        if (lastAffectedAttribute == AffectedAttribute.ATTACK) {
            attack = Math.max(0, attack - amount);
        } else if (lastAffectedAttribute == AffectedAttribute.DEFENCE) {
            defence = Math.max(0, defence - amount);
        }
    }
}
