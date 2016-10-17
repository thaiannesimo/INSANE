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
import br.ufmg.dees.insane.commons.visualizable.EdgeVisualizable;
import br.ufmg.dees.insane.commons.visualizable.FaceVisualizable;
import br.ufmg.dees.insane.commons.visualizable.VertexVisualizable;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JColorChooser;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

/**
 * A dialog to configure the elements (vertices, edges, and faces). <br>
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 11 fev 2009
 */
public class ConfigureElementsDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;

  // labels
  private JLabel vColorLabel;
  private JLabel vFontSizeLabel;
  private JLabel vMarkSizeLabel;
  private JLabel eColorLabel;
  private JLabel eFontSizeLabel;
  private JLabel fColorLabel;
  private JLabel fFontSizeLabel;
  private JLabel fFillingLabel;

  // fields
  private DecimalField vFontSizeField;
  private DecimalField vMarkSizeField;
  private DecimalField eFontSizeField;
  private DecimalField fFontSizeField;

  // check boxes
  private JCheckBox vIDCheckBox;
  private JCheckBox vSelectableCheckBox;
  private JCheckBox vOnCheckBox;
  private JCheckBox vShowCoordsCheckBox;
  private JCheckBox eIDCheckBox;
  private JCheckBox eSelectableCheckBox;
  private JCheckBox eOnCheckBox;
  private JCheckBox eShowControlPointsCheckBox;
  private JCheckBox fIDCheckBox;
  private JCheckBox fSelectableCheckBox;
  private JCheckBox fOnCheckBox;

  // buttons
  private JButton vColorButton;
  private JButton eColorButton;
  private JButton fColorButton;
  private JButton applyButton;
  private JButton acceptButton;
  private JButton cancelButton;

  // panels
  private JPanel verticesPanel;
  private JPanel edgesPanel;
  private JPanel facesPanel;

  private InternalInterface intFrame;
  private HalfEdgeDataStructure dataStructure;
  private Controller controller;
  private DrawingArea da;
  private ResourceBundle bundle;
  private ViewState state;

  private VertexVisualizable vertexVisualizable;
  private EdgeVisualizable edgeVisualizable;
  private FaceVisualizable faceVisualizable;

  private boolean vOn, eOn, fOn, vID, eID, fID;
  private boolean vSel, eSel, fSel;
  private boolean vCoords, eControl;
  private int vMark;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public ConfigureElementsDialog(InternalInterface parent, boolean modal) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    this.controller = (Controller) ((IView) parent.getView()).getController();
    this.da = (DrawingArea) ((IView) parent.getView()).getDrawingArea();
    this.state = (ViewState) ((IView) this.intFrame.getView()).getViewState();
    this.vertexVisualizable = (VertexVisualizable) controller.getComposer("VERTEX_COMPOSER").getVisualizable();
    this.edgeVisualizable = (EdgeVisualizable) controller.getComposer("EDGES_COMPOSER").getVisualizable();
    this.faceVisualizable = (FaceVisualizable) controller.getComposer("FACES_COMPOSER").getVisualizable();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJOGL",
        intFrame.getOwner().getLocale());
    getInitialStatus();
    initComponents();
  }

  // ****************************************************************************

  /**
   * Initializes the components of the dialog.
   */
  public void initComponents() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(510, 300);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgCETitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // panel "vertices"
    verticesPanel = new JPanel();
    verticesPanel.setLayout(null);
    verticesPanel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgCEPanelVertices"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    verticesPanel.setBounds(5, 5, 160, 230);
    getContentPane().add(verticesPanel);

    // label "vertices' color"
    vColorLabel = new JLabel();
    vColorLabel.setText(bundle.getString("dlgCEVerticesColor"));
    vColorLabel.setFont(new Font("Arial", Font.PLAIN, 11));
    verticesPanel.add(vColorLabel);
    vColorLabel.setBounds(35, 15, 65, 25);

    // field "vertices' color"
    vColorButton = new JButton();
    vColorButton.setBackground(state.getVertexVisualizable().getColor());
    vColorButton.setBounds(80, 15, 65, 25);
    vColorButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        vColorButton.setBackground(JColorChooser.showDialog(intFrame, "", vColorButton.getBackground()));
        state.getVertexVisualizable().setColor(vColorButton.getBackground());
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        setVisible(true);
      }
    });
    verticesPanel.add(vColorButton);

    // checkbox "vertices are on?"
    vOnCheckBox = new JCheckBox();
    vOnCheckBox.setText(bundle.getString("dlgCEVerticesShow"));
    vOnCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
    verticesPanel.add(vOnCheckBox);
    vOnCheckBox.setBounds(10, 40, 140, 25);

    // checkbox "vertices' IDs"
    vIDCheckBox = new JCheckBox();
    vIDCheckBox.setText(bundle.getString("dlgCEVerticesID"));
    vIDCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
    verticesPanel.add(vIDCheckBox);
    vIDCheckBox.setBounds(10, 70, 140, 25);

    // checkbox "vertices are selectable?"
    vSelectableCheckBox = new JCheckBox();
    vSelectableCheckBox.setText(bundle.getString("dlgCEVerticesSelectable"));
    vSelectableCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
    verticesPanel.add(vSelectableCheckBox);
    vSelectableCheckBox.setBounds(10, 100, 140, 25);

    // label "vertices' font size"
    vFontSizeLabel = new JLabel();
    vFontSizeLabel.setText(bundle.getString("dlgCEVerticesFontSize"));
    vFontSizeLabel.setFont(new Font("Arial", Font.PLAIN, 11));
    verticesPanel.add(vFontSizeLabel);
    vFontSizeLabel.setBounds(10, 130, 80, 25);

    // field "vertices' font size"
    vFontSizeField = new DecimalField();
    vFontSizeField.setText(vertexVisualizable.getLabelSize() + "");
    vFontSizeField.setFont(new Font("Arial", Font.PLAIN, 11));
    verticesPanel.add(vFontSizeField);
    vFontSizeField.setBounds(95, 130, 50, 25);

    // label "vertices' mark size"
    vMarkSizeLabel = new JLabel();
    vMarkSizeLabel.setText(bundle.getString("dlgCEVerticesMarkSize"));
    vMarkSizeLabel.setFont(new Font("Arial", Font.PLAIN, 11));
    verticesPanel.add(vMarkSizeLabel);
    vMarkSizeLabel.setBounds(10, 160, 80, 25);

    // field "vertices' mark size"
    vMarkSizeField = new DecimalField();
    vMarkSizeField.setText(vertexVisualizable.getMarkSize() + "");
    vMarkSizeField.setFont(new Font("Arial", Font.PLAIN, 11));
    verticesPanel.add(vMarkSizeField);
    vMarkSizeField.setBounds(95, 160, 50, 25);

    // checkbox "show coords"
    vShowCoordsCheckBox = new JCheckBox();
    vShowCoordsCheckBox.setText(bundle.getString("dlgCEVerticesShowCoords"));
    vShowCoordsCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
    verticesPanel.add(vShowCoordsCheckBox);
    vShowCoordsCheckBox.setBounds(10, 190, 140, 25);

    // ************************************************************************************************************************************

    // panel "edges"
    edgesPanel = new JPanel();
    edgesPanel.setLayout(null);
    edgesPanel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgCEPanelEdges"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    edgesPanel.setBounds(170, 5, 160, 230);
    getContentPane().add(edgesPanel);

    // label "edges' color"
    eColorLabel = new JLabel();
    eColorLabel.setText(bundle.getString("dlgCEEdgesColor"));
    eColorLabel.setFont(new Font("Arial", Font.PLAIN, 11));
    edgesPanel.add(eColorLabel);
    eColorLabel.setBounds(35, 15, 65, 25);

    // field "edges' color"
    eColorButton = new JButton();
    eColorButton.setBackground(state.getEdgeVisualizable().getColor());
    eColorButton.setBounds(80, 15, 65, 25);
    eColorButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        eColorButton.setBackground(JColorChooser.showDialog(intFrame, "", eColorButton.getBackground()));
        state.getEdgeVisualizable().setColor(eColorButton.getBackground());
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        setVisible(true);
      }
    });
    edgesPanel.add(eColorButton);

    // checkbox "edges are on?"
    eOnCheckBox = new JCheckBox();
    eOnCheckBox.setText(bundle.getString("dlgCEEdgesShow"));
    eOnCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
    edgesPanel.add(eOnCheckBox);
    eOnCheckBox.setBounds(10, 40, 140, 25);

    // checkbox "edges' IDs"
    eIDCheckBox = new JCheckBox();
    eIDCheckBox.setText(bundle.getString("dlgCEEdgesID"));
    eIDCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
    edgesPanel.add(eIDCheckBox);
    eIDCheckBox.setBounds(10, 70, 140, 25);

    // checkbox "edges are selectable?"
    eSelectableCheckBox = new JCheckBox();
    eSelectableCheckBox.setText(bundle.getString("dlgCEEdgesSelectable"));
    eSelectableCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
    edgesPanel.add(eSelectableCheckBox);
    eSelectableCheckBox.setBounds(10, 100, 140, 25);

    // label "edges' font size"
    eFontSizeLabel = new JLabel();
    eFontSizeLabel.setText(bundle.getString("dlgCEEdgesFontSize"));
    eFontSizeLabel.setFont(new Font("Arial", Font.PLAIN, 11));
    edgesPanel.add(eFontSizeLabel);
    eFontSizeLabel.setBounds(10, 130, 80, 25);

    // field "edges' font size"
    eFontSizeField = new DecimalField();
    eFontSizeField.setText(edgeVisualizable.getLabelSize() + "");
    eFontSizeField.setFont(new Font("Arial", Font.PLAIN, 11));
    edgesPanel.add(eFontSizeField);
    eFontSizeField.setBounds(95, 130, 50, 25);

    // checkbox "show control points"
    eShowControlPointsCheckBox = new JCheckBox();
    eShowControlPointsCheckBox.setText(bundle.getString("dlgCEEdgesShowCtrl"));
    eShowControlPointsCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
    edgesPanel.add(eShowControlPointsCheckBox);
    eShowControlPointsCheckBox.setBounds(10, 190, 140, 25);

    // ************************************************************************************************************************************

    // panel "faces"
    facesPanel = new JPanel();
    facesPanel.setLayout(null);
    facesPanel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgCEPanelFaces"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    facesPanel.setBounds(335, 5, 160, 230);
    getContentPane().add(facesPanel);

    // label "faces' color"
    fColorLabel = new JLabel();
    fColorLabel.setText(bundle.getString("dlgCEFacesColor"));
    fColorLabel.setFont(new Font("Arial", Font.PLAIN, 11));
    facesPanel.add(fColorLabel);
    fColorLabel.setBounds(35, 15, 65, 25);

    // field "faces' color"
    fColorButton = new JButton();
    fColorButton.setBackground(state.getFaceVisualizable().getColor());
    fColorButton.setBounds(80, 15, 65, 25);
    fColorButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        fColorButton.setBackground(JColorChooser.showDialog(intFrame, "", fColorButton.getBackground()));
        state.getFaceVisualizable().setColor(fColorButton.getBackground());
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        setVisible(true);
      }
    });
    facesPanel.add(fColorButton);

    // checkbox "faces are on?"
    fOnCheckBox = new JCheckBox();
    fOnCheckBox.setText(bundle.getString("dlgCEFacesShow"));
    fOnCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
    facesPanel.add(fOnCheckBox);
    fOnCheckBox.setBounds(10, 40, 140, 25);

    // checkbox "faces' IDs"
    fIDCheckBox = new JCheckBox();
    fIDCheckBox.setText(bundle.getString("dlgCEFacesID"));
    fIDCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
    facesPanel.add(fIDCheckBox);
    fIDCheckBox.setBounds(10, 70, 140, 25);

    // checkbox "faces are selectable?"
    fSelectableCheckBox = new JCheckBox();
    fSelectableCheckBox.setText(bundle.getString("dlgCEFacesSelectable"));
    fSelectableCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
    facesPanel.add(fSelectableCheckBox);
    fSelectableCheckBox.setBounds(10, 100, 140, 25);

    // label "faces' font size"
    fFontSizeLabel = new JLabel();
    fFontSizeLabel.setText(bundle.getString("dlgCEFacesFontSize"));
    fFontSizeLabel.setFont(new Font("Arial", Font.PLAIN, 11));
    facesPanel.add(fFontSizeLabel);
    fFontSizeLabel.setBounds(10, 130, 80, 25);

    // field "faces' font size"
    fFontSizeField = new DecimalField();
    fFontSizeField.setText(faceVisualizable.getLabelSize() + "");
    fFontSizeField.setFont(new Font("Arial", Font.PLAIN, 11));
    facesPanel.add(fFontSizeField);
    fFontSizeField.setBounds(95, 130, 50, 25);

    // label "faces' filling"
    fFillingLabel = new JLabel();
    fFillingLabel.setText(bundle.getString("dlgCEFacesFilling"));
    fFillingLabel.setFont(new Font("Arial", Font.PLAIN, 11));
    facesPanel.add(fFillingLabel);
    fFillingLabel.setBounds(10, 160, 80, 25);

    // field "faces' filling"

    // ************************************************************************************************************************************

    // apply button
    applyButton = new JButton();
    applyButton.setText(bundle.getString("dlgApply"));
    applyButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(applyButton);
    applyButton.setBounds(85, 240, 100, 25);
    applyButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        // colors

        // is on?
        if (vOnCheckBox.isSelected()) {
          vertexVisualizable.setIsOn(true);
        } else {
          vertexVisualizable.setIsOn(false);
        }
        if (eOnCheckBox.isSelected()) {
          edgeVisualizable.setIsOn(true);
        } else {
          edgeVisualizable.setIsOn(false);
        }
        if (fOnCheckBox.isSelected()) {
          faceVisualizable.setIsOn(true);
        } else {
          faceVisualizable.setIsOn(false);
        }

        // IDs
        if (vIDCheckBox.isSelected()) {
          vertexVisualizable.setLabelOn(true);
        } else {
          vertexVisualizable.setLabelOn(false);
        }
        if (eIDCheckBox.isSelected()) {
          edgeVisualizable.setLabelOn(true);
        } else {
          edgeVisualizable.setLabelOn(false);
        }
        if (fIDCheckBox.isSelected()) {
          faceVisualizable.setLabelOn(true);
        } else {
          faceVisualizable.setLabelOn(false);
        }

        // selectable
        if (vSelectableCheckBox.isSelected()) {
          vertexVisualizable.setSelectable(true);
        } else {
          vertexVisualizable.setSelectable(false);
        }
        if (eSelectableCheckBox.isSelected()) {
          edgeVisualizable.setSelectable(true);
        } else {
          edgeVisualizable.setSelectable(false);
        }
        if (fSelectableCheckBox.isSelected()) {
          faceVisualizable.setSelectable(true);
        } else {
          faceVisualizable.setSelectable(false);
        }

        // font sizes
        // vertexVisualizable.setLabelSize((int)
        // Double.parseDouble(vFontSizeField.getText()));
        // edgeVisualizable.setLabelSize((int)
        // Double.parseDouble(eFontSizeField.getText()));
        // faceVisualizable.setLabelSize((int)
        // Double.parseDouble(fFontSizeField.getText()));

        // mark size
        vertexVisualizable.setMarkSize((int) Double.parseDouble(vMarkSizeField.getText()));

        // show vertices' coords
        if (vShowCoordsCheckBox.isSelected()) {
          vertexVisualizable.setCoordsOn(true);
        } else {
          vertexVisualizable.setCoordsOn(false);
        }

        // show control points
        if (eShowControlPointsCheckBox.isSelected()) {
          vertexVisualizable.setCtrlPtsOn(true);
        } else {
          vertexVisualizable.setCtrlPtsOn(false);
        }

        // filling

        controller.setModel(dataStructure);
        da.recompose();
        da.display();
      }
    });

    // accept button
    acceptButton = new JButton();
    acceptButton.setText(bundle.getString("dlgAccept"));
    acceptButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(acceptButton);
    acceptButton.setBounds(195, 240, 100, 25);
    acceptButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        // colors

        // is on?
        if (vOnCheckBox.isSelected()) {
          vertexVisualizable.setIsOn(true);
        } else {
          vertexVisualizable.setIsOn(false);
        }
        if (eOnCheckBox.isSelected()) {
          edgeVisualizable.setIsOn(true);
        } else {
          edgeVisualizable.setIsOn(false);
        }
        if (fOnCheckBox.isSelected()) {
          faceVisualizable.setIsOn(true);
        } else {
          faceVisualizable.setIsOn(false);
        }

        // IDs
        if (vIDCheckBox.isSelected()) {
          vertexVisualizable.setLabelOn(true);
        } else {
          vertexVisualizable.setLabelOn(false);
        }
        if (eIDCheckBox.isSelected()) {
          edgeVisualizable.setLabelOn(true);
        } else {
          edgeVisualizable.setLabelOn(false);
        }
        if (fIDCheckBox.isSelected()) {
          faceVisualizable.setLabelOn(true);
        } else {
          faceVisualizable.setLabelOn(false);
        }

        // selectable
        if (vSelectableCheckBox.isSelected()) {
          vertexVisualizable.setSelectable(true);
        } else {
          vertexVisualizable.setSelectable(false);
        }
        if (eSelectableCheckBox.isSelected()) {
          edgeVisualizable.setSelectable(true);
        } else {
          edgeVisualizable.setSelectable(false);
        }
        if (fSelectableCheckBox.isSelected()) {
          faceVisualizable.setSelectable(true);
        } else {
          faceVisualizable.setSelectable(false);
        }

        // font sizes
        // vertexVisualizable.setLabelSize((int)
        // Double.parseDouble(vFontSizeField.getText()));
        // edgeVisualizable.setLabelSize((int)
        // Double.parseDouble(eFontSizeField.getText()));
        // faceVisualizable.setLabelSize((int)
        // Double.parseDouble(fFontSizeField.getText()));

        // mark size
        vertexVisualizable.setMarkSize((int) Double.parseDouble(vMarkSizeField.getText()));

        // show vertices' coords
        if (vShowCoordsCheckBox.isSelected()) {
          vertexVisualizable.setCoordsOn(true);
        } else {
          vertexVisualizable.setCoordsOn(false);
        }

        // show control points
        if (eShowControlPointsCheckBox.isSelected()) {
          vertexVisualizable.setCtrlPtsOn(true);
        } else {
          vertexVisualizable.setCtrlPtsOn(false);
        }

        // filling

        controller.setModel(dataStructure);
        da.recompose();
        da.display();
        close();
      }
    });

    // cancel button
    cancelButton = new JButton();
    cancelButton.setText(bundle.getString("dlgCancel"));
    cancelButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(cancelButton);
    cancelButton.setBounds(305, 240, 100, 25);
    cancelButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        // color

        // is on?
        if (vOn) {
          vertexVisualizable.setIsOn(true);
        } else {
          vertexVisualizable.setIsOn(false);
        }
        if (eOn) {
          edgeVisualizable.setIsOn(true);
        } else {
          edgeVisualizable.setIsOn(false);
        }
        if (fOn) {
          faceVisualizable.setIsOn(true);
        } else {
          faceVisualizable.setIsOn(false);
        }

        // IDs
        if (vID) {
          vertexVisualizable.setLabelOn(true);
        } else {
          vertexVisualizable.setLabelOn(false);
        }
        if (eID) {
          edgeVisualizable.setLabelOn(true);
        } else {
          edgeVisualizable.setLabelOn(false);
        }
        if (fID) {
          faceVisualizable.setLabelOn(true);
        } else {
          faceVisualizable.setLabelOn(false);
        }

        // selectable
        if (vSel) {
          vertexVisualizable.setSelectable(true);
        } else {
          vertexVisualizable.setSelectable(false);
        }
        if (eSel) {
          edgeVisualizable.setSelectable(true);
        } else {
          edgeVisualizable.setSelectable(false);
        }
        if (fSel) {
          faceVisualizable.setSelectable(true);
        } else {
          faceVisualizable.setSelectable(false);
        }

        // font sizes
        // vertexVisualizable.setLabelSize((int)
        // Double.parseDouble(vFontSizeField.getText()));
        // edgeVisualizable.setLabelSize((int)
        // Double.parseDouble(eFontSizeField.getText()));
        // faceVisualizable.setLabelSize((int)
        // Double.parseDouble(fFontSizeField.getText()));

        // mark size
        vertexVisualizable.setMarkSize(vMark);

        // show vertices' coords
        if (vCoords) {
          vertexVisualizable.setCoordsOn(true);
        } else {
          vertexVisualizable.setCoordsOn(false);
        }

        // show control points
        if (eControl) {
          vertexVisualizable.setCtrlPtsOn(true);
        } else {
          vertexVisualizable.setCtrlPtsOn(false);
        }

        // filling

        controller.setModel(dataStructure);
        da.recompose();
        da.display();
        close();
      }
    });

    // ************************************************************************************************************************************

    // show?
    if (vertexVisualizable.isOn()) {
      vOnCheckBox.setSelected(true);
    } else {
      vOnCheckBox.setSelected(false);
    }
    if (edgeVisualizable.isOn()) {
      eOnCheckBox.setSelected(true);
    } else {
      eOnCheckBox.setSelected(false);
    }
    if (faceVisualizable.isOn()) {
      fOnCheckBox.setSelected(true);
    } else {
      fOnCheckBox.setSelected(false);
    }

    // ID's
    if (vertexVisualizable.isLabelOn()) {
      vIDCheckBox.setSelected(true);
    } else {
      vIDCheckBox.setSelected(false);
    }
    if (edgeVisualizable.isLabelOn()) {
      eIDCheckBox.setSelected(true);
    } else {
      eIDCheckBox.setSelected(false);
    }
    if (faceVisualizable.isLabelOn()) {
      fIDCheckBox.setSelected(true);
    } else {
      fIDCheckBox.setSelected(false);
    }

    // selectable?
    if (vertexVisualizable.isSelectable()) {
      vSelectableCheckBox.setSelected(true);
    } else {
      vSelectableCheckBox.setSelected(false);
    }
    if (edgeVisualizable.isSelectable()) {
      eSelectableCheckBox.setSelected(true);
    } else {
      eSelectableCheckBox.setSelected(false);
    }
    if (faceVisualizable.isSelectable()) {
      fSelectableCheckBox.setSelected(true);
    } else {
      fSelectableCheckBox.setSelected(false);
    }

    // fonts
    vFontSizeLabel.setEnabled(false);
    vFontSizeField.setEnabled(false);
    eFontSizeLabel.setEnabled(false);
    eFontSizeField.setEnabled(false);
    fFontSizeLabel.setEnabled(false);
    fFontSizeField.setEnabled(false);

    // show vertices coords?
    if (vertexVisualizable.isCoordsOn()) {
      vShowCoordsCheckBox.setSelected(true);
    } else {
      vShowCoordsCheckBox.setSelected(false);
    }

    // show control points?
    if (vertexVisualizable.isCtrlPtsOn()) {
      eShowControlPointsCheckBox.setSelected(true);
    } else {
      eShowControlPointsCheckBox.setSelected(false);
    }

    // type of filling
    fFillingLabel.setEnabled(false);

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

  /** */
  private void getInitialStatus() {
    vOn = vertexVisualizable.isOn();
    eOn = edgeVisualizable.isOn();
    fOn = faceVisualizable.isOn();
    vID = vertexVisualizable.isLabelOn();
    eID = edgeVisualizable.isLabelOn();
    fID = faceVisualizable.isLabelOn();
    vSel = vertexVisualizable.isSelectable();
    eSel = edgeVisualizable.isSelectable();
    fSel = faceVisualizable.isSelectable();
    vCoords = vertexVisualizable.isCoordsOn();
    eControl = vertexVisualizable.isCtrlPtsOn();
    vMark = vertexVisualizable.getMarkSize();
  }

} // end
