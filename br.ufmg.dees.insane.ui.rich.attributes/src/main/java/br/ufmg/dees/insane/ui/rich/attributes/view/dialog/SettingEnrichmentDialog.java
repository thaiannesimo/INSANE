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
import java.util.LinkedList;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import br.ufmg.dees.insane.commons.view.GeneralPanelsTable;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichmentMode1;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.GlobalLocalEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.NearTipEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.PolynomialEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.StableEnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.TrigonometricEnrichment;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.parser.combinations.PlaneStaticAnalysis;

/**
 * This class allows the user to create new enrichments.
 * 
 * @author Cordeiro, Debora & Pitangueira, Roque & Lopes, Leandro
 * @since 01/10/2007
 * @version 25/03/2015
 */
public class SettingEnrichmentDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  public static final int OK_OPTION = 0;
  public static final int CANCEL_OPTION = 1;
  private JButton btnClose;
  private JButton btnAdd;
  private JButton btnRemove;
  private JButton btnModify;
  private JButton btnApply;

  private JPanel propertiesPanel;
  private JPanel panelMonomios;
  private JLabel label1;
  private JTextField textMon;
  private JPanel parametersPanel;
  private JPanel sectionPanel;

  private JList<String> listPanel;
  private GeneralPanelsTable table;
  private InternalInterface intFrame;
  private InsaneInterface frame;
  private Combinable combinable;
  private int w;
  private Container container;
  private NumberFormat nf;
  private ResourceBundle bundle;
  private ArrayList<String> enrichmentList;
  private int enrIndex;
  private String[] enrichmentNames;
  private JComboBox<String> cmbEnrType;
  private JCheckBox isStable;
  private ArrayList<String> header;
  private int numMon;
  private int dominion;
  private ArrayList<String> coordsLabel = new ArrayList<String>();
  private int dimCrackColumn = 73;
  private int dimPolyColumn = 290;
  private int dimTrigoColumn = 290;

  /**
   * Default constructor.
   * 
   * @param parent The GeneralInternalInterfaceAttributes
   */
  public SettingEnrichmentDialog(InternalInterface parent) {
    this.intFrame = parent;
    this.frame = (InsaneInterface) intFrame.getOwner();
    this.combinable = intFrame.getCombinable();
    this.enrichmentList = combinable.getEnrichmentsKeys();
    this.dominion = combinable.getAnalysisModel().getDominion();
    this.coordsLabel.add(" X ");
    this.coordsLabel.add(" Y ");
    this.coordsLabel.add(" Z ");
    this.bundle = ResourceBundle.getBundle("UiRichPrep",
        intFrame.getOwner().getLocale());
    this.w = 500;
    init();
    this.setTitle(bundle.getString("dlgEnrichment_msg3"));
    this.setDimensionComponent(this, new Dimension(w, 405));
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
    this.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

    container = getContentPane();
    container.add(BorderLayout.NORTH, getEnrichmentPanel());
    container.add(BorderLayout.CENTER, getCheckStableApproach());
    container.add(BorderLayout.SOUTH, getButtonsPanel());
  }

  /**
   * Return the tab sectionPanel.
   * 
   * @return sectionPanel
   */
  private JPanel getEnrichmentPanel() {
    sectionPanel = new JPanel();

    this.setDimensionComponent(sectionPanel, new Dimension(w, 220));
    sectionPanel.setLayout(new BoxLayout(sectionPanel, BoxLayout.X_AXIS));
    sectionPanel.add(getEnrichmentListPanel());
    sectionPanel.add(getPropertiesPanel());

    return sectionPanel;
  }

  /**
   * Returns enrichmentPanel.
   * @return enrichmentPanel
   */
  private JPanel getEnrichmentListPanel() {
    Dimension dimPanelCombo = new Dimension(200, 60);

    JPanel panel1 = new JPanel();
    panel1.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgEnrichment_msg4")));
    panel1.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 5));
    this.setDimensionComponent(panel1, dimPanelCombo);

    // ComboBox
    ArrayList<String> idEnrichmentList = EnrichmentType.getInstanciables();

    cmbEnrType = new JComboBox<String>();
    for (int i = 0; i < idEnrichmentList.size(); i++) {
      cmbEnrType.addItem(idEnrichmentList.get(i));
    }
    Dimension dimComboBox = new Dimension(180, 25);
    cmbEnrType.setPreferredSize(dimComboBox);

    panel1.add(cmbEnrType);

    JPanel panel2 = new JPanel();
    panel2.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMaterial_msg2")));
    panel2.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 5));
    Dimension dimPanelList = new Dimension(200, 160);
    this.setDimensionComponent(panel2, dimPanelList);

    listPanel = new JList<String>(updatesEnrichmentNames());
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

          enrIndex = listPanel.getSelectedIndex();

          ArrayList<String> enrList = enrichmentList;
          String enr = enrList.get(enrIndex);
          setEnrichmentTypeToShow(enr);
          updateEnrPropertiesPanel(enr);
        }
      }
    });

    JScrollPane scrollPanel = new JScrollPane(listPanel);
    scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
    listPanel.setForeground(new Color(0, 255, 0));
    listPanel.setBackground(new Color(0, 0, 0));
    Dimension dimScrollPanel = new Dimension(180, 125);
    this.setDimensionComponent(scrollPanel, dimScrollPanel);

    panel2.add(scrollPanel);

    setEnrichmentTypeToShow(enrichmentList.get(listPanel.getSelectedIndex()));

    JPanel enrichmentPanel = new JPanel();
    enrichmentPanel.setLayout(new BoxLayout(enrichmentPanel, BoxLayout.Y_AXIS));
    Dimension dimMaterialPanel = new Dimension(200, 220);
    this.setDimensionComponent(enrichmentPanel, dimMaterialPanel);

    enrichmentPanel.add(panel1);
    enrichmentPanel.add(panel2);

    return enrichmentPanel;
  }

  /**
   * Returns propertiesPanel.
   * @return propertiesPanel
   */
  private JPanel getPropertiesPanel() {
    Dimension dimPanelP = new Dimension(290, 220);

    propertiesPanel = new JPanel();
    propertiesPanel.setLayout(new BoxLayout(propertiesPanel, BoxLayout.Y_AXIS));
    this.setDimensionComponent(propertiesPanel, dimPanelP);

    parametersPanel = new JPanel();
    parametersPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMaterial_msg3")));
    parametersPanel.setLayout(new BoxLayout(parametersPanel, BoxLayout.X_AXIS));
    Dimension dimPanelC2 = new Dimension(290, 170);
    this.setDimensionComponent(parametersPanel, dimPanelC2);

    EnrichmentType enrichment = combinable.getEnrichmentMap().get(enrichmentList.get(enrIndex));

    if (enrichment instanceof CrackEnrichmentMode1) {
      int numRows = 1;
      int numColumns = dominion + 3;

      table = new GeneralPanelsTable(parametersPanel, GeneralPanelsTable.COMPONENT_JTEXTFIELD, dimCrackColumn, numRows,
          numColumns);
      header = new ArrayList<String>();
      for (int i = 0; i < dominion; i++) {
        header.add(" CrackTip " + coordsLabel.get(i) + "");
      }
      header.add(" Lambda ");
      header.add(" Q ");
      header.add(" Theta ");
      table.setHeader(header);
      table.setColors(Color.BLACK, Color.GREEN);
      table.enable();
      table.setEnabled(false);

      table.setZero();

      ArrayList<Double> initialPoint = ((CrackEnrichmentMode1) enrichment).getInitialPoint();
      if (initialPoint.size() == 3) {
        for (int i = 0; i < dominion; i++) {
          table.setComponentValue(0, i, initialPoint.get(i));
        }
      } else {
        for (int i = 0; i < dominion; i++) {
          table.setComponentValue(0, i, 0.0);
        }
      }

      double lambda = ((CrackEnrichmentMode1) enrichment).getLambda();
      double q = ((CrackEnrichmentMode1) enrichment).getQ();
      double theta0 = ((CrackEnrichmentMode1) enrichment).getTheta0();
      table.setComponentValue(0, (dominion), lambda);
      table.setComponentValue(0, (dominion + 1), q);
      table.setComponentValue(0, (dominion + 2), theta0);

    } else if (enrichment instanceof NearTipEnrichment) {

        int numRows = 1;
        int numColumns = dominion + 1;

        table = new GeneralPanelsTable(parametersPanel, GeneralPanelsTable.COMPONENT_JTEXTFIELD, dimCrackColumn, numRows,
            numColumns);
        header = new ArrayList<String>();
        for (int i = 0; i < dominion; i++) {
          header.add(" CrackTip " + coordsLabel.get(i) + "");
        }
        header.add(" Theta ");
        table.setHeader(header);
        table.setColors(Color.BLACK, Color.GREEN);
        table.enable();
        table.setEnabled(false);

        table.setZero();

        ArrayList<Double> initialPoint = ((NearTipEnrichment) enrichment).getInitialPoint();
        if (initialPoint.size() == 3) {
          for (int i = 0; i < dominion; i++) {
            table.setComponentValue(0, i, initialPoint.get(i));
          }
        } else {
          for (int i = 0; i < dominion; i++) {
            table.setComponentValue(0, i, 0.0);
          }
        }

        double theta0 = ((NearTipEnrichment) enrichment).getTheta0();
        table.setComponentValue(0, (dominion + 1), theta0);
    }
    else if (enrichment instanceof GlobalLocalEnrichment) {
      // does nothing
    } else if (enrichment instanceof PolynomialEnrichment) {
      ArrayList<Integer> parametersX = ((PolynomialEnrichment) enrichment).getEnrichmentParametersX();
      ArrayList<Integer> parametersY = ((PolynomialEnrichment) enrichment).getEnrichmentParametersY();
      ArrayList<Integer> parametersZ = ((PolynomialEnrichment) enrichment).getEnrichmentParametersZ();

      int numRows;
      if (parametersX != null) {
        numRows = parametersX.size();
      } else {
        numRows = 1;
      }
      int numColumns = dominion;

      table = new GeneralPanelsTable(parametersPanel, GeneralPanelsTable.COMPONENT_JTEXTFIELD, dimPolyColumn, numRows,
          numColumns);
      header = new ArrayList<String>();
      for (int i = 0; i < dominion; i++) {
        header.add(coordsLabel.get(i));
      }
      table.setHeader(header);
      table.setColors(Color.BLACK, Color.GREEN);
      table.enable();
      table.setEnabled(false);

      table.setZero();

      if (parametersX != null) {
        for (int i = 0; i < parametersX.size(); i++) {
          table.setComponentValue(i, 0, parametersX.get(i));
        }
      }
      if (dominion >= 2) {
        if (parametersY != null) {
          for (int i = 0; i < parametersY.size(); i++) {
            table.setComponentValue(i, 1, parametersY.get(i));
          }
        }
      }
      if (dominion == 3) {
        if (parametersZ != null) {
          for (int i = 0; i < parametersZ.size(); i++) {
            table.setComponentValue(i, 2, parametersZ.get(i));
          }
        }
      }

    } else if (enrichment instanceof TrigonometricEnrichment) {
      ArrayList<Double> associateFrequency = ((TrigonometricEnrichment) enrichment).getAssociateFrequency();

      int numRows;
      if (associateFrequency != null) {
        numRows = associateFrequency.size();
      } else {
        numRows = 1;
      }

      table = new GeneralPanelsTable(parametersPanel, GeneralPanelsTable.COMPONENT_JTEXTFIELD, dimTrigoColumn, numRows,
          1);
      header = new ArrayList<String>();
      header.add(" Associate Frequency ");
      table.setHeader(header);
      table.setColors(Color.BLACK, Color.GREEN);
      table.enable();
      table.setEnabled(false);

      table.setZero();

      if (associateFrequency != null) {
        for (int i = 0; i < associateFrequency.size(); i++) {
          table.setComponentValue(i, 0, associateFrequency.get(i));
        }
      } else {
        table.setComponentValue(0, 0, 0.0);
      }
    }

    panelMonomios = new JPanel();
    panelMonomios.setBorder(BorderFactory.createTitledBorder("Rows"));
    Dimension dimPanelM = new Dimension(290, 50);
    this.setDimensionComponent(panelMonomios, dimPanelM);
    panelMonomios.setLayout(null);
    panelMonomios.setEnabled(false);

    label1 = new JLabel("Number of rows:");
    label1.setBounds(10, 15, 200, 25);
    label1.setEnabled(false);

    textMon = new JTextField();
    textMon.setBounds(175, 13, 75, 30);
    textMon.setForeground(Color.black);
    textMon.setEnabled(false);
    textMon.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent evt) {
        try {
          String s = evt.getActionCommand();
          numMon = Integer.parseInt(s);

          EnrichmentType enrichment = combinable.getEnrichmentMap().get(enrichmentList.get(enrIndex));

          if (enrichment instanceof PolynomialEnrichment) {

            ArrayList<Integer> parametersY = ((PolynomialEnrichment) enrichment).getEnrichmentParametersY();
            ArrayList<Integer> parametersZ = ((PolynomialEnrichment) enrichment).getEnrichmentParametersZ();

            header = new ArrayList<String>();
            for (int i = 0; i < dominion; i++) {
              header.add(coordsLabel.get(i));
            }

            int numColumns = dominion;

            table.updateTable(dimPolyColumn, numMon, numColumns, header);

            table.setZero();
            
            ArrayList<Integer> parametersX = ((PolynomialEnrichment) enrichment).getEnrichmentParametersX();
            if (parametersX != null) {
              for (int i = 0; i < numMon; i++) {
                if (i < parametersX.size()) {
                  table.setComponentValue(i, 0, parametersX.get(i));
                }
              }
            }
            if (dominion >= 2) {
              if (parametersY != null) {
                for (int i = 0; i < numMon; i++) {
                  if (i < parametersY.size()) {
                    table.setComponentValue(i, 1, parametersY.get(i));
                  }
                }
              }
            }
            if (dominion == 3) {
              if (parametersZ != null) {
                for (int i = 0; i < numMon; i++) {
                  if (i < parametersZ.size()) {
                    table.setComponentValue(i, 2, parametersZ.get(i));
                  }
                }
              }
            }

            table.repaint();

          } else if (enrichment instanceof TrigonometricEnrichment) {

            header = new ArrayList<String>();
            header.add(" Associate Frequency ");

            table.updateTable(dimTrigoColumn, numMon, 1, header);

            table.setZero();
            
            ArrayList<Double> associateFrequency = ((TrigonometricEnrichment) enrichment).getAssociateFrequency();
            if (associateFrequency != null) {
              for (int i = 0; i < numMon; i++) {
                if (i < associateFrequency.size()) {
                  table.setComponentValue(i, 0, associateFrequency.get(i));
                }
              }
            } else {
              for (int i = 0; i < numMon; i++) {
                table.setComponentValue(i, 0, 0.0);
              }
            }

            table.repaint();
          }
        } catch (Exception e) {
          JOptionPane.showMessageDialog(propertiesPanel, bundle.getString("dlgEnrichment_msg7"));
        }
      }
    });

    if (enrichment instanceof PolynomialEnrichment) {
      if (((PolynomialEnrichment) enrichment).getEnrichmentParametersX() != null
          && ((PolynomialEnrichment) enrichment).getEnrichmentParametersX().size() > 1) {
        textMon.setText("" + ((PolynomialEnrichment) enrichment).getEnrichmentParametersX().size());
      } else {
        textMon.setText("" + 1);
      }
    } else if (enrichment instanceof TrigonometricEnrichment) {
      if (((TrigonometricEnrichment) enrichment).getAssociateFrequency() != null
          && ((TrigonometricEnrichment) enrichment).getAssociateFrequency().size() > 1) {
        textMon.setText("" + ((TrigonometricEnrichment) enrichment).getAssociateFrequency().size());
      } else {
        textMon.setText("" + 1);
      }
    }

    panelMonomios.add(label1);
    panelMonomios.add(textMon);

    propertiesPanel.add(panelMonomios);
    propertiesPanel.add(parametersPanel);

    return propertiesPanel;
  }
  
  private JPanel getCheckStableApproach() {
	    Dimension dimCheckIsStablePanel = new Dimension(w, 50);

	    JPanel checkIsStablePanel = new JPanel();
	    checkIsStablePanel.setLayout(new BoxLayout(checkIsStablePanel, BoxLayout.X_AXIS));
	    checkIsStablePanel.setBorder(BorderFactory.createTitledBorder("Enrichment Approach Adopted"));
	    this.setDimensionComponent(checkIsStablePanel, dimCheckIsStablePanel);

	    isStable = new JCheckBox();
	    isStable.setText("Stable Analysis On / Off");
	    isStable.setSelected(((PlaneStaticAnalysis) combinable).isApproachStable());

	    checkIsStablePanel.add(isStable);

	    return checkIsStablePanel;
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
   * Updates the enrichment names.
   * 
   * @return enrichmentNames
   */
  private String[] updatesEnrichmentNames() {
    enrichmentList = combinable.getEnrichmentsKeys();

    int nEnrch = enrichmentList.size();
    enrichmentNames = new String[nEnrch];

    for (int i = 0; i < nEnrch; i++) {
      enrichmentNames[i] = enrichmentList.get(i);
    }

    return enrichmentNames;
  }

  /**
   * Updates the names CrossSections.
   * 
   * @param enr The MeshMaterial
   */
  private void updateEnrPropertiesPanel(String enr) {
    EnrichmentType enrichment = combinable.getEnrichmentMap().get(enrichmentList.get(enrIndex));

    if (enrichment instanceof CrackEnrichmentMode1) {

      header = new ArrayList<String>();
      for (int i = 0; i < dominion; i++) {
        header.add(" CrackTip " + coordsLabel.get(i) + "");
      }
      header.add(" Lambda ");
      header.add(" Q ");
      header.add(" Theta ");

      int numRows = 1;
      int numColumns = dominion + 3;
      table.updateTable(dimCrackColumn, numRows, numColumns, header);

      table.setZero();

      ArrayList<Double> initialPoint = ((CrackEnrichmentMode1) enrichment).getInitialPoint();
      if (initialPoint.size() == 3) {
        for (int i = 0; i < dominion; i++) {
          table.setComponentValue(0, i, initialPoint.get(i));
        }
      } else {
        for (int i = 0; i < dominion; i++) {
          table.setComponentValue(0, i, 0.0);
        }
      }

      double lambda = ((CrackEnrichmentMode1) enrichment).getLambda();
      double q = ((CrackEnrichmentMode1) enrichment).getQ();
      double theta0 = ((CrackEnrichmentMode1) enrichment).getTheta0();
      table.setComponentValue(0, (dominion), lambda);
      table.setComponentValue(0, (dominion + 1), q);
      table.setComponentValue(0, (dominion + 2), theta0);

      textMon.setText("");

    } else if (enrichment instanceof NearTipEnrichment) {


        header = new ArrayList<String>();
        for (int i = 0; i < dominion; i++) {
          header.add(" CrackTip " + coordsLabel.get(i) + "");
        }
        header.add(" Theta ");

        int numRows = 1;
        int numColumns = dominion + 1;
        table.updateTable(dimCrackColumn, numRows, numColumns, header);

        table.setZero();

        ArrayList<Double> initialPoint = ((NearTipEnrichment) enrichment).getInitialPoint();
        if (initialPoint.size() == 3) {
          for (int i = 0; i < dominion; i++) {
            table.setComponentValue(0, i, initialPoint.get(i));
          }
        } else {
          for (int i = 0; i < dominion; i++) {
            table.setComponentValue(0, i, 0.0);
          }
        }

        double theta0 = ((NearTipEnrichment) enrichment).getTheta0();
        table.setComponentValue(0, (dominion + 1), theta0);

        textMon.setText("");

     } else if (enrichment instanceof GlobalLocalEnrichment) {
      //does nothing
    } else if (enrichment instanceof PolynomialEnrichment) {
      ArrayList<Integer> parametersX = ((PolynomialEnrichment) enrichment).getEnrichmentParametersX();
      ArrayList<Integer> parametersY = ((PolynomialEnrichment) enrichment).getEnrichmentParametersY();
      ArrayList<Integer> parametersZ = ((PolynomialEnrichment) enrichment).getEnrichmentParametersZ();

      int numRows;
      if (parametersX != null) {
        numRows = parametersX.size();
      } else {
        numRows = 1;
      }
      int numColumns = dominion;

      header = new ArrayList<String>();
      for (int i = 0; i < dominion; i++) {
        header.add(coordsLabel.get(i));
      }

      table.updateTable(dimPolyColumn, numRows, numColumns, header);

      table.setZero();

      if (parametersX != null) {
        for (int i = 0; i < parametersX.size(); i++) {
          table.setComponentValue(i, 0, parametersX.get(i));
        }
      }
      if (dominion >= 2) {
        if (parametersY != null) {
          for (int i = 0; i < parametersY.size(); i++) {
            table.setComponentValue(i, 1, parametersY.get(i));
          }
        }
      }
      if (dominion == 3) {
        if (parametersZ != null) {
          for (int i = 0; i < parametersZ.size(); i++) {
            table.setComponentValue(i, 2, parametersZ.get(i));
          }
        }
      }

      if (numRows > 1) {
        textMon.setText("" + numRows);
      } else {
        textMon.setText("" + 1);
      }

    } else if (enrichment instanceof TrigonometricEnrichment) {
      ArrayList<Double> associateFrequency = ((TrigonometricEnrichment) enrichment).getAssociateFrequency();

      int numRows;
      if (associateFrequency != null) {
        numRows = associateFrequency.size();
      } else {
        numRows = 1;
      }

      header = new ArrayList<String>();
      header.add(" Associate Frequency ");

      table.updateTable(dimTrigoColumn, numRows, 1, header);

      table.setZero();

      if (associateFrequency != null) {
        for (int i = 0; i < associateFrequency.size(); i++) {
          table.setComponentValue(i, 0, associateFrequency.get(i));
        }
      } else {
        table.setComponentValue(0, 0, 0.0);
      }

      if (numRows > 1) {
        textMon.setText("" + numRows);
      } else {
        textMon.setText("" + 1);
      }

    }

    table.setEnabled(false);
    table.setForeground(new Color(0, 255, 0));
    table.setBackground(new Color(0, 0, 0));

    table.repaint();
  }

  /**
   * Adds a new enrichment.
   */
  private void addEnrichment() {
    String currentEnrType = (String) (cmbEnrType.getSelectedItem());

    if (!(EnrichmentType.createInstance(currentEnrType) instanceof GlobalLocalEnrichment)
        && !(EnrichmentType.createInstance(currentEnrType) instanceof TrigonometricEnrichment)) {
      EnrichmentNameDialog dlg = new EnrichmentNameDialog(frame, this, this.enrichmentNames, currentEnrType);

      if (dlg.getOptionButton() == 0) {

        String newName = dlg.getName();

        combinable.addEnrichment(newName, currentEnrType);

        listPanel.setListData(this.updatesEnrichmentNames());
        listPanel.repaint();
        listPanel.setSelectedValue(newName, true);
        enrIndex = listPanel.getSelectedIndex();

        table.setEnabled(true);
        table.setForeground(new Color(0, 0, 0));
        table.setBackground(Color.WHITE);

        btnApply.setEnabled(true);
        btnAdd.setEnabled(false);
        btnRemove.setEnabled(false);
        btnModify.setEnabled(false);
        cmbEnrType.setEnabled(false);
        listPanel.setEnabled(false);

        if (cmbEnrType.getSelectedItem().equals("PolynomialEnrichment")
            || cmbEnrType.getSelectedItem().equals("TrigonometricEnrichment")) {
          panelMonomios.setEnabled(true);
          label1.setEnabled(true);
          textMon.setEnabled(true);
        }
      }
    } else {
      JOptionPane.showMessageDialog(propertiesPanel, "In development!");
    }
  }

  /**
   * Removes a enrichment from the list, as long as it's not used.
   */
  @SuppressWarnings("deprecation")
  private void removeEnrichment() {
    LinkedList<Vertex> verticesList = ((IView) intFrame.getView()).getController().getModel().getVerticesList();

    if (listPanel.getSelectedValues().length != 0) {
      String enrName = enrichmentList.get(enrIndex);
      int value;
      value = JOptionPane.showConfirmDialog(this, "Remove the enrichment: " + enrName, bundle.getString("dlgAlertMsg1"),
          JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

      if (value == JOptionPane.YES_OPTION) {
        int total = 0;
        if (!verticesList.isEmpty()) {
          for (int i = 0; i < verticesList.size(); i++) {
            if (verticesList.get(i).getValues().containsKey("ENRICHMENT_TYPE")) {
              if (((EnrichmentType) verticesList.get(i).getValues().get("ENRICHMENT_TYPE")).getLabel()
                  .equals(enrichmentList.get(enrIndex))) {
                total++;
                i = verticesList.size();
              }
            }
          }

          if ((total != 0) || (enrichmentList.size() == 1.0)) {
            String msg = "This enrichment is being used, can not be removed!";
            frame.getStatusBar().addText(msg);
            JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
          } else {
            combinable.removeEnrichment(enrichmentList.get(enrIndex));
            enrichmentList = combinable.getEnrichmentsKeys();
            listPanel.setListData(this.updatesEnrichmentNames());
            listPanel.repaint();
            listPanel.setSelectedIndex(0);
          }
        } else {
          combinable.removeEnrichment(enrichmentList.get(enrIndex));
          enrichmentList = combinable.getEnrichmentsKeys();
          listPanel.setListData(this.updatesEnrichmentNames());
          listPanel.repaint();
          listPanel.setSelectedIndex(0);
        }
      }
    }
  }

  /**
   * Modifies a enrichment.
   */
  @SuppressWarnings("deprecation")
  private void modifyEnrichment() {
    if (listPanel.getSelectedValues().length != 0) {
      enrIndex = listPanel.getSelectedIndex();

      table.setEnabled(true);
      table.setForeground(new Color(0, 0, 0));
      table.setBackground(Color.WHITE);
      btnApply.setEnabled(true);
      btnAdd.setEnabled(false);
      btnRemove.setEnabled(false);
      btnModify.setEnabled(false);
      cmbEnrType.setEnabled(false);
      listPanel.setEnabled(false);

      if (cmbEnrType.getSelectedItem().equals("PolynomialEnrichment")
          || cmbEnrType.getSelectedItem().equals("TrigonometricEnrichment")) {
        panelMonomios.setEnabled(true);
        label1.setEnabled(true);
        textMon.setEnabled(true);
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

    if (e.getSource() == btnApply) {
      try {
        EnrichmentType enrichment = combinable.getEnrichmentMap().get(enrichmentList.get(enrIndex));

        if (enrichment instanceof CrackEnrichmentMode1) {
          ArrayList<Double> initialPoint = new ArrayList<Double>();

          for (int i = 0; i < dominion; i++) {
            initialPoint.add((Double) table.getComponentValue(0, i));
          }
          for (int i = 0; i < (3 - dominion); i++) {
            initialPoint.add(0.0);
          }
          double lambda = (Double) table.getComponentValue(0, (dominion));
          double q = (Double) table.getComponentValue(0, (dominion + 1));
          double theta0 = (Double) table.getComponentValue(0, (dominion + 2));

          ((CrackEnrichmentMode1) enrichment).setInitialPoint(initialPoint);
          ((CrackEnrichmentMode1) enrichment).setLambda(lambda);
          ((CrackEnrichmentMode1) enrichment).setQ(q);
          ((CrackEnrichmentMode1) enrichment).setTheta0(theta0);

        } else if (enrichment instanceof NearTipEnrichment) {

            ArrayList<Double> initialPoint = new ArrayList<Double>();

            for (int i = 0; i < dominion; i++) {
              initialPoint.add((Double) table.getComponentValue(0, i));
            }
            for (int i = 0; i < (3 - dominion); i++) {
              initialPoint.add(0.0);
            }
            double theta0 = (Double) table.getComponentValue(0, (dominion + 1));

            ((NearTipEnrichment) enrichment).setInitialPoint(initialPoint);
            ((NearTipEnrichment) enrichment).setTheta0(theta0);
        } else if (enrichment instanceof GlobalLocalEnrichment) {
          //does nothing
        } else if (enrichment instanceof PolynomialEnrichment) {
          ArrayList<Integer> enrichmentParametersX = new ArrayList<Integer>();
          ArrayList<Integer> enrichmentParametersY = new ArrayList<Integer>();
          ArrayList<Integer> enrichmentParametersZ = new ArrayList<Integer>();

          for (int i = 0; i < table.getNumRows(); i++) {
            enrichmentParametersX.add((Integer) table.getComponentIntegerValue(i, 0));
            if (dominion >= 2) {
              enrichmentParametersY.add((Integer) table.getComponentIntegerValue(i, 1));
            } else {
              enrichmentParametersY.add(0);
            }
            if (dominion == 3) {
              enrichmentParametersZ.add((Integer) table.getComponentIntegerValue(i, 2));
            } else {
              enrichmentParametersZ.add(0);
            }
          }

          ((PolynomialEnrichment) enrichment).setEnrichmentParameters(enrichmentParametersX, enrichmentParametersY,
              enrichmentParametersZ);

        } else if (enrichment instanceof TrigonometricEnrichment) {
          ArrayList<Double> associateFrequency = new ArrayList<Double>();

          for (int i = 0; i < table.getNumRows(); i++) {
            associateFrequency.add((Double) table.getComponentValue(i, 0));
          }

          ((TrigonometricEnrichment) enrichment).setAssossiateFrequency(associateFrequency);
        }
        
        if (((PlaneStaticAnalysis) combinable).isApproachStable()){
            String enrichLabel = enrichment.getLabel();
            combinable.removeEnrichment(enrichLabel);
            combinable.addEnrichment(enrichLabel, "StableEnrichmentType");
            EnrichmentType enrichmentAux = combinable.getEnrichmentMap().get(enrichmentList.get(enrIndex));
            ((StableEnrichmentType) enrichmentAux).setEnrich(enrichment);
          }

        table.setEnabled(false);

        btnApply.setEnabled(false);
        btnAdd.setEnabled(true);
        btnRemove.setEnabled(true);
        btnModify.setEnabled(true);
        cmbEnrType.setEnabled(true);
        listPanel.setEnabled(true);
        panelMonomios.setEnabled(false);
        label1.setEnabled(false);
        textMon.setEnabled(false);

      } catch (Exception f) {
        JOptionPane.showMessageDialog(propertiesPanel, bundle.getString("dlgEnrichment_msg7"));
      }

    } else if (e.getSource() == btnAdd) {
      this.addEnrichment();

    } else if (e.getSource() == btnRemove) {
      this.removeEnrichment();

    } else if (e.getSource() == btnModify) {
      this.modifyEnrichment();

    } else {
      this.setVisible(false);
      this.dispose();
    }
  }

  /**
   * Sets an enrichment type to show.
   * 
   * @param enr The enrichment
   */
  private void setEnrichmentTypeToShow(String enr) {
    for (int i = 0; i < cmbEnrType.getItemCount(); i++) {
      if (cmbEnrType.getItemAt(i).equals(EnrichmentType.getNameOfInstance(combinable.getEnrichmentMap().get(enr)))) {
        cmbEnrType.setSelectedIndex(i);
        i = cmbEnrType.getItemCount();
      }
    }
  }
}