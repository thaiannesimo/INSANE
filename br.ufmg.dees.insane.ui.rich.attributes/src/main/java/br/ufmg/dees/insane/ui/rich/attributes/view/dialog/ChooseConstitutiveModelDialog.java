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
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.parser.combinations.PlaneStaticAnalysis;
import br.ufmg.dees.insane.ui.rich.attributes.InternalInterfaceAttributes;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

/**
 * An abstract class extending JDialog representing a dialog on screen.
 * 
 * @author Vilela, Carlos Henrique Belem, Leandro Lopes
 * @since 28 July 2009
 */
public class ChooseConstitutiveModelDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  public static final int OK_OPTION = 0;
  public static final int CANCEL_OPTION = 1;
  private JButton btnOk;
  private JButton btnCancel;
  private Container container;
  private InternalInterfaceAttributes intFrame;
  private InsaneInterface frame;
  private String constModelChoosed;
  private JCheckBox isWithCrackPropagation;
  private JCheckBox isOnlyOneCrack;
  private JCheckBox isLocalizationAnalysisOn;
  private ResourceBundle bundle;
  private final int w;
  private JList<String> constModelList;
  private Combinable combinable;
  private JCheckBox heavisideApproach;
  private JCheckBox heavisideMethodApproach;

  /**
   * Default constructor.
   * 
   * @param parent
   *          The InternalInterfaceAttributes
   */
  public ChooseConstitutiveModelDialog(InternalInterfaceAttributes parent) {
    this.intFrame = parent;
    this.frame = (InsaneInterface) intFrame.getOwner();
    this.combinable = intFrame.getCombinable();
    this.bundle = ResourceBundle.getBundle("UiRichPrep", intFrame.getOwner().getLocale());
    this.w = 480;
    this.init();
    this.setDimensionComponent(this, new Dimension(w, 315));
    this.setLocationRelativeTo(frame);
    this.setResizable(false);
    this.setModal(true);
    this.validate();
  }

  /**
   * Initializes the components of the dialog.
   */
  public void init() {
    this.setTitle(bundle.getString("cmdElemAttributes_msg10"));
    Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);
    container = getContentPane();
    container.setLayout(null);
    container.add(getConstModelTypePanel());
    container.add(getCheckCrackPropagation());
    container.add(getCheckLocalizationAnalysis());
    container.add(getPanelButtons());
  }

  /**
   * Returns the constModelTypePanel.
   * 
   * @return constModelTypePanel
   */
  private JPanel getConstModelTypePanel() {
    JPanel constModelTypePanel = new JPanel();
    constModelTypePanel.setLayout(new BoxLayout(constModelTypePanel, BoxLayout.Y_AXIS));
    constModelTypePanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("cmdElemAttributes_msg10")));
    // this.setDimensionComponent(constModelTypePanel, dimConstModelPanel);
    constModelTypePanel.setBounds(5, 5, 455, 190);

    constModelList = new JList<String>();
    constModelList.setListData(combinable.getConstitutiveModelTypes());
    constModelList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    if (this.combinable.getConstitutiveModelLabel() != null) {
      constModelList.setSelectedValue(this.combinable.getConstitutiveModelLabel(), true);
    } else {
      constModelList.setSelectedIndex(0);
    }
    constModelList.setVisibleRowCount(6);
    constModelList.setFixedCellHeight(20);
    constModelList.setAutoscrolls(true);
    constModelList.setForeground(Color.green);
    constModelList.setBackground(Color.black);

    JScrollPane scrollPanel = new JScrollPane(constModelList);
    scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
    scrollPanel.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
    scrollPanel.getVerticalScrollBar().setMaximum(constModelList.getModel().getSize() * constModelList.getFixedCellHeight());
    scrollPanel.getVerticalScrollBar().setValue(constModelList.getSelectedIndex() * constModelList.getFixedCellHeight());
    Dimension dimScrollPanel = new Dimension(w - 20, 165);
    this.setDimensionComponent(scrollPanel, dimScrollPanel);

    constModelTypePanel.add(scrollPanel);

    return constModelTypePanel;
  }

  /**
   * Returns the checkCrackPropagationPanel.
   * 
   * @return checkCrackPropagationPanel
   */
  private JPanel getCheckCrackPropagation() {
    JPanel checkCrackPropagationPanel = new JPanel();
    checkCrackPropagationPanel.setLayout(new BoxLayout(checkCrackPropagationPanel, BoxLayout.X_AXIS));
    checkCrackPropagationPanel.setBorder(BorderFactory.createTitledBorder("Nucleation and Cracks Propagation"));
    // this.setDimensionComponent(checkCrackPropagationPanel,
    // dimCheckCrackPropagationPanel);
    checkCrackPropagationPanel.setBounds(5, 195, 221, 40);

    isWithCrackPropagation = new JCheckBox();
    isWithCrackPropagation.setText("On / Off");
    isWithCrackPropagation.setSelected(((PlaneStaticAnalysis) combinable).isWithCrackPropagation());
    isWithCrackPropagation.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        if (!isWithCrackPropagation.isSelected()) {
          isOnlyOneCrack.setSelected(false);
          heavisideApproach.setSelected(false);
          heavisideMethodApproach.setSelected(false);
          isOnlyOneCrack.setEnabled(false);
          heavisideApproach.setEnabled(false);
          heavisideMethodApproach.setEnabled(false);
        } else {
          isOnlyOneCrack.setEnabled(true);
          heavisideApproach.setEnabled(true);
          heavisideMethodApproach.setEnabled(true);
        }
      }
    });

    heavisideApproach = new JCheckBox();
    heavisideApproach.setText("Linear Heaviside On / Off");
    heavisideApproach.setSelected(((PlaneStaticAnalysis) combinable).isHeavisideLinear());

    heavisideMethodApproach = new JCheckBox();
    heavisideMethodApproach.setText("Stable Analysis On / Off");
    heavisideMethodApproach.setSelected(((PlaneStaticAnalysis) combinable).isHeavisideStable());

    isOnlyOneCrack = new JCheckBox();
    isOnlyOneCrack.setText("Only one crack");
    isOnlyOneCrack.setSelected(((PlaneStaticAnalysis) combinable).isOnlyOneCrack());
    if (!isWithCrackPropagation.isSelected()) {
      isOnlyOneCrack.setEnabled(false);
      heavisideApproach.setEnabled(false);
      heavisideMethodApproach.setEnabled(false);
    } else {
      isOnlyOneCrack.setEnabled(true);
      heavisideApproach.setEnabled(true);
      heavisideMethodApproach.setEnabled(true);
    }

    checkCrackPropagationPanel.add(isWithCrackPropagation);
    checkCrackPropagationPanel.add(isOnlyOneCrack);
    checkCrackPropagationPanel.add(heavisideMethodApproach);
    checkCrackPropagationPanel.add(heavisideApproach);

    return checkCrackPropagationPanel;
  }

  /**
   * Returns the checkCrackPropagationPanel.
   * 
   * @return checkCrackPropagationPanel
   */
  private JPanel getCheckLocalizationAnalysis() {
    JPanel checkLocalizationAnalysisPanel = new JPanel();
    checkLocalizationAnalysisPanel.setLayout(new BoxLayout(checkLocalizationAnalysisPanel, BoxLayout.X_AXIS));
    checkLocalizationAnalysisPanel.setBorder(BorderFactory.createTitledBorder("Strain LocalizationAnalysis"));
    // this.setDimensionComponent(checkLocalizationAnalysisPanel,
    // dimCheckCrackPropagationPanel);
    checkLocalizationAnalysisPanel.setBounds(232, 195, 226, 40);

    isLocalizationAnalysisOn = new JCheckBox();
    isLocalizationAnalysisOn.setText("On / Off");
    isLocalizationAnalysisOn.setSelected(((PlaneStaticAnalysis) combinable).isLocalizationAnalysisOn());
    isLocalizationAnalysisOn.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {

      }
    });

    checkLocalizationAnalysisPanel.add(isLocalizationAnalysisOn);

    return checkLocalizationAnalysisPanel;
  }

  /**
   * Returns panelButtons.
   * 
   * @return panelButtons
   */
  private JPanel getPanelButtons() {

    JPanel panelButtons = new JPanel();
    this.setDimensionComponent(panelButtons, new Dimension(w, 35));
    // panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 25, 3));
    panelButtons.setLayout(null);
    panelButtons.setBounds(5, 240, w, 40);

    btnOk = new JButton(bundle.getString("btnOk"));
    // Dimension dimButtons = new Dimension(100, 25);
    btnOk.setBounds(120, 5, 100, 25);
    // this.setDimensionComponent(btnOk, dimButtons);
    btnOk.setFont(new Font("Arial", Font.PLAIN, 11));
    btnOk.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        boolean withCrackPropagation = isWithCrackPropagation.isSelected();
        boolean onlyOneCrack = isOnlyOneCrack.isSelected();
        boolean isHeavisideLinear = heavisideApproach.isSelected();
        boolean isHeavisideStable = heavisideMethodApproach.isSelected();

        boolean hasChanged = false;
        if (withCrackPropagation != ((PlaneStaticAnalysis) combinable).isWithCrackPropagation()) {
          hasChanged = true;
        }

        ((PlaneStaticAnalysis) combinable).setWithCrackPropagation(withCrackPropagation);
        ((PlaneStaticAnalysis) combinable).setOnlyOneCrack(onlyOneCrack);
        ((PlaneStaticAnalysis) combinable).setHeavisideLinear(isHeavisideLinear);
        ((PlaneStaticAnalysis) combinable).setHeavisideStable(isHeavisideStable);

        boolean localization = isLocalizationAnalysisOn.isSelected();
        ((PlaneStaticAnalysis) combinable).setLocalizationAnalysisOn(localization);

        String constitutiveModelLabel = constModelList.getSelectedValue();
        if (!constitutiveModelLabel.equals(combinable.getConstitutiveModelLabel()) || (constitutiveModelLabel.equals(PlaneStaticAnalysis.LINEAR_ANALYSIS) && hasChanged)) {
          combinable.setConstitutiveModelLabel(constitutiveModelLabel);
        }

        dispose();
      }
    });

    btnCancel = new JButton(bundle.getString("btnCancel"));
    // this.setDimensionComponent(btnCancel, dimButtons);
    btnCancel.setBounds(232, 5, 100, 25);
    btnCancel.setFont(new Font("Arial", Font.PLAIN, 11));
    btnCancel.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("btnCancel"));
        dispose();
      }
    });

    panelButtons.add(btnOk);
    panelButtons.add(btnCancel);

    return panelButtons;
  }

  @Override
  public void actionPerformed(ActionEvent e) {
  }

  /**
   * Sets the dimensions for the components.
   * 
   * @param comp
   *          the component that will be dimensioned.
   * @param dim
   *          the value of dimension.
   */
  private void setDimensionComponent(Component comp, Dimension dim) {
    comp.setSize(dim);
    comp.setPreferredSize(dim);
    comp.setMinimumSize(dim);
    comp.setMaximumSize(dim);
  }

  /**
   * Returns a string to identifies the constitutive model type.
   * 
   * @return the constModelChoosed
   */
  public String getConstModelTypeId() {
    return constModelChoosed;
  }

}
