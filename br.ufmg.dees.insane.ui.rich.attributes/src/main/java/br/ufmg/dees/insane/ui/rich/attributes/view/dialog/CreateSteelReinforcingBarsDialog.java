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

package br.ufmg.dees.insane.ui.rich.attributes.view.dialog;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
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

import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.view.jogl.ViewState;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructVertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.InitHeds;
import br.ufmg.dees.insane.model.femmodel.shape.L2;
import br.ufmg.dees.insane.model.femmodel.shape.NcsTriangular;
import br.ufmg.dees.insane.model.femmodel.shape.NcsUnidimensional;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.parser.combinations.PlaneStaticAnalysis;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A dialog to input a line. <br>
 * 
 * @author Pamela Nogueira and Leandro Lopes and Roque Pitangueira
 * @since 21 July 2017
 */
public class CreateSteelReinforcingBarsDialog extends JDialog implements ActionListener {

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
  private JLabel labelEdge;

  // fields
  private DecimalField fieldV1ID;
  private DecimalField fieldV1CoordX;
  private DecimalField fieldV1CoordY;
  private DecimalField fieldV1CoordZ;
  private DecimalField fieldV2ID;
  private DecimalField fieldV2CoordX;
  private DecimalField fieldV2CoordY;
  private DecimalField fieldV2CoordZ;
  private DecimalField fieldEdge;

  // buttons
  private JButton okButton;
  private JButton closeButton;
  
  //radio buttons
  //private JRadioButton existingVRadioButton;
  private JRadioButton existingV1RadioButton;
  private JRadioButton newV1RadioButton;
  private JRadioButton existingV2RadioButton;
  private JRadioButton newV2RadioButton;
  private JRadioButton existingEdgeRadioButton;

  // panels
  //private JPanel panelVertex;
  private JPanel panelVertex1;
  private JPanel panelVertex2;
  private JPanel panelEdge;

  private InternalInterface intFrame;
  private HalfEdgeDataStructure dataStructureBars;
  private HalfEdgeDataStructure dataStructureModel;
  private DrawingArea da;
  private ResourceBundle bundle;

  private String v1ID;
  private IPoint3d v1Coords;
  private Vertex v1;
  private String v2ID;
  private IPoint3d v2Coords;
  private Vertex v2;
  private double x1, y1, z1, x2, y2, z2;
  private String edgeID;
  private ViewState state;
  private Edge edge;
  private HalfEdge rightHalfEdge;
  private HalfEdge leftHalfEdge;
  private Vertex initialVertexEdge;
  private Vertex finalVertexEdge;
  private LinkedList<Vertex> internalRightVertexEdge;
  private LinkedList<Vertex> internalLeftVertexEdge;
  private IPoint3d vStartCoordsEdge;
  private IPoint3d vEndCoordsEdge;
  private double xStartEdge, yStartEdge, zStartEdge, xEndEdge, yEndEdge, zEndEdge;
  
  private NcsUnidimensional lineShape;
  private NcsUnidimensional lineAux = new L2();

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public CreateSteelReinforcingBarsDialog(InternalInterface parent, boolean modal) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    this.state = ((IView) this.intFrame.getView()).getViewState();
    this.dataStructureModel = ((Controller) ((IView) intFrame.getView()).getController()).getModel();
    this.dataStructureBars = ((PlaneStaticAnalysis) intFrame.getCombinable()).getBarsDataStructure();
    ((IView) this.intFrame.getView()).getViewState();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJogl",intFrame.getOwner().getLocale());
    initComponents();
  }

  // ****************************************************************************

  /**
   * Initializes the components of the dialog.
   * 
   */
  public void initComponents() {
    Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(305, 320);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle("Create Steel Reinforcing Bars");
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // panel vertex 1
    panelVertex1 = new JPanel();
    panelVertex1.setLayout(null);
    panelVertex1.setBounds(5, 5, 140, 170);
    panelVertex1.setBorder(BorderFactory.createTitledBorder(null, "Vertex 1",
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    getContentPane().add(panelVertex1);

    // label vertex 1 ID
    labelV1ID = new JLabel();
    labelV1ID.setText(bundle.getString("dlgVertexID"));
    labelV1ID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(labelV1ID);
    labelV1ID.setBounds(10, 38, 85, 25);

    // field vertex 1 ID
    fieldV1ID = new DecimalField();
    fieldV1ID.setText("0");
    fieldV1ID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(fieldV1ID);
    fieldV1ID.setBounds(100, 38, 30, 25);
    fieldV1ID.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldV1ID.setSelectionStart(0);
        fieldV1ID.setSelectionEnd(fieldV1ID.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub
      }

    });
    
    // label vertex 1 coordinate X
    labelV1CoordX = new JLabel();
    labelV1CoordX.setText(bundle.getString("dlgCoordX2"));
    labelV1CoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(labelV1CoordX);
    labelV1CoordX.setBounds(10, 85, 65, 25);

    // field vertex 1 coordinate X
    fieldV1CoordX = new DecimalField();
    fieldV1CoordX.setText("0.0");
    fieldV1CoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(fieldV1CoordX);
    fieldV1CoordX.setBounds(80, 85, 50, 25);
    fieldV1CoordX.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldV1CoordX.setSelectionStart(0);
        fieldV1CoordX.setSelectionEnd(fieldV1CoordX.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });
    
    // label vertex 1 coordinate Y
    labelV1CoordY = new JLabel();
    labelV1CoordY.setText(bundle.getString("dlgCoordY2"));
    labelV1CoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(labelV1CoordY);
    labelV1CoordY.setBounds(10, 110, 65, 25);

    // field vertex 1 coordinate Y
    fieldV1CoordY = new DecimalField();
    fieldV1CoordY.setText("0.0");
    fieldV1CoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(fieldV1CoordY);
    fieldV1CoordY.setBounds(80, 110, 50, 25);
    fieldV1CoordY.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldV1CoordY.setSelectionStart(0);
        fieldV1CoordY.setSelectionEnd(fieldV1CoordY.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });

    // label vertex 1 coordinate Z
    labelV1CoordZ = new JLabel();
    labelV1CoordZ.setText(bundle.getString("dlgCoordZ2"));
    labelV1CoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(labelV1CoordZ);
    labelV1CoordZ.setBounds(10, 135, 65, 25);

    // field vertex 1 coordinate Z
    fieldV1CoordZ = new DecimalField();
    fieldV1CoordZ.setText("0.0");
    if (state.isZLocked()) {
      fieldV1CoordZ.setText("" + state.getZ());
    }
    fieldV1CoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(fieldV1CoordZ);
    fieldV1CoordZ.setBounds(80, 135, 50, 25);
    fieldV1CoordZ.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldV1CoordZ.setSelectionStart(0);
        fieldV1CoordZ.setSelectionEnd(fieldV1CoordZ.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });

    // panel vertex 2
    panelVertex2 = new JPanel();
    panelVertex2.setLayout(null);
    panelVertex2.setBorder(BorderFactory.createTitledBorder(null, "Vertex 2",
            TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertex2.setBounds(150, 5, 140, 170);
    getContentPane().add(panelVertex2);

    // label vertex 2 ID
    labelV2ID = new JLabel();
    labelV2ID.setText(bundle.getString("dlgVertexID"));
    labelV2ID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(labelV2ID);
    labelV2ID.setBounds(10, 38, 85, 25);

    // field vertex 2 ID
    fieldV2ID = new DecimalField();
    fieldV2ID.setText("0");
    fieldV2ID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(fieldV2ID);
    fieldV2ID.setBounds(100, 38, 30, 25);
    fieldV2ID.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldV2ID.setSelectionStart(0);
        fieldV2ID.setSelectionEnd(fieldV2ID.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });
    
    
    // label vertex 2 coordinate X
    labelV2CoordX = new JLabel();
    labelV2CoordX.setText(bundle.getString("dlgCoordX2"));
    labelV2CoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(labelV2CoordX);
    labelV2CoordX.setBounds(10, 85, 65, 25);

    // field vertex 2 coordinate X
    fieldV2CoordX = new DecimalField();
    fieldV2CoordX.setText("0.0");
    fieldV2CoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(fieldV2CoordX);
    fieldV2CoordX.setBounds(80, 85, 50, 25);
    fieldV2CoordX.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldV2CoordX.setSelectionStart(0);
        fieldV2CoordX.setSelectionEnd(fieldV2CoordX.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });
    
    // label vertex 2 coordinate Y
    labelV2CoordY = new JLabel();
    labelV2CoordY.setText(bundle.getString("dlgCoordY2"));
    labelV2CoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(labelV2CoordY);
    labelV2CoordY.setBounds(10, 110, 65, 25);

    // field vertex 2 coordinate Y
    fieldV2CoordY = new DecimalField();
    fieldV2CoordY.setText("0.0");
    fieldV2CoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(fieldV2CoordY);
    fieldV2CoordY.setBounds(80, 110, 50, 25);
    fieldV2CoordY.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldV2CoordY.setSelectionStart(0);
        fieldV2CoordY.setSelectionEnd(fieldV2CoordY.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });

    // label vertex 2 coordinate Z
    labelV2CoordZ = new JLabel();
    labelV2CoordZ.setText(bundle.getString("dlgCoordZ2"));
    labelV2CoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(labelV2CoordZ);
    labelV2CoordZ.setBounds(10, 135, 65, 25);

    // field vertex 2 coordinate Z
    fieldV2CoordZ = new DecimalField();
    fieldV2CoordZ.setText("0.0");
    if (state.isZLocked()) {
      fieldV2CoordZ.setText("" + state.getZ());
    }
    fieldV2CoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(fieldV2CoordZ);
    fieldV2CoordZ.setBounds(80, 135, 50, 25);
    fieldV2CoordZ.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldV2CoordZ.setSelectionStart(0);
        fieldV2CoordZ.setSelectionEnd(fieldV2CoordZ.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });

    // panel edge
    panelEdge = new JPanel();
    panelEdge.setLayout(null);
    panelEdge.setBorder(BorderFactory.createTitledBorder(null, "Edge", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelEdge.setBounds(5, 180, 290, 80);
    getContentPane().add(panelEdge);
    
    // label edge
    labelEdge = new JLabel();
    labelEdge.setText("Edge ID");
    labelEdge.setFont(new Font("Arial", Font.PLAIN, 11));
    panelEdge.add(labelEdge);
    labelEdge.setBounds(10, 43, 85, 25);
    
    // field edge
    fieldEdge = new DecimalField();
    fieldEdge.setText("0");
    fieldEdge.setFont(new Font("Arial", Font.PLAIN, 11));
    panelEdge.add(fieldEdge);
    fieldEdge.setBounds(100, 43, 30, 25);
    fieldEdge.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldEdge.setSelectionStart(0);
        fieldEdge.setSelectionEnd(fieldEdge.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub
      }

    });
    
    // create reinforcement bars based in two existing vertex
    /*existingVRadioButton = new JRadioButton();
    existingVRadioButton.setText("Create bar based in two existing vertex:");
    existingVRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    existingVRadioButton.setBorder(BorderFactory.createEmptyBorder());
    existingVRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex.add(existingVRadioButton);
    existingVRadioButton.setBounds(5, 15, 280, 20);
    existingVRadioButton.setSelected(true);
    fieldEdge.setEnabled(false);
    labelEdge.setEnabled(false);
    existingVRadioButton.addActionListener(new ActionListener() {
      
      public void actionPerformed(ActionEvent e) {
        if (existingVRadioButton.isSelected()) {
          existingEdgeRadioButton.setSelected(false);
          fieldV1ID.setEnabled(true);
          fieldV2ID.setEnabled(true);
          fieldEdge.setEnabled(false);
          labelV1ID.setEnabled(true);
          labelV2ID.setEnabled(true);
          labelEdge.setEnabled(false);
        } else if (!existingEdgeRadioButton.isSelected()) {
          existingEdgeRadioButton.setSelected(true);
        }
      }
    });*/
    
    // create reinforcement bars based in one existing edge
    existingEdgeRadioButton = new JRadioButton();
    existingEdgeRadioButton.setText("Create bar based in one existing edge:");
    existingEdgeRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    existingEdgeRadioButton.setBorder(BorderFactory.createEmptyBorder());
    existingEdgeRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelEdge.add(existingEdgeRadioButton);
    existingEdgeRadioButton.setBounds(5, 15, 280, 20); 
    existingEdgeRadioButton.addActionListener(new ActionListener() {
      
      public void actionPerformed(ActionEvent e) {
        if (existingEdgeRadioButton.isSelected()) {
          existingV1RadioButton.setSelected(false);
          existingV2RadioButton.setSelected(false);
          fieldV1ID.setEnabled(false);
          fieldV2ID.setEnabled(false);
          fieldEdge.setEnabled(true);
          fieldV1CoordX.setEnabled(false);
          fieldV1CoordY.setEnabled(false);
          fieldV1CoordZ.setEnabled(false);
          fieldV2CoordX.setEnabled(false);
          fieldV2CoordY.setEnabled(false);
          fieldV2CoordZ.setEnabled(false);
          labelV1ID.setEnabled(false);
          labelV2ID.setEnabled(false);
          labelEdge.setEnabled(true);
          labelV1CoordX.setEnabled(false);
          labelV1CoordY.setEnabled(false);
          labelV1CoordZ.setEnabled(false);
          labelV2CoordX.setEnabled(false);
          labelV2CoordY.setEnabled(false);
          labelV2CoordZ.setEnabled(false);
          newV1RadioButton.setSelected(false);
          newV2RadioButton.setSelected(false);
        } else if (!existingEdgeRadioButton.isSelected()) {
          existingV1RadioButton.setSelected(true);
          existingV2RadioButton.setSelected(true);
        }
      }
    });
    
    
    // use existing vertex 1 radio button
    existingV1RadioButton = new JRadioButton();
    existingV1RadioButton.setText(bundle.getString("dlgExisting2"));
    existingV1RadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    existingV1RadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    existingV1RadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (existingV1RadioButton.isSelected()) {
          newV1RadioButton.setSelected(false);
          existingEdgeRadioButton.setSelected(false);
          labelV1CoordX.setEnabled(false);
          fieldV1CoordX.setEnabled(false);
          labelV1CoordY.setEnabled(false);
          fieldV1CoordY.setEnabled(false);
          labelV1CoordZ.setEnabled(false);
          fieldV1CoordZ.setEnabled(false);
          labelV1ID.setEnabled(true);
          fieldV1ID.setEnabled(true);
          fieldEdge.setEnabled(false);
          labelEdge.setEnabled(false);
        } else if (!newV1RadioButton.isSelected()) {
          existingV1RadioButton.setSelected(true);
        }
      }
    });
    existingV1RadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex1.add(existingV1RadioButton);
    existingV1RadioButton.setBounds(5, 15, 130, 20);

    // create new vertex 1 radio button
    newV1RadioButton = new JRadioButton();
    newV1RadioButton.setText(bundle.getString("dlgCreateNew"));
    newV1RadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    newV1RadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    newV1RadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (newV1RadioButton.isSelected()) {
          existingV1RadioButton.setSelected(false);
          existingEdgeRadioButton.setSelected(false);
          labelV1ID.setEnabled(false);
          fieldV1ID.setEnabled(false);
          labelV1CoordX.setEnabled(true);
          fieldV1CoordX.setEnabled(true);
          labelV1CoordY.setEnabled(true);
          fieldV1CoordY.setEnabled(true);
          labelV1CoordZ.setEnabled(true);
          fieldV1CoordZ.setEnabled(true);
          fieldEdge.setEnabled(false);
          labelEdge.setEnabled(false);
        } else if (!existingV1RadioButton.isSelected()) {
          newV1RadioButton.setSelected(true);
        }
      }
    });
    newV1RadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex1.add(newV1RadioButton);
    newV1RadioButton.setBounds(5, 65, 130, 20);

    // use existing vertex 2 radio button
    existingV2RadioButton = new JRadioButton();
    existingV2RadioButton.setText(bundle.getString("dlgExisting2"));
    existingV2RadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    existingV2RadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    existingV2RadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (existingV2RadioButton.isSelected()) {
          newV2RadioButton.setSelected(false);
          existingEdgeRadioButton.setSelected(false);
          labelV2CoordX.setEnabled(false);
          fieldV2CoordX.setEnabled(false);
          labelV2CoordY.setEnabled(false);
          fieldV2CoordY.setEnabled(false);
          labelV2CoordZ.setEnabled(false);
          fieldV2CoordZ.setEnabled(false);
          labelV2ID.setEnabled(true);
          fieldV2ID.setEnabled(true);
          fieldEdge.setEnabled(false);
          labelEdge.setEnabled(false);
        } else if (!newV2RadioButton.isSelected()) {
          existingV2RadioButton.setSelected(true);
        }
      }
    });
    existingV2RadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex2.add(existingV2RadioButton);
    existingV2RadioButton.setBounds(5, 15, 130, 20);

    // create new vertex 2 radio button
    newV2RadioButton = new JRadioButton();
    newV2RadioButton.setText(bundle.getString("dlgCreateNew"));
    newV2RadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    newV2RadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    newV2RadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (newV2RadioButton.isSelected()) {
          existingV2RadioButton.setSelected(false);
          existingEdgeRadioButton.setSelected(false);
          labelV2ID.setEnabled(false);
          fieldV2ID.setEnabled(false);
          labelV2CoordX.setEnabled(true);
          fieldV2CoordX.setEnabled(true);
          labelV2CoordY.setEnabled(true);
          fieldV2CoordY.setEnabled(true);
          labelV2CoordZ.setEnabled(true);
          fieldV2CoordZ.setEnabled(true);
          fieldEdge.setEnabled(false);
          labelEdge.setEnabled(false);
        } else if (!existingV2RadioButton.isSelected()) {
          newV2RadioButton.setSelected(true);
        }
      }
    });
    newV2RadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex2.add(newV2RadioButton);
    newV2RadioButton.setBounds(5, 65, 130, 20);

    // initial selection on "existing vertices"
    newV1RadioButton.setSelected(false);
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
    
    fieldEdge.setEnabled(false);
    labelEdge.setEnabled(false);

    
    // OK button
    okButton = new JButton();
    okButton.setText("OK");
    okButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(okButton);
    okButton.setBounds(35, 270, 80, 25);
    okButton.addActionListener(new ActionListener() {

      @SuppressWarnings("unchecked")
	public void actionPerformed(ActionEvent event) {
        boolean ac = true;
        boolean thereIsEdge = true;
        // create bars based on the selected edge
        if (existingEdgeRadioButton.isSelected()) {
          try {
            
            edge = null;
            edgeID = fieldEdge.getText().trim();
            edge = dataStructureModel.getEdge(edgeID);
            
            initialVertexEdge = edge.getVStart();
            xStartEdge = initialVertexEdge.getCoords().getX();
            yStartEdge = initialVertexEdge.getCoords().getY();
            zStartEdge = initialVertexEdge.getCoords().getZ();
            
            finalVertexEdge = edge.getVEnd();
            xEndEdge = finalVertexEdge.getCoords().getX();
            yEndEdge = finalVertexEdge.getCoords().getY();
            zEndEdge = finalVertexEdge.getCoords().getZ();
            
            rightHalfEdge = edge.getRightHalfEdge();
            leftHalfEdge = edge.getLeftHalfEdge();
            internalRightVertexEdge = rightHalfEdge.getInternalVertices();
            internalLeftVertexEdge = leftHalfEdge.getInternalVertices();
            
          } catch (NumberFormatException nfe) {
            
            xStartEdge = 0;
            yStartEdge = 0;
            zStartEdge = 0;
            xEndEdge = 0;
            yEndEdge = 0;
            zEndEdge = 0;
            thereIsEdge = false;
            
          } catch (NullPointerException npe) {
            
            xStartEdge = 0;
            yStartEdge = 0;
            zStartEdge = 0;
            xEndEdge = 0;
            yEndEdge = 0;
            zEndEdge = 0;
            thereIsEdge = false;
            
          }
        
        
          if (thereIsEdge) {
            boolean aux = true;
            vStartCoordsEdge = new IPoint3d(xStartEdge,yStartEdge,zStartEdge);
            vEndCoordsEdge = new IPoint3d(xEndEdge,yEndEdge,zEndEdge);
          
            if (dataStructureModel.getFacesList().size() != 0) {
              if ((dataStructureModel.getFacesList().getFirst().getId()) == null) {
                dataStructureModel.getFacesList().removeFirst();
              }
            } else {
              if (dataStructureModel.verifyVertex(vStartCoordsEdge)) {
                aux = false;
                InitHeds opMVFS = new InitHeds(dataStructureModel);
                opMVFS.addVertex(vStartCoordsEdge);
                initialVertexEdge = dataStructureModel.getVerticesList().getLast();
              }
            }
          
            if (aux) {
            
              if (dataStructureModel.getVertex(initialVertexEdge.getId()).isCtrlVertex()) {
                ConstructVertex opMV = new ConstructVertex(dataStructureModel);
                opMV.addVertex(vStartCoordsEdge);
                initialVertexEdge = dataStructureModel.getVerticesList().getLast();
              } else {
                initialVertexEdge = dataStructureModel.getVertex(initialVertexEdge.getId());
              }
            }
          
            if (dataStructureModel.getVertex(finalVertexEdge.getId()).isCtrlVertex()) {
              ConstructVertex opMV = new ConstructVertex(dataStructureModel);
              opMV.addVertex(vEndCoordsEdge);
              finalVertexEdge = dataStructureModel.getVerticesList().getLast();
            } else {
              finalVertexEdge = dataStructureModel.getVertex(finalVertexEdge.getId());
            }
        
            if (dataStructureModel.getFacesList().size() != 0) {
              if ((dataStructureModel.getFacesList().getFirst().getId()) == null) {
                dataStructureModel.getFacesList().removeFirst();
              }
            }
          
            ConstructEdge opME = new ConstructEdge(dataStructureBars);
            opME.addEdge(initialVertexEdge, finalVertexEdge);
            Edge e = opME.getEdge();
            e.getRightHalfEdge().getInternalVertices().addAll(internalRightVertexEdge);
            e.getLeftHalfEdge().getInternalVertices().addAll(internalLeftVertexEdge);
            da.recompose();
            da.display();
            clearAll();
            repaintAll();
        
          } else {
            JOptionPane.showMessageDialog(intFrame, "Insert a valid ID", bundle.getString("dlgDEdError"), 2);
          }
          
        } else {
        
          // create bars based on the vertices
          try {
              if (existingV1RadioButton.isSelected()) {
                  v1 = null;
                  v1ID = fieldV1ID.getText().trim();
                  v1 = dataStructureModel.getVertex(v1ID);
                  x1 = v1.getCoords().getX();
                  y1 = v1.getCoords().getY();
                  z1 = v1.getCoords().getZ();
              }
              if (existingV2RadioButton.isSelected()) {
                  v2 = null;
                  v2ID = fieldV2ID.getText().trim();
                  v2 = dataStructureModel.getVertex(v2ID);
                  x2 = v2.getCoords().getX();
                  y2 = v2.getCoords().getY();
                  z2 = v2.getCoords().getZ();
              }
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
            } catch (NumberFormatException nfe) {
              x1 = 0;
              x2 = 0;
              y1 = 0;
              y2 = 0;
              z1 = 0;
              z2 = 0;
              ac = false;
            } catch (NullPointerException npe) {
              x1 = 0;
              x2 = 0;
              y1 = 0;
              y2 = 0;
              z1 = 0;
              z2 = 0;
              ac = false;
            }


          if (ac) {
            if (((x1 == x2) & (y1 == y2)) & (z1 == z2)) {
              JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgDEdError3"), bundle.getString("dlgDEdError"), 2);
            } else {
              boolean aux = true;
              v1Coords = new IPoint3d(x1, y1, z1);
              v2Coords = new IPoint3d(x2, y2, z2);
              if (dataStructureModel.getFacesList().size() != 0) {
                if ((dataStructureModel.getFacesList().getFirst().getId()) == null) {
                  dataStructureModel.getFacesList().removeFirst();
                }
              } else {
                if (dataStructureModel.verifyVertex(v1Coords)) {
                  aux = false;
                  InitHeds opMVFS = new InitHeds(dataStructureModel);
                  opMVFS.addVertex(v1Coords);
                  v1 = dataStructureModel.getVerticesList().getLast();
                }
              }

              if (aux) {
                if (newV1RadioButton.isSelected()) {
                  ConstructVertex opMV = new ConstructVertex(dataStructureModel);
                  opMV.addVertex(v1Coords);
                  v1 = dataStructureModel.getVerticesList().getLast();
                } else {
                  if (dataStructureModel.getVertex(v1ID).isCtrlVertex()) {
                    ConstructVertex opMV = new ConstructVertex(dataStructureModel);
                    opMV.addVertex(v1Coords);
                    v1 = dataStructureModel.getVerticesList().getLast();
                  } else {
                    v1 = dataStructureModel.getVertex(v1ID);
                  }
                }
              }

              if (newV2RadioButton.isSelected()) {
                ConstructVertex opMV = new ConstructVertex(dataStructureModel);
                opMV.addVertex(v2Coords);
                v2 = dataStructureModel.getVerticesList().getLast();
              } else {
                if (dataStructureModel.getVertex(v2ID).isCtrlVertex()) {
                  ConstructVertex opMV = new ConstructVertex(dataStructureModel);
                  opMV.addVertex(v2Coords);
                  v2 = dataStructureModel.getVerticesList().getLast();
                } else {
                  v2 = dataStructureModel.getVertex(v2ID);
                }
              }

              if (dataStructureModel.getFacesList().size() != 0) {
                if ((dataStructureModel.getFacesList().getFirst().getId()) == null) {
                  dataStructureModel.getFacesList().removeFirst();
                }
              }
            
              // construction of the embedded reinforcing bar

              LinkedList<Face> faceListClone = new LinkedList<Face>();
              faceListClone.addAll(dataStructureModel.getFacesList());
              
              HalfEdge halfEdge;
              Boolean isInitialPointContainedInThisEdge = false;
              Boolean isInitialPointContainedInSomeEdge = false;
              Boolean isFinalPointContainedInSomeEdge = false;
              Boolean isInitialPointInOrOnPolygon;
              Boolean isFinalPointInOrOnPolygon;
              Boolean isEdgeIntersectedByBar = false;
              IPoint3d intersectionBarEdge;
              Vertex vertexIntersectionBarEdge = null;
              ArrayList<IPoint3d> vertices = new ArrayList<IPoint3d>();
              ArrayList<IPoint3d> edgeInitialPoint = new ArrayList<IPoint3d>();
              Face faceClone;
              Face faceModel;
              String faceId;
              Vertex initialPoint;
              Vertex finalPoint;
              
              ArrayList<Edge> embeddedBarList;
              Edge embeddedBar;
              
              IPoint3d initialCoords = v1.getCoords();
              IPoint3d finalCoords = v2.getCoords();
              
              ConstructVertex opMV = new ConstructVertex(dataStructureModel);
              opMV.addVertex(initialCoords);
              initialPoint = dataStructureModel.getVerticesList().getLast();
              
              opMV = new ConstructVertex(dataStructureModel);
              opMV.addVertex(finalCoords);
              finalPoint = dataStructureModel.getVerticesList().getLast();
                  
              //verifies if the initial and the final point are contained in some edge
              for (int i = 0; i < faceListClone.size(); i++) {
                faceClone = faceListClone.get(i);
                vertices.clear();
                for (int j = 0; j < faceClone.getLoopList().get(0).getHalfEdgeList().size(); j++) {
                  halfEdge = faceClone.getLoopList().get(0).getHalfEdgeList().get(j); 
                  vertices.add(halfEdge.getVertex().getCoords());
                }
                      
                isInitialPointInOrOnPolygon = ComputationalGeometry.isPointInOrOnPolygon(initialPoint.getCoords(), vertices);

                if (isInitialPointInOrOnPolygon) {
                  vertices.add(vertices.get(0));
                  for (int j = 0; j < (vertices.size() - 1); j++) {
                   isInitialPointContainedInSomeEdge = ComputationalGeometry.isPointOnStraightLine(initialPoint.getCoords(), vertices.get(j), vertices.get(j + 1));
                    if (isInitialPointContainedInSomeEdge) {
                      break;
                   }
                  }
                } 
                if (isInitialPointContainedInSomeEdge) {
                  break;
               }
              }
                  
                  if (isInitialPointContainedInSomeEdge) {
                    for (int i = 0; i < faceListClone.size(); i++) {
                      faceClone = faceListClone.get(i);
                      vertices.clear();
                      for (int j = 0; j < faceClone.getLoopList().get(0).getHalfEdgeList().size(); j++) {
                        halfEdge = faceClone.getLoopList().get(0).getHalfEdgeList().get(j); 
                        vertices.add(halfEdge.getVertex().getCoords());
                      }
                      
                      isFinalPointInOrOnPolygon = ComputationalGeometry.isPointInOrOnPolygon(finalPoint.getCoords(), vertices);
                      if (isFinalPointInOrOnPolygon) {
                        vertices.add(vertices.get(0));
                        for (int j = 0; j < (vertices.size() - 1); j++) {
                          isFinalPointContainedInSomeEdge = ComputationalGeometry.isPointOnStraightLine(finalPoint.getCoords(), vertices.get(j), vertices.get(j + 1));
                          if (isFinalPointContainedInSomeEdge) {
                            break;
                          }
                        }
                      } 
                      if (isFinalPointContainedInSomeEdge) {
                        break;
                     }
                    }
                  }

                  
                  // Creates the embedded bar
                  if (isInitialPointContainedInSomeEdge && isFinalPointContainedInSomeEdge) {   
                    for (int i = 0; i < faceListClone.size(); i++) {
                      faceClone = faceListClone.get(i);
                      vertices.clear();
                      for (int j = 0; j < faceClone.getLoopList().get(0).getHalfEdgeList().size(); j++) {
                        halfEdge = faceClone.getLoopList().get(0).getHalfEdgeList().get(j); 
                        vertices.add(halfEdge.getVertex().getCoords());
                      }
                      // verifies if the initial point interacts with the current face
                      isInitialPointInOrOnPolygon = ComputationalGeometry.isPointInOrOnPolygon(initialPoint.getCoords(), vertices);
                      isFinalPointInOrOnPolygon = ComputationalGeometry.isPointInOrOnPolygon(finalPoint.getCoords(), vertices);
                      if (isInitialPointInOrOnPolygon) {
                        // verifies if there is an edge that contains the initial point
                        vertices.add(vertices.get(0));
                        for (int j = 0; j < (vertices.size() - 1); j++) {
                          isInitialPointContainedInThisEdge = ComputationalGeometry.isPointOnStraightLine(initialPoint.getCoords(), vertices.get(j), vertices.get(j + 1));
                          
                          if (isInitialPointContainedInThisEdge) {
                            edgeInitialPoint.add(vertices.get(j));
                            edgeInitialPoint.add(vertices.get(j + 1));
                            break;
                          }
                        }
                      
                        if (isInitialPointContainedInThisEdge && !isFinalPointInOrOnPolygon) {
                          for (int j = 0; j < (vertices.size() - 1); j++) {
                            isEdgeIntersectedByBar = ComputationalGeometry.intersects(initialPoint.getCoords(), finalPoint.getCoords(), vertices.get(j), vertices.get(j + 1));
                            if (isEdgeIntersectedByBar && vertices.get(j) != edgeInitialPoint.get(0) && vertices.get(j + 1) != edgeInitialPoint.get(1)) {
                              intersectionBarEdge = ComputationalGeometry.intersection(initialPoint.getCoords(), finalPoint.getCoords(), vertices.get(j), vertices.get(j + 1));
                              opMV = new ConstructVertex(dataStructureModel);
                              opMV.addVertex(intersectionBarEdge);
                              vertexIntersectionBarEdge = dataStructureModel.getVerticesList().getLast();
                                  
                             
                              ConstructEdge opME = new ConstructEdge(dataStructureBars);
                              opME.addEdge(initialPoint, vertexIntersectionBarEdge);
                                  
                              initialPoint = vertexIntersectionBarEdge;
                              
                              lineShape = (NcsUnidimensional) intFrame.getCombinable().getNCSQuadrilateralShape().getLineShape();
                              
                              if (!(lineShape instanceof L2)) {

                                double[] g = new double[2];
                                IVector n;
                                IPoint3d coords;
                                LinkedList<Vertex> internalVertices = new LinkedList<Vertex>();

                                Vertex vStart;
                                Vertex vEnd;
                                HalfEdge rightHalfEdge;
                                HalfEdge leftHalfEdge;
                                  
                                vStart = dataStructureBars.getEdgesList().getLast().getVStart();
                                vEnd = dataStructureBars.getEdgesList().getLast().getVEnd();
                                rightHalfEdge = dataStructureBars.getEdgesList().getLast().getRightHalfEdge();
                                leftHalfEdge = dataStructureBars.getEdgesList().getLast().getLeftHalfEdge();

                                internalVertices.clear();
                                  
                                for (int k = 1; k < (lineShape.getNumberOfNodes() - 1); k++) {
                                  opMV = new ConstructVertex(dataStructureModel);

                                  g[0] = lineShape.getNaturalNodalCoords().getElement(0, k);

                                  n = lineAux.getShapeFunction(g, null);

                                  coords = new IPoint3d();
                                  coords.setX(n.getElement(0) * vStart.getCoords().getX() + n.getElement(1) * vEnd.getCoords().getX());
                                  coords.setY(n.getElement(0) * vStart.getCoords().getY() + n.getElement(1) * vEnd.getCoords().getY());
                                  coords.setZ(n.getElement(0) * vStart.getCoords().getZ() + n.getElement(1) * vEnd.getCoords().getZ());

                                  opMV.addVertex(coords);

                                  internalVertices.add(opMV.getVertex());
                                }
                                  
                                rightHalfEdge.getInternalVertices().addAll(internalVertices);
                                Collections.reverse(internalVertices);
                                leftHalfEdge.getInternalVertices().addAll(internalVertices);
                              }
                            }
                            
                          } 
                          
                          faceId = faceClone.getId();
                          embeddedBarList = new ArrayList<Edge>();
                              
                          // stores the embedded bars in the map of the corresponding face
                          faceModel = dataStructureModel.getFace(faceId);
                          
                          if (faceModel.getValues().containsKey("embeddedBarList")) {
                            ((ArrayList<Edge>)(faceModel.getValues().get("embeddedBarList"))).add(dataStructureBars.getEdgesList().getLast());
                          } else {
                            embeddedBarList.add(dataStructureBars.getEdgesList().getLast());
                            faceModel.setValue("embeddedBarList", embeddedBarList);
                          }
                          
                          faceListClone.remove(faceClone);
                          i = -1;
                          
                          // stores a key in the hashmap of the embedded bar to differentiate it
                          embeddedBar = dataStructureBars.getEdgesList().getLast();
                          embeddedBar.setValue("embeddedBar", "yes");
                          
                        } else {
                          if (isInitialPointInOrOnPolygon && isFinalPointInOrOnPolygon) {
                    	      ConstructEdge opME = new ConstructEdge(dataStructureBars);
                            opME.addEdge(initialPoint, finalPoint);
                            
                            lineShape = (NcsUnidimensional) intFrame.getCombinable().getNCSQuadrilateralShape().getLineShape();
                            
                            if (!(lineShape instanceof L2)) {
                           
                              double[] g = new double[2];
                              IVector n;
                              IPoint3d coords;
                              LinkedList<Vertex> internalVertices = new LinkedList<Vertex>();

                              Vertex vStart;
                              Vertex vEnd;
                              HalfEdge rightHalfEdge;
                              HalfEdge leftHalfEdge;
                                
                              vStart = dataStructureBars.getEdgesList().getLast().getVStart();
                              vEnd = dataStructureBars.getEdgesList().getLast().getVEnd();
                              rightHalfEdge = dataStructureBars.getEdgesList().getLast().getRightHalfEdge();
                              leftHalfEdge = dataStructureBars.getEdgesList().getLast().getLeftHalfEdge();

                              internalVertices.clear();
                                
                              for (int k = 1; k < (lineShape.getNumberOfNodes() - 1); k++) {
                                opMV = new ConstructVertex(dataStructureModel);

                                g[0] = lineShape.getNaturalNodalCoords().getElement(0, k);

                                n = lineAux.getShapeFunction(g, null);

                                coords = new IPoint3d();
                                coords.setX(n.getElement(0) * vStart.getCoords().getX() + n.getElement(1) * vEnd.getCoords().getX());
                                coords.setY(n.getElement(0) * vStart.getCoords().getY() + n.getElement(1) * vEnd.getCoords().getY());
                                coords.setZ(n.getElement(0) * vStart.getCoords().getZ() + n.getElement(1) * vEnd.getCoords().getZ());

                                opMV.addVertex(coords);

                                internalVertices.add(opMV.getVertex());
                              }
                                
                              rightHalfEdge.getInternalVertices().addAll(internalVertices);
                              Collections.reverse(internalVertices);
                              leftHalfEdge.getInternalVertices().addAll(internalVertices);
                            }
                            
                            faceId = faceClone.getId();
                            embeddedBarList = new ArrayList<Edge>();
                            
                            // stores the embedded bars in the map of the corresponding face
                            faceModel = dataStructureModel.getFace(faceId);
                            
                            if (faceModel.getValues().containsKey("embeddedBarList")) {
                              ((ArrayList<Edge>)(faceModel.getValues().get("embeddedBarList"))).add(dataStructureBars.getEdgesList().getLast());
                            } else {
                              embeddedBarList.add(dataStructureBars.getEdgesList().getLast());
                              faceModel.setValue("embeddedBarList", embeddedBarList);
                            }
                                                        
                            // stores a key in the hashmap of the embedded bar to differentiate it
                            embeddedBar = dataStructureBars.getEdgesList().getLast();
                            embeddedBar.setValue("embeddedBar", "yes");
                            
                          }
                        }
                      }
                    }
                  } else {
                    JOptionPane.showMessageDialog(intFrame, "The initial and the final point must be contained in some edge.", bundle.getString("dlgDEdError"), 2);
                    if (newV1RadioButton.isSelected() || newV2RadioButton.isSelected()) {
                    	dataStructureModel.getVerticesList().removeLast();
                    }
                    if (newV1RadioButton.isSelected() && newV2RadioButton.isSelected()) {
                    	dataStructureModel.getVerticesList().remove(initialPoint);
                        dataStructureModel.getVerticesList().remove(finalPoint);
                    }
                    
                  }
              
              da.recompose();
              da.display();
              clearAll();
              repaintAll();
            }
          } else {
            JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgDEdError1") + bundle.getString("dlgDEdError2"), bundle.getString("dlgDEdError"), 2);
          }
        }
      }   
    });
    
    getRootPane().setDefaultButton(okButton);

    // close button
    closeButton = new JButton();
    closeButton.setText(bundle.getString("dlgClose"));
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(closeButton);
    closeButton.setBounds(180, 270, 80, 25);
    closeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        clearAll();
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

  @Override
  public void actionPerformed(ActionEvent e) {
    // TODO Auto-generated method stub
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

    da.recompose();
    da.display();
  }

  /**
   * Clears the initial variables.
   */
  private void clearAll() {
    v1Coords = null;
    v2Coords = null;
    v1 = null;
    v2 = null;
    x1 = 0;
    y1 = 0;
    z1 = 0;
    x2 = 0;
    y2 = 0;
    z2 = 0;
  }

} // end
