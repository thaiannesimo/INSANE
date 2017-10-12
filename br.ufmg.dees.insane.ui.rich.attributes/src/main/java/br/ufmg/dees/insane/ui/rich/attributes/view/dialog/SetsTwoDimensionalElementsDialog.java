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

package br.ufmg.dees.insane.ui.rich.attributes.view.dialog;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructVertex;
import br.ufmg.dees.insane.model.femmodel.shape.L2;
import br.ufmg.dees.insane.model.femmodel.shape.NaturalCoordsShape;
import br.ufmg.dees.insane.model.femmodel.shape.NcsQuadrilateral;
import br.ufmg.dees.insane.model.femmodel.shape.NcsTriangular;
import br.ufmg.dees.insane.model.femmodel.shape.NcsUnidimensional;
import br.ufmg.dees.insane.model.femmodel.shape.Q12;
import br.ufmg.dees.insane.model.femmodel.shape.Q16;
import br.ufmg.dees.insane.model.femmodel.shape.Q4;
import br.ufmg.dees.insane.model.femmodel.shape.Q8;
import br.ufmg.dees.insane.model.femmodel.shape.Q9;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.femmodel.shape.T10;
import br.ufmg.dees.insane.model.femmodel.shape.T3;
import br.ufmg.dees.insane.model.femmodel.shape.T6;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

/**
 * This class represents a dialog to set the two-dimensional elements (shapes).
 * 
 * @author Leandro Lopes, Roque Pitangueira
 * @since 02 June 2015
 */
public class SetsTwoDimensionalElementsDialog extends JDialog {

  private static final long serialVersionUID = 1L;

  private InternalInterface intFrame;

  private ResourceBundle bundle;

  private HalfEdgeDataStructure oldDataStructure;
  private HalfEdgeDataStructure newDataStructure = null;

  private NcsUnidimensional lineAux = new L2();
  private NaturalCoordsShape planeAux;
  private NcsTriangular tAux = new T3();
  private NcsQuadrilateral qAux = new Q4();

  private NcsUnidimensional lineShape;
  private NaturalCoordsShape planeShape;
  private NcsTriangular tShape;
  private NcsQuadrilateral qShape;
  private ArrayList<Shape> shapesList = new ArrayList<Shape>(2);

  private ArrayList<String> combinations = new ArrayList<String>();

  // panels
  private JPanel panelCenterDecision;

  // buttons
  private ArrayList<JRadioButton> btnTandQ = new ArrayList<JRadioButton>();
  private JButton btnOk;
  private JButton btnCancel;

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterface
   * @param modal the modal
   */
  public SetsTwoDimensionalElementsDialog(InternalInterface parent, boolean modal) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.UiRichPrep",
        intFrame.getOwner().getLocale());
    this.oldDataStructure = this.intFrame.getView().getController().getModel();
    this.setsCombination();
    this.initComponents();
  }

  /**
   * Sets the combination of two-dimensional elements respecting the criterion
   * of continuity.
   */
  private void setsCombination() {
    ArrayList<NcsTriangular> validNcsTriangular = this.getValidNcsTriangular();
    ArrayList<NcsQuadrilateral> validNcsQuadrilateral = this.getValidNcsQuadrilateral();

    for (int i = 0; i < validNcsTriangular.size(); i++) {
      for (int j = 0; j < validNcsQuadrilateral.size(); j++) {
        if (validNcsTriangular.get(i).getLineShape().getNumberOfNodes() == validNcsQuadrilateral.get(j).getLineShape()
            .getNumberOfNodes()) {
          combinations.add(validNcsTriangular.get(i).getType() + " and " + validNcsQuadrilateral.get(j).getType());
        }
      }
    }
  }

  /** Initializes the components of the dialog. */
  private void initComponents() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(300, (120 + (combinations.size() - 1) * 30));
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle("Select Elements");
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // panel center decision
    panelCenterDecision = new JPanel();
    panelCenterDecision.setLayout(null);
    panelCenterDecision.setBorder(BorderFactory.createTitledBorder(null, "Combination of elements",
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelCenterDecision.setBounds(9, 5, 275, (50 + (combinations.size() - 1) * 30));
    getContentPane().add(panelCenterDecision);

    // TandQ radio button
    for (int i = 0; i < combinations.size(); i++) {
      btnTandQ.add(new JRadioButton());
      btnTandQ.get(i).setText(combinations.get(i));
      btnTandQ.get(i).setFont(new Font("Arial", Font.PLAIN, 11));
      btnTandQ.get(i).setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
      btnTandQ.get(i).setMargin(new Insets(0, 0, 0, 0));
      panelCenterDecision.add(btnTandQ.get(i));
      btnTandQ.get(i).setBounds(20, (20 + i * 30), 235, 20);
      if (i == 0) {
        btnTandQ.get(i).setSelected(true);
      }
      btnTandQ.get(i).addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
          JRadioButton obj = (JRadioButton) e.getSource();
          obj.setSelected(true);
          for (int i = 0; i < btnTandQ.size(); i++) {
            if (!obj.equals(btnTandQ.get(i))) {
              btnTandQ.get(i).setSelected(false);
            }
          }
        }
      });
    }

    // ok button
    btnOk = new JButton();
    btnOk.setText(bundle.getString("btnOk"));
    btnOk.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(btnOk);
    btnOk.setBounds(35, (60 + (combinations.size() - 1) * 30), 80, 25);
    btnOk.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        for (int i = 0; i < btnTandQ.size(); i++) {
          if (btnTandQ.get(i).isSelected()) {
            int beginIndex = btnTandQ.get(i).getText().lastIndexOf(" ");
            int endIndex = btnTandQ.get(i).getText().length();
            String tShapeLabel = btnTandQ.get(i).getText().substring(0, beginIndex - 4);
            String qShapeLabel = btnTandQ.get(i).getText().substring(beginIndex + 1, endIndex);
            tShape = (NcsTriangular) Shape.createInstance(tShapeLabel);
            qShape = (NcsQuadrilateral) Shape.createInstance(qShapeLabel);
            shapesList.add(tShape);
            shapesList.add(qShape);
            lineShape = (NcsUnidimensional) Shape.createInstance(tShape.getLineShape().getType());
            break;
          }
        }
        setsNewDataStructure();
        dispose();
      }
    });

    // cancel button
    btnCancel = new JButton();
    btnCancel.setText(bundle.getString("btnCancel"));
    btnCancel.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(btnCancel);
    btnCancel.setBounds(180, (60 + (combinations.size() - 1) * 30), 80, 25);
    btnCancel.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        ((InsaneInterface) intFrame.getOwner()).getStatusBar().getAttributesBtn().setSelected(false);
        dispose();
      }
    });
  }

  /**
   * Returns the validNCSTriangular.
   * @return the validNCSTriangular
   */
  private ArrayList<NcsTriangular> getValidNcsTriangular() {
    ArrayList<NcsTriangular> validNcsTriangular = new ArrayList<NcsTriangular>();
    validNcsTriangular.add(new T3());
    validNcsTriangular.add(new T6());
    validNcsTriangular.add(new T10());
    return validNcsTriangular;
  }

  /**
   * Returns the validNCSQuadrilateral.
   * @return the validNCSQuadrilateral
   */
  private ArrayList<NcsQuadrilateral> getValidNcsQuadrilateral() {
    ArrayList<NcsQuadrilateral> validNcsQuadrilateral = new ArrayList<NcsQuadrilateral>();
    validNcsQuadrilateral.add(new Q4());
    validNcsQuadrilateral.add(new Q8());
    validNcsQuadrilateral.add(new Q9());
    validNcsQuadrilateral.add(new Q12());
    validNcsQuadrilateral.add(new Q16());
    return validNcsQuadrilateral;
  }

  /**
   * Sets the newDataStructure.
   */
  private void setsNewDataStructure() {
    if (oldDataStructure.getFacesList().size() <= 500) {
      newDataStructure = oldDataStructure.clone();
    } else {
      newDataStructure = oldDataStructure;
    }

    if (!(lineShape instanceof L2)) {
      ConstructVertex opMv;
      double[] g = new double[2];
      IVector n;
      IPoint3d coords;
      LinkedList<Vertex> internalVertices = new LinkedList<Vertex>();

      Vertex vStart;
      Vertex vEnd;
      HalfEdge rightHalfEdge;
      HalfEdge leftHalfEdge;
      for (int i = 0; i < newDataStructure.getEdgesList().size(); i++) {
        vStart = newDataStructure.getEdgesList().get(i).getVStart();
        vEnd = newDataStructure.getEdgesList().get(i).getVEnd();
        rightHalfEdge = newDataStructure.getEdgesList().get(i).getRightHalfEdge();
        leftHalfEdge = newDataStructure.getEdgesList().get(i).getLeftHalfEdge();

        internalVertices.clear();

        for (int j = 1; j < (lineShape.getNumberOfNodes() - 1); j++) {
          opMv = new ConstructVertex(newDataStructure);

          g[0] = lineShape.getNaturalNodalCoords().getElement(0, j);

          n = lineAux.getShapeFunction(g, null);

          coords = new IPoint3d();
          coords.setX(n.getElement(0) * vStart.getCoords().getX() + n.getElement(1) * vEnd.getCoords().getX());
          coords.setY(n.getElement(0) * vStart.getCoords().getY() + n.getElement(1) * vEnd.getCoords().getY());
          coords.setZ(n.getElement(0) * vStart.getCoords().getZ() + n.getElement(1) * vEnd.getCoords().getZ());

          opMv.addVertex(coords);

          internalVertices.add(opMv.getVertex());
        }
        rightHalfEdge.getInternalVertices().addAll(internalVertices);
        Collections.reverse(internalVertices);
        leftHalfEdge.getInternalVertices().addAll(internalVertices);
      }

      ArrayList<Vertex> vertices = new ArrayList<Vertex>();
      for (int i = 0; i < newDataStructure.getFacesList().size(); i++) {
        vertices.clear();
        for (int j = 0; j < newDataStructure.getFacesList().get(i).getLoopList().get(0).getHalfEdgeList().size(); j++) {
          vertices
              .add(newDataStructure.getFacesList().get(i).getLoopList().get(0).getHalfEdgeList().get(j).getVertex());
        }
        if (vertices.size() == 3) {
          planeAux = tAux;
          planeShape = tShape;
        } else {
          planeAux = qAux;
          planeShape = qShape;
        }

        internalVertices.clear();

        for (int j = (vertices.size() * (lineShape.getNumberOfNodes() - 1)); j < planeShape.getNumberOfNodes(); j++) {
          opMv = new ConstructVertex(newDataStructure);

          g[0] = planeShape.getNaturalNodalCoords().getElement(0, j);
          g[1] = planeShape.getNaturalNodalCoords().getElement(1, j);

          n = planeAux.getShapeFunction(g, null);

          coords = new IPoint3d();
          for (int k = 0; k < n.getSize(); k++) {
            coords.setX(coords.getX() + n.getElement(k) * vertices.get(k).getCoords().getX());
            coords.setY(coords.getY() + n.getElement(k) * vertices.get(k).getCoords().getY());
            coords.setZ(coords.getZ() + n.getElement(k) * vertices.get(k).getCoords().getZ());
          }

          opMv.addVertex(coords);

          internalVertices.add(opMv.getVertex());
        }
        newDataStructure.getFacesList().get(i).getInternalVertices().addAll(internalVertices);
      }
    }
  }

  /**
   * Returns the newDataStructure.
   * @return the newDataStructure
   */
  public HalfEdgeDataStructure getNewDataStructure() {
    return newDataStructure;
  }

  /**
   * Returns the shapesList.
   * @return the shapesList
   */
  public ArrayList<Shape> getShapesList() {
    return shapesList;
  }

}