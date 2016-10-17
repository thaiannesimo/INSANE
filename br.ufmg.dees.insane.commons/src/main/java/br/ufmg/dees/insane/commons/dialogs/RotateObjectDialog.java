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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructVertex;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

/**
 * A dialog to rotate an object.
 * 
 * @author Vilela, Carlos Henrique Belem & Cordeiro, Coelho Debora
 * @since 09 mar 2009
 */
public class RotateObjectDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  // labels
  private JLabel labelPosition1;
  private JLabel labelPosition2;
  private JLabel labelRotationAngle;

  // fields
  private DecimalField fieldPosition1;
  private DecimalField fieldPosition2;
  private DecimalField fieldRotationAngle;

  // buttons
  private JButton buttonOk;
  private JButton buttonCancel;

  // check box
  private JCheckBox checkBoxCopy;

  // radio buttons
  private JRadioButton radioButtonX;
  private JRadioButton radioButtonY;
  private JRadioButton radioButtonZ;

  // panels
  private JPanel panelRotateAxis;
  private JPanel panelAxisPosition;
  private JPanel panelDetails;

  private InternalInterface intFrame;
  private HalfEdgeDataStructure dataStructure;
  private Controller controller;
  private DrawingArea da;
  private ResourceBundle bundle;

  // array lists
  private ArrayList<String> verticesIdList = new ArrayList<String>();
  private ArrayList<String> edgesIdList = new ArrayList<String>();
  private ArrayList<String> alreadyMovedsEdgesIdList = new ArrayList<String>();

  private HashMap<String, Vertex> moveds = new HashMap<String, Vertex>();

  private int axis = 3; // (1)X / (2)Y / (3)Z
  private double angle;
  private double position1;
  private double position2;

  // *****************************************************************************************************************************************

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public RotateObjectDialog(InternalInterface parent, boolean modal) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJOGL",
        intFrame.getOwner().getLocale());
    initComponents();
  }

  // *****************************************************************************************************************************************

  /**
   * Initializes the components of the dialog.
   */
  public void initComponents() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(243, 252);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgRotOTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // *****************************************************************************************************************************************

    // initializing all the variables
    labelRotationAngle = new JLabel();
    labelPosition1 = new JLabel();
    labelPosition2 = new JLabel();
    fieldRotationAngle = new DecimalField();
    fieldPosition1 = new DecimalField();
    fieldPosition2 = new DecimalField();
    buttonOk = new JButton();
    buttonCancel = new JButton();
    checkBoxCopy = new JCheckBox();
    radioButtonX = new JRadioButton();
    radioButtonY = new JRadioButton();
    radioButtonZ = new JRadioButton();
    panelRotateAxis = new JPanel();
    panelAxisPosition = new JPanel();
    panelDetails = new JPanel();

    // *****************************************************************************************************************************************

    // panel rotate axis
    panelRotateAxis.setLayout(null);
    panelRotateAxis.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgRotORotAxis"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelRotateAxis.setBounds(5, 5, 230, 50);
    getContentPane().add(panelRotateAxis);

    // radio button X
    radioButtonX.setText("X");
    radioButtonX.setFont(new Font("Arial", Font.PLAIN, 11));
    radioButtonX.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    radioButtonX.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (radioButtonX.isSelected()) {
          radioButtonY.setSelected(false);
          radioButtonZ.setSelected(false);
          labelPosition1.setText("Y =");
          labelPosition1.repaint();
          labelPosition2.setText("Z =");
          labelPosition2.repaint();
          panelAxisPosition.repaint();
          axis = 1;
        } else if (!radioButtonY.isSelected() && !radioButtonZ.isSelected()) {
          radioButtonX.setSelected(true);
        }
      }
    });
    radioButtonX.setMargin(new Insets(0, 0, 0, 0));
    panelRotateAxis.add(radioButtonX);
    radioButtonX.setBounds(30, 20, 60, 20);

    // radio button Y
    radioButtonY.setText("Y");
    radioButtonY.setFont(new Font("Arial", Font.PLAIN, 11));
    radioButtonY.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    radioButtonY.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (radioButtonY.isSelected()) {
          radioButtonX.setSelected(false);
          radioButtonZ.setSelected(false);
          labelPosition1.setText("X =");
          labelPosition1.repaint();
          labelPosition2.setText("Z =");
          labelPosition2.repaint();
          panelAxisPosition.repaint();
          axis = 2;
        } else if (!radioButtonX.isSelected() && !radioButtonZ.isSelected()) {
          radioButtonY.setSelected(true);
        }
      }
    });
    radioButtonY.setMargin(new Insets(0, 0, 0, 0));
    panelRotateAxis.add(radioButtonY);
    radioButtonY.setBounds(100, 20, 60, 20);

    // radio button Z
    radioButtonZ.setText("Z");
    radioButtonZ.setFont(new Font("Arial", Font.PLAIN, 11));
    radioButtonZ.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    radioButtonZ.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (radioButtonZ.isSelected()) {
          radioButtonY.setSelected(false);
          radioButtonX.setSelected(false);
          labelPosition1.setText("X =");
          labelPosition1.repaint();
          labelPosition2.setText("Y =");
          labelPosition2.repaint();
          panelAxisPosition.repaint();
          axis = 3;
        } else if (!radioButtonY.isSelected() && !radioButtonX.isSelected()) {
          radioButtonZ.setSelected(true);
        }
      }
    });
    radioButtonZ.setMargin(new Insets(0, 0, 0, 0));
    panelRotateAxis.add(radioButtonZ);
    radioButtonZ.setBounds(160, 20, 60, 20);

    // *****************************************************************************************************************************************

    // panel axis position
    panelAxisPosition.setLayout(null);
    panelAxisPosition.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgRotOAxisPosition"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelAxisPosition.setBounds(5, 58, 230, 50);
    getContentPane().add(panelAxisPosition);

    // label position 1
    labelPosition1.setText("X =");
    labelPosition1.setFont(new Font("Arial", Font.PLAIN, 11));
    panelAxisPosition.add(labelPosition1);
    labelPosition1.setBounds(35, 15, 50, 25);

    // field position 1
    fieldPosition1.setText("0.0");
    fieldPosition1.setFont(new Font("Arial", Font.PLAIN, 11));
    panelAxisPosition.add(fieldPosition1);
    fieldPosition1.setBounds(65, 15, 30, 25);

    // label position 2
    labelPosition2.setText("Y =");
    labelPosition2.setFont(new Font("Arial", Font.PLAIN, 11));
    panelAxisPosition.add(labelPosition2);
    labelPosition2.setBounds(135, 15, 50, 25);

    // field position 2
    fieldPosition2.setText("0.0");
    fieldPosition2.setFont(new Font("Arial", Font.PLAIN, 11));
    panelAxisPosition.add(fieldPosition2);
    fieldPosition2.setBounds(165, 15, 30, 25);

    // *****************************************************************************************************************************************

    // panel details
    panelDetails.setLayout(null);
    panelDetails.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgMOPanelDetails"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelDetails.setBounds(5, 110, 230, 77);
    getContentPane().add(panelDetails);

    // label rotation angle
    labelRotationAngle.setText(bundle.getString("dlgRotORotAngle"));
    labelRotationAngle.setFont(new Font("Arial", Font.PLAIN, 11));
    panelDetails.add(labelRotationAngle);
    labelRotationAngle.setBounds(10, 15, 150, 25);

    // field rotation angle
    fieldRotationAngle.setText("90.0");
    fieldRotationAngle.setFont(new Font("Arial", Font.PLAIN, 11));
    panelDetails.add(fieldRotationAngle);
    fieldRotationAngle.setBounds(175, 15, 40, 25);

    // check box copy
    checkBoxCopy.setText(bundle.getString("dlgRotOMakeCopies"));
    checkBoxCopy.setFont(new Font("Arial", Font.PLAIN, 11));
    panelDetails.add(checkBoxCopy);
    checkBoxCopy.setBounds(10, 45, 180, 25);

    // *****************************************************************************************************************************************

    // button ok
    buttonOk = new JButton();
    buttonOk.setText("OK");
    buttonOk.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(buttonOk);
    buttonOk.setBounds(20, 192, 80, 25);
    buttonOk.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        double angleDegrees = 0;
        boolean aux = false;
        try {
          angleDegrees = Double.parseDouble(fieldRotationAngle.getText().trim());
          angle = Math.toRadians(angleDegrees);
          position1 = Double.parseDouble(fieldPosition1.getText().trim());
          position2 = Double.parseDouble(fieldPosition2.getText().trim());
          aux = true;
        } catch (NumberFormatException nfe) {
          aux = false;
        }

        for (int i = 0; i < controller.getSelectedVerticesList().size(); i++) {
          verticesIdList.add(controller.getSelectedVerticesList().get(i).getId());
        }
        for (int i = 0; i < controller.getSelectedEdgesList().size(); i++) {
          edgesIdList.add(controller.getSelectedEdgesList().get(i).getId());
        }

        if (aux & (angle != 0)) {
          if (!checkBoxCopy.isSelected()) {
            for (int i = 0; i < verticesIdList.size(); i++) {
              if (dataStructure.verifyEdge(verticesIdList.get(i))) {
                ArrayList<String> aux2 = dataStructure.getEdgesByVertexId(verticesIdList.get(i));
                for (int j = 0; j < aux2.size(); j++) {
                  Edge edgeAux = dataStructure.getEdge(aux2.get(j));
                  if (edgeAux.getShapeCurve() instanceof Arc) {
                    if (!edgesIdList.contains(edgeAux.getId())) {
                      edgesIdList.add(edgeAux.getId());
                    }
                  } else if (edgeAux.getShapeCurve() instanceof Circle) {
                    if (!edgesIdList.contains(edgeAux.getId())) {
                      edgesIdList.add(edgeAux.getId());
                    }
                  } else {
                    rotateVertexId(verticesIdList.get(i));
                  }
                }
              } else {
                rotateVertexId(verticesIdList.get(i));
              }
            }
            for (int i = 0; i < edgesIdList.size(); i++) {
              rotateEdgeId(edgesIdList.get(i));
            }
          } else {
            for (int i = 0; i < verticesIdList.size(); i++) {
              rotateVertexId(verticesIdList.get(i));
            }
            for (int i = 0; i < edgesIdList.size(); i++) {
              rotateAndCopyEdge(edgesIdList.get(i));
            }
          }

          moveds = new HashMap<String, Vertex>();
          verticesIdList = new ArrayList<String>();
          edgesIdList = new ArrayList<String>();

          da.recompose();
          da.display();
          controller.deSelectAll();
          close();
        } else {
          JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgRotOError1") + bundle.getString("dlgRotOError2"),
              bundle.getString("dlgRotOError"), 2);
        }
      }
    });

    // close button
    buttonCancel = new JButton();
    buttonCancel.setText(bundle.getString("dlgClose"));
    buttonCancel.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(buttonCancel);
    buttonCancel.setBounds(140, 192, 80, 25);
    buttonCancel.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        close();
      }
    });

    // *****************************************************************************************************************************************

    // initial selection
    radioButtonX.setSelected(false);
    radioButtonY.setSelected(false);
    radioButtonZ.setSelected(true);
    checkBoxCopy.setSelected(false);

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

  /**
   * Rotates the vertex by the id.
   * 
   * @param id the id of the vertex
   * @return the rotated vertex
   */
  private Vertex rotateVertexId(String id) {
    Vertex v = dataStructure.getVertex(id);
    if (!moveds.containsKey(id)) {
      if (!checkBoxCopy.isSelected()) {
        double deltaX, deltaY, deltaZ;
        double x = 0.0;
        double y = 0.0;
        double z = 0.0;

        switch (axis) {
        case (1): // axis X
          deltaY = v.getCoords().getY() - position1;
          deltaZ = v.getCoords().getZ() - position2;

          x = v.getCoords().getX();
          y = -Math.sin(angle) * deltaZ + Math.cos(angle) * deltaY;
          z = -Math.cos(angle) * deltaZ - Math.sin(angle) * deltaY;
          break;
        case (2): // axis Y
          deltaX = v.getCoords().getX() - position1;
          deltaZ = v.getCoords().getZ() - position2;

          x = Math.sin(angle) * deltaZ + Math.cos(angle) * deltaX;
          y = v.getCoords().getY();
          z = Math.cos(angle) * deltaZ - Math.sin(angle) * deltaX;
          break;
        case (3): // axis Z
          deltaX = v.getCoords().getX() - position1;
          deltaY = v.getCoords().getY() - position2;

          x = Math.cos(angle) * deltaX - Math.sin(angle) * deltaY;
          y = Math.sin(angle) * deltaX + Math.cos(angle) * deltaY;
          z = v.getCoords().getZ();
          break;
        default:
          break;
        }

        IPoint3d coords = new IPoint3d(x, y, z);
        v.setCoords(coords);

        if (dataStructure.verifyEdge(id)) {
          ArrayList<String> aux = dataStructure.getEdgesByVertexId(dataStructure.getVertex(id).getId());
          for (int i = 0; i < aux.size(); i++) {
            Edge edgeAux = dataStructure.getEdge(aux.get(i));
            if (edgeAux.getShapeCurve() instanceof Arc) {
              if (!edgesIdList.contains(edgeAux.getId())) {
                rotateEdgeId(edgeAux.getId());
                edgesIdList.add(edgeAux.getId());
              }
            } else if (edgeAux.getShapeCurve() instanceof Circle) {
              if (!edgesIdList.contains(edgeAux.getId())) {
                rotateEdgeId(edgeAux.getId());
                edgesIdList.add(edgeAux.getId());
              }
            } else if (edgeAux.getShapeCurve() instanceof QuadraticCurve) {
              if (edgeAux.getVStart().getId() == v.getId()) {
                ((QuadraticCurve) edgeAux.getShapeCurve()).setPIni(coords);
              }
              if (edgeAux.getVEnd().getId() == v.getId()) {
                ((QuadraticCurve) edgeAux.getShapeCurve()).setPEnd(coords);
              }
              if (edgeAux.getControl1().getId() == v.getId()) {
                ((QuadraticCurve) edgeAux.getShapeCurve()).setControlPoint(coords);
              }
              ((QuadraticCurve) edgeAux.getShapeCurve()).discrete();
            } else if (edgeAux.getShapeCurve() instanceof CubicCurve) {
              if (edgeAux.getVStart().getId() == v.getId()) {
                ((CubicCurve) edgeAux.getShapeCurve()).setPIni(coords);
              }
              if (edgeAux.getVEnd().getId() == v.getId()) {
                ((CubicCurve) edgeAux.getShapeCurve()).setPEnd(coords);
              }
              if (edgeAux.getControl1().getId() == v.getId()) {
                ((CubicCurve) edgeAux.getShapeCurve()).setCtrl1(coords);
              }
              if (edgeAux.getControl2().getId() == v.getId()) {
                ((CubicCurve) edgeAux.getShapeCurve()).setCtrl2(coords);
              }
              ((CubicCurve) edgeAux.getShapeCurve()).discrete();
            }
          }
        }
      } else {
        double deltaX, deltaY, deltaZ;
        double x = 0.0;
        double y = 0.0;
        double z = 0.0;

        switch (axis) {
        case (1): // axis X
          deltaY = v.getCoords().getY() - position1;
          deltaZ = v.getCoords().getZ() - position2;

          x = v.getCoords().getX();
          y = -Math.sin(angle) * deltaZ + Math.cos(angle) * deltaY;
          z = -Math.cos(angle) * deltaZ - Math.sin(angle) * deltaY;
          break;
        case (2): // axis Y
          deltaX = v.getCoords().getX() - position1;
          deltaZ = v.getCoords().getZ() - position2;

          x = Math.sin(angle) * deltaZ + Math.cos(angle) * deltaX;
          y = v.getCoords().getY();
          z = Math.cos(angle) * deltaZ - Math.sin(angle) * deltaX;
          break;
        case (3): // axis Z
          deltaX = v.getCoords().getX() - position1;
          deltaY = v.getCoords().getY() - position2;

          x = Math.cos(angle) * deltaX - Math.sin(angle) * deltaY;
          y = Math.sin(angle) * deltaX + Math.cos(angle) * deltaY;
          z = v.getCoords().getZ();
          break;
        default:
          break;
        }

        IPoint3d coords = new IPoint3d(x, y, z);
        if (!coords.equals(v.getCoords())) {
          ConstructVertex opMV = new ConstructVertex(dataStructure);
          opMV.addVertex(coords);
          v = dataStructure.getVerticesList().getLast();
        }

      }
      moveds.put(id, v);
    } else {
      v = (Vertex) moveds.get(id);
    }

    return v;
  }

  /**
   * This method rotates the edge by the id.
   * 
   * @param id the id of the edge
   */
  private void rotateEdgeId(String id) {
    Edge e = dataStructure.getEdge(id);
    Curve curve = e.getShapeCurve();
    if (!alreadyMovedsEdgesIdList.contains(id)) {
      alreadyMovedsEdgesIdList.add(id);
      if (curve instanceof Circle) {
        // move the center point
        Vertex center = this.rotateVertexId(e.getCenter().getId());
        ((Circle) e.getShapeCurve()).setCenter(center.getCoords());
        // move the start point
        Vertex start = this.rotateVertexId(e.getVStart().getId());
        ((Circle) e.getShapeCurve()).setPStart(start.getCoords());
        // redo the circle
        ((Circle) e.getShapeCurve()).makeAuxiliarPoints();
      } else if (curve instanceof Arc) {
        // move the center point
        Vertex center = this.rotateVertexId(e.getCenter().getId());
        ((Arc) e.getShapeCurve()).setCenter(center.getCoords());
        // move the control point (for the mapping of the arc)
        IPoint3d aux = new IPoint3d(center.getCoords().getX() + 10, center.getCoords().getY(),
            center.getCoords().getZ());
        ((Arc) e.getShapeCurve()).setAuxiliarPoint(aux);
        // move the end point
        Vertex end = this.rotateVertexId(e.getVEnd().getId());
        ((Arc) e.getShapeCurve()).setEnd(end.getCoords());
        // move the start point
        Vertex start = this.rotateVertexId(e.getVStart().getId());
        ((Arc) e.getShapeCurve()).setStart(start.getCoords());
        // redo the arc
        ((Arc) e.getShapeCurve()).setEnd(e.getVEnd().getCoords());
        ((Arc) e.getShapeCurve()).setStart(e.getVStart().getCoords());
        ((Arc) e.getShapeCurve()).makeAuxiliarPoints();
      } else if (curve instanceof QuadraticCurve) {
        // move the control point
        Vertex control = this.rotateVertexId(e.getControl1().getId());
        ((QuadraticCurve) e.getShapeCurve()).setControlPoint((control.getCoords()));
        // move the start point
        Vertex start = this.rotateVertexId(e.getVStart().getId());
        ((QuadraticCurve) e.getShapeCurve()).setPIni(start.getCoords());
        // move the end point
        Vertex end = this.rotateVertexId(e.getVEnd().getId());
        ((QuadraticCurve) e.getShapeCurve()).setPEnd(end.getCoords());
        // redo the quadratic curve
        ((QuadraticCurve) e.getShapeCurve()).discrete();
      } else if (curve instanceof CubicCurve) {
        // move the control point 1
        Vertex control = this.rotateVertexId(e.getControl1().getId());
        ((CubicCurve) e.getShapeCurve()).setCtrl1(control.getCoords());
        // move the control point 2
        Vertex control2 = this.rotateVertexId(e.getControl2().getId());
        ((CubicCurve) e.getShapeCurve()).setCtrl2(control2.getCoords());
        // move the start point
        Vertex start = this.rotateVertexId(e.getVStart().getId());
        ((CubicCurve) e.getShapeCurve()).setPIni(start.getCoords());
        // move the end point
        Vertex end = this.rotateVertexId(e.getVEnd().getId());
        ((CubicCurve) e.getShapeCurve()).setPEnd(end.getCoords());
        // redo the cubic curve
        ((CubicCurve) e.getShapeCurve()).discrete();
      } else if (curve == null) {
        // move the start point
        Vertex start = this.rotateVertexId(e.getVStart().getId());
        e.setVStart(start);
        // move the end point
        Vertex end = this.rotateVertexId(e.getVEnd().getId());
        e.setVEnd(end);
      }
    }
  }

  /**
   * This method rotates and copies the selected edge by the id.
   * 
   * @param id the id of the edge
   * @return the rotated and copied edge
   */
  private Edge rotateAndCopyEdge(String id) {
    Edge e = dataStructure.getEdge(id);
    Curve curve = e.getShapeCurve();
    Edge edge = new Edge();

    if (!alreadyMovedsEdgesIdList.contains(id)) {
      alreadyMovedsEdgesIdList.add(id);
      if (curve == null) {
        // copy the start point
        Vertex start = rotateVertexId(e.getVStart().getId());
        // copy the end point
        Vertex end = rotateVertexId(e.getVEnd().getId());
        // make a new straight edge
        ConstructEdge opME = new ConstructEdge(dataStructure);
        opME.addEdge(start, end);
        edge = opME.getEdge();
      } else if (curve instanceof Circle) {
        // copy the center point
        Vertex center = rotateVertexId(e.getCenter().getId());
        center.setCtrlVertex(true);
        // copy the start point
        Vertex start = rotateVertexId(e.getVStart().getId());
        // make a new circle
        Circle circle = new Circle(center.getCoords(), start.getCoords());
        ConstructEdge opME = new ConstructEdge(dataStructure);
        opME.addEdge(start, start, center, circle);
        edge = opME.getEdge();
      } else if (curve instanceof Arc) {
        // copy the center point
        Vertex center = rotateVertexId(e.getCenter().getId());
        center.setCtrlVertex(true);
        // copy the start point
        Vertex start = rotateVertexId(e.getVStart().getId());
        // copy the end point
        Vertex end = rotateVertexId(e.getVEnd().getId());
        // make a new arc
        IPoint3d aux = new IPoint3d(center.getCoords().getX() + 10, center.getCoords().getY(),
            center.getCoords().getZ());
        Arc arc = new Arc(center.getCoords(), start.getCoords(), end.getCoords(), aux);
        ConstructEdge opME = new ConstructEdge(dataStructure);
        opME.addEdge(start, end, center, arc);
        edge = opME.getEdge();
      } else if (curve instanceof QuadraticCurve) {
        // copy the control point
        Vertex control = rotateVertexId(e.getControl1().getId());
        control.setCtrlVertex(true);
        // copy the start point
        Vertex start = rotateVertexId(e.getVStart().getId());
        // copy the end point
        Vertex end = rotateVertexId(e.getVEnd().getId());
        // make a new quadratic curve
        QuadraticCurve quad = new QuadraticCurve(start.getCoords(), control.getCoords(), end.getCoords());
        ConstructEdge opME = new ConstructEdge(dataStructure);
        opME.addEdge(start, end, control, null, quad);
        edge = opME.getEdge();
      } else if (curve instanceof CubicCurve) {
        // copy the control point 1
        Vertex control1 = rotateVertexId(e.getControl1().getId());
        control1.setCtrlVertex(true);
        // copy the control point 2
        Vertex control2 = rotateVertexId(e.getControl2().getId());
        control2.setCtrlVertex(true);
        // copy the start point
        Vertex start = rotateVertexId(e.getVStart().getId());
        // copy the end point
        Vertex end = rotateVertexId(e.getVEnd().getId());
        // make a new quadratic curve
        CubicCurve cubic = new CubicCurve(start.getCoords(), control1.getCoords(), control2.getCoords(),
            end.getCoords());
        ConstructEdge opME = new ConstructEdge(dataStructure);
        opME.addEdge(start, end, control1, control2, cubic);
        edge = opME.getEdge();
      }
    }

    return edge;

  }

} // end
