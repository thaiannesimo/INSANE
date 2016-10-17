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
import br.ufmg.dees.insane.commons.view.TwoPanelsTable;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.parser.combinations.NonLocalStaticAnalysis;
import br.ufmg.dees.insane.util.statistics.distributionfunction.DistributionFunction;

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

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * This class allows the user to create new materials.
 * 
 * @author Silva, Samuel e Andrade, Marcella
 * @since 01/03/2016
 * @version
 */
public class StaticDistributionfunctionsDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;

  private InternalInterface intFrame;
  private InsaneInterface frame;
  private Combinable combinable;

  public static final int OK_OPTION = 0;
  public static final int CANCEL_OPTION = 1;
  private JButton btnClose;
  private JButton btnModify;

  private JButton btnApply;
  private JButton btnCancel;
  private JPanel propertiesPanel;
  private JPanel sectionPanel;
  private JTextField funcaoescolhida;
  private TwoPanelsTable tableParameters;
  private int w;
  private Container container;
  private NumberFormat nf;
  private ResourceBundle bundle;
  private String[] columnName;
  private String[] nonLocalFunctionsLabel;
  private JComboBox<String> cmbNonLocalMedia;
  private JPanel mainPanel;
  private HashMap<String, Double> pDefaultValues;
  private DistributionFunction function;

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterface
   */
  public StaticDistributionfunctionsDialog(InternalInterface parent) {
    this.intFrame = parent;
    this.frame = (InsaneInterface) intFrame.getOwner();
    this.combinable = intFrame.getCombinable();

    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.UiRichPrep",
        intFrame.getOwner().getLocale());
    this.w = 500;
    columnName = new String[2];
    columnName[0] = bundle.getString("dlgNonLocalFunction_msg5");
    columnName[1] = bundle.getString("dlgNonLocalFunction_msg6");

    init();

    this.setTitle(bundle.getString("dlgNonLocalFunction_msg0"));

    this.setDimensionComponent(this, new Dimension(w, 250));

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
    mainPanel = new JPanel();
    mainPanel.setLayout(null);
    mainPanel.setBounds(0, 0, 500, 200);
    mainPanel.add(getFunctionslPanel());
    mainPanel.add(getButtonsPanel());
    container = getContentPane();
    container.add(BorderLayout.CENTER, mainPanel);
    // set up para testar se for nuloi funcao e voltar
  }

  /**
   * Return the tab Restraints.
   * 
   * @return sectionPanel
   */
  private JPanel getFunctionslPanel() {
    sectionPanel = new JPanel();
    sectionPanel.setBounds(0, 0, 500, 150);
    sectionPanel.setLayout(null);
    sectionPanel.add(getFunctionsListComboBoxPanel());
    sectionPanel.add(getPropertiesPanel());

    return sectionPanel;
  }

  /**
   * @return the panel with combobox for choosing function and than get it
   *         selected in tesxt field below it
   */
  private JPanel getFunctionsListComboBoxPanel() {
    JPanel panel1 = new JPanel();
    panel1.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgNonLocalFunction_msg1")));
    panel1.setLayout(null);
    panel1.setBounds(0, 10, 180, 50);
    panel1.setVisible(true);

    nonLocalFunctionsLabel = combinable.getStaticDistributionfunctionLabel();

    // retorna no combo box as funcoes implementadas no get IdFunctions
    this.cmbNonLocalMedia = new JComboBox<String>(nonLocalFunctionsLabel);
    cmbNonLocalMedia.setBounds(10, 15, 160, 30);
    cmbNonLocalMedia.setSelectedIndex(0);
    ((NonLocalStaticAnalysis) combinable).InitFunctions(cmbNonLocalMedia.getSelectedItem().toString());
    cmbNonLocalMedia.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        updatesFunctionsLabel();
        String aux = cmbNonLocalMedia.getSelectedItem().toString();
        funcaoescolhida.setText(aux);
        // DistributionFunction.createInstance(aux);
        updateTable(aux);
      }

    });
    panel1.add(cmbNonLocalMedia);

    // ----------------------------------------------------------------------

    JPanel panel2 = new JPanel();
    // panel abaixo do panel1
    panel2.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgNonLocalFunction_msg2")));
    panel2.setLayout(null);
    panel2.setBounds(0, 65, 180, 50);
    panel2.isVisible();

    funcaoescolhida = new JTextField();
    funcaoescolhida.setSize(160, 30);

    funcaoescolhida.setBounds(10, 15, 160, 30);
    funcaoescolhida.setForeground(new Color(0, 45, 0));
    funcaoescolhida.setBackground(new Color(2, 10, 0));
    funcaoescolhida.setEnabled(false);
    funcaoescolhida.isVisible();

    panel2.add(funcaoescolhida);

    JPanel materialPanel = new JPanel();
    materialPanel.setLayout(null);
    materialPanel.setBounds(0, 0, 200, 130);

    materialPanel.add(panel1);
    materialPanel.add(panel2);
    return materialPanel;
  }

  /**
   * @return
   */
  private JPanel getPropertiesPanel() {

    propertiesPanel = new JPanel();
    propertiesPanel.setLayout(new BoxLayout(propertiesPanel, BoxLayout.Y_AXIS));
    propertiesPanel.setBounds(201, 0, 290, 130);
    propertiesPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgNonLocalFunction_msg3")));

    ((NonLocalStaticAnalysis) combinable).InitFunctions(cmbNonLocalMedia.getSelectedItem().toString());

    ArrayList<String> keys = new ArrayList<String>();
    HashMap<String, Double> pDefaultValuesFromCombinable = ((NonLocalStaticAnalysis) combinable).getFunctionsMap();
    Iterator<String> itr = pDefaultValuesFromCombinable.keySet().iterator();
    while (itr.hasNext()) {
      String st = itr.next();
      keys.add(st);
    }
    Collections.sort(keys);

    tableParameters = new TwoPanelsTable(propertiesPanel, keys, TwoPanelsTable.COMPONENT_JTEXTFIELD, 180);
    tableParameters.setHeader(" Parametro", " Valor");
    tableParameters.setColors(Color.BLACK, Color.GREEN);
    tableParameters.enable();
    tableParameters.setEnabled(false);

    try {
      for (int i = 0; i < keys.size(); i++) {
        tableParameters.setComponentValue(i, pDefaultValuesFromCombinable.get(keys.get(i)));

      }

    } catch (NullPointerException e) {
      for (int i = 0; i < keys.size(); i++) {
        tableParameters.setComponentValue(i, pDefaultValuesFromCombinable.get(keys.get(i)));

      }
    }
    tableParameters.repaint();
    propertiesPanel.setVisible(true);
    return propertiesPanel;
  }

  /**
   * @return
   */
  private JPanel getButtonsPanel() {

    JPanel panelButtons = new JPanel();
    panelButtons.setBounds(0, 150, w, 50);
    panelButtons.setLayout(new BoxLayout(panelButtons, BoxLayout.Y_AXIS));
    this.setDimensionComponent(panelButtons, new Dimension(w, 50));
    // JPanel panelButtons = new JPanel();
    // panelButtons.setLayout(null);
    // this.setBounds(10, 305, w, 50);

    // ----------------------------------------------------------------------
    Dimension dimButtons = new Dimension(100, 25);
    JPanel panelButtons1 = new JPanel();
    this.setDimensionComponent(panelButtons1, new Dimension(w, 35));
    panelButtons1.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 5));

    btnApply = new JButton(bundle.getString("btnApply"));
    this.setDimensionComponent(btnApply, dimButtons);
    btnApply.addActionListener(this);
    getRootPane().setDefaultButton(btnApply);

    btnCancel = new JButton(bundle.getString("btnCancel"));
    this.setDimensionComponent(btnCancel, dimButtons);
    btnCancel.addActionListener(this);
    getRootPane().setDefaultButton(btnCancel);

    btnModify = new JButton(bundle.getString("btnModify"));
    this.setDimensionComponent(btnModify, dimButtons);
    btnModify.addActionListener(this);
    getRootPane().setDefaultButton(btnModify);

    panelButtons1.add(btnApply);
    panelButtons1.add(btnModify);
    panelButtons1.add(btnCancel);

    btnApply.setEnabled(false);
    btnCancel.setEnabled(true);
    btnModify.setEnabled(false);

    btnClose = new JButton(bundle.getString("btnClose"));
    this.setDimensionComponent(btnClose, dimButtons);
    btnClose.addActionListener(this);
    getRootPane().setDefaultButton(btnClose);

    panelButtons.add(panelButtons1);

    panelButtons.isVisible();
    return panelButtons;
  }

  /*
   * (non-Javadoc)
   * 
   * @see
   * java.awt.event.ActionListener#actionPerformed(java.awt.event.ActionEvent)
   */
  public void actionPerformed(ActionEvent e) {
    if (e.getSource() == btnApply) {
      btnApply.setEnabled(false);
      ((NonLocalStaticAnalysis) combinable).InitFunctions(cmbNonLocalMedia.getSelectedItem().toString());
      int cont = ((NonLocalStaticAnalysis) combinable).getFunctionsMap().size();
      Double[] value = new Double[cont];
      for (int i = 0; i < cont; i++) {
        value[i] = ((Double) tableParameters.getComponentValue(i));
      }
      ((NonLocalStaticAnalysis) combinable).function.setParameters(value);

      // ((NonLocalStaticAnalysis) combinable).function.setParameters());
      System.out.println(" ok escolheu tudo");
      this.dispose();
    }
    if (e.getSource() == btnCancel) {
      btnCancel.setEnabled(false);
      System.out.println("Cancelou");
      this.dispose();
    }
    if (e.getSource() == btnModify) {
      btnCancel.setEnabled(false);
      System.out.println("Cancelou");
      this.dispose();
    }

  }

  private void updatesFunctionsLabel() {
    pDefaultValues = new HashMap<String, Double>();

    String aux = cmbNonLocalMedia.getSelectedItem().toString();

    if (aux == "Linear Distribution" || aux == "Gaussian Distribution" || aux == "Bell Distribution") {
      pDefaultValues.put(" Parametro beta", (double) 10);
      pDefaultValues.put(" Domínio de Influência", (double) 30);

    } else if (cmbNonLocalMedia.getSelectedItem() == "Step distribution") {

      pDefaultValues.put(" Step", (double) 0);
      pDefaultValues.put(" Domínio de Influência", (double) 0);
      pDefaultValues.put(" Número de intervalos", (double) 0);

    } else {

      pDefaultValues.put(" Parametro beta", (double) 0);
      pDefaultValues.put(" Domínio de Influência", (double) 0);

    }
  }

  /**
   * @param comp
   * @param dim
   */
  private void setDimensionComponent(Component comp, Dimension dim) {
    comp.setSize(dim);
    comp.setPreferredSize(dim);
    comp.setMinimumSize(dim);
    comp.setMaximumSize(dim);
  }

  /**
   * @param functionlabel
   */
  public void updateTable(String functionlabel) {
    this.function = ((NonLocalStaticAnalysis) combinable).InitFunctions(cmbNonLocalMedia.getSelectedItem().toString());
    pDefaultValues = function.getParametersMap();
    ArrayList<String> keys = new ArrayList<String>();
    Iterator<String> itr = this.pDefaultValues.keySet().iterator();
    while (itr.hasNext()) {
      String st = itr.next();
      keys.add(st);
    }

    Collections.sort(keys);
    tableParameters.updateLeftList(keys);

    for (int i = 0; i < keys.size(); i++) {
      tableParameters.setComponentValue(i, pDefaultValues.get(keys.get(i)));
    }

    tableParameters.setEnabled(true);
    tableParameters.setForeground(new Color(0, 255, 0));
    tableParameters.setBackground(new Color(0, 0, 0));
    btnApply.setEnabled(true);
    tableParameters.repaint();
  }

}
