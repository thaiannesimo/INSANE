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

package br.ufmg.dees.insane.commons.dialogs;

import br.ufmg.dees.insane.commons.InsaneProperties;
import br.ufmg.dees.insane.commons.view.InsaneInterface;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;
import java.util.StringTokenizer;
import java.util.Vector;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

/**
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since July 2004
 */
public class AboutDialog extends EnhancedDialog {

  private static final long serialVersionUID = 1L;
  private final JButton close;

  /**
   * Constructor.
   * 
   * @param parent The parent InsaneInterface
   */
  public AboutDialog(InsaneInterface parent) {
    super(parent, "", true);

    ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.ui.rich.full.langpack.UiRichFull",
        parent.getLocale());

    this.setTitle(bundle.getString("aboutTitle"));
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    JPanel content = new JPanel(new BorderLayout());
    content.setBorder(new EmptyBorder(12, 12, 12, 12));
    setContentPane(content);

    content.add(BorderLayout.CENTER, new AboutPanel(parent));

    JPanel buttonPanel = new JPanel();
    buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.X_AXIS));
    buttonPanel.setBorder(new EmptyBorder(12, 0, 0, 0));

    buttonPanel.add(Box.createGlue());
    close = new JButton(bundle.getString("aboutClose"));
    close.addActionListener(new ActionHandler());
    getRootPane().setDefaultButton(close);
    buttonPanel.add(close);
    buttonPanel.add(Box.createGlue());
    content.add(BorderLayout.SOUTH, buttonPanel);

    pack();
    setResizable(false);
    setLocationRelativeTo(parent);
    this.setVisible(true);
  }

  /** ok() method. */
  @Override
  public void ok() {
    dispose();
  }

  /** cancel() method. */
  @Override
  public void cancel() {
    dispose();
  }

  /**
   * A implementation of ActionListener.
   *
   */
  class ActionHandler implements ActionListener {

    /** {@inheritDoc} */
    public void actionPerformed(ActionEvent evt) {
      dispose();
    }
  }

  /**
   * A JComponent implementation to the Help About panel.
   *
   */
  static class AboutPanel extends JComponent {

    private static final long serialVersionUID = 1L;

    private final InsaneInterface parent;
    private final ImageIcon image;
    private final Vector<String> text;
    private int scrollPosition;
    private final AnimationThread thread;
    private int maxWidth;
    private final FontMetrics fm;

    public static final int TOP = 5;
    public static final int BOTTOM = 130;
    public static final int LEFT = 200;

    /**
     * The constructor.
     * 
     * @param parent The parent InsaneInterface
     */
    AboutPanel(InsaneInterface parent) {
      this.parent = parent;
      setFont(new Font("Dialog", Font.PLAIN, 15));
      fm = getFontMetrics(getFont());

      setForeground(new Color(96, 96, 96));
      image = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane.jpg"));

      setBorder(new MatteBorder(1, 1, 1, 1, Color.gray));

      text = new Vector<String>(50);

      String str = InsaneProperties.getAboutText(parent.getLocale());
      StringTokenizer st = new StringTokenizer(str, "||");
      while (st.hasMoreTokens()) {
        String line = st.nextToken();
        text.addElement(line);
        maxWidth = Math.max(maxWidth, fm.stringWidth(line) + 10);
      }

      scrollPosition = -270;

      thread = new AnimationThread();
    }

    /** {@inheritDoc} */
    @Override
    public void paintComponent(Graphics g) {
      g.setColor(Color.BLACK);

      image.paintIcon(this, g, 1, 1);

      FontMetrics fm = g.getFontMetrics();

      ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.Commons",
          parent.getCurrentLocale());
      String version = bundle.getString("gVersion") + " " + InsaneProperties.getVersion();
      g.setFont(new Font("Dialog", Font.PLAIN, 15));
      g.setColor(Color.WHITE);
      g.drawString(version, 20, image.getIconHeight() - fm.getDescent() - 15);

      g = g.create((getWidth() + LEFT - maxWidth) / 2, TOP, maxWidth, getHeight() - TOP - BOTTOM);

      int height = fm.getHeight();
      int firstLine = scrollPosition / height;

      int firstLineOffset = height - scrollPosition % height;
      int lines = (getHeight() - TOP - BOTTOM) / height;

      int y = firstLineOffset;

      // g.setFont(new Font("Dialog", Font.PLAIN, 10));
      g.setColor(Color.BLACK);

      for (int i = 0; i <= lines; i++) {
        if (i + firstLine >= 0 && i + firstLine < text.size()) {
          String line = text.get(i + firstLine);
          g.drawString(line, (maxWidth - fm.stringWidth(line)) / 2, y);
        }
        y += fm.getHeight();
      }
    }

    /** {@inheritDoc} */
    @Override
    public Dimension getPreferredSize() {
      return new Dimension(1 + image.getIconWidth(), 1 + image.getIconHeight());
    }

    /** {@inheritDoc} */
    @Override
    public void addNotify() {
      super.addNotify();
      thread.start();
    }

    /** {@inheritDoc} */
    @Override
    public void removeNotify() {
      super.removeNotify();
      thread.kill();
    }

    /**
     * A class representing the help animation.
     *
     */
    class AnimationThread extends Thread {
      private boolean running = true;

      /**
       * The constructor.
       */
      AnimationThread() {
        super("About box animation thread");
        setPriority(Thread.MIN_PRIORITY);
      }

      /** {@inheritDoc} */
      public void kill() {
        running = false;
      }

      /** {@inheritDoc} */
      @Override
      public void run() {
        FontMetrics fm = getFontMetrics(getFont());
        int max = (text.size() * fm.getHeight());

        while (running) {
          scrollPosition += 2;

          if (scrollPosition > max) {
            scrollPosition = -250;
          }
          try {
            Thread.sleep(100);
          } catch (Exception e) {
          }

          repaint(LEFT + getWidth() / 2 - maxWidth, TOP, maxWidth * 2, getHeight() - TOP - BOTTOM);
        }
      }

    }

  }

}
