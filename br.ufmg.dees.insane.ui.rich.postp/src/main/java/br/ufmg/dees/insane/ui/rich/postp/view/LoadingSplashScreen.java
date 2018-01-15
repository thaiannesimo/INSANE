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

package br.ufmg.dees.insane.ui.rich.postp.view;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Toolkit;

import javax.swing.JProgressBar;

/**
 * Class representing the SplashScreen of the application.
 * 
 * @author Flavio Fonseca, Roque Pitangueira
 * @since January 2004
 */
public final class LoadingSplashScreen extends JProgressBar {

  private static final long serialVersionUID = 1L;

  /** Message to be shown with the image. */
  private final String message = "Loading Files";

  private Toolkit toolkit;
  private static LoadingSplashScreen splash;
  private static int progressHeight = 25;
  private double progress;
  private Image offscreenImg;
  private Graphics offscreenGfx;
  private FontMetrics fm;
  private int progressCont = 100;

  /**
   * Singleton to guaratee that there will be only one instace in memory.
   */
  static {
    splash = new LoadingSplashScreen();
  }

  /**
   * The constructor of this class.
   */
  private LoadingSplashScreen() {
    setVisible(false);
    toolkit = Toolkit.getDefaultToolkit();
  }

  /**
   * LoadingSplashScreen.
   * @return The instance splash.
   */
  public static LoadingSplashScreen getInstance() {
    return splash;
  }

  /**
   * Method initSplash.
   */
  private void initSplash() {
    setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
    setBackground(Color.white);

    Font font = new Font("Dialog", Font.PLAIN, 10);
    setFont(font);
    fm = getFontMetrics(font);

    setSize(200, progressHeight);

    Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
    Dimension size = getSize();

    if (size.width > screenSize.width) {
      size.width = screenSize.width;
    }

    if (size.height > screenSize.height) {
      size.height = screenSize.height;
    }

    setVisible(true);
  }

  /**
   * The method initialize the splashscreen.
   */
  public void openSplash() {
    setCursor(new Cursor(Cursor.WAIT_CURSOR));
    initSplash();
  }

  /**
   * The method finish the splashscreen.
   */
  public void finish() {
    setVisible(false);
    remove(splash);
    splash = new LoadingSplashScreen();
  }

  /**
   * advance method.
   */
  public synchronized void advance() {
    progress += 1;
    repaint();
    // wait for it to be painted to ensure progress is updated continuously
    try {
      wait();
    } catch (InterruptedException ie) {
      //does nothing
    }
  }

  @Override
  public void update(Graphics g) {
    paint(g);
  }

  @Override
  public synchronized void paint(Graphics g) {
    Dimension size = getSize();

    if (offscreenImg == null) {
      offscreenImg = createImage(size.width, size.height);
      offscreenGfx = offscreenImg.getGraphics();
      offscreenGfx.setFont(getFont());
    }

    offscreenGfx.setColor(Color.gray);
    // offscreenGfx.drawRect(0,0,size.width -2,size.height-2);
    offscreenGfx.drawRect(0, 0, size.width - 2, progressHeight + 1);

    offscreenGfx.drawImage(null, 1, 1, this);

    // Obs: This should not be hardcoded
    offscreenGfx.setColor(new Color(168, 173, 189));
    offscreenGfx.fillRect(1, 1, (int) ((this.getWidth() - 2) * progress) / progressCont, progressHeight);

    offscreenGfx.setColor(Color.BLACK);
    offscreenGfx.drawString(message, (getWidth() - fm.stringWidth(message)) / 2, progressHeight - fm.getDescent() - 5);

    g.drawImage(offscreenImg, 0, 0, this);

    notify();

  }

  /**
   * The method return the progressCont.
   * 
   * @return Returns The progressCont.
   */
  public int getProgressCont() {
    return progressCont;
  }

  /**
   * The method set the field progressCont from the parameter progressCont.
   * 
   * @param progressCont The progressCont to set.
   */
  public void setProgressCont(int progressCont) {
    this.progressCont = progressCont;
  }

  /**
   * The method returns the toolkit.
   * 
   * @return the toolkit
   */
  public Toolkit getToolkit() {
    return toolkit;
  }

  /**
   * Set toolkit to toolkit.
   * 
   * @param toolkit the toolkit to set
   */
  public void setToolkit(Toolkit toolkit) {
    this.toolkit = toolkit;
  }

  /**
   * The method returns the splash.
   * 
   * @return the splash
   */
  public static LoadingSplashScreen getSplash() {
    return splash;
  }

  /**
   * Set splash to splash.
   * 
   * @param splash the splash to set
   */
  public static void setSplash(LoadingSplashScreen splash) {
    LoadingSplashScreen.splash = splash;
  }

  /**
   * The method returns the progress.
   * 
   * @return the progress
   */
  public double getProgress() {
    return progress;
  }

  /**
   * Set progress to progress.
   * 
   * @param progress the progress to set
   */
  public void setProgress(double progress) {
    this.progress = progress;
  }

  /**
   * The method returns the offscreenImg.
   * 
   * @return the offscreenImg
   */
  public Image getOffscreenImg() {
    return offscreenImg;
  }

  /**
   * Set offscreenImg to offscreenImg.
   * 
   * @param offscreenImg the offscreenImg to set
   */
  public void setOffscreenImg(Image offscreenImg) {
    this.offscreenImg = offscreenImg;
  }

  /**
   * The method returns the offscreenGfx.
   * 
   * @return the offscreenGfx
   */
  public Graphics getOffscreenGfx() {
    return offscreenGfx;
  }

  /**
   * Set offscreenGfx to offscreenGfx.
   * 
   * @param offscreenGfx the offscreenGfx to set
   */
  public void setOffscreenGfx(Graphics offscreenGfx) {
    this.offscreenGfx = offscreenGfx;
  }

  /**
   * The method returns the fm.
   * 
   * @return the fm
   */
  public FontMetrics getFm() {
    return fm;
  }

  /**
   * Set fm to fm.
   * 
   * @param fm the fm to set
   */
  public void setFm(FontMetrics fm) {
    this.fm = fm;
  }

  /**
   * The method returns the message.
   * 
   * @return the message
   */
  public String getMessage() {
    return message;
  }

  /**
   * The method returns the progressHeight.
   * 
   * @return the progressHeight
   */
  public static int getProgressHeight() {
    return progressHeight;
  }

}
