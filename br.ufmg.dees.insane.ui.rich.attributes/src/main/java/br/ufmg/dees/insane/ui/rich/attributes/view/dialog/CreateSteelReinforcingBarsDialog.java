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
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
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

  // fields
  private DecimalField fieldV1ID;
  private DecimalField fieldV2ID;

  // buttons
  private JButton okButton;
  private JButton closeButton;

  // panels
  private JPanel panelVertex1;
  private JPanel panelVertex2;

  private InternalInterface intFrame;
  private HalfEdgeDataStructure dataStructure;
  private HalfEdgeDataStructure dataStructure1;
  private DrawingArea da;
  private ResourceBundle bundle;

  private String v1ID;
  private IPoint3d v1Coords;
  private Vertex v1;
  private String v2ID;
  private IPoint3d v2Coords;
  private Vertex v2;
  private double x1, y1, z1, x2, y2, z2;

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
    this.dataStructure1 = ((Controller) ((IView) intFrame.getView()).getController()).getModel();
    this.dataStructure = ((PlaneStaticAnalysis) intFrame.getCombinable()).getBarsDataStructure();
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

    Dimension dim = new Dimension(305, 160);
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
    panelVertex1.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDEPanelV1"), TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertex1.setBounds(5, 5, 140, 70);
    getContentPane().add(panelVertex1);

    // label vertex 1 ID
    labelV1ID = new JLabel();
    labelV1ID.setText(bundle.getString("dlgVertexID"));
    labelV1ID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(labelV1ID);
    labelV1ID.setBounds(10, 28, 85, 25);

    // field vertex 1 ID
    fieldV1ID = new DecimalField();
    fieldV1ID.setText("0");
    fieldV1ID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(fieldV1ID);
    fieldV1ID.setBounds(100, 28, 30, 25);
    fieldV1ID.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldV1ID.setSelectionStart(0);
        fieldV1ID.setSelectionEnd(fieldV1ID.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub
      }

    });

    // panel vertex 2
    panelVertex2 = new JPanel();
    panelVertex2.setLayout(null);
    panelVertex2.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDEPanelV2"), TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertex2.setBounds(150, 5, 145, 70);
    getContentPane().add(panelVertex2);

    // label vertex 2 ID
    labelV2ID = new JLabel();
    labelV2ID.setText(bundle.getString("dlgVertexID"));
    labelV2ID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(labelV2ID);
    labelV2ID.setBounds(10, 28, 85, 25);

    // field vertex 2 ID
    fieldV2ID = new DecimalField();
    fieldV2ID.setText("0");
    fieldV2ID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(fieldV2ID);
    fieldV2ID.setBounds(100, 28, 30, 25);
    fieldV2ID.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldV2ID.setSelectionStart(0);
        fieldV2ID.setSelectionEnd(fieldV2ID.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub
      }

    });

    // OK button
    okButton = new JButton();
    okButton.setText("OK");
    okButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(okButton);
    okButton.setBounds(35, 85, 80, 25);
    okButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        boolean ac = true;
        try {
         
            v1 = null;
            v1ID = fieldV1ID.getText().trim();
            v1 = dataStructure1.getVertex(v1ID);
            x1 = v1.getCoords().getX();
            y1 = v1.getCoords().getY();
            z1 = v1.getCoords().getZ();
         
            v2 = null;
            v2ID = fieldV2ID.getText().trim();
            v2 = dataStructure1.getVertex(v2ID);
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
            if (dataStructure1.getFacesList().size() != 0) {
              if ((dataStructure1.getFacesList().getFirst().getId()) == null) {
                dataStructure1.getFacesList().removeFirst();
              }
            } else {
              if (dataStructure1.verifyVertex(v1Coords)) {
                aux = false;
                InitHeds opMVFS = new InitHeds(dataStructure1);
                opMVFS.addVertex(v1Coords);
                v1 = dataStructure1.getVerticesList().getLast();
              }
            }

            if (aux) {
              
                if (dataStructure1.getVertex(v1ID).isCtrlVertex()) {
                  ConstructVertex opMV = new ConstructVertex(dataStructure1);
                  opMV.addVertex(v1Coords);
                  v1 = dataStructure1.getVerticesList().getLast();
                } else {
                  v1 = dataStructure1.getVertex(v1ID);
                }
              }
            
            if (dataStructure1.getVertex(v2ID).isCtrlVertex()) {
                ConstructVertex opMV = new ConstructVertex(dataStructure1);
                opMV.addVertex(v2Coords);
                v2 = dataStructure1.getVerticesList().getLast();
              } else {
                v2 = dataStructure1.getVertex(v2ID);
              }
            
            if (dataStructure1.getFacesList().size() != 0) {
              if ((dataStructure1.getFacesList().getFirst().getId()) == null) {
                dataStructure1.getFacesList().removeFirst();
              }
            }
            
            ConstructEdge opME = new ConstructEdge(dataStructure);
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
      
    });
    
    getRootPane().setDefaultButton(okButton);

    // close button
    closeButton = new JButton();
    closeButton.setText(bundle.getString("dlgClose"));
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(closeButton);
    closeButton.setBounds(180, 85, 80, 25);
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
