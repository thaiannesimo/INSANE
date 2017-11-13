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

import br.ufmg.dees.insane.commons.view.GeneralPanelsTable;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.parser.combinations.PlaneStaticAnalysis;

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
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

/**
 * This class allows the user to create new discontinuities.
 * 
 * @author Leandro Lopes, Roque Pitangueira
 * @since May 2015
 */
public class SettingDiscontinuityDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  public static final int OK_OPTION = 0;
  public static final int CANCEL_OPTION = 1;
  private JButton btnClose;
  private JButton btnAdd, btnRemove, btnModify, btnApply;

  private JPanel propertiesPanel;
  private JPanel sectionPanel;
  private JCheckBox heavisideApproach;
  private JCheckBox heavisideMethodApproach;
  private JList<String> listPanel;
  private GeneralPanelsTable table;
  private InternalInterface intFrame;
  private InsaneInterface frame;
  private Combinable combinable;
  private int w;
  private Container container;
  private NumberFormat nf;
  private ResourceBundle bundle;
  private ArrayList<String> discontinuityList;
  private int discIndex;
  private String[] discontinuitiesNames;
  private JComboBox<String> cmbDiscontType;
  private ArrayList<String> header;
  private int dominion;
  private ArrayList<String> coordsLabel = new ArrayList<String>();
  private int dimColumn = 290;

  /**
   * Default constructor.
   * 
   * @param parent The GeneralInternalInterfaceAttributes
   */
  public SettingDiscontinuityDialog(InternalInterface parent) {
    this.intFrame = parent;
    this.frame = (InsaneInterface) intFrame.getOwner();
    this.combinable = intFrame.getCombinable();
    this.discontinuityList = combinable.getDiscontinuitiesKeys();
    this.dominion = combinable.getAnalysisModel().getDominion();
    this.coordsLabel.add(" X ");
    this.coordsLabel.add(" Y ");
    this.coordsLabel.add(" Z ");
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.UiRichPrep",
        intFrame.getOwner().getLocale());
    this.w = 500;
    init();
    this.setTitle("Set discontinuity");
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

    // ......................................................................

    container = getContentPane();
    container.add(BorderLayout.NORTH, getDiscontinuityPanel());
    container.add(BorderLayout.CENTER, getCheckApproach());
    container.add(BorderLayout.SOUTH, getButtonsPanel());
  }

  /**
   * Return the tab sectionPanel.
   * 
   * @return sectionPanel
   */
  private JPanel getDiscontinuityPanel() {
    sectionPanel = new JPanel();

    this.setDimensionComponent(sectionPanel, new Dimension(w, 220));
    sectionPanel.setLayout(new BoxLayout(sectionPanel, BoxLayout.X_AXIS));
    sectionPanel.add(getDiscontinuityListPanel());
    sectionPanel.add(getPropertiesPanel());

    return sectionPanel;
  }

  /**
   * @return discontinuityPanel
   */
  private JPanel getDiscontinuityListPanel() {
    Dimension dimMaterialPanel = new Dimension(200, 220);
    Dimension dimPanelCombo = new Dimension(200, 60);
    Dimension dimComboBox = new Dimension(180, 25);
    Dimension dimPanelList = new Dimension(200, 160);
    Dimension dimScrollPanel = new Dimension(180, 125);

    // ---------------------------------------------------------------------

    JPanel panel1 = new JPanel();
    panel1.setBorder(BorderFactory.createTitledBorder("Types of discontinuity"));
    panel1.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 5));
    this.setDimensionComponent(panel1, dimPanelCombo);

    // ComboBox
    ArrayList<String> idDiscontinuityList = new ArrayList<String>();
    idDiscontinuityList.add("DiscontinuityByGFEM");

    cmbDiscontType = new JComboBox<String>();
    for (int i = 0; i < idDiscontinuityList.size(); i++) {
      cmbDiscontType.addItem(idDiscontinuityList.get(i));
    }
    cmbDiscontType.setPreferredSize(dimComboBox);

    panel1.add(cmbDiscontType);

    // ----------------------------------------------------------------------

    JPanel panel2 = new JPanel();
    panel2.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMaterial_msg2")));
    panel2.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 5));
    this.setDimensionComponent(panel2, dimPanelList);

    listPanel = new JList<String>(updatesDiscontinuitiesNames());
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

          discIndex = listPanel.getSelectedIndex();

          ArrayList<String> discontList = discontinuityList;
          String discontinuity = discontList.get(discIndex);
          updateDiscontinuityPropertiesPanel(discontinuity);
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

    JPanel discontinuityPanel = new JPanel();
    discontinuityPanel.setLayout(new BoxLayout(discontinuityPanel, BoxLayout.Y_AXIS));
    this.setDimensionComponent(discontinuityPanel, dimMaterialPanel);

    discontinuityPanel.add(panel1);
    discontinuityPanel.add(panel2);

    return discontinuityPanel;
  }

  /**
   * @return propertiesPanel
   */
  private JPanel getPropertiesPanel() {
    Dimension dimPanelC2 = new Dimension(290, 220);

    propertiesPanel = new JPanel();
    propertiesPanel.setBorder(BorderFactory.createTitledBorder("First and Last Point - Coordinates"));
    propertiesPanel.setLayout(new BoxLayout(propertiesPanel, BoxLayout.X_AXIS));
    this.setDimensionComponent(propertiesPanel, dimPanelC2);

    LinkedList<Vertex> vertices;
    if (discontinuityList.size() == 0) {
      vertices = null;
    } else {
      vertices = combinable.getDiscontinuityMap().get(discontinuityList.get(discIndex));
    }

    table = new GeneralPanelsTable(propertiesPanel, GeneralPanelsTable.COMPONENT_JTEXTFIELD, dimColumn, 2, dominion);
    header = new ArrayList<String>();
    for (int i = 0; i < dominion; i++) {
      header.add(coordsLabel.get(i));
    }
    table.setHeader(header);
    table.setColors(Color.BLACK, Color.GREEN);
    table.enable();
    table.setEnabled(false);

    if (vertices == null) {
      for (int i = 0; i < dominion; i++) {
        table.setComponentValue(0, i, "");
        table.setComponentValue(1, i, "");
      }
    } else {
      for (int i = 0; i < dominion; i++) {
        table.setComponentValue(0, i, vertices.get(0).getCoords().getCoords()[i]);
        table.setComponentValue(1, i, vertices.get(vertices.size() - 1).getCoords().getCoords()[i]);
      }
    }

    return propertiesPanel;
  }
  
  private JPanel getCheckApproach() {
    Dimension dimCheckApproachPanel = new Dimension(w, 50);

    JPanel checkApproachPanel = new JPanel();
    checkApproachPanel.setLayout(new BoxLayout(checkApproachPanel, BoxLayout.X_AXIS));
    checkApproachPanel.setBorder(BorderFactory.createTitledBorder("Heaviside Approach Adopted"));
    this.setDimensionComponent(checkApproachPanel, dimCheckApproachPanel);

    heavisideApproach = new JCheckBox();
    heavisideApproach.setText("Linear Heaviside On / Off");
    heavisideApproach.setSelected(((PlaneStaticAnalysis) combinable).isHeavisideLinear());
    
    heavisideMethodApproach = new JCheckBox();
    heavisideMethodApproach.setText("Stable Analysis On / Off");
    heavisideMethodApproach.setSelected(((PlaneStaticAnalysis) combinable).isHeavisideStable());


    checkApproachPanel.add(heavisideApproach);
    checkApproachPanel.add(heavisideMethodApproach);

    return checkApproachPanel;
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
    if (discontinuityList.size() == 0) {
      btnRemove.setEnabled(false);
      btnModify.setEnabled(false);
    } else {
      btnRemove.setEnabled(true);
      btnModify.setEnabled(true);
    }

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
   * Updates the discontinuities names.
   * 
   * @return discontinuitiesNames
   */
  private String[] updatesDiscontinuitiesNames() {
    discontinuityList = combinable.getDiscontinuitiesKeys();

    int nDiscont = discontinuityList.size();
    discontinuitiesNames = new String[nDiscont];

    for (int i = 0; i < nDiscont; i++) {
      discontinuitiesNames[i] = discontinuityList.get(i);
    }

    return discontinuitiesNames;
  }

  /**
   * Updates the Discontinuity properties.
   * 
   * @param discontinuityName The MeshMaterial
   */
  private void updateDiscontinuityPropertiesPanel(String discontinuityName) {
    LinkedList<Vertex> vertices;
    if (discontinuityList.size() == 0) {
      vertices = null;
    } else {
      vertices = combinable.getDiscontinuityMap().get(discontinuityList.get(discIndex));
    }

    if (vertices == null) {
      for (int i = 0; i < dominion; i++) {
        table.setComponentValue(0, i, "");
        table.setComponentValue(1, i, "");
      }
    } else {
      for (int i = 0; i < dominion; i++) {
        table.setComponentValue(0, i, vertices.get(0).getCoords().getCoords()[i]);
        table.setComponentValue(1, i, vertices.get(vertices.size() - 1).getCoords().getCoords()[i]);
      }
    }

    table.setEnabled(false);
    table.setForeground(new Color(0, 255, 0));
    table.setBackground(new Color(0, 0, 0));

    table.repaint();
  }

  /**
   * Adds a new discontinuity.
   */
  private void addDiscontinuity() {
    String currentDiscontType = (String) (cmbDiscontType.getSelectedItem());

    DiscontinuityNameDialog dlg = new DiscontinuityNameDialog(frame, this, this.discontinuitiesNames,
        currentDiscontType);

    if (dlg.getOptionButton() == 0) {

      String newName = dlg.getName();

      combinable.addDiscontinuity(newName, currentDiscontType);

      listPanel.setListData(this.updatesDiscontinuitiesNames());
      listPanel.repaint();
      listPanel.setSelectedValue(newName, true);
      discIndex = listPanel.getSelectedIndex();

      table.setEnabled(true);
      table.setForeground(new Color(0, 0, 0));
      table.setBackground(Color.WHITE);

      btnApply.setEnabled(true);
      btnAdd.setEnabled(false);
      btnRemove.setEnabled(false);
      btnModify.setEnabled(false);
      cmbDiscontType.setEnabled(false);
      listPanel.setEnabled(false);

    }
  }

  /**
   * Removes a discontinuity from the list.
   */
  @SuppressWarnings("deprecation")
  private void removeDiscontinuity() {
    if (listPanel.getSelectedValues().length != 0) {
      String discName = discontinuityList.get(discIndex);
      int value;
      value = JOptionPane.showConfirmDialog(this, "Remove the discontinuity: " + discName,
          bundle.getString("dlgAlertMsg1"), JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

      if (value == JOptionPane.YES_OPTION) {
        combinable.removeDiscontinuity(discontinuityList.get(discIndex));
        discontinuityList = combinable.getDiscontinuitiesKeys();
        listPanel.setListData(this.updatesDiscontinuitiesNames());
        listPanel.repaint();
        listPanel.setSelectedIndex(0);

        ((IView) intFrame.getView()).getDrawingArea().recompose();
        ((IView) intFrame.getView()).getDrawingArea().display();

        if (discontinuityList.size() == 0) {
          updateDiscontinuityPropertiesPanel(listPanel.getSelectedValue());
          btnRemove.setEnabled(false);
          btnModify.setEnabled(false);
        }
      }
    }
  }

  /**
   * Modifies a discontinuity.
   */
  @SuppressWarnings("deprecation")
  private void modifyDiscontinuity() {
    if (listPanel.getSelectedValues().length != 0) {
      discIndex = listPanel.getSelectedIndex();

      table.setEnabled(true);
      table.setForeground(new Color(0, 0, 0));
      table.setBackground(Color.WHITE);
      btnApply.setEnabled(true);
      btnAdd.setEnabled(false);
      btnRemove.setEnabled(false);
      btnModify.setEnabled(false);
      cmbDiscontType.setEnabled(false);
      listPanel.setEnabled(false);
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
        
        boolean isHeavisideLinear = heavisideApproach.isSelected();

        boolean hasChanged = false;
        if (isHeavisideLinear != ((PlaneStaticAnalysis) combinable).isHeavisideLinear()) {
          hasChanged = true;
        }
        ((PlaneStaticAnalysis) combinable).setHeavisideLinear(isHeavisideLinear);
        
        boolean isHeavisideStable = heavisideMethodApproach.isSelected();

        boolean hasChangedAux = false;
        if (isHeavisideStable != ((PlaneStaticAnalysis) combinable).isHeavisideStable()) {
          hasChangedAux = true;
        }
        ((PlaneStaticAnalysis) combinable).setHeavisideStable(isHeavisideStable);
        
        double xi = 0.0;
        double yi = 0.0;
        double zi = 0.0;

        double xf = 0.0;
        double yf = 0.0;
        double zf = 0.0;

        xi = (Double) table.getComponentValue(0, 0);
        xf = (Double) table.getComponentValue(1, 0);

        if (dominion >= 2) {
          yi = (Double) table.getComponentValue(0, 1);
          yf = (Double) table.getComponentValue(1, 1);
        }

        if (dominion == 3) {
          zi = (Double) table.getComponentValue(0, 2);
          zf = (Double) table.getComponentValue(1, 2);
        }

        boolean isPoint = false;
        if (dominion == 1 && xi == xf) {
          isPoint = true;
        }
        if (dominion == 2 && xi == xf && yi == yf) {
          isPoint = true;
        }
        if (dominion == 3 && xi == xf && yi == yf && zi == zf) {
          isPoint = true;
        }

        if (!isPoint) {
          LinkedList<Vertex> vertices = combinable.getDiscontinuityMap().get(discontinuityList.get(discIndex));

          vertices.get(0).getCoords().setX(xi);
          vertices.get(0).getCoords().setY(yi);
          vertices.get(0).getCoords().setZ(zi);

          vertices.get(vertices.size() - 1).getCoords().setX(xf);
          vertices.get(vertices.size() - 1).getCoords().setY(yf);
          vertices.get(vertices.size() - 1).getCoords().setZ(zf);

          table.setEnabled(false);

          btnApply.setEnabled(false);
          btnAdd.setEnabled(true);
          btnRemove.setEnabled(true);
          btnModify.setEnabled(true);
          cmbDiscontType.setEnabled(true);
          listPanel.setEnabled(true);

          ((IView) intFrame.getView()).getDrawingArea().recompose();
          ((IView) intFrame.getView()).getDrawingArea().display();
        } else {
          JOptionPane.showMessageDialog(propertiesPanel, "The first point may not be equal to the last.");
        }
      } catch (Exception f) {
        JOptionPane.showMessageDialog(propertiesPanel, bundle.getString("dlgEnrichment_msg7"));
      }

    } else if (e.getSource() == btnAdd) {
      this.addDiscontinuity();

    } else if (e.getSource() == btnRemove) {
      this.removeDiscontinuity();

    } else if (e.getSource() == btnModify) {
      this.modifyDiscontinuity();

    } else {
      this.setVisible(false);
      this.dispose();
    }
  }

}
