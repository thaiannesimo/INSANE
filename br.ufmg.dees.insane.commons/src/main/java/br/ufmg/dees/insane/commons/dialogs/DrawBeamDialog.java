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
 * A dialog to create beams.
 * 
 * @author Nassrrlh, Jale Peterson.
 * @since 26/12/2011
 */

public class DrawBeamDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  // labels
  private JLabel labelVCoordX;
  private JLabel labelVCoordY;
  private JLabel labelVCoordZ;
  private JLabel labelLength;
  private JLabel labelSubdivisions;
  private JLabel labelSpan;
  private JLabel warning;

  // fields
  private DecimalField fieldVCoordX;
  private DecimalField fieldVCoordY;
  private DecimalField fieldVCoordZ;
  private DecimalField fieldLength;
  private DecimalField fieldSubdivisions;
  private DecimalField fieldSpan;

  // buttons
  private JButton addButton;
  private JButton closeButton;

  // radio buttons
  private JRadioButton sameSpansRadioButton;
  private JRadioButton differentSpansRadioButton;

  // panels
  private JPanel panelVertex;
  private JPanel panelDetails;

  private InternalInterface intFrame;
  private HalfEdgeDataStructure dataStructure;
  private Controller controller;
  private DrawingArea da;
  private ViewState state;
  private ResourceBundle bundle;

  private IPoint3d vCoords;
  private Vertex v;
  private LinkedList<String> idList = new LinkedList<String>();
  private double x;
  private double y;
  private double z;
  private double l;
  private double span;
  private int sub;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public DrawBeamDialog(InternalInterface parent, boolean modal) {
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

    Dimension dim = new Dimension(465, 200);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgDBeamTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // panel vertex
    panelVertex = new JPanel();
    panelVertex.setLayout(null);
    panelVertex.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDBVertex"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertex.setBounds(5, 5, 150, 98);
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

    // panel details
    panelDetails = new JPanel();
    panelDetails.setLayout(null);
    panelDetails.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDBPanelDetails"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelDetails.setBounds(160, 5, 300, 115);
    getContentPane().add(panelDetails);

    // label length
    labelLength = new JLabel();
    labelLength.setText(bundle.getString("dlgDBLength"));
    labelLength.setFont(new Font("Arial", Font.PLAIN, 11));
    panelDetails.add(labelLength);
    labelLength.setBounds(10, 35, 80, 25);

    // field length
    fieldLength = new DecimalField();
    fieldLength.setText("0.0");
    fieldLength.setFont(new Font("Arial", Font.PLAIN, 11));
    panelDetails.add(fieldLength);
    fieldLength.setBounds(95, 35, 50, 25);

    // label sub
    labelSubdivisions = new JLabel();
    labelSubdivisions.setText(bundle.getString("dlgDBSub"));
    labelSubdivisions.setFont(new Font("Arial", Font.PLAIN, 11));
    panelDetails.add(labelSubdivisions);
    labelSubdivisions.setBounds(155, 35, 80, 25);

    // field sub
    fieldSubdivisions = new DecimalField();
    fieldSubdivisions.setText("1");
    fieldSubdivisions.setFont(new Font("Arial", Font.PLAIN, 11));
    panelDetails.add(fieldSubdivisions);
    fieldSubdivisions.setBounds(235, 35, 50, 25);

    // label span
    labelSpan = new JLabel();
    labelSpan.setText(bundle.getString("dlgDBSpan"));
    labelSpan.setFont(new Font("Arial", Font.PLAIN, 11));
    panelDetails.add(labelSpan);
    labelSpan.setBounds(10, 80, 80, 25);

    // field span
    fieldSpan = new DecimalField();
    fieldSpan.setText("0.0");
    fieldSpan.setFont(new Font("Arial", Font.PLAIN, 11));
    panelDetails.add(fieldSpan);
    fieldSpan.setBounds(95, 80, 50, 25);

    // sameSpans radio button
    sameSpansRadioButton = new JRadioButton();
    sameSpansRadioButton.setText(bundle.getString("dlgDBSameSpans"));
    sameSpansRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    sameSpansRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    sameSpansRadioButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (!differentSpansRadioButton.isSelected()) {
          labelSubdivisions.setEnabled(false);
          labelLength.setEnabled(false);
          labelSpan.setEnabled(true);
          fieldSubdivisions.setEnabled(false);
          fieldLength.setEnabled(false);
          fieldSpan.setEnabled(true);
          differentSpansRadioButton.setSelected(true);
          sameSpansRadioButton.setSelected(false);
        } else if (differentSpansRadioButton.isSelected()) {
          labelSubdivisions.setEnabled(true);
          labelLength.setEnabled(true);
          labelSpan.setEnabled(false);
          fieldSubdivisions.setEnabled(true);
          fieldLength.setEnabled(true);
          fieldSpan.setEnabled(false);
          differentSpansRadioButton.setSelected(false);
          sameSpansRadioButton.setSelected(true);
        }
      }
    });
    sameSpansRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelDetails.add(sameSpansRadioButton);
    sameSpansRadioButton.setBounds(5, 15, 200, 20);

    // differentSpans radio button
    differentSpansRadioButton = new JRadioButton();
    differentSpansRadioButton.setText(bundle.getString("dlgDBDifferentSpans"));
    differentSpansRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    differentSpansRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    differentSpansRadioButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (!sameSpansRadioButton.isSelected()) {
          labelSubdivisions.setEnabled(true);
          labelLength.setEnabled(true);
          labelSpan.setEnabled(false);
          fieldSubdivisions.setEnabled(true);
          fieldLength.setEnabled(true);
          fieldSpan.setEnabled(false);
          differentSpansRadioButton.setSelected(false);
          sameSpansRadioButton.setSelected(true);
        } else if (sameSpansRadioButton.isSelected()) {
          labelSubdivisions.setEnabled(false);
          labelLength.setEnabled(false);
          labelSpan.setEnabled(true);
          fieldSubdivisions.setEnabled(false);
          fieldLength.setEnabled(false);
          fieldSpan.setEnabled(true);
          differentSpansRadioButton.setSelected(true);
          sameSpansRadioButton.setSelected(false);
        }
      }
    });
    differentSpansRadioButton.setMargin(new Insets(0, 0, 0, 0));
    panelDetails.add(differentSpansRadioButton);
    differentSpansRadioButton.setBounds(5, 60, 200, 20);

    // add button
    addButton = new JButton();
    addButton.setText(bundle.getString("dlgDBAdd"));
    addButton.setFont(new Font("Arial", Font.PLAIN, 11));
    panelDetails.add(addButton);
    addButton.setBounds(170, 80, 110, 25);
    addButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {

        // Add the span
        if (sameSpansRadioButton.isSelected()) {
          if (state.isZLocked()) {
            z = state.getZ();
          }

          if (idList.size() == 0) {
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
          }

          try {
            l = Double.parseDouble(fieldLength.getText());
            sub = Integer.parseInt(fieldSubdivisions.getText());
          } catch (NumberFormatException nfe) {
            l = 0;
            sub = 0;
          }

          if ((vCoords != null) & (l > 0) & (sub > 0)) {
            if (idList.size() == 0) {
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
                dataStructure.getEdgesList().clear();
                dataStructure.getVerticesList().clear();
              } else {
                InitHEDS opMVFS = new InitHEDS(dataStructure);
                opMVFS.addVertex(vCoords);
              }

              if (dataStructure.verifyVertex(vCoords)) {
                ConstructVertex opMV = new ConstructVertex(dataStructure);
                opMV.addVertex(vCoords);
                v = dataStructure.getVerticesList().getLast();
              } else {
                v = dataStructure.getVertex(vCoords);
              }

              if (dataStructure.getFacesList().size() != 0) {
                if ((dataStructure.getFacesList().getFirst().getId()) == null) {
                  dataStructure.getFacesList().removeFirst();
                }
              }
            }

            create();
          } else {
            JOptionPane.showMessageDialog(intFrame,
                bundle.getString("dlgDBError1") + bundle.getString("dlgDBError2") + bundle.getString("dlgDBError3"),
                bundle.getString("dlgDBError"), 2);
          }

        } else {
          try {
            if (idList.size() == 0) {
              x = Double.parseDouble(fieldVCoordX.getText());
              y = Double.parseDouble(fieldVCoordY.getText());
              z = Double.parseDouble(fieldVCoordZ.getText());
              vCoords = new IPoint3d(x, y, z);
            }
            span = Double.parseDouble(fieldSpan.getText());
          } catch (NumberFormatException nfe) {
            span = 0;
          } catch (NullPointerException npe) {
            span = 0;
          }

          if ((vCoords == null) || (span <= 0)) {
            JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgDBError1") + bundle.getString("dlgDBError4"),
                bundle.getString("dlgDBError"), 2);
          } else {
            if (idList.size() == 0) {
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
                dataStructure.getEdgesList().clear();
                dataStructure.getVerticesList().clear();
              } else {
                InitHEDS opMVFS = new InitHEDS(dataStructure);
                opMVFS.addVertex(vCoords);
              }

              if (dataStructure.verifyVertex(vCoords)) {
                ConstructVertex opMV = new ConstructVertex(dataStructure);
                opMV.addVertex(vCoords);
                v = dataStructure.getVerticesList().getLast();
              } else {
                v = dataStructure.getVertex(vCoords);
              }

              if (dataStructure.getFacesList().size() != 0) {
                if ((dataStructure.getFacesList().getFirst().getId()) == null) {
                  dataStructure.getFacesList().removeFirst();
                }
              }
            } else {
              v = dataStructure.getVertex(idList.getLast());
            }

            addSpan();
          }
        }
      }
    });

    // close button
    closeButton = new JButton();
    closeButton.setText(bundle.getString("dlgClose"));
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(closeButton);
    closeButton.setBounds(180, 125, 100, 25);
    closeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        idList = new LinkedList<String>();
        close();
      }
    });

    // warnings
    warning = new JLabel();
    warning.setText(bundle.getString("dlgDBWMsg"));
    warning.setFont(new Font("Arial", Font.ITALIC, 9));
    getContentPane().add(warning);
    warning.setBounds(5, 150, 300, 25);

    // default
    labelSubdivisions.setEnabled(true);
    labelLength.setEnabled(true);
    labelSpan.setEnabled(false);
    fieldSubdivisions.setEnabled(true);
    fieldLength.setEnabled(true);
    fieldSpan.setEnabled(false);
    addButton.setEnabled(true);
    differentSpansRadioButton.setSelected(false);
    sameSpansRadioButton.setSelected(true);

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
   * This method creates a new span.
   */
  private void addSpan() {
    if ((v != null) & (span > 0)) {
      if (idList.size() == 0) {
        labelVCoordX.setEnabled(false);
        labelVCoordY.setEnabled(false);
        labelVCoordZ.setEnabled(false);
        fieldVCoordX.setEnabled(false);
        fieldVCoordY.setEnabled(false);
        fieldVCoordZ.setEnabled(false);

        idList.add(v.getId());

        ConstructVertex opMV = new ConstructVertex(dataStructure);
        ConstructEdge opME = new ConstructEdge(dataStructure);
        IPoint3d p2 = new IPoint3d(v.getCoords().getX() + span, v.getCoords().getY(), v.getCoords().getZ());
        opMV.addVertex(p2);
        opME.addEdge(v, dataStructure.getVerticesList().getLast());

        idList.add(dataStructure.getVerticesList().getLast().getId());

      } else {
        ConstructVertex opMV = new ConstructVertex(dataStructure);
        ConstructEdge opME = new ConstructEdge(dataStructure);
        Vertex v1 = dataStructure.getVertex(idList.getLast());
        IPoint3d p2 = new IPoint3d(v1.getCoords().getX() + span, v1.getCoords().getY(), v1.getCoords().getZ());
        opMV.addVertex(p2);
        opME.addEdge(v, dataStructure.getVerticesList().getLast());

        idList.add(dataStructure.getVerticesList().getLast().getId());
      }

      controller.setModel(dataStructure);
      da.recompose();
      da.display();

    }
  }

  /**
   * This method creates the new beam.
   */
  private void create() {
    if (idList.size() > 0) {
      v = dataStructure.getVertex(idList.getLast());
    } else {
      labelVCoordX.setEnabled(false);
      labelVCoordY.setEnabled(false);
      labelVCoordZ.setEnabled(false);
      fieldVCoordX.setEnabled(false);
      fieldVCoordY.setEnabled(false);
      fieldVCoordZ.setEnabled(false);

      idList.add(v.getId());
    }

    double dx = (l / sub);

    for (int j = 1; j <= sub; j++) {

      // Creates the vertices of the rectangles
      ConstructVertex opMV = new ConstructVertex(dataStructure);
      ConstructEdge opME = new ConstructEdge(dataStructure);
      IPoint3d p1, p2;
      Vertex a1, a2;

      p1 = new IPoint3d(v.getCoords().getX() + (dx) * (j - 1), v.getCoords().getY(), v.getCoords().getZ());
      p2 = new IPoint3d(p1.getX() + dx, y, z);

      a1 = dataStructure.getVertex(p1);

      opMV.addVertex(p2);
      a2 = dataStructure.getVerticesList().getLast();
      idList.add(a2.getId());

      // Create the edges of the rectangles
      opME.addEdge(a1, a2);
    }
    controller.setModel(dataStructure);
    da.recompose();
    da.display();
  }

} // end of this class
