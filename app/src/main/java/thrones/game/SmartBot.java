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

    // Called at the start of each new play phase to reset state
    @Override
    public void reset(){
        justPassed = false;
    };


    @Override
    protected CardPileSelection selectCharacterCard(Hand hand) {
        List<Card> hearts = getCardsByType(hand, true);
        if (hearts.isEmpty()) return new CardPileSelection();

        // FIX Bug 3: use getShortHandValue() so J(11), Q(12), K(13) are treated as
        // distinct ranks, not all grouped as 10 via getScoreValue()
        Map<Integer, Integer> rankFrequency = new HashMap<>();
        for (Card card : hand.getCardList()) {
            int rankValue = ((Rank) card.getRank()).getShortHandValue();
            rankFrequency.put(rankValue, rankFrequency.getOrDefault(rankValue, 0) + 1);
        }

        Card best = null;
        for (Card card : hearts) {
            if (best == null) { best = card; continue; }

            // FIX Bug 3: use getShortHandValue() for consistent rank identity
            int cardFreq  = rankFrequency.getOrDefault(((Rank) card.getRank()).getShortHandValue(), 0);
            int bestFreq  = rankFrequency.getOrDefault(((Rank) best.getRank()).getShortHandValue(), 0);
            int cardScore = ((Rank) card.getRank()).getScoreValue();
            int bestScore = ((Rank) best.getRank()).getScoreValue();

            if (cardFreq > bestFreq) { best = card; continue; }
            // On tie in frequency: pick higher rank by scoreValue (10 for all picture cards)
            // On tie in scoreValue (i.e. two picture cards): keep existing best (random among tied)
            if (cardFreq == bestFreq && cardScore > bestScore) { best = card; }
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
        CardPileSelection bestPlay = new CardPileSelection();
        boolean bestIsOpponentDefence = false;

        for (Card card : effectCards) {
            Suit suit = (Suit) card.getSuit();

            // FIX Bug 1: clubs on own pile are always legal — no isMagicOnCharacter guard needed
            if (suit == Suit.CLUBS) {
                int pileIndex = team.getTeamPile().ordinal();
                int effect = simulateEffect(card, piles[pileIndex], GameOfThrones.ATTACK_RANK_INDEX);
                if (effect > bestEffect || (effect == bestEffect && !bestIsOpponentDefence)) {
                    bestEffect = effect;
                    bestPlay = new CardPileSelection(Optional.of(card), pileIndex);
                    bestIsOpponentDefence = false;
                }
            }

            // Diamonds: only guard against playing on top of a heart (diamond-on-heart is illegal)
            if (suit == Suit.DIAMONDS) {
                int pileIndex = getOpponentPileIndex();
                if (!isMagicOnCharacter(card, piles[pileIndex])) {
                    int effect = simulateEffect(card, piles[pileIndex], GameOfThrones.DEFENCE_RANK_INDEX);
                    if (effect > 0 && (effect > bestEffect || (effect == bestEffect && !bestIsOpponentDefence))) {
                        bestEffect = effect;
                        bestPlay = new CardPileSelection(Optional.of(card), pileIndex);
                        bestIsOpponentDefence = true;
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
        CardPileSelection bestPlay = new CardPileSelection();
        boolean bestIsOpponentAttack = false;

        for (Card card : effectCards) {
            Suit suit = (Suit) card.getSuit();

            // FIX Bug 1: spades on own pile are always legal — no isMagicOnCharacter guard needed
            if (suit == Suit.SPADES) {
                int pileIndex = team.getTeamPile().ordinal();
                int effect = simulateEffect(card, piles[pileIndex], GameOfThrones.DEFENCE_RANK_INDEX);
                if (effect > bestEffect || (effect == bestEffect && !bestIsOpponentAttack)) {
                    bestEffect = effect;
                    bestPlay = new CardPileSelection(Optional.of(card), pileIndex);
                    bestIsOpponentAttack = false;
                }
            }

            // Diamonds: only guard against playing on top of a heart (diamond-on-heart is illegal)
            if (suit == Suit.DIAMONDS) {
                int pileIndex = getOpponentPileIndex();
                if (!isMagicOnCharacter(card, piles[pileIndex])) {
                    int effect = simulateEffect(card, piles[pileIndex], GameOfThrones.ATTACK_RANK_INDEX);
                    if (effect > 0 && (effect > bestEffect || (effect == bestEffect && !bestIsOpponentAttack))) {
                        bestEffect = effect;
                        bestPlay = new CardPileSelection(Optional.of(card), pileIndex);
                        bestIsOpponentAttack = true;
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
        CardPileSelection bestPlay = new CardPileSelection();
        int bestPriority = Integer.MAX_VALUE;

        for (Card card : effectCards) {
            Suit suit = (Suit) card.getSuit();

            // FIX Bug 2: diamonds still need the heart guard; clubs and spades do not
            if (suit == Suit.DIAMONDS) {
                int pileIndex = getOpponentPileIndex();
                if (!isMagicOnCharacter(card, piles[pileIndex])) {
                    int effect = getMinimalEffect(card, piles[pileIndex]);
                    int priority = 0;
                    if (isBetterMinimal(effect, priority, smallestEffect, bestPriority)) {
                        smallestEffect = effect;
                        bestPriority = priority;
                        bestPlay = new CardPileSelection(Optional.of(card), pileIndex);
                    }
                }
            }

            // FIX Bug 2: no isMagicOnCharacter check for clubs
            if (suit == Suit.CLUBS) {
                int pileIndex = team.getTeamPile().ordinal();
                int effect = getMinimalEffect(card, piles[pileIndex]);
                int priority = 1;
                if (isBetterMinimal(effect, priority, smallestEffect, bestPriority)) {
                    smallestEffect = effect;
                    bestPriority = priority;
                    bestPlay = new CardPileSelection(Optional.of(card), pileIndex);
                }
            }

            // FIX Bug 2: no isMagicOnCharacter check for spades
            if (suit == Suit.SPADES) {
                int pileIndex = team.getTeamPile().ordinal();
                int effect = getMinimalEffect(card, piles[pileIndex]);
                int priority = 2;
                if (isBetterMinimal(effect, priority, smallestEffect, bestPriority)) {
                    smallestEffect = effect;
                    bestPriority = priority;
                    bestPlay = new CardPileSelection(Optional.of(card), pileIndex);
                }
            }
        }

        return bestPlay;
    }

    private int simulateEffect(Card card, Hand pile, int attributeIndex) {
        int[] before = calculator.calculateRanks(pile);
        pile.getCardList().add(card);
        int[] after = calculator.calculateRanks(pile);
        pile.getCardList().remove(card);
        return Math.abs(after[attributeIndex] - before[attributeIndex]);
    }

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