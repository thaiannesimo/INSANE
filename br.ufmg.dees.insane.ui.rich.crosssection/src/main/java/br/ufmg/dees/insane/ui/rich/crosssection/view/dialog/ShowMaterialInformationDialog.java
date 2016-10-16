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

package br.ufmg.dees.insane.ui.rich.crosssection.view.dialog;

import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.ui.rich.crosssection.InternalInterfaceDiscreteCrossSection;
import br.ufmg.dees.insane.ui.rich.crosssection.controller.DiscreteCrossSectionController;
import br.ufmg.dees.insane.ui.rich.crosssection.model.DiscreteCrossSectionModel;
import br.ufmg.dees.insane.ui.rich.crosssection.view.DiscreteCrossSectionViewState;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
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
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

/**
 * This dialog allows the user to see the color chosen for each material used
 * and the points that are made with it.
 * 
 * @author Débora Cordeiro
 * @since 2008
 */
public class ShowMaterialInformationDialog extends JDialog {

  private static final long serialVersionUID = 1L;
  private ResourceBundle bundle;

  // lists
  private JList<String> pointsList;
  private JList<String> selectedPointsList;
  private JList<String> materialsList;

  // scrollPanes
  private JScrollPane pointsListScrollPane;
  private JScrollPane selectedPointsListScrollPane;
  private JScrollPane materialsListScrollPane;

  // panels
  private JPanel points;
  private JPanel selectedPointsPanel;
  private JPanel materials;
  private JPanel materialsPanel;

  // buttons
  private JButton okButton;
  private JButton applyButton;
  private JButton btnColorBody;

  private InternalInterfaceDiscreteCrossSection intFrame;
  private DiscreteCrossSectionViewState state;
  private ArrayList<String> instanciables;
  private HalfEdgeDataStructure dataStructure;

  private String[] pointsLabelList;
  private String[] materialsLabelList;
  private InnerListModel listModel = new InnerListModel();

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent interface
   * @param modal the modal
   */
  public ShowMaterialInformationDialog(InternalInterfaceDiscreteCrossSection parent,
      boolean modal) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.state = (DiscreteCrossSectionViewState) ((IView) intFrame.getView()).getViewState();
    this.instanciables = this.getExistingMaterialsList();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.ui.rich.crosssection.langpack.UiRichCrosssection",
        intFrame.getOwner().getLocale());
    this.dataStructure = intFrame.getModelCrossSection().getDiscreteDataStructure();
    initComponents();
  }

  /**
   * This method initializes the dialog. It's called by the constructor.
   * 
   */
  private void initComponents() {

    // Redraws the discretized cross section with each material point's label.
    DiscreteCrossSectionModel model = intFrame.getModelCrossSection();
    state.getMaterialPointVisualizable().setIsOn(true);
    state.getMaterialPointVisualizable().setLabelOn(true);
    ((DiscreteCrossSectionController) ((IView) intFrame.getView()).getController())
        .getMaterialPointComposer().setModel(model);

    ((IView) intFrame.getView()).getDrawingArea().recompose();

    int size1 = dataStructure.getFacesList().size();
    pointsLabelList = new String[size1];
    for (int i = 0; i < size1; i++) {
      pointsLabelList[i] = "" + (i + 1);
    }

    int size2 = instanciables.size();
    materialsLabelList = new String[size2];
    for (int j = 0; j < size2; j++) {
      materialsLabelList[j] = instanciables.get(j);
    }

    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    this.setSize(new Dimension(420, 400));
    this.setPreferredSize(new Dimension(420, 400));
    this.setMaximumSize(new Dimension(420, 400));
    this.setMinimumSize(new Dimension(420, 400));

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgShowMatInfoTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // points
    points = new JPanel();
    points.setLayout(null);
    points.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgShowMatInfo"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION,
        new Font("Arial", 0, 11)));
    points.setBounds(220, 10, 170, 270);
    getContentPane().add(points);

    // PointsList
    pointsList = new JList<String>(pointsLabelList);
    pointsList.setBackground(new Color(0, 0, 0));
    pointsList.setForeground(new Color(0, 255, 0));
    pointsListScrollPane = new JScrollPane();
    pointsListScrollPane.setViewportView(pointsList);

    // SelectedPointsPanel
    selectedPointsPanel = new JPanel();
    selectedPointsPanel.setLayout(new GridLayout());
    selectedPointsPanel
        .setBorder(BorderFactory.createTitledBorder(null, "", TitledBorder.DEFAULT_JUSTIFICATION,
            TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    selectedPointsPanel.setBounds(20, 20, 100, 230);
    points.add(selectedPointsPanel);

    selectedPointsList = new JList<String>();
    selectedPointsList.setModel(listModel);
    selectedPointsList.setBackground(new Color(0, 0, 0));
    selectedPointsList.setForeground(new Color(255, 153, 0));
    selectedPointsListScrollPane = new JScrollPane();
    selectedPointsListScrollPane.setViewportView(selectedPointsList);

    selectedPointsPanel.add(selectedPointsListScrollPane);

    // materials
    materials = new JPanel();
    materials.setLayout(null);
    materials.setBorder(BorderFactory.createTitledBorder(null,
        bundle.getString("dlgCCSMPMaterials"), TitledBorder.DEFAULT_JUSTIFICATION,
        TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    materials.setBounds(10, 10, 200, 350);
    getContentPane().add(materials);

    // materialsPanel
    materialsPanel = new JPanel();
    materialsPanel.setLayout(new GridLayout());
    materialsPanel
        .setBorder(BorderFactory.createTitledBorder(null, "", TitledBorder.DEFAULT_JUSTIFICATION,
            TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    materialsPanel.setBounds(10, 20, 180, 280);
    materials.add(materialsPanel);

    // materialsList
    materialsList = new JList<String>(materialsLabelList);
    materialsList.setBackground(new Color(0, 0, 0));
    materialsList.setForeground(new Color(0, 255, 0));
    materialsListScrollPane = new JScrollPane();
    materialsListScrollPane.setViewportView(materialsList);
    materialsList.setSelectionMode(1);
    materialsList.setSelectedIndex(0);
    materialsPanel.add(materialsListScrollPane);

    // Color
    btnColorBody = new JButton();
    btnColorBody.setBackground(
        state.getDiscretizationVisualizable().getColorBodyList().get("colorCrossSection"));
    btnColorBody.setBounds(10, 310, 180, 25);
    btnColorBody.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {

        setVisible(true);
      }
    });
    materials.add(btnColorBody);

    // apply button
    applyButton = new JButton();
    applyButton.setText(bundle.getString("dlgShowMatInfoSee"));
    applyButton.setFont(new Font(bundle.getString("dlgShowMatInfoSee"), Font.PLAIN, 11));
    getContentPane().add(applyButton);
    applyButton.setBounds(220, 290, 170, 25);
    applyButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {

        apply();

        ((IView) intFrame.getView()).getDrawingArea().recompose();

      }
    });

    // OK button
    okButton = new JButton();
    okButton.setText(bundle.getString("dlgCCSMBtnOk"));
    okButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(okButton);
    okButton.setBounds(220, 320, 170, 25);
    okButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        close();
      }
    });

  } // end of initComponents

  /**
   * The method disposes this dialog.
   */
  private void close() {
    this.dispose();
    state.getMaterialPointVisualizable().setIsOn(false);
    ((IView) intFrame.getView()).getDrawingArea().setClickedCommand(null);

  }

  /**
   * This method goes trough the material points list and checks if the point
   * has the material selected.
   */
  private void apply() {

    int index = materialsList.getSelectedIndex();

    String material = instanciables.get(index);
    btnColorBody
        .setBackground(state.getDiscretizationVisualizable().getColorBodyList().get(material));

    ArrayList<Face> faces = new ArrayList<Face>();
    for (int i = 0; i < dataStructure.getFacesList().size(); i++) {
      if (dataStructure.getFacesList().get(i).getValue("materialLabel") != null) {
        if (dataStructure.getFacesList().get(i).getValue("materialLabel").equals(material)) {
          faces.add(dataStructure.getFacesList().get(i));
        }
      }

    }

    String[] choices = new String[faces.size()];
    for (int i = 0; i < faces.size(); i++) {
      choices[i] = (String) faces.get(i).getId();
    }

    listModel = new InnerListModel();
    listModel.add(choices);
    selectedPointsList.setModel(listModel);

  }

  /** {@inheritDoc} */
  public void actionPerformed(ActionEvent e) {

  }

  /**
   * This method returns a String array list with the existing materials names.
   * 
   * @return matList the list of existing materials labels.
   */
  public ArrayList<String> getExistingMaterialsList() {
    ArrayList<String> matList = new ArrayList<String>();
    matList.addAll(intFrame.getCombinable().getMaterialsMap().keySet());

    return matList;
  }
} // end of initComponents
