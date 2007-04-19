package br.ufmg.dees.insane.ui.rich.prep.view.dialog;

import java.awt.Canvas;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.MediaTracker;
import java.awt.Toolkit;
import java.net.URL;
import java.net.URLClassLoader;

/**
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 11/04/2007
 */ 
public class LoadImage extends Canvas {

	private static final long serialVersionUID = 1L;
	private Image image;
	private int width, height;

//	****************************************************************************

	public LoadImage(String imgNome)
	{
		URLClassLoader urlLoader = (URLClassLoader)this.getClass().getClassLoader();
		URL fileLoc = urlLoader.findResource("br/ufmg/dees/insane/ui/rich/prep/view/images/" + imgNome);
		image = Toolkit.getDefaultToolkit().getImage(fileLoc);

		MediaTracker traker = new MediaTracker(this);
		traker.addImage(image, 0);
		try {
			traker.waitForID(0);
		}
		catch (Exception e){
			e.printStackTrace();
		}

		width  = image.getWidth(this);
		height = image.getHeight(this);
		setSize(width,height);
	}

//	****************************************************************************

	public void paint( Graphics g )
	{
		g.drawImage(image, 0, 0, width, height, this);
	}
	
//	****************************************************************************
}

