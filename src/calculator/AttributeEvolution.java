package calculator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import attributes.AttributeIncrease;
import liveBeings.Creature;
import liveBeings.CreatureData;
import liveBeings.CreatureType;
import liveBeings.Player;
import liveBeings.PlayerJobs;

public abstract class AttributeEvolution
{
    private static final Player knight = new Player("Player calculator", "", 0) ;
    private static final Player mage = new Player("Player calculator", "", 1) ;
    private static final Player archer = new Player("Player calculator", "", 2) ;
    private static final Player animal = new Player("Player calculator", "", 3) ;
    private static final Player thief = new Player("Player calculator", "", 4) ;
    private static final Map<PlayerJobs, Player> playerMap = Map.of(
        PlayerJobs.knight, knight,
        PlayerJobs.mage, mage,
        PlayerJobs.archer, archer,
        PlayerJobs.animal, animal,
        PlayerJobs.thief, thief
    ) ;

    public static void printPlayerPowerEvolution()
    {
        Map<PlayerJobs, List<Integer>> powerEvolutionMap = playerPowerEvolution() ;

        System.out.println("Level\t") ;
        for (PlayerJobs job : PlayerJobs.getJobs())
        {
            System.out.print(job + "\t") ;
        }
        System.out.println() ;
        for (int i = 0 ; i < Player.MAX_LEVEL ; i++)
        {
            System.out.print((i + 1) + "\t") ;
            for (PlayerJobs job : PlayerJobs.getJobs())
            {
                System.out.print(powerEvolutionMap.get(job).get(i) + "\t") ;
            }
            System.out.println() ;
        }
    }

    
    public static void printCreaturePowerEvolution()
    {
        List<Integer> avrPowerAtLevelEasy = new ArrayList<>() ;
        List<Integer> avrPowerAtLevelMedium = new ArrayList<>() ;
        List<Integer> avrPowerAtLevelHard = new ArrayList<>() ;

//         Creature c0 = new Creature(CreatureType.getAll().get(0)) ;
// System.out.println(c0.getPA());
// System.out.println(c0.getBA());
// System.out.println(c0.totalPower());

// System.out.println("///////////////////////");

// System.out.println(knight.getPA());
// System.out.println(knight.getBA());
// System.out.println(knight.totalPower());

//         System.out.println("Creature level\tPower") ;

        // precisa desabilitar a checagem de criação de criaturas em duplicidade
        CreatureData.create(0.3) ;
        for (int i = 0 ; i <= 109 - 1 ; i += 1)
        {
            int level = i ;
            int avrPowerAtLevel = (int) CreatureType.getAll().stream().filter(ct -> ct.getLevel() == level).mapToInt(ct -> new Creature(ct).totalPower()).average().orElse(0) ;
            avrPowerAtLevelEasy.add(avrPowerAtLevel) ;
        }

        CreatureData.create(0.7) ;
        for (int i = 0 ; i <= 109 - 1 ; i += 1)
        {
            int level = i ;
            int avrPowerAtLevel = (int) CreatureType.getAll().stream().filter(ct -> ct.getLevel() == level).mapToInt(ct -> new Creature(ct).totalPower()).average().orElse(0) ;
            avrPowerAtLevelMedium.add(avrPowerAtLevel) ;
        }

        CreatureData.create(1.0) ;
        for (int i = 0 ; i <= 109 - 1 ; i += 1)
        {
            int level = i ;
            int avrPowerAtLevel = (int) CreatureType.getAll().stream().filter(ct -> ct.getLevel() == level).mapToInt(ct -> new Creature(ct).totalPower()).average().orElse(0) ;
            avrPowerAtLevelHard.add(avrPowerAtLevel) ;
        }

        for (int i = 0 ; i <= 109 - 1 ; i += 1)
        {
            System.out.println((i + 1) + ";" + avrPowerAtLevelEasy.get(i) + ";" + avrPowerAtLevelMedium.get(i) + ";" + avrPowerAtLevelHard.get(i)) ;
        }
    }

    private static Map<PlayerJobs, List<Integer>> playerPowerEvolution()
    {
        Map<PlayerJobs, List<Integer>> powerEvolutionMap = new HashMap<>() ;
        List<Integer> powerEvolution ;

        for (PlayerJobs job : PlayerJobs.getJobs())
        {
            powerEvolution = new ArrayList<>() ;
            Player player = playerMap.get(job) ;
            for (int i = 0 ; i < Player.MAX_LEVEL ; i++)
            {
                powerEvolution.add(player.totalPower()) ;
                incAttAvr(player) ;
            }
            powerEvolutionMap.put(job, powerEvolution) ;
        }

        return powerEvolutionMap ;
    }

    private static void incAttAvr(Player player)
    {
        if (player.getLevel() == Player.MAX_LEVEL) { return ;}

        AttributeIncrease attInc = player.getAttInc() ;

		player.setLevel(player.getLevel() + 1) ;
		player.getPA().getLife().incMaxValue(attInc.getIncrement().getLife() * attInc.getChance().getLife()) ;
		player.getPA().getMp().incMaxValue(attInc.getIncrement().getMP() * attInc.getChance().getMP()) ;
		player.getBA().getPhyAtk().incBaseValue(attInc.getIncrement().getPhyAtk() * attInc.getChance().getPhyAtk()) ;
		player.getBA().getMagAtk().incBaseValue(attInc.getIncrement().getMagAtk() * attInc.getChance().getMagAtk()) ;
		player.getBA().getPhyDef().incBaseValue(attInc.getIncrement().getPhyDef() * attInc.getChance().getPhyDef()) ;
		player.getBA().getMagDef().incBaseValue(attInc.getIncrement().getMagDef() * attInc.getChance().getMagDef()) ;
		player.getBA().getAgi().incBaseValue(attInc.getIncrement().getAgi() * attInc.getChance().getAgi()) ;
		player.getBA().getDex().incBaseValue(attInc.getIncrement().getDex() * attInc.getChance().getDex()) ;
		player.getPA().getExp().incMaxValue(Player.calcExpToLevelUp(player.getLevel())) ;
		player.getPA().getLife().setToMaximum() ;
		player.getPA().getMp().setToMaximum() ;
		player.setAttPoints(player.getAttPoints() + 2) ;
    }
}
