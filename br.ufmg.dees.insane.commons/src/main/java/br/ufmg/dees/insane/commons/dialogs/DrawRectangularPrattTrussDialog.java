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
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

/**
 * A dialog to create rectangulars Pratt truss.
 * 
 * @author Nassrrlh, Jale Peterson.
 * @since 27/11/2011
 */

public class DrawRectangularPrattTrussDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  // labels
  private JLabel labelVCoordX;
  private JLabel labelVCoordY;
  private JLabel labelVCoordZ;
  private JLabel labelLength;
  private JLabel labelSub;
  private JLabel labelHeight;
  private JLabel warning;

  // fields
  private DecimalField fieldVCoordX;
  private DecimalField fieldVCoordY;
  private DecimalField fieldVCoordZ;
  private DecimalField fieldLength;
  private DecimalField fieldSub;
  private DecimalField fieldHeight;

  // buttons
  private JButton okButton;
  private JButton closeButton;

  // panels
  private JPanel panelVertex;
  private JPanel panelDetails;

  private InternalInterface intFrame;
  private HalfEdgeDataStructure dataStructure;
  private Controller controller;
  private DrawingArea da;
  private ResourceBundle bundle;

  private double x, y, z;
  private double length, height;
  private int sub;

  private IPoint3d vCoords;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public DrawRectangularPrattTrussDialog(InternalInterface parent, boolean modal) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    ((IView) this.intFrame.getView()).getViewState();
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

    Dimension dim = new Dimension(320, 190);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgDRPTTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // panel vertex
    panelVertex = new JPanel();
    panelVertex.setLayout(null);
    panelVertex.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDPTVertex"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertex.setBounds(5, 5, 140, 100);
    getContentPane().add(panelVertex);

    // label vertex coordinate X
    labelVCoordX = new JLabel();
    labelVCoordX.setText(bundle.getString("dlgCoordX2"));
    labelVCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(labelVCoordX);
    labelVCoordX.setBounds(10, 15, 65, 25);

    // field vertex coordinate X
    fieldVCoordX = new DecimalField();
    fieldVCoordX.setText("0.0");
    fieldVCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(fieldVCoordX);
    fieldVCoordX.setBounds(80, 15, 50, 25);

    // label vertex coordinate Y
    labelVCoordY = new JLabel();
    labelVCoordY.setText(bundle.getString("dlgCoordY2"));
    labelVCoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(labelVCoordY);
    labelVCoordY.setBounds(10, 40, 65, 25);

    // field vertex coordinate Y
    fieldVCoordY = new DecimalField();
    fieldVCoordY.setText("0.0");
    fieldVCoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(fieldVCoordY);
    fieldVCoordY.setBounds(80, 40, 50, 25);

    // label vertex coordinate Z
    labelVCoordZ = new JLabel();
    labelVCoordZ.setText(bundle.getString("dlgCoordZ2"));
    labelVCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(labelVCoordZ);
    labelVCoordZ.setBounds(10, 65, 65, 25);

    // field vertex coordinate Z
    fieldVCoordZ = new DecimalField();
    fieldVCoordZ.setText("0.0");
    fieldVCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(fieldVCoordZ);
    fieldVCoordZ.setBounds(80, 65, 50, 25);

    // panel details
    panelDetails = new JPanel();
    panelDetails.setLayout(null);
    panelDetails.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDPTPanelDetails"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelDetails.setBounds(150, 5, 160, 100);
    getContentPane().add(panelDetails);

    // label length
    labelLength = new JLabel();
    labelLength.setText(bundle.getString("dlgDPTLength"));
    labelLength.setFont(new Font("Arial", Font.PLAIN, 11));
    panelDetails.add(labelLength);
    labelLength.setBounds(10, 15, 85, 25);

    // field length
    fieldLength = new DecimalField();
    fieldLength.setText("0.0");
    fieldLength.setFont(new Font("Arial", Font.PLAIN, 11));
    panelDetails.add(fieldLength);
    fieldLength.setBounds(100, 15, 50, 25);

    // label sub
    labelSub = new JLabel();
    labelSub.setText(bundle.getString("dlgDPTSub"));
    labelSub.setFont(new Font("Arial", Font.PLAIN, 11));
    panelDetails.add(labelSub);
    labelSub.setBounds(10, 40, 85, 25);

    // field Sub
    fieldSub = new DecimalField();
    fieldSub.setText("2");
    fieldSub.setFont(new Font("Arial", Font.PLAIN, 11));
    panelDetails.add(fieldSub);
    fieldSub.setBounds(100, 40, 50, 25);

    // label height
    labelHeight = new JLabel();
    labelHeight.setText(bundle.getString("dlgDPTHeight"));
    labelHeight.setFont(new Font("Arial", Font.PLAIN, 11));
    panelDetails.add(labelHeight);
    labelHeight.setBounds(10, 65, 65, 25);

    // field height
    fieldHeight = new DecimalField();
    fieldHeight.setText("0.0");
    fieldHeight.setFont(new Font("Arial", Font.PLAIN, 11));
    panelDetails.add(fieldHeight);
    fieldHeight.setBounds(100, 65, 50, 25);

    // ok button
    okButton = new JButton();
    okButton.setText("OK");
    okButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(okButton);
    okButton.setBounds(40, 113, 80, 25);
    okButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {

        vCoords = null;
        try {
          x = Double.parseDouble(fieldVCoordX.getText());
          y = Double.parseDouble(fieldVCoordY.getText());
          z = Double.parseDouble(fieldVCoordZ.getText());
          length = Double.parseDouble(fieldLength.getText());
          sub = Integer.parseInt(fieldSub.getText());
          height = Double.parseDouble(fieldHeight.getText());
          vCoords = new IPoint3d(x, y, z);
        } catch (NumberFormatException nfe) {
          vCoords = null;
          sub = 0;
          length = 0;
        }

        if ((vCoords != null) & (length > 0) & (sub > 0) & (height > 0) & (sub % 2 == 0)) {
          create();
          clearAll();
          repaintAll();
        } else {
          JOptionPane.showMessageDialog(intFrame,
              bundle.getString("dlgDPTError1") + bundle.getString("dlgDPTError2") + bundle.getString("dlgDPTError3"),
              bundle.getString("dlgDPTError"), 2);
        }
      }

    });
    getRootPane().setDefaultButton(okButton);

    // close button
    closeButton = new JButton();
    closeButton.setText(bundle.getString("dlgClose"));
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(closeButton);
    closeButton.setBounds(185, 113, 80, 25);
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
    warning.setBounds(5, 141, 300, 25);

  } // end of initComponents

  /**
   * The method disposes this dialog.
   */
  private void close() {
    this.dispose();
  }

  /**
   * This method creates the shell.
   */
  private void create() {

    // erases the geometry
    dataStructure.getVerticesList().clear();
    dataStructure.getEdgesList().clear();
    dataStructure.getFacesList().clear();

    controller.getSelectedVerticesList().clear();
    controller.getSelectedEdgesList().clear();
    controller.getSelectedFacesList().clear();

    // creates the planar subdivision before the loop
    ConstructVertex opMV = new ConstructVertex(dataStructure);
    if (dataStructure.getVerticesList().size() == 0) {
      InitHEDS opMVFS = new InitHEDS(dataStructure);
      opMVFS.addVertex(vCoords);
    } else {
      opMV.addVertex(vCoords);
    }

    if (dataStructure.getFacesList().size() != 0) {
      if ((dataStructure.getFacesList().getFirst().getId()) == null) {
        dataStructure.getFacesList().removeFirst();
      }
    }

    // Create the truss
    ConstructEdge opME = new ConstructEdge(dataStructure);
    double dx = length / sub;

    for (int j = 1; j <= sub; j++) {
      LinkedList<Vertex> vList = new LinkedList<Vertex>();
      IPoint3d p1, p2, p3, p4;
      Vertex a1, a2, a3, a4;

      p1 = new IPoint3d(x + dx * (j - 1), y, z);
      p2 = new IPoint3d(x + dx * (j), y, z);
      p3 = new IPoint3d(x + dx * (j), y + height, z);
      p4 = new IPoint3d(x + dx * (j - 1), y + height, z);

      if (j == 1) {
        a1 = dataStructure.getVertex(p1);
        vList.add(a1);

        opMV.addVertex(p2);
        a2 = dataStructure.getVerticesList().getLast();
        vList.add(a2);

        opMV.addVertex(p3);
        a3 = dataStructure.getVerticesList().getLast();
        vList.add(a3);

        opMV.addVertex(p4);
        a4 = dataStructure.getVerticesList().getLast();
        vList.add(a4);
      }
      if ((j != 1) & (j != sub)) {
        a1 = dataStructure.getVertex(p1);
        vList.add(a1);

        opMV.addVertex(p2);
        a2 = dataStructure.getVerticesList().getLast();
        vList.add(a2);

        opMV.addVertex(p3);
        a3 = dataStructure.getVerticesList().getLast();
        vList.add(a3);

        a4 = dataStructure.getVertex(p4);
        vList.add(a4);
      }
      if (j == sub) {
        a1 = dataStructure.getVertex(p1);
        vList.add(a1);

        opMV.addVertex(p2);
        a2 = dataStructure.getVerticesList().getLast();
        vList.add(a2);

        opMV.addVertex(p3);
        a3 = dataStructure.getVerticesList().getLast();
        vList.add(a3);

        a4 = dataStructure.getVertex(p4);
        vList.add(a4);
      }

      // create the edges
      if (j == 1) {
        opME.addEdge(vList.get(0), vList.get(1));

        opME.addEdge(vList.get(1), vList.get(2));

        opME.addEdge(vList.get(2), vList.get(3));

        opME.addEdge(vList.get(3), vList.get(0));

        opME.addEdge(vList.get(3), vList.get(1));
      }
      if ((j <= (sub / 2)) & (j != 1)) {
        opME.addEdge(vList.get(0), vList.get(1));

        opME.addEdge(vList.get(1), vList.get(2));

        opME.addEdge(vList.get(2), vList.get(3));

        opME.addEdge(vList.get(3), vList.get(1));
      }
      if ((j > (sub / 2)) & (j != sub)) {
        opME.addEdge(vList.get(0), vList.get(1));

        opME.addEdge(vList.get(1), vList.get(2));

        opME.addEdge(vList.get(2), vList.get(3));

        opME.addEdge(vList.get(0), vList.get(2));
      }
      if (j == sub) {
        opME.addEdge(vList.get(0), vList.get(1));

        opME.addEdge(vList.get(1), vList.get(2));

        opME.addEdge(vList.get(2), vList.get(3));

        opME.addEdge(vList.get(0), vList.get(2));
      }
    }

    controller.setModel(dataStructure);
    da.recompose();
    da.display();
  } // end of create

  /** {@inheritDoc} */
  public void actionPerformed(ActionEvent e) {
    // TODO Auto-generated method stub

  }

  /**
   * Clears the initial variables.
   */
  private void clearAll() {
    sub = 0;
    length = 0;
    height = 0;
  }

  /**
   * Clears and repaints all fields.
   */
  private void repaintAll() {
    fieldVCoordX.setText("0.0");
    fieldVCoordY.setText("0.0");
    fieldVCoordZ.setText("0.0");
    fieldLength.setText("0.0");
    fieldHeight.setText("0.0");

    fieldVCoordX.repaint();
    fieldVCoordY.repaint();
    fieldVCoordZ.repaint();
    fieldLength.repaint();
    fieldHeight.repaint();

    fieldSub.setText("2");

    fieldSub.repaint();
  }
}