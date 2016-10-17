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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructVertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.CreateHole;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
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

/**
 * A dialog to draw a circle. <br>
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 30 jan 2009
 */
public class MakeCircularHoleDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  // fields
  private DecimalField fieldForSelFaceID;
  private DecimalField fieldForRay1;
  private DecimalField fieldForRay2;
  private DecimalField fieldForCenterV;
  private DecimalField fieldForCenterX;
  private DecimalField fieldForCenterY;
  private DecimalField fieldForCenterZ;

  // labels
  private JLabel labelSelFaceID;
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

  // buttons
  private JButton okCenterByVertexButton;
  private JButton okCenterByCoordsButton;
  private JButton closeButton;

  // panels
  private JPanel panelSelectFace;
  private JPanel panelCenterDecision;
  private JPanel panelCenterByVertex;
  private JPanel panelCenterByCoords;
  private JPanel panelPointPosition;

  private InternalInterface intFrame;
  private HalfEdgeDataStructure dataStructure;
  private Controller controller;
  private DrawingArea da;
  private ResourceBundle bundle;

  private String vertexID;
  private IPoint3d center;
  private double ray;
  private double coordX;
  private double coordY;
  private double coordZ;
  private int pos;
  private String faceID;
  private Face faceOriginal;
  private LinkedList<IPoint3d> pList = new LinkedList<IPoint3d>();

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public MakeCircularHoleDialog(InternalInterface parent, boolean modal) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    this.controller = (Controller) ((IView) parent.getView()).getController();
    this.da = (DrawingArea) ((IView) parent.getView()).getDrawingArea();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJOGL",
        intFrame.getOwner().getLocale());
    initComponents();
  }

  // ************************************************************************************************************************************

  /**
   * Initializes the components of the dialog.
   * 
   */
  public void initComponents() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(270, 365);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgMCHTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // panel face selection
    panelSelectFace = new JPanel();
    panelSelectFace.setLayout(null);
    panelSelectFace.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgMCHFaceSelection"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelSelectFace.setBounds(5, 5, 251, 45);
    getContentPane().add(panelSelectFace);

    // label face ID
    labelSelFaceID = new JLabel();
    labelSelFaceID.setText(bundle.getString("dlgFaceID"));
    labelSelFaceID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelSelectFace.add(labelSelFaceID);
    labelSelFaceID.setBounds(10, 15, 65, 25);

    // field face ID
    fieldForSelFaceID = new DecimalField();
    fieldForSelFaceID.setText("0");
    fieldForSelFaceID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelSelectFace.add(fieldForSelFaceID);
    fieldForSelFaceID.setBounds(60, 15, 50, 25);

    // ************************************************************************************************************************************

    // panel center decision
    panelCenterDecision = new JPanel();
    panelCenterDecision.setLayout(null);
    panelCenterDecision.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgCenter"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelCenterDecision.setBounds(5, 55, 251, 59);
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

          panelPointPosition.setEnabled(true);
          rightRadioButton.setEnabled(true);
          leftRadioButton.setEnabled(true);
          upRadioButton.setEnabled(true);
          downRadioButton.setEnabled(true);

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

          panelPointPosition.setEnabled(true);
          rightRadioButton.setEnabled(true);
          leftRadioButton.setEnabled(true);
          upRadioButton.setEnabled(true);
          downRadioButton.setEnabled(true);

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
    panelCenterByVertex.setBounds(5, 120, 124, 114);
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

        faceOriginal = null;
        faceID = fieldForSelFaceID.getText().trim();
        faceOriginal = dataStructure.getFace(faceID);

        vertexID = fieldForCenterV.getText().trim();
        ray = Double.parseDouble(fieldForRay1.getText());

        for (int i = 0; i < dataStructure.getVerticesList().size(); i++) {
          if ((dataStructure.getVerticesList().get(i).getId().trim()).equals(vertexID.trim())) {
            center = dataStructure.getVerticesList().get(i).getCoords();
            dataStructure.getVerticesList().get(i).setCtrlVertex(true);
          }
        }

        if ((center != null) & (vertexID != null) & (ray != 0)) {

          if (faceOriginal.getId() != null) {
            create();

            fieldForSelFaceID.setText("0");
            fieldForCenterV.setText("0");
            fieldForRay1.setText("0.0");
            fieldForSelFaceID.repaint();
            fieldForCenterV.repaint();
            fieldForRay1.repaint();
          } else {
            JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgMCHMsg"), "Ooops...", 2);
          }

        }

        da.recompose();
        da.display();
      }
    });

    // ************************************************************************************************************************************

    // panel center by coords
    panelCenterByCoords = new JPanel();
    panelCenterByCoords.setLayout(null);
    panelCenterByCoords.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDCPanelNew"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelCenterByCoords.setBounds(132, 120, 124, 174);
    getContentPane().add(panelCenterByCoords);

    // coordinate X of center label
    labelCenterX = new JLabel();
    labelCenterX.setText(bundle.getString("dlgCoordX"));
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
    labelCenterY.setText(bundle.getString("dlgCoordY"));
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
    labelCenterZ.setText(bundle.getString("dlgCoordZ"));
    labelCenterZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelCenterByCoords.add(labelCenterZ);
    labelCenterZ.setBounds(10, 75, 65, 25);
    // coordinate Z of center field
    fieldForCenterZ = new DecimalField();
    fieldForCenterZ.setText("0.0");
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

        faceOriginal = null;
        faceID = fieldForSelFaceID.getText().trim();
        faceOriginal = dataStructure.getFace(faceID);

        coordX = Double.parseDouble(fieldForCenterX.getText());
        coordY = Double.parseDouble(fieldForCenterY.getText());
        coordZ = Double.parseDouble(fieldForCenterZ.getText());
        ray = Double.parseDouble(fieldForRay2.getText());

        center = new IPoint3d(coordX, coordY, coordZ);

        if ((center != null) & (ray != 0)) {
          if (faceOriginal.getId() != null) {
            ConstructVertex opMVc = new ConstructVertex(dataStructure);
            opMVc.addVertex(center);

            dataStructure.getVertex(center).setCtrlVertex(true);
            dataStructure.getVertex(center).setNotMovable(true);

            create();

            fieldForSelFaceID.setText("0");
            fieldForCenterX.setText("0.0");
            fieldForCenterY.setText("0.0");
            fieldForCenterZ.setText("0.0");
            fieldForRay2.setText("0.0");
            fieldForSelFaceID.repaint();
            fieldForCenterX.repaint();
            fieldForCenterY.repaint();
            fieldForCenterZ.repaint();
            fieldForRay2.repaint();
          } else {
            JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgMCHMsg"), "Ooops...", 2);
          }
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
    panelPointPosition.setBounds(5, 235, 124, 59);
    getContentPane().add(panelPointPosition);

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
        } else if (!leftRadioButton.isSelected() && !downRadioButton.isSelected() && !upRadioButton.isSelected()) {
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
        } else if (!rightRadioButton.isSelected() && !downRadioButton.isSelected() && !upRadioButton.isSelected()) {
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
        } else if (!leftRadioButton.isSelected() && !downRadioButton.isSelected() && !rightRadioButton.isSelected()) {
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
        } else if (!leftRadioButton.isSelected() && !rightRadioButton.isSelected() && !upRadioButton.isSelected()) {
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

    panelPointPosition.setEnabled(true);
    rightRadioButton.setEnabled(true);
    leftRadioButton.setEnabled(true);
    upRadioButton.setEnabled(true);
    downRadioButton.setEnabled(true);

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
    closeButton.setBounds(87, 300, 80, 25);
    closeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        close();
      }
    });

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

    // creates the circular edge
    for (double a = 0; a < 2 * Math.PI; a += 2 * Math.PI / 100) {
      double x = ray * Math.cos(a) + center.getX();
      double y = ray * Math.sin(a) + center.getY();

      IPoint3d point = new IPoint3d();
      point.setX(x);
      point.setY(y);
      point.setZ(center.getZ());

      pList.add(point);
    }

    Circle curve = new Circle(center, p);
    Vertex vertex = dataStructure.getVerticesList().getLast();
    Vertex centralV = new Vertex(vertexID, center);

    ConstructEdge opME = new ConstructEdge(dataStructure);
    opME.addEdge(vertex, vertex, centralV, curve);
    Edge edge = dataStructure.getEdgesList().getLast();

    // kills the internal face and creates the hole on the original face
    CreateHole opKFME = new CreateHole(dataStructure);
    opKFME.makeCircularHole(faceOriginal, edge);

    controller.setModel(dataStructure);
  }

} // end
