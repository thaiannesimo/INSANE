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
import br.ufmg.dees.insane.util.geometry.Circle;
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
 * A dialog to draw a circle. <br>
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 19 nov 2008
 */
public class DrawCircleDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  // fields
  private DecimalField fieldForRay1;
  private DecimalField fieldForRay2;
  private DecimalField fieldForCenterV;
  private DecimalField fieldForCenterX;
  private DecimalField fieldForCenterY;
  private DecimalField fieldForCenterZ;

  // labels
  private JLabel labelRay1;
  private JLabel labelRay2;
  private JLabel labelCenterV;
  private JLabel labelCenterX;
  private JLabel labelCenterY;
  private JLabel labelCenterZ;

  // radio buttons
  private JRadioButton centerByVertexRadioButton;
  private JRadioButton centerByCoordsRadioButton;
  private JRadioButton rightRadioButton;
  private JRadioButton leftRadioButton;
  private JRadioButton upRadioButton;
  private JRadioButton downRadioButton;

  // check box
  private JCheckBox fillPolyCheckBox;

  // buttons
  private JButton okCenterByVertexButton;
  private JButton okCenterByCoordsButton;
  private JButton closeButton;

  // panels
  private JPanel panelCenterDecision;
  private JPanel panelCenterByVertex;
  private JPanel panelCenterByCoords;
  private JPanel panelPointPosition;

  private InternalInterface intFrame;
  private HalfEdgeDataStructure dataStructure;
  private Controller controller;
  private DrawingArea da;
  private ViewState state;
  private ResourceBundle bundle;

  private String vertexID;
  private IPoint3d center;
  private double ray;
  private double coordX;
  private double coordY;
  private double coordZ;
  private Vertex vCenter;
  private int pos;
  private Edge edge;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   * @param hasFaces boolean
   */
  public DrawCircleDialog(InternalInterface parent, boolean modal, boolean hasFaces) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    this.state = ((IView) this.intFrame.getView()).getViewState();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJOGL",
        intFrame.getOwner().getLocale());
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

    Dimension dim = new Dimension(270, 323);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgDCTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // panel center decision
    panelCenterDecision = new JPanel();
    panelCenterDecision.setLayout(null);
    panelCenterDecision.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgCenter"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelCenterDecision.setBounds(5, 5, 251, 59);
    getContentPane().add(panelCenterDecision);

    // ************************************************************************************************************************************

    // center by vertex radio button
    centerByVertexRadioButton = new JRadioButton();
    centerByVertexRadioButton.setText(bundle.getString("dlgDCUseExisting"));
    centerByVertexRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    centerByVertexRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    centerByVertexRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (centerByVertexRadioButton.isSelected()) {
          centerByCoordsRadioButton.setSelected(false);
          panelCenterByCoords.setEnabled(false);
          labelCenterX.setEnabled(false);
          fieldForCenterX.setEnabled(false);
          labelCenterY.setEnabled(false);
          fieldForCenterY.setEnabled(false);
          labelCenterZ.setEnabled(false);
          fieldForCenterZ.setEnabled(false);
          labelRay2.setEnabled(false);
          fieldForRay2.setEnabled(false);
          okCenterByCoordsButton.setEnabled(false);

          centerByVertexRadioButton.setSelected(true);
          panelCenterByVertex.setEnabled(true);
          labelCenterV.setEnabled(true);
          fieldForCenterV.setEnabled(true);
          labelRay1.setEnabled(true);
          fieldForRay1.setEnabled(true);
          okCenterByVertexButton.setEnabled(true);
        } else if (!centerByCoordsRadioButton.isSelected()) {
          centerByVertexRadioButton.setSelected(true);
        }
      }
    });
    centerByVertexRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelCenterDecision.add(centerByVertexRadioButton);
    centerByVertexRadioButton.setBounds(5, 15, 230, 20);

    // center by coords radio button
    centerByCoordsRadioButton = new JRadioButton();
    centerByCoordsRadioButton.setText(bundle.getString("dlgDCCreateNew"));
    centerByCoordsRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    centerByCoordsRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    centerByCoordsRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (centerByCoordsRadioButton.isSelected()) {
          centerByCoordsRadioButton.setSelected(true);
          panelCenterByCoords.setEnabled(true);
          labelCenterX.setEnabled(true);
          fieldForCenterX.setEnabled(true);
          labelCenterY.setEnabled(true);
          fieldForCenterY.setEnabled(true);
          labelCenterZ.setEnabled(true);
          fieldForCenterZ.setEnabled(true);
          labelRay2.setEnabled(true);
          fieldForRay2.setEnabled(true);
          okCenterByCoordsButton.setEnabled(true);

          centerByVertexRadioButton.setSelected(false);
          panelCenterByVertex.setEnabled(false);
          labelCenterV.setEnabled(false);
          fieldForCenterV.setEnabled(false);
          labelRay1.setEnabled(false);
          fieldForRay1.setEnabled(false);
          okCenterByVertexButton.setEnabled(false);
        } else if (!centerByVertexRadioButton.isSelected()) {
          centerByCoordsRadioButton.setSelected(true);
        }
      }
    });
    centerByCoordsRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelCenterDecision.add(centerByCoordsRadioButton);
    centerByCoordsRadioButton.setBounds(5, 34, 230, 20);

    // ************************************************************************************************************************************

    // panel center by vertex
    panelCenterByVertex = new JPanel();
    panelCenterByVertex.setLayout(null);
    panelCenterByVertex.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDCPanelExisting"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelCenterByVertex.setBounds(5, 70, 124, 114);
    getContentPane().add(panelCenterByVertex);

    // vertex for center label
    labelCenterV = new JLabel();
    labelCenterV.setText(bundle.getString("dlgVertexID"));
    labelCenterV.setFont(new Font("Arial", Font.PLAIN, 11));
    panelCenterByVertex.add(labelCenterV);
    labelCenterV.setBounds(10, 15, 65, 25);
    // vertex for center field
    fieldForCenterV = new DecimalField();
    fieldForCenterV.setText("0");
    fieldForCenterV.setFont(new Font("Arial", Font.PLAIN, 11));
    panelCenterByVertex.add(fieldForCenterV);
    fieldForCenterV.setBounds(75, 15, 40, 25);
    // ray label
    labelRay1 = new JLabel();
    labelRay1.setText(bundle.getString("dlgDCRay"));
    labelRay1.setFont(new Font("Arial", Font.PLAIN, 11));
    panelCenterByVertex.add(labelRay1);
    labelRay1.setBounds(10, 45, 65, 25);
    // ray field
    fieldForRay1 = new DecimalField();
    fieldForRay1.setText("0.0");
    fieldForRay1.setFont(new Font("Arial", Font.PLAIN, 11));
    panelCenterByVertex.add(fieldForRay1);
    fieldForRay1.setBounds(75, 45, 40, 25);

    // ok [center by vertex] button
    okCenterByVertexButton = new JButton();
    okCenterByVertexButton.setText("OK");
    okCenterByVertexButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panelCenterByVertex.add(okCenterByVertexButton);
    okCenterByVertexButton.setBounds(23, 80, 80, 25);
    okCenterByVertexButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {

        vertexID = fieldForCenterV.getText().trim();
        ray = Double.parseDouble(fieldForRay1.getText());

        for (int i = 0; i < dataStructure.getVerticesList().size(); i++) {
          if ((dataStructure.getVerticesList().get(i).getId().trim()).equals(vertexID.trim())) {
            center = dataStructure.getVerticesList().get(i).getCoords();
            dataStructure.getVerticesList().get(i).setCtrlVertex(true);
            dataStructure.getVerticesList().get(i).setNotMovable(true);
          }
        }

        if ((center != null) & (vertexID != null) & (ray != 0)) {

          create();

          if (fillPolyCheckBox.isSelected()) {
            makeFace();
          }

          fieldForCenterV.setText("0");
          fieldForCenterV.repaint();
          fieldForRay1.setText("0.0");
          fieldForRay1.repaint();

          da.recompose();
          da.display();
        }
      }
    });

    // ************************************************************************************************************************************

    // panel center by coords
    panelCenterByCoords = new JPanel();
    panelCenterByCoords.setLayout(null);
    panelCenterByCoords.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDCPanelNew"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelCenterByCoords.setBounds(132, 70, 124, 174);
    getContentPane().add(panelCenterByCoords);

    // coordinate X of center label
    labelCenterX = new JLabel();
    labelCenterX.setText(bundle.getString("dlgCoordX2"));
    labelCenterX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelCenterByCoords.add(labelCenterX);
    labelCenterX.setBounds(10, 15, 65, 25);
    // coordinate X of center field
    fieldForCenterX = new DecimalField();
    fieldForCenterX.setText("0.0");
    fieldForCenterX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelCenterByCoords.add(fieldForCenterX);
    fieldForCenterX.setBounds(65, 15, 50, 25);
    // coordinate Y of center label
    labelCenterY = new JLabel();
    labelCenterY.setText(bundle.getString("dlgCoordY2"));
    labelCenterY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelCenterByCoords.add(labelCenterY);
    labelCenterY.setBounds(10, 45, 65, 25);
    // coordinate Y of center field
    fieldForCenterY = new DecimalField();
    fieldForCenterY.setText("0.0");
    fieldForCenterY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelCenterByCoords.add(fieldForCenterY);
    fieldForCenterY.setBounds(65, 45, 50, 25);
    // coordinate Z of center label
    labelCenterZ = new JLabel();
    labelCenterZ.setText(bundle.getString("dlgCoordZ2"));
    labelCenterZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelCenterByCoords.add(labelCenterZ);
    labelCenterZ.setBounds(10, 75, 65, 25);
    // coordinate Z of center field
    fieldForCenterZ = new DecimalField();
    fieldForCenterZ.setText("0.0");
    if (state.isZLocked()) {
      fieldForCenterZ.setText("" + state.getZ());
    }
    fieldForCenterZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelCenterByCoords.add(fieldForCenterZ);
    fieldForCenterZ.setBounds(65, 75, 50, 25);
    // ray label
    labelRay2 = new JLabel();
    labelRay2.setText(bundle.getString("dlgDCRay"));
    labelRay2.setFont(new Font("Arial", Font.PLAIN, 11));
    panelCenterByCoords.add(labelRay2);
    labelRay2.setBounds(10, 105, 65, 25);
    // ray field
    fieldForRay2 = new DecimalField();
    fieldForRay2.setText("0.0");
    fieldForRay2.setFont(new Font("Arial", Font.PLAIN, 11));
    panelCenterByCoords.add(fieldForRay2);
    fieldForRay2.setBounds(65, 105, 50, 25);

    // ok [center by coords] button
    okCenterByCoordsButton = new JButton();
    okCenterByCoordsButton.setText("OK");
    okCenterByCoordsButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panelCenterByCoords.add(okCenterByCoordsButton);
    okCenterByCoordsButton.setBounds(23, 140, 80, 25);
    okCenterByCoordsButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {

        coordX = Double.parseDouble(fieldForCenterX.getText());
        coordY = Double.parseDouble(fieldForCenterY.getText());
        coordZ = Double.parseDouble(fieldForCenterZ.getText());
        ray = Double.parseDouble(fieldForRay2.getText());

        center = new IPoint3d(coordX, coordY, coordZ);

        if ((center != null) & (ray != 0)) {
          ConstructVertex opMVc = new ConstructVertex(dataStructure);
          opMVc.addVertex(center);

          dataStructure.getVertex(center).setCtrlVertex(true);
          dataStructure.getVertex(center).setNotMovable(true);

          create();

          if (fillPolyCheckBox.isSelected()) {
            makeFace();
          }

          fieldForCenterX.setText("0.0");
          fieldForCenterX.repaint();
          fieldForCenterY.setText("0.0");
          fieldForCenterY.repaint();
          fieldForCenterZ.setText("0.0");
          fieldForCenterZ.repaint();
          fieldForRay2.setText("0.0");
          fieldForRay2.repaint();
        }

        da.recompose();
        da.display();
      }
    });

    // ************************************************************************************************************************************

    // panel point position
    panelPointPosition = new JPanel();
    panelPointPosition.setLayout(null);
    panelPointPosition.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDCEdgePosition"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelPointPosition.setBounds(5, 185, 124, 59);
    getContentPane().add(panelPointPosition);

    // ************************************************************************************************************************************

    // fill polygon check box
    fillPolyCheckBox = new JCheckBox();
    fillPolyCheckBox.setText(bundle.getString("dlgFill"));
    fillPolyCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(fillPolyCheckBox);
    fillPolyCheckBox.setBounds(10, 243, 250, 25);

    // ************************************************************************************************************************************

    // right position radio button
    rightRadioButton = new JRadioButton();
    rightRadioButton.setText(bundle.getString("dlgDCRight"));
    rightRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    rightRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    rightRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (rightRadioButton.isSelected()) {
          pos = 0;
          leftRadioButton.setSelected(false);
          upRadioButton.setSelected(false);
          downRadioButton.setSelected(false);
        } else if (!leftRadioButton.isSelected() && !upRadioButton.isSelected() && !downRadioButton.isSelected()) {
          rightRadioButton.setSelected(true);
        }
      }
    });
    rightRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelPointPosition.add(rightRadioButton);
    rightRadioButton.setBounds(10, 13, 50, 20);

    // left position radio button
    leftRadioButton = new JRadioButton();
    leftRadioButton.setText(bundle.getString("dlgDCLeft"));
    leftRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    leftRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    leftRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (leftRadioButton.isSelected()) {
          pos = 50;
          rightRadioButton.setSelected(false);
          upRadioButton.setSelected(false);
          downRadioButton.setSelected(false);
        } else if (!rightRadioButton.isSelected() && !upRadioButton.isSelected() && !downRadioButton.isSelected()) {
          leftRadioButton.setSelected(true);
        }
      }
    });
    leftRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelPointPosition.add(leftRadioButton);
    leftRadioButton.setBounds(10, 32, 50, 20);

    // up position radio button
    upRadioButton = new JRadioButton();
    upRadioButton.setText(bundle.getString("dlgDCUp"));
    upRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    upRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    upRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (upRadioButton.isSelected()) {
          pos = 25;
          leftRadioButton.setSelected(false);
          rightRadioButton.setSelected(false);
          downRadioButton.setSelected(false);
        } else if (!leftRadioButton.isSelected() && !rightRadioButton.isSelected() && !downRadioButton.isSelected()) {
          upRadioButton.setSelected(true);
        }
      }
    });
    upRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelPointPosition.add(upRadioButton);
    upRadioButton.setBounds(65, 13, 50, 20);

    // down position radio button
    downRadioButton = new JRadioButton();
    downRadioButton.setText(bundle.getString("dlgDCDown"));
    downRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    downRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    downRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (downRadioButton.isSelected()) {
          pos = 75;
          leftRadioButton.setSelected(false);
          upRadioButton.setSelected(false);
          rightRadioButton.setSelected(false);
        } else if (!leftRadioButton.isSelected() && !upRadioButton.isSelected() && !rightRadioButton.isSelected()) {
          downRadioButton.setSelected(true);
        }
      }
    });
    downRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelPointPosition.add(downRadioButton);
    downRadioButton.setBounds(65, 32, 53, 20);

    // ************************************************************************************************************************************

    // initial position set on "down"
    downRadioButton.setSelected(true);
    pos = 75;

    // initial selection on "center by vertex"
    centerByCoordsRadioButton.setSelected(false);
    panelCenterByCoords.setEnabled(false);
    labelCenterX.setEnabled(false);
    fieldForCenterX.setEnabled(false);
    labelCenterY.setEnabled(false);
    fieldForCenterY.setEnabled(false);
    labelCenterZ.setEnabled(false);
    fieldForCenterZ.setEnabled(false);
    labelRay2.setEnabled(false);
    fieldForRay2.setEnabled(false);
    okCenterByCoordsButton.setEnabled(false);

    centerByVertexRadioButton.setSelected(true);
    panelCenterByVertex.setEnabled(true);
    labelCenterV.setEnabled(true);
    fieldForCenterV.setEnabled(true);
    labelRay1.setEnabled(true);
    fieldForRay1.setEnabled(true);
    okCenterByVertexButton.setEnabled(true);

    // ************************************************************************************************************************************

    // close button
    closeButton = new JButton();
    closeButton.setText(bundle.getString("dlgClose"));
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(closeButton);
    closeButton.setBounds(87, 268, 80, 25);
    closeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        close();
      }
    });

  } // end of initComponents1

  // ************************************************************************************************************************************

  /**
   * Initializes the components of the dialog if the model has not faces.
   * 
   */
  public void initComponents2() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(300, 278);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgDCTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // panel center decision
    panelCenterDecision = new JPanel();
    panelCenterDecision.setLayout(null);
    panelCenterDecision.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgCenter"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelCenterDecision.setBounds(5, 5, 159, 59);
    getContentPane().add(panelCenterDecision);

    // ************************************************************************************************************************************

    // center by vertex radio button
    centerByVertexRadioButton = new JRadioButton();
    centerByVertexRadioButton.setText(bundle.getString("dlgDCUseExisting"));
    centerByVertexRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    centerByVertexRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    centerByVertexRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (centerByVertexRadioButton.isSelected()) {
          centerByCoordsRadioButton.setSelected(false);
          panelCenterByCoords.setEnabled(false);
          labelCenterX.setEnabled(false);
          fieldForCenterX.setEnabled(false);
          labelCenterY.setEnabled(false);
          fieldForCenterY.setEnabled(false);
          labelCenterZ.setEnabled(false);
          fieldForCenterZ.setEnabled(false);
          labelRay2.setEnabled(false);
          fieldForRay2.setEnabled(false);
          okCenterByCoordsButton.setEnabled(false);

          centerByVertexRadioButton.setSelected(true);
          panelCenterByVertex.setEnabled(true);
          labelCenterV.setEnabled(true);
          fieldForCenterV.setEnabled(true);
          labelRay1.setEnabled(true);
          fieldForRay1.setEnabled(true);
          okCenterByVertexButton.setEnabled(true);
        } else if (!centerByCoordsRadioButton.isSelected()) {
          centerByVertexRadioButton.setSelected(true);
        }
      }
    });
    centerByVertexRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelCenterDecision.add(centerByVertexRadioButton);
    centerByVertexRadioButton.setBounds(5, 15, 150, 20);

    // center by coords radio button
    centerByCoordsRadioButton = new JRadioButton();
    centerByCoordsRadioButton.setText(bundle.getString("dlgDCCreateNew"));
    centerByCoordsRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    centerByCoordsRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    centerByCoordsRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (centerByCoordsRadioButton.isSelected()) {
          centerByCoordsRadioButton.setSelected(true);
          panelCenterByCoords.setEnabled(true);
          labelCenterX.setEnabled(true);
          fieldForCenterX.setEnabled(true);
          labelCenterY.setEnabled(true);
          fieldForCenterY.setEnabled(true);
          labelCenterZ.setEnabled(true);
          fieldForCenterZ.setEnabled(true);
          labelRay2.setEnabled(true);
          fieldForRay2.setEnabled(true);
          okCenterByCoordsButton.setEnabled(true);

          centerByVertexRadioButton.setSelected(false);
          panelCenterByVertex.setEnabled(false);
          labelCenterV.setEnabled(false);
          fieldForCenterV.setEnabled(false);
          labelRay1.setEnabled(false);
          fieldForRay1.setEnabled(false);
          okCenterByVertexButton.setEnabled(false);
        } else if (!centerByVertexRadioButton.isSelected()) {
          centerByCoordsRadioButton.setSelected(true);
        }
      }
    });
    centerByCoordsRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelCenterDecision.add(centerByCoordsRadioButton);
    centerByCoordsRadioButton.setBounds(5, 34, 150, 20);

    // ************************************************************************************************************************************

    // panel center by vertex
    panelCenterByVertex = new JPanel();
    panelCenterByVertex.setLayout(null);
    panelCenterByVertex.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDCPanelExisting"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelCenterByVertex.setBounds(5, 68, 159, 114);
    getContentPane().add(panelCenterByVertex);

    // vertex for center label
    labelCenterV = new JLabel();
    labelCenterV.setText(bundle.getString("dlgDCVertexID"));
    labelCenterV.setFont(new Font("Arial", Font.PLAIN, 11));
    panelCenterByVertex.add(labelCenterV);
    labelCenterV.setBounds(10, 15, 80, 25);
    // vertex for center field
    fieldForCenterV = new DecimalField();
    fieldForCenterV.setText("0");
    fieldForCenterV.setFont(new Font("Arial", Font.PLAIN, 11));
    panelCenterByVertex.add(fieldForCenterV);
    fieldForCenterV.setBounds(110, 15, 40, 25);
    fieldForCenterV.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldForCenterV.setSelectionStart(0);
        fieldForCenterV.setSelectionEnd(fieldForCenterV.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });
    // ray label
    labelRay1 = new JLabel();
    labelRay1.setText(bundle.getString("dlgDCRay"));
    labelRay1.setFont(new Font("Arial", Font.PLAIN, 11));
    panelCenterByVertex.add(labelRay1);
    labelRay1.setBounds(10, 45, 65, 25);
    // ray field
    fieldForRay1 = new DecimalField();
    fieldForRay1.setText("0.0");
    fieldForRay1.setFont(new Font("Arial", Font.PLAIN, 11));
    panelCenterByVertex.add(fieldForRay1);
    fieldForRay1.setBounds(110, 45, 40, 25);
    fieldForRay1.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldForRay1.setSelectionStart(0);
        fieldForRay1.setSelectionEnd(fieldForRay1.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });

    // ok [center by vertex] button
    okCenterByVertexButton = new JButton();
    okCenterByVertexButton.setText("OK");
    okCenterByVertexButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panelCenterByVertex.add(okCenterByVertexButton);
    okCenterByVertexButton.setBounds(38, 80, 80, 25);
    okCenterByVertexButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        boolean aux = false;

        try {
          vertexID = fieldForCenterV.getText().trim();
          ray = Double.parseDouble(fieldForRay1.getText());
          aux = true;
        } catch (NumberFormatException nfe) {
          aux = false;
        } catch (NullPointerException npe) {
          aux = false;
        }

        if ((aux) & (ray > 0)) {
          if (dataStructure.verifyEdge(vertexID)) {
            ConstructVertex opMV = new ConstructVertex(dataStructure);
            opMV.addVertex(dataStructure.getVertex(vertexID).getCoords());
            vCenter = dataStructure.getVerticesList().getLast();
            vCenter.setCtrlVertex(true);
          } else {
            vCenter = dataStructure.getVertex(vertexID);
            vCenter.setCtrlVertex(true);
          }
          center = vCenter.getCoords();

          if ((center != null) & (vertexID != null) & (ray != 0)) {
            create();

            fieldForCenterV.setText("0");
            fieldForCenterV.repaint();
            fieldForRay1.setText("0.0");
            fieldForRay1.repaint();

            da.recompose();
            da.display();
          }
        } else {
          JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgDCError1") + bundle.getString("dlgDCError3"),
              bundle.getString("dlgDCError"), 2);
        }
      }
    });

    // ************************************************************************************************************************************

    // panel center by coords
    panelCenterByCoords = new JPanel();
    panelCenterByCoords.setLayout(null);
    panelCenterByCoords.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDCPanelNew"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelCenterByCoords.setBounds(167, 5, 124, 176);
    getContentPane().add(panelCenterByCoords);

    // coordinate X of center label
    labelCenterX = new JLabel();
    labelCenterX.setText(bundle.getString("dlgCoordX2"));
    labelCenterX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelCenterByCoords.add(labelCenterX);
    labelCenterX.setBounds(10, 15, 65, 25);
    // coordinate X of center field
    fieldForCenterX = new DecimalField();
    fieldForCenterX.setText("0.0");
    fieldForCenterX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelCenterByCoords.add(fieldForCenterX);
    fieldForCenterX.setBounds(65, 15, 50, 25);
    fieldForCenterX.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldForCenterX.setSelectionStart(0);
        fieldForCenterX.setSelectionEnd(fieldForCenterX.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });
    // coordinate Y of center label
    labelCenterY = new JLabel();
    labelCenterY.setText(bundle.getString("dlgCoordY2"));
    labelCenterY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelCenterByCoords.add(labelCenterY);
    labelCenterY.setBounds(10, 45, 65, 25);
    // coordinate Y of center field
    fieldForCenterY = new DecimalField();
    fieldForCenterY.setText("0.0");
    fieldForCenterY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelCenterByCoords.add(fieldForCenterY);
    fieldForCenterY.setBounds(65, 45, 50, 25);
    fieldForCenterY.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldForCenterY.setSelectionStart(0);
        fieldForCenterY.setSelectionEnd(fieldForCenterY.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });
    // coordinate Z of center label
    labelCenterZ = new JLabel();
    labelCenterZ.setText(bundle.getString("dlgCoordZ2"));
    labelCenterZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelCenterByCoords.add(labelCenterZ);
    labelCenterZ.setBounds(10, 75, 65, 25);
    // coordinate Z of center field
    fieldForCenterZ = new DecimalField();
    fieldForCenterZ.setText("0.0");
    if (state.isZLocked()) {
      fieldForCenterZ.setText("" + state.getZ());
    }
    fieldForCenterZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelCenterByCoords.add(fieldForCenterZ);
    fieldForCenterZ.setBounds(65, 75, 50, 25);
    fieldForCenterZ.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldForCenterZ.setSelectionStart(0);
        fieldForCenterZ.setSelectionEnd(fieldForCenterZ.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });
    // ray label
    labelRay2 = new JLabel();
    labelRay2.setText(bundle.getString("dlgDCRay"));
    labelRay2.setFont(new Font("Arial", Font.PLAIN, 11));
    panelCenterByCoords.add(labelRay2);
    labelRay2.setBounds(10, 105, 65, 25);
    // ray field
    fieldForRay2 = new DecimalField();
    fieldForRay2.setText("0.0");
    fieldForRay2.setFont(new Font("Arial", Font.PLAIN, 11));
    panelCenterByCoords.add(fieldForRay2);
    fieldForRay2.setBounds(65, 105, 50, 25);
    fieldForRay2.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldForRay2.setSelectionStart(0);
        fieldForRay2.setSelectionEnd(fieldForRay2.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });

    // ok [center by coords] button
    okCenterByCoordsButton = new JButton();
    okCenterByCoordsButton.setText("OK");
    okCenterByCoordsButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panelCenterByCoords.add(okCenterByCoordsButton);
    okCenterByCoordsButton.setBounds(23, 142, 80, 25);
    okCenterByCoordsButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        boolean aux = false;

        try {
          coordX = Double.parseDouble(fieldForCenterX.getText());
          coordY = Double.parseDouble(fieldForCenterY.getText());
          coordZ = Double.parseDouble(fieldForCenterZ.getText());
          ray = Double.parseDouble(fieldForRay2.getText());
          aux = true;
        } catch (NumberFormatException nfe) {
          coordX = 0;
          coordY = 0;
          coordZ = 0;
          aux = false;
        } catch (NullPointerException npe) {
          coordX = 0;
          coordY = 0;
          coordZ = 0;
          aux = false;
        }

        center = new IPoint3d(coordX, coordY, coordZ);

        if ((aux) & (ray > 0)) {
          if ((center != null) & (ray != 0)) {
            ConstructVertex opMVc = new ConstructVertex(dataStructure);
            opMVc.addVertex(center);

            dataStructure.getVerticesList().getLast().setCtrlVertex(true);
            dataStructure.getVerticesList().getLast().setNotMovable(true);
            vCenter = dataStructure.getVerticesList().getLast();

            create();

            fieldForCenterX.setText("0.0");
            fieldForCenterX.repaint();
            fieldForCenterY.setText("0.0");
            fieldForCenterY.repaint();
            fieldForCenterZ.setText("0.0");
            fieldForCenterZ.repaint();
            fieldForRay2.setText("0.0");
            fieldForRay2.repaint();
          }

          if (dataStructure.getFacesList().size() != 0) {
            if ((dataStructure.getFacesList().getFirst().getId()) == null) {
              dataStructure.getFacesList().removeFirst();
            }
          }
          da.recompose();
          da.display();
        } else {
          JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgDCError1") + bundle.getString("dlgDCError2"),
              bundle.getString("dlgDCError"), 2);
        }
      }
    });

    // ************************************************************************************************************************************

    // panel point position
    panelPointPosition = new JPanel();
    panelPointPosition.setLayout(null);
    panelPointPosition.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDCEdgePosition"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelPointPosition.setBounds(5, 185, 159, 59);
    getContentPane().add(panelPointPosition);

    // right position radio button
    rightRadioButton = new JRadioButton();
    rightRadioButton.setText(bundle.getString("dlgDCRight"));
    rightRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    rightRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    rightRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (rightRadioButton.isSelected()) {
          pos = 0;
          leftRadioButton.setSelected(false);
          upRadioButton.setSelected(false);
          downRadioButton.setSelected(false);
        } else if (!leftRadioButton.isSelected() && !upRadioButton.isSelected() && !downRadioButton.isSelected()) {
          rightRadioButton.setSelected(true);
        }
      }
    });
    rightRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelPointPosition.add(rightRadioButton);
    rightRadioButton.setBounds(10, 13, 70, 20);

    // left position radio button
    leftRadioButton = new JRadioButton();
    leftRadioButton.setText(bundle.getString("dlgDCLeft"));
    leftRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    leftRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    leftRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (leftRadioButton.isSelected()) {
          pos = 50;
          rightRadioButton.setSelected(false);
          upRadioButton.setSelected(false);
          downRadioButton.setSelected(false);
        } else if (!rightRadioButton.isSelected() && !upRadioButton.isSelected() && !downRadioButton.isSelected()) {
          leftRadioButton.setSelected(true);
        }
      }
    });
    leftRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelPointPosition.add(leftRadioButton);
    leftRadioButton.setBounds(10, 32, 80, 20);

    // up position radio button
    upRadioButton = new JRadioButton();
    upRadioButton.setText(bundle.getString("dlgDCUp"));
    upRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    upRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    upRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (upRadioButton.isSelected()) {
          pos = 25;
          leftRadioButton.setSelected(false);
          rightRadioButton.setSelected(false);
          downRadioButton.setSelected(false);
        } else if (!leftRadioButton.isSelected() && !rightRadioButton.isSelected() && !downRadioButton.isSelected()) {
          upRadioButton.setSelected(true);
        }
      }
    });
    upRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelPointPosition.add(upRadioButton);
    upRadioButton.setBounds(95, 13, 55, 20);

    // down position radio button
    downRadioButton = new JRadioButton();
    downRadioButton.setText(bundle.getString("dlgDCDown"));
    downRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    downRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    downRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (downRadioButton.isSelected()) {
          pos = 75;
          leftRadioButton.setSelected(false);
          upRadioButton.setSelected(false);
          rightRadioButton.setSelected(false);
        } else if (!leftRadioButton.isSelected() && !upRadioButton.isSelected() && !rightRadioButton.isSelected()) {
          downRadioButton.setSelected(true);
        }
      }
    });
    downRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelPointPosition.add(downRadioButton);
    downRadioButton.setBounds(95, 32, 55, 20);

    // ************************************************************************************************************************************

    // initial position set on "down"
    downRadioButton.setSelected(true);
    pos = 75;

    // initial selection on "center by vertex"
    centerByCoordsRadioButton.setSelected(false);
    panelCenterByCoords.setEnabled(false);
    labelCenterX.setEnabled(false);
    fieldForCenterX.setEnabled(false);
    labelCenterY.setEnabled(false);
    fieldForCenterY.setEnabled(false);
    labelCenterZ.setEnabled(false);
    fieldForCenterZ.setEnabled(false);
    labelRay2.setEnabled(false);
    fieldForRay2.setEnabled(false);
    okCenterByCoordsButton.setEnabled(false);

    centerByVertexRadioButton.setSelected(true);
    panelCenterByVertex.setEnabled(true);
    labelCenterV.setEnabled(true);
    fieldForCenterV.setEnabled(true);
    labelRay1.setEnabled(true);
    fieldForRay1.setEnabled(true);
    okCenterByVertexButton.setEnabled(true);
    getRootPane().setDefaultButton(okCenterByVertexButton);

    // ************************************************************************************************************************************

    // close button
    closeButton = new JButton();
    closeButton.setText(bundle.getString("dlgClose"));
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(closeButton);
    closeButton.setBounds(190, 203, 80, 25);
    closeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        close();
      }
    });

  } // end of initComponents2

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
   * This method calculates and creates the new vertex for the edge and also the
   * edge itself.
   */
  private void create() {

    ConstructVertex opMV = new ConstructVertex(dataStructure);
    IPoint3d p = new IPoint3d();
    if (pos == 0) {
      p.setX(center.getX() + ray);
      p.setY(center.getY());
      p.setZ(center.getZ());
    }
    if (pos == 25) {
      p.setX(center.getX());
      p.setY(center.getY() + ray);
      p.setZ(center.getZ());
    }
    if (pos == 50) {
      p.setX(center.getX() - ray);
      p.setY(center.getY());
      p.setZ(center.getZ());
    }
    if (pos == 75) {
      p.setX(center.getX());
      p.setY(center.getY() - ray);
      p.setZ(center.getZ());
    }
    opMV.addVertex(p);

    Circle curve = new Circle(center, p);
    Vertex vertex = dataStructure.getVerticesList().getLast();

    ConstructEdge opME = new ConstructEdge(dataStructure);
    opME.addEdge(vertex, vertex, vCenter, curve);
    controller.setModel(dataStructure);
    da.recompose();
    da.display();
    ray = 0;
  }

  // ************************************************************************************************************************************

  /**
   * This method makes a circular face using the circular shape.
   */
  private void makeFace() {
    ArrayList<Edge> circleEdgesList = new ArrayList<Edge>();
    Circle auxCurve = (Circle) edge.getShapeCurve();
    int np = auxCurve.getAuxiliarPoints().length;
    for (int a = 0; a < (np - 1); a++) {
      IPoint3d coord1 = auxCurve.getAuxiliarPoints()[a];
      IPoint3d coord2 = auxCurve.getAuxiliarPoints()[a + 1];
      Vertex v1 = new Vertex("", coord1);
      Vertex v2 = new Vertex("", coord2);
      Edge aux = new Edge(v1, v2);
      circleEdgesList.add(aux);
    }

    IPoint3d coord1 = auxCurve.getAuxiliarPoints()[0];
    IPoint3d coord2 = auxCurve.getAuxiliarPoints()[np - 1];
    Vertex v1 = new Vertex("", coord1);
    Vertex v2 = new Vertex("", coord2);
    Edge aux = new Edge(v1, v2);
    circleEdgesList.add(aux);

    if (circleEdgesList.size() > 2) {

      LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
      heList = dataStructure.getHalfEdgesToFace(circleEdgesList);

      ConstructFace opMF = new ConstructFace(dataStructure);
      opMF.addFace(heList);

      dataStructure.getFacesList().getLast().getLoopList().get(0).getHalfEdgeList().get(0).setEdge(edge);
      dataStructure.getFacesList().getLast().getLoopList().get(0).getHalfEdgeList().get(0).setVertex(edge.getVStart());
      dataStructure.getFacesList().getLast().getLoopList().get(0).setHalfEdgeList(heList);

      controller.setModel(dataStructure);
    }
  }

} // end
