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
import br.ufmg.dees.insane.commons.view.jogl.ViewState;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructFace;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructVertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.InitHEDS;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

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
import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

/**
 * A dialog to draw a quadratic curve. <br>
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 09 dez 2008
 */
public class DrawQuadDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  // labels
  private JLabel labelVStartID;
  private JLabel labelVStartCoordX;
  private JLabel labelVStartCoordY;
  private JLabel labelVStartCoordZ;
  private JLabel labelVEndID;
  private JLabel labelVEndCoordX;
  private JLabel labelVEndCoordY;
  private JLabel labelVEndCoordZ;
  private JLabel labelVControlID;
  private JLabel labelVControlCoordX;
  private JLabel labelVControlCoordY;
  private JLabel labelVControlCoordZ;

  // fields
  private DecimalField fieldVStartID;
  private DecimalField fieldVStartCoordX;
  private DecimalField fieldVStartCoordY;
  private DecimalField fieldVStartCoordZ;
  private DecimalField fieldVEndID;
  private DecimalField fieldVEndCoordX;
  private DecimalField fieldVEndCoordY;
  private DecimalField fieldVEndCoordZ;
  private DecimalField fieldVControlID;
  private DecimalField fieldVControlCoordX;
  private DecimalField fieldVControlCoordY;
  private DecimalField fieldVControlCoordZ;

  // buttons
  private JButton okButton;
  private JButton closeButton;

  // check boxes
  private JCheckBox closePolyCheckBox;
  private JCheckBox makeFaceCheckBox;

  // radio buttons
  private JRadioButton existingVStartRadioButton;
  private JRadioButton newVStartRadioButton;
  private JRadioButton existingVEndRadioButton;
  private JRadioButton newVEndRadioButton;
  private JRadioButton existingVControlRadioButton;
  private JRadioButton newVControlRadioButton;

  // panels
  private JPanel panelVertex1;
  private JPanel panelVertex2;
  private JPanel panelVertex3;

  private InternalInterface intFrame;
  private HalfEdgeDataStructure dataStructure;
  private Controller controller;
  private DrawingArea da;
  private ViewState state;
  private ResourceBundle bundle;

  private String vStartID;
  private IPoint3d vStartCoords;
  private Vertex vStart;
  private String vEndID;
  private IPoint3d vEndCoords;
  private Vertex vEnd;
  private String vControlID;
  private IPoint3d vControlCoords;
  private Vertex vControl;
  private boolean hasFaces;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   * @param hasFaces a boolean indicating whether the model has faces or not
   */
  public DrawQuadDialog(InternalInterface parent, boolean modal, boolean hasFaces) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    this.state = ((IView) this.intFrame.getView()).getViewState();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJOGL",
        intFrame.getOwner().getLocale());
    this.hasFaces = hasFaces;
    if (hasFaces) {
      initComponents1();
    } else {
      initComponents2();
    }
  }

  // ****************************************************************************

  /**
   * Initializes the components of the dialog if the model has faces.
   * 
   */
  public void initComponents1() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(450, 268);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgDQCTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // panel vertex 1
    panelVertex1 = new JPanel();
    panelVertex1.setLayout(null);
    panelVertex1.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgStart"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertex1.setBounds(5, 5, 140, 170);
    getContentPane().add(panelVertex1);

    // label vertex 1 ID
    labelVStartID = new JLabel();
    labelVStartID.setText(bundle.getString("dlgVertexID"));
    labelVStartID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(labelVStartID);
    labelVStartID.setBounds(10, 38, 65, 25);

    // field vertex 1 ID
    fieldVStartID = new DecimalField();
    fieldVStartID.setText("0");
    fieldVStartID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(fieldVStartID);
    fieldVStartID.setBounds(80, 38, 50, 25);

    // label vertex 1 coordinate X
    labelVStartCoordX = new JLabel();
    labelVStartCoordX.setText(bundle.getString("dlgCoordX"));
    labelVStartCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(labelVStartCoordX);
    labelVStartCoordX.setBounds(10, 85, 65, 25);

    // field vertex 1 coordinate X
    fieldVStartCoordX = new DecimalField();
    fieldVStartCoordX.setText("0.0");
    fieldVStartCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(fieldVStartCoordX);
    fieldVStartCoordX.setBounds(80, 85, 50, 25);

    // label vertex 1 coordinate Y
    labelVStartCoordY = new JLabel();
    labelVStartCoordY.setText(bundle.getString("dlgCoordY"));
    labelVStartCoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(labelVStartCoordY);
    labelVStartCoordY.setBounds(10, 110, 65, 25);

    // field vertex 1 coordinate Y
    fieldVStartCoordY = new DecimalField();
    fieldVStartCoordY.setText("0.0");
    fieldVStartCoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(fieldVStartCoordY);
    fieldVStartCoordY.setBounds(80, 110, 50, 25);

    // label vertex 1 coordinate Z
    labelVStartCoordZ = new JLabel();
    labelVStartCoordZ.setText(bundle.getString("dlgCoordZ"));
    labelVStartCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(labelVStartCoordZ);
    labelVStartCoordZ.setBounds(10, 135, 65, 25);

    // field vertex 1 coordinate Z
    fieldVStartCoordZ = new DecimalField();
    fieldVStartCoordZ.setText("0.0");
    if (state.isZLocked()) {
      fieldVStartCoordZ.setText("" + state.getZ());
    }
    fieldVStartCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(fieldVStartCoordZ);
    fieldVStartCoordZ.setBounds(80, 135, 50, 25);

    // panel vertex 2
    panelVertex2 = new JPanel();
    panelVertex2.setLayout(null);
    panelVertex2.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgEnd"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertex2.setBounds(150, 5, 140, 170);
    getContentPane().add(panelVertex2);

    // label vertex 2 ID
    labelVEndID = new JLabel();
    labelVEndID.setText(bundle.getString("dlgVertexID"));
    labelVEndID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(labelVEndID);
    labelVEndID.setBounds(10, 38, 65, 25);

    // field vertex 2 ID
    fieldVEndID = new DecimalField();
    fieldVEndID.setText("0");
    fieldVEndID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(fieldVEndID);
    fieldVEndID.setBounds(80, 38, 50, 25);

    // label vertex 2 coordinate X
    labelVEndCoordX = new JLabel();
    labelVEndCoordX.setText(bundle.getString("dlgCoordX"));
    labelVEndCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(labelVEndCoordX);
    labelVEndCoordX.setBounds(10, 85, 65, 25);

    // field vertex 2 coordinate X
    fieldVEndCoordX = new DecimalField();
    fieldVEndCoordX.setText("0.0");
    fieldVEndCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(fieldVEndCoordX);
    fieldVEndCoordX.setBounds(80, 85, 50, 25);

    // label vertex 2 coordinate Y
    labelVEndCoordY = new JLabel();
    labelVEndCoordY.setText(bundle.getString("dlgCoordY"));
    labelVEndCoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(labelVEndCoordY);
    labelVEndCoordY.setBounds(10, 110, 65, 25);

    // field vertex 2 coordinate Y
    fieldVEndCoordY = new DecimalField();
    fieldVEndCoordY.setText("0.0");
    fieldVEndCoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(fieldVEndCoordY);
    fieldVEndCoordY.setBounds(80, 110, 50, 25);

    // label vertex 2 coordinate Z
    labelVEndCoordZ = new JLabel();
    labelVEndCoordZ.setText(bundle.getString("dlgCoordZ"));
    labelVEndCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(labelVEndCoordZ);
    labelVEndCoordZ.setBounds(10, 135, 65, 25);

    // field vertex 2 coordinate Z
    fieldVEndCoordZ = new DecimalField();
    fieldVEndCoordZ.setText("0.0");
    if (state.isZLocked()) {
      fieldVEndCoordZ.setText("" + state.getZ());
    }
    fieldVEndCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(fieldVEndCoordZ);
    fieldVEndCoordZ.setBounds(80, 135, 50, 25);

    // panel vertex 3
    panelVertex3 = new JPanel();
    panelVertex3.setLayout(null);
    panelVertex3.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDQCControl"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertex3.setBounds(295, 5, 140, 170);
    getContentPane().add(panelVertex3);

    // label vertex 3 ID
    labelVControlID = new JLabel();
    labelVControlID.setText(bundle.getString("dlgVertexID"));
    labelVControlID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(labelVControlID);
    labelVControlID.setBounds(10, 38, 65, 25);

    // field vertex 3 ID
    fieldVControlID = new DecimalField();
    fieldVControlID.setText("0");
    fieldVControlID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(fieldVControlID);
    fieldVControlID.setBounds(80, 38, 50, 25);

    // label vertex 3 coordinate X
    labelVControlCoordX = new JLabel();
    labelVControlCoordX.setText(bundle.getString("dlgCoordX"));
    labelVControlCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(labelVControlCoordX);
    labelVControlCoordX.setBounds(10, 85, 65, 25);

    // field vertex 3 coordinate X
    fieldVControlCoordX = new DecimalField();
    fieldVControlCoordX.setText("0.0");
    fieldVControlCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(fieldVControlCoordX);
    fieldVControlCoordX.setBounds(80, 85, 50, 25);

    // label vertex 3 coordinate Y
    labelVControlCoordY = new JLabel();
    labelVControlCoordY.setText(bundle.getString("dlgCoordY"));
    labelVControlCoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(labelVControlCoordY);
    labelVControlCoordY.setBounds(10, 110, 65, 25);

    // field vertex 3 coordinate Y
    fieldVControlCoordY = new DecimalField();
    fieldVControlCoordY.setText("0.0");
    fieldVControlCoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(fieldVControlCoordY);
    fieldVControlCoordY.setBounds(80, 110, 50, 25);

    // label vertex 3 coordinate Z
    labelVControlCoordZ = new JLabel();
    labelVControlCoordZ.setText(bundle.getString("dlgCoordZ"));
    labelVControlCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(labelVControlCoordZ);
    labelVControlCoordZ.setBounds(10, 135, 65, 25);

    // field vertex 3 coordinate Z
    fieldVControlCoordZ = new DecimalField();
    fieldVControlCoordZ.setText("0.0");
    if (state.isZLocked()) {
      fieldVControlCoordZ.setText("" + state.getZ());
    }
    fieldVControlCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(fieldVControlCoordZ);
    fieldVControlCoordZ.setBounds(80, 135, 50, 25);

    // ok button
    okButton = new JButton();
    okButton.setText("OK");
    okButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(okButton);
    okButton.setBounds(108, 210, 80, 25);
    okButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        if (existingVStartRadioButton.isSelected()) {
          vStart = null;
          vStartID = fieldVStartID.getText().trim();
          vStart = dataStructure.getVertex(vStartID);
        }
        if (existingVEndRadioButton.isSelected()) {
          vEnd = null;
          vEndID = fieldVEndID.getText().trim();
          vEnd = dataStructure.getVertex(vEndID);
        }
        if (existingVControlRadioButton.isSelected()) {
          vControl = null;
          vControlID = fieldVControlID.getText().trim();
          vControl = dataStructure.getVertex(vControlID);
          dataStructure.getVertex(vControlCoords).setCtrlVertex(true);
        }
        if (newVStartRadioButton.isSelected()) {
          double x = Double.parseDouble(fieldVStartCoordX.getText());
          double y = Double.parseDouble(fieldVStartCoordY.getText());
          double z = Double.parseDouble(fieldVStartCoordZ.getText());

          vStartCoords = new IPoint3d(x, y, z);

          if (dataStructure.getVerticesList().size() == 0) {
            InitHEDS opMVFS = new InitHEDS(dataStructure);
            opMVFS.addVertex(vStartCoords);
          } else {
            if (dataStructure.getFacesList().size() != 0) {
              if ((dataStructure.getFacesList().getFirst().getId()) == null) {
                dataStructure.getFacesList().removeFirst();
              }
            }

            if (dataStructure.verifyVertex(vStartCoords)) {
              ConstructVertex opMV = new ConstructVertex(dataStructure);
              opMV.addVertex(vStartCoords);
            } else {
              // JOptionPane.showMessageDialog(intFrame,
              // bundle.getString("dlgVertexExists"), "Ooops...",
              // 2);
            }
          }
          vStart = dataStructure.getVertex(vStartCoords);
        }
        if (newVEndRadioButton.isSelected()) {
          double x = Double.parseDouble(fieldVEndCoordX.getText());
          double y = Double.parseDouble(fieldVEndCoordY.getText());
          double z = Double.parseDouble(fieldVEndCoordZ.getText());

          vEndCoords = new IPoint3d(x, y, z);

          if (dataStructure.getVerticesList().size() == 0) {
            InitHEDS opMVFS = new InitHEDS(dataStructure);
            opMVFS.addVertex(vEndCoords);
          } else {
            if (dataStructure.getFacesList().size() != 0) {
              if ((dataStructure.getFacesList().getFirst().getId()) == null) {
                dataStructure.getFacesList().removeFirst();
              }
            }

            if (dataStructure.verifyVertex(vEndCoords)) {
              ConstructVertex opMV = new ConstructVertex(dataStructure);
              opMV.addVertex(vEndCoords);
            } else {
              // JOptionPane.showMessageDialog(intFrame,
              // bundle.getString("dlgVertexExists"), "Ooops...",
              // 2);
            }
          }
          vEnd = dataStructure.getVertex(vEndCoords);
        }
        if (newVControlRadioButton.isSelected()) {
          double x = Double.parseDouble(fieldVControlCoordX.getText());
          double y = Double.parseDouble(fieldVControlCoordY.getText());
          double z = Double.parseDouble(fieldVControlCoordZ.getText());

          vControlCoords = new IPoint3d(x, y, z);
          if (dataStructure.getVerticesList().size() == 0) {
            InitHEDS opMVFS = new InitHEDS(dataStructure);
            opMVFS.addVertex(vControlCoords);
            dataStructure.getVertex(vControlCoords).setCtrlVertex(true);
            dataStructure.getVertex(vControlCoords).setNotMovable(true);
          } else {
            if (dataStructure.getFacesList().size() != 0) {
              if ((dataStructure.getFacesList().getFirst().getId()) == null) {
                dataStructure.getFacesList().removeFirst();
              }
            }

            if (dataStructure.verifyVertex(vControlCoords)) {
              ConstructVertex opMV = new ConstructVertex(dataStructure);
              opMV.addVertex(vControlCoords);
              dataStructure.getVertex(vControlCoords).setCtrlVertex(true);
              dataStructure.getVertex(vControlCoords).setNotMovable(true);
            } else {
              // JOptionPane.showMessageDialog(intFrame,
              // bundle.getString("dlgVertexExists"), "Ooops...",
              // 2);
            }
          }
          vControl = dataStructure.getVertex(vControlCoords);
          dataStructure.getVertex(vControlCoords).setCtrlVertex(true);
        }

        create();
        clearAll();
        repaintAll();
      }
    });

    // close button
    closeButton = new JButton();
    closeButton.setText(bundle.getString("dlgClose"));
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(closeButton);
    closeButton.setBounds(253, 210, 80, 25);
    closeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        clearAll();
        close();
      }
    });

    // "close polygon?" check box
    closePolyCheckBox = new JCheckBox();
    closePolyCheckBox.setText(bundle.getString("dlgDQCClosePoly"));
    closePolyCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(closePolyCheckBox);
    closePolyCheckBox.setBounds(10, 180, 250, 25);
    closePolyCheckBox.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (closePolyCheckBox.isSelected()) {
          makeFaceCheckBox.setEnabled(true);
        }
        if (!closePolyCheckBox.isSelected()) {
          makeFaceCheckBox.setSelected(false);
          makeFaceCheckBox.setEnabled(false);
        }
      }
    });

    // "make face?" check box
    makeFaceCheckBox = new JCheckBox();
    makeFaceCheckBox.setText(bundle.getString("dlgFill"));
    makeFaceCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(makeFaceCheckBox);
    makeFaceCheckBox.setBounds(280, 180, 250, 25);

    // use existing vertex 1 radio button
    existingVStartRadioButton = new JRadioButton();
    existingVStartRadioButton.setText(bundle.getString("dlgExisting"));
    existingVStartRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    existingVStartRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    existingVStartRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (existingVStartRadioButton.isSelected()) {
          newVStartRadioButton.setSelected(false);
          labelVStartCoordX.setEnabled(false);
          fieldVStartCoordX.setEnabled(false);
          labelVStartCoordY.setEnabled(false);
          fieldVStartCoordY.setEnabled(false);
          labelVStartCoordZ.setEnabled(false);
          fieldVStartCoordZ.setEnabled(false);
          labelVStartID.setEnabled(true);
          fieldVStartID.setEnabled(true);
        } else if (!newVStartRadioButton.isSelected()) {
          existingVStartRadioButton.setSelected(true);
        }
      }
    });
    existingVStartRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex1.add(existingVStartRadioButton);
    existingVStartRadioButton.setBounds(5, 15, 130, 20);

    // create new vertex 1 radio button
    newVStartRadioButton = new JRadioButton();
    newVStartRadioButton.setText(bundle.getString("dlgCreateNew"));
    newVStartRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    newVStartRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    newVStartRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (newVStartRadioButton.isSelected()) {
          existingVStartRadioButton.setSelected(false);
          labelVStartID.setEnabled(false);
          fieldVStartID.setEnabled(false);
          labelVStartCoordX.setEnabled(true);
          fieldVStartCoordX.setEnabled(true);
          labelVStartCoordY.setEnabled(true);
          fieldVStartCoordY.setEnabled(true);
          labelVStartCoordZ.setEnabled(true);
          fieldVStartCoordZ.setEnabled(true);
        } else if (!existingVStartRadioButton.isSelected()) {
          newVStartRadioButton.setSelected(true);
        }
      }
    });
    newVStartRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex1.add(newVStartRadioButton);
    newVStartRadioButton.setBounds(5, 65, 130, 20);

    // use existing vertex 2 radio button
    existingVEndRadioButton = new JRadioButton();
    existingVEndRadioButton.setText(bundle.getString("dlgExisting"));
    existingVEndRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    existingVEndRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    existingVEndRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (existingVEndRadioButton.isSelected()) {
          newVEndRadioButton.setSelected(false);
          labelVEndCoordX.setEnabled(false);
          fieldVEndCoordX.setEnabled(false);
          labelVEndCoordY.setEnabled(false);
          fieldVEndCoordY.setEnabled(false);
          labelVEndCoordZ.setEnabled(false);
          fieldVEndCoordZ.setEnabled(false);
          labelVEndID.setEnabled(true);
          fieldVEndID.setEnabled(true);
        } else if (!newVEndRadioButton.isSelected()) {
          existingVEndRadioButton.setSelected(true);
        }
      }
    });
    existingVEndRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex2.add(existingVEndRadioButton);
    existingVEndRadioButton.setBounds(5, 15, 130, 20);

    // create new vertex 2 radio button
    newVEndRadioButton = new JRadioButton();
    newVEndRadioButton.setText(bundle.getString("dlgCreateNew"));
    newVEndRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    newVEndRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    newVEndRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (newVEndRadioButton.isSelected()) {
          existingVEndRadioButton.setSelected(false);
          labelVEndID.setEnabled(false);
          fieldVEndID.setEnabled(false);
          labelVEndCoordX.setEnabled(true);
          fieldVEndCoordX.setEnabled(true);
          labelVEndCoordY.setEnabled(true);
          fieldVEndCoordY.setEnabled(true);
          labelVEndCoordZ.setEnabled(true);
          fieldVEndCoordZ.setEnabled(true);
        } else if (!existingVEndRadioButton.isSelected()) {
          newVEndRadioButton.setSelected(true);
        }
      }
    });
    newVEndRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex2.add(newVEndRadioButton);
    newVEndRadioButton.setBounds(5, 65, 130, 20);

    // use existing vertex 3 radio button
    existingVControlRadioButton = new JRadioButton();
    existingVControlRadioButton.setText(bundle.getString("dlgExisting"));
    existingVControlRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    existingVControlRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    existingVControlRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (existingVControlRadioButton.isSelected()) {
          newVControlRadioButton.setSelected(false);
          labelVControlCoordX.setEnabled(false);
          fieldVControlCoordX.setEnabled(false);
          labelVControlCoordY.setEnabled(false);
          fieldVControlCoordY.setEnabled(false);
          labelVControlCoordZ.setEnabled(false);
          fieldVControlCoordZ.setEnabled(false);
          labelVControlID.setEnabled(true);
          fieldVControlID.setEnabled(true);
        } else if (!newVControlRadioButton.isSelected()) {
          existingVControlRadioButton.setSelected(true);
        }
      }
    });
    existingVControlRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex3.add(existingVControlRadioButton);
    existingVControlRadioButton.setBounds(5, 15, 130, 20);

    // create new vertex 3 radio button
    newVControlRadioButton = new JRadioButton();
    newVControlRadioButton.setText(bundle.getString("dlgCreateNew"));
    newVControlRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    newVControlRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    newVControlRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (newVControlRadioButton.isSelected()) {
          existingVControlRadioButton.setSelected(false);
          labelVControlID.setEnabled(false);
          fieldVControlID.setEnabled(false);
          labelVControlCoordX.setEnabled(true);
          fieldVControlCoordX.setEnabled(true);
          labelVControlCoordY.setEnabled(true);
          fieldVControlCoordY.setEnabled(true);
          labelVControlCoordZ.setEnabled(true);
          fieldVControlCoordZ.setEnabled(true);
        } else if (!existingVControlRadioButton.isSelected()) {
          newVControlRadioButton.setSelected(true);
        }
      }
    });
    newVControlRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex3.add(newVControlRadioButton);
    newVControlRadioButton.setBounds(5, 65, 130, 20);

    // initial selection on "existing vertices"
    newVStartRadioButton.setSelected(false);
    labelVStartCoordX.setEnabled(false);
    fieldVStartCoordX.setEnabled(false);
    labelVStartCoordY.setEnabled(false);
    fieldVStartCoordY.setEnabled(false);
    labelVStartCoordZ.setEnabled(false);
    fieldVStartCoordZ.setEnabled(false);
    existingVStartRadioButton.setSelected(true);
    labelVStartID.setEnabled(true);
    fieldVStartID.setEnabled(true);

    newVEndRadioButton.setSelected(false);
    labelVEndCoordX.setEnabled(false);
    fieldVEndCoordX.setEnabled(false);
    labelVEndCoordY.setEnabled(false);
    fieldVEndCoordY.setEnabled(false);
    labelVEndCoordZ.setEnabled(false);
    fieldVEndCoordZ.setEnabled(false);
    existingVEndRadioButton.setSelected(true);
    labelVEndID.setEnabled(true);
    fieldVEndID.setEnabled(true);

    newVControlRadioButton.setSelected(false);
    labelVControlCoordX.setEnabled(false);
    fieldVControlCoordX.setEnabled(false);
    labelVControlCoordY.setEnabled(false);
    fieldVControlCoordY.setEnabled(false);
    labelVControlCoordZ.setEnabled(false);
    fieldVControlCoordZ.setEnabled(false);
    existingVControlRadioButton.setSelected(true);
    labelVControlID.setEnabled(true);
    fieldVControlID.setEnabled(true);

    // initial: "close polygon" not selected and "make face" disabled
    closePolyCheckBox.setSelected(false);
    makeFaceCheckBox.setSelected(false);
    makeFaceCheckBox.setEnabled(false);

  } // end of initComponents1

  // ****************************************************************************

  /**
   * Initializes the components of the dialog if the model has not faces.
   * 
   */
  public void initComponents2() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(450, 238);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgDQCTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // panel vertex 1
    panelVertex1 = new JPanel();
    panelVertex1.setLayout(null);
    panelVertex1.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgStart"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertex1.setBounds(5, 5, 140, 170);
    getContentPane().add(panelVertex1);

    // label vertex 1 ID
    labelVStartID = new JLabel();
    labelVStartID.setText(bundle.getString("dlgVertexID"));
    labelVStartID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(labelVStartID);
    labelVStartID.setBounds(10, 38, 85, 25);

    // field vertex 1 ID
    fieldVStartID = new DecimalField();
    fieldVStartID.setText("0");
    fieldVStartID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(fieldVStartID);
    fieldVStartID.setBounds(100, 38, 30, 25);
    fieldVStartID.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldVStartID.setSelectionStart(0);
        fieldVStartID.setSelectionEnd(fieldVStartID.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });

    // label vertex 1 coordinate X
    labelVStartCoordX = new JLabel();
    labelVStartCoordX.setText(bundle.getString("dlgDQCX"));
    labelVStartCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(labelVStartCoordX);
    labelVStartCoordX.setBounds(10, 85, 65, 25);

    // field vertex 1 coordinate X
    fieldVStartCoordX = new DecimalField();
    fieldVStartCoordX.setText("0.0");
    fieldVStartCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(fieldVStartCoordX);
    fieldVStartCoordX.setBounds(80, 85, 50, 25);
    fieldVStartCoordX.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldVStartCoordX.setSelectionStart(0);
        fieldVStartCoordX.setSelectionEnd(fieldVStartCoordX.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });

    // label vertex 1 coordinate Y
    labelVStartCoordY = new JLabel();
    labelVStartCoordY.setText(bundle.getString("dlgDQCY"));
    labelVStartCoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(labelVStartCoordY);
    labelVStartCoordY.setBounds(10, 110, 65, 25);

    // field vertex 1 coordinate Y
    fieldVStartCoordY = new DecimalField();
    fieldVStartCoordY.setText("0.0");
    fieldVStartCoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(fieldVStartCoordY);
    fieldVStartCoordY.setBounds(80, 110, 50, 25);
    fieldVStartCoordY.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldVStartCoordY.setSelectionStart(0);
        fieldVStartCoordY.setSelectionEnd(fieldVStartCoordY.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });

    // label vertex 1 coordinate Z
    labelVStartCoordZ = new JLabel();
    labelVStartCoordZ.setText(bundle.getString("dlgDQCZ"));
    labelVStartCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(labelVStartCoordZ);
    labelVStartCoordZ.setBounds(10, 135, 65, 25);

    // field vertex 1 coordinate Z
    fieldVStartCoordZ = new DecimalField();
    fieldVStartCoordZ.setText("0.0");
    if (state.isZLocked()) {
      fieldVStartCoordZ.setText("" + state.getZ());
    }
    fieldVStartCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(fieldVStartCoordZ);
    fieldVStartCoordZ.setBounds(80, 135, 50, 25);
    fieldVStartCoordZ.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldVStartCoordZ.setSelectionStart(0);
        fieldVStartCoordZ.setSelectionEnd(fieldVStartCoordZ.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });

    // panel vertex 2
    panelVertex2 = new JPanel();
    panelVertex2.setLayout(null);
    panelVertex2.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgEnd"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertex2.setBounds(150, 5, 140, 170);
    getContentPane().add(panelVertex2);

    // label vertex 2 ID
    labelVEndID = new JLabel();
    labelVEndID.setText(bundle.getString("dlgVertexID"));
    labelVEndID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(labelVEndID);
    labelVEndID.setBounds(10, 38, 85, 25);

    // field vertex 2 ID
    fieldVEndID = new DecimalField();
    fieldVEndID.setText("0");
    fieldVEndID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(fieldVEndID);
    fieldVEndID.setBounds(100, 38, 30, 25);
    fieldVEndID.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldVEndID.setSelectionStart(0);
        fieldVEndID.setSelectionEnd(fieldVEndID.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });

    // label vertex 2 coordinate X
    labelVEndCoordX = new JLabel();
    labelVEndCoordX.setText(bundle.getString("dlgDQCX"));
    labelVEndCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(labelVEndCoordX);
    labelVEndCoordX.setBounds(10, 85, 65, 25);

    // field vertex 2 coordinate X
    fieldVEndCoordX = new DecimalField();
    fieldVEndCoordX.setText("0.0");
    fieldVEndCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(fieldVEndCoordX);
    fieldVEndCoordX.setBounds(80, 85, 50, 25);
    fieldVEndCoordX.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldVEndCoordX.setSelectionStart(0);
        fieldVEndCoordX.setSelectionEnd(fieldVEndCoordX.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });

    // label vertex 2 coordinate Y
    labelVEndCoordY = new JLabel();
    labelVEndCoordY.setText(bundle.getString("dlgDQCY"));
    labelVEndCoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(labelVEndCoordY);
    labelVEndCoordY.setBounds(10, 110, 65, 25);

    // field vertex 2 coordinate Y
    fieldVEndCoordY = new DecimalField();
    fieldVEndCoordY.setText("0.0");
    fieldVEndCoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(fieldVEndCoordY);
    fieldVEndCoordY.setBounds(80, 110, 50, 25);
    fieldVEndCoordY.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldVEndCoordY.setSelectionStart(0);
        fieldVEndCoordY.setSelectionEnd(fieldVEndCoordY.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });

    // label vertex 2 coordinate Z
    labelVEndCoordZ = new JLabel();
    labelVEndCoordZ.setText(bundle.getString("dlgDQCZ"));
    labelVEndCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(labelVEndCoordZ);
    labelVEndCoordZ.setBounds(10, 135, 65, 25);

    // field vertex 2 coordinate Z
    fieldVEndCoordZ = new DecimalField();
    fieldVEndCoordZ.setText("0.0");
    if (state.isZLocked()) {
      fieldVEndCoordZ.setText("" + state.getZ());
    }
    fieldVEndCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(fieldVEndCoordZ);
    fieldVEndCoordZ.setBounds(80, 135, 50, 25);
    fieldVEndCoordZ.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldVEndCoordZ.setSelectionStart(0);
        fieldVEndCoordZ.setSelectionEnd(fieldVEndCoordZ.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });

    // panel vertex 3
    panelVertex3 = new JPanel();
    panelVertex3.setLayout(null);
    panelVertex3.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDQCControl"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertex3.setBounds(295, 5, 140, 170);
    getContentPane().add(panelVertex3);

    // label vertex 3 ID
    labelVControlID = new JLabel();
    labelVControlID.setText(bundle.getString("dlgVertexID"));
    labelVControlID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(labelVControlID);
    labelVControlID.setBounds(10, 38, 85, 25);

    // field vertex 3 ID
    fieldVControlID = new DecimalField();
    fieldVControlID.setText("0");
    fieldVControlID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(fieldVControlID);
    fieldVControlID.setBounds(100, 38, 30, 25);
    fieldVControlID.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldVControlID.setSelectionStart(0);
        fieldVControlID.setSelectionEnd(fieldVControlID.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });

    // label vertex 3 coordinate X
    labelVControlCoordX = new JLabel();
    labelVControlCoordX.setText(bundle.getString("dlgDQCX"));
    labelVControlCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(labelVControlCoordX);
    labelVControlCoordX.setBounds(10, 85, 65, 25);

    // field vertex 3 coordinate X
    fieldVControlCoordX = new DecimalField();
    fieldVControlCoordX.setText("0.0");
    fieldVControlCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(fieldVControlCoordX);
    fieldVControlCoordX.setBounds(80, 85, 50, 25);
    fieldVControlCoordX.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldVControlCoordX.setSelectionStart(0);
        fieldVControlCoordX.setSelectionEnd(fieldVControlCoordX.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });

    // label vertex 3 coordinate Y
    labelVControlCoordY = new JLabel();
    labelVControlCoordY.setText(bundle.getString("dlgDQCY"));
    labelVControlCoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(labelVControlCoordY);
    labelVControlCoordY.setBounds(10, 110, 65, 25);

    // field vertex 3 coordinate Y
    fieldVControlCoordY = new DecimalField();
    fieldVControlCoordY.setText("0.0");
    fieldVControlCoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(fieldVControlCoordY);
    fieldVControlCoordY.setBounds(80, 110, 50, 25);
    fieldVControlCoordY.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldVControlCoordY.setSelectionStart(0);
        fieldVControlCoordY.setSelectionEnd(fieldVControlCoordY.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });

    // label vertex 3 coordinate Z
    labelVControlCoordZ = new JLabel();
    labelVControlCoordZ.setText(bundle.getString("dlgDQCZ"));
    labelVControlCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(labelVControlCoordZ);
    labelVControlCoordZ.setBounds(10, 135, 65, 25);

    // field vertex 3 coordinate Z
    fieldVControlCoordZ = new DecimalField();
    fieldVControlCoordZ.setText("0.0");
    if (state.isZLocked()) {
      fieldVControlCoordZ.setText("" + state.getZ());
    }
    fieldVControlCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(fieldVControlCoordZ);
    fieldVControlCoordZ.setBounds(80, 135, 50, 25);
    fieldVControlCoordZ.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldVControlCoordZ.setSelectionStart(0);
        fieldVControlCoordZ.setSelectionEnd(fieldVControlCoordZ.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });

    // ok button
    okButton = new JButton();
    okButton.setText("OK");
    okButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(okButton);
    okButton.setBounds(108, 180, 80, 25);
    okButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        boolean aux1 = false;
        boolean aux2 = false;

        try {
          if (existingVStartRadioButton.isSelected()) {
            vStartID = fieldVStartID.getText().trim();
            vStartCoords = dataStructure.getVertex(vStartID).getCoords();
          }
          if (existingVEndRadioButton.isSelected()) {
            vEndID = fieldVEndID.getText().trim();
            vEndCoords = dataStructure.getVertex(vEndID).getCoords();
          }
          if (existingVControlRadioButton.isSelected()) {
            vControlID = fieldVControlID.getText().trim();
            vControlCoords = dataStructure.getVertex(vControlID).getCoords();
          }
          aux1 = true;
        } catch (NullPointerException npe) {
          aux1 = false;
          vStartCoords = new IPoint3d(0, 0, 0);
          vEndCoords = new IPoint3d(0, 0, 0);
          vControlCoords = new IPoint3d(0, 0, 0);
        } catch (NumberFormatException nfe) {
          aux1 = false;
          vStartCoords = new IPoint3d(0, 0, 0);
          vEndCoords = new IPoint3d(0, 0, 0);
          vControlCoords = new IPoint3d(0, 0, 0);
        }

        try {
          if (newVEndRadioButton.isSelected()) {
            double x = Double.parseDouble(fieldVEndCoordX.getText());
            double y = Double.parseDouble(fieldVEndCoordY.getText());
            double z = Double.parseDouble(fieldVEndCoordZ.getText());
            vEndCoords = new IPoint3d(x, y, z);
          }

          if (newVStartRadioButton.isSelected()) {
            double x = Double.parseDouble(fieldVStartCoordX.getText());
            double y = Double.parseDouble(fieldVStartCoordY.getText());
            double z = Double.parseDouble(fieldVStartCoordZ.getText());
            vStartCoords = new IPoint3d(x, y, z);
          }

          if (newVControlRadioButton.isSelected()) {
            double x = Double.parseDouble(fieldVControlCoordX.getText());
            double y = Double.parseDouble(fieldVControlCoordY.getText());
            double z = Double.parseDouble(fieldVControlCoordZ.getText());
            vControlCoords = new IPoint3d(x, y, z);
          }
          aux2 = true;
        } catch (NullPointerException npe) {
          aux2 = false;
        } catch (NumberFormatException nfe) {
          aux2 = false;
        }

        if (aux1 & aux2 & (!vEndCoords.equals(vStartCoords)) & (!vEndCoords.equals(vControlCoords))
            & (!vStartCoords.equals(vControlCoords))) {
          if (dataStructure.getFacesList().size() != 0) {
            if ((dataStructure.getFacesList().getFirst().getId()) == null) {
              dataStructure.getFacesList().removeFirst();
            }

            ConstructVertex opMV = new ConstructVertex(dataStructure);
            if (newVStartRadioButton.isSelected()) {
              opMV.addVertex(vStartCoords);
              vStart = dataStructure.getVerticesList().getLast();
            } else {
              if (!dataStructure.getVertex(vStartID).isCtrlVertex()) {
                vStart = dataStructure.getVertex(vStartID);
              } else {
                opMV.addVertex(vStartCoords);
                vStart = dataStructure.getVerticesList().getLast();
              }
            }

            if (newVEndRadioButton.isSelected()) {
              opMV.addVertex(vEndCoords);
              vEnd = dataStructure.getVerticesList().getLast();
            } else {
              if (!dataStructure.getVertex(vEndID).isCtrlVertex()) {
                vEnd = dataStructure.getVertex(vEndID);
              } else {
                opMV.addVertex(vEndCoords);
                vEnd = dataStructure.getVerticesList().getLast();
              }
            }

            if (newVControlRadioButton.isSelected()) {
              opMV.addVertex(vControlCoords);
              vControl = dataStructure.getVerticesList().getLast();
              vControl.setCtrlVertex(true);
            } else {
              if (dataStructure.verifyEdge(vControlID)) {
                opMV.addVertex(vControlCoords);
                vControl = dataStructure.getVerticesList().getLast();
                vControl.setCtrlVertex(true);
              } else {
                vControl = dataStructure.getVertex(vControlID);
                vControl.setCtrlVertex(true);
              }
            }

          } else {
            InitHEDS opMVFS = new InitHEDS(dataStructure);

            if (newVStartRadioButton.isSelected()) {
              opMVFS.addVertex(vStartCoords);
              vStart = dataStructure.getVerticesList().getLast();
            } else {
              if (!dataStructure.getVertex(vStartID).isCtrlVertex()) {
                vStart = dataStructure.getVertex(vStartID);
              } else {
                opMVFS.addVertex(vStartCoords);
                vStart = dataStructure.getVerticesList().getLast();
              }
            }

            ConstructVertex opMV = new ConstructVertex(dataStructure);
            if (newVEndRadioButton.isSelected()) {
              opMV.addVertex(vEndCoords);
              vEnd = dataStructure.getVerticesList().getLast();
            } else {
              if (!dataStructure.getVertex(vEndID).isCtrlVertex()) {
                vEnd = dataStructure.getVertex(vEndID);
              } else {
                opMV.addVertex(vEndCoords);
                vEnd = dataStructure.getVerticesList().getLast();
              }
            }

            if (newVControlRadioButton.isSelected()) {
              opMV.addVertex(vControlCoords);
              vControl = dataStructure.getVerticesList().getLast();
              vControl.setCtrlVertex(true);
            } else {
              if (dataStructure.verifyEdge(vControlID)) {
                opMV.addVertex(vControlCoords);
                vControl = dataStructure.getVerticesList().getLast();
                vControl.setCtrlVertex(true);
              } else {
                vControl = dataStructure.getVertex(vControlID);
                vControl.setCtrlVertex(true);
              }
            }
          }

          create();
          clearAll();
          repaintAll();
        } else {
          JOptionPane.showMessageDialog(intFrame,
              bundle.getString("dlgDQError1") + bundle.getString("dlgDQError2") + bundle.getString("dlgDQError3"),
              bundle.getString("dlgDQError"), 2);
        }
      }
    });
    getRootPane().setDefaultButton(okButton);

    // close button
    closeButton = new JButton();
    closeButton.setText(bundle.getString("dlgClose"));
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(closeButton);
    closeButton.setBounds(253, 180, 80, 25);
    closeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        clearAll();
        close();
      }
    });

    // use existing vertex 1 radio button
    existingVStartRadioButton = new JRadioButton();
    existingVStartRadioButton.setText(bundle.getString("dlgDQDExisting"));
    existingVStartRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    existingVStartRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    existingVStartRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (existingVStartRadioButton.isSelected()) {
          newVStartRadioButton.setSelected(false);
          labelVStartCoordX.setEnabled(false);
          fieldVStartCoordX.setEnabled(false);
          labelVStartCoordY.setEnabled(false);
          fieldVStartCoordY.setEnabled(false);
          labelVStartCoordZ.setEnabled(false);
          fieldVStartCoordZ.setEnabled(false);
          labelVStartID.setEnabled(true);
          fieldVStartID.setEnabled(true);
        } else if (!newVStartRadioButton.isSelected()) {
          existingVStartRadioButton.setSelected(true);
        }
      }
    });
    existingVStartRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex1.add(existingVStartRadioButton);
    existingVStartRadioButton.setBounds(5, 15, 130, 20);

    // create new vertex 1 radio button
    newVStartRadioButton = new JRadioButton();
    newVStartRadioButton.setText(bundle.getString("dlgCreateNew"));
    newVStartRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    newVStartRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    newVStartRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (newVStartRadioButton.isSelected()) {
          existingVStartRadioButton.setSelected(false);
          labelVStartID.setEnabled(false);
          fieldVStartID.setEnabled(false);
          labelVStartCoordX.setEnabled(true);
          fieldVStartCoordX.setEnabled(true);
          labelVStartCoordY.setEnabled(true);
          fieldVStartCoordY.setEnabled(true);
          labelVStartCoordZ.setEnabled(true);
          fieldVStartCoordZ.setEnabled(true);
        } else if (!existingVStartRadioButton.isSelected()) {
          newVStartRadioButton.setSelected(true);
        }
      }
    });
    newVStartRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex1.add(newVStartRadioButton);
    newVStartRadioButton.setBounds(5, 65, 130, 20);

    // use existing vertex 2 radio button
    existingVEndRadioButton = new JRadioButton();
    existingVEndRadioButton.setText(bundle.getString("dlgDQDExisting"));
    existingVEndRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    existingVEndRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    existingVEndRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (existingVEndRadioButton.isSelected()) {
          newVEndRadioButton.setSelected(false);
          labelVEndCoordX.setEnabled(false);
          fieldVEndCoordX.setEnabled(false);
          labelVEndCoordY.setEnabled(false);
          fieldVEndCoordY.setEnabled(false);
          labelVEndCoordZ.setEnabled(false);
          fieldVEndCoordZ.setEnabled(false);
          labelVEndID.setEnabled(true);
          fieldVEndID.setEnabled(true);
        } else if (!newVEndRadioButton.isSelected()) {
          existingVEndRadioButton.setSelected(true);
        }
      }
    });
    existingVEndRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex2.add(existingVEndRadioButton);
    existingVEndRadioButton.setBounds(5, 15, 130, 20);

    // create new vertex 2 radio button
    newVEndRadioButton = new JRadioButton();
    newVEndRadioButton.setText(bundle.getString("dlgCreateNew"));
    newVEndRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    newVEndRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    newVEndRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (newVEndRadioButton.isSelected()) {
          existingVEndRadioButton.setSelected(false);
          labelVEndID.setEnabled(false);
          fieldVEndID.setEnabled(false);
          labelVEndCoordX.setEnabled(true);
          fieldVEndCoordX.setEnabled(true);
          labelVEndCoordY.setEnabled(true);
          fieldVEndCoordY.setEnabled(true);
          labelVEndCoordZ.setEnabled(true);
          fieldVEndCoordZ.setEnabled(true);
        } else if (!existingVEndRadioButton.isSelected()) {
          newVEndRadioButton.setSelected(true);
        }
      }
    });
    newVEndRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex2.add(newVEndRadioButton);
    newVEndRadioButton.setBounds(5, 65, 130, 20);

    // use existing vertex 3 radio button
    existingVControlRadioButton = new JRadioButton();
    existingVControlRadioButton.setText(bundle.getString("dlgDQDExisting"));
    existingVControlRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    existingVControlRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    existingVControlRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (existingVControlRadioButton.isSelected()) {
          newVControlRadioButton.setSelected(false);
          labelVControlCoordX.setEnabled(false);
          fieldVControlCoordX.setEnabled(false);
          labelVControlCoordY.setEnabled(false);
          fieldVControlCoordY.setEnabled(false);
          labelVControlCoordZ.setEnabled(false);
          fieldVControlCoordZ.setEnabled(false);
          labelVControlID.setEnabled(true);
          fieldVControlID.setEnabled(true);
        } else if (!newVControlRadioButton.isSelected()) {
          existingVControlRadioButton.setSelected(true);
        }
      }
    });
    existingVControlRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex3.add(existingVControlRadioButton);
    existingVControlRadioButton.setBounds(5, 15, 130, 20);

    // create new vertex 3 radio button
    newVControlRadioButton = new JRadioButton();
    newVControlRadioButton.setText(bundle.getString("dlgCreateNew"));
    newVControlRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    newVControlRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    newVControlRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (newVControlRadioButton.isSelected()) {
          existingVControlRadioButton.setSelected(false);
          labelVControlID.setEnabled(false);
          fieldVControlID.setEnabled(false);
          labelVControlCoordX.setEnabled(true);
          fieldVControlCoordX.setEnabled(true);
          labelVControlCoordY.setEnabled(true);
          fieldVControlCoordY.setEnabled(true);
          labelVControlCoordZ.setEnabled(true);
          fieldVControlCoordZ.setEnabled(true);
        } else if (!existingVControlRadioButton.isSelected()) {
          newVControlRadioButton.setSelected(true);
        }
      }
    });
    newVControlRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex3.add(newVControlRadioButton);
    newVControlRadioButton.setBounds(5, 65, 130, 20);

    // initial selection on "existing vertices"
    newVStartRadioButton.setSelected(false);
    labelVStartCoordX.setEnabled(false);
    fieldVStartCoordX.setEnabled(false);
    labelVStartCoordY.setEnabled(false);
    fieldVStartCoordY.setEnabled(false);
    labelVStartCoordZ.setEnabled(false);
    fieldVStartCoordZ.setEnabled(false);
    existingVStartRadioButton.setSelected(true);
    labelVStartID.setEnabled(true);
    fieldVStartID.setEnabled(true);

    newVEndRadioButton.setSelected(false);
    labelVEndCoordX.setEnabled(false);
    fieldVEndCoordX.setEnabled(false);
    labelVEndCoordY.setEnabled(false);
    fieldVEndCoordY.setEnabled(false);
    labelVEndCoordZ.setEnabled(false);
    fieldVEndCoordZ.setEnabled(false);
    existingVEndRadioButton.setSelected(true);
    labelVEndID.setEnabled(true);
    fieldVEndID.setEnabled(true);

    newVControlRadioButton.setSelected(false);
    labelVControlCoordX.setEnabled(false);
    fieldVControlCoordX.setEnabled(false);
    labelVControlCoordY.setEnabled(false);
    fieldVControlCoordY.setEnabled(false);
    labelVControlCoordZ.setEnabled(false);
    fieldVControlCoordZ.setEnabled(false);
    existingVControlRadioButton.setSelected(true);
    labelVControlID.setEnabled(true);
    fieldVControlID.setEnabled(true);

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
   * This method creates the new edge.
   */
  private void create() {
    if ((vStart != vEnd) & (vStart != null) & (vEnd != null)) {
      QuadraticCurve curve = new QuadraticCurve(vStart.getCoords(), vControl.getCoords(), vEnd.getCoords());

      ConstructEdge opME = new ConstructEdge(dataStructure);
      opME.addEdge(vStart, vEnd, vControl, null, curve);
      controller.setModel(dataStructure);
      if (dataStructure.getFacesList().size() != 0) {
        if ((dataStructure.getFacesList().getFirst().getId()) == null) {
          dataStructure.getFacesList().removeFirst();
        }
      }
      da.recompose();
      da.display();
    }

    if (hasFaces) {
      if (makeFaceCheckBox.isSelected()) {
        makeFace();
      } else if (closePolyCheckBox.isSelected()) {
        closePoly();
      }
    }
  }

  /**
   * Clears and repaints all fields.
   */
  private void repaintAll() {
    fieldVStartCoordX.setText("0.0");
    fieldVStartCoordY.setText("0.0");
    fieldVStartCoordZ.setText("0.0");
    if (state.isZLocked()) {
      fieldVStartCoordZ.setText("" + state.getZ());
    }
    fieldVStartID.setText("0");
    fieldVEndCoordX.setText("0.0");
    fieldVEndCoordY.setText("0.0");
    fieldVEndCoordZ.setText("0.0");
    if (state.isZLocked()) {
      fieldVEndCoordZ.setText("" + state.getZ());
    }
    fieldVEndID.setText("0");
    fieldVControlCoordX.setText("0.0");
    fieldVControlCoordY.setText("0.0");
    fieldVControlCoordZ.setText("0.0");
    if (state.isZLocked()) {
      fieldVControlCoordZ.setText("" + state.getZ());
    }
    fieldVControlID.setText("0");

    fieldVStartCoordX.repaint();
    fieldVStartCoordY.repaint();
    fieldVStartCoordZ.repaint();
    fieldVStartID.repaint();
    fieldVEndCoordX.repaint();
    fieldVEndCoordY.repaint();
    fieldVEndCoordZ.repaint();
    fieldVEndID.repaint();
    fieldVControlCoordX.repaint();
    fieldVControlCoordY.repaint();
    fieldVControlCoordZ.repaint();
    if (state.isZLocked()) {
      fieldVControlCoordZ.setText("" + state.getZ());
    }
    fieldVControlID.repaint();

    da.recompose();
    da.display();
  }

  /**
   * Clears the initial variables.
   */
  private void clearAll() {
    vStartCoords = null;
    vEndCoords = null;
    vControlCoords = null;
    vStart = null;
    vEnd = null;
    vControl = null;
  }

  /**
   * Closes the polygon as a circular region.
   */
  private void closePoly() {
    dataStructure.getVertex(vControlCoords).setCtrlVertex(false);

    ConstructEdge opME = new ConstructEdge(dataStructure);
    ConstructVertex opMV = new ConstructVertex(dataStructure);
    opMV.addVertex(vControl.getCoords());
    opME.addEdge(vStart, dataStructure.getVerticesList().getLast());
    opME.addEdge(vEnd, dataStructure.getVerticesList().getLast());
    controller.setModel(dataStructure);
    da.recompose();
    da.display();
  }

  /**
   * Makes a face using the circular region.
   */
  private void makeFace() {
    dataStructure.getVertex(vControlCoords).setCtrlVertex(false);

    if (dataStructure.verifyEdge(vStart, vControl) && dataStructure.verifyEdge(vEnd, vControl)) {
      ConstructEdge opME = new ConstructEdge(dataStructure);
      opME.addEdge(vStart, vControl);
      opME.addEdge(vEnd, vControl);
      controller.setModel(dataStructure);
      da.recompose();
      da.display();
    } else {
      // JOptionPane.showMessageDialog(intFrame, opME.getMessage(),
      // "Ooops...", 2);
    }

    ArrayList<Edge> eList = new ArrayList<Edge>();
    int i = dataStructure.getEdgesList().size();
    eList.add(dataStructure.getEdgesList().get(i - 1));
    eList.add(dataStructure.getEdgesList().get(i - 2));
    eList.add(dataStructure.getEdgesList().get(i - 3));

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
  }

} // end
