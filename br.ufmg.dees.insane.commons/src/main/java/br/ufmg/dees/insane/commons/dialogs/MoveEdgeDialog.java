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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.LinkedList;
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
 * A dialog to move objects. <br>
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 16 fev 2009
 */
public class MoveEdgeDialog extends JDialog implements ActionListener {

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
  private JButton moveButton;
  private JButton cancelButton;

  // panel
  private JPanel panel;

  private InternalInterface intFrame;
  private Controller controller;
  private HalfEdgeDataStructure dataStructure;
  private DrawingArea da;
  private ResourceBundle bundle;

  private ArrayList<Edge> eList;
  private LinkedList<Vertex> vList;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public MoveEdgeDialog(InternalInterface parent, boolean modal) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.controller = (Controller) ((IView) parent.getView()).getController();
    this.dataStructure = controller.getModel();
    this.da = (DrawingArea) ((IView) parent.getView()).getDrawingArea();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJOGL",
        intFrame.getOwner().getLocale());
    eList = controller.getSelectedEdgesList();
    vList = dataStructure.getVerticesList(eList);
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

    Dimension dim = new Dimension(140, 220);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgMETitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // panel
    panel = new JPanel();
    panel.setLayout(null);
    panel.setBorder(BorderFactory.createTitledBorder(null, "Deltas", TitledBorder.DEFAULT_JUSTIFICATION,
        TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panel.setBounds(5, 5, 128, 185);
    getContentPane().add(panel);

    // labels
    // X
    labelX = new JLabel();
    labelX.setText("Delta X");
    labelX.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelX);
    labelX.setBounds(15, 18, 70, 25);
    // Y
    labelY = new JLabel();
    labelY.setText("Delta Y");
    labelY.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelY);
    labelY.setBounds(15, 48, 70, 25);
    // Z
    labelZ = new JLabel();
    labelZ.setText("Delta Z");
    labelZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelZ);
    labelZ.setBounds(15, 78, 70, 25);

    // fields
    // X
    fieldForX = new DecimalField();
    fieldForX.setText("0.0");
    fieldForX.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(fieldForX);
    fieldForX.setBounds(65, 18, 50, 25);
    // Y
    fieldForY = new DecimalField();
    fieldForY.setText("0.0");
    fieldForY.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(fieldForY);
    fieldForY.setBounds(65, 48, 50, 25);
    // Z
    fieldForZ = new DecimalField();
    fieldForZ.setText("0.0");
    fieldForZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(fieldForZ);
    fieldForZ.setBounds(65, 78, 50, 25);

    // move button
    moveButton = new JButton();

    moveButton.setText(bundle.getString("dlgMEMove"));
    moveButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(moveButton);
    moveButton.setBounds(25, 120, 80, 25);
    moveButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        boolean aux = false;
        double deltaX = 0;
        double deltaY = 0;
        double deltaZ = 0;
        try {
          deltaX = Double.parseDouble(fieldForX.getText());
          deltaY = Double.parseDouble(fieldForY.getText());
          deltaZ = Double.parseDouble(fieldForZ.getText());
          aux = true;
        } catch (NumberFormatException nfe) {
          aux = false;
        }

        if (aux) {
          if ((deltaX != 0) || (deltaY != 0) || (deltaZ != 0)) {
            for (int i = 0; i < eList.size(); i++) {
              Curve curve = eList.get(i).getShapeCurve();

              if (curve instanceof Circle) {

                if (!vList.contains(eList.get(i).getCenter())) {
                  vList.add(eList.get(i).getCenter());
                }

              } else if (curve instanceof Arc) {

                if (!vList.contains(eList.get(i).getCenter())) {
                  vList.add(eList.get(i).getCenter());
                }

                /*
                 * if (!vList.contains(dataStructure.getVertex(((Arc)
                 * curve).getAuxiliarPoint()))) {
                 * vList.add(dataStructure.getVertex(((Arc)
                 * curve).getAuxiliarPoint())); }
                 */

              } else if (curve instanceof QuadraticCurve) {

                if (!vList.contains(eList.get(i).getControl1())) {
                  vList.add(eList.get(i).getControl1());
                }

              } else if (curve instanceof CubicCurve) {

                if (!vList.contains(eList.get(i).getControl1())) {
                  vList.add(eList.get(i).getControl1());
                }

                if (!vList.contains(eList.get(i).getControl2())) {
                  vList.add(eList.get(i).getControl2());
                }
              }
            }

            for (int i = 0; i < vList.size(); i++) {
              vList.get(i).getCoords().setX(vList.get(i).getCoords().getX() + deltaX);
              vList.get(i).getCoords().setY(vList.get(i).getCoords().getY() + deltaY);
              vList.get(i).getCoords().setZ(vList.get(i).getCoords().getZ() + deltaZ);
            }

            for (int i = 0; i < eList.size(); i++) {
              Curve curve = eList.get(i).getShapeCurve();

              if (curve instanceof Circle) {
                ((Circle) curve).makeAuxiliarPoints();
              } else if (curve instanceof Arc) {
                ((Arc) curve).makeAuxiliarPoints();
              }
            }

            da.recompose();
            da.display();

            controller.deSelectAll();
            close();
          } else {
            JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgMEError2"), bundle.getString("dlgMEError"), 2);
          }
        } else {
          JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgMEError1"), bundle.getString("dlgMEError"), 2);
        }
      }
    });

    // cancel button
    cancelButton = new JButton();
    cancelButton.setText(bundle.getString("dlgClose"));
    cancelButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(cancelButton);
    cancelButton.setBounds(25, 150, 80, 25);
    cancelButton.addActionListener(new ActionListener() {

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
