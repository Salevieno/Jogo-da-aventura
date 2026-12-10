package test;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import items.Fab;
import items.Item;
import items.Recipe;
import main.Game;

public class ItemUsageTest
{
	@Test
	void everyFabricationItemIsUsedInARecipe()
	{
		if (Item.getAllItems().isEmpty())
		{
			Item.load(Game.getLanguageDefault());
		}
		if (Recipe.getAll().isEmpty())
		{
			Recipe.load(Item.getAllItems());
		}

		List<Fab> unusedItems = new ArrayList<>();
		for (Fab item : Fab.getAll())
		{
			if (item != null && Recipe.getAll().stream().noneMatch(recipe -> recipe.ingredientsContain(item)))
			{
				unusedItems.add(item);
			}
		}

		String unusedItemsList = unusedItems.stream()
				.map(item -> item.getId() + " - " + item.getName())
				.collect(Collectors.joining(", "));
		assertTrue(unusedItems.isEmpty(), "Itens Fabrication sem uso como ingrediente em receitas: " + unusedItemsList);
	}
}
