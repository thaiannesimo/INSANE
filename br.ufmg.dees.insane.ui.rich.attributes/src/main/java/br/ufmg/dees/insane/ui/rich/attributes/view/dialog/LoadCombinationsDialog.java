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
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.ui.rich.attributes.InternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.CreateNewLoadCombinationCommand;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

/**
 * An abstract class extending JDialog representing a dialog on screen.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 10 November 2009
 */
public class LoadCombinationsDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  public static final int OK_OPTION = 0;
  public static final int CANCEL_OPTION = 1;
  private JButton btnOk;
  private JButton btnCancel;
  private JButton buttonToRight;
  private JButton buttonToLeft;
  private JButton buttonSelect;
  private Container container;
  private InternalInterfaceAttributes intFrame;
  private InsaneInterface frame;
  private String gAnModelChoosed;
  private ResourceBundle bundle;
  private ResourceBundle bundle2;
  private final int w;
  private JList<String> combinationsList;
  private JList<String> usedLoadCasesList;
  private JList<String> notUsedLoadCasesList;
  private Combinable combinable;
  private LoadCombination loadCombination;
  private int aux;

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterfaceMesh
   */
  public LoadCombinationsDialog(InternalInterfaceAttributes parent) {
    this.intFrame = parent;
    this.frame = (InsaneInterface) intFrame.getOwner();
    this.combinable = intFrame.getCombinable();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.UiRichPrep",
        intFrame.getOwner().getLocale());
    this.bundle2 = ResourceBundle.getBundle("br.ufmg.dees.insane.ui.rich.mesh.langpack.UiRichMeshJogl",
        intFrame.getOwner().getLocale());
    this.w = 540;
    this.init();
    this.setDimensionComponent(this, new Dimension(w, 300));
    this.setLocationRelativeTo(frame);
    this.setResizable(false);
    this.setModal(false);
    this.validate();
  }

  /** Initializes the components of the dialog. */
  public void init() {
    this.setTitle(bundle2.getString("dlgLCombLoadCombination"));
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);
    container = getContentPane();
    container.add(BorderLayout.CENTER, getMainPanel());
    container.add(BorderLayout.SOUTH, getPanelButtons());
  }

  /**
   * Returns the loading column 1 panel.
   * 
   * @return loadingColumn1Panel
   */
  private JPanel getMainPanel() {
    Dimension dimMainPanel = new Dimension(w, 130);
    JPanel mainPanel = new JPanel();
    mainPanel.setLayout(null);
    mainPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));
    this.setDimensionComponent(mainPanel, dimMainPanel);

    JPanel smallPanel1 = new JPanel();
    smallPanel1.setLayout(null);
    smallPanel1.setBorder(BorderFactory.createTitledBorder(bundle2.getString("dlgLCombCombinations")));
    Dimension dimSmallPanel = new Dimension(170, 230);
    this.setDimensionComponent(smallPanel1, dimSmallPanel);
    smallPanel1.setLocation(5, 0);

    JPanel smallPanel2 = new JPanel();
    smallPanel2.setLayout(null);
    smallPanel2.setBorder(BorderFactory.createTitledBorder(bundle2.getString("dlgLCombLoadCasesInUse")));
    this.setDimensionComponent(smallPanel2, dimSmallPanel);
    smallPanel2.setLocation(180, 0);

    JPanel smallPanel3 = new JPanel();
    smallPanel3.setLayout(null);
    smallPanel3.setBorder(BorderFactory.createTitledBorder(bundle2.getString("dlgLCombLoadCasesNotInUse")));
    this.setDimensionComponent(smallPanel3, dimSmallPanel);
    smallPanel3.setLocation(355, 0);

    combinationsList = new JList<String>();
    String[] combinationLabels = null;
    try {
      combinationLabels = new String[combinable.getLoadCombinations().size() + 1];
      for (int i = 0; i < combinable.getLoadCombinations().size(); i++) {
        combinationLabels[i] = combinable.getLoadCombinations().get(i).getLabel();
      }
      combinationLabels[combinable.getLoadCombinations().size()] = bundle2.getString("dlgLCombNewCombination");
    } catch (NullPointerException e) {
      combinationLabels = new String[1];
      combinationLabels[0] = bundle2.getString("dlgLCombNewCombination");
    }
    combinationsList.setListData(combinationLabels);
    combinationsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    combinationsList.setSelectedIndex(0);
    combinationsList.setAutoscrolls(true);
    combinationsList.setForeground(Color.green);
    combinationsList.setBackground(Color.black);

    int size = 0;

    try {
      size = combinable.getLoadCombinations().size();
    } catch (NullPointerException e) {
      loadCombination = new LoadCombination();
    }

    for (int i = 0; i < size; i++) {
      if (combinationsList.getSelectedValue().equals(bundle2.getString("dlgLCombNewCombination"))) {
        loadCombination = new LoadCombination();
      } else if (combinable.getLoadCombinations().get(i).getLabel()
          .equals((String) combinationsList.getSelectedValue())) {
        loadCombination = combinable.getLoadCombinations().get(i);
        aux = i;
      }
    }

    final JScrollPane scrollPane1 = new JScrollPane(combinationsList);
    scrollPane1.setBorder(BorderFactory.createLoweredBevelBorder());
    scrollPane1.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
    Dimension dimScrollPanel = new Dimension(160, 170);
    this.setDimensionComponent(scrollPane1, dimScrollPanel);
    scrollPane1.setLocation(5, 20);

    smallPanel1.add(scrollPane1);

    usedLoadCasesList = new JList<String>();

    String[] usedLoadCasesLabels = new String[0];

    try {
      try {
        usedLoadCasesLabels = new String[combinable.getLoadCombinations().get(aux).getLoadCasesList().size()];
        for (int i = 0; i < combinable.getLoadCombinations().get(aux).getLoadCasesList().size(); i++) {
          usedLoadCasesLabels[i] = combinable.getLoadCombinations().get(aux).getLoadCasesList().get(i).getLabel();
        }
      } catch (NullPointerException e) {
        usedLoadCasesLabels = new String[loadCombination.getLoadCasesList().size()];
        for (int i = 0; i < loadCombination.getLoadCasesList().size(); i++) {
          usedLoadCasesLabels[i] = loadCombination.getLoadCasesList().get(i).getLabel();
        }
      }
    } catch (Exception ee) {
      usedLoadCasesLabels = new String[1];
      usedLoadCasesLabels[0] = bundle2.getString("dlgLCombNoLoadCasesToShow");
    }

    usedLoadCasesList.setListData(usedLoadCasesLabels);
    usedLoadCasesList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
    usedLoadCasesList.setAutoscrolls(true);
    usedLoadCasesList.setForeground(Color.green);
    usedLoadCasesList.setBackground(Color.black);
    usedLoadCasesList.setEnabled(false);

    final JScrollPane scrollPane2 = new JScrollPane(usedLoadCasesList);
    scrollPane2.setBorder(BorderFactory.createLoweredBevelBorder());
    scrollPane2.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
    this.setDimensionComponent(scrollPane2, dimScrollPanel);
    scrollPane2.setLocation(5, 20);

    smallPanel2.add(scrollPane2);

    notUsedLoadCasesList = new JList<String>();

    ArrayList<LoadCase> notUsedLoadCases = new ArrayList<LoadCase>();
    String[] notUsedLoadCasesLabels = new String[0];

    try {
      try {
        for (int i = 0; i < combinable.getLoadCases().size(); i++) {
          if (combinable.getLoadCombinations().get(aux)
              .getLoadCase(combinable.getLoadCases().get(i).getLabel()) == null) {
            notUsedLoadCases.add(combinable.getLoadCases().get(i));
          }
        }
      } catch (NullPointerException e) {
        for (int i = 0; i < combinable.getLoadCases().size(); i++) {
          if (loadCombination.getLoadCase(combinable.getLoadCases().get(i).getLabel()) == null) {
            notUsedLoadCases.add(combinable.getLoadCases().get(i));
          }
        }
      }

      notUsedLoadCasesLabels = new String[notUsedLoadCases.size()];
      for (int i = 0; i < notUsedLoadCases.size(); i++) {
        notUsedLoadCasesLabels[i] = notUsedLoadCases.get(i).getLabel();
      }
    } catch (Exception ee) {
      notUsedLoadCasesLabels = new String[1];
      notUsedLoadCasesLabels[0] = bundle2.getString("dlgLCombNoLoadCasesToShow");
    }

    notUsedLoadCasesList.setListData(notUsedLoadCasesLabels);
    notUsedLoadCasesList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
    notUsedLoadCasesList.setAutoscrolls(true);
    notUsedLoadCasesList.setForeground(Color.green);
    notUsedLoadCasesList.setBackground(Color.black);
    notUsedLoadCasesList.setEnabled(false);

    final JScrollPane scrollPane3 = new JScrollPane(notUsedLoadCasesList);
    scrollPane3.setBorder(BorderFactory.createLoweredBevelBorder());
    scrollPane3.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
    this.setDimensionComponent(scrollPane3, dimScrollPanel);
    scrollPane3.setLocation(5, 20);

    smallPanel3.add(scrollPane3);

    buttonSelect = new JButton();
    buttonSelect.setText(bundle2.getString("select"));
    buttonSelect.setFont(new Font("Arial", Font.PLAIN, 11));
    buttonSelect.setBounds(35, 195, 100, 25);
    buttonSelect.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        if (buttonSelect.getText().equals("Select") || buttonSelect.getText().equals("Selecionar")) {
          btnOk.setEnabled(false);

          buttonSelect.setText(bundle2.getString("update"));
          combinationsList.setEnabled(false);

          usedLoadCasesList.setEnabled(true);
          notUsedLoadCasesList.setEnabled(true);

          buttonToRight.setEnabled(true);
          buttonToLeft.setEnabled(true);

          if (combinationsList.getSelectedValue().equals(bundle2.getString("dlgLCombNewCombination"))) {
            Command cmd = new CreateNewLoadCombinationCommand(intFrame, combinationsList, usedLoadCasesList,
                notUsedLoadCasesList);
            cmd.execute();

            btnOk.setEnabled(true);

            buttonSelect.setText(bundle2.getString("select"));
            combinationsList.setEnabled(true);

            usedLoadCasesList.setEnabled(false);
            notUsedLoadCasesList.setEnabled(false);

            buttonToRight.setEnabled(false);
            buttonToLeft.setEnabled(false);

            scrollPane1.repaint();
            scrollPane2.repaint();
            scrollPane3.repaint();
          } else {
            for (int i = 0; i < combinable.getLoadCombinations().size(); i++) {
              if (combinable.getLoadCombinations().get(i).getLabel().equals(combinationsList.getSelectedValue() + "")) {
                aux = i;
              }
            }

            String[] usedLoadCasesLabels = new String[0];
            if (combinable.getLoadCases() != null) {
              usedLoadCasesLabels = new String[combinable.getLoadCombinations().get(aux).getLoadCasesList().size()];
              for (int i = 0; i < combinable.getLoadCombinations().get(aux).getLoadCasesList().size(); i++) {
                usedLoadCasesLabels[i] = combinable.getLoadCombinations().get(aux).getLoadCasesList().get(i).getLabel();
              }
            } else {
              usedLoadCasesLabels = new String[1];
              usedLoadCasesLabels[0] = bundle2.getString("dlgLCombNoLoadCasesToShow");
            }

            usedLoadCasesList.setListData(usedLoadCasesLabels);

            ArrayList<LoadCase> notUsedLoadCases = new ArrayList<LoadCase>();
            String[] notUsedLoadCasesLabels = new String[0];
            if (combinable.getLoadCases() != null) {
              for (int i = 0; i < combinable.getLoadCases().size(); i++) {
                if (combinable.getLoadCombinations().get(aux)
                    .getLoadCase(combinable.getLoadCases().get(i).getLabel()) == null) {
                  notUsedLoadCases.add(combinable.getLoadCases().get(i));
                }
              }

              notUsedLoadCasesLabels = new String[notUsedLoadCases.size()];
              for (int i = 0; i < notUsedLoadCases.size(); i++) {
                notUsedLoadCasesLabels[i] = notUsedLoadCases.get(i).getLabel();
              }
            } else {
              notUsedLoadCasesLabels = new String[1];
              notUsedLoadCasesLabels[0] = bundle2.getString("dlgLCombNoLoadCasesToShow");
            }

            notUsedLoadCasesList.setListData(notUsedLoadCasesLabels);
          }

          scrollPane1.repaint();
          scrollPane2.repaint();
          scrollPane3.repaint();
        } else {

          btnOk.setEnabled(true);

          buttonSelect.setText(bundle2.getString("select"));
          combinationsList.setEnabled(true);

          usedLoadCasesList.setEnabled(false);
          notUsedLoadCasesList.setEnabled(false);

          buttonToRight.setEnabled(false);
          buttonToLeft.setEnabled(false);

          scrollPane1.repaint();
          scrollPane2.repaint();
          scrollPane3.repaint();

        }

      }
    });

    smallPanel1.add(buttonSelect);

    buttonToRight = new JButton();
    buttonToRight.setText(bundle2.getString("remove"));
    buttonToRight.setFont(new Font("Arial", Font.PLAIN, 11));
    buttonToRight.setBounds(35, 195, 100, 25);
    buttonToRight.addActionListener(new ActionListener() {
      @SuppressWarnings("deprecation")
      public void actionPerformed(ActionEvent event) {
        if (!combinationsList.getSelectedValue().equals(bundle2.getString("dlgLCombNewCombination"))) {

          for (int i = 0; i < combinable.getLoadCombinations().size(); i++) {
            if (combinable.getLoadCombinations().get(i).getLabel().equals(combinationsList.getSelectedValue() + "")) {
              aux = i;
            }
          }

          ArrayList<LoadCase> lc = new ArrayList<LoadCase>();
          for (int i = 0; i < combinable.getLoadCombinations().get(aux).getLoadCasesList().size(); i++) {
            lc.add(combinable.getLoadCombinations().get(aux).getLoadCasesList().get(i));
          }

          for (int i = 0; i < usedLoadCasesList.getSelectedValues().length; i++) {
            if (lc.contains(combinable.getLoadCase(usedLoadCasesList.getSelectedValues()[i] + ""))) {
              lc.remove(combinable.getLoadCase(usedLoadCasesList.getSelectedValues()[i] + ""));
            }
          }

          combinable.getLoadCombinations().get(aux).getLoadCasesList().clear();

          for (int i = 0; i < lc.size(); i++) {
            combinable.getLoadCombinations().get(aux).add(lc.get(i));
          }

          String[] usedLoadCasesLabels = new String[combinable.getLoadCombinations().get(aux).getLoadCasesList()
              .size()];
          for (int i = 0; i < combinable.getLoadCombinations().get(aux).getLoadCasesList().size(); i++) {
            usedLoadCasesLabels[i] = combinable.getLoadCombinations().get(aux).getLoadCasesList().get(i).getLabel();
          }
          usedLoadCasesList.setListData(usedLoadCasesLabels);

          ArrayList<LoadCase> notUsedLoadCases = new ArrayList<LoadCase>();
          for (int i = 0; i < combinable.getLoadCases().size(); i++) {
            if (combinable.getLoadCombinations().get(aux)
                .getLoadCase(combinable.getLoadCases().get(i).getLabel()) == null) {
              notUsedLoadCases.add(combinable.getLoadCases().get(i));
            }
          }
          String[] notUsedLoadCasesLabels = new String[notUsedLoadCases.size()];
          for (int i = 0; i < notUsedLoadCases.size(); i++) {
            notUsedLoadCasesLabels[i] = notUsedLoadCases.get(i).getLabel();
          }
          notUsedLoadCasesList.setListData(notUsedLoadCasesLabels);

          scrollPane2.repaint();
          scrollPane3.repaint();

        }
      }
    });
    buttonToRight.setEnabled(false);

    smallPanel2.add(buttonToRight);

    buttonToLeft = new JButton();
    buttonToLeft.setText(bundle2.getString("add"));
    buttonToLeft.setFont(new Font("Arial", Font.PLAIN, 11));
    buttonToLeft.setBounds(35, 195, 100, 25);
    buttonToLeft.addActionListener(new ActionListener() {
      @SuppressWarnings("deprecation")
      public void actionPerformed(ActionEvent event) {
        if (!combinationsList.getSelectedValue().equals(bundle2.getString("dlgLCombNewCombination"))) {

          for (int i = 0; i < combinable.getLoadCombinations().size(); i++) {
            if (combinable.getLoadCombinations().get(i).getLabel().equals(combinationsList.getSelectedValue() + "")) {
              aux = i;
            }
          }

          for (int i = 0; i < notUsedLoadCasesList.getSelectedValues().length; i++) {
            if (!combinable.getLoadCombinations().get(aux).getLoadCasesList()
                .contains(combinable.getLoadCase(notUsedLoadCasesList.getSelectedValues()[i] + ""))) {
              combinable.getLoadCombinations().get(aux)
                  .add(combinable.getLoadCase(notUsedLoadCasesList.getSelectedValues()[i] + ""));
            }
          }

          String[] usedLoadCasesLabels = new String[combinable.getLoadCombinations().get(aux).getLoadCasesList()
              .size()];
          for (int i = 0; i < combinable.getLoadCombinations().get(aux).getLoadCasesList().size(); i++) {
            usedLoadCasesLabels[i] = combinable.getLoadCombinations().get(aux).getLoadCasesList().get(i).getLabel();
          }
          usedLoadCasesList.setListData(usedLoadCasesLabels);

          ArrayList<LoadCase> notUsedLoadCases = new ArrayList<LoadCase>();
          for (int i = 0; i < combinable.getLoadCases().size(); i++) {
            if (combinable.getLoadCombinations().get(aux)
                .getLoadCase(combinable.getLoadCases().get(i).getLabel()) == null) {
              notUsedLoadCases.add(combinable.getLoadCases().get(i));
            }
          }
          String[] notUsedLoadCasesLabels = new String[notUsedLoadCases.size()];
          for (int i = 0; i < notUsedLoadCases.size(); i++) {
            notUsedLoadCasesLabels[i] = notUsedLoadCases.get(i).getLabel();
          }
          notUsedLoadCasesList.setListData(notUsedLoadCasesLabels);

          scrollPane2.repaint();
          scrollPane3.repaint();

        }
      }
    });
    buttonToLeft.setEnabled(false);

    smallPanel3.add(buttonToLeft);

    mainPanel.add(smallPanel1);
    mainPanel.add(smallPanel2);
    mainPanel.add(smallPanel3);

    return mainPanel;
  }

  /**
   * Returns panelButtons.
   * @return panelButtons
   */
  private JPanel getPanelButtons() {

    JPanel panelButtons = new JPanel();
    this.setDimensionComponent(panelButtons, new Dimension(w, 35));
    panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 25, 5));

    btnOk = new JButton(bundle.getString("btnOk"));
    Dimension dimButtons = new Dimension(100, 25);
    this.setDimensionComponent(btnOk, dimButtons);
    btnOk.setFont(new Font("Arial", Font.PLAIN, 11));
    btnOk.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        dispose();
      }
    });

    btnCancel = new JButton(bundle.getString("btnCancel"));
    this.setDimensionComponent(btnCancel, dimButtons);
    btnCancel.setFont(new Font("Arial", Font.PLAIN, 11));
    btnCancel.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText("Cancel");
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
   * @param comp the component that will be dimensioned.
   * @param dim the value of dimension.
   */
  private void setDimensionComponent(Component comp, Dimension dim) {
    comp.setSize(dim);
    comp.setPreferredSize(dim);
    comp.setMinimumSize(dim);
    comp.setMaximumSize(dim);
  }

  /**
   * Returns a string to identifies the analysis type.
   * 
   * @return the globalAnModelType
   */
  public String getAnalysisTypeId() {
    return gAnModelChoosed;
  }

}
