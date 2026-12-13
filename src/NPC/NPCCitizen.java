package NPC;

import java.awt.Point;

import liveBeings.Pet;
import liveBeings.Player;

public class NPCCitizen extends NPC
{
    public NPCCitizen(String name, Point pos)
    {
        super(NPCJobs.citizen, name, pos) ;
    }

	protected void onEndInteraction() { }

	public void act(Player player, Pet pet, String action) { }    
}
