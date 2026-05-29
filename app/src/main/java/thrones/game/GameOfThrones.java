package thrones.game;

// Oh_Heaven.java

import ch.aplu.jcardgame.*;
import ch.aplu.jgamegrid.*;
import thrones.game.utility.Logger;

import java.awt.Color;
import java.awt.Font;
import java.util.*;
import java.util.stream.Collectors;

@SuppressWarnings("serial")
public class GameOfThrones extends CardGame implements GameUI {

    /*
    Canonical String representations of Suit, Rank, Card, and Hand
    */
    String canonical(Suit s) { return s.toString().substring(0, 1); }

    String canonical(Rank r) {
        switch (r) {
            case ACE: case KING: case QUEEN: case JACK: case TEN:
                return r.toString().substring(0, 1);
            default:
                return String.valueOf(r.getShortHandValue());
        }
    }

    String canonical(Card c) { return canonical((Rank) c.getRank()) + canonical((Suit) c.getSuit()); }

    String canonical(Hand h) {
        return "[" + h.getCardList().stream().map(this::canonical).collect(Collectors.joining(",")) + "]";
    }

    static Random random = new Random(30006);

    private boolean isAuto = false;
    public final int nbPlayers = 4;
    private final int nbHeartCardsPerPlayer = 3;
    private final int nbEffectCardsPerPlayer = 9;
    public final int nbPlays = 2;
    public final int nbRounds = 3;
    private Deck deck = new Deck(Suit.values(), Rank.values(), "cover");
    private final Location[] handLocations = {
            new Location(350, 625),
            new Location(75, 350),
            new Location(350, 75),
            new Location(625, 350)
    };

    private final Location[] scoreLocations = {
            new Location(575, 675),
            new Location(25, 575),
            new Location(25, 25),
            new Location(575, 125)
    };
    private final Location[] pileLocations = {
            new Location(350, 280),
            new Location(350, 430)
    };
    private final Location[] pileStatusLocations = {
            new Location(300, 200),
            new Location(300, 520)
    };

    // move to playerType
    private enum PlayerType {
        HUMAN,
        RANDOM,
        LEGAL,
        SMART;

        public static PlayerType fromStringToPlayerType(String playerTypeStr) {
            if (playerTypeStr == null || playerTypeStr.trim().isEmpty()) {
                return null; // Invalid input
            }

            try {
                // Case-insensitive conversion
                return PlayerType.valueOf(playerTypeStr.trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                // No matching enum constant
                return null;
            }
        }
    }

    private final Actor[] pileTextActors = { null, null };
    private final Actor[] scoreActors = {null, null, null, null};
    private final int watchingTime = 5000;
    private Hand[] hands;
    private Hand[] piles;

    private int nextStartingPlayer = random.nextInt(nbPlayers);

    private int[] scores = new int[nbPlayers];
    private Logger logger = new Logger();

    Font bigFont = new Font("Arial", Font.BOLD, 36);
    Font smallFont = new Font("Arial", Font.PLAIN, 10);
    //PlayerType[] playerTypes = { PlayerType.HUMAN, PlayerType.HUMAN,  PlayerType.HUMAN, PlayerType.HUMAN };
    //use player class instead
    private Player[] players = new Player[4];
    private int currentPlay = 0;
    private List<Integer> firstPlayers = new ArrayList<>();
    private int NUMBER_OF_PLAYS = 2;
    private List<List<List<String>>> playerAutoMovements = new ArrayList<>();
    private List<Integer> playerMovementIndexes = new ArrayList<>();
    private List<List<List<String>>> initialCardStrings = new ArrayList<>();
    private List<List<List<String>>> initialHeartStrings = new ArrayList<>();

    // new shit we added
    private PileRankCalculator pileRankCalculator = new PileRankCalculator();
    private ScoreCalculator scoreCalculator = new ScoreCalculator();
    private Team northTeam;
    private Team southTeam;
    private List<Integer> usedStartingPlayers = new ArrayList<>();
    //end of new additions


    private List<String> cardListFromKey(Properties properties, String key) {
        String initialCardString = properties.getProperty(key);
        if (initialCardString != null && !initialCardString.isEmpty()) {
            return Arrays.asList(initialCardString.split(","));
        }
        return null;
    }

    /**
     * Initialise object
     */
    private void initWithProperties(Properties properties) {
        isAuto = Boolean.parseBoolean(properties.getProperty("isAuto"));
        for(int i=0; i<nbPlayers; i++){
            String playerStr = properties.getProperty("players." + i);
            String typeStr;
            String considerationsStr = null;

            if (playerStr != null && playerStr.contains("-")) {
                String[] parts = playerStr.split("-", 2);
                typeStr = parts[0];
                considerationsStr = parts[1];
            } else {
                typeStr = playerStr;
            }

            PlayerType type = PlayerType.fromStringToPlayerType(typeStr);

            switch(type){
                case HUMAN:
                    players[i] = new HumanPlayer(i, this);
                    break;
                case RANDOM:
                    players[i] = new LegalBot(i, new ArrayList<>());
                    break;
                case LEGAL:
                    List<BotStrategy> considerations = parseConsiderations(considerationsStr);
                    players[i] = new LegalBot(i, considerations);
                    break;
                case SMART:
                    players[i] = new SmartBot(i);
                    break;
            }
            playerMovementIndexes.add(0);
        }

        for (int i = 0; i < NUMBER_OF_PLAYS; i++) {
            String firstPlayerString = properties.getProperty("plays." + i + ".firstPlayer");
            if (firstPlayerString != null && !firstPlayerString.isEmpty()) {
                firstPlayers.add(Integer.parseInt(firstPlayerString));
            } else {
                firstPlayers.add(-1);
            }
        }

        for (int i = 0; i < NUMBER_OF_PLAYS; i++) {
            initialCardStrings.add(new ArrayList<>());
            playerAutoMovements.add(new ArrayList<>());
            initialHeartStrings.add(new ArrayList<>());
            for (int j = 0; j < nbPlayers; j++) {
                String initialCardKey = "plays." + i + ".players." + j + ".initialCards";
                List<String> initialStrings = cardListFromKey(properties, initialCardKey);
                initialCardStrings.get(i).add(new ArrayList<>());
                if (initialStrings != null) {
                    initialCardStrings.get(i).get(j).addAll(initialStrings);
                }

                String movementCardKey = "plays." + i + ".players." + j + ".cardsPlayed";
                List<String> movementStrings = cardListFromKey(properties, movementCardKey);
                playerAutoMovements.get(i).add(new ArrayList<>());
                if (movementStrings != null) {
                    playerAutoMovements.get(i).get(j).addAll(movementStrings);
                }

                String heartCardKey = "plays." + i + ".players." + j + ".initialHearts";
                List<String> heartStrings = cardListFromKey(properties, heartCardKey);
                initialHeartStrings.get(i).add(new ArrayList<>());
                if (heartStrings != null) {
                    initialHeartStrings.get(i).get(j).addAll(heartStrings);
                }
            }
        }
    }

    public GameOfThrones(Properties properties) {
        super(700, 700, 30);
        initWithProperties(properties);
        setSimulationPeriod(100);
        int version = 1;
        setTitle("Game of Thrones (V" + version + ") Constructed for UofM SWEN30006 with JGameGrid (www.aplu.ch)");
        setStatusText("Initializing...");
        initScore();

        setupGame();
    }

    public String runApp() {
        while(currentPlay < nbPlays) {
            executeAPlay();
            updateScores();

        }

        String text;
        if (northTeam.getScore() > southTeam.getScore()) {
            text = "Players 0 and 2 won.";
        } else if (northTeam.getScore() == southTeam.getScore()) {
            text = "All players drew.";
        } else {
            text = "Players 1 and 3 won.";
        }
        System.out.println("Result: " + text);
        setStatusText(text);

        refresh();
        return logger.getAllLog();
    }

    private void sortHand(Hand hand) {
        List<Card> cards = hand.getCardList();
        Comparator<Card> cardComparator = (o1, o2) -> {
            Suit suit1 = (Suit) o1.getSuit();
            Suit suit2 = (Suit) o2.getSuit();
            Rank rank1 = (Rank) o1.getRank();
            Rank rank2 = (Rank) o2.getRank();

            if (suit1.ordinal() - suit2.ordinal() != 0) {
                return suit1.ordinal() - suit2.ordinal();
            }

            return rank1.getShortHandValue() - rank2.getShortHandValue();
        };

        cards.sort(cardComparator);
    }

    // return random Card from Hand
    public static Card randomCard(Hand hand) {
        assert !hand.isEmpty() : " random card from empty hand.";
        int x = random.nextInt(hand.getNumberOfCards());
        return hand.get(x);
    }


    private Rank getRankFromString(String cardName) {
        String rankString = cardName.substring(0, cardName.length() - 1);
        Integer rankValue = Integer.parseInt(rankString);

        for (Rank rank : Rank.values()) {
            if (rank.getShortHandValue() == rankValue) {
                return rank;
            }
        }

        return Rank.ACE;
    }

    private Suit getSuitFromString(String cardName) {
        String suitString = cardName.substring(cardName.length() - 1, cardName.length());

        for (Suit suit : Suit.values()) {
            if (suit.getSuitShortHand().equals(suitString)) {
                return suit;
            }
        }
        return Suit.CLUBS;
    }

    private Card getCardFromList(List<Card> cards, String cardName) {
        Rank existingRank = getRankFromString(cardName);
        Suit existingSuit = getSuitFromString(cardName);
        for (Card card : cards) {
            Suit suit = (Suit) card.getSuit();
            Rank rank = (Rank) card.getRank();
            if (suit.getSuitShortHand().equals(existingSuit.getSuitShortHand())
                    && rank.getShortHandValue() == existingRank.getShortHandValue()) {
                return card;
            }
        }

        return null;
    }

    private void dealingOutHeartCards(Hand[] hands, Hand pack) {
        List<Card> heartCards = pack.getCardsWithSuit(Suit.HEARTS);
        for (int i = 0; i < nbPlayers; i++) {
            int remainingHeartCards = nbHeartCardsPerPlayer;
            if (isAuto) {
                if (!initialHeartStrings.get(currentPlay).get(i).isEmpty()) {
                    List<String> playerHeartStrings = initialHeartStrings.get(currentPlay).get(i);
                    for (String heartString : playerHeartStrings) {
                        Card card = getCardFromList(heartCards, heartString);
                        assert card != null;
                        card.removeFromHand(false);
                        hands[i].insert(card, false);
                        remainingHeartCards--;
                    }
                }
            }

            for (int j = 0; j < remainingHeartCards; j++) {
                int x = random.nextInt(heartCards.size());
                Card randomCard = heartCards.get(x);
                randomCard.removeFromHand(false);
                hands[i].insert(randomCard, false);
            }
        }
    }

    private void dealingOutEffectCards(Hand[] hands, Hand pack) {
        for (int i = 0; i < nbPlayers; i++) {
            int remainingEffectCards = nbEffectCardsPerPlayer;
            if (isAuto) {
                if (!initialCardStrings.get(currentPlay).get(i).isEmpty()) {
                    List<String> playerEffectStrings = initialCardStrings.get(currentPlay).get(i);
                    for (String effectString : playerEffectStrings) {
                        Card card = getCardFromList(pack.getCardList(), effectString);
                        assert card != null;
                        card.removeFromHand(false);
                        hands[i].insert(card, false);
                        remainingEffectCards--;
                    }
                }
            }
            for (int j = 0; j < remainingEffectCards; j++) {
                assert !pack.isEmpty() : " Pack has prematurely run out of cards.";
                Card dealt = randomCard(pack);
                dealt.removeFromHand(false);
                hands[i].insert(dealt, false);
            }
        }
    }

    private void dealingOut(Hand[] hands) {
        Hand pack = deck.toHand(false);
        assert pack.getNumberOfCards() == 52 : " Starting pack is not 52 cards.";
        // Remove 4 Aces
        List<Card> aceCards = pack.getCardsWithRank(Rank.ACE);
        for (Card card : aceCards) {
            card.removeFromHand(false);
        }
        assert pack.getNumberOfCards() == 48 : " Pack without aces is not 48 cards.";
        // Give each player 3 heart cards
        dealingOutHeartCards(hands, pack);

        assert pack.getNumberOfCards() == 36 : " Pack without aces and hearts is not 36 cards.";
        // Give each player 9 of the remaining cards
        dealingOutEffectCards(hands, pack);

        for (int j = 0; j < nbPlayers; j++) {
            sortHand(hands[j]);
            logger.logPlayerCards(hands[j], j);
            assert hands[j].getNumberOfCards() == 12 : " Hand does not have twelve cards.";
        }
    }

    private void initScore() {
        for (int i = 0; i < nbPlayers; i++) {
             scores[i] = 0;
            String text = "P" + i + "-0";
            scoreActors[i] = new TextActor(text, Color.WHITE, bgColor, bigFont);
            addActor(scoreActors[i], scoreLocations[i]);
        }

        String text = "Attack: 0 - Defence: 0";
        for (int i = 0; i < pileTextActors.length; i++) {
            pileTextActors[i] = new TextActor(text, Color.WHITE, bgColor, smallFont);
            addActor(pileTextActors[i], pileStatusLocations[i]);
        }
    }

    private void updateScore(int player) {
        removeActor(scoreActors[player]);
        String text = "P" + player + "-" + scores[player];
        scoreActors[player] = new TextActor(text, Color.WHITE, bgColor, bigFont);
        addActor(scoreActors[player], scoreLocations[player]);
    }

    private void updateScores() {
        for (int i = 0; i < nbPlayers; i++) {
            updateScore(i);
        }
    }

    private Optional<Card> selected;
    private final int NON_SELECTION_VALUE = -1;
    private int selectedPileIndex = NON_SELECTION_VALUE;
    private final int UNDEFINED_INDEX = -1;
    public static final int ATTACK_RANK_INDEX = 0;
    public static final int DEFENCE_RANK_INDEX = 1;

    private void setupGame() {
        hands = new Hand[nbPlayers];
        for (int i = 0; i < nbPlayers; i++) {
            hands[i] = new Hand(deck);
        }
        dealingOut(hands);

        for (int i = 0; i < nbPlayers; i++) {
            hands[i].sort(Hand.SortType.SUITPRIORITY, true);
            System.out.println("hands[" + i + "]: " + canonical(hands[i]));
        }

        for (final Hand currentHand : hands) {
            // Set up human player for interaction
            currentHand.addCardListener(new CardAdapter() {
                public void leftDoubleClicked(Card card) {
                    selected = Optional.of(card);
                    currentHand.setTouchEnabled(false);
                }
                public void rightClicked(Card card) {
                    selected = Optional.empty(); // Don't care which card we right-clicked for player to pass
                    currentHand.setTouchEnabled(false);
                }
            });
        }
        // graphics
        RowLayout[] layouts = new RowLayout[nbPlayers];
        for (int i = 0; i < nbPlayers; i++) {
            int handWidth = 400;
            layouts[i] = new RowLayout(handLocations[i], handWidth);
            layouts[i].setRotationAngle(90 * i);
            hands[i].setView(this, layouts[i]);
            hands[i].draw();
        }
        // End graphics

        //NEW** create teams
        northTeam = new Team(0, 2, Pile.NORTH);
        southTeam = new Team(1,3, Pile.SOUTH);

        for(Player player: players){
            if(player instanceof BotPlayer){
                BotPlayer bot = (BotPlayer) player;
                bot.setTeam(northTeam.containsPlayer(bot.getPlayerIndex()) ? northTeam : southTeam);
            }
        }
    }

    private void resetIndexes() {
        for (int i = 0; i < playerMovementIndexes.size(); i++) {
            playerMovementIndexes.set(i, 0);
        }
    }

    private void resetPile() {
        if (piles != null) {
            for (Hand pile : piles) {
                pile.removeAll(true);
            }
        }
        piles = new Hand[2];
        for (int i = 0; i < 2; i++) {
            piles[i] = new Hand(deck);
            int pileWidth = 40;
            piles[i].setView(this, new RowLayout(pileLocations[i], 8 * pileWidth));
            piles[i].draw();
            final Hand currentPile = piles[i];
            final int pileIndex = i;
            piles[i].addCardListener(new CardAdapter() {
                public void leftClicked(Card card) {
                    selectedPileIndex = pileIndex;
                    currentPile.setTouchEnabled(false);
                }
            });
        }

        updatePileRanks();
        for(Player player: players){
            if(player instanceof BotPlayer){
                ((BotPlayer) player).setPiles(piles);
            }
        }
    }

    private int[] calculatePileRanks(int pileIndex) {
        return pileRankCalculator.calculateRanks(piles[pileIndex]);
    }

    private void updatePileRankState(int pileIndex, int attackRank, int defenceRank) {
        TextActor currentPile = (TextActor) pileTextActors[pileIndex];
        removeActor(currentPile);
        String text = "Attack: " + attackRank + " - Defence: " + defenceRank;
        pileTextActors[pileIndex] = new TextActor(text, Color.WHITE, bgColor, smallFont);
        addActor(pileTextActors[pileIndex], pileStatusLocations[pileIndex]);
    }

    private void updatePileRanks() {
        for (int j = 0; j < piles.length; j++) {
            int[] ranks = calculatePileRanks(j);
            updatePileRankState(j, ranks[ATTACK_RANK_INDEX], ranks[DEFENCE_RANK_INDEX]);
        }
    }

    private int getPlayerIndex(int index) {
        return index % nbPlayers;
    }

    private void playHeartForCharacters() {
        nextStartingPlayer = -1;
        if (isAuto) {
            if (firstPlayers.size() >= currentPlay) {
                nextStartingPlayer = firstPlayers.get(currentPlay);
            }
        }

        if (nextStartingPlayer < 0) {
            List<Integer> candidates = new ArrayList<>();
            for (int i = 0; i < nbPlayers; i++) {
                if (!usedStartingPlayers.contains(i) &&
                        hands[i].getNumberOfCardsWithSuit(Suit.HEARTS) > 0) {
                    candidates.add(i);
                }
            }
            nextStartingPlayer = candidates.get(random.nextInt(candidates.size()));
        }
        usedStartingPlayers.add(nextStartingPlayer);

        assert hands[nextStartingPlayer].getNumberOfCardsWithSuit(Suit.HEARTS) != 0 : " Starting player has no hearts.";

        int firstPileUsed = -1; // FIX: track which pile the first player used

        for (int i = 0; i < 2; i++) {
            int pileIndex = 0;
            selected = Optional.empty();

            int playerIndex = getPlayerIndex(nextStartingPlayer + i);
            setStatusText("Player " + playerIndex + " select a Heart card to play");
            if (isAuto) {
                if (playerAutoMovements.size() > currentPlay) {
                    List<List<String>> playersCards = playerAutoMovements.get(currentPlay);
                    if (playersCards.size() > playerIndex) {
                        List<String> movementStrings = playersCards.get(playerIndex);
                        Hand currentHand = hands[playerIndex];
                        int playerMovementIndex = playerMovementIndexes.get(playerIndex);
                        if (movementStrings.size() > playerMovementIndex) {
                            String movementString = movementStrings.get(playerMovementIndex);
                            String[] components = movementString.split("-");
                            String cardString = components[0];
                            pileIndex = Integer.parseInt(components[1]);
                            selected = Optional.ofNullable(getCardFromList(currentHand.getCardList(), cardString));
                            playerMovementIndexes.set(playerIndex, playerMovementIndex + 1);
                        }
                    }
                }
            }

            if (selected.isEmpty()) {
                // FIX: second player takes whichever pile the first player did NOT use
                if (i == 0) {
                    pileIndex = i % 2;
                } else {
                    pileIndex = (firstPileUsed == 0) ? 1 : 0;
                }
                selected = players[playerIndex].selectCard(hands[playerIndex], true);
            }

            // FIX: record which pile the first player used
            if (i == 0) {
                firstPileUsed = pileIndex;
            }

            assert selected.isPresent() : " Pass returned on selection of character.";
            selected.get().setVerso(false);
            selected.get().transfer(piles[pileIndex], true);
            logger.logPlayerMovement(nextStartingPlayer + i, selected.get(), pileIndex);
            updatePileRanks();
        }
    }

    private void playTurns() {
        int remainingTurns = nbPlayers * nbRounds - 2;
        int nextPlayer = (nextStartingPlayer + 2) % nbPlayers;

        while (remainingTurns > 0) {
            boolean autoInstructionHandled = false;
            selected = Optional.empty();

            if (isAuto) {
                List<List<String>> playersCards = playerAutoMovements.get(currentPlay);

                if (playersCards.size() > nextPlayer) {
                    List<String> movementStrings = playersCards.get(nextPlayer);
                    Hand currentHand = hands[nextPlayer];
                    int playerMovementIndex = playerMovementIndexes.get(nextPlayer);

                    if (movementStrings.size() > playerMovementIndex) {
                        String movementString = movementStrings.get(playerMovementIndex);
                        String[] components = movementString.split("-");
                        String cardString = components[0];
                        int candidatePileIndex = Integer.parseInt(components[1]);

                        Card candidateCard = getCardFromList(currentHand.getCardList(), cardString);

                        playerMovementIndexes.set(nextPlayer, playerMovementIndex + 1);

                        if (players[nextPlayer] instanceof LegalBot) {
                            LegalBot legalBot = (LegalBot) players[nextPlayer];

                            selected = legalBot.decideFromCandidate(candidateCard, candidatePileIndex);

                            if (selected.isPresent()) {
                                selectedPileIndex = candidatePileIndex;
                                setStatusText("Selected: " + canonical(selected.get()) + ". Player"
                                        + nextPlayer + " select a pile " + selectedPileIndex + " to play the card.");
                            } else {
                                setStatusText("Pass.");
                            }

                            // Important: even if selected is empty, the legal bot has made a valid pass decision
                            autoInstructionHandled = true;

                        } else {
                            selected = Optional.ofNullable(candidateCard);

                            if (selected.isPresent()) {
                                selectedPileIndex = candidatePileIndex;
                                setStatusText("Selected: " + canonical(selected.get()) + ". Player" + nextPlayer
                                        + " select a pile " + selectedPileIndex + " to play the card.");
                                autoInstructionHandled = true;
                            }
                        }
                    }
                }
            }

            if (!autoInstructionHandled) {
                nextPlayer = getPlayerIndex(nextPlayer);
                setStatusText("Player" + nextPlayer + " select a non-Heart card to play.");

                selected = players[nextPlayer].selectCard(hands[nextPlayer], false);

                if (selected.isPresent()) {
                    setStatusText("Selected: " + canonical(selected.get()) + ". Player"
                            + nextPlayer + " select a pile to play the card.");
                    selectedPileIndex = players[nextPlayer].selectPile(piles);
                } else {
                    System.out.println(". Player" + nextPlayer + "Pass.");
                    setStatusText("Pass.");
                }
            }

            if (selected.isPresent()) {
                selected.get().setVerso(false);
                selected.get().transfer(piles[selectedPileIndex], true);
                updatePileRanks();
                logger.logPlayerMovement(nextPlayer, selected.get(), selectedPileIndex);
            }

            nextPlayer = (nextPlayer + 1) % nbPlayers;
            remainingTurns--;
        }
    }

    //NEW*** reconfigured to use team and scorecalulator classes
    private void updateScoreForPlayers(int[] pileNorthRanks, int[] pileSouthRanks) {
        System.out.println("pile north: " + canonical(piles[Pile.NORTH.ordinal()]));
        System.out.println("pile north is " + "Attack: " + pileNorthRanks[ATTACK_RANK_INDEX] + " - Defence: " + pileNorthRanks[DEFENCE_RANK_INDEX]);
        System.out.println("pile south: " + canonical(piles[Pile.SOUTH.ordinal()]));
        System.out.println("pile south is " + "Attack: " + pileSouthRanks[ATTACK_RANK_INDEX] + " - Defence: " + pileSouthRanks[DEFENCE_RANK_INDEX]);

        //calculate scores
        Map<Team, Integer> results = scoreCalculator.calculateScores(northTeam, southTeam, piles, pileNorthRanks, pileSouthRanks);

        //award scores to teams
        for(Map.Entry<Team, Integer> entry: results.entrySet()){
            entry.getKey().addScore(entry.getValue());
        }

        //sync team scores back to player by player for the display ui
        //for north players
        for(int idx: northTeam.getPlayerIndices()){
            scores[idx] = northTeam.getScore();
        }
        //for south players
        for(int idx: southTeam.getPlayerIndices()){
            scores[idx] = southTeam.getScore();
        }

        String character0Result = pileNorthRanks[ATTACK_RANK_INDEX] > pileSouthRanks[DEFENCE_RANK_INDEX]
                ? "Character 0 attack on character 1 succeeded."
                : "Character 0 attack on character 1 failed.";

        String character1Result = pileSouthRanks[ATTACK_RANK_INDEX] > pileNorthRanks[DEFENCE_RANK_INDEX]
                ? "Character 1 attack on character 0 succeeded."
                : "Character 1 attack on character 0 failed.";

        updateScores();
        System.out.println(character0Result);
        System.out.println(character1Result);
        setStatusText(character0Result + " " + character1Result);
    }

    private void executeAPlay() {
        resetPile();
        resetIndexes();

        // FIX Bug 5: reset SmartBot state so justPassed doesn't carry over between plays
        for (Player player : players) {
            if (player instanceof SmartBot) {
                ((SmartBot) player).resetForNewPlay();
            }
        }

        playHeartForCharacters();
        playTurns();

        updatePileRanks();
        for (int i = 0; i < piles.length; i++) {
            logger.logPileCards(piles[i], Pile.values()[i]);
        }

        int[] pileNorthRanks = calculatePileRanks(Pile.NORTH.ordinal());
        int[] pileSouthRanks = calculatePileRanks(Pile.SOUTH.ordinal());
        updateScoreForPlayers(pileNorthRanks, pileSouthRanks);
        logger.logScores(pileNorthRanks, pileSouthRanks, scores);

        nextStartingPlayer += 1;
        currentPlay++;
        delay(watchingTime);
    }

    private int getWatchingTime() {
        if (isAuto) {
            return 100;
        } else {
            return 500;
        }
    }

    //new stuff we added-implement gameUI interace
    @Override
    public Optional<Card> waitForCardSelection(int playerIndex, boolean isCharacter){
        if(hands[playerIndex].isEmpty()){
            return Optional.empty();
        }

        //initial setup
        selected = null;
        hands[playerIndex].setTouchEnabled(true);

        do{
            if(selected == null){
                //wait
                delay(100);
                continue;
            }

            Suit suit = selected.isPresent()? (Suit) selected.get().getSuit(): null;
            //if is character selection round and selected a heart card OR
            //regular round and selected null(passed) or an effect card
            if((isCharacter && suit != null && suit.isCharacter()) ||
                    !isCharacter && (suit == null || !suit.isCharacter())){
                //valid selection exit loop
                break;
            }else{
                //invalid selection, clear and rest
                selected = null;
                hands[playerIndex].setTouchEnabled(true);
            }
            delay(100);
        }
        while(true);
        return selected;
    }

    public int waitForPileSelection(){
        selectedPileIndex = NON_SELECTION_VALUE;
        for(Hand pile: piles){
            pile.setTouchEnabled(true);
        }
        //wait for a selection
        while(selectedPileIndex == NON_SELECTION_VALUE){
            delay(100);
        }
        //got a selection
        for(Hand pile: piles){
            pile.setTouchEnabled(false);
        }

        return selectedPileIndex;
    }

    private List<BotStrategy> parseConsiderations(String inputStr){
        List<BotStrategy> considerations = new ArrayList<>();

        //no considerations to parse
        if(inputStr == null || inputStr.isEmpty()){
            return considerations;
        }

        for(String code: inputStr.split(",")){
            switch(code.trim()){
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
