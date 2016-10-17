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

// 

// es

package br.ufmg.dees.insane.commons.dialogs;

import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.view.jogl.ViewState;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructVertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.InitHEDS;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

/**
 * A dialog to create frame walls.
 * 
 * @author Nassrrlh, Jale Peterson.
 * @since 03/03/2011
 */
public class DrawFrameWallDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  // labels
  private JLabel labelV1CoordX;
  private JLabel labelV1CoordY;
  private JLabel labelV2CoordX;
  private JLabel labelV2CoordY;
  private JLabel labelSubHorizontal;
  private JLabel labelSubVertical;
  private JLabel warning;

  // fields
  private DecimalField fieldV1CoordX;
  private DecimalField fieldV1CoordY;
  private DecimalField fieldV2CoordX;
  private DecimalField fieldV2CoordY;
  private DecimalField fieldSubHorizontal;
  private DecimalField fieldSubVertical;

  // buttons
  private JButton okButton;
  private JButton closeButton;

  // panels
  private JPanel panelVertex1;
  private JPanel panelVertex2;
  private JPanel panelSubdivisions;

  private InternalInterface intFrame;
  private HalfEdgeDataStructure dataStructure;
  private Controller controller;
  private DrawingArea da;
  private ViewState state;
  private ResourceBundle bundle;

  private IPoint3d v1Coords;
  private Vertex v1;
  private IPoint3d v2Coords;
  private Vertex v2;
  private int subHorizontal;
  private int subVertical;
  private double coordZ;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public DrawFrameWallDialog(InternalInterface parent, boolean modal) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    this.state = ((IView) this.intFrame.getView()).getViewState();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJOGL",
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

    Dimension dim = new Dimension(305, 220);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgDFWTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // panel vertex 1
    panelVertex1 = new JPanel();
    panelVertex1.setLayout(null);
    panelVertex1.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDFWPanelV1"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertex1.setBounds(5, 5, 140, 75);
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

    // panel vertex 2
    panelVertex2 = new JPanel();
    panelVertex2.setLayout(null);
    panelVertex2.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDFWPanelV2"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertex2.setBounds(150, 5, 140, 75);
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

    // panel subdivisions
    panelSubdivisions = new JPanel();
    panelSubdivisions.setLayout(null);
    panelSubdivisions.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDFWSub"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelSubdivisions.setBounds(5, 80, 285, 50);
    getContentPane().add(panelSubdivisions);

    // label subdivisions (horizontal)
    labelSubHorizontal = new JLabel();
    labelSubHorizontal.setText(bundle.getString("dlgDFWHor"));
    labelSubHorizontal.setFont(new Font("Arial", Font.PLAIN, 11));
    panelSubdivisions.add(labelSubHorizontal);
    labelSubHorizontal.setBounds(10, 17, 65, 25);

    // field subdivisions (horizontal)
    fieldSubHorizontal = new DecimalField();
    fieldSubHorizontal.setText("1");
    fieldSubHorizontal.setFont(new Font("Arial", Font.PLAIN, 11));
    panelSubdivisions.add(fieldSubHorizontal);
    fieldSubHorizontal.setBounds(80, 17, 50, 25);

    // label subdivisions (vertical)
    labelSubVertical = new JLabel();
    labelSubVertical.setText(bundle.getString("dlgDFWVer"));
    labelSubVertical.setFont(new Font("Arial", Font.PLAIN, 11));
    panelSubdivisions.add(labelSubVertical);
    labelSubVertical.setBounds(155, 17, 65, 25);

    // field subdivisions (vertical)
    fieldSubVertical = new DecimalField();
    fieldSubVertical.setText("1");
    fieldSubVertical.setFont(new Font("Arial", Font.PLAIN, 11));
    panelSubdivisions.add(fieldSubVertical);
    fieldSubVertical.setBounds(225, 17, 50, 25);

    // ok button
    okButton = new JButton();
    okButton.setText("OK");
    okButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(okButton);
    okButton.setBounds(35, 140, 80, 25);
    okButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        double x1 = 0;
        double y1 = 0;
        double x2 = 0;
        double y2 = 0;
        coordZ = 0;

        if (state.isZLocked()) {
          coordZ = state.getZ();
        }

        try {
          x1 = Double.parseDouble(fieldV1CoordX.getText());
          y1 = Double.parseDouble(fieldV1CoordY.getText());
          x2 = Double.parseDouble(fieldV2CoordX.getText());
          y2 = Double.parseDouble(fieldV2CoordY.getText());
        } catch (NumberFormatException nfe) {
          x1 = 0;
          y1 = 0;
          x2 = 0;
          y2 = 0;
        }

        try {
          subHorizontal = Integer.parseInt(fieldSubHorizontal.getText());
          subVertical = Integer.parseInt(fieldSubVertical.getText());
        } catch (NumberFormatException nfe) {
          subHorizontal = 0;
          subVertical = 0;
        }

        v1Coords = new IPoint3d(x1, y1, coordZ);
        v2Coords = new IPoint3d(x2, y2, coordZ);

        if ((v1Coords.getX() != v2Coords.getX()) & (v1Coords.getY() != v2Coords.getY()) & (subHorizontal > 0)
            & (subVertical > 0)) {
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
            ConstructVertex opMV = new ConstructVertex(dataStructure);
            opMV.addVertex(v2Coords);
            v2 = dataStructure.getVerticesList().getLast();
          } else {
            v2 = dataStructure.getVertex(v2Coords);
          }
          create();
          clearAll();
          repaintAll();
        }
      }
    });

    // close button
    closeButton = new JButton();
    closeButton.setText(bundle.getString("dlgClose"));
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(closeButton);
    closeButton.setBounds(180, 140, 80, 25);
    closeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        clearAll();
        close();
      }
    });

    // warnings
    warning = new JLabel();
    warning.setText(bundle.getString("dlgDFWMsg"));
    warning.setFont(new Font("Arial", Font.ITALIC, 9));
    getContentPane().add(warning);
    warning.setBounds(5, 170, 300, 25);

  } // end of initComponents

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
   * This method creates the new frame wall.
   */
  private void create() {
    if ((v1 != null) & (v2 != null) & (v1 != v2) & (subHorizontal > 0) & (subVertical > 0)) {

      double dx = ((v2.getCoords().getX() - v1.getCoords().getX()) / subHorizontal);
      double dy = ((v2.getCoords().getY() - v1.getCoords().getY()) / subVertical);
      double x1 = v1.getCoords().getX();
      double y1 = v1.getCoords().getY();

      for (int i = 1; i <= subVertical; i++) {
        for (int j = 1; j <= subHorizontal; j++) {

          // Creates the vertices of the rectangles of the wall.
          LinkedList<Vertex> vList = new LinkedList<Vertex>();
          ConstructVertex opMV = new ConstructVertex(dataStructure);
          ConstructEdge opME = new ConstructEdge(dataStructure);
          IPoint3d p1, p2, p3, p4;
          Vertex a1, a2, a3, a4;

          p1 = new IPoint3d(x1 + (dx) * (j - 1), y1 + (dy) * (i - 1), coordZ);
          p2 = new IPoint3d(p1.getX() + dx, p1.getY() + dy, coordZ);
          p3 = new IPoint3d(p2.getX(), p1.getY(), coordZ);
          p4 = new IPoint3d(p1.getX(), p2.getY(), coordZ);

          if ((j == 1) & (i == 1)) {
            a1 = dataStructure.getVertex(p1);
            vList.add(a1);

            opMV.addVertex(p3);
            a3 = dataStructure.getVerticesList().getLast();
            vList.add(a3);

            opMV.addVertex(p2);
            a2 = dataStructure.getVerticesList().getLast();
            vList.add(a2);

            opMV.addVertex(p4);
            a4 = dataStructure.getVerticesList().getLast();
            vList.add(a4);
          }

          if ((j > 1) & (i == 1)) {
            a1 = dataStructure.getVertex(p1);
            vList.add(a1);

            opMV.addVertex(p3);
            a3 = dataStructure.getVerticesList().getLast();
            vList.add(a3);

            opMV.addVertex(p2);
            a2 = dataStructure.getVerticesList().getLast();
            vList.add(a2);

            a4 = dataStructure.getVertex(p4);
            vList.add(a4);
          }

          if ((j == 1) & (i > 1)) {
            a1 = dataStructure.getVertex(p1);
            vList.add(a1);

            a3 = dataStructure.getVertex(p3);
            vList.add(a3);

            opMV.addVertex(p2);
            a2 = dataStructure.getVerticesList().getLast();
            vList.add(a2);

            opMV.addVertex(p4);
            a4 = dataStructure.getVerticesList().getLast();
            vList.add(a4);
          }

          if ((j > 1) & (i > 1)) {
            a1 = dataStructure.getVertex(p1);
            vList.add(a1);

            a3 = dataStructure.getVertex(p3);
            vList.add(a3);

            if ((j == subHorizontal) & (i == subVertical)) {
              a2 = dataStructure.getVertex(p2);
              vList.add(a2);
            } else {
              opMV.addVertex(p2);
              a2 = dataStructure.getVerticesList().getLast();
              vList.add(a2);
            }

            a4 = dataStructure.getVertex(p4);
            vList.add(a4);
          }

          // Create the edges of the rectangles
          if ((j == 1) & (i == 1)) {
            opME.addEdge(vList.get(0), vList.get(1));

            opME.addEdge(vList.get(1), vList.get(2));

            opME.addEdge(vList.get(2), vList.get(3));

            opME.addEdge(vList.get(3), vList.get(0));
          }

          if ((j > 1) & (i == 1)) {
            opME.addEdge(vList.get(0), vList.get(1));

            opME.addEdge(vList.get(1), vList.get(2));

            opME.addEdge(vList.get(2), vList.get(3));
          }

          if ((j == 1) & (i > 1)) {
            opME.addEdge(vList.get(1), vList.get(2));

            opME.addEdge(vList.get(2), vList.get(3));

            opME.addEdge(vList.get(3), vList.get(0));
          }

          if ((j > 1) & (i > 1)) {
            opME.addEdge(vList.get(1), vList.get(2));

            opME.addEdge(vList.get(2), vList.get(3));
          }

        }
      }
      controller.setModel(dataStructure);
      da.recompose();
      da.display();
    }
  }

  /**
   * Clears and repaints all fields.
   */
  private void repaintAll() {
    fieldV1CoordX.setText("0.0");
    fieldV1CoordY.setText("0.0");

    fieldV2CoordX.setText("0.0");
    fieldV2CoordY.setText("0.0");

    fieldV1CoordX.repaint();
    fieldV1CoordY.repaint();

    fieldV2CoordX.repaint();
    fieldV2CoordY.repaint();

    fieldSubHorizontal.setText("1");
    fieldSubVertical.setText("1");

    fieldSubHorizontal.repaint();
    fieldSubVertical.repaint();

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

} // end of this class
