package main;

import java.awt.Font;
import java.awt.Image;
import java.awt.Point;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

import javax.sound.sampled.Clip;

import org.json.simple.JSONObject;

import UI.ButtonFunction;
import UI.GameButton;
import UI.GameIconButton;
import UI.GameTextButton;
import graphics.Align;
import graphics.Scale;
import graphics2.Draw;
import graphics2.SpriteAnimation;
import liveBeings.Pet;
import liveBeings.Player;
import music.GameMusic;
import music.GameSound;
import music.MusicManager;
import screen.Screen;
import utilities.Util;


public abstract class Opening
{
    private static List<GameTextButton> buttons = new ArrayList<>() ;
    private static List<List<GameButton>> buttonsInStep = new ArrayList<>() ;
    private static List<GameButton> languageButtons = new ArrayList<>() ;
    private static List<LoadingSlot> loadSlots = new ArrayList<>() ;
    private static String[] stepMessage ;
    private static Point stepMessagePos = Screen.getMe().pos(0.5, 0.1) ;
    private static String[] jobDescription ;
    private static int step = 0;
    private static boolean hasStarted = false ;
    private static boolean animationHasFinished = false ;
    private static boolean newGame = true ;
    private static boolean isOver = false ;
    private static String[] btNames ;
    private static String[] imgNames ;
    private static List<JSONObject> loadedTexts = new ArrayList<>() ;
    private static List<String> loadedLanguages = new ArrayList<>() ;
    
    private static String chosenName ;
    private static double difficultLevel ;
    private static String chosenSex ;
    private static int chosenJob ;
	private static LiveInput liveInput = new LiveInput(Screen.getMe().pos(0.34, 0.36)) ;

    private static final Font FONT = new Font(Game.getMainFontName(), Font.BOLD, 16) ;
    private static final Font LARGE_FONT = new Font(Game.getMainFontName(), Font.BOLD, 32) ;

	private static final SpriteAnimation OPENING_ANI = new SpriteAnimation(Path.OPENING_IMG + "OpeningAnimation.png", new Point(), Align.topLeft, false, 35, 0.06) ;
	
	private static final Image BACKGROUND_IMAGE = ImageLoader.loadImage(Path.OPENING_IMG + "Opening.png") ;
	private static final Image JOB_DESCRIPTION_BACKGROUND = ImageLoader.loadImage(Path.OPENING_IMG + "JobDescriptionBackground.png") ;
	// private static final Image LoadingEnfeite ;
	private static final GameSound THUNDER_SOUND = new GameSound("ThunderExtended.wav") ;
	private static final Clip INTRO_MUSIC = GameMusic.load("intro.wav") ;
    private static final int QTD_LOAD_SLOTS = 3 ;
	
	
	static
	{
		// LoadingEnfeite = ImageLoader.loadImage("\\Opening\\" + "LoadingEnfeite.png") ;
        
		Screen screen = Screen.getMe() ;
        updateLanguage(Game.getLanguageDefault()) ;
        ButtonFunction portAction = () -> { updateLanguage("portugues") ;} ;
		ButtonFunction enAction = () -> { updateLanguage("english") ;} ;
		GameButton portButton = new GameIconButton(screen.pos(0.9, 0.05), Align.center, ImageLoader.loadImage(Path.OPENING_IMG + "Port.png"), ImageLoader.loadImage(Path.OPENING_IMG + "PortSelected.png"), portAction) ;
		GameButton enButton = new GameIconButton(screen.pos(0.96, 0.05), Align.center, ImageLoader.loadImage(Path.OPENING_IMG + "En.png"), ImageLoader.loadImage(Path.OPENING_IMG + "EnSelected.png"), enAction) ;
		languageButtons = List.of(portButton, enButton) ;

		ButtonFunction newGameAction = () -> {advanceStep() ;} ;
		ButtonFunction loadGameAction = () -> { switchToLoadGameScreen() ;} ;
		ButtonFunction confirmNameAction = () -> {chosenName = liveInput.getText() ; advanceStep() ;} ;
		ButtonFunction maleAction = () -> { chosenSex = "M" ; advanceStep() ;} ;
		ButtonFunction femaleAction = () -> { chosenSex = "F" ; advanceStep() ;} ;
		ButtonFunction easyAction = () -> { difficultLevel = 0.3 ; advanceStep() ;} ;
		ButtonFunction mediumAction = () -> { difficultLevel = 0.7 ; advanceStep() ;} ;
		ButtonFunction hardAction = () -> { difficultLevel = 1.0 ; advanceStep() ;} ;
		ButtonFunction knightAction = () -> { chosenJob = 0 ; advanceStep() ;} ;
		ButtonFunction mageAction = () -> { chosenJob = 1 ; advanceStep() ;} ;
		ButtonFunction archerAction = () -> { chosenJob = 2 ; advanceStep() ;} ;
		ButtonFunction animalAction = () -> { chosenJob = 3 ; advanceStep() ;} ;
		ButtonFunction thiefAction = () -> { chosenJob = 4 ; advanceStep() ;} ;

		Point[] btPos = new Point[] {
				screen.pos(0.4, 0.3), screen.pos(0.6, 0.3),
				screen.pos(0.51, 0.45), 
				screen.pos(0.4, 0.3), screen.pos(0.6, 0.3),
				screen.pos(0.3, 0.3), screen.pos(0.5, 0.3), screen.pos(0.7, 0.3),
				screen.pos(0.1, 0.3), screen.pos(0.3, 0.3), screen.pos(0.5, 0.3), screen.pos(0.7, 0.3), screen.pos(0.9, 0.3)} ;
		ButtonFunction[] btAction = new ButtonFunction[] {
				newGameAction, loadGameAction,
				confirmNameAction,
				maleAction, femaleAction,
				easyAction, mediumAction, hardAction,
				knightAction, mageAction, archerAction, animalAction, thiefAction} ;

        imgNames = new String[] {
                "New Game", "Load Game",
                "Confirm name",
                "Male", "Female",
                "Easy", "Medium", "Hard",
                "Knight", "Mage", "Archer", "Animal", "Thief"} ;
		for (int i = 0 ; i <= btNames.length - 1; i += 1)
		{
			Image btImage = ImageLoader.loadImage(Path.OPENING_IMG + imgNames[i] + ".png") ;
			Image btImageSelected = ImageLoader.loadImage(Path.OPENING_IMG + imgNames[i] + " Selected.png") ;
			if (btImage == null) { btImage = ImageLoader.loadImage("generalButton.png") ;}
			if (btImageSelected == null) { btImageSelected = ImageLoader.loadImage("generalButtonSelected.png") ;}
			GameTextButton newButton = new GameTextButton(btPos[i], Align.center, btNames[i], btNames[i], btAction[i]) ;
			newButton.deactivate() ;
			buttons.add(newButton) ;		
		}

		buttonsInStep.add(List.of(buttons.get(0), buttons.get(1))) ;
		buttonsInStep.add(List.of(buttons.get(2))) ;
		buttonsInStep.add(List.of(buttons.get(3), buttons.get(4))) ;
		buttonsInStep.add(List.of(buttons.get(5), buttons.get(6), buttons.get(7))) ;
		buttonsInStep.add(List.of(buttons.get(8), buttons.get(9), buttons.get(10), buttons.get(11), buttons.get(12))) ;

    	buttons.get(0).activateAndSelect() ;	
    	buttons.get(1).activate() ;
	}

    @SuppressWarnings("unchecked")
    private static void updateLanguage(String language)
    {
        JSONObject openingText ;
        if (!loadedLanguages.contains(language))
        {
            openingText = Util.readJsonObject("dados/" + language + "/OpeningText.json") ;
            loadedLanguages.add(language) ;
            loadedTexts.add(openingText) ;
        }
        else
        {
            openingText = loadedTexts.get(loadedLanguages.indexOf(language)) ;
        }

        jobDescription = ((List<String>) openingText.get("jobDescription")).toArray(new String[0]) ;
		btNames = ((List<String>) openingText.get("buttonNames")).toArray(new String[0]) ;
    	stepMessage = ((List<String>) openingText.get("stepMessage")).toArray(new String[0]) ;

        for (int i = 0 ; i <= buttons.size() - 1 ; i += 1)
        {
            buttons.get(i).setText(btNames[i]) ; // TODO consider using updateText
        }
    }

	public static Player getChosenPlayer() { return new Player(chosenName, chosenSex, chosenJob) ;}
	public static double getChosenDifficultLevel() { return difficultLevel ;}

	private static void switchToLoadGameScreen()
	{		
		newGame = false ;
		buttons.get(0).deactivate() ;
		buttons.get(1).deactivate() ;
        for (int i = 0 ; i <= QTD_LOAD_SLOTS - 1 ; i += 1)
        {
            JSONObject saveData = Util.readJsonObject("saves/save " + (i + 1) + ".json") ;
            if (saveData == null)
            {
                Log.warn("Save " + (i + 1) + " was not found or did not load correctly!") ;
                continue ;
            }

            PlayerPreview playerPreview = PlayerPreview.fromJson(saveData) ;
            Pet petLoaded = saveData.get("pet") == null ? null : Pet.fromJson((JSONObject) saveData.get("pet")) ;
            loadSlots.add(new LoadingSlot("Load slot " + (i + 1), new Point(96 + 544 * i, 240), playerPreview, petLoaded, i + 1)) ;
        }
	}

    protected static void finish()
    {
		loadSlots.forEach(LoadingSlot::deactivateButton) ;
		isOver = true ;
    }

	private static void navigate(String action)
	{
		if (action == null) { return ;}

		if (action.equals(KeyEvent.getKeyText(KeyEvent.VK_LEFT)) || action.equals("A"))
		{
			selectPreviousButton() ;
		}
		if (action.equals(KeyEvent.getKeyText(KeyEvent.VK_RIGHT)) || action.equals("D"))
		{
			selectNextButton() ;
		}
	}

	private static void selectNextButton()
	{
		List<GameButton> screenButtons = buttonsInStep.get(step) ;
		GameButton selectedButton = screenButtons.stream().filter(GameButton::isSelected).findFirst().orElse(null) ;

		if (selectedButton == null) { Log.warn("No button selected when trying to select next") ; return ;}

		int selectedButtonIndex = screenButtons.indexOf(selectedButton) ;
		int nextButtonIndex = screenButtons.size() == selectedButtonIndex + 1 ? 0 : selectedButtonIndex + 1 ;

		screenButtons.get(selectedButtonIndex).deSelect() ;
		screenButtons.get(nextButtonIndex).select() ;
	}

	private static void selectPreviousButton()
	{
		List<GameButton> screenButtons = buttonsInStep.get(step) ;
		GameButton selectedButton = screenButtons.stream().filter(GameButton::isSelected).findFirst().orElse(null) ;

		if (selectedButton == null) { Log.warn("No button selected when trying to select previous") ; return ;}

		int selectedButtonIndex = screenButtons.indexOf(selectedButton) ;
		int previousButtonIndex = 0 == selectedButtonIndex ? screenButtons.size() - 1 : selectedButtonIndex - 1 ;

		screenButtons.get(selectedButtonIndex).deSelect() ;
		screenButtons.get(previousButtonIndex).select() ;
	}

	private static void advanceStep()
	{
		if (step == 4)
		{
			buttonsInStep.get(step).forEach(GameButton::deactivate) ;
			step += 1 ;
			isOver = true ;
			return ;
		}

		buttonsInStep.get(step).forEach(GameButton::deactivate) ;
		buttonsInStep.get(step + 1).forEach(GameButton::activate) ;
		buttonsInStep.get(step + 1).get(0).activateAndSelect() ;
		step += 1 ;
	}

	private static void displayLoadingSlot(Point mousePos)
	{
        loadSlots.forEach(slot -> slot.display(mousePos)) ;
	}
	
	private static void displayJobDescription()
	{
		int padding = 10 ;
		int maxLength = JOB_DESCRIPTION_BACKGROUND.getWidth(null) - padding ;
		int sy = FONT.getSize() + 6 ;
		for (int i = 0 ; i <= 5 - 1 ; i += 1)
		{
			Point rectPos = Screen.getMe().pos(0.02 + i * 0.2, 0.4) ;
			Point textPos = Util.translate(rectPos, padding, padding) ;
			GamePanel.getDP().drawImage(JOB_DESCRIPTION_BACKGROUND, rectPos, Align.topLeft) ;
			Draw.fitText(textPos, sy, Align.topLeft, jobDescription[i], FONT, maxLength, Palette.colors[0]) ;
		}
	}
	
	public static void display(String action, Point mousePos)
	{
		GamePanel.getDP().drawImage(BACKGROUND_IMAGE, new Point(0, 0), 0, Scale.unit, Align.topLeft) ;

		for (GameButton button : languageButtons)
		{
			if (!button.isActive()) { continue ;}
			
			button.display(false, mousePos) ;
		}

		for (GameButton button : buttons)
		{
			if (!button.isActive()) { continue ;}
			
			button.display(true, mousePos) ;
		}
		
		if (step == 1)
		{
			liveInput.display() ;
		}
		if (step == 4)
		{
			displayJobDescription() ;
		}
		
		if (stepMessage.length - 1 <= step) { return ;}

        displayStepMessage() ;
	}

    private static void displayStepMessage()
    {
		GamePanel.getDP().drawText(Util.translate(stepMessagePos, 1, 0), Align.center, stepMessage[step], LARGE_FONT, Palette.colors[9]) ;
		GamePanel.getDP().drawText(Util.translate(stepMessagePos, 2, 1), Align.center, stepMessage[step], LARGE_FONT, Palette.colors[9]) ;
		GamePanel.getDP().drawText(Util.translate(stepMessagePos, 3, 2), Align.center, stepMessage[step], LARGE_FONT, Palette.colors[9]) ;
		GamePanel.getDP().drawText(Util.translate(stepMessagePos, 4, 3), Align.center, stepMessage[step], LARGE_FONT, Palette.colors[9]) ;
		GamePanel.getDP().drawText(stepMessagePos, Align.center, stepMessage[step], LARGE_FONT, Palette.colors[10]) ;
    }

	public static void run(Player player, Point mousePos)
	{
        if (!hasStarted)
        {
            OPENING_ANI.activate() ;
            hasStarted = true ;
            THUNDER_SOUND.play() ;
        }
        SpriteAnimation.updateActive() ;
        SpriteAnimation.displayActive(GamePanel.getDP()) ;

        if (OPENING_ANI.isActive()) { return ;}

        if (animationHasFinished)
        {
            MusicManager.playMusic(INTRO_MUSIC) ;
            animationHasFinished = true ;
        }
		
		navigate(player.getCurrentAction()) ;
		if (step == 1 && player.getCurrentAction() != null)
		{
			liveInput.receiveInput(player.getCurrentAction()) ;
		}
		if (newGame)
		{
			display(player.getCurrentAction(), mousePos) ;
		}
		else
		{
			displayLoadingSlot(mousePos) ;
		}
		player.resetAction() ;
		
		if (isOver())
		{
			MusicManager.stopMusic(INTRO_MUSIC) ;
			if (isNewGame())
			{
				Game.setDifficultLevel(getChosenDifficultLevel()) ;
				Game.setPlayer(getChosenPlayer()) ;
			}
			Game.setState(GameStates.loading) ;
		}
	}
	
	public static boolean isNewGame() { return newGame ;}
	public static boolean isOver() { return isOver ;}
	
}
