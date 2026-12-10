package main;

import java.awt.Dimension;
import java.awt.Point;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.json.simple.JSONObject;

import Buildings.Building;
import NPC.NPC;
import NPC.NPCData;
import UI.ButtonFunction;
import UI.GameButton;
import UI.GameTextButton;
import components.Quest;
import graphics.Align;
import graphics2.SpriteAnimation;
import items.Arrow;
import items.Item;
import items.Recipe;
import liveBeings.CreatureData;
import liveBeings.Player;
import maps.CityMap;
import maps.FieldMap;
import maps.GameMap;
import maps.SpecialMap;
import music.MusicManager;
import screen.Screen;
import sidebar.SideBar;
import spells.BuffData;
import spells.Spell;
import utilities.Util;

public abstract class LoadingGame
{
    private static int step = 0 ;
	private static boolean isDone ;
    private static final GameButton startButton ;
	private static final SpriteAnimation loadingAni = new SpriteAnimation(Path.OPENING_IMG + "LoadingSprite.png", new Point(), Align.center, 3, 0.2) ;
	private static final SpriteAnimation petIdle = new SpriteAnimation(Path.PET_IMG + "pet0_idle.png", Screen.getMe().getCenter(), Align.center, 4, 0.13) ;
	private static final List<String> message = List.of(
		"Loading text...",
		"Loading spells...",
		"Loading items...",
		"Loading creature types...",
		"Loading recipes...",
		"Loading npc types...",
		"Loading building types...",
		"Loading quests...",
		"Loading maps...",
		""
	);

    static
    {
		Point startButtonPos = Util.translate(Screen.getMe().getCenter(), 0, 80) ;
		ButtonFunction startAction = () -> { startGame() ;};
    	startButton = new GameTextButton(startButtonPos, Align.center, "start game", startAction) ;
    	startButton.deactivate() ;
		petIdle.activate();
    }
    
    public static boolean isOver() { return isDone ;}

	private static void startGame()
	{		
		loadingAni.deactivate() ;
		petIdle.deactivate() ;
		startButton.deactivate() ;
		Game.getPlayer().startCounters() ;
		Game.switchToMainState() ;
	}

	public static void load(Player player, String language)
	{
		if (!isOver())
		{
			initialize(step, player, language) ;
			step += 1 ;
		}
		
		if (isOver() && !startButton.isActive())
		{
            if (!Opening.isNewGame())
            {
                Game.setPlayer(Player.load(Game.getSaveSlotInUse())) ;
                player = Game.getPlayer() ;
            }
			if (player.getSpells().isEmpty())
			{
				player.setSpells(Player.jobSpells(player.getJob()));
			}			
			if (player.getJob() == 2)
			{
				player.getBag().add(Arrow.getAll()[0], 100) ;
			}
			if (player.getMap() == null)
			{
				player.setMap(GameMap.getAllMaps().get(player.getJob())) ;
			}
			player.getMap().activateAnimations() ;
			SideBar.initialize();

			if (Game.getSettings().getMusicIsOn())
			{
				MusicManager.switchMusic(player.getMap().getMusic());
			}
			Game.getDayTimer().start();
			startButton.activateAndSelect() ;
		}
	}
	
	private static void logInitializationTime(String item, long initialTime)
	{
		long elapsedTime = (long) ((System.nanoTime() - initialTime) * Math.pow(10,  -6)) ;
		Log.info("Loaded " + item + " in " + elapsedTime + " ms") ;
	}

	private static void initialize(int step, Player player, String language)
	{
		long initialStepLoadingTime = System.nanoTime();

		switch (step)
		{
			case 1:
                BuffData.createBuffs() ;
                BuffData.createNerfs() ;
                Spell.create(language) ;
				logInitializationTime("spells", initialStepLoadingTime);
				return;

			case 2:
				Item.load(language);
				logInitializationTime("items", initialStepLoadingTime);
				return;

			case 3:
				CreatureData.create(Game.getDifficultLevel()) ;
				logInitializationTime("creature types", initialStepLoadingTime);
				return;

			case 4:
				Recipe.load(Item.getAllItems());
				logInitializationTime("recipes", initialStepLoadingTime);
				return;

			case 5:
                NPC.loadJobMenus(language) ;
                NPCData.createNPCs() ;
				logInitializationTime("npc types", initialStepLoadingTime);
				return;

			case 6:
				Building.load() ;
				logInitializationTime("building types", initialStepLoadingTime);
				return;

			case 7:
				Quest.create(language) ;
				logInitializationTime("quests", initialStepLoadingTime);
				return;

			case 8:
				CityMap.load() ;
				FieldMap.load();
				SpecialMap.load(Item.getAllItems());
				logInitializationTime("maps", initialStepLoadingTime);
				isDone = true ;
				return;

			default:
				return;
		}

	}

    @SuppressWarnings("unchecked")
    public static Map<String, String> loadText(String language, String category)
    {
        Map<String, String> text = new LinkedHashMap<>() ;
        JSONObject textData = Util.readJsonObject(Path.DADOS + "/" + language + "/" + category + ".json") ;

        if (textData == null)
        {
            Log.error("Arquivo " + category + " não encontrado para a linguagem " + language + "! Será usada a linguagem padrão.") ;
            textData = Util.readJsonObject(Path.DADOS + "/" + Game.getLanguageDefault() + "/" + category + ".json") ;
        }

        for (Object entrySet : textData.entrySet())
        {
            Map.Entry<String, String> entry = (Map.Entry<String, String>) entrySet ;
            text.put(entry.getKey(), entry.getValue()) ;
        }

        return text ;
    }

    public static List<String> loadText(String language, String category, List<String> keysInOrder)
    {
        Map<String, String> text = loadText(language, category) ;

        return keysInOrder.stream().map(text::get).toList() ;
    }
	
	protected static void display(Point mousePos)
	{
		GamePanel.getDP().drawRect(new Point(0, 0), Align.topLeft, Screen.getMe().getSize(), Palette.colors[0], null) ;
		SpriteAnimation.updateActive();
		petIdle.display(GamePanel.getDP());

		if (!isOver())
		{
			Dimension loadingBarSize = new Dimension(400, 30) ;
			Point loadingTextCenter = Util.translate(Screen.getMe().getCenter(), 0, 80) ;
			Point loadingBarCenterLeft = Util.translate(Screen.getMe().getCenter(), -loadingBarSize.width / 2, 80) ;
			Dimension loadedBarSize = new Dimension(step * loadingBarSize.width / 11, loadingBarSize.height) ;

			GamePanel.getDP().drawRoundRect(loadingBarCenterLeft, Align.centerLeft, loadingBarSize, 2, null, Palette.colors[0], true);
			GamePanel.getDP().drawRoundRect(loadingBarCenterLeft, Align.centerLeft, loadedBarSize, 1, Palette.colors[18], Palette.colors[0], false);
			loadingAni.setPos(loadingTextCenter) ;
			loadingAni.activateIfInactive() ;
			loadingAni.display(GamePanel.getDP());
			GamePanel.getDP().drawText(Util.translate(Screen.getMe().getCenter(), 0, 30), Align.center, message.get(step), Palette.colors[3]);
		}

		if (startButton.isActive())
		{
			startButton.display(true, mousePos) ;
		}

		GamePanel.getDP().drawText(Util.translate(Screen.getMe().getCenter(), 0, 160), Align.center, "Game version " + MainGame3_4.getVersion(), Palette.colors[3]);
	}
}
