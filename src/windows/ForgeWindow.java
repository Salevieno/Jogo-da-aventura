package windows;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Image;
import java.awt.Point;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import animations.MessageAnimation;
import graphics.Align;
import graphics.Scale;
import items.Equip;
import items.Forge;
import items.GeneralItem;
import items.Item;
import liveBeings.Player;
import main.Game;
import main.GamePanel;
import main.ImageLoader;
import main.LoadingGame;
import main.Palette;
import main.Path;
import screen.Screen;
import shared.SharedImages;
import utilities.Util;


public class ForgeWindow extends GameWindow
{
    private final Point titlePos ;
    private final Point messagePos ;
    private final List<Point> itemPos ;
    private final List<Point> namePos ;
    private final List<Point> runePos ;
    private final List<Point> pricePos ;
    private final List<Point> coinPos ;
    private final Dimension itemSize ;
	private List<Equip> itemsForForge ;
    private List<Equip> itemsOnPage ;
	private String message ;
	private BagWindow bag ;

	private static final int QTD_ITEMS_ON_PAGE = 10 ;
	private static final Image IMAGE = ImageLoader.loadImage(Path.WINDOWS_IMG + "Forge.png") ;
    private static final List<String> TEXT_KEYS = List.of("2d84iv","a26hf1","ujpoy5","egmk4p","nfusj5","ig9aut");
    private static List<String> text = LoadingGame.loadText(Game.getLanguageDefault(), "forgeWindowMessages", TEXT_KEYS) ;

	public ForgeWindow()
	{
		super("Forge", Screen.getMe().getPointWithinBorders(0.2, 0.05), IMAGE, 1, 1, 1, 1) ;
        this.titlePos = Util.translate(topLeftPos, size.width / 2, 16) ;
        this.messagePos = Util.translate(topLeftPos, size.width / 2, 36) ;
        this.itemPos = new ArrayList<>(QTD_ITEMS_ON_PAGE) ;
        this.namePos = new ArrayList<>(QTD_ITEMS_ON_PAGE) ;
        this.runePos = new ArrayList<>(QTD_ITEMS_ON_PAGE) ;
        this.pricePos = new ArrayList<>(QTD_ITEMS_ON_PAGE) ;
        this.coinPos = new ArrayList<>(QTD_ITEMS_ON_PAGE) ;
        for (int i = 0 ; i <= QTD_ITEMS_ON_PAGE - 1 ; i += 1)
        {
            Point newItemPos = Util.translate(topLeftPos, 24, 70 + i * 28) ;
            this.itemPos.add(newItemPos) ;
            this.namePos.add(Util.translate(newItemPos, 14, 0)) ;
            this.runePos.add(Util.translate(newItemPos, 160, 0)) ;
            this.pricePos.add(Util.translate(newItemPos, 185, 0)) ;
            this.coinPos.add(Util.translate(newItemPos, 210, 0)) ;
        }
        this.itemSize = new Dimension(200, 10) ;
		this.bag = null ;
		this.itemsForForge = new ArrayList<>() ;
		this.itemsOnPage = new ArrayList<>() ;
		this.message = text.get(0) ;
		this.item = 0 ;
	}

    protected void onOpen()
    {
		this.itemsForForge = Arrays.asList(Game.getPlayer().getEquips()) ;
        this.bag = Game.getPlayer().getBag() ;
		this.itemsOnPage = QTD_ITEMS_ON_PAGE <= itemsForForge.size() ? itemsForForge.subList(0, QTD_ITEMS_ON_PAGE) : itemsForForge ;
    }

    protected void onUpdate()
    {

    }
	
	public void act(Player player, Point mousePos)
	{
		if (menu == 0 & actionIsForward(player.getCurrentAction()))
		{
			forge() ;
		}
	}

    public static void updateText(String language)
    {
        text = LoadingGame.loadText(language, "forgeWindowMessages", TEXT_KEYS) ;
    }

	private void displayMessage(int i)
	{
		message = text.get(i) ;
		Point pos = Util.translate(topLeftPos, 0, - 30) ;
		MessageAnimation.start(pos, message, Palette.colors[0]) ;
	}
	
	public void navigate(String action)
	{
		if (action == null) { return ;}
		
		if (action.equals(stdMenuDown))
		{
			itemUp() ;
		}
		if (action.equals(stdMenuUp))
		{
			itemDown() ;
		}

        returnAndCloseOnExit(action) ;
	}
    protected int itemHoveredID(Point mousePos)
    {        
		List<Equip> itemsOnPage = QTD_ITEMS_ON_PAGE <= itemsForForge.size() ? itemsForForge.subList(0, QTD_ITEMS_ON_PAGE) : itemsForForge ;
        
		for (int i = 0 ; i <= itemsOnPage.size() - 1 ; i += 1)
		{			
			if (itemsOnPage.get(i) == null) { continue ;}
            if (itemIsHovered(mousePos, namePos.get(i), Align.centerLeft, itemSize)) { return i;}
        }
        return -1 ;
    }

	private Equip selectedEquip()
    {
        if (item == -1) { return null ;}

        return itemsForForge.get(item) ;
    }
	
	private int forgePrice(int forgeLevel) { return 30 + 100 * forgeLevel + 30 * forgeLevel * forgeLevel ;}
	
    private int calcRuneID(Equip equip)
    {
		int runeId = equip.isSpecial() ? 20 : 0 ;
		runeId += 2 * equip.getForgeLevel() ;
		runeId += equip.isWeapon() ? 0 : 1 ;
        return runeId ;
    }

	private Forge reqRune(Equip selectedEquip)
	{
        int runeId = calcRuneID(selectedEquip) ;
		return Forge.getAll()[runeId] ;
	}
	
	private double forgeChanceBonus(Equip selectedEquip, BagWindow bag)
	{
        int runeId = calcRuneID(selectedEquip) ;
		int runeType = Forge.typeFromID(runeId) ;
		
		Item bonusItem = switch (runeType)
		{
			case 0 -> GeneralItem.getAll()[80] ;
			case 1 -> GeneralItem.getAll()[99] ;
			case 2 -> GeneralItem.getAll()[90] ;
			case 3 -> GeneralItem.getAll()[100] ;
			default -> null ;
		};
		
		if (bonusItem == null || !bag.contains(bonusItem)) { return 0.0 ;}
		
		bag.remove(bonusItem, 1) ;
		return 0.1 ;
	}
	
	public void forge()
	{
		Equip selectedEquip = selectedEquip() ;
		
		if (selectedEquip == null) { return ;}
		
		if (selectedEquip.isAtMaxForgeLevel()) { displayMessage(1) ; return ;}

		Forge rune = reqRune(selectedEquip) ;

		if (!bag.contains(rune)) { displayMessage(2) ; return ;}

		int forgeLevel = selectedEquip.getForgeLevel() ;
		int forgePrice = forgePrice(forgeLevel) ;

		if (!bag.hasEnoughGold(forgePrice)) { displayMessage(3) ; return ;}

		double chanceBonus = forgeChanceBonus(selectedEquip, bag) ;
		double chanceForge = 1 - 0.08 * forgeLevel + chanceBonus ;

		bag.removeGold(forgePrice) ;
		bag.remove(rune, 1) ;

		if (Util.chance(chanceForge))
		{
			selectedEquip.incForgeLevel() ;
			
			displayMessage(4) ; return ;
		}
		
		selectedEquip.resetForgeLevel() ;
		bag.remove(selectedEquip, 1);
		
		if (-1 < Game.getSaveSlotInUse())
		{
			Game.getPlayer().save(Game.getSaveSlotInUse()) ;
		}
		displayMessage(5) ; return ; 
	}
	
	public void display(Point mousePos)
	{
		GamePanel.getDP().drawImage(image, topLeftPos, Scale.unit, Align.topLeft, stdOpacity) ;		
		GamePanel.getDP().drawText(titlePos, Align.center, name, TITLE_FONT, Palette.colors[1]) ;
		GamePanel.getDP().drawText(messagePos, Align.center, text.get(0), STD_FONT, STD_COLOR) ;
		
		for (int i = 0 ; i <= itemsOnPage.size() - 1 ; i += 1)
		{
			if (itemsOnPage.get(i) == null) { continue ;}
			
			Equip equip = itemsOnPage.get(i) ;
			Color itemColor = this.item == itemsOnPage.indexOf(equip) ? SELECTED_COLOR : STD_COLOR ;
            equip.displayInSlot(itemPos.get(i)) ;
			GamePanel.getDP().drawText(namePos.get(i), Align.centerLeft, equip.getName() + " + " + equip.getForgeLevel(), STD_FONT, itemColor) ;

            Forge rune = reqRune(equip) ;         			
            rune.display(runePos.get(i), Item.isHovered(runePos.get(i), mousePos), Palette.colors[0]) ;
			
			GamePanel.getDP().drawImage(SharedImages.getCoinImg(), coinPos.get(i), Scale.unit, Align.center) ;
			GamePanel.getDP().drawText(pricePos.get(i), Align.centerLeft, String.valueOf(forgePrice(equip.getForgeLevel())), STD_FONT, itemColor) ;
		}
    }

    protected void onClose() { }
}