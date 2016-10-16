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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.ThreePanelsTableLRR;
import br.ufmg.dees.insane.commons.view.TwoPanelsTable;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.ui.rich.attributes.InternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.CreateNewLoadingCommand;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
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
 * This class represents a dialog to set element attributes.
 * 
 * @author Carlos Belem, Debora Cordeiro, Roque Pitangueira.
 * @since 5 August 2009 Last Update: December 2012
 */
public class ElementAttributesDialog extends JDialog implements ActionListener, ChangeListener {

  private static final long serialVersionUID = 1L;
  public static final int OK_OPTION = 0;
  public static final int CANCEL_OPTION = 1;
  private int optionButton = CANCEL_OPTION;

  private JButton btnOk;
  private JButton btnCancel;
  private JButton btnNewLoadingTemp;
  private JButton btnNewLoadingPS;
  private JButton btnNewLoadingEN;

  private JButton btnAcceptTemp;
  private JButton btnAcceptPS;
  private JButton btnAcceptEN;
  private JButton btnAcceptRelease;
  private JButton btnModifyTemp;
  private JButton btnModifyPS;
  private JButton btnModifyEN;
  private JButton btnModifyRelease;

  private TwoPanelsTable tableTemperature;
  private ThreePanelsTableLRR tableReleases;
  private ThreePanelsTableLRR tablePreStrains;
  private ThreePanelsTableLRR tableIniEq;

  private JComboBox<String> comboCS;
  private JComboBox<String> loadingsTemp;
  private JComboBox<String> loadingsPS;
  private JComboBox<String> loadingsEN;
  private JComboBox<String>[] loadingsArray;

  private/* General */InternalInterfaceAttributes intFrame;
  private int w;
  private Container container;
  private JTabbedPane tabbedPane;
  private ResourceBundle bundle;
  private ResourceBundle bundle2;
  private LinkedList<Edge> edgeList;
  private LinkedList<Face> faceList;
  private Combinable combinable;
  private HalfEdgeDataStructure dataStructure;
  private ArrayList<String> leftList;
  private ArrayList<String> leftListTemp;
  private ArrayList<String> loadingsID;

  private static Dimension dimPanelC1 = new Dimension(10, 20);
  private static Dimension dimPanelC2 = new Dimension(270, 240);
  private static Dimension dimPanelImg = new Dimension(160, 290);
  private static Dimension dimButtons = new Dimension(100, 25);

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterfaceAttributes
   * @param edgeList LinkedList of Edges
   * @param faceList LinkedList of Faces
   */
  @SuppressWarnings("unchecked")
  public ElementAttributesDialog(InternalInterfaceAttributes parent, LinkedList<Edge> edgeList,
      LinkedList<Face> faceList) {
    this.intFrame = parent;
    this.edgeList = edgeList;
    this.faceList = faceList;
    this.combinable = intFrame.getCombinable();
    this.dataStructure = ((IView) intFrame.getView()).getController().getModel();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.UiRichPrep",
        intFrame.getOwner().getLocale());
    this.bundle2 = ResourceBundle.getBundle("br.ufmg.dees.insane.ui.rich.mesh.langpack.UiRichMeshJOGL",
        intFrame.getOwner().getLocale());
    this.loadingsID = combinable.getLoadingsLabels();
    this.w = 600;
    this.leftList = combinable.getAnalysisModelDOFLabels().getPointValue();
    if (faceList == null) {
      this.loadingsArray = new JComboBox[3];
    } else {
      this.loadingsArray = new JComboBox[0];
    }
    init();
    this.setDimensionComponent(this, new Dimension(w, 460));
    this.setLocationRelativeTo((InsaneInterface) intFrame.getOwner());
    this.setResizable(false);
    this.setModal(true);
    this.validate();
    this.setVisible(false);
    this.setTitle(bundle2.getString("dlgElementAttTitle"));
  }

  /** Initializes the components of the dialog. */
  public void init() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    tabbedPane = new JTabbedPane();
    this.setDimensionComponent(tabbedPane, new Dimension(480, 340));
    tabbedPane.add(bundle2.getString("dlgElementAttDegeneration"), getTabCS());
    if (faceList == null) {
      tabbedPane.add(bundle2.getString("dlgElementAttTemperature"), getTabTempChanges());
      tabbedPane.add(bundle2.getString("dlgElementAttReleases"), getTabReleases());
      tabbedPane.add(bundle2.getString("dlgElementAttPreStrains"), getTabPreStrains());
      tabbedPane.add(bundle2.getString("dlgElementAttInitial"), getTabIniEq());

      // Habilita o botao ModifyTemp se existir algum carregamento selecionado.
      if (loadingsTemp.getSelectedItem() != null) {
        btnModifyTemp.setEnabled(true);
      } else {
        btnModifyTemp.setEnabled(false);
      }
      // Habilita o botao ModifyPS se existir algum carregamento selecionado.
      if (loadingsPS.getSelectedItem() != null) {
        btnModifyPS.setEnabled(true);
      } else {
        btnModifyPS.setEnabled(false);
      }
      // Habilita o botao ModifyEN se existir algum carregamento selecionado.
      if (loadingsEN.getSelectedItem() != null) {
        btnModifyEN.setEnabled(true);
      } else {
        btnModifyEN.setEnabled(false);
      }
    }

    container = getContentPane();
    container.add(BorderLayout.NORTH, tabbedPane);
    container.add(BorderLayout.CENTER, getAnalysisPanel());
    container.add(BorderLayout.SOUTH, this.getPanelButtons());
  }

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
   * Return the tab Cross Section.
   * 
   * @return panelCSMat
   */
  private JPanel getTabCS() {
    JPanel panelCS = new JPanel();
    panelCS.setLayout(new BoxLayout(panelCS, BoxLayout.X_AXIS));
    this.setDimensionComponent(panelCS, new Dimension(w, 240));
    ArrayList<String> idDegenerationsList = combinable.getDegenerationsKeys();
    Dimension dimComboBox = new Dimension(250, 25);

    ImageIcon img = new ImageIcon(
        ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SectionI.gif"));
    panelCS.add(getImagePanel(img));

    JPanel panelC1 = new JPanel();
    this.setDimensionComponent(panelC1, dimPanelC1);

    JPanel panelC2 = new JPanel();
    this.setDimensionComponent(panelC2, dimPanelC2);

    JLabel label2 = new JLabel();
    label2.setText(bundle2.getString("dlgElementAttChooseDegeneration"));

    comboCS = new JComboBox<String>();
    comboCS.setAutoscrolls(true);
    comboCS.setBackground(Color.white);
    comboCS.setForeground(Color.black);
    for (int i = 0; i < idDegenerationsList.size(); i++) {
      comboCS.addItem(idDegenerationsList.get(i));
    }
    if (comboCS.getItemCount() == 0) {
      comboCS.addItem(bundle2.getString("dlgElementAttNoDegenerationsToSelect"));
      comboCS.setSelectedIndex(0);
    } else {
      if (faceList == null) {
        if (edgeList.get(0).getValues().containsKey("DEGENERATION")) {
          comboCS.setSelectedItem(edgeList.get(0).getValues().get("DEGENERATION"));
        } else {
          comboCS.setSelectedItem(0);
        }
      } else {
        if (faceList.get(0).getValues().containsKey("DEGENERATION")) {
          comboCS.setSelectedItem(faceList.get(0).getValues().get("DEGENERATION"));
        } else {
          comboCS.setSelectedItem(0);
        }
      }
    }
    comboCS.setPreferredSize(dimComboBox);

    panelC2.add(label2);
    panelC2.add(comboCS);

    panelCS.add(panelC1);
    panelCS.add(panelC2);

    return panelCS;
  }

  // ****************************************************************************

  /**
   * Return the tab TempChanges.
   * 
   * @return panelTempChanges
   */
  private JPanel getTabTempChanges() {
    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

    btnAcceptTemp = new JButton();
    btnAcceptTemp.setText(bundle2.getString("accept"));
    this.setDimensionComponent(btnAcceptTemp, dimButtons);
    btnAcceptTemp.addActionListener(this);
    btnAcceptTemp.setLocation(80, 10);

    btnModifyTemp = new JButton();
    btnModifyTemp.setText(bundle2.getString("modify"));
    this.setDimensionComponent(btnModifyTemp, dimButtons);
    btnModifyTemp.addActionListener(this);
    btnModifyTemp.setLocation(160, 10);

    JPanel panelButtons = new JPanel();
    panelButtons.add(btnAcceptTemp);
    panelButtons.add(btnModifyTemp);
    panelButtons.setSize(w, 30);

    JPanel panelTempChanges = new JPanel();
    panelTempChanges.setLayout(new BoxLayout(panelTempChanges, BoxLayout.X_AXIS));
    this.setDimensionComponent(panelTempChanges, new Dimension(w, 200));

    ImageIcon img = new ImageIcon(
        ClassLoader.getSystemResource("br/ufmg/dees/insane/images/TempChange100_pt-NOVOpeq.gif"));
    panelTempChanges.add(getImagePanel(img));

    leftListTemp = new ArrayList<String>();
    leftListTemp.add("Ts");
    leftListTemp.add("Tm");
    leftListTemp.add("Ti");

    tableTemperature = new TwoPanelsTable(panelTempChanges, leftListTemp,
        TwoPanelsTable.COMPONENT_JTEXTFIELD, 205);
    tableTemperature.setHeader(bundle2.getString("dlgElementAttTemperaturePosition"),
        bundle2.getString("value"));
    tableTemperature.setColors(Color.BLACK, Color.GREEN);
    tableTemperature.enable();

    try {
      // tableTemperature.setComponentValue(0, ((HashMap<String, Double>)
      // dataStructure.getEdge(edgeList.get(0).getId()).getValue("TEMPERATURE-"
      // + loadingsTemp.getSelectedItem())).get("Ts"));
      if (dataStructure.getEdge(edgeList.get(0).getId())
          .getValue("Temperature-" + leftListTemp.get(0)) != null) {
        tableTemperature.setComponentValue(0, (Double) dataStructure
            .getEdge(edgeList.get(0).getId()).getValue("Temperature-" + leftListTemp.get(0)));
      } else {
        tableTemperature.setComponentValue(0, "0.0");
      }
    } catch (NullPointerException e) {
      tableTemperature.setComponentValue(0, "0.0");
    }

    try {
      // tableTemperature.setComponentValue(1, ((HashMap<String, Double>)
      // dataStructure.getEdge(edgeList.get(0).getId()).getValue("TEMPERATURE-"
      // + loadingsTemp.getSelectedItem())).get("Tm"));
      if (dataStructure.getEdge(edgeList.get(0).getId())
          .getValue("Temperature-" + leftListTemp.get(1)) != null) {
        tableTemperature.setComponentValue(1, (Double) dataStructure
            .getEdge(edgeList.get(0).getId()).getValue("Temperature-" + leftListTemp.get(1)));
      } else {
        tableTemperature.setComponentValue(1, "0.0");
      }
    } catch (NullPointerException e) {
      tableTemperature.setComponentValue(1, "0.0");
    }

    try {
      // tableTemperature.setComponentValue(2, ((HashMap<String, Double>)
      // dataStructure.getEdge(edgeList.get(0).getId()).getValue("TEMPERATURE-"
      // + loadingsTemp.getSelectedItem())).get("Ti"));
      if (dataStructure.getEdge(edgeList.get(0).getId())
          .getValue("Temperature-" + leftListTemp.get(2)) != null) {
        tableTemperature.setComponentValue(2, (Double) dataStructure
            .getEdge(edgeList.get(0).getId()).getValue("Temperature-" + leftListTemp.get(2)));
      } else {
        tableTemperature.setComponentValue(2, "0.0");
      }
    } catch (NullPointerException e) {
      tableTemperature.setComponentValue(2, "0.0");
    }

    btnAcceptTemp.setEnabled(false);
    tableTemperature.setEnabled(false);
    btnModifyTemp.setEnabled(false);

    panel.add(getLoadingTempPanel());
    panel.add(panelTempChanges);
    panel.add(panelButtons);

    return panel;
  }

  // ****************************************************************************

  /**
   * Return the tab Releases.
   * 
   * @return panelReleases
   */
  private JPanel getTabReleases() {
    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

    btnAcceptRelease = new JButton();
    btnAcceptRelease.setText(bundle2.getString("accept"));
    this.setDimensionComponent(btnAcceptRelease, dimButtons);
    btnAcceptRelease.addActionListener(this);
    btnAcceptRelease.setLocation(80, 10);

    btnModifyRelease = new JButton();
    btnModifyRelease.setText(bundle2.getString("modify"));
    this.setDimensionComponent(btnModifyRelease, dimButtons);
    btnModifyRelease.addActionListener(this);
    btnModifyRelease.setLocation(160, 10);

    JPanel panelButtons = new JPanel();
    panelButtons.add(btnAcceptRelease);
    panelButtons.add(btnModifyRelease);
    panelButtons.setSize(w, 30);

    JPanel panelReleases = new JPanel();
    panelReleases.setLayout(new BoxLayout(panelReleases, BoxLayout.X_AXIS));
    this.setDimensionComponent(panelReleases, new Dimension(w, 200));

    ImageIcon img = new ImageIcon(
        ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Release.gif"));
    panelReleases.add(getImagePanel(img));

    tableReleases = new ThreePanelsTableLRR(panelReleases, leftList,
        ThreePanelsTableLRR.COMPONENT_JCHECKBOX, 133);
    tableReleases.setHeader(bundle2.getString("dlgElementAttReleaseDirection"),
        bundle2.getString("valueI"), bundle2.getString("valueF"));
    tableReleases.setColors(Color.BLACK, Color.GREEN);
    tableReleases.enable();

    for (int i = 0; i < leftList.size(); i++) {
      try {
        if ((Boolean) dataStructure.getEdge(edgeList.get(0).getId())
            .getValue("RELEASE-" + leftList.get(i) + "-I")) {
          tableReleases.setComponentValue(i, 1, true);
        } else {
          tableReleases.setComponentValue(i, 1, false);
        }
      } catch (NullPointerException e) {
        tableReleases.setComponentValue(i, 1, false);
      }
    }

    for (int i = 0; i < leftList.size(); i++) {
      try {
        if ((Boolean) dataStructure.getEdge(edgeList.get(0).getId())
            .getValue("RELEASE-" + leftList.get(i) + "-F")) {
          tableReleases.setComponentValue(i, 2, true);
        } else {
          tableReleases.setComponentValue(i, 2, false);
        }
      } catch (NullPointerException e) {
        tableReleases.setComponentValue(i, 2, false);
      }
    }

    btnAcceptRelease.setEnabled(false);
    tableReleases.setEnabled(false);
    btnModifyRelease.setEnabled(true);

    JPanel space = new JPanel();
    this.setDimensionComponent(space, new Dimension(w, 60));

    panel.add(space);
    panel.add(panelReleases);
    panel.add(panelButtons);

    return panel;
  }

  // ****************************************************************************

  /**
   * Return the TabPreStrains.
   * 
   * @return panelPreStrains
   */
  private JPanel getTabPreStrains() {
    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

    btnAcceptPS = new JButton();
    btnAcceptPS.setText(bundle2.getString("accept"));
    this.setDimensionComponent(btnAcceptPS, dimButtons);
    btnAcceptPS.addActionListener(this);
    btnAcceptPS.setLocation(80, 10);

    btnModifyPS = new JButton();
    btnModifyPS.setText(bundle2.getString("modify"));
    this.setDimensionComponent(btnModifyPS, dimButtons);
    btnModifyPS.addActionListener(this);
    btnModifyPS.setLocation(160, 10);

    JPanel panelButtons = new JPanel();
    panelButtons.add(btnAcceptPS);
    panelButtons.add(btnModifyPS);
    panelButtons.setSize(w, 30);

    JPanel panelPreStrains = new JPanel();
    panelPreStrains.setLayout(new BoxLayout(panelPreStrains, BoxLayout.X_AXIS));
    this.setDimensionComponent(panelPreStrains, new Dimension(w, 200));

    ImageIcon img = new ImageIcon(
        ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PreStrains100-NOVO2.gif"));
    panelPreStrains.add(getImagePanel(img));

    tablePreStrains = new ThreePanelsTableLRR(panelPreStrains, leftList,
        ThreePanelsTableLRR.COMPONENT_JTEXTFIELD, 133);
    tablePreStrains.setHeader(bundle2.getString("dlgElementAttPreStrainDirection"),
        bundle2.getString("valueI"), bundle2.getString("valueF"));
    tablePreStrains.setColors(Color.BLACK, Color.GREEN);
    tablePreStrains.enable();

    for (int i = 0; i < leftList.size(); i++) {
      try {
        // tablePreStrains.setComponentValue(i, 1, ((HashMap<String, Double>)
        // dataStructure.getEdge(edgeList.get(0).getId()).getValue("PRE_STRAINS-"
        // + loadingsPS.getSelectedItem() + "-I")).get(leftList.get(i)));
        if (dataStructure.getEdge(edgeList.get(0).getId())
            .getValue("PreStrain-" + leftList.get(i) + "-I") != null) {
          tablePreStrains.setComponentValue(i, 1, (Double) dataStructure
              .getEdge(edgeList.get(0).getId()).getValue("PreStrain-" + leftList.get(i) + "-I"));
        } else {
          tablePreStrains.setComponentValue(i, 1, "0.0");
        }
      } catch (NullPointerException e) {
        tablePreStrains.setComponentValue(i, 1, "0.0");
      }
    }

    for (int i = 0; i < leftList.size(); i++) {
      try {
        // tablePreStrains.setComponentValue(i, 2, ((HashMap<String, Double>)
        // dataStructure.getEdge(edgeList.get(0).getId()).getValue("PRE_STRAINS-"
        // + loadingsPS.getSelectedItem() + "-F")).get(leftList.get(i)));
        if (dataStructure.getEdge(edgeList.get(0).getId())
            .getValue("PreStrain-" + leftList.get(i) + "-F") != null) {
          tablePreStrains.setComponentValue(i, 2, (Double) dataStructure
              .getEdge(edgeList.get(0).getId()).getValue("PreStrain-" + leftList.get(i) + "-F"));
        } else {
          tablePreStrains.setComponentValue(i, 2, "0.0");
        }
      } catch (NullPointerException e) {
        tablePreStrains.setComponentValue(i, 2, "0.0");
      }
    }

    btnAcceptPS.setEnabled(false);
    tablePreStrains.setEnabled(false);
    btnModifyPS.setEnabled(false);

    panel.add(getLoadingPSPanel());
    panel.add(panelPreStrains);
    panel.add(panelButtons);

    return panel;
  }

  // ****************************************************************************

  /**
   * Return the tab IniEquivalentForces.
   * 
   * @return panelIniEq
   */

  private JPanel getTabIniEq() {
    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

    btnAcceptEN = new JButton();
    btnAcceptEN.setText(bundle2.getString("accept"));
    this.setDimensionComponent(btnAcceptEN, dimButtons);
    btnAcceptEN.addActionListener(this);
    btnAcceptEN.setLocation(80, 10);

    btnModifyEN = new JButton();
    btnModifyEN.setText(bundle2.getString("modify"));
    this.setDimensionComponent(btnModifyEN, dimButtons);
    btnModifyEN.addActionListener(this);
    btnModifyEN.setLocation(160, 10);

    JPanel panelButtons = new JPanel();
    panelButtons.add(btnAcceptEN);
    panelButtons.add(btnModifyEN);
    panelButtons.setSize(w, 30);

    JPanel panelIniEq = new JPanel();
    panelIniEq.setLayout(new BoxLayout(panelIniEq, BoxLayout.X_AXIS));
    this.setDimensionComponent(panelIniEq, new Dimension(w, 200));

    ImageIcon img = new ImageIcon(
        ClassLoader.getSystemResource("br/ufmg/dees/insane/images/EqNodalLoads.gif"));
    panelIniEq.add(getImagePanel(img));

    tableIniEq = new ThreePanelsTableLRR(panelIniEq, leftList,
        ThreePanelsTableLRR.COMPONENT_JTEXTFIELD, 133);
    tableIniEq.setHeader(bundle2.getString("dlgElementAttInitialEquivalentLoads"),
        bundle2.getString("valueI"), bundle2.getString("valueF"));
    tableIniEq.setColors(Color.BLACK, Color.GREEN);
    tableIniEq.enable();

    for (int i = 0; i < leftList.size(); i++) {
      try {
        // tableIniEq.setComponentValue(i, 1,
        // this.combinable.getLoading((String)
        // loadingsEN.getSelectedItem()).getInitialEquivalentNodalLoads().get(edgeList.get(0).getId()
        // + "-I").getDoublePointValue(i));
        if (dataStructure.getEdge(edgeList.get(0).getId()).getVStart()
            .getValue("Force-" + leftList.get(i)) != null) {
          tableIniEq.setComponentValue(i, 1, (Double) dataStructure.getEdge(edgeList.get(0).getId())
              .getVStart().getValue("Force-" + leftList.get(i)));
        } else {
          tableIniEq.setComponentValue(i, 1, "0.0");
        }
      } catch (NullPointerException e) {
        tableIniEq.setComponentValue(i, 1, "0.0");
      }
    }

    for (int i = 0; i < leftList.size(); i++) {
      try {
        // tableIniEq.setComponentValue(i, 2,
        // this.combinable.getLoading((String)
        // loadingsEN.getSelectedItem()).getInitialEquivalentNodalLoads().get(edgeList.get(0).getId()
        // + "-F").getDoublePointValue(i));
        if (dataStructure.getEdge(edgeList.get(0).getId()).getVEnd()
            .getValue("Force-" + leftList.get(i)) != null) {
          tableIniEq.setComponentValue(i, 2, (Double) dataStructure.getEdge(edgeList.get(0).getId())
              .getVEnd().getValue("Force-" + leftList.get(i)));
        } else {
          tableIniEq.setComponentValue(i, 2, "0.0");
        }
      } catch (NullPointerException e) {
        tableIniEq.setComponentValue(i, 2, "0.0");
      }
    }

    btnAcceptEN.setEnabled(false);
    tableIniEq.setEnabled(false);
    btnModifyEN.setEnabled(false);

    panel.add(getLoadingENPanel());
    panel.add(panelIniEq);
    panel.add(panelButtons);

    return panel;
  }

  // ****************************************************************************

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

  /**
   * Returns the loading panel.
   * 
   * @return elemAnalysisPanel
   */
  private JPanel getLoadingTempPanel() {

    Dimension dimLoadingPanel = new Dimension(w, 60);

    JPanel loadingPanel = new JPanel();
    loadingPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    loadingPanel.setBorder(
        BorderFactory.createTitledBorder(bundle2.getString("dlgElementAttChooseCurrentLoading")));
    this.setDimensionComponent(loadingPanel, dimLoadingPanel);

    Dimension dimComboBox = new Dimension(180, 25);
    loadingsTemp = new JComboBox<String>();
    this.setDimensionComponent(loadingsTemp, dimComboBox);

    for (int i = 0; i < loadingsID.size(); i++) {
      loadingsTemp.addItem(loadingsID.get(i));
    }

    if (loadingsID.size() != 0) {
      loadingsTemp.setSelectedIndex(0);
    }
    loadingsArray[0] = loadingsTemp;

    loadingsTemp.addActionListener(this);

    btnNewLoadingTemp = new JButton(bundle2.getString("new"));
    this.setDimensionComponent(btnNewLoadingTemp, dimButtons);
    btnNewLoadingTemp.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        Command cmd = new CreateNewLoadingCommand(intFrame, loadingsArray);
        cmd.execute();
      }
    });

    JPanel space = new JPanel();
    space.setSize(50, 25);

    loadingPanel.add(loadingsTemp);
    loadingPanel.add(space);
    loadingPanel.add(btnNewLoadingTemp);

    return loadingPanel;
  }

  /**
   * Returns the loading panel.
   * 
   * @return elemAnalysisPanel
   */
  private JPanel getLoadingPSPanel() {

    Dimension dimLoadingPanel = new Dimension(w, 60);

    JPanel loadingPanel = new JPanel();
    loadingPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    loadingPanel.setBorder(
        BorderFactory.createTitledBorder(bundle2.getString("dlgElementAttChooseCurrentLoading")));
    this.setDimensionComponent(loadingPanel, dimLoadingPanel);

    Dimension dimComboBox = new Dimension(180, 25);
    loadingsPS = new JComboBox<String>();
    this.setDimensionComponent(loadingsPS, dimComboBox);

    for (int i = 0; i < loadingsID.size(); i++) {
      loadingsPS.addItem(loadingsID.get(i));
    }

    if (loadingsID.size() != 0) {
      loadingsPS.setSelectedIndex(0);
    }
    loadingsArray[1] = loadingsPS;
    loadingsPS.addActionListener(this);

    btnNewLoadingPS = new JButton(bundle2.getString("new"));
    this.setDimensionComponent(btnNewLoadingPS, dimButtons);
    btnNewLoadingPS.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        Command cmd = new CreateNewLoadingCommand(intFrame, loadingsArray);
        cmd.execute();
      }
    });

    JPanel space = new JPanel();
    space.setSize(50, 25);

    loadingPanel.add(loadingsPS);
    loadingPanel.add(space);
    loadingPanel.add(btnNewLoadingPS);

    return loadingPanel;
  }

  /**
   * Returns the loading panel.
   * 
   * @return elemAnalysisPanel
   */
  private JPanel getLoadingENPanel() {

    Dimension dimLoadingPanel = new Dimension(w, 60);

    JPanel loadingPanel = new JPanel();
    loadingPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    loadingPanel.setBorder(
        BorderFactory.createTitledBorder(bundle2.getString("dlgElementAttChooseCurrentLoading")));
    this.setDimensionComponent(loadingPanel, dimLoadingPanel);

    Dimension dimComboBox = new Dimension(180, 25);
    loadingsEN = new JComboBox<String>();
    this.setDimensionComponent(loadingsEN, dimComboBox);

    for (int i = 0; i < loadingsID.size(); i++) {
      loadingsEN.addItem(loadingsID.get(i));
    }

    if (loadingsID.size() != 0) {
      loadingsEN.setSelectedIndex(0);
    }
    loadingsArray[2] = loadingsEN;
    loadingsEN.addActionListener(this);

    btnNewLoadingEN = new JButton(bundle2.getString("new"));
    this.setDimensionComponent(btnNewLoadingEN, dimButtons);
    btnNewLoadingEN.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        Command cmd = new CreateNewLoadingCommand(intFrame, loadingsArray);
        cmd.execute();
      }
    });

    JPanel space = new JPanel();
    space.setSize(50, 25);

    loadingPanel.add(loadingsEN);
    loadingPanel.add(space);
    loadingPanel.add(btnNewLoadingEN);

    return loadingPanel;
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

  /**
   * Returns the option_button.
   * 
   * @return optionButton
   */
  public int getOptionButton() {
    return this.optionButton;
  }

  // ****************************************************************************

  /** {@inheritDoc} */
  public void actionPerformed(ActionEvent e) {

    if (e.getSource() == btnOk) {
      try {
        if (faceList == null) {
          String crossSectionName = (String) this.comboCS.getSelectedItem();
          for (int i = 0; i < edgeList.size(); i++) {
            if (!crossSectionName.equals("") && !crossSectionName
                .equals(bundle2.getString("dlgElementAttNoDegenerationsToSelect"))) {
              this.edgeList.get(i).setValue("DEGENERATION", crossSectionName);
            } else {
              // throw new NullPointerException();
            }
          }
        } else {
          String crossSectionName = (String) this.comboCS.getSelectedItem();
          for (int i = 0; i < faceList.size(); i++) {
            if (!crossSectionName.equals("") && !crossSectionName
                .equals(bundle2.getString("dlgElementAttNoDegenerationsToSelect"))) {
              this.faceList.get(i).setValue("DEGENERATION", crossSectionName);
            } else {
              // throw new NullPointerException();
            }
          }
        }

        ((IView) intFrame.getView()).getDrawingArea().recompose();
        ((IView) intFrame.getView()).getDrawingArea().display();

        this.dispose();

        this.intFrame.getView().getController().deSelectAll();

        // } catch (NullPointerException exc) {
        // JOptionPane.showMessageDialog(this,
        // bundle2.getString("dlgElementAttWarning2")
        // ----> "The cross section wasn't selected.", "Error Message",
        // JOptionPane.ERROR_MESSAGE);
      } catch (NumberFormatException exc2) {
        JOptionPane.showMessageDialog(this, bundle2.getString("dlgElementAttWarning"),
            bundle2.getString("errorMessage"), JOptionPane.ERROR_MESSAGE);
      }

    } else if (e.getSource() == btnCancel) {
      this.dispose();
      this.intFrame.getView().getController().deSelectAll();
    } else if (e.getSource() == loadingsEN) {
      btnModifyEN.setEnabled(true);
    } else if (e.getSource() == loadingsPS) {
      btnModifyPS.setEnabled(true);
    } else if (e.getSource() == loadingsTemp) {
      btnModifyTemp.setEnabled(true);
    } else if (e.getSource() == btnAcceptTemp) {

      btnCancel.setEnabled(true);
      btnOk.setEnabled(true);

      btnAcceptTemp.setEnabled(false);
      btnModifyTemp.setEnabled(true);
      tableTemperature.setEnabled(false);
      loadingsTemp.setEnabled(true);
      btnNewLoadingTemp.setEnabled(true);

      for (int c = 0; c < edgeList.size(); c++) {
        DoublePointValues valuesT = new DoublePointValues();
        valuesT.setPoint(edgeList.get(c).getVStart().getCoords());

        for (int k = 0; k < leftListTemp.size(); k++) {
          valuesT.addPointValue((Double) tableTemperature.getComponentValue(k));
          this.edgeList.get(c).setValue("Temperature-" + leftListTemp.get(k),
              valuesT.getDoublePointValue(k));
        }
        this.combinable.getLoading((String) loadingsTemp.getSelectedItem()).getTemperature()
            .put(edgeList.get(c).getId(), valuesT);
      }

    } else if (e.getSource() == btnAcceptRelease) {

      btnCancel.setEnabled(true);
      btnOk.setEnabled(true);

      btnAcceptRelease.setEnabled(false);
      btnModifyRelease.setEnabled(true);
      tableReleases.setEnabled(false);

      if (faceList == null) {
        for (int i = 0; i < edgeList.size(); i++) {
          for (int j = 0; j < leftList.size(); j++) {
            Boolean valueRI = (Boolean) tableReleases.getComponentValue(j, 1);
            this.edgeList.get(i).setValue("RELEASE-" + leftList.get(j) + "-I", valueRI);

            Boolean valueRF = (Boolean) tableReleases.getComponentValue(j, 2);
            this.edgeList.get(i).setValue("RELEASE-" + leftList.get(j) + "-F", valueRF);
          }
        }
      } else {
        for (int i = 0; i < edgeList.size(); i++) {
          for (int j = 0; j < leftList.size(); j++) {
            Boolean valueRI = false; // (Boolean)
                                     // tableReleases.getComponentValue(k, 1);
            this.edgeList.get(i).setValue("RELEASE-" + leftList.get(j) + "-I", valueRI);

            Boolean valueRF = false; // (Boolean)
                                     // tableReleases.getComponentValue(k, 2);
            this.edgeList.get(i).setValue("RELEASE-" + leftList.get(j) + "-F", valueRF);
          }
        }
      }

    } else if (e.getSource() == btnAcceptPS) {

      btnCancel.setEnabled(true);
      btnOk.setEnabled(true);

      btnAcceptPS.setEnabled(false);
      btnModifyPS.setEnabled(true);
      tablePreStrains.setEnabled(false);
      loadingsPS.setEnabled(true);
      btnNewLoadingPS.setEnabled(true);

      for (int c = 0; c < edgeList.size(); c++) {
        DoublePointValues valuesI = new DoublePointValues();
        valuesI.setPoint(edgeList.get(c).getVStart().getCoords());

        DoublePointValues valuesF = new DoublePointValues();
        valuesF.setPoint(edgeList.get(c).getVEnd().getCoords());

        for (int k = 0; k < leftList.size(); k++) {
          valuesI.addPointValue((Double) tablePreStrains.getComponentValue(k, 1));
          this.edgeList.get(c).setValue("PreStrain-" + leftList.get(k) + "-I",
              valuesI.getDoublePointValue(k));
        }

        for (int k = 0; k < leftList.size(); k++) {
          valuesF.addPointValue((Double) tablePreStrains.getComponentValue(k, 2));
          this.edgeList.get(c).setValue("PreStrain-" + leftList.get(k) + "-F",
              valuesF.getDoublePointValue(k));
        }
        this.combinable.getLoading((String) loadingsPS.getSelectedItem()).getPreStrains()
            .put(edgeList.get(c).getId() + "-I", valuesI);
        this.combinable.getLoading((String) loadingsPS.getSelectedItem()).getPreStrains()
            .put(edgeList.get(c).getId() + "-F", valuesF);
      }

    } else if (e.getSource() == btnAcceptEN) {

      btnCancel.setEnabled(true);
      btnOk.setEnabled(true);

      btnAcceptEN.setEnabled(false);
      btnModifyEN.setEnabled(true);
      tableIniEq.setEnabled(false);
      loadingsEN.setEnabled(true);
      btnNewLoadingEN.setEnabled(true);

      for (int c = 0; c < edgeList.size(); c++) {
        DoublePointValues valuesI = new DoublePointValues();
        valuesI.setPoint(edgeList.get(c).getVStart().getCoords());

        DoublePointValues valuesF = new DoublePointValues();
        valuesF.setPoint(edgeList.get(c).getVEnd().getCoords());

        for (int k = 0; k < leftList.size(); k++) {
          valuesI.addPointValue((Double) tableIniEq.getComponentValue(k, 1));
          valuesF.addPointValue((Double) tableIniEq.getComponentValue(k, 2));
        }
        for (int k = 0; k < leftList.size(); k++) {
          edgeList.get(c).getVStart().setValue("Force-" + leftList.get(k),
              valuesI.getDoublePointValue(k));
          edgeList.get(c).getVEnd().setValue("Force-" + leftList.get(k),
              valuesF.getDoublePointValue(k));
        }
        this.combinable.getLoading((String) loadingsEN.getSelectedItem())
            .getInitialEquivalentNodalLoads().put(edgeList.get(c).getId() + "-I", valuesI);
        this.combinable.getLoading((String) loadingsEN.getSelectedItem())
            .getInitialEquivalentNodalLoads().put(edgeList.get(c).getId() + "-F", valuesF);
      }

    } else if (e.getSource() == btnModifyTemp) {

      btnCancel.setEnabled(false);
      btnOk.setEnabled(false);

      btnAcceptTemp.setEnabled(true);
      btnModifyTemp.setEnabled(false);
      tableTemperature.setEnabled(true);
      loadingsTemp.setEnabled(false);
      btnNewLoadingTemp.setEnabled(false);

      try {
        // tableTemperature.setComponentValue(0, ((HashMap<String, Double>)
        // dataStructure.getEdge(edgeList.get(0).getId()).getValue("TEMPERATURE-"
        // + loadingsTemp.getSelectedItem())).get("Ts"));
        tableTemperature.setComponentValue(0,
            this.combinable.getLoading((String) loadingsTemp.getSelectedItem()).getTemperature()
                .get(edgeList.get(0).getId()).getDoublePointValue(0));
      } catch (NullPointerException e2) {
        tableTemperature.setComponentValue(0, "0.0");
      }

      try {
        // tableTemperature.setComponentValue(1, ((HashMap<String, Double>)
        // dataStructure.getEdge(edgeList.get(0).getId()).getValue("TEMPERATURE-"
        // + loadingsTemp.getSelectedItem())).get("Tm"));
        tableTemperature.setComponentValue(1,
            this.combinable.getLoading((String) loadingsTemp.getSelectedItem()).getTemperature()
                .get(edgeList.get(0).getId()).getDoublePointValue(1));
      } catch (NullPointerException e2) {
        tableTemperature.setComponentValue(1, "0.0");
      }

      try {
        // tableTemperature.setComponentValue(2, ((HashMap<String, Double>)
        // dataStructure.getEdge(edgeList.get(0).getId()).getValue("TEMPERATURE-"
        // + loadingsTemp.getSelectedItem())).get("Ti"));
        tableTemperature.setComponentValue(2,
            this.combinable.getLoading((String) loadingsTemp.getSelectedItem()).getTemperature()
                .get(edgeList.get(0).getId()).getDoublePointValue(2));
      } catch (NullPointerException e2) {
        tableTemperature.setComponentValue(2, "0.0");
      }

    } else if (e.getSource() == btnModifyRelease) {

      btnCancel.setEnabled(false);
      btnOk.setEnabled(false);

      btnAcceptRelease.setEnabled(true);
      btnModifyRelease.setEnabled(false);
      tableReleases.setEnabled(true);

      for (int i = 0; i < leftList.size(); i++) {
        try {
          if ((Boolean) dataStructure.getEdge(edgeList.get(0).getId())
              .getValue("RELEASE-" + leftList.get(i) + "-I")) {
            tableReleases.setComponentValue(i, 1, true);
          } else {
            tableReleases.setComponentValue(i, 1, false);
          }
        } catch (NullPointerException e2) {
          tableReleases.setComponentValue(i, 1, false);
        }
      }

      for (int i = 0; i < leftList.size(); i++) {
        try {
          if ((Boolean) dataStructure.getEdge(edgeList.get(0).getId())
              .getValue("RELEASE-" + leftList.get(i) + "-F")) {
            tableReleases.setComponentValue(i, 2, true);
          } else {
            tableReleases.setComponentValue(i, 2, false);
          }
        } catch (NullPointerException e2) {
          tableReleases.setComponentValue(i, 2, false);
        }
      }

    } else if (e.getSource() == btnModifyPS) {

      btnCancel.setEnabled(false);
      btnOk.setEnabled(false);

      btnAcceptPS.setEnabled(true);
      btnModifyPS.setEnabled(false);
      tablePreStrains.setEnabled(true);
      loadingsPS.setEnabled(false);
      btnNewLoadingPS.setEnabled(false);

      for (int i = 0; i < leftList.size(); i++) {
        try {
          // tablePreStrains.setComponentValue(i, 1, ((HashMap<String, Double>)
          // dataStructure.getEdge(edgeList.get(0).getId()).getValue("PRE_STRAINS-"
          // + loadingsPS.getSelectedItem() + "-I")).get(leftList.get(i)));
          tablePreStrains.setComponentValue(i, 1,
              this.combinable.getLoading((String) loadingsPS.getSelectedItem()).getPreStrains()
                  .get(edgeList.get(0).getId() + "-I").getDoublePointValue(i));
        } catch (NullPointerException e2) {
          tablePreStrains.setComponentValue(i, 1, "0.0");
        }
      }

      for (int i = 0; i < leftList.size(); i++) {
        try {
          // tablePreStrains.setComponentValue(i, 2, ((HashMap<String, Double>)
          // dataStructure.getEdge(edgeList.get(0).getId()).getValue("PRE_STRAINS-"
          // + loadingsPS.getSelectedItem() + "-F")).get(leftList.get(i)));
          tablePreStrains.setComponentValue(i, 2,
              this.combinable.getLoading((String) loadingsPS.getSelectedItem()).getPreStrains()
                  .get(edgeList.get(0).getId() + "-F").getDoublePointValue(i));
        } catch (NullPointerException e2) {
          tablePreStrains.setComponentValue(i, 2, "0.0");
        }
      }

    } else if (e.getSource() == btnModifyEN) {

      btnCancel.setEnabled(false);
      btnOk.setEnabled(false);

      btnAcceptEN.setEnabled(true);
      btnModifyEN.setEnabled(false);
      tableIniEq.setEnabled(true);
      loadingsEN.setEnabled(false);
      btnNewLoadingEN.setEnabled(false);

      for (int i = 0; i < leftList.size(); i++) {
        try {
          tableIniEq.setComponentValue(i, 1,
              this.combinable.getLoading((String) loadingsEN.getSelectedItem())
                  .getInitialEquivalentNodalLoads().get(edgeList.get(0).getId() + "-I")
                  .getDoublePointValue(i));
        } catch (NullPointerException e2) {
          tableIniEq.setComponentValue(i, 1, "0.0");
        }
      }

      for (int i = 0; i < leftList.size(); i++) {
        try {
          tableIniEq.setComponentValue(i, 2,
              this.combinable.getLoading((String) loadingsEN.getSelectedItem())
                  .getInitialEquivalentNodalLoads().get(edgeList.get(0).getId() + "-F")
                  .getDoublePointValue(i));
        } catch (NullPointerException e2) {
          tableIniEq.setComponentValue(i, 2, "0.0");
        }
      }

    }
  }

  // ****************************************************************************

  /** {@inheritDoc} */
  public void stateChanged(ChangeEvent event) {
  }

  /**
   * @return the tabbedPane
   */
  public JTabbedPane getTabbedPane() {
    return tabbedPane;
  }

}
