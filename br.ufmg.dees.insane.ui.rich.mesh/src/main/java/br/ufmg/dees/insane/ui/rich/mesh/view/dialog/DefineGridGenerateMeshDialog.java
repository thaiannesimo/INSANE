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
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.ui.rich.mesh.InternalInterfacePlaneMesh;
import br.ufmg.dees.insane.ui.rich.mesh.constructors.GridBasedMeshConstructor;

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
 * A class to organize the semi-grid mesh generator.
 * 
 * @author Gabriel Neves Alves Ferreira, Roque Luiz da Silva Pitangueira, Samuel
 *         Silva Penna.
 * @since April, 2015.
 */
public class DefineGridGenerateMeshDialog extends JDialog implements ActionListener {

  /**
   * The default constructor.
   * 
   * @param parent The parent to be set.
   * @param modal The modal to be set.
   * @param elementSize The average size of the sides of the triangular
   *          elements.
   */
  public DefineGridGenerateMeshDialog(InternalInterfacePlaneMesh parent, boolean modal,
      double elementSize) {
    super(parent.getOwner(), modal);
    clearAll();
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.elementSize = elementSize;
    initComponents();
  }

  private static final long serialVersionUID = 1L;

  private double elementSize;

  // buttons
  private JRadioButton quad;
  private JRadioButton hex;
  private JButton okButton;

  // panel
  private JPanel panelCenterDecision;

  private InternalInterfacePlaneMesh intFrame;
  private Controller controller;

  /**
   * 
   */
  public void initComponents() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(300, 160);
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
    panelCenterDecision.setBounds(5, 5, 275, 80);
    getContentPane().add(panelCenterDecision);

    // transfiniteMapping radio button
    quad = new JRadioButton();
    quad.setText("QUAD");
    quad.setFont(new Font("Arial", Font.PLAIN, 11));
    quad.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    quad.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (quad.isSelected()) {
          quad.setSelected(true);
          hex.setSelected(false);
        } else if (!hex.isSelected()) {
          quad.setSelected(true);
        }
      }
    });
    quad.setMargin(new Insets(0, 0, 0, 0));
    panelCenterDecision.add(quad);
    quad.setBounds(20, 20, 260, 20);

    // randomNodeGeneration radio button
    hex = new JRadioButton();
    hex.setText("HEX");
    hex.setFont(new Font("Arial", Font.PLAIN, 11));
    hex.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    hex.setSelected(true);
    hex.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (hex.isSelected()) {
          hex.setSelected(true);
          quad.setSelected(false);
        } else if (!quad.isSelected()) {
          hex.setSelected(true);
        }
      }
    });
    hex.setMargin(new Insets(0, 0, 0, 0));
    panelCenterDecision.add(hex);
    hex.setBounds(20, 50, 260, 20);

    // ok button
    okButton = new JButton();
    okButton.setText("OK");
    okButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(okButton);
    okButton.setBounds(35, 90, 80, 25);

    okButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {

        HalfEdgeDataStructure original = new HalfEdgeDataStructure();

        if (controller.getModel().getValues().containsKey("originalDataStructure")) {
          original = (HalfEdgeDataStructure) controller.getModel()
              .getValue("originalDataStructure");
        } else {
          original = controller.getModel();
        }

        // intFrame.getView().getViewStateJOGL().getVertexVisualizable().setIsOn(false);
        controller.deSelectAll();

        GridBasedMeshConstructor meshConstructor = new GridBasedMeshConstructor(controller,
            original, original.getFacesList().getFirst(), elementSize, hex.isSelected());
        Thread threadMesh = new Thread(meshConstructor);

        GeneratingMeshDialog dlg = new GeneratingMeshDialog(intFrame, threadMesh, false);
        meshConstructor.setDlg(dlg);

        threadMesh.start();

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