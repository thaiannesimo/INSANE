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

package br.ufmg.dees.insane.ui.rich.mesh.view.dialog;

import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.ui.rich.mesh.InternalInterfacePlaneMesh;
import br.ufmg.dees.insane.ui.rich.mesh.constructors.ConcentratedAsymmetricMeshConstructor;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSlider;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/**
 * The dialog to choose the refining method and start the mesh generation.
 * 
 * @author Gabriel Neves Alves Ferreira, Roque Luiz da Silva Pitangueira, Samuel
 *         Silva Penna.
 * @since March, 2015.
 */
public class DefineRefiningGenerateMeshDialog extends JDialog implements ActionListener {

  /**
   * @param parent
   * @param modal
   */
  public DefineRefiningGenerateMeshDialog(InternalInterfacePlaneMesh parent, boolean modal) {
    super(parent.getOwner(), modal);
    clearAll();
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    initComponents();
  }

  private static final long serialVersionUID = 1L;

  // labels
  private JLabel label1;

  // fields
  // private DecimalField fieldSmoothLevel;

  // sliders
  private JSlider sliderSmoothLevel;

  // fields
  private DecimalField fieldSL;

  // buttons
  private JRadioButton exp;
  private JRadioButton pol;
  private JButton okButton;
  private JButton closeButton;

  // panel
  private JPanel panelCenterDecision;

  private InternalInterfacePlaneMesh intFrame;
  private Controller controller;

  /**
   * Initializes the dialog's components.
   */
  public void initComponents() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(520, 200);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle("");
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // panel center decision
    panelCenterDecision = new JPanel();
    panelCenterDecision.setLayout(null);
    panelCenterDecision.setBorder(BorderFactory.createTitledBorder(null, "Refining algorithms",
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION,
        new Font("Arial", 0, 11)));
    panelCenterDecision.setBounds(5, 5, 510, 120);
    getContentPane().add(panelCenterDecision);

    // exp radio button
    exp = new JRadioButton();
    exp.setText("EXP");
    exp.setFont(new Font("Arial", Font.PLAIN, 11));
    exp.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    exp.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (exp.isSelected()) {
          exp.setSelected(true);
          pol.setSelected(false);
          label1.setEnabled(false);
          sliderSmoothLevel.setEnabled(false);
        } else if (!pol.isSelected()) {
          exp.setSelected(true);
          label1.setEnabled(false);
          sliderSmoothLevel.setEnabled(false);
        }
      }
    });
    exp.setMargin(new Insets(0, 0, 0, 0));
    panelCenterDecision.add(exp);
    exp.setBounds(20, 20, 260, 20);

    // pol radio button
    pol = new JRadioButton();
    pol.setText("POL");
    pol.setFont(new Font("Arial", Font.PLAIN, 11));
    pol.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    pol.setSelected(true);
    pol.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (pol.isSelected()) {
          pol.setSelected(true);
          exp.setSelected(false);
          label1.setEnabled(true);
          sliderSmoothLevel.setEnabled(true);
        } else if (!exp.isSelected()) {
          pol.setSelected(true);
          label1.setEnabled(true);
          sliderSmoothLevel.setEnabled(true);
        }
      }
    });
    pol.setMargin(new Insets(0, 0, 0, 0));
    panelCenterDecision.add(pol);
    pol.setBounds(20, 60, 50, 20);

    // label 1
    label1 = new JLabel();
    label1.setText("Smoothness level");
    label1.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(label1);
    label1.setBounds(120, 70, 150, 25);
    panelCenterDecision.add(label1);

    // // field smooth level
    // fieldSmoothLevel = new DecimalField();
    // fieldSmoothLevel.setText("1.0");
    // fieldSmoothLevel.setFont(new Font("Arial", Font.PLAIN, 11));
    // getContentPane().add(fieldSmoothLevel);
    // fieldSmoothLevel.setBounds(210, 50, 50, 25);
    // panelCenterDecision.add(fieldSmoothLevel);
    //
    // fieldSmoothLevel.addFocusListener(new FocusListener() {
    //
    // public void focusGained(FocusEvent e) {
    // fieldSmoothLevel.setSelectionStart(0);
    // fieldSmoothLevel.setSelectionEnd(fieldSmoothLevel.getText().length());
    // }
    //
    //
    //
    // public void focusLost(FocusEvent e) {
    // // TODO Auto-generated method stub
    // }
    //
    // });

    sliderSmoothLevel = new JSlider(0, 100);
    sliderSmoothLevel.setBounds(230, 70, 200, 40);
    getContentPane().add(sliderSmoothLevel);
    // sliderSmoothLevel.addChangeListener(this);
    sliderSmoothLevel.setMinorTickSpacing(10);
    sliderSmoothLevel.setMajorTickSpacing(20);
    sliderSmoothLevel.setPaintTicks(true);
    // sliderSmoothLevel.setPaintLabels(true);
    panelCenterDecision.add(sliderSmoothLevel);

    ChangeListener changeListener = new ChangeListener() {
      public void stateChanged(ChangeEvent changeEvent) {
        if (!sliderSmoothLevel.getValueIsAdjusting()) {
          System.out.println(sliderSmoothLevel.getValue());
          double sParam = (double) new Integer(sliderSmoothLevel.getValue());
          double s = 0.5 + sParam * 0.01;
          // double s = 0.0005 * Math.pow(sParam, 2.0) - 0.015 * sParam + 0.5;
          s = Math.round(s * 10000.0) / 10000.0;
          fieldSL.setText(s + "");
        }
      }
    };
    sliderSmoothLevel.addChangeListener(changeListener);

    // panelCenterDecision.addFocusListener(new FocusListener() {
    //
    // public void focusGained(FocusEvent e) {
    // double sParam = sliderSmoothLevel.getValue();
    // double s = 0.0005 * Math.pow(sParam, 2.0) - 0.015 * sParam + 0.5;
    // fieldSL.setText(s + "");
    // }
    //
    // public void focusLost(FocusEvent e) {
    // double sParam = sliderSmoothLevel.getValue();
    // double s = 0.0005 * Math.pow(sParam, 2.0) - 0.015 * sParam + 0.5;
    // fieldSL.setText(s + "");
    // }
    //
    // });

    // field smooth level
    fieldSL = new DecimalField();
    if (controller.getModel().getValues().containsKey("smooth")) {
      fieldSL.setText("" + ((Double) controller.getModel().getValue("smooth")));
    } else {
      fieldSL.setText("1.0");
    }
    fieldSL.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(fieldSL);
    fieldSL.setBounds(440, 70, 50, 20);
    panelCenterDecision.add(fieldSL);

    fieldSL.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldSL.setSelectionStart(0);
        fieldSL.setSelectionEnd(fieldSL.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub
      }

    });

    // ok button
    okButton = new JButton();
    okButton.setText("OK");
    okButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(okButton);
    okButton.setBounds(110, 130, 80, 25);

    okButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {

        HalfEdgeDataStructure original = new HalfEdgeDataStructure();

        if (controller.getModel().getValues().containsKey("originalDataStructure")) {
          original = (HalfEdgeDataStructure) controller.getModel()
              .getValue("originalDataStructure");
        } else {
          original = controller.getModel();
        }

        controller.setModel(original);
        controller.getModel().setValue("originalDataStructure", original);
        controller.getModel().setValue("smooth", sliderSmoothLevel.getValue());

        // intFrame.getView().getViewStateJOGL().getVertexVisualizable().setIsOn(false);
        controller.deSelectAll();

        // this.smoothLevel = 0.0005 * Math.pow(s, 2.0) - 0.015 * s + 0.5;

        double sL = Double.parseDouble(fieldSL.getText());

        ConcentratedAsymmetricMeshConstructor meshConstructor = new ConcentratedAsymmetricMeshConstructor(
            controller, original, exp.isSelected(), sL);
        Thread threadMesh = new Thread(meshConstructor);

        GeneratingMeshDialog dlg = new GeneratingMeshDialog(intFrame, threadMesh, false);
        meshConstructor.setDlg(dlg);

        threadMesh.start();

        clearAll();
        close();
      }
    });

    // close button
    closeButton = new JButton();
    closeButton.setText("Close");
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(closeButton);
    closeButton.setBounds(255, 130, 80, 25);
    closeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        clearAll();
        close();
      }
    });
  }

  /**
   * The method disposes this dialog.
   */
  private void close() {
    this.dispose();
  }

  /**
   * Clears the initial variables.
   */
  private void clearAll() {
    intFrame = null;
    controller = null;
  }

  /**
   * @param e
   */
  public void actionPerformed(ActionEvent e) {
    // TODO Auto-generated method stub

  }

}