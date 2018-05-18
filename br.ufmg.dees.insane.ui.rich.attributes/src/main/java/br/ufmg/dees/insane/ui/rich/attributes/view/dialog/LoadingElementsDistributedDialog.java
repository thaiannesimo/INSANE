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
import br.ufmg.dees.insane.commons.view.ThreePanelsTableLrr;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.ui.rich.attributes.InternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.attributes.view.AttributesViewState;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.CreateNewLineLoadCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.CreateNewLoadingCommand;
import br.ufmg.dees.insane.util.loads.DomainLineLoad;
import br.ufmg.dees.insane.util.loads.DomainLoad;
import br.ufmg.dees.insane.util.loads.Loading;
import br.ufmg.dees.insane.util.loads.PointLoad;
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
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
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
import javax.swing.JTextField;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/**
 * This class represents a dialog to set nodal load.
 * 
 * @author Cordeiro, Debora; Lopes, Leandro
 * @since 21 Oct 2009
 */
public class LoadingElementsDistributedDialog extends JDialog implements ActionListener, ChangeListener {

  private static final long serialVersionUID = 1L;

  private JButton btnClose;
  private JButton btnNewLoading;
  private JButton btnNewLineLoad;
  private JButton btnModify;
  private JButton btnAccept;

  private JTextField fieldLenght;
  private JTextField fieldDistA;
  private JTextField fieldDistB;
  private ThreePanelsTableLrr tableLoads;

  private/* General */InternalInterfaceAttributes intFrame;
  private int w;
  private Container container;
  private JComboBox<String> loadings;
  private JComboBox<String> lineLoads;

  private ResourceBundle bundle;
  private ResourceBundle bundle2;
  private ArrayList<Edge> edgeList;
  private Combinable combinable;
  private ArrayList<String> leftList;
  private ArrayList<String> loadingsId;
  private ArrayList<DomainLoad> lineLoadsList;
  private ArrayList<String> lineLoadsId;
  private Image ico;
  
  private NumberFormat numberFormat = new DecimalFormat("0.######");
  private static Dimension dimPanelImg = new Dimension(160, 190);
  private static Dimension dimButtons = new Dimension(100, 25);

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterfaceAttributes
   * @param edgeList ArrayList of edges
   */
  public LoadingElementsDistributedDialog(InternalInterfaceAttributes parent, ArrayList<Edge> edgeList) {
    
    DecimalFormatSymbols otherSymbols = new DecimalFormatSymbols(Locale.getDefault());
    otherSymbols.setDecimalSeparator('.');
//    otherSymbols.setGroupingSeparator('.'); 
    numberFormat = new DecimalFormat("0.######", otherSymbols);
    
    this.intFrame = parent;
    this.edgeList = edgeList;
    this.combinable = intFrame.getCombinable();
    this.loadingsId = combinable.getLoadingsLabels();
    this.leftList = combinable.getAnalysisModelDofLabels().getPointValue();
    this.lineLoadsList = new ArrayList<DomainLoad>();
    this.lineLoadsId = new ArrayList<String>();
//    numberFormat = new DecimalFormat("0.######");
//    numberFormat = NumberFormat.getNumberInstance(Locale.UK);
//    numberFormat.setMaximumFractionDigits(3);
    
    this.bundle = ResourceBundle.getBundle("UiRichPrep",
        intFrame.getOwner().getLocale());
    this.bundle2 = ResourceBundle.getBundle("UiRichMeshJogl",
        intFrame.getOwner().getLocale());
    this.w = 520;
    init();
    this.setTitle(bundle2.getString("dlgLEDTitle"));
    this.setDimensionComponent(this, new Dimension(w, 510));
    this.setLocationRelativeTo((InsaneInterface) intFrame.getOwner());
    this.setResizable(false);
    this.setModal(true);
    this.validate();
    this.setVisible(true);
  }

  /** Initializes the components of the dialog. */
  public void init() {
    fieldDistA = new JTextField();
    fieldDistA.setText("0");
//    NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
//    numberFormat.setMaximumFractionDigits(3);

    String length = numberFormat.format(edgeList.get(0).getLength());
    fieldDistB = new JTextField();
    fieldDistB.setText("" + length);

    ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    container = getContentPane();
    container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
    container.add(getLoadingPanel());
    container.add(getLineLoadPanel());
    container.add(getDistancePanel());
    container.add(getTabLoads());
    container.add(getPanelModify());
    container.add(getAnalysisPanel());
    container.add(getPanelButtons());

    // Habilita o botao modify se existir algum carregamento selecionado.
    if (loadings.getSelectedItem() != null && lineLoads.getSelectedItem() != null) {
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
    loadingPanel.setBorder(BorderFactory.createTitledBorder(bundle2.getString("dlgLEDChooseLoading")));
    this.setDimensionComponent(loadingPanel, dimLoadingPanel);

    Dimension dimComboBox = new Dimension(180, 25);
    loadings = new JComboBox<String>();
    this.setDimensionComponent(loadings, dimComboBox);

    for (int i = 0; i < loadingsId.size(); i++) {
      loadings.addItem(loadingsId.get(i));
    }

    if (loadingsId.size() != 0) {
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
   * Returns the loading panel.
   * 
   * @return elemAnalysisPanel
   */
  private JPanel getLineLoadPanel() {

    Dimension dimLoadingPanel = new Dimension(w, 60);

    JPanel loadingPanel = new JPanel();
    loadingPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    loadingPanel.setBorder(BorderFactory.createTitledBorder(bundle2.getString("dlgLEDChooseLineLoad")));
    this.setDimensionComponent(loadingPanel, dimLoadingPanel);

    Dimension dimComboBox = new Dimension(180, 25);
    lineLoads = new JComboBox<String>();
    this.setDimensionComponent(lineLoads, dimComboBox);

    this.updateLineLoads();
    lineLoads.addActionListener(this);

    btnNewLineLoad = new JButton(bundle2.getString("new"));
    this.setDimensionComponent(btnNewLineLoad, dimButtons);
    btnNewLineLoad.addActionListener(this);
    btnNewLineLoad.setEnabled(false);
    if (loadings.getSelectedItem() != null) {
      btnNewLineLoad.setEnabled(true);
    }

    loadingPanel.add(lineLoads);
    loadingPanel.add(btnNewLineLoad);

    return loadingPanel;
  }

  /**
   * Returns the distance panel.
   * 
   * @return distancePanel
   */
  private JPanel getDistancePanel() {

    Dimension dimDistancePanel = new Dimension(w, 60);

    JPanel distancePanel = new JPanel();
    distancePanel.setLayout(new BoxLayout(distancePanel, BoxLayout.X_AXIS));
    this.setDimensionComponent(distancePanel, dimDistancePanel);

//    NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
//    numberFormat.setMaximumFractionDigits(3);

    JPanel panelLength = new JPanel();
    panelLength.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    panelLength.setBorder(BorderFactory.createTitledBorder(bundle2.getString("length")));
    String length = numberFormat.format(edgeList.get(0).getLength());
    fieldLenght = new JTextField();
    fieldLenght.setText("" + length);

    fieldLenght.setEditable(false);
    this.setDimensionComponent(fieldLenght, dimButtons);
    panelLength.add(fieldLenght);

    JPanel panelDistA = new JPanel();
    panelDistA.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    panelDistA.setBorder(BorderFactory.createTitledBorder(bundle2.getString("distA")));

    fieldDistA.setEditable(true);
    this.setDimensionComponent(fieldDistA, dimButtons);
    panelDistA.add(fieldDistA);

    JPanel panelDistB = new JPanel();
    panelDistB.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    panelDistB.setBorder(BorderFactory.createTitledBorder(bundle2.getString("distB")));
    fieldDistB.setEditable(true);
    this.setDimensionComponent(fieldDistB, dimButtons);
    panelDistB.add(fieldDistB);
    fieldDistB.setEnabled(false);

    if (edgeList.size() > 1) {
      fieldLenght.setText("");
      fieldDistA.setText("");
      fieldDistA.setEditable(false);
      fieldDistB.setText("");
      fieldDistB.setEditable(false);
    }

    fieldDistA.setEnabled(false);
    fieldDistB.setEnabled(false);

    distancePanel.add(panelLength);
    distancePanel.add(panelDistA);
    distancePanel.add(panelDistB);

    return distancePanel;
  }

  /**
   * Returns the analysis model panel.
   * 
   * @return elemAnalysisPanel
   */
  private JPanel getAnalysisPanel() {

    Dimension dimAnalysisPanel = new Dimension(w, 45);

    JPanel elemAnalysisPanel = new JPanel();
    elemAnalysisPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    elemAnalysisPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgAnalysis_msg0")));
    this.setDimensionComponent(elemAnalysisPanel, dimAnalysisPanel);

    JLabel label = new JLabel(combinable.getAnalysisModelLabel());
    Dimension dimTxtf = new Dimension(w - 20, 20);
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
        ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ElementDistributedLoad.gif"));
    panelLoads.add(getImagePanel(img));

    tableLoads = new ThreePanelsTableLrr(panelLoads, leftList, ThreePanelsTableLrr.COMPONENT_JTEXTFIELD, 108);
    tableLoads.setHeader(bundle2.getString("loadDirection"), bundle2.getString("valueA"), bundle2.getString("valueB"));
    tableLoads.setColors(Color.BLACK, Color.GREEN);
    tableLoads.enable();
    tableLoads.setEnabled(false);
    updateValues();

    return panelLoads;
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
  private JPanel getPanelButtons() {

    btnClose = new JButton(bundle2.getString("close"));
    this.setDimensionComponent(btnClose, dimButtons);
    btnClose.addActionListener(this);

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
   * Updates the line loads.
   */
  private void updateLineLoads() {

    try {

      if (loadings.getSelectedItem() != null) {
        if (edgeList.size() == 1) {
          lineLoadsList = this.combinable.getLoading((String) loadings.getSelectedItem()).getElementLoads()
              .get(edgeList.get(0).getId());
        }

      }

      lineLoads.removeAllItems();
      lineLoads.repaint();

      for (int i = 0; i < lineLoadsList.size(); i++) {
        if (lineLoadsList.get(i) instanceof DomainLineLoad) {
          lineLoads.addItem(lineLoadsList.get(i).getId());
        }
      }

      if (lineLoads.getItemCount() != 0) {
        lineLoads.setSelectedIndex(0);
      }

    } catch (NullPointerException e) {

      lineLoads.removeAllItems();
      lineLoads.repaint();

    }

  }

  /**
   * Updates the line loads IDs.
   */
  public void updateLineLoadsId() {
    try {
      lineLoadsId = new ArrayList<String>();
      Loading l = combinable.getLoading((String) (loadings.getSelectedItem()));
      ArrayList<DomainLoad> values = l.getElementLoads().get(edgeList.get(0).getId());

      for (int i = 0; i < values.size(); i++) {
        if (values.get(i) instanceof DomainLineLoad) {
          lineLoadsId.add(values.get(i).getId());
        }
      }
    } catch (NullPointerException e) {
      // TODO: handle exception
    }

  }

  /**
   * Updates the table's values.
   */
  private void updateValues() {
    try {
      Loading l = combinable.getLoading((String) (loadings.getSelectedItem()));
      DoublePointValues valuesA = new DoublePointValues();
      DoublePointValues valuesB = new DoublePointValues();

      for (int i = 0; i < l.getElementLoads().get(edgeList.get(0).getId()).size(); i++) {
        if (l.getElementLoads().get(edgeList.get(0).getId()).get(i).getId()
            .equals((String) lineLoads.getSelectedItem())) {
          valuesA = l.getElementLoads().get(edgeList.get(0).getId()).get(i).getList().get(0).getLoads();
          valuesB = l.getElementLoads().get(edgeList.get(0).getId()).get(i).getList().get(1).getLoads();

          if (fieldDistA != null) {
            fieldDistA.setText(
                "" + l.getElementLoads().get(edgeList.get(0).getId()).get(i).getList().get(0).getCoord().getX());
            if (edgeList.get(0).getLength() == l.getElementLoads().get(edgeList.get(0).getId()).get(i).getList().get(1)
                .getCoord().getX()) {
//              NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
//              numberFormat.setMaximumFractionDigits(3);
              String length = numberFormat.format(edgeList.get(0).getLength());
              fieldDistB.setText("" + length);
            } else {
              fieldDistB.setText(
                  "" + l.getElementLoads().get(edgeList.get(0).getId()).get(i).getList().get(1).getCoord().getX());
            }
          }

          i = l.getElementLoads().get(edgeList.get(0).getId()).size();

        }
      }

      for (int i = 0; i < leftList.size(); i++) {

        tableLoads.setComponentValue(i, 1, valuesA.getDoublePointValue(i));
        tableLoads.setComponentValue(i, 2, valuesB.getDoublePointValue(i));

      }
    } catch (Exception e) {

      for (int i = 0; i < leftList.size(); i++) {
        tableLoads.setComponentValue(i, 1, 0.0);
        tableLoads.setComponentValue(i, 2, 0.0);
      }
    }
  }

  @Override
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
        btnNewLineLoad.setEnabled(true);
      }
    } else if (e.getSource() == btnNewLineLoad) {
      int verify = lineLoads.getItemCount();
      Command cmd = new CreateNewLineLoadCommand(intFrame, this);
      cmd.execute();
      if (lineLoads.getItemCount() != 0) {
        btnModify.setEnabled(true);
      }
      if (lineLoads.getItemCount() != verify) {
        tableLoads.setEnabled(true);
        loadings.setEnabled(false);
        lineLoads.setEnabled(false);
        btnModify.setEnabled(false);
        btnClose.setEnabled(false);
        btnAccept.setEnabled(true);
        btnNewLoading.setEnabled(false);
        btnNewLineLoad.setEnabled(false);
        if (edgeList.size() > 1) {
          fieldDistA.setEnabled(false);
          fieldDistB.setEnabled(false);
        } else {
          fieldDistA.setEnabled(true);
          fieldDistB.setEnabled(true);
        }
      }
    } else if (e.getSource() == loadings) {
      this.updateLineLoadsId();
      this.updateLineLoads();

      // Habilita o botao modify se existir algum carregamento selecionado.
      if (loadings.getSelectedItem() != null && lineLoads.getSelectedItem() != null) {
        btnModify.setEnabled(true);
      } else {
        btnModify.setEnabled(false);
      }
    } else if (e.getSource() == lineLoads) {
      this.updateValues();
    } else if (e.getSource() == btnModify) {
      tableLoads.setEnabled(true);
      loadings.setEnabled(false);
      lineLoads.setEnabled(false);
      btnModify.setEnabled(false);
      btnClose.setEnabled(false);
      btnAccept.setEnabled(true);
      btnNewLoading.setEnabled(false);
      btnNewLineLoad.setEnabled(false);
      if (edgeList.size() > 1) {
        fieldDistA.setEnabled(false);
        fieldDistB.setEnabled(false);
      } else {
        fieldDistA.setEnabled(true);
        fieldDistB.setEnabled(true);
      }
    } else if (e.getSource() == btnAccept) {
      try {
        if (edgeList.size() > 1) {
          for (int i = 0; i < edgeList.size(); i++) {

            DoublePointValues valuesA = new DoublePointValues();
            DoublePointValues valuesB = new DoublePointValues();
            for (int k = 0; k < leftList.size(); k++) {
              valuesA.addPointValue((Double) tableLoads.getComponentValue(k, 1));
              valuesB.addPointValue((Double) tableLoads.getComponentValue(k, 2));
              ((AttributesViewState) ((IView) this.intFrame.getView()).getViewState())
                  .setLoadValue((Double) tableLoads.getComponentValue(k, 1));
              ((AttributesViewState) ((IView) this.intFrame.getView()).getViewState())
                  .setLoadValue((Double) tableLoads.getComponentValue(k, 2));
            }

            ArrayList<PointLoad> pl = new ArrayList<PointLoad>();
            
            // Point Load A
            PointLoad plA = new PointLoad();
            plA.setLoad(valuesA);
            plA.setCoord(0.0, 0.0, 0.0);
            pl.add(plA);

            // Point Load B
            PointLoad plB = new PointLoad();
            plB.setLoad(valuesB);
            plB.setCoord(edgeList.get(i).getLength(), 0.0, 0.0);
            pl.add(plB);

            // Creating the line load
            DomainLineLoad load = new DomainLineLoad((String) lineLoads.getSelectedItem());
            load.setList(pl);
            load.setId((String) lineLoads.getSelectedItem());

            try {
              this.combinable.getLoading((String) loadings.getSelectedItem())
                  .getDomainLoad(edgeList.get(i).getId(), (String) lineLoads.getSelectedItem()).setList(pl);
            } catch (NullPointerException n) {
              try {
                this.combinable.getLoading((String) loadings.getSelectedItem()).getElementLoads()
                    .get(edgeList.get(i).getId()).add(load);
              } catch (Exception f) {
                ArrayList<DomainLoad> loads = new ArrayList<DomainLoad>();
                loads.add(load);
                this.combinable.getLoading((String) loadings.getSelectedItem()).getElementLoads()
                    .put(edgeList.get(i).getId(), loads);
              }
            }
          }

          tableLoads.setEnabled(false);
          loadings.setEnabled(true);
          lineLoads.setEnabled(true);
          btnModify.setEnabled(true);
          btnClose.setEnabled(true);
          btnAccept.setEnabled(false);
          btnNewLoading.setEnabled(true);
          btnNewLineLoad.setEnabled(true);
          fieldDistA.setEnabled(false);
          fieldDistB.setEnabled(false);

          ((IView) intFrame.getView()).getDrawingArea().recompose();
          ((IView) intFrame.getView()).getDrawingArea().display();
        } else {
          boolean control = false;

//          NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
//          numberFormat.setMaximumFractionDigits(3);
          String length = numberFormat.format(edgeList.get(0).getLength());

          if (Double.parseDouble(fieldDistA.getText()) >= 0
              && Double.parseDouble(fieldDistB.getText()) <= Double.parseDouble(length)
              && Double.parseDouble(fieldDistA.getText()) < Double.parseDouble(fieldDistB.getText())) {
            control = true;
          } else {
            control = false;
          }

          if (control) {

            DoublePointValues valuesA = new DoublePointValues();
            DoublePointValues valuesB = new DoublePointValues();
            for (int k = 0; k < leftList.size(); k++) {
              valuesA.addPointValue((Double) tableLoads.getComponentValue(k, 1));
              valuesB.addPointValue((Double) tableLoads.getComponentValue(k, 2));
              ((AttributesViewState) ((IView) this.intFrame.getView()).getViewState())
                  .setLoadValue((Double) tableLoads.getComponentValue(k, 1));
              ((AttributesViewState) ((IView) this.intFrame.getView()).getViewState())
                  .setLoadValue((Double) tableLoads.getComponentValue(k, 2));
            }

            ArrayList<PointLoad> pl = new ArrayList<PointLoad>();
            
            // Point Load A
            PointLoad plA = new PointLoad();
            plA.setLoad(valuesA);
            plA.setCoord(Double.parseDouble(fieldDistA.getText()), 0.0, 0.0);
            pl.add(plA);

            // Point Load B
            PointLoad plB = new PointLoad();
            plB.setLoad(valuesB);
            if (Double.parseDouble(fieldDistB.getText()) == Double.parseDouble(length)) {
              plB.setCoord(edgeList.get(0).getLength(), 0.0, 0.0);
            } else {
              plB.setCoord(Double.parseDouble(fieldDistB.getText()), 0.0, 0.0);
            }
            pl.add(plB);

            // Creating the line load
            DomainLineLoad load = new DomainLineLoad((String) lineLoads.getSelectedItem());
            load.setList(pl);
            load.setId((String) lineLoads.getSelectedItem());

            try {
              this.combinable.getLoading((String) loadings.getSelectedItem())
                  .getDomainLoad(edgeList.get(0).getId(), (String) lineLoads.getSelectedItem()).setList(pl);
            } catch (NullPointerException n) {
              try {
                this.combinable.getLoading((String) loadings.getSelectedItem()).getElementLoads()
                    .get(edgeList.get(0).getId()).add(load);
              } catch (Exception f) {
                ArrayList<DomainLoad> loads = new ArrayList<DomainLoad>();
                loads.add(load);
                this.combinable.getLoading((String) loadings.getSelectedItem()).getElementLoads()
                    .put(edgeList.get(0).getId(), loads);
              }
            }

            tableLoads.setEnabled(false);
            loadings.setEnabled(true);
            lineLoads.setEnabled(true);
            btnModify.setEnabled(true);
            btnClose.setEnabled(true);
            btnAccept.setEnabled(false);
            btnNewLoading.setEnabled(true);
            btnNewLineLoad.setEnabled(true);
            fieldDistA.setEnabled(false);
            fieldDistB.setEnabled(false);

            ((IView) intFrame.getView()).getDrawingArea().recompose();
            ((IView) intFrame.getView()).getDrawingArea().display();
          } else {
            fieldDistA.setText("0.0");
            fieldDistB.setText("" + length);

            JOptionPane.showMessageDialog(this, bundle2.getString("dlgLEDWarning"), bundle2.getString("errorMessage"),
                JOptionPane.ERROR_MESSAGE);
          }
        }
      } catch (NumberFormatException exc) {
        JOptionPane.showMessageDialog(this, bundle2.getString("dlgLEDWarning2"), bundle2.getString("errorMessage"),
            JOptionPane.ERROR_MESSAGE);
      }
    }
  }

  /**
   * Returns the lineLoads.
   * @return the lineLoads
   */
  public JComboBox<String> getLineLoads() {
    return lineLoads;
  }

  /**
   * Sets the lineLoads.
   * @param lineLoads the lineLoads to set
   */
  public void setLineLoads(JComboBox<String> lineLoads) {
    this.lineLoads = lineLoads;
  }

  /**
   * Returns the lineLoadsId.
   * @return the lineLoadsId
   */
  public ArrayList<String> getLineLoadsId() {
    return lineLoadsId;
  }

  /**
   * Sets the lineLoadsId.
   * @param lineLoadsId the lineLoadsID to set
   */
  public void setLineLoadsId(ArrayList<String> lineLoadsId) {
    this.lineLoadsId = lineLoadsId;
  }

  @Override
  public void stateChanged(ChangeEvent e) {
    // TODO Auto-generated method stub

  }

  /**
   * Returns the allLineLoadsId.
   * @return the allLineLoadsId
   */
  public ArrayList<String> getAllLineLoadsId() {
    ArrayList<String> allLineLoadsId = new ArrayList<String>();
    Loading l = combinable.getLoading((String) (loadings.getSelectedItem()));

    ArrayList<String> keys = new ArrayList<String>();
    keys.addAll(l.getElementLoads().keySet());

    for (int i = 0; i < keys.size(); i++) {
      ArrayList<DomainLoad> values = l.getElementLoads().get(keys.get(i));
      for (int j = 0; j < values.size(); j++) {
        if (values.get(j) instanceof DomainLineLoad && !allLineLoadsId.contains(values.get(j).getId())) {
          allLineLoadsId.add(values.get(j).getId());
        }
      }
    }

    return allLineLoadsId;
  }

  /**
   * Returns the allLoadId.
   * @return the allLoadId
   */
  public ArrayList<String> getAllLoadId() {
    ArrayList<String> allLoadId = new ArrayList<String>();
    Loading l = combinable.getLoading((String) (loadings.getSelectedItem()));

    ArrayList<String> keys = new ArrayList<String>();
    keys.addAll(l.getElementLoads().keySet());

    for (int i = 0; i < keys.size(); i++) {
      ArrayList<DomainLoad> values = l.getElementLoads().get(keys.get(i));
      for (int j = 0; j < values.size(); j++) {
        allLoadId.add(values.get(j).getId());
      }
    }

    return allLoadId;
  }

}