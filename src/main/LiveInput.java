package main;

import java.awt.Font;
import java.awt.Image;
import java.awt.Point;

import graphics.Align;
import graphics.Scale;
import utilities.Util;

public class LiveInput
{
    private Point centerLeftPos ;
    private Point textPos ;
	private String text = "" ;
	private Font font = new Font(Game.getMainFontName(), Font.BOLD, 10) ;
    private static Image image = ImageLoader.loadImage(Path.UI_IMG + "LiveInput.png") ;

    public LiveInput(Point centerLeftPos)
    {
        this.centerLeftPos = centerLeftPos ;
        this.textPos = Util.translate(centerLeftPos, 20, 0) ;
    }
	
	public String getText() { return text ;}
	
	public void addChar(char newChar) { text += newChar ;}
	
	public void removeChar(char newChar) { text = text.substring(0, text.length() - 1) ;}
	
	public void clearText() { text = "" ;}
	
	public void receiveInput(String action)
	{
        if (action == null) { return ;}
		if (action.equals("Enter") || action.equals("LeftClick") || action.equals("MouseRightClick")) { return ;}

		Character newChar = action.toCharArray()[0] ;
		if (action.equals("Backspace"))
		{
			if (!text.isEmpty())
			{
				removeChar(newChar) ;
			}
			return ;
		}
		
		addChar(newChar) ;
	}
	
	public void display()
	{
		int offsetX = GamePanel.calcTextSize(text, font).width + 2 ;
        Point lineTop = Util.translate(textPos, offsetX, -font.getSize() / 2) ;
        Point lineBottom = Util.translate(textPos, offsetX, font.getSize() / 2) ;

        GamePanel.getDP().drawImage(image, centerLeftPos, 0, Scale.unit, Align.centerLeft) ;
		GamePanel.getDP().drawText(textPos, Align.centerLeft, text, font, Palette.colors[0]) ;
		GamePanel.getDP().drawLine(lineBottom, lineTop, 2, Palette.colors[0]) ;
	}
}
