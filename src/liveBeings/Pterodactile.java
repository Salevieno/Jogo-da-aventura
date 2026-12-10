package liveBeings;

import java.util.List;

import animations.PterodactileAnimation;
import main.Game;
import main.LoadingGame;

public class Pterodactile
{
    private static final List<String> TEXT_KEYS = List.of("n7wu4d","j6cop3");
    private static final List<String> TEXT = LoadingGame.loadText(Game.getLanguageDefault(), "pterodactyl", TEXT_KEYS) ;
  
    public static void speak() // proTODO
    {
        PterodactileAnimation.start(TEXT.toArray(new String[0]));
    }
}
