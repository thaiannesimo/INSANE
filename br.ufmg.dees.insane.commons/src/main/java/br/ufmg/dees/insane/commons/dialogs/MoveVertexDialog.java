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
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;
//import java.util.LinkedList;
//import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorME;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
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
public class MoveVertexDialog extends JDialog implements ActionListener {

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
  private DrawingArea da;
  private HalfEdgeDataStructure dataStructure;
  private ResourceBundle bundle;

  private ArrayList<Vertex> vList;
  private ArrayList<Vertex> vCtrlList = new ArrayList<Vertex>();

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public MoveVertexDialog(InternalInterface parent, boolean modal) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.controller = (Controller) ((IView) parent.getView()).getController();
    this.da = (DrawingArea) ((IView) parent.getView()).getDrawingArea();
    this.dataStructure = controller.getModel();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJOGL",
        intFrame.getOwner().getLocale());
    vList = controller.getSelectedVerticesList();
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
    this.setTitle(bundle.getString("dlgMVTitle"));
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
            for (int i = 0; i < vList.size(); i++) {
              if (vList.get(i).isCtrlVertex()) {
                vCtrlList.add(vList.get(i));
                vList.remove(i);
              }
            }

            for (int i = 0; i < vList.size(); i++) {

              Vertex prov = vList.get(i);

              double x = vList.get(i).getCoords().getX() + deltaX;
              double y = vList.get(i).getCoords().getY() + deltaY;
              double z = vList.get(i).getCoords().getZ() + deltaZ;

              IPoint3d coords = new IPoint3d(x, y, z);

              // PROBLEMA AKIII.........seta as novas coordenadas

              if (dataStructure.getVertex(coords) == null) {
                vList.get(i).setCoords(coords);
              } else {
                dataStructure.removeVertexList(vList.get(i));
                prov = dataStructure.getVertex(coords);
              }

              // ArrayList<Edge> test =
              // dataStructure.getEdgesArray(vList.get(i));
              /*
               * vList.get(i).getCoords().setX(vList.get(i).getCoords ().getX()
               * + deltaX); vList.get(i).getCoords().setY
               * (vList.get(i).getCoords().getY() + deltaY); vList.
               * get(i).getCoords().setZ(vList.get(i).getCoords ().getZ() +
               * deltaZ);
               */
              ArrayList<Edge> vStartEdges = new ArrayList<Edge>();
              ArrayList<Edge> vEndEdges = new ArrayList<Edge>();

              for (int j = 0; j < dataStructure.getEdges(vList.get(i)).size(); j++) {
                if (dataStructure.getEdges(vList.get(i)).get(j).getShapeCurve() instanceof Circle) {
                  Circle circle = (Circle) dataStructure.getEdges(vList.get(i)).get(j).getShapeCurve();

                  IPoint3d newCenter = new IPoint3d(circle.getCenter().getX() + deltaX,
                      circle.getCenter().getY() + deltaY, circle.getCenter().getZ() + deltaZ);

                  circle.getCenter().setX(newCenter.getX());
                  circle.getCenter().setY(newCenter.getY());
                  circle.getCenter().setZ(newCenter.getZ());

                  circle.getPStart().setX(vList.get(i).getCoords().getX());
                  circle.getPStart().setY(vList.get(i).getCoords().getY());
                  circle.getPStart().setZ(vList.get(i).getCoords().getZ());

                  vList.remove(circle.getPStart());

                  circle.makeAuxiliarPoints();
                  vCtrlList.remove(dataStructure.getVertex(newCenter));
                } else if (dataStructure.getEdges(vList.get(i)).get(j).getShapeCurve() instanceof Arc) {

                  Arc arc = (Arc) dataStructure.getEdges(vList.get(i)).get(j).getShapeCurve();

                  IPoint3d newCenter = new IPoint3d(arc.getCenter().getX() + deltaX, arc.getCenter().getY() + deltaY,
                      arc.getCenter().getZ() + deltaZ);

                  arc.getCenter().setX(newCenter.getX());
                  arc.getCenter().setY(newCenter.getY());
                  arc.getCenter().setZ(newCenter.getZ());

                  IPoint3d newAux = new IPoint3d(arc.getAuxiliarPoint().getX() + deltaX,
                      arc.getAuxiliarPoint().getY() + deltaY, arc.getAuxiliarPoint().getZ() + deltaZ);

                  arc.getAuxiliarPoint().setX(newAux.getX());
                  arc.getAuxiliarPoint().setY(newAux.getY());
                  arc.getAuxiliarPoint().setZ(newAux.getZ());

                  vCtrlList.remove(dataStructure.getVertex(newCenter));
                  vCtrlList.remove(dataStructure.getVertex(newAux));

                  /*
                   * if (vList.get(i).getCoords().equals(arc.getStart ())) {
                   * vList.remove(arc.getEnd());
                   * arc.getEnd().setX(arc.getEnd().getX() + deltaX);
                   * arc.getEnd().setY(arc.getEnd().getY() + deltaY);
                   * arc.getEnd().setZ(arc.getEnd().getZ() + deltaZ); } else if
                   * (vList.get(i).getCoords ().equals(arc.getEnd())) {
                   * vList.remove(arc.getStart());
                   * arc.getStart().setX(arc.getStart().getX() + deltaX);
                   * arc.getStart().setY(arc.getStart().getY() + deltaY);
                   * arc.getStart().setZ(arc.getStart().getZ() + deltaZ); }
                   */

                  arc.getEnd().setX(arc.getEnd().getX() + deltaX);
                  arc.getEnd().setY(arc.getEnd().getY() + deltaY);
                  arc.getEnd().setZ(arc.getEnd().getZ() + deltaZ);

                  arc.getStart().setX(arc.getStart().getX() + deltaX);
                  arc.getStart().setY(arc.getStart().getY() + deltaY);
                  arc.getStart().setZ(arc.getStart().getZ() + deltaZ);

                  vList.remove(arc.getEnd());

                  vList.remove(arc.getStart());

                  arc.makeAuxiliarPoints();

                  /*
                   * Arc arc = (Arc) dataStructure.getEdgesArray
                   * (vList.get(i)).get(j).getShapeCurve();
                   * 
                   * IPoint3d newCenter = new IPoint3d(arc.getCenter().getX() +
                   * deltaX, arc.getCenter().getY() + deltaY,
                   * arc.getCenter().getZ() + deltaZ);
                   * 
                   * arc.getCenter().setX(newCenter.getX());
                   * arc.getCenter().setY(newCenter.getY());
                   * arc.getCenter().setZ(newCenter.getZ());
                   * 
                   * IPoint3d newAux = new
                   * IPoint3d(arc.getAuxiliarPoint().getX() + deltaX,
                   * arc.getAuxiliarPoint().getY() + deltaY,
                   * arc.getAuxiliarPoint().getZ() + deltaZ);
                   * 
                   * arc.getAuxiliarPoint().setX(newAux.getX()) ;
                   * arc.getAuxiliarPoint().setY(newAux.getY( ));
                   * arc.getAuxiliarPoint().setZ(newAux.getZ ());
                   * 
                   * vCtrlList.remove(dataStructure.getVertex( newCenter));
                   * vCtrlList.remove(dataStructure .getVertex(newAux));
                   */

                  /*
                   * if (((prov.getCoords().getX() !=
                   * vList.get(i).getCoords().getX()) ||
                   * (prov.getCoords().getY() !=
                   * vList.get(i).getCoords().getY()) ||
                   * (prov.getCoords().getZ() !=
                   * vList.get(i).getCoords().getZ())) &&
                   * prov.getCoords().getCoords() != arc.getStart().getCoords()
                   * && prov.getCoords().getCoords() !=
                   * arc.getEnd().getCoords()){
                   */
                  /*
                   * if (vList.get(i).getCoords().equals(arc.getStart
                   * ().getCoords())) { vList.remove(arc.getEnd());
                   * arc.getEnd().setX(arc.getEnd().getX() + deltaX);
                   * arc.getEnd().setY(arc.getEnd().getY() + deltaY);
                   * arc.getEnd().setZ(arc.getEnd().getZ() + deltaZ); } else if
                   * (vList.get(i).getCoords
                   * ().equals(arc.getEnd().getCoords())) {
                   * vList.remove(arc.getStart());
                   * arc.getStart().setX(arc.getStart().getX() + deltaX);
                   * arc.getStart().setY(arc.getStart().getY() + deltaY);
                   * arc.getStart().setZ(arc.getStart().getZ() + deltaZ); }
                   */

                  /*
                   * else { if (((x-deltaX) == arc.getEnd().getX()) &&
                   * ((y-deltaY) == arc.getEnd().getY()) && ((z-deltaZ) ==
                   * arc.getEnd().getZ())) {
                   * 
                   * double dist = Math.sqrt(Math.pow((arc.getStart ().getX()-
                   * vList.get(i).getCoords().getX()), 2) + Math
                   * .pow((arc.getStart().getY()-vList.get(
                   * i).getCoords().getY()), 2) + Math.pow((arc
                   * .getStart().getZ()-vList.get( i).getCoords().getZ()), 2));
                   * 
                   * double ang = arc.getAngArc();
                   * 
                   * 
                   * double deltaXtest = Math.abs((arc.getStart().getX() -
                   * vList.get(i).getCoords().getX()) / 2); double deltaYtest =
                   * Math.abs((arc.getStart().getY() -
                   * vList.get(i).getCoords().getY()) / 2); double deltaZtest =
                   * Math.abs((arc.getStart().getZ() -
                   * vList.get(i).getCoords().getZ()) / 2);
                   * 
                   * double xtest = 0; double ytest = 0; double ztest = 0;
                   * 
                   * if (arc.getStart().getX() > arc.getEnd().getX()) { xtest =
                   * arc.getStart().getX() - deltaXtest; } else { xtest =
                   * arc.getStart().getX() + deltaXtest; } if
                   * (arc.getStart().getY() > arc.getEnd().getY()) { ytest =
                   * arc.getStart().getY() - deltaYtest; } else { ytest =
                   * arc.getStart().getY() + deltaYtest; } if
                   * (arc.getStart().getZ() > arc.getEnd().getZ()) { ztest =
                   * arc.getStart().getZ() - deltaZtest; } else { ztest =
                   * arc.getStart().getZ() + deltaZtest; }
                   * 
                   * IPoint3d p = new IPoint3d(xtest, ytest, ztest);
                   * 
                   * double distMed = Math.sqrt(Math.pow((p.getX
                   * ()-vList.get(i).getCoords().getX()), 2) + Math
                   * .pow((p.getY()-vList.get(i).getCoords( ).getY()), 2) +
                   * Math.pow((p.getZ()-vList.get (i).getCoords().getZ()), 2));
                   * 
                   * 
                   * double height = (dist/2)/Math.tan(Math.toRadians(ang/2));
                   * 
                   * double radiustest = Math.sqrt(Math.pow(height, 2)+Math.pow(
                   * (distMed) , 2));
                   * 
                   * double angRaddist = Math.toDegrees(Math.atan
                   * (height/distMed));
                   * 
                   * double angExt1 = Math.toDegrees(Math.atan(
                   * deltaXtest/deltaYtest));
                   * 
                   * double angExt2 = 180 - angRaddist - angExt1 ;
                   * 
                   * double centerCoordX = radiustest*Math.cos(
                   * Math.toRadians(angExt2)); double centerCoordY =
                   * radiustest*Math.sin(Math.toRadians (angExt2));
                   * 
                   * 
                   * IPoint3d newCenter = new IPoint3d(centerCoordX,
                   * centerCoordY, arc.getCenter().getZ() + deltaZ);
                   * 
                   * arc.getCenter().setX(newCenter.getX());
                   * arc.getCenter().setY(newCenter.getY());
                   * arc.getCenter().setZ(newCenter.getZ());
                   */

                  /*
                   * vCtrlList.remove(dataStructure.getVertex( newCenter));
                   * 
                   * vList.remove(arc.getEnd());
                   * arc.setEnd(vList.get(i).getCoords());
                   */

                  /*
                   * else if (((x-deltaX) == arc.getStart().getX()) &&
                   * ((y-deltaY) == arc.getStart().getY()) && ((z-deltaZ) ==
                   * arc.getStart().getZ())) { vList.remove(arc.getStart());
                   * arc.setStart(vList.get(i).getCoords()); }
                   * 
                   * arc.makeAuxiliarPoints();
                   */
                  // arc.setNParts(arc.getNParts());

                } else if (dataStructure.getEdges(vList.get(i)).get(j).getShapeCurve() instanceof QuadraticCurve) {

                  QuadraticCurve quadCurve = (QuadraticCurve) dataStructure.getEdges(vList.get(i)).get(j)
                      .getShapeCurve();

                  vCtrlList.remove(dataStructure.getVertex(quadCurve.getControlPoint()));

                  if (((prov.getCoords().getX() != vList.get(i).getCoords().getX())
                      || (prov.getCoords().getY() != vList.get(i).getCoords().getY())
                      || (prov.getCoords().getZ() != vList.get(i).getCoords().getZ()))
                      && prov.getCoords().getCoords() != quadCurve.getPIni().getCoords()
                      && prov.getCoords().getCoords() != quadCurve.getPEnd().getCoords()) {

                    if ((vList.get(i).getCoords().getX() == quadCurve.getPEnd().getX())
                        && (vList.get(i).getCoords().getY() == quadCurve.getPEnd().getY())
                        && (vList.get(i).getCoords().getZ() == quadCurve.getPEnd().getZ())) {
                      vList.remove(quadCurve.getPEnd());
                      quadCurve.setPEnd(prov.getCoords());
                    } else if ((vList.get(i).getCoords().getX() == quadCurve.getPIni().getX())
                        && (vList.get(i).getCoords().getY() == quadCurve.getPIni().getY())
                        && (vList.get(i).getCoords().getZ() == quadCurve.getPIni().getZ())) {
                      vList.remove(quadCurve.getPIni());
                      quadCurve.setPIni(prov.getCoords());
                    }
                  } else {
                    if (((x - deltaX) == quadCurve.getPEnd().getX()) && ((y - deltaY) == quadCurve.getPEnd().getY())
                        && ((z - deltaZ) == quadCurve.getPEnd().getZ())) {
                      vList.remove(quadCurve.getPEnd());
                      quadCurve.setPEnd(vList.get(i).getCoords());
                    } else if (((x - deltaX) == quadCurve.getPIni().getX())
                        && ((y - deltaY) == quadCurve.getPIni().getY())
                        && ((z - deltaZ) == quadCurve.getPIni().getZ())) {
                      vList.remove(quadCurve.getPIni());
                      quadCurve.setPIni(vList.get(i).getCoords());
                    }
                  }

                  quadCurve.discrete();

                } else if (dataStructure.getEdges(vList.get(i)).get(j).getShapeCurve() instanceof CubicCurve) {

                  CubicCurve cubicCurve = (CubicCurve) dataStructure.getEdges(vList.get(i)).get(j).getShapeCurve();

                  vCtrlList.remove(dataStructure.getVertex(cubicCurve.getControlPoint1()));
                  vCtrlList.remove(dataStructure.getVertex(cubicCurve.getControlPoint2()));

                  if (((prov.getCoords().getX() != vList.get(i).getCoords().getX())
                      || (prov.getCoords().getY() != vList.get(i).getCoords().getY())
                      || (prov.getCoords().getZ() != vList.get(i).getCoords().getZ()))
                      && prov.getCoords().getCoords() != cubicCurve.getPIni().getCoords()
                      && prov.getCoords().getCoords() != cubicCurve.getPIni().getCoords()) {

                    if ((vList.get(i).getCoords().getX() == cubicCurve.getPEnd().getX())
                        && (vList.get(i).getCoords().getY() == cubicCurve.getPEnd().getY())
                        && (vList.get(i).getCoords().getZ() == cubicCurve.getPEnd().getZ())) {
                      vList.remove(cubicCurve.getPEnd());
                      cubicCurve.setPEnd(prov.getCoords());
                    } else if ((vList.get(i).getCoords().getX() == cubicCurve.getPIni().getX())
                        && (vList.get(i).getCoords().getY() == cubicCurve.getPIni().getY())
                        && (vList.get(i).getCoords().getZ() == cubicCurve.getPIni().getZ())) {
                      vList.remove(cubicCurve.getPIni());
                      cubicCurve.setPIni(prov.getCoords());
                    }
                  } else {
                    if (((x - deltaX) == cubicCurve.getPEnd().getX()) && ((y - deltaY) == cubicCurve.getPEnd().getY())
                        && ((z - deltaZ) == cubicCurve.getPEnd().getZ())) {
                      vList.remove(cubicCurve.getPEnd());
                      cubicCurve.setPEnd(vList.get(i).getCoords());
                    } else if (((x - deltaX) == cubicCurve.getPIni().getX())
                        && ((y - deltaY) == cubicCurve.getPIni().getY())
                        && ((z - deltaZ) == cubicCurve.getPIni().getZ())) {
                      vList.remove(cubicCurve.getPIni());
                      cubicCurve.setPIni(vList.get(i).getCoords());
                    }
                  }
                  cubicCurve.discrete();

                } else if (dataStructure.getEdges(vList.get(i)).get(j).getShapeCurve() == null) {

                  // int a =
                  // dataStructure.getEdgesArray(vList.get(i)).size();

                  Vertex test1 = dataStructure.getEdges(vList.get(i)).get(j).getVStart();
                  Vertex test2 = dataStructure.getEdges(vList.get(i)).get(j).getVEnd();

                  if (test1 == vList.get(i)) {
                    vStartEdges.add(dataStructure.getEdges(vList.get(i)).get(j));
                  } else if (test2 == vList.get(i)) {
                    vEndEdges.add(dataStructure.getEdges(vList.get(i)).get(j));
                  }

                  if (j == dataStructure.getEdges(vList.get(i)).size() - 1) {

                    for (int l = 0; l < vStartEdges.size(); l++) {
                      vStartEdges.get(l).setVStart(prov);
                    }

                    for (int l = 0; l < vEndEdges.size(); l++) {
                      vEndEdges.get(l).setVEnd(prov);
                    }

                    vList.set(i, prov);

                  }

                }
              }
            }

            for (int i = 0; i < vCtrlList.size(); i++) {
              if (!vCtrlList.get(i).isNotMovable()) {
                vCtrlList.get(i).getCoords().setX(vCtrlList.get(i).getCoords().getX() + deltaX);
                vCtrlList.get(i).getCoords().setY(vCtrlList.get(i).getCoords().getY() + deltaY);
                vCtrlList.get(i).getCoords().setZ(vCtrlList.get(i).getCoords().getZ() + deltaZ);
              }
            }

            da.recompose();
            da.repaint();
            da.display();

            controller.deSelectAll();
            close();

          } else {
            JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgMVError2"), bundle.getString("dlgMVError"), 2);
          }
        } else {
          JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgMVError1"), bundle.getString("dlgMVError"), 2);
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
