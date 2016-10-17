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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.RemoveHoleCreateFace;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

/**
 * A dialog to remove holes from faces.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 06 mai 2009
 */
public class RemoveHoleDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  // buttons
  private JButton getInfoFButton;
  private JButton getInfoHButton;
  private JButton removeHoleButton;
  private JButton closeButton;

  // panels
  private JPanel panelFaces;
  private JPanel panelHoles;
  private JPanel panelVertices;

  // lists
  private JList<String> fList;
  private JList<String> hList;
  private JList<String> vList;

  // scroll panes
  private JScrollPane facesScrollPane;
  private JScrollPane holesScrollPane;
  private JScrollPane verticesScrollPane;

  private Face face;
  private Loop loop;
  private String[] facesLabelList;
  private String[] holesLabelList;
  private String[] verticesLabelList;
  private LinkedList<Face> facesList = new LinkedList<Face>();
  private LinkedList<Loop> holesList = new LinkedList<Loop>();
  private LinkedList<Vertex> verticesList = new LinkedList<Vertex>();
  private boolean vertexID = false;
  private boolean faceID = false;

  private InternalInterface intFrame;
  private HalfEdgeDataStructure dataStructure;
  private ResourceBundle bundle;
  private Controller controller;
  private DrawingArea da;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public RemoveHoleDialog(InternalInterface parent, boolean modal) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    this.controller = (Controller) ((IView) parent.getView()).getController();
    this.da = ((IView) parent.getView()).getDrawingArea();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJOGL",
        intFrame.getOwner().getLocale());
    facesList = dataStructure.getFacesList();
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

    Dimension dim = new Dimension(480, 320);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgRHTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    controller.deSelectAll();

    if (controller.getView().getViewState().getVertexVisualizable().isLabelOn()) {
      vertexID = true;
    } else {
      controller.getView().getViewState().getVertexVisualizable().setLabelOn(true);
    }
    if (controller.getView().getViewState().getFaceVisualizable().isLabelOn()) {
      faceID = true;
    } else {
      controller.getView().getViewState().getFaceVisualizable().setLabelOn(true);
    }

    // panel faces
    panelFaces = new JPanel();
    panelFaces.setLayout(new GridLayout());
    panelFaces.setBorder(BorderFactory.createTitledBorder(null, "Faces", TitledBorder.DEFAULT_JUSTIFICATION,
        TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelFaces.setBounds(5, 5, 100, 200);
    getContentPane().add(panelFaces);

    // panel holes
    panelHoles = new JPanel();
    panelHoles.setLayout(new GridLayout());
    panelHoles.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgRHHoles"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelHoles.setBounds(185, 5, 100, 200);
    getContentPane().add(panelHoles);

    // panel vertices
    panelVertices = new JPanel();
    panelVertices.setLayout(new GridLayout());
    panelVertices.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgRHVertices"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertices.setBounds(365, 5, 100, 200);
    getContentPane().add(panelVertices);

    // lists
    updateLists();
    facesScrollPane = new JScrollPane();
    panelFaces.add(facesScrollPane);
    holesScrollPane = new JScrollPane();
    panelHoles.add(holesScrollPane);
    verticesScrollPane = new JScrollPane();
    panelVertices.add(verticesScrollPane);
    repaintAll();

    // buttons
    getInfoFButton = new JButton();
    getInfoHButton = new JButton();
    removeHoleButton = new JButton();
    closeButton = new JButton();

    // get face info button
    getInfoFButton.setText(">>");
    getInfoFButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(getInfoFButton);
    getInfoFButton.setBounds(120, 95, 50, 25);
    getInfoFButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        controller.deSelectAll();

        face = dataStructure.getFace(((String) fList.getSelectedValue()).split(" ")[1]);
        verticesList = new LinkedList<Vertex>();

        if (face != null) {
          holesList = face.getLoopList();
          controller.getSelectedFacesList().add(face);
        } else {
          holesList = new LinkedList<Loop>();
        }

        updateLists();
        repaintAll();
      }
    });

    // get hole info button
    getInfoHButton.setText(">>");
    getInfoHButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(getInfoHButton);
    getInfoHButton.setBounds(300, 95, 50, 25);
    getInfoHButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        controller.deSelectAll();

        String selectedValue = hList.getSelectedValue() + "";
        int index = (int) Double.parseDouble(((String) hList.getSelectedValue()).split(" ")[1]);
        loop = holesList.get(index);
        verticesList = new LinkedList<Vertex>();

        if (loop != null) {
          for (int i = 0; i < loop.getHalfEdgeList().size(); i++) {
            verticesList.add(loop.getHalfEdgeList().get(i).getVertex());
            controller.getSelectedEdgesList().add(loop.getHalfEdgeList().get(i).getEdge());
            controller.getSelectedVerticesList().add(loop.getHalfEdgeList().get(i).getVertex());
          }
        } else {
          controller.getSelectedFacesList().add(face);
        }

        removeHoleButton.setEnabled(true);
        updateLists();
        hList.setSelectedValue(selectedValue, true);
        repaintAll();
      }
    });

    // remove hole button
    removeHoleButton.setText(bundle.getString("dlgRHRemove"));
    removeHoleButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(removeHoleButton);
    removeHoleButton.setBounds(160, 220, 150, 25);
    removeHoleButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        RemoveHoleCreateFace opKHMF = new RemoveHoleCreateFace(dataStructure);
        opKHMF.removeHole(face, loop);
        updateLists();
        repaintAll();
        removeHoleButton.setEnabled(false);
      }
    });
    removeHoleButton.setEnabled(false);

    // close button
    closeButton.setText(bundle.getString("dlgClose"));
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(closeButton);
    closeButton.setBounds(195, 260, 80, 25);
    closeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        controller.deSelectAll();
        close();
      }
    });

  } // end of initComponents

  /**
   * The method disposes this dialog.
   */
  private void close() {
    if (!vertexID) {
      controller.getView().getViewState().getVertexVisualizable().setLabelOn(false);
    }

    if (!faceID) {
      controller.getView().getViewState().getFaceVisualizable().setLabelOn(false);
    }

    this.dispose();
  }

  /**
   * This method updates the faces, holes, and vertices lists.
   */
  public void updateLists() {
    // faces list
    int sizeF = facesList.size();
    if (sizeF != 0) {
      facesLabelList = new String[sizeF];
      for (int i = 0; i < sizeF; i++) {
        facesLabelList[i] = "Face " + facesList.get(i).getId();
      }
    } else {
      facesLabelList = new String[1];
      facesLabelList[0] = bundle.getString("dlgNull");
    }

    fList = new JList<String>(facesLabelList);
    fList.setBackground(new Color(0, 0, 0));
    fList.setForeground(new Color(0, 255, 0));
    fList.setFont(new Font("Arial", Font.PLAIN, 11));
    fList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

    // holes list
    int sizeH = holesList.size() - 1;
    if (sizeH > 0) {
      holesLabelList = new String[sizeH];
      for (int i = 0; i < sizeH; i++) {
        holesLabelList[i] = bundle.getString("dlgRHLabelH") + (i + 1);
      }
    } else {
      holesLabelList = new String[1];
      holesLabelList[0] = bundle.getString("dlgNull");
    }

    hList = new JList<String>(holesLabelList);
    hList.setBackground(new Color(0, 0, 0));
    hList.setForeground(new Color(0, 255, 0));
    hList.setFont(new Font("Arial", Font.PLAIN, 11));
    hList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

    // vertices list
    int sizeV = verticesList.size();
    if (sizeV != 0) {
      verticesLabelList = new String[sizeV];
      for (int i = 0; i < sizeV; i++) {
        verticesLabelList[i] = bundle.getString("dlgRHLabelV") + verticesList.get(i).getId();
      }
    } else {
      verticesLabelList = new String[1];
      verticesLabelList[0] = bundle.getString("dlgNull");
    }

    vList = new JList<String>(verticesLabelList);
    vList.setBackground(new Color(0, 0, 0));
    vList.setForeground(new Color(0, 255, 0));
    vList.setFont(new Font("Arial", Font.PLAIN, 11));
    vList.setEnabled(false);
  }

  /**
   * Repaints the lists, panels, scroll panes, and the drawing area.
   */
  public void repaintAll() {
    fList.repaint();
    facesScrollPane.setViewportView(fList);
    facesScrollPane.repaint();
    panelFaces.repaint();

    hList.repaint();
    holesScrollPane.setViewportView(hList);
    holesScrollPane.repaint();
    panelHoles.repaint();

    vList.repaint();
    verticesScrollPane.setViewportView(vList);
    verticesScrollPane.repaint();
    panelVertices.repaint();

    da.recompose();
    da.display();
  }

  /** {@inheritDoc} */
  public void actionPerformed(ActionEvent e) {
  }

} // end
