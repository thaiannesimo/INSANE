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

import br.ufmg.dees.insane.commons.view.FourPanelsTableLLRR;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.ui.rich.attributes.InternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.attributes.view.AttributesViewState;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.Loading;
import br.ufmg.dees.insane.util.scalarfunction.ConstantFunction;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * A dialog to create a new loading and a new load case.
 * 
 * @author Carlos Belem, Debora Cordeiro
 * @since 30 July 2010
 */
public class CreateNewLoadingAndLoadCaseIncDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  public static final int OK_OPTION = 0;
  public static final int CANCEL_OPTION = 1;
  private JButton btnOk, btnCancel;
  private boolean existName;
  private int optionButton = CANCEL_OPTION;
  private JTextField txtfLoading;
  private JTextField txtfLoadCase;
  private ResourceBundle bundle;
  private ResourceBundle bundle2;
  private ArrayList<String> loadingNames;
  private ArrayList<String> loadCasesNames;
  private Combinable combinable;
  private LoadCaseIncDialog dialog;
  private FourPanelsTableLLRR table;
  private InternalInterface intFrame;

  /**
   * Default constructor.
   * 
   * @param intFrame The InsaneInterface
   * @param dialog The LoadCaseDialog that invokes this dialog
   */
  public CreateNewLoadingAndLoadCaseIncDialog(InternalInterface intFrame, LoadCaseIncDialog dialog) {

    this.intFrame = intFrame;
    this.combinable = intFrame.getCombinable();
    this.dialog = dialog;

    try {
      this.loadingNames = combinable.getLoadingsLabels();
    } catch (NullPointerException e) {
      this.loadingNames = new ArrayList<String>();
    }

    try {
      this.loadCasesNames = combinable.getLoadCasesLabels();
    } catch (NullPointerException e) {
      this.loadCasesNames = new ArrayList<String>();
    }

    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.UiRichPrep", intFrame.getLocale());
    this.bundle2 = ResourceBundle.getBundle("br.ufmg.dees.insane.ui.rich.mesh.langpack.UiRichMeshJOGL",
        intFrame.getOwner().getLocale());
    this.setTitle(bundle2.getString("dlgCNLATitle"));
    initialize();

    this.setLocationRelativeTo(intFrame);
    this.setDimensionComponent(this, new Dimension(290, 135));
    this.validate();
    this.setVisible(true);
  }

  // ****************************************************************************

  /** Initializes the components of the dialog. */
  public void initialize() {
    Dimension dimPanel = new Dimension(290, 60);
    Dimension dimButtons = new Dimension(85, 25);
    Dimension dimTxtFields = new Dimension(155, 20);
    Dimension dimLabels = new Dimension(100, 20);

    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    // ----------------------------------------------------------------------
    // Labels
    JLabel lblName = new JLabel(bundle2.getString("newLoading"));
    this.setDimensionComponent(lblName, dimLabels);

    JLabel lblName2 = new JLabel(bundle2.getString("dlgCNLANewLoadCase"));
    this.setDimensionComponent(lblName2, dimLabels);

    // ----------------------------------------------------------------------
    // TextFields
    int next = (loadingNames.size() + 1);
    txtfLoading = new JTextField(bundle2.getString("loading") + " " + next);
    this.setDimensionComponent(txtfLoading, dimTxtFields);

    int next2 = (loadCasesNames.size() + 1);
    txtfLoadCase = new JTextField(bundle2.getString("loadCase") + " " + next2);
    this.setDimensionComponent(txtfLoadCase, dimTxtFields);

    // ----------------------------------------------------------------------
    // Buttons
    btnOk = new JButton(bundle.getString("btnOk"));
    this.setDimensionComponent(btnOk, dimButtons);
    btnOk.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        if (!nameExist()) {

          // adding the LoadingUtil
          Loading loading = new Loading(txtfLoading.getText());

          try {
            combinable.getLoadings().add(loading);
          } catch (NullPointerException e) {
            combinable.setLoadings(new ArrayList<Loading>());
            combinable.getLoadings().add(loading);
          }

          ArrayList<String> loadings = new ArrayList<String>();
          try {
            loadings = combinable.getLoadingsLabels();
          } catch (NullPointerException e) {
            loadings.add(bundle2.getString("noLoadingsToShow"));
          }

          // adding the LoadCaseUtil
          LoadCase loadCase = new LoadCase(txtfLoadCase.getText());
          loadCase.setLoading(loading);

          ConstantFunction function = new ConstantFunction();
          function.setAmplitude(1.0);
          function.setLabel("Function-" + function.getAmplitude()); // REVISÃO:
                                                                    // "Function-"
                                                                    // +
                                                                    // function.getAmplitude()

          loadCase.setScalarFunction(function);

          if (!combinable.getValidStepsFromINSANE()[0].equals("Not Supported")) {
            loadCase.setIsIncremental(true);
          }

          try {
            combinable.getLoadCases().add(loadCase);

          } catch (NullPointerException e) {
            combinable.setLoadCases(new ArrayList<LoadCase>());
            combinable.getLoadCases().add(loadCase);
          }

          combinable.getLoadCombination("LoadCombination1").add(loadCase);
          ((AttributesViewState) ((IView) intFrame.getView()).getViewState()).getVisibleLoads().get("LoadCombination1")
              .add(loadCase.getLabel());
          ((IView) intFrame.getView()).getDrawingArea().recompose();
          ArrayList<String> loadCases = new ArrayList<String>();

          try {
            loadCases = combinable.getLoadCasesLabels();
          } catch (NullPointerException e) {
            loadCases.add(bundle2.getString("dlgCNLANoLoadCasesToShow"));
          }

          table = new FourPanelsTableLLRR(dialog.getPanelLoadCases(), loadings, loadCases,
              FourPanelsTableLLRR.COMPONENT_JTEXTFIELD, FourPanelsTableLLRR.COMPONENT_JCHECKBOX);
          table.setHeader(bundle2.getString("loading"), bundle2.getString("loadCase"),
              bundle2.getString("dlgCNLAScaleFactor"), "Incremental");
          table.setColors(Color.BLACK, Color.GREEN);
          table.enable();

          if (loadCases != null) {
            for (int i = 0; i < loadCases.size(); i++) {
              try {
                table.setComponentValueCol1(i,
                    combinable.getLoadCase(loadCases.get(i)).getScalarFunction().getAmplitude());
              } catch (NullPointerException e) {
                table.setComponentValueCol1(i, 0.0);
              }
            }
          }

          dialog.dispose();

          // LoadCaseDialog dlg = new
          // LoadCaseDialog((InternalInterfaceAttributes) intFrame);
          // dlg.setVisible(true);
          intFrame.repaint();

          dispose();

          LoadCaseIncDialog dlg = new LoadCaseIncDialog((InternalInterfaceAttributes) intFrame);
          dlg.setVisible(true);
        }
      }
    });

    btnCancel = new JButton(bundle.getString("btnCancel"));
    this.setDimensionComponent(btnCancel, dimButtons);
    btnCancel.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        dispose();
      }
    });
    getRootPane().setDefaultButton(btnCancel);

    // ----------------------------------------------------------------------
    // Panels
    JPanel panel1 = new JPanel();
    panel1.setLayout(null);
    this.setDimensionComponent(panel1, dimPanel);
    panel1.setLocation(5, 5);

    lblName.setLocation(5, 5);
    panel1.add(lblName);

    txtfLoading.setLocation(110, 5);
    panel1.add(txtfLoading);

    lblName2.setLocation(5, 30);
    panel1.add(lblName2);

    txtfLoadCase.setLocation(110, 30);
    panel1.add(txtfLoadCase);

    JPanel panelButtons = new JPanel();
    panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 0));
    this.setDimensionComponent(panelButtons, dimPanel);
    panelButtons.add(btnOk);
    panelButtons.add(btnCancel);
    panelButtons.setLocation(0, 70);

    // ----------------------------------------------------------------------
    // The Container
    getContentPane().setLayout(null);
    this.setDimensionComponent(getContentPane(), new Dimension(200, 100));
    getContentPane().add(panel1);
    getContentPane().add(panelButtons);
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
  public String getName() {
    return this.txtfLoading.getText();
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

  /**
   * Verify if the name of the model already exist.
   * 
   * @return existName
   */
  private boolean nameExist() {
    this.existName = false;

    if (loadingNames.size() != 0) {
      for (int i = 0; i < loadingNames.size(); i++) {
        String name = loadingNames.get(i);
        String name2 = loadCasesNames.get(i);

        if (name.equalsIgnoreCase(txtfLoading.getText()) || name2.equalsIgnoreCase(txtfLoadCase.getText())) {
          String message = bundle2.getString("dlgCNLAWarning");
          JOptionPane.showMessageDialog(this, message, bundle2.getString("warning"), JOptionPane.INFORMATION_MESSAGE);
          existName = true;
        }
      } // end for
    }
    return this.existName;

  }

  /**
   * @param e the event
   */
  public void actionPerformed(ActionEvent e) {
  }

  /**
   * @return the ThreePanelsTableLLR
   */
  public FourPanelsTableLLRR getTable() {
    return table;
  }

} // end
