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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructFace;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructVertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.CreateHole;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.L3Curve;
import br.ufmg.dees.insane.util.geometry.L4Curve;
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
import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

/**
 * A dialog to mirror an object.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 06 mar 2009
 */
public class MirrorObjectsDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  // labels
  private JLabel labelPosition;

  // fields
  private DecimalField fieldPosition;

  // buttons
  private JButton buttonOk;
  private JButton buttonCancel;

  // radio buttons
  private JRadioButton radioButtonXY;
  private JRadioButton radioButtonXZ;
  private JRadioButton radioButtonYZ;

  // panels
  private JPanel panelPlane;
  private JPanel panelDetails;

  private InternalInterface intFrame;
  private HalfEdgeDataStructure dataStructure;
  private Controller controller;
  private DrawingArea da;
  private ResourceBundle bundle;

  // array lists
  private ArrayList<Vertex> verticesList = new ArrayList<Vertex>();
  private ArrayList<Edge> edgesList = new ArrayList<Edge>();
  private ArrayList<Face> facesList = new ArrayList<Face>();

  private HashMap<String, String> verticesMoveds = new HashMap<String, String>();

  private int plane = 3; // (1)XY / (2)XZ / (3)YZ
  private double position;
  private Face face;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public MirrorObjectsDialog(InternalInterface parent, boolean modal) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJOGL",
        intFrame.getOwner().getLocale());
    initComponents();
  }

  /**
   * Initializes the components of the dialog.
   */
  public void initComponents() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(263, 185);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgMOTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // initializing all the variables
    labelPosition = new JLabel();
    fieldPosition = new DecimalField();
    buttonOk = new JButton();
    buttonCancel = new JButton();
    radioButtonXY = new JRadioButton();
    radioButtonXZ = new JRadioButton();
    radioButtonYZ = new JRadioButton();
    panelPlane = new JPanel();
    panelDetails = new JPanel();

    verticesList = controller.getSelectedVerticesList();
    edgesList = controller.getSelectedEdgesList();
    facesList = controller.getSelectedFacesList();

    // panel plane
    panelPlane.setLayout(null);
    panelPlane.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgMOPanelPlane"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelPlane.setBounds(5, 5, 250, 50);
    getContentPane().add(panelPlane);

    // radio button XY
    radioButtonXY.setText("XY");
    radioButtonXY.setFont(new Font("Arial", Font.PLAIN, 11));
    radioButtonXY.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    radioButtonXY.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (radioButtonXY.isSelected()) {
          radioButtonXZ.setSelected(false);
          radioButtonYZ.setSelected(false);
          labelPosition.setText(bundle.getString("dlgMOPositionZ"));
          labelPosition.repaint();
          panelDetails.repaint();
          plane = 1;
        } else if (!radioButtonYZ.isSelected() && !radioButtonXZ.isSelected()) {
          radioButtonXY.setSelected(true);
        }
      }
    });
    radioButtonXY.setMargin(new Insets(0, 0, 0, 0));
    panelPlane.add(radioButtonXY);
    radioButtonXY.setBounds(35, 20, 60, 20);

    // radio button XZ
    radioButtonXZ.setText("XZ");
    radioButtonXZ.setFont(new Font("Arial", Font.PLAIN, 11));
    radioButtonXZ.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    radioButtonXZ.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (radioButtonXZ.isSelected()) {
          radioButtonXY.setSelected(false);
          radioButtonYZ.setSelected(false);
          labelPosition.setText(bundle.getString("dlgMOPositionY"));
          labelPosition.repaint();
          panelDetails.repaint();
          plane = 2;
        } else if (!radioButtonYZ.isSelected() && !radioButtonXY.isSelected()) {
          radioButtonXZ.setSelected(true);
        }
      }
    });
    radioButtonXZ.setMargin(new Insets(0, 0, 0, 0));
    panelPlane.add(radioButtonXZ);
    radioButtonXZ.setBounds(105, 20, 60, 20);

    // radio button YZ
    radioButtonYZ.setText("YZ");
    radioButtonYZ.setFont(new Font("Arial", Font.PLAIN, 11));
    radioButtonYZ.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    radioButtonYZ.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (radioButtonYZ.isSelected()) {
          radioButtonXZ.setSelected(false);
          radioButtonXY.setSelected(false);
          labelPosition.setText(bundle.getString("dlgMOPositionX"));
          labelPosition.repaint();
          panelDetails.repaint();
          plane = 3;
        } else if (!radioButtonXY.isSelected() && !radioButtonXZ.isSelected()) {
          radioButtonYZ.setSelected(true);
        }
      }
    });
    radioButtonYZ.setMargin(new Insets(0, 0, 0, 0));
    panelPlane.add(radioButtonYZ);
    radioButtonYZ.setBounds(165, 20, 60, 20);

    // panel details
    panelDetails.setLayout(null);
    panelDetails.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgMOPanelDetails"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelDetails.setBounds(5, 60, 250, 50);
    getContentPane().add(panelDetails);

    // label position
    labelPosition.setText(bundle.getString("dlgMOPositionX"));
    labelPosition.setFont(new Font("Arial", Font.PLAIN, 11));
    panelDetails.add(labelPosition);
    labelPosition.setBounds(10, 15, 195, 25);

    // field position
    fieldPosition.setText("0.0");
    fieldPosition.setFont(new Font("Arial", Font.PLAIN, 11));
    panelDetails.add(fieldPosition);
    fieldPosition.setBounds(210, 15, 30, 25);

    // button ok
    buttonOk = new JButton();
    buttonOk.setText("OK");
    buttonOk.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(buttonOk);
    buttonOk.setBounds(20, 120, 80, 25);
    buttonOk.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        boolean aux = false;
        try {
          position = Double.parseDouble(fieldPosition.getText().trim());
          aux = true;
        } catch (NumberFormatException nfe) {
          aux = false;
        }

        if (aux) {

          // boolean hasArc = false;
          for (int i = 0; i < facesList.size(); i++) {
            mirrorAndCopyFace(facesList.get(i));
          }
          for (int i = 0; i < edgesList.size(); i++) {
            // if (edgesList.get(i).getShapeCurve() instanceof Arc) {
            // hasArc = true;
            // } else {
            mirrorAndCopyEdge(edgesList.get(i));
            // }
          }

          // if (hasArc) {
          // JOptionPane.showMessageDialog(
          // intFrame,
          // bundle.getString("dlgMOError2"),
          // bundle.getString("dlgMOError"), 2);
          // hasArc = false;
          // }

          for (int i = 0; i < verticesList.size(); i++) {
            mirrorVertex(verticesList.get(i));
          }

          verticesList = new ArrayList<Vertex>();
          edgesList = new ArrayList<Edge>();
          facesList = new ArrayList<Face>();

          verticesMoveds = new HashMap<String, String>();

          controller.deSelectAll();
          controller.setModel(dataStructure);

          da.recompose();
          da.display();

          close();
        } else {
          JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgMOError1"), bundle.getString("dlgMOError"), 2);
        }
      }
    });

    // close button
    buttonCancel = new JButton();
    buttonCancel.setText(bundle.getString("dlgClose"));
    buttonCancel.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(buttonCancel);
    buttonCancel.setBounds(160, 120, 80, 25);
    buttonCancel.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        close();
      }
    });

    // initial selection
    radioButtonXY.setSelected(false);
    radioButtonXZ.setSelected(false);
    radioButtonYZ.setSelected(true);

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
   * This command is to mirror the selected vertex.
   * 
   * @param v the vertex to mirror
   * @return the mirrored vertex
   */
  private Vertex mirrorVertex(Vertex v) {
    Vertex newV = new Vertex();
    if (!verticesMoveds.containsKey(v.getId())) {
      IPoint3d p = v.getCoords();

      double x = p.getX();
      double y = p.getY();
      double z = p.getZ();

      IPoint3d coords = new IPoint3d(x, y, z);
      switch (plane) {

      case (1): // plane: XY
        double deltaZ = position - p.getZ();
        z += 2 * deltaZ;
        coords = new IPoint3d(x, y, z);
        if (deltaZ == 0) {
          newV = v;
        } else {
          ConstructVertex opMV = new ConstructVertex(dataStructure);
          opMV.addVertex(coords);
          newV = opMV.getVertex();
        }
        break;

      case (2): // plane XZ
        double deltaY = position - p.getY();
        y += 2 * deltaY;
        coords = new IPoint3d(x, y, z);
        if (deltaY == 0) {
          newV = v;
        } else {
          ConstructVertex opMV = new ConstructVertex(dataStructure);
          opMV.addVertex(coords);
          newV = opMV.getVertex();
        }
        break;

      case (3): // plane YZ
        double deltaX = position - p.getX();
        x += 2 * deltaX;
        coords = new IPoint3d(x, y, z);
        if (deltaX == 0) {
          newV = v;
        } else {
          ConstructVertex opMV = new ConstructVertex(dataStructure);
          opMV.addVertex(coords);
          newV = opMV.getVertex();
        }
        break;
      default:
        break;
      }

      if (v.isCtrlVertex()) {
        newV.setCtrlVertex(true);
      }

      if (v.isNotMovable()) {
        newV.setNotMovable(true);
      }

      verticesMoveds.put(v.getId(), newV.getId());
    } else {
      newV = dataStructure.getVertex((String) verticesMoveds.get(v.getId()));
    }

    return newV;
  }

  /**
   * This method mirrors the selected edge.
   * 
   * @param e the edge to mirror
   * @return the mirrored edge
   */
  private Edge mirrorAndCopyEdge(Edge e) {
    Curve curve = e.getShapeCurve();
    Edge edge = new Edge();

    if (curve == null) {
      // mirror the start point
      Vertex start = this.mirrorVertex(e.getVStart());
      this.verticesList.remove(e.getVStart());
      // mirror the end point
      Vertex end = this.mirrorVertex(e.getVEnd());
      this.verticesList.remove(e.getVEnd());
      // make a new straight edge
      ConstructEdge opME = new ConstructEdge(dataStructure);
      opME.addEdge(start, end);
      edge = opME.getEdge();
      boolean alreadyExists = false;
      for (int i = 0; i < dataStructure.getEdgesList().size() - 1; i++) {
        if (edge.isSimilarTo(dataStructure.getEdgesList().get(i))) {
          edge = dataStructure.getEdgesList().get(i);
          alreadyExists = true;
          break;
        }
      }
      if (alreadyExists) {
        dataStructure.getEdgesList().removeLast();
      }

    } else if (curve instanceof Circle) {
      // mirror the center point
      Vertex center = this.mirrorVertex(e.getCenter());
      if (dataStructure.getEdges(center).isEmpty()) {
        center.setCtrlVertex(true);
      }
      this.verticesList.remove(e.getCenter());
      // mirror the start point
      Vertex start = this.mirrorVertex(e.getVStart());
      this.verticesList.remove(e.getVStart());
      // make a new circle
      Circle circle = new Circle(center.getCoords(), start.getCoords());
      ConstructEdge opME = new ConstructEdge(dataStructure);
      opME.addEdge(start, start, center, circle);
      edge = opME.getEdge();

    } else if (curve instanceof Arc) {
      // mirror the control point
      Vertex control = this.mirrorVertex(e.getControl1());
      if (dataStructure.getEdges(control).isEmpty()) {
        control.setCtrlVertex(true);
      }
      this.verticesList.remove(e.getControl1());
      // mirror the start point
      Vertex start = this.mirrorVertex(e.getVStart());
      this.verticesList.remove(e.getVStart());
      // mirror the end point
      Vertex end = this.mirrorVertex(e.getVEnd());
      this.verticesList.remove(e.getVEnd());
      // make a new quadratic curve
      Arc quad = new Arc(control.getCoords(), end.getCoords(), start.getCoords(), null);
      ConstructEdge opME = new ConstructEdge(dataStructure);
      opME.addEdge(end, start, control, null, quad);
      edge = opME.getEdge();
      boolean alreadyExists = false;
      for (int i = 0; i < dataStructure.getEdgesList().size() - 1; i++) {
        if (edge.isSimilarTo(dataStructure.getEdgesList().get(i))) {
          edge = dataStructure.getEdgesList().get(i);
          alreadyExists = true;
          break;
        }
      }
      if (alreadyExists) {
        dataStructure.getEdgesList().removeLast();
      }

    } else if (curve instanceof QuadraticCurve) {
      // mirror the control point
      Vertex control = this.mirrorVertex(e.getControl1());
      if (dataStructure.getEdges(control).isEmpty()) {
        control.setCtrlVertex(true);
      }
      this.verticesList.remove(e.getControl1());
      // mirror the start point
      Vertex start = this.mirrorVertex(e.getVStart());
      this.verticesList.remove(e.getVStart());
      // mirror the end point
      Vertex end = this.mirrorVertex(e.getVEnd());
      this.verticesList.remove(e.getVEnd());
      // make a new quadratic curve
      QuadraticCurve quad = new QuadraticCurve(start.getCoords(), control.getCoords(), end.getCoords());
      ConstructEdge opME = new ConstructEdge(dataStructure);
      opME.addEdge(start, end, control, null, quad);
      edge = opME.getEdge();
      boolean alreadyExists = false;
      for (int i = 0; i < dataStructure.getEdgesList().size() - 1; i++) {
        if (edge.isSimilarTo(dataStructure.getEdgesList().get(i))) {
          edge = dataStructure.getEdgesList().get(i);
          alreadyExists = true;
          break;
        }
      }
      if (alreadyExists) {
        dataStructure.getEdgesList().removeLast();
      }

    } else if (curve instanceof CubicCurve) {
      // mirror the control point 1
      Vertex control1 = this.mirrorVertex(e.getControl1());
      this.verticesList.remove(e.getControl1());
      // mirror the control point 2
      Vertex control2 = this.mirrorVertex(e.getControl2());
      this.verticesList.remove(e.getControl2());
      // mirror the start point
      Vertex start = this.mirrorVertex(e.getVStart());
      this.verticesList.remove(e.getVStart());
      // mirror the end point
      Vertex end = this.mirrorVertex(e.getVEnd());
      this.verticesList.remove(e.getVEnd());
      // make a new quadratic curve
      CubicCurve cubic = new CubicCurve(start.getCoords(), control1.getCoords(), control2.getCoords(), end.getCoords());
      ConstructEdge opME = new ConstructEdge(dataStructure);
      opME.addEdge(start, end, control1, control2, cubic);
      edge = opME.getEdge();
      boolean alreadyExists = false;
      for (int i = 0; i < dataStructure.getEdgesList().size() - 1; i++) {
        if (edge.isSimilarTo(dataStructure.getEdgesList().get(i))) {
          edge = dataStructure.getEdgesList().get(i);
          alreadyExists = true;
          break;
        }
      }
      if (alreadyExists) {
        dataStructure.getEdgesList().removeLast();
      }
    } else if (curve instanceof L3Curve) {
      // mirror the control point
      Vertex control = this.mirrorVertex(e.getControl1());
      if (dataStructure.getEdges(control).isEmpty()) {
        control.setCtrlVertex(true);
      }
      this.verticesList.remove(e.getControl1());
      // mirror the start point
      Vertex start = this.mirrorVertex(e.getVStart());
      this.verticesList.remove(e.getVStart());
      // mirror the end point
      Vertex end = this.mirrorVertex(e.getVEnd());
      this.verticesList.remove(e.getVEnd());
      // make a new quadratic curve
      L3Curve l3 = new L3Curve(start.getCoords(), control.getCoords(), end.getCoords());
      ConstructEdge opME = new ConstructEdge(dataStructure);
      opME.addEdge(start, end, control, null, l3);
      edge = opME.getEdge();
      boolean alreadyExists = false;
      for (int i = 0; i < dataStructure.getEdgesList().size() - 1; i++) {
        if (edge.isSimilarTo(dataStructure.getEdgesList().get(i))) {
          edge = dataStructure.getEdgesList().get(i);
          alreadyExists = true;
          break;
        }
      }
      if (alreadyExists) {
        dataStructure.getEdgesList().removeLast();
      }

    } else if (curve instanceof L4Curve) {
      // mirror the control point 1
      Vertex control1 = this.mirrorVertex(e.getControl1());
      this.verticesList.remove(e.getControl1());
      // mirror the control point 2
      Vertex control2 = this.mirrorVertex(e.getControl2());
      this.verticesList.remove(e.getControl2());
      // mirror the start point
      Vertex start = this.mirrorVertex(e.getVStart());
      this.verticesList.remove(e.getVStart());
      // mirror the end point
      Vertex end = this.mirrorVertex(e.getVEnd());
      this.verticesList.remove(e.getVEnd());
      // make a new quadratic curve
      L4Curve l4 = new L4Curve(start.getCoords(), control1.getCoords(), control2.getCoords(), end.getCoords());
      ConstructEdge opME = new ConstructEdge(dataStructure);
      opME.addEdge(start, end, control1, control2, l4);
      edge = opME.getEdge();
      boolean alreadyExists = false;
      for (int i = 0; i < dataStructure.getEdgesList().size() - 1; i++) {
        if (edge.isSimilarTo(dataStructure.getEdgesList().get(i))) {
          edge = dataStructure.getEdgesList().get(i);
          alreadyExists = true;
          break;
        }
      }
      if (alreadyExists) {
        dataStructure.getEdgesList().removeLast();
      }
    }

    return edge;

  }

  /**
   * This method mirrors and copies the face.
   * 
   * @param f the face to mirror and copy
   */
  private void mirrorAndCopyFace(Face f) {
    for (int i = 0; i < f.getLoopList().size(); i++) {
      boolean isCircle = false;
      Edge e = new Edge();
      ArrayList<Edge> copiedEdgesForFaceList = new ArrayList<Edge>();
      // coping the edges (and vertices) of the face
      if (f.getLoopList().get(i).getHalfEdgeList().get(0).getEdge().getShapeCurve() instanceof Circle) { // if
                                                                                                         // it's
                                                                                                         // a
                                                                                                         // circle
        isCircle = true;
        e = this.mirrorAndCopyEdge(f.getLoopList().get(i).getHalfEdgeList().get(0).getEdge());
        this.edgesList.remove((Edge) f.getLoopList().get(i).getHalfEdgeList().get(0).getEdge());

        Circle auxCurve = (Circle) e.getShapeCurve();
        int np = auxCurve.getAuxiliarPoints().length;
        for (int a = 0; a < (np - 1); a++) {
          IPoint3d coord1 = auxCurve.getAuxiliarPoints()[a];
          IPoint3d coord2 = auxCurve.getAuxiliarPoints()[a + 1];
          Vertex v1 = new Vertex("", coord1);
          Vertex v2 = new Vertex("", coord2);
          Edge aux = new Edge(v1, v2);
          copiedEdgesForFaceList.add(aux);
        }
        IPoint3d coord1 = auxCurve.getAuxiliarPoints()[0];
        IPoint3d coord2 = auxCurve.getAuxiliarPoints()[np - 1];
        Vertex v1 = new Vertex("", coord1);
        Vertex v2 = new Vertex("", coord2);
        Edge aux = new Edge(v1, v2);
        copiedEdgesForFaceList.add(aux);
      } else { // if it isn't a circle
        isCircle = false;
        LinkedList<Edge> edgesOfFaceList = new LinkedList<Edge>();
        for (int j = 0; j < f.getLoopList().get(i).getHalfEdgeList().size(); j++) {
          if (!edgesOfFaceList.contains((Edge) f.getLoopList().get(i).getHalfEdgeList().get(j).getEdge())) {
            edgesOfFaceList.add(f.getLoopList().get(i).getHalfEdgeList().get(j).getEdge());
          }
        }
        for (int j = 0; j < edgesOfFaceList.size(); j++) {
          e = this.mirrorAndCopyEdge(edgesOfFaceList.get(j));
          copiedEdgesForFaceList.add(e);
          this.edgesList.remove((Edge) edgesOfFaceList.get(j));
        }
      }

      // composing the face
      LinkedList<HalfEdge> heList = dataStructure.getHalfEdgesToFace(copiedEdgesForFaceList);
      if (i == 0) { // if external loop, create new face
        ConstructFace opMF = new ConstructFace(dataStructure);
        opMF.addFace(heList);
        if (isCircle) {
          dataStructure.getFacesList().getLast().getLoopList().get(i).getHalfEdgeList().get(0).setEdge(e);
          dataStructure.getFacesList().getLast().getLoopList().get(i).getHalfEdgeList().get(0).setVertex(e.getVStart());
          dataStructure.getFacesList().getLast().getLoopList().get(i).setHalfEdgeList(heList);
        }
        face = dataStructure.getFacesList().getLast();
      } else { // if internal loop, add hole to the face
        /*
         * Loop loop = new Loop(); loop.setHalfEdgeList(heList);
         * face.getLoopList().add(loop); if (isCircle) {
         * dataStructure.getFacesList().getLast().getLoopList().get(i).
         * getHalfEdgeList().get(0).setEdge(e);
         * dataStructure.getFacesList().getLast().getLoopList().get(i).
         * getHalfEdgeList().get(0).setVertex(e.getVStart());
         * dataStructure.getFacesList().getLast().getLoopList().get(i).
         * setHalfEdgeList(heList); }
         */

        if (isCircle) {
          Loop loop = new Loop();
          loop.setHalfEdgeList(heList);
          face.getLoopList().add(loop);
          dataStructure.getFacesList().getLast().getLoopList().get(i).getHalfEdgeList().get(0).setEdge(e);
          dataStructure.getFacesList().getLast().getLoopList().get(i).getHalfEdgeList().get(0).setVertex(e.getVStart());
          dataStructure.getFacesList().getLast().getLoopList().get(i).setHalfEdgeList(heList);

        } else {

          ConstructFace opMF = new ConstructFace(dataStructure);
          opMF.addFace(heList);
          Face faceHole = dataStructure.getFacesList().getLast();

          CreateHole opKFME = new CreateHole(dataStructure);
          opKFME.makeHole(face, faceHole);

        }

      }
    }
  }

} // end
