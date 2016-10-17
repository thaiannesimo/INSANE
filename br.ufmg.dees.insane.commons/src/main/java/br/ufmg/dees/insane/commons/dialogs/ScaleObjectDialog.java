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
import br.ufmg.dees.insane.commons.view.GeometricTransformation;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.geometrictransformations.transformations.ScaleTransform;
import br.ufmg.dees.insane.geometry.geometrictransformations.transformations.Translation;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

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
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

/**
 * A dialog to scale an object.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 09 mar 2009
 */
public class ScaleObjectDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;

  // fields
  private DecimalField fieldS;

  // buttons
  private JButton buttonOk;
  private JButton buttonCancel;

  // panels
  private JPanel panelScaleFactor;

  private InternalInterface intFrame;
  private HalfEdgeDataStructure dataStructure;
  private Controller controller;
  private DrawingArea da;
  private ResourceBundle bundle;

  // array lists
  private ArrayList<Edge> edgesList = new ArrayList<Edge>();
  private ArrayList<String> alreadyMovedsVertices = new ArrayList<String>();
  private ArrayList<String> alreadyMovedsEdges = new ArrayList<String>();

  private IPoint3d b;

  private double s = 1.0;

  // *****************************************************************************************************************************************

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public ScaleObjectDialog(InternalInterface parent, boolean modal) {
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

    Dimension dim = new Dimension(212, 130);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgSOTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // *****************************************************************************************************************************************

    // initializing all the variables
    fieldS = new DecimalField();
    buttonOk = new JButton();
    buttonCancel = new JButton();
    panelScaleFactor = new JPanel();

    edgesList = controller.getSelectedEdgesList();

    // *****************************************************************************************************************************************

    // panel scale factor
    panelScaleFactor.setLayout(null);
    panelScaleFactor.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgSOScaleFactor"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelScaleFactor.setBounds(5, 5, 200, 60);
    getContentPane().add(panelScaleFactor);

    // field S
    fieldS.setText("1.0");
    fieldS.setHorizontalAlignment(JTextField.CENTER);
    fieldS.setFont(new Font("Arial", Font.PLAIN, 11));
    panelScaleFactor.add(fieldS);
    fieldS.setBounds(80, 25, 40, 25);

    // button ok
    buttonOk = new JButton();
    buttonOk.setText("OK");
    buttonOk.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(buttonOk);
    buttonOk.setBounds(15, 70, 80, 25);
    buttonOk.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        boolean aux = false;
        try {
          // scale factor
          s = Double.parseDouble(fieldS.getText().trim());

          aux = true;
        } catch (NumberFormatException nfe) {
          aux = false;
        }

        if (aux) {
          if (s > 0) {
            ArrayList<Vertex> vList = new ArrayList<Vertex>();
            for (int i = 0; i < edgesList.size(); i++) {
              Edge e = edgesList.get(i);
              Curve curve = e.getShapeCurve();
              if (curve instanceof Circle) {
                if (!vList.contains(e.getCenter())) {
                  vList.add(e.getCenter());
                }
              } else if (curve instanceof Arc) {
                if (!vList.contains(e.getCenter())) {
                  vList.add(e.getCenter());
                }
                if (!vList.contains(e.getVStart())) {
                  vList.add(e.getVStart());
                }
                if (!vList.contains(e.getVEnd())) {
                  vList.add(e.getVEnd());
                }
              } else if (curve instanceof QuadraticCurve) {
                if (!vList.contains(e.getVStart())) {
                  vList.add(e.getVStart());
                }
                if (!vList.contains(e.getControl1())) {
                  vList.add(e.getControl1());
                }
                if (!vList.contains(e.getVEnd())) {
                  vList.add(e.getVEnd());
                }
              } else if (curve instanceof CubicCurve) {
                if (!vList.contains(e.getVStart())) {
                  vList.add(e.getVStart());
                }
                if (!vList.contains(e.getControl1())) {
                  vList.add(e.getControl1());
                }
                if (!vList.contains(e.getControl2())) {
                  vList.add(e.getControl2());
                }
                if (!vList.contains(e.getVEnd())) {
                  vList.add(e.getVEnd());
                }
              } else if (curve == null) {
                if (!vList.contains(e.getVStart())) {
                  vList.add(e.getVStart());
                }
                if (!vList.contains(e.getVEnd())) {
                  vList.add(e.getVEnd());
                }
              }
            }

            for (int i = 0; i < vList.size(); i++) {
              ArrayList<String> aux2 = dataStructure.getEdgesByVertexId(vList.get(i).getId());
              if (aux2.size() > 1) {
                for (int j = 0; j < aux2.size(); j++) {
                  Edge e = dataStructure.getEdge(aux2.get(j));
                  Curve curve = dataStructure.getEdge(aux2.get(j)).getShapeCurve();

                  if (curve instanceof Arc) {
                    if (!edgesList.contains(e)) {
                      edgesList.add(e);
                      if (!vList.contains(e.getCenter())) {
                        vList.add(e.getCenter());
                      }
                      if (!vList.contains(e.getVStart())) {
                        vList.add(e.getVStart());
                      }
                      if (!vList.contains(e.getVEnd())) {
                        vList.add(e.getVEnd());
                      }
                    }
                  }
                }
              }
            }
            Vertex barycentre = ComputationalGeometry.barycentre(vList);
            b = barycentre.getCoords();

            // scaling
            for (int i = 0; i < edgesList.size(); i++) {
              scaleEdge(edgesList.get(i));
            }

            da.recompose();
            da.display();
            controller.deSelectAll();
            close();
          } else {
            JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgSOError1") + bundle.getString("dlgSOError2"),
                bundle.getString("dlgSOError"), 2);
          }
        } else {
          JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgSOError1") + bundle.getString("dlgSOError2"),
              bundle.getString("dlgSOError"), 2);
        }
      }
    });

    // close button
    buttonCancel = new JButton();
    buttonCancel.setText(bundle.getString("dlgClose"));
    buttonCancel.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(buttonCancel);
    buttonCancel.setBounds(115, 70, 80, 25);
    buttonCancel.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        close();
      }
    });

  } // end of initComponents

  // *****************************************************************************************************************************************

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
   * This method moves the selected vertex by the id.
   * 
   * @param id the id of the vertex to move
   * @return the vertex moved
   */
  private Vertex scaleVertexId(String id) {
    Vertex v = dataStructure.getVertex(id);
    if (!alreadyMovedsVertices.contains(id)) {
      alreadyMovedsVertices.add(v.getId());

      GeometricTransformation transform = new GeometricTransformation();
      transform.addTransformation(new Translation(-b.getX(), -b.getY(), -b.getZ()));
      transform.addTransformation(new ScaleTransform(s, s, s));
      transform.addTransformation(new Translation(b.getX(), b.getY(), b.getZ()));

      IMatrix mat = transform.getMatrix();
      IMatrix m = new IMatrix(1, 4);
      m.setElement(0, 0, v.getCoords().getX());
      m.setElement(0, 1, v.getCoords().getY());
      m.setElement(0, 2, v.getCoords().getZ());
      m.setElement(0, 3, 1.0);

      m.mul(mat);
      v.getCoords().setX(m.getElement(0, 0));
      v.getCoords().setY(m.getElement(0, 1));
      v.getCoords().setZ(m.getElement(0, 2));

      ArrayList<String> aux = dataStructure.getEdgesByVertexId(id);
      if (aux.size() >= 2) {
        for (int i = 0; i < aux.size(); i++) {
          Edge edgeAux = dataStructure.getEdge(aux.get(i));
          if (edgeAux.getShapeCurve() instanceof QuadraticCurve) {
            if (edgeAux.getVStart().getId() == v.getId()) {
              ((QuadraticCurve) edgeAux.getShapeCurve()).setPIni(v.getCoords());
            }
            if (edgeAux.getVEnd().getId() == v.getId()) {
              ((QuadraticCurve) edgeAux.getShapeCurve()).setPEnd(v.getCoords());
            }
            if (edgeAux.getControl1().getId() == v.getId()) {
              ((QuadraticCurve) edgeAux.getShapeCurve()).setControlPoint(v.getCoords());
            }
            ((QuadraticCurve) edgeAux.getShapeCurve()).discrete();
          } else if (edgeAux.getShapeCurve() instanceof CubicCurve) {
            if (edgeAux.getVStart().getId() == v.getId()) {
              ((CubicCurve) edgeAux.getShapeCurve()).setPIni(v.getCoords());
            }
            if (edgeAux.getVEnd().getId() == v.getId()) {
              ((CubicCurve) edgeAux.getShapeCurve()).setPEnd(v.getCoords());
            }
            if (edgeAux.getControl1().getId() == v.getId()) {
              ((CubicCurve) edgeAux.getShapeCurve()).setCtrl1(v.getCoords());
            }
            if (edgeAux.getControl2().getId() == v.getId()) {
              ((CubicCurve) edgeAux.getShapeCurve()).setCtrl2(v.getCoords());
            }
            ((CubicCurve) edgeAux.getShapeCurve()).discrete();
          }
        }
      }
    }

    return v;
  }

  /**
   * This method scales the selected edge.
   * 
   * @param e the edge to scale
   */
  private void scaleEdge(Edge e) {
    Curve curve = e.getShapeCurve();
    if (!alreadyMovedsEdges.contains(e.getId())) {
      alreadyMovedsEdges.add(e.getId());
      if (curve instanceof Circle) {
        // move the center point
        Vertex center = scaleVertexId(e.getCenter().getId());
        ((Circle) e.getShapeCurve()).setCenter(center.getCoords());
        // move the start point
        Vertex start = scaleVertexId(e.getVStart().getId());
        ((Circle) e.getShapeCurve()).setPStart(start.getCoords());
        // redo the circle
        ((Circle) e.getShapeCurve()).makeAuxiliarPoints();
      } else if (curve instanceof Arc) {
        // move the center point
        Vertex center = scaleVertexId(e.getCenter().getId());
        ((Arc) e.getShapeCurve()).setCenter(center.getCoords());
        // move the start point
        Vertex start = scaleVertexId(e.getVStart().getId());
        ((Arc) e.getShapeCurve()).setStart(start.getCoords());
        // move the end point
        Vertex end = scaleVertexId(e.getVEnd().getId());
        ((Arc) e.getShapeCurve()).setEnd(end.getCoords());
        // redo the arc
        IPoint3d aux = new IPoint3d(center.getCoords().getX() + 15.0, center.getCoords().getY(),
            center.getCoords().getZ());
        ((Arc) e.getShapeCurve()).setAuxiliarPoint(aux);
        ((Arc) e.getShapeCurve()).makeAuxiliarPoints();
      } else if (curve instanceof QuadraticCurve) {
        // move the control point
        Vertex control = scaleVertexId(e.getControl1().getId());
        ((QuadraticCurve) e.getShapeCurve()).setControlPoint((control.getCoords()));
        // move the start point
        Vertex start = scaleVertexId(e.getVStart().getId());
        ((QuadraticCurve) e.getShapeCurve()).setPIni(start.getCoords());
        // move the end point
        Vertex end = scaleVertexId(e.getVEnd().getId());
        ((QuadraticCurve) e.getShapeCurve()).setPEnd(end.getCoords());
        // redo the quadratic curve
        ((QuadraticCurve) e.getShapeCurve()).discrete();
      } else if (curve instanceof CubicCurve) {
        // move the control point 1
        Vertex control = scaleVertexId(e.getControl1().getId());
        ((CubicCurve) e.getShapeCurve()).setCtrl1(control.getCoords());
        // move the control point 2
        Vertex control2 = scaleVertexId(e.getControl2().getId());
        ((CubicCurve) e.getShapeCurve()).setCtrl2(control2.getCoords());
        // move the start point
        Vertex start = scaleVertexId(e.getVStart().getId());
        ((CubicCurve) e.getShapeCurve()).setPIni(start.getCoords());
        // move the end point
        Vertex end = scaleVertexId(e.getVEnd().getId());
        ((CubicCurve) e.getShapeCurve()).setPEnd(end.getCoords());
        // redo the cubic curve
        ((CubicCurve) e.getShapeCurve()).discrete();
      } else if (curve == null) {
        // move the start point
        Vertex start = scaleVertexId(e.getVStart().getId());
        e.setVStart(start);
        // move the end point
        Vertex end = scaleVertexId(e.getVEnd().getId());
        e.setVEnd(end);
      }
    }
  }

} // end
