package calculator;

import java.awt.Font;
import java.awt.Point;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import NPC.NPC;
import NPC.NPCQuest;
import components.Quest;
import graphics.Align;
import graphics.Scale;
import graphics2.Draw;
import items.Item;
import items.Recipe;
import main.Game;
import main.GamePanel;
import main.Palette;
import maps.FieldMap;
import maps.GameMap;
import utilities.Util;

public abstract class GlobalData
{
	protected static final Font STD_FONT = new Font(Game.getMainFontName(), Font.BOLD, 10) ;
	protected static final Font TITLE_FONT = new Font(Game.getMainFontName(), Font.BOLD, 13) ;
	protected static final Font SUBTITLE_FONT = new Font(Game.getMainFontName(), Font.BOLD, 12) ;
	public static Map<GameMap, List<Item>> getItemsInMaps()
	{
		Map<GameMap, List<Item>> itemsInMaps = new LinkedHashMap<>() ;

		for (GameMap map : GameMap.getAllMaps())
		{
			List<Item> items = new ArrayList<>() ;
			if (map instanceof FieldMap)
			{
				items.addAll(((FieldMap) map).getItems()) ;
			}
			itemsInMaps.put(map, items) ;
		}

		return itemsInMaps ;
	}

	public static Map<GameMap, List<Quest>> getQuestsInMaps()
	{
		Map<GameMap, List<Quest>> questsInMaps = new LinkedHashMap<>() ;

		for (GameMap map : GameMap.getAllMaps())
		{
			List<Quest> quests = new ArrayList<>() ;
			for (NPC npc : map.getAllNPCs())
			{
				if (!(npc instanceof NPCQuest)) { continue ;}

				int questID = ((NPCQuest) npc).getQuestID() ;
				Quest quest = Quest.getAll().get(questID) ;
				quests.add(quest) ;
			}
			questsInMaps.put(map, quests) ;
		}

		return questsInMaps ;
	}

	public static void printRecipes(boolean printItemNames)
	{
		for (Recipe recipe : Recipe.getAll())
		{
			StringBuilder output = new StringBuilder() ;
			appendItems(output, recipe.getIngredients(), printItemNames) ;
			output.append(" -> ") ;
			appendItems(output, recipe.getProducts(), printItemNames) ;
			System.out.println(output) ;
		}
	}

	private static void appendItems(StringBuilder output, Map<Item, Integer> items, boolean printItemNames)
	{
		String separator = "" ;
		for (Map.Entry<Item, Integer> entry : items.entrySet())
		{
			Item item = entry.getKey() ;
			output.append(separator)
					.append(entry.getValue())
					.append(" ")
					.append(printItemNames ? item.getName() : item.getId()) ;
			separator = ", " ;
		}
	}

    public void displayInfo(GameMap map, Scale scale, Point topLeft, boolean displayCreatures, boolean displayItems)
    {
        Point infoPos = Util.translate(topLeft, 4, 4) ;
        String level = "N/A" ;
        String creatureIDs = "N/A" ;
        String itemIDs = "N/A" ;

        if (map instanceof FieldMap)
        {
            FieldMap fieldMap = (FieldMap) map ;
            level = String.valueOf(fieldMap.getLevel()) ;
            creatureIDs = fieldMap.getCreatures().stream()
                    .map(creature -> String.valueOf(creature.getType().getID()))
                    .toList().toString() ;
            itemIDs = fieldMap.getItems().stream()
                    .map(item -> item.getId())
                    .sorted()
                    .toList().toString() ;
        }

        List<String> info = List.of(
                "id: " + map.getID(),
                "nome: " + map.getName(),
                "nível: " + level) ;
        
        if (displayCreatures)
        {
            info.add("criaturas: " + creatureIDs) ;
        }

        if (displayItems)
        {
            info.add("itens: " + itemIDs) ;
        }

        for (int i = 0 ; i <= info.size() - 1; i += 1)
        {
            Point linePos = Util.translate(infoPos, 0, i * (STD_FONT.getSize() + 2)) ;
            GamePanel.getDP().drawText(linePos, Align.topLeft, 0, info.get(i), STD_FONT, Palette.colors[0]) ;
        }
        Draw.fitText(Util.translate(infoPos, 0, info.size() * (STD_FONT.getSize() + 2)), Align.topLeft, "criaturas: " + creatureIDs, STD_FONT, (int) (map.getimage().getWidth(null) * scale.x), Palette.colors[0]);
    }
}
