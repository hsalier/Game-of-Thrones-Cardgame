package thrones.game;

import ch.aplu.jcardgame.*;
import java.util.*;

public abstract class BotPlayer extends Player {
    protected static Random random = GameOfThrones.random;
    protected Team team;
    protected Hand[] piles;
    private int cachedPileIndex = -1;


    //constructor
    public BotPlayer(int playerIndex){
        super(playerIndex);
    }

    //team setter so the bot player knwos which team it's on
    public void setTeam(Team team){
        this.team = team;
    }

    //pile setter so bot can check if magic carrd is on the heart card
    public void setPiles(Hand[] piles){
        this.piles = piles;
    }

    @Override
    public Optional<Card> selectCard(Hand hand, boolean isCharacter){
        //no cards in hand
        if(hand.isEmpty()){
            return Optional.empty();
        }

        //play character/heart card first round
        if(isCharacter){
            CardPileSelection selection = selectCharacterCard(hand);
            cachedPileIndex = selection.getPileIndex();
            return selection.getCard();
        }

        //delegate to subclass through playTurn() method
        CardPileSelection selection = playTurn(hand);
        cachedPileIndex = selection.getPileIndex();
        return selection.getCard();
    }

    @Override
    public int selectPile(Hand[] piles){
        return cachedPileIndex;
    }

    //Randomly select a heart card in hand (smart bot overrides this)
    protected CardPileSelection selectCharacterCard(Hand hand) {
        List<Card> hearts = getCardsByType(hand, true);

        if (hearts.isEmpty()) {
            return new CardPileSelection();
        }

        Card card = hearts.get(random.nextInt(hearts.size()));
        return new CardPileSelection(Optional.of(card), team.getTeamPile().ordinal());
    }

    protected abstract CardPileSelection playTurn(Hand hand);

    //method to prevent diamond card being placed ontop of a heart card
    protected boolean isMagicOnCharacter(Card card, Hand pile){
        Suit suit = (Suit) card.getSuit();

        if(!suit.isMagic() || pile.isEmpty()){
            return false;
        }

        Suit topSuit = (Suit) pile.getCardList().get(pile.getNumberOfCards()-1).getSuit();
        return topSuit.isCharacter();
    }

    //get cards of heart type(character cards) from hand. returns a list of these cards
    protected List<Card> getCardsByType(Hand hand, boolean isCharacter){
        List<Card> result = new ArrayList<>();

        for(Card card: hand.getCardList()){
            if( ((Suit)card.getSuit()).isCharacter() == isCharacter ){
                result.add(card);
            }
        }

        return result;
    }

    //pick random pile for bot to place card
    protected int pickRandomPile(){
        return random.nextInt(2);
    }

    //if pile is opponenets or the teams pile
    protected boolean isTeamPile(int pileIndex){
        return pileIndex == team.getTeamPile().ordinal();
    }
}
