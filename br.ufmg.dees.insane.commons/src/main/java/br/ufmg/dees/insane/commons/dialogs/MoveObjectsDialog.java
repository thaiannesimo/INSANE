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

import br.ufmg.dees.insane.commons.command.SetSelectEdgeCommand;
import br.ufmg.dees.insane.commons.command.SetSelectFaceCommand;
import br.ufmg.dees.insane.commons.command.SetSelectVertexCommand;
import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructVertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.InitHEDS;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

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
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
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
 * A dialog to move an object.
 * 
 * @author Vilela, Carlos Henrique Belem & Silveira, Marco Tulio
 * @since 05 mar 2009
 */
public class MoveObjectsDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  // labels
  private JLabel labelV1ID;
  private JLabel labelV1CoordX;
  private JLabel labelV1CoordY;
  private JLabel labelV1CoordZ;
  private JLabel labelV2ID;
  private JLabel labelV2CoordX;
  private JLabel labelV2CoordY;
  private JLabel labelV2CoordZ;

  // fields
  private DecimalField fieldV1ID;
  private DecimalField fieldV1CoordX;
  private DecimalField fieldV1CoordY;
  private DecimalField fieldV1CoordZ;
  private DecimalField fieldV2ID;
  private DecimalField fieldV2CoordX;
  private DecimalField fieldV2CoordY;
  private DecimalField fieldV2CoordZ;

  // buttons
  private JButton verticesSelectButton;
  private JButton edgesSelectButton;
  private JButton facesSelectButton;
  private JButton getBasePointButton;
  private JButton getFinalPointButton;
  private JButton okButton;
  private JButton closeButton;

  // radio buttons
  private JRadioButton existingV1RadioButton;
  private JRadioButton newV1RadioButton;
  private JRadioButton getV1RadioButton;
  private JRadioButton existingV2RadioButton;
  private JRadioButton newV2RadioButton;
  private JRadioButton getV2RadioButton;

  // check boxes
  private JCheckBox createNewVertexBaseCheckBox;
  private JCheckBox createNewVertexFinalCheckBox;

  // panels
  private JPanel panelVertices;
  private JPanel panelEdges;
  private JPanel panelFaces;
  private JPanel panelVertex1;
  private JPanel panelVertex2;

  // scroll panes
  private JScrollPane selectedVerticesScrollPane;
  private JScrollPane selectedEdgesScrollPane;
  private JScrollPane selectedFacesScrollPane;

  // lists
  private JList<String> selectedVerticesList;
  private JList<String> selectedEdgesList;
  private JList<String> selectedFacesList;

  // label lists
  private String[] selectedVerticesLabelList;
  private String[] selectedEdgesLabelList;
  private String[] selectedFacesLabelList;

  // array lists
  private ArrayList<Vertex> verticesList = new ArrayList<Vertex>();
  private ArrayList<Edge> edgesList = new ArrayList<Edge>();
  private ArrayList<Face> facesList = new ArrayList<Face>();

  private ArrayList<String> verticesIdList = new ArrayList<String>();
  private ArrayList<String> edgesIdList = new ArrayList<String>();

  private ArrayList<String> alreadyMovedsVerticesIdList = new ArrayList<String>();
  private ArrayList<String> alreadyMovedsEdgesIdList = new ArrayList<String>();

  private InternalInterface intFrame;
  private HalfEdgeDataStructure dataStructure;
  private Controller controller;
  private DrawingArea da;
  private ResourceBundle bundle;

  private String v1ID;
  private IPoint3d v1Coords;
  private Vertex v1;
  private String v2ID;
  private IPoint3d v2Coords;
  private Vertex v2;
  private int sizeV;
  private int sizeE;
  private int sizeF;
  private double deltaX;
  private double deltaY;
  private double deltaZ;

  // *****************************************************************************************************************************************
  // //

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   * @param hasFaces a boolean indicating whether the model has faces or not
   */
  public MoveObjectsDialog(InternalInterface parent, boolean modal, boolean hasFaces) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJOGL",
        intFrame.getOwner().getLocale());
    if (hasFaces) {
      initComponents1();
    } else {
      initComponents2();
    }
  }

  // *****************************************************************************************************************************************
  // //

  /**
   * Initializes the components of the dialog if the model has faces.
   * 
   */
  public void initComponents1() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(305, 458);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgMoObTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);
    clearAll();

    // *****************************************************************************************************************************************
    // //

    // initializing all the variables
    panelVertices = new JPanel();
    verticesSelectButton = new JButton();
    panelEdges = new JPanel();
    edgesSelectButton = new JButton();
    panelFaces = new JPanel();
    facesSelectButton = new JButton();
    panelVertex1 = new JPanel();
    existingV1RadioButton = new JRadioButton();
    labelV1ID = new JLabel();
    fieldV1ID = new DecimalField();
    newV1RadioButton = new JRadioButton();
    labelV1CoordX = new JLabel();
    fieldV1CoordX = new DecimalField();
    labelV1CoordY = new JLabel();
    fieldV1CoordY = new DecimalField();
    labelV1CoordZ = new JLabel();
    fieldV1CoordZ = new DecimalField();
    createNewVertexBaseCheckBox = new JCheckBox();
    getV1RadioButton = new JRadioButton();
    getBasePointButton = new JButton();
    panelVertex2 = new JPanel();
    existingV2RadioButton = new JRadioButton();
    labelV2ID = new JLabel();
    fieldV2ID = new DecimalField();
    newV2RadioButton = new JRadioButton();
    labelV2CoordX = new JLabel();
    fieldV2CoordX = new DecimalField();
    labelV2CoordY = new JLabel();
    fieldV2CoordY = new DecimalField();
    labelV2CoordZ = new JLabel();
    fieldV2CoordZ = new DecimalField();
    createNewVertexFinalCheckBox = new JCheckBox();
    getV2RadioButton = new JRadioButton();
    getFinalPointButton = new JButton();

    verticesList = controller.getSelectedVerticesList();
    edgesList = controller.getSelectedEdgesList();
    facesList = controller.getSelectedFacesList();

    // *****************************************************************************************************************************************
    // //

    // panel vertices to move
    panelVertices.setLayout(new GridLayout());
    panelVertices.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgMoObPanelV"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertices.setBounds(5, 5, 95, 110);
    getContentPane().add(panelVertices);

    // selected vertices list
    sizeV = verticesList.size();
    if (sizeV != 0) {
      selectedVerticesLabelList = new String[sizeV];
      for (int i = 0; i < sizeV; i++) {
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
    panelVertices.add(selectedVerticesScrollPane);

    // vertices select button
    verticesSelectButton.setText(bundle.getString("dlgSelect"));
    verticesSelectButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(verticesSelectButton);
    verticesSelectButton.setBounds(13, 120, 80, 25);
    verticesSelectButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        new SetSelectVertexCommand(intFrame).execute();

        verticesList = controller.getSelectedVerticesList();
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
      }
    });

    // panel edges to move
    panelEdges.setLayout(new GridLayout());
    panelEdges.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgMoObPanelE"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelEdges.setBounds(100, 5, 95, 110);
    getContentPane().add(panelEdges);

    // selected edges list
    sizeE = edgesList.size();
    if (sizeE != 0) {
      selectedEdgesLabelList = new String[sizeE];
      for (int i = 0; i < sizeE; i++) {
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
    panelEdges.add(selectedEdgesScrollPane);

    // edges select button
    edgesSelectButton.setText(bundle.getString("dlgSelect"));
    edgesSelectButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(edgesSelectButton);
    edgesSelectButton.setBounds(107, 120, 80, 25);
    edgesSelectButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        new SetSelectEdgeCommand(intFrame).execute();

        edgesList = controller.getSelectedEdgesList();

        int size = edgesList.size();
        selectedEdgesLabelList = new String[size];
        for (int i = 0; i < size; i++) {
          selectedEdgesLabelList[i] = edgesList.get(i).getId();
          if (!verticesList.contains(edgesList.get(i).getVStart())) {
            verticesList.add(edgesList.get(i).getVStart());
          }

          if (!verticesList.contains(edgesList.get(i).getVEnd())) {
            verticesList.add(edgesList.get(i).getVEnd());
          }
        }
        selectedEdgesList = new JList<String>(selectedEdgesLabelList);
        selectedEdgesList.setBackground(new Color(0, 0, 0));
        selectedEdgesList.setForeground(new Color(0, 255, 0));
        selectedEdgesList.setFont(new Font("Arial", Font.PLAIN, 11));
        selectedEdgesScrollPane.setViewportView(selectedEdgesList);
        selectedEdgesScrollPane.repaint();
      }
    });

    // panel vertices to move
    panelFaces.setLayout(new GridLayout());
    panelFaces.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgMoObPanelF"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelFaces.setBounds(195, 5, 95, 110);
    getContentPane().add(panelFaces);

    // selected edges list
    sizeF = facesList.size();
    if (sizeF != 0) {
      selectedFacesLabelList = new String[sizeF];
      for (int i = 0; i < sizeF; i++) {
        selectedFacesLabelList[i] = facesList.get(i).getId();
      }
    } else {
      selectedFacesLabelList = new String[1];
      selectedFacesLabelList[0] = bundle.getString("dlgNull");
    }
    selectedFacesList = new JList<String>(selectedFacesLabelList);
    selectedFacesList.setBackground(new Color(0, 0, 0));
    selectedFacesList.setForeground(new Color(0, 255, 0));
    selectedFacesList.setFont(new Font("Arial", Font.PLAIN, 11));
    selectedFacesScrollPane = new JScrollPane();
    selectedFacesScrollPane.setViewportView(selectedFacesList);
    panelFaces.add(selectedFacesScrollPane);

    // faces select button
    facesSelectButton.setText(bundle.getString("dlgSelect"));
    facesSelectButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(facesSelectButton);
    facesSelectButton.setBounds(202, 120, 80, 25);
    facesSelectButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        new SetSelectFaceCommand(intFrame).execute();

        facesList = controller.getSelectedFacesList();
        int size = /* edges */facesList.size();
        selectedFacesLabelList = new String[size];
        for (int i = 0; i < size; i++) {
          selectedFacesLabelList[i] = facesList.get(i).getId();
        }
        selectedFacesList = new JList<String>(selectedFacesLabelList);
        selectedFacesList.setBackground(new Color(0, 0, 0));
        selectedFacesList.setForeground(new Color(0, 255, 0));
        selectedFacesList.setFont(new Font("Arial", Font.PLAIN, 11));
        selectedFacesScrollPane.setViewportView(selectedFacesList);
        selectedFacesScrollPane.repaint();
      }
    });

    // *****************************************************************************************************************************************
    // //

    // panel vertex 1
    panelVertex1.setLayout(null);
    panelVertex1.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgCOPanelBase"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertex1.setBounds(5, 150, 143, 243);
    getContentPane().add(panelVertex1);

    // use existing vertex 1 radio button
    existingV1RadioButton.setText(bundle.getString("dlgCOExistingVertex"));
    existingV1RadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    existingV1RadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    existingV1RadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (existingV1RadioButton.isSelected()) {
          labelV1ID.setEnabled(true);
          fieldV1ID.setEnabled(true);
          newV1RadioButton.setSelected(false);
          labelV1CoordX.setEnabled(false);
          fieldV1CoordX.setEnabled(false);
          labelV1CoordY.setEnabled(false);
          fieldV1CoordY.setEnabled(false);
          labelV1CoordZ.setEnabled(false);
          fieldV1CoordZ.setEnabled(false);
          createNewVertexBaseCheckBox.setEnabled(false);
          createNewVertexBaseCheckBox.setSelected(false);
          getV1RadioButton.setSelected(false);
          getBasePointButton.setEnabled(false);
        } else if (!newV1RadioButton.isSelected() && !getV1RadioButton.isSelected()) {
          existingV1RadioButton.setSelected(true);
        }
      }
    });
    existingV1RadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex1.add(existingV1RadioButton);
    existingV1RadioButton.setBounds(5, 15, 130, 20);

    // label vertex 1 ID
    labelV1ID.setText(bundle.getString("dlgVertexID"));
    labelV1ID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(labelV1ID);
    labelV1ID.setBounds(10, 38, 65, 25);

    // field vertex 1 ID
    fieldV1ID.setText("0");
    fieldV1ID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(fieldV1ID);
    fieldV1ID.setBounds(80, 38, 50, 25);

    // create new vertex 1 radio button
    newV1RadioButton.setText(bundle.getString("dlgCONonExistingVertex"));
    newV1RadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    newV1RadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    newV1RadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (newV1RadioButton.isSelected()) {
          existingV1RadioButton.setSelected(false);
          labelV1ID.setEnabled(false);
          fieldV1ID.setEnabled(false);
          labelV1CoordX.setEnabled(true);
          fieldV1CoordX.setEnabled(true);
          labelV1CoordY.setEnabled(true);
          fieldV1CoordY.setEnabled(true);
          labelV1CoordZ.setEnabled(true);
          fieldV1CoordZ.setEnabled(true);
          createNewVertexBaseCheckBox.setEnabled(true);
          getV1RadioButton.setSelected(false);
          getBasePointButton.setEnabled(false);
        } else if (!existingV1RadioButton.isSelected() && !getV1RadioButton.isSelected()) {
          newV1RadioButton.setSelected(true);
        }
      }
    });
    newV1RadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex1.add(newV1RadioButton);
    newV1RadioButton.setBounds(5, 65, 130, 20);

    // label vertex 1 coordinate X
    labelV1CoordX.setText(bundle.getString("dlgCoordX"));
    labelV1CoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(labelV1CoordX);
    labelV1CoordX.setBounds(10, 85, 65, 25);

    // field vertex 1 coordinate X
    fieldV1CoordX.setText("0.0");
    fieldV1CoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(fieldV1CoordX);
    fieldV1CoordX.setBounds(80, 85, 50, 25);

    // label vertex 1 coordinate Y
    labelV1CoordY.setText(bundle.getString("dlgCoordY"));
    labelV1CoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(labelV1CoordY);
    labelV1CoordY.setBounds(10, 110, 65, 25);

    // field vertex 1 coordinate Y
    fieldV1CoordY.setText("0.0");
    fieldV1CoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(fieldV1CoordY);
    fieldV1CoordY.setBounds(80, 110, 50, 25);

    // label vertex 1 coordinate Z
    labelV1CoordZ.setText(bundle.getString("dlgCoordZ"));
    labelV1CoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(labelV1CoordZ);
    labelV1CoordZ.setBounds(10, 135, 65, 25);

    // field vertex 1 coordinate Z
    fieldV1CoordZ.setText("0.0");
    fieldV1CoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(fieldV1CoordZ);
    fieldV1CoordZ.setBounds(80, 135, 50, 25);

    // create new vertex on base point's position?
    createNewVertexBaseCheckBox.setText(bundle.getString("dlgCreateNew"));
    createNewVertexBaseCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(createNewVertexBaseCheckBox);
    createNewVertexBaseCheckBox.setBounds(10, 160, 120, 25);

    // get vertex 1 radio button
    getV1RadioButton.setText(bundle.getString("dlgCOGetPointFromView"));
    getV1RadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getV1RadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    getV1RadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (getV1RadioButton.isSelected()) {
          existingV1RadioButton.setSelected(false);
          labelV1ID.setEnabled(false);
          fieldV1ID.setEnabled(false);
          newV1RadioButton.setSelected(false);
          labelV1CoordX.setEnabled(false);
          fieldV1CoordX.setEnabled(false);
          labelV1CoordY.setEnabled(false);
          fieldV1CoordY.setEnabled(false);
          labelV1CoordZ.setEnabled(false);
          fieldV1CoordZ.setEnabled(false);
          createNewVertexBaseCheckBox.setEnabled(false);
          createNewVertexBaseCheckBox.setSelected(false);
          getBasePointButton.setEnabled(true);
        } else if (!newV1RadioButton.isSelected() && !existingV1RadioButton.isSelected()) {
          getV1RadioButton.setSelected(true);
        }
      }
    });
    getV1RadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex1.add(getV1RadioButton);
    getV1RadioButton.setBounds(5, 185, 130, 20);

    // get base point button
    getBasePointButton.setText(bundle.getString("dlgCOGetBasePoint"));
    getBasePointButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(getBasePointButton);
    getBasePointButton.setBounds(10, 210, 123, 25);
    getBasePointButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        v1Coords = da.getWorldPoint();
      }
    });

    // *****************************************************************************************************************************************
    // //

    // panel vertex 2
    panelVertex2.setLayout(null);
    panelVertex2.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgCOPanelFinal"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertex2.setBounds(147, 150, 143, 243);
    getContentPane().add(panelVertex2);

    // use existing vertex 2 radio button
    existingV2RadioButton.setText(bundle.getString("dlgCOExistingVertex"));
    existingV2RadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    existingV2RadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    existingV2RadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (existingV2RadioButton.isSelected()) {
          labelV2ID.setEnabled(true);
          fieldV2ID.setEnabled(true);
          newV2RadioButton.setSelected(false);
          labelV2CoordX.setEnabled(false);
          fieldV2CoordX.setEnabled(false);
          labelV2CoordY.setEnabled(false);
          fieldV2CoordY.setEnabled(false);
          labelV2CoordZ.setEnabled(false);
          fieldV2CoordZ.setEnabled(false);
          createNewVertexFinalCheckBox.setEnabled(false);
          createNewVertexFinalCheckBox.setSelected(false);
          getV2RadioButton.setSelected(false);
          getFinalPointButton.setEnabled(false);
        } else if (!newV2RadioButton.isSelected() && !getV2RadioButton.isSelected()) {
          existingV2RadioButton.setSelected(true);
        }
      }
    });
    existingV2RadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex2.add(existingV2RadioButton);
    existingV2RadioButton.setBounds(5, 15, 130, 20);

    // label vertex 2 ID
    labelV2ID.setText(bundle.getString("dlgVertexID"));
    labelV2ID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(labelV2ID);
    labelV2ID.setBounds(10, 38, 65, 25);

    // field vertex 2 ID
    fieldV2ID.setText("0");
    fieldV2ID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(fieldV2ID);
    fieldV2ID.setBounds(80, 38, 50, 25);

    // create new vertex 2 radio button
    newV2RadioButton.setText(bundle.getString("dlgCONonExistingVertex"));
    newV2RadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    newV2RadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    newV2RadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (newV2RadioButton.isSelected()) {
          existingV2RadioButton.setSelected(false);
          labelV2ID.setEnabled(false);
          fieldV2ID.setEnabled(false);
          labelV2CoordX.setEnabled(true);
          fieldV2CoordX.setEnabled(true);
          labelV2CoordY.setEnabled(true);
          fieldV2CoordY.setEnabled(true);
          labelV2CoordZ.setEnabled(true);
          fieldV2CoordZ.setEnabled(true);
          createNewVertexFinalCheckBox.setEnabled(true);
          getV2RadioButton.setSelected(false);
          getFinalPointButton.setEnabled(false);
        } else if (!existingV2RadioButton.isSelected() && !getV2RadioButton.isSelected()) {
          newV2RadioButton.setSelected(true);
        }
      }
    });
    newV2RadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex2.add(newV2RadioButton);
    newV2RadioButton.setBounds(5, 65, 130, 20);

    // label vertex 2 coordinate X
    labelV2CoordX.setText(bundle.getString("dlgCoordX"));
    labelV2CoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(labelV2CoordX);
    labelV2CoordX.setBounds(10, 85, 65, 25);

    // field vertex 2 coordinate X
    fieldV2CoordX.setText("0.0");
    fieldV2CoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(fieldV2CoordX);
    fieldV2CoordX.setBounds(80, 85, 50, 25);

    // label vertex 2 coordinate Y
    labelV2CoordY.setText(bundle.getString("dlgCoordY"));
    labelV2CoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(labelV2CoordY);
    labelV2CoordY.setBounds(10, 110, 65, 25);

    // field vertex 2 coordinate Y
    fieldV2CoordY.setText("0.0");
    fieldV2CoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(fieldV2CoordY);
    fieldV2CoordY.setBounds(80, 110, 50, 25);

    // label vertex 2 coordinate Z
    labelV2CoordZ.setText(bundle.getString("dlgCoordZ"));
    labelV2CoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(labelV2CoordZ);
    labelV2CoordZ.setBounds(10, 135, 65, 25);

    // field vertex 2 coordinate Z
    fieldV2CoordZ.setText("0.0");
    fieldV2CoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(fieldV2CoordZ);
    fieldV2CoordZ.setBounds(80, 135, 50, 25);

    // create new vertex on final point's position?
    createNewVertexFinalCheckBox.setText(bundle.getString("dlgCreateNew"));
    createNewVertexFinalCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(createNewVertexFinalCheckBox);
    createNewVertexFinalCheckBox.setBounds(10, 160, 120, 25);

    // get vertex 2 radio button
    getV2RadioButton.setText(bundle.getString("dlgCOGetPointFromView"));
    getV2RadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getV2RadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    getV2RadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (getV2RadioButton.isSelected()) {
          existingV2RadioButton.setSelected(false);
          labelV2ID.setEnabled(false);
          fieldV2ID.setEnabled(false);
          newV2RadioButton.setSelected(false);
          labelV2CoordX.setEnabled(false);
          fieldV2CoordX.setEnabled(false);
          labelV2CoordY.setEnabled(false);
          fieldV2CoordY.setEnabled(false);
          labelV2CoordZ.setEnabled(false);
          fieldV2CoordZ.setEnabled(false);
          createNewVertexFinalCheckBox.setEnabled(false);
          createNewVertexFinalCheckBox.setSelected(false);
          getFinalPointButton.setEnabled(true);
        } else if (!existingV2RadioButton.isSelected() && !newV2RadioButton.isSelected()) {
          getV2RadioButton.setSelected(true);
        }
      }
    });
    getV2RadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex2.add(getV2RadioButton);
    getV2RadioButton.setBounds(5, 185, 130, 20);

    // get final point button
    getFinalPointButton.setText(bundle.getString("dlgCOGetFinalPoint"));
    getFinalPointButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(getFinalPointButton);
    getFinalPointButton.setBounds(10, 210, 123, 25);
    getFinalPointButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        v2Coords = da.getWorldPoint();
      }
    });

    // *****************************************************************************************************************************************
    // //

    // ok button
    okButton = new JButton();
    okButton.setText("OK");
    okButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(okButton);
    okButton.setBounds(38, 400, 80, 25);
    okButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {

        if (existingV1RadioButton.isSelected()) {
          v1 = null;
          v1ID = fieldV1ID.getText().trim();
          v1 = dataStructure.getVertex(v1ID);
          v1Coords = v1.getCoords();
        }

        if (existingV2RadioButton.isSelected()) {
          v2 = null;
          v2ID = fieldV2ID.getText().trim();
          v2 = dataStructure.getVertex(v2ID);
          v2Coords = v2.getCoords();
        }

        if (newV1RadioButton.isSelected()) {
          double x1 = Double.parseDouble(fieldV1CoordX.getText());
          double y1 = Double.parseDouble(fieldV1CoordY.getText());
          double z1 = Double.parseDouble(fieldV1CoordZ.getText());

          v1Coords = new IPoint3d(x1, y1, z1);

          if (createNewVertexBaseCheckBox.isSelected()) {
            if (dataStructure.getVerticesList().size() == 0) {
              InitHEDS opMVFS = new InitHEDS(dataStructure);
              opMVFS.addVertex(v1Coords);
            } else {
              if (dataStructure.getFacesList().size() != 0) {
                if ((dataStructure.getFacesList().getFirst().getId()) == null) {
                  dataStructure.getFacesList().removeFirst();
                }
              }

              if (dataStructure.verifyVertex(v1Coords)) {
                ConstructVertex opMV = new ConstructVertex(dataStructure);
                opMV.addVertex(v1Coords);
              } else {
                // JOptionPane.showMessageDialog(intFrame,
                // bundle.getString("dlgVertexExists"),
                // "Ooops...", 2);
              }
            }
          }
        }

        if (newV2RadioButton.isSelected()) {
          double x2 = Double.parseDouble(fieldV2CoordX.getText());
          double y2 = Double.parseDouble(fieldV2CoordY.getText());
          double z2 = Double.parseDouble(fieldV2CoordZ.getText());

          v2Coords = new IPoint3d(x2, y2, z2);

          if (createNewVertexFinalCheckBox.isSelected()) {
            if (dataStructure.getVerticesList().size() == 0) {
              InitHEDS opMVFS = new InitHEDS(dataStructure);
              opMVFS.addVertex(v2Coords);
            } else {
              if (dataStructure.getFacesList().size() != 0) {
                if ((dataStructure.getFacesList().getFirst().getId()) == null) {
                  dataStructure.getFacesList().removeFirst();
                }
              }

              if (dataStructure.verifyVertex(v2Coords)) {
                ConstructVertex opMV = new ConstructVertex(dataStructure);
                opMV.addVertex(v2Coords);
              } else {
                // JOptionPane.showMessageDialog(intFrame,
                // bundle.getString("dlgVertexExists"),
                // "Ooops...", 2);
              }
            }
          }
        }

        deltaX = v2Coords.getX() - v1Coords.getX();
        deltaY = v2Coords.getY() - v1Coords.getY();
        deltaZ = v2Coords.getZ() - v1Coords.getZ();

        for (int i = 0; i < edgesList.size(); i++) {

          moveEdge(edgesList.get(i));

        }
        for (int i = 0; i < verticesList.size(); i++) {

          moveVertex(verticesList.get(i));

        }

        da.recompose();
        da.display();

        controller.deSelectAll();
        clearAll();
        repaintAll();
      }
    });

    // close button
    closeButton = new JButton();
    closeButton.setText(bundle.getString("dlgClose"));
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(closeButton);
    closeButton.setBounds(182, 400, 80, 25);
    closeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        clearAll();
        close();
      }
    });

    // *****************************************************************************************************************************************
    // //

    // initial selection on "existing vertices"
    newV1RadioButton.setSelected(false);
    labelV1CoordX.setEnabled(false);
    fieldV1CoordX.setEnabled(false);
    labelV1CoordY.setEnabled(false);
    fieldV1CoordY.setEnabled(false);
    labelV1CoordZ.setEnabled(false);
    fieldV1CoordZ.setEnabled(false);
    createNewVertexBaseCheckBox.setEnabled(false);
    createNewVertexBaseCheckBox.setSelected(false);
    existingV1RadioButton.setSelected(true);
    labelV1ID.setEnabled(true);
    fieldV1ID.setEnabled(true);
    getV1RadioButton.setSelected(false);
    getBasePointButton.setEnabled(false);

    newV2RadioButton.setSelected(false);
    labelV2CoordX.setEnabled(false);
    fieldV2CoordX.setEnabled(false);
    labelV2CoordY.setEnabled(false);
    fieldV2CoordY.setEnabled(false);
    labelV2CoordZ.setEnabled(false);
    fieldV2CoordZ.setEnabled(false);
    createNewVertexFinalCheckBox.setEnabled(false);
    createNewVertexFinalCheckBox.setSelected(false);
    existingV2RadioButton.setSelected(true);
    labelV2ID.setEnabled(true);
    fieldV2ID.setEnabled(true);
    getV2RadioButton.setSelected(false);
    getFinalPointButton.setEnabled(false);

  } // end of initComponents1

  // *****************************************************************************************************************************************
  // //

  /**
   * Initializes the components of the dialog if the model has not faces.
   * 
   * @author Nassrrlh, Jale Peterson.
   * @since 26/12/2011
   * 
   */
  public void initComponents2() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(298, 380);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgMoObTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);
    clearAll();

    // *****************************************************************************************************************************************
    // //

    // initializing all the variables
    panelVertices = new JPanel();
    verticesSelectButton = new JButton();
    panelEdges = new JPanel();
    edgesSelectButton = new JButton();
    panelVertex1 = new JPanel();
    existingV1RadioButton = new JRadioButton();
    labelV1ID = new JLabel();
    fieldV1ID = new DecimalField();
    newV1RadioButton = new JRadioButton();
    labelV1CoordX = new JLabel();
    fieldV1CoordX = new DecimalField();
    labelV1CoordY = new JLabel();
    fieldV1CoordY = new DecimalField();
    labelV1CoordZ = new JLabel();
    fieldV1CoordZ = new DecimalField();
    panelVertex2 = new JPanel();
    existingV2RadioButton = new JRadioButton();
    labelV2ID = new JLabel();
    fieldV2ID = new DecimalField();
    newV2RadioButton = new JRadioButton();
    labelV2CoordX = new JLabel();
    fieldV2CoordX = new DecimalField();
    labelV2CoordY = new JLabel();
    fieldV2CoordY = new DecimalField();
    labelV2CoordZ = new JLabel();
    fieldV2CoordZ = new DecimalField();

    verticesList = controller.getSelectedVerticesList();
    edgesList = controller.getSelectedEdgesList();

    verticesIdList = new ArrayList<String>();
    edgesIdList = new ArrayList<String>();

    alreadyMovedsVerticesIdList = new ArrayList<String>();
    alreadyMovedsEdgesIdList = new ArrayList<String>();

    // *****************************************************************************************************************************************
    // //

    // panel vertices to move
    panelVertices.setLayout(new GridLayout());
    panelVertices.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgMoObPanelV"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertices.setBounds(17, 5, 120, 111);
    getContentPane().add(panelVertices);

    // selected vertices list
    sizeV = verticesList.size();
    if (sizeV != 0) {
      selectedVerticesLabelList = new String[sizeV];
      for (int i = 0; i < sizeV; i++) {
        selectedVerticesLabelList[i] = verticesList.get(i).getId();
        verticesIdList.add(verticesList.get(i).getId());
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
    panelVertices.add(selectedVerticesScrollPane);

    // vertices select button
    verticesSelectButton.setText(bundle.getString("dlgSelect"));
    verticesSelectButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(verticesSelectButton);
    verticesSelectButton.setBounds(38, 120, 80, 25);
    verticesSelectButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        new SetSelectVertexCommand(intFrame).execute();

        verticesIdList = new ArrayList<String>();
        verticesList = controller.getSelectedVerticesList();
        int size = verticesList.size();
        selectedVerticesLabelList = new String[size];
        for (int i = 0; i < size; i++) {
          selectedVerticesLabelList[i] = verticesList.get(i).getId();
          verticesIdList.add(verticesList.get(i).getId());
        }
        selectedVerticesList = new JList<String>(selectedVerticesLabelList);
        selectedVerticesList.setBackground(new Color(0, 0, 0));
        selectedVerticesList.setForeground(new Color(0, 255, 0));
        selectedVerticesList.setFont(new Font("Arial", Font.PLAIN, 11));
        selectedVerticesScrollPane.setViewportView(selectedVerticesList);
        selectedVerticesScrollPane.repaint();
      }
    });

    // panel edges to move
    panelEdges.setLayout(new GridLayout());
    panelEdges.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgMoObPanelE"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelEdges.setBounds(160, 5, 120, 111);
    getContentPane().add(panelEdges);

    // selected edges list
    sizeE = edgesList.size();
    if (sizeE != 0) {
      selectedEdgesLabelList = new String[sizeE];
      for (int i = 0; i < sizeE; i++) {
        selectedEdgesLabelList[i] = edgesList.get(i).getId();
        edgesIdList.add(edgesList.get(i).getId());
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
    panelEdges.add(selectedEdgesScrollPane);

    // edges select button
    edgesSelectButton.setText(bundle.getString("dlgSelect"));
    edgesSelectButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(edgesSelectButton);
    edgesSelectButton.setBounds(182, 120, 80, 25);
    edgesSelectButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        new SetSelectEdgeCommand(intFrame).execute();

        edgesList = controller.getSelectedEdgesList();

        int size = edgesList.size();
        selectedEdgesLabelList = new String[size];
        for (int i = 0; i < size; i++) {
          selectedEdgesLabelList[i] = edgesList.get(i).getId();
          if (!verticesList.contains(edgesList.get(i).getVStart())) {
            verticesList.add(edgesList.get(i).getVStart());
            edgesIdList.add(edgesList.get(i).getId());
          }

          if (!verticesList.contains(edgesList.get(i).getVEnd())) {
            verticesList.add(edgesList.get(i).getVEnd());
          }
        }
        selectedEdgesList = new JList<String>(selectedEdgesLabelList);
        selectedEdgesList.setBackground(new Color(0, 0, 0));
        selectedEdgesList.setForeground(new Color(0, 255, 0));
        selectedEdgesList.setFont(new Font("Arial", Font.PLAIN, 11));
        selectedEdgesScrollPane.setViewportView(selectedEdgesList);
        selectedEdgesScrollPane.repaint();
      }
    });

    // *****************************************************************************************************************************************
    // //

    // panel vertex 1
    panelVertex1.setLayout(null);
    panelVertex1.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgCOPanelBase"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertex1.setBounds(5, 150, 143, 170);
    getContentPane().add(panelVertex1);

    // use existing vertex 1 radio button
    existingV1RadioButton.setText(bundle.getString("dlgCOExistingVertex"));
    existingV1RadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    existingV1RadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    existingV1RadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (existingV1RadioButton.isSelected()) {
          labelV1ID.setEnabled(true);
          fieldV1ID.setEnabled(true);
          newV1RadioButton.setSelected(false);
          labelV1CoordX.setEnabled(false);
          fieldV1CoordX.setEnabled(false);
          labelV1CoordY.setEnabled(false);
          fieldV1CoordY.setEnabled(false);
          labelV1CoordZ.setEnabled(false);
          fieldV1CoordZ.setEnabled(false);
        } else if (!newV1RadioButton.isSelected()) {
          existingV1RadioButton.setSelected(true);
        }
      }
    });
    existingV1RadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex1.add(existingV1RadioButton);
    existingV1RadioButton.setBounds(5, 15, 130, 20);

    // label vertex 1 ID
    labelV1ID.setText(bundle.getString("dlgVertexID"));
    labelV1ID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(labelV1ID);
    labelV1ID.setBounds(10, 38, 85, 25);

    // field vertex 1 ID
    fieldV1ID.setText("0");
    fieldV1ID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(fieldV1ID);
    fieldV1ID.setBounds(100, 38, 30, 25);

    // create new vertex 1 radio button
    newV1RadioButton.setText(bundle.getString("dlgCONonExistingVertex"));
    newV1RadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    newV1RadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    newV1RadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (newV1RadioButton.isSelected()) {
          existingV1RadioButton.setSelected(false);
          labelV1ID.setEnabled(false);
          fieldV1ID.setEnabled(false);
          labelV1CoordX.setEnabled(true);
          fieldV1CoordX.setEnabled(true);
          labelV1CoordY.setEnabled(true);
          fieldV1CoordY.setEnabled(true);
          labelV1CoordZ.setEnabled(true);
          fieldV1CoordZ.setEnabled(true);
        } else if (!existingV1RadioButton.isSelected()) {
          newV1RadioButton.setSelected(true);
        }
      }
    });
    newV1RadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex1.add(newV1RadioButton);
    newV1RadioButton.setBounds(5, 65, 135, 20);

    // label vertex 1 coordinate X
    labelV1CoordX.setText(bundle.getString("dlgCoordX2"));
    labelV1CoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(labelV1CoordX);
    labelV1CoordX.setBounds(10, 85, 65, 25);

    // field vertex 1 coordinate X
    fieldV1CoordX.setText("0.0");
    fieldV1CoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(fieldV1CoordX);
    fieldV1CoordX.setBounds(80, 85, 50, 25);

    // label vertex 1 coordinate Y
    labelV1CoordY.setText(bundle.getString("dlgCoordY2"));
    labelV1CoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(labelV1CoordY);
    labelV1CoordY.setBounds(10, 110, 65, 25);

    // field vertex 1 coordinate Y
    fieldV1CoordY.setText("0.0");
    fieldV1CoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(fieldV1CoordY);
    fieldV1CoordY.setBounds(80, 110, 50, 25);

    // label vertex 1 coordinate Z
    labelV1CoordZ.setText(bundle.getString("dlgCoordZ2"));
    labelV1CoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(labelV1CoordZ);
    labelV1CoordZ.setBounds(10, 135, 65, 25);

    // field vertex 1 coordinate Z
    fieldV1CoordZ.setText("0.0");
    fieldV1CoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(fieldV1CoordZ);
    fieldV1CoordZ.setBounds(80, 135, 50, 25);

    // *****************************************************************************************************************************************
    // //

    // panel vertex 2
    panelVertex2.setLayout(null);
    panelVertex2.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgCOPanelFinal"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertex2.setBounds(147, 150, 143, 170);
    getContentPane().add(panelVertex2);

    // use existing vertex 2 radio button
    existingV2RadioButton.setText(bundle.getString("dlgCOExistingVertex"));
    existingV2RadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    existingV2RadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    existingV2RadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (existingV2RadioButton.isSelected()) {
          labelV2ID.setEnabled(true);
          fieldV2ID.setEnabled(true);
          newV2RadioButton.setSelected(false);
          labelV2CoordX.setEnabled(false);
          fieldV2CoordX.setEnabled(false);
          labelV2CoordY.setEnabled(false);
          fieldV2CoordY.setEnabled(false);
          labelV2CoordZ.setEnabled(false);
          fieldV2CoordZ.setEnabled(false);
        } else if (!newV2RadioButton.isSelected()) {
          existingV2RadioButton.setSelected(true);
        }
      }
    });
    existingV2RadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex2.add(existingV2RadioButton);
    existingV2RadioButton.setBounds(5, 15, 130, 20);

    // label vertex 2 ID
    labelV2ID.setText(bundle.getString("dlgVertexID"));
    labelV2ID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(labelV2ID);
    labelV2ID.setBounds(10, 38, 85, 25);

    // field vertex 2 ID
    fieldV2ID.setText("0");
    fieldV2ID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(fieldV2ID);
    fieldV2ID.setBounds(100, 38, 30, 25);

    // create new vertex 2 radio button
    newV2RadioButton.setText(bundle.getString("dlgCONonExistingVertex"));
    newV2RadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    newV2RadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    newV2RadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (newV2RadioButton.isSelected()) {
          existingV2RadioButton.setSelected(false);
          labelV2ID.setEnabled(false);
          fieldV2ID.setEnabled(false);
          labelV2CoordX.setEnabled(true);
          fieldV2CoordX.setEnabled(true);
          labelV2CoordY.setEnabled(true);
          fieldV2CoordY.setEnabled(true);
          labelV2CoordZ.setEnabled(true);
          fieldV2CoordZ.setEnabled(true);
        } else if (!existingV2RadioButton.isSelected()) {
          newV2RadioButton.setSelected(true);
        }
      }
    });
    newV2RadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex2.add(newV2RadioButton);
    newV2RadioButton.setBounds(5, 65, 135, 20);

    // label vertex 2 coordinate X
    labelV2CoordX.setText(bundle.getString("dlgCoordX2"));
    labelV2CoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(labelV2CoordX);
    labelV2CoordX.setBounds(10, 85, 65, 25);

    // field vertex 2 coordinate X
    fieldV2CoordX.setText("0.0");
    fieldV2CoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(fieldV2CoordX);
    fieldV2CoordX.setBounds(80, 85, 50, 25);

    // label vertex 2 coordinate Y
    labelV2CoordY.setText(bundle.getString("dlgCoordY2"));
    labelV2CoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(labelV2CoordY);
    labelV2CoordY.setBounds(10, 110, 65, 25);

    // field vertex 2 coordinate Y
    fieldV2CoordY.setText("0.0");
    fieldV2CoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(fieldV2CoordY);
    fieldV2CoordY.setBounds(80, 110, 50, 25);

    // label vertex 2 coordinate Z
    labelV2CoordZ.setText(bundle.getString("dlgCoordZ2"));
    labelV2CoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(labelV2CoordZ);
    labelV2CoordZ.setBounds(10, 135, 65, 25);

    // field vertex 2 coordinate Z
    fieldV2CoordZ.setText("0.0");
    fieldV2CoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(fieldV2CoordZ);
    fieldV2CoordZ.setBounds(80, 135, 50, 25);

    // *****************************************************************************************************************************************
    // //

    // ok button
    okButton = new JButton();
    okButton.setText("OK");
    okButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(okButton);
    okButton.setBounds(38, 323, 80, 25);
    okButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        boolean aux1 = false;
        boolean aux2 = false;
        double x1, y1, z1, x2, y2, z2;
        x1 = 0;
        x2 = 0;
        y1 = 0;
        y2 = 0;
        z1 = 0;
        z2 = 0;
        try {
          if (existingV1RadioButton.isSelected()) {
            v1ID = fieldV1ID.getText().trim();
            v1 = dataStructure.getVertex(v1ID);
            x1 = v1.getCoords().getX();
            y1 = v1.getCoords().getY();
            z1 = v1.getCoords().getZ();
          }
          if (existingV2RadioButton.isSelected()) {
            v2ID = fieldV2ID.getText().trim();
            v2 = dataStructure.getVertex(v2ID);
            x2 = v2.getCoords().getX();
            y2 = v2.getCoords().getY();
            z2 = v2.getCoords().getZ();
          }
          aux1 = true;
        } catch (NumberFormatException nfe) {
          aux1 = false;
          x1 = 0;
          x2 = 0;
          y1 = 0;
          y2 = 0;
          z1 = 0;
          z2 = 0;
        } catch (NullPointerException npe) {
          aux1 = false;
          x1 = 0;
          x2 = 0;
          y1 = 0;
          y2 = 0;
          z1 = 0;
          z2 = 0;
        }

        try {
          if (newV1RadioButton.isSelected()) {
            x1 = Double.parseDouble(fieldV1CoordX.getText());
            y1 = Double.parseDouble(fieldV1CoordY.getText());
            z1 = Double.parseDouble(fieldV1CoordZ.getText());
          }
          if (newV2RadioButton.isSelected()) {
            x2 = Double.parseDouble(fieldV2CoordX.getText());
            y2 = Double.parseDouble(fieldV2CoordY.getText());
            z2 = Double.parseDouble(fieldV2CoordZ.getText());
          }
          aux2 = true;
        } catch (NumberFormatException nfe) {
          aux2 = false;
          x1 = 0;
          x2 = 0;
          y1 = 0;
          y2 = 0;
          z1 = 0;
          z2 = 0;
        } catch (NullPointerException npe) {
          aux2 = false;
          x1 = 0;
          x2 = 0;
          y1 = 0;
          y2 = 0;
          z1 = 0;
          z2 = 0;
        }

        if (aux1 & aux2) {
          if (!((x1 == x2) & (y1 == y2) & (z1 == z2))) {
            if ((edgesIdList.size() != 0) || (verticesIdList.size() != 0)) {
              deltaX = x2 - x1;
              deltaY = y2 - y1;
              deltaZ = z2 - z1;

              for (int i = 0; i < verticesIdList.size(); i++) {
                if (dataStructure.verifyEdge(verticesIdList.get(i))) {
                  ArrayList<String> aux = dataStructure.getEdgesByVertexId(verticesIdList.get(i));
                  for (int j = 0; j < aux.size(); j++) {
                    Edge edgeAux = dataStructure.getEdge(aux.get(j));
                    if (edgeAux.getShapeCurve() instanceof Arc) {
                      if (!edgesIdList.contains(edgeAux.getId())) {
                        edgesIdList.add(edgeAux.getId());
                      }
                    } else if (edgeAux.getShapeCurve() instanceof Circle) {
                      if (!edgesIdList.contains(edgeAux.getId())) {
                        edgesIdList.add(edgeAux.getId());
                      }
                    } else {
                      moveVertexId(verticesIdList.get(i));
                    }
                  }
                } else {
                  moveVertexId(verticesIdList.get(i));
                }
              }
              for (int i = 0; i < edgesIdList.size(); i++) {
                moveEdgeId(edgesIdList.get(i));
              }

              selectedVerticesLabelList = new String[1];
              selectedVerticesLabelList[0] = bundle.getString("dlgNull");
              selectedVerticesList = new JList<String>(selectedVerticesLabelList);
              selectedVerticesList.setBackground(new Color(0, 0, 0));
              selectedVerticesList.setForeground(new Color(0, 255, 0));
              selectedVerticesList.setFont(new Font("Arial", Font.PLAIN, 11));
              selectedVerticesScrollPane.setViewportView(selectedVerticesList);
              selectedVerticesScrollPane.repaint();

              selectedEdgesLabelList = new String[1];
              selectedEdgesLabelList[0] = bundle.getString("dlgNull");
              selectedEdgesList = new JList<String>(selectedEdgesLabelList);
              selectedEdgesList.setBackground(new Color(0, 0, 0));
              selectedEdgesList.setForeground(new Color(0, 255, 0));
              selectedEdgesList.setFont(new Font("Arial", Font.PLAIN, 11));
              selectedEdgesScrollPane.setViewportView(selectedEdgesList);
              selectedEdgesScrollPane.repaint();

              da.recompose();
              da.display();

              controller.deSelectAll();
              clearAll();
              repaintAll();
            } else {
              JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgMoObError4"),
                  bundle.getString("dlgMoObError"), 2);
            }
          } else {
            JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgMoObError3"), bundle.getString("dlgMoObError"),
                2);
          }
        } else {
          JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgMoObError1") + bundle.getString("dlgMoObError2"),
              bundle.getString("dlgMoObError"), 2);
        }
      }
    });

    // close button
    closeButton = new JButton();
    closeButton.setText(bundle.getString("dlgClose"));
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(closeButton);
    closeButton.setBounds(182, 323, 80, 25);
    closeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        clearAll();
        close();
      }
    });

    // *****************************************************************************************************************************************
    // //

    // initial selection on "existing vertices"
    labelV1CoordX.setEnabled(false);
    fieldV1CoordX.setEnabled(false);
    labelV1CoordY.setEnabled(false);
    fieldV1CoordY.setEnabled(false);
    labelV1CoordZ.setEnabled(false);
    fieldV1CoordZ.setEnabled(false);
    existingV1RadioButton.setSelected(true);
    labelV1ID.setEnabled(true);
    fieldV1ID.setEnabled(true);

    newV2RadioButton.setSelected(false);
    labelV2CoordX.setEnabled(false);
    fieldV2CoordX.setEnabled(false);
    labelV2CoordY.setEnabled(false);
    fieldV2CoordY.setEnabled(false);
    labelV2CoordZ.setEnabled(false);
    fieldV2CoordZ.setEnabled(false);
    existingV2RadioButton.setSelected(true);
    labelV2ID.setEnabled(true);
    fieldV2ID.setEnabled(true);

  } // end of initComponents2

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
   * This method moves the selected vertex.
   * 
   * @param v the vertex to move
   * @return the vertex moved
   */
  private Vertex moveVertex(Vertex v) {
    IPoint3d coord = v.getCoords();

    double x = coord.getX() + deltaX;
    double y = coord.getY() + deltaY;
    double z = coord.getZ() + deltaZ;

    IPoint3d coords = new IPoint3d(x, y, z);

    v.setCoords(coords);

    return v;
  }

  /**
   * This method moves the vertex by the ID.
   * 
   * @author Nassrrlh, Jale Peterson.
   * @since 26/12/2011
   * @param id the ID of the vertex to move
   * @return the vertex moved
   */
  private Vertex moveVertexId(String id) {
    Vertex v = dataStructure.getVertex(id);
    if (!alreadyMovedsVerticesIdList.contains(id)) {
      alreadyMovedsVerticesIdList.add(id);

      IPoint3d coord = v.getCoords();

      double x = coord.getX() + deltaX;
      double y = coord.getY() + deltaY;
      double z = coord.getZ() + deltaZ;

      IPoint3d coords = new IPoint3d(x, y, z);

      v.setCoords(coords);

      if (dataStructure.verifyEdge(id)) {
        ArrayList<String> aux = dataStructure.getEdgesByVertexId(dataStructure.getVertex(id).getId());
        for (int i = 0; i < aux.size(); i++) {
          Edge edgeAux = dataStructure.getEdge(aux.get(i));
          if (edgeAux.getShapeCurve() instanceof Arc) {
            if (!edgesIdList.contains(edgeAux.getId())) {
              moveEdgeId(edgeAux.getId());
              edgesIdList.add(edgeAux.getId());
            }
          } else if (edgeAux.getShapeCurve() instanceof Circle) {
            if (!edgesIdList.contains(edgeAux.getId())) {
              moveEdgeId(edgeAux.getId());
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
    }

    return v;
  }

  /**
   * This method moves the selected edge.
   * 
   * @param e the edge to move
   */
  private void moveEdge(Edge e) {
    Curve curve = e.getShapeCurve();

    if (curve instanceof Circle) {
      // move the center point
      Vertex center = this.moveVertex(dataStructure.getVertex(((Circle) e.getShapeCurve()).getCenter()));
      verticesList.remove((Vertex) center);
      ((Circle) e.getShapeCurve()).setCenter(center.getCoords());
      // move the start point
      Vertex start = this.moveVertex(dataStructure.getVertex(((Circle) e.getShapeCurve()).getPStart()));
      verticesList.remove((Vertex) start);
      ((Circle) e.getShapeCurve()).setPStart(start.getCoords());
      // redo the circle
      ((Circle) e.getShapeCurve()).makeAuxiliarPoints();
    } else if (curve instanceof Arc) {
      // move the center point
      Vertex center = this.moveVertex(dataStructure.getVertex(((Arc) e.getShapeCurve()).getCenter()));
      verticesList.remove((Vertex) center);
      ((Arc) e.getShapeCurve()).setCenter(center.getCoords());
      // move the start point
      Vertex start = this.moveVertex(dataStructure.getVertex(((Arc) e.getShapeCurve()).getStart()));
      verticesList.remove((Vertex) start);
      ((Arc) e.getShapeCurve()).setStart(start.getCoords());
      // move the end point
      Vertex end = this.moveVertex(dataStructure.getVertex(((Arc) e.getShapeCurve()).getEnd()));
      verticesList.remove((Vertex) end);
      ((Arc) e.getShapeCurve()).setEnd(end.getCoords());
      // redo the arc
      ((Arc) e.getShapeCurve()).makeAuxiliarPoints();
    } else if (curve instanceof QuadraticCurve) {
      // move the control point
      Vertex control = this.moveVertex(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getControlPoint()));
      verticesList.remove((Vertex) control);
      ((QuadraticCurve) e.getShapeCurve()).setControlPoint((control.getCoords()));
      // move the start point
      Vertex start = this.moveVertex(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getPIni()));
      verticesList.remove((Vertex) start);
      ((QuadraticCurve) e.getShapeCurve()).setPIni(start.getCoords());
      // move the end point
      Vertex end = this.moveVertex(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getPEnd()));
      verticesList.remove((Vertex) end);
      ((QuadraticCurve) e.getShapeCurve()).setPEnd(end.getCoords());
      // redo the quadratic curve
      ((QuadraticCurve) e.getShapeCurve()).discrete();
    } else if (curve instanceof CubicCurve) {
      // move the control point 1
      Vertex control = this.moveVertex(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getControlPoint1()));
      verticesList.remove((Vertex) control);
      ((CubicCurve) e.getShapeCurve()).setCtrl1(control.getCoords());
      // move the control point 2
      Vertex control2 = this.moveVertex(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getControlPoint2()));
      verticesList.remove((Vertex) control2);
      ((CubicCurve) e.getShapeCurve()).setCtrl2(control2.getCoords());
      // move the start point
      Vertex start = this.moveVertex(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getPIni()));
      verticesList.remove((Vertex) start);
      ((CubicCurve) e.getShapeCurve()).setPIni(start.getCoords());
      // move the end point
      Vertex end = this.moveVertex(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getPEnd()));
      verticesList.remove((Vertex) end);
      ((CubicCurve) e.getShapeCurve()).setPEnd(end.getCoords());
      // redo the cubic curve
      ((CubicCurve) e.getShapeCurve()).discrete();
    } else if (curve == null) {

      // move the start point
      if (verticesList.contains(e.getVStart())) {
        Vertex start = this.moveVertex(e.getVStart());
        verticesList.remove((Vertex) start);
        e.setVStart(start);
      }
      // move the end point
      if (verticesList.contains(e.getVEnd())) {
        Vertex end = this.moveVertex(e.getVEnd());
        verticesList.remove((Vertex) end);
        e.setVEnd(end);
      }
    }
  }

  /**
   * This method moves the selected edge by the id.
   * 
   * @author Nassrrlh, Jale Peterson.
   * @since 26/12/2011
   * @param id the id of the edge
   */
  private void moveEdgeId(String id) {
    if (!alreadyMovedsEdgesIdList.contains(id)) {
      alreadyMovedsEdgesIdList.add(id);

      Edge e = dataStructure.getEdge(id);
      Curve curve = e.getShapeCurve();

      if (curve instanceof Circle) {
        // move the center point
        Vertex center = this.moveVertexId(e.getCenter().getId());
        ((Circle) e.getShapeCurve()).setCenter(center.getCoords());
        // move the start point
        Vertex start = this.moveVertexId(e.getVStart().getId());
        ((Circle) e.getShapeCurve()).setPStart(start.getCoords());
        // redo the circle
        ((Circle) e.getShapeCurve()).makeAuxiliarPoints();
      } else if (curve instanceof Arc) {
        // move the center point
        Vertex center = this.moveVertexId(e.getCenter().getId());
        ((Arc) e.getShapeCurve()).setCenter(center.getCoords());
        // move the start point
        Vertex start = this.moveVertexId(e.getVStart().getId());
        ((Arc) e.getShapeCurve()).setStart(start.getCoords());
        // move the end point
        Vertex end = this.moveVertexId(e.getVEnd().getId());
        ((Arc) e.getShapeCurve()).setEnd(end.getCoords());
        // redo the arc
        IPoint3d aux = new IPoint3d(center.getCoords().getX() + 15.0, center.getCoords().getY(),
            center.getCoords().getZ());
        ((Arc) e.getShapeCurve()).setAuxiliarPoint(aux);
        ((Arc) e.getShapeCurve()).makeAuxiliarPoints();
      } else if (curve instanceof QuadraticCurve) {
        // move the control point
        Vertex control = this.moveVertexId(e.getControl1().getId());
        ((QuadraticCurve) e.getShapeCurve()).setControlPoint((control.getCoords()));
        // move the start point
        Vertex start = this.moveVertexId(e.getVStart().getId());
        ((QuadraticCurve) e.getShapeCurve()).setPIni(start.getCoords());
        // move the end point
        Vertex end = this.moveVertexId(e.getVEnd().getId());
        ((QuadraticCurve) e.getShapeCurve()).setPEnd(end.getCoords());
        // redo the quadratic curve
        ((QuadraticCurve) e.getShapeCurve()).discrete();
      } else if (curve instanceof CubicCurve) {
        // move the control point 1
        Vertex control = this.moveVertexId(e.getControl1().getId());
        ((CubicCurve) e.getShapeCurve()).setCtrl1(control.getCoords());
        // move the control point 2
        Vertex control2 = this.moveVertexId(e.getControl2().getId());
        ((CubicCurve) e.getShapeCurve()).setCtrl2(control2.getCoords());
        // move the start point
        Vertex start = this.moveVertexId(e.getVStart().getId());
        ((CubicCurve) e.getShapeCurve()).setPIni(start.getCoords());
        // move the end point
        Vertex end = this.moveVertexId(e.getVEnd().getId());
        ((CubicCurve) e.getShapeCurve()).setPEnd(end.getCoords());
        // redo the cubic curve
        ((CubicCurve) e.getShapeCurve()).discrete();
      } else if (curve == null) {
        // move the start point
        Vertex start = this.moveVertexId(e.getVStart().getId());
        e.setVStart(start);
        // move the end point
        Vertex end = this.moveVertexId(e.getVEnd().getId());
        e.setVEnd(end);
      }
    }
  }

  /**
   * Clears and repaints all fields.
   */
  private void repaintAll() {
    fieldV1CoordX.setText("0.0");
    fieldV1CoordY.setText("0.0");
    fieldV1CoordZ.setText("0.0");
    fieldV1ID.setText("0");
    fieldV2CoordX.setText("0.0");
    fieldV2CoordY.setText("0.0");
    fieldV2CoordZ.setText("0.0");
    fieldV2ID.setText("0");

    fieldV1CoordX.repaint();
    fieldV1CoordY.repaint();
    fieldV1CoordZ.repaint();
    fieldV1ID.repaint();
    fieldV2CoordX.repaint();
    fieldV2CoordY.repaint();
    fieldV2CoordZ.repaint();
    fieldV2ID.repaint();
  }

  /**
   * Clears the initial variables.
   */
  private void clearAll() {
    v1Coords = null;
    v2Coords = null;
    v1 = null;
    v2 = null;
    verticesList = new ArrayList<Vertex>();
    edgesList = new ArrayList<Edge>();
    facesList = new ArrayList<Face>();

    alreadyMovedsEdgesIdList = new ArrayList<String>();
    alreadyMovedsVerticesIdList = new ArrayList<String>();
    verticesIdList = new ArrayList<String>();
    edgesIdList = new ArrayList<String>();
  }

} // end
