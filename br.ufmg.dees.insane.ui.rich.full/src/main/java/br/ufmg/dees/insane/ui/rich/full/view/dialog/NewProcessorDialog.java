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

package br.ufmg.dees.insane.ui.rich.full.view.dialog;

import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.TwoPanelsTable;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.step.Step;
import br.ufmg.dees.insane.ui.rich.attributes.InternalInterfaceAttributes;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/**
 * This class represents a dialog to set nodal load.
 * 
 * @author Cordeiro, Debora
 * @since 21 Oct 2009
 */
public class NewProcessorDialog extends JDialog implements ActionListener, ChangeListener {

  private static final long serialVersionUID = 1L;

  private JButton btnOk;
  private JButton btnCancel;

  public static final int OK_OPTION = 0;
  public static final int CANCEL_OPTION = 1;
  private int optionButton = CANCEL_OPTION;

  private TwoPanelsTable tableProperties;

  private InternalInterfaceAttributes intFrame;
  private int w;
  private Container container;

  private JComboBox<String> equilibriumTypeComboBox;
  private JComboBox<String> solverTypeComboBox;
  private JComboBox<String> solutionStrategies;

  private JComboBox<String> step;
  private ResourceBundle bundle2;
  private Combinable combinable;
  private ArrayList<String> leftList;
  private ArrayList<String> solutionStrategiesId;
  private String[] stepsId;

  private Image ico;
  private String sol;
  private static Dimension dimButtons = new Dimension(100, 25);

  private boolean ok;

  private FemAssembler femAssembler;
  private Solution solution;

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterfaceAttributes
   */
  public NewProcessorDialog(InternalInterfaceAttributes parent) {
    this.intFrame = parent;

    this.combinable = intFrame.getCombinable();
    this.sol = combinable.getSolutionName();
    if (combinable.getValidIterativeStrategyTypes() != null) {
      this.solutionStrategiesId = combinable.getValidIterativeStrategyTypes();
    } else {
      solutionStrategiesId.add("Not Supported");
    }

    this.stepsId = combinable.getValidStepsFromInsane();

    this.leftList = new ArrayList<String>(10);
    this.bundle2 = ResourceBundle.getBundle("UiRichMeshJogl", intFrame.getOwner().getLocale());
    this.w = 340;
    init();
    this.setTitle("Parameters of solution");
    this.setDimensionComponent(this, new Dimension(w, 555));
    this.setLocationRelativeTo((InsaneInterface) intFrame.getOwner());
    this.setResizable(false);
    this.setModal(true);
    this.validate();
    this.setVisible(true);
  }

  /** Initializes the components of the dialog. */
  public void init() {
    ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    container = getContentPane();
    container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
    container.add(getSolutionTypePanel());
    container.add(getSolverTypePanel());
    container.add(getIsPanel());
    container.add(getStepPanel());
    container.add(getTab());
    container.add(getPanelButtons());
  }

  /**
   * Returns the loading panel.
   * 
   * @return elemAnalysisPanel
   */
  private JPanel getSolverTypePanel() {
    Dimension dimSolverTypePanel = new Dimension(w, 60);

    JPanel solverTypePanel = new JPanel();
    solverTypePanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    solverTypePanel.setBorder(BorderFactory.createTitledBorder("Solver Type"));
    this.setDimensionComponent(solverTypePanel, dimSolverTypePanel);

    Dimension dimComboBox = new Dimension(250, 25);
    solverTypeComboBox = new JComboBox<String>();
    this.setDimensionComponent(solverTypeComboBox, dimComboBox);

    solverTypeComboBox = new JComboBox<String>();
    this.setDimensionComponent(solverTypeComboBox, new Dimension(250, 25));
    ArrayList<String> solverTypeId = combinable.getValidSolverTypes();
    for (int i = 0; i < solverTypeId.size(); i++) {
      solverTypeComboBox.addItem(solverTypeId.get(i));
    }

    if (solverTypeId.size() != 0) {
      try {
        String label = (String) combinable.getSolutionMap().get("SOLVER_TYPE");
        solverTypeComboBox.setSelectedItem(label);
      } catch (NullPointerException e) {
        solverTypeComboBox.setSelectedIndex(3);
      }
    }
    solverTypeComboBox.addActionListener(this);

    solverTypePanel.add(solverTypeComboBox);

    return solverTypePanel;
  }

  /**
   * Returns the loading panel.
   * 
   * @return elemAnalysisPanel
   */
  private JPanel getIsPanel() {
    Dimension dimLoadingPanel = new Dimension(w, 60);

    JPanel loadingPanel = new JPanel();
    loadingPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    loadingPanel.setBorder(BorderFactory.createTitledBorder("Solution Strategy"));
    this.setDimensionComponent(loadingPanel, dimLoadingPanel);

    Dimension dimComboBox = new Dimension(250, 25);
    solutionStrategies = new JComboBox<String>();
    this.setDimensionComponent(solutionStrategies, dimComboBox);

    for (int i = 0; i < solutionStrategiesId.size(); i++) {
      solutionStrategies.addItem(solutionStrategiesId.get(i));
    }

    if (solutionStrategiesId.size() != 0) {
      try {
        String solutionStrategie = ((IterativeStrategy[]) this.combinable.getSolutionMap().get("ITERATIVE_STRATEGY"))[0].getClass().getName().substring(47);
        solutionStrategies.setSelectedItem(solutionStrategie);
      } catch (NullPointerException e) {
        solutionStrategies.setSelectedIndex(0);
      }
    }
    solutionStrategies.addActionListener(this);
    loadingPanel.add(solutionStrategies);

    return loadingPanel;
  }

  /**
   * Returns the loading panel.
   * 
   * @return elemAnalysisPanel
   */
  private JPanel getStepPanel() {

    Dimension dimLoadingPanel = new Dimension(w, 85);

    JPanel loadingPanel = new JPanel();
    loadingPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 5));
    loadingPanel.setBorder(BorderFactory.createTitledBorder("Step"));
    this.setDimensionComponent(loadingPanel, dimLoadingPanel);

    Dimension dimComboBox = new Dimension(250, 25);
    step = new JComboBox<String>();
    this.setDimensionComponent(step, dimComboBox);

    for (int i = 0; i < stepsId.length; i++) {
      step.addItem(stepsId[i]);
    }

    if (stepsId.length != 0) {
      try {
        String solutionStep = ((Step) this.combinable.getSolutionMap().get("STEP")).getClass().getName().substring(34);
        step.setSelectedItem(solutionStep);
      } catch (NullPointerException e) {
        step.setSelectedIndex(0);
      }
    }
    step.addActionListener(this);

    equilibriumTypeComboBox = new JComboBox<String>();
    this.setDimensionComponent(equilibriumTypeComboBox, new Dimension(250, 25));

    equilibriumTypeComboBox = new JComboBox<String>();
    this.setDimensionComponent(equilibriumTypeComboBox, new Dimension(250, 25));
    ArrayList<String> equlibriumTypeId = combinable.getValidEquilibriumTypes();
    for (int i = 0; i < equlibriumTypeId.size(); i++) {
      equilibriumTypeComboBox.addItem(equlibriumTypeId.get(i));
    }
    if (equlibriumTypeId.size() != 0) {
      try {
        String label = (String) combinable.getSolutionMap().get("EQ_TYPE");
        equilibriumTypeComboBox.setSelectedItem(label);
      } catch (NullPointerException e) {
        equilibriumTypeComboBox.setSelectedIndex(0);
      }
    }
    equilibriumTypeComboBox.addActionListener(this);

    loadingPanel.add(step);
    loadingPanel.add(equilibriumTypeComboBox);

    return loadingPanel;
  }

  /**
   * Returns the analysis model panel.
   * 
   * @return elemAnalysisPanel
   */
  private JPanel getSolutionTypePanel() {
    Dimension dimAnalysisPanel = new Dimension(w, 60);

    JPanel elemAnalysisPanel = new JPanel();
    elemAnalysisPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    elemAnalysisPanel.setBorder(BorderFactory.createTitledBorder("Solution"));
    this.setDimensionComponent(elemAnalysisPanel, dimAnalysisPanel);

    Dimension dimTxtf = new Dimension(w - 20, 20);
    JLabel label = new JLabel(sol);
    this.setDimensionComponent(label, dimTxtf);

    elemAnalysisPanel.add(label);

    return elemAnalysisPanel;
  }

  /**
   * Return the tab Restraints.
   * 
   * @return panelLoads
   */
  private JPanel getTab() {
    JPanel panelLoads = new JPanel();
    panelLoads.setLayout(new BoxLayout(panelLoads, BoxLayout.Y_AXIS));
    this.setDimensionComponent(panelLoads, new Dimension(w, 220));

    ArrayList<String> list = new ArrayList<String>();
    for (int i = 0; i < 7; i++) {
      list.add(" ");
    }

    tableProperties = new TwoPanelsTable(panelLoads, list, TwoPanelsTable.COMPONENT_JTEXTFIELD, 165);
    tableProperties.setHeader("Propertie", bundle2.getString("value"));
    tableProperties.setColors(Color.BLACK, Color.GREEN);
    tableProperties.enable();
    tableProperties.setEnabled(true);

    for (int i = 0; i < list.size(); i++) {
      tableProperties.setComponentValue(i, list.get(i));
    }

    updateValues();

    return panelLoads;
  }

  /**
   * Returns the panel buttons.
   * 
   * @return panelButtons
   */
  private JPanel getPanelButtons() {
    btnOk = new JButton("OK");
    this.setDimensionComponent(btnOk, dimButtons);
    btnOk.addActionListener(this);
    getRootPane().setDefaultButton(btnOk);

    btnCancel = new JButton("Cancel");
    this.setDimensionComponent(btnCancel, dimButtons);
    btnCancel.addActionListener(this);
    getRootPane().setDefaultButton(btnCancel);

    JPanel panelButtons = new JPanel();
    this.setDimensionComponent(panelButtons, new Dimension(w, 35));
    panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 25, 3));

    panelButtons.add(btnOk);
    panelButtons.add(btnCancel);
    return panelButtons;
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

  /**
   * Updates the values.
   */
  public void updateValues() {

    this.clearTableValues();

    leftList = new ArrayList<String>();
    String[] solutionKeys = combinable.getSolutionValues();
    for (int i = 0; i < solutionKeys.length; i++) {
      leftList.add(solutionKeys[i]);
    }

    String[] isKeys = combinable.getIterativeStrategyKeys(solutionStrategies.getSelectedItem().toString().trim());
    for (int i = 0; i < isKeys.length; i++) {
      leftList.add(isKeys[i]);
    }

    for (int i = 0; i < leftList.size(); i++) {
      tableProperties.setComponentValueL(i, leftList.get(i));
    }
    try {
      if (solutionStrategies.getSelectedItem().equals(((IterativeStrategy[]) this.combinable.getSolutionMap().get("ITERATIVE_STRATEGY"))[0].getClass().getName().substring(47))) {
        for (int i = 0; i < leftList.size(); i++) {
          tableProperties.setComponentValue(i, this.combinable.getSolutionMap().get(leftList.get(i)));
        }
      } else {
        for (int i = 0; i < leftList.size(); i++) {
          tableProperties.setComponentValue(i, 0);
        }
      }
    } catch (NullPointerException e) {
      for (int i = 0; i < leftList.size(); i++) {
        tableProperties.setComponentValue(i, 0);
      }
    }
  }

  /**
   * Clear table.
   */
  private void clearTableValues() {

    ArrayList<String> list = new ArrayList<String>();
    for (int i = 0; i < 7; i++) {
      list.add(" ");
    }

    for (int i = 0; i < list.size(); i++) {
      tableProperties.setComponentValueL(i, list.get(i));
    }

    for (int i = 0; i < list.size(); i++) {
      tableProperties.setComponentValue(i, list.get(i));
    }

  }

  @Override
  public void actionPerformed(ActionEvent e) {
    if (e.getSource() == btnOk) {
      try {
        HashMap<String, Object> map = new HashMap<String, Object>();
        for (int i = 0; i < leftList.size(); i++) {
          map.put(leftList.get(i), tableProperties.getComponentValueAsString(i));
        }
        if (!solutionStrategies.getSelectedItem().equals("Not Supported")) {
          map.put("ITERATIVE_STRATEGY", solutionStrategies.getSelectedItem());
        }
        if (!step.getSelectedItem().equals("Not Supported")) {
          map.put("STEP", step.getSelectedItem());
        }

        combinable.setSolutionMap(map);

        solution = intFrame.getCombinable().getSolution();

        String solverTypeLabel = solverTypeComboBox.getSelectedItem() + "";
        solution.setSolverType(combinable.getSolverType(solverTypeLabel));
        map.put("SOLVER_TYPE", solverTypeLabel);

        if (combinable.getSolutionMap().containsKey(StaticEquilibriumPath.STEP)) {
          String eqTypeLabel = equilibriumTypeComboBox.getSelectedItem() + "";
          byte eqlType = (byte) combinable.getEquilibriumType(eqTypeLabel);
          ((Step) combinable.getSolutionMap().get(StaticEquilibriumPath.STEP)).setEquilibriumType(eqlType);
          map.put("EQ_TYPE", eqTypeLabel);
        }

        FemModel femModel = intFrame.getFemModel();
        femAssembler = combinable.initAssembler(femModel, solverTypeLabel, solution);
        femAssembler.setModel(femModel);
        solution.setAssembler(femAssembler);
        intFrame.setSolution(solution);

        this.ok = true;
        this.dispose();

      } catch (NumberFormatException exc) {
        JOptionPane.showMessageDialog(this, bundle2.getString("dlgLNWarning"), bundle2.getString("errorMessage"), JOptionPane.ERROR_MESSAGE);
      }

    } else if (e.getSource() == btnCancel) {
      this.dispose();

    } else if (e.getSource() == solutionStrategies) {
      updateValues();

    } else if (e.getSource() == step) {
      // does nothing
    }

  }

  @Override
  public void stateChanged(ChangeEvent e) {
  }

  /**
   * Returns if is ok.
   * 
   * @return the ok
   */
  public boolean isOk() {
    return ok;
  }

  /**
   * Sets if is ok.
   * 
   * @param ok the ok to set
   */
  public void setOk(boolean ok) {
    this.ok = ok;
  }

  /**
   * Returns the optionButton.
   * 
   * @return the optionButton
   */
  public int getOptionButton() {
    return optionButton;
  }

  /**
   * Sets the optionButton.
   * 
   * @param optionButton the optionButton to set
   */
  public void setOptionButton(int optionButton) {
    this.optionButton = optionButton;
  }

  /**
   * Returns the okOption.
   * 
   * @return the okOption
   */
  public static int getOkOption() {
    return OK_OPTION;
  }

  /**
   * Returns the cancelOption.
   * 
   * @return the cancelOption
   */
  public static int getCancelOption() {
    return CANCEL_OPTION;
  }

  /**
   * Returns the femAssembler.
   * 
   * @return the femAssembler
   */
  public FemAssembler getFemAssembler() {
    return femAssembler;
  }

  /**
   * Sets the femAssembler.
   * 
   * @param femAssembler the femAssembler to set
   */
  public void setFemAssembler(FemAssembler femAssembler) {
    this.femAssembler = femAssembler;
  }

  /**
   * Returns the solution.
   * 
   * @return the solution
   */
  public Solution getSolution() {
    return solution;
  }

  /**
   * Sets the solution.
   * 
   * @param solution the solution to set
   */
  public void setSolution(Solution solution) {
    this.solution = solution;
  }

}