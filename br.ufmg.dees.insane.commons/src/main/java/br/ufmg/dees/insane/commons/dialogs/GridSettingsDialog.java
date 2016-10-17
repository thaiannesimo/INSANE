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

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.view.jogl.ViewState;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JDialog;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * A dialog to Grid Command.
 * 
 * @author Samuel Penna, Debora Cordeiro, Roque Pitangueira,
 * @since 22/06/2007
 * @version 16/10/2009
 */
public class GridSettingsDialog extends JDialog implements ActionListener {

  // -----------------------------------------------------------------------------
  // Fields
  // -----------------------------------------------------------------------------

  private static final long serialVersionUID = 1L;
  public static final int OK_OPTION = 0;
  public static final int CANCEL_OPTION = 1;
  private JButton btnApply, btnOk, btnCancel, btnBackground, btnGridColor;
  private int optionButton = CANCEL_OPTION;
  private Container container;
  private final InternalInterface intFrame;
  private final InsaneInterface frame;
  private final ResourceBundle bundle;
  private JTextField txtfW, txtfH, txtfDX, txtfDY, txtfGridColor, txtfBackground;
  private JLabel lblW, lblH, lblDX, lblDY, lblD, lblColor1, lblColor2;
  private double gridw;
  private double gridh;
  private final ViewState state;
  private NumberFormat numberFormat;

  // -----------------------------------------------------------------------------
  // Constructor
  // -----------------------------------------------------------------------------

  /**
   * Default constructor.
   * 
   * @param parent A JInternalFrame.
   */
  public GridSettingsDialog(JInternalFrame parent) {
    this.intFrame = (InternalInterface) parent;
    this.frame = (InsaneInterface) intFrame.getOwner();
    this.state = ((IView) this.intFrame.getView()).getViewState();
    bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.Commons", frame.getLocale());
    this.setTitle("Grid");

    setUpFormat();

    initialize();

    this.setDimensionComponent(this, new Dimension(300, 250));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    this.setResizable(false);
    this.setVisible(true);
    this.validate();
  }

  /** Initializes the components of the dialog. */
  public void initialize() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    this.setAlwaysOnTop(true);

    Dimension dimTxtFields = new Dimension(45, 25);

    txtfW = new JTextField(((IView) this.intFrame.getView()).getDrawingArea().getXGridMax() + "");
    this.setDimensionComponent(txtfW, dimTxtFields);
    txtfH = new JTextField(((IView) this.intFrame.getView()).getDrawingArea().getYGridMax() + "");
    this.setDimensionComponent(txtfH, dimTxtFields);
    txtfDX = new JTextField(((IView) this.intFrame.getView()).getDrawingArea().getGridIncX() + "");
    this.setDimensionComponent(txtfDX, dimTxtFields);
    txtfDY = new JTextField(((IView) this.intFrame.getView()).getDrawingArea().getGridIncY() + "");
    this.setDimensionComponent(txtfDY, dimTxtFields);

    txtfGridColor = new JTextField();
    txtfGridColor.setEditable(false);
    txtfGridColor.setBackground(state.getGridColor());
    this.setDimensionComponent(txtfGridColor, new Dimension(50, 25));

    txtfBackground = new JTextField();
    txtfBackground.setEditable(false);
    txtfBackground.setBackground(state.getBgcolor());
    this.setDimensionComponent(txtfBackground, new Dimension(50, 25));

    lblW = new JLabel("Width");
    this.setDimensionComponent(lblW, new Dimension(55, 25));

    lblH = new JLabel("Height");
    this.setDimensionComponent(lblH, new Dimension(55, 25));

    lblDX = new JLabel("DX");
    this.setDimensionComponent(lblDX, new Dimension(55, 25));

    lblDY = new JLabel("DY");
    this.setDimensionComponent(lblDY, new Dimension(55, 25));

    lblD = new JLabel(bundle.getString("dlgLimDialog_msg7"));
    this.setDimensionComponent(lblD, new Dimension(85, 25));

    lblColor1 = new JLabel(bundle.getString("dlgLimDialog_msg8"));
    this.setDimensionComponent(lblColor1, new Dimension(80, 25));

    lblColor2 = new JLabel(bundle.getString("dlgLimDialog_msg9"));
    this.setDimensionComponent(lblColor2, new Dimension(80, 25));

    // ----------------------------------------------------------------------
    // Buttons
    Dimension dimButtons = new Dimension(85, 25);

    btnApply = new JButton("Apply");
    this.setDimensionComponent(btnApply, dimButtons);
    btnApply.addActionListener(this);

    btnOk = new JButton(bundle.getString("btnOk2"));
    this.setDimensionComponent(btnOk, dimButtons);
    btnOk.addActionListener(this);

    btnCancel = new JButton(bundle.getString("btnClose"));
    this.setDimensionComponent(btnCancel, dimButtons);
    btnCancel.addActionListener(this);
    getRootPane().setDefaultButton(btnCancel);

    btnBackground = new JButton(bundle.getString("btnBackgroundChoose"));
    this.setDimensionComponent(btnBackground, new Dimension(100, 25));
    btnBackground.addActionListener(this);

    btnGridColor = new JButton(bundle.getString("btnGridColorChoose"));
    this.setDimensionComponent(btnGridColor, new Dimension(100, 25));
    btnGridColor.addActionListener(this);

    // ----------------------------------------------------------------------
    // panel GridSpacing
    FlowLayout layout1 = new FlowLayout(FlowLayout.CENTER);
    layout1.setHgap(15);

    JPanel panelGridSpacing = new JPanel();
    panelGridSpacing.setBorder(BorderFactory.createTitledBorder("Grid Settings"));
    panelGridSpacing.setLayout(layout1);
    this.setDimensionComponent(panelGridSpacing, new Dimension(270, 90));
    panelGridSpacing.add(lblW);
    panelGridSpacing.add(txtfW);
    panelGridSpacing.add(lblH);
    panelGridSpacing.add(txtfH);
    panelGridSpacing.add(lblDX);
    panelGridSpacing.add(txtfDX);
    panelGridSpacing.add(lblDY);
    panelGridSpacing.add(txtfDY);

    // ----------------------------------------------------------------------
    // panel Color
    FlowLayout layout2 = new FlowLayout(FlowLayout.LEFT);
    // layout2.setHgap(15);

    JPanel panelColor = new JPanel();
    panelColor.setBorder(BorderFactory.createTitledBorder(bundle.getString("uiColorsGridSettings")));
    panelColor.setLayout(new BoxLayout(panelColor, BoxLayout.Y_AXIS));
    this.setDimensionComponent(panelColor, new Dimension(270, 85));

    JPanel panelGridColor = new JPanel();
    panelGridColor.setLayout(layout2);
    this.setDimensionComponent(panelGridColor, new Dimension(270, 30));
    panelGridColor.add(lblColor1);
    panelGridColor.add(txtfGridColor);
    panelGridColor.add(btnGridColor);

    JPanel panelBackground = new JPanel();
    panelBackground.setLayout(layout2);
    this.setDimensionComponent(panelBackground, new Dimension(270, 30));
    panelBackground.add(lblColor2);
    panelBackground.add(txtfBackground);
    panelBackground.add(btnBackground);

    panelColor.add(panelBackground);
    panelColor.add(panelGridColor);

    // ----------------------------------------------------------------------
    // panelNorth
    JPanel panelNorth = new JPanel();
    panelNorth.setLayout(new BoxLayout(panelNorth, BoxLayout.Y_AXIS));
    this.setDimensionComponent(panelNorth, new Dimension(270, 270));
    panelNorth.add(panelGridSpacing);
    panelNorth.add(panelColor);

    // ----------------------------------------------------------------------
    // panelButtons
    JPanel panelButtons = new JPanel();
    FlowLayout layout3 = new FlowLayout(FlowLayout.CENTER);
    // layout3.setHgap(35);
    panelButtons.setLayout(layout3);
    this.setDimensionComponent(panelButtons, new Dimension(270, 40));
    panelButtons.add(btnApply);
    panelButtons.add(btnOk);
    panelButtons.add(btnCancel);
    // panelButtons.add(new JLabel(" "));

    // ----------------------------------------------------------------------
    // The Container
    container = getContentPane();
    container.setLayout(new BorderLayout());
    container.add(BorderLayout.CENTER, panelNorth);
    container.add(BorderLayout.SOUTH, panelButtons);
  }

  /**
   * Sets the dimensions for the components.
   * 
   * @param comp The Component.
   * @param dim The Dimension.
   */
  private void setDimensionComponent(Component comp, Dimension dim) {
    comp.setSize(dim);
    comp.setPreferredSize(dim);
    comp.setMinimumSize(dim);
    comp.setMaximumSize(dim);
  }

  /**
   * Returns the option_button.
   * 
   * @return optionButton
   */
  public int getOptionButton() {
    return this.optionButton;
  }

  /** {@inheritDoc} */
  public void actionPerformed(ActionEvent e) {
    if (e.getSource() == btnOk) {
      this.applySettings();
      this.applyColors();
      this.optionButton = OK_OPTION;
      this.setVisible(false);
    } else if (e.getSource() == btnApply) {
      this.applySettings();
      this.applyColors();
      // this.optionButton = OK_OPTION;
      // this.setVisible(false);
    } else if (e.getSource() == btnBackground) {
      txtfBackground.setBackground(
          JColorChooser.showDialog(this, bundle.getString("dlgLimDialog_msg6"), txtfBackground.getBackground()));
      this.applyColors();
    } else if (e.getSource() == btnGridColor) {
      txtfGridColor.setBackground(
          JColorChooser.showDialog(this, bundle.getString("dlgLimDialog_msg6"), txtfGridColor.getBackground()));
      this.applyColors();
    } else {
      this.optionButton = CANCEL_OPTION;
      this.setVisible(false);
    }
  }

  /** Apply the chooses. */
  private void applySettings() {
    ((IView) this.intFrame.getView()).getDrawingArea().setGridIncX(Double.parseDouble(this.txtfDX.getText()));
    ((IView) this.intFrame.getView()).getDrawingArea().setGridIncY(Double.parseDouble(this.txtfDY.getText()));
    ((IView) this.intFrame.getView()).getDrawingArea().setXGridMax(Double.parseDouble(this.txtfW.getText()));
    ((IView) this.intFrame.getView()).getDrawingArea().setXGridMin((-1.0) * (Double.parseDouble(this.txtfW.getText())));
    ((IView) this.intFrame.getView()).getDrawingArea().setYGridMax(Double.parseDouble(this.txtfH.getText()));
    ((IView) this.intFrame.getView()).getDrawingArea().setYGridMin((-1.0) * (Double.parseDouble(this.txtfH.getText())));
    // ((IViewJOGL) this.intFrame.getView()).getDrawingAreaJOGL().recompose();
    ((IView) this.intFrame.getView()).getDrawingArea().display();
  }

  /** Apply the colors. */
  private void applyColors() {
    InternalInterface intF = (InternalInterface) frame.getDesktop().getSelectedFrame();
    state.setGridColor(txtfGridColor.getBackground());
    state.setBgcolor(txtfBackground.getBackground());
    // ((IViewJOGL) intF.getView()).getDrawingAreaJOGL().recompose();
    ((IView) intF.getView()).getDrawingArea().display();
  }

  /**
   * Sets the number format.
   */
  private void setUpFormat() {
    numberFormat = NumberFormat.getNumberInstance(Locale.UK);
    numberFormat.setMaximumFractionDigits(3);
    numberFormat.setGroupingUsed(false);
  }

  /**
   * Return the double.
   * 
   * @return the gridw the double.
   */
  public double getGridw() {
    return gridw;
  }

  /**
   * Set the double to gridw.
   * 
   * @param gridw the gridw to set
   */
  public void setGridw(double gridw) {
    this.gridw = gridw;
  }

  /**
   * Return the double.
   * 
   * @return the gridh the double.
   */
  public double getGridh() {
    return gridh;
  }

  /**
   * Set the double to gridh.
   * 
   * @param gridh the gridh to set
   */
  public void setGridh(double gridh) {
    this.gridh = gridh;
  }

} // end
