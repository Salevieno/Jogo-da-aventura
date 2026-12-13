package NPC;

import java.awt.Point;

import liveBeings.Pet;
import liveBeings.Player;
import windows.ElementalWindow;

public class NPCElemental extends NPC
{
    public NPCElemental(String name, Point pos)
    {
        super(NPCJobs.elemental, name, pos, new ElementalWindow());
    }

	protected void onEndInteraction() { }

	public void act(Player player, Pet pet, String action)
	{
		if (action == null) { return ;}

		if (currentMenuID == 0 & selOption == 0 & actionIsForward(action))
		{
			player.switchOpenClose(window) ;
		}
    }
}
