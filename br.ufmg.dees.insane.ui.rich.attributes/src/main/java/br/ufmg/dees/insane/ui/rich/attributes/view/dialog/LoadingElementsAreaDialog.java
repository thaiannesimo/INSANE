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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.ui.rich.attributes.InternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.attributes.view.AttributesViewState;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.CreateNewAreaLoadCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.CreateNewLoadingCommand;
import br.ufmg.dees.insane.util.loads.DomainAreaLoad;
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
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/**
 * This class represents a dialog to set area load.
 * 
 * @author Cordeiro, Debora; Lopes, Leandro
 * @since 21 Oct 2009
 */
public class LoadingElementsAreaDialog extends JDialog implements ActionListener, ChangeListener {

  private static final long serialVersionUID = 1L;

  private JButton btnClose;
  private JButton btnNewLoading;
  private JButton btnNewAreaLoad;
  private JButton btnModify;
  private JButton btnAccept;

  private TwoPanelsTable tableLoads;
  private InternalInterfaceAttributes intFrame;
  private int w;
  private Container container;
  private JComboBox<String> loadings;
  private JComboBox<String> areaLoads;
  private ResourceBundle bundle;
  private ResourceBundle bundle2;
  private ArrayList<Face> faceList;
  private Combinable combinable;
  private ArrayList<String> leftList;
  private ArrayList<String> loadingsId;
  private ArrayList<String> areaLoadId;
  private ArrayList<DomainLoad> areaLoadsList;
  private Image ico;

  private static Dimension dimPanelImg = new Dimension(160, 190);
  private static Dimension dimButtons = new Dimension(100, 25);
  private NumberFormat numberFormat;

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterfaceAttributes
   * @param faceList ArrayList of faces
   */
  public LoadingElementsAreaDialog(/* General */InternalInterfaceAttributes parent, ArrayList<Face> faceList) {
    this.intFrame = parent;
    this.faceList = faceList;
    this.combinable = intFrame.getCombinable();
    this.loadingsId = combinable.getLoadingsLabels();
    this.areaLoadId = new ArrayList<String>();
    this.leftList = combinable.getAnalysisModelDofLabels().getPointValue();
    numberFormat = NumberFormat.getNumberInstance(Locale.UK);
    numberFormat.setMaximumFractionDigits(3);
    this.bundle = ResourceBundle.getBundle("UiRichPrep",
        intFrame.getOwner().getLocale());
    this.bundle2 = ResourceBundle.getBundle("UiRichMeshJogl",
        intFrame.getOwner().getLocale());
    this.w = 520;
    init();
    this.setTitle(bundle2.getString("dlgLEATitle"));
    this.setDimensionComponent(this, new Dimension(w, 455));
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
    container.add(getAreaLoadPanel());
    container.add(getTabLoads());
    container.add(getPanelModify());
    container.add(getAnalysisPanel());
    container.add(getPanelButtons());

    // Habilita o botao modify se existir algum carregamento selecionado.
    if (loadings.getSelectedItem() != null && areaLoads.getSelectedItem() != null) {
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
    loadingPanel.setBorder(BorderFactory.createTitledBorder(bundle2.getString("dlgLEAChooseLoading")));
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
  
  protected void setLoadsForFacesNodes(DoublePointValues values, ArrayList<Face> faceList2, ArrayList<PointLoad> list, int i) {
	    for (int j = 0; j < faceList.get(i).getLoopList().get(0).getHalfEdgeList().size(); j++) {
	      PointLoad pointLoad = new PointLoad();
	      pointLoad.setLoad(values);
	      pointLoad.setCoord(faceList.get(i).getLoopList().get(0).getHalfEdgeList().get(j).getVertex().getCoords());
	      list.add(pointLoad);
	    }
	  }

  /**
   * Returns the area load panel.
   * 
   * @return elemAnalysisPanel
   */
  private JPanel getAreaLoadPanel() {

    Dimension dimLoadingPanel = new Dimension(w, 60);

    JPanel loadingPanel2 = new JPanel();
    loadingPanel2.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    loadingPanel2.setBorder(BorderFactory.createTitledBorder(bundle2.getString("dlgLEAChooseAreaLoad")));
    this.setDimensionComponent(loadingPanel2, dimLoadingPanel);

    Dimension dimComboBox = new Dimension(180, 25);
    areaLoads = new JComboBox<String>();
    this.setDimensionComponent(areaLoads, dimComboBox);

    updateAreaLoads();
    areaLoads.addActionListener(this);

    btnNewAreaLoad = new JButton(bundle2.getString("new"));
    this.setDimensionComponent(btnNewAreaLoad, dimButtons);
    btnNewAreaLoad.addActionListener(this);
    btnNewAreaLoad.setEnabled(false);
    if (loadings.getSelectedItem() != null) {
      btnNewAreaLoad.setEnabled(true);
    }

    loadingPanel2.add(areaLoads);
    loadingPanel2.add(btnNewAreaLoad);

    return loadingPanel2;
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
   * Return the tab Loads.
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
        btnNewAreaLoad.setEnabled(true);
      }
    } else if (e.getSource() == btnNewAreaLoad) {
      int verify = areaLoads.getItemCount();
      Command cmd = new CreateNewAreaLoadCommand(intFrame, this);
      cmd.execute();
      if (areaLoads.getItemCount() != 0) {
        btnModify.setEnabled(true);
      }
      if (areaLoads.getItemCount() != verify) {
        tableLoads.setEnabled(true);
        loadings.setEnabled(false);
        areaLoads.setEnabled(false);
        btnModify.setEnabled(false);
        btnClose.setEnabled(false);
        btnAccept.setEnabled(true);
        btnNewLoading.setEnabled(false);
        btnNewAreaLoad.setEnabled(false);
      }
    } else if (e.getSource() == loadings) {
      updateAreaLoadsId();
      updateAreaLoads();

      // Habilita o botao modify se existir algum carregamento selecionado.
      if (loadings.getSelectedItem() != null && areaLoads.getSelectedItem() != null) {
        btnModify.setEnabled(true);
      } else {
        btnModify.setEnabled(false);
      }
    } else if (e.getSource() == areaLoads) {
      updateValues();
    } else if (e.getSource() == btnModify) {
      tableLoads.setEnabled(true);
      loadings.setEnabled(false);
      areaLoads.setEnabled(false);
      btnModify.setEnabled(false);
      btnClose.setEnabled(false);
      btnAccept.setEnabled(true);
      btnNewLoading.setEnabled(false);
      btnNewAreaLoad.setEnabled(false);
    } else if (e.getSource() == btnAccept) {
      try {
        for (int i = 0; i < faceList.size(); i++) {
          ArrayList<PointLoad> list = new ArrayList<PointLoad>();

          DoublePointValues values = new DoublePointValues();

          for (int j = 0; j < leftList.size(); j++) {
            values.addPointValue((Double) tableLoads.getComponentValue(j));
            ((AttributesViewState) ((IView) this.intFrame.getView()).getViewState())
                .setLoadValue((Double) tableLoads.getComponentValue(j));
          }

          for (int j = 0; j < faceList.get(i).getLoopList().get(0).getHalfEdgeList().size(); j++) {
            PointLoad pointLoad = new PointLoad();
            pointLoad.setLoad(values);
            pointLoad.setCoord(faceList.get(i).getLoopList().get(0).getHalfEdgeList().get(j).getVertex().getCoords());
            list.add(pointLoad);
          }

          DomainAreaLoad pl = new DomainAreaLoad((String) areaLoads.getSelectedItem());
          pl.setList(list);
          pl.setId((String) areaLoads.getSelectedItem());

          try {
            this.combinable.getLoading((String) loadings.getSelectedItem())
                .getDomainLoad(faceList.get(i).getId(), (String) areaLoads.getSelectedItem()).setList(list);
          } catch (NullPointerException n) {
            try {
              this.combinable.getLoading((String) loadings.getSelectedItem()).getElementLoads()
                  .get(faceList.get(i).getId()).add(pl);
            } catch (Exception f) {
              ArrayList<DomainLoad> loads = new ArrayList<DomainLoad>();
              loads.add(pl);
              this.combinable.getLoading((String) loadings.getSelectedItem()).getElementLoads()
                  .put(faceList.get(i).getId(), loads);
            }
          }
        }

        tableLoads.setEnabled(false);
        loadings.setEnabled(true);
        areaLoads.setEnabled(true);
        btnModify.setEnabled(true);
        btnClose.setEnabled(true);
        btnAccept.setEnabled(false);
        btnNewLoading.setEnabled(true);
        btnNewAreaLoad.setEnabled(true);

        ((IView) intFrame.getView()).getDrawingArea().recompose();
        ((IView) intFrame.getView()).getDrawingArea().display();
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

      for (int i = 0; i < l.getElementLoads().get(faceList.get(0).getId()).size(); i++) {
        if (l.getElementLoads().get(faceList.get(0).getId()).get(i).getId()
            .equals((String) areaLoads.getSelectedItem())) {
          valuesA = l.getElementLoads().get(faceList.get(0).getId()).get(i).getList().get(0).getLoads();
          i = l.getElementLoads().get(faceList.get(0).getId()).size();
        }
      }

      for (int i = 0; i < leftList.size(); i++) {
        tableLoads.setComponentValue(i, valuesA.getDoublePointValue(i));
      }
    } catch (Exception e) {
      for (int i = 0; i < leftList.size(); i++) {
        tableLoads.setComponentValue(i, 0.0);
      }
    }
  }

  /**
   * Updates the area loads ids.
   */
  public void updateAreaLoadsId() {
    try {
      areaLoadId = new ArrayList<String>();
      Loading l = combinable.getLoading((String) (loadings.getSelectedItem()));
      ArrayList<DomainLoad> values = l.getElementLoads().get(faceList.get(0).getId());

      for (int i = 0; i < values.size(); i++) {
        if (values.get(i) instanceof DomainAreaLoad) {
          areaLoadId.add(values.get(i).getId());
        }
      }
    } catch (NullPointerException e) {
      // TODO: handle exception
    }

  }

  /**
   * Updates the area loads.
   */
  public void updateAreaLoads() {
    try {
      areaLoadsList = new ArrayList<DomainLoad>();

      if (loadings.getSelectedItem() != null) {
        if (faceList.size() == 1) {
          areaLoadsList = this.combinable.getLoading((String) loadings.getSelectedItem()).getElementLoads()
              .get(faceList.get(0).getId());
        }
      }
      areaLoads.removeAllItems();
      areaLoads.repaint();

      for (int i = 0; i < areaLoadsList.size(); i++) {
        if (areaLoadsList.get(i) instanceof DomainAreaLoad) {
          areaLoads.addItem(areaLoadsList.get(i).getId());
        }
      }

      if (areaLoads.getItemCount() != 0) {
        areaLoads.setSelectedIndex(0);
      }

    } catch (NullPointerException e) {

      areaLoads.removeAllItems();
      areaLoads.repaint();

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
   * Returns the areaLoads.
   * @return the areaLoads
   */
  public JComboBox<String> getAreaLoads() {
    return areaLoads;
  }

  /**
   * Sets the areaLoads.
   * @param areaLoads the areaLoads to set
   */
  public void setAreaLoads(JComboBox<String> areaLoads) {
    this.areaLoads = areaLoads;
  }

  /**
   * Returns the areaLoadId.
   * @return the areaLoadId
   */
  public ArrayList<String> getAreaLoadId() {
    return areaLoadId;
  }

  /**
   * Sets the areaLoadId.
   * @param areaLoadId the areaLoadId to set
   */
  public void setAreaLoadId(ArrayList<String> areaLoadId) {
    this.areaLoadId = areaLoadId;
  }

  @Override
  public void stateChanged(ChangeEvent e) {
  }

  /**
   * Returns the allAreaLoadId.
   * @return the allAreaLoadId
   */
  public ArrayList<String> getAllAreaLoadId() {
    ArrayList<String> allAreaLoadsId = new ArrayList<String>();
    Loading l = combinable.getLoading((String) (loadings.getSelectedItem()));

    ArrayList<String> keys = new ArrayList<String>();
    keys.addAll(l.getElementLoads().keySet());

    for (int i = 0; i < keys.size(); i++) {
      ArrayList<DomainLoad> values = l.getElementLoads().get(keys.get(i));
      for (int j = 0; j < values.size(); j++) {
        if (values.get(j) instanceof DomainAreaLoad && !allAreaLoadsId.contains(values.get(j).getId())) {
          allAreaLoadsId.add(values.get(j).getId());
        }
      }
    }

    return allAreaLoadsId;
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
