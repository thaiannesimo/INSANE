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
  private JLabel labelVertexId;
  private JLabel labelEdgeId;
  private JLabel labelFaceId;

  // fields
  private DecimalField fieldVertexId;
  private DecimalField fieldEdgeId;
  private DecimalField fieldFaceId;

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
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJogl",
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

    // vertex Id label
    labelVertexId = new JLabel();
    labelVertexId.setText(bundle.getString("dlgVertexId"));
    labelVertexId.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(labelVertexId);
    labelVertexId.setBounds(10, 15, 120, 25);

    // vertex Id field
    fieldVertexId = new DecimalField();
    fieldVertexId.setText("0");
    fieldVertexId.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(fieldVertexId);
    fieldVertexId.setBounds(70, 15, 40, 25);

    // remove vertex button
    removeVertexButton = new JButton();
    removeVertexButton.setText(bundle.getString("dlgRORemove"));
    removeVertexButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(removeVertexButton);
    removeVertexButton.setBounds(10, 45, 100, 25);
    removeVertexButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        vertex = null;

        int vertexIdNum = (int) (Double.parseDouble(fieldVertexId.getText()));
        String vertexId = (String) (vertexIdNum + "");

        for (int i = 0; i < dataStructure.getVerticesList().size(); i++) {
          if ((dataStructure.getVerticesList().get(i).getId().trim()).equals(vertexId.trim())) {
            vertex = dataStructure.getVerticesList().get(i);
          }
        }

        if (vertex != null) {
          RemoveVertex opKv = new RemoveVertex(dataStructure);
          opKv.removeVertex(vertex.getId());

          da.recompose();
          da.display();
        }

        fieldVertexId.setText("0");
        fieldVertexId.repaint();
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

    // edge Id label
    labelEdgeId = new JLabel();
    labelEdgeId.setText(bundle.getString("dlgEdgeId"));
    labelEdgeId.setFont(new Font("Arial", Font.PLAIN, 11));
    panelEdge.add(labelEdgeId);
    labelEdgeId.setBounds(10, 15, 120, 25);

    // edge Id field
    fieldEdgeId = new DecimalField();
    fieldEdgeId.setText("0");
    fieldEdgeId.setFont(new Font("Arial", Font.PLAIN, 11));
    panelEdge.add(fieldEdgeId);
    fieldEdgeId.setBounds(70, 15, 40, 25);

    // remove edge button
    removeEdgeButton = new JButton();
    removeEdgeButton.setText(bundle.getString("dlgRORemove"));
    removeEdgeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panelEdge.add(removeEdgeButton);
    removeEdgeButton.setBounds(10, 45, 100, 25);
    removeEdgeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        edge = null;

        int edgeIdNum = (int) (Double.parseDouble(fieldEdgeId.getText()));
        String edgeId = (String) (edgeIdNum + "");

        for (int i = 0; i < dataStructure.getEdgesList().size(); i++) {
          if ((dataStructure.getEdgesList().get(i).getId().trim()).equals(edgeId.trim())) {
            edge = dataStructure.getEdgesList().get(i);
          }
        }

        if (edge != null) {
          RemoveEdge opKe = new RemoveEdge(dataStructure);
          opKe.removeEdge(edge.getId());

          da.recompose();
          da.display();
        }

        fieldEdgeId.setText("0");
        fieldEdgeId.repaint();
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

    // face Id label
    labelFaceId = new JLabel();
    labelFaceId.setText(bundle.getString("dlgFaceId"));
    labelFaceId.setFont(new Font("Arial", Font.PLAIN, 11));
    panelFace.add(labelFaceId);
    labelFaceId.setBounds(10, 15, 120, 25);

    // face Id field
    fieldFaceId = new DecimalField();
    fieldFaceId.setText("0");
    fieldFaceId.setFont(new Font("Arial", Font.PLAIN, 11));
    panelFace.add(fieldFaceId);
    fieldFaceId.setBounds(70, 15, 40, 25);

    // remove face button
    removeFaceButton = new JButton();
    removeFaceButton.setText(bundle.getString("dlgRORemove"));
    removeFaceButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panelFace.add(removeFaceButton);
    removeFaceButton.setBounds(10, 45, 100, 25);
    removeFaceButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        face = null;

        int faceIdNum = (int) (Double.parseDouble(fieldFaceId.getText()));
        String faceId = (String) (faceIdNum + "");

        for (int i = 0; i < dataStructure.getFacesList().size(); i++) {
          if ((dataStructure.getFacesList().get(i).getId().trim()).equals(faceId.trim())) {
            face = dataStructure.getFacesList().get(i);
          }
        }

        if (face != null) {
          RemoveFace opKf = new RemoveFace(dataStructure);
          opKf.removeFace(face.getId());

          da.recompose();
          da.display();
        }

        fieldFaceId.setText("0");
        fieldFaceId.repaint();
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
            RemoveFace opKf = new RemoveFace(dataStructure);
            opKf.removeFace(face.getId());
          }
        }

        while (dataStructure.getEdgesList().size() != 0) {
          for (int i = 0; i < dataStructure.getEdgesList().size(); i++) {
            edge = dataStructure.getEdgesList().get(i);
            RemoveEdge opKe = new RemoveEdge(dataStructure);
            opKe.removeEdgeOnly(edge.getId());
          }
        }

        while (dataStructure.getVerticesList().size() != 0) {
          for (int i = 0; i < dataStructure.getVerticesList().size(); i++) {
            vertex = dataStructure.getVerticesList().get(i);
            RemoveVertex opKv = new RemoveVertex(dataStructure);
            opKv.removeVertexOnly(vertex.getId());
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

  }
  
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

    // vertex Id label
    labelVertexId = new JLabel();
    labelVertexId.setText(bundle.getString("dlgVertexId"));
    labelVertexId.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(labelVertexId);
    labelVertexId.setBounds(10, 15, 120, 25);

    // vertex Id field
    fieldVertexId = new DecimalField();
    fieldVertexId.setText("0");
    fieldVertexId.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(fieldVertexId);
    fieldVertexId.setBounds(90, 15, 30, 25);

    // remove vertex button
    removeVertexButton = new JButton();
    removeVertexButton.setText(bundle.getString("dlgRORemove"));
    removeVertexButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(removeVertexButton);
    removeVertexButton.setBounds(10, 45, 110, 25);
    removeVertexButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        String vId = null;
        IPoint3d aux = null;
        try {
          vId = fieldVertexId.getText().trim();
          aux = dataStructure.getVertex(vId).getCoords();
        } catch (NumberFormatException nfe) {
          vId = null;
          aux = null;
        } catch (NullPointerException npe) {
          vId = null;
          aux = null;
        }

        if (aux != null) {
          RemoveVertex opKv = new RemoveVertex(dataStructure);
          opKv.removeVertex(vId);

          da.recompose();
          da.display();

          fieldVertexId.setText("0");
          fieldVertexId.repaint();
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

    // edge Id label
    labelEdgeId = new JLabel();
    labelEdgeId.setText(bundle.getString("dlgEdgeId"));
    labelEdgeId.setFont(new Font("Arial", Font.PLAIN, 11));
    panelEdge.add(labelEdgeId);
    labelEdgeId.setBounds(10, 15, 120, 25);

    // edge Id field
    fieldEdgeId = new DecimalField();
    fieldEdgeId.setText("0");
    fieldEdgeId.setFont(new Font("Arial", Font.PLAIN, 11));
    panelEdge.add(fieldEdgeId);
    fieldEdgeId.setBounds(90, 15, 30, 25);

    // remove edge button
    removeEdgeButton = new JButton();
    removeEdgeButton.setText(bundle.getString("dlgRORemove"));
    removeEdgeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panelEdge.add(removeEdgeButton);
    removeEdgeButton.setBounds(10, 45, 110, 25);
    removeEdgeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        String eId = null;
        IPoint3d aux = null;
        try {
          eId = fieldEdgeId.getText().trim();
          aux = dataStructure.getEdge(eId).getVEnd().getCoords();
          aux = dataStructure.getEdge(eId).getVStart().getCoords();
        } catch (NumberFormatException nfe) {
          eId = null;
          aux = null;
        } catch (NullPointerException npe) {
          eId = null;
          aux = null;
        }

        if (aux != null) {
          RemoveEdge opKe = new RemoveEdge(dataStructure);
          opKe.removeEdge(eId);

          da.recompose();
          da.display();

          fieldEdgeId.setText("0");
          fieldEdgeId.repaint();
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
            RemoveFace opKf = new RemoveFace(dataStructure);
            opKf.removeFace(face.getId());
          }
        }

        while (dataStructure.getEdgesList().size() != 0) {
          for (int i = 0; i < dataStructure.getEdgesList().size(); i++) {
            edge = dataStructure.getEdgesList().get(i);
            RemoveEdge opKe = new RemoveEdge(dataStructure);
            opKe.removeEdgeOnly(edge.getId());
          }
        }

        while (dataStructure.getVerticesList().size() != 0) {
          for (int i = 0; i < dataStructure.getVerticesList().size(); i++) {
            vertex = dataStructure.getVerticesList().get(i);
            RemoveVertex opKv = new RemoveVertex(dataStructure);
            opKv.removeVertexOnly(vertex.getId());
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

}