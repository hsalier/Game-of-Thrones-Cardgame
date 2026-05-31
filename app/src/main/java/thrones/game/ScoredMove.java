package thrones.game;

public class ScoredMove {
    private final CardPileSelection selection;
    private final int effect;
    private final int priority;

    public ScoredMove(CardPileSelection selection, int effect, int priority) {
        this.selection = selection;
        this.effect = effect;
        this.priority = priority;
    }

    public CardPileSelection getSelection() {
        return selection;
    }

    public int getEffect() {
        return effect;
    }

    public int getPriority() {
        return priority;
    }

    public static ScoredMove chooseLargerEffect(ScoredMove bestMove, ScoredMove candidate) {
        if (bestMove == null) {
            return candidate;
        }

        if (candidate.getEffect() > bestMove.getEffect()) {
            return candidate;
        }

        if (candidate.getEffect() == bestMove.getEffect()
                && candidate.getPriority() > bestMove.getPriority()) {
            return candidate;
        }

        return bestMove;
    }

    public static ScoredMove chooseSmallestEffect(ScoredMove bestMove, ScoredMove candidate) {
        if (bestMove == null) {
            return candidate;
        }

        if (candidate.getEffect() < bestMove.getEffect()) {
            return candidate;
        }

        if (candidate.getEffect() == bestMove.getEffect()
                && candidate.getPriority() < bestMove.getPriority()) {
            return candidate;
        }

        return bestMove;
    }
}