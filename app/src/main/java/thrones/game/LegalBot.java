package thrones.game;

import ch.aplu.jcardgame.*;
import java.util.*;

public class LegalBot extends BotPlayer {
    private final List<BotStrategy> considerations;

    public LegalBot(int playerIndex, List<BotStrategy> considerations) {
        super(playerIndex);
        this.considerations = considerations;
    }

    @Override
    protected CardPileSelection playTurn(Hand hand) {
        List<Card> effectCards = getCardsByType(hand, false);

        if (effectCards.isEmpty()) {
            return new CardPileSelection(); // pass
        }

        Card card = effectCards.get(random.nextInt(effectCards.size()));
        int pileIndex = pickRandomPile();

        Optional<Card> decision = decideFromCandidate(card, pileIndex);

        if (decision.isPresent()) {
            return new CardPileSelection(decision, pileIndex);
        }

        return new CardPileSelection(); // pass
    }
    
    public Optional<Card> decideFromCandidate(Card card, int pileIndex) {
        if (card == null) {
            return Optional.empty();
        }

        // Mandatory legal rule: diamond directly on heart is illegal, so pass
        if (isMagicOnCharacter(card, piles[pileIndex])) {
            return Optional.empty();
        }

        boolean teamPile = isTeamPile(pileIndex);

        for (BotStrategy consideration : considerations) {
            if (consideration.appliesTo(card, teamPile)) {
                if (consideration.shouldPlay()) {
                    return Optional.of(card);
                } else {
                    return Optional.empty();
                }
            }
        }

        // No configured consideration matched, so pass
        return Optional.empty();
    }

    public static List<BotStrategy> parseConsiderations(String inputStr){
        List<BotStrategy> considerations = new ArrayList<>();

        //no considerations to parse
        if(inputStr == null || inputStr.isEmpty()){
            return considerations;
        }

        for(String code: inputStr.split(",")){
            switch(code.trim().toLowerCase()){
                case "oa": considerations.add(new OA()); break;
                case "od": considerations.add(new OD()); break;
                case "om": considerations.add(new OM()); break;
                case "ta": considerations.add(new TA()); break;
                case "td": considerations.add(new TD()); break;
                case "tm": considerations.add(new TM()); break;
            }
        }
        return considerations;
    }
}