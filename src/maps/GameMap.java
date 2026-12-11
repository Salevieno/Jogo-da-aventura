package maps ;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image ;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.sound.sampled.Clip;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import Buildings.Building;
import NPC.NPC;
import components.Collider;
import components.Hitbox;
import graphics.Align;
import graphics.Scale;
import graphics2.SpriteAnimation;
import items.Fab;
import items.GeneralItem;
import items.Item;
import main.Elements;
import main.Game;
import main.GameFrame;
import main.GamePanel;
import main.ImageLoader;
import main.Interactable;
import main.LoadingGame;
import main.Log;
import main.Palette;
import main.Path;
import music.MusicManager;
import screen.Screen;
import screen.Sky;
import utilities.Util;


public abstract class GameMap
{
	protected final int id ;
	protected final String name ;
	protected final Continents continent ;
	protected final int[] connections ;
	protected final Image image ;
	protected final Clip music ;	
	protected final List<GroundRegion> groundRegions ;	
	protected final List<MapElement> mapElems ;
	protected final List<Building> buildings ;
	protected final List<NPC> npcs ;
	protected final Map<Item, Double> diggingItems ;
	protected final List<SpriteAnimation> animations ;

	protected static final String DADOS_PATH = Path.DADOS + "gameMaps\\" ;

	// optionalTODO if it makes sense, move forge, sign AND the dock and boat to a new class of map elements or in the map elements class

	protected static final Image DOCK_IMAGE = ImageLoader.loadImage(Path.MAPS_IMG + "Dock.png") ;
	protected static final Image BOAT_IMAGE = ImageLoader.loadImage(Path.MAPS_IMG + "Boat.png") ;
	protected static final Image INFO_WINDOW_IMAGE = ImageLoader.loadImage(Path.WINDOWS_IMG + "MapInfo.png") ;
	protected static final Map<Item, Double> ALL_DIGGING_ITEMS = new HashMap<>() ;
	protected static final Clip MUSIC_FOREST = MusicManager.fileToClip(new File(Path.MUSIC + "floresta.wav").getAbsoluteFile()) ;
	protected static final Clip MUSIC_SPECIAL = MusicManager.fileToClip(new File(Path.MUSIC + "12-Special.wav").getAbsoluteFile()) ;
	private static final List<GameMap> ALL = new ArrayList<>() ;
    private static String allIsGood = LoadingGame.loadText(Game.getLanguageDefault(), "allIsGood").get("ihrb88").toString() ;

	static
	{
		int[] fabItemIDs = new int[] {0,3,4,6,7,11,13,16,17,25,30,48,51,59,60,61,62,63,64,65,75,76,77,78,79,80,86,87,88} ;
		double[] fabItemPotentials = new double[] {5,4,3,3,3,1,4,5,1,5,3,4,4,4,3,5,5,5,4,4,2,2,3,2,1,1,5,3,2} ;

		int[] genItemIDs = new int[] {2,4,8,9,25,33,35,41,45,46,48,50,52,59,60,61,67,68,75,77,80,90,91,109,110,113,116,117,120,122,125,126,131,136,141,142,143,144,147,150,154,155,156,157,161,162,166,167,168,169,170,171,172,173,175,178,179,183,191,193,202,203,205,215,221,223,224,228,230,231,232,233,242,248,249,250,259,267,268,276,277,278,283,286,292,293,294,295,296,299,301,310,311,315,316,317,323,325,327,335,337,338,339,341,343,345,346,350,353,355,358,363,367,368,370,371,375,378,381} ;
		double[] genItemPotentials = new double[] {5,5,5,5,4,4,3,4,4,5,3,2,4,2,1,2,3,4,4,2,3,1,1,3,1,3,2,4,3,1,3,3,1,2,2,1,3,2,3,2,4,4,4,5,2,3,3,5,5,4,4,1,2,3,2,2,3,4,5,2,2,3,4,2,1,5,4,5,5,4,5,5,5,3,2,4,3,4,4,1,4,1,2,5,3,4,5,4,2,1,2,3,4,3,2,3,3,1,1,2,2,3,2,4,3,2,4,5,3,4,4,3,2,2,5,4,3,2,1} ;

		for (int i = 0 ; i <= fabItemIDs.length - 1; i += 1)
		{
			ALL_DIGGING_ITEMS.put(Fab.getAll()[fabItemIDs[i]], fabItemPotentials[i]) ;
		}
		
		for (int i = 0 ; i <= genItemIDs.length - 1; i += 1)
		{
			ALL_DIGGING_ITEMS.put(GeneralItem.getAll()[genItemIDs[i]], genItemPotentials[i]) ;
		}
	}
	
	public GameMap(int id, String Name, Continents continent, int[] Connections, Image image, Clip music, List<GroundRegion> groundRegions, List<Building> building, List<NPC> npc, List<SpriteAnimation> animations)
	{
		this.id = id ;
		this.name = Name ;
		this.continent = continent ;
		this.connections = Connections ;
		this.image = image ;
		this.music = music ;
		this.buildings = building ;
		this.npcs = npc ;
		this.diggingItems = new HashMap<>() ;
		this.animations = animations ;		
		this.mapElems = new ArrayList<>() ;
		this.groundRegions = groundRegions ;
		ALL.add(this) ;
	}


	public static GameMap[] assemble(CityMap[] cityMaps, FieldMap[] fieldMaps, SpecialMap[] specialMaps)
	{

		GameMap[] allMaps = new GameMap[cityMaps.length + fieldMaps.length + specialMaps.length] ;
		for (int i = 0 ; i <= cityMaps.length - 1 ; i += 1)
		{
			allMaps[i] = cityMaps[i] ;
		}
		for (int i = cityMaps.length ; i <= cityMaps.length + 34 - 1 ; i += 1)
		{
			allMaps[i] = fieldMaps[i - cityMaps.length] ;
		}
		allMaps[39] = specialMaps[0] ;
		for (int i = 40 ; i <= 60 - 1 ; i += 1)
		{
			allMaps[i] = fieldMaps[i - cityMaps.length - 1] ;
		}
		allMaps[60] = specialMaps[1] ;
		for (int i = 61 ; i <= cityMaps.length + fieldMaps.length + specialMaps.length - 1 ; i += 1)
		{
			allMaps[i] = fieldMaps[i - cityMaps.length - 2] ;
		}
		return allMaps ;

	}
	
	public void addGroundType (GroundRegion newGroundType) { groundRegions.add(newGroundType) ;}
	public void removeMapElem (MapElement mapElem) { mapElems.remove(mapElem) ;}

	public void activateAnimations() { animations.forEach(SpriteAnimation::activate) ;}
	public void deactivateAnimations() { animations.forEach(SpriteAnimation::deactivate) ;}


	public int getID() {return id ;}
	public String getName() {return name ;}
	public Continents getContinent() {return continent ;}
	public Image getimage() {return image ;}
	public Clip getMusic() { return music ;}
	public List<GroundRegion> getgroundTypes() {return groundRegions ;}
	public int[] getConnections() {return connections ;}	
	public List<MapElement> getMapElem() {return mapElems ;}
	public List<NPC> getNPCs() {return npcs ;}
	public List<Building> getBuildings() {return buildings ;}
	public Map<Item, Double> getDiggingItems() { return diggingItems ;}
	public abstract Set<Interactable> getInteractables() ;
	public static List<GameMap> getAllMaps() { return ALL ;}

    public static void updateText(String language)
    {
        allIsGood = LoadingGame.loadText(language, "allIsGood").get("ihrb88") ;
    }
	public List<NPC> getAllNPCs()
	{ 
		List<NPC> allNPCs = new ArrayList<>(npcs);
		if (buildings != null)
		{
			allNPCs.addAll(buildings.stream().flatMap(building -> building.getNPCs().stream()).toList());
		}
		return allNPCs;
	}

	public boolean isCity() { return (this instanceof CityMap) ;}
	public boolean isField() { return (this instanceof FieldMap) ;}
	public boolean isSpecial() { return (this instanceof SpecialMap) ;}
	public boolean meetsTwoMapsLeft() { return connections[1] != connections[0] ;}
	public boolean meetsTwoMapsDown() { return connections[2] != connections[3] ;}
	public boolean meetsTwoMapsRight() { return connections[4] != connections[5] ;}
	public boolean meetsTwoMapsUp() { return connections[7] != connections[6] ;}
	public boolean groundIsWalkable(Point pos, Elements superElem)
	{
		
		// checking colliders
 		Set<Collider> allColliders = allColliders() ;
 		for (Collider collider : allColliders)
 		{
 			if (pos.equals(collider.getPos()) & superElem != Elements.air) { return false ;}
 		}

 		// checking ground types
 		if (groundTypeAtPoint(pos) == null) { return true ;}
 		
 		switch (groundTypeAtPoint(pos))
 		{
 			case water: return superElem == Elements.water ;
 			default: return true ;
 		}
		
	}
	private boolean hasGroundTypes() { return groundRegions != null && !groundRegions.isEmpty() ;}

	public static int width() { return GameFrame.width() - 60 ;}
	public static int height() { return GameFrame.height() - Sky.getHeight() ;}

	protected Point2D.Double randomPosOnLandDouble(Point2D.Double minCoord, Dimension range, Dimension step)
	{
		Point2D.Double randomPos = Util.randomPosDouble(minCoord, range, step) ;
		while (groundTypeAtPoint(new Point((int)randomPos.x, (int)randomPos.y)) != null)
		{
			randomPos = Util.randomPosDouble(minCoord, range, step) ;
		}
		return randomPos ;
	}
	
	protected Point2D.Double randomPosOnLandDouble()
	{
		Point2D.Double minCoord = new Point2D.Double(0, (int) (0.2*Screen.getMe().getSize().height)) ;
		Dimension range = new Dimension(Screen.getMe().mapSize().width, (int) ((1 - (float)(Sky.getHeight())/Screen.getMe().getSize().height) * Screen.getMe().getSize().height)) ;
		Dimension step = new Dimension(1, 1) ;

		return randomPosOnLandDouble(minCoord, range, step) ;
	}

	protected Point randomPosOnLand(Point minCoord, Dimension range, Dimension step)
	{
		Point randomPos = Util.randomPos(minCoord, range, step) ;
		while (groundTypeAtPoint(randomPos) != null)
		{
			randomPos = Util.randomPos(minCoord, range, step) ;
		}
		return randomPos ;
	}
	
	protected Point randomPosOnLand()
	{
		Point minCoord = new Point(0, (int) (0.2*Screen.getMe().getSize().height)) ;
		Dimension range = new Dimension(Screen.getMe().mapSize().width, (int) ((1 - (float)(Sky.getHeight())/Screen.getMe().getSize().height) * Screen.getMe().getSize().height)) ;
		Dimension step = new Dimension(1, 1) ;

		return randomPosOnLand(minCoord, range, step) ;
	}
	
	public Point randomPosInMap()
	{
		Point minCoord = new Point(0, (int) (0.2*Screen.getMe().getSize().height)) ;
		Dimension range = new Dimension(Screen.getMe().mapSize().width, (int) ((1 - (float)(Sky.getHeight())/Screen.getMe().getSize().height) * Screen.getMe().getSize().height)) ;
		
		return Util.randomPos(minCoord, range, new Dimension(1, 1)) ;
	}	
	
	public void calcDigItemChances()
	{
		double totalPotencial = 0 ;
		for (Item item : diggingItems.keySet())
		{
			totalPotencial += diggingItems.get(item) ;
		}
		
		for (Item item : diggingItems.keySet())
		{
			diggingItems.put(item, diggingItems.get(item) / totalPotencial) ;
		}
	}

	protected static List<List<Point>> groundRegionPointsFromJson(JSONObject json, GroundType key)
	{
		JSONArray polygons = (JSONArray) json.get(key.toString());
		
		if (polygons == null || polygons.isEmpty()) { return null ;}
		
		List<List<Point>> regionsPoints = new ArrayList<>();
		for (int i = 0 ; i <= polygons.size() - 1 ; i += 1)
		{
			JSONArray points = (JSONArray) polygons.get(i);
			List<Point> polygonPoints = new ArrayList<>() ;
			for (Object pointObj : points)
			{
				int x = ((Long) ((JSONObject) pointObj).get("x")).intValue();
				int y = ((Long) ((JSONObject) pointObj).get("y")).intValue() + Sky.getHeight();
				polygonPoints.add(new Point(x, y));
			}

			regionsPoints.add(polygonPoints) ;
		}

		return regionsPoints ;
	}

	protected static List<GroundRegion> groundRegionsFromJson(JSONObject json)
	{
		List<GroundRegion> groundRegions = new ArrayList<>() ;

		for (GroundType groundType : GroundType.values())
		{
			List<List<Point>> points = groundRegionPointsFromJson(json, groundType) ;

			if (points == null || points.isEmpty()) { continue ;}

			points.forEach(point -> groundRegions.add(new GroundRegion(groundType, point))) ;
		}

		return groundRegions ;
	}

 	public Set<Collider> allColliders()
 	{
 		Set<Collider> allColliders = new HashSet<>() ;
 		
 		if (buildings != null)
 		{
 			buildings.forEach(building -> allColliders.addAll(building.getColliders())) ;
 		}
 		
 		if (npcs != null)
 		{
 			npcs.forEach(npc -> allColliders.addAll(npc.getColliders())) ;
 		}
 		
 		if (mapElems != null)
 		{
 			mapElems.forEach(mapElem -> allColliders.addAll(mapElem.getColliders())) ; 			
 		}
 		
 		return allColliders ;
 	}

	public GroundType groundTypeAtPoint(Point pos)
	{
		if (!hasGroundTypes()) { return null ;}
		
		for (GroundRegion groundType : groundRegions)
		{
			if (!groundType.containsPoint(pos)) { continue ;}
			
			return groundType.getType() ;
		}
		
		return null ;
	}

	protected static int[] loadConnections(JSONObject map)
	{
		List<?> connectionIDs = (List<?>) (JSONArray) map.get("Connections") ;
		
		return connectionIDs.stream().mapToInt(i -> ((Number) i).intValue()).toArray() ;
	}
 	
	protected static List<NPC> loadNPCs(JSONObject map)
	{
		JSONArray listNPCs = (JSONArray) map.get("NPCs") ;
		List<NPC> npcs = new ArrayList<>() ;

		for (Object npcObj : listNPCs)
		{
			JSONObject npcJson = (JSONObject) npcObj ;
			int id = (int) (long) npcJson.get("id") ;
			JSONObject posJson = (JSONObject) npcJson.get("pos") ;
			double posX = (double) posJson.get("x") ;
			double posY = (double) posJson.get("y") ;
			NPC npc = NPC.getAll().get(id) ;
			npc.setPos(Screen.getMe().getPointWithinBorders(posX, posY)) ;
			npcs.add(npc) ;
		}

		return npcs ;
	}

 	public void displayElements(Point playerPos)
 	{ 		
 		if (mapElems == null) { return ;}
 		
 		mapElems.forEach(mapElem -> mapElem.display()) ;
 	}
 	
 	public void displayBuildings(Hitbox playerHitbox, Point playerPos, int cityID)
 	{
		if (buildings == null) { return ;}
		
		buildings.forEach(building -> building.display(playerHitbox, playerPos, cityID)) ;
 	}
	
	public void displayNPCs(Hitbox playerHitbox)
	{
		if (npcs == null) { return ;}

		npcs.forEach(npc -> npc.display(playerHitbox));
	}
	
	public void displayGroundTypes()
	{
 		if (groundRegions == null) { return ;}
 		
		groundRegions.forEach(groundType -> groundType.display()) ;
	}

	public void displayInfoWindow()
	{

		Point pos = new Point(200, 30) ;
		Dimension size = new Dimension(340, 420) ;
		Font font = new Font(Game.getMainFontName(), Font.BOLD, 11) ;
		Font largeFont = new Font(Game.getMainFontName(), Font.BOLD, 12) ;
		Font titleFont = new Font(Game.getMainFontName(), Font.BOLD, 15) ;
		
		GamePanel.getDP().drawImage(INFO_WINDOW_IMAGE, pos, Align.topLeft) ;
		
		Point titlePos = Util.translate(pos, size.width / 2 + 5, 13) ;
		GamePanel.getDP().drawText(titlePos, Align.center, 0, name, titleFont, Palette.colors[0]) ;
		
		Point diggingItemsPos = Util.translate(pos, 10, 43) ;
		GamePanel.getDP().drawText(diggingItemsPos, Align.centerLeft, 0, "Items de escavação", largeFont, Palette.colors[0]) ;
		diggingItemsPos.y += 14 ;
		for (Item item : diggingItems.keySet())
		{
			GamePanel.getDP().drawText(diggingItemsPos, Align.centerLeft, 0, item.getName(), font, Palette.colors[0]) ;
			diggingItemsPos.y += 10 ;
		}
		
		if (this instanceof FieldMap)
		{
			FieldMap fm = (FieldMap) this ;
			
			Point levelPos = Util.translate(titlePos, 0, 14) ;
			GamePanel.getDP().drawText(levelPos, Align.center, 0, "Nível " + String.valueOf(fm.getLevel()), largeFont, Palette.colors[6]) ;
			
			Point allItemsPos = Util.translate(pos, 160, 43) ;
			GamePanel.getDP().drawText(allItemsPos, Align.centerLeft, 0, "Items encontrados", largeFont, Palette.colors[0]) ;
			allItemsPos.y += 14 ;
			for (Item item : fm.getItems())
			{
				GamePanel.getDP().drawText(allItemsPos, Align.centerLeft, 0, item.getName(), font, Palette.colors[0]) ;
				allItemsPos.y += 10 ;
			}
			
			return ;
		}
		
		Point levelPos = Util.translate(titlePos, 0, 14) ;
		GamePanel.getDP().drawText(levelPos, Align.center, 0, "Nível 0", largeFont, Palette.colors[6]) ;

	}
 	
 	public void displayTudoEstaBem()
 	{
 		Point pos = new Point(500, 10) ;
 		Font font = new Font(Game.getMainFontName(), Font.BOLD, 13) ;
 		GamePanel.getDP().drawText(pos, Align.topLeft, 0, allIsGood, font, Palette.colors[19]) ;
 	}
	
 	public void display(Point pos, Align align, Scale scale)
 	{
 		GamePanel.getDP().drawImage(image, pos, scale, align) ;
 	}
 	
 	public void display()
 	{
		if (name == null) { Log.warn("trying to display map with no name") ; return ;}

 		if (name.equals("City of the animals"))
 		{
 			GamePanel.getDP().drawImage(image, Screen.getMe().getMapCenter(), new Scale(0.5, 0.5), Align.center) ;
 			return ;
 		}
 		
 		GamePanel.getDP().drawImage(image, Screen.getMe().getMapCenter(), Align.center) ;
 		
 		// if (name.equals("City of the archers") || name.equals("Forest 9") || name.equals("Forest 13"))
 		// {
 		// 	animations.display(GamePanel.getDP()) ;
 		// }
 		
 		if (name.equals("Forest 9"))
 		{
 			GamePanel.getDP().drawImage(DOCK_IMAGE, Screen.getMe().pos(0.6, 0.85), Align.centerLeft) ;
 			GamePanel.getDP().drawImage(BOAT_IMAGE, Screen.getMe().pos(0.75, 0.8), Align.centerLeft) ;
 		}
 	}

	@Override
	public String toString()
	{
		return "GameMap [name=" + name + ", continent=" + continent + ", connections=" + Arrays.toString(connections)
				+ "]";
	}	

}
