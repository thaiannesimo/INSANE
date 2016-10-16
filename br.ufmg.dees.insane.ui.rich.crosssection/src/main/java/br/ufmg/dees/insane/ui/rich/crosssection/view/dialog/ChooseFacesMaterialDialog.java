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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.SelectMouseCommand;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.view.jogl.ViewState;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.ui.rich.crosssection.InternalInterfaceCrossSection;
import br.ufmg.dees.insane.ui.rich.crosssection.controller.CrossSectionController;
import br.ufmg.dees.insane.ui.rich.crosssection.model.CrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crosssection.view.command.ClearSelectionCommand;
import br.ufmg.dees.insane.ui.rich.crosssection.view.command.CreateMaterialCommand;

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
import javax.swing.JColorChooser;
import javax.swing.JDialog;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

/**
 * This dialog allows the user to choose different materials for each face by
 * giving it's label.
 * 
 * @author Débora Cordeiro
 * @since 2008
 */
public class ChooseFacesMaterialDialog extends JDialog {

  private static final long serialVersionUID = 1L;
  private ResourceBundle bundle;

  // lists
  private JList<String> facesList;
  private JList<String> selectedFList;
  private JList<String> materialsList;

  // scrollPanes
  private JScrollPane facesListScrollPane;
  private JScrollPane selectedfacesListScrollPane;
  private JScrollPane materialsListScrollPane;

  // panels
  private JPanel faces;
  private JPanel facesPanel;
  private JPanel selectedFacesPanel;
  private JPanel materials;
  private JPanel materialsPanel;

  // buttons
  private JButton selectButton;
  private JButton pickPoitsButton;
  private JButton applyButton;
  private JButton cancelButton;
  private JButton okButton;
  private JButton materialButton;
  private JButton btnColorBody;

  private InternalInterfaceCrossSection intFrame;
  private CrossSectionGeometricModel crossSection;
  private ViewState state;
  private Combinable combinable;
  private ArrayList<String> materialsAvailable;
  private ArrayList<Face> selectedFacesList;

  private String[] facesLabelList;
  private String[] selectedFacesLabelList;
  private String[] materialsLabelList;
  private InnerListModel listModel = new InnerListModel();
  private boolean apllyTest = false;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent interface
   * @param modal the modal
   */
  public ChooseFacesMaterialDialog(InternalInterfaceCrossSection parent, boolean modal) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.state = (ViewState) ((IView) intFrame.getView()).getViewState();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.ui.rich.crosssection.langpack.UiRichCrosssection",
        intFrame.getOwner().getLocale());
    this.selectedFacesList = ((CrossSectionController) ((IView) intFrame.getView()).getController())
        .getSelectedFacesList();
    this.crossSection = ((CrossSectionController) ((IView) intFrame.getView()).getController())
        .getCrossSection();
    this.combinable = intFrame.getCombinable();
    this.materialsAvailable = this.getExistingMaterialsList();

    initComponents();
  }

  /**
   * This method initializes the dialog. It's called by the constructor.
   * 
   */
  private void initComponents() {

    // Redraws the discretized cross section with each face's label.
    ((CrossSectionController) ((IView) intFrame.getView()).getController()).getFacesComposer()
        .getVisualizable().setIsOn(true);
    ((CrossSectionController) ((IView) intFrame.getView()).getController()).getFacesComposer()
        .getVisualizable().setLabelOn(true);
    ((IView) intFrame.getView()).getDrawingArea().recompose();

    int size1 = crossSection.getDataStructure().getFacesList().size();
    facesLabelList = new String[size1];
    for (int i = 0; i < size1; i++) {
      facesLabelList[i] = crossSection.getDataStructure().getFacesList().get(i).getId();
    }

    int size2 = materialsAvailable.size();
    materialsLabelList = new String[size2];
    for (int j = 0; j < size2; j++) {
      materialsLabelList[j] = materialsAvailable.get(j);
    }

    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    this.setSize(new Dimension(500, 400));
    this.setPreferredSize(new Dimension(500, 400));
    this.setMaximumSize(new Dimension(500, 400));
    this.setMinimumSize(new Dimension(500, 400));

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgCCSMTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // faces
    faces = new JPanel();
    faces.setLayout(null);
    faces.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgCFMPFaces"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION,
        new Font("Arial", 0, 11)));
    faces.setBounds(10, 10, 250, 300);
    getContentPane().add(faces);

    // facesPanel
    facesPanel = new JPanel();
    facesPanel.setLayout(new GridLayout());
    facesPanel
        .setBorder(BorderFactory.createTitledBorder(null, "", TitledBorder.DEFAULT_JUSTIFICATION,
            TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    facesPanel.setBounds(10, 20, 100, 230);
    faces.add(facesPanel);

    // PointsList
    facesList = new JList<String>(facesLabelList);
    facesList.setBackground(new Color(0, 0, 0));
    facesList.setForeground(new Color(0, 255, 0));
    facesListScrollPane = new JScrollPane();
    facesListScrollPane.setViewportView(facesList);

    facesPanel.add(facesListScrollPane);

    // selectedFacesPanel
    selectedFacesPanel = new JPanel();
    selectedFacesPanel.setLayout(new GridLayout());
    selectedFacesPanel
        .setBorder(BorderFactory.createTitledBorder(null, "", TitledBorder.DEFAULT_JUSTIFICATION,
            TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    selectedFacesPanel.setBounds(140, 20, 100, 230);
    faces.add(selectedFacesPanel);

    selectedFList = new JList<String>();
    selectedFList.setModel(listModel);
    selectedFList.setBackground(new Color(0, 0, 0));
    selectedFList.setForeground(new Color(255, 153, 0));
    selectedfacesListScrollPane = new JScrollPane();
    selectedfacesListScrollPane.setViewportView(selectedFList);

    selectedFacesPanel.add(selectedfacesListScrollPane);

    // pickPoitsButton
    pickPoitsButton = new JButton();
    pickPoitsButton.setText(bundle.getString("dlgCCSMBPP"));
    pickPoitsButton.setFont(new Font("Arial", Font.PLAIN, 11));
    faces.add(pickPoitsButton);
    pickPoitsButton.setBounds(20, 260, 100, 25);
    pickPoitsButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {

        Command commandSelection = new SelectMouseCommand(intFrame);
        commandSelection.execute();

      }
    });

    // selectButton
    selectButton = new JButton();
    selectButton.setText(bundle.getString("dlgCFMBtnSelect"));
    selectButton.setFont(new Font("Arial", Font.PLAIN, 11));
    faces.add(selectButton);
    selectButton.setBounds(130, 260, 100, 25);
    selectButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        copyToSelectionList();
      }
    });

    // materials
    materials = new JPanel();
    materials.setLayout(null);
    materials.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgCFMPMaterials"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION,
        new Font("Arial", 0, 11)));
    materials.setBounds(270, 10, 200, 350);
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
    materialsList.setSelectionMode(0);
    materialsPanel.add(materialsListScrollPane);

    // Color
    btnColorBody = new JButton();
    btnColorBody
        .setBackground(state.getFaceVisualizable().getColorBodyList().get("colorCrossSection"));
    btnColorBody.setText(bundle.getString("dlgCFMBtbColor"));
    btnColorBody.setBounds(10, 310, 90, 25);
    btnColorBody.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        btnColorBody
            .setBackground(JColorChooser.showDialog(intFrame, "", btnColorBody.getBackground()));
        setVisible(true);
      }
    });
    materials.add(btnColorBody);

    // Material button
    materialButton = new JButton();
    materialButton.setText(bundle.getString("dlgCFMBtbCreateMaterial"));
    materialButton.setFont(new Font("Arial", Font.PLAIN, 11));
    materials.add(materialButton);
    materialButton.setBounds(100, 310, 90, 25);
    materialButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        CreateMaterialCommand mat = new CreateMaterialCommand(intFrame);
        mat.execute();

        materialsAvailable = getExistingMaterialsList();
        int size2 = materialsAvailable.size();
        materialsLabelList = new String[size2];
        for (int j = 0; j < size2; j++) {
          materialsLabelList[j] = materialsAvailable.get(j);
        }

        materialsList.setListData(materialsLabelList);
        materialsList.repaint();
        materialsPanel.repaint();

      }
    });
    // apply button
    applyButton = new JButton();

    applyButton.setText(bundle.getString("dlgCFMBtnApply"));
    applyButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(applyButton);
    applyButton.setBounds(20, 315, 70, 25);
    applyButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {

        apllyTest = true;
        apply();
        clearSelectionList();
        clearSelection();
        ((IView) intFrame.getView()).getDrawingArea().recompose();

      }
    });

    // OK button
    okButton = new JButton();
    okButton.setText(bundle.getString("dlgCFMBtnOk"));
    okButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(okButton);
    okButton.setBounds(100, 315, 70, 25);
    okButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {

        if (!apllyTest) {
          apply();
        }
        clearSelection();
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        close();
      }
    });

    // Material button
    cancelButton = new JButton();
    cancelButton.setText(bundle.getString("dlgCFMBtnCancel"));
    cancelButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(cancelButton);
    cancelButton.setBounds(180, 315, 70, 25);
    cancelButton.addActionListener(new ActionListener() {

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
    clearSelection();
    state.getFaceVisualizable().setLabelOn(false);
    ((IView) intFrame.getView()).getDrawingArea().setClickedCommand(null);

  }

  /**
   * This method copy the points label to the selection list.
   */
  @SuppressWarnings("deprecation")
  private void copyToSelectionList() {
    Object[] selectedFaces = this.facesList.getSelectedValues();
    int size1 = selectedFaces.length;
    int size2 = selectedFacesList.size();

    if (size1 != 0) {
      copy();
    }

    if (size2 != 0) {
      getPickPoints();
    }
  }

  /**
   * Copy the selected values of the pointsList to the selectedFList.
   */
  @SuppressWarnings("deprecation")
  private void copy() {
    Object[] selectedFaces = this.facesList.getSelectedValues();
    String[] choices = new String[selectedFaces.length];
    for (int i = 0; i < selectedFaces.length; i++) {
      choices[i] = (String) selectedFaces[i];
      selectedFacesList.add(((CrossSectionController) ((IView) intFrame.getView()).getController())
          .getCrossSection().getDataStructure().getFace(((String) selectedFaces[i])));
    }

    listModel = new InnerListModel();
    listModel.add(((InnerListModel) selectedFList.getModel()).getStrings());
    listModel.add(choices);
    selectedFList.setModel(listModel);
  }

  /**
   * This method gets the labels of the points selected by the mouse.
   */
  private void getPickPoints() {
    int size = selectedFacesList.size();
    String[] choices = new String[size];

    for (int i = 0; i < (selectedFacesList.size()); i++) {
      choices[i] = selectedFacesList.get(i).getId();
    }

    listModel = new InnerListModel();
    listModel.add(((InnerListModel) selectedFList.getModel()).getStrings());
    listModel.add(choices);
    selectedFList.setModel(listModel);

  }

  /**
   * Cleans the selectedFList.
   */
  private void clearSelectionList() {
    listModel = new InnerListModel();
    selectedFList.setModel(listModel);

  }

  /**
   * Cleans the selectedPolygonsList.
   */
  private void clearSelection() {
    ClearSelectionCommand clear = new ClearSelectionCommand(intFrame);
    clear.execute();
    selectedFacesList = ((IView) intFrame.getView()).getController().getSelectedFacesList();
  }

  /**
   * Changes the material.
   */
  private void apply() {
    selectedFacesLabelList = ((InnerListModel) selectedFList.getModel()).getStrings();

    int index = materialsList.getSelectedIndex();
    String materialLabel = materialsAvailable.get(index);
    for (int i = 0; i < selectedFacesLabelList.length; i++) {
      Face f = ((CrossSectionController) ((IView) intFrame.getView()).getController())
          .getCrossSection().getDataStructure().getFace(selectedFacesLabelList[i]);
      f.setValue("materialLabel", materialLabel);

    }
    state.getFaceVisualizable().getColorBodyList().put(materialLabel, btnColorBody.getBackground());

  } // end of initComponents

  /**
   * This method returns a String array list with the existing materials names.
   * 
   * @return matList the list of existing materials labels.
   */
  public ArrayList<String> getExistingMaterialsList() {
    ArrayList<String> matList = new ArrayList<String>();
    matList.addAll(this.combinable.getMaterialsMap().keySet());

    return matList;
  }

}
