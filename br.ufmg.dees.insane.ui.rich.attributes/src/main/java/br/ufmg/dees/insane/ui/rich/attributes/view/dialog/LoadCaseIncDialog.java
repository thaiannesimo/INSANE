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
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.ui.rich.attributes.InternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.CreateNewLoadingAndLoadCaseCommand;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.scalarfunction.ConstantFunction;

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

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;

/**
 * An abstract class extending JDialog representing a dialog on screen.
 * 
 * @author Vilela, Carlos Henrique Belem; Cordeiro, Débora Coelho
 * @since 12 November 2009
 */
public class LoadCaseIncDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  public static final int OK_OPTION = 0;
  public static final int CANCEL_OPTION = 1;
  private JButton btnAdd, btnRemove, btnOk, btnCancel;
  private Container container;
  private /* General */InternalInterfaceAttributes intFrame;
  private InsaneInterface frame;
  private String gAnModelChoosed;
  private ResourceBundle bundle;
  private ResourceBundle bundle2;
  private final int w;
  private Combinable combinable;
  private FourPanelsTableLLRR tableLoadCases;
  private JPanel panelLoadCases;

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterfaceMesh
   */
  public LoadCaseIncDialog(/* General */InternalInterfaceAttributes parent) {
    this.intFrame = parent;
    this.frame = (InsaneInterface) intFrame.getOwner();
    this.combinable = intFrame.getCombinable();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.UiRichPrep",
        intFrame.getOwner().getLocale());
    this.bundle2 = ResourceBundle.getBundle("br.ufmg.dees.insane.ui.rich.mesh.langpack.UiRichMeshJOGL",
        intFrame.getOwner().getLocale());
    this.w = 540;
    this.init();
    this.setDimensionComponent(this, new Dimension(w, 330));
    this.setLocationRelativeTo(frame);
    this.setResizable(false);
    this.setModal(false);
    this.validate();
  }

  /** Initializes the components of the dialog. */
  public void init() {
    this.setTitle("Load Cases");
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);
    container = getContentPane();
    container.setLayout(new BorderLayout());
    container.add(BorderLayout.NORTH, getPanelAddRemove());
    container.add(BorderLayout.CENTER, getTabLoadCases());
    container.add(BorderLayout.SOUTH, getPanelButtons());
  }

  /**
   * @return panelAddRemove
   */
  private JPanel getPanelAddRemove() {
    Dimension dimButtons = new Dimension(100, 25);

    JPanel panelAddRemove = new JPanel();
    this.setDimensionComponent(panelAddRemove, new Dimension(w, 35));
    panelAddRemove.setLayout(new FlowLayout(FlowLayout.CENTER, 25, 5));

    btnAdd = new JButton(bundle2.getString("dlgLCAddLoading"));
    this.setDimensionComponent(btnAdd, dimButtons);
    btnAdd.setFont(new Font("Arial", Font.PLAIN, 11));
    btnAdd.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        CreateNewLoadingAndLoadCaseCommand cmd = new CreateNewLoadingAndLoadCaseCommand(intFrame, getThis());
        cmd.execute();
      }
    });

    btnRemove = new JButton(bundle2.getString("dlgLCRemoveLoading"));
    this.setDimensionComponent(btnRemove, dimButtons);
    btnRemove.setFont(new Font("Arial", Font.PLAIN, 11));
    btnRemove.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {

      }
    });
    btnRemove.setEnabled(false);

    panelAddRemove.add(btnAdd);
    panelAddRemove.add(btnRemove);

    return panelAddRemove;
  }

  /**
   * Return the tab Restraints.
   * 
   * @return panelLoads
   */
  private JPanel getTabLoadCases() {
    panelLoadCases = new JPanel();
    panelLoadCases.setLayout(new BoxLayout(panelLoadCases, BoxLayout.X_AXIS));

    if (tableLoadCases == null) {
      ArrayList<String> loadCases = new ArrayList<String>();
      try {
        loadCases = combinable.getLoadCasesLabels();
      } catch (NullPointerException e) {
        loadCases.add(bundle2.getString("dlgLCNoLoadCasesToShow"));
      }

      ArrayList<String> loadings = new ArrayList<String>();
      try {
        loadings = combinable.getLoadingsLabels();
      } catch (NullPointerException e) {
        loadings.add("No loadings to show!");
      }

      tableLoadCases = new FourPanelsTableLLRR(panelLoadCases, loadings, loadCases,
          FourPanelsTableLLRR.COMPONENT_JTEXTFIELD, FourPanelsTableLLRR.COMPONENT_JCHECKBOX);
      tableLoadCases.setHeader(bundle2.getString("loading"), bundle2.getString("loadCase"),
          bundle2.getString("dlgLCScaleFactor"), "Incremental");
      tableLoadCases.setColors(Color.BLACK, Color.GREEN);
      tableLoadCases.enable();

      if (loadCases != null) {
        for (int i = 0; i < loadCases.size(); i++) {
          try {
            if (combinable.getLoadCase(loadCases.get(i)).getScalarFunction().getAmplitude() != 0.0) {
              tableLoadCases.setComponentValueCol1(i,
                  combinable.getLoadCase(loadCases.get(i)).getScalarFunction().getAmplitude());
            } else {
              tableLoadCases.setComponentValueCol1(i, 1.0);
            }

            tableLoadCases.setComponentValueCol2(i, combinable.getLoadCase(loadCases.get(i)).isIncremental());

          } catch (NullPointerException e) {
            tableLoadCases.setComponentValueCol1(i, 1.0);
          }
        }
      }
    }

    return panelLoadCases;
  }

  /**
   * @return panelButtons
   */
  private JPanel getPanelButtons() {
    Dimension dimButtons = new Dimension(100, 25);

    JPanel panelButtons = new JPanel();
    this.setDimensionComponent(panelButtons, new Dimension(w, 35));
    panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 25, 5));

    btnOk = new JButton(bundle.getString("btnOk"));
    this.setDimensionComponent(btnOk, dimButtons);
    btnOk.setFont(new Font("Arial", Font.PLAIN, 11));
    btnOk.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        ArrayList<LoadCase> loadCases = combinable.getLoadCases();
        for (int i = 0; i < loadCases.size(); i++) {
          loadCases.get(i).setScalarFunction(new ConstantFunction());
          loadCases.get(i).getScalarFunction()
              .setAmplitude(Double.parseDouble("" + ((FourPanelsTableLLRR) tableLoadCases).getComponentValueCol1(i)));
          loadCases.get(i).getScalarFunction()
              .setLabel("Function-" + loadCases.get(i).getScalarFunction().getAmplitude()); // REVISÃO:
                                                                                            // "Function-"
                                                                                            // +
                                                                                            // loadCases.get(i).getScalarFunction().getAmplitude()
          loadCases.get(i).setIsIncremental((Boolean) ((FourPanelsTableLLRR) tableLoadCases).getComponentValueCol2(i));
        }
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

  /** {@inheritDoc} */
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

  /**
   * A method to return this dialog.
   * 
   * @return this dialog
   */
  public LoadCaseIncDialog getThis() {
    return this;
  }

  /**
   * A method to return the PanelLoadCases.
   * 
   * @return the PanelLoadCases
   */
  public JPanel getPanelLoadCases() {
    return panelLoadCases;
  }

}
