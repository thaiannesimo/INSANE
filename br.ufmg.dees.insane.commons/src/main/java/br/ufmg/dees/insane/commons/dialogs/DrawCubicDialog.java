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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.InitHeds;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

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
 * @since 12 dez 2008
 */
public class DrawCubicDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  // labels
  private JLabel labelVStartId;
  private JLabel labelVStartCoordX;
  private JLabel labelVStartCoordY;
  private JLabel labelVStartCoordZ;
  private JLabel labelVEndId;
  private JLabel labelVEndCoordX;
  private JLabel labelVEndCoordY;
  private JLabel labelVEndCoordZ;
  private JLabel labelVControl1Id;
  private JLabel labelVControl1CoordX;
  private JLabel labelVControl1CoordY;
  private JLabel labelVControl1CoordZ;
  private JLabel labelVControl2Id;
  private JLabel labelVControl2CoordX;
  private JLabel labelVControl2CoordY;
  private JLabel labelVControl2CoordZ;

  // fields
  private DecimalField fieldVStartId;
  private DecimalField fieldVStartCoordX;
  private DecimalField fieldVStartCoordY;
  private DecimalField fieldVStartCoordZ;
  private DecimalField fieldVEndId;
  private DecimalField fieldVEndCoordX;
  private DecimalField fieldVEndCoordY;
  private DecimalField fieldVEndCoordZ;
  private DecimalField fieldVControl1Id;
  private DecimalField fieldVControl1CoordX;
  private DecimalField fieldVControl1CoordY;
  private DecimalField fieldVControl1CoordZ;
  private DecimalField fieldVControl2Id;
  private DecimalField fieldVControl2CoordX;
  private DecimalField fieldVControl2CoordY;
  private DecimalField fieldVControl2CoordZ;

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
  private JRadioButton existingVControl1RadioButton;
  private JRadioButton newVControl1RadioButton;
  private JRadioButton existingVControl2RadioButton;
  private JRadioButton newVControl2RadioButton;

  // panels
  private JPanel panelVertex1;
  private JPanel panelVertex2;
  private JPanel panelVertex3;
  private JPanel panelVertex4;

  private InternalInterface intFrame;
  private HalfEdgeDataStructure dataStructure;
  private Controller controller;
  private DrawingArea da;
  private ViewState state;
  private ResourceBundle bundle;

  private String vStartId;
  private IPoint3d vStartCoords;
  private Vertex vStart;
  private String vEndId;
  private IPoint3d vEndCoords;
  private Vertex vEnd;
  private String vControl1Id;
  private IPoint3d vControl1Coords;
  private Vertex vControl1;
  private String vControl2Id;
  private IPoint3d vControl2Coords;
  private Vertex vControl2;
  private boolean hasFaces;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   * @param hasFaces a boolean indicating whether the model has faces or not
   */
  public DrawCubicDialog(InternalInterface parent, boolean modal, boolean hasFaces) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    this.state = ((IView) this.intFrame.getView()).getViewState();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJogl",
        intFrame.getOwner().getLocale());
    this.hasFaces = hasFaces;
    if (hasFaces) {
      initComponents1();
    } else {
      initComponents2();
    }
  }

  /**
   * Initializes the components of the dialog if the model has faces.
   * 
   */
  public void initComponents1() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(593, 268);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgDCCTitle"));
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

    // label vertex 1 Id
    labelVStartId = new JLabel();
    labelVStartId.setText(bundle.getString("dlgVertexId"));
    labelVStartId.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(labelVStartId);
    labelVStartId.setBounds(10, 38, 65, 25);

    // field vertex 1 Id
    fieldVStartId = new DecimalField();
    fieldVStartId.setText("0");
    fieldVStartId.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(fieldVStartId);
    fieldVStartId.setBounds(80, 38, 50, 25);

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

    // label vertex 2 Id
    labelVEndId = new JLabel();
    labelVEndId.setText(bundle.getString("dlgVertexId"));
    labelVEndId.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(labelVEndId);
    labelVEndId.setBounds(10, 38, 65, 25);

    // field vertex 2 Id
    fieldVEndId = new DecimalField();
    fieldVEndId.setText("0");
    fieldVEndId.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(fieldVEndId);
    fieldVEndId.setBounds(80, 38, 50, 25);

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
    panelVertex3.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDCCControl1"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertex3.setBounds(295, 5, 140, 170);
    getContentPane().add(panelVertex3);

    // label vertex 3 Id
    labelVControl1Id = new JLabel();
    labelVControl1Id.setText(bundle.getString("dlgVertexId"));
    labelVControl1Id.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(labelVControl1Id);
    labelVControl1Id.setBounds(10, 38, 65, 25);

    // field vertex 3 Id
    fieldVControl1Id = new DecimalField();
    fieldVControl1Id.setText("0");
    fieldVControl1Id.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(fieldVControl1Id);
    fieldVControl1Id.setBounds(80, 38, 50, 25);

    // label vertex 3 coordinate X
    labelVControl1CoordX = new JLabel();
    labelVControl1CoordX.setText(bundle.getString("dlgCoordX"));
    labelVControl1CoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(labelVControl1CoordX);
    labelVControl1CoordX.setBounds(10, 85, 65, 25);

    // field vertex 3 coordinate X
    fieldVControl1CoordX = new DecimalField();
    fieldVControl1CoordX.setText("0.0");
    fieldVControl1CoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(fieldVControl1CoordX);
    fieldVControl1CoordX.setBounds(80, 85, 50, 25);

    // label vertex 3 coordinate Y
    labelVControl1CoordY = new JLabel();
    labelVControl1CoordY.setText(bundle.getString("dlgCoordY"));
    labelVControl1CoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(labelVControl1CoordY);
    labelVControl1CoordY.setBounds(10, 110, 65, 25);

    // field vertex 3 coordinate Y
    fieldVControl1CoordY = new DecimalField();
    fieldVControl1CoordY.setText("0.0");
    fieldVControl1CoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(fieldVControl1CoordY);
    fieldVControl1CoordY.setBounds(80, 110, 50, 25);

    // label vertex 3 coordinate Z
    labelVControl1CoordZ = new JLabel();
    labelVControl1CoordZ.setText(bundle.getString("dlgCoordZ"));
    labelVControl1CoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(labelVControl1CoordZ);
    labelVControl1CoordZ.setBounds(10, 135, 65, 25);

    // field vertex 3 coordinate Z
    fieldVControl1CoordZ = new DecimalField();
    fieldVControl1CoordZ.setText("0.0");
    if (state.isZLocked()) {
      fieldVControl1CoordZ.setText("" + state.getZ());
    }
    fieldVControl1CoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(fieldVControl1CoordZ);
    fieldVControl1CoordZ.setBounds(80, 135, 50, 25);

    // panel vertex 4
    panelVertex4 = new JPanel();
    panelVertex4.setLayout(null);
    panelVertex4.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDCCControl2"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertex4.setBounds(440, 5, 140, 170);
    getContentPane().add(panelVertex4);

    // label vertex 4 Id
    labelVControl2Id = new JLabel();
    labelVControl2Id.setText(bundle.getString("dlgVertexId"));
    labelVControl2Id.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex4.add(labelVControl2Id);
    labelVControl2Id.setBounds(10, 38, 65, 25);

    // field vertex 4 Id
    fieldVControl2Id = new DecimalField();
    fieldVControl2Id.setText("0");
    fieldVControl2Id.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex4.add(fieldVControl2Id);
    fieldVControl2Id.setBounds(80, 38, 50, 25);

    // label vertex 4 coordinate X
    labelVControl2CoordX = new JLabel();
    labelVControl2CoordX.setText(bundle.getString("dlgCoordX"));
    labelVControl2CoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex4.add(labelVControl2CoordX);
    labelVControl2CoordX.setBounds(10, 85, 65, 25);

    // field vertex 4 coordinate X
    fieldVControl2CoordX = new DecimalField();
    fieldVControl2CoordX.setText("0.0");
    fieldVControl2CoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex4.add(fieldVControl2CoordX);
    fieldVControl2CoordX.setBounds(80, 85, 50, 25);

    // label vertex 4 coordinate Y
    labelVControl2CoordY = new JLabel();
    labelVControl2CoordY.setText(bundle.getString("dlgCoordY"));
    labelVControl2CoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex4.add(labelVControl2CoordY);
    labelVControl2CoordY.setBounds(10, 110, 65, 25);

    // field vertex 4 coordinate Y
    fieldVControl2CoordY = new DecimalField();
    fieldVControl2CoordY.setText("0.0");
    fieldVControl2CoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex4.add(fieldVControl2CoordY);
    fieldVControl2CoordY.setBounds(80, 110, 50, 25);

    // label vertex 4 coordinate Z
    labelVControl2CoordZ = new JLabel();
    labelVControl2CoordZ.setText(bundle.getString("dlgCoordZ"));
    labelVControl2CoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex4.add(labelVControl2CoordZ);
    labelVControl2CoordZ.setBounds(10, 135, 65, 25);

    // field vertex 4 coordinate Z
    fieldVControl2CoordZ = new DecimalField();
    fieldVControl2CoordZ.setText("0.0");
    if (state.isZLocked()) {
      fieldVControl2CoordZ.setText("" + state.getZ());
    }
    fieldVControl2CoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex4.add(fieldVControl2CoordZ);
    fieldVControl2CoordZ.setBounds(80, 135, 50, 25);

    // ok button
    okButton = new JButton();
    okButton.setText("OK");
    okButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(okButton);
    okButton.setBounds(178, 210, 80, 25);
    okButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        if (existingVStartRadioButton.isSelected()) {
          // vStart = null;
          vStartId = fieldVStartId.getText().trim();
          vStart = dataStructure.getVertex(vStartId);
        }
        if (existingVEndRadioButton.isSelected()) {
          // vEnd = null;
          vEndId = fieldVEndId.getText().trim();
          vEnd = dataStructure.getVertex(vEndId);
        }
        if (existingVControl1RadioButton.isSelected()) {
          // vControl1 = null;
          vControl1Id = fieldVControl1Id.getText().trim();
          vControl1 = dataStructure.getVertex(vControl1Id);
          dataStructure.getVertex(vControl1Id).setCtrlVertex(true);
          dataStructure.getVertex(vControl1Id).setNotMovable(false);
        }
        if (existingVControl2RadioButton.isSelected()) {
          // vControl2 = null;
          vControl2Id = fieldVControl2Id.getText().trim();
          vControl2 = dataStructure.getVertex(vControl2Id);
          dataStructure.getVertex(vControl2Id).setCtrlVertex(true);
          dataStructure.getVertex(vControl2Id).setNotMovable(false);
        }
        if (newVStartRadioButton.isSelected()) {
          double x = Double.parseDouble(fieldVStartCoordX.getText());
          double y = Double.parseDouble(fieldVStartCoordY.getText());
          double z = Double.parseDouble(fieldVStartCoordZ.getText());

          vStartCoords = new IPoint3d(x, y, z);

          if (dataStructure.getVerticesList().size() == 0) {
            InitHeds opMvFs = new InitHeds(dataStructure);
            opMvFs.addVertex(vStartCoords);
          } else {
            if (dataStructure.getFacesList().size() != 0) {
              if ((dataStructure.getFacesList().getFirst().getId()) == null) {
                dataStructure.getFacesList().removeFirst();
              }
            }

            if (dataStructure.verifyVertex(vStartCoords)) {
              ConstructVertex opMv = new ConstructVertex(dataStructure);
              opMv.addVertex(vStartCoords);
            } else {
              // JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgVertexExists"), "Ooops...", 2);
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
            InitHeds opMvFs = new InitHeds(dataStructure);
            opMvFs.addVertex(vEndCoords);
          } else {
            if (dataStructure.getFacesList().size() != 0) {
              if ((dataStructure.getFacesList().getFirst().getId()) == null) {
                dataStructure.getFacesList().removeFirst();
              }
            }

            if (dataStructure.verifyVertex(vEndCoords)) {
              ConstructVertex opMv = new ConstructVertex(dataStructure);
              opMv.addVertex(vEndCoords);
            } else {
              // JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgVertexExists"), "Ooops...", 2);
            }
          }
          vEnd = dataStructure.getVertex(vEndCoords);
        }
        if (newVControl1RadioButton.isSelected()) {
          double x = Double.parseDouble(fieldVControl1CoordX.getText());
          double y = Double.parseDouble(fieldVControl1CoordY.getText());
          double z = Double.parseDouble(fieldVControl1CoordZ.getText());

          vControl1Coords = new IPoint3d(x, y, z);
          if (dataStructure.getVerticesList().size() == 0) {
            InitHeds opMvFs = new InitHeds(dataStructure);
            opMvFs.addVertex(vControl1Coords);
            dataStructure.getVertex(vControl1Coords).setCtrlVertex(true);
            dataStructure.getVertex(vControl1Coords).setNotMovable(false);
          } else {
            if (dataStructure.getFacesList().size() != 0) {
              if ((dataStructure.getFacesList().getFirst().getId()) == null) {
                dataStructure.getFacesList().removeFirst();
              }
            }

            if (dataStructure.verifyVertex(vControl1Coords)) {
              ConstructVertex opMv = new ConstructVertex(dataStructure);
              opMv.addVertex(vControl1Coords);
            } else {
              // JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgVertexExists"), "Ooops...", 2);
            }
          }
          vControl1 = dataStructure.getVertex(vControl1Coords);
          dataStructure.getVertex(vControl1Coords).setCtrlVertex(true);
        }
        if (newVControl2RadioButton.isSelected()) {
          double x = Double.parseDouble(fieldVControl2CoordX.getText());
          double y = Double.parseDouble(fieldVControl2CoordY.getText());
          double z = Double.parseDouble(fieldVControl2CoordZ.getText());

          vControl2Coords = new IPoint3d(x, y, z);
          if (dataStructure.getVerticesList().size() == 0) {
            InitHeds opMvFs = new InitHeds(dataStructure);
            opMvFs.addVertex(vControl2Coords);
            dataStructure.getVertex(vControl2Coords).setCtrlVertex(true);
            dataStructure.getVertex(vControl2Coords).setNotMovable(false);
          } else {
            if (dataStructure.getFacesList().size() != 0) {
              if ((dataStructure.getFacesList().getFirst().getId()) == null) {
                dataStructure.getFacesList().removeFirst();
              }
            }

            if (dataStructure.verifyVertex(vControl2Coords)) {
              ConstructVertex opMv = new ConstructVertex(dataStructure);
              opMv.addVertex(vControl2Coords);
            } else {
              // JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgVertexExists"), "Ooops...", 2);
            }
          }
          vControl2 = dataStructure.getVertex(vControl2Coords);
          dataStructure.getVertex(vControl2Coords).setCtrlVertex(true);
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
    closeButton.setBounds(323, 210, 80, 25);
    closeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        clearAll();
        close();
      }
    });

    // "close polygon?" check box
    closePolyCheckBox = new JCheckBox();
    closePolyCheckBox.setText(bundle.getString("dlgDCCClosePoly"));
    closePolyCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(closePolyCheckBox);
    closePolyCheckBox.setBounds(10, 180, 370, 25);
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
    makeFaceCheckBox.setBounds(420, 180, 250, 25);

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
          labelVStartId.setEnabled(true);
          fieldVStartId.setEnabled(true);
        } else if (!existingVStartRadioButton.isSelected()) {
          newVStartRadioButton.setSelected(true);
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
          labelVStartId.setEnabled(false);
          fieldVStartId.setEnabled(false);
          labelVStartCoordX.setEnabled(true);
          fieldVStartCoordX.setEnabled(true);
          labelVStartCoordY.setEnabled(true);
          fieldVStartCoordY.setEnabled(true);
          labelVStartCoordZ.setEnabled(true);
          fieldVStartCoordZ.setEnabled(true);
        } else if (!newVStartRadioButton.isSelected()) {
          existingVStartRadioButton.setSelected(true);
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
          labelVEndId.setEnabled(true);
          fieldVEndId.setEnabled(true);
        } else if (!existingVEndRadioButton.isSelected()) {
          newVEndRadioButton.setSelected(true);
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
          labelVEndId.setEnabled(false);
          fieldVEndId.setEnabled(false);
          labelVEndCoordX.setEnabled(true);
          fieldVEndCoordX.setEnabled(true);
          labelVEndCoordY.setEnabled(true);
          fieldVEndCoordY.setEnabled(true);
          labelVEndCoordZ.setEnabled(true);
          fieldVEndCoordZ.setEnabled(true);
        } else if (!newVEndRadioButton.isSelected()) {
          existingVEndRadioButton.setSelected(true);
        }
      }
    });
    newVEndRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex2.add(newVEndRadioButton);
    newVEndRadioButton.setBounds(5, 65, 130, 20);

    // use existing vertex 3 radio button
    existingVControl1RadioButton = new JRadioButton();
    existingVControl1RadioButton.setText(bundle.getString("dlgExisting"));
    existingVControl1RadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    existingVControl1RadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    existingVControl1RadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (existingVControl1RadioButton.isSelected()) {
          newVControl1RadioButton.setSelected(false);
          labelVControl1CoordX.setEnabled(false);
          fieldVControl1CoordX.setEnabled(false);
          labelVControl1CoordY.setEnabled(false);
          fieldVControl1CoordY.setEnabled(false);
          labelVControl1CoordZ.setEnabled(false);
          fieldVControl1CoordZ.setEnabled(false);
          labelVControl1Id.setEnabled(true);
          fieldVControl1Id.setEnabled(true);
        } else if (!existingVControl1RadioButton.isSelected()) {
          newVControl1RadioButton.setSelected(true);
        }
      }
    });
    existingVControl1RadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex3.add(existingVControl1RadioButton);
    existingVControl1RadioButton.setBounds(5, 15, 130, 20);

    // create new vertex 3 radio button
    newVControl1RadioButton = new JRadioButton();
    newVControl1RadioButton.setText(bundle.getString("dlgCreateNew"));
    newVControl1RadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    newVControl1RadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    newVControl1RadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (newVControl1RadioButton.isSelected()) {
          existingVControl1RadioButton.setSelected(false);
          labelVControl1Id.setEnabled(false);
          fieldVControl1Id.setEnabled(false);
          labelVControl1CoordX.setEnabled(true);
          fieldVControl1CoordX.setEnabled(true);
          labelVControl1CoordY.setEnabled(true);
          fieldVControl1CoordY.setEnabled(true);
          labelVControl1CoordZ.setEnabled(true);
          fieldVControl1CoordZ.setEnabled(true);
        } else if (!newVControl1RadioButton.isSelected()) {
          existingVControl1RadioButton.setSelected(true);
        }
      }
    });
    newVControl1RadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex3.add(newVControl1RadioButton);
    newVControl1RadioButton.setBounds(5, 65, 130, 20);

    // use existing vertex 4 radio button
    existingVControl2RadioButton = new JRadioButton();
    existingVControl2RadioButton.setText(bundle.getString("dlgExisting"));
    existingVControl2RadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    existingVControl2RadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    existingVControl2RadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (existingVControl2RadioButton.isSelected()) {
          newVControl2RadioButton.setSelected(false);
          labelVControl2CoordX.setEnabled(false);
          fieldVControl2CoordX.setEnabled(false);
          labelVControl2CoordY.setEnabled(false);
          fieldVControl2CoordY.setEnabled(false);
          labelVControl2CoordZ.setEnabled(false);
          fieldVControl2CoordZ.setEnabled(false);
          labelVControl2Id.setEnabled(true);
          fieldVControl2Id.setEnabled(true);
        } else if (!existingVControl2RadioButton.isSelected()) {
          newVControl2RadioButton.setSelected(true);
        }
      }
    });
    existingVControl2RadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex4.add(existingVControl2RadioButton);
    existingVControl2RadioButton.setBounds(5, 15, 130, 20);

    // create new vertex 4 radio button
    newVControl2RadioButton = new JRadioButton();
    newVControl2RadioButton.setText(bundle.getString("dlgCreateNew"));
    newVControl2RadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    newVControl2RadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    newVControl2RadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (newVControl2RadioButton.isSelected()) {
          existingVControl2RadioButton.setSelected(false);
          labelVControl2Id.setEnabled(false);
          fieldVControl2Id.setEnabled(false);
          labelVControl2CoordX.setEnabled(true);
          fieldVControl2CoordX.setEnabled(true);
          labelVControl2CoordY.setEnabled(true);
          fieldVControl2CoordY.setEnabled(true);
          labelVControl2CoordZ.setEnabled(true);
          fieldVControl2CoordZ.setEnabled(true);
        } else if (!newVControl2RadioButton.isSelected()) {
          existingVControl2RadioButton.setSelected(true);
        }
      }
    });
    newVControl2RadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex4.add(newVControl2RadioButton);
    newVControl2RadioButton.setBounds(5, 65, 130, 20);

    // initial selection on "existing vertices"
    newVStartRadioButton.setSelected(false);
    labelVStartCoordX.setEnabled(false);
    fieldVStartCoordX.setEnabled(false);
    labelVStartCoordY.setEnabled(false);
    fieldVStartCoordY.setEnabled(false);
    labelVStartCoordZ.setEnabled(false);
    fieldVStartCoordZ.setEnabled(false);
    existingVStartRadioButton.setSelected(true);
    labelVStartId.setEnabled(true);
    fieldVStartId.setEnabled(true);

    newVEndRadioButton.setSelected(false);
    labelVEndCoordX.setEnabled(false);
    fieldVEndCoordX.setEnabled(false);
    labelVEndCoordY.setEnabled(false);
    fieldVEndCoordY.setEnabled(false);
    labelVEndCoordZ.setEnabled(false);
    fieldVEndCoordZ.setEnabled(false);
    existingVEndRadioButton.setSelected(true);
    labelVEndId.setEnabled(true);
    fieldVEndId.setEnabled(true);

    newVControl1RadioButton.setSelected(false);
    labelVControl1CoordX.setEnabled(false);
    fieldVControl1CoordX.setEnabled(false);
    labelVControl1CoordY.setEnabled(false);
    fieldVControl1CoordY.setEnabled(false);
    labelVControl1CoordZ.setEnabled(false);
    fieldVControl1CoordZ.setEnabled(false);
    existingVControl1RadioButton.setSelected(true);
    labelVControl1Id.setEnabled(true);
    fieldVControl1Id.setEnabled(true);

    newVControl2RadioButton.setSelected(false);
    labelVControl2CoordX.setEnabled(false);
    fieldVControl2CoordX.setEnabled(false);
    labelVControl2CoordY.setEnabled(false);
    fieldVControl2CoordY.setEnabled(false);
    labelVControl2CoordZ.setEnabled(false);
    fieldVControl2CoordZ.setEnabled(false);
    existingVControl2RadioButton.setSelected(true);
    labelVControl2Id.setEnabled(true);
    fieldVControl2Id.setEnabled(true);

    // initial: "close polygon" not selected and "make face" disabled
    closePolyCheckBox.setSelected(false);
    makeFaceCheckBox.setSelected(false);
    makeFaceCheckBox.setEnabled(false);

  }

  /**
   * Initializes the components of the dialog if the model has not faces.
   * 
   */
  public void initComponents2() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(593, 238);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgDCCTitle"));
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

    // label vertex 1 Id
    labelVStartId = new JLabel();
    labelVStartId.setText(bundle.getString("dlgVertexId"));
    labelVStartId.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(labelVStartId);
    labelVStartId.setBounds(10, 38, 85, 25);

    // field vertex 1 Id
    fieldVStartId = new DecimalField();
    fieldVStartId.setText("0");
    fieldVStartId.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(fieldVStartId);
    fieldVStartId.setBounds(100, 38, 30, 25);
    fieldVStartId.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldVStartId.setSelectionStart(0);
        fieldVStartId.setSelectionEnd(fieldVStartId.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub
      }

    });

    // label vertex 1 coordinate X
    labelVStartCoordX = new JLabel();
    labelVStartCoordX.setText(bundle.getString("dlgCoordX2"));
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
    labelVStartCoordY.setText(bundle.getString("dlgCoordY2"));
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
    labelVStartCoordZ.setText(bundle.getString("dlgCoordZ2"));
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

    // label vertex 2 Id
    labelVEndId = new JLabel();
    labelVEndId.setText(bundle.getString("dlgVertexId"));
    labelVEndId.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(labelVEndId);
    labelVEndId.setBounds(10, 38, 85, 25);

    // field vertex 2 Id
    fieldVEndId = new DecimalField();
    fieldVEndId.setText("0");
    fieldVEndId.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(fieldVEndId);
    fieldVEndId.setBounds(100, 38, 30, 25);
    fieldVEndId.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldVEndId.setSelectionStart(0);
        fieldVEndId.setSelectionEnd(fieldVEndId.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub
      }

    });

    // label vertex 2 coordinate X
    labelVEndCoordX = new JLabel();
    labelVEndCoordX.setText(bundle.getString("dlgCoordX2"));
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
    labelVEndCoordY.setText(bundle.getString("dlgCoordY2"));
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
    labelVEndCoordZ.setText(bundle.getString("dlgCoordZ2"));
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
    panelVertex3.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDCCControl1"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertex3.setBounds(295, 5, 140, 170);
    getContentPane().add(panelVertex3);

    // label vertex 3 Id
    labelVControl1Id = new JLabel();
    labelVControl1Id.setText(bundle.getString("dlgVertexId"));
    labelVControl1Id.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(labelVControl1Id);
    labelVControl1Id.setBounds(10, 38, 85, 25);

    // field vertex 3 Id
    fieldVControl1Id = new DecimalField();
    fieldVControl1Id.setText("0");
    fieldVControl1Id.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(fieldVControl1Id);
    fieldVControl1Id.setBounds(100, 38, 30, 25);
    fieldVControl1Id.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldVControl1Id.setSelectionStart(0);
        fieldVControl1Id.setSelectionEnd(fieldVControl1Id.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub
      }

    });

    // label vertex 3 coordinate X
    labelVControl1CoordX = new JLabel();
    labelVControl1CoordX.setText(bundle.getString("dlgCoordX2"));
    labelVControl1CoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(labelVControl1CoordX);
    labelVControl1CoordX.setBounds(10, 85, 65, 25);

    // field vertex 3 coordinate X
    fieldVControl1CoordX = new DecimalField();
    fieldVControl1CoordX.setText("0.0");
    fieldVControl1CoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(fieldVControl1CoordX);
    fieldVControl1CoordX.setBounds(80, 85, 50, 25);
    fieldVControl1CoordX.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldVControl1CoordX.setSelectionStart(0);
        fieldVControl1CoordX.setSelectionEnd(fieldVControl1CoordX.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub
      }

    });

    // label vertex 3 coordinate Y
    labelVControl1CoordY = new JLabel();
    labelVControl1CoordY.setText(bundle.getString("dlgCoordY2"));
    labelVControl1CoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(labelVControl1CoordY);
    labelVControl1CoordY.setBounds(10, 110, 65, 25);

    // field vertex 3 coordinate Y
    fieldVControl1CoordY = new DecimalField();
    fieldVControl1CoordY.setText("0.0");
    fieldVControl1CoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(fieldVControl1CoordY);
    fieldVControl1CoordY.setBounds(80, 110, 50, 25);
    fieldVControl1CoordY.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldVControl1CoordY.setSelectionStart(0);
        fieldVControl1CoordY.setSelectionEnd(fieldVControl1CoordY.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub
      }

    });

    // label vertex 3 coordinate Z
    labelVControl1CoordZ = new JLabel();
    labelVControl1CoordZ.setText(bundle.getString("dlgCoordZ2"));
    labelVControl1CoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(labelVControl1CoordZ);
    labelVControl1CoordZ.setBounds(10, 135, 65, 25);

    // field vertex 3 coordinate Z
    fieldVControl1CoordZ = new DecimalField();
    fieldVControl1CoordZ.setText("0.0");
    if (state.isZLocked()) {
      fieldVControl1CoordZ.setText("" + state.getZ());
    }
    fieldVControl1CoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(fieldVControl1CoordZ);
    fieldVControl1CoordZ.setBounds(80, 135, 50, 25);
    fieldVControl1CoordZ.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldVControl1CoordZ.setSelectionStart(0);
        fieldVControl1CoordZ.setSelectionEnd(fieldVControl1CoordZ.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub
      }

    });

    // panel vertex 4
    panelVertex4 = new JPanel();
    panelVertex4.setLayout(null);
    panelVertex4.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDCCControl2"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertex4.setBounds(440, 5, 140, 170);
    getContentPane().add(panelVertex4);

    // label vertex 4 Id
    labelVControl2Id = new JLabel();
    labelVControl2Id.setText(bundle.getString("dlgVertexId"));
    labelVControl2Id.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex4.add(labelVControl2Id);
    labelVControl2Id.setBounds(10, 38, 85, 25);

    // field vertex 4 Id
    fieldVControl2Id = new DecimalField();
    fieldVControl2Id.setText("0");
    fieldVControl2Id.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex4.add(fieldVControl2Id);
    fieldVControl2Id.setBounds(100, 38, 30, 25);
    fieldVControl2Id.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldVControl2Id.setSelectionStart(0);
        fieldVControl2Id.setSelectionEnd(fieldVControl2Id.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub
      }

    });

    // label vertex 4 coordinate X
    labelVControl2CoordX = new JLabel();
    labelVControl2CoordX.setText(bundle.getString("dlgCoordX2"));
    labelVControl2CoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex4.add(labelVControl2CoordX);
    labelVControl2CoordX.setBounds(10, 85, 65, 25);

    // field vertex 4 coordinate X
    fieldVControl2CoordX = new DecimalField();
    fieldVControl2CoordX.setText("0.0");
    fieldVControl2CoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex4.add(fieldVControl2CoordX);
    fieldVControl2CoordX.setBounds(80, 85, 50, 25);
    fieldVControl2CoordX.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldVControl2CoordX.setSelectionStart(0);
        fieldVControl2CoordX.setSelectionEnd(fieldVControl2CoordX.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub
      }

    });

    // label vertex 4 coordinate Y
    labelVControl2CoordY = new JLabel();
    labelVControl2CoordY.setText(bundle.getString("dlgCoordY2"));
    labelVControl2CoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex4.add(labelVControl2CoordY);
    labelVControl2CoordY.setBounds(10, 110, 65, 25);

    // field vertex 4 coordinate Y
    fieldVControl2CoordY = new DecimalField();
    fieldVControl2CoordY.setText("0.0");
    fieldVControl2CoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex4.add(fieldVControl2CoordY);
    fieldVControl2CoordY.setBounds(80, 110, 50, 25);
    fieldVControl2CoordY.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldVControl2CoordY.setSelectionStart(0);
        fieldVControl2CoordY.setSelectionEnd(fieldVControl2CoordY.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub
      }

    });

    // label vertex 4 coordinate Z
    labelVControl2CoordZ = new JLabel();
    labelVControl2CoordZ.setText(bundle.getString("dlgCoordZ2"));
    labelVControl2CoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex4.add(labelVControl2CoordZ);
    labelVControl2CoordZ.setBounds(10, 135, 65, 25);

    // field vertex 4 coordinate Z
    fieldVControl2CoordZ = new DecimalField();
    fieldVControl2CoordZ.setText("0.0");
    if (state.isZLocked()) {
      fieldVControl2CoordZ.setText("" + state.getZ());
    }
    fieldVControl2CoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex4.add(fieldVControl2CoordZ);
    fieldVControl2CoordZ.setBounds(80, 135, 50, 25);
    fieldVControl2CoordZ.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldVControl2CoordZ.setSelectionStart(0);
        fieldVControl2CoordZ.setSelectionEnd(fieldVControl2CoordZ.getText().length());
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
    okButton.setBounds(178, 180, 80, 25);
    okButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        boolean aux1 = false;
        boolean aux2 = false;

        try {
          if (existingVStartRadioButton.isSelected()) {
            vStartId = fieldVStartId.getText().trim();
            vStartCoords = dataStructure.getVertex(vStartId).getCoords();
          }
          if (existingVEndRadioButton.isSelected()) {
            vEndId = fieldVEndId.getText().trim();
            vEndCoords = dataStructure.getVertex(vEndId).getCoords();
          }
          if (existingVControl1RadioButton.isSelected()) {
            vControl1Id = fieldVControl1Id.getText().trim();
            vControl1Coords = dataStructure.getVertex(vControl1Id).getCoords();
          }
          if (existingVControl2RadioButton.isSelected()) {
            vControl2Id = fieldVControl2Id.getText().trim();
            vControl2Coords = dataStructure.getVertex(vControl2Id).getCoords();
          }
          aux1 = true;
        } catch (NullPointerException npe) {
          aux1 = false;
          vStartCoords = new IPoint3d(0, 0, 0);
          vEndCoords = new IPoint3d(0, 0, 0);
          vControl1Coords = new IPoint3d(0, 0, 0);
          vControl2Coords = new IPoint3d(0, 0, 0);
        } catch (NumberFormatException nfe) {
          aux1 = false;
          vStartCoords = new IPoint3d(0, 0, 0);
          vEndCoords = new IPoint3d(0, 0, 0);
          vControl1Coords = new IPoint3d(0, 0, 0);
          vControl2Coords = new IPoint3d(0, 0, 0);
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

          if (newVControl1RadioButton.isSelected()) {
            double x = Double.parseDouble(fieldVControl1CoordX.getText());
            double y = Double.parseDouble(fieldVControl1CoordY.getText());
            double z = Double.parseDouble(fieldVControl1CoordZ.getText());
            vControl1Coords = new IPoint3d(x, y, z);
          }

          if (newVControl2RadioButton.isSelected()) {
            double x = Double.parseDouble(fieldVControl2CoordX.getText());
            double y = Double.parseDouble(fieldVControl2CoordY.getText());
            double z = Double.parseDouble(fieldVControl2CoordZ.getText());
            vControl2Coords = new IPoint3d(x, y, z);
          }
          aux2 = true;
        } catch (NullPointerException npe) {
          aux2 = false;
        } catch (NumberFormatException nfe) {
          aux2 = false;
        }

        if (aux1 & aux2 & (!vEndCoords.equals(vStartCoords)) & (!vEndCoords.equals(vControl1Coords))
            & (!vEndCoords.equals(vControl2Coords)) & (!vStartCoords.equals(vControl1Coords))
            & (!vStartCoords.equals(vControl2Coords)) & (!vControl1Coords.equals(vControl2Coords))) {
          if (dataStructure.getFacesList().size() != 0) {
            if ((dataStructure.getFacesList().getFirst().getId()) == null) {
              dataStructure.getFacesList().removeFirst();
            }

            ConstructVertex opMv = new ConstructVertex(dataStructure);
            if (newVStartRadioButton.isSelected()) {
              opMv.addVertex(vStartCoords);
              vStart = dataStructure.getVerticesList().getLast();
            } else {
              if (!dataStructure.getVertex(vStartId).isCtrlVertex()) {
                vStart = dataStructure.getVertex(vStartId);
              } else {
                opMv.addVertex(vStartCoords);
                vStart = dataStructure.getVerticesList().getLast();
              }
            }

            if (newVEndRadioButton.isSelected()) {
              opMv.addVertex(vEndCoords);
              vEnd = dataStructure.getVerticesList().getLast();
            } else {
              if (!dataStructure.getVertex(vEndId).isCtrlVertex()) {
                vEnd = dataStructure.getVertex(vEndId);
              } else {
                opMv.addVertex(vEndCoords);
                vEnd = dataStructure.getVerticesList().getLast();
              }
            }

            if (newVControl1RadioButton.isSelected()) {
              opMv.addVertex(vControl1Coords);
              vControl1 = dataStructure.getVerticesList().getLast();
              vControl1.setCtrlVertex(true);
            } else {
              if (dataStructure.verifyEdge(vControl1Id)) {
                opMv.addVertex(vControl1Coords);
                vControl1 = dataStructure.getVerticesList().getLast();
                vControl1.setCtrlVertex(true);
              } else {
                vControl1 = dataStructure.getVertex(vControl1Id);
                vControl1.setCtrlVertex(true);
              }
            }

            if (newVControl2RadioButton.isSelected()) {
              opMv.addVertex(vControl2Coords);
              vControl2 = dataStructure.getVerticesList().getLast();
              vControl2.setCtrlVertex(true);
            } else {
              if (dataStructure.verifyEdge(vControl2Id)) {
                opMv.addVertex(vControl1Coords);
                vControl2 = dataStructure.getVerticesList().getLast();
                vControl2.setCtrlVertex(true);
              } else {
                vControl2 = dataStructure.getVertex(vControl2Id);
                vControl2.setCtrlVertex(true);
              }
            }
          } else {
            InitHeds opMvFs = new InitHeds(dataStructure);

            if (newVStartRadioButton.isSelected()) {
              opMvFs.addVertex(vStartCoords);
              vStart = dataStructure.getVerticesList().getLast();
            } else {
              if (!dataStructure.getVertex(vStartId).isCtrlVertex()) {
                vStart = dataStructure.getVertex(vStartId);
              } else {
                opMvFs.addVertex(vStartCoords);
                vStart = dataStructure.getVerticesList().getLast();
              }
            }

            ConstructVertex opMv = new ConstructVertex(dataStructure);
            if (newVEndRadioButton.isSelected()) {
              opMv.addVertex(vEndCoords);
              vEnd = dataStructure.getVerticesList().getLast();
            } else {
              if (!dataStructure.getVertex(vEndId).isCtrlVertex()) {
                vEnd = dataStructure.getVertex(vEndId);
              } else {
                opMv.addVertex(vEndCoords);
                vEnd = dataStructure.getVerticesList().getLast();
              }
            }

            if (newVControl1RadioButton.isSelected()) {
              opMv.addVertex(vControl1Coords);
              vControl1 = dataStructure.getVerticesList().getLast();
              vControl1.setCtrlVertex(true);
            } else {
              if (dataStructure.verifyEdge(vControl1Id)) {
                opMv.addVertex(vControl1Coords);
                vControl1 = dataStructure.getVerticesList().getLast();
                vControl1.setCtrlVertex(true);
              } else {
                vControl1 = dataStructure.getVertex(vControl1Id);
                vControl1.setCtrlVertex(true);
              }
            }

            if (newVControl2RadioButton.isSelected()) {
              opMv.addVertex(vControl2Coords);
              vControl2 = dataStructure.getVerticesList().getLast();
              vControl2.setCtrlVertex(true);
            } else {
              if (dataStructure.verifyEdge(vControl2Id)) {
                opMv.addVertex(vControl2Coords);
                vControl2 = dataStructure.getVerticesList().getLast();
                vControl2.setCtrlVertex(true);
              } else {
                vControl2 = dataStructure.getVertex(vControl2Id);
                vControl2.setCtrlVertex(true);
              }
            }
          }

          create();
          clearAll();
          repaintAll();
        } else {
          JOptionPane.showMessageDialog(intFrame,
              bundle.getString("dlgDCCError1") + bundle.getString("dlgDCCError2") + bundle.getString("dlgDCCError3"),
              bundle.getString("dlgDCCError"), 2);
        }
      }
    });
    getRootPane().setDefaultButton(okButton);

    // close button
    closeButton = new JButton();
    closeButton.setText(bundle.getString("dlgClose"));
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(closeButton);
    closeButton.setBounds(323, 180, 80, 25);
    closeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        clearAll();
        close();
      }
    });

    // use existing vertex 1 radio button
    existingVStartRadioButton = new JRadioButton();
    existingVStartRadioButton.setText(bundle.getString("dlgExisting2"));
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
          labelVStartId.setEnabled(true);
          fieldVStartId.setEnabled(true);
        } else if (!existingVStartRadioButton.isSelected()) {
          newVStartRadioButton.setSelected(true);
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
          labelVStartId.setEnabled(false);
          fieldVStartId.setEnabled(false);
          labelVStartCoordX.setEnabled(true);
          fieldVStartCoordX.setEnabled(true);
          labelVStartCoordY.setEnabled(true);
          fieldVStartCoordY.setEnabled(true);
          labelVStartCoordZ.setEnabled(true);
          fieldVStartCoordZ.setEnabled(true);
        } else if (!newVStartRadioButton.isSelected()) {
          existingVStartRadioButton.setSelected(true);
        }
      }
    });
    newVStartRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex1.add(newVStartRadioButton);
    newVStartRadioButton.setBounds(5, 65, 130, 20);

    // use existing vertex 2 radio button
    existingVEndRadioButton = new JRadioButton();
    existingVEndRadioButton.setText(bundle.getString("dlgExisting2"));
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
          labelVEndId.setEnabled(true);
          fieldVEndId.setEnabled(true);
        } else if (!existingVEndRadioButton.isSelected()) {
          newVEndRadioButton.setSelected(true);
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
          labelVEndId.setEnabled(false);
          fieldVEndId.setEnabled(false);
          labelVEndCoordX.setEnabled(true);
          fieldVEndCoordX.setEnabled(true);
          labelVEndCoordY.setEnabled(true);
          fieldVEndCoordY.setEnabled(true);
          labelVEndCoordZ.setEnabled(true);
          fieldVEndCoordZ.setEnabled(true);
        } else if (!newVEndRadioButton.isSelected()) {
          existingVEndRadioButton.setSelected(true);
        }
      }
    });
    newVEndRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex2.add(newVEndRadioButton);
    newVEndRadioButton.setBounds(5, 65, 130, 20);

    // use existing vertex 3 radio button
    existingVControl1RadioButton = new JRadioButton();
    existingVControl1RadioButton.setText(bundle.getString("dlgExisting2"));
    existingVControl1RadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    existingVControl1RadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    existingVControl1RadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (existingVControl1RadioButton.isSelected()) {
          newVControl1RadioButton.setSelected(false);
          labelVControl1CoordX.setEnabled(false);
          fieldVControl1CoordX.setEnabled(false);
          labelVControl1CoordY.setEnabled(false);
          fieldVControl1CoordY.setEnabled(false);
          labelVControl1CoordZ.setEnabled(false);
          fieldVControl1CoordZ.setEnabled(false);
          labelVControl1Id.setEnabled(true);
          fieldVControl1Id.setEnabled(true);
        } else if (!existingVControl1RadioButton.isSelected()) {
          newVControl1RadioButton.setSelected(true);
        }
      }
    });
    existingVControl1RadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex3.add(existingVControl1RadioButton);
    existingVControl1RadioButton.setBounds(5, 15, 130, 20);

    // create new vertex 3 radio button
    newVControl1RadioButton = new JRadioButton();
    newVControl1RadioButton.setText(bundle.getString("dlgCreateNew"));
    newVControl1RadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    newVControl1RadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    newVControl1RadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (newVControl1RadioButton.isSelected()) {
          existingVControl1RadioButton.setSelected(false);
          labelVControl1Id.setEnabled(false);
          fieldVControl1Id.setEnabled(false);
          labelVControl1CoordX.setEnabled(true);
          fieldVControl1CoordX.setEnabled(true);
          labelVControl1CoordY.setEnabled(true);
          fieldVControl1CoordY.setEnabled(true);
          labelVControl1CoordZ.setEnabled(true);
          fieldVControl1CoordZ.setEnabled(true);
        } else if (!newVControl1RadioButton.isSelected()) {
          existingVControl1RadioButton.setSelected(true);
        }
      }
    });
    newVControl1RadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex3.add(newVControl1RadioButton);
    newVControl1RadioButton.setBounds(5, 65, 130, 20);

    // use existing vertex 4 radio button
    existingVControl2RadioButton = new JRadioButton();
    existingVControl2RadioButton.setText(bundle.getString("dlgExisting2"));
    existingVControl2RadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    existingVControl2RadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    existingVControl2RadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (existingVControl2RadioButton.isSelected()) {
          newVControl2RadioButton.setSelected(false);
          labelVControl2CoordX.setEnabled(false);
          fieldVControl2CoordX.setEnabled(false);
          labelVControl2CoordY.setEnabled(false);
          fieldVControl2CoordY.setEnabled(false);
          labelVControl2CoordZ.setEnabled(false);
          fieldVControl2CoordZ.setEnabled(false);
          labelVControl2Id.setEnabled(true);
          fieldVControl2Id.setEnabled(true);
        } else if (!existingVControl2RadioButton.isSelected()) {
          newVControl2RadioButton.setSelected(true);
        }
      }
    });
    existingVControl2RadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex4.add(existingVControl2RadioButton);
    existingVControl2RadioButton.setBounds(5, 15, 130, 20);

    // create new vertex 4 radio button
    newVControl2RadioButton = new JRadioButton();
    newVControl2RadioButton.setText(bundle.getString("dlgCreateNew"));
    newVControl2RadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    newVControl2RadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    newVControl2RadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (newVControl2RadioButton.isSelected()) {
          existingVControl2RadioButton.setSelected(false);
          labelVControl2Id.setEnabled(false);
          fieldVControl2Id.setEnabled(false);
          labelVControl2CoordX.setEnabled(true);
          fieldVControl2CoordX.setEnabled(true);
          labelVControl2CoordY.setEnabled(true);
          fieldVControl2CoordY.setEnabled(true);
          labelVControl2CoordZ.setEnabled(true);
          fieldVControl2CoordZ.setEnabled(true);
        } else if (!newVControl2RadioButton.isSelected()) {
          existingVControl2RadioButton.setSelected(true);
        }
      }
    });
    newVControl2RadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex4.add(newVControl2RadioButton);
    newVControl2RadioButton.setBounds(5, 65, 130, 20);

    // initial selection on "existing vertices"
    newVStartRadioButton.setSelected(false);
    labelVStartCoordX.setEnabled(false);
    fieldVStartCoordX.setEnabled(false);
    labelVStartCoordY.setEnabled(false);
    fieldVStartCoordY.setEnabled(false);
    labelVStartCoordZ.setEnabled(false);
    fieldVStartCoordZ.setEnabled(false);
    existingVStartRadioButton.setSelected(true);
    labelVStartId.setEnabled(true);
    fieldVStartId.setEnabled(true);

    newVEndRadioButton.setSelected(false);
    labelVEndCoordX.setEnabled(false);
    fieldVEndCoordX.setEnabled(false);
    labelVEndCoordY.setEnabled(false);
    fieldVEndCoordY.setEnabled(false);
    labelVEndCoordZ.setEnabled(false);
    fieldVEndCoordZ.setEnabled(false);
    existingVEndRadioButton.setSelected(true);
    labelVEndId.setEnabled(true);
    fieldVEndId.setEnabled(true);

    newVControl1RadioButton.setSelected(false);
    labelVControl1CoordX.setEnabled(false);
    fieldVControl1CoordX.setEnabled(false);
    labelVControl1CoordY.setEnabled(false);
    fieldVControl1CoordY.setEnabled(false);
    labelVControl1CoordZ.setEnabled(false);
    fieldVControl1CoordZ.setEnabled(false);
    existingVControl1RadioButton.setSelected(true);
    labelVControl1Id.setEnabled(true);
    fieldVControl1Id.setEnabled(true);

    newVControl2RadioButton.setSelected(false);
    labelVControl2CoordX.setEnabled(false);
    fieldVControl2CoordX.setEnabled(false);
    labelVControl2CoordY.setEnabled(false);
    fieldVControl2CoordY.setEnabled(false);
    labelVControl2CoordZ.setEnabled(false);
    fieldVControl2CoordZ.setEnabled(false);
    existingVControl2RadioButton.setSelected(true);
    labelVControl2Id.setEnabled(true);
    fieldVControl2Id.setEnabled(true);

  }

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
   * This method creates the new edge.
   */
  private void create() {
    if ((vStart != vEnd) & (vStart != null) & (vEnd != null)) {
      CubicCurve curve = new CubicCurve(vStart.getCoords(), vControl1.getCoords(), vControl2.getCoords(),
          vEnd.getCoords());

      ConstructEdge opMe = new ConstructEdge(dataStructure);
      opMe.addEdge(vStart, vEnd, vControl1, vControl2, curve);
      controller.setModel(dataStructure);
      if (dataStructure.getFacesList().size() != 0) {
        if ((dataStructure.getFacesList().getFirst().getId()) == null) {
          dataStructure.getFacesList().removeFirst();
        }
      }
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
    fieldVStartId.setText("0");
    fieldVEndCoordX.setText("0.0");
    fieldVEndCoordY.setText("0.0");
    fieldVEndCoordZ.setText("0.0");
    if (state.isZLocked()) {
      fieldVEndCoordZ.setText("" + state.getZ());
    }
    fieldVEndId.setText("0");
    fieldVControl1CoordX.setText("0.0");
    fieldVControl1CoordY.setText("0.0");
    fieldVControl1CoordZ.setText("0.0");
    if (state.isZLocked()) {
      fieldVControl1CoordZ.setText("" + state.getZ());
    }
    fieldVControl1Id.setText("0");
    fieldVControl2CoordX.setText("0.0");
    fieldVControl2CoordY.setText("0.0");
    fieldVControl2CoordZ.setText("0.0");
    if (state.isZLocked()) {
      fieldVControl2CoordZ.setText("" + state.getZ());
    }
    fieldVControl2Id.setText("0");

    fieldVStartCoordX.repaint();
    fieldVStartCoordY.repaint();
    fieldVStartCoordZ.repaint();
    fieldVStartId.repaint();
    fieldVEndCoordX.repaint();
    fieldVEndCoordY.repaint();
    fieldVEndCoordZ.repaint();
    fieldVEndId.repaint();
    fieldVControl1CoordX.repaint();
    fieldVControl1CoordY.repaint();
    fieldVControl1CoordZ.repaint();
    fieldVControl1Id.repaint();
    fieldVControl2CoordX.repaint();
    fieldVControl2CoordY.repaint();
    fieldVControl2CoordZ.repaint();
    fieldVControl2Id.repaint();

    da.recompose();
    da.display();
  }

  /**
   * Clears the initial variables.
   */
  private void clearAll() {
    vStartCoords = null;
    vEndCoords = null;
    vControl1Coords = null;
    vStart = null;
    vEnd = null;
    vControl1 = null;
  }

  /**
   * Closes the polygon as a circular region.
   */
  private void closePoly() {
    dataStructure.getVertex(vControl1Coords).setCtrlVertex(false);
    dataStructure.getVertex(vControl2Coords).setCtrlVertex(false);

    if (dataStructure.verifyEdge(vStart, vControl1) && dataStructure.verifyEdge(vEnd, vControl1)) {
      ConstructEdge opMe = new ConstructEdge(dataStructure);
      opMe.addEdge(vStart, vControl1);
      opMe.addEdge(vEnd, vControl1);
      controller.setModel(dataStructure);
      da.recompose();
      da.display();
    }
  }

  /**
   * Makes a face using the circular region.
   */
  private void makeFace() {
    dataStructure.getVertex(vControl1Coords).setCtrlVertex(false);
    dataStructure.getVertex(vControl2Coords).setCtrlVertex(false);

    if (dataStructure.verifyEdge(vStart, vControl1) && dataStructure.verifyEdge(vEnd, vControl1)) {
      ConstructEdge opMe = new ConstructEdge(dataStructure);
      opMe.addEdge(vStart, vControl1);
      opMe.addEdge(vEnd, vControl1);
      controller.setModel(dataStructure);
      da.recompose();
      da.display();
    }

    ArrayList<Edge> eList = new ArrayList<Edge>();
    int i = dataStructure.getEdgesList().size();
    eList.add(dataStructure.getEdgesList().get(i - 1));
    eList.add(dataStructure.getEdgesList().get(i - 2));
    eList.add(dataStructure.getEdgesList().get(i - 3));

    LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
    heList = dataStructure.getHalfEdgesToFace(eList);

    ConstructFace opMf = new ConstructFace(dataStructure);
    opMf.addFace(heList);
    controller.setModel(dataStructure);
  }
  
}