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
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * A dialog to Mirror Command. <br>
 * 
 * @author Vilela, Carlos Henrique Belem & Fonseca, Flavio & Pitangueira, Roque
 *         & Penna, Samuel.
 * @since 5 August 2009
 */
public class AxisSettingsDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  public static final int OK_OPTION = 0;
  public static final int CANCEL_OPTION = 1;
  private JButton btnOk, btnCancel;
  private int optionButton = CANCEL_OPTION;
  private Container container;
  private final InsaneInterface frame;
  private final InternalInterface intFrame;
  private final ResourceBundle bundle;
  private final ViewState state;
  private JCheckBox chkVisible, chkBaricenter;
  private JTextField txtfCoordX, txtfCoordY, txtfCoordZ, txtfSize;
  private JLabel lblsize;
  private double x, y, z;

  // private NumberFormat nf;

  /**
   * Default constructor.
   * 
   * @param parent The JInternalFrame
   */
  public AxisSettingsDialog(InternalInterface parent) {
    this.intFrame = (InternalInterface) parent;
    this.frame = (InsaneInterface) intFrame.getOwner();
    this.state = (ViewState) ((IView) this.intFrame.getView()).getViewState();
    bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.UiRichPrep", frame.getLocale());
    this.setTitle(bundle.getString("dlgAxis_msg1"));
    NumberFormat nf = NumberFormat.getNumberInstance(Locale.UK);
    nf.setMaximumFractionDigits(3);

    initialize();

    this.setDimensionComponent(this, new Dimension(240, 250));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    this.setAlwaysOnTop(true);
    this.setResizable(false);
    this.setVisible(true);
    this.validate();
  }

  // ****************************************************************************

  /** Initializes the components of the dialog. */
  public void initialize() {
    x = state.getAxisXPosition();
    y = state.getAxisYPosition();
    z = state.getAxisZPosition();

    // ----------------------------------------------------------------------
    // TextFields
    Dimension dimTxtFields = new Dimension(35, 25);

    // txtf_CoordX = new JTextField(nf.format(state.getAxisXPosition()));
    txtfCoordX = new JTextField("" + x);
    this.setDimensionComponent(txtfCoordX, dimTxtFields);

    // txtfCoordX.setEnabled(false);

    // txtf_CoordY = new JTextField(nf.format(state.getAxisYPosition()));
    txtfCoordY = new JTextField("" + y);
    this.setDimensionComponent(txtfCoordY, dimTxtFields);

    // txtfCoordY.setEnabled(false);

    // txtf_CoordZ = new JTextField(nf.format(state.getAxisZPosition()));
    txtfCoordZ = new JTextField("" + z);
    this.setDimensionComponent(txtfCoordZ, dimTxtFields);

    // txtfCoordZ.setEnabled(false);

    txtfSize = new JTextField("" + state.getAxisMarkSize());
    this.setDimensionComponent(txtfSize, dimTxtFields);

    // ----------------------------------------------------------------------
    // Labels
    Dimension dimLbl = new Dimension(60, 25);

    lblsize = new JLabel(bundle.getString("dlgAxis_msg5"));
    this.setDimensionComponent(lblsize, dimLbl);

    // ----------------------------------------------------------------------
    // CheckBox
    chkVisible = new JCheckBox();
    chkVisible.setPreferredSize(new Dimension(200, 25));
    chkVisible.setText(bundle.getString("dlgAxis_msg2"));
    chkVisible.setSelected(/* true */state.getAxisVisualizable().isOn());
    chkVisible.addActionListener(this);

    chkBaricenter = new JCheckBox();
    chkBaricenter.setPreferredSize(new Dimension(200, 25));
    chkBaricenter.setText(bundle.getString("dlgAxis_msg4"));
    chkBaricenter.setSelected(/* true */state.getAxisAtBaricenter());
    chkBaricenter.addActionListener(this);

    /*
     * chkBaricenter.addActionListener(new ActionListener() {
     * 
     * public void actionPerformed(ActionEvent e) { if
     * (chkBaricenter.isSelected()) { IPoint3d p3d = ((IViewJOGL)
     * intFrame.getView()).getControllerJOGL().computeBarycenter().getCoords();
     * txtfCoordX.setEnabled(false); txtfCoordY.setEnabled(false);
     * txtfCoordZ.setEnabled(false); txtfCoordX.setText("" + p3d.getX());
     * txtfCoordY.setText("" + p3d.getY()); txtfCoordZ.setText("" + p3d.getZ());
     * state.setAxisAtBaricenter(true); } if (!chkBaricenter.isSelected()) {
     * txtfCoordX.setEnabled(true); txtfCoordY.setEnabled(true);
     * txtfCoordZ.setEnabled(true); txtfCoordX.setText("0.0");
     * txtfCoordY.setText("0.0"); txtfCoordZ.setText("0.0");
     * state.setAxisAtBaricenter(false); } } });
     */

    this.setPosition();

    // ----------------------------------------------------------------------
    // Buttons
    Dimension dimButtons = new Dimension(95, 25);

    btnOk = new JButton(bundle.getString("btnOk"));
    this.setDimensionComponent(btnOk, dimButtons);
    btnOk.addActionListener(this);

    btnCancel = new JButton(bundle.getString("btnCancel"));
    this.setDimensionComponent(btnCancel, dimButtons);
    btnCancel.addActionListener(this);
    getRootPane().setDefaultButton(btnCancel);

    // ----------------------------------------------------------------------
    // panel ScaleFactor
    JPanel panelFeatures = new JPanel();
    panelFeatures.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgAxis_msg6")));
    panelFeatures.setLayout(new BoxLayout(panelFeatures, BoxLayout.Y_AXIS));
    this.setDimensionComponent(panelFeatures, new Dimension(240, 90));

    JPanel panelln1 = new JPanel();
    panelln1.setLayout(new FlowLayout(FlowLayout.LEFT));
    this.setDimensionComponent(panelln1, new Dimension(240, 30));
    panelln1.add(chkVisible);

    JPanel panelln2 = new JPanel();
    panelln2.setLayout(new FlowLayout(FlowLayout.LEFT));
    this.setDimensionComponent(panelln2, new Dimension(240, 30));
    panelln2.add(lblsize);
    panelln2.add(txtfSize);

    panelFeatures.add(panelln1);
    panelFeatures.add(panelln2);

    // ----------------------------------------------------------------------
    // panel Position
    JPanel panelPosition = new JPanel();
    panelPosition.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgAxis_msg3")));
    panelPosition.setLayout(new BoxLayout(panelPosition, BoxLayout.Y_AXIS));
    this.setDimensionComponent(panelPosition, new Dimension(240, 90));

    JPanel panelln3 = new JPanel();
    panelln3.setLayout(new FlowLayout(FlowLayout.LEFT));
    this.setDimensionComponent(panelln3, new Dimension(240, 30));
    panelln3.add(chkBaricenter);

    FlowLayout layout1 = new FlowLayout(FlowLayout.CENTER);
    layout1.setHgap(10);

    JPanel panelln4 = new JPanel();
    panelln4.setLayout(layout1);
    this.setDimensionComponent(panelln4, new Dimension(240, 30));
    panelln4.add(new JLabel("X="));
    panelln4.add(txtfCoordX);
    panelln4.add(new JLabel("Y="));
    panelln4.add(txtfCoordY);
    panelln4.add(new JLabel("Z="));
    panelln4.add(txtfCoordZ);

    panelPosition.add(panelln3);
    panelPosition.add(panelln4);

    // ----------------------------------------------------------------------
    // panelNorth
    JPanel panelNorth = new JPanel();
    panelNorth.setLayout(new BoxLayout(panelNorth, BoxLayout.Y_AXIS));
    this.setDimensionComponent(panelNorth, new Dimension(240, 180));
    panelNorth.add(panelFeatures);
    panelNorth.add(panelPosition);

    // ----------------------------------------------------------------------
    // panelButtons
    JPanel panelButtons = new JPanel();
    FlowLayout layout2 = new FlowLayout(FlowLayout.CENTER);
    layout2.setHgap(20);
    panelButtons.setLayout(layout2);
    this.setDimensionComponent(panelButtons, new Dimension(240, 35));
    panelButtons.add(btnOk);
    panelButtons.add(btnCancel);

    // ----------------------------------------------------------------------
    // The Container
    container = getContentPane();
    container.setLayout(new BorderLayout());
    container.add(BorderLayout.CENTER, panelNorth);
    container.add(BorderLayout.SOUTH, panelButtons);
  }

  // ****************************************************************************

  /**
   * Sets the dimensions for the components.
   * 
   * @param comp The Component
   * @param dim The Dimension
   */
  private void setDimensionComponent(Component comp, Dimension dim) {
    comp.setSize(dim);
    comp.setPreferredSize(dim);
    comp.setMinimumSize(dim);
    comp.setMaximumSize(dim);
  }

  // ****************************************************************************

  /**
   * Returns the option_button.
   * 
   * @return optionButton
   */
  public int getOptionButton() {
    return this.optionButton;
  }

  // ****************************************************************************

  /** {@inheritDoc} */
  public void actionPerformed(ActionEvent e) {

    if (e.getSource() == btnOk) {
      /*
       * if(chkVisible.isSelected()){
       * state.getAxisVisualizable().setIsOn(chkVisible.isSelected()); }
       * if(chkBaricenter.isSelected()){ this.setPosition(); }
       */

      this.updateState();
      this.optionButton = OK_OPTION;
      this.setVisible(false);
    } else if (e.getSource() == chkVisible) {
      state.getAxisVisualizable().setIsOn(chkVisible.isSelected());
      this.updateState();
    } else if (e.getSource() == chkBaricenter) {
      this.setPosition();
      this.updateState();
    } else {
      this.optionButton = CANCEL_OPTION;
      this.setVisible(false);
    }
  }

  // ****************************************************************************

  /**
   * Sets the position of the axis.
   */
  private void setPosition() {
    if (chkBaricenter.isSelected()) {
      IPoint3d p3d = ((IView) intFrame.getView()).getController().computeBarycenter().getCoords();
      txtfCoordX.setEnabled(false);
      txtfCoordY.setEnabled(false);
      txtfCoordZ.setEnabled(false);
      txtfCoordX.setText("" + p3d.getX());
      txtfCoordY.setText("" + p3d.getY());
      txtfCoordZ.setText("" + p3d.getZ());
      state.setAxisAtBaricenter(true);
    } else {
      txtfCoordX.setEnabled(true);
      txtfCoordY.setEnabled(true);
      txtfCoordZ.setEnabled(true);
      txtfCoordX.setText("0.0");
      txtfCoordY.setText("0.0");
      txtfCoordZ.setText("0.0");
      state.setAxisAtBaricenter(false);
    }
  }

  // ****************************************************************************

  /**
   * Updates the ViewState.
   */
  private void updateState() {
    try {
      state.setAxisXPosition(Double./* valueOf */parseDouble(this.txtfCoordX.getText()));
      state.setAxisYPosition(Double./* valueOf */parseDouble(this.txtfCoordY.getText()));
      state.setAxisZPosition(Double./* valueOf */parseDouble(this.txtfCoordZ.getText()));
      state.setAxisMarkSize(Double./* valueOf */parseDouble(this.txtfSize.getText()));
      intFrame.getView().getDrawingArea().display();
    } catch (Exception exc) {
      String msg = bundle.getString("dlgAlertMsg2");
      JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"),
          JOptionPane.INFORMATION_MESSAGE);
      txtfCoordX.requestFocus();
    }
  }

  // ****************************************************************************
} // end
