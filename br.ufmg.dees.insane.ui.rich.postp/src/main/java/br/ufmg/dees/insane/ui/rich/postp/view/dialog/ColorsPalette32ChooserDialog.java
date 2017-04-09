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

package br.ufmg.dees.insane.ui.rich.postp.view.dialog;

import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.view.jogl.ViewState;
import br.ufmg.dees.insane.ui.rich.postp.ColorsPalette;
import br.ufmg.dees.insane.ui.rich.postp.GeneralInternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JPanel;

/**
 * A class representing creation dialog on screen.<br>
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since september 2004
 */
public class ColorsPalette32ChooserDialog extends JDialog {

  private static final long serialVersionUID = 1L;

  private final ResourceBundle bundle;
  private final GeneralInternalInterfacePostp parent;
  private final JPanel contentPane;
  private final JButton okButton;
  private final JButton cancelButton;
  private final JCheckBox full32ColorsPaletteCheckBox = new JCheckBox("Full Palette");
  private final JCheckBox bwr32ColorsPaletteCheckBox = new JCheckBox("RWB Palette");
  private final JCheckBox grayScale32ColorsPaletteCheckBox = new JCheckBox("Gray Palette");
  private final ViewState state;

  /**
   * The constructor of this class.
   * 
   * @param parent The parent interface.
   * @param vs The view state.
   */
  public ColorsPalette32ChooserDialog(GeneralInternalInterfacePostp parent, ViewState vs) {
    this.parent = parent;
    this.state = vs;
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.ui.rich.postp.langpack.UiRichPostp",
        parent.getOwner().getLocale());
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);
    this.setSize(new Dimension(500, 500));
    this.setResizable(false);
    this.setAlwaysOnTop(true);
    this.setLocationRelativeTo(this.parent.getOwner());
    this.setTitle(bundle.getString("dlgColorsPalette32Title"));
    contentPane = (JPanel) this.getContentPane();

    ActionListener list1 = new ChoiceListenerFullPaletteCheckBoxOn();
    full32ColorsPaletteCheckBox.setText(bundle.getString("dlgFull32PaletteCheckBox"));
    full32ColorsPaletteCheckBox.addActionListener(list1);
    ActionListener list2 = new ChoiceListenerBwrPaletteCheckBoxOn();
    bwr32ColorsPaletteCheckBox.setText(bundle.getString("dlgRWB32PaletteCheckBox"));
    bwr32ColorsPaletteCheckBox.addActionListener(list2);
    ActionListener list3 = new ChoiceListenerGrayScalePaletteCheckBoxOn();
    grayScale32ColorsPaletteCheckBox.setText(bundle.getString("dlgGray32PaletteCheckBox"));
    grayScale32ColorsPaletteCheckBox.addActionListener(list3);

    okButton = new JButton(bundle.getString("dlgOK2"));
    cancelButton = new JButton(bundle.getString("dlgCancel2"));

    okButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        approvedPerform();
        close();
      }
    });

    cancelButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        close();
      }
    });

    ColorsPalete32Panel colors = new ColorsPalete32Panel();
    
    contentPane.setLayout(null);
    addComponent(contentPane, colors, 20, 5, 400, 200);
    addComponent(contentPane, this.full32ColorsPaletteCheckBox, 20, 210, 130, 30);
    addComponent(contentPane, this.bwr32ColorsPaletteCheckBox, 160, 210, 130, 30);
    addComponent(contentPane, this.grayScale32ColorsPaletteCheckBox, 300, 210, 130, 30);
    
    Line32ColorsPanel line = new Line32ColorsPanel();
    
    addComponent(contentPane, line, 0, 250, 500, 10);
    addComponent(contentPane, okButton, 110, 265, 80, 30);
    addComponent(contentPane, cancelButton, 200, 265, 85, 30);

    if (((PostpViewState) this.state).getScaleColorsViewState().getPalette().equals("BWR32Colors")) {
      this.bwr32ColorsPaletteCheckBox.setSelected(true);
    } else if (((PostpViewState) this.state).getScaleColorsViewState().getPalette().equals("Full32Colors")) {
      this.full32ColorsPaletteCheckBox.setSelected(true);
    } else if (((PostpViewState) this.state).getScaleColorsViewState().getPalette().equals("Gray32Colors")) {
      this.grayScale32ColorsPaletteCheckBox.setSelected(true);
    }

    this.setVisible(true);
    this.setSize(new Dimension(410, 340));
    this.setAlwaysOnTop(true);
    this.setResizable(true);
  }

  /**
   * Add Component Without a Layout Manager (Absolute Positioning).
   * 
   * @param container The frame container.
   * @param c The component to be added.
   * @param x The x position.
   * @param y The y position.
   * @param width The width of the component
   * @param height The height of the component
   */
  private void addComponent(Container container, Component c, int x, int y, int width, int height) {
    c.setBounds(x, y, width, height);
    container.add(c);
  }

  /**
   * Close the dialog.
   */
  public void close() {
    this.dispose();
  }

  /**
   * This method is executed on OK button click.
   */
  public void approvedPerform() {
    try {
      if (this.bwr32ColorsPaletteCheckBox.isSelected()) {
        ((PostpViewState) this.state).getScaleColorsViewState().setPalette("BWR32Colors");
        ((IView) this.parent.getView()).getDrawingArea().recompose();
      } else if (this.full32ColorsPaletteCheckBox.isSelected()) {
        ((PostpViewState) this.state).getScaleColorsViewState().setPalette("Full32Colors");
        ((IView) this.parent.getView()).getDrawingArea().recompose();
      } else if (this.grayScale32ColorsPaletteCheckBox.isSelected()) {
        ((PostpViewState) this.state).getScaleColorsViewState().setPalette("Gray32Colors");
        ((IView) this.parent.getView()).getDrawingArea().recompose();
      }

    } catch (Exception err) {
      Toolkit.getDefaultToolkit().beep();
      this.setVisible(false);
    }
    ((IView) this.parent.getView()).getDrawingArea().recompose();
  }

  /**
   * Auxiliary class.
   */
  private class ChoiceListenerFullPaletteCheckBoxOn implements ActionListener {
    @Override
    public void actionPerformed(ActionEvent event) {
      if (full32ColorsPaletteCheckBox.isSelected()) {
        full32ColorsPaletteCheckBox.setSelected(true);
        bwr32ColorsPaletteCheckBox.setSelected(false);
        grayScale32ColorsPaletteCheckBox.setSelected(false);
      }
    }
  }

  /**
   * Auxiliary class.
   */
  private class ChoiceListenerBwrPaletteCheckBoxOn implements ActionListener {
    @Override
    public void actionPerformed(ActionEvent event) {
      if (bwr32ColorsPaletteCheckBox.isSelected()) {
        full32ColorsPaletteCheckBox.setSelected(false);
        bwr32ColorsPaletteCheckBox.setSelected(true);
        grayScale32ColorsPaletteCheckBox.setSelected(false);
      }
    }
  }

  /**
   * Auxiliary class.
   */
  private class ChoiceListenerGrayScalePaletteCheckBoxOn implements ActionListener {
    @Override
    public void actionPerformed(ActionEvent event) {
      if (grayScale32ColorsPaletteCheckBox.isSelected()) {
        full32ColorsPaletteCheckBox.setSelected(false);
        bwr32ColorsPaletteCheckBox.setSelected(false);
        grayScale32ColorsPaletteCheckBox.setSelected(true);
      }
    }
  }

  /**
   * Inner class to draw 32 colors palette.
   * 
   * @author Samuel Silva Penna
   * 
   */
  class ColorsPalete32Panel extends JPanel {
    private static final long serialVersionUID = 1L;
  
    @Override
    public void paintComponent(Graphics g) {
      LinkedList<Color> palete = ColorsPalette.colorsPaletteFull32();
      int deltaY = 0;
      for (int i = 0; i < palete.size(); i++) {
        g.setColor(palete.get(i));
        g.fillRect(0, deltaY, 40, 6);
        deltaY += 6;
      }
      g.setColor(Color.BLACK);
      g.drawRect(0, 0, 40, 192);
  
      palete = ColorsPalette.colorsPaletteBwr32();
      deltaY = 0;
      for (int i = 0; i < palete.size(); i++) {
        g.setColor(palete.get(i));
        g.fillRect(140, deltaY, 40, 6);
        deltaY += 6;
      }
      g.setColor(Color.BLACK);
      g.drawRect(140, 0, 40, 192);
  
      palete = ColorsPalette.colorsPaletteGrayScale32();
      deltaY = 0;
      for (int i = 0; i < palete.size(); i++) {
        g.setColor(palete.get(i));
        g.fillRect(280, deltaY, 40, 6);
        deltaY += 6;
      }
      g.setColor(Color.BLACK);
      g.drawRect(280, 0, 40, 192);
    }
  } // end of this class
  
  /**
   * Auxiliary class.
   * 
   * @author Samuel Silva Penna
   * 
   */
  class Line32ColorsPanel extends JPanel {
    private static final long serialVersionUID = 1L;
  
    @Override
    public void paintComponent(Graphics g) {
      g.setColor(Color.GRAY);
      g.drawLine(0, 0, 1000, 0);
    }
  } // end of this class

} // end of ColorsPalete32Chooser