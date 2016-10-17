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

package br.ufmg.dees.insane.ui.rich.mesh.view.dialog;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.ui.rich.mesh.InternalInterfacePlaneMesh;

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
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

/**
 * An abstract class extending JDialog representing a dialog on screen.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 28 July 2009
 */
public class NewAnalysisModelDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  public static final int OK_OPTION = 0;
  public static final int CANCEL_OPTION = 1;
  private JButton btnOk, btnCancel;
  private Container container;
  private /* InternalInterfaceUnidimensionalMesh */InternalInterface intFrame;
  private InsaneInterface frame;
  private String gAnModelChoosed;
  private String gCombChoosed;
  private ResourceBundle bundle;
  private final int w;
  private JList<String> anModelList;
  private JList<String> combList;
  private String[] combinablesLabelList;
  private Combinable combinable;

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterfaceMesh
   */
  public NewAnalysisModelDialog(InternalInterface parent) {
    this.intFrame = parent;
    this.frame = (InsaneInterface) intFrame.getOwner();
    this.combinable = intFrame.getCombinable();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.UiRichPrep",
        intFrame.getOwner().getLocale());
    this.w = 600;

    if (intFrame instanceof InternalInterfacePlaneMesh) {
      combinablesLabelList = new String[Combinable.getInstanciablesPlane().size()];
      for (int i = 0; i < combinablesLabelList.length; i++) {
        combinablesLabelList[i] = Combinable.getInstanciablesPlane().get(i);
      }
    } else {
      combinablesLabelList = new String[Combinable.getInstanciables().size()];
      for (int i = 0; i < combinablesLabelList.length; i++) {
        combinablesLabelList[i] = Combinable.getInstanciables().get(i);
      }
    }

    combinable = Combinable.getInstance((String) combinablesLabelList[0]);

    this.init();
    this.setDimensionComponent(this, new Dimension(w, 260));
    this.setLocationRelativeTo(frame);
    this.setResizable(false);
    this.setModal(true);
    this.validate();
  }

  /** Initializes the components of the dialog. */
  public void init() {
    this.setTitle(bundle.getString("dlgAnalysis_msg0"));
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);
    container = getContentPane();
    container.add(BorderLayout.EAST, getAnalysisTypePanel());
    container.add(BorderLayout.WEST, getCombinablePanel());
    container.add(BorderLayout.SOUTH, getPanelButtons());

  }

  /**
   * Returns the loading column 1 panel.
   * 
   * @return loadingColumn1Panel
   */
  private JPanel getCombinablePanel() {
    Dimension dimCombPanel = new Dimension(w / 2, 190);
    Dimension dimScrollPanel = new Dimension(w / 2 - 20, 170);

    JPanel combPanel = new JPanel();
    combPanel.setLayout(new BoxLayout(combPanel, BoxLayout.Y_AXIS));
    combPanel.setBorder(BorderFactory.createTitledBorder("Combinable"));
    this.setDimensionComponent(combPanel, dimCombPanel);

    combList = new JList<String>();
    combList.setListData(combinablesLabelList);
    combList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    combList.setSelectedIndex(0);
    combList.setVisibleRowCount(8);
    combList.setFixedCellHeight(20);
    combList.setAutoscrolls(true);
    combList.setForeground(Color.green);
    combList.setBackground(Color.black);

    combList.addListSelectionListener(new ListSelectionListener() {
      @SuppressWarnings("deprecation")
      public void valueChanged(ListSelectionEvent e) {
        if (combList.getSelectedValues().length != 0) {
          gCombChoosed = combList.getSelectedValue();
          combinable = Combinable.getInstance((String) combList.getSelectedValue());
          anModelList.setListData(combinable.getAnalysisModelTypes());
          anModelList.setSelectedIndex(0);

        }
      }
    });

    JScrollPane scrollPanel = new JScrollPane(combList);
    scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
    scrollPanel.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
    this.setDimensionComponent(scrollPanel, dimScrollPanel);

    combPanel.add(scrollPanel);

    return combPanel;
  }

  /**
   * Returns the loading column 1 panel.
   * 
   * @return loadingColumn1Panel
   */
  private JPanel getAnalysisTypePanel() {
    Dimension dimAnalysisPanel = new Dimension(w / 2, 190);
    Dimension dimScrollPanel = new Dimension(w / 2 - 20, 170);

    JPanel anTypePanel = new JPanel();
    anTypePanel.setLayout(new BoxLayout(anTypePanel, BoxLayout.Y_AXIS));
    anTypePanel.setBorder(BorderFactory.createTitledBorder("Analysis Type"));
    this.setDimensionComponent(anTypePanel, dimAnalysisPanel);

    anModelList = new JList<String>();
    anModelList.setListData(combinable.getAnalysisModelTypes());
    anModelList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    anModelList.setSelectedIndex(0);
    anModelList.setVisibleRowCount(6);
    anModelList.setFixedCellHeight(20);
    anModelList.setAutoscrolls(true);
    anModelList.setForeground(Color.green);
    anModelList.setBackground(Color.black);

    anModelList.addListSelectionListener(new ListSelectionListener() {
      @SuppressWarnings("deprecation")
      public void valueChanged(ListSelectionEvent e) {
        if (anModelList.getSelectedValues().length != 0) {
          gAnModelChoosed = anModelList.getSelectedValue();
        }
      }
    });

    JScrollPane scrollPanel = new JScrollPane(anModelList);
    scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
    scrollPanel.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
    this.setDimensionComponent(scrollPanel, dimScrollPanel);

    anTypePanel.add(scrollPanel);

    return anTypePanel;
  }

  /**
   * @return panelButtons
   */
  private JPanel getPanelButtons() {
    Dimension dimButtons = new Dimension(100, 25);

    JPanel panelButtons = new JPanel();
    this.setDimensionComponent(panelButtons, new Dimension(w, 35));
    panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 25, 3));

    btnOk = new JButton(bundle.getString("btnOk"));
    this.setDimensionComponent(btnOk, dimButtons);
    btnOk.setFont(new Font("Arial", Font.PLAIN, 11));
    btnOk.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        combinable.setAnalysisModel((String) anModelList.getSelectedValue());
        dispose();
      }
    });

    btnCancel = new JButton(bundle.getString("btnCancel"));
    this.setDimensionComponent(btnCancel, dimButtons);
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
   * Returns the combinable.
   * 
   * @return the combinable
   */
  public Combinable getCombinable() {
    return combinable;
  }

}
