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

import br.ufmg.dees.insane.analysismodel.MicromorphicMedia;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.TwoPanelsTable;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.MicromorphicLinearElasticIsotropic;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.VolumetricDeviatoricMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.VolumetricMaterial;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.InelasticLaw;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.GeometricCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldGeneralMaterial;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldMaterial;
import br.ufmg.dees.insane.parser.combinations.Combinable;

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
import java.util.Locale;
import java.util.ResourceBundle;

import javax.naming.OperationNotSupportedException;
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
 * @author Cordeiro, Debora & Pitangueira, Roque & Lopes, Leandro
 * @since 01/10/2007
 * @version 01/04/2015
 */
public class ModelMaterialListDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  public static final int OK_OPTION = 0;
  public static final int CANCEL_OPTION = 1;
  private JButton btnClose;
  private JButton btnAdd;
  private JButton btnRemove;
  private JButton btnModify;
  private JButton btnApply;

  private JPanel propertiesPanel;

  private JList<String> listPanel;
  private TwoPanelsTable tableMaterial;
  private TwoPanelsTable tableDamageLaw;
  private TwoPanelsTable tableTensionLaw;
  private TwoPanelsTable tableCompressionLaw;
  private TwoPanelsTable tableDeviatoricLaw;
  private TwoPanelsTable tableEnergDegFunc;
  private TwoPanelsTable tableGeoCrackFunc;
  private InternalInterface intFrame;
  private InsaneInterface frame;
  private Combinable combinable;
  private int w;
  private Container container;
  private NumberFormat nf;
  private ResourceBundle bundle;
  private ArrayList<String> materialsList;
  private ArrayList<String> sectionsList;
  private int matIndex;
  private String[] columnName;
  private String[] materialNames;
  private JComboBox<String> cmbMatMedia;
  private JComboBox<String> cmbDamageLaw;
  private JComboBox<String> cmbTensionLaw;
  private JComboBox<String> cmbCompressionLaw;
  private JComboBox<String> cmbDeviatoricLaw;
  private JComboBox<String> cmbMicrocontinuum;
  private JComboBox<String> cmbEnergDegFunc;
  private JComboBox<String> cmbGeoCrackFunc;
  
  private String materialCategory = "none";
  private final String PHASE_FIELD_MATERIAL = "PHASE_FIELD_GENERAL_MATERIAL";
  

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterface
   */
  public ModelMaterialListDialog(InternalInterface parent) {
    this.intFrame = parent;
    this.frame = (InsaneInterface) intFrame.getOwner();
    this.combinable = intFrame.getCombinable();
    this.materialsList = combinable.getMaterialsKeys();
    this.sectionsList = combinable.getDegenerationsKeys();
    this.bundle = ResourceBundle.getBundle("UiRichPrep",
        intFrame.getOwner().getLocale());
    this.w = 500;
    columnName = new String[2];
    columnName[0] = bundle.getString("dlgMaterial_msg5");
    columnName[1] = bundle.getString("dlgMaterial_msg6");
    
    if ((combinable.getMaterialsMap().get(materialsList.get(0)) instanceof PhaseFieldGeneralMaterial)) {
      materialCategory = this.PHASE_FIELD_MATERIAL;
    }
    
    init();
    this.setTitle(bundle.getString("dlgMaterial_msg0"));
    if (materialCategory.equals(this.PHASE_FIELD_MATERIAL)) {
      this.setDimensionComponent(this, new Dimension(w, 550));
    } else if (!(combinable.getMaterialsMap().get(materialsList.get(0)) instanceof VolumetricMaterial)) {
      this.setDimensionComponent(this, new Dimension(w, 455));
    } else if (!(combinable.getMaterialsMap().get(materialsList.get(0)) instanceof VolumetricDeviatoricMaterial)) {
      this.setDimensionComponent(this, new Dimension(w, 550));
    } else {
      this.setDimensionComponent(this, new Dimension(w, 710));
    }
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
    if (materialCategory.equals(this.PHASE_FIELD_MATERIAL)) {
      this.setDimensionComponent(sectionPanel, new Dimension(w, 415));
    } else if (!(combinable.getMaterialsMap().get(materialsList.get(0)) instanceof VolumetricMaterial)) {
      this.setDimensionComponent(sectionPanel, new Dimension(w, 320));
    } else if (!(combinable.getMaterialsMap().get(materialsList.get(0)) instanceof VolumetricDeviatoricMaterial)) {
      this.setDimensionComponent(sectionPanel, new Dimension(w, 415));
    } else {
      this.setDimensionComponent(sectionPanel, new Dimension(w, 575));
    }
    sectionPanel.setLayout(new BoxLayout(sectionPanel, BoxLayout.X_AXIS));
    sectionPanel.add(getMaterialListPanel());
    sectionPanel.add(getPropertiesPanel());

    return sectionPanel;
  }

  /**
   * Returns materialPanel.
   * @return materialPanel
   */
  private JPanel getMaterialListPanel() {
    Dimension dimMaterialPanel;
    Dimension dimPanelList;
    Dimension dimScrollPanel;
    
    if (materialCategory.equals(this.PHASE_FIELD_MATERIAL)) {
      dimMaterialPanel = new Dimension(200, 415);
      dimPanelList = new Dimension(200, 355);
      dimScrollPanel = new Dimension(180, 320);
    } else if (!(combinable.getMaterialsMap().get(materialsList.get(0)) instanceof VolumetricMaterial)) {
      dimMaterialPanel = new Dimension(200, 320);
      dimPanelList = new Dimension(200, 260);
      dimScrollPanel = new Dimension(180, 225);
    } else if (!(combinable.getMaterialsMap().get(materialsList.get(0)) instanceof VolumetricDeviatoricMaterial)) {
      dimMaterialPanel = new Dimension(200, 415);
      dimPanelList = new Dimension(200, 355);
      dimScrollPanel = new Dimension(180, 320);
    } else {
      dimMaterialPanel = new Dimension(200, 575);
      dimPanelList = new Dimension(200, 515);
      dimScrollPanel = new Dimension(180, 480);
    }

    JPanel panel1 = new JPanel();
    panel1.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMaterial_msg1")));
    panel1.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 5));
    Dimension dimPanelCombo = new Dimension(200, 60);
    this.setDimensionComponent(panel1, dimPanelCombo);

    // ComboBox
    ArrayList<String> idMaterialList = combinable.getValidMaterialTypes();

    cmbMatMedia = new JComboBox<String>();
    for (int i = 0; i < idMaterialList.size(); i++) {
      cmbMatMedia.addItem(idMaterialList.get(i));
    }
    Dimension dimComboBox = new Dimension(180, 25);
    cmbMatMedia.setPreferredSize(dimComboBox);

    panel1.add(cmbMatMedia);

    JPanel panel2 = new JPanel();
    panel2.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMaterial_msg2")));
    panel2.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 5));
    this.setDimensionComponent(panel2, dimPanelList);

    listPanel = new JList<String>(updatesMaterialNames());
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

          ArrayList<String> matList = materialsList;
          String mat = matList.get(matIndex);
          setMaterialMediaToShow(mat);
          updateMatPropertiesPanel(mat);
        }
      }
    });

    JScrollPane scrollPanel = new JScrollPane(listPanel);
    scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
    listPanel.setForeground(new Color(0, 255, 0));
    listPanel.setBackground(new Color(0, 0, 0));
    this.setDimensionComponent(scrollPanel, dimScrollPanel);

    panel2.add(scrollPanel);

    setMaterialMediaToShow(materialsList.get(listPanel.getSelectedIndex()));

    JPanel materialPanel = new JPanel();
    materialPanel.setLayout(new BoxLayout(materialPanel, BoxLayout.Y_AXIS));
    this.setDimensionComponent(materialPanel, dimMaterialPanel);

    materialPanel.add(panel1);
    materialPanel.add(panel2);

    return materialPanel;
  }

  /**
   * Returns propertiesPanel.
   * @return propertiesPanel
   */
  private JPanel getPropertiesPanel() {
    Dimension dimPanelC2;
    
    if (this.materialCategory.equals(PHASE_FIELD_MATERIAL)) {
      dimPanelC2 = new Dimension(290, 575);
    } else if (!(combinable.getMaterialsMap().get(materialsList.get(0)) instanceof VolumetricMaterial)) {
      dimPanelC2 = new Dimension(290, 320);
    } else if (!(combinable.getMaterialsMap().get(materialsList.get(0)) instanceof VolumetricDeviatoricMaterial)) {
      dimPanelC2 = new Dimension(290, 415);
    } else {
      dimPanelC2 = new Dimension(290, 575);
    }

    propertiesPanel = new JPanel();
    propertiesPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMaterial_msg3")));
    propertiesPanel.setLayout(new BoxLayout(propertiesPanel, BoxLayout.Y_AXIS));
    this.setDimensionComponent(propertiesPanel, dimPanelC2);

    if (materialsList.isEmpty()) {
      intFrame.getCombinable().addMaterial("Material", "LinearElasticIsotropic",
          intFrame.getCombinable().getValidMaterialMap("LinearElasticIsotropic"));
    }

    ArrayList<String> keys = new ArrayList<String>();
    HashMap<String, Double> matValues = combinable.getMaterialValues(materialsList.get(0));
    Iterator<String> itr = matValues.keySet().iterator();
    while (itr.hasNext()) {
      String st = itr.next();
      keys.add(st);
    }

    Collections.sort(keys);

    tableMaterial = new TwoPanelsTable(propertiesPanel, keys, TwoPanelsTable.COMPONENT_JTEXTFIELD, 160);
    tableMaterial.setHeader(bundle.getString("dlgMaterial_msg5"), bundle.getString("dlgMaterial_msg6"));
    tableMaterial.setColors(Color.BLACK, Color.GREEN);
    tableMaterial.enable();
    tableMaterial.setEnabled(false);

    for (int i = 0; i < keys.size(); i++) {
      tableMaterial.setComponentValue(i, matValues.get(keys.get(i)));
    }

    if (Material.requiresDamageLaw(combinable.getMaterialsMap().get(materialsList.get(0)))) {

      Dimension dimPanelCombo = new Dimension(290, 50);

      JPanel panel1 = new JPanel();
      panel1.setBorder(BorderFactory.createTitledBorder("Inelastic Law"));
      panel1.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 5));
      this.setDimensionComponent(panel1, dimPanelCombo);

      // ComboBox
      ArrayList<String> idDamageLawList = combinable.getValidInelasticLawTypes();

      cmbDamageLaw = new JComboBox<String>();
      for (int i = 0; i < idDamageLawList.size(); i++) {
        cmbDamageLaw.addItem(idDamageLawList.get(i));
      }

      try {
        cmbDamageLaw.setSelectedItem(
            InelasticLaw.getDescription(combinable.getMaterialsMap().get(materialsList.get(0)).getDamageLaw()));
      } catch (NullPointerException e) {
        //TODO
      }

      Dimension dimComboBox = new Dimension(270, 20);
      cmbDamageLaw.setPreferredSize(dimComboBox);
      cmbDamageLaw.setEnabled(false);
      cmbDamageLaw.addActionListener(this);
      panel1.add(cmbDamageLaw);

      propertiesPanel.add(panel1);

      ArrayList<String> keys1 = new ArrayList<String>();
      HashMap<String, Double> damValues;

      try {
        damValues = combinable.getMaterialsMap().get(materialsList.get(0)).getDamageLaw().getInelasticLawValues();
        Iterator<String> itr1 = damValues.keySet().iterator();
        while (itr1.hasNext()) {
          String st = itr1.next();
          keys1.add(st);
        }
      } catch (NullPointerException e) {
        damValues = null;
        for (int i = 0; i < 6; i++) {
          keys1.add(" ");
        }
      }

      Collections.sort(keys1);

      tableDamageLaw = new TwoPanelsTable(propertiesPanel, keys1, TwoPanelsTable.COMPONENT_JTEXTFIELD, 160);
      tableDamageLaw.setHeader(bundle.getString("dlgMaterial_msg5"), bundle.getString("dlgMaterial_msg6"));
      tableDamageLaw.setColors(Color.BLACK, Color.GREEN);
      tableDamageLaw.enable();
      tableDamageLaw.setEnabled(false);

      try {
        for (int i = 0; i < keys1.size(); i++) {
          tableDamageLaw.setComponentValue(i, damValues.get(keys1.get(i)));
        }
      } catch (NullPointerException e) {
        for (int i = 0; i < keys1.size(); i++) {
          tableDamageLaw.setComponentValue(i, keys1.get(i));
        }
      }
    }

    if (combinable.getMaterialsMap().get(materialsList.get(0)) instanceof VolumetricMaterial) {

      Dimension dimPanelCombo = new Dimension(290, 50);

      // VolumetricTensionLaw

      JPanel panel1 = new JPanel();
      panel1.setBorder(BorderFactory.createTitledBorder("Volumetric Tension Law"));
      panel1.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 5));
      this.setDimensionComponent(panel1, dimPanelCombo);

      // ComboBox
      ArrayList<String> idDamageLawList = combinable.getValidInelasticLawTypes();
      cmbTensionLaw = new JComboBox<String>();
      for (int i = 0; i < idDamageLawList.size(); i++) {
        cmbTensionLaw.addItem(idDamageLawList.get(i));
      }

      try {
        cmbTensionLaw.setSelectedItem(InelasticLaw.getDescription(
            ((VolumetricMaterial) combinable.getMaterialsMap().get(materialsList.get(0))).getVolumetricTensionLaw()));
      } catch (NullPointerException e) {
        // TODO
      }

      Dimension dimComboBox = new Dimension(270, 20);
      cmbTensionLaw.setPreferredSize(dimComboBox);
      cmbTensionLaw.setEnabled(false);
      cmbTensionLaw.addActionListener(this);
      panel1.add(cmbTensionLaw);

      propertiesPanel.add(panel1);

      ArrayList<String> keys1 = new ArrayList<String>();
      HashMap<String, Double> tensionLawValues;

      try {
        tensionLawValues = ((VolumetricMaterial) combinable.getMaterialsMap().get(materialsList.get(0)))
            .getVolumetricTensionLaw().getInelasticLawValues();
        Iterator<String> itr1 = tensionLawValues.keySet().iterator();
        while (itr1.hasNext()) {
          String st = itr1.next();
          keys1.add(st);
        }
      } catch (NullPointerException e) {
        tensionLawValues = null;
        for (int i = 0; i < 6; i++) {
          keys1.add(" ");
        }
      }

      Collections.sort(keys1);

      tableTensionLaw = new TwoPanelsTable(propertiesPanel, keys1, TwoPanelsTable.COMPONENT_JTEXTFIELD, 160);
      tableTensionLaw.setHeader(bundle.getString("dlgMaterial_msg5"), bundle.getString("dlgMaterial_msg6"));
      tableTensionLaw.setColors(Color.BLACK, Color.GREEN);
      tableTensionLaw.enable();
      tableTensionLaw.setEnabled(false);

      try {
        for (int i = 0; i < keys1.size(); i++) {
          tableTensionLaw.setComponentValue(i, tensionLawValues.get(keys1.get(i)));
        }
      } catch (NullPointerException e) {
        for (int i = 0; i < keys1.size(); i++) {
          tableTensionLaw.setComponentValue(i, keys1.get(i));
        }
      }

      // VolumetricCompressionLaw

      JPanel panel2 = new JPanel();
      panel2.setBorder(BorderFactory.createTitledBorder("Volumetric Compression Law"));
      panel2.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 5));
      this.setDimensionComponent(panel2, dimPanelCombo);

      // ComboBox
      cmbCompressionLaw = new JComboBox<String>();
      for (int i = 0; i < idDamageLawList.size(); i++) {
        cmbCompressionLaw.addItem(idDamageLawList.get(i));
      }

      try {
        cmbCompressionLaw.setSelectedItem(
            InelasticLaw.getDescription(((VolumetricMaterial) combinable.getMaterialsMap().get(materialsList.get(0)))
                .getVolumetricCompressionLaw()));
      } catch (NullPointerException e) {
        // TODO
      }

      cmbCompressionLaw.setPreferredSize(dimComboBox);
      cmbCompressionLaw.setEnabled(false);
      cmbCompressionLaw.addActionListener(this);
      panel2.add(cmbCompressionLaw);

      propertiesPanel.add(panel2);

      ArrayList<String> keys2 = new ArrayList<String>();
      HashMap<String, Double> compressionLawValues;

      try {
        compressionLawValues = ((VolumetricMaterial) combinable.getMaterialsMap().get(materialsList.get(0)))
            .getVolumetricCompressionLaw().getInelasticLawValues();
        Iterator<String> itr2 = compressionLawValues.keySet().iterator();
        while (itr2.hasNext()) {
          String st = itr2.next();
          keys2.add(st);
        }
      } catch (NullPointerException e) {
        compressionLawValues = null;
        for (int i = 0; i < 6; i++) {
          keys2.add(" ");
        }
      }

      Collections.sort(keys2);

      tableCompressionLaw = new TwoPanelsTable(propertiesPanel, keys2, TwoPanelsTable.COMPONENT_JTEXTFIELD, 160);
      tableCompressionLaw.setHeader(bundle.getString("dlgMaterial_msg5"), bundle.getString("dlgMaterial_msg6"));
      tableCompressionLaw.setColors(Color.BLACK, Color.GREEN);
      tableCompressionLaw.enable();
      tableCompressionLaw.setEnabled(false);

      try {
        for (int i = 0; i < keys2.size(); i++) {
          tableCompressionLaw.setComponentValue(i, compressionLawValues.get(keys2.get(i)));
        }
      } catch (NullPointerException e) {
        for (int i = 0; i < keys2.size(); i++) {
          tableCompressionLaw.setComponentValue(i, keys2.get(i));
        }
      }

      // DeviatoricLaw
      if (combinable.getMaterialsMap().get(materialsList.get(0)) instanceof VolumetricDeviatoricMaterial) {

        JPanel panel3 = new JPanel();
        panel3.setBorder(BorderFactory.createTitledBorder("Deviatoric Law"));
        panel3.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 5));
        this.setDimensionComponent(panel3, dimPanelCombo);

        // ComboBox
        cmbDeviatoricLaw = new JComboBox<String>();
        for (int i = 0; i < idDamageLawList.size(); i++) {
          cmbDeviatoricLaw.addItem(idDamageLawList.get(i));
        }

        try {
          cmbDeviatoricLaw.setSelectedItem(InelasticLaw
              .getDescription(((VolumetricDeviatoricMaterial) combinable.getMaterialsMap().get(materialsList.get(0)))
                  .getDeviatoricLaw()));
        } catch (NullPointerException e) {
          // TODO
        }

        cmbDeviatoricLaw.setPreferredSize(dimComboBox);
        cmbDeviatoricLaw.setEnabled(false);
        cmbDeviatoricLaw.addActionListener(this);
        panel3.add(cmbDeviatoricLaw);

        propertiesPanel.add(panel3);

        ArrayList<String> keys3 = new ArrayList<String>();
        HashMap<String, Double> deviatoricLawValues;

        try {
          deviatoricLawValues = ((VolumetricDeviatoricMaterial) combinable.getMaterialsMap().get(materialsList.get(0)))
              .getDeviatoricLaw().getInelasticLawValues();
          Iterator<String> itr3 = deviatoricLawValues.keySet().iterator();
          while (itr3.hasNext()) {
            String st = itr3.next();
            keys3.add(st);
          }
        } catch (NullPointerException e) {
          deviatoricLawValues = null;
          for (int i = 0; i < 6; i++) {
            keys3.add(" ");
          }
        }

        Collections.sort(keys3);

        tableDeviatoricLaw = new TwoPanelsTable(propertiesPanel, keys3, TwoPanelsTable.COMPONENT_JTEXTFIELD, 160);
        tableDeviatoricLaw.setHeader(bundle.getString("dlgMaterial_msg5"), bundle.getString("dlgMaterial_msg6"));
        tableDeviatoricLaw.setColors(Color.BLACK, Color.GREEN);
        tableDeviatoricLaw.enable();
        tableDeviatoricLaw.setEnabled(false);

        try {
          for (int i = 0; i < keys3.size(); i++) {
            tableDeviatoricLaw.setComponentValue(i, deviatoricLawValues.get(keys3.get(i)));
          }
        } catch (NullPointerException e) {
          for (int i = 0; i < keys3.size(); i++) {
            tableDeviatoricLaw.setComponentValue(i, keys3.get(i));
          }
        }
      }
    }
        
    if (combinable.getAnalysisModel() instanceof MicromorphicMedia) {
      
      Dimension dimPanelCombo = new Dimension(290, 50);

      JPanel panel3 = new JPanel();
      panel3.setBorder(BorderFactory.createTitledBorder("Microcontinuum (RVE) geometry"));
      panel3.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 5));
      this.setDimensionComponent(panel3, dimPanelCombo);

      // ComboBox
      ArrayList<String> idMicrocontinuumList = combinable.getValidMicrocontinuumTypes();

      cmbMicrocontinuum = new JComboBox<String>();
      for (int i = 0; i < idMicrocontinuumList.size(); i++) {
        cmbMicrocontinuum.addItem(idMicrocontinuumList.get(i));
      }

      try {
        cmbMicrocontinuum.setSelectedItem(combinable.getMaterialsMap().get(materialsList.get(0)).getMicrocontinuumGeometry());
      } catch (NullPointerException e) {
        //TODO
      }

      Dimension dimComboBox = new Dimension(270, 20);
      cmbMicrocontinuum.setPreferredSize(dimComboBox);
      cmbMicrocontinuum.setEnabled(false);
      cmbMicrocontinuum.addActionListener(this);
      panel3.add(cmbMicrocontinuum);

      propertiesPanel.add(panel3);
      
    }
    
    //Phase Field General Material
    if(Material.requiresGeometricCrackFunction(combinable.getMaterialsMap().get(materialsList.get(0)))) {
      Dimension dimPanelCombo = new Dimension(290, 50);

      JPanel panel1 = new JPanel();
      panel1.setBorder(BorderFactory.createTitledBorder("Geometric Crack Function"));
      panel1.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 5));
      this.setDimensionComponent(panel1, dimPanelCombo);
      
      // ComboBox
      ArrayList<String> idGeoCrackFuncList = combinable.getValidGeometricCrackFunctionTypes();

      cmbGeoCrackFunc = new JComboBox<String>();
      for (int i = 0; i < idGeoCrackFuncList.size(); i++) {
        cmbGeoCrackFunc.addItem(idGeoCrackFuncList.get(i));
      }

      try {
        cmbGeoCrackFunc.setSelectedItem(
            GeometricCrackFunction.getDescription(combinable.getMaterialsMap().get(materialsList.get(0))
                .getGeometricCrackFunction()));
      } catch (NullPointerException e) {
        //TODO
      }

      Dimension dimComboBox = new Dimension(270, 20);
      cmbGeoCrackFunc.setPreferredSize(dimComboBox);
      cmbGeoCrackFunc.setEnabled(false);
      cmbGeoCrackFunc.addActionListener(this);
      panel1.add(cmbGeoCrackFunc);

      propertiesPanel.add(panel1);
      
      ArrayList<String> keys1 = new ArrayList<String>();
      HashMap<String, Double> geoCrackValues;

      try {
        geoCrackValues = combinable.getMaterialsMap().get(materialsList.get(0)).getGeometricCrackFunction().getGeoCrackFuncValues();
        Iterator<String> itr1 = geoCrackValues.keySet().iterator();
        while (itr1.hasNext()) {
          String st = itr1.next();
          keys1.add(st);
        }
      } catch (NullPointerException e) {
        geoCrackValues = null;
        keys1 = new ArrayList<String>();
      }
      
      Collections.sort(keys1);

      tableGeoCrackFunc = new TwoPanelsTable(propertiesPanel, keys1, TwoPanelsTable.COMPONENT_JTEXTFIELD, 160);
      tableGeoCrackFunc.setHeader(bundle.getString("dlgMaterial_msg5"), bundle.getString("dlgMaterial_msg6"));
      tableGeoCrackFunc.setColors(Color.BLACK, Color.GREEN);
      tableGeoCrackFunc.enable();
      tableGeoCrackFunc.setEnabled(false);

      try {
        for (int i = 0; i < keys1.size(); i++) {
          tableGeoCrackFunc.setComponentValue(i, geoCrackValues.get(keys1.get(i)));
        }
      } catch (NullPointerException e) {
        for (int i = 0; i < keys1.size(); i++) {
          tableGeoCrackFunc.setComponentValue(i, keys1.get(i));
        }
      }
    }
    
    if (Material.requiresEnergeticDegradationFunction(combinable.getMaterialsMap().get(materialsList.get(0)))) {
      Dimension dimPanelCombo = new Dimension(290, 50);

      JPanel panel1 = new JPanel();
      panel1.setBorder(BorderFactory.createTitledBorder("Energetic Degradation Function"));
      panel1.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 5));
      this.setDimensionComponent(panel1, dimPanelCombo);
      
      // ComboBox
      ArrayList<String> idEnergDegFuncList = combinable.getValidEnergeticDegradationFunctionTypes();

      cmbEnergDegFunc = new JComboBox<String>();
      for (int i = 0; i < idEnergDegFuncList.size(); i++) {
        cmbEnergDegFunc.addItem(idEnergDegFuncList.get(i));
      }

      try {
        cmbEnergDegFunc.setSelectedItem(
            EnergeticDegradationFunction.getDescription(combinable.getMaterialsMap().get(materialsList.get(0))
                .getEnergeticDegradationFunction()));
      } catch (NullPointerException e) {
        //TODO
      }

      Dimension dimComboBox = new Dimension(270, 20);
      cmbEnergDegFunc.setPreferredSize(dimComboBox);
      cmbEnergDegFunc.setEnabled(false);
      cmbEnergDegFunc.addActionListener(this);
      panel1.add(cmbEnergDegFunc);

      propertiesPanel.add(panel1);
      
      ArrayList<String> keys1 = new ArrayList<String>();
      HashMap<String, Double> energValues;

      try {
        energValues = combinable.getMaterialsMap().get(materialsList.get(0)).getEnergeticDegradationFunction().getEnergDegFuncValues();
        Iterator<String> itr1 = energValues.keySet().iterator();
        while (itr1.hasNext()) {
          String st = itr1.next();
          keys1.add(st);
        }
      } catch (NullPointerException e) {
        energValues = null;
        keys1 = new ArrayList<String>();
      }
      
      Collections.sort(keys1);

      tableEnergDegFunc = new TwoPanelsTable(propertiesPanel, keys1, TwoPanelsTable.COMPONENT_JTEXTFIELD, 160);
      tableEnergDegFunc.setHeader(bundle.getString("dlgMaterial_msg5"), bundle.getString("dlgMaterial_msg6"));
      tableEnergDegFunc.setColors(Color.BLACK, Color.GREEN);
      tableEnergDegFunc.enable();
      tableEnergDegFunc.setEnabled(false);

      try {
        for (int i = 0; i < keys1.size(); i++) {
          tableEnergDegFunc.setComponentValue(i, energValues.get(keys1.get(i)));
        }
      } catch (NullPointerException e) {
        for (int i = 0; i < keys1.size(); i++) {
          tableEnergDegFunc.setComponentValue(i, keys1.get(i));
        }
      }
    }
    
    

    return propertiesPanel;
  }

  /**
   * Returns panelButtons.
   * @return panelButtons
   */
  private JPanel getButtonsPanel() {
    JPanel panelButtons = new JPanel();
    panelButtons.setLayout(new BoxLayout(panelButtons, BoxLayout.Y_AXIS));
    this.setDimensionComponent(panelButtons, new Dimension(w, 100));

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
   * @return materialNames
   */
  private String[] updatesMaterialNames() {
    materialsList = combinable.getMaterialsKeys();

    int nMat = materialsList.size();
    materialNames = new String[nMat];

    for (int i = 0; i < nMat; i++) {
      materialNames[i] = materialsList.get(i);
    }

    return materialNames;
  }

  /**
   * Updates the material properties.
   * 
   * @param mat The Material
   */
  private void updateMatPropertiesPanel(String mat) {
    HashMap<String, Double> matValues = combinable.getMaterialValues(mat);

    if (matValues != null) {
      ArrayList<String> keys = new ArrayList<String>();

      Iterator<String> itr = matValues.keySet().iterator();
      while (itr.hasNext()) {
        String st = itr.next();
        keys.add(st);
      }

      Collections.sort(keys);

      tableMaterial.updateLeftList(keys);

      for (int i = 0; i < keys.size(); i++) {
        tableMaterial.setComponentValue(i, matValues.get(keys.get(i)));
      }

      tableMaterial.setEnabled(false);
      tableMaterial.setForeground(new Color(0, 255, 0));
      tableMaterial.setBackground(new Color(0, 0, 0));

      tableMaterial.repaint();

      if (Material.requiresDamageLaw(combinable.getMaterialsMap().get(mat))) {
        try {
          cmbDamageLaw
              .setSelectedItem(InelasticLaw.getDescription(combinable.getMaterialsMap().get(mat).getDamageLaw()));
        } catch (NullPointerException e) {
          // TODO
        }

        ArrayList<String> keys1 = new ArrayList<String>();
        HashMap<String, Double> damValues;

        try {
          damValues = combinable.getMaterialsMap().get(mat).getDamageLaw().getInelasticLawValues();
          Iterator<String> itr1 = damValues.keySet().iterator();
          while (itr1.hasNext()) {
            String st = itr1.next();
            keys1.add(st);
          }
        } catch (NullPointerException e) {
          damValues = null;
          for (int i = 0; i < 6; i++) {
            keys1.add(" ");
          }
        }

        Collections.sort(keys1);

        tableDamageLaw.updateLeftList(keys1);

        try {
          for (int i = 0; i < keys1.size(); i++) {
            tableDamageLaw.setComponentValue(i, damValues.get(keys1.get(i)));
          }
        } catch (NullPointerException e) {
          for (int i = 0; i < keys1.size(); i++) {
            tableDamageLaw.setComponentValue(i, keys1.get(i));
          }
        }

        tableDamageLaw.setEnabled(false);
        tableDamageLaw.setForeground(new Color(0, 255, 0));
        tableDamageLaw.setBackground(new Color(0, 0, 0));

        tableDamageLaw.repaint();
      }

      if (combinable.getMaterialsMap().get(mat) instanceof VolumetricMaterial) {

        // VolumetricTensionLaw
        try {
          cmbTensionLaw.setSelectedItem(InelasticLaw
              .getDescription(((VolumetricMaterial) combinable.getMaterialsMap().get(mat)).getVolumetricTensionLaw()));
        } catch (NullPointerException e) {
          // TODO
        }

        ArrayList<String> keys1 = new ArrayList<String>();
        HashMap<String, Double> tensionLawValues;

        try {
          tensionLawValues = ((VolumetricMaterial) combinable.getMaterialsMap().get(mat)).getVolumetricTensionLaw()
              .getInelasticLawValues();
          Iterator<String> itr1 = tensionLawValues.keySet().iterator();
          while (itr1.hasNext()) {
            String st = itr1.next();
            keys1.add(st);
          }
        } catch (NullPointerException e) {
          tensionLawValues = null;
          for (int i = 0; i < 6; i++) {
            keys1.add(" ");
          }
        }

        Collections.sort(keys1);

        tableTensionLaw.updateLeftList(keys1);

        try {
          for (int i = 0; i < keys1.size(); i++) {
            tableTensionLaw.setComponentValue(i, tensionLawValues.get(keys1.get(i)));
          }
        } catch (NullPointerException e) {
          for (int i = 0; i < keys1.size(); i++) {
            tableTensionLaw.setComponentValue(i, keys1.get(i));
          }
        }

        tableTensionLaw.setEnabled(false);
        tableTensionLaw.setForeground(new Color(0, 255, 0));
        tableTensionLaw.setBackground(new Color(0, 0, 0));

        tableTensionLaw.repaint();

        // VolumetricCompressionLaw
        try {
          cmbCompressionLaw.setSelectedItem(InelasticLaw.getDescription(
              ((VolumetricMaterial) combinable.getMaterialsMap().get(mat)).getVolumetricCompressionLaw()));
        } catch (NullPointerException e) {
          // TODO
        }

        ArrayList<String> keys2 = new ArrayList<String>();
        HashMap<String, Double> compressionLawValues;

        try {
          compressionLawValues = ((VolumetricMaterial) combinable.getMaterialsMap().get(mat))
              .getVolumetricCompressionLaw().getInelasticLawValues();
          Iterator<String> itr2 = compressionLawValues.keySet().iterator();
          while (itr2.hasNext()) {
            String st = itr2.next();
            keys2.add(st);
          }
        } catch (NullPointerException e) {
          compressionLawValues = null;
          for (int i = 0; i < 6; i++) {
            keys2.add(" ");
          }
        }

        Collections.sort(keys2);

        tableCompressionLaw.updateLeftList(keys2);

        try {
          for (int i = 0; i < keys2.size(); i++) {
            tableCompressionLaw.setComponentValue(i, compressionLawValues.get(keys2.get(i)));
          }
        } catch (NullPointerException e) {
          for (int i = 0; i < keys2.size(); i++) {
            tableCompressionLaw.setComponentValue(i, keys2.get(i));
          }
        }

        tableCompressionLaw.setEnabled(false);
        tableCompressionLaw.setForeground(new Color(0, 255, 0));
        tableCompressionLaw.setBackground(new Color(0, 0, 0));

        tableCompressionLaw.repaint();

        // DeviatoricLaw
        if (combinable.getMaterialsMap().get(mat) instanceof VolumetricDeviatoricMaterial) {

          try {
            cmbDeviatoricLaw.setSelectedItem(InelasticLaw.getDescription(
                ((VolumetricDeviatoricMaterial) combinable.getMaterialsMap().get(mat)).getDeviatoricLaw()));
          } catch (NullPointerException e) {
            // TODO
          }

          ArrayList<String> keys3 = new ArrayList<String>();
          HashMap<String, Double> deviatoricLawValues;

          try {
            deviatoricLawValues = ((VolumetricDeviatoricMaterial) combinable.getMaterialsMap().get(mat))
                .getDeviatoricLaw().getInelasticLawValues();
            Iterator<String> itr3 = deviatoricLawValues.keySet().iterator();
            while (itr3.hasNext()) {
              String st = itr3.next();
              keys3.add(st);
            }
          } catch (NullPointerException e) {
            deviatoricLawValues = null;
            for (int i = 0; i < 6; i++) {
              keys3.add(" ");
            }
          }

          Collections.sort(keys3);

          tableDeviatoricLaw.updateLeftList(keys3);

          try {
            for (int i = 0; i < keys3.size(); i++) {
              tableDeviatoricLaw.setComponentValue(i, deviatoricLawValues.get(keys3.get(i)));
            }
          } catch (NullPointerException e) {
            for (int i = 0; i < keys3.size(); i++) {
              tableDeviatoricLaw.setComponentValue(i, keys3.get(i));
            }
          }

          tableDeviatoricLaw.setEnabled(false);
          tableDeviatoricLaw.setForeground(new Color(0, 255, 0));
          tableDeviatoricLaw.setBackground(new Color(0, 0, 0));

          tableDeviatoricLaw.repaint();

        }
      }
      
      if (combinable.getAnalysisModel() instanceof MicromorphicMedia) {
        
        try {
          cmbMicrocontinuum.setSelectedItem(combinable.getMaterialsMap().get(mat).getMicrocontinuumGeometry());
        } catch (NullPointerException e) {
          //TODO
        }
        
      }
      
      if (Material.requiresGeometricCrackFunction(combinable.getMaterialsMap().get(mat))) {
        try {
          cmbGeoCrackFunc
              .setSelectedItem(GeometricCrackFunction.getDescription(combinable.getMaterialsMap().get(mat).getGeometricCrackFunction()));
        } catch (NullPointerException e) {
          // TODO
        }

        ArrayList<String> keys1 = new ArrayList<String>();
        HashMap<String, Double> geoCrackValues;

        try {
          geoCrackValues = combinable.getMaterialsMap().get(mat).getGeometricCrackFunction().getGeoCrackFuncValues();
          Iterator<String> itr1 = geoCrackValues.keySet().iterator();
          while (itr1.hasNext()) {
            String st = itr1.next();
            keys1.add(st);
          }
        } catch (NullPointerException e) {
          geoCrackValues = null;
          keys1 = new ArrayList<String>();
        }

        Collections.sort(keys1);

        tableGeoCrackFunc.updateLeftList(keys1);

        try {
          for (int i = 0; i < keys1.size(); i++) {
            tableGeoCrackFunc.setComponentValue(i, geoCrackValues.get(keys1.get(i)));
          }
        } catch (NullPointerException e) {
          for (int i = 0; i < keys1.size(); i++) {
            tableGeoCrackFunc.setComponentValue(i, keys1.get(i));
          }
        }

        tableGeoCrackFunc.setEnabled(false);
        tableGeoCrackFunc.setForeground(new Color(0, 255, 0));
        tableGeoCrackFunc.setBackground(new Color(0, 0, 0));

        tableGeoCrackFunc.repaint();
      }
      
      if (Material.requiresEnergeticDegradationFunction(combinable.getMaterialsMap().get(mat))) {
        try {
          cmbEnergDegFunc
              .setSelectedItem(EnergeticDegradationFunction.getDescription(combinable.getMaterialsMap().get(mat).getEnergeticDegradationFunction()));
        } catch (NullPointerException e) {
          // TODO
        }

        ArrayList<String> keys1 = new ArrayList<String>();
        HashMap<String, Double> energValues;

        try {
          energValues = combinable.getMaterialsMap().get(mat).getEnergeticDegradationFunction().getEnergDegFuncValues();
          Iterator<String> itr1 = energValues.keySet().iterator();
          while (itr1.hasNext()) {
            String st = itr1.next();
            keys1.add(st);
          }
        } catch (NullPointerException e) {
          energValues = null;
          keys1 = new ArrayList<String>();
        }

        Collections.sort(keys1);

        tableEnergDegFunc.updateLeftList(keys1);

        try {
          for (int i = 0; i < keys1.size(); i++) {
            tableEnergDegFunc.setComponentValue(i, energValues.get(keys1.get(i)));
          }
        } catch (NullPointerException e) {
          for (int i = 0; i < keys1.size(); i++) {
            tableEnergDegFunc.setComponentValue(i, keys1.get(i));
          }
        }

        tableEnergDegFunc.setEnabled(false);
        tableEnergDegFunc.setForeground(new Color(0, 255, 0));
        tableEnergDegFunc.setBackground(new Color(0, 0, 0));

        tableEnergDegFunc.repaint();
      }
    }
    
    
  }

  /**
   * Updates the parameters of the damage law.
   * 
   * @param dam The DamageLaw description
   */
  private void updateDamageLawParameters(String dam) {
    HashMap<String, Double> damValues;

    try {
      if (dam.equals(
          InelasticLaw.getDescription(combinable.getMaterialsMap().get(materialsList.get(matIndex)).getDamageLaw()))) {
        damValues = combinable.getMaterialsMap().get(materialsList.get(matIndex)).getDamageLaw()
            .getInelasticLawValues();
      } else {
        damValues = combinable.getInelasticLawParametersDefault(dam);
      }
    } catch (NullPointerException e) {
      damValues = combinable.getInelasticLawParametersDefault(dam);
    }

    if (damValues != null) {
      ArrayList<String> keys1 = new ArrayList<String>();

      Iterator<String> itr = damValues.keySet().iterator();
      while (itr.hasNext()) {
        String st = itr.next();
        keys1.add(st);
      }

      Collections.sort(keys1);

      tableDamageLaw.updateLeftList(keys1);

      for (int i = 0; i < keys1.size(); i++) {
        tableDamageLaw.setComponentValue(i, damValues.get(keys1.get(i)));
      }
    }
  }

  /**
   * Updates the parameters of the volumetric tension law.
   * 
   * @param dam The VolumetricTensionLaw description
   */
  private void updateVolumetricTensionLawParameters(String dam) {
    HashMap<String, Double> tensionLawValues;

    try {
      if (dam.equals(InelasticLaw
          .getDescription(((VolumetricMaterial) combinable.getMaterialsMap().get(materialsList.get(matIndex)))
              .getVolumetricTensionLaw()))) {
        tensionLawValues = ((VolumetricMaterial) combinable.getMaterialsMap().get(materialsList.get(matIndex)))
            .getVolumetricTensionLaw().getInelasticLawValues();
      } else {
        tensionLawValues = combinable.getInelasticLawParametersDefault(dam);
      }
    } catch (NullPointerException e) {
      tensionLawValues = combinable.getInelasticLawParametersDefault(dam);
    }

    if (tensionLawValues != null) {
      ArrayList<String> keys1 = new ArrayList<String>();

      Iterator<String> itr = tensionLawValues.keySet().iterator();
      while (itr.hasNext()) {
        String st = itr.next();
        keys1.add(st);
      }

      Collections.sort(keys1);

      tableTensionLaw.updateLeftList(keys1);

      for (int i = 0; i < keys1.size(); i++) {
        tableTensionLaw.setComponentValue(i, tensionLawValues.get(keys1.get(i)));
      }
    }
  }

  /**
   * Updates the parameters of the volumetric compression law.
   * 
   * @param dam The VolumetricCompressionLaw description
   */
  private void updateVolumetricCompressionLawParameters(String dam) {
    HashMap<String, Double> compressionLawValues;

    try {
      if (dam.equals(InelasticLaw
          .getDescription(((VolumetricMaterial) combinable.getMaterialsMap().get(materialsList.get(matIndex)))
              .getVolumetricCompressionLaw()))) {
        compressionLawValues = ((VolumetricMaterial) combinable.getMaterialsMap().get(materialsList.get(matIndex)))
            .getVolumetricCompressionLaw().getInelasticLawValues();
      } else {
        compressionLawValues = combinable.getInelasticLawParametersDefault(dam);
      }
    } catch (NullPointerException e) {
      compressionLawValues = combinable.getInelasticLawParametersDefault(dam);
    }

    if (compressionLawValues != null) {
      ArrayList<String> keys2 = new ArrayList<String>();

      Iterator<String> itr = compressionLawValues.keySet().iterator();
      while (itr.hasNext()) {
        String st = itr.next();
        keys2.add(st);
      }

      Collections.sort(keys2);

      tableCompressionLaw.updateLeftList(keys2);

      for (int i = 0; i < keys2.size(); i++) {
        tableCompressionLaw.setComponentValue(i, compressionLawValues.get(keys2.get(i)));
      }
    }
  }

  /**
   * Updates the parameters of the deviatoric law.
   * 
   * @param dam The DeviatoricLaw description
   */
  private void updateDeviatoricLawParameters(String dam) {
    HashMap<String, Double> deviatoricLawValues;

    try {
      if (dam.equals(InelasticLaw
          .getDescription(((VolumetricDeviatoricMaterial) combinable.getMaterialsMap().get(materialsList.get(matIndex)))
              .getDeviatoricLaw()))) {
        deviatoricLawValues = ((VolumetricDeviatoricMaterial) combinable.getMaterialsMap()
            .get(materialsList.get(matIndex))).getDeviatoricLaw().getInelasticLawValues();
      } else {
        deviatoricLawValues = combinable.getInelasticLawParametersDefault(dam);
      }
    } catch (NullPointerException e) {
      deviatoricLawValues = combinable.getInelasticLawParametersDefault(dam);
    }

    if (deviatoricLawValues != null) {
      ArrayList<String> keys3 = new ArrayList<String>();

      Iterator<String> itr = deviatoricLawValues.keySet().iterator();
      while (itr.hasNext()) {
        String st = itr.next();
        keys3.add(st);
      }

      Collections.sort(keys3);

      tableDeviatoricLaw.updateLeftList(keys3);

      for (int i = 0; i < keys3.size(); i++) {
        tableDeviatoricLaw.setComponentValue(i, deviatoricLawValues.get(keys3.get(i)));
      }
    }
  }
  
  private void updateEnergDegFuncParameters(String dam) {
    HashMap<String, Double> energDegFuncValues;

    try {
      if (dam.equals(EnergeticDegradationFunction
          .getDescription((combinable.getMaterialsMap().get(materialsList.get(matIndex)))
              .getEnergeticDegradationFunction()))) {
        energDegFuncValues = (combinable.getMaterialsMap().get(materialsList.get(matIndex)))
            .getEnergeticDegradationFunction().getEnergDegFuncValues();
      } else {
        energDegFuncValues = combinable.getEnergeticDegradationFunctionParametersDefault(dam);
      }
    } catch (NullPointerException e) {
      energDegFuncValues = combinable.getEnergeticDegradationFunctionParametersDefault(dam);
    }

    if (energDegFuncValues != null) {
      ArrayList<String> keys1 = new ArrayList<String>();

      Iterator<String> itr = energDegFuncValues.keySet().iterator();
      while (itr.hasNext()) {
        String st = itr.next();
        keys1.add(st);
      }

      Collections.sort(keys1);

      tableEnergDegFunc.updateLeftList(keys1);

      for (int i = 0; i < keys1.size(); i++) {
        tableEnergDegFunc.setComponentValue(i, energDegFuncValues.get(keys1.get(i)));
      }
    }
  }
    
    private void updateGeoCrackFuncParameters(String dam) {
      HashMap<String, Double> geoCrackFuncValues;

      try {
        if (dam.equals(GeometricCrackFunction
            .getDescription((combinable.getMaterialsMap().get(materialsList.get(matIndex)))
                .getGeometricCrackFunction()))) {
          geoCrackFuncValues = (combinable.getMaterialsMap().get(materialsList.get(matIndex)))
              .getGeometricCrackFunction().getGeoCrackFuncValues();
        } else {
          geoCrackFuncValues = combinable.getGeometricCrackFunctionParametersDefault(dam);
        }
      } catch (NullPointerException e) {
        geoCrackFuncValues = combinable.getGeometricCrackFunctionParametersDefault(dam);
      }

      if (geoCrackFuncValues != null) {
        ArrayList<String> keys1 = new ArrayList<String>();

        Iterator<String> itr = geoCrackFuncValues.keySet().iterator();
        while (itr.hasNext()) {
          String st = itr.next();
          keys1.add(st);
        }

        Collections.sort(keys1);

        tableGeoCrackFunc.updateLeftList(keys1);

        for (int i = 0; i < keys1.size(); i++) {
          tableGeoCrackFunc.setComponentValue(i, geoCrackFuncValues.get(keys1.get(i)));
        }
      }
    
  }

  /**
   * Adds a new material.
   */
  private void addMaterial() {
    String currentMatMedia = (String) (cmbMatMedia.getSelectedItem());
    MaterialNameDialog dlg = new MaterialNameDialog(frame, this, this.materialNames, currentMatMedia);

    if (dlg.getOptionButton() == 0) {

      String newName = dlg.getName();

      combinable.addMaterial(newName, currentMatMedia, combinable.getValidMaterialMap(currentMatMedia));

      listPanel.setListData(this.updatesMaterialNames());
      listPanel.repaint();
      listPanel.setSelectedValue(newName, true);
      matIndex = listPanel.getSelectedIndex();

      tableMaterial.setEnabled(true);
      tableMaterial.setForeground(new Color(0, 0, 0));
      tableMaterial.setBackground(Color.WHITE);

      if (Material.requiresDamageLaw(combinable.getMaterialsMap().get(materialsList.get(matIndex)))) {
        cmbDamageLaw.setEnabled(true);
        tableDamageLaw.setEnabled(true);
        tableDamageLaw.setForeground(new Color(0, 0, 0));
        tableDamageLaw.setBackground(Color.WHITE);
      }

      if (combinable.getMaterialsMap().get(materialsList.get(matIndex)) instanceof VolumetricMaterial) {
        cmbTensionLaw.setEnabled(true);
        tableTensionLaw.setEnabled(true);
        tableTensionLaw.setForeground(new Color(0, 0, 0));
        tableTensionLaw.setBackground(Color.WHITE);

        cmbCompressionLaw.setEnabled(true);
        tableCompressionLaw.setEnabled(true);
        tableCompressionLaw.setForeground(new Color(0, 0, 0));
        tableCompressionLaw.setBackground(Color.WHITE);

        if (combinable.getMaterialsMap().get(materialsList.get(matIndex)) instanceof VolumetricDeviatoricMaterial) {
          cmbDeviatoricLaw.setEnabled(true);
          tableDeviatoricLaw.setEnabled(true);
          tableDeviatoricLaw.setForeground(new Color(0, 0, 0));
          tableDeviatoricLaw.setBackground(Color.WHITE);
        }
      }
      
      if (combinable.getAnalysisModel() instanceof MicromorphicMedia && !(combinable.getMaterialsMap().get(materialsList.get(matIndex)) instanceof MicromorphicLinearElasticIsotropic)) {
        cmbMicrocontinuum.setEnabled(true);
      }

      btnApply.setEnabled(true);
      btnAdd.setEnabled(false);
      btnRemove.setEnabled(false);
      btnModify.setEnabled(false);
      cmbMatMedia.setEnabled(false);
      listPanel.setEnabled(false);
    }
    
    if(Material.requiresGeometricCrackFunction(combinable.getMaterialsMap().get(materialsList.get(matIndex)))) {
      cmbGeoCrackFunc.setEnabled(true);
      tableGeoCrackFunc.setEnabled(true);
      tableGeoCrackFunc.setForeground(new Color(0, 0, 0));
      tableGeoCrackFunc.setBackground(Color.WHITE);
    }
    
    if(Material.requiresEnergeticDegradationFunction(combinable.getMaterialsMap().get(materialsList.get(matIndex)))) {
      cmbEnergDegFunc.setEnabled(true);
      tableEnergDegFunc.setEnabled(true);
      tableEnergDegFunc.setForeground(new Color(0, 0, 0));
      tableEnergDegFunc.setBackground(Color.WHITE);
    }

  }

  /**
   * Removes a material from the list, as long as it's not used.
   */
  @SuppressWarnings("deprecation")
  private void removeMaterial() {
    if (listPanel.getSelectedValues().length != 0) {
      String matName = materialsList.get(matIndex);

      int value;
      value = JOptionPane.showConfirmDialog(this, bundle.getString("dlgMaterial_msg7") + matName,
          bundle.getString("dlgAlertMsg1"), JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

      if (value == JOptionPane.YES_OPTION) {
        int total = 0;

        if ((!sectionsList.isEmpty())) {

          for (int i = 0; i < combinable.getUsedMaterialsList().size(); i++) {
            if (materialsList.get(matIndex).equals(combinable.getUsedMaterialsList().get(i))) {
              total++;
              i = combinable.getUsedMaterialsList().size();
            }
          }

          if ((total != 0) || (materialsList.size() == 1.0)) {
            String msg = bundle.getString("dlgMaterial_msg14");
            frame.getStatusBar().addText(msg);
            JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
          } else {
            combinable.removeMaterial(materialsList.get(matIndex));
            materialsList = combinable.getMaterialsKeys();
            listPanel.setListData(this.updatesMaterialNames());
            listPanel.repaint();
            listPanel.setSelectedIndex(0);
          }
        } else {
          combinable.removeMaterial(materialsList.get(matIndex));
          materialsList = combinable.getMaterialsKeys();
          listPanel.setListData(this.updatesMaterialNames());
          listPanel.repaint();
          listPanel.setSelectedIndex(0);
        }
      }
    }
  }

  /**
   * Modifies a material from the list.
   */
  @SuppressWarnings("deprecation")
  private void modifyMaterial() {
    if (listPanel.getSelectedValues().length != 0) {
      matIndex = listPanel.getSelectedIndex();

      tableMaterial.setEnabled(true);
      tableMaterial.setForeground(new Color(0, 0, 0));
      tableMaterial.setBackground(Color.WHITE);

      if (Material.requiresDamageLaw(combinable.getMaterialsMap().get(materialsList.get(matIndex)))) {
        cmbDamageLaw.setEnabled(true);
        tableDamageLaw.setEnabled(true);
        tableDamageLaw.setForeground(new Color(0, 0, 0));
        tableDamageLaw.setBackground(Color.WHITE);
      }

      if (combinable.getMaterialsMap().get(materialsList.get(matIndex)) instanceof VolumetricMaterial) {
        cmbTensionLaw.setEnabled(true);
        tableTensionLaw.setEnabled(true);
        tableTensionLaw.setForeground(new Color(0, 0, 0));
        tableTensionLaw.setBackground(Color.WHITE);

        cmbCompressionLaw.setEnabled(true);
        tableCompressionLaw.setEnabled(true);
        tableCompressionLaw.setForeground(new Color(0, 0, 0));
        tableCompressionLaw.setBackground(Color.WHITE);

        if (combinable.getMaterialsMap().get(materialsList.get(matIndex)) instanceof VolumetricDeviatoricMaterial) {
          cmbDeviatoricLaw.setEnabled(true);
          tableDeviatoricLaw.setEnabled(true);
          tableDeviatoricLaw.setForeground(new Color(0, 0, 0));
          tableDeviatoricLaw.setBackground(Color.WHITE);
        }
      }
      
      if (combinable.getAnalysisModel() instanceof MicromorphicMedia && !(combinable.getMaterialsMap().get(materialsList.get(matIndex)) instanceof MicromorphicLinearElasticIsotropic)) {
        cmbMicrocontinuum.setEnabled(true);
      }

      btnApply.setEnabled(true);
      btnAdd.setEnabled(false);
      btnRemove.setEnabled(false);
      btnModify.setEnabled(false);
      cmbMatMedia.setEnabled(false);
      listPanel.setEnabled(false);
    }
    
    if (Material.requiresGeometricCrackFunction(combinable.getMaterialsMap().get(materialsList.get(matIndex)))) {
      cmbGeoCrackFunc.setEnabled(true);
      tableGeoCrackFunc.setEnabled(true);
      tableGeoCrackFunc.setForeground(new Color(0, 0, 0));
      tableGeoCrackFunc.setBackground(Color.WHITE);
    }
    
    if (Material.requiresEnergeticDegradationFunction(combinable.getMaterialsMap().get(materialsList.get(matIndex)))) {
      cmbEnergDegFunc.setEnabled(true);
      tableEnergDegFunc.setEnabled(true);
      tableEnergDegFunc.setForeground(new Color(0, 0, 0));
      tableEnergDegFunc.setBackground(Color.WHITE);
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

    if (e.getSource() == btnApply) {
      String mat = materialsList.get(this.matIndex);

      ArrayList<String> keys = new ArrayList<String>();
      Iterator<String> itr = combinable.getMaterialValues(mat).keySet().iterator();
      while (itr.hasNext()) {
        keys.add(itr.next());
      }

      Collections.sort(keys);

      int cont = combinable.getMaterialValues(mat).keySet().size();
      for (int i = 0; i < cont; i++) {
        Double value = ((Double) tableMaterial.getComponentValue(i));
        combinable.getMaterialValues(mat).put(keys.get(i), value);
      }

      if (Material.requiresDamageLaw(combinable.getMaterialsMap().get(materialsList.get(matIndex)))) {
        if (cmbDamageLaw.getSelectedItem() != null) {
          String damageLaw = (String) cmbDamageLaw.getSelectedItem();

          HashMap<String, Double> parameters = new HashMap<String, Double>();

          ArrayList<String> keys1 = new ArrayList<String>();
          Iterator<String> itr1 = InelasticLaw.getParameters(damageLaw).keySet().iterator();
          while (itr1.hasNext()) {
            keys1.add(itr1.next());
          }

          Collections.sort(keys1);

          for (int i = 0; i < keys1.size(); i++) {
            Double value = ((Double) tableDamageLaw.getComponentValue(i));
            parameters.put(keys1.get(i), value);
          }

          this.combinable.getMaterialsMap().get(mat).setDamageLaw(InelasticLaw.createInstance(damageLaw, parameters));
        }
      }

      if (combinable.getMaterialsMap().get(materialsList.get(matIndex)) instanceof VolumetricMaterial) {
        // VolumetricTensionLaw
        if (cmbTensionLaw.getSelectedItem() != null) {
          String tensionLaw = (String) cmbTensionLaw.getSelectedItem();

          HashMap<String, Double> parametersTension = new HashMap<String, Double>();

          ArrayList<String> keys1 = new ArrayList<String>();
          Iterator<String> itr1 = InelasticLaw.getParameters(tensionLaw).keySet().iterator();
          while (itr1.hasNext()) {
            keys1.add(itr1.next());
          }

          Collections.sort(keys1);

          for (int i = 0; i < keys1.size(); i++) {
            Double value = ((Double) tableTensionLaw.getComponentValue(i));
            parametersTension.put(keys1.get(i), value);
          }

          ((VolumetricMaterial) this.combinable.getMaterialsMap().get(mat))
              .setVolumetricTensionLaw(InelasticLaw.createInstance(tensionLaw, parametersTension));
        }

        // VolumetricCompressionLaw
        if (cmbCompressionLaw.getSelectedItem() != null) {
          String compressionLaw = (String) cmbCompressionLaw.getSelectedItem();

          HashMap<String, Double> parametersCompression = new HashMap<String, Double>();

          ArrayList<String> keys2 = new ArrayList<String>();
          Iterator<String> itr2 = InelasticLaw.getParameters(compressionLaw).keySet().iterator();
          while (itr2.hasNext()) {
            keys2.add(itr2.next());
          }

          Collections.sort(keys2);

          for (int i = 0; i < keys2.size(); i++) {
            Double value = ((Double) tableCompressionLaw.getComponentValue(i));
            parametersCompression.put(keys2.get(i), value);
          }

          ((VolumetricMaterial) this.combinable.getMaterialsMap().get(mat))
              .setVolumetricCompressionLaw(InelasticLaw.createInstance(compressionLaw, parametersCompression));
        }

        // DeviatoricLaw
        if (combinable.getMaterialsMap().get(materialsList.get(matIndex)) instanceof VolumetricDeviatoricMaterial) {
          if (cmbDeviatoricLaw.getSelectedItem() != null) {
            String deviatoricLaw = (String) cmbDeviatoricLaw.getSelectedItem();

            HashMap<String, Double> parametersDeviatoric = new HashMap<String, Double>();

            ArrayList<String> keys3 = new ArrayList<String>();
            Iterator<String> itr3 = InelasticLaw.getParameters(deviatoricLaw).keySet().iterator();
            while (itr3.hasNext()) {
              keys3.add(itr3.next());
            }

            Collections.sort(keys3);

            for (int i = 0; i < keys3.size(); i++) {
              Double value = ((Double) tableDeviatoricLaw.getComponentValue(i));
              parametersDeviatoric.put(keys3.get(i), value);
            }

            ((VolumetricDeviatoricMaterial) this.combinable.getMaterialsMap().get(mat))
                .setDeviatoricLaw(InelasticLaw.createInstance(deviatoricLaw, parametersDeviatoric));
          }
        }
      }
      
      if (combinable.getAnalysisModel() instanceof MicromorphicMedia && !(combinable.getMaterialsMap().get(materialsList.get(matIndex)) instanceof MicromorphicLinearElasticIsotropic)) {
        if (cmbMicrocontinuum.getSelectedItem() != null) {
          String microcontinuum = (String) cmbMicrocontinuum.getSelectedItem();
          this.combinable.getMaterialsMap().get(mat).setMicrocontinuumGeometry(microcontinuum);
        }
      }
      
      if (Material.requiresGeometricCrackFunction(combinable.getMaterialsMap().get(materialsList.get(matIndex)))) {
        if (cmbGeoCrackFunc.getSelectedItem() != null) {
          String geoCrack = (String) cmbGeoCrackFunc.getSelectedItem();

          HashMap<String, Double> parameters = new HashMap<String, Double>();

          ArrayList<String> keys1 = new ArrayList<String>();
          
          try {
            Iterator<String> itr1 = GeometricCrackFunction.getParameters(geoCrack).keySet().iterator();
            while (itr1.hasNext()) {
              keys1.add(itr1.next());
            }
          } catch (NullPointerException none){
            keys1 = new ArrayList<String>();
          }
          

          Collections.sort(keys1);

          
          for (int i = 0; i < keys1.size(); i++) {
            Double value = ((Double) tableGeoCrackFunc.getComponentValue(i));
            parameters.put(keys1.get(i), value);
          }

          this.combinable.getMaterialsMap().get(mat).setGeometricCrackFunction(GeometricCrackFunction.createInstance(geoCrack, parameters));
        }
      }
      
      if (Material.requiresEnergeticDegradationFunction(combinable.getMaterialsMap().get(materialsList.get(matIndex)))) {
        if (cmbEnergDegFunc.getSelectedItem() != null) {
          String energDeg = (String) cmbEnergDegFunc.getSelectedItem();

          HashMap<String, Double> parameters = new HashMap<String, Double>();

          ArrayList<String> keys1 = new ArrayList<String>();
          
          try {
            Iterator<String> itr1 = EnergeticDegradationFunction.getParameters(energDeg).keySet().iterator();
            while (itr1.hasNext()) {
              keys1.add(itr1.next());
            }
          } catch (NullPointerException none){
            keys1 = new ArrayList<String>();
          }
          
          Collections.sort(keys1);

          for (int i = 0; i < keys1.size(); i++) {
            Double value = ((Double) tableEnergDegFunc.getComponentValue(i));
            parameters.put(keys1.get(i), value);
          }
          EnergeticDegradationFunction energ = EnergeticDegradationFunction.createInstance(energDeg, parameters);
          
          if (energ.requiresMatProperties()) {
            try {
              energ.setMaterialProperties(this.combinable.getMaterialsMap().get(mat).getMaterialValues());
            } catch (OperationNotSupportedException e1) {
              // TODO Auto-generated catch block
              e1.printStackTrace();
            }
          }
          
          if (energ.requiresGeoCrackProperties()) {
            try {
              energ.setGeoCrackProperties(this.combinable.getMaterialsMap().get(mat).getGeometricCrackFunction().getGeoCrackFuncValues());
            } catch (OperationNotSupportedException e1) {
              // TODO Auto-generated catch block
              e1.printStackTrace();
            }
          }

          energ.initVariables();


          this.combinable.getMaterialsMap().get(mat).setEnergeticDegradationFunction(energ);

        }
            
      }
      
      

      tableMaterial.setEnabled(false);

      if (Material.requiresDamageLaw(combinable.getMaterialsMap().get(materialsList.get(matIndex)))) {
        cmbDamageLaw.setEnabled(false);
        tableDamageLaw.setEnabled(false);
      }

      if (combinable.getMaterialsMap().get(materialsList.get(matIndex)) instanceof VolumetricMaterial) {
        cmbTensionLaw.setEnabled(false);
        tableTensionLaw.setEnabled(false);

        cmbCompressionLaw.setEnabled(false);
        tableCompressionLaw.setEnabled(false);

        if (combinable.getMaterialsMap().get(materialsList.get(matIndex)) instanceof VolumetricDeviatoricMaterial) {
          cmbDeviatoricLaw.setEnabled(false);
          tableDeviatoricLaw.setEnabled(false);
        }
      }
      
      if (combinable.getAnalysisModel() instanceof MicromorphicMedia && !(combinable.getMaterialsMap().get(materialsList.get(matIndex)) instanceof MicromorphicLinearElasticIsotropic)) {
        cmbMicrocontinuum.setEnabled(false);
      }
      
      if (Material.requiresEnergeticDegradationFunction(combinable.getMaterialsMap().get(materialsList.get(matIndex)))) {
        cmbEnergDegFunc.setEnabled(false);
        tableEnergDegFunc.setEnabled(false);
      }
      
      if (Material.requiresGeometricCrackFunction(combinable.getMaterialsMap().get(materialsList.get(matIndex)))) {
        cmbGeoCrackFunc.setEnabled(false);
        tableGeoCrackFunc.setEnabled(false);
      }

      btnApply.setEnabled(false);
      btnAdd.setEnabled(true);
      btnRemove.setEnabled(true);
      btnModify.setEnabled(true);
      cmbMatMedia.setEnabled(true);
      listPanel.setEnabled(true);

      // this.setVisible(true);

    } else if (e.getSource() == btnAdd) {
      this.addMaterial();

    } else if (e.getSource() == btnRemove) {
      this.removeMaterial();

    } else if (e.getSource() == btnModify) {
      this.modifyMaterial();

    } else if (e.getSource() == cmbDamageLaw) {
      this.updateDamageLawParameters((String) cmbDamageLaw.getSelectedItem());

    } else if (e.getSource() == cmbTensionLaw) {
      this.updateVolumetricTensionLawParameters((String) cmbTensionLaw.getSelectedItem());

    } else if (e.getSource() == cmbCompressionLaw) {
      this.updateVolumetricCompressionLawParameters((String) cmbCompressionLaw.getSelectedItem());

    } else if (e.getSource() == cmbDeviatoricLaw) {
      this.updateDeviatoricLawParameters((String) cmbDeviatoricLaw.getSelectedItem());

    } else if(e.getSource() == cmbEnergDegFunc) {
      this.updateEnergDegFuncParameters((String) cmbEnergDegFunc.getSelectedItem());
      
    } else if(e.getSource() == cmbGeoCrackFunc) {
      this.updateGeoCrackFuncParameters((String) cmbGeoCrackFunc.getSelectedItem());
      
    } else if (e.getSource() != cmbMicrocontinuum) {
      this.setVisible(false);
      this.dispose();
    }
  }



  /**
   * Sets a material media to show.
   * 
   * @param mat The material
   */
  private void setMaterialMediaToShow(String mat) {
    for (int i = 0; i < cmbMatMedia.getItemCount(); i++) {
      if (cmbMatMedia.getItemAt(i).equals(Material.getNameOfInstance(combinable.getMaterialsMap().get(mat)))) {
        cmbMatMedia.setSelectedIndex(i);
        i = cmbMatMedia.getItemCount();
      }
    }
  }
}
