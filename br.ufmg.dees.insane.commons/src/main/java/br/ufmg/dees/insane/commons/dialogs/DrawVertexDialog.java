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

import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.view.jogl.ViewState;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructVertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.InitHEDS;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

/**
 * A dialog to input a point.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 21 out 2008
 */
public class DrawVertexDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;

  // fields
  private DecimalField fieldForX;
  private DecimalField fieldForY;
  private DecimalField fieldForZ;

  // labels
  private JLabel labelX;
  private JLabel labelY;
  private JLabel labelZ;

  // buttons
  private JButton okButton;
  private JButton closeButton;

  // panel
  private JPanel panel;

  private InternalInterface intFrame;
  private HalfEdgeDataStructure dataStructure;
  private Controller controller;
  private DrawingArea da;
  private ViewState state;
  private ResourceBundle bundle;

  private IPoint3d coords;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public DrawVertexDialog(InternalInterface parent, boolean modal) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    this.controller = (Controller) ((IView) parent.getView()).getController();
    this.da = (DrawingArea) ((IView) parent.getView()).getDrawingArea();
    this.state = ((IView) this.intFrame.getView()).getViewState();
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

    this.setSize(new Dimension(150, 220));
    this.setPreferredSize(new Dimension(120, 220));
    this.setMaximumSize(new Dimension(120, 220));
    this.setMinimumSize(new Dimension(120, 220));

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgDVTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // panel
    panel = new JPanel();
    panel.setLayout(null);
    panel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDVCoords"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panel.setBounds(10, 5, 128, 180);
    getContentPane().add(panel);

    // labels
    // X
    labelX = new JLabel();
    labelX.setText("X");
    labelX.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelX);
    labelX.setBounds(25, 18, 30, 25);
    // Y
    labelY = new JLabel();
    labelY.setText("Y");
    labelY.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelY);
    labelY.setBounds(25, 48, 30, 25);
    // Z
    labelZ = new JLabel();
    labelZ.setText("Z");
    labelZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelZ);
    labelZ.setBounds(25, 78, 30, 25);

    // fields
    // X
    fieldForX = new DecimalField();
    fieldForX.setText("0.0");
    fieldForX.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(fieldForX);
    fieldForX.setBounds(55, 18, 50, 25);
    fieldForX.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldForX.setSelectionStart(0);
        fieldForX.setSelectionEnd(fieldForX.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });
    // Y
    fieldForY = new DecimalField();
    fieldForY.setText("0.0");
    fieldForY.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(fieldForY);
    fieldForY.setBounds(55, 48, 50, 25);
    fieldForY.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldForY.setSelectionStart(0);
        fieldForY.setSelectionEnd(fieldForY.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });
    // Z
    fieldForZ = new DecimalField();
    fieldForZ.setText("0.0");
    if (state.isZLocked()) {
      fieldForZ.setText("" + state.getZ());
    }
    fieldForZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(fieldForZ);
    fieldForZ.setBounds(55, 78, 50, 25);
    fieldForZ.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldForZ.setSelectionStart(0);
        fieldForZ.setSelectionEnd(fieldForZ.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });

    // ok button
    okButton = new JButton();

    okButton.setText(bundle.getString("dlgDMAddV"));
    okButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(okButton);
    okButton.setBounds(15, 115, 100, 25);
    okButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        boolean ac = false;
        double x, y, z;
        x = 0;
        y = 0;
        z = 0;
        try {
          x = Double.parseDouble(fieldForX.getText());
          y = Double.parseDouble(fieldForY.getText());
          z = Double.parseDouble(fieldForZ.getText());
          ac = true;
        } catch (NumberFormatException nfe) {
          ac = false;
        }

        if (ac) {
          coords = new IPoint3d(x, y, z);

          if (dataStructure.getVerticesList().size() == 0) {
            InitHEDS opMVFS = new InitHEDS(dataStructure);
            opMVFS.addVertex(coords);
            controller.setModel(dataStructure);
          } else {
            if (dataStructure.getFacesList().size() != 0) {
              if ((dataStructure.getFacesList().getFirst().getId()) == null) {
                dataStructure.getFacesList().removeFirst();
              }
            }
            ConstructVertex opMV = new ConstructVertex(dataStructure);
            opMV.addVertex(coords);
            controller.setModel(dataStructure);
          }

          fieldForX.setText("0.0");
          fieldForY.setText("0.0");
          fieldForZ.setText("0.0");
          if (state.isZLocked()) {
            fieldForZ.setText("" + state.getZ());
          }
          fieldForX.repaint();
          fieldForY.repaint();
          fieldForZ.repaint();

          da.recompose();
          da.display();
          ac = false;
        } else {
          JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgDVError1"), bundle.getString("dlgDVError"), 2);
        }

      }
    });
    getRootPane().setDefaultButton(okButton);

    // close button
    closeButton = new JButton();
    closeButton.setText(bundle.getString("dlgClose"));
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(closeButton);
    closeButton.setBounds(15, 145, 100, 25);
    closeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        close();
      }
    });

    // panel.updateUI();

  } // end of initComponents

  /**
   * The method disposes this dialog.
   */
  private void close() {
    this.dispose();
  }

  /** {@inheritDoc} */
  public void actionPerformed(ActionEvent e) {
    // TODO Auto-generated method stub

  }

} // end
