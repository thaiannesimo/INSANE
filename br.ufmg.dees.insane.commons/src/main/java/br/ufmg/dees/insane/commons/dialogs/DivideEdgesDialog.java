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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructFace;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructVertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.RemoveEdge;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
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
 * A dialog to break an edge into smaller edges. <br>
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 17 fev 2009
 */
public class DivideEdgesDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;

  // fields
  private DecimalField numberField;

  // labels
  private JLabel numberLabel;
  private JLabel segmentsLabel;

  // buttons
  private JButton okButton;
  private JButton cancelButton;

  // panel
  private JPanel panel;

  private InternalInterface intFrame;
  private HalfEdgeDataStructure dataStructure;
  private Controller controller;
  private DrawingArea da;
  private ResourceBundle bundle;

  private ArrayList<Edge> eList;
  private Edge edge;
  private Curve curve;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public DivideEdgesDialog(InternalInterface parent, boolean modal) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    this.controller = (Controller) ((IView) parent.getView()).getController();
    this.da = (DrawingArea) ((IView) parent.getView()).getDrawingArea();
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

    Dimension dim = new Dimension(213, 135);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgDETitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // panel
    panel = new JPanel();
    panel.setLayout(null);
    panel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDEPanelCharacteristics"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panel.setBounds(5, 5, 200, 60);
    getContentPane().add(panel);

    // number label
    numberLabel = new JLabel();
    numberLabel.setText(bundle.getString("dlgDEDivideIn"));
    numberLabel.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(numberLabel);
    numberLabel.setBounds(15, 20, 70, 25);

    // number field
    numberField = new DecimalField();
    numberField.setText("2");
    numberField.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(numberField);
    numberField.setBounds(85, 20, 25, 25);

    // segments label
    segmentsLabel = new JLabel();
    segmentsLabel.setText(bundle.getString("dlgDESegments"));
    segmentsLabel.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(segmentsLabel);
    segmentsLabel.setBounds(115, 20, 70, 25);

    // ok button
    okButton = new JButton();
    okButton.setText("OK");
    okButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(okButton);
    okButton.setBounds(14, 70, 80, 25);
    okButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        eList = controller.getSelectedEdgesList();
        int segments;
        boolean aux1 = false;
        segments = 0;
        try {
          segments = Integer.parseInt(numberField.getText());
          aux1 = true;
        } catch (NumberFormatException nfe) {
          aux1 = false;
          segments = 0;
        }

        if (aux1 & (segments > 0)) {
          if (segments > 1) {
            ConstructVertex opMV = new ConstructVertex(dataStructure);
            // for each selected edge
            for (int i = 0; i < eList.size(); i++) {
              edge = eList.get(i);

              // creating a list of vertices
              LinkedList<Vertex> vList = new LinkedList<Vertex>();

              // adding the original vStart to the vList
              vList.add(edge.getVStart());

              // getting the edge's shape curve
              curve = edge.getShapeCurve();

              if (curve instanceof Circle) {
                Circle circle = (Circle) curve;
                LinkedList<IPoint3d> pts = new LinkedList<IPoint3d>();
                pts.add(edge.getVStart().getCoords());
                IPoint3d[] aux = circle.getAuxiliarPoints();
                for (int j = 0; j < aux.length; j++) {
                  pts.add(aux[j]);
                }
                pts.add(edge.getVEnd().getCoords());
                int size = pts.size();
                int parts = (int) Math.ceil(size / segments);
                for (int j = 1; j < segments; j++) {
                  IPoint3d p = pts.get(parts * j);
                  opMV.addVertex(p);
                  vList.add(dataStructure.getVerticesList().getLast());
                }
              } else if (curve instanceof Arc) {
                Arc arc = (Arc) curve;
                LinkedList<IPoint3d> pts = new LinkedList<IPoint3d>();
                pts.add(edge.getVStart().getCoords());
                IPoint3d[] aux = arc.getAuxiliarPoints();
                for (int j = 0; j < aux.length; j++) {
                  pts.add(aux[j]);
                }
                pts.add(edge.getVEnd().getCoords());
                int size = pts.size() - 1;
                int parts = (int) Math.ceil(size / segments);
                for (int j = 1; j < segments; j++) {
                  IPoint3d p = pts.get(parts * j);
                  opMV.addVertex(p);
                  vList.add(dataStructure.getVerticesList().getLast());
                }
              } else if (curve instanceof QuadraticCurve) {
                QuadraticCurve quad = (QuadraticCurve) curve;
                IPoint3d[] aux = quad.getDiscrete();
                int size = aux.length;
                int parts = (int) Math.ceil(size / segments);
                for (int j = 1; j < segments; j++) {
                  IPoint3d p = aux[parts * j];
                  opMV.addVertex(p);
                  vList.add(dataStructure.getVerticesList().getLast());
                }
              } else if (curve instanceof CubicCurve) {
                CubicCurve cubic = (CubicCurve) curve;
                IPoint3d[] aux = cubic.getDiscrete();
                int size = aux.length;
                int parts = (int) Math.ceil(size / segments);
                for (int j = 1; j < segments; j++) {
                  IPoint3d p = aux[parts * j];
                  opMV.addVertex(p);
                  vList.add(dataStructure.getVerticesList().getLast());
                }
              } else if (curve == null) {
                // getting the deltas
                double deltaX = Math
                    .abs((edge.getVStart().getCoords().getX() - edge.getVEnd().getCoords().getX()) / segments);
                double deltaY = Math
                    .abs((edge.getVStart().getCoords().getY() - edge.getVEnd().getCoords().getY()) / segments);
                double deltaZ = Math
                    .abs((edge.getVStart().getCoords().getZ() - edge.getVEnd().getCoords().getZ()) / segments);

                // for each segment
                for (int j = 1; j < segments; j++) {
                  // setting the coords of the new vertex
                  double x = 0;
                  double y = 0;
                  double z = 0;

                  if (edge.getVStart().getCoords().getX() > edge.getVEnd().getCoords().getX()) {
                    x = edge.getVStart().getCoords().getX() - j * deltaX;
                  } else {
                    x = edge.getVStart().getCoords().getX() + j * deltaX;
                  }
                  if (edge.getVStart().getCoords().getY() > edge.getVEnd().getCoords().getY()) {
                    y = edge.getVStart().getCoords().getY() - j * deltaY;
                  } else {
                    y = edge.getVStart().getCoords().getY() + j * deltaY;
                  }
                  if (edge.getVStart().getCoords().getZ() > edge.getVEnd().getCoords().getZ()) {
                    z = edge.getVStart().getCoords().getZ() - j * deltaZ;
                  } else {
                    z = edge.getVStart().getCoords().getZ() + j * deltaZ;
                  }

                  IPoint3d p = new IPoint3d(x, y, z);
                  opMV.addVertex(p);
                  vList.add(dataStructure.getVerticesList().getLast());
                }
              }

              // adding the original vEnd to the vList
              vList.add(edge.getVEnd());

              // getting the faces that use the divided edge
              ArrayList<Face> facesList = dataStructure.getFacesWithTheEdge(edge);

              // getting the id of the edge
              String idEdge = edge.getId();

              // removing the original edge
              RemoveEdge opKE = new RemoveEdge(dataStructure);
              opKE.removeEdge(idEdge);

              // creating the new edges
              LinkedList<Edge> newEdges = new LinkedList<Edge>();
              for (int j = 0; j < (vList.size() - 1); j++) {
                ConstructEdge opME = new ConstructEdge(dataStructure);
                opME.addEdge(vList.get(j), vList.get(j + 1));
                newEdges.add(opME.getEdge());
              }

              // recreating the old faces with the new edges
              for (int j = 0; j < facesList.size(); j++) {

                // getting the original edges, without the divided edge
                ArrayList<Edge> eList = new ArrayList<Edge>();
                String id = facesList.get(j).getId();
                for (int k = 0; k < facesList.get(j).getLoopList().size(); k++) {
                  for (int l = 0; l < facesList.get(j).getLoopList().get(k).getHalfEdgeList().size(); l++) {
                    Edge edgeOld = facesList.get(j).getLoopList().get(k).getHalfEdgeList().get(l).getEdge();
                    double edgeOldID = Double.parseDouble(edgeOld.getId().trim());
                    double edgeID = Double.parseDouble(idEdge.trim());
                    if (edgeOldID != edgeID) {
                      eList.add(edgeOld);
                    } // end of "if"
                  } // end of "for l"
                } // end of "for k"

                // adding the new edges
                for (int k = 0; k < newEdges.size(); k++) {
                  eList.add(newEdges.get(k));
                }

                // recreating the old face
                LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
                heList = dataStructure.getHalfEdgesToFace(eList);
                ConstructFace opMF = new ConstructFace(dataStructure);
                opMF.addFace(heList);
                dataStructure.getFacesList().getLast().setIndex(id);

              } // end of "for j"

            } // end of "for each edge"

            da.recompose();
            da.display();
            controller.deSelectAll();
            close();
          }
        } else {
          JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgDEError1"), bundle.getString("dlgDEError"), 2);
        }
      }
    });

    // cancel button
    cancelButton = new JButton();
    cancelButton.setText(bundle.getString("dlgClose"));
    cancelButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(cancelButton);
    cancelButton.setBounds(114, 70, 80, 25);
    cancelButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        close();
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
    // TODO Auto-generated method stub

  }

} // end
