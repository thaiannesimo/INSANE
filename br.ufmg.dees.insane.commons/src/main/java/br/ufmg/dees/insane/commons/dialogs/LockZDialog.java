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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.SetSelectVertexCommand;
import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

/**
 * A dialog to set the z coordinate of the drawings.
 * 
 * @author Debora Coelho Cordeiro
 * @since 27 April 2009
 */
public class LockZDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;

  // fields
  private DecimalField fieldForZ;

  // labels
  private JLabel labelZ;

  // check Box
  private JCheckBox checkBoxLockZ;

  // buttons
  private JButton pickPointButton;
  private JButton usePickPointButton;
  private JButton applyButton;
  private JButton closeButton;

  // panel
  private JPanel panel;

  private InternalInterface intFrame;
  private Controller controller;
  private DrawingArea da;
  private ResourceBundle bundle;
  private double z = 0.0;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public LockZDialog(InternalInterface parent, boolean modal) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJOGL",
        intFrame.getOwner().getLocale());
    initComponents();
  }

  /**
   * Initializes the components of the dialog.
   * 
   */
  public void initComponents() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(240, 250);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgLockZTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // panel
    panel = new JPanel();
    panel.setLayout(null);
    panel.setBorder(BorderFactory.createTitledBorder(null, "", TitledBorder.DEFAULT_JUSTIFICATION,
        TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panel.setBounds(5, 5, 220, 210);
    getContentPane().add(panel);

    // labels

    // Z
    labelZ = new JLabel();
    labelZ.setText("Z = ");
    labelZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelZ);
    labelZ.setBounds(55, 40, 30, 25);

    // fields

    // Z
    fieldForZ = new DecimalField();
    fieldForZ.setText("0.0");
    if (((IView) controller.getView()).getViewState().isZLocked()) {
      fieldForZ.setText("" + ((IView) controller.getView()).getViewState().getZ());
    }
    fieldForZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(fieldForZ);
    fieldForZ.setBounds(85, 40, 50, 25);
    NumberFormat numberFormat = (DecimalFormat) NumberFormat.getNumberInstance(Locale.UK);
    numberFormat.setMaximumFractionDigits(4);
    numberFormat.setMinimumFractionDigits(4);
    fieldForZ.setFormat(numberFormat);
    fieldForZ.setHorizontalAlignment(JTextField.CENTER);

    // add vertex button
    pickPointButton = new JButton();

    pickPointButton.setText(bundle.getString("dlgLockZPR"));
    // pickPointButton.setText("Pick Reference");
    pickPointButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(pickPointButton);
    pickPointButton.setBounds(30, 70, 160, 25);
    pickPointButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        controller.deSelectAll();
        Command commandSelection = new SetSelectVertexCommand(intFrame);

        commandSelection.execute();

      }
    });

    // use picked reference button
    usePickPointButton = new JButton();
    usePickPointButton.setText(bundle.getString("dlgLockZUR"));
    usePickPointButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(usePickPointButton);
    usePickPointButton.setBounds(30, 100, 160, 25);
    usePickPointButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {

        if (controller.getSelectedEdgesList().size() == 1) {
          z = controller.getSelectedEdgesList().get(controller.getSelectedEdgesList().size() - 1).getVEnd().getCoords()
              .getZ();
        } else {
          if (controller.getSelectedFacesList().size() == 1) {
            z = controller.getSelectedFacesList().get(controller.getSelectedFacesList().size() - 1).getLoopList()
                .getFirst().getHalfEdgeList().get(0).getVertex().getCoords().getZ();
          } else {
            if (controller.getSelectedVerticesList().size() == 1) {
              z = controller.getSelectedVerticesList().get(controller.getSelectedVerticesList().size() - 1).getCoords()
                  .getZ();
            } else {
              z = da.getWorldPoint().getZ();
            }
          }
        }
        fieldForZ.setValue(z);
        fieldForZ.repaint();
        controller.deSelectAll();

      }
    });

    // apply button
    applyButton = new JButton();
    applyButton.setText(bundle.getString("dlgApply"));
    // applyButton.setText("Apply");
    applyButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(applyButton);
    applyButton.setBounds(30, 130, 160, 25);
    applyButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        z = fieldForZ.getValue();
        ((IView) controller.getView()).getViewState().setZ(z);
      }
    });

    // cancel button
    closeButton = new JButton();
    closeButton.setText(bundle.getString("dlgClose"));
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(closeButton);
    closeButton.setBounds(30, 160, 160, 25);
    closeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        close();
      }
    });

    // Check box
    checkBoxLockZ = new JCheckBox();
    checkBoxLockZ.setText(bundle.getString("dlgLockZTitle"));
    checkBoxLockZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(checkBoxLockZ);
    checkBoxLockZ.setBounds(30, 10, 150, 25);

    // initializes the
    if (((IView) controller.getView()).getViewState().isZLocked()) {
      checkBoxLockZ.setSelected(true);
      fieldForZ.setEnabled(true);
      pickPointButton.setEnabled(true);
      usePickPointButton.setEnabled(true);
      applyButton.setEnabled(true);

    } else {
      checkBoxLockZ.setSelected(false);
      fieldForZ.setEnabled(false);
      pickPointButton.setEnabled(false);
      usePickPointButton.setEnabled(false);
      applyButton.setEnabled(false);

    }

    checkBoxLockZ.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        if (!checkBoxLockZ.isSelected()) {
          fieldForZ.setEnabled(false);
          pickPointButton.setEnabled(false);
          usePickPointButton.setEnabled(false);
          applyButton.setEnabled(false);
          ((IView) controller.getView()).getViewState().setZLocked(false);
        } else {
          fieldForZ.setEnabled(true);
          pickPointButton.setEnabled(true);
          usePickPointButton.setEnabled(true);
          applyButton.setEnabled(true);
          ((IView) controller.getView()).getViewState().setZLocked(true);
        }

      }
    });

  } // end of initComponents

  /**
   * The method disposes this dialog.
   */
  private void close() {
    this.dispose();
  }

  /** {@inheritDoc} */
  public void actionPerformed(ActionEvent e) {
    if (((IView) controller.getView()).getViewState().isZLocked()) {
      checkBoxLockZ.setSelected(true);
    } else {
      checkBoxLockZ.setSelected(false);
    }

    if (!checkBoxLockZ.isSelected()) {
      ((IView) controller.getView()).getViewState().setZLocked(false);
    }
  }

} // end
