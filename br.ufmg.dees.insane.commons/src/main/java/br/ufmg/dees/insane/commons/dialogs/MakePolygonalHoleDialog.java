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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.CreateHole;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.InitHEDS;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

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
 * A dialog to make a polygonal hole. <br>
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 10 fev 2009
 */
public class MakePolygonalHoleDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;

  // fields
  private DecimalField fieldSelFaceID;
  private DecimalField fieldForX;
  private DecimalField fieldForY;
  private DecimalField fieldForZ;

  // labels
  private JLabel labelSelFaceID;
  private JLabel labelX;
  private JLabel labelY;
  private JLabel labelZ;

  // buttons
  private JButton addVertexButton;
  private JButton closePolyButton;
  private JButton makeFaceButton;
  private JButton closeButton;

  // panel
  private JPanel panelSelectFace;
  private JPanel panel;

  private InternalInterface intFrame;
  private HalfEdgeDataStructure dataStructure;
  private Controller controller;
  private DrawingArea da;
  private ResourceBundle bundle;

  private IPoint3d coords;
  private IPoint3d coordsFirst;
  private int counter;
  private ArrayList<Edge> eList = new ArrayList<Edge>();
  private Face faceOriginal;
  private String faceID;
  private Face faceHole;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public MakePolygonalHoleDialog(InternalInterface parent, boolean modal) {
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
   * 
   */
  public void initComponents() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(290, 280);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgMPHTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // panel select face
    panelSelectFace = new JPanel();
    panelSelectFace.setLayout(null);
    panelSelectFace.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgMPHOFace"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelSelectFace.setBounds(5, 5, 120, 180);
    getContentPane().add(panelSelectFace);

    // label face ID
    labelSelFaceID = new JLabel();
    labelSelFaceID.setText(bundle.getString("dlgFaceID"));
    labelSelFaceID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelSelectFace.add(labelSelFaceID);
    labelSelFaceID.setBounds(10, 38, 65, 25);

    // field face ID
    fieldSelFaceID = new DecimalField();
    fieldSelFaceID.setText("0");
    fieldSelFaceID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelSelectFace.add(fieldSelFaceID);
    fieldSelFaceID.setBounds(60, 38, 50, 25);

    // panel
    panel = new JPanel();
    panel.setLayout(null);
    panel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgMPHPolyVCoords"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panel.setBounds(130, 5, 148, 180);
    getContentPane().add(panel);

    // labels
    // X
    labelX = new JLabel();
    labelX.setText("X");
    labelX.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelX);
    labelX.setBounds(35, 18, 30, 25);
    // Y
    labelY = new JLabel();
    labelY.setText("Y");
    labelY.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelY);
    labelY.setBounds(35, 48, 30, 25);
    // Z
    labelZ = new JLabel();
    labelZ.setText("Z");
    labelZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelZ);
    labelZ.setBounds(35, 78, 30, 25);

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

    // add vertex button
    addVertexButton = new JButton();

    addVertexButton.setText(bundle.getString("dlgDMAddV"));
    addVertexButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(addVertexButton);
    addVertexButton.setBounds(25, 115, 100, 25);
    addVertexButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        counter++;

        double x = Double.parseDouble(fieldForX.getText());
        double y = Double.parseDouble(fieldForY.getText());
        double z = Double.parseDouble(fieldForZ.getText());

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

          // if (dataStructure.verifyVertex(coords)) {
          ConstructVertex opMV = new ConstructVertex(dataStructure);
          opMV.addVertex(coords);
          controller.setModel(dataStructure);
          // } else {
          // JOptionPane.showMessageDialog(intFrame, opMV.getMessage(),
          // "Ooops...", 2);
          // }
        }

        fieldForX.setText("0.0");
        fieldForY.setText("0.0");
        fieldForZ.setText("0.0");
        fieldForX.repaint();
        fieldForY.repaint();
        fieldForZ.repaint();

        if (counter == 1) {
          coordsFirst = coords;
        }

        if (counter > 1) {
          makeEdges();
        }

        if (counter > 2) {
          closePolyButton.setEnabled(true);
        }

        da.recompose();
        da.display();

      }
    });

    // close polygon button
    closePolyButton = new JButton();
    closePolyButton.setText(bundle.getString("dlgDMClosePoly"));
    closePolyButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(closePolyButton);
    closePolyButton.setBounds(25, 145, 100, 25);
    closePolyButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        Vertex v1 = dataStructure.getVertex(coordsFirst);
        Vertex v2 = dataStructure.getVerticesList().getLast();
        closePoly(v1, v2);
        addVertexButton.setEnabled(false);
        closePolyButton.setEnabled(false);
        makeFaceButton.setEnabled(true);
        da.recompose();
        da.display();
      }
    });
    closePolyButton.setEnabled(false);

    // make face button
    makeFaceButton = new JButton();
    makeFaceButton.setText(bundle.getString("dlgMPHMakeHole"));
    makeFaceButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(makeFaceButton);
    makeFaceButton.setBounds(85, 190, 100, 25);
    makeFaceButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        faceOriginal = null;
        faceID = fieldSelFaceID.getText().trim();
        faceOriginal = dataStructure.getFace(faceID);

        if (faceOriginal.getId() != null) {
          makeHole(eList);
          counter = 0;
          eList.clear();
          addVertexButton.setEnabled(true);
          makeFaceButton.setEnabled(false);
          da.recompose();
          da.display();
        } else {
          JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgMCHMsg"), "Ooops...", 2);
        }

      }
    });
    makeFaceButton.setEnabled(false);

    // cancel button
    closeButton = new JButton();
    closeButton.setText(bundle.getString("dlgClose"));
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(closeButton);
    closeButton.setBounds(85, 220, 100, 25);
    closeButton.addActionListener(new ActionListener() {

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
  }

  /**
   * Draws the edges between the created vertices.
   */
  private void makeEdges() {
    int size = dataStructure.getVerticesList().size();
    Vertex v1 = dataStructure.getVerticesList().get(size - 1);
    Vertex v2 = dataStructure.getVerticesList().get(size - 2);

    if ((v1 != v2) & (v1 != null) & (v2 != null)) {

      if (dataStructure.verifyEdge(v1, v2)) {
        ConstructEdge opME = new ConstructEdge(dataStructure);
        opME.addEdge(v1, v2);

        Edge edge = dataStructure.getEdgesList().getLast();
        eList.add(edge);

        controller.setModel(dataStructure);
      } else {
        // JOptionPane.showMessageDialog(intFrame, opME.getMessage(),
        // "Ooops...", 2);
      }
    }
  }

  /**
   * Draws the edges between the selected vertices.
   * 
   * @param v1 the vertex 1
   * @param v2 the vertex 2
   */
  private void closePoly(Vertex v1, Vertex v2) {
    if ((v1 != v2) & (v1 != null) & (v2 != null)) {
      if (dataStructure.verifyEdge(v1, v2)) {
        ConstructEdge opME = new ConstructEdge(dataStructure);
        opME.addEdge(v1, v2);

        Edge edge = dataStructure.getEdgesList().getLast();
        eList.add(edge);

        controller.setModel(dataStructure);
      } else {
        // JOptionPane.showMessageDialog(intFrame, opME.getMessage(),
        // "Ooops...", 2);
      }
    }
  }

  /**
   * Makes a face using the created edges.
   * 
   * @param eList the list of edges
   */
  private void makeHole(ArrayList<Edge> eList) {
    if (eList.size() > 2) {
      LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
      heList = dataStructure.getHalfEdgesToFace(eList);

      ConstructFace opMF = new ConstructFace(dataStructure);
      opMF.addFace(heList);
      faceHole = dataStructure.getFacesList().getLast();

      // kills the internal face and creates the hole on the original face
      CreateHole opKFMH = new CreateHole(dataStructure);
      opKFMH.makeHole(faceOriginal, faceHole);

      controller.setModel(dataStructure);

      controller.deSelectAll();
      heList.clear();
    } else {
      JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgMPHMsg"), "Ooops...", 1);
    }
  }

} // end
