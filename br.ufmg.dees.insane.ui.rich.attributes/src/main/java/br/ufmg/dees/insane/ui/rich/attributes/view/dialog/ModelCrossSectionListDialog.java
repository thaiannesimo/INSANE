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

import br.ufmg.dees.insane.analysismodel.FrameElmAnalysis;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.TwoPanelsTable;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PDsmearedReinforcement;
import br.ufmg.dees.insane.materialmedia.material.CombinedMaterial;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.CreateMaterialCommand;
import br.ufmg.dees.insane.ui.rich.crosssection.InternalInterfaceCrossSection;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

/**
 * This class allows the user to create new materials.
 * 
 * @author Pitangueira, Roque & Cordeiro, Debora
 * @since 01/10/2007
 * @version 08/07/2009
 */
public class ModelCrossSectionListDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  public static final int OK_OPTION = 0;
  public static final int CANCEL_OPTION = 1;
  private JButton btnClose;
  private JButton btnAdd, btnRemove, btnModify, btnApply, btnAddMat, btnAddMat2;

  private JPanel propertiesPanel, panel1, panel2, panel3;

  private JList<String> listPanel;
  private TwoPanelsTable table;

  private InternalInterface intFrame;
  private InsaneInterface frame;
  private Combinable combinable;

  private int w;
  private Container container;
  private NumberFormat nf;
  private ResourceBundle bundle;
  private ResourceBundle bundle2;
  private ArrayList<String> degenerationsList;
  private int matIndex;
  private String[] degenerationNames;
  private JComboBox<String> cmbMatMedia, cmbDegMedia;
  private JComboBox<String> cmbReinfMatMedia;

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterfaceCrossSection
   */
  public ModelCrossSectionListDialog(InternalInterface parent) {
    this.intFrame = parent;
    this.frame = (InsaneInterface) intFrame.getOwner();
    this.combinable = intFrame.getCombinable();
    this.degenerationsList = combinable.getDegenerationsKeys();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.UiRichPrep",
        intFrame.getOwner().getLocale());
    this.bundle2 = ResourceBundle.getBundle("br.ufmg.dees.insane.ui.rich.mesh.langpack.UiRichMeshJogl",
        intFrame.getOwner().getLocale());
    this.w = 500;
    init();
    this.setTitle(bundle2.getString("dlgMCSLTitle"));
    this.setDimensionComponent(this, new Dimension(w, 455));
    this.setLocationRelativeTo(frame);
    this.setResizable(false);
    this.setModal(true);
    this.validate();
  }

  /** Initializes the components of the dialog. */
  public void init() {

    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);
    nf = (DecimalFormat) NumberFormat.getNumberInstance(Locale.UK);
    nf.setMaximumFractionDigits(3);
    nf.setMinimumFractionDigits(3);

    // ......................................................................

    container = getContentPane();
    container.add(BorderLayout.NORTH, getMaterialPanel());
    container.add(BorderLayout.SOUTH, getButtonsPanel());
  }

  /**
   * Return the tab Restraints.
   * 
   * @return sectionPanel
   */
  private JPanel getMaterialPanel() {
    JPanel sectionPanel = new JPanel();
    this.setDimensionComponent(sectionPanel, new Dimension(w, 320));
    sectionPanel.setLayout(new BoxLayout(sectionPanel, BoxLayout.X_AXIS));
    sectionPanel.add(getMaterialListPanel());
    sectionPanel.add(getPropertiesPanel());

    return sectionPanel;
  }

  /**
   * @return materialPanel
   */
  private JPanel getMaterialListPanel() {
    Dimension dimMaterialPanel = new Dimension(200, 320);
    Dimension dimPanelCombo = new Dimension(200, 60);
    Dimension dimComboBox = new Dimension(180, 25);
    Dimension dimPanelList = new Dimension(200, 260);
    Dimension dimScrollPanel = new Dimension(180, 225);

    // ---------------------------------------------------------------------

    JPanel panel = new JPanel();
    panel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMaterial_msg1")));
    panel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 5));
    this.setDimensionComponent(panel, dimPanelCombo);

    // ComboBox
    ArrayList<String> idDegenerationList = combinable.getValidDegenerationTypes();

    cmbDegMedia = new JComboBox<String>();
    for (int i = 0; i < idDegenerationList.size(); i++) {
      cmbDegMedia.addItem(idDegenerationList.get(i));
    }
    cmbDegMedia.setPreferredSize(dimComboBox);

    panel.add(cmbDegMedia);

    // ----------------------------------------------------------------------

    JPanel panel2 = new JPanel();
    panel2.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMaterial_msg2")));
    panel2.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 5));
    this.setDimensionComponent(panel2, dimPanelList);

    listPanel = new JList<String>(updatesDegenerationNames());
    listPanel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    listPanel.setSelectedIndex(0);
    listPanel.setVisibleRowCount(10);
    listPanel.setFixedCellHeight(20);
    listPanel.setAutoscrolls(true);
    listPanel.addListSelectionListener(new ListSelectionListener() {
      @SuppressWarnings("deprecation")
      public void valueChanged(ListSelectionEvent e) {
        if (listPanel.getSelectedValues().length != 0) {
          btnApply.setEnabled(false);
          btnAdd.setEnabled(true);
          btnRemove.setEnabled(true);
          btnModify.setEnabled(true);

          matIndex = listPanel.getSelectedIndex();

          ArrayList<String> cssList = degenerationsList;
          String css = cssList.get(matIndex);
          setDegenerationTypeToShow(css);
          updateCSSPropertiesPanelComponents(css);
          updateCSSPropertiesPanel(css);
        }
      }
    });

    JScrollPane scrollPanel = new JScrollPane(listPanel);
    scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
    listPanel.setForeground(new Color(0, 255, 0));
    listPanel.setBackground(new Color(0, 0, 0));
    this.setDimensionComponent(scrollPanel, dimScrollPanel);

    panel2.add(scrollPanel);

    // ----------------------------------------------------------------------

    setDegenerationTypeToShow(degenerationsList.get(listPanel.getSelectedIndex()));

    // ----------------------------------------------------------------------

    JPanel materialPanel = new JPanel();
    materialPanel.setLayout(new BoxLayout(materialPanel, BoxLayout.Y_AXIS));
    this.setDimensionComponent(materialPanel, dimMaterialPanel);

    materialPanel.add(panel);
    materialPanel.add(panel2);

    return materialPanel;
  }

  /**
   * @return propertiesPanel
   */
  private JPanel getPropertiesPanel() {
    Dimension dimPanelC2 = new Dimension(290, 340);

    propertiesPanel = new JPanel();
    propertiesPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMaterial_msg3")));
    propertiesPanel.setLayout(new BoxLayout(propertiesPanel, BoxLayout.Y_AXIS));
    this.setDimensionComponent(propertiesPanel, dimPanelC2);

    /*ArrayList<String> list = new ArrayList<String>();
    for (int i = 0; i < 8; i++) {
      list.add(" ");
    }*/
 
    // adicionado baseado no diálogo de materiais
    ArrayList<String> keys = new ArrayList<String>();
    HashMap<String, Double> degValues = combinable.getDegenerationValues(degenerationsList.get(0));
    Iterator<String> itr = degValues.keySet().iterator();
    while (itr.hasNext()) {
      String st = itr.next();
      keys.add(st);
    }
    
    Collections.sort(keys);
    
    table = new TwoPanelsTable(propertiesPanel, keys, TwoPanelsTable.COMPONENT_JTEXTFIELD, 160);
    table.setHeader(bundle.getString("dlgMaterial_msg5"), bundle.getString("dlgMaterial_msg6"));
    table.setColors(Color.BLACK, Color.GREEN);
    table.enable();
    table.setEnabled(false);

    /*for (int i = 0; i < list.size(); i++) {
      table.setComponentValue(i, list.get(i));
    }*/
    
    for (int i = 0; i < keys.size(); i++) {
      table.setComponentValue(i, degValues.get(keys.get(i)));
    }
    
    if (combinable.getDegenerationsMap().get(degenerationsList.get(0)) instanceof PDsmearedReinforcement) {
      
      // panel for the comboBox for the matrix
      Dimension dimPanelCombo = new Dimension(270, 60);
      Dimension dimComboBox = new Dimension(160, 25);
      
      panel1 = new JPanel();
      panel1.setBorder(BorderFactory.createTitledBorder("Matrix material"));
      panel1.setLayout(new BoxLayout(panel1, BoxLayout.X_AXIS));

      this.setDimensionComponent(panel1, dimPanelCombo);

      // ComboBox for the matrix
  
      ArrayList<String> idMaterialList = combinable.getMaterialsKeys();

      cmbMatMedia = new JComboBox<String>();
      for (int i = 0; i < idMaterialList.size(); i++) {
        cmbMatMedia.addItem(idMaterialList.get(i));
      }
      this.setDimensionComponent(cmbMatMedia, dimComboBox);
      cmbMatMedia.setEnabled(false);
      panel1.add(cmbMatMedia);

      // btn add new material
      Dimension dimButtons = new Dimension(100, 25);

      btnAddMat = new JButton("New Mat");
      this.setDimensionComponent(btnAddMat, dimButtons);
      btnAddMat.addActionListener(this);
      btnAddMat.setEnabled(false);
      panel1.add(btnAddMat);
      
      propertiesPanel.add(panel1);
      
      // panel for the comboBox for the matrix
      panel3 = new JPanel();
      panel3.setBorder(BorderFactory.createTitledBorder("Reinforcement material"));
      panel3.setLayout(new BoxLayout(panel3, BoxLayout.X_AXIS));

      this.setDimensionComponent(panel3, dimPanelCombo);
      
      // ComboBox for the reinforcement

      cmbReinfMatMedia = new JComboBox<String>();
      for (int i = 0; i < idMaterialList.size(); i++) {
        cmbReinfMatMedia.addItem(idMaterialList.get(i));
      }
      
      this.setDimensionComponent(cmbReinfMatMedia, dimComboBox);
      cmbReinfMatMedia.setEnabled(false);
      panel3.add(cmbReinfMatMedia);
      
      // btn add new material

      btnAddMat2 = new JButton("New Mat");
      this.setDimensionComponent(btnAddMat2, dimButtons);
      btnAddMat2.addActionListener(this);
      btnAddMat2.setEnabled(false);
      panel3.add(btnAddMat2);
      

      propertiesPanel.add(panel3);
      
    } else {
      
      Dimension dimPanelCombo = new Dimension(270, 60);
      Dimension dimComboBox = new Dimension(160, 25);
      panel1 = new JPanel();
      panel1.setBorder(BorderFactory.createTitledBorder("Material"));
      panel1.setLayout(new BoxLayout(panel1, BoxLayout.X_AXIS));

      this.setDimensionComponent(panel1, dimPanelCombo);

      // ComboBox
      ArrayList<String> idMaterialList = combinable.getMaterialsKeys();

      cmbMatMedia = new JComboBox<String>();
      for (int i = 0; i < idMaterialList.size(); i++) {
        cmbMatMedia.addItem(idMaterialList.get(i));
      }
      this.setDimensionComponent(cmbMatMedia, dimComboBox);
      cmbMatMedia.setEnabled(false);
      panel1.add(cmbMatMedia);

      // btn add new material
      Dimension dimButtons = new Dimension(100, 25);

      btnAddMat = new JButton("New Mat");
      this.setDimensionComponent(btnAddMat, dimButtons);
      btnAddMat.addActionListener(this);
      btnAddMat.setEnabled(false);
      panel1.add(btnAddMat);

      propertiesPanel.add(panel1);
    }

    //updateCSSPropertiesPanel(degenerationsList.get(listPanel.getSelectedIndex()));

    return propertiesPanel;
  }

  /**
   * @return panelButtons
   */
  private JPanel getButtonsPanel() {
    JPanel panelButtons = new JPanel();
    panelButtons.setLayout(new BoxLayout(panelButtons, BoxLayout.Y_AXIS));
    this.setDimensionComponent(panelButtons, new Dimension(w, 100));

    // ----------------------------------------------------------------------
    Dimension dimButtons = new Dimension(100, 25);

    btnAdd = new JButton(bundle.getString("btnAdd"));
    this.setDimensionComponent(btnAdd, dimButtons);
    btnAdd.addActionListener(this);

    btnRemove = new JButton(bundle.getString("btnRemove"));
    this.setDimensionComponent(btnRemove, dimButtons);
    btnRemove.addActionListener(this);

    btnModify = new JButton(bundle.getString("btnModify"));
    this.setDimensionComponent(btnModify, dimButtons);
    btnModify.addActionListener(this);

    JPanel panelButtons1 = new JPanel();
    panelButtons1.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMaterial_msg4")));
    panelButtons1.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 0));
    this.setDimensionComponent(panelButtons1, new Dimension(w, 60));

    btnApply = new JButton(bundle.getString("btnApply"));
    this.setDimensionComponent(btnApply, dimButtons);
    btnApply.addActionListener(this);
    getRootPane().setDefaultButton(btnApply);

    panelButtons1.add(btnAdd);
    panelButtons1.add(btnRemove);
    panelButtons1.add(btnModify);
    panelButtons1.add(btnApply);

    btnApply.setEnabled(false);
    btnAdd.setEnabled(true);
    btnRemove.setEnabled(true);
    btnModify.setEnabled(true);

    btnClose = new JButton(bundle.getString("btnClose"));
    this.setDimensionComponent(btnClose, dimButtons);
    btnClose.addActionListener(this);
    getRootPane().setDefaultButton(btnClose);

    JPanel panelButtons2 = new JPanel();
    this.setDimensionComponent(panelButtons2, new Dimension(w, 35));
    panelButtons2.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 5));

    panelButtons2.add(btnClose);
    panelButtons.add(panelButtons1);
    panelButtons.add(panelButtons2);

    return panelButtons;
  }

  /**
   * Updates the material names.
   * 
   * @return degenerationNames
   */
  private String[] updatesDegenerationNames() {
    degenerationsList = combinable.getDegenerationsKeys();

    int nCSS = degenerationsList.size();
    degenerationNames = new String[nCSS];

    for (int i = 0; i < nCSS; i++) {
      degenerationNames[i] = degenerationsList.get(i);
    }

    return degenerationNames;

  }

  /**
   * Updates the names CrossSections.
   * 
   * @param css the degeneration name
   */
  private void updateCSSPropertiesPanel(String css) {
    HashMap<String, Double> degValues = combinable.getDegenerationValues(css);

    if (degValues != null) {
      ArrayList<String> keys = new ArrayList<String>();

      Iterator<String> itr = degValues.keySet().iterator();
      while (itr.hasNext()) {
        String st = itr.next();
        keys.add(st);
      }

      Collections.sort(keys);

      //this.clearTableValues();
      
      table.updateLeftList(keys);
      
      for (int i = 0; i < keys.size(); i++) {
        table.setComponentValue(i, degValues.get(keys.get(i)));
      }

      for (int i = 0; i < keys.size(); i++) {
        table.setComponentValueL(i, keys.get(i));
      }
      
      table.setEnabled(false);
      table.setForeground(new Color(0, 255, 0));
      table.setBackground(new Color(0, 0, 0));

      table.repaint();
      
      if (combinable.getDegenerationsMap().get(css) instanceof PDsmearedReinforcement) {
        try {
          String MatMatrix = ((PDsmearedReinforcement) combinable.getDegenerationsMap().get(css)).getMatMatrix().getLabel();
          cmbMatMedia.setSelectedItem(MatMatrix);
          String MatReinf = ((PDsmearedReinforcement) combinable.getDegenerationsMap().get(css)).getMatReinforcement().getLabel();
          cmbReinfMatMedia.setSelectedItem(MatReinf);
        } catch (NullPointerException e) {
          
        }
        
      } else {
        cmbMatMedia.setSelectedItem(combinable.getMaterialOfDegeneration((String) listPanel.getSelectedValue()));
      }

      
 
    }
  }

  /**
   * Updates the cross section properties panel components.
   * 
   * @param deg The degeneration
   */
  private void updateCSSPropertiesPanelComponents(String deg) {////////////////////////////////////////////////

    if (combinable.getDegenerationsMap().get(deg) instanceof PDsmearedReinforcement) {
    
      propertiesPanel.removeAll();
    
      ArrayList<String> keys = new ArrayList<String>();
      table = new TwoPanelsTable(propertiesPanel, keys, TwoPanelsTable.COMPONENT_JTEXTFIELD, 160); 
      table.setHeader(bundle.getString("dlgMaterial_msg5"), bundle.getString("dlgMaterial_msg6"));
      table.setColors(Color.BLACK, Color.GREEN);
      table.enable();
      table.setEnabled(false);
      
      Dimension dimPanelCombo = new Dimension(290, 50);
      Dimension dimComboBox = new Dimension(270, 20);
      
      ArrayList<String> idMatList = combinable.getMaterialsKeys();
      ArrayList<String> idReinfMatList = combinable.getMaterialsKeys();
 
      // ComboBox for the matrix material
      cmbMatMedia = new JComboBox<String>();
      for (int i = 0; i < idMatList.size(); i++) {
        cmbMatMedia.addItem(idMatList.get(i));
      }      

      panel1 = new JPanel();
      panel1.setBorder(BorderFactory.createTitledBorder("Matrix material"));
      panel1.setLayout(new BoxLayout(panel1, BoxLayout.X_AXIS));

      this.setDimensionComponent(panel1, dimPanelCombo);
      
      cmbMatMedia.setPreferredSize(dimComboBox);
      cmbMatMedia.setEnabled(false);
      cmbMatMedia.addActionListener(this);
      panel1.add(cmbMatMedia);
      
      // btn add new material

      Dimension dimButtons = new Dimension(100, 25);
      btnAddMat = new JButton("New Mat");
      this.setDimensionComponent(btnAddMat, dimButtons);
      btnAddMat.addActionListener(this);
      btnAddMat.setEnabled(false);
      panel1.add(btnAddMat);

      propertiesPanel.add(panel1);
      
      // ComboBox for the reinforcement material
      cmbReinfMatMedia = new JComboBox<String>();
      for (int i = 0; i < idReinfMatList.size(); i++) {
        cmbReinfMatMedia.addItem(idReinfMatList.get(i));
      }      

      panel3 = new JPanel();
      panel3.setBorder(BorderFactory.createTitledBorder("Reinforcement material"));
      panel3.setLayout(new BoxLayout(panel3, BoxLayout.X_AXIS));
      
      this.setDimensionComponent(panel3, dimPanelCombo);
      
      cmbReinfMatMedia.setPreferredSize(dimComboBox);
      cmbReinfMatMedia.setEnabled(false);
      cmbReinfMatMedia.addActionListener(this);
      panel3.add(cmbReinfMatMedia);
      
      // btn add new material
      
      btnAddMat2 = new JButton("New Mat");
      this.setDimensionComponent(btnAddMat2, dimButtons);
      btnAddMat2.addActionListener(this);
      btnAddMat2.setEnabled(false);
      panel3.add(btnAddMat2);

      propertiesPanel.add(panel3);
      
      this.validate();
      
    } else {
      
      propertiesPanel.removeAll();
      
      ArrayList<String> keys = new ArrayList<String>();
      table = new TwoPanelsTable(propertiesPanel, keys, TwoPanelsTable.COMPONENT_JTEXTFIELD, 160); 
      table.setHeader(bundle.getString("dlgMaterial_msg5"), bundle.getString("dlgMaterial_msg6"));
      table.setColors(Color.BLACK, Color.GREEN);
      table.enable();
      table.setEnabled(false);
      
      Dimension dimPanelCombo = new Dimension(290, 50);
      Dimension dimComboBox = new Dimension(270, 20);
      
      ArrayList<String> idMatList = combinable.getMaterialsKeys();
 
      // ComboBox
      cmbMatMedia = new JComboBox<String>();
      for (int i = 0; i < idMatList.size(); i++) {
        cmbMatMedia.addItem(idMatList.get(i));
      }      

      panel1 = new JPanel();
      panel1.setBorder(BorderFactory.createTitledBorder("Material"));
      panel1.setLayout(new BoxLayout(panel1, BoxLayout.X_AXIS));

      this.setDimensionComponent(panel1, dimPanelCombo);
      
      cmbMatMedia.setPreferredSize(dimComboBox);
      cmbMatMedia.setEnabled(false);
      cmbMatMedia.addActionListener(this);
      panel1.add(cmbMatMedia);
      
      // btn add new material

      Dimension dimButtons = new Dimension(100, 25);
      btnAddMat = new JButton("New Mat");
      this.setDimensionComponent(btnAddMat, dimButtons);
      btnAddMat.addActionListener(this);
      btnAddMat.setEnabled(false);
      panel1.add(btnAddMat);

      propertiesPanel.add(panel1);
      
      this.validate();
      
      
    }
   
    
  }
  
  
  /**
   * Clear table.
   */
  private void clearTableValues() {
    ArrayList<String> list = new ArrayList<String>();
    for (int i = 0; i < 8; i++) {
      list.add(" ");
    }

    for (int i = 0; i < list.size(); i++) {
      table.setComponentValueL(i, list.get(i));
    }

    for (int i = 0; i < list.size(); i++) {
      table.setComponentValue(i, list.get(i));
    }

  }

  /**
   * Adds a new material.
   */
  private void addDegeneration() {
    String currentCSSMedia = (String) (cmbDegMedia.getSelectedItem());
    CrossSectionNameDialog dlg = new CrossSectionNameDialog(frame, this, degenerationsList);

    if (dlg.getOptionButton() == 0) {

      String newName = dlg.getName();
      if (currentCSSMedia.equals("CrossSection")) {

        InternalInterfaceCrossSection newIntFrame = new InternalInterfaceCrossSection();
        newIntFrame.setCombinable(combinable);
        intFrame.getOwner().addInternalFrame(newIntFrame);
        newIntFrame.setModelName(newName);
        newIntFrame.setPath(((InsaneInternalInterface) intFrame).getPath());
        dispose();

      } else {
        combinable.addDegeneration(newName, currentCSSMedia, combinable.getValidDegenerationMap(currentCSSMedia));
      }

      listPanel.setListData(this.updatesDegenerationNames());
      listPanel.repaint();
      listPanel.setSelectedValue(newName, true);
      matIndex = listPanel.getSelectedIndex();

      table.setEnabled(true);

      btnApply.setEnabled(true);
      btnAdd.setEnabled(false);
      btnRemove.setEnabled(false);
      btnModify.setEnabled(false);
      cmbDegMedia.setEnabled(false);
      listPanel.setEnabled(false);

      cmbMatMedia.setEnabled(true);
      btnAddMat.setEnabled(true);
      
      if (combinable.getDegenerationsMap().get(degenerationsList.get(matIndex)) instanceof PDsmearedReinforcement) {
        cmbDegMedia.setEnabled(true);
        btnAddMat2.setEnabled(true);
      }
      

    }

  }

  /**
   * Removes a material from the list, as long as it's not used.
   */
  @SuppressWarnings("deprecation")
  private void removeDegeneration() {
    LinkedList<Edge> edgesList = ((IView) intFrame.getView()).getController().getModel().getEdgesList();
    LinkedList<Face> facesList = ((IView) intFrame.getView()).getController().getModel().getFacesList();

    if (combinable.getAnalysisModel() instanceof FrameElmAnalysis) {
      if (listPanel.getSelectedValues().length != 0) {
        String matName = degenerationsList.get(matIndex);
        int value;
        value = JOptionPane.showConfirmDialog(this, bundle.getString("dlgCrossSec_msg6") + matName,
            bundle.getString("dlgAlertMsg1"), JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (value == JOptionPane.YES_OPTION) {
          int total = 0;
          if (!edgesList.isEmpty()) {
            for (int j = 0; j < edgesList.size(); j++) {
              if (edgesList.get(j).getValues().containsKey("DEGENERATION")) {
                if (edgesList.get(j).getValues().get("DEGENERATION").equals(degenerationsList.get(matIndex))) {
                  total++;
                  j = edgesList.size();
                }
              }
            }

            if ((total != 0) || (degenerationsList.size() == 1.0)) {
              String msg = bundle.getString("dlgCrossSec_msg31");
              frame.getStatusBar().addText(msg);
              JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
            } else {
              combinable.getDegenerationsMap().remove(degenerationsList.get(matIndex));
              degenerationsList.remove(matIndex);
              listPanel.setListData(this.updatesDegenerationNames());
              listPanel.repaint();
              listPanel.setSelectedIndex(0);
            }
          } else {
            combinable.getDegenerationsMap().remove(degenerationsList.get(matIndex));
            degenerationsList.remove(matIndex);
            listPanel.setListData(this.updatesDegenerationNames());
            listPanel.repaint();
            listPanel.setSelectedIndex(0);
          }
        }
      }
    } else {
      if (listPanel.getSelectedValues().length != 0) {
        String matName = degenerationsList.get(matIndex);
        int value;
        value = JOptionPane.showConfirmDialog(this, bundle.getString("dlgCrossSec_msg6") + matName,
            bundle.getString("dlgAlertMsg1"), JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (value == JOptionPane.YES_OPTION) {
          int total = 0;
          if (!facesList.isEmpty()) {
            for (int j = 0; j < facesList.size(); j++) {
              if (facesList.get(j).getValues().containsKey("DEGENERATION")) {
                if (facesList.get(j).getValues().get("DEGENERATION").equals(degenerationsList.get(matIndex))) {
                  total++;
                  j = facesList.size();
                }
              }
            }

            if ((total != 0) || (degenerationsList.size() == 1.0)) {
              String msg = bundle.getString("dlgCrossSec_msg31");
              frame.getStatusBar().addText(msg);
              JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
            } else {
              combinable.getDegenerationsMap().remove(degenerationsList.get(matIndex));
              degenerationsList.remove(matIndex);
              listPanel.setListData(this.updatesDegenerationNames());
              listPanel.repaint();
              listPanel.setSelectedIndex(0);
            }
          } else {
            combinable.getDegenerationsMap().remove(degenerationsList.get(matIndex));
            degenerationsList.remove(matIndex);
            listPanel.setListData(this.updatesDegenerationNames());
            listPanel.repaint();
            listPanel.setSelectedIndex(0);
          }
        }
      }
    }
  }

  /**
   * Modifies a cross section from a FEM Model.
   */
  @SuppressWarnings("deprecation")
  private void modifyMaterial() {
    if (listPanel.getSelectedValues().length != 0) {
      matIndex = listPanel.getSelectedIndex();

      table.setEnabled(true);
      cmbMatMedia.setEnabled(true);
      btnAddMat.setEnabled(true);
      btnApply.setEnabled(true);
      btnAdd.setEnabled(false);
      btnRemove.setEnabled(false);
      btnModify.setEnabled(false);
      cmbDegMedia.setEnabled(false);
      listPanel.setEnabled(false);
      
      String deg = degenerationsList.get(this.matIndex);
      if (combinable.getDegenerationsMap().get(deg) instanceof PDsmearedReinforcement) { 
        cmbReinfMatMedia.setEnabled(true);
        btnAddMat2.setEnabled(true);
      }
    }

  }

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

  @Override
  public void actionPerformed(ActionEvent e) {
    String deg = degenerationsList.get(this.matIndex);
    if (e.getSource() == btnApply) {
      
      ArrayList<String> keys = new ArrayList<String>();
      Iterator<String> itr = combinable.getDegenerationValues(deg).keySet().iterator();
      while (itr.hasNext()) {
        keys.add(itr.next());
      }
      Collections.sort(keys);

      int cont = combinable.getDegenerationValues(deg).keySet().size();

      for (int i = 0; i < cont; i++) {
        Double value = ((Double) table.getComponentValue(i));
        combinable.setDegenerationValues(deg, keys.get(i), value);

      }
      
      if (combinable.getDegenerationsMap().get(deg) instanceof PDsmearedReinforcement) { 
        Material matMatrix = combinable.getMaterialsMap().get(cmbMatMedia.getSelectedItem() + "");
        ((PDsmearedReinforcement) combinable.getDegenerationsMap().get(deg)).setMatMatrix(matMatrix);
        Material matReinf = combinable.getMaterialsMap().get(cmbReinfMatMedia.getSelectedItem() + "");
        ((PDsmearedReinforcement) combinable.getDegenerationsMap().get(deg)).setMatReinforcement(matReinf);
      } else {
        combinable.setMaterialAtDegeneration(deg, "PrescribedDegeneration", cmbMatMedia.getSelectedItem() + "");
      }


      table.setEnabled(false);

      btnApply.setEnabled(false);
      btnAdd.setEnabled(true);
      btnRemove.setEnabled(true);
      btnModify.setEnabled(true);
      cmbDegMedia.setEnabled(true);
      listPanel.setEnabled(true);
      cmbMatMedia.setEnabled(false);
      btnAddMat.setEnabled(false);
      if (combinable.getDegenerationsMap().get(deg) instanceof PDsmearedReinforcement) {
        cmbReinfMatMedia.setEnabled(false);
        btnAddMat2.setEnabled(false);
      }

      this.setVisible(true);
      
    } else if (e.getSource() == btnAdd) {
      this.addDegeneration();
    } else if (e.getSource() == btnRemove) {
      this.removeDegeneration();
    } else if (e.getSource() == btnModify) {
      this.modifyMaterial();
    } else if (e.getSource() == btnAddMat) {
      CreateMaterialCommand mat = new CreateMaterialCommand(intFrame);
      mat.execute();

      // ComboBox
      ArrayList<String> idMaterialList = combinable.getMaterialsKeys();
      cmbMatMedia.removeAllItems();

      for (int i = 0; i < idMaterialList.size(); i++) {
        cmbMatMedia.addItem(idMaterialList.get(i));
      }
      
      panel1.repaint();
      cmbMatMedia.repaint();
      
      if (combinable.getDegenerationsMap().get(deg) instanceof PDsmearedReinforcement) {
        panel3.repaint();
        cmbReinfMatMedia.repaint();
      }

    } else {
      
      this.setVisible(false);
      this.dispose();
      
      
    }
  }

  /**
   * Sets a degeneration type to show.
   * 
   * @param css The degeneration
   */
  private void setDegenerationTypeToShow(String css) {
    for (int i = 0; i < cmbDegMedia.getItemCount(); i++) {
      if (cmbDegMedia.getItemAt(i).equals(Degeneration.getNameOfInstance(combinable.getDegenerationsMap().get(css)))) {
        cmbDegMedia.setSelectedIndex(i);
        i = cmbDegMedia.getItemCount();
      }
    }
  }

}
