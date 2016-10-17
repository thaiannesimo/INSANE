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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.ZoomExtentsCommand;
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
import br.ufmg.dees.insane.util.geometry.Arc;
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
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.NoSuchElementException;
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
 * A dialog to draw an arc ---> CENTER - START - END.
 * 
 * @author Vilela, Carlos Henrique Belem , Marco Tulio Silveira
 * @since 03 dez 2008
 */
public class DrawArcDialog extends JDialog implements ActionListener {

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
  private JLabel labelVCenterID;
  private JLabel labelVCenterCoordX;
  private JLabel labelVCenterCoordY;
  private JLabel labelVCenterCoordZ;
  private JLabel warning1;
  private JLabel warning2;

  // fields
  private DecimalField fieldVStartID;
  private DecimalField fieldVStartCoordX;
  private DecimalField fieldVStartCoordY;
  private DecimalField fieldVStartCoordZ;
  private DecimalField fieldVEndID;
  private DecimalField fieldVEndCoordX;
  private DecimalField fieldVEndCoordY;
  private DecimalField fieldVEndCoordZ;
  private DecimalField fieldVCenterID;
  private DecimalField fieldVCenterCoordX;
  private DecimalField fieldVCenterCoordY;
  private DecimalField fieldVCenterCoordZ;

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
  private JRadioButton existingVCenterRadioButton;
  private JRadioButton newVCenterRadioButton;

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
  private Command cmdExtents;

  private String vStartID;
  private IPoint3d vStartCoords;
  private Vertex vStart;
  private String vEndID;
  private IPoint3d vEndCoords;
  private Vertex vEnd;
  private String vCenterID;
  private IPoint3d vCenterCoords;
  private Vertex vCenter;
  private boolean hasFaces;

  private boolean verify;

  // ************************************************************************************************************************************

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   * @param hasFaces a boolean indicating whether the model has faces or not
   */
  public DrawArcDialog(InternalInterface parent, boolean modal, boolean hasFaces) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    this.state = ((IView) this.intFrame.getView()).getViewState();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJOGL",
        intFrame.getOwner().getLocale());
    cmdExtents = new ZoomExtentsCommand(parent);
    this.hasFaces = hasFaces;
    if (hasFaces) {
      initComponents1();
    } else {
      initComponents2();
    }
  }

  // ************************************************************************************************************************************

  /**
   * Initializes the components of the dialog if the model has faces.
   * 
   */
  public void initComponents1() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(450, 300);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgDATitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // ************************************************************************************************************************************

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

    // ************************************************************************************************************************************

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

    // ************************************************************************************************************************************

    // panel vertex 3
    panelVertex3 = new JPanel();
    panelVertex3.setLayout(null);
    panelVertex3.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgCenter"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertex3.setBounds(295, 5, 140, 170);
    getContentPane().add(panelVertex3);

    // label vertex 3 ID
    labelVCenterID = new JLabel();
    labelVCenterID.setText(bundle.getString("dlgVertexID"));
    labelVCenterID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(labelVCenterID);
    labelVCenterID.setBounds(10, 38, 65, 25);

    // field vertex 3 ID
    fieldVCenterID = new DecimalField();
    fieldVCenterID.setText("0");
    fieldVCenterID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(fieldVCenterID);
    fieldVCenterID.setBounds(80, 38, 50, 25);

    // label vertex 3 coordinate X
    labelVCenterCoordX = new JLabel();
    labelVCenterCoordX.setText(bundle.getString("dlgCoordX"));
    labelVCenterCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(labelVCenterCoordX);
    labelVCenterCoordX.setBounds(10, 85, 65, 25);

    // field vertex 3 coordinate X
    fieldVCenterCoordX = new DecimalField();
    fieldVCenterCoordX.setText("0.0");
    fieldVCenterCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(fieldVCenterCoordX);
    fieldVCenterCoordX.setBounds(80, 85, 50, 25);

    // label vertex 3 coordinate Y
    labelVCenterCoordY = new JLabel();
    labelVCenterCoordY.setText(bundle.getString("dlgCoordY"));
    labelVCenterCoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(labelVCenterCoordY);
    labelVCenterCoordY.setBounds(10, 110, 65, 25);

    // field vertex 3 coordinate Y
    fieldVCenterCoordY = new DecimalField();
    fieldVCenterCoordY.setText("0.0");
    fieldVCenterCoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(fieldVCenterCoordY);
    fieldVCenterCoordY.setBounds(80, 110, 50, 25);

    // label vertex 3 coordinate Z
    labelVCenterCoordZ = new JLabel();
    labelVCenterCoordZ.setText(bundle.getString("dlgCoordZ"));
    labelVCenterCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(labelVCenterCoordZ);
    labelVCenterCoordZ.setBounds(10, 135, 65, 25);

    // field vertex 3 coordinate Z
    fieldVCenterCoordZ = new DecimalField();
    fieldVCenterCoordZ.setText("0.0");
    if (state.isZLocked()) {
      fieldVCenterCoordZ.setText("" + state.getZ());
    }
    fieldVCenterCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(fieldVCenterCoordZ);
    fieldVCenterCoordZ.setBounds(80, 135, 50, 25);

    // ************************************************************************************************************************************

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

          for (int i = 0; i < dataStructure.getVerticesList().size(); i++) {
            if ((dataStructure.getVerticesList().get(i).getId().trim()).equals(vStartID.trim())) {
              vStart = dataStructure.getVerticesList().get(i);
              vStartCoords = vStart.getCoords();
            }
          }
        }
        if (existingVEndRadioButton.isSelected()) {
          vEnd = null;
          vEndID = fieldVEndID.getText().trim();

          for (int i = 0; i < dataStructure.getVerticesList().size(); i++) {
            if ((dataStructure.getVerticesList().get(i).getId().trim()).equals(vEndID.trim())) {
              vEnd = dataStructure.getVerticesList().get(i);
              vEndCoords = vEnd.getCoords();
            }
          }
        }
        if (existingVCenterRadioButton.isSelected()) {
          vCenter = null;
          vCenterID = fieldVCenterID.getText().trim();

          for (int i = 0; i < dataStructure.getVerticesList().size(); i++) {
            if ((dataStructure.getVerticesList().get(i).getId().trim()).equals(vCenterID.trim())) {
              vCenter = dataStructure.getVerticesList().get(i);
              dataStructure.getVerticesList().get(i).setCtrlVertex(true);
              dataStructure.getVerticesList().get(i).setNotMovable(true);
              vCenterCoords = vCenter.getCoords();
            }
          }
        }
        if (newVStartRadioButton.isSelected()) {
          double x = Double.parseDouble(fieldVStartCoordX.getText());
          double y = Double.parseDouble(fieldVStartCoordY.getText());
          double z = Double.parseDouble(fieldVStartCoordZ.getText());

          vStartCoords = new IPoint3d(x, y, z);

          /*
           * if (dataStructure.getVerticesList().size () == 0) {
           * EulerOperatorMVFS opMVFS = new EulerOperatorMVFS(dataStructure);
           * opMVFS.addVertex(vStartCoords); } else { if (dataStructure
           * .getFacesList().size() != 0) { if ((
           * dataStructure.getFacesList().getFirst ().getId()) == null) {
           * dataStructure.getPlanarSubdivision( ).getFaceList().removeFirst();
           * } }
           * 
           * if (dataStructure.verifyVertex(vStartCoords)) { EulerOperatorMV
           * opMV = new EulerOperatorMV(dataStructure);
           * opMV.addVertex(vStartCoords); } else {
           * //JOptionPane.showMessageDialog(intFrame,
           * bundle.getString("dlgVertexExists"), "Ooops...", 2); } }
           */

          makeVertex(vStartCoords);

          vStart = dataStructure.getVertex(vStartCoords);
        }
        if (newVEndRadioButton.isSelected()) {
          double x = Double.parseDouble(fieldVEndCoordX.getText());
          double y = Double.parseDouble(fieldVEndCoordY.getText());
          double z = Double.parseDouble(fieldVEndCoordZ.getText());

          vEndCoords = new IPoint3d(x, y, z);

          /*
           * if (dataStructure.getVerticesList().size () == 0) {
           * EulerOperatorMVFS opMVFS = new EulerOperatorMVFS(dataStructure);
           * opMVFS.addVertex(vEndCoords); } else { if
           * (dataStructure.getPlanarSubdivision ().getFaceList().size() != 0) {
           * if ((dataStructure.getPlanarSubdivision
           * ().getFaceList().getFirst().getId()) == null) { dataStructure
           * .getFacesList().removeFirst(); } }
           * 
           * if (dataStructure.verifyVertex(vEndCoords)) { EulerOperatorMV opMV
           * = new EulerOperatorMV(dataStructure); opMV.addVertex(vEndCoords); }
           * else { //JOptionPane.showMessageDialog(intFrame,
           * bundle.getString("dlgVertexExists"), "Ooops...", 2); } }
           */

          makeVertex(vEndCoords);

          vEnd = dataStructure.getVertex(vEndCoords);
        }
        if (newVCenterRadioButton.isSelected()) {
          double x = Double.parseDouble(fieldVCenterCoordX.getText());
          double y = Double.parseDouble(fieldVCenterCoordY.getText());
          double z = Double.parseDouble(fieldVCenterCoordZ.getText());

          // Vertex v = new Vertex();

          vCenterCoords = new IPoint3d(x, y, z);
          /*
           * if (dataStructure.getVerticesList().size () == 0) { //v = new
           * Vertex("", vCenterCoords); //v.setCtrlVertex(true);
           * //v.setNotMovable(true); EulerOperatorMVFS opMVFS = new
           * EulerOperatorMVFS(dataStructure); opMVFS.addVertex(vCenterCoords);
           * dataStructure.getVertex(vCenterCoords ).setCtrlVertex(true);
           * dataStructure.getVertex(vCenterCoords ).setNotMovable(true); } else
           * { if (dataStructure.getPlanarSubdivision ().getFaceList().size() !=
           * 0) { if ((dataStructure.getPlanarSubdivision
           * ().getFaceList().getFirst().getId()) == null) { dataStructure
           * .getFacesList().removeFirst(); } }
           * 
           * if (dataStructure.verifyVertex(vCenterCoords)) { EulerOperatorMV
           * opMV = new EulerOperatorMV(dataStructure);
           * opMV.addVertex(vCenterCoords);
           * dataStructure.getVertex(vCenterCoords ).setCtrlVertex(true);
           * dataStructure.getVertex(vCenterCoords ).setNotMovable(true); //v =
           * new Vertex("", vCenterCoords); //v.setCtrlVertex(true);
           * //v.setNotMovable(true); } else {
           * //JOptionPane.showMessageDialog(intFrame,
           * bundle.getString("dlgVertexExists"), "Ooops...", 2); } }
           */

          makeVertex(vCenterCoords);
          dataStructure.getVertex(vCenterCoords).setCtrlVertex(true);
          dataStructure.getVertex(vCenterCoords).setNotMovable(true);
          vCenter = dataStructure.getVertex(vCenterCoords);
          // vCenter = v;
        }

        verify();
        if (verify) {
          create();
          clearAll();
          repaintAll();
          cmdExtents.execute();
        } else {
          dataStructure.removeVertexList(vStart);
          dataStructure.removeVertexList(vEnd);
          dataStructure.removeVertexList(vCenter);
        }

      }
    });

    // ************************************************************************************************************************************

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

    // ************************************************************************************************************************************

    // "close polygon?" check box
    closePolyCheckBox = new JCheckBox();
    closePolyCheckBox.setText(bundle.getString("dlgDAMakeCircularRegion"));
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

    // ************************************************************************************************************************************

    // "make face?" check box
    makeFaceCheckBox = new JCheckBox();
    makeFaceCheckBox.setText(bundle.getString("dlgFill"));
    makeFaceCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(makeFaceCheckBox);
    makeFaceCheckBox.setBounds(270, 180, 250, 25);

    // ************************************************************************************************************************************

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
    existingVCenterRadioButton = new JRadioButton();
    existingVCenterRadioButton.setText(bundle.getString("dlgExisting"));
    existingVCenterRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    existingVCenterRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    existingVCenterRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (existingVCenterRadioButton.isSelected()) {
          newVCenterRadioButton.setSelected(false);
          labelVCenterCoordX.setEnabled(false);
          fieldVCenterCoordX.setEnabled(false);
          labelVCenterCoordY.setEnabled(false);
          fieldVCenterCoordY.setEnabled(false);
          labelVCenterCoordZ.setEnabled(false);
          fieldVCenterCoordZ.setEnabled(false);
          labelVCenterID.setEnabled(true);
          fieldVCenterID.setEnabled(true);
        } else if (!newVCenterRadioButton.isSelected()) {
          existingVCenterRadioButton.setSelected(true);
        }
      }
    });
    existingVCenterRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex3.add(existingVCenterRadioButton);
    existingVCenterRadioButton.setBounds(5, 15, 130, 20);

    // create new vertex 3 radio button
    newVCenterRadioButton = new JRadioButton();
    newVCenterRadioButton.setText(bundle.getString("dlgCreateNew"));
    newVCenterRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    newVCenterRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    newVCenterRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (newVCenterRadioButton.isSelected()) {
          existingVCenterRadioButton.setSelected(false);
          labelVCenterID.setEnabled(false);
          fieldVCenterID.setEnabled(false);
          labelVCenterCoordX.setEnabled(true);
          fieldVCenterCoordX.setEnabled(true);
          labelVCenterCoordY.setEnabled(true);
          fieldVCenterCoordY.setEnabled(true);
          labelVCenterCoordZ.setEnabled(true);
          fieldVCenterCoordZ.setEnabled(true);
        } else if (!existingVCenterRadioButton.isSelected()) {
          newVCenterRadioButton.setSelected(true);
        }
      }
    });
    newVCenterRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex3.add(newVCenterRadioButton);
    newVCenterRadioButton.setBounds(5, 65, 130, 20);

    // ************************************************************************************************************************************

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

    newVCenterRadioButton.setSelected(false);
    labelVCenterCoordX.setEnabled(false);
    fieldVCenterCoordX.setEnabled(false);
    labelVCenterCoordY.setEnabled(false);
    fieldVCenterCoordY.setEnabled(false);
    labelVCenterCoordZ.setEnabled(false);
    fieldVCenterCoordZ.setEnabled(false);
    existingVCenterRadioButton.setSelected(true);
    labelVCenterID.setEnabled(true);
    fieldVCenterID.setEnabled(true);

    // initial: "close polygon" not selected and "make face" disabled
    closePolyCheckBox.setSelected(false);
    makeFaceCheckBox.setSelected(false);
    makeFaceCheckBox.setEnabled(false);

    // warnings
    warning1 = new JLabel();
    warning1.setText(bundle.getString("dlgDAMsg1"));
    warning1.setFont(new Font("Arial", Font.ITALIC, 9));
    getContentPane().add(warning1);
    warning1.setBounds(5, 240, 430, 25);

    warning2 = new JLabel();
    warning2.setText(bundle.getString("dlgDAMsg2"));
    warning2.setFont(new Font("Arial", Font.ITALIC, 9));
    getContentPane().add(warning2);
    warning2.setBounds(5, 252, 430, 25);

  } // end of initComponents

  // ************************************************************************************************************************************

  /**
   * Initializes the components of the dialog if the model has not faces.
   * 
   * @author Nassrrlh, Jale
   */
  public void initComponents2() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(445, 300);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgDATitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // ************************************************************************************************************************************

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

    // ************************************************************************************************************************************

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

    // ************************************************************************************************************************************

    // panel vertex 3
    panelVertex3 = new JPanel();
    panelVertex3.setLayout(null);
    panelVertex3.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgCenter"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertex3.setBounds(295, 5, 140, 170);
    getContentPane().add(panelVertex3);

    // label vertex 3 ID
    labelVCenterID = new JLabel();
    labelVCenterID.setText(bundle.getString("dlgVertexID"));
    labelVCenterID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(labelVCenterID);
    labelVCenterID.setBounds(10, 38, 85, 25);

    // field vertex 3 ID
    fieldVCenterID = new DecimalField();
    fieldVCenterID.setText("0");
    fieldVCenterID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(fieldVCenterID);
    fieldVCenterID.setBounds(100, 38, 30, 25);
    fieldVCenterID.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldVCenterID.setSelectionStart(0);
        fieldVCenterID.setSelectionEnd(fieldVCenterID.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });

    // label vertex 3 coordinate X
    labelVCenterCoordX = new JLabel();
    labelVCenterCoordX.setText(bundle.getString("dlgCoordX2"));
    labelVCenterCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(labelVCenterCoordX);
    labelVCenterCoordX.setBounds(10, 85, 65, 25);

    // field vertex 3 coordinate X
    fieldVCenterCoordX = new DecimalField();
    fieldVCenterCoordX.setText("0.0");
    fieldVCenterCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(fieldVCenterCoordX);
    fieldVCenterCoordX.setBounds(80, 85, 50, 25);
    fieldVCenterCoordX.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldVCenterCoordX.setSelectionStart(0);
        fieldVCenterCoordX.setSelectionEnd(fieldVCenterCoordX.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });

    // label vertex 3 coordinate Y
    labelVCenterCoordY = new JLabel();
    labelVCenterCoordY.setText(bundle.getString("dlgCoordY2"));
    labelVCenterCoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(labelVCenterCoordY);
    labelVCenterCoordY.setBounds(10, 110, 65, 25);

    // field vertex 3 coordinate Y
    fieldVCenterCoordY = new DecimalField();
    fieldVCenterCoordY.setText("0.0");
    fieldVCenterCoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(fieldVCenterCoordY);
    fieldVCenterCoordY.setBounds(80, 110, 50, 25);
    fieldVCenterCoordY.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldVCenterCoordY.setSelectionStart(0);
        fieldVCenterCoordY.setSelectionEnd(fieldVCenterCoordY.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });

    // label vertex 3 coordinate Z
    labelVCenterCoordZ = new JLabel();
    labelVCenterCoordZ.setText(bundle.getString("dlgCoordZ2"));
    labelVCenterCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(labelVCenterCoordZ);
    labelVCenterCoordZ.setBounds(10, 135, 65, 25);

    // field vertex 3 coordinate Z
    fieldVCenterCoordZ = new DecimalField();
    fieldVCenterCoordZ.setText("0.0");
    if (state.isZLocked()) {
      fieldVCenterCoordZ.setText("" + state.getZ());
    }
    fieldVCenterCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex3.add(fieldVCenterCoordZ);
    fieldVCenterCoordZ.setBounds(80, 135, 50, 25);
    fieldVCenterCoordZ.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldVCenterCoordZ.setSelectionStart(0);
        fieldVCenterCoordZ.setSelectionEnd(fieldVCenterCoordZ.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });

    // ************************************************************************************************************************************

    // ok button
    okButton = new JButton();
    okButton.setText("OK");
    okButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(okButton);
    okButton.setBounds(108, 210, 80, 25);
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
          if (existingVCenterRadioButton.isSelected()) {
            vCenterID = fieldVCenterID.getText().trim();
            vCenterCoords = dataStructure.getVertex(vCenterID).getCoords();
          }
          aux1 = true;
        } catch (NullPointerException npe) {
          aux1 = false;
          vStartCoords = new IPoint3d(0, 0, 0);
          vEndCoords = new IPoint3d(0, 0, 0);
          vCenterCoords = new IPoint3d(0, 0, 0);
        } catch (NumberFormatException nfe) {
          aux1 = false;
          vStartCoords = new IPoint3d(0, 0, 0);
          vEndCoords = new IPoint3d(0, 0, 0);
          vCenterCoords = new IPoint3d(0, 0, 0);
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

          if (newVCenterRadioButton.isSelected()) {
            double x = Double.parseDouble(fieldVCenterCoordX.getText());
            double y = Double.parseDouble(fieldVCenterCoordY.getText());
            double z = Double.parseDouble(fieldVCenterCoordZ.getText());
            vCenterCoords = new IPoint3d(x, y, z);
          }

          aux2 = true;
        } catch (NullPointerException npe) {
          aux2 = false;
        } catch (NumberFormatException nfe) {
          aux2 = false;
        }

        if (aux1 & aux2) {
          if ((!vEndCoords.equals(vStartCoords)) & (!vEndCoords.equals(vCenterCoords))
              & (!vStartCoords.equals(vCenterCoords))) {
            verify();
            if (verify) {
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

                if (newVCenterRadioButton.isSelected()) {
                  opMV.addVertex(vCenterCoords);
                  vCenter = dataStructure.getVerticesList().getLast();
                  vCenter.setCtrlVertex(true);
                } else {
                  if (dataStructure.verifyEdge(vCenterID)) {
                    opMV.addVertex(vCenterCoords);
                    vCenter = dataStructure.getVerticesList().getLast();
                    vCenter.setCtrlVertex(true);
                  } else {
                    vCenter = dataStructure.getVertex(vCenterID);
                    vCenter.setCtrlVertex(true);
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

                if (newVCenterRadioButton.isSelected()) {
                  opMV.addVertex(vCenterCoords);
                  vCenter = dataStructure.getVerticesList().getLast();
                  vCenter.setCtrlVertex(true);
                } else {
                  if (dataStructure.verifyEdge(vCenterID)) {
                    opMV.addVertex(vCenterCoords);
                    vCenter = dataStructure.getVerticesList().getLast();
                    vCenter.setCtrlVertex(true);
                  } else {
                    vCenter = dataStructure.getVertex(vCenterID);
                    vCenter.setCtrlVertex(true);
                  }
                }
              }

              create();
              clearAll();
              repaintAll();
              cmdExtents.execute();
            } else {
              String dist1, dist2;
              dist1 = null;
              dist2 = null;

              if ((vCenterCoords.distance(vStartCoords) < 100) & vCenterCoords.distance(vStartCoords) > 0.001) {
                DecimalFormat fmt1 = new DecimalFormat("0.0000");
                String string1 = fmt1.format(vCenterCoords.distance(vStartCoords));
                String[] part1 = string1.split("[,]");
                dist1 = part1[0] + "." + part1[1];
              }
              if (vCenterCoords.distance(vStartCoords) > 100) {
                double d = vCenterCoords.distance(vStartCoords);
                Integer p = 0;
                while (d > 10) {
                  p = p + 1;
                  d = d / 10;
                }
                DecimalFormat fmt1 = new DecimalFormat("0.0000");
                String string1 = fmt1.format(d);
                String[] part1 = string1.split("[,]");
                dist1 = part1[0] + "." + part1[1] + "E" + p;
              }
              if (vCenterCoords.distance(vStartCoords) < 0.001) {
                double d = vCenterCoords.distance(vStartCoords);
                Integer p = 0;
                while (d < 0.1) {
                  p = p + 1;
                  d = d * 10;
                }
                DecimalFormat fmt1 = new DecimalFormat("0.0000");
                String string1 = fmt1.format(d);
                String[] part1 = string1.split("[,]");
                dist1 = part1[0] + "." + part1[1] + "E-" + p;
              }

              if ((vCenterCoords.distance(vEndCoords) < 100) & vCenterCoords.distance(vEndCoords) > 0.001) {
                DecimalFormat fmt1 = new DecimalFormat("0.0000");
                String string1 = fmt1.format(vCenterCoords.distance(vEndCoords));
                String[] part1 = string1.split("[,]");
                dist2 = part1[0] + "." + part1[1];
              }
              if (vCenterCoords.distance(vEndCoords) > 100) {
                double d = vCenterCoords.distance(vEndCoords);
                Integer p = 0;
                while (d > 10) {
                  p = p + 1;
                  d = d / 10;
                }
                DecimalFormat fmt1 = new DecimalFormat("0.0000");
                String string1 = fmt1.format(d);
                String[] part1 = string1.split("[,]");
                dist2 = part1[0] + "." + part1[1] + "E" + p;
              }
              if (vCenterCoords.distance(vEndCoords) < 0.001) {
                double d = vCenterCoords.distance(vEndCoords);
                Integer p = 0;
                while (d < 1) {
                  p = p + 1;
                  d = d * 10;
                }
                DecimalFormat fmt1 = new DecimalFormat("0.0000");
                String string1 = fmt1.format(d);
                String[] part1 = string1.split("[,]");
                dist2 = part1[0] + "." + part1[1] + "E-" + p;
              }

              JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgDAMsgDist3")
                  + bundle.getString("dlgDAMsgDist1") + dist1 + bundle.getString("dlgDAMsgDist2") + dist2,
                  bundle.getString("dlgDAError"), 2);
            }
          } else {
            JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgDAError3"), bundle.getString("dlgDAError"), 2);
          }
        } else {
          JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgDAError1") + bundle.getString("dlgDAError2"),
              bundle.getString("dlgDAError"), 2);
        }
      }

    });
    getRootPane().setDefaultButton(okButton);

    // ************************************************************************************************************************************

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

    // ************************************************************************************************************************************

    // "close polygon?" check box
    closePolyCheckBox = new JCheckBox();
    closePolyCheckBox.setText(bundle.getString("dlgDAMakeCircularRegion"));
    closePolyCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(closePolyCheckBox);
    closePolyCheckBox.setBounds(10, 180, 280, 25);

    // ************************************************************************************************************************************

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
    existingVCenterRadioButton = new JRadioButton();
    existingVCenterRadioButton.setText(bundle.getString("dlgExisting2"));
    existingVCenterRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    existingVCenterRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    existingVCenterRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (existingVCenterRadioButton.isSelected()) {
          newVCenterRadioButton.setSelected(false);
          labelVCenterCoordX.setEnabled(false);
          fieldVCenterCoordX.setEnabled(false);
          labelVCenterCoordY.setEnabled(false);
          fieldVCenterCoordY.setEnabled(false);
          labelVCenterCoordZ.setEnabled(false);
          fieldVCenterCoordZ.setEnabled(false);
          labelVCenterID.setEnabled(true);
          fieldVCenterID.setEnabled(true);
        } else if (!newVCenterRadioButton.isSelected()) {
          existingVCenterRadioButton.setSelected(true);
        }
      }
    });
    existingVCenterRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex3.add(existingVCenterRadioButton);
    existingVCenterRadioButton.setBounds(5, 15, 130, 20);

    // create new vertex 3 radio button
    newVCenterRadioButton = new JRadioButton();
    newVCenterRadioButton.setText(bundle.getString("dlgCreateNew"));
    newVCenterRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    newVCenterRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    newVCenterRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (newVCenterRadioButton.isSelected()) {
          existingVCenterRadioButton.setSelected(false);
          labelVCenterID.setEnabled(false);
          fieldVCenterID.setEnabled(false);
          labelVCenterCoordX.setEnabled(true);
          fieldVCenterCoordX.setEnabled(true);
          labelVCenterCoordY.setEnabled(true);
          fieldVCenterCoordY.setEnabled(true);
          labelVCenterCoordZ.setEnabled(true);
          fieldVCenterCoordZ.setEnabled(true);
        } else if (!existingVCenterRadioButton.isSelected()) {
          newVCenterRadioButton.setSelected(true);
        }
      }
    });
    newVCenterRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelVertex3.add(newVCenterRadioButton);
    newVCenterRadioButton.setBounds(5, 65, 130, 20);

    // ************************************************************************************************************************************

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

    newVCenterRadioButton.setSelected(false);
    labelVCenterCoordX.setEnabled(false);
    fieldVCenterCoordX.setEnabled(false);
    labelVCenterCoordY.setEnabled(false);
    fieldVCenterCoordY.setEnabled(false);
    labelVCenterCoordZ.setEnabled(false);
    fieldVCenterCoordZ.setEnabled(false);
    existingVCenterRadioButton.setSelected(true);
    labelVCenterID.setEnabled(true);
    fieldVCenterID.setEnabled(true);

    // initial: "close polygon" not selected
    closePolyCheckBox.setSelected(false);

    // warnings
    warning1 = new JLabel();
    warning1.setText(bundle.getString("dlgDAMsg1"));
    warning1.setFont(new Font("Arial", Font.ITALIC, 9));
    getContentPane().add(warning1);
    warning1.setBounds(5, 240, 440, 25);

    warning2 = new JLabel();
    warning2.setText(bundle.getString("dlgDAMsg2"));
    warning2.setFont(new Font("Arial", Font.ITALIC, 9));
    getContentPane().add(warning2);
    warning2.setBounds(5, 252, 430, 25);

  } // end of initComponents

  // ************************************************************************************************************************************

  /**
   * The method disposes this dialog.
   */
  private void close() {
    this.dispose();
  }

  /** {@inheritDoc} */
  public void actionPerformed(ActionEvent e) {
  }

  // ************************************************************************************************************************************

  /**
   * Transform IPoint3D into Vertex
   */
  /**
   * @param p point
   * @return a vertex
   */
  private Vertex makeVertex(IPoint3d p) {

    IPoint3d point = p;
    Vertex v;

    if (dataStructure.getVerticesList().size() == 0) {
      InitHEDS opMVFS = new InitHEDS(dataStructure);
      opMVFS.addVertex(point);
      v = dataStructure.getVerticesList().getLast();
    } else {
      if (dataStructure.getFacesList().size() != 0) {
        if ((dataStructure.getFacesList().getFirst().getId()) == null) {
          dataStructure.getFacesList().removeFirst();
        }
      }

      if (dataStructure.verifyVertex(point)) {
        ConstructVertex opMV = new ConstructVertex(dataStructure);
        opMV.addVertex(point);
        v = dataStructure.getVerticesList().getLast();
      } else {
        v = dataStructure.getVertex(p);
      }
    }

    return v;
  }

  /**
   * This method creates the new edge.
   */
  private void create() {
    // this is an auxiliar point to help the mapping process while creating
    // the arc
    IPoint3d aux = new IPoint3d(vCenter.getCoords().getX() + 15.0, vCenter.getCoords().getY(),
        vCenter.getCoords().getZ());

    if ((vStart != vEnd) & (vStart != null) & (vEnd != null) & (vStart != vCenter)) {
      Arc curve = new Arc(vCenter.getCoords(), vStart.getCoords(), vEnd.getCoords(), aux);

      vEnd.setCoords(curve.getEnd().getCoords());

      ConstructEdge opME = new ConstructEdge(dataStructure);
      opME.addEdge(vStart, vEnd, vCenter, curve);
      controller.setModel(dataStructure);

      try {
        if ((dataStructure.getFacesList().getFirst().getId()) == null) {
          dataStructure.getFacesList().removeFirst();
        }
      } catch (NoSuchElementException nsee) {
      }
    }

    if (hasFaces) {
      if (makeFaceCheckBox.isSelected()) {
        makeFace();
      } else if (closePolyCheckBox.isSelected()) {
        closePoly();
      }
    } else {
      if (closePolyCheckBox.isSelected()) {
        closePoly();
      }
    }
  }

  // ************************************************************************************************************************************

  /**
   * Clears and repaints all fields.
   */
  private void repaintAll() {
    fieldVStartCoordX.setText("0.0");
    fieldVStartCoordY.setText("0.0");
    fieldVStartCoordZ.setText("0.0");
    fieldVStartID.setText("0");
    fieldVEndCoordX.setText("0.0");
    fieldVEndCoordY.setText("0.0");
    fieldVEndCoordZ.setText("0.0");
    if (state.isZLocked()) {
      fieldVEndCoordZ.setText("" + state.getZ());
    }
    fieldVEndID.setText("0");
    fieldVCenterCoordX.setText("0.0");
    fieldVCenterCoordY.setText("0.0");
    fieldVCenterCoordZ.setText("0.0");
    if (state.isZLocked()) {
      fieldVCenterCoordZ.setText("" + state.getZ());
    }
    fieldVCenterID.setText("0");

    fieldVStartCoordX.repaint();
    fieldVStartCoordY.repaint();
    fieldVStartCoordZ.repaint();
    fieldVStartID.repaint();
    fieldVEndCoordX.repaint();
    fieldVEndCoordY.repaint();
    fieldVEndCoordZ.repaint();
    fieldVEndID.repaint();
    fieldVCenterCoordX.repaint();
    fieldVCenterCoordY.repaint();
    fieldVCenterCoordZ.repaint();
    if (state.isZLocked()) {
      fieldVCenterCoordZ.setText("" + state.getZ());
    }
    fieldVCenterID.repaint();

    da.recompose();
    da.display();
  }

  // ************************************************************************************************************************************

  /**
   * Clears the initial variables.
   */
  private void clearAll() {
    vStartCoords = null;
    vEndCoords = null;
    vCenterCoords = null;
    vStart = null;
    vEnd = null;
    vCenter = null;
    verify = false;
  }

  // ************************************************************************************************************************************

  /**
   * Closes the polygon as a circular region.
   */
  private void closePoly() {

    ConstructEdge opME = new ConstructEdge(dataStructure);
    ConstructVertex opMV = new ConstructVertex(dataStructure);
    opMV.addVertex(vCenter.getCoords());
    opME.addEdge(vStart, dataStructure.getVerticesList().getLast());
    opME.addEdge(vEnd, dataStructure.getVerticesList().getLast());
    controller.setModel(dataStructure);
    da.recompose();
    da.display();

  }

  // ************************************************************************************************************************************

  /**
   * Makes a face using the circular region.
   */
  private void makeFace() {
    dataStructure.getVertex(vCenterCoords).setCtrlVertex(false);

    if (dataStructure.verifyEdge(vStart, vCenter) && dataStructure.verifyEdge(vEnd, vCenter)) {
      ConstructEdge opME = new ConstructEdge(dataStructure);
      opME.addEdge(vStart, vCenter);
      opME.addEdge(vEnd, vCenter);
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
    }

  }

  // ************************************************************************************************************************************

  /**
   * Verifies if the distances between the pairs [center-start] and [center-end]
   * are equals. If not, it shows a message to the user reporting this.
   */
  private void verify() {
    double distCS = vCenterCoords.distance(vStartCoords);
    double distCE = vCenterCoords.distance(vEndCoords);
    if (distCS == distCE) {
      verify = true;
    }
  }

} // end
