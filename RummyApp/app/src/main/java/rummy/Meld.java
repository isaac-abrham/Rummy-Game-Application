package rummy;

import ch.aplu.jcardgame.*;
import java.util.*;

public abstract class Meld {

    private Hand hand;

    public Meld(Hand cards) {
        this.hand = cards;
    }

    public Hand getCards() { return hand; }

    // Every subclass must implement how to find melds
    public abstract ArrayList<ArrayList<Card>> findMeld();

    public abstract ArrayList<ArrayList<Card>> generateAll(List<Card> sequence);
}
