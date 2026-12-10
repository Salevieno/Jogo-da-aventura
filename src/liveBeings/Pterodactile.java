package liveBeings;

import java.util.List;
import java.util.Map;

import animations.PterodactileAnimation;
import main.Game;
import main.LoadingGame;

public class Pterodactile
{
    private static final List<String> TEXT_KEYS = List.of("n7wu4d","j6cop3");
    private static final Map<String, String> TEXT = LoadingGame.loadText(Game.getLanguageDefault(), "pterodactyl") ;
  
    public static void speak()
    {
        PterodactileAnimation.start(new String[] {TEXT.get(TEXT_KEYS.get(0)), TEXT.get(TEXT_KEYS.get(1))});
    }
}
