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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructFace;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.Curve;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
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
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

/**
 * A dialog to input a point. <br>
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 21 out 2008
 */
public class DrawRegionDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;

  // label
  private JLabel labelEdgeID;
  private JLabel labelVertexID;
  private JLabel warning1;
  private JLabel warning2;
  private JLabel warning3;
  private JLabel warning4;

  // field
  private DecimalField fieldEdgeID;
  private DecimalField fieldVertexID;

  // radio buttons
  private JRadioButton faceByEdgesRadioButton;
  private JRadioButton faceByVerticesRadioButton;

  // buttons
  private JButton addEdgeButton;
  private JButton addVertexButton;
  private JButton clearEdgeButton;
  private JButton clearVertexButton;
  private JButton finishFaceEdgeButton;
  private JButton finishFaceVertexButton;
  private JButton closeButton;

  // panels
  private JPanel panelMethodDecision;
  private JPanel panelByEdges;
  private JPanel panelByVertices;
  private JPanel panelSelectedEdges;
  private JPanel panelSelectedVertices;

  // lists
  private JList<String> selectedEdgesList;
  private JList<String> selectedVerticesList;

  // scroll panes
  private JScrollPane selectedEdgesScrollPane;
  private JScrollPane selectedVerticesScrollPane;

  private InternalInterface intFrame;
  private HalfEdgeDataStructure dataStructure;
  private Controller controller;
  private DrawingArea da;
  private ResourceBundle bundle;

  private String[] selectedEdgesLabelList;
  private String edgeID;
  private Edge edge;
  private LinkedList<String> edgesIDsList = new LinkedList<String>();
  private ArrayList<Edge> edgesList = new ArrayList<Edge>();

  private String[] selectedVerticesLabelList;
  private String vertexID;
  private Vertex vertex;
  private LinkedList<String> verticesIDsList = new LinkedList<String>();
  private LinkedList<Vertex> verticesList = new LinkedList<Vertex>();

  private boolean closedPolygon = false;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public DrawRegionDialog(InternalInterface parent, boolean modal) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJOGL",
        intFrame.getOwner().getLocale());
    initComponents();
  }

  // *************************************************************************************************************************************

  /**
   * Initializes the components of the dialog.
   * 
   */
  public void initComponents() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(250, 455);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgDReTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // panel method decision
    panelMethodDecision = new JPanel();
    panelMethodDecision.setLayout(null);
    panelMethodDecision.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDRePanelMethod"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelMethodDecision.setBounds(5, 5, 232, 58);
    getContentPane().add(panelMethodDecision);

    // warnings
    warning4 = new JLabel();
    warning4.setText(bundle.getString("dlgDReMsg4"));
    warning4.setFont(new Font("Arial", Font.ITALIC, 9));
    panelMethodDecision.add(warning4);
    warning4.setBounds(5, 33, 240, 25);

    // *************************************************************************************************************************************

    // panel by edges
    panelByEdges = new JPanel();
    panelByEdges.setLayout(null);
    panelByEdges.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDRePanelEdges"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelByEdges.setBounds(5, 65, 132, 145);
    getContentPane().add(panelByEdges);

    // label
    labelEdgeID = new JLabel();
    labelEdgeID.setText(bundle.getString("dlgEdgeID"));
    labelEdgeID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelByEdges.add(labelEdgeID);
    labelEdgeID.setBounds(10, 15, 65, 25);

    // field
    fieldEdgeID = new DecimalField();
    fieldEdgeID.setText("0");
    fieldEdgeID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelByEdges.add(fieldEdgeID);
    fieldEdgeID.setBounds(75, 15, 50, 25);

    // add edge button
    addEdgeButton = new JButton();

    addEdgeButton.setText(bundle.getString("dlgDReAddEdge"));
    addEdgeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panelByEdges.add(addEdgeButton);
    addEdgeButton.setBounds(28, 50, 80, 25);
    addEdgeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {

        edgeID = fieldEdgeID.getText().trim();
        edgesIDsList.add(edgeID);

        for (int i = 0; i < dataStructure.getEdgesList().size(); i++) {
          if ((dataStructure.getEdgesList().get(i).getId().trim()).equals(edgeID.trim())) {
            edge = dataStructure.getEdgesList().get(i);
            if (edge.getId() != null) {
              edgesList.add(edge);
              if (!controller.getSelectedEdgesList().contains(edge)) {
                controller.getSelectedEdgesList().add(edge);
              }
            }
            fieldEdgeID.setText("0");
            fieldEdgeID.repaint();
          }
        }

        int size = edgesList.size();
        selectedEdgesLabelList = new String[size];
        for (int i = 0; i < size; i++) {
          selectedEdgesLabelList[i] = edgesList.get(i).getId();
        }
        selectedEdgesList = new JList<String>(selectedEdgesLabelList);
        selectedEdgesList.setBackground(new Color(0, 0, 0));
        selectedEdgesList.setForeground(new Color(0, 255, 0));
        selectedEdgesList.setFont(new Font("Arial", Font.PLAIN, 11));
        selectedEdgesScrollPane.setViewportView(selectedEdgesList);
        selectedEdgesScrollPane.repaint();

        clearEdgeButton.setEnabled(true);
        finishFaceEdgeButton.setEnabled(true);
      }
    });

    // clear button
    clearEdgeButton = new JButton();
    clearEdgeButton.setText(bundle.getString("dlgDReClear"));
    clearEdgeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panelByEdges.add(clearEdgeButton);
    clearEdgeButton.setBounds(28, 80, 80, 25);
    clearEdgeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        clearAll();
        clearEdgeButton.setEnabled(false);
        finishFaceEdgeButton.setEnabled(false);
        panelSelectedVertices.setEnabled(false);
        selectedVerticesList.setEnabled(false);
        selectedVerticesScrollPane.setEnabled(false);
      }
    });

    // finish button
    finishFaceEdgeButton = new JButton();

    finishFaceEdgeButton.setText(bundle.getString("dlgDReFinish"));
    finishFaceEdgeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panelByEdges.add(finishFaceEdgeButton);
    finishFaceEdgeButton.setBounds(28, 110, 80, 25);
    finishFaceEdgeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        defineShape();
        clearAll();
        clearEdgeButton.setEnabled(false);
        finishFaceEdgeButton.setEnabled(false);
        panelSelectedVertices.setEnabled(false);
        selectedVerticesList.setEnabled(false);
        selectedVerticesScrollPane.setEnabled(false);
      }
    });
    finishFaceEdgeButton.setEnabled(false);

    // selected edges panel
    panelSelectedEdges = new JPanel();
    panelSelectedEdges.setLayout(new GridLayout());
    panelSelectedEdges.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDRePanelSelectedEdges"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelSelectedEdges.setBounds(137, 65, 100, 145);
    getContentPane().add(panelSelectedEdges);

    // selected edges list
    int size = edgesList.size();
    if (size != 0) {
      selectedEdgesLabelList = new String[size];
      for (int i = 0; i < size; i++) {
        selectedEdgesLabelList[i] = edgesList.get(i).getId();
      }
    } else {
      selectedEdgesLabelList = new String[1];
      selectedEdgesLabelList[0] = bundle.getString("dlgNull");
    }

    selectedEdgesList = new JList<String>(selectedEdgesLabelList);
    selectedEdgesList.setBackground(new Color(0, 0, 0));
    selectedEdgesList.setForeground(new Color(0, 255, 0));
    selectedEdgesList.setFont(new Font("Arial", Font.PLAIN, 11));

    selectedEdgesScrollPane = new JScrollPane();
    selectedEdgesScrollPane.setViewportView(selectedEdgesList);

    panelSelectedEdges.add(selectedEdgesScrollPane);

    // *************************************************************************************************************************************

    // panel by vertices
    panelByVertices = new JPanel();
    panelByVertices.setLayout(null);
    panelByVertices.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDRePanelVertex"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelByVertices.setBounds(5, 210, 132, 145);
    getContentPane().add(panelByVertices);

    // label
    labelVertexID = new JLabel();
    labelVertexID.setText(bundle.getString("dlgVertexID"));
    labelVertexID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelByVertices.add(labelVertexID);
    labelVertexID.setBounds(10, 15, 65, 25);

    // field
    fieldVertexID = new DecimalField();
    fieldVertexID.setText("0");
    fieldVertexID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelByVertices.add(fieldVertexID);
    fieldVertexID.setBounds(75, 15, 50, 25);

    // add vertex button
    addVertexButton = new JButton();

    addVertexButton.setText(bundle.getString("dlgDReAddVertex"));
    addVertexButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panelByVertices.add(addVertexButton);
    addVertexButton.setBounds(28, 50, 80, 25);
    addVertexButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {

        vertexID = fieldVertexID.getText().trim();
        verticesIDsList.add(vertexID);

        for (int i = 0; i < dataStructure.getVerticesList().size(); i++) {
          if ((dataStructure.getVerticesList().get(i).getId().trim()).equals(vertexID.trim())) {
            // vertex =
            // dataStructure.getPlanarSubdivision().getVertexList().get(i);
            vertex = dataStructure.getVertex(vertexID.trim());
            verticesList.add(vertex);
            controller.getSelectedVerticesList().add(vertex);
            fieldVertexID.setText("0");
            fieldVertexID.repaint();
          }
        }

        int size = verticesList.size();
        selectedVerticesLabelList = new String[size];
        for (int i = 0; i < size; i++) {
          selectedVerticesLabelList[i] = verticesList.get(i).getId();
        }
        selectedVerticesList = new JList<String>(selectedVerticesLabelList);
        selectedVerticesList.setBackground(new Color(0, 0, 0));
        selectedVerticesList.setForeground(new Color(0, 255, 0));
        selectedVerticesList.setFont(new Font("Arial", Font.PLAIN, 11));
        selectedVerticesScrollPane.setViewportView(selectedVerticesList);
        selectedVerticesScrollPane.repaint();

        clearVertexButton.setEnabled(true);
        finishFaceVertexButton.setEnabled(true);
      }
    });

    // clear button
    clearVertexButton = new JButton();
    clearVertexButton.setText(bundle.getString("dlgDReClear"));
    clearVertexButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panelByVertices.add(clearVertexButton);
    clearVertexButton.setBounds(28, 80, 80, 25);
    clearVertexButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        clearAll();
        clearVertexButton.setEnabled(false);
        finishFaceVertexButton.setEnabled(false);
        panelSelectedEdges.setEnabled(false);
        selectedEdgesList.setEnabled(false);
        selectedEdgesScrollPane.setEnabled(false);
      }
    });

    // finish button
    finishFaceVertexButton = new JButton();

    finishFaceVertexButton.setText(bundle.getString("dlgDReFinish"));
    finishFaceVertexButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panelByVertices.add(finishFaceVertexButton);
    finishFaceVertexButton.setBounds(28, 110, 80, 25);
    finishFaceVertexButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        createByVertices();
        clearAll();
        clearVertexButton.setEnabled(false);
        panelSelectedEdges.setEnabled(false);
        selectedEdgesList.setEnabled(false);
        selectedEdgesScrollPane.setEnabled(false);
      }
    });
    finishFaceVertexButton.setEnabled(false);

    // selected vertices panel
    panelSelectedVertices = new JPanel();
    panelSelectedVertices.setLayout(new GridLayout());
    panelSelectedVertices
        .setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDRePanelSelectedVertices"),
            TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelSelectedVertices.setBounds(137, 210, 100, 145);
    getContentPane().add(panelSelectedVertices);

    // selected vertices list
    int size2 = verticesList.size();
    if (size2 != 0) {
      selectedVerticesLabelList = new String[size2];
      for (int i = 0; i < size2; i++) {
        selectedVerticesLabelList[i] = verticesList.get(i).getId();
      }
    } else {
      selectedVerticesLabelList = new String[1];
      selectedVerticesLabelList[0] = bundle.getString("dlgNull");
    }

    selectedVerticesList = new JList<String>(selectedVerticesLabelList);
    selectedVerticesList.setBackground(new Color(0, 0, 0));
    selectedVerticesList.setForeground(new Color(0, 255, 0));
    selectedVerticesList.setFont(new Font("Arial", Font.PLAIN, 11));

    selectedVerticesScrollPane = new JScrollPane();
    selectedVerticesScrollPane.setViewportView(selectedVerticesList);

    panelSelectedVertices.add(selectedVerticesScrollPane);

    // *************************************************************************************************************************************

    // face by edges radio button
    faceByEdgesRadioButton = new JRadioButton();
    faceByEdgesRadioButton.setText(bundle.getString("dlgDReByEdges"));
    faceByEdgesRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    faceByEdgesRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    faceByEdgesRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (faceByEdgesRadioButton.isSelected()) {
          faceByVerticesRadioButton.setSelected(false);
          panelByVertices.setEnabled(false);
          labelVertexID.setEnabled(false);
          fieldVertexID.setEnabled(false);
          addVertexButton.setEnabled(false);
          clearVertexButton.setEnabled(false);
          finishFaceVertexButton.setEnabled(false);
          panelSelectedVertices.setEnabled(false);
          selectedVerticesList.setEnabled(false);
          selectedVerticesScrollPane.setEnabled(false);

          panelByEdges.setEnabled(true);
          labelEdgeID.setEnabled(true);
          fieldEdgeID.setEnabled(true);
          addEdgeButton.setEnabled(true);
          clearEdgeButton.setEnabled(false);
          finishFaceEdgeButton.setEnabled(false);
          panelSelectedEdges.setEnabled(true);
          selectedEdgesList.setEnabled(true);
          selectedEdgesScrollPane.setEnabled(true);
        } else if (!faceByVerticesRadioButton.isSelected()) {
          faceByEdgesRadioButton.setSelected(true);
        }
      }
    });
    faceByEdgesRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelMethodDecision.add(faceByEdgesRadioButton);
    faceByEdgesRadioButton.setBounds(15, 15, 100, 20);

    // face by vertices radio button
    faceByVerticesRadioButton = new JRadioButton();
    faceByVerticesRadioButton.setText(bundle.getString("dlgDReByVertices"));
    faceByVerticesRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    faceByVerticesRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    faceByVerticesRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (faceByVerticesRadioButton.isSelected()) {
          faceByEdgesRadioButton.setSelected(false);
          panelByEdges.setEnabled(false);
          labelEdgeID.setEnabled(false);
          fieldEdgeID.setEnabled(false);
          addEdgeButton.setEnabled(false);
          clearEdgeButton.setEnabled(false);
          finishFaceEdgeButton.setEnabled(false);
          panelSelectedEdges.setEnabled(false);
          selectedEdgesList.setEnabled(false);
          selectedEdgesScrollPane.setEnabled(false);

          panelByVertices.setEnabled(true);
          labelVertexID.setEnabled(true);
          fieldVertexID.setEnabled(true);
          addVertexButton.setEnabled(true);
          clearVertexButton.setEnabled(false);
          finishFaceVertexButton.setEnabled(false);
          panelSelectedVertices.setEnabled(true);
          selectedVerticesList.setEnabled(true);
          selectedVerticesScrollPane.setEnabled(true);
        } else if (!faceByEdgesRadioButton.isSelected()) {
          faceByVerticesRadioButton.setSelected(true);
        }
      }
    });
    faceByVerticesRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelMethodDecision.add(faceByVerticesRadioButton);
    faceByVerticesRadioButton.setBounds(130, 15, 90, 20);

    // initial selection on "by edges" method
    faceByVerticesRadioButton.setSelected(false);
    panelByVertices.setEnabled(false);
    labelVertexID.setEnabled(false);
    fieldVertexID.setEnabled(false);
    addVertexButton.setEnabled(false);
    clearVertexButton.setEnabled(false);
    finishFaceVertexButton.setEnabled(false);
    panelSelectedVertices.setEnabled(false);
    selectedVerticesList.setEnabled(false);
    selectedVerticesScrollPane.setEnabled(false);

    faceByEdgesRadioButton.setSelected(true);
    panelByEdges.setEnabled(true);
    labelEdgeID.setEnabled(true);
    fieldEdgeID.setEnabled(true);
    addEdgeButton.setEnabled(true);
    clearEdgeButton.setEnabled(false);
    finishFaceEdgeButton.setEnabled(false);
    panelSelectedEdges.setEnabled(true);
    selectedEdgesList.setEnabled(true);
    selectedEdgesScrollPane.setEnabled(true);

    // *************************************************************************************************************************************

    // close button
    closeButton = new JButton();
    closeButton.setText(bundle.getString("dlgClose"));
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(closeButton);
    closeButton.setBounds(80, 360, 80, 25);
    closeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        clearAll();
        close();
      }
    });

    // warnings
    warning1 = new JLabel();
    warning1.setText(bundle.getString("dlgDReMsg1"));
    warning1.setFont(new Font("Arial", Font.ITALIC, 9));
    getContentPane().add(warning1);
    warning1.setBounds(5, 385, 240, 25);

    warning2 = new JLabel();
    warning2.setText(bundle.getString("dlgDReMsg2"));
    warning2.setFont(new Font("Arial", Font.ITALIC, 9));
    getContentPane().add(warning2);
    warning2.setBounds(5, 395, 240, 25);

    warning3 = new JLabel();
    warning3.setText(bundle.getString("dlgDReMsg3"));
    warning3.setFont(new Font("Arial", Font.ITALIC, 9));
    getContentPane().add(warning3);
    warning3.setBounds(5, 405, 240, 25);

    // panel.updateUI();

  } // end of initComponents

  // *************************************************************************************************************************************

  /**
   * The method disposes this dialog.
   */
  private void close() {
    this.dispose();
  }

  // *************************************************************************************************************************************

  /**
   * Defines the shape of the face.
   */
  private void defineShape() {

    boolean control = false;

    if (edgesList.size() == 1) {
      Curve shapeCurve = edgesList.get(0).getShapeCurve();
      if (shapeCurve instanceof Circle) {
        createCircle(edgesList.get(0));
      } else {
        // if ((shapeCurve instanceof CubicCurve) &&
        // (edgesList.get(0).getVEnd().equals(edgesList.get(0).getVStart()))) {
        // this.closedPolygon = true;
        //
        // control = true;
        // } else {
        JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgDReMsg4"), "Ooops...", 1);
        // }

      }

    } else {
      this.closedPolygon = dataStructure.putEdgesInOrder(edgesList);
      control = true;
    }

    if (control) {
      create(edgesList);
    }

  }

  // *************************************************************************************************************************************

  /**
   * Creates the face using the list of vertices.
   */
  private void createByVertices() {
    if (verticesList.size() > 2) {

      if (dataStructure.verifyFaceV(verticesList)) {
        ConstructFace opMF = new ConstructFace(dataStructure);
        opMF.addFaceByVertices(verticesList);
        controller.setModel(dataStructure);
        da.recompose();
        da.display();
      } else {
        // JOptionPane.showMessageDialog(intFrame, opMF.getMessage(),
        // "Ooops...", 2);
      }

    } else {
      JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgDReMsg5"), "Ooops...", 1);
    }
  }

  // *************************************************************************************************************************************

  /**
   * Creates a circular face.
   * 
   * @param edge the circular edge
   */
  private void createCircle(Edge edge) {
    if (dataStructure.verifyFaceE(edge)) {
      ConstructFace opMF = new ConstructFace(dataStructure);
      opMF.addCircularFace(edge);
      controller.setModel(dataStructure);
      da.recompose();
      da.display();
    } else {
      // JOptionPane.showMessageDialog(intFrame, opMF.getMessage(), "Ooops...",
      // 2);
    }
  }

  // *************************************************************************************************************************************

  /**
   * Creates a non-circular face.
   * 
   * @param eList the list of edges
   */
  private void create(ArrayList<Edge> eList) {
    if (closedPolygon) {
      LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
      heList = dataStructure.getHalfEdgesToFace(eList);

      if (dataStructure.verifyFaceHE(heList)) {
        ConstructFace opMF = new ConstructFace(dataStructure);
        opMF.addFace(heList);
        controller.setModel(dataStructure);
        da.recompose();
        da.display();
      } else {
        // JOptionPane.showMessageDialog(intFrame, opMF.getMessage(),
        // "Ooops...", 2);
      }
    } else {
      JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgDReMsg4"), "Ooops...", 1);
    }
  }

  // *************************************************************************************************************************************

  /**
   * This method updates the vertices and edges lists.
   */
  private void updateLists() {
    // edges list
    int sizeE = edgesList.size();
    if (sizeE != 0) {
      selectedEdgesLabelList = new String[sizeE];
      for (int i = 0; i < sizeE; i++) {
        selectedEdgesLabelList[i] = edgesList.get(i).getId();
      }
    } else {
      selectedEdgesLabelList = new String[1];
      selectedEdgesLabelList[0] = "null";
    }

    selectedEdgesList = new JList<String>(selectedEdgesLabelList);
    selectedEdgesList.setBackground(new Color(0, 0, 0));
    selectedEdgesList.setForeground(new Color(0, 255, 0));
    selectedEdgesList.setFont(new Font("Arial", Font.PLAIN, 11));

    // vertices list
    int sizeV = verticesList.size();
    if (sizeV != 0) {
      selectedVerticesLabelList = new String[sizeV];
      for (int i = 0; i < sizeV; i++) {
        selectedVerticesLabelList[i] = verticesList.get(i).getId();
      }
    } else {
      selectedVerticesLabelList = new String[1];
      selectedVerticesLabelList[0] = "null";
    }

    selectedVerticesList = new JList<String>(selectedVerticesLabelList);
    selectedVerticesList.setBackground(new Color(0, 0, 0));
    selectedVerticesList.setForeground(new Color(0, 255, 0));
    selectedVerticesList.setFont(new Font("Arial", Font.PLAIN, 11));

  }

  // *************************************************************************************************************************************

  /**
   * Repaints the lists, panels and scroll panes.
   */
  private void repaintAll() {
    selectedEdgesScrollPane.setViewportView(selectedEdgesList);
    selectedEdgesScrollPane.repaint();
    selectedVerticesScrollPane.setViewportView(selectedVerticesList);
    selectedVerticesScrollPane.repaint();
  }

  // *************************************************************************************************************************************

  /**
   * Clears, updates and repaints the lists and fields.
   */
  private void clearAll() {
    edge = null;
    fieldEdgeID.setText("0");
    fieldEdgeID.repaint();
    edgesList.clear();
    controller.getSelectedEdgesList().clear();

    vertex = null;
    fieldVertexID.setText("0");
    fieldVertexID.repaint();
    verticesList.clear();
    controller.getSelectedVerticesList().clear();

    closedPolygon = false;

    updateLists();
    repaintAll();
  }

  // *************************************************************************************************************************************

  /** {@inheritDoc} */
  public void actionPerformed(ActionEvent e) {
  }

} // end
