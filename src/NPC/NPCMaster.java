package NPC;

import java.awt.Point;

import liveBeings.Pet;
import liveBeings.Player;
import main.Game;

public class NPCMaster extends NPC
{

    public NPCMaster(String name, Point pos)
    {
        super(NPCJobs.master, name, pos);
    }

	protected void onEndInteraction()
	{
        if (Game.getPlayer().getSpellsTreeWindow().isOpen())
        {
            Game.getPlayer().switchOpenClose(Game.getPlayer().getSpellsTreeWindow()) ;
        }
	}

	public void act(Player player, Pet pet, String action)
	{
		if (50 <= player.getLevel() && player.getProJob() == 0 && currentMenuID == 3)
		{
			if (action == null) { return ;}

			if (actionIsForward(action))
			{
				player.setProJob(1 + selOption) ;
				player.addProSpells() ;
				player.getSpellsTreeWindow().enableTab2() ;
			}			
		}
		
		if (action == null) { return ;}
	
		if ((currentMenuID == 0 || currentMenuID == 5) && selOption == 0 && actionIsForward(action))
		{
			player.switchOpenClose(player.getSpellsTreeWindow()) ;
		}
    }
    
}
