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
import br.ufmg.dees.insane.commons.view.TwoPanelsTable;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.parser.combinations.FramedStaticLinearAnalysis;
import br.ufmg.dees.insane.parser.combinations.PlaneStaticAnalysis;
import br.ufmg.dees.insane.parser.combinations.PlateStaticLinearAnalysis;
import br.ufmg.dees.insane.ui.rich.attributes.InternalInterfaceAttributes;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/**
 * This class represents a dialog to set node attributes.
 * 
 * @author Carlos Vilela, Roque Pitangueira, Leandro Lopes
 * @since 1 September 2009 Last Update: December 2012
 */
public class NodeAttributesDialog extends JDialog implements ActionListener, ChangeListener {

  private static final long serialVersionUID = 1L;

  private JButton btnAcceptEnrichment;
  private JButton btnModifyEnrichment;
  private JButton btnCancel;
  private JButton btnOk;

  private TwoPanelsTable tableRestraints;
  private TwoPanelsTable tableSprings;
  private TwoPanelsTable tablePre;
  private TwoPanelsTable tableMass;
  private TwoPanelsTable tableConstraints;
  private TwoPanelsTable tableAngles;
  private TwoPanelsTable tableEnrichment;

  private JComboBox<String> comboCS;

  private/* General */InternalInterfaceAttributes intFrame;
  private int w;
  private Container container;
  private JTabbedPane tabbedPane;
  private ResourceBundle bundle;
  private ResourceBundle bundle2;
  private HalfEdgeDataStructure dataStructure;
  private LinkedList<Vertex> vertexList;
  private Combinable combinable;
  private ArrayList<String> leftList;

  private static Dimension dimPanelImg = new Dimension(160, 190);
  private static Dimension dimButtons = new Dimension(100, 25);

  private String panelGFEMEnrichmentName = "panelGFEMEnrichment";

  // ****************************************************************************

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterfaceAttributes
   * @param vertexList ArrayList of Vertex
   */
  public NodeAttributesDialog(/* General */InternalInterfaceAttributes parent,
      LinkedList<Vertex> vertexList) {
    this.intFrame = parent;
    this.vertexList = vertexList;
    this.combinable = intFrame.getCombinable();
    this.dataStructure = ((IView) intFrame.getView()).getController().getModel();
    this.leftList = combinable.getAnalysisModelDOFLabels().getPointValue();

    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.UiRichPrep",
        intFrame.getOwner().getLocale());
    this.bundle2 = ResourceBundle.getBundle("br.ufmg.dees.insane.ui.rich.mesh.langpack.UiRichMeshJOGL",
        intFrame.getOwner().getLocale());
    this.w = 575;
    init();
    this.setDimensionComponent(this, new Dimension(w, 335));
    this.setLocationRelativeTo((InsaneInterface) intFrame.getOwner());
    this.setResizable(false);
    this.setModal(true);
    this.validate();
    this.setVisible(false);
    this.setTitle(bundle2.getString("dlgNodeAttTitle"));
  }

  // ****************************************************************************

  /** Initializes the components of the dialog. */
  public void init() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    tabbedPane = new JTabbedPane();
    this.setDimensionComponent(tabbedPane, new Dimension(480, 215));
    tabbedPane.add(bundle.getString("dlgNodeAttr_msg1"), getTabRestraints());
    tabbedPane.add(bundle.getString("dlgNodeAttr_msg2"), getTabSprings());
    if (!(combinable instanceof FramedStaticLinearAnalysis)
        && !(combinable instanceof PlaneStaticAnalysis)
        && !(combinable instanceof PlateStaticLinearAnalysis)) {
      tabbedPane.add(bundle.getString("dlgNodeAttr_msg3"), getTabMass());
      tabbedPane.add(bundle.getString("dlgNodeAttr_msg4"), getTabConstraints());
    }
    tabbedPane.add(bundle.getString("dlgNodeAttr_msg5"), getTabPreDisplacements());
    if (combinable.getAnalysisModelLabel().equalsIgnoreCase("PlaneFrame")
        || combinable.getAnalysisModelLabel().equalsIgnoreCase("PlaneTruss")) {
      tabbedPane.add(bundle.getString("dlgNodeAttr_msg6"), getTabAngle());
    }

    if (!(combinable instanceof FramedStaticLinearAnalysis)
        && !(combinable instanceof PlaneStaticAnalysis)
        && !(combinable instanceof PlateStaticLinearAnalysis)) {
      tabbedPane.add(bundle.getString("dlgNodeAttr_msg44"), getTabEnrichment());
    }

    if (combinable instanceof PlaneStaticAnalysis) {
      tabbedPane.add("GFEM Enrichment", getTabGFEMEnrichment());
    }

    container = getContentPane();
    container.add(BorderLayout.NORTH, tabbedPane);
    container.add(BorderLayout.CENTER, getAnalysisPanel());
    container.add(BorderLayout.SOUTH, this.getPanelButtons());
  }

  // ****************************************************************************

  /**
   * Returns the analysis model panel.
   * 
   * @return elemAnalysisPanel
   */
  private JPanel getAnalysisPanel() {

    Dimension dimAnalysisPanel = new Dimension(w, 45);
    Dimension dimTxtf = new Dimension(w - 20, 20);

    JPanel elemAnalysisPanel = new JPanel();
    elemAnalysisPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    elemAnalysisPanel
        .setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgAnalysis_msg0")));
    this.setDimensionComponent(elemAnalysisPanel, dimAnalysisPanel);

    JLabel label = new JLabel(combinable.getAnalysisModelLabel());
    this.setDimensionComponent(label, dimTxtf);

    elemAnalysisPanel.add(label);

    return elemAnalysisPanel;
  }

  // ****************************************************************************

  /**
   * Return the tab Restraints.
   * 
   * @return panelRestraints
   */
  private JPanel getTabRestraints() {
    JPanel panelRestraints = new JPanel();
    panelRestraints.setLayout(new BoxLayout(panelRestraints, BoxLayout.X_AXIS));
    this.setDimensionComponent(panelRestraints, new Dimension(w, 190));

    ImageIcon img = new ImageIcon(
        ClassLoader.getSystemResource("br/ufmg/dees/insane/images/NodeAtt-01.gif"));
    panelRestraints.add(getImagePanel(img));

    tableRestraints = new TwoPanelsTable(panelRestraints, leftList,
        TwoPanelsTable.COMPONENT_JCHECKBOX, 200);
    tableRestraints.setHeader(bundle2.getString("dlgNodeAttRestraintDirection"),
        bundle2.getString("value"));
    tableRestraints.setColors(Color.BLACK, Color.GREEN);
    tableRestraints.enable();

    for (int i = 0; i < leftList.size(); i++) {
      try {
        if ((Boolean) dataStructure.getVertex(vertexList.get(0).getId())
            .getValue("RESTRAINTS-" + leftList.get(i))) {
          tableRestraints.setComponentValue(i, true);
        } else {
          tableRestraints.setComponentValue(i, false);
        }
      } catch (NullPointerException e) {
        tableRestraints.setComponentValue(i, false);
      }
    }

    return panelRestraints;
  }

  // ****************************************************************************

  /**
   * Return the tab Springs.
   * 
   * @return panelSprings
   */
  private JPanel getTabSprings() {
    JPanel panelSprings = new JPanel();
    panelSprings.setLayout(new BoxLayout(panelSprings, BoxLayout.X_AXIS));
    this.setDimensionComponent(panelSprings, new Dimension(w, 190));

    ImageIcon img = new ImageIcon(
        ClassLoader.getSystemResource("br/ufmg/dees/insane/images/NodeSpringIcon1.gif"));
    panelSprings.add(getImagePanel(img));

    tableSprings = new TwoPanelsTable(panelSprings, leftList, TwoPanelsTable.COMPONENT_JTEXTFIELD,
        200);
    tableSprings.setHeader(bundle2.getString("dlgNodeAttSpringDirection"),
        bundle2.getString("value"));
    tableSprings.setColors(Color.BLACK, Color.GREEN);
    tableSprings.enable();

    for (int i = 0; i < leftList.size(); i++) {
      if ((dataStructure.getVertex(vertexList.get(0).getId()).getValue("SPRING-" + leftList.get(i))
          + "").equals("null")) {
        tableSprings.setComponentValue(i, "0.0");
      } else {
        tableSprings.setComponentValue(i, (dataStructure.getVertex(vertexList.get(0).getId())
            .getValue("SPRING-" + leftList.get(i))));
      }
    }

    return panelSprings;
  }

  // ****************************************************************************

  /**
   * Return the tab PreDisp.
   * 
   * @return panelPreDisp
   */
  private JPanel getTabPreDisplacements() {
    JPanel panelPreDisp = new JPanel();
    panelPreDisp.setLayout(new BoxLayout(panelPreDisp, BoxLayout.X_AXIS));
    this.setDimensionComponent(panelPreDisp, new Dimension(w, 190));

    ImageIcon img = new ImageIcon(
        ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PreDisp-NOVO.gif"));
    panelPreDisp.add(getImagePanel(img));

    tablePre = new TwoPanelsTable(panelPreDisp, leftList, TwoPanelsTable.COMPONENT_JTEXTFIELD, 200);
    tablePre.setHeader(bundle2.getString("dlgNodeAttPreDispDirection"), bundle2.getString("value"));
    tablePre.setColors(Color.BLACK, Color.GREEN);
    tablePre.enable();

    for (int i = 0; i < leftList.size(); i++) {
      if ((dataStructure.getVertex(vertexList.get(0).getId())
          .getValue("PREDISPLACEMENT-" + leftList.get(i)) + "").equals("null")) {
        tablePre.setComponentValue(i, "0.0");
      } else {
        tablePre.setComponentValue(i, (dataStructure.getVertex(vertexList.get(0).getId())
            .getValue("PREDISPLACEMENT-" + leftList.get(i))));
      }
    }

    return panelPreDisp;
  }

  // ****************************************************************************

  /**
   * Return the tab Mass.
   * 
   * @return panelMass
   */
  private JPanel getTabMass() {
    JPanel panelMass = new JPanel();
    panelMass.setLayout(new BoxLayout(panelMass, BoxLayout.X_AXIS));
    this.setDimensionComponent(panelMass, new Dimension(w, 190));

    ImageIcon img = new ImageIcon(
        ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    panelMass.add(getImagePanel(img));

    tableMass = new TwoPanelsTable(panelMass, leftList, TwoPanelsTable.COMPONENT_JTEXTFIELD, 200);
    tableMass.setHeader(bundle2.getString("dlgNodeAttMassDirection"), bundle2.getString("value"));
    tableMass.setColors(Color.BLACK, Color.GREEN);
    tableMass.enable();

    for (int i = 0; i < leftList.size(); i++) {
      if ((dataStructure.getVertex(vertexList.get(0).getId()).getValue("MASS-" + leftList.get(i))
          + "").equals("null")) {
        tableMass.setComponentValue(i, "0.0");
      } else {
        tableMass.setComponentValue(i, (dataStructure.getVertex(vertexList.get(0).getId())
            .getValue("MASS-" + leftList.get(i))));
      }
    }

    return panelMass;
  }

  // ****************************************************************************

  /**
   * Return the tab Constraints.
   * 
   * @return panelConstraints
   */
  private JPanel getTabConstraints() {
    JPanel panelConstraints = new JPanel();
    panelConstraints.setLayout(new BoxLayout(panelConstraints, BoxLayout.X_AXIS));
    this.setDimensionComponent(panelConstraints, new Dimension(w, 190));

    ImageIcon img = new ImageIcon(
        ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    panelConstraints.add(getImagePanel(img));

    tableConstraints = new TwoPanelsTable(panelConstraints, leftList,
        TwoPanelsTable.COMPONENT_JTEXTFIELD, 200);
    tableConstraints.setHeader(bundle2.getString("dlgNodeAttConstraintDirection"),
        bundle2.getString("value"));
    tableConstraints.setColors(Color.BLACK, Color.GREEN);
    tableConstraints.enable();

    for (int i = 0; i < leftList.size(); i++) {
      if ((dataStructure.getVertex(vertexList.get(0).getId())
          .getValue("CONSTRAINT-" + leftList.get(i)) + "").equals("null")) {
        tableConstraints.setComponentValue(i, "0.0");
      } else {
        tableConstraints.setComponentValue(i, (dataStructure.getVertex(vertexList.get(0).getId())
            .getValue("CONSTRAINT-" + leftList.get(i))));
      }
    }

    return panelConstraints;
  }

  // ****************************************************************************

  /**
   * Return the tab Angle.
   * 
   * @return panelAngle
   */
  private JPanel getTabAngle() {
    JPanel panelAngle = new JPanel();
    panelAngle.setLayout(new BoxLayout(panelAngle, BoxLayout.X_AXIS));
    this.setDimensionComponent(panelAngle, new Dimension(w, 190));

    ImageIcon img = new ImageIcon(
        ClassLoader.getSystemResource("br/ufmg/dees/insane/images/NodeAngle64-NOVO.gif"));
    panelAngle.add(getImagePanel(img));

    ArrayList<String> list = new ArrayList<String>();
    list.add("x / X");
    list.add("y / Y");
    list.add("z / Z");

    tableAngles = new TwoPanelsTable(panelAngle, list, TwoPanelsTable.COMPONENT_JTEXTFIELD, 200);
    tableAngles.setHeader(bundle2.getString("dlgNodeAttAngleDirection"),
        bundle2.getString("value"));
    tableAngles.setColors(Color.BLACK, Color.GREEN);
    tableAngles.enable();

    if ((dataStructure.getVertex(vertexList.get(0).getId()).getValue("ANGLE-X") + "")
        .equals("null")) {
      tableAngles.setComponentValue(0, "0.0");
    } else {
      tableAngles.setComponentValue(0,
          (dataStructure.getVertex(vertexList.get(0).getId()).getValue("ANGLE-X")));
    }

    if ((dataStructure.getVertex(vertexList.get(0).getId()).getValue("ANGLE-Y") + "")
        .equals("null")) {
      tableAngles.setComponentValue(1, "0.0");
    } else {
      tableAngles.setComponentValue(1,
          (dataStructure.getVertex(vertexList.get(0).getId()).getValue("ANGLE-Y")));
    }

    if ((dataStructure.getVertex(vertexList.get(0).getId()).getValue("ANGLE-Z") + "")
        .equals("null")) {
      tableAngles.setComponentValue(2, "0.0");
    } else {
      tableAngles.setComponentValue(2,
          (dataStructure.getVertex(vertexList.get(0).getId()).getValue("ANGLE-Z")));
    }

    return panelAngle;
  }

  // ****************************************************************************

  /**
   * Return the tab Enrichment.
   * 
   * @return panelEnrichment
   */
  private JPanel getTabEnrichment() {
    JPanel panelEnrichment = new JPanel();
    panelEnrichment.setLayout(new BoxLayout(panelEnrichment, BoxLayout.X_AXIS));
    this.setDimensionComponent(panelEnrichment, new Dimension(w, 190));

    ImageIcon img = new ImageIcon(
        ClassLoader.getSystemResource("br/ufmg/dees/insane/images/NodeAtt-01.gif"));
    panelEnrichment.add(getImagePanel(img));

    tableEnrichment = new TwoPanelsTable(panelEnrichment, leftList,
        TwoPanelsTable.COMPONENT_JCHECKBOX, 200);
    tableEnrichment.setHeader(bundle2.getString("dlgNodeAttEnrichmentType"),
        bundle2.getString("value"));
    tableEnrichment.setColors(Color.BLACK, Color.GREEN);
    tableEnrichment.enable();

    for (int i = 0; i < leftList.size(); i++) {
      try {
        if ((Boolean) dataStructure.getVertex(vertexList.get(0).getId())
            .getValue("ENRICHMENT-" + leftList.get(i))) {
          tableEnrichment.setComponentValue(i, true);
        } else {
          tableEnrichment.setComponentValue(i, false);
        }
      } catch (NullPointerException e) {
        tableEnrichment.setComponentValue(i, false);
      }
    }

    return panelEnrichment;
  }

  // ****************************************************************************

  /**
   * Return the tab GFEMEnrichment.
   * 
   * @return panelEnrichment
   */
  private JPanel getTabGFEMEnrichment() {
    JPanel panelGFEMEnrichment = new JPanel();
    panelGFEMEnrichment.setName(panelGFEMEnrichmentName);
    panelGFEMEnrichment.setLayout(new BoxLayout(panelGFEMEnrichment, BoxLayout.X_AXIS));
    this.setDimensionComponent(panelGFEMEnrichment, new Dimension(w, 190));
    ArrayList<String> idEnrichmentsList = combinable.getEnrichmentsKeys();

    ImageIcon img = new ImageIcon(
        ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    panelGFEMEnrichment.add(getImagePanel(img));

    JPanel panelC1 = new JPanel();
    Dimension dimPanelC1 = new Dimension(270, 190);
    this.setDimensionComponent(panelC1, dimPanelC1);

    JLabel label1 = new JLabel();
    label1.setText("Choose the node's enrichment:");

    comboCS = new JComboBox<String>();
    Dimension dimComboBox = new Dimension(250, 25);
    comboCS.setAutoscrolls(true);
    comboCS.setBackground(Color.white);
    comboCS.setForeground(Color.black);

    comboCS.addItem("No enrichment.");
    for (int i = 0; i < idEnrichmentsList.size(); i++) {
      comboCS.addItem(idEnrichmentsList.get(i));
    }
    if (comboCS.getItemCount() == 0) {
      comboCS.addItem("No enrichment to select!");
      comboCS.setSelectedIndex(0);
    } else {
      if (vertexList.get(0).getValues().containsKey("ENRICHMENT_TYPE")) {
        comboCS.setSelectedItem(
            ((EnrichmentType) vertexList.get(0).getValues().get("ENRICHMENT_TYPE")).getLabel());
      } else {
        comboCS.setSelectedItem(0);
      }
    }

    comboCS.setPreferredSize(dimComboBox);
    comboCS.setEnabled(false);

    btnAcceptEnrichment = new JButton(bundle2.getString("accept"));
    this.setDimensionComponent(btnAcceptEnrichment, dimButtons);
    btnAcceptEnrichment.addActionListener(this);
    btnAcceptEnrichment.setEnabled(false);

    btnModifyEnrichment = new JButton(bundle2.getString("modify"));
    this.setDimensionComponent(btnModifyEnrichment, dimButtons);
    btnModifyEnrichment.addActionListener(this);
    btnModifyEnrichment.setEnabled(true);

    JPanel panelButtons = new JPanel();
    this.setDimensionComponent(panelButtons, new Dimension(270, 35));
    panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 25, 3));

    panelButtons.add(btnAcceptEnrichment);
    panelButtons.add(btnModifyEnrichment);

    // warnings
    JLabel warning1 = new JLabel();
    warning1.setText("If no node is selected, all will be considered selected.");
    warning1.setFont(new Font("Arial", Font.ITALIC, 9));

    JLabel warning2 = new JLabel();
    warning2.setText("If more than one node is selected when 'ok' from this tab,");
    warning2.setFont(new Font("Arial", Font.ITALIC, 9));

    JLabel warning3 = new JLabel();
    warning3.setText("only the nodal enrichment will be assigned, allowing");
    warning3.setFont(new Font("Arial", Font.ITALIC, 9));

    JLabel warning4 = new JLabel();
    warning4.setText("conservation of boundary conditions.");
    warning4.setFont(new Font("Arial", Font.ITALIC, 9));

    panelC1.add(label1);
    panelC1.add(comboCS);
    panelC1.add(panelButtons);
    panelC1.add(warning1);
    panelC1.add(warning2);
    panelC1.add(warning3);
    panelC1.add(warning4);

    panelGFEMEnrichment.add(panelC1);

    return panelGFEMEnrichment;
  }

  /**
   * Returns a panel with a image.
   * 
   * @param img The ImageIcon
   * @return panelImage
   */
  private JPanel getImagePanel(ImageIcon img) {
    JPanel panelImage = new JPanel();
    this.setDimensionComponent(panelImage, dimPanelImg);
    panelImage.setBorder(BorderFactory.createLoweredBevelBorder());
    panelImage.setLayout(new GridLayout(1, 1, 2, 2));
    panelImage.add(new JLabel(img));

    return panelImage;
  }

  // ****************************************************************************

  /**
   * Returns the panel buttons.
   * 
   * @return panelButtons
   */
  private JPanel getPanelButtons() {
    btnOk = new JButton(bundle.getString("btnOk"));
    this.setDimensionComponent(btnOk, dimButtons);
    btnOk.addActionListener(this);
    getRootPane().setDefaultButton(btnOk);

    btnCancel = new JButton(bundle.getString("btnCancel"));
    this.setDimensionComponent(btnCancel, dimButtons);
    btnCancel.addActionListener(this);

    JPanel panelButtons = new JPanel();
    this.setDimensionComponent(panelButtons, new Dimension(w, 35));
    panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 25, 3));

    panelButtons.add(btnOk);
    panelButtons.add(btnCancel);

    return panelButtons;
  }

  // ****************************************************************************

  /**
   * Sets the dimensions for the components.
   * 
   * @param comp The Component
   * @param dim The Dimension
   */
  private void setDimensionComponent(Component comp, Dimension dim) {
    comp.setSize(dim);
    comp.setPreferredSize(dim);
    comp.setMinimumSize(dim);
    comp.setMaximumSize(dim);
  }

  // ****************************************************************************

  /** {@inheritDoc} */
  public void actionPerformed(ActionEvent e) {

    if (e.getSource() == btnOk) {

      try {

        if (panelGFEMEnrichmentName.equals(this.getTabbedPane().getSelectedComponent().getName())
            && vertexList.size() > 1) {
          this.intFrame.getView().getController().deSelectAll();
          vertexList.clear();
        }

        ((IView) this.intFrame.getView()).getViewState().getSpringsVisualizable().setIsOn(true);

        for (int i = 0; i < vertexList.size(); i++) {

          for (int j = 0; j < this.combinable.getAnalysisModelDOFLabels().getSize(); j++) {

            String direction = this.combinable.getAnalysisModelDOFLabels().getPointValue(j);

            Boolean valueR = (Boolean) tableRestraints.getComponentValue(j);
            this.vertexList.get(i).setValue("RESTRAINTS-" + direction, valueR);

            Double valueS = (Double) tableSprings.getComponentValue(j);
            this.vertexList.get(i).setValue("SPRING-" + direction, valueS);

            Double valueP = (Double) tablePre.getComponentValue(j);
            this.vertexList.get(i).setValue("PREDISPLACEMENT-" + direction, valueP);

            if (!(combinable instanceof FramedStaticLinearAnalysis)
                && !(combinable instanceof PlaneStaticAnalysis)
                && !(combinable instanceof PlateStaticLinearAnalysis)) {
              Double valueM = (Double) tableMass.getComponentValue(j);
              this.vertexList.get(i).setValue("MASS-" + direction, valueM);

              Double valueC = (Double) tableConstraints.getComponentValue(j);
              this.vertexList.get(i).setValue("CONSTRAINT-" + direction, valueC);

              Boolean valueE = (Boolean) tableEnrichment.getComponentValue(j);
              this.vertexList.get(i).setValue("ENRICHMENT-" + direction, valueE);
            }
          }

          if (combinable.getAnalysisModelLabel().equalsIgnoreCase("PlaneFrame")
              || combinable.getAnalysisModelLabel().equalsIgnoreCase("PlaneTruss")) {
            Double valueAX = (Double) tableAngles.getComponentValue(0);
            this.vertexList.get(i).setValue("ANGLE-X", valueAX);

            Double valueAY = (Double) tableAngles.getComponentValue(1);
            this.vertexList.get(i).setValue("ANGLE-Y", valueAY);

            Double valueAZ = (Double) tableAngles.getComponentValue(2);
            this.vertexList.get(i).setValue("ANGLE-Z", valueAZ);
          }

        }

        ((IView) intFrame.getView()).getDrawingArea().recompose();
        ((IView) intFrame.getView()).getDrawingArea().display();
        this.dispose();

      } catch (NumberFormatException exc) {
        JOptionPane.showMessageDialog(this, bundle2.getString("dlgNodeAttWarning"),
            bundle2.getString("errorMessage"), JOptionPane.ERROR_MESSAGE);
      }

    } else if (e.getSource() == btnCancel) {

      ((IView) intFrame.getView()).getDrawingArea().recompose();
      ((IView) intFrame.getView()).getDrawingArea().display();
      this.dispose();

    } else if (e.getSource() == btnAcceptEnrichment) {

      try {
        btnCancel.setEnabled(true);
        btnOk.setEnabled(true);
        btnAcceptEnrichment.setEnabled(false);
        btnModifyEnrichment.setEnabled(true);
        comboCS.setEnabled(false);

        String enrichmentName = (String) this.comboCS.getSelectedItem();
        for (int i = 0; i < vertexList.size(); i++) {
          if (!enrichmentName.equals("No enrichment.")) {
            this.vertexList.get(i).setValue("ENRICHMENT_TYPE",
                combinable.getEnrichmentMap().get(enrichmentName));
          } else {
            if (this.vertexList.get(i).getValues().containsKey("ENRICHMENT_TYPE")) {
              this.vertexList.get(i).getValues().remove("ENRICHMENT_TYPE");
            }
          }
        }

      } catch (NumberFormatException exc2) {
        JOptionPane.showMessageDialog(this, bundle2.getString("dlgElementAttWarning"),
            bundle2.getString("errorMessage"), JOptionPane.ERROR_MESSAGE);
      }
    } else if (e.getSource() == btnModifyEnrichment) {

      btnCancel.setEnabled(false);
      btnOk.setEnabled(false);
      btnAcceptEnrichment.setEnabled(true);
      btnModifyEnrichment.setEnabled(false);
      comboCS.setEnabled(true);

    }

  }

  /** {@inheritDoc} */
  public void stateChanged(ChangeEvent e) {
  }

  /**
   * @return the tabbedPane
   */
  public JTabbedPane getTabbedPane() {
    return tabbedPane;
  }

}
