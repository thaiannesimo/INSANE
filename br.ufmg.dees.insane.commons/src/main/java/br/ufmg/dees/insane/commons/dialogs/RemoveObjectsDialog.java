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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.RemoveEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.RemoveFace;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.RemoveVertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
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
 * A dialog to remove vertices, edges, and faces. <br>
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 05 nov 2008
 */
public class RemoveObjectsDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  // labels
  private JLabel labelVertexID;
  private JLabel labelEdgeID;
  private JLabel labelFaceID;

  // fields
  private DecimalField fieldVertexID;
  private DecimalField fieldEdgeID;
  private DecimalField fieldFaceID;

  // buttons
  private JButton removeVertexButton;
  private JButton removeEdgeButton;
  private JButton removeFaceButton;
  private JButton removeAllButton;
  private JButton closeButton;

  // panels
  private JPanel panelVertex;
  private JPanel panelEdge;
  private JPanel panelFace;

  private Vertex vertex;
  private Edge edge;
  private Face face;

  private InternalInterface intFrame;
  private HalfEdgeDataStructure dataStructure;
  private DrawingArea da;
  private ResourceBundle bundle;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   * @param hasFaces a boolean indicating whether the model has faces or not
   */
  public RemoveObjectsDialog(InternalInterface parent, boolean modal, boolean hasFaces) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    this.da = (DrawingArea) ((IView) (IView) parent.getView()).getDrawingArea();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJOGL",
        intFrame.getOwner().getLocale());
    if (hasFaces) {
      initComponents1();
    } else {
      initComponents2();
    }
  }

  // ****************************************************************************

  /**
   * Initializes the components of the dialog if the model has faces.
   * 
   */
  public void initComponents1() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(399, 165);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgROTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // vertex panel
    panelVertex = new JPanel();
    panelVertex.setLayout(null);
    panelVertex.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgROVertex"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertex.setBounds(5, 5, 123, 80);
    getContentPane().add(panelVertex);

    // vertex ID label
    labelVertexID = new JLabel();
    labelVertexID.setText(bundle.getString("dlgVertexID"));
    labelVertexID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(labelVertexID);
    labelVertexID.setBounds(10, 15, 120, 25);

    // vertex ID field
    fieldVertexID = new DecimalField();
    fieldVertexID.setText("0");
    fieldVertexID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(fieldVertexID);
    fieldVertexID.setBounds(70, 15, 40, 25);

    // remove vertex button
    removeVertexButton = new JButton();
    removeVertexButton.setText(bundle.getString("dlgRORemove"));
    removeVertexButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(removeVertexButton);
    removeVertexButton.setBounds(10, 45, 100, 25);
    removeVertexButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        vertex = null;

        int vertexIDNum = (int) (Double.parseDouble(fieldVertexID.getText()));
        String vertexID = (String) (vertexIDNum + "");

        for (int i = 0; i < dataStructure.getVerticesList().size(); i++) {
          if ((dataStructure.getVerticesList().get(i).getId().trim()).equals(vertexID.trim())) {
            vertex = dataStructure.getVerticesList().get(i);
          }
        }

        if (vertex != null) {
          RemoveVertex opKV = new RemoveVertex(dataStructure);
          opKV.removeVertex(vertex.getId());

          da.recompose();
          da.display();
        }

        fieldVertexID.setText("0");
        fieldVertexID.repaint();
        panelVertex.repaint();
      }
    });

    // edge panel
    panelEdge = new JPanel();
    panelEdge.setLayout(null);
    panelEdge.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgROEdge"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelEdge.setBounds(133, 5, 123, 80);
    getContentPane().add(panelEdge);

    // edge ID label
    labelEdgeID = new JLabel();
    labelEdgeID.setText(bundle.getString("dlgEdgeID"));
    labelEdgeID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelEdge.add(labelEdgeID);
    labelEdgeID.setBounds(10, 15, 120, 25);

    // edge ID field
    fieldEdgeID = new DecimalField();
    fieldEdgeID.setText("0");
    fieldEdgeID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelEdge.add(fieldEdgeID);
    fieldEdgeID.setBounds(70, 15, 40, 25);

    // remove edge button
    removeEdgeButton = new JButton();
    removeEdgeButton.setText(bundle.getString("dlgRORemove"));
    removeEdgeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panelEdge.add(removeEdgeButton);
    removeEdgeButton.setBounds(10, 45, 100, 25);
    removeEdgeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        edge = null;

        int edgeIDNum = (int) (Double.parseDouble(fieldEdgeID.getText()));
        String edgeID = (String) (edgeIDNum + "");

        for (int i = 0; i < dataStructure.getEdgesList().size(); i++) {
          if ((dataStructure.getEdgesList().get(i).getId().trim()).equals(edgeID.trim())) {
            edge = dataStructure.getEdgesList().get(i);
          }
        }

        if (edge != null) {
          RemoveEdge opKE = new RemoveEdge(dataStructure);
          opKE.removeEdge(edge.getId());

          da.recompose();
          da.display();
        }

        fieldEdgeID.setText("0");
        fieldEdgeID.repaint();
        panelEdge.repaint();
      }
    });

    // face panel
    panelFace = new JPanel();
    panelFace.setLayout(null);
    panelFace.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgROFace"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelFace.setBounds(263, 5, 123, 80);
    getContentPane().add(panelFace);

    // face ID label
    labelFaceID = new JLabel();
    labelFaceID.setText(bundle.getString("dlgFaceID"));
    labelFaceID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelFace.add(labelFaceID);
    labelFaceID.setBounds(10, 15, 120, 25);

    // face ID field
    fieldFaceID = new DecimalField();
    fieldFaceID.setText("0");
    fieldFaceID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelFace.add(fieldFaceID);
    fieldFaceID.setBounds(70, 15, 40, 25);

    // remove face button
    removeFaceButton = new JButton();
    removeFaceButton.setText(bundle.getString("dlgRORemove"));
    removeFaceButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panelFace.add(removeFaceButton);
    removeFaceButton.setBounds(10, 45, 100, 25);
    removeFaceButton.addActionListener(new ActionListener() {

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
          RemoveFace opKF = new RemoveFace(dataStructure);
          opKF.removeFace(face.getId());

          da.recompose();
          da.display();
        }

        fieldFaceID.setText("0");
        fieldFaceID.repaint();
        panelFace.repaint();
      }
    });

    // remove all button
    removeAllButton = new JButton();
    removeAllButton.setText(bundle.getString("dlgRORemoveAll"));
    removeAllButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(removeAllButton);
    removeAllButton.setBounds(10, 100, 150, 25);
    removeAllButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {

        while (dataStructure.getFacesList().size() != 0) {
          for (int i = 0; i < dataStructure.getFacesList().size(); i++) {
            face = dataStructure.getFacesList().get(i);
            RemoveFace opKF = new RemoveFace(dataStructure);
            opKF.removeFace(face.getId());
          }
        }

        while (dataStructure.getEdgesList().size() != 0) {
          for (int i = 0; i < dataStructure.getEdgesList().size(); i++) {
            edge = dataStructure.getEdgesList().get(i);
            RemoveEdge opKE = new RemoveEdge(dataStructure);
            opKE.removeEdgeOnly(edge.getId());
          }
        }

        while (dataStructure.getVerticesList().size() != 0) {
          for (int i = 0; i < dataStructure.getVerticesList().size(); i++) {
            vertex = dataStructure.getVerticesList().get(i);
            RemoveVertex opKV = new RemoveVertex(dataStructure);
            opKV.removeVertexOnly(vertex.getId());
          }
        }

        da.recompose();
        da.display();
      }
    });

    // close button
    closeButton = new JButton();
    closeButton.setText(bundle.getString("dlgClose"));
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(closeButton);
    closeButton.setBounds(299, 100, 80, 25);
    closeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        close();
      }
    });

  } // end of initComponents1

  // ****************************************************************************

  /**
   * Initializes the components of the dialog if the model has faces.
   * 
   */
  public void initComponents2() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(284, 158);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgROTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // vertex panel
    panelVertex = new JPanel();
    panelVertex.setLayout(null);
    panelVertex.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgROVertex"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertex.setBounds(5, 5, 133, 80);
    getContentPane().add(panelVertex);

    // vertex ID label
    labelVertexID = new JLabel();
    labelVertexID.setText(bundle.getString("dlgVertexID"));
    labelVertexID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(labelVertexID);
    labelVertexID.setBounds(10, 15, 120, 25);

    // vertex ID field
    fieldVertexID = new DecimalField();
    fieldVertexID.setText("0");
    fieldVertexID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(fieldVertexID);
    fieldVertexID.setBounds(90, 15, 30, 25);

    // remove vertex button
    removeVertexButton = new JButton();
    removeVertexButton.setText(bundle.getString("dlgRORemove"));
    removeVertexButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(removeVertexButton);
    removeVertexButton.setBounds(10, 45, 110, 25);
    removeVertexButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        String vID = null;
        IPoint3d aux = null;
        try {
          vID = fieldVertexID.getText().trim();
          aux = dataStructure.getVertex(vID).getCoords();
        } catch (NumberFormatException nfe) {
          vID = null;
          aux = null;
        } catch (NullPointerException npe) {
          vID = null;
          aux = null;
        }

        if (aux != null) {
          RemoveVertex opKV = new RemoveVertex(dataStructure);
          opKV.removeVertex(vID);

          da.recompose();
          da.display();

          fieldVertexID.setText("0");
          fieldVertexID.repaint();
          panelVertex.repaint();
        } else {
          JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgROError1"), bundle.getString("dlgROError"), 2);
        }
      }
    });

    // edge panel
    panelEdge = new JPanel();
    panelEdge.setLayout(null);
    panelEdge.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgROEdge"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelEdge.setBounds(143, 5, 133, 80);
    getContentPane().add(panelEdge);

    // edge ID label
    labelEdgeID = new JLabel();
    labelEdgeID.setText(bundle.getString("dlgEdgeID"));
    labelEdgeID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelEdge.add(labelEdgeID);
    labelEdgeID.setBounds(10, 15, 120, 25);

    // edge ID field
    fieldEdgeID = new DecimalField();
    fieldEdgeID.setText("0");
    fieldEdgeID.setFont(new Font("Arial", Font.PLAIN, 11));
    panelEdge.add(fieldEdgeID);
    fieldEdgeID.setBounds(90, 15, 30, 25);

    // remove edge button
    removeEdgeButton = new JButton();
    removeEdgeButton.setText(bundle.getString("dlgRORemove"));
    removeEdgeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panelEdge.add(removeEdgeButton);
    removeEdgeButton.setBounds(10, 45, 110, 25);
    removeEdgeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        String eID = null;
        IPoint3d aux = null;
        try {
          eID = fieldEdgeID.getText().trim();
          aux = dataStructure.getEdge(eID).getVEnd().getCoords();
          aux = dataStructure.getEdge(eID).getVStart().getCoords();
        } catch (NumberFormatException nfe) {
          eID = null;
          aux = null;
        } catch (NullPointerException npe) {
          eID = null;
          aux = null;
        }

        if (aux != null) {
          RemoveEdge opKE = new RemoveEdge(dataStructure);
          opKE.removeEdge(eID);

          da.recompose();
          da.display();

          fieldEdgeID.setText("0");
          fieldEdgeID.repaint();
          panelEdge.repaint();
        } else {
          JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgROError1"), bundle.getString("dlgROError"), 2);
        }
      }
    });

    // remove all button
    removeAllButton = new JButton();
    removeAllButton.setText(bundle.getString("dlgRORemoveAll"));
    removeAllButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(removeAllButton);
    removeAllButton.setBounds(10, 95, 150, 25);
    removeAllButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {

        while (dataStructure.getFacesList().size() != 0) {
          for (int i = 0; i < dataStructure.getFacesList().size(); i++) {
            face = dataStructure.getFacesList().get(i);
            RemoveFace opKF = new RemoveFace(dataStructure);
            opKF.removeFace(face.getId());
          }
        }

        while (dataStructure.getEdgesList().size() != 0) {
          for (int i = 0; i < dataStructure.getEdgesList().size(); i++) {
            edge = dataStructure.getEdgesList().get(i);
            RemoveEdge opKE = new RemoveEdge(dataStructure);
            opKE.removeEdgeOnly(edge.getId());
          }
        }

        while (dataStructure.getVerticesList().size() != 0) {
          for (int i = 0; i < dataStructure.getVerticesList().size(); i++) {
            vertex = dataStructure.getVerticesList().get(i);
            RemoveVertex opKV = new RemoveVertex(dataStructure);
            opKV.removeVertexOnly(vertex.getId());
          }
        }

        da.recompose();
        da.display();
      }
    });

    // close button
    closeButton = new JButton();
    closeButton.setText(bundle.getString("dlgClose"));
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(closeButton);
    closeButton.setBounds(185, 95, 80, 25);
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
    // TODO Auto-generated method stub

  }

} // end
