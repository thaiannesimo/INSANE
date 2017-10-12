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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.InitHeds;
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
 * A dialog to create frame plane shells.
 * 
 * @author Nassrrlh, Jale Peterson.
 * @since 03/03/2011
 */

public class DrawFramePlaneShellDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;

  // labels
  private JLabel labelV1CoordX;
  private JLabel labelV1CoordY;
  private JLabel labelV1CoordZ;
  private JLabel labelV2CoordX;
  private JLabel labelV2CoordY;
  private JLabel labelV2CoordZ;
  private JLabel labelSubHor;
  private JLabel labelSubVer;

  // fields
  private DecimalField fieldV1CoordX;
  private DecimalField fieldV1CoordY;
  private DecimalField fieldV1CoordZ;
  private DecimalField fieldV2CoordX;
  private DecimalField fieldV2CoordY;
  private DecimalField fieldV2CoordZ;
  private DecimalField fieldSubHor;
  private DecimalField fieldSubVer;

  // buttons
  private JButton okButton;
  private JButton closeButton;

  // radio buttons
  private JRadioButton xyPlane;
  private JRadioButton yzPlane;
  private JRadioButton xzPlane;

  // panels
  private JPanel panelVertex1;
  private JPanel panelVertex2;
  private JPanel panelSpace;
  private JPanel panelSubdivisions;

  private InternalInterface intFrame;
  private HalfEdgeDataStructure dataStructure;
  private Controller controller;
  private DrawingArea da;
  private ResourceBundle bundle;

  private IPoint3d v1Coords;
  private IPoint3d v2Coords;
  private double x1;
  private double y1;
  private double z1;
  private double x2;
  private double y2;
  private double z2;
  private int subHor;
  private int subVer;
  private Vertex v1;
  private Vertex v2;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public DrawFramePlaneShellDialog(InternalInterface parent, boolean modal) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    ((IView) this.intFrame.getView()).getViewState();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJogl",
        intFrame.getOwner().getLocale());
    initComponents();
  }

  /**
   * Initializes the components of the dialog.
   * 
   */
  public void initComponents() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(300, 285);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgDFPSTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // panel vertex 1
    panelVertex1 = new JPanel();
    panelVertex1.setLayout(null);
    panelVertex1.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDFPSVertex1"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertex1.setBounds(5, 5, 140, 100);
    getContentPane().add(panelVertex1);

    // label vertex 1 coordinate X
    labelV1CoordX = new JLabel();
    labelV1CoordX.setText(bundle.getString("dlgCoordX"));
    labelV1CoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(labelV1CoordX);
    labelV1CoordX.setBounds(10, 15, 65, 25);

    // field vertex 1 coordinate X
    fieldV1CoordX = new DecimalField();
    fieldV1CoordX.setText("0.0");
    fieldV1CoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(fieldV1CoordX);
    fieldV1CoordX.setBounds(80, 15, 50, 25);

    // label vertex 1 coordinate Y
    labelV1CoordY = new JLabel();
    labelV1CoordY.setText(bundle.getString("dlgCoordY"));
    labelV1CoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(labelV1CoordY);
    labelV1CoordY.setBounds(10, 40, 65, 25);

    // field vertex 1 coordinate Y
    fieldV1CoordY = new DecimalField();
    fieldV1CoordY.setText("0.0");
    fieldV1CoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(fieldV1CoordY);
    fieldV1CoordY.setBounds(80, 40, 50, 25);

    // label vertex 1 coordinate Z
    labelV1CoordZ = new JLabel();
    labelV1CoordZ.setText(bundle.getString("dlgCoordZ"));
    labelV1CoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(labelV1CoordZ);
    labelV1CoordZ.setBounds(10, 65, 65, 25);

    // field vertex 1 coordinate Z
    fieldV1CoordZ = new DecimalField();
    fieldV1CoordZ.setText("0.0");
    fieldV1CoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex1.add(fieldV1CoordZ);
    fieldV1CoordZ.setBounds(80, 65, 50, 25);

    // panel vertex 2
    panelVertex2 = new JPanel();
    panelVertex2.setLayout(null);
    panelVertex2.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDFPSVertex2"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertex2.setBounds(150, 5, 140, 100);
    getContentPane().add(panelVertex2);

    // label vertex 2 coordinate X
    labelV2CoordX = new JLabel();
    labelV2CoordX.setText(bundle.getString("dlgCoordX"));
    labelV2CoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(labelV2CoordX);
    labelV2CoordX.setBounds(10, 15, 65, 25);

    // field vertex 2 coordinate X
    fieldV2CoordX = new DecimalField();
    fieldV2CoordX.setText("0.0");
    fieldV2CoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(fieldV2CoordX);
    fieldV2CoordX.setBounds(80, 15, 50, 25);

    // label vertex 2 coordinate Y
    labelV2CoordY = new JLabel();
    labelV2CoordY.setText(bundle.getString("dlgCoordY"));
    labelV2CoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(labelV2CoordY);
    labelV2CoordY.setBounds(10, 40, 65, 25);

    // field vertex 2 coordinate Y
    fieldV2CoordY = new DecimalField();
    fieldV2CoordY.setText("0.0");
    fieldV2CoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(fieldV2CoordY);
    fieldV2CoordY.setBounds(80, 40, 50, 25);

    // label vertex 1 coordinate Z
    labelV2CoordZ = new JLabel();
    labelV2CoordZ.setText(bundle.getString("dlgCoordZ"));
    labelV2CoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(labelV2CoordZ);
    labelV2CoordZ.setBounds(10, 65, 65, 25);

    // field vertex 1 coordinate Z
    fieldV2CoordZ = new DecimalField();
    fieldV2CoordZ.setText("0.0");
    fieldV2CoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex2.add(fieldV2CoordZ);
    fieldV2CoordZ.setBounds(80, 65, 50, 25);

    // panel subdivisions
    panelSubdivisions = new JPanel();
    panelSubdivisions.setLayout(null);
    panelSubdivisions.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDFPSSubdivisions"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelSubdivisions.setBounds(5, 105, 285, 50);
    getContentPane().add(panelSubdivisions);

    // label subdivisions (horizontal)
    labelSubHor = new JLabel();
    labelSubHor.setText(bundle.getString("dlgDFPSSubHor"));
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
    labelSubVer.setText(bundle.getString("dlgDFPSSubVer"));
    labelSubVer.setFont(new Font("Arial", Font.PLAIN, 11));
    panelSubdivisions.add(labelSubVer);
    labelSubVer.setBounds(155, 17, 65, 25);

    // field subdivisions (vertical)
    fieldSubVer = new DecimalField();
    fieldSubVer.setText("1");
    fieldSubVer.setFont(new Font("Arial", Font.PLAIN, 11));
    panelSubdivisions.add(fieldSubVer);
    fieldSubVer.setBounds(225, 17, 50, 25);

    // panel space
    panelSpace = new JPanel();
    panelSpace.setLayout(null);
    panelSpace.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDFPSSpace"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelSpace.setBounds(5, 155, 285, 45);
    getContentPane().add(panelSpace);

    // radio button XY Plane
    xyPlane = new JRadioButton();
    xyPlane.setText(bundle.getString("dlgDFPSXY"));
    xyPlane.setFont(new Font("Arial", Font.PLAIN, 11));
    xyPlane.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    xyPlane.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (xyPlane.isSelected()) {
          yzPlane.setSelected(false);
          xzPlane.setSelected(false);
        } else if (!xyPlane.isSelected()) {
          xyPlane.setSelected(true);
        }
      }
    });
    xyPlane.setMargin(new Insets(0, 0, 0, 0));
    panelSpace.add(xyPlane);
    xyPlane.setBounds(10, 15, 90, 20);

    // radio button YZ Plane
    yzPlane = new JRadioButton();
    yzPlane.setText(bundle.getString("dlgDFPSYZ"));
    yzPlane.setFont(new Font("Arial", Font.PLAIN, 11));
    yzPlane.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    yzPlane.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (yzPlane.isSelected()) {
          xyPlane.setSelected(false);
          xzPlane.setSelected(false);
        } else if (!yzPlane.isSelected()) {
          yzPlane.setSelected(true);
        }
      }
    });
    yzPlane.setMargin(new Insets(0, 0, 0, 0));
    panelSpace.add(yzPlane);
    yzPlane.setBounds(100, 15, 90, 20);

    // radio button XZ Plane
    xzPlane = new JRadioButton();
    xzPlane.setText(bundle.getString("dlgDFPSXZ"));
    xzPlane.setFont(new Font("Arial", Font.PLAIN, 11));
    xzPlane.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    xzPlane.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (xzPlane.isSelected()) {
          xyPlane.setSelected(false);
          yzPlane.setSelected(false);
        } else if (!xzPlane.isSelected()) {
          xzPlane.setSelected(true);
        }
      }
    });
    xzPlane.setMargin(new Insets(0, 0, 0, 0));
    panelSpace.add(xzPlane);
    xzPlane.setBounds(190, 15, 70, 20);

    // initial selection on "XYPlane"
    xyPlane.setSelected(true);
    xzPlane.setSelected(false);
    yzPlane.setSelected(false);

    // ok button
    okButton = new JButton();
    okButton.setText("OK");
    okButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(okButton);
    okButton.setBounds(35, 205, 80, 25);
    okButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {

        boolean ac1 = false;
        boolean ac2 = false;

        try {
          x1 = Double.parseDouble(fieldV1CoordX.getText());
          y1 = Double.parseDouble(fieldV1CoordY.getText());
          z1 = Double.parseDouble(fieldV1CoordZ.getText());
          x2 = Double.parseDouble(fieldV2CoordX.getText());
          y2 = Double.parseDouble(fieldV2CoordY.getText());
          z2 = Double.parseDouble(fieldV2CoordZ.getText());
          subHor = Integer.parseInt(fieldSubHor.getText());
          subVer = Integer.parseInt(fieldSubVer.getText());

          v1Coords = new IPoint3d(x1, y1, z1);
          v2Coords = new IPoint3d(x2, y2, z2);
          ac1 = true;
        } catch (NumberFormatException nfe) {
          ac1 = false;
          v1Coords = new IPoint3d(0, 0, 0);
          v2Coords = new IPoint3d(0, 0, 0);
        }

        if (xyPlane.isSelected()) {
          if ((v1Coords.getZ() == v2Coords.getZ()) & (v1Coords.getX() != v2Coords.getX())
              & (v1Coords.getY() != v2Coords.getY())) {
            ac2 = true;
          }
        }
        if (yzPlane.isSelected()) {
          if ((v1Coords.getX() == v2Coords.getX()) & (v1Coords.getY() != v2Coords.getY())
              & (v1Coords.getZ() != v2Coords.getZ())) {
            ac2 = true;
          }
        }
        if (xzPlane.isSelected()) {
          if ((v1Coords.getY() == v2Coords.getY()) & (v1Coords.getX() != v2Coords.getX())
              & (v1Coords.getZ() != v2Coords.getZ())) {
            ac2 = true;
          }
        }

        if ((subHor >= 1) & (subVer >= 1) & (ac1) & (ac2)) {
          if (dataStructure.getVerticesList().size() == 0) {
            InitHeds opMvfs = new InitHeds(dataStructure);
            opMvfs.addVertex(v1Coords);
          } else {
            if (dataStructure.getFacesList().size() != 0) {
              if ((dataStructure.getFacesList().getFirst().getId()) == null) {
                dataStructure.getFacesList().removeFirst();
              }
            }
          }
          if (dataStructure.verifyVertex(v1Coords)) {
            ConstructVertex opMv = new ConstructVertex(dataStructure);
            opMv.addVertex(v1Coords);
            v1 = dataStructure.getVerticesList().getLast();
          } else {
            v1 = dataStructure.getVertex(v1Coords);
          }

          if (dataStructure.getFacesList().size() != 0) {
            if ((dataStructure.getFacesList().getFirst().getId()) == null) {
              dataStructure.getFacesList().removeFirst();
            }
          }

          if (dataStructure.verifyVertex(v2Coords)) {
            ConstructVertex opMv = new ConstructVertex(dataStructure);
            opMv.addVertex(v2Coords);
            v2 = dataStructure.getVerticesList().getLast();
          } else {
            v2 = dataStructure.getVertex(v2Coords);
          }
          create();
          clearAll();
          repaintAll();
        } else {
          if (!ac1) {
            JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgDFPSError") + bundle.getString("dlgDFPSError1")
                + bundle.getString("dlgDFPSError2"), "Ooops...", 2);
          } else {
            if (!ac2) {
              JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgDFPSError3"), "Ooops...", 2);
            }
          }
        }
      }

    });

    // close button
    closeButton = new JButton();
    closeButton.setText(bundle.getString("dlgClose"));
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(closeButton);
    closeButton.setBounds(180, 205, 80, 25);
    closeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        clearAll();
        close();
      }
    });

  }

  /**
   * The method disposes this dialog.
   */
  private void close() {
    this.dispose();
  }

  /**
   * This method creates the new shell.
   */
  private void create() {
    double dx = 0;
    double dy = 0;
    double dz = 0;
    double x1 = 0;
    double y1 = 0;
    double z1 = 0;

    if (xyPlane.isSelected()) {
      dx = ((v2.getCoords().getX() - v1.getCoords().getX()) / subHor);
      dy = ((v2.getCoords().getY() - v1.getCoords().getY()) / subVer);
      x1 = v1.getCoords().getX();
      y1 = v1.getCoords().getY();
      z1 = v1.getCoords().getZ();
    }

    if (xzPlane.isSelected()) {
      dx = ((v2.getCoords().getX() - v1.getCoords().getX()) / subHor);
      dz = ((v2.getCoords().getZ() - v1.getCoords().getZ()) / subVer);
      x1 = v1.getCoords().getX();
      y1 = v1.getCoords().getY();
      z1 = v1.getCoords().getZ();
    }

    if (yzPlane.isSelected()) {
      dz = ((v2.getCoords().getZ() - v1.getCoords().getZ()) / subHor);
      dy = ((v2.getCoords().getY() - v1.getCoords().getY()) / subVer);
      x1 = v1.getCoords().getX();
      y1 = v1.getCoords().getY();
      z1 = v1.getCoords().getZ();
    }

    for (int i = 1; i <= subVer; i++) {
      for (int j = 1; j <= subHor; j++) {

        // Creates the vertices of the rectangles of the shell.
        LinkedList<Vertex> vList = new LinkedList<Vertex>();
        ConstructVertex opMv = new ConstructVertex(dataStructure);
        ConstructEdge opMe = new ConstructEdge(dataStructure);
        IPoint3d p1 = new IPoint3d();
        IPoint3d p2 = new IPoint3d();
        IPoint3d p3 = new IPoint3d();
        IPoint3d p4 = new IPoint3d();
        Vertex a1;
        Vertex a2;
        Vertex a3;
        Vertex a4;

        if (xyPlane.isSelected()) {
          p1 = new IPoint3d(x1 + (dx) * (j - 1), y1 + (dy) * (i - 1), z1);
          p2 = new IPoint3d(p1.getX() + dx, p1.getY() + dy, z1);
          p3 = new IPoint3d(p2.getX(), p1.getY(), z1);
          p4 = new IPoint3d(p1.getX(), p2.getY(), z1);
        }

        if (xzPlane.isSelected()) {
          p1 = new IPoint3d(x1 + (dx) * (j - 1), y1, z1 + (dz) * (i - 1));
          p2 = new IPoint3d(p1.getX() + dx, y1, p1.getZ() + dz);
          p3 = new IPoint3d(p2.getX(), y1, p1.getZ());
          p4 = new IPoint3d(p1.getX(), y1, p2.getZ());
        }

        if (yzPlane.isSelected()) {
          p1 = new IPoint3d(x1, y1 + (dy) * (i - 1), z1 + (dz) * (j - 1));
          p2 = new IPoint3d(x1, p1.getY() + dy, p1.getZ() + dz);
          p3 = new IPoint3d(x1, p2.getY(), p1.getZ());
          p4 = new IPoint3d(x1, p1.getY(), p2.getZ());
        }

        if (dataStructure.verifyVertex(p1)) {
          opMv.addVertex(p1);
          a1 = dataStructure.getVerticesList().getLast();
          vList.add(a1);
        } else {
          vList.add(dataStructure.getVertex(p1));
        }

        if (dataStructure.verifyVertex(p3)) {
          opMv.addVertex(p3);
          a3 = dataStructure.getVerticesList().getLast();
          vList.add(a3);
        } else {
          vList.add(dataStructure.getVertex(p3));
        }

        if (dataStructure.verifyVertex(p2)) {
          opMv.addVertex(p2);
          a2 = dataStructure.getVerticesList().getLast();
          vList.add(a2);
        } else {
          vList.add(dataStructure.getVertex(p2));
        }

        if (dataStructure.verifyVertex(p4)) {
          opMv.addVertex(p4);
          a4 = dataStructure.getVerticesList().getLast();
          vList.add(a4);
        } else {
          vList.add(dataStructure.getVertex(p4));
        }

        // Create the edges of the rectangles
        if (dataStructure.verifyEdge(vList.get(0), vList.get(1))) {
          opMe.addEdge(vList.get(0), vList.get(1));
        }

        if (dataStructure.verifyEdge(vList.get(1), vList.get(2))) {
          opMe.addEdge(vList.get(1), vList.get(2));
        }

        if (dataStructure.verifyEdge(vList.get(2), vList.get(3))) {
          opMe.addEdge(vList.get(2), vList.get(3));
        }

        if (dataStructure.verifyEdge(vList.get(3), vList.get(0))) {
          opMe.addEdge(vList.get(3), vList.get(0));
        }

      }
    }
    controller.setModel(dataStructure);
    da.recompose();
    da.display();
  }

  /**
   * Clears and repaints all fields.
   */
  private void repaintAll() {
    fieldV1CoordX.setText("0.0");
    fieldV1CoordY.setText("0.0");
    fieldV1CoordZ.setText("0.0");

    fieldV2CoordX.setText("0.0");
    fieldV2CoordY.setText("0.0");
    fieldV2CoordZ.setText("0.0");

    fieldV1CoordX.repaint();
    fieldV1CoordY.repaint();
    fieldV1CoordZ.repaint();

    fieldV2CoordX.repaint();
    fieldV2CoordY.repaint();
    fieldV2CoordZ.repaint();

    fieldSubHor.setText("1");
    fieldSubVer.setText("1");

    fieldSubHor.repaint();
    fieldSubVer.repaint();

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

  }

  @Override
  public void actionPerformed(ActionEvent e) {
    // TODO Auto-generated method stub
  }
  
}