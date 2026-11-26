package NPC;

import java.awt.Point;
import java.util.List;

import animations.MessageAnimation;
import components.Quest;
import liveBeings.Pet;
import liveBeings.Player;
import main.Palette;
import screen.Screen;

public class NPCQuest extends NPC
{
    private final int questID ;
    public NPCQuest(String name, Point pos, List<NPCMenu> menus, int questID)
    {
        super(NPCJobs.questExp, name, pos, menus);

        this.questID = questID ;
    }

	public int getQuestID() { return questID ;}

	protected void onEndInteraction() { }

	public void act(Player player, Pet pet, String action)
	{
		if (action == null) { return ;}

        Quest quest = Quest.getAll().get(questID) ;

		if (actionIsForward(action) && currentMenuID == 0 && selOption == 0)
		{
			if (!player.getQuests().contains(quest))
			{
				quest.checkCompletion(player.getBag()) ;
				if (!quest.isRepeatable() && quest.isComplete())
				{
					quest.complete(player.getBag(), player.getPA(), player.getQuestSkills()) ;
					return ;
				}
				
				MessageAnimation.start(Screen.getMe().pos(0.84, 0.22), "Quest " + quest.getName() + " obtained!", Palette.colors[4]) ;
				player.getQuests().add(quest) ;
			}
			
			quest.checkCompletion(player.getBag()) ;
			
			if (!quest.isComplete()) { return ; }
			
			quest.complete(player.getBag(), player.getPA(), player.getQuestSkills()) ;
			player.getQuests().remove(quest) ;			
		}		
	}
}
