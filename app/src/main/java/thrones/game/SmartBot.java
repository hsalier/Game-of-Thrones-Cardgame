package thrones.game;

import ch.aplu.jcardgame.*;
import java.util.*;

public class SmartBot extends BotPlayer {

    private boolean justPassed = false;
    private PileRankCalculator calculator = new PileRankCalculator();

    private enum Mode {
        ATTACKING,
        DEFENDING,
        MINIMAL_PLAY
    }

    public SmartBot(int playerIndex) {
        super(playerIndex);
    }

    @Override
    protected CardPileSelection selectCharacterCard(Hand hand) {
        List<Card> hearts = getCardsByType(hand, true);
        if (hearts.isEmpty()) return new CardPileSelection();

        // count frequency of each rank value across all suits in hand
        Map<Integer, Integer> rankFrequency = new HashMap<>();
        for (Card card : hand.getCardList()) {
            int rankValue = ((Rank) card.getRank()).getScoreValue();
            rankFrequency.put(rankValue, rankFrequency.getOrDefault(rankValue, 0) + 1);
        }

        // pick heart with highest frequency, tiebreak scoreValue, tiebreak shortHandValue
        Card best = null;
        for (Card card : hearts) {
            if (best == null) { best = card; continue; }

            int cardFreq  = rankFrequency.get(((Rank) card.getRank()).getScoreValue());
            int bestFreq  = rankFrequency.get(((Rank) best.getRank()).getScoreValue());
            int cardScore = ((Rank) card.getRank()).getScoreValue();
            int bestScore = ((Rank) best.getRank()).getScoreValue();
            int cardShort = ((Rank) card.getRank()).getShortHandValue();
            int bestShort = ((Rank) best.getRank()).getShortHandValue();

            if (cardFreq > bestFreq) { best = card; continue; }
            if (cardFreq == bestFreq && cardScore > bestScore) { best = card; continue; }
            if (cardFreq == bestFreq && cardScore == bestScore && cardShort > bestShort) { best = card; }
        }

        return new CardPileSelection(Optional.of(best), team.getTeamPile().ordinal());
    }

    @Override
    protected CardPileSelection playTurn(Hand hand) {
        List<Card> effectCards = getCardsByType(hand, false);
        if (effectCards.isEmpty()) {
            justPassed = true;
            return new CardPileSelection();
        }

        Mode mode = determineMode();
        CardPileSelection selection;

        switch (mode) {
            case MINIMAL_PLAY:
                selection = selectMinimalMove(effectCards);
                justPassed = false;
                break;
            case ATTACKING:
                selection = selectAttackingMove(effectCards);
                justPassed = selection.getCard().isEmpty();
                break;
            case DEFENDING:
                selection = selectDefendingMove(effectCards);
                justPassed = selection.getCard().isEmpty();
                break;
            default:
                selection = new CardPileSelection();
                justPassed = true;
        }

        return selection;
    }

    private Mode determineMode() {
        if (justPassed) return Mode.MINIMAL_PLAY;

        int[] teamRanks = calculator.calculateRanks(piles[team.getTeamPile().ordinal()]);
        int[] opponentRanks = calculator.calculateRanks(piles[getOpponentPileIndex()]);

        int teamAttack = teamRanks[GameOfThrones.ATTACK_RANK_INDEX];
        int opponentDefence = opponentRanks[GameOfThrones.DEFENCE_RANK_INDEX];

        if (teamAttack <= opponentDefence) {
            return Mode.ATTACKING;
        } else {
            return Mode.DEFENDING;
        }
    }

    // own attack <= opponent defence
    // want: increase own attack OR decrease opponent defence
    // tiebreak: prefer decreasing opponent defence
    private CardPileSelection selectAttackingMove(List<Card> effectCards) {
        int bestEffect = 0;
        CardPileSelection bestPlay = new CardPileSelection(); // default pass
        boolean bestIsOpponentDefence = false;

        for (Card card : effectCards) {
            Suit suit = (Suit) card.getSuit();

            // try increasing own attack: club on own pile
            if (suit == Suit.CLUBS) {
                int pileIndex = team.getTeamPile().ordinal();
                if (!isMagicOnCharacter(card, piles[pileIndex])) {
                    int effect = simulateEffect(card, piles[pileIndex], GameOfThrones.ATTACK_RANK_INDEX);
                    if (effect > bestEffect || (effect == bestEffect && !bestIsOpponentDefence)) {
                        bestEffect = effect;
                        bestPlay = new CardPileSelection(Optional.of(card), pileIndex);
                        bestIsOpponentDefence = false;
                    }
                }
            }

            // try decreasing opponent defence: diamond on opponent pile
            if (suit == Suit.DIAMONDS) {
                int pileIndex = getOpponentPileIndex();
                if (!isMagicOnCharacter(card, piles[pileIndex])) {
                    int effect = simulateEffect(card, piles[pileIndex], GameOfThrones.DEFENCE_RANK_INDEX);
                    // effect here is a reduction, so we want the largest reduction
                    if (effect > bestEffect || (effect == bestEffect)) {
                        bestEffect = effect;
                        bestPlay = new CardPileSelection(Optional.of(card), pileIndex);
                        bestIsOpponentDefence = true; // prefer this on tie
                    }
                }
            }
        }

        return bestPlay;
    }

    // own attack > opponent defence
    // want: increase own defence OR decrease opponent attack
    // tiebreak: prefer decreasing opponent attack
    private CardPileSelection selectDefendingMove(List<Card> effectCards) {
        int bestEffect = 0;
        CardPileSelection bestPlay = new CardPileSelection(); // default pass
        boolean bestIsOpponentAttack = false;

        for (Card card : effectCards) {
            Suit suit = (Suit) card.getSuit();

            // try increasing own defence: spade on own pile
            if (suit == Suit.SPADES) {
                int pileIndex = team.getTeamPile().ordinal();
                if (!isMagicOnCharacter(card, piles[pileIndex])) {
                    int effect = simulateEffect(card, piles[pileIndex], GameOfThrones.DEFENCE_RANK_INDEX);
                    if (effect > bestEffect || (effect == bestEffect && !bestIsOpponentAttack)) {
                        bestEffect = effect;
                        bestPlay = new CardPileSelection(Optional.of(card), pileIndex);
                        bestIsOpponentAttack = false;
                    }
                }
            }

            // try decreasing opponent attack: diamond on opponent pile
            if (suit == Suit.DIAMONDS) {
                int pileIndex = getOpponentPileIndex();
                if (!isMagicOnCharacter(card, piles[pileIndex])) {
                    int effect = simulateEffect(card, piles[pileIndex], GameOfThrones.ATTACK_RANK_INDEX);
                    if (effect > bestEffect || (effect == bestEffect)) {
                        bestEffect = effect;
                        bestPlay = new CardPileSelection(Optional.of(card), pileIndex);
                        bestIsOpponentAttack = true; // prefer this on tie
                    }
                }
            }
        }

        return bestPlay;
    }

    // smallest effect legal card
    // tiebreak priority: diamond to opponent > club to own > spade to own
    private CardPileSelection selectMinimalMove(List<Card> effectCards) {
        int smallestEffect = Integer.MAX_VALUE;
        CardPileSelection bestPlay = new CardPileSelection(); // default pass
        int bestPriority = Integer.MAX_VALUE;

        for (Card card : effectCards) {
            Suit suit = (Suit) card.getSuit();

            // diamond to opponent pile
            if (suit == Suit.DIAMONDS) {
                int pileIndex = getOpponentPileIndex();
                if (!isMagicOnCharacter(card, piles[pileIndex])) {
                    int effect = getMinimalEffect(card, piles[pileIndex]);
                    int priority = 0; // highest priority
                    if (isBetterMinimal(effect, priority, smallestEffect, bestPriority)) {
                        smallestEffect = effect;
                        bestPriority = priority;
                        bestPlay = new CardPileSelection(Optional.of(card), pileIndex);
                    }
                }
            }

            // club to own pile
            if (suit == Suit.CLUBS) {
                int pileIndex = team.getTeamPile().ordinal();
                if (!isMagicOnCharacter(card, piles[pileIndex])) {
                    int effect = getMinimalEffect(card, piles[pileIndex]);
                    int priority = 1;
                    if (isBetterMinimal(effect, priority, smallestEffect, bestPriority)) {
                        smallestEffect = effect;
                        bestPriority = priority;
                        bestPlay = new CardPileSelection(Optional.of(card), pileIndex);
                    }
                }
            }

            // spade to own pile
            if (suit == Suit.SPADES) {
                int pileIndex = team.getTeamPile().ordinal();
                if (!isMagicOnCharacter(card, piles[pileIndex])) {
                    int effect = getMinimalEffect(card, piles[pileIndex]);
                    int priority = 2; // lowest priority
                    if (isBetterMinimal(effect, priority, smallestEffect, bestPriority)) {
                        smallestEffect = effect;
                        bestPriority = priority;
                        bestPlay = new CardPileSelection(Optional.of(card), pileIndex);
                    }
                }
            }
        }

        return bestPlay;
    }

    // returns the absolute change in the given attribute index if card is played on pile
    private int simulateEffect(Card card, Hand pile, int attributeIndex) {
        int[] before = calculator.calculateRanks(pile);

        // temporarily add card to pile to simulate
        pile.getCardList().add(card);
        int[] after = calculator.calculateRanks(pile);
        pile.getCardList().remove(card);

        return Math.abs(after[attributeIndex] - before[attributeIndex]);
    }

    // for minimal play we just need the rank effect, accounting for doubling
    private int getMinimalEffect(Card card, Hand pile) {
        int rank = ((Rank) card.getRank()).getScoreValue();
        boolean doubled = !pile.isEmpty() &&
                ((Rank) pile.getCardList().get(pile.getNumberOfCards() - 1).getRank()).getScoreValue() == rank;
        return doubled ? rank * 2 : rank;
    }

    private boolean isBetterMinimal(int effect, int priority, int bestEffect, int bestPriority) {
        if (effect < bestEffect) return true;
        if (effect == bestEffect && priority < bestPriority) return true;
        return false;
    }

    private int getOpponentPileIndex() {
        return team.getTeamPile() == Pile.NORTH ? Pile.SOUTH.ordinal() : Pile.NORTH.ordinal();
    }
}