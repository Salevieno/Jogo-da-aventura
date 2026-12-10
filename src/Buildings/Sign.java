package Buildings;

import java.awt.Font;
import java.awt.Image;
import java.awt.Point;
import java.util.List;

import graphics.Align;
import graphics.Scale;
import graphics.UtilAlignment;
import graphics2.Draw;
import main.Game;
import main.GamePanel;
import main.ImageLoader;
import main.LoadingGame;
import main.Palette;
import main.Path;
import utilities.Util;

public class Sign
{
	private final Point pos ;
	private int cityID ;

	private static final Image IMAGE = ImageLoader.loadImage(Path.BUILDINGS_IMG + "Sign.png") ;
	private static final Image BOARD_IMAGE = ImageLoader.loadImage(Path.BUILDINGS_IMG + "SignBoard.png") ;
	private static final Font MSG_FONT = new Font(Game.getMainFontName(), Font.BOLD, 13) ;
    private static final List<String> TEXT_KEYS = List.of("j6sp2c","9gmtlr","9ut3lc","futuzt","k0bvp5");
    private static List<String> text = LoadingGame.loadText(Game.getLanguageDefault(), "signMessages", TEXT_KEYS) ;

	public Sign(Point pos, int cityID)
	{
		this.pos = pos ;
        this.cityID = cityID ;
	}

	private boolean isInside(Point pos)
	{
		Point topLeftPos = UtilAlignment.getPosAt(this.pos, Align.center, Align.topLeft, Util.getSize(IMAGE)) ;
		return Util.isInside(pos, topLeftPos, Util.getSize(IMAGE)) ;
	}

    public static void updateText(String language)
    {
        System.out.println(language);
        text = LoadingGame.loadText(language, "signMessages", TEXT_KEYS) ;
        System.out.println(text);
    }

	private void displaySignMessage()
	{
		Point boardPos = Util.translate(pos, IMAGE.getWidth(null), 0) ;
		int paddingX = 12 ;
		int paddingY = 5 ;
		Point messagePos = Util.translate(boardPos, paddingX, paddingY) ;
		int maxTextLength = BOARD_IMAGE.getWidth(null) - paddingX ;
		GamePanel.getDP().drawImage(BOARD_IMAGE, boardPos, Align.topLeft, 0.85) ;
		Draw.fitText(messagePos, MSG_FONT.getSize() + 2, Align.topLeft, text.get(cityID), MSG_FONT, maxTextLength, Palette.colors[0]) ;	
	}
    
	public void display(Point playerPos)
	{
		GamePanel.getDP().drawImage(IMAGE, pos, Scale.unit, Align.center) ;
		if (isInside(playerPos))
        {
			displaySignMessage() ;
		}
    }
}
