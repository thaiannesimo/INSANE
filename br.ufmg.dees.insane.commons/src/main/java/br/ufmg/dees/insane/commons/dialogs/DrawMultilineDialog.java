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

import br.ufmg.dees.insane.commons.command.DrawRegionSelectedCommand;
import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.view.jogl.ViewState;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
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
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ListIterator;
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
 * A dialog to input a multiline. <br>
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 03 dez 2008
 */
public class DrawMultilineDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;

  // fields
  private DecimalField fieldForX;
  private DecimalField fieldForY;
  private DecimalField fieldForZ;

  // labels
  private JLabel labelX;
  private JLabel labelY;
  private JLabel labelZ;

  // buttons
  private JButton addVertexButton;
  private JButton closePolyButton;
  private JButton makeFaceButton;
  private JButton closeButton;

  // panel
  private JPanel panel;

  private InternalInterface intFrame;
  private HalfEdgeDataStructure dataStructure;
  private Controller controller;
  private DrawingArea da;
  private ResourceBundle bundle;
  private ViewState state;

  private IPoint3d coords;
  // private IPoint3d coordsFirst;
  // private int counter = 0;
  private LinkedList<Vertex> vList = new LinkedList<Vertex>();
  private ArrayList<Edge> eList = new ArrayList<Edge>();
  // private boolean aux = false;
  private int size;
  private Vertex v3;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   * @param hasFaces a boolean indicating whether the model has faces or not
   */
  public DrawMultilineDialog(InternalInterface parent, boolean modal, boolean hasFaces) {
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

  /**
   * Initializes the components of the dialog if the model has faces.
   * 
   */
  public void initComponents1() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(166, 280);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgDMTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    vList = new LinkedList<Vertex>();

    // panel
    panel = new JPanel();
    panel.setLayout(null);
    panel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDMPanelVCoords"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panel.setBounds(5, 5, 153, 240);
    getContentPane().add(panel);

    // labels
    // X
    labelX = new JLabel();
    labelX.setText("X");
    labelX.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelX);
    labelX.setBounds(35, 18, 30, 25);
    // Y
    labelY = new JLabel();
    labelY.setText("Y");
    labelY.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelY);
    labelY.setBounds(35, 48, 30, 25);
    // Z
    labelZ = new JLabel();
    labelZ.setText("Z");
    labelZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelZ);
    labelZ.setBounds(35, 78, 30, 25);

    // fields
    // X
    fieldForX = new DecimalField();
    fieldForX.setText("0.0");
    fieldForX.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(fieldForX);
    fieldForX.setBounds(65, 18, 50, 25);
    fieldForX.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldForX.setSelectionStart(0);
        fieldForX.setSelectionEnd(fieldForX.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });
    // Y
    fieldForY = new DecimalField();
    fieldForY.setText("0.0");
    fieldForY.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(fieldForY);
    fieldForY.setBounds(65, 48, 50, 25);
    fieldForY.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldForY.setSelectionStart(0);
        fieldForY.setSelectionEnd(fieldForY.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });
    // Z
    fieldForZ = new DecimalField();
    fieldForZ.setText("0.0");
    if (state.isZLocked()) {
      fieldForZ.setText("" + state.getZ());
    }
    fieldForZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(fieldForZ);
    fieldForZ.setBounds(65, 78, 50, 25);
    fieldForZ.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldForZ.setSelectionStart(0);
        fieldForZ.setSelectionEnd(fieldForZ.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });

    // add vertex button
    addVertexButton = new JButton();

    addVertexButton.setText(bundle.getString("dlgDMAddV"));
    addVertexButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(addVertexButton);
    addVertexButton.setBounds(27, 115, 100, 25);
    addVertexButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        // counter++;
        boolean ac = false;
        double x, y, z;
        x = 0;
        y = 0;
        z = 0;
        try {
          x = Double.parseDouble(fieldForX.getText());
          y = Double.parseDouble(fieldForY.getText());
          z = Double.parseDouble(fieldForZ.getText());
          ac = true;
        } catch (NumberFormatException nfe) {
          ac = false;
        }

        if (ac) {
          coords = new IPoint3d(x, y, z);

          if (dataStructure.getVerticesList().size() == 0) {
            InitHEDS opMVFS = new InitHEDS(dataStructure);
            opMVFS.addVertex(coords);
            vList.add(dataStructure.getVertex(coords));
            controller.setModel(dataStructure);
          } else {
            if (dataStructure.getFacesList().size() != 0) {
              if ((dataStructure.getFacesList().getFirst().getId()) == null) {
                dataStructure.getFacesList().removeFirst();
              }
            }

            if (dataStructure.verifyVertex(coords)) {
              ConstructVertex opMV = new ConstructVertex(dataStructure);
              opMV.addVertex(coords);
              vList.add(dataStructure.getVertex(coords));
              controller.setModel(dataStructure);
              da.recompose();
              da.display();
            } else {
              // aux = true;
              v3 = dataStructure.getVertex(coords);
              vList.add(v3);
            }
          }

          fieldForX.setText("0.0");
          fieldForY.setText("0.0");
          fieldForZ.setText("0.0");
          if (state.isZLocked()) {
            fieldForZ.setText("" + state.getZ());
          }
          fieldForX.repaint();
          fieldForY.repaint();
          fieldForZ.repaint();

          if (vList.size() == 1) {
            // coordsFirst = coords;
          }

          if (vList.size() > 1) {
            makeEdges();
          }

          if (vList.size() > 2) {
            closePolyButton.setEnabled(true);
          }

          da.recompose();
          da.display();
        } else {
          JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgDMError1"), bundle.getString("dlgDMError"), 2);
        }
      }
    });

    // close polygon button
    closePolyButton = new JButton();
    closePolyButton.setText(bundle.getString("dlgDMClosePoly"));
    closePolyButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(closePolyButton);
    closePolyButton.setBounds(27, 145, 100, 25);
    closePolyButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        Vertex v1 = dataStructure.getVerticesList().getFirst();
        Vertex v2 = dataStructure.getVerticesList().getLast();
        closePoly(v1, v2);
        addVertexButton.setEnabled(false);
        closePolyButton.setEnabled(false);
        makeFaceButton.setEnabled(true);
        da.recompose();
        da.display();
      }
    });
    closePolyButton.setEnabled(false);

    // make face button
    makeFaceButton = new JButton();
    makeFaceButton.setText(bundle.getString("dlgDMMakeFace"));
    makeFaceButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(makeFaceButton);
    makeFaceButton.setBounds(27, 175, 100, 25);
    makeFaceButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        controller.deSelectAll();
        controller.setSelectedEdgesList(eList);

        new DrawRegionSelectedCommand(intFrame);

        addVertexButton.setEnabled(true);
        makeFaceButton.setEnabled(false);
        da.recompose();
        da.display();

        eList = new ArrayList<Edge>();
        close();
      }
    });
    makeFaceButton.setEnabled(false);

    // close button
    closeButton = new JButton();
    closeButton.setText(bundle.getString("dlgClose"));
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(closeButton);
    closeButton.setBounds(27, 205, 100, 25);
    closeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        close();
      }
    });

  } // end of initComponents1

  /**
   * Initializes the components of the dialog if the model has no faces.
   * 
   */
  public void initComponents2() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(166, 247);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgDMTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    vList = new LinkedList<Vertex>();

    // panel
    panel = new JPanel();
    panel.setLayout(null);
    panel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDMPanelVCoords"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panel.setBounds(5, 5, 153, 210);
    getContentPane().add(panel);

    // labels
    // X
    labelX = new JLabel();
    labelX.setText("X");
    labelX.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelX);
    labelX.setBounds(35, 18, 30, 25);
    // Y
    labelY = new JLabel();
    labelY.setText("Y");
    labelY.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelY);
    labelY.setBounds(35, 48, 30, 25);
    // Z
    labelZ = new JLabel();
    labelZ.setText("Z");
    labelZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelZ);
    labelZ.setBounds(35, 78, 30, 25);

    // fields
    // X
    fieldForX = new DecimalField();
    fieldForX.setText("0.0");
    fieldForX.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(fieldForX);
    fieldForX.setBounds(65, 18, 50, 25);
    fieldForX.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldForX.setSelectionStart(0);
        fieldForX.setSelectionEnd(fieldForX.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });
    // Y
    fieldForY = new DecimalField();
    fieldForY.setText("0.0");
    fieldForY.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(fieldForY);
    fieldForY.setBounds(65, 48, 50, 25);
    fieldForY.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldForY.setSelectionStart(0);
        fieldForY.setSelectionEnd(fieldForY.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });
    // Z
    fieldForZ = new DecimalField();
    fieldForZ.setText("0.0");
    if (state.isZLocked()) {
      fieldForZ.setText("" + state.getZ());
    }
    fieldForZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(fieldForZ);
    fieldForZ.setBounds(65, 78, 50, 25);
    fieldForZ.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        fieldForZ.setSelectionStart(0);
        fieldForZ.setSelectionEnd(fieldForZ.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });

    // add vertex button
    addVertexButton = new JButton();

    addVertexButton.setText(bundle.getString("dlgDMAddV"));
    addVertexButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(addVertexButton);
    addVertexButton.setBounds(27, 115, 100, 25);
    addVertexButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        boolean ac = false;
        double x, y, z;
        size = size + 1;
        x = 0;
        y = 0;
        z = 0;
        try {
          x = Double.parseDouble(fieldForX.getText());
          y = Double.parseDouble(fieldForY.getText());
          z = Double.parseDouble(fieldForZ.getText());
          ac = true;
        } catch (NumberFormatException nfe) {
          ac = false;
        }

        if (ac) {
          coords = new IPoint3d(x, y, z);

          if (dataStructure.getVerticesList().size() == 0) {
            InitHEDS opMVFS = new InitHEDS(dataStructure);
            opMVFS.addVertex(coords);
            vList.add(dataStructure.getVerticesList().getLast());
            controller.setModel(dataStructure);
          } else {
            if (dataStructure.getFacesList().size() != 0) {
              if ((dataStructure.getFacesList().getFirst().getId()) == null) {
                dataStructure.getFacesList().removeFirst();
              }
            }

            if (dataStructure.verifyVertex(coords)) {
              ConstructVertex opMV = new ConstructVertex(dataStructure);
              opMV.addVertex(coords);
              vList.add(dataStructure.getVertex(coords));
              controller.setModel(dataStructure);
              da.recompose();
              da.display();
            } else {
              Vertex v = getVertex(coords);
              if (v == null) {
                ConstructVertex opMV = new ConstructVertex(dataStructure);
                opMV.addVertex(coords);
                controller.setModel(dataStructure);
              } else {
                vList.add(v);
              }
            }
          }

          fieldForX.setText("0.0");
          fieldForY.setText("0.0");
          fieldForZ.setText("0.0");
          if (state.isZLocked()) {
            fieldForZ.setText("" + state.getZ());
          }
          fieldForX.repaint();
          fieldForY.repaint();
          fieldForZ.repaint();

          if (vList.size() == 0) {
            // coordsFirst = coords;
          }

          if (vList.size() > 1) {
            makeEdges();
          }

          if (vList.size() > 2) {
            closePolyButton.setEnabled(true);
          }

          da.recompose();
          da.display();
        } else {
          JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgDMError1"), bundle.getString("dlgDMError"), 2);
        }
      }
    });
    getRootPane().setDefaultButton(addVertexButton);

    // close polygon button
    closePolyButton = new JButton();
    closePolyButton.setText(bundle.getString("dlgDMClosePoly"));
    closePolyButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(closePolyButton);
    closePolyButton.setBounds(27, 145, 100, 25);
    closePolyButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        Vertex v1 = vList.getFirst();
        Vertex v2 = vList.getLast();
        closePoly(v1, v2);
        addVertexButton.setEnabled(false);
        closePolyButton.setEnabled(false);
        da.recompose();
        da.display();
      }
    });
    closePolyButton.setEnabled(false);

    // close button
    closeButton = new JButton();
    closeButton.setText(bundle.getString("dlgClose"));
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(closeButton);
    closeButton.setBounds(27, 175, 100, 25);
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

  /**
   * Draws the edges between the created vertices.
   */
  private void makeEdges() {
    Vertex v1, v2;
    v2 = vList.getLast();
    v1 = vList.get(vList.size() - 2);

    if ((v1 != v2) & (v1 != null) & (v2 != null)) {
      if (dataStructure.verifyEdge(v1, v2)) {
        ConstructEdge opME = new ConstructEdge(dataStructure);
        opME.addEdge(v1, v2);

        Edge edge = dataStructure.getEdgesList().getLast();
        eList.add(edge);

        controller.setModel(dataStructure);
      } else {
        Edge edge = new Edge(v1, v2);
        for (int i = 0; i < dataStructure.getEdgesList().size(); i++) {
          if (dataStructure.getEdgesList().get(i).isSimilarTo(edge)) {
            eList.add(edge);
            break;
          }
        }
      }
    }
  }

  /**
   * Draws the edges between the selected vertices.
   * 
   * @param v1 the vertex 1
   * @param v2 the vertex 2
   */
  private void closePoly(Vertex v1, Vertex v2) {
    if ((v1 != v2) & (v1 != null) & (v2 != null)) {
      if (dataStructure.verifyEdge(v1, v2)) {
        ConstructEdge opME = new ConstructEdge(dataStructure);
        opME.addEdge(v1, v2);

        Edge edge = dataStructure.getEdgesList().getLast();
        eList.add(edge);

        controller.setModel(dataStructure);
      }
    }
  }

  /**
   * Returns the vertex. If there is only control vertex, null is returned.
   * 
   * @param p3dn the vertex coordinates
   * @return v2 the vertex 2
   */
  public Vertex getVertex(IPoint3d p3dn) {
    double tolerance = 0.0000001;
    ListIterator<Vertex> itr = dataStructure.getVerticesList().listIterator();
    while (itr.hasNext()) {
      Vertex v = itr.next();
      IPoint3d p3de = v.getCoords();
      if ((p3de.getX() == p3dn.getX()) && (p3de.getY() == p3dn.getY()) && (p3de.getZ() == p3dn.getZ())) {
        if (!v.isCtrlVertex()) {
          return v;
        }
      }
      if (Math.abs(p3de.getX() - p3dn.getX()) <= tolerance && Math.abs(p3de.getY() - p3dn.getY()) <= tolerance
          && Math.abs(p3de.getZ() - p3dn.getZ()) <= tolerance) {
        if (!v.isCtrlVertex()) {
          return v;
        }
      }
    }
    return null;
  }

} // end
