package rummy;

import ch.aplu.jcardgame.*;
import java.util.*;

public interface ScoringStrategy {

    void evaluateRound(Deck deck, Hand[] hands, int[] scores, boolean declared, int declaringPlayer);
}
