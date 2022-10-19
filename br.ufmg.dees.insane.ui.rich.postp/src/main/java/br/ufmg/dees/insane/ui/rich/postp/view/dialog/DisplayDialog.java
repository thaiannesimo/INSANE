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

package br.ufmg.dees.insane.ui.rich.postp.view.dialog;

import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.ui.rich.postp.GeneralInternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.LineBorder;

/**
 * DisplayDialog class.
 * @author Samuel Silva Penna
 */
public class DisplayDialog extends JDialog {

  private static final long serialVersionUID = 1L;

  private ResourceBundle bundle;
  private GeneralInternalInterfacePostp intFrame;
  private PostpViewState state;
  private JButton viewButton;
  private JButton okButton;
  private JCheckBox meshOnOffCheckBox;
  private JCheckBox fillOnOffCheckBox;
  private JCheckBox fillStateOnOffCheckBox;
  private JCheckBox elementsLoadsCheckBox;
  private JCheckBox rangeScaleCheckBox;
  private JCheckBox discontinuosContoursCheckBox;
  private JCheckBox meshStateOnOffCheckBox;
  private JCheckBox meshContoursStateCheckBox;
  private JCheckBox restraintsCheckBox;
  private JCheckBox restraintsStateCheckBox;
  private JCheckBox nodesOnOffCheckBox;
  private JCheckBox nodeStatesCheckBox;
  private JCheckBox nodeLabelsCheckBox;
  private JCheckBox nodesCoordsCheckBox;
  private JCheckBox gaussMarksOnOffCheckBox;
  // private JCheckBox gaussMeshOnOffCheckBox;
  private JCheckBox elementsLabelsCheckBox;
  private JCheckBox elementsMaterialsCheckBox;
  private JCheckBox elementsFaceBlendedCheckBox;
  private JCheckBox elementsEdgeBlendedCheckBox;
  private JCheckBox elementsFaceStateBlendedCheckBox;
  private JCheckBox elementsEdgeStateBlendedCheckBox;
  private JCheckBox meshContoursCheckBox;
  private JCheckBox nodalsLoadsCheckBox;
  private JPanel mainPanel;
  private JPanel meshPanel;
  private JPanel nodesAndGaussPanel;
  private JPanel elementsPanel;
  private JPanel resultsPanel;
  private JPanel attributesPanel;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent.
   */
  public DisplayDialog(GeneralInternalInterfacePostp parent) {
    this.intFrame = parent;
    this.state = (PostpViewState) ((IView) this.intFrame.getView()).getViewState();
    this.bundle = ResourceBundle.getBundle("UiRichPostp",
        intFrame.getOwner().getLocale());
    initComponents();
  }

  /**
   * This method is called from within the constructor to initialize the form.
   */
  private void initComponents() {
    this.setSize(new Dimension(640, 440));
    this.setPreferredSize(new Dimension(640, 440));
    this.setMaximumSize(new Dimension(640, 440));
    this.setMinimumSize(new Dimension(640, 440));
    this.setResizable(false);
    this.setAlwaysOnTop(true);
    this.setTitle(bundle.getString("dlgDisplayTitle") + this.intFrame.getPostpModel().getLabel());
    // this.setLocationRelativeTo(this.intFrame.getOwner());
    this.setLocation(0, 0);
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);
    getContentPane().setLayout(null);
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    mainPanel = new JPanel();
    mainPanel.setLayout(null);
    mainPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgDisplayBorder")));

    // Setting the meshPanel
    meshPanel = new JPanel();
    meshPanel.setLayout(null);
    meshPanel.setBorder(BorderFactory.createTitledBorder(new LineBorder(new Color(204, 204, 204), 1, true),
        bundle.getString("dlgDisplayMesh")));

    meshOnOffCheckBox = new JCheckBox();
    meshOnOffCheckBox.setText(bundle.getString("dlgDisplayMeshOnOff"));
    meshPanel.add(meshOnOffCheckBox);
    meshOnOffCheckBox.setBounds(10, 20, 200, 15);

    meshStateOnOffCheckBox = new JCheckBox();
    meshStateOnOffCheckBox.setText(bundle.getString("dlgDisplayMeshStateOnOff"));
    meshPanel.add(meshStateOnOffCheckBox);
    meshStateOnOffCheckBox.setBounds(305, 20, 250, 15);

    // Setting the nodesAndGaussPanel
    nodesAndGaussPanel = new JPanel();
    nodesAndGaussPanel.setLayout(null);
    nodesAndGaussPanel.setBorder(BorderFactory.createTitledBorder(new LineBorder(new Color(204, 204, 204), 1, true),
        bundle.getString("dlgDisplayNodesDegenerationBorder")));

    nodesOnOffCheckBox = new JCheckBox();
    nodesOnOffCheckBox.setText(bundle.getString("dlgDisplayNodesOnOff"));
    nodesAndGaussPanel.add(nodesOnOffCheckBox);
    nodesOnOffCheckBox.setBounds(10, 20, 200, 15);

    nodesCoordsCheckBox = new JCheckBox();
    nodeLabelsCheckBox = new JCheckBox();
    nodeLabelsCheckBox.setText(bundle.getString("dlgDisplayNodeLabelsOnOff"));
    nodesAndGaussPanel.add(nodeLabelsCheckBox);
    nodeLabelsCheckBox.setBounds(10, 40, 200, 15);

    nodesCoordsCheckBox.setText(bundle.getString("dlgDisplayNodeCoordsOnOff"));
    nodesAndGaussPanel.add(nodesCoordsCheckBox);
    nodesCoordsCheckBox.setBounds(10, 60, 250, 15);

    nodeStatesCheckBox = new JCheckBox();
    nodeStatesCheckBox.setText(bundle.getString("dlgDisplayNodesStateOnOff"));
    nodesAndGaussPanel.add(nodeStatesCheckBox);
    nodeStatesCheckBox.setBounds(305, 20, 200, 15);

    gaussMarksOnOffCheckBox = new JCheckBox();
    gaussMarksOnOffCheckBox.setText(bundle.getString("dlgDisplayGaussMarksOnOff"));
    nodesAndGaussPanel.add(gaussMarksOnOffCheckBox);
    gaussMarksOnOffCheckBox.setBounds(305, 40, 250, 15);

    // Setting the elementPanel
    elementsPanel = new JPanel();
    elementsPanel.setLayout(null);
    elementsPanel.setBorder(BorderFactory.createTitledBorder(new LineBorder(new Color(204, 204, 204), 1, true),
        bundle.getString("dlgDisplayElementsBorder")));

    elementsLabelsCheckBox = new JCheckBox();
    elementsLabelsCheckBox.setText("Labels On/Off");
    elementsPanel.add(elementsLabelsCheckBox);
    elementsLabelsCheckBox.setBounds(10, 20, 140, 15);

    elementsMaterialsCheckBox = new JCheckBox();
    elementsMaterialsCheckBox.setText("Materials On/Off");
    elementsPanel.add(elementsMaterialsCheckBox);
    elementsMaterialsCheckBox.setBounds(150, 20, 140, 15);

    elementsFaceBlendedCheckBox = new JCheckBox();
    elementsFaceBlendedCheckBox.setText("Face Blend On/Off");
    elementsPanel.add(elementsFaceBlendedCheckBox);
    elementsFaceBlendedCheckBox.setBounds(10, 40, 140, 15);

    elementsEdgeBlendedCheckBox = new JCheckBox();
    elementsEdgeBlendedCheckBox.setText("Edge Blend On/Off");
    elementsPanel.add(elementsEdgeBlendedCheckBox);
    elementsEdgeBlendedCheckBox.setBounds(150, 40, 140, 15);

    fillOnOffCheckBox = new JCheckBox();
    fillOnOffCheckBox.setText(bundle.getString("dlgDisplayFillOnOff"));
    elementsPanel.add(fillOnOffCheckBox);
    fillOnOffCheckBox.setBounds(305, 20, 95, 15);

    fillStateOnOffCheckBox = new JCheckBox();
    fillStateOnOffCheckBox.setText(bundle.getString("dlgDisplayElementStateOnOff"));
    elementsPanel.add(fillStateOnOffCheckBox);
    fillStateOnOffCheckBox.setBounds(305, 40, 95, 15);

    elementsFaceStateBlendedCheckBox = new JCheckBox();
    elementsFaceStateBlendedCheckBox.setText("Face State Blend On/Off");
    elementsPanel.add(elementsFaceStateBlendedCheckBox);
    elementsFaceStateBlendedCheckBox.setBounds(400, 20, 160, 15);

    elementsEdgeStateBlendedCheckBox = new JCheckBox();
    elementsEdgeStateBlendedCheckBox.setText("Edge State Blend On/Off");
    elementsPanel.add(elementsEdgeStateBlendedCheckBox);
    elementsEdgeStateBlendedCheckBox.setBounds(400, 40, 160, 15);

    // Setting resultsPanel
    resultsPanel = new JPanel();
    resultsPanel.setLayout(null);
    resultsPanel.setBorder(BorderFactory.createTitledBorder(new LineBorder(new Color(204, 204, 204), 1, true),
        bundle.getString("dlgDisplayResultsBorder")));

    meshContoursCheckBox = new JCheckBox();
    meshContoursCheckBox.setText(bundle.getString("dlgDisplayMeshContoursOnOff"));
    resultsPanel.add(meshContoursCheckBox);
    meshContoursCheckBox.setBounds(10, 20, 250, 15);

    meshContoursStateCheckBox = new JCheckBox();
    meshContoursStateCheckBox.setText(bundle.getString("dlgDisplayMeshStateContoursOnOff"));
    resultsPanel.add(meshContoursStateCheckBox);
    meshContoursStateCheckBox.setBounds(10, 40, 295, 15);

    discontinuosContoursCheckBox = new JCheckBox();
    discontinuosContoursCheckBox.setText(bundle.getString("dlgDisplayDiscontinuosContoursOnOff"));
    resultsPanel.add(discontinuosContoursCheckBox);
    discontinuosContoursCheckBox.setBounds(305, 20, 250, 15);

    rangeScaleCheckBox = new JCheckBox();
    rangeScaleCheckBox.setText(bundle.getString("dlgDisplayScaleOnOff"));
    resultsPanel.add(rangeScaleCheckBox);
    rangeScaleCheckBox.setBounds(305, 40, 250, 15);

    // Settings the attributePanel
    attributesPanel = new JPanel();
    attributesPanel.setLayout(null);
    attributesPanel.setBorder(BorderFactory.createTitledBorder(new LineBorder(new Color(204, 204, 204), 1, true),
        bundle.getString("dlgDisplayAttributesBorder")));

    nodalsLoadsCheckBox = new JCheckBox();
    nodalsLoadsCheckBox.setText(bundle.getString("dlgDisplayNodalLoadsOnOff"));
    attributesPanel.add(nodalsLoadsCheckBox);
    nodalsLoadsCheckBox.setBounds(10, 20, 250, 15);

    elementsLoadsCheckBox = new JCheckBox();
    elementsLoadsCheckBox.setText(bundle.getString("dlgDisplayElementLoadsOnOff"));
    attributesPanel.add(elementsLoadsCheckBox);
    elementsLoadsCheckBox.setBounds(10, 40, 250, 15);

    restraintsCheckBox = new JCheckBox();
    restraintsCheckBox.setText(bundle.getString("dlgDisplayRestraintsOnOff"));
    attributesPanel.add(restraintsCheckBox);
    restraintsCheckBox.setBounds(305, 20, 250, 15);

    restraintsStateCheckBox = new JCheckBox();
    restraintsStateCheckBox.setText(bundle.getString("dlgDisplayRestraintsStateOnOff"));
    attributesPanel.add(restraintsStateCheckBox);
    restraintsStateCheckBox.setBounds(305, 40, 300, 15);

    // Setting the mainPanel
    mainPanel.add(meshPanel);
    meshPanel.setBounds(5, 20, 610, 40);

    mainPanel.add(nodesAndGaussPanel);
    nodesAndGaussPanel.setBounds(5, 60, 610, 90);

    mainPanel.add(elementsPanel);
    elementsPanel.setBounds(5, 150, 610, 70);

    mainPanel.add(resultsPanel);
    resultsPanel.setBounds(5, 220, 610, 70);

    mainPanel.add(attributesPanel);
    attributesPanel.setBounds(5, 290, 610, 60);

    getContentPane().add(mainPanel);
    mainPanel.setBounds(5, 0, 620, 360);

    // Setting the buttons
    viewButton = new JButton();
    viewButton.setText(bundle.getString("dlgDisplayView"));
    getContentPane().add(viewButton);
    viewButton.setBounds(110, 365, 80, 25);

    okButton = new JButton();
    okButton.setText(bundle.getString("dlgOK1"));
    getContentPane().add(okButton);
    okButton.setBounds(195, 365, 80, 25);

    viewButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        view();
      }
    });

    okButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        view();
        close(event);
      }
    });

    setUp();

  }

  /**
   * The method dispose the dialog.
   * 
   * @param event the event
   */
  public void close(ActionEvent event) {
    this.setVisible(false);
    this.dispose();
  }

  /**
   * View method.
   */
  private void view() {
    this.state.getMeshVisualizable().setMeshOnOff(this.meshOnOffCheckBox.isSelected());
    this.state.getMeshVisualizable().setMeshStateOnOff(this.meshStateOnOffCheckBox.isSelected());
    this.state.getEdgeVisualizable().setIsOn(this.meshOnOffCheckBox.isSelected());
    this.state.getEdgeStateVisualizable().setIsOn(this.meshStateOnOffCheckBox.isSelected());
    this.state.getVertexVisualizable().setIsOn(this.nodesOnOffCheckBox.isSelected());
    this.state.getVertexStateVisualizable().setIsOn(this.nodeStatesCheckBox.isSelected());
    this.state.getVertexVisualizable().setLabelOn(this.nodeLabelsCheckBox.isSelected());
    this.state.getVertexVisualizable().setCoordsOn(this.nodesCoordsCheckBox.isSelected());
    this.state.getRestraintsVisualizable().setIsOn(this.restraintsCheckBox.isSelected());
    this.state.getRestraintsStateVisualizable().setIsOn(this.restraintsStateCheckBox.isSelected());
    this.state.getNodalLoadVisualizable().setIsOn(this.nodalsLoadsCheckBox.isSelected());
    this.state.getElementLoadVisualizable().setIsOn(this.elementsLoadsCheckBox.isSelected());

    this.state.getDegenerationVisualizable().setIsOn(this.gaussMarksOnOffCheckBox.isSelected());

    this.state.getFaceVisualizable().setLabelOn(this.elementsLabelsCheckBox.isSelected());
    this.state.getFaceVisualizable().setBlend(this.elementsFaceBlendedCheckBox.isSelected());
    this.state.getEdgeVisualizable().setBlend(this.elementsEdgeBlendedCheckBox.isSelected());
    this.state.getFaceStateVisualizable().setBlend(this.elementsFaceStateBlendedCheckBox.isSelected());
    this.state.getEdgeStateVisualizable().setBlend(this.elementsEdgeStateBlendedCheckBox.isSelected());
    this.state.getMaterialsVisualizable().setIsOn(this.elementsMaterialsCheckBox.isSelected());

    if (this.fillOnOffCheckBox.isSelected()) {
      this.state.getFaceVisualizable().setFillType("Transparent");
    } else {
      this.state.getFaceVisualizable().setFillType("NONE");
    }

    if (this.fillStateOnOffCheckBox.isSelected()) {
      this.state.getFaceStateVisualizable().setFillType("Transparent");
    } else {
      this.state.getFaceStateVisualizable().setFillType("NONE");
    }

    this.state.getElementsPlotContoursViewState().setContourOnOff(this.meshContoursCheckBox.isSelected());
    this.state.getElementsPlotContoursViewState().setContourMeshStateOnOff(this.meshContoursStateCheckBox.isSelected());
    this.state.getScaleColorsViewState().setScaleContoursOnOff(this.rangeScaleCheckBox.isSelected());
    this.state.getNodalsPlotContoursViewState().setContourOnOff(this.meshContoursCheckBox.isSelected());
    this.state.getNodalsPlotContoursViewState().setContourMeshStateOnOff(this.meshContoursCheckBox.isSelected());
    this.state.getNodalsPlotContoursViewState().setContourMeshStateOnOff(this.meshContoursStateCheckBox.isSelected());
    this.state.getScaleColorsViewState().setScaleContoursOnOff(this.rangeScaleCheckBox.isSelected());
    this.state.getElementsPlotContoursViewState()
        .setDiscontinuosContourOnOff(this.discontinuosContoursCheckBox.isSelected());

    // if (this.meshContoursCheckBox.isSelected() ||
    // this.meshContoursStateCheckBox.isSelected() ||
    // this.rangeScaleCheckBox.isSelected()) {
    // if (this.state.getElementsPlotContoursViewState().isOn()) {
    // this.state.getElementsPlotContoursViewState().setContourOnOff(this.meshContoursCheckBox.isSelected());
    // this.state.getElementsPlotContoursViewState().setContourMeshStateOnOff(this.meshContoursStateCheckBox.isSelected());
    // this.state.getScaleColorsViewState().setScaleContoursOnOff(this.rangeScaleCheckBox.isSelected());
    // }
    // if (this.state.getNodalsPlotContoursViewState().isOn()) {
    // this.state.getNodalsPlotContoursViewState().setContourOnOff(this.meshContoursCheckBox.isSelected());
    // this.state.getNodalsPlotContoursViewState().setContourMeshStateOnOff(this.meshContoursStateCheckBox.isSelected());
    // this.state.getScaleColorsViewState().setScaleContoursOnOff(this.rangeScaleCheckBox.isSelected());
    // }
    // if (this.state.getElementsPlotContoursViewState().isOn()) {
    // this.state.getElementsPlotContoursViewState().setDiscontinuosContourOnOff(this.discontinuosContoursCheckBox.isSelected());
    // }
    // } else {
    // this.state.getElementsPlotContoursViewState().setDiscontinuosContourOnOff(this.discontinuosContoursCheckBox.isSelected());
    // this.state.getElementsPlotContoursViewState().setContourOnOff(this.meshContoursCheckBox.isSelected());
    // this.state.getElementsPlotContoursViewState().setContourMeshStateOnOff(this.meshContoursStateCheckBox.isSelected());
    // this.state.getScaleColorsViewState().setScaleContoursOnOff(this.rangeScaleCheckBox.isSelected());
    // this.state.getNodalsPlotContoursViewState().setContourOnOff(this.meshContoursCheckBox.isSelected());
    // this.state.getNodalsPlotContoursViewState().setContourMeshStateOnOff(this.meshContoursStateCheckBox.isSelected());
    // this.state.getScaleColorsViewState().setScaleContoursOnOff(this.rangeScaleCheckBox.isSelected());
    // }

    // Setar os atributos nodais
    ((IView) this.intFrame.getView()).getDrawingArea().recompose();
    ((IView) this.intFrame.getView()).getDrawingArea().display();
    this.intFrame.setInternalFrame();
  }

  /**
   * Set up method.
   */
  private void setUp() {
    this.meshOnOffCheckBox.setSelected(this.state.getMeshVisualizable().isMeshOnOff());
    this.meshStateOnOffCheckBox.setSelected(this.state.getMeshVisualizable().isMeshStateOnOff());
    this.nodesOnOffCheckBox.setSelected(this.state.getVertexVisualizable().isOn());
    this.nodeStatesCheckBox.setSelected(this.state.getVertexStateVisualizable().isOn());
    this.nodeLabelsCheckBox.setSelected(this.state.getVertexVisualizable().isLabelOn());
    this.nodesCoordsCheckBox.setSelected(this.state.getVertexVisualizable().isCoordsOn());
    this.restraintsCheckBox.setSelected(this.state.getRestraintsVisualizable().isOn());
    this.restraintsStateCheckBox.setSelected(this.state.getRestraintsStateVisualizable().isOn());
    this.nodalsLoadsCheckBox.setSelected(this.state.getNodalLoadVisualizable().isOn());
    this.gaussMarksOnOffCheckBox.setSelected(this.state.getDegenerationVisualizable().isOn());
    // this.gaussMeshOnOffCheckBox.setSelected(this.state.getDegenerationVisualizable().isMeshOn(
    // ));
    this.elementsLabelsCheckBox.setSelected(this.state.getFaceVisualizable().isLabelOn());
    this.elementsLoadsCheckBox.setSelected(this.state.getElementLoadVisualizable().isOn());

    this.elementsEdgeBlendedCheckBox.setSelected(this.state.getEdgeVisualizable().isBlend());
    this.elementsFaceBlendedCheckBox.setSelected(this.state.getFaceVisualizable().isBlend());
    this.elementsMaterialsCheckBox.setSelected(this.state.getMaterialsVisualizable().isOn());

    this.elementsFaceStateBlendedCheckBox.setSelected(this.state.getFaceStateVisualizable().isBlend());
    this.elementsEdgeStateBlendedCheckBox.setSelected(this.state.getEdgeStateVisualizable().isBlend());

    if (this.state.getFaceVisualizable().getFillType() == "Transparent"
        || this.state.getFaceVisualizable().getFillType() == "Opaque") {
      this.fillOnOffCheckBox.setSelected(true);
    }

    if (this.state.getFaceStateVisualizable().getFillType() == "Transparent"
        || this.state.getFaceStateVisualizable().getFillType() == "Opaque") {
      this.fillStateOnOffCheckBox.setSelected(true);
    }

    if (this.state.getElementsPlotContoursViewState().isOn()) {
      this.meshContoursCheckBox.setSelected(this.state.getElementsPlotContoursViewState().isContourOnOff());
      this.meshContoursStateCheckBox
          .setSelected(this.state.getElementsPlotContoursViewState().isContourMeshStateOnOff());
      this.rangeScaleCheckBox.setSelected(this.state.getScaleColorsViewState().isScaleContoursOnOff());
    }
    if (this.state.getNodalsPlotContoursViewState().isOn()) {
      this.meshContoursCheckBox.setSelected(this.state.getNodalsPlotContoursViewState().isContourOnOff());
      this.meshContoursStateCheckBox.setSelected(this.state.getNodalsPlotContoursViewState().isContourMeshStateOnOff());
      this.rangeScaleCheckBox.setSelected(this.state.getScaleColorsViewState().isScaleContoursOnOff());
    }
    if (this.state.getElementsPlotContoursViewState().isOn()) {
      this.discontinuosContoursCheckBox
          .setSelected(this.state.getElementsPlotContoursViewState().isDiscontinuosContourOnOff());
      this.rangeScaleCheckBox.setSelected(this.state.getScaleColorsViewState().isScaleContoursOnOff());
    }

  }

} // end of this class
