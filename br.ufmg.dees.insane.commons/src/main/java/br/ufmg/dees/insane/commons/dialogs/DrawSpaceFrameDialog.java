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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructVertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.InitHeds;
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
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

/**
 * A dialog to create space frames.
 * 
 * @author Nassrrlh, Jale Peterson.
 * @since 23/12/2011
 */

public class DrawSpaceFrameDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  // labels
  private JLabel labelVCoordX;
  private JLabel labelVCoordY;
  private JLabel labelVCoordZ;
  private JLabel labelDistX;
  private JLabel labelDistY;
  private JLabel labelDistZ;
  private JLabel labelSubHorizontal;
  private JLabel labelSubVertical;
  private JLabel labelSubZ;
  private JLabel warning;

  // fields
  private DecimalField fieldVCoordX;
  private DecimalField fieldVCoordY;
  private DecimalField fieldVCoordZ;
  private DecimalField fieldDx;
  private DecimalField fieldDy;
  private DecimalField fieldDz;
  private DecimalField fieldSubHorizontal;
  private DecimalField fieldSubVertical;
  private DecimalField fieldSubZ;

  // buttons
  private JButton okButton;
  private JButton closeButton;

  // panels
  private JPanel panelVertex;
  private JPanel panelDistances;
  private JPanel panelSubdivisions;

  private InternalInterface intFrame;
  private HalfEdgeDataStructure dataStructure;
  private Controller controller;
  private DrawingArea da;
  private ViewState state;
  private ResourceBundle bundle;

  private IPoint3d vCoords;
  private Vertex v;
  private double x;
  private double y;
  private double z;
  private double dx;
  private double dy;
  private double dz;
  private int subHorizontal;
  private int subVertical;
  private int subZ;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public DrawSpaceFrameDialog(InternalInterface parent, boolean modal) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    this.state = ((IView) this.intFrame.getView()).getViewState();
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

    Dimension dim = new Dimension(410, 190);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgDSFrameTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // panel vertex
    panelVertex = new JPanel();
    panelVertex.setLayout(null);
    panelVertex.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDPFVertex"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertex.setBounds(5, 5, 150, 100);
    getContentPane().add(panelVertex);

    // label vertex 1 coordinate X
    labelVCoordX = new JLabel();
    labelVCoordX.setText(bundle.getString("dlgCoordX2"));
    labelVCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(labelVCoordX);
    labelVCoordX.setBounds(10, 15, 75, 25);

    // field vertex 1 coordinate X
    fieldVCoordX = new DecimalField();
    fieldVCoordX.setText("0.0");
    fieldVCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(fieldVCoordX);
    fieldVCoordX.setBounds(90, 15, 50, 25);

    // label vertex coordinate Y
    labelVCoordY = new JLabel();
    labelVCoordY.setText(bundle.getString("dlgCoordY2"));
    labelVCoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(labelVCoordY);
    labelVCoordY.setBounds(10, 40, 75, 25);

    // field vertex coordinate Y
    fieldVCoordY = new DecimalField();
    fieldVCoordY.setText("0.0");
    fieldVCoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(fieldVCoordY);
    fieldVCoordY.setBounds(90, 40, 50, 25);

    // label vertex coordinate Z
    labelVCoordZ = new JLabel();
    labelVCoordZ.setText(bundle.getString("dlgCoordZ2"));
    labelVCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(labelVCoordZ);
    labelVCoordZ.setBounds(10, 65, 75, 25);

    // field vertex coordinate Z
    fieldVCoordZ = new DecimalField();
    fieldVCoordZ.setText("0.0");
    if (state.isZLocked()) {
      fieldVCoordZ.setText("" + state.getZ());
    }
    fieldVCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(fieldVCoordZ);
    fieldVCoordZ.setBounds(90, 65, 50, 25);

    // panel distances
    panelDistances = new JPanel();
    panelDistances.setLayout(null);
    panelDistances.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgPFPanelDist"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelDistances.setBounds(160, 5, 245, 50);
    getContentPane().add(panelDistances);

    // label distance x
    labelDistX = new JLabel();
    labelDistX.setText(bundle.getString("dlgDSFX"));
    labelDistX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelDistances.add(labelDistX);
    labelDistX.setBounds(10, 15, 20, 25);

    // field distance x
    fieldDx = new DecimalField();
    fieldDx.setText("0.0");
    fieldDx.setFont(new Font("Arial", Font.PLAIN, 11));
    panelDistances.add(fieldDx);
    fieldDx.setBounds(30, 15, 50, 25);

    // label distance y
    labelDistY = new JLabel();
    labelDistY.setText(bundle.getString("dlgDSFY"));
    labelDistY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelDistances.add(labelDistY);
    labelDistY.setBounds(85, 15, 20, 25);

    // field distance y
    fieldDy = new DecimalField();
    fieldDy.setText("0.0");
    fieldDy.setFont(new Font("Arial", Font.PLAIN, 11));
    panelDistances.add(fieldDy);
    fieldDy.setBounds(105, 15, 50, 25);

    // label distance z
    labelDistZ = new JLabel();
    labelDistZ.setText(bundle.getString("dlgDSFZ"));
    labelDistZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelDistances.add(labelDistZ);
    labelDistZ.setBounds(160, 15, 20, 25);

    // field distance z
    fieldDz = new DecimalField();
    fieldDz.setText("0.0");
    fieldDz.setFont(new Font("Arial", Font.PLAIN, 11));
    panelDistances.add(fieldDz);
    fieldDz.setBounds(180, 15, 50, 25);

    // panel subdivisions
    panelSubdivisions = new JPanel();
    panelSubdivisions.setLayout(null);
    panelSubdivisions.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgSFSub"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelSubdivisions.setBounds(160, 55, 245, 50);
    getContentPane().add(panelSubdivisions);

    // label sub x
    labelSubHorizontal = new JLabel();
    labelSubHorizontal.setText(bundle.getString("dlgDSFAX"));
    labelSubHorizontal.setFont(new Font("Arial", Font.PLAIN, 11));
    panelSubdivisions.add(labelSubHorizontal);
    labelSubHorizontal.setBounds(10, 15, 20, 25);

    // field sub x
    fieldSubHorizontal = new DecimalField();
    fieldSubHorizontal.setText("1");
    fieldSubHorizontal.setFont(new Font("Arial", Font.PLAIN, 11));
    panelSubdivisions.add(fieldSubHorizontal);
    fieldSubHorizontal.setBounds(30, 15, 50, 25);

    // label sub y
    labelSubVertical = new JLabel();
    labelSubVertical.setText(bundle.getString("dlgDSFAY"));
    labelSubVertical.setFont(new Font("Arial", Font.PLAIN, 11));
    panelSubdivisions.add(labelSubVertical);
    labelSubVertical.setBounds(85, 15, 20, 25);

    // field sub y
    fieldSubVertical = new DecimalField();
    fieldSubVertical.setText("1");
    fieldSubVertical.setFont(new Font("Arial", Font.PLAIN, 11));
    panelSubdivisions.add(fieldSubVertical);
    fieldSubVertical.setBounds(105, 15, 50, 25);

    // label sub z
    labelSubZ = new JLabel();
    labelSubZ.setText(bundle.getString("dlgDSFAZ"));
    labelSubZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelSubdivisions.add(labelSubZ);
    labelSubZ.setBounds(160, 15, 20, 25);

    // field sub z
    fieldSubZ = new DecimalField();
    fieldSubZ.setText("1");
    fieldSubZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelSubdivisions.add(fieldSubZ);
    fieldSubZ.setBounds(180, 15, 50, 25);

    // ok button
    okButton = new JButton();
    okButton.setText("OK");
    okButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(okButton);
    okButton.setBounds(100, 115, 80, 25);
    okButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {

        if (state.isZLocked()) {
          z = state.getZ();
        }

        try {
          x = Double.parseDouble(fieldVCoordX.getText());
          y = Double.parseDouble(fieldVCoordY.getText());
          z = Double.parseDouble(fieldVCoordZ.getText());
          vCoords = new IPoint3d(x, y, z);
        } catch (NumberFormatException nfe) {
          x = 0;
          y = 0;
          z = 0;
          vCoords = null;
        }

        try {
          dx = Double.parseDouble(fieldDx.getText());
          dy = Double.parseDouble(fieldDy.getText());
          dz = Double.parseDouble(fieldDz.getText());
        } catch (NumberFormatException nfe) {
          dx = 0;
          dy = 0;
          dz = 0;
        }

        try {
          subHorizontal = Integer.parseInt(fieldSubHorizontal.getText());
          subVertical = Integer.parseInt(fieldSubVertical.getText());
          subZ = Integer.parseInt(fieldSubZ.getText());
        } catch (NumberFormatException nfe) {
          subHorizontal = 0;
          subVertical = 0;
          subZ = 0;
        }

        if ((vCoords != null) & (dx > 0) & (dy > 0) & (dz > 0) & (subZ > 0) & (subHorizontal > 0) & (subVertical > 0)) {
          dataStructure.getVerticesList().clear();
          dataStructure.getEdgesList().clear();
          dataStructure.getFacesList().clear();

          controller.getSelectedVerticesList().clear();
          controller.getSelectedEdgesList().clear();
          controller.getSelectedFacesList().clear();

          if (dataStructure.getFacesList().size() != 0) {
            if ((dataStructure.getFacesList().getFirst().getId()) == null) {
              dataStructure.getFacesList().removeFirst();
            }
          } else {
            InitHeds opMvFs = new InitHeds(dataStructure);
            opMvFs.addVertex(vCoords);
          }

          if (dataStructure.verifyVertex(vCoords)) {
            ConstructVertex opMv = new ConstructVertex(dataStructure);
            opMv.addVertex(vCoords);
            v = dataStructure.getVerticesList().getLast();
          } else {
            v = dataStructure.getVertex(vCoords);
          }

          if (dataStructure.getFacesList().size() != 0) {
            if ((dataStructure.getFacesList().getFirst().getId()) == null) {
              dataStructure.getFacesList().removeFirst();
            }
          }

          create();
          clearAll();
          repaintAll();
        } else {
          JOptionPane.showMessageDialog(intFrame,
              bundle.getString("dlgPFError1") + bundle.getString("dlgPFError2") + bundle.getString("dlgPFError3"),
              bundle.getString("dlgPFError"), 2);
        }

      }
    });
    getRootPane().setDefaultButton(okButton);

    // close button
    closeButton = new JButton();
    closeButton.setText(bundle.getString("dlgClose"));
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(closeButton);
    closeButton.setBounds(245, 115, 80, 25);
    closeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        clearAll();
        close();
      }
    });

    // warnings
    warning = new JLabel();
    warning.setText(bundle.getString("dlgDPFWMsg"));
    warning.setFont(new Font("Arial", Font.ITALIC, 9));
    getContentPane().add(warning);
    warning.setBounds(5, 140, 300, 25);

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
   * This method creates the new frame wall.
   */
  private void create() {
    if ((v != null) & (dx > 0) & (subVertical > 0) & (dy > 0) & (subHorizontal > 0)) {

      for (int k = 1; k <= subZ; k++) {
        for (int i = 1; i <= subVertical; i++) {
          for (int j = 1; j <= subHorizontal; j++) {

            // Creates the vertices of the rectangles
            LinkedList<Vertex> vList = new LinkedList<Vertex>();
            ConstructVertex opMv = new ConstructVertex(dataStructure);
            ConstructEdge opMe = new ConstructEdge(dataStructure);
            Vertex a1;
            Vertex a2;
            Vertex a3;
            Vertex a4;
            Vertex a5;
            Vertex a6;
            Vertex a7;
            Vertex a8;

            IPoint3d p1 = new IPoint3d(x + (dx) * (j - 1), y + (dy) * (i - 1), z + (dz) * (k - 1));
            IPoint3d p2 = new IPoint3d(p1.getX() + dx, p1.getY() + dy, z + (dz) * (k - 1));
            IPoint3d p3 = new IPoint3d(p2.getX(), p1.getY(), z + (dz) * (k - 1));
            IPoint3d p4 = new IPoint3d(p1.getX(), p2.getY(), z + (dz) * (k - 1));

            IPoint3d p5 = new IPoint3d(x + (dx) * (j - 1), y + (dy) * (i - 1), z + (dz) * (k));
            IPoint3d p6 = new IPoint3d(p1.getX() + dx, p1.getY() + dy, z + (dz) * (k));
            IPoint3d p7 = new IPoint3d(p2.getX(), p1.getY(), z + (dz) * (k));
            IPoint3d p8 = new IPoint3d(p1.getX(), p2.getY(), z + (dz) * (k));

            if ((j == 1) & (i == 1) & (k == 1)) {
              vList.add(v);

              opMv.addVertex(p3);
              a3 = dataStructure.getVerticesList().getLast();
              vList.add(a3);

              opMv.addVertex(p2);
              a2 = dataStructure.getVerticesList().getLast();
              vList.add(a2);

              opMv.addVertex(p4);
              a4 = dataStructure.getVerticesList().getLast();
              vList.add(a4);

              opMv.addVertex(p5);
              a5 = dataStructure.getVerticesList().getLast();
              vList.add(a5);

              opMv.addVertex(p7);
              a7 = dataStructure.getVerticesList().getLast();
              vList.add(a7);

              opMv.addVertex(p6);
              a6 = dataStructure.getVerticesList().getLast();
              vList.add(a6);

              opMv.addVertex(p8);
              a8 = dataStructure.getVerticesList().getLast();
              vList.add(a8);
            }

            if ((j > 1) & (i == 1) & (k == 1)) {
              a1 = dataStructure.getVertex(p1);
              vList.add(a1);

              opMv.addVertex(p3);
              a3 = dataStructure.getVerticesList().getLast();
              vList.add(a3);

              opMv.addVertex(p2);
              a2 = dataStructure.getVerticesList().getLast();
              vList.add(a2);

              a4 = dataStructure.getVertex(p4);
              vList.add(a4);

              a5 = dataStructure.getVertex(p5);
              vList.add(a5);

              opMv.addVertex(p7);
              a7 = dataStructure.getVerticesList().getLast();
              vList.add(a7);

              opMv.addVertex(p6);
              a6 = dataStructure.getVerticesList().getLast();
              vList.add(a6);

              a8 = dataStructure.getVertex(p8);
              vList.add(a8);
            }

            if ((j == 1) & (i > 1) & (k == 1)) {
              a1 = dataStructure.getVertex(p1);
              vList.add(a1);

              a3 = dataStructure.getVertex(p3);
              vList.add(a3);

              opMv.addVertex(p2);
              a2 = dataStructure.getVerticesList().getLast();
              vList.add(a2);

              opMv.addVertex(p4);
              a4 = dataStructure.getVerticesList().getLast();
              vList.add(a4);

              a5 = dataStructure.getVertex(p5);
              vList.add(a5);

              a7 = dataStructure.getVertex(p7);
              vList.add(a7);

              opMv.addVertex(p6);
              a6 = dataStructure.getVerticesList().getLast();
              vList.add(a6);

              opMv.addVertex(p8);
              a8 = dataStructure.getVerticesList().getLast();
              vList.add(a8);
            }

            if ((j > 1) & (i > 1) & (k == 1)) {
              a1 = dataStructure.getVertex(p1);
              vList.add(a1);

              a3 = dataStructure.getVertex(p3);
              vList.add(a3);

              opMv.addVertex(p2);
              a2 = dataStructure.getVerticesList().getLast();
              vList.add(a2);

              a4 = dataStructure.getVertex(p4);
              vList.add(a4);

              a5 = dataStructure.getVertex(p5);
              vList.add(a5);

              a7 = dataStructure.getVertex(p7);
              vList.add(a7);

              opMv.addVertex(p6);
              a6 = dataStructure.getVerticesList().getLast();
              vList.add(a6);

              a8 = dataStructure.getVertex(p8);
              vList.add(a8);
            }

            if ((j == 1) & (i == 1) & (k > 1)) {
              a1 = dataStructure.getVertex(p1);
              vList.add(a1);

              a3 = dataStructure.getVertex(p3);
              vList.add(a3);

              a2 = dataStructure.getVertex(p2);
              vList.add(a2);

              a4 = dataStructure.getVertex(p4);
              vList.add(a4);

              opMv.addVertex(p5);
              a5 = dataStructure.getVerticesList().getLast();
              vList.add(a5);

              opMv.addVertex(p7);
              a7 = dataStructure.getVerticesList().getLast();
              vList.add(a7);

              opMv.addVertex(p6);
              a6 = dataStructure.getVerticesList().getLast();
              vList.add(a6);

              opMv.addVertex(p8);
              a8 = dataStructure.getVerticesList().getLast();
              vList.add(a8);
            }

            if ((j > 1) & (i == 1) & (k > 1)) {
              a1 = dataStructure.getVertex(p1);
              vList.add(a1);

              a3 = dataStructure.getVertex(p3);
              vList.add(a3);

              a2 = dataStructure.getVertex(p2);
              vList.add(a2);

              a4 = dataStructure.getVertex(p4);
              vList.add(a4);

              a5 = dataStructure.getVertex(p5);
              vList.add(a5);

              opMv.addVertex(p7);
              a7 = dataStructure.getVerticesList().getLast();
              vList.add(a7);

              opMv.addVertex(p6);
              a6 = dataStructure.getVerticesList().getLast();
              vList.add(a6);

              a8 = dataStructure.getVertex(p8);
              vList.add(a8);
            }

            if ((j == 1) & (i > 1) & (k > 1)) {
              a1 = dataStructure.getVertex(p1);
              vList.add(a1);

              a3 = dataStructure.getVertex(p3);
              vList.add(a3);

              a2 = dataStructure.getVertex(p2);
              vList.add(a2);

              a4 = dataStructure.getVertex(p4);
              vList.add(a4);

              a5 = dataStructure.getVertex(p5);
              vList.add(a5);

              a7 = dataStructure.getVertex(p7);
              vList.add(a7);

              opMv.addVertex(p6);
              a6 = dataStructure.getVerticesList().getLast();
              vList.add(a6);

              opMv.addVertex(p8);
              a8 = dataStructure.getVerticesList().getLast();
              vList.add(a8);
            }

            if ((j > 1) & (i > 1) & (k > 1)) {
              a1 = dataStructure.getVertex(p1);
              vList.add(a1);

              a3 = dataStructure.getVertex(p3);
              vList.add(a3);

              a2 = dataStructure.getVertex(p2);
              vList.add(a2);

              a4 = dataStructure.getVertex(p4);
              vList.add(a4);

              a5 = dataStructure.getVertex(p5);
              vList.add(a5);

              a7 = dataStructure.getVertex(p7);
              vList.add(a7);

              opMv.addVertex(p6);
              a6 = dataStructure.getVerticesList().getLast();
              vList.add(a6);

              a8 = dataStructure.getVertex(p8);
              vList.add(a8);
            }

            // Create the edges of the rectangles
            if ((j == 1) & (i == 1) & (k == 1)) {
              opMe.addEdge(vList.get(0), vList.get(3));
              opMe.addEdge(vList.get(3), vList.get(2));
              opMe.addEdge(vList.get(2), vList.get(1));
              opMe.addEdge(vList.get(3), vList.get(7));
              opMe.addEdge(vList.get(2), vList.get(6));
              opMe.addEdge(vList.get(4), vList.get(7));
              opMe.addEdge(vList.get(7), vList.get(6));
              opMe.addEdge(vList.get(6), vList.get(5));
            }

            if ((j > 1) & (i == 1) & (k == 1)) {
              opMe.addEdge(vList.get(3), vList.get(2));
              opMe.addEdge(vList.get(2), vList.get(1));
              opMe.addEdge(vList.get(2), vList.get(6));
              opMe.addEdge(vList.get(7), vList.get(6));
              opMe.addEdge(vList.get(6), vList.get(5));
            }

            if ((j == 1) & (i > 1) & (k == 1)) {
              opMe.addEdge(vList.get(0), vList.get(3));
              opMe.addEdge(vList.get(3), vList.get(2));
              opMe.addEdge(vList.get(2), vList.get(1));
              opMe.addEdge(vList.get(3), vList.get(7));
              opMe.addEdge(vList.get(2), vList.get(6));
              opMe.addEdge(vList.get(4), vList.get(7));
              opMe.addEdge(vList.get(7), vList.get(6));
              opMe.addEdge(vList.get(6), vList.get(5));
            }

            if ((j > 1) & (i > 1) & (k == 1)) {
              opMe.addEdge(vList.get(3), vList.get(2));
              opMe.addEdge(vList.get(2), vList.get(1));
              opMe.addEdge(vList.get(2), vList.get(6));
              opMe.addEdge(vList.get(7), vList.get(6));
              opMe.addEdge(vList.get(6), vList.get(5));
            }

            if ((j == 1) & (i == 1) & (k > 1)) {
              opMe.addEdge(vList.get(3), vList.get(7));
              opMe.addEdge(vList.get(2), vList.get(6));
              opMe.addEdge(vList.get(4), vList.get(7));
              opMe.addEdge(vList.get(7), vList.get(6));
              opMe.addEdge(vList.get(6), vList.get(5));
            }

            if ((j > 1) & (i == 1) & (k > 1)) {
              opMe.addEdge(vList.get(2), vList.get(6));
              opMe.addEdge(vList.get(7), vList.get(6));
              opMe.addEdge(vList.get(6), vList.get(5));
            }

            if ((j == 1) & (i > 1) & (k > 1)) {
              opMe.addEdge(vList.get(3), vList.get(7));
              opMe.addEdge(vList.get(2), vList.get(6));
              opMe.addEdge(vList.get(4), vList.get(7));
              opMe.addEdge(vList.get(7), vList.get(6));
              opMe.addEdge(vList.get(6), vList.get(5));
            }

            if ((j > 1) & (i > 1) & (k > 1)) {
              opMe.addEdge(vList.get(2), vList.get(6));
              opMe.addEdge(vList.get(7), vList.get(6));
              opMe.addEdge(vList.get(6), vList.get(5));
            }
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
    fieldVCoordX.setText("0.0");
    fieldVCoordY.setText("0.0");
    fieldVCoordZ.setText("0.0");

    fieldVCoordX.repaint();
    fieldVCoordY.repaint();
    fieldVCoordZ.repaint();

    fieldSubHorizontal.setText("1");
    fieldSubVertical.setText("1");
    fieldSubZ.setText("1");

    fieldSubHorizontal.repaint();
    fieldSubVertical.repaint();
    fieldSubZ.repaint();

    fieldDx.setText("0.0");
    fieldDy.setText("0.0");
    fieldDz.setText("0.0");

    fieldDx.repaint();
    fieldDy.repaint();
    fieldDz.repaint();

    da.recompose();
    da.display();
  }

  /**
   * Clears the initial variables.
   */
  private void clearAll() {
    vCoords = null;
    v = null;
  }

}