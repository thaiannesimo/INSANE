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
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

/**
 * A dialog to select objects by their names.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 19 fev 2009
 */
public class SelectByNameDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  // buttons
  private JButton buttonSelect;
  private JButton buttonDeselect;
  private JButton buttonClose;

  // check boxes
  private JCheckBox checkVertices;
  private JCheckBox checkVCtrlPts;
  private JCheckBox checkEdges;
  private JCheckBox checkEStraights;
  private JCheckBox checkECircles;
  private JCheckBox checkEArcs;
  private JCheckBox checkEQuads;
  private JCheckBox checkECubics;
  private JCheckBox checkFaces;
  private JCheckBox checkFCompletes;
  private JCheckBox checkFWithHoles;

  // panels
  private JPanel panelObjects;
  private JPanel panelSelected;
  private JPanel panelShow;

  // scroll panes
  private JScrollPane scrollObjects;
  private JScrollPane scrollSelected;

  // lists
  private JList<String> listObjects;
  private JList<String> listSelected;

  // label lists
  private String[] labelListObjects;
  private String[] labelListSelected;

  private InternalInterface intFrame;
  private HalfEdgeDataStructure dataStructure;
  private Controller controller;
  private DrawingArea da;
  private ResourceBundle bundle;

  private int totalObj;
  private int totalSel;
  private ArrayList<Object> objects = new ArrayList<Object>();
  private ArrayList<Object> selected = new ArrayList<Object>();
  private ArrayList<Object> removed = new ArrayList<Object>();

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   * @param hasFaces a boolean indicating whether the model has faces or not
   */
  public SelectByNameDialog(InternalInterface parent, boolean modal, boolean hasFaces) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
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

    Dimension dim = new Dimension(440, 335);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgSBNTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // initializing all the variables
    buttonSelect = new JButton();
    buttonDeselect = new JButton();
    buttonClose = new JButton();
    checkVertices = new JCheckBox();
    checkVCtrlPts = new JCheckBox();
    checkEdges = new JCheckBox();
    checkEStraights = new JCheckBox();
    checkECircles = new JCheckBox();
    checkEArcs = new JCheckBox();
    checkEQuads = new JCheckBox();
    checkECubics = new JCheckBox();
    checkFaces = new JCheckBox();
    checkFCompletes = new JCheckBox();
    checkFWithHoles = new JCheckBox();
    panelObjects = new JPanel();
    panelSelected = new JPanel();
    panelShow = new JPanel();
    scrollObjects = new JScrollPane();
    scrollSelected = new JScrollPane();
    listObjects = new JList<String>();
    listSelected = new JList<String>();

    objects.addAll(dataStructure.getVerticesList());
    objects.addAll(dataStructure.getEdgesList());
    objects.addAll(dataStructure.getFacesList());

    selected.addAll(controller.getSelectedVerticesList());
    selected.addAll(controller.getSelectedEdgesList());
    selected.addAll(controller.getSelectedFacesList());
    totalSel = selected.size();

    for (int i = 0; i < selected.size(); i++) {
      objects.remove(selected.get(i));
    }
    totalObj = objects.size();

    // panel all objects
    panelObjects.setLayout(new GridLayout());
    panelObjects.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgSBNPanelObj"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelObjects.setBounds(5, 5, 100, 256);
    getContentPane().add(panelObjects);

    // total objects list
    if (totalObj != 0) {
      labelListObjects = new String[totalObj];
      for (int i = 0; i < totalObj; i++) {
        if (objects.get(i) instanceof Vertex) {
          labelListObjects[i] = "Vertex " + ((Vertex) objects.get(i)).getId();
        } else if (objects.get(i) instanceof Edge) {
          labelListObjects[i] = "Edge " + ((Edge) objects.get(i)).getId();
        } else if (objects.get(i) instanceof Face) {
          labelListObjects[i] = "Face " + ((Face) objects.get(i)).getId();
        }
      }
    } else {
      labelListObjects = new String[1];
      labelListObjects[0] = bundle.getString("dlgNull");
    }
    listObjects = new JList<String>(labelListObjects);
    listObjects.setBackground(new Color(0, 0, 0));
    listObjects.setForeground(new Color(0, 255, 0));
    listObjects.setFont(new Font("Arial", Font.PLAIN, 11));
    scrollObjects = new JScrollPane();
    scrollObjects.setViewportView(listObjects);
    panelObjects.add(scrollObjects);

    // button select
    buttonSelect.setText(">>");
    buttonSelect.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(buttonSelect);
    buttonSelect.setBounds(110, 78, 50, 25);
    buttonSelect.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        copyToSelectionList();
        updateLists();
        da.repaint();
      }
    });

    // button deselect
    buttonDeselect.setText("<<");
    buttonDeselect.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(buttonDeselect);
    buttonDeselect.setBounds(110, 178, 50, 25);
    buttonDeselect.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        removeFromSelectionList();
        updateLists();
        da.repaint();
      }
    });

    // panel selected objects
    panelSelected.setLayout(new GridLayout());
    panelSelected.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgSBNPanelSel"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelSelected.setBounds(165, 5, 100, 256);
    getContentPane().add(panelSelected);

    // selected objects list
    if (totalSel != 0) {
      labelListSelected = new String[totalSel];
      for (int i = 0; i < totalSel; i++) {
        if (selected.get(i) instanceof Vertex) {
          labelListSelected[i] = "Vertex " + ((Vertex) selected.get(i)).getId();
        } else if (selected.get(i) instanceof Edge) {
          labelListSelected[i] = "Edge " + ((Edge) selected.get(i)).getId();
        } else if (selected.get(i) instanceof Face) {
          labelListSelected[i] = "Face " + ((Face) selected.get(i)).getId();
        }
      }
    } else {
      labelListSelected = new String[1];
      labelListSelected[0] = bundle.getString("dlgNull");
    }
    listSelected = new JList<String>(labelListSelected);
    listSelected.setBackground(new Color(0, 0, 0));
    listSelected.setForeground(new Color(0, 255, 0));
    listSelected.setFont(new Font("Arial", Font.PLAIN, 11));
    scrollSelected = new JScrollPane();
    scrollSelected.setViewportView(listSelected);
    panelSelected.add(scrollSelected);

    // panel show
    panelShow.setLayout(null);
    panelShow.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgSBNPanelShow"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelShow.setBounds(270, 5, 155, 256);
    getContentPane().add(panelShow);

    // check box vertices
    checkVertices.setText(bundle.getString("dlgSBNCheckV"));
    checkVertices.setFont(new Font("Arial", Font.PLAIN, 11));
    panelShow.add(checkVertices);
    checkVertices.setBounds(10, 15, 100, 25);
    checkVertices.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (!checkVertices.isSelected()) {
          checkVCtrlPts.setSelected(false);
          checkVCtrlPts.setEnabled(false);
          while (contains(objects, 1) || contains(selected, 1)) { // repeat
            // while
            // contains
            // vertices
            hideVertices();
          }
          updateLists();
        } else {
          checkVCtrlPts.setSelected(true);
          checkVCtrlPts.setEnabled(true);
          while (contains(removed, 1)) { // repeat while contains
            // vertices
            showVertices();
          }
          updateLists();
        }
      }
    });
    checkVertices.setSelected(true);

    // check box vertices - control points
    checkVCtrlPts.setText(bundle.getString("dlgSBNCheckV_Ctrl"));
    checkVCtrlPts.setFont(new Font("Arial", Font.PLAIN, 11));
    panelShow.add(checkVCtrlPts);
    checkVCtrlPts.setBounds(30, 35, 100, 25);
    checkVCtrlPts.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (!checkVCtrlPts.isSelected()) {
          while (contains(objects, 2) || contains(selected, 2)) { // repeat
            // while
            // contains
            // control
            // points
            hideCtrlPts();
          }
          updateLists();
        } else {
          while (contains(removed, 2)) { // repeat while contains
            // control points
            showCtrlPts();
          }
          updateLists();
        }
      }
    });
    checkVCtrlPts.setSelected(true);

    // check box edges
    checkEdges.setText(bundle.getString("dlgSBNCheckE"));
    checkEdges.setFont(new Font("Arial", Font.PLAIN, 11));
    panelShow.add(checkEdges);
    checkEdges.setBounds(10, 60, 100, 25);
    checkEdges.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (!checkEdges.isSelected()) {
          checkEStraights.setSelected(false);
          checkEStraights.setEnabled(false);
          checkECircles.setSelected(false);
          checkECircles.setEnabled(false);
          checkEArcs.setSelected(false);
          checkEArcs.setEnabled(false);
          checkEQuads.setSelected(false);
          checkEQuads.setEnabled(false);
          checkECubics.setSelected(false);
          checkECubics.setEnabled(false);
          while (contains(objects, 3) || contains(selected, 3)) { // repeat
            // while
            // contains
            // edges
            hideEdges();
          }
          updateLists();
        } else {
          checkEStraights.setSelected(true);
          checkEStraights.setEnabled(true);
          checkECircles.setSelected(true);
          checkECircles.setEnabled(true);
          checkEArcs.setSelected(true);
          checkEArcs.setEnabled(true);
          checkEQuads.setSelected(true);
          checkEQuads.setEnabled(true);
          checkECubics.setSelected(true);
          checkECubics.setEnabled(true);
          while (contains(removed, 3)) { // repeat while contains
            // edges
            showEdges();
          }
          updateLists();
        }
      }
    });
    checkEdges.setSelected(true);

    // check box edges - straight lines
    checkEStraights.setText(bundle.getString("dlgSBNCheckE_S"));
    checkEStraights.setFont(new Font("Arial", Font.PLAIN, 11));
    panelShow.add(checkEStraights);
    checkEStraights.setBounds(30, 80, 100, 25);
    checkEStraights.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (!checkEStraights.isSelected()) {
          while (contains(objects, 4) || contains(selected, 4)) { // repeat
            // while
            // contains
            // straight
            // lines
            hideStraights();
          }
          updateLists();
        } else {
          while (contains(removed, 4)) { // repeat while contains
            // straight lines
            showStraights();
          }
          updateLists();
        }
      }
    });
    checkEStraights.setSelected(true);

    // check box edges - circles
    checkECircles.setText(bundle.getString("dlgSBNCheckE_C"));
    checkECircles.setFont(new Font("Arial", Font.PLAIN, 11));
    panelShow.add(checkECircles);
    checkECircles.setBounds(30, 100, 100, 25);
    checkECircles.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (!checkECircles.isSelected()) {
          while (contains(objects, 5) || contains(selected, 5)) { // repeat
            // while
            // contains
            // circles
            hideCircles();
          }
          updateLists();
        } else {
          while (contains(removed, 5)) { // repeat while contains
            // circles
            showCircles();
          }
          updateLists();
        }
      }
    });
    checkECircles.setSelected(true);

    // check box edges - arcs
    checkEArcs.setText(bundle.getString("dlgSBNCheckE_A"));
    checkEArcs.setFont(new Font("Arial", Font.PLAIN, 11));
    panelShow.add(checkEArcs);
    checkEArcs.setBounds(30, 120, 100, 25);
    checkEArcs.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (!checkEArcs.isSelected()) {
          while (contains(objects, 6) || contains(selected, 6)) { // repeat
            // while
            // contains
            // arcs
            hideArcs();
          }
          updateLists();
        } else {
          while (contains(removed, 6)) { // repeat while contains
            // control points
            showArcs();
          }
          updateLists();
        }
      }
    });
    checkEArcs.setSelected(true);

    // check box edges - quadratic curves
    checkEQuads.setText(bundle.getString("dlgSBNCheckE_Q"));
    checkEQuads.setFont(new Font("Arial", Font.PLAIN, 11));
    panelShow.add(checkEQuads);
    checkEQuads.setBounds(30, 140, 120, 25);
    checkEQuads.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (!checkEQuads.isSelected()) {
          while (contains(objects, 7) || contains(selected, 7)) { // repeat
            // while
            // contains
            // quadratic
            // curves
            hideQuads();
          }
          updateLists();
        } else {
          while (contains(removed, 7)) { // repeat while contains
            // quadratic curves
            showQuads();
          }
          updateLists();
        }
      }
    });
    checkEQuads.setSelected(true);

    // check box edges - cubic curves
    checkECubics.setText(bundle.getString("dlgSBNCheckE_Cu"));
    checkECubics.setFont(new Font("Arial", Font.PLAIN, 11));
    panelShow.add(checkECubics);
    checkECubics.setBounds(30, 160, 120, 25);
    checkECubics.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (!checkECubics.isSelected()) {
          while (contains(objects, 8) || contains(selected, 8)) { // repeat
            // while
            // contains
            // cubic
            // curves
            hideCubics();
          }
          updateLists();
        } else {
          while (contains(removed, 8)) { // repeat while contains
            // cubic curves
            showCubics();
          }
          updateLists();
        }
      }
    });
    checkECubics.setSelected(true);

    // check box faces
    checkFaces.setText("Faces");
    checkFaces.setFont(new Font("Arial", Font.PLAIN, 11));
    panelShow.add(checkFaces);
    checkFaces.setBounds(10, 185, 100, 25);
    checkFaces.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (!checkFaces.isSelected()) {
          checkFCompletes.setSelected(false);
          checkFCompletes.setEnabled(false);
          checkFWithHoles.setSelected(false);
          checkFWithHoles.setEnabled(false);
          while (contains(objects, 9) || contains(selected, 9)) { // repeat
            // while
            // contains
            // faces
            hideFaces();
          }
          updateLists();
        } else {
          checkFCompletes.setSelected(true);
          checkFCompletes.setEnabled(true);
          checkFWithHoles.setSelected(true);
          checkFWithHoles.setEnabled(true);
          while (contains(removed, 9)) { // repeat while contains
            // faces
            showFaces();
          }
          updateLists();
        }
      }
    });
    checkFaces.setSelected(true);

    // check box faces - completes
    checkFCompletes.setText(bundle.getString("dlgSBNCheckF_C"));
    checkFCompletes.setFont(new Font("Arial", Font.PLAIN, 11));
    panelShow.add(checkFCompletes);
    checkFCompletes.setBounds(30, 205, 100, 25);
    checkFCompletes.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (!checkFCompletes.isSelected()) {
          while (contains(objects, 10) || contains(selected, 10)) { // repeat
            // while
            // contains
            // faces
            // without
            // holes
            hideFCompletes();
          }
          updateLists();
        } else {
          while (contains(removed, 10)) { // repeat while contains
            // faces without holes
            showFCompletes();
          }
          updateLists();
        }
      }
    });
    checkFCompletes.setSelected(true);

    // check box faces - with holes
    checkFWithHoles.setText(bundle.getString("dlgSBNCheckF_W"));
    checkFWithHoles.setFont(new Font("Arial", Font.PLAIN, 11));
    panelShow.add(checkFWithHoles);
    checkFWithHoles.setBounds(30, 225, 100, 25);
    checkFWithHoles.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (!checkFWithHoles.isSelected()) {
          while (contains(objects, 11) || contains(selected, 11)) { // repeat
            // while
            // contains
            // faces
            // with
            // holes
            hideFWithHoles();
          }
          updateLists();
        } else {
          while (contains(removed, 11)) { // repeat while contains
            // faces with holes
            showFWithHoles();
          }
          updateLists();
        }
      }
    });
    checkFWithHoles.setSelected(true);

    // button close
    buttonClose = new JButton();
    buttonClose.setText(bundle.getString("dlgClose"));
    buttonClose.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(buttonClose);
    buttonClose.setBounds(180, 275, 80, 25);
    buttonClose.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        close();
      }
    });

  } // end of initComponents1

  /**
   * Initializes the components of the dialog if the model has not faces.
   * 
   */
  public void initComponents2() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(505, 300);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgSBNTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // initializing all the variables
    buttonSelect = new JButton();
    buttonDeselect = new JButton();
    buttonClose = new JButton();
    checkVertices = new JCheckBox();
    checkVCtrlPts = new JCheckBox();
    checkEdges = new JCheckBox();
    checkEStraights = new JCheckBox();
    checkECircles = new JCheckBox();
    checkEArcs = new JCheckBox();
    checkEQuads = new JCheckBox();
    checkECubics = new JCheckBox();
    panelObjects = new JPanel();
    panelSelected = new JPanel();
    panelShow = new JPanel();
    scrollObjects = new JScrollPane();
    scrollSelected = new JScrollPane();
    listObjects = new JList<String>();
    listSelected = new JList<String>();

    objects.addAll(dataStructure.getVerticesList());
    objects.addAll(dataStructure.getEdgesList());
    objects.addAll(dataStructure.getFacesList());

    selected.addAll(controller.getSelectedVerticesList());
    selected.addAll(controller.getSelectedEdgesList());
    selected.addAll(controller.getSelectedFacesList());
    totalSel = selected.size();

    for (int i = 0; i < selected.size(); i++) {
      objects.remove(selected.get(i));
    }
    totalObj = objects.size();

    // panel all objects
    panelObjects.setLayout(new GridLayout());
    panelObjects.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgSBNPanelObj"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelObjects.setBounds(5, 5, 120, 256);
    getContentPane().add(panelObjects);

    // total objects list
    if (totalObj != 0) {
      labelListObjects = new String[totalObj];
      for (int i = 0; i < totalObj; i++) {
        if (objects.get(i) instanceof Vertex) {
          labelListObjects[i] = "Vertex " + ((Vertex) objects.get(i)).getId();
        } else if (objects.get(i) instanceof Edge) {
          labelListObjects[i] = "Edge " + ((Edge) objects.get(i)).getId();
        } else if (objects.get(i) instanceof Face) {
          labelListObjects[i] = "Face " + ((Face) objects.get(i)).getId();
        }
      }
    } else {
      labelListObjects = new String[1];
      labelListObjects[0] = bundle.getString("dlgNull");
    }
    listObjects = new JList<String>(labelListObjects);
    listObjects.setBackground(new Color(0, 0, 0));
    listObjects.setForeground(new Color(0, 255, 0));
    listObjects.setFont(new Font("Arial", Font.PLAIN, 11));
    scrollObjects = new JScrollPane();
    scrollObjects.setViewportView(listObjects);
    panelObjects.add(scrollObjects);

    // button select
    buttonSelect.setText(">>");
    buttonSelect.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(buttonSelect);
    buttonSelect.setBounds(130, 78, 60, 25);
    buttonSelect.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        copyToSelectionList();
        updateLists();
        da.repaint();
      }
    });

    // button deselect
    buttonDeselect.setText("<<");
    buttonDeselect.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(buttonDeselect);
    buttonDeselect.setBounds(130, 178, 60, 25);
    buttonDeselect.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        removeFromSelectionList();
        updateLists();
        da.repaint();
      }
    });

    // panel selected objects
    panelSelected.setLayout(new GridLayout());
    panelSelected.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgSBNPanelSel"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelSelected.setBounds(195, 5, 120, 256);
    getContentPane().add(panelSelected);

    // selected objects list
    if (totalSel != 0) {
      labelListSelected = new String[totalSel];
      for (int i = 0; i < totalSel; i++) {
        if (selected.get(i) instanceof Vertex) {
          labelListSelected[i] = "Vertex " + ((Vertex) selected.get(i)).getId();
        } else if (selected.get(i) instanceof Edge) {
          labelListSelected[i] = "Edge " + ((Edge) selected.get(i)).getId();
        } else if (selected.get(i) instanceof Face) {
          labelListSelected[i] = "Face " + ((Face) selected.get(i)).getId();
        }
      }
    } else {
      labelListSelected = new String[1];
      labelListSelected[0] = bundle.getString("dlgNull");
    }
    listSelected = new JList<String>(labelListSelected);
    listSelected.setBackground(new Color(0, 0, 0));
    listSelected.setForeground(new Color(0, 255, 0));
    listSelected.setFont(new Font("Arial", Font.PLAIN, 11));
    scrollSelected = new JScrollPane();
    scrollSelected.setViewportView(listSelected);
    panelSelected.add(scrollSelected);

    // panel show
    panelShow.setLayout(null);
    panelShow.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgSBNPanelShow"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelShow.setBounds(320, 5, 175, 196);
    getContentPane().add(panelShow);

    // check box vertices
    checkVertices.setText(bundle.getString("dlgSBNCheckV"));
    checkVertices.setFont(new Font("Arial", Font.PLAIN, 11));
    panelShow.add(checkVertices);
    checkVertices.setBounds(10, 15, 100, 25);
    checkVertices.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (!checkVertices.isSelected()) {
          checkVCtrlPts.setSelected(false);
          checkVCtrlPts.setEnabled(false);
          while (contains(objects, 1) || contains(selected, 1)) { // repeat
            // while
            // contains
            // vertices
            hideVertices();
          }
          updateLists();
        } else {
          checkVCtrlPts.setSelected(true);
          checkVCtrlPts.setEnabled(true);
          while (contains(removed, 1)) { // repeat while contains
            // vertices
            showVertices();
          }
          updateLists();
        }
      }
    });
    checkVertices.setSelected(true);

    // check box vertices - control points
    checkVCtrlPts.setText(bundle.getString("dlgSBNCheckV_Ctrl"));
    checkVCtrlPts.setFont(new Font("Arial", Font.PLAIN, 11));
    panelShow.add(checkVCtrlPts);
    checkVCtrlPts.setBounds(30, 35, 120, 25);
    checkVCtrlPts.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (!checkVCtrlPts.isSelected()) {
          while (contains(objects, 2) || contains(selected, 2)) { // repeat
            // while
            // contains
            // control
            // points
            hideCtrlPts();
          }
          updateLists();
        } else {
          while (contains(removed, 2)) { // repeat while contains
            // control points
            showCtrlPts();
          }
          updateLists();
        }
      }
    });
    checkVCtrlPts.setSelected(true);

    // check box edges
    checkEdges.setText(bundle.getString("dlgSBNCheckE"));
    checkEdges.setFont(new Font("Arial", Font.PLAIN, 11));
    panelShow.add(checkEdges);
    checkEdges.setBounds(10, 60, 100, 25);
    checkEdges.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (!checkEdges.isSelected()) {
          checkEStraights.setSelected(false);
          checkEStraights.setEnabled(false);
          checkECircles.setSelected(false);
          checkECircles.setEnabled(false);
          checkEArcs.setSelected(false);
          checkEArcs.setEnabled(false);
          checkEQuads.setSelected(false);
          checkEQuads.setEnabled(false);
          checkECubics.setSelected(false);
          checkECubics.setEnabled(false);
          while (contains(objects, 3) || contains(selected, 3)) { // repeat
            // while
            // contains
            // edges
            hideEdges();
          }
          updateLists();
        } else {
          checkEStraights.setSelected(true);
          checkEStraights.setEnabled(true);
          checkECircles.setSelected(true);
          checkECircles.setEnabled(true);
          checkEArcs.setSelected(true);
          checkEArcs.setEnabled(true);
          checkEQuads.setSelected(true);
          checkEQuads.setEnabled(true);
          checkECubics.setSelected(true);
          checkECubics.setEnabled(true);
          while (contains(removed, 3)) { // repeat while contains
            // edges
            showEdges();
          }
          updateLists();
        }
      }
    });
    checkEdges.setSelected(true);

    // check box edges - straight lines
    checkEStraights.setText(bundle.getString("dlgSBNCheckE_S"));
    checkEStraights.setFont(new Font("Arial", Font.PLAIN, 11));
    panelShow.add(checkEStraights);
    checkEStraights.setBounds(30, 80, 120, 25);
    checkEStraights.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (!checkEStraights.isSelected()) {
          while (contains(objects, 4) || contains(selected, 4)) { // repeat
            // while
            // contains
            // straight
            // lines
            hideStraights();
          }
          updateLists();
        } else {
          while (contains(removed, 4)) { // repeat while contains
            // straight lines
            showStraights();
          }
          updateLists();
        }
      }
    });
    checkEStraights.setSelected(true);

    // check box edges - circles
    checkECircles.setText(bundle.getString("dlgSBNCheckE_C"));
    checkECircles.setFont(new Font("Arial", Font.PLAIN, 11));
    panelShow.add(checkECircles);
    checkECircles.setBounds(30, 100, 100, 25);
    checkECircles.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (!checkECircles.isSelected()) {
          while (contains(objects, 5) || contains(selected, 5)) { // repeat
            // while
            // contains
            // circles
            hideCircles();
          }
          updateLists();
        } else {
          while (contains(removed, 5)) { // repeat while contains
            // circles
            showCircles();
          }
          updateLists();
        }
      }
    });
    checkECircles.setSelected(true);

    // check box edges - arcs
    checkEArcs.setText(bundle.getString("dlgSBNCheckE_A"));
    checkEArcs.setFont(new Font("Arial", Font.PLAIN, 11));
    panelShow.add(checkEArcs);
    checkEArcs.setBounds(30, 120, 100, 25);
    checkEArcs.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (!checkEArcs.isSelected()) {
          while (contains(objects, 6) || contains(selected, 6)) { // repeat
            // while
            // contains
            // arcs
            hideArcs();
          }
          updateLists();
        } else {
          while (contains(removed, 6)) { // repeat while contains
            // control points
            showArcs();
          }
          updateLists();
        }
      }
    });
    checkEArcs.setSelected(true);

    // check box edges - quadratic curves
    checkEQuads.setText(bundle.getString("dlgSBNCheckE_Q"));
    checkEQuads.setFont(new Font("Arial", Font.PLAIN, 11));
    panelShow.add(checkEQuads);
    checkEQuads.setBounds(30, 140, 140, 25);
    checkEQuads.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (!checkEQuads.isSelected()) {
          while (contains(objects, 7) || contains(selected, 7)) { // repeat
            // while
            // contains
            // quadratic
            // curves
            hideQuads();
          }
          updateLists();
        } else {
          while (contains(removed, 7)) { // repeat while contains
            // quadratic curves
            showQuads();
          }
          updateLists();
        }
      }
    });
    checkEQuads.setSelected(true);

    // check box edges - cubic curves
    checkECubics.setText(bundle.getString("dlgSBNCheckE_Cu"));
    checkECubics.setFont(new Font("Arial", Font.PLAIN, 11));
    panelShow.add(checkECubics);
    checkECubics.setBounds(30, 160, 120, 25);
    checkECubics.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (!checkECubics.isSelected()) {
          while (contains(objects, 8) || contains(selected, 8)) { // repeat
            // while
            // contains
            // cubic
            // curves
            hideCubics();
          }
          updateLists();
        } else {
          while (contains(removed, 8)) { // repeat while contains
            // cubic curves
            showCubics();
          }
          updateLists();
        }
      }
    });
    checkECubics.setSelected(true);

    // button close
    buttonClose = new JButton();
    buttonClose.setText(bundle.getString("dlgClose"));
    buttonClose.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(buttonClose);
    buttonClose.setBounds(370, 220, 80, 25);
    buttonClose.addActionListener(new ActionListener() {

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
   * This method copies the labels to the selected objects list.
   */
  @SuppressWarnings("deprecation")
  private void copyToSelectionList() {
    Object[] selectedObjects = this.listObjects.getSelectedValues();
    int size = selectedObjects.length;

    if (size != 0) {
      String[] choices = new String[size];
      for (int i = 0; i < size; i++) {
        choices[i] = (String) selectedObjects[i];
        if (((String) selectedObjects[i]).startsWith("Vertex")) {
          Vertex v = dataStructure.getVertex((((String) selectedObjects[i]).split(" "))[1]);
          controller.getSelectedVerticesList().add(v);
        } else if (((String) selectedObjects[i]).startsWith("Edge")) {
          Edge e = dataStructure.getEdge((((String) selectedObjects[i]).split(" "))[1]);
          controller.getSelectedEdgesList().add(e);
        } else if (((String) selectedObjects[i]).startsWith("Face")) {
          Face f = dataStructure.getFace((((String) selectedObjects[i]).split(" "))[1]);
          controller.getSelectedFacesList().add(f);
        } else {
          System.out.println("ERROR: THIS SHOULD NEVER HAPPEN!");
          System.exit(0);
        }
      }
      updateArrays();
    }
  }

  /**
   * This method removes the labels from the selected objects list.
   */
  @SuppressWarnings("deprecation")
  private void removeFromSelectionList() {
    Object[] selectedObjects = this.listSelected.getSelectedValues();
    int size = selectedObjects.length;

    if (size != 0) {
      String[] choices = new String[size];
      for (int i = 0; i < size; i++) {
        choices[i] = (String) selectedObjects[i];
        if (((String) selectedObjects[i]).startsWith("Vertex")) {
          Vertex v = dataStructure.getVertex((((String) selectedObjects[i]).split(" "))[1]);
          controller.getSelectedVerticesList().remove(v);
        } else if (((String) selectedObjects[i]).startsWith("Edge")) {
          Edge e = dataStructure.getEdge((((String) selectedObjects[i]).split(" "))[1]);
          controller.getSelectedEdgesList().remove(e);
        } else if (((String) selectedObjects[i]).startsWith("Face")) {
          Face f = dataStructure.getFace((((String) selectedObjects[i]).split(" "))[1]);
          controller.getSelectedFacesList().remove(f);
        } else {
          System.out.println("ERROR: THIS SHOULD NEVER HAPPEN!");
          System.exit(0);
        }
      }
      updateArrays();
    }
  }

  /**
   * This method updates the lists.
   */
  private void updateLists() {
    // update the not selected objects' list
    totalObj = objects.size();
    if (totalObj != 0) {

      labelListObjects = new String[totalObj];
      for (int i = 0; i < totalObj; i++) {
        if (objects.get(i) instanceof Vertex) {
          labelListObjects[i] = "Vertex " + ((Vertex) objects.get(i)).getId();
        } else if (objects.get(i) instanceof Edge) {
          labelListObjects[i] = "Edge " + ((Edge) objects.get(i)).getId();
        } else if (objects.get(i) instanceof Face) {
          labelListObjects[i] = "Face " + ((Face) objects.get(i)).getId();
        }
      }
    } else {
      labelListObjects = new String[1];
      labelListObjects[0] = bundle.getString("dlgNull");
    }
    listObjects = new JList<String>(labelListObjects);
    listObjects.setBackground(new Color(0, 0, 0));
    listObjects.setForeground(new Color(0, 255, 0));
    listObjects.setFont(new Font("Arial", Font.PLAIN, 11));
    scrollObjects.setViewportView(listObjects);
    panelObjects.add(scrollObjects);
    panelObjects.repaint();

    // update the selected objects' list
    totalSel = selected.size();
    if (totalSel != 0) {
      labelListSelected = new String[totalSel];
      for (int i = 0; i < totalSel; i++) {
        if (selected.get(i) instanceof Vertex) {
          labelListSelected[i] = "Vertex " + ((Vertex) selected.get(i)).getId();
        } else if (selected.get(i) instanceof Edge) {
          labelListSelected[i] = "Edge " + ((Edge) selected.get(i)).getId();
        }
      }
    } else {
      labelListSelected = new String[1];
      labelListSelected[0] = bundle.getString("dlgNull");
    }
    listSelected = new JList<String>(labelListSelected);
    listSelected.setBackground(new Color(0, 0, 0));
    listSelected.setForeground(new Color(0, 255, 0));
    listSelected.setFont(new Font("Arial", Font.PLAIN, 11));
    scrollSelected.setViewportView(listSelected);
    panelSelected.add(scrollSelected);
    panelSelected.repaint();
  }

  /**
   * This method updates the objects' arrays.
   */
  private void updateArrays() {
    selected.clear();
    selected.addAll(controller.getSelectedVerticesList());
    selected.addAll(controller.getSelectedEdgesList());
    selected.addAll(controller.getSelectedFacesList());

    objects.clear();
    objects.addAll(dataStructure.getVerticesList());
    objects.addAll(dataStructure.getEdgesList());
    objects.addAll(dataStructure.getFacesList());

    for (int i = 0; i < selected.size(); i++) {
      objects.remove(selected.get(i));
    }

    checkVertices.setSelected(true);
    checkVCtrlPts.setEnabled(true);
    checkVCtrlPts.setSelected(true);
    checkEdges.setSelected(true);
    checkEStraights.setSelected(true);
    checkEStraights.setEnabled(true);
    checkECircles.setSelected(true);
    checkECircles.setEnabled(true);
    checkEArcs.setSelected(true);
    checkEArcs.setEnabled(true);
    checkEQuads.setSelected(true);
    checkEQuads.setEnabled(true);
    checkECubics.setSelected(true);
    checkECubics.setEnabled(true);
  }

  /**
   * A method to check if the lists contain a certain type of object.<br>
   * OBS.:<br>
   * (1) vertices<br>
   * (2) control points<br>
   * (3) edges<br>
   * (4) straight lines<br>
   * (5) circles<br>
   * (6) arcs<br>
   * (7) quadratic curves<br>
   * (8) cubic curves<br>
   * (9) faces<br>
   * (10) complete faces<br>
   * (11) faces with holes<br>
   * 
   * @param list the list of objects
   * @param obj the object to verify
   * @return true if the list contains the object
   */
  private boolean contains(ArrayList<Object> list, int obj) {
    boolean contains = false;

    switch (obj) {
    case 1:
      for (int i = 0; i < list.size(); i++) {
        if (list.get(i) instanceof Vertex) {
          contains = true;
        }
      }
      break;
    case 2:
      for (int i = 0; i < list.size(); i++) {
        if (list.get(i) instanceof Vertex) {
          if (((Vertex) list.get(i)).isCtrlVertex()) {
            contains = true;
          }
        }
      }
      break;
    case 3:
      for (int i = 0; i < list.size(); i++) {
        if (list.get(i) instanceof Edge) {
          contains = true;
        }
      }
      break;
    case 4:
      for (int i = 0; i < list.size(); i++) {
        if (list.get(i) instanceof Edge) {
          if (((Edge) list.get(i)).getShapeCurve() == null) {
            contains = true;
          }
        }
      }
      break;
    case 5:
      for (int i = 0; i < list.size(); i++) {
        if (list.get(i) instanceof Edge) {
          if (((Edge) list.get(i)).getShapeCurve() instanceof Circle) {
            contains = true;
          }
        }
      }
      break;
    case 6:
      for (int i = 0; i < list.size(); i++) {
        if (list.get(i) instanceof Edge) {
          if (((Edge) list.get(i)).getShapeCurve() instanceof Arc) {
            contains = true;
          }
        }
      }
      break;
    case 7:
      for (int i = 0; i < list.size(); i++) {
        if (list.get(i) instanceof Edge) {
          if (((Edge) list.get(i)).getShapeCurve() instanceof QuadraticCurve) {
            contains = true;
          }
        }
      }
      break;
    case 8:
      for (int i = 0; i < list.size(); i++) {
        if (list.get(i) instanceof Edge) {
          if (((Edge) list.get(i)).getShapeCurve() instanceof CubicCurve) {
            contains = true;
          }
        }
      }
      break;
    case 9:
      for (int i = 0; i < list.size(); i++) {
        if (list.get(i) instanceof Face) {
          contains = true;
        }
      }
      break;
    case 10:
      for (int i = 0; i < list.size(); i++) {
        if (list.get(i) instanceof Face) {
          if (((Face) list.get(i)).getLoopList().size() == 1) {
            contains = true;
          }
        }
      }
      break;
    case 11:
      for (int i = 0; i < list.size(); i++) {
        if (list.get(i) instanceof Face) {
          if (((Face) list.get(i)).getLoopList().size() != 1) {
            contains = true;
          }
        }
      }
      break;
    default:
      break;
    }

    return contains;
  }

  /**
   * A method to hide all vertices.
   */
  private void hideVertices() {
    for (int i = 0; i < objects.size(); i++) {
      if (objects.get(i) instanceof Vertex) {
        if (!removed.contains(objects.get(i))) {
          removed.add(objects.get(i));
        }
        objects.remove(i);
      }
    }
    for (int i = 0; i < selected.size(); i++) {
      if (selected.get(i) instanceof Vertex) {
        if (!removed.contains(selected.get(i))) {
          removed.add(selected.get(i));
        }
        selected.remove(i);
      }
    }
  }

  /**
   * A method to show all vertices.
   */
  private void showVertices() {
    for (int i = 0; i < removed.size(); i++) {
      if (removed.get(i) instanceof Vertex) {
        if (controller.getSelectedVerticesList().contains(((Vertex) removed.get(i)))) {
          if (!selected.contains(removed.get(i))) {
            selected.add(removed.get(i));
          }
        } else {
          if (!objects.contains(removed.get(i))) {
            objects.add(removed.get(i));
          }
        }
        removed.remove(i);
      }
    }
  }

  /**
   * A method to hide all edges.
   */
  private void hideEdges() {
    for (int i = 0; i < objects.size(); i++) {
      if (objects.get(i) instanceof Edge) {
        if (!removed.contains(objects.get(i))) {
          removed.add(objects.get(i));
        }
        objects.remove(i);
      }
    }
    for (int i = 0; i < selected.size(); i++) {
      if (selected.get(i) instanceof Edge) {
        if (!removed.contains(selected.get(i))) {
          removed.add(selected.get(i));
        }
        selected.remove(i);
      }
    }
  }

  /**
   * A method to show all edges.
   */
  private void showEdges() {
    for (int i = 0; i < removed.size(); i++) {
      if (removed.get(i) instanceof Edge) {
        if (controller.getSelectedEdgesList().contains(((Edge) removed.get(i)))) {
          if (!selected.contains(removed.get(i))) {
            selected.add(removed.get(i));
          }
        } else {
          if (!objects.contains(removed.get(i))) {
            objects.add(removed.get(i));
          }
        }
        removed.remove(i);
      }
    }
  }

  /**
   * A method to hide all faces.
   */
  private void hideFaces() {
    for (int i = 0; i < objects.size(); i++) {
      if (objects.get(i) instanceof Face) {
        if (!removed.contains(objects.get(i))) {
          removed.add(objects.get(i));
        }
        objects.remove(i);
      }
    }
    for (int i = 0; i < selected.size(); i++) {
      if (selected.get(i) instanceof Face) {
        if (!removed.contains(selected.get(i))) {
          removed.add(selected.get(i));
        }
        selected.remove(i);
      }
    }
  }

  /**
   * A method to show all faces.
   */
  private void showFaces() {
    for (int i = 0; i < removed.size(); i++) {
      if (removed.get(i) instanceof Face) {
        if (controller.getSelectedFacesList().contains(((Face) removed.get(i)))) {
          if (!selected.contains(removed.get(i))) {
            selected.add(removed.get(i));
          }
        } else {
          if (!objects.contains(removed.get(i))) {
            objects.add(removed.get(i));
          }
        }
        removed.remove(i);
      }
    }
  }

  /**
   * A method to hide all control points.
   */
  private void hideCtrlPts() {
    for (int i = 0; i < objects.size(); i++) {
      if (objects.get(i) instanceof Vertex) {
        if (((Vertex) objects.get(i)).isCtrlVertex()) {
          if (!removed.contains(objects.get(i))) {
            removed.add(objects.get(i));
          }
          objects.remove(i);
        }
      }
    }
    for (int i = 0; i < selected.size(); i++) {
      if (objects.get(i) instanceof Vertex) {
        if (((Vertex) selected.get(i)).isCtrlVertex()) {
          if (!removed.contains(selected.get(i))) {
            removed.add(selected.get(i));
          }
          selected.remove(i);
        }
      }
    }
  }

  /**
   * A method to show all control points.
   */
  private void showCtrlPts() {
    for (int i = 0; i < removed.size(); i++) {
      if (removed.get(i) instanceof Vertex) {
        if (((Vertex) removed.get(i)).isCtrlVertex()) {
          if (controller.getSelectedVerticesList().contains(((Vertex) removed.get(i)))) {
            if (!selected.contains(removed.get(i))) {
              selected.add(removed.get(i));
            }
          } else {
            if (!objects.contains(removed.get(i))) {
              objects.add(removed.get(i));
            }
          }
          removed.remove(i);
        }
      }
    }
  }

  /**
   * A method to hide all straight lines.
   */
  private void hideStraights() {
    for (int i = 0; i < objects.size(); i++) {
      if (objects.get(i) instanceof Edge) {
        if (((Edge) objects.get(i)).getShapeCurve() == null) {
          if (!removed.contains(objects.get(i))) {
            removed.add(objects.get(i));
          }
          objects.remove(i);
        }
      }
    }
    for (int i = 0; i < selected.size(); i++) {
      if (selected.get(i) instanceof Edge) {
        if (((Edge) selected.get(i)).getShapeCurve() == null) {
          if (!removed.contains(selected.get(i))) {
            removed.add(selected.get(i));
          }
          selected.remove(i);
        }
      }
    }
  }

  /**
   * A method to show all straight lines.
   */
  private void showStraights() {
    for (int i = 0; i < removed.size(); i++) {
      if (removed.get(i) instanceof Edge) {
        if (((Edge) removed.get(i)).getShapeCurve() == null) {
          if (controller.getSelectedEdgesList().contains(((Edge) removed.get(i)))) {
            if (!selected.contains(removed.get(i))) {
              selected.add(removed.get(i));
            }
          } else {
            if (!objects.contains(removed.get(i))) {
              objects.add(removed.get(i));
            }
          }
          removed.remove(i);
        }
      }
    }
  }

  /**
   * A method to hide all circles.
   */
  private void hideCircles() {
    for (int i = 0; i < objects.size(); i++) {
      if (objects.get(i) instanceof Edge) {
        if (((Edge) objects.get(i)).getShapeCurve() instanceof Circle) {
          if (!removed.contains(objects.get(i))) {
            removed.add(objects.get(i));
          }
          objects.remove(i);
        }
      }
    }
    for (int i = 0; i < selected.size(); i++) {
      if (selected.get(i) instanceof Edge) {
        if (((Edge) selected.get(i)).getShapeCurve() instanceof Circle) {
          if (!removed.contains(selected.get(i))) {
            removed.add(selected.get(i));
          }
          selected.remove(i);
        }
      }
    }
  }

  /**
   * A method to show all circles.
   */
  private void showCircles() {
    for (int i = 0; i < removed.size(); i++) {
      if (removed.get(i) instanceof Edge) {
        if (((Edge) removed.get(i)).getShapeCurve() instanceof Circle) {
          if (controller.getSelectedEdgesList().contains(((Edge) removed.get(i)))) {
            if (!selected.contains(removed.get(i))) {
              selected.add(removed.get(i));
            }
          } else {
            if (!objects.contains(removed.get(i))) {
              objects.add(removed.get(i));
            }
          }
          removed.remove(i);
        }
      }
    }
  }

  /**
   * A method to hide all arcs.
   */
  private void hideArcs() {
    for (int i = 0; i < objects.size(); i++) {
      if (objects.get(i) instanceof Edge) {
        if (((Edge) objects.get(i)).getShapeCurve() instanceof Arc) {
          if (!removed.contains(objects.get(i))) {
            removed.add(objects.get(i));
          }
          objects.remove(i);
        }
      }
    }
    for (int i = 0; i < selected.size(); i++) {
      if (selected.get(i) instanceof Edge) {
        if (((Edge) selected.get(i)).getShapeCurve() instanceof Arc) {
          if (!removed.contains(selected.get(i))) {
            removed.add(selected.get(i));
          }
          selected.remove(i);
        }
      }
    }
  }

  /**
   * A method to show all arcs.
   */
  private void showArcs() {
    for (int i = 0; i < removed.size(); i++) {
      if (removed.get(i) instanceof Edge) {
        if (((Edge) removed.get(i)).getShapeCurve() instanceof Arc) {
          if (controller.getSelectedEdgesList().contains(((Edge) removed.get(i)))) {
            if (!selected.contains(removed.get(i))) {
              selected.add(removed.get(i));
            }
          } else {
            if (!objects.contains(removed.get(i))) {
              objects.add(removed.get(i));
            }
          }
          removed.remove(i);
        }
      }
    }
  }

  /**
   * A method to hide all quadratic curves.
   */
  private void hideQuads() {
    for (int i = 0; i < objects.size(); i++) {
      if (objects.get(i) instanceof Edge) {
        if (((Edge) objects.get(i)).getShapeCurve() instanceof QuadraticCurve) {
          if (!removed.contains(objects.get(i))) {
            removed.add(objects.get(i));
          }
          objects.remove(i);
        }
      }
    }
    for (int i = 0; i < selected.size(); i++) {
      if (selected.get(i) instanceof Edge) {
        if (((Edge) selected.get(i)).getShapeCurve() instanceof QuadraticCurve) {
          if (!removed.contains(selected.get(i))) {
            removed.add(selected.get(i));
          }
          selected.remove(i);
        }
      }
    }
  }

  /**
   * A method to show all quadratic curves.
   */
  private void showQuads() {
    for (int i = 0; i < removed.size(); i++) {
      if (removed.get(i) instanceof Edge) {
        if (((Edge) removed.get(i)).getShapeCurve() instanceof QuadraticCurve) {
          if (controller.getSelectedEdgesList().contains(((Edge) removed.get(i)))) {
            if (!selected.contains(removed.get(i))) {
              selected.add(removed.get(i));
            }
          } else {
            if (!objects.contains(removed.get(i))) {
              objects.add(removed.get(i));
            }
          }
          removed.remove(i);
        }
      }
    }
  }

  /**
   * A method to hide all cubic curves.
   */
  private void hideCubics() {
    for (int i = 0; i < objects.size(); i++) {
      if (objects.get(i) instanceof Edge) {
        if (((Edge) objects.get(i)).getShapeCurve() instanceof CubicCurve) {
          if (!removed.contains(objects.get(i))) {
            removed.add(objects.get(i));
          }
          objects.remove(i);
        }
      }
    }
    for (int i = 0; i < selected.size(); i++) {
      if (selected.get(i) instanceof Edge) {
        if (((Edge) selected.get(i)).getShapeCurve() instanceof CubicCurve) {
          if (!removed.contains(selected.get(i))) {
            removed.add(selected.get(i));
          }
          selected.remove(i);
        }
      }
    }
  }

  /**
   * A method to show all quadratic curves.
   */
  private void showCubics() {
    for (int i = 0; i < removed.size(); i++) {
      if (removed.get(i) instanceof Edge) {
        if (((Edge) removed.get(i)).getShapeCurve() instanceof CubicCurve) {
          if (controller.getSelectedEdgesList().contains(((Edge) removed.get(i)))) {
            if (!selected.contains(removed.get(i))) {
              selected.add(removed.get(i));
            }
          } else {
            if (!objects.contains(removed.get(i))) {
              objects.add(removed.get(i));
            }
          }
          removed.remove(i);
        }
      }
    }
  }

  /**
   * A method to hide all faces without holes.
   */
  private void hideFCompletes() {
    for (int i = 0; i < objects.size(); i++) {
      if (objects.get(i) instanceof Face) {
        if (((Face) objects.get(i)).getLoopList().size() == 1) {
          if (!removed.contains(objects.get(i))) {
            removed.add(objects.get(i));
          }
          objects.remove(i);
        }
      }
    }
    for (int i = 0; i < selected.size(); i++) {
      if (selected.get(i) instanceof Face) {
        if (((Face) selected.get(i)).getLoopList().size() == 1) {
          if (!removed.contains(selected.get(i))) {
            removed.add(selected.get(i));
          }
          selected.remove(i);
        }
      }
    }
  }

  /**
   * A method to show all faces without holes.
   */
  private void showFCompletes() {
    for (int i = 0; i < removed.size(); i++) {
      if (removed.get(i) instanceof Face) {
        if (((Face) removed.get(i)).getLoopList().size() == 1) {
          if (controller.getSelectedFacesList().contains(((Face) removed.get(i)))) {
            if (!selected.contains(removed.get(i))) {
              selected.add(removed.get(i));
            }
          } else {
            if (!objects.contains(removed.get(i))) {
              objects.add(removed.get(i));
            }
          }
          removed.remove(i);
        }
      }
    }
  }

  /**
   * A method to hide all faces with holes.
   */
  private void hideFWithHoles() {
    for (int i = 0; i < objects.size(); i++) {
      if (objects.get(i) instanceof Face) {
        if (((Face) objects.get(i)).getLoopList().size() != 1) {
          if (!removed.contains(objects.get(i))) {
            removed.add(objects.get(i));
          }
          objects.remove(i);
        }
      }
    }
    for (int i = 0; i < selected.size(); i++) {
      if (selected.get(i) instanceof Face) {
        if (((Face) selected.get(i)).getLoopList().size() != 1) {
          if (!removed.contains(selected.get(i))) {
            removed.add(selected.get(i));
          }
          selected.remove(i);
        }
      }
    }
  }

  /**
   * A method to show all faces with holes.
   */
  private void showFWithHoles() {
    for (int i = 0; i < removed.size(); i++) {
      if (removed.get(i) instanceof Face) {
        if (((Face) removed.get(i)).getLoopList().size() != 1) {
          if (controller.getSelectedFacesList().contains(((Face) removed.get(i)))) {
            if (!selected.contains(removed.get(i))) {
              selected.add(removed.get(i));
            }
          } else {
            if (!objects.contains(removed.get(i))) {
              objects.add(removed.get(i));
            }
          }
          removed.remove(i);
        }
      }
    }
  }

} // end
