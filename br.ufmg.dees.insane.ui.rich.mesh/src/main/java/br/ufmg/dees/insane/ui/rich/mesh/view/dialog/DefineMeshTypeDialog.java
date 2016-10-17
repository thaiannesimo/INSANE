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
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.ui.rich.mesh.InternalInterfacePlaneMesh;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

/**
 * @author
 * 
 */
public class DefineMeshTypeDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;

  // buttons
  private JRadioButton transfiniteMapping;
  private JRadioButton randomNodeGeneration;
  private JRadioButton randomNodeGenerationVariableDistance;
  private JRadioButton gridBased;
  private JButton okButton;
  private JButton closeButton;

  // panel
  private JPanel panelCenterDecision;
  private InternalInterfacePlaneMesh intFrame;
  private Controller controller;
  private DrawingArea da;
  // private ResourceBundle bundle;

  /**
   * @param parent
   * @param modal
   */
  public DefineMeshTypeDialog(InternalInterfacePlaneMesh parent, boolean modal) {
    super(parent.getOwner(), modal);
    clearAll();
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    // this.bundle =
    // ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.UiRichPrep",
    // intFrame.getOwner().getLocale());
    initComponents();
  }

  /**
   * 
   */
  public void initComponents() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(300, 210);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle("Select mesh generation technique");
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // panel center decision
    panelCenterDecision = new JPanel();
    panelCenterDecision.setLayout(null);
    panelCenterDecision.setBorder(BorderFactory.createTitledBorder(null, "Mesh types",
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelCenterDecision.setBounds(5, 5, 275, 140);
    getContentPane().add(panelCenterDecision);

    // transfiniteMapping radio button
    transfiniteMapping = new JRadioButton();
    transfiniteMapping.setText("Transfinite Mapping");
    transfiniteMapping.setFont(new Font("Arial", Font.PLAIN, 11));
    transfiniteMapping.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    transfiniteMapping.setSelected(true);
    transfiniteMapping.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (transfiniteMapping.isSelected()) {
          transfiniteMapping.setSelected(true);
          randomNodeGeneration.setSelected(false);
          randomNodeGenerationVariableDistance.setSelected(false);
          gridBased.setSelected(false);
        } else if (!randomNodeGeneration.isSelected() && !randomNodeGenerationVariableDistance.isSelected()
            && !gridBased.isSelected()) {
          transfiniteMapping.setSelected(true);
        }
      }
    });
    transfiniteMapping.setMargin(new Insets(0, 0, 0, 0));
    panelCenterDecision.add(transfiniteMapping);
    transfiniteMapping.setBounds(20, 20, 260, 20);

    // randomNodeGeneration radio button
    randomNodeGeneration = new JRadioButton();
    randomNodeGeneration.setText("Random Node Generation");
    randomNodeGeneration.setFont(new Font("Arial", Font.PLAIN, 11));
    randomNodeGeneration.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    randomNodeGeneration.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (randomNodeGeneration.isSelected()) {
          randomNodeGeneration.setSelected(true);
          transfiniteMapping.setSelected(false);
          randomNodeGenerationVariableDistance.setSelected(false);
          gridBased.setSelected(false);
        } else if (!transfiniteMapping.isSelected() && !randomNodeGenerationVariableDistance.isSelected()
            && !gridBased.isSelected()) {
          randomNodeGeneration.setSelected(true);
        }
      }
    });
    randomNodeGeneration.setMargin(new Insets(0, 0, 0, 0));
    panelCenterDecision.add(randomNodeGeneration);
    randomNodeGeneration.setBounds(20, 50, 260, 20);

    // randomNodeGenerationVariableDistance radio button
    randomNodeGenerationVariableDistance = new JRadioButton();
    randomNodeGenerationVariableDistance.setText("Concentrated Asymmetric Mesh");
    randomNodeGenerationVariableDistance.setFont(new Font("Arial", Font.PLAIN, 11));
    randomNodeGenerationVariableDistance.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    randomNodeGenerationVariableDistance.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (randomNodeGenerationVariableDistance.isSelected()) {
          randomNodeGenerationVariableDistance.setSelected(true);
          transfiniteMapping.setSelected(false);
          randomNodeGeneration.setSelected(false);
          gridBased.setSelected(false);
        } else if (!transfiniteMapping.isSelected() && !randomNodeGeneration.isSelected() && !gridBased.isSelected()) {
          randomNodeGenerationVariableDistance.setSelected(true);
        }
      }
    });
    randomNodeGenerationVariableDistance.setMargin(new Insets(0, 0, 0, 0));
    panelCenterDecision.add(randomNodeGenerationVariableDistance);
    randomNodeGenerationVariableDistance.setBounds(20, 80, 260, 20);

    // gridBased radio button
    gridBased = new JRadioButton();
    gridBased.setText("Grid Based Mesh");
    gridBased.setFont(new Font("Arial", Font.PLAIN, 11));
    gridBased.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    gridBased.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (gridBased.isSelected()) {
          gridBased.setSelected(true);
          transfiniteMapping.setSelected(false);
          randomNodeGeneration.setSelected(false);
          randomNodeGenerationVariableDistance.setSelected(false);
        } else if (!transfiniteMapping.isSelected() && !randomNodeGeneration.isSelected()
            && !randomNodeGenerationVariableDistance.isSelected()) {
          gridBased.setSelected(true);
        }
      }
    });
    gridBased.setMargin(new Insets(0, 0, 0, 0));
    panelCenterDecision.add(gridBased);
    gridBased.setBounds(20, 110, 260, 20);

    // ok button
    okButton = new JButton();
    okButton.setText("OK");
    okButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(okButton);
    okButton.setBounds(35, 150, 80, 25);

    okButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {

        if (transfiniteMapping.isSelected()) {
          // controller.getModel().setValue("meshType", "transfiniteMapping");
          intFrame.setMeshType("transfiniteMapping");
        }
        if (randomNodeGeneration.isSelected()) {
          // controller.getModel().setValue("meshType", "transfiniteMapping");
          intFrame.setMeshType("randomNodeGeneration");
        }
        if (randomNodeGenerationVariableDistance.isSelected()) {
          // controller.getModel().setValue("meshType", "transfiniteMapping");
          intFrame.setMeshType("randomNodeGenerationVariableDistance");
        }
        if (gridBased.isSelected()) {
          // controller.getModel().setValue("meshType", "transfiniteMapping");
          intFrame.setMeshType("gridBased");
        }

        // intFrame.getMenuList();
        // intFrame.getNorthToolBarList();

        intFrame.getView().getViewState().getEdgeVisualizable().setMarkOn(false);
        controller.deSelectAll();
        da.recompose();
        da.display();
        clearAll();
        close();

      }
    });

    // close button
    closeButton = new JButton();
    closeButton.setText("Close");
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(closeButton);
    closeButton.setBounds(180, 150, 80, 25);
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
    da = null;
    // bundle = null;

  }

  /**
   * @param e
   */
  public void actionPerformed(ActionEvent e) {
    // TODO Auto-generated method stub

  }

}