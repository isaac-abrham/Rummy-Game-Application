package rummy;

import ch.aplu.jcardgame.*;
import ch.aplu.jgamegrid.*;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public abstract class GameMode extends CardGame {
    protected int roundWinner = -1;
    static public final int seed = 30008;
    static final Random random = new Random(seed);
    protected final Properties properties;
    protected final StringBuilder logResult = new StringBuilder();
    protected final List<List<String>> playerAutoMovements = new ArrayList<>();

    protected final String version = "1.0";
    public final int nbPlayers = 2;
    public int nbStartCards = 13;
    protected final int handWidth = 400;
    protected final int pileWidth = 40;
    protected final int cardWidth = 40;
    protected int thinkingTime = 300;

    protected final Deck deck = new Deck(Suit.values(), Rank.values(), "cover");
    protected final Location[] handLocations = {
            new Location(350, 75),
            new Location(350, 625),
    };

    protected Hand pack;
    protected Hand discard;

    protected final GGButton rummyActor = new GGButton("sprites/rummy.gif", false);
    protected final Location rummyLocation = new Location(80, 650);
    protected final GGButton endTurnActor = new GGButton("sprites/end.gif", false);
    protected final Location endTurnLocation = new Location(80, 610);
    protected TextActor packNameActor;
    protected TextActor discardNameActor;

    protected final Location packLocation = new Location(75, 350);
    protected final Location discardLocation = new Location(625, 350);
    protected final Location packNameLocation = new Location(30, 280);
    protected final Location discardNameLocation = new Location(560, 280);

    protected final Location[] scoreLocations = {
            new Location(25, 25),
            new Location(575, 675),
    };

    protected final Location[] pileNameLocations = {
            new Location(25, 50),
            new Location(575, 625),
    };

    protected final TextActor[] scoreActors = {null, null};
    protected final TextActor[] pileNameActors = {null, null, null, null};

    Font bigFont = new Font("Arial", Font.BOLD, 36);
    Font smallFont = new Font("Arial", Font.BOLD, 18);

    protected final int COMPUTER_PLAYER_INDEX = 0;
    protected final int HUMAN_PLAYER_INDEX = 1;

    protected final Location playingLocation = new Location(350, 350);
    protected final Location textLocation = new Location(350, 450);
    protected int delayTime = 600;
    protected Hand[] hands;
    protected int currentRound = 0;

    public void setStatus(String string) {
        setStatusText(string);
    }

    protected int[] scores = new int[nbPlayers];

    protected int[] autoIndexHands = new int[nbPlayers];
    protected boolean isAuto = false;
    protected Hand playingArea;

    protected Card selected;
    protected Card drawnCard;
    protected boolean isEndingTurn = false;

    protected void initScore() {
        for (int i = 0; i < nbPlayers; i++) {
            scores[i] = 0;
            String text = "[P" + i + ": " + scores[i] + "]";
            scoreActors[i] = new TextActor(text, Color.WHITE, bgColor, bigFont);
            addActor(scoreActors[i], scoreLocations[i]);
        }

        pileNameActors[0] = new TextActor("Computer", Color.WHITE, bgColor, smallFont);
        addActor(pileNameActors[0], pileNameLocations[0]);

        pileNameActors[1] = new TextActor("Human", Color.WHITE, bgColor, smallFont);
        addActor(pileNameActors[1], pileNameLocations[1]);
    }

    protected void updateScore(int player) {
        removeActor(scoreActors[player]);
        int displayScore = Math.max(scores[player], 0);
        String text = "P" + player + "[" + String.valueOf(displayScore) + "]";
        scoreActors[player] = new TextActor(text, Color.WHITE, bgColor, bigFont);
        addActor(scoreActors[player], scoreLocations[player]);
    }

    protected void initScores() {
        Arrays.fill(scores, 0);
    }

    protected void setupPiles() {
        discard = new Hand(deck);
        RowLayout discardLayout = new RowLayout(discardLocation, pileWidth);
        discardLayout.setRotationAngle(270);
        discard.setView(this, discardLayout);
        discard.draw();
        discardNameActor = new TextActor("Discard Pile", Color.WHITE, bgColor, smallFont);
        addActor(discardNameActor, discardNameLocation);

        RowLayout packLayout = new RowLayout(packLocation, pileWidth);
        packLayout.setRotationAngle(90);
        pack.setView(this, packLayout);
        pack.draw();
        packNameActor = new TextActor("Stockpile", Color.WHITE, bgColor, smallFont);
        addActor(packNameActor, packNameLocation);

        discard.addCardListener(new CardAdapter() {
            @Override
            public void leftDoubleClicked(Card card) {
                drawnCard = card;
                discard.remove(drawnCard, true);
                discard.setTouchEnabled(false);
                discard.draw();
            }
        });

        pack.addCardListener(new CardAdapter() {
            @Override
            public void leftDoubleClicked(Card card) {
                drawnCard = card;
                pack.remove(drawnCard, true);
                pack.setTouchEnabled(false);
                pack.draw();
            }
        });
    }

    protected void sortHand(Hand hand) {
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

    protected void initRound() {
        hands = new Hand[nbPlayers];
        for (int i = 0; i < nbPlayers; i++) {
            hands[i] = new Hand(deck);
        }
        dealingOut(hands);

        for (int i = 0; i < nbPlayers; i++) {
            sortHand(hands[i]);
        }
        arrangeStockpile();

        playingArea = new Hand(deck);

        playingArea.setView(this, new RowLayout(playingLocation, (playingArea.getNumberOfCards() + 3) * cardWidth));
        playingArea.draw();

        // Set up human player for interaction
        CardListener cardListener = new CardAdapter()  // Human Player plays card
        {
            public void leftDoubleClicked(Card card) {
                selected = card;
                hands[HUMAN_PLAYER_INDEX].setTouchEnabled(false);
            }
        };
        hands[HUMAN_PLAYER_INDEX].addCardListener(cardListener);

        // graphics
        RowLayout[] layouts = new RowLayout[nbPlayers];
        for (int i = 0; i < nbPlayers; i++) {
            layouts[i] = new RowLayout(handLocations[i], handWidth);
            layouts[i].setRotationAngle(i);
            hands[i].setView(this, layouts[i]);
            hands[i].setTargetArea(new TargetArea(playingLocation));
            hands[i].draw();
        }

        setupPiles();
    }

    protected void setupButtons() {
        addActor(endTurnActor, endTurnLocation);
        endTurnActor.addButtonListener(new GGButtonListener() {
            @Override
            public void buttonPressed(GGButton ggButton) {
                System.out.println("[DEBUG] End Turn button pressed.");
                logResult.append("[DEBUG] End Turn button pressed.\n");
                isEndingTurn = true;
            }

            @Override public void buttonReleased(GGButton ggButton) {}
            @Override public void buttonClicked(GGButton ggButton) {}
        });

        // --- Gin / Knock combined button ---
        addActor(rummyActor, rummyLocation);
        rummyActor.addButtonListener(new GGButtonListener() {
            @Override
            public void buttonPressed(GGButton ggButton) {
                System.out.println("[DEBUG] Rummy button pressed by Player " + HUMAN_PLAYER_INDEX);
                logResult.append("[DEBUG] Rummy button pressed by Player ").append(HUMAN_PLAYER_INDEX).append("\n");

                Hand humanHand = hands[HUMAN_PLAYER_INDEX];
                ArrayList<Card> handCards = new ArrayList<>(humanHand.getCardList());
                System.out.println("[DEBUG] Player hand: " + handCards);
                logResult.append("[DEBUG] Player hand: ").append(handCards.toString()).append("\n");

                boolean isGin = GinAction.isValidGinHand(handCards, deck);
                boolean isKnock = !isGin && KnockAction.isValid(handCards, deck);

                if (isGin) {
                    System.out.println("[DEBUG] Gin detected — all cards form melds.");
                    logResult.append("[DEBUG] Gin detected — all cards form melds.\n");
                    setStatus("Player " + HUMAN_PLAYER_INDEX + " declares GIN!");
                    roundWinner = HUMAN_PLAYER_INDEX;
                    addCardPlayedToLog(HUMAN_PLAYER_INDEX, selected, drawnCard, "GIN");
                    logResult.append("[DEBUG] RoundWinner=").append(roundWinner).append("(GIN)\n");
                    isEndingTurn = true;
                } else if (isKnock) {
                    System.out.println("[DEBUG] Knock detected — total deadwood ≤ 10.");
                    logResult.append("[DEBUG] Knock detected — total deadwood ≤ 10.\n");
                    setStatus("Player " + HUMAN_PLAYER_INDEX + " KNOCKS!");
                    roundWinner = HUMAN_PLAYER_INDEX;
                    addCardPlayedToLog(HUMAN_PLAYER_INDEX, selected, drawnCard, "KNOCK");
                    logResult.append("[DEBUG] RoundWinner=").append(roundWinner).append("(KNOCK)\n");
                    isEndingTurn = true;
                } else {
                    System.out.println("[DEBUG] Invalid Gin/Knock — hand does not meet either condition.");
                    logResult.append("[DEBUG] Invalid Gin/Knock — hand does not meet either condition.\n");
                    setStatus("Invalid GIN/KNOCK declaration.");
                }
            }

            @Override public void buttonReleased(GGButton ggButton) {}
            @Override public void buttonClicked(GGButton ggButton) {}
        });
    }


    // return random Card from ArrayList
    public static Card randomCard(ArrayList<Card> list) {
        int x = random.nextInt(list.size());
        return list.get(x);
    }

    protected String getCardName(Card card) {
        Suit suit = (Suit) card.getSuit();
        Rank rank = (Rank) card.getRank();
        return rank.getShortHandValue() + suit.getSuitShortHand();
    }

    protected Rank getRankFromString(String cardName) {
        String rankString = cardName.substring(0, cardName.length() - 1);
        Integer rankValue = Integer.parseInt(rankString);

        for (Rank rank : Rank.values()) {
            if (rank.getShortHandValue() == rankValue) {
                return rank;
            }
        }

        return Rank.ACE;
    }

    protected Suit getSuitFromString(String cardName) {
        String rankString = cardName.substring(0, cardName.length() - 1);
        String suitString = cardName.substring(cardName.length() - 1, cardName.length());
        Integer rankValue = Integer.parseInt(rankString);

        for (Suit suit : Suit.values()) {
            if (suit.getSuitShortHand().equals(suitString)) {
                return suit;
            }
        }
        return Suit.CLUBS;
    }


    protected Card getCardFromList(List<Card> cards, String cardName) {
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

    protected void arrangeStockpile() {
        String roundString = "rounds." + currentRound;
        String stockpileKey = roundString + ".stockpile.cards";
        pack.shuffle(false);
        String topCardsValue = properties.getProperty(stockpileKey);
        if (topCardsValue == null) {
            return;
        }
        String[] topCards = topCardsValue.split(",");
        for (int i = topCards.length - 1; i >= 0; i--) {
            String topCard = topCards[i];
            if (topCard.length() <= 1) {
                continue;
            }
            Card card = getCardFromList(pack.getCardList(), topCard);
            List<Card> cardList = pack.getCardList();
            if (card != null) {
                cardList.remove(card);
                cardList.add(card);
            }
        }
    }

    protected void dealingOut(Hand[] hands) {
        pack = deck.toHand(false);
        String roundString = "rounds." + currentRound;
        for (int i = 0; i < nbPlayers; i++) {
            String initialCardsKey = roundString + ".players." + i + ".initialcards";
            String initialCardsValue = properties.getProperty(initialCardsKey);
            if (initialCardsValue == null) {
                continue;
            }
            String[] initialCards = initialCardsValue.split(",");
            for (String initialCard : initialCards) {
                if (initialCard.length() <= 1) {
                    continue;
                }
                Card card = getCardFromList(pack.getCardList(), initialCard);
                if (card != null) {
                    card.removeFromHand(false);
                    hands[i].insert(card, false);
                }
            }
        }

        for (int i = 0; i < nbPlayers; i++) {
            int cardsToDealt = nbStartCards - hands[i].getNumberOfCards();
            for (int j = 0; j < cardsToDealt; j++) {
                if (pack.isEmpty()) return;
                Card dealt = randomCard(pack.getCardList());
                dealt.removeFromHand(false);
                hands[i].insert(dealt, false);
            }
        }
    }


    protected Card dealTopCard(Hand hand) {
        return hand.getCardList().get(hand.getCardList().size() - 1);
    }

    protected Card processTopCardFromPile(Hand pile, Hand hand) {
        delay(thinkingTime);

        Card card = dealTopCard(pile);
        pile.remove(card, false);
        pile.draw();
        hand.insert(card, false);
        sortHand(hand);
        hand.draw();
        return card;
    }

    protected void discardCardFromHand(Card card, Hand hand) {
        card.removeFromHand(false);
        discard.insert(card, false);
        discard.draw();
        hand.draw();
    }

    protected void waitingForHumanToSelectCard(Hand hand) {
        hand.setTouchEnabled(true);

        selected = null;
        while (null == selected) delay(delayTime);
        hand.setTouchEnabled(false);
    }

    protected void drawCardToHand(Hand hand) {
        hand.insert(drawnCard, false);
        sortHand(hand);
        hand.draw();
    }

    protected void setTouchEnableIfNotNull(Hand hand, boolean isEnabled) {
        if (hand != null) {
            hand.setTouchEnabled(isEnabled);
        }
    }

    protected void waitingForHumanToSelectPile(Hand pile1, Hand pile2) {
        setTouchEnableIfNotNull(pile1, true);
        setTouchEnableIfNotNull(pile2, true);
        drawnCard = null;
        while (null == drawnCard) delay(delayTime);
    }

    protected void waitingForHumanToEndTurn() {
        endTurnActor.setMouseTouchEnabled(true);
        isEndingTurn = false;
        while (!isEndingTurn) {
            delay(delayTime);
        }
        endTurnActor.setMouseTouchEnabled(false);
    }

    public Card getRandomCard(Hand hand) {
        delay(thinkingTime);

        int x = random.nextInt(hand.getCardList().size());
        return hand.getCardList().get(x);
    }

    protected void processNonAutoPlaying(int nextPlayer, Hand hand) {
        if (HUMAN_PLAYER_INDEX == nextPlayer) {
            if (!discard.isEmpty()) {
                setStatus("Player " + nextPlayer + " is playing. Please double click on a pile to draw");
                waitingForHumanToSelectPile(pack, discard);
            } else {
                setStatus("Player " + nextPlayer + " is playing first. Please double click on the stockpile to draw");
                waitingForHumanToSelectPile(pack, null);
            }
            drawCardToHand(hand);
            setStatus("Player " + nextPlayer + " is playing. Please double click on a card in hand to select");

            waitingForHumanToSelectCard(hand);
            discardCardFromHand(selected, hand);

            setStatus("Player " + nextPlayer + " is playing. Please click on end turn of declare rummy/gin/knock");
            waitingForHumanToEndTurn();
            addCardPlayedToLog(nextPlayer, selected, drawnCard, null);
        } else {
            setStatusText("Player " + nextPlayer + " thinking...");
            if (!discard.isEmpty()) {
                boolean isPickingDiscard = new Random().nextBoolean();
                if (isPickingDiscard) {
                    setStatusText("Player " + nextPlayer + " is picking a card from discard pile...");
                    drawnCard = processTopCardFromPile(discard, hand);
                } else {
                    setStatusText("Player " + nextPlayer + " is picking a card from stockpile...");
                    drawnCard = processTopCardFromPile(pack, hands[nextPlayer]);
                }
            } else {
                setStatusText("Player " + nextPlayer + " is picking a card from stockpile...");
                drawnCard = processTopCardFromPile(pack, hands[nextPlayer]);
            }
            selected = getRandomCard(hands[nextPlayer]);
            discardCardFromHand(selected, hand);
            addCardPlayedToLog(nextPlayer, selected, drawnCard, null);
        }
    }

    protected List<CardAction> getActionFromAutoMovement(String nextMovement) {
        List<CardAction> actions = new ArrayList<>();
        String[] movementComponents = nextMovement.split("-");
        switch (movementComponents.length) {
            case 1:
                actions.add(CardAction.NONE);
                break;
            case 2:
                actions.add(CardAction.valueOf(movementComponents[0]));
                break;
            case 3:
                actions.add(CardAction.valueOf(movementComponents[0]));
                actions.add(CardAction.valueOf(movementComponents[2]));
                break;
        }
        return actions;
    }

    protected Card getCardElementFromAutoMovement(Hand hand, String nextMovement) {
        String[] movementComponents = nextMovement.split("-");
        switch (movementComponents.length) {
            case 1:
                return getCardFromList(hand.getCardList(), movementComponents[0]);
            case 2:
                return getCardFromList(hand.getCardList(), movementComponents[1]);
            case 3:
                return getCardFromList(hand.getCardList(), movementComponents[1]);
        }
        return null;
    }

    public void addCardPlayedToLog(int player, Card discardCard, Card pickupCard, String action) {
        logResult.append("P" + player + "-");
        logResult.append(cardDescriptionForLog(pickupCard) + "-");
        logResult.append(cardDescriptionForLog(discardCard));
        if (action != null) {
            logResult.append("-" + action);
        }

        logResult.append(",");
    }

    public String cardDescriptionForLog(Card card) {
        Rank cardRank = (Rank) card.getRank();
        Suit cardSuit = (Suit) card.getSuit();
        return cardRank.getCardLog() + cardSuit.getSuitShortHand();
    }

    public void addRoundEndToLog(int round, int scoreP0, int scoreP1) {
        // Output in exact format the test expects: "Round0 End:P0-0,P1-103"
        logResult.append("Round" + round + " End:P0-" + scoreP0 + ",P1-" + scoreP1 + "\n");
    }

    public void addEndOfGameToLog(List<Integer> winners) {
        // If single winner, output "Game End:PX"
        if (winners.size() == 1) {
            logResult.append("Game End:P" + winners.get(0) + "\n");
        } else {
            // If multiple winners (draw), output "Game End:P0,P1,..."
            logResult.append("Game End:");
            logResult.append(winners.stream().map(String::valueOf).collect(Collectors.joining(",")));
            logResult.append("\n");
        }
    }

    public GameMode(Properties properties) {
        super(700, 700, 30);
        this.properties = properties;
        isAuto = Boolean.parseBoolean(properties.getProperty("isAuto"));
        thinkingTime = Integer.parseInt(properties.getProperty("thinkingTime", "200"));
        delayTime = Integer.parseInt(properties.getProperty("delayTime", "50"));
        nbStartCards = Integer.parseInt(properties.getProperty("number_cards", "13"));
    }




    public void addRoundInfoToLog(int roundNumber) {
        logResult.append("\n");
        logResult.append("Round").append(roundNumber).append(":");
    }

    public void addTurnInfoToLog(int turnNumber) {
        logResult.append("\n");
        logResult.append("Turn").append(turnNumber).append(":");
    }

    void setupPlayerAutoMovements() {
        String roundString = "rounds." + currentRound;
        String player0AutoMovement = properties.getProperty(roundString + ".players.0.cardsPlayed");
        String player1AutoMovement = properties.getProperty(roundString + ".players.1.cardsPlayed");

        String[] playerMovements = new String[]{"", ""};
        if (player0AutoMovement != null) {
            playerMovements[0] = player0AutoMovement;
        }

        if (player1AutoMovement != null) {
            playerMovements[1] = player1AutoMovement;
        }

        for (int i = 0; i < playerMovements.length; i++) {
            String movementString = playerMovements[i];
            List<String> movements = Arrays.asList(movementString.split(","));
            playerAutoMovements.add(movements);
        }
    }

    public void addPlayerCardsToLog() {
        logResult.append("\n");
        logResult.append("Initial Cards:");
        for (int i = 0; i < nbPlayers; i++) {
            logResult.append("P" + i + "-");
            logResult.append(convertCardListoString(hands[i]));
        }
    }

    public String convertCardListoString(Hand hand) {
        StringBuilder sb = new StringBuilder();
        sb.append(hand.getCardList().stream().map(card -> {
            Rank rank = (Rank) card.getRank();
            Suit suit = (Suit) card.getSuit();
            return rank.getCardLog() + suit.getSuitShortHand();
        }).collect(Collectors.joining(",")));
        sb.append("-");
        return sb.toString();
    }

    public abstract String runApp();


    public abstract boolean playARound();


}
