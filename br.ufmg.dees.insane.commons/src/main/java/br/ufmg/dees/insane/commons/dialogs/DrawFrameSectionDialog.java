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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructVertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.InitHEDS;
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
 * A dialog to create frame sections.
 * 
 * @author Nassrrlh, Jale Peterson.
 * @since 03/03/2011
 */

public class DrawFrameSectionDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  // labels
  private JLabel labelVCoordX;
  private JLabel labelVCoordY;
  private JLabel labelVCoordZ;
  private JLabel labelLength;
  private JLabel labelHeight;
  private JLabel labelBreadth;
  private JLabel labelSubHor;
  private JLabel labelSubVer;
  private JLabel labelSubHeight;

  // fields
  private DecimalField fieldVCoordX;
  private DecimalField fieldVCoordY;
  private DecimalField fieldVCoordZ;
  private DecimalField fieldLength;
  private DecimalField fieldHeight;
  private DecimalField fieldBreadth;
  private DecimalField fieldSubHor;
  private DecimalField fieldSubVer;
  private DecimalField fieldSubHeight;

  // buttons
  private JButton okButton;
  private JButton closeButton;

  // radio buttons
  private JRadioButton modelT;
  private JRadioButton modelI;
  private JRadioButton modelC;
  private JRadioButton modelL;

  // panels
  private JPanel panelVertex;
  private JPanel panelDimensions;
  private JPanel panelSubdivisions;
  private JPanel panelModels;

  private InternalInterface intFrame;
  private HalfEdgeDataStructure dataStructure;
  private Controller controller;
  private DrawingArea da;
  private ResourceBundle bundle;

  private int subHor;
  private int subVer;
  private int subHeight;
  private IPoint3d v1Coords, v2Coords;
  private double x, y, z;
  private double length, height, breadth;
  private double tol;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public DrawFrameSectionDialog(InternalInterface parent, boolean modal) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    ((IView) this.intFrame.getView()).getViewState();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJOGL",
        intFrame.getOwner().getLocale());
    initComponents();
  }

  // ****************************************************************************

  /**
   * Initializes the components of the dialog.
   * 
   */
  public void initComponents() {

    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(305, 305);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgDFSectionTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // panel vertex
    panelVertex = new JPanel();
    panelVertex.setLayout(null);
    panelVertex.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDFSectionVertex"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertex.setBounds(5, 5, 140, 100);
    getContentPane().add(panelVertex);

    // label vertex coordinate X
    labelVCoordX = new JLabel();
    labelVCoordX.setText(bundle.getString("dlgCoordX"));
    labelVCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(labelVCoordX);
    labelVCoordX.setBounds(10, 15, 65, 25);

    // field vertex coordinate X
    fieldVCoordX = new DecimalField();
    fieldVCoordX.setText("0.0");
    fieldVCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(fieldVCoordX);
    fieldVCoordX.setBounds(80, 15, 50, 25);

    // label vertex coordinate Y
    labelVCoordY = new JLabel();
    labelVCoordY.setText(bundle.getString("dlgCoordY"));
    labelVCoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(labelVCoordY);
    labelVCoordY.setBounds(10, 40, 65, 25);

    // field vertex coordinate Y
    fieldVCoordY = new DecimalField();
    fieldVCoordY.setText("0.0");
    fieldVCoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(fieldVCoordY);
    fieldVCoordY.setBounds(80, 40, 50, 25);

    // label vertex coordinate Z
    labelVCoordZ = new JLabel();
    labelVCoordZ.setText(bundle.getString("dlgCoordZ"));
    labelVCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(labelVCoordZ);
    labelVCoordZ.setBounds(10, 65, 65, 25);

    // field vertex coordinate Z
    fieldVCoordZ = new DecimalField();
    fieldVCoordZ.setText("0.0");
    fieldVCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(fieldVCoordZ);
    fieldVCoordZ.setBounds(80, 65, 50, 25);

    // panel dimensions
    panelDimensions = new JPanel();
    panelDimensions.setLayout(null);
    panelDimensions.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDFSectionDim"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelDimensions.setBounds(150, 5, 140, 100);
    getContentPane().add(panelDimensions);

    // label length
    labelLength = new JLabel();
    labelLength.setText(bundle.getString("dlgDFSectionLength"));
    labelLength.setFont(new Font("Arial", Font.PLAIN, 11));
    panelDimensions.add(labelLength);
    labelLength.setBounds(10, 15, 65, 25);

    // field length
    fieldLength = new DecimalField();
    fieldLength.setText("0.0");
    fieldLength.setFont(new Font("Arial", Font.PLAIN, 11));
    panelDimensions.add(fieldLength);
    fieldLength.setBounds(80, 15, 50, 25);

    // label breadth
    labelBreadth = new JLabel();
    labelBreadth.setText(bundle.getString("dlgDFSectionBreadth"));
    labelBreadth.setFont(new Font("Arial", Font.PLAIN, 11));
    panelDimensions.add(labelBreadth);
    labelBreadth.setBounds(10, 40, 65, 25);

    // field breadth
    fieldBreadth = new DecimalField();
    fieldBreadth.setText("0.0");
    fieldBreadth.setFont(new Font("Arial", Font.PLAIN, 11));
    panelDimensions.add(fieldBreadth);
    fieldBreadth.setBounds(80, 40, 50, 25);

    // label height
    labelHeight = new JLabel();
    labelHeight.setText(bundle.getString("dlgDFSectionHeight"));
    labelHeight.setFont(new Font("Arial", Font.PLAIN, 11));
    panelDimensions.add(labelHeight);
    labelHeight.setBounds(10, 65, 65, 25);

    // field height
    fieldHeight = new DecimalField();
    fieldHeight.setText("0.0");
    fieldHeight.setFont(new Font("Arial", Font.PLAIN, 11));
    panelDimensions.add(fieldHeight);
    fieldHeight.setBounds(80, 65, 50, 25);

    // panel subdivisions
    panelSubdivisions = new JPanel();
    panelSubdivisions.setLayout(null);
    panelSubdivisions.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDFSectionSub"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelSubdivisions.setBounds(5, 105, 285, 75);
    getContentPane().add(panelSubdivisions);

    // label subdivisions (horizontal)
    labelSubHor = new JLabel();
    labelSubHor.setText(bundle.getString("dlgDFSectionLength"));
    labelSubHor.setFont(new Font("Arial", Font.PLAIN, 11));
    panelSubdivisions.add(labelSubHor);
    labelSubHor.setBounds(10, 17, 65, 25);

    // field subdivisions (horizontal)
    fieldSubHor = new DecimalField();
    fieldSubHor.setText("1");
    fieldSubHor.setFont(new Font("Arial", Font.PLAIN, 11));
    panelSubdivisions.add(fieldSubHor);
    fieldSubHor.setBounds(80, 17, 50, 25);

    // label subdivisions (vertical)
    labelSubVer = new JLabel();
    labelSubVer.setText(bundle.getString("dlgDFSectionBreadth"));
    labelSubVer.setFont(new Font("Arial", Font.PLAIN, 11));
    panelSubdivisions.add(labelSubVer);
    labelSubVer.setBounds(155, 17, 65, 25);

    // field subdivisions (vertical)
    fieldSubVer = new DecimalField();
    fieldSubVer.setText("1");
    fieldSubVer.setFont(new Font("Arial", Font.PLAIN, 11));
    panelSubdivisions.add(fieldSubVer);
    fieldSubVer.setBounds(225, 17, 50, 25);

    // label subdivisions (breadth)
    labelSubHeight = new JLabel();
    labelSubHeight.setText(bundle.getString("dlgDFSectionHeight"));
    labelSubHeight.setFont(new Font("Arial", Font.PLAIN, 11));
    panelSubdivisions.add(labelSubHeight);
    labelSubHeight.setBounds(10, 40, 65, 25);

    // field subdivisions (breadth)
    fieldSubHeight = new DecimalField();
    fieldSubHeight.setText("1");
    fieldSubHeight.setFont(new Font("Arial", Font.PLAIN, 11));
    panelSubdivisions.add(fieldSubHeight);
    fieldSubHeight.setBounds(80, 42, 50, 25);

    // panel models
    panelModels = new JPanel();
    panelModels.setLayout(null);
    panelModels.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDFSectionModels"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelModels.setBounds(5, 180, 285, 45);
    getContentPane().add(panelModels);

    // radio button T model
    modelT = new JRadioButton();
    modelT.setText(bundle.getString("dlgDFSectionModelT"));
    modelT.setFont(new Font("Arial", Font.PLAIN, 11));
    modelT.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    modelT.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (modelT.isSelected()) {
          modelI.setSelected(false);
          modelC.setSelected(false);
          modelL.setSelected(false);
        } else if (!modelT.isSelected()) {
          modelT.setSelected(true);
        }
      }
    });
    modelT.setMargin(new Insets(0, 0, 0, 0));
    panelModels.add(modelT);
    modelT.setBounds(10, 15, 50, 20);

    // radio button I model
    modelI = new JRadioButton();
    modelI.setText(bundle.getString("dlgDFSectionModelI"));
    modelI.setFont(new Font("Cambria", Font.PLAIN, 13));
    modelI.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    modelI.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (modelI.isSelected()) {
          modelT.setSelected(false);
          modelC.setSelected(false);
          modelL.setSelected(false);
        } else if (!modelI.isSelected()) {
          modelI.setSelected(true);
        }
      }
    });
    modelI.setMargin(new Insets(0, 0, 0, 0));
    panelModels.add(modelI);
    modelI.setBounds(80, 15, 50, 20);

    // radio button C model
    modelC = new JRadioButton();
    modelC.setText(bundle.getString("dlgDFSectionModelC"));
    modelC.setFont(new Font("Arial", Font.PLAIN, 11));
    modelC.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    modelC.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (modelC.isSelected()) {
          modelT.setSelected(false);
          modelI.setSelected(false);
          modelL.setSelected(false);
        } else if (!modelC.isSelected()) {
          modelC.setSelected(true);
        }
      }
    });
    modelC.setMargin(new Insets(0, 0, 0, 0));
    panelModels.add(modelC);
    modelC.setBounds(150, 15, 50, 20);

    // radio button L model
    modelL = new JRadioButton();
    modelL.setText(bundle.getString("dlgDFSectionModelL"));
    modelL.setFont(new Font("Arial", Font.PLAIN, 11));
    modelL.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    modelL.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (modelL.isSelected()) {
          modelT.setSelected(false);
          modelI.setSelected(false);
          modelC.setSelected(false);
        } else if (!modelL.isSelected()) {
          modelL.setSelected(true);
        }
      }
    });
    modelL.setMargin(new Insets(0, 0, 0, 0));
    panelModels.add(modelL);
    modelL.setBounds(220, 15, 50, 20);

    // initial selection on "T"
    modelT.setSelected(true);
    modelI.setSelected(false);
    modelC.setSelected(false);
    modelL.setSelected(false);

    // ok button
    okButton = new JButton();
    okButton.setText("OK");
    okButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(okButton);
    okButton.setBounds(35, 235, 80, 25);
    okButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        boolean ac = false;
        tol = 0;

        try {
          x = Double.parseDouble(fieldVCoordX.getText());
          y = Double.parseDouble(fieldVCoordY.getText());
          z = Double.parseDouble(fieldVCoordZ.getText());
          length = Double.parseDouble(fieldLength.getText());
          breadth = Double.parseDouble(fieldBreadth.getText());
          height = Double.parseDouble(fieldHeight.getText());
          subHor = Integer.parseInt(fieldSubHor.getText());
          subVer = Integer.parseInt(fieldSubVer.getText());
          subHeight = Integer.parseInt(fieldSubHeight.getText());

          v1Coords = new IPoint3d(x, y, z);
          ac = true;
        } catch (NumberFormatException nfe) {
          ac = false;
        }
        if ((ac) & (length > 0) & (breadth > 0) & (height > 0) & (subHor > 0) & (subVer > 0) & (subHeight > 0)
            & (subVer % 2 == 0)) {
          if (dataStructure.getVerticesList().size() == 0) {
            InitHEDS opMVFS = new InitHEDS(dataStructure);
            opMVFS.addVertex(v1Coords);
          } else {
            if (dataStructure.getFacesList().size() != 0) {
              if ((dataStructure.getFacesList().getFirst().getId()) == null) {
                dataStructure.getFacesList().removeFirst();
              }
            }
          }
          if (dataStructure.verifyVertex(v1Coords)) {
            ConstructVertex opMV = new ConstructVertex(dataStructure);
            opMV.addVertex(v1Coords);
          }
          if (dataStructure.getFacesList().size() != 0) {
            if ((dataStructure.getFacesList().getFirst().getId()) == null) {
              dataStructure.getFacesList().removeFirst();
            }
          }

          tol = (Math.min(length, (Math.min(breadth, height)))) / (2 * (Math.max(subHor, Math.max(subVer, subHeight))));

          if (modelT.isSelected()) {
            v1Coords = new IPoint3d(x - breadth / 2, y, z + height);
            v2Coords = new IPoint3d(v1Coords.getX() + breadth, y + length, v1Coords.getZ());
            create(v1Coords, v2Coords, true, false, false, subVer, subHor);

            v1Coords = new IPoint3d(x, y, z);
            v2Coords = new IPoint3d(x, y + length, z + height);
            create(v1Coords, v2Coords, false, false, true, subHeight, subHor);
          }

          if (modelI.isSelected()) {
            v1Coords = new IPoint3d(x - breadth / 2, y, z + height);
            v2Coords = new IPoint3d(v1Coords.getX() + breadth, y + length, v1Coords.getZ());
            create(v1Coords, v2Coords, true, false, false, subVer, subHor);

            v1Coords = new IPoint3d(x - breadth / 2, y, z);
            v2Coords = new IPoint3d(v1Coords.getX() + breadth, y + length, v1Coords.getZ());
            create(v1Coords, v2Coords, true, false, false, subVer, subHor);

            v1Coords = new IPoint3d(x, y, z);
            v2Coords = new IPoint3d(x, y + length, z + height);
            create(v1Coords, v2Coords, false, false, true, subHeight, subHor);
          }

          if (modelC.isSelected()) {
            v1Coords = new IPoint3d(x, y, z + height);
            v2Coords = new IPoint3d(v1Coords.getX() + breadth, y + length, v1Coords.getZ());
            create(v1Coords, v2Coords, true, false, false, subVer, subHor);

            v1Coords = new IPoint3d(x, y, z);
            v2Coords = new IPoint3d(v1Coords.getX() + breadth, y + length, v1Coords.getZ());
            create(v1Coords, v2Coords, true, false, false, subVer, subHor);

            v1Coords = new IPoint3d(x, y, z);
            v2Coords = new IPoint3d(x, y + length, z + height);
            create(v1Coords, v2Coords, false, false, true, subHeight, subHor);
          }

          if (modelL.isSelected()) {
            v1Coords = new IPoint3d(x, y, z);
            v2Coords = new IPoint3d(v1Coords.getX() + breadth, y + length, v1Coords.getZ());
            create(v1Coords, v2Coords, true, false, false, subVer, subHor);

            v1Coords = new IPoint3d(x, y, z);
            v2Coords = new IPoint3d(x, y + length, z + height);
            create(v1Coords, v2Coords, false, false, true, subHeight, subHor);
          }
        } else {
          if ((ac) & (length > 0) & (breadth > 0) & (height > 0) & (subHor > 0) & (subVer > 0) & (subHeight > 0)
              & !(subVer % 2 == 0)) {
            JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgDFSectionError2"), "Ooops...", 2);
          } else {
            JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgDFSectionError"), "Ooops...", 2);
          }
        }

      }
    });

    // close button
    closeButton = new JButton();
    closeButton.setText(bundle.getString("dlgClose"));
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(closeButton);
    closeButton.setBounds(180, 235, 80, 25);
    closeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        // clearAll();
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

  /**
   * This method creates the frame section.
   * 
   * @param v1 IPoint3d
   * @param v2 IPoint3d
   * @param xyPlane boolean
   * @param xzPlane boolean
   * @param yzPlane boolean
   * @param subHor2 integer
   * @param subVer2 integer
   */
  private void create(IPoint3d v1, IPoint3d v2, boolean xyPlane, boolean xzPlane, boolean yzPlane, int subHor2,
      int subVer2) {
    double dx = 0;
    double dy = 0;
    double dz = 0;
    double x1 = 0;
    double y1 = 0;
    double z1 = 0;

    if (xyPlane) {
      dx = ((v2.getX() - v1.getX()) / subHor2);
      dy = ((v2.getY() - v1.getY()) / subVer2);
      x1 = v1.getX();
      y1 = v1.getY();
      z1 = v1.getZ();
    }

    if (xzPlane) {
      dx = ((v2.getX() - v1.getX()) / subHor2);
      dz = ((v2.getZ() - v1.getZ()) / subVer2);
      x1 = v1.getX();
      y1 = v1.getY();
      z1 = v1.getZ();
    }

    if (yzPlane) {
      dz = ((v2.getZ() - v1.getZ()) / subHor2);
      dy = ((v2.getY() - v1.getY()) / subVer2);
      x1 = v1.getX();
      y1 = v1.getY();
      z1 = v1.getZ();
    }

    for (int i = 1; i <= subVer2; i++) {
      for (int j = 1; j <= subHor2; j++) {

        // Creates the vertices.
        LinkedList<Vertex> vList = new LinkedList<Vertex>();
        ConstructVertex opMV = new ConstructVertex(dataStructure);
        ConstructEdge opME = new ConstructEdge(dataStructure);
        IPoint3d p1 = new IPoint3d();
        IPoint3d p2 = new IPoint3d();
        IPoint3d p3 = new IPoint3d();
        IPoint3d p4 = new IPoint3d();
        Vertex a1, a2, a3, a4;

        if (xyPlane) {
          p1 = new IPoint3d(x1 + (dx) * (j - 1), y1 + (dy) * (i - 1), z1);
          p2 = new IPoint3d(p1.getX() + dx, p1.getY() + dy, z1);
          p3 = new IPoint3d(p2.getX(), p1.getY(), z1);
          p4 = new IPoint3d(p1.getX(), p2.getY(), z1);
        }

        if (xzPlane) {
          p1 = new IPoint3d(x1 + (dx) * (j - 1), y1, z1 + (dz) * (i - 1));
          p2 = new IPoint3d(p1.getX() + dx, y1, p1.getZ() + dz);
          p3 = new IPoint3d(p2.getX(), y1, p1.getZ());
          p4 = new IPoint3d(p1.getX(), y1, p2.getZ());
        }

        if (yzPlane) {
          p1 = new IPoint3d(x1, y1 + (dy) * (i - 1), z1 + (dz) * (j - 1));
          p2 = new IPoint3d(x1, p1.getY() + dy, p1.getZ() + dz);
          p3 = new IPoint3d(x1, p2.getY(), p1.getZ());
          p4 = new IPoint3d(x1, p1.getY(), p2.getZ());
        }

        if (j == 1) {
          if (dataStructure.verifyVertex(p1, tol, tol, tol)) {
            opMV.addVertex(p1);
            a1 = dataStructure.getVerticesList().getLast();
            vList.add(a1);
          } else {
            vList.add(dataStructure.getVertex(p1));
          }

          if (dataStructure.verifyVertex(p3, tol, tol, tol)) {
            opMV.addVertex(p3);
            a3 = dataStructure.getVerticesList().getLast();
            vList.add(a3);
          } else {
            vList.add(dataStructure.getVertex(p3));
          }
        } else {
          if (dataStructure.verifyVertex(p1, tol, tol, tol)) {
            opMV.addVertex(p1);
            a1 = dataStructure.getVerticesList().getLast();
            vList.add(a1);
          } else {
            vList.add(dataStructure.getVertex(p1));
          }

          if (dataStructure.verifyVertex(p3, tol, tol, tol)) {
            opMV.addVertex(p3);
            a3 = dataStructure.getVerticesList().getLast();
            vList.add(a3);
          } else {
            vList.add(dataStructure.getVertex(p3));
          }
        }

        if (j == subHor2) {
          if (dataStructure.verifyVertex(p2, tol, tol, tol)) {
            opMV.addVertex(p2);
            a2 = dataStructure.getVerticesList().getLast();
            vList.add(a2);
          } else {
            vList.add(dataStructure.getVertex(p2));
          }

          if (dataStructure.verifyVertex(p4, tol, tol, tol)) {
            opMV.addVertex(p4);
            a4 = dataStructure.getVerticesList().getLast();
            vList.add(a4);
          } else {
            vList.add(dataStructure.getVertex(p4));
          }
        } else {
          if (dataStructure.verifyVertex(p2, tol, tol, tol)) {
            opMV.addVertex(p2);
            a2 = dataStructure.getVerticesList().getLast();
            vList.add(a2);
          } else {
            vList.add(dataStructure.getVertex(p2));
          }

          if (dataStructure.verifyVertex(p4, tol, tol, tol)) {
            opMV.addVertex(p4);
            a4 = dataStructure.getVerticesList().getLast();
            vList.add(a4);
          } else {
            vList.add(dataStructure.getVertex(p4));
          }
        }

        // Create the edges
        if (dataStructure.verifyEdge(vList.get(0), vList.get(1))) {
          opME.addEdge(vList.get(0), vList.get(1));
        }

        opME.addEdge(vList.get(1), vList.get(2));

        if (j == subHor2) {
          if (dataStructure.verifyEdge(vList.get(2), vList.get(3))) {
            opME.addEdge(vList.get(2), vList.get(3));
          }
        } else {
          opME.addEdge(vList.get(2), vList.get(3));
        }

        if (dataStructure.verifyEdge(vList.get(3), vList.get(0))) {
          opME.addEdge(vList.get(3), vList.get(0));
        }

      }
    }
    controller.setModel(dataStructure);
    da.recompose();
    da.display();
  }

  /** {@inheritDoc} */
  public void actionPerformed(ActionEvent e) {
    // TODO Auto-generated method stub

  }

}
