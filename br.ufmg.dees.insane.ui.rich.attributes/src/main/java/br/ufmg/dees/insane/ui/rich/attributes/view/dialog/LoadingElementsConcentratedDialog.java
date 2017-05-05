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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.ui.rich.attributes.InternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.attributes.view.AttributesViewState;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.CreateNewConcLoadCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.CreateNewLoadingCommand;
import br.ufmg.dees.insane.util.loads.DomainLoad;
import br.ufmg.dees.insane.util.loads.DomainPontualLoad;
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
 * This class represents a dialog to set concentrated load.
 * 
 * @author Cordeiro, Debora; Lopes, Leandro
 * @since 21 Oct 2009
 */
public class LoadingElementsConcentratedDialog extends JDialog implements ActionListener, ChangeListener {

  private static final long serialVersionUID = 1L;

  private JButton btnClose;
  private JButton btnNewLoading;
  private JButton btnNewConcLoad;
  private JButton btnModify;
  private JButton btnAccept;

  private JTextField fieldLenght;
  private JTextField fieldDistA;
  private TwoPanelsTable tableLoads;
  private InternalInterfaceAttributes intFrame;
  private int w;
  private Container container;
  private JComboBox<String> loadings;
  private JComboBox<String> concLoads;
  private ResourceBundle bundle;
  private ResourceBundle bundle2;
  private ArrayList<Edge> edgeList;
  private Combinable combinable;
  private ArrayList<String> leftList;
  private ArrayList<String> loadingsId;
  private ArrayList<String> concLoadId;
  private ArrayList<DomainLoad> concLoadsList;
  private Image ico;

  private static Dimension dimPanelImg = new Dimension(160, 190);
  private static Dimension dimButtons = new Dimension(100, 25);
  private NumberFormat numberFormat;

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterfaceAttributes
   * @param edgeList ArrayList of edges
   */
  public LoadingElementsConcentratedDialog(/* General */InternalInterfaceAttributes parent, ArrayList<Edge> edgeList) {
    this.intFrame = parent;
    this.edgeList = edgeList;
    this.combinable = intFrame.getCombinable();
    this.loadingsId = combinable.getLoadingsLabels();
    this.concLoadId = new ArrayList<String>();
    this.leftList = combinable.getAnalysisModelDofLabels().getPointValue();
    numberFormat = NumberFormat.getNumberInstance(Locale.UK);
    numberFormat.setMaximumFractionDigits(3);
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.UiRichPrep",
        intFrame.getOwner().getLocale());
    this.bundle2 = ResourceBundle.getBundle("br.ufmg.dees.insane.ui.rich.mesh.langpack.UiRichMeshJogl",
        intFrame.getOwner().getLocale());
    this.w = 520;
    init();
    this.setTitle(bundle2.getString("dlgLECTitle"));
    this.setDimensionComponent(this, new Dimension(w, 515));
    this.setLocationRelativeTo((InsaneInterface) intFrame.getOwner());
    this.setResizable(false);
    this.setModal(true);
    this.validate();
    this.setVisible(true);
  }

  /** Initializes the components of the dialog. */
  public void init() {

    fieldDistA = new JTextField();
    fieldDistA.setText("0.0");

    ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    container = getContentPane();
    container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
    container.add(getLoadingPanel());
    container.add(getConcLoadPanel());
    container.add(getDistancePanel());
    container.add(getTabLoads());
    container.add(getPanelModify());
    container.add(getAnalysisPanel());
    container.add(getPanelButtons());

    // Habilita o botao modify se existir algum carregamento selecionado.
    if (loadings.getSelectedItem() != null && concLoads.getSelectedItem() != null) {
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
    loadingPanel.setBorder(BorderFactory.createTitledBorder(bundle2.getString("dlgLECChooseLoading")));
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
   * Returns the conc load panel.
   * 
   * @return elemAnalysisPanel
   */
  private JPanel getConcLoadPanel() {

    Dimension dimLoadingPanel = new Dimension(w, 60);

    JPanel loadingPanel2 = new JPanel();
    loadingPanel2.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    loadingPanel2.setBorder(BorderFactory.createTitledBorder(bundle2.getString("dlgLECChooseConcLoad")));
    this.setDimensionComponent(loadingPanel2, dimLoadingPanel);

    Dimension dimComboBox = new Dimension(180, 25);
    concLoads = new JComboBox<String>();
    this.setDimensionComponent(concLoads, dimComboBox);

    updateConcLoads();
    concLoads.addActionListener(this);

    btnNewConcLoad = new JButton(bundle2.getString("new"));
    this.setDimensionComponent(btnNewConcLoad, dimButtons);
    btnNewConcLoad.addActionListener(this);
    btnNewConcLoad.setEnabled(false);
    if (loadings.getSelectedItem() != null) {
      btnNewConcLoad.setEnabled(true);
    }

    loadingPanel2.add(concLoads);
    loadingPanel2.add(btnNewConcLoad);

    return loadingPanel2;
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
    panelDistA.setBorder(BorderFactory.createTitledBorder(bundle2.getString("dist")));

    fieldDistA.setEditable(true);
    this.setDimensionComponent(fieldDistA, dimButtons);
    panelDistA.add(fieldDistA);

    if (edgeList.size() != 1) {
      fieldLenght.setText("");
      fieldDistA.setText("0.0");

    }

    fieldDistA.setEnabled(false);

    distancePanel.add(panelLength);
    distancePanel.add(panelDistA);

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

    ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ElementLoad.gif"));
    panelLoads.add(getImagePanel(img));

    tableLoads = new TwoPanelsTable(panelLoads, leftList, TwoPanelsTable.COMPONENT_JTEXTFIELD, 160);
    tableLoads.setHeader(bundle2.getString("loadDirection"), bundle2.getString("value"));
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
        btnNewConcLoad.setEnabled(true);
      }
    } else if (e.getSource() == btnNewConcLoad) {
      int verify = concLoads.getItemCount();
      Command cmd = new CreateNewConcLoadCommand(intFrame, this);
      cmd.execute();
      if (concLoads.getItemCount() != 0) {
        btnModify.setEnabled(true);
      }
      if (concLoads.getItemCount() != verify) {
        tableLoads.setEnabled(true);
        loadings.setEnabled(false);
        concLoads.setEnabled(false);
        btnModify.setEnabled(false);
        btnClose.setEnabled(false);
        btnAccept.setEnabled(true);
        btnNewLoading.setEnabled(false);
        btnNewConcLoad.setEnabled(false);
        fieldDistA.setEnabled(true);
      }
    } else if (e.getSource() == loadings) {
      updateConcLoadsId();
      updateConcLoads();

      // Habilita o botao modify se existir algum carregamento selecionado.
      if (loadings.getSelectedItem() != null && concLoads.getSelectedItem() != null) {
        btnModify.setEnabled(true);
      } else {
        btnModify.setEnabled(false);
      }
    } else if (e.getSource() == concLoads) {
      updateValues();
    } else if (e.getSource() == btnModify) {
      tableLoads.setEnabled(true);
      loadings.setEnabled(false);
      concLoads.setEnabled(false);
      btnModify.setEnabled(false);
      btnClose.setEnabled(false);
      btnAccept.setEnabled(true);
      btnNewLoading.setEnabled(false);
      btnNewConcLoad.setEnabled(false);
      fieldDistA.setEnabled(true);
    } else if (e.getSource() == btnAccept) {
      try {
        boolean control = false;
        for (int i = 0; i < edgeList.size(); i++) {
          NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
          numberFormat.setMaximumFractionDigits(3);
          String length = numberFormat.format(edgeList.get(i).getLength());

          if (Double.parseDouble(fieldDistA.getText()) > 0.0
              && Double.parseDouble(fieldDistA.getText()) < Double.parseDouble(length)) {
            control = true;
          } else {
            control = false;
            i = edgeList.size();
          }
        }

        if (control) {
          for (int i = 0; i < edgeList.size(); i++) {
            PointLoad pointLoad = new PointLoad();
            pointLoad.setCoord(Double.parseDouble(fieldDistA.getText()), 0.0, 0.0);
            DoublePointValues values = new DoublePointValues();

            for (int j = 0; j < leftList.size(); j++) {
              values.addPointValue((Double) tableLoads.getComponentValue(j));
              ((AttributesViewState) ((IView) this.intFrame.getView()).getViewState())
                  .setLoadValue((Double) tableLoads.getComponentValue(j));
            }

            pointLoad.setLoad(values);
            ArrayList<PointLoad> list = new ArrayList<PointLoad>();
            list.add(pointLoad);

            DomainPontualLoad pl = new DomainPontualLoad((String) concLoads.getSelectedItem());
            pl.setList(list);

            try {
              this.combinable.getLoading((String) loadings.getSelectedItem())
                  .getDomainLoad(edgeList.get(i).getId(), (String) concLoads.getSelectedItem()).setList(list);
            } catch (NullPointerException n) {
              try {
                this.combinable.getLoading((String) loadings.getSelectedItem()).getElementLoads()
                    .get(edgeList.get(i).getId()).add(pl);
              } catch (Exception f) {
                ArrayList<DomainLoad> loads = new ArrayList<DomainLoad>();
                loads.add(pl);
                this.combinable.getLoading((String) loadings.getSelectedItem()).getElementLoads()
                    .put(edgeList.get(i).getId(), loads);
              }
            }
          }

          tableLoads.setEnabled(false);
          loadings.setEnabled(true);
          concLoads.setEnabled(true);
          btnModify.setEnabled(true);
          btnClose.setEnabled(true);
          btnAccept.setEnabled(false);
          btnNewLoading.setEnabled(true);
          btnNewConcLoad.setEnabled(true);
          fieldDistA.setEnabled(false);

          ((IView) intFrame.getView()).getDrawingArea().recompose();
          ((IView) intFrame.getView()).getDrawingArea().display();
        } else {
          fieldDistA.setText("0.0");
          JOptionPane.showMessageDialog(this, bundle2.getString("dlgLECWarning"), bundle2.getString("errorMessage"),
              JOptionPane.ERROR_MESSAGE);
        }
      } catch (NumberFormatException exc) {
        JOptionPane.showMessageDialog(this, bundle2.getString("dlgLEDWarning2"), bundle2.getString("errorMessage"),
            JOptionPane.ERROR_MESSAGE);
      }
    }
  }

  /**
   * Updates the table's values.
   */
  public void updateValues() {
    try {
      Loading l = combinable.getLoading((String) (loadings.getSelectedItem()));
      DoublePointValues valuesA = new DoublePointValues();

      for (int i = 0; i < l.getElementLoads().get(edgeList.get(0).getId()).size(); i++) {
        if (l.getElementLoads().get(edgeList.get(0).getId()).get(i).getId()
            .equals((String) concLoads.getSelectedItem())) {
          valuesA = l.getElementLoads().get(edgeList.get(0).getId()).get(i).getList().get(0).getLoads();
          if (fieldDistA != null) {
            fieldDistA.setText(
                "" + l.getElementLoads().get(edgeList.get(0).getId()).get(i).getList().get(0).getCoord().getX());
          }
          i = l.getElementLoads().get(edgeList.get(0).getId()).size();
        }
      }

      for (int i = 0; i < leftList.size(); i++) {
        tableLoads.setComponentValue(i, valuesA.getDoublePointValue(i));
      }
    } catch (Exception e) {

      for (int i = 0; i < leftList.size(); i++) {
        tableLoads.setComponentValue(i, 0.0);
        fieldDistA.setText("0.0");

      }
    }
  }

  /**
   * Updates the concentrated loads ids.
   */
  public void updateConcLoadsId() {
    try {
      concLoadId = new ArrayList<String>();
      Loading l = combinable.getLoading((String) (loadings.getSelectedItem()));
      ArrayList<DomainLoad> values = l.getElementLoads().get(edgeList.get(0).getId());

      for (int i = 0; i < values.size(); i++) {
        if (values.get(i) instanceof DomainPontualLoad) {
          concLoadId.add(values.get(i).getId());
        }
      }
    } catch (NullPointerException e) {
      // TODO: handle exception
    }

  }

  /**
   * Updates the concentrated loads.
   */
  public void updateConcLoads() {
    try {
      concLoadsList = new ArrayList<DomainLoad>();

      if (loadings.getSelectedItem() != null) {
        if (edgeList.size() == 1) {
          concLoadsList = this.combinable.getLoading((String) loadings.getSelectedItem()).getElementLoads()
              .get(edgeList.get(0).getId());
        }
      }
      concLoads.removeAllItems();
      concLoads.repaint();

      for (int i = 0; i < concLoadsList.size(); i++) {
        if (concLoadsList.get(i) instanceof DomainPontualLoad) {
          concLoads.addItem(concLoadsList.get(i).getId());
        }
      }

      if (concLoads.getItemCount() != 0) {
        concLoads.setSelectedIndex(0);
      }

    } catch (NullPointerException e) {

      concLoads.removeAllItems();
      concLoads.repaint();

    }

  }

  /**
   * Returns the loadings.
   * @return the loadings
   */
  public JComboBox<String> getLoadings() {
    return loadings;
  }

  /**
   * Sets the loadings.
   * @param loadings the loadings to set
   */
  public void setLoadings(JComboBox<String> loadings) {
    this.loadings = loadings;
  }

  /**
   * Returns the concLoads.
   * @return the concLoads
   */
  public JComboBox<String> getConcLoads() {
    return concLoads;
  }

  /**
   * Sets the concLoads.
   * @param concLoads the concLoads to set
   */
  public void setConcLoads(JComboBox<String> concLoads) {
    this.concLoads = concLoads;
  }

  /**
   * Returns the concLoadId.
   * @return the concLoadId
   */
  public ArrayList<String> getConcLoadId() {
    return concLoadId;
  }

  /**
   * Sets the concLoadId.
   * @param concLoadId the concLoadID to set
   */
  public void setConcLoadId(ArrayList<String> concLoadId) {
    this.concLoadId = concLoadId;
  }

  @Override
  public void stateChanged(ChangeEvent e) {
  }

  /**
   * Returns the allConcLoadId.
   * @return the allConcLoadId
   */
  public ArrayList<String> getAllConcLoadId() {
    ArrayList<String> allConcLoadId = new ArrayList<String>();
    Loading l = combinable.getLoading((String) (loadings.getSelectedItem()));

    ArrayList<String> keys = new ArrayList<String>();
    keys.addAll(l.getElementLoads().keySet());

    for (int i = 0; i < keys.size(); i++) {
      ArrayList<DomainLoad> values = l.getElementLoads().get(keys.get(i));
      for (int j = 0; j < values.size(); j++) {
        if (values.get(j) instanceof DomainPontualLoad && !allConcLoadId.contains(values.get(j).getId())) {
          allConcLoadId.add(values.get(j).getId());
        }
      }
    }

    return allConcLoadId;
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
