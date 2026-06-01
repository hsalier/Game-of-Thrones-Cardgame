package thrones.game;

import ch.aplu.jcardgame.*;
import java.util.*;

public class SmartBot extends BotPlayer {

    private boolean justPassed = false;

    // Reuse Feature 1 pileRankCalculator so SmartBot decisions use the same attack/defence
    // calculation rules as battle scoring
    private final PileRankCalculator calculator = new PileRankCalculator();

    // Feature 3 Strategy pattern
    private final SmartBotStrategy attackingStrategy = new AttackingStrategy();
    private final SmartBotStrategy defendingStrategy = new DefendingStrategy();
    private final SmartBotStrategy minimalPlayStrategy = new MinimalPlayStrategy();

    public SmartBot(int playerIndex) {
        super(playerIndex);
    }

    // Called at the start of each new play phase to reset state
    @Override
    public void reset(){
        justPassed = false;
    }


    @Override
    protected CardPileSelection selectCharacterCard(Hand hand) {
        // Character selection mode:
        // choose the heart whose rank value appears most frequently across
        // the whole hand. If tied, choose the highest rank value.
        // If multiple candidates remain, choose randomly among them.
        List<Card> hearts = getCardsByType(hand, true);
        if (hearts.isEmpty()) {
            return new CardPileSelection();
        }

        Map<Integer, Integer> rankFrequency = countRankFrequencyByScoreValue(hand);
        List<Card> candidates = getBestCharacterCandidates(hearts, rankFrequency);

        Card selected = candidates.get(random.nextInt(candidates.size()));
        return new CardPileSelection(Optional.of(selected), team.getTeamPile().ordinal());
    }

    @Override
    protected CardPileSelection playTurn(Hand hand) {
        // choose a strategy based on the current game state, then delegate
        // the actual move selection logic to that strategy.
        List<Card> effectCards = getCardsByType(hand, false);
        if (effectCards.isEmpty()) {
            justPassed = true;
            return new CardPileSelection();
        }
        SmartBotStrategy strategy = chooseStrategy();
        CardPileSelection selection = strategy.selectMove(this, effectCards);

        // If the bot passes in attacking or defending mode, it must make a
        // minimal play next turn. MinimalPlayStrategy itself should not force
        // another minimal play turn if it also cannot find a move.
        if (selection.isPass() && strategy.shouldEnterMinimalModeOnPass()) {
            justPassed = true;
        } else {
            justPassed = false;
        }
        return selection;
    }

    private SmartBotStrategy chooseStrategy() {
        // Minimal Play mode has priority when the previous smart bot turn passed.
        if (justPassed) {
            return minimalPlayStrategy;
        }

        int[] teamRanks = calculator.calculateRanks(piles[getTeamPileIndex()]);
        int[] opponentRanks = calculator.calculateRanks(piles[getOpponentPileIndex()]);

        int teamAttack = teamRanks[GameOfThrones.ATTACK_RANK_INDEX];
        int opponentDefence = opponentRanks[GameOfThrones.DEFENCE_RANK_INDEX];

        // enter attacking mode when own attack is less than or equal to
        // opponent defence.
        if (teamAttack <= opponentDefence) {
            return attackingStrategy;
        }

        // Otherwise, the smart bot enters defending mode.
        return defendingStrategy;
    }

    private Map<Integer, Integer> countRankFrequencyByScoreValue(Hand hand) {
        // Uses scoreValue so 10, J, Q, and K are treated as rank value 10
        Map<Integer, Integer> rankFrequency = new HashMap<>();

        for (Card card : hand.getCardList()) {
            int rankValue = ((Rank) card.getRank()).getScoreValue();
            rankFrequency.put(rankValue, rankFrequency.getOrDefault(rankValue, 0) + 1);
        }

        return rankFrequency;
    }

    private List<Card> getBestCharacterCandidates(List<Card> hearts, Map<Integer, Integer> rankFrequency) {
        int bestFrequency = -1;
        int bestRank = -1;
        List<Card> candidates = new ArrayList<>();

        for (Card heart : hearts) {
            int rankValue = ((Rank) heart.getRank()).getScoreValue();
            int frequency = rankFrequency.getOrDefault(rankValue, 0);

            if (frequency > bestFrequency || (frequency == bestFrequency && rankValue > bestRank)) {
                bestFrequency = frequency;
                bestRank = rankValue;
                candidates.clear();
                candidates.add(heart);
            } else if (frequency == bestFrequency && rankValue == bestRank) {
                candidates.add(heart);
            }
        }

        return candidates;
    }


    int simulateEffect(Card card, Hand pile, int attributeIndex) {
        // Temporarily add the card to the target pile, calculate the new value,
        // then remove the card again. This lets the strategies compare the
        // actual effect size using the same rules as Feature 1
        int[] before = calculator.calculateRanks(pile);
        pile.getCardList().add(card);
        int[] after = calculator.calculateRanks(pile);
        pile.getCardList().remove(card);
        return Math.abs(after[attributeIndex] - before[attributeIndex]);
    }

    int getMinimalEffect(Card card, Hand pile) {
        // Minimal Play mode compares the smallest raw effect amount.
        // This still accounts for doubled effects when the selected card has
        // the same score value as the top card of the target pile
        int rank = ((Rank) card.getRank()).getScoreValue();

        if (pile.isEmpty()) {
            return rank;
        }
        Card previousCard = pile.getCardList().get(pile.getNumberOfCards() - 1);
        int previousRank = ((Rank) previousCard.getRank()).getScoreValue();
        if (rank == previousRank) {
            return rank * 2;
        }
        return rank;
    }

    int getTeamPileIndex() {
        return team.getTeamPile().ordinal();
    }

    int getOpponentPileIndex() {
        return team.getTeamPile() == Pile.NORTH ? Pile.SOUTH.ordinal() : Pile.NORTH.ordinal();
    }

    Hand getPile(int pileIndex) {
        return piles[pileIndex];
    }
}