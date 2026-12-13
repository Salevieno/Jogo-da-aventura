package main;

import java.awt.Point;

import Buildings.Sign;
import NPC.NPC;
import components.Quest;
import graphics.Align;
import graphics2.Draw;
import liveBeings.LiveBeing;
import liveBeings.Pterodactile;
import liveBeings.Statistics;
import maps.GameMap;
import windows.AttributesWindow;
import windows.BagWindow;
import windows.ForgeWindow;
import windows.HintsWindow;
import windows.PlayerAttributesWindow;

public class Settings
{
    private boolean musicIsOn ;
    private boolean soundEffectsAreOn ;
    private boolean showAtkRange ;
    private int attDisplay ;
    private int damageAnimation ;
    private String language ;

    public Settings(boolean musicIsOn, boolean soundEffectsAreOn, boolean showAtkRange, int attDisplay, int damageAnimation)
    {
        this.musicIsOn = musicIsOn ;
        this.soundEffectsAreOn = soundEffectsAreOn ;
        this.showAtkRange = showAtkRange ;
        this.attDisplay = attDisplay ;
        this.damageAnimation = damageAnimation ;
        this.language = Game.getLanguageDefault() ;
    }

    public void update(int item)
    {
		if (item == 0)
		{
			musicIsOn = !musicIsOn ;
            if (musicIsOn)
            {
                Game.getPlayer().getMap().getMusic().start() ;
            }
            else
            {
                Game.getPlayer().getMap().getMusic().stop() ;
            }
		}
		if (item == 1)
		{
			soundEffectsAreOn = !soundEffectsAreOn ;
		}
		if (item == 2)
		{
			showAtkRange = !showAtkRange ;
		}
		if (item == 3)
		{
			attDisplay = (attDisplay + 1) % 2 ;
            Game.getPlayer().updateAttributeBarStyle(attDisplay) ;
		}
		if (item == 4)
		{
			damageAnimation = (damageAnimation + 1) % 4 ;
			LiveBeing.updateDamageAnimation(damageAnimation) ;
		}
		if (item == 5)
		{
			GameFrame.getMe().switchFullscreen() ;
		}
        if (item == 6)
        {
            language = Game.getLanguages().get((Game.getLanguages().indexOf(language) + 1) % Game.getLanguages().size()) ;

            // TODO incluir demais textos
            // Items
            // Criaturas
            GameMap.updateText(language) ;
            BagWindow.updateText(language) ;
            ForgeWindow.updateText(language) ;
            HintsWindow.updateText(language) ;
            AttributesWindow.updateText(language) ;
            PlayerAttributesWindow.updateText(language) ;
            Sign.updateText(language) ;
            Statistics.updateText(language) ;
            NPC.updateText(language) ;
            Quest.updateText(language) ;
            Pterodactile.updateText(language) ;
        }
    }

    public void displaySetting(int item, Point pos, Align align)
    {
        switch (item)
        {
            case 0:
                Draw.settingSwitch(pos, align, musicIsOn) ;
                return ;
            case 1:
                Draw.settingSwitch(pos, align, soundEffectsAreOn) ;
                return ;
            case 2:
                Draw.settingSwitch(pos, align, showAtkRange) ;
                return ;
            case 3:
                Draw.settingBars(pos, align, 60, attDisplay, 2) ;
                return ;
            case 4:
                Draw.settingBars(pos, align, 60, damageAnimation, 4) ;
                return ;
            case 5:
                Draw.settingSwitch(pos, align, GameFrame.isFullscreen()) ;
                return ;
            case 6:
                Draw.settingBars(pos, align, 60, Game.getLanguages().indexOf(language), Game.getLanguages().size()) ;
            default:
                return ;
        }
    }

    public boolean getMusicIsOn() {return musicIsOn ;}
    public boolean getSoundEffectsAreOn() {return soundEffectsAreOn ;}
    public boolean getShowAtkRange() {return showAtkRange ;}
    public int getAttDisplay() {return attDisplay ;}
    public int getDamageAnimation() {return damageAnimation ;}
    public String getLanguage() { return language ;}    
}
