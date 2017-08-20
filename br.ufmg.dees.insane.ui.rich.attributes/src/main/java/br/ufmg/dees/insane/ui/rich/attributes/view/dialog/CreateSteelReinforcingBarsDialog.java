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

import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructVertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.InitHeds;
import br.ufmg.dees.insane.parser.combinations.PlaneStaticAnalysis;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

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
  private JLabel labelV2ID;
  private JLabel labelEdge;

  // fields
  private DecimalField fieldV1ID;
  private DecimalField fieldV2ID;
  private DecimalField fieldEdge;

  // buttons
  private JButton okButton;
  private JButton closeButton;
  
  //radio buttons
  private JRadioButton existingVRadioButton;
  private JRadioButton existingEdgeRadioButton;

  // panels
  private JPanel panelVertex;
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

    Dimension dim = new Dimension(300, 250);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle("Create Steel Reinforcing Bars");
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // panel vertex 
    panelVertex = new JPanel();
    panelVertex.setLayout(null);
    panelVertex.setBounds(5, 5, 290, 80);
    panelVertex.setBorder(BorderFactory.createTitledBorder(null, "Vertex",
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    getContentPane().add(panelVertex);

    // label vertex 1 ID
    labelV1ID = new JLabel();
    labelV1ID.setText(bundle.getString("dlgVertexID"));
    labelV1ID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(labelV1ID);
    labelV1ID.setBounds(10, 43, 85, 25);

    // field vertex 1 ID
    fieldV1ID = new DecimalField();
    fieldV1ID.setText("0");
    fieldV1ID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(fieldV1ID);
    fieldV1ID.setBounds(100, 43, 30, 25);
    fieldV1ID.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldV1ID.setSelectionStart(0);
        fieldV1ID.setSelectionEnd(fieldV1ID.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub
      }

    });


    // label vertex 2 ID
    labelV2ID = new JLabel();
    labelV2ID.setText(bundle.getString("dlgVertexID"));
    labelV2ID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(labelV2ID);
    labelV2ID.setBounds(150, 43, 85, 25);

    // field vertex 2 ID
    fieldV2ID = new DecimalField();
    fieldV2ID.setText("0");
    fieldV2ID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(fieldV2ID);
    fieldV2ID.setBounds(240, 43, 30, 25);
    fieldV2ID.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldV2ID.setSelectionStart(0);
        fieldV2ID.setSelectionEnd(fieldV2ID.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub
      }

    });

    // panel edge
    panelEdge = new JPanel();
    panelEdge.setLayout(null);
    panelEdge.setBorder(BorderFactory.createTitledBorder(null, "Edge", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelEdge.setBounds(5, 90, 290, 80);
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
    existingVRadioButton = new JRadioButton();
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
    });
    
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
          existingVRadioButton.setSelected(false);
          fieldV1ID.setEnabled(false);
          fieldV2ID.setEnabled(false);
          fieldEdge.setEnabled(true);
          labelV1ID.setEnabled(false);
          labelV2ID.setEnabled(false);
          labelEdge.setEnabled(true);
        } else if (!existingEdgeRadioButton.isSelected()) {
          existingVRadioButton.setSelected(true);
        }
      }
    });
    
    // OK button
    okButton = new JButton();
    okButton.setText("OK");
    okButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(okButton);
    okButton.setBounds(35, 180, 80, 25);
    okButton.addActionListener(new ActionListener() {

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
        }
        
        // create bars based on the selected vertex,
        if (existingVRadioButton.isSelected()) {
          try {
         
            v1 = null;
            v1ID = fieldV1ID.getText().trim();
            v1 = dataStructureModel.getVertex(v1ID);
            x1 = v1.getCoords().getX();
            y1 = v1.getCoords().getY();
            z1 = v1.getCoords().getZ();
         
            v2 = null;
            v2ID = fieldV2ID.getText().trim();
            v2 = dataStructureModel.getVertex(v2ID);
            x2 = v2.getCoords().getX();
            y2 = v2.getCoords().getY();
            z2 = v2.getCoords().getZ();
                   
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
              
                if (dataStructureModel.getVertex(v1ID).isCtrlVertex()) {
                  ConstructVertex opMV = new ConstructVertex(dataStructureModel);
                  opMV.addVertex(v1Coords);
                  v1 = dataStructureModel.getVerticesList().getLast();
                } else {
                  v1 = dataStructureModel.getVertex(v1ID);
                }
              }
            
              if (dataStructureModel.getVertex(v2ID).isCtrlVertex()) {
                  ConstructVertex opMV = new ConstructVertex(dataStructureModel);
                opMV.addVertex(v2Coords);
                v2 = dataStructureModel.getVerticesList().getLast();
              } else {
                v2 = dataStructureModel.getVertex(v2ID);
              }
            
              if (dataStructureModel.getFacesList().size() != 0) {
                if ((dataStructureModel.getFacesList().getFirst().getId()) == null) {
                  dataStructureModel.getFacesList().removeFirst();
                }
              }
            
              ConstructEdge opME = new ConstructEdge(dataStructureBars);
              opME.addEdge(v1, v2);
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
    closeButton.setBounds(180, 180, 80, 25);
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
    fieldV1ID.setText("0");
    
    fieldV2ID.setText("0");
    
    fieldV1ID.repaint();
    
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
