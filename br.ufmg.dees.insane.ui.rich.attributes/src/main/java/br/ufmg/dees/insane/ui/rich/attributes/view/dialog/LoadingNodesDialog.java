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
import br.ufmg.dees.insane.commons.view.TwoPanelsTable;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.ui.rich.attributes.InternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.attributes.view.AttributesViewState;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.CreateNewLoadingCommand;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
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
 * @author Cordeiro, Debora; Lopes, Leandro
 * @since 21 Oct 2009
 */
public class LoadingNodesDialog extends JDialog implements ActionListener, ChangeListener {

  private static final long serialVersionUID = 1L;

  private JButton btnClose;
  private JButton btnNewLoading;
  private JButton btnModify;
  private JButton btnAccept;

  private TwoPanelsTable tableLoads;

  private InternalInterfaceAttributes intFrame;
  private int w;
  private Container container;
  private JComboBox<String> loadings;
  private ResourceBundle bundle;
  private ResourceBundle bundle2;
  private ArrayList<Vertex> vertexList;
  private Combinable combinable;
  private ArrayList<String> leftList;
  private ArrayList<String> loadingsID;
  private Image ico;

  private static Dimension dimPanelImg = new Dimension(160, 190);
  private static Dimension dimButtons = new Dimension(100, 25);

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterfaceAttributes
   * @param vertexList ArrayList of Vertex
   */
  public LoadingNodesDialog(InternalInterfaceAttributes parent, ArrayList<Vertex> vertexList) {
    this.intFrame = parent;
    this.vertexList = vertexList;
    this.combinable = intFrame.getCombinable();
    this.loadingsID = combinable.getLoadingsLabels();
    this.leftList = combinable.getAnalysisModelDOFLabels().getPointValue();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.UiRichPrep",
        intFrame.getOwner().getLocale());
    this.bundle2 = ResourceBundle.getBundle("br.ufmg.dees.insane.ui.rich.mesh.langpack.UiRichMeshJOGL",
        intFrame.getOwner().getLocale());
    this.w = 520;
    init();
    this.setTitle(bundle2.getString("dlgLNTitle"));
    this.setDimensionComponent(this, new Dimension(w, 420));
    this.setLocationRelativeTo((InsaneInterface) intFrame.getOwner());
    this.setResizable(false);
    this.setModal(true);
    this.validate();
    this.setVisible(true);
  }

  /** Initializes the components of the dialog. */
  public void init() {
    ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    container = getContentPane();
    container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
    container.add(getLoadingPanel());
    container.add(getTabLoads());
    container.add(getPanelModify());
    container.add(getAnalysisPanel());
    container.add(getPanelButtons());

    // Habilita o botao modify se existir algum carregamento selecionado.
    if (loadings.getSelectedItem() != null) {
      btnModify.setEnabled(true);
    } else {
      btnModify.setEnabled(false);
    }
  }

  /**
   * Returns the loading panel.
   * 
   * @return elemAnalysisPanel
   */
  private JPanel getLoadingPanel() {

    Dimension dimLoadingPanel = new Dimension(w, 60);

    JPanel loadingPanel = new JPanel();
    loadingPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    loadingPanel
        .setBorder(BorderFactory.createTitledBorder(bundle2.getString("dlgLNChooseLoading")));
    this.setDimensionComponent(loadingPanel, dimLoadingPanel);

    Dimension dimComboBox = new Dimension(180, 25);
    loadings = new JComboBox<String>();
    this.setDimensionComponent(loadings, dimComboBox);

    for (int i = 0; i < loadingsID.size(); i++) {
      loadings.addItem(loadingsID.get(i));
    }

    if (loadingsID.size() != 0) {
      loadings.setSelectedIndex(0);
    }
    loadings.addActionListener(this);

    btnNewLoading = new JButton(bundle2.getString("new"));
    this.setDimensionComponent(btnNewLoading, dimButtons);
    btnNewLoading.addActionListener(this);

    loadingPanel.add(loadings);
    loadingPanel.add(btnNewLoading);

    return loadingPanel;
  }

  /**
   * Returns the analysis model panel.
   * 
   * @return elemAnalysisPanel
   */
  private JPanel getAnalysisPanel() {

    Dimension dimAnalysisPanel = new Dimension(w, 45);
    Dimension dimTxtf = new Dimension(w - 20, 20);

    JPanel elemAnalysisPanel = new JPanel();
    elemAnalysisPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    elemAnalysisPanel
        .setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgAnalysis_msg0")));
    this.setDimensionComponent(elemAnalysisPanel, dimAnalysisPanel);

    JLabel label = new JLabel(combinable.getAnalysisModelLabel());
    this.setDimensionComponent(label, dimTxtf);

    elemAnalysisPanel.add(label);

    return elemAnalysisPanel;
  }

  /**
   * Return the tab Restraints.
   * 
   * @return panelLoads
   */
  private JPanel getTabLoads() {
    JPanel panelLoads = new JPanel();
    panelLoads.setLayout(new BoxLayout(panelLoads, BoxLayout.X_AXIS));
    this.setDimensionComponent(panelLoads, new Dimension(w, 190));

    ImageIcon img = new ImageIcon(
        ClassLoader.getSystemResource("br/ufmg/dees/insane/images/NodalLoad.gif"));
    panelLoads.add(getImagePanel(img));

    tableLoads = new TwoPanelsTable(panelLoads, leftList, TwoPanelsTable.COMPONENT_JTEXTFIELD, 165);
    tableLoads.setHeader(bundle2.getString("loadDirection"), bundle2.getString("value"));
    tableLoads.setColors(Color.BLACK, Color.GREEN);
    tableLoads.enable();
    tableLoads.setEnabled(false);

    updateValues();

    return panelLoads;
  }

  /**
   * Returns a panel with a image.
   * 
   * @param img The ImageIcon
   * @return panelImage
   */
  private JPanel getImagePanel(ImageIcon img) {
    JPanel panelImage = new JPanel();
    this.setDimensionComponent(panelImage, dimPanelImg);
    panelImage.setBorder(BorderFactory.createLoweredBevelBorder());
    panelImage.setLayout(new GridLayout(1, 1, 2, 2));
    panelImage.add(new JLabel(img));

    return panelImage;
  }

  /**
   * Returns the panel buttons.
   * 
   * @return panelButtons
   */
  private JPanel getPanelModify() {
    btnAccept = new JButton(bundle2.getString("accept"));
    this.setDimensionComponent(btnAccept, dimButtons);
    btnAccept.addActionListener(this);
    btnAccept.setEnabled(false);

    btnModify = new JButton(bundle2.getString("modify"));
    this.setDimensionComponent(btnModify, dimButtons);
    btnModify.addActionListener(this);
    btnModify.setEnabled(false);

    JPanel panelButtons = new JPanel();
    this.setDimensionComponent(panelButtons, new Dimension(w, 35));
    panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 25, 3));

    panelButtons.add(btnAccept);
    panelButtons.add(btnModify);

    return panelButtons;
  }

  /**
   * Returns the panel buttons.
   * 
   * @return panelButtons
   */
  private JPanel getPanelButtons() {
    btnClose = new JButton(bundle.getString("btnClose"));
    this.setDimensionComponent(btnClose, dimButtons);
    btnClose.addActionListener(this);
    getRootPane().setDefaultButton(btnClose);

    JPanel panelButtons = new JPanel();
    this.setDimensionComponent(panelButtons, new Dimension(w, 35));
    panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 25, 3));

    panelButtons.add(btnClose);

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

    try {
      DoublePointValues values = combinable.getLoading((String) loadings.getSelectedItem())
          .getNodalLoads().get(vertexList.get(0).getId());

      for (int i = 0; i < leftList.size(); i++) {
        tableLoads.setComponentValue(i, values.getDoublePointValue(i));
      }

    } catch (NullPointerException e) {

      for (int i = 0; i < leftList.size(); i++) {
        tableLoads.setComponentValue(i, 0.0);
      }

    }
  }

  /** {@inheritDoc} */
  @SuppressWarnings({ "rawtypes", "unchecked" })
  public void actionPerformed(ActionEvent e) {

    if (e.getSource() == btnClose) {
      this.dispose();

    } else if (e.getSource() == btnNewLoading) {
      JComboBox[] a = new JComboBox[1];
      a[0] = loadings;
      Command cmd = new CreateNewLoadingCommand(intFrame, a);
      cmd.execute();
      if (loadings.getItemCount() != 0) {
        btnModify.setEnabled(true);
      }

    } else if (e.getSource() == btnModify) {
      tableLoads.setEnabled(true);
      loadings.setEnabled(false);
      btnModify.setEnabled(false);
      btnClose.setEnabled(false);
      btnAccept.setEnabled(true);
      btnNewLoading.setEnabled(false);

    } else if (e.getSource() == btnAccept) {
      try {
        for (int i = 0; i < vertexList.size(); i++) {
          DoublePointValues values = new DoublePointValues();
          for (int k = 0; k < leftList.size(); k++) {
            values.addPointValue((Double) tableLoads.getComponentValue(k));
            ((AttributesViewState) ((IView) this.intFrame.getView()).getViewState())
                .setLoadValue((Double) tableLoads.getComponentValue(k));
          }
          this.combinable.getLoading((String) loadings.getSelectedItem()).getNodalLoads()
              .put(vertexList.get(i).getId(), values);
        }

        tableLoads.setEnabled(false);
        loadings.setEnabled(true);
        btnModify.setEnabled(true);
        btnClose.setEnabled(true);
        btnAccept.setEnabled(false);
        btnNewLoading.setEnabled(true);

        ((IView) intFrame.getView()).getDrawingArea().recompose();
        ((IView) intFrame.getView()).getDrawingArea().display();
      } catch (NumberFormatException exc) {
        JOptionPane.showMessageDialog(this, bundle2.getString("dlgLEDWarning2"),
            bundle2.getString("errorMessage"), JOptionPane.ERROR_MESSAGE);
      }
    } else if (e.getSource() == loadings) {
      updateValues();

      // Habilita o botao modify se existir algum carregamento selecionado.
      if (loadings.getSelectedItem() != null) {
        btnModify.setEnabled(true);
      } else {
        btnModify.setEnabled(false);
      }
    }
    this.intFrame.getView().getDrawingArea().recompose();
  }

  /** {@inheritDoc} */
  public void stateChanged(ChangeEvent e) {
  }

}
