package NPC;

import java.awt.Point;

import liveBeings.Pet;
import liveBeings.Player;
import main.Game;

public class NPCSaver extends NPC
{
    public NPCSaver(String name, Point pos)
	{
		super(NPCJobs.saver, name, pos);
    }

	protected void onEndInteraction() { }
	
	public void act(Player player, Pet pet, String action)
	{
		
		if (action == null) { return ;}
		
		if (actionIsForward(action) & currentMenuID == 1)
		{
			int slot = selOption + 1 ;
	        player.save(slot) ;
	        Game.setSaveSlotInUse(slot) ;
		}

    }
    
}
