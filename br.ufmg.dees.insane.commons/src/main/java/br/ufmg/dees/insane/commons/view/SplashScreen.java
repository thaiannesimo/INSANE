/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */
package br.ufmg.dees.insane.commons.view;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.MediaTracker;
import java.awt.Toolkit;
import java.awt.Window;
import java.util.Locale;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.InsaneProperties;

/**
 * Class representing the SplashScreen of the application.
 * 
 * @author Flavio Fonseca, Roque Pitangueira
 * @since January 2004
 */
public final class SplashScreen extends Window {

	private static final long serialVersionUID = 1L;

	private Locale currentLocale;

	/** Message to be show with the image. */
	private String message;
	
	private String versionMessage;

	/** Image to be show in the SplashScreen. */
	private Image splashImage;
	
	private final Toolkit toolkit;
	private static SplashScreen splash;
	//private static final int PROGRESS_HEIGHT = 10;
	private static final int PROGRESS_HEIGHT = 0;
	private int progress;
	private Image offscreenImg;
	private Graphics offscreenGfx;
	private FontMetrics fm;
	private final InsaneProperties properties = new InsaneProperties();

	/**
	 * Singleton to guaratee that there will be only one instace in memory.
	 */
	static {
		splash = new SplashScreen();
	}

	/**
	 * Constructor.
	 */
	private SplashScreen() {
		super(new Frame());
		setVisible(false);
		splashImage = null;
		toolkit = Toolkit.getDefaultToolkit();
	}

	/**
	 * Returns an instance of the SplashScreen.
	 * @return an instance of the SplashScreen
	 */
	public static SplashScreen getInstance() {
		return splash;
	}

	/**
	 * Method initSplash.
	 */
	private void initSplash() {
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.Commons", currentLocale);
		versionMessage = bundle.getString("gVersion") + " " + properties.getVersion();
		message = bundle.getString("gLoading") + " INSANE";

		setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
		setBackground(Color.white);

		//Font font = new Font("Dialog", Font.PLAIN, 10);
		Font font = new Font("Dialog", Font.PLAIN, 15);
		
		setFont(font);
		fm = getFontMetrics(font);

		// Loads image into memory
		MediaTracker media = new MediaTracker(this);
		splashImage = toolkit.getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SplashScreen.jpg"));
		

		if (splashImage != null) {
			media.addImage(splashImage, 0);

			try {
				media.waitForID(0);
			} catch (InterruptedException ie) {
			}
		}

		// Sets SplashScreen's size and position
		setSize(splashImage.getWidth(this), splashImage.getHeight(this) + PROGRESS_HEIGHT);

		Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
		Dimension size = getSize();

		if (size.width > screenSize.width) {
			size.width = screenSize.width;
		}

		if (size.height > screenSize.height) {
			size.height = screenSize.height;
		}

		setLocation((screenSize.width - size.width) / 2, (screenSize.height - size.height) / 2);
		setVisible(true);
	}

	/**
	 * Opens splash.
	 */
	public void openSplash() {

		setCursor(new Cursor(Cursor.WAIT_CURSOR));
		initSplash();

	}

	/**
	 * Finishes splash.
	 */
	public void finish() {
		setVisible(false);
		dispose();
	}

	/**
	 * Advances splash.
	 */
	public synchronized void advance() {
		progress++;
		repaint();

		// wait for it to be painted to ensure progress is updated continuously
		try {
			wait();
		} catch (InterruptedException ie) {
		}
	}

	/** {@inheritDoc} */
	@Override
	public void update(Graphics g) {
		paint(g);
	}

	/** {@inheritDoc} */
	@Override
	public synchronized void paint(Graphics g) {
		Dimension size = getSize();

		if (offscreenImg == null) {
			offscreenImg = createImage(size.width, size.height);
			offscreenGfx = offscreenImg.getGraphics();
			offscreenGfx.setFont(getFont());
		}

		//offscreenGfx.setColor(Color.gray);
		//offscreenGfx.drawRect(0, 0, size.width - 1, size.height - 1);
		offscreenGfx.setColor(Color.BLACK);
		
		
		//offscreenGfx.drawImage(splashImage, 1, 1, this);
		offscreenGfx.drawImage(splashImage, 0, 0, this);
		
		offscreenGfx.drawRect(0, 0, size.width - 1, size.height - 1);
		
		// Obs: This should not be hardcoded
		offscreenGfx.setColor(new Color(168, 173, 189));
		//offscreenGfx.fillRect(1, splashImage.getHeight(this) + 1, ((this.getWidth() - 2) * progress) / 3, PROGRESS_HEIGHT);

		//offscreenGfx.setColor(Color.BLACK);

		//offscreenGfx.drawString(message, (getWidth() - fm.stringWidth(message)) / 2, splashImage.getHeight(this) + PROGRESS_HEIGHT + 1 - fm.getDescent() - 5);
		
		//Teste
		offscreenGfx.setColor(Color.WHITE);
		offscreenGfx.drawString(versionMessage, 20, splashImage.getHeight(this) - 2 * fm.getDescent() - 35);
		offscreenGfx.drawString(message, 20, splashImage.getHeight(this) - fm.getDescent() - 15);
		
		g.drawImage(offscreenImg, 0, 0, this);

		notify();

	}

	/** {@inheritDoc} */
	@Override
	public void setLocale(Locale loc) {
		currentLocale = loc;
	}

}
