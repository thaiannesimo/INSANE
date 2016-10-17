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
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;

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
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

/**
 * A dialog to list information about the faces. <br>
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 19 nov 2008
 */
public class FaceInfoDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  // field
  private DecimalField fieldFaceID;

  // label
  private JLabel labelFaceID;

  // buttons
  private JButton getInfoButton;
  private JButton clearButton;
  private JButton closeButton;

  // panels
  private JPanel panel;
  private JPanel panelVertices;
  private JPanel panelEdges;

  // lists
  private JList<String> vList;
  private JList<String> eList;

  // scroll panes
  private JScrollPane verticesScrollPane;
  private JScrollPane edgesScrollPane;

  private Face face = new Face();
  private String[] verticesLabelList;
  private String[] edgesLabelList;
  private LinkedList<Vertex> verticesList = new LinkedList<Vertex>();
  private LinkedList<Edge> edgesList = new LinkedList<Edge>();

  private InternalInterface intFrame;
  private HalfEdgeDataStructure dataStructure;
  private ResourceBundle bundle;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public FaceInfoDialog(InternalInterface parent, boolean modal) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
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

    Dimension dim = new Dimension(337, 180);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgFITitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // main panel
    panel = new JPanel();
    panel.setLayout(null);
    panel.setBorder(BorderFactory.createTitledBorder(null, "Face", TitledBorder.DEFAULT_JUSTIFICATION,
        TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panel.setBounds(5, 5, 118, 145);
    getContentPane().add(panel);

    // label
    labelFaceID = new JLabel();
    labelFaceID.setText("       ID");
    labelFaceID.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(labelFaceID);
    labelFaceID.setBounds(12, 15, 55, 25);

    // field
    fieldFaceID = new DecimalField();
    fieldFaceID.setText("0");
    fieldFaceID.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(fieldFaceID);
    fieldFaceID.setBounds(65, 15, 44, 25);

    // get info button
    getInfoButton = new JButton();
    getInfoButton.setText(bundle.getString("dlgFIGetInfo"));
    getInfoButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(getInfoButton);
    getInfoButton.setBounds(10, 50, 98, 25);
    getInfoButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        face = null;
        int faceIDNum = (int) (Double.parseDouble(fieldFaceID.getText()));
        String faceID = (String) (faceIDNum + "");

        for (int i = 0; i < dataStructure.getFacesList().size(); i++) {
          if ((dataStructure.getFacesList().get(i).getId().trim()).equals(faceID.trim())) {
            face = dataStructure.getFacesList().get(i);
          }
        }

        if (face != null) {
          verticesList = dataStructure.getVertices(dataStructure.getFace(face.getId()));
          for (int j = 0; j < face.getLoopList().size(); j++) {
            edgesList.addAll(dataStructure.getEdgesFromLoop(face.getLoopList().get(j)));
          }
          updateLists();
          repaintAll();
        } else {
          verticesList.clear();
          edgesList.clear();
          updateLists();
          repaintAll();
        }

        clearButton.setEnabled(true);
        getInfoButton.setEnabled(false);
        fieldFaceID.setEnabled(false);
      }
    });

    // clear button
    clearButton = new JButton();
    clearButton.setText(bundle.getString("dlgDReClear"));
    clearButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(clearButton);
    clearButton.setBounds(10, 80, 98, 25);
    clearButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        face = null;
        fieldFaceID.setEnabled(true);
        fieldFaceID.setText("0");
        fieldFaceID.repaint();
        verticesList.clear();
        edgesList.clear();
        updateLists();
        repaintAll();
        getInfoButton.setEnabled(true);
        clearButton.setEnabled(false);
      }
    });
    clearButton.setEnabled(false);

    // close button
    closeButton = new JButton();
    closeButton.setText(bundle.getString("dlgClose"));
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panel.add(closeButton);
    closeButton.setBounds(10, 110, 98, 25);
    closeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        verticesList.clear();
        edgesList.clear();
        close();
      }
    });

    // vertices panel
    panelVertices = new JPanel();
    panelVertices.setLayout(new GridLayout());
    panelVertices.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgFIVertices"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertices.setBounds(123, 5, 100, 145);
    getContentPane().add(panelVertices);

    // edges panel
    panelEdges = new JPanel();
    panelEdges.setLayout(new GridLayout());
    panelEdges.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgFIEdges"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelEdges.setBounds(223, 5, 100, 145);
    getContentPane().add(panelEdges);

    // lists
    updateLists();
    verticesScrollPane = new JScrollPane();
    panelVertices.add(verticesScrollPane);
    edgesScrollPane = new JScrollPane();
    panelEdges.add(edgesScrollPane);
    repaintAll();

  } // end of initComponents

  /**
   * The method disposes this dialog.
   */
  private void close() {
    this.dispose();
  }

  /**
   * This method updates the vertices and edges lists.
   */
  public void updateLists() {
    // vertices list
    int sizeV = verticesList.size();
    if (sizeV != 0) {
      verticesLabelList = new String[sizeV];
      for (int i = 0; i < sizeV; i++) {
        verticesLabelList[i] = verticesList.get(i).getId();
      }
    } else {
      verticesLabelList = new String[1];
      verticesLabelList[0] = bundle.getString("dlgNull");
    }

    vList = new JList<String>(verticesLabelList);
    vList.setBackground(new Color(0, 0, 0));
    vList.setForeground(new Color(0, 255, 0));
    vList.setFont(new Font("Arial", Font.PLAIN, 11));

    // edges list
    int sizeE = edgesList.size();
    if (sizeE != 0) {
      edgesLabelList = new String[sizeE];
      for (int i = 0; i < sizeE; i++) {
        edgesLabelList[i] = edgesList.get(i).getId();
      }
    } else {
      edgesLabelList = new String[1];
      edgesLabelList[0] = bundle.getString("dlgNull");
    }

    eList = new JList<String>(edgesLabelList);
    eList.setBackground(new Color(0, 0, 0));
    eList.setForeground(new Color(0, 255, 0));
    eList.setFont(new Font("Arial", Font.PLAIN, 11));

  }

  /**
   * Repaints the lists, panels and scroll panes.
   */
  public void repaintAll() {
    vList.repaint();
    verticesScrollPane.setViewportView(vList);
    verticesScrollPane.repaint();
    panelVertices.repaint();

    eList.repaint();
    edgesScrollPane.setViewportView(eList);
    edgesScrollPane.repaint();
    panelEdges.repaint();

  }

  /** {@inheritDoc} */
  public void actionPerformed(ActionEvent e) {
  }

} // end
