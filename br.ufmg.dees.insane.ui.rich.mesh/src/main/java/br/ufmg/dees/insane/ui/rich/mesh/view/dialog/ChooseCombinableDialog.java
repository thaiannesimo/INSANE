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

import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.ui.rich.mesh.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.mesh.InternalInterfacePlaneMesh;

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

import javax.swing.AbstractListModel;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

/**
 * This dialog allows the user to choose different materials for each face by
 * giving it's label.
 * 
 * @author Debora Cordeiro
 * @since 2009
 */
public class ChooseCombinableDialog extends JDialog {

  private static final long serialVersionUID = 1L;
  private ResourceBundle bundle;
  private ResourceBundle bundle3;

  // lists
  private JList<String> combinablesList;

  // scrollPanes
  private JScrollPane combinablesListScrollPane;

  // panels
  private JPanel combinablesPanel;

  // buttons
  private JButton cancelButton;
  private JButton okButton;

  private InternalInterface intFrame;
  private InternalInterfaceMesh newIntFrame;

  private String[] combinablesLabelList;
  private Combinable combinable;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent interface
   * @param modal the modal
   */
  public ChooseCombinableDialog(InternalInterface parent, boolean modal) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.ui.rich.crosssection.langpack.UiRichCrosssection",
        intFrame.getOwner().getLocale());
    this.bundle3 = ResourceBundle.getBundle("br.ufmg.dees.insane.ui.rich.mesh.langpack.UiRichMeshJOGL",
        intFrame.getOwner().getLocale());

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

    initComponents();
  }

  /**
   * This method initializes the dialog. It's called by the constructor.
   */
  private void initComponents() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    this.setSize(new Dimension(400, 400));
    this.setPreferredSize(new Dimension(400, 400));
    this.setMaximumSize(new Dimension(400, 400));
    this.setMinimumSize(new Dimension(400, 400));

    this.setResizable(false);
    this.setTitle("Combinable");
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // combinablesPanel
    combinablesPanel = new JPanel();
    combinablesPanel.setLayout(new GridLayout());
    combinablesPanel.setBorder(BorderFactory.createTitledBorder(null, "", TitledBorder.DEFAULT_JUSTIFICATION,
        TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    combinablesPanel.setBounds(8, 10, 380, 300); // (25, 10, 350, 300)
    getContentPane().add(combinablesPanel);

    // combinablesList
    combinablesList = new JList<String>(combinablesLabelList);
    combinablesList.setBackground(new Color(0, 0, 0));
    combinablesList.setForeground(new Color(0, 255, 0));
    combinablesListScrollPane = new JScrollPane();
    combinablesListScrollPane.setViewportView(combinablesList);
    combinablesList.setSelectionMode(1);
    combinablesList.setSelectedIndex(0);
    combinablesPanel.add(combinablesListScrollPane);

    // OK button
    okButton = new JButton();
    okButton.setText(bundle.getString("dlgCFMBtnOk"));
    okButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(okButton);
    okButton.setBounds(100, 330, 80, 25);
    okButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        if ((String) combinablesList.getSelectedValue() != null) {
          combinable = Combinable.getInstance((String) combinablesList.getSelectedValue());
        }
        if (combinable == null) {
          JOptionPane.showMessageDialog(intFrame, bundle3.getString("dlgCombinableWarning"),
              bundle3.getString("warning"), JOptionPane.WARNING_MESSAGE);
        } else {
          // Makes the Internal Interface Mesh
          /*
           * newIntFrame = InternalInterfaceMesh.createInstance(combinable);
           * newIntFrame.setCombinable(combinable);
           * 
           * ((IView) newIntFrame.getView()).getViewState().setLimits(((IView)
           * intFrame.getView()).getViewState().getLimits()); ((IView)
           * newIntFrame.getView()).getViewState().setLimitsHasChanged(true);
           * 
           * String path = ((InsaneInternalInterface) intFrame).getPath();
           * String modelName = ((InsaneInternalInterface)
           * intFrame).getModelName(); newIntFrame.setPath(path);
           * newIntFrame.setModelName(modelName);
           * 
           * // Getting the geoViewState and setting the mesh visualizables
           * IView geoView = ((IView) intFrame.getView()); IView meshView =
           * ((IView) newIntFrame.getView());
           * 
           * ViewState geoViewState = geoView.getViewState(); ViewState
           * meshViewState = meshView.getViewState();
           * 
           * meshViewState.setBgcolor(geoViewState.getBgcolor());
           * meshViewState.setGridColor(geoViewState.getGridColor());
           * 
           * ((IView)
           * newIntFrame.getView()).getDrawingArea().setBackground(geoView.
           * getDrawingArea().getBackground()); ((IView)
           * newIntFrame.getView()).getDrawingArea().setGridColor(geoView.
           * getDrawingArea().getGridColor());
           * 
           * // Copying the GeoDataStructure // ParserGeoJOGLToMeshJOGL parser =
           * new ParserGeoJOGLToMeshJOGL(); // meshModel =
           * parser.copyDataStructure(geoModel);
           * 
           * // Setting the copy of GeoDataStructure to the MeshModel //
           * meshModel.setDataStructure(copyDataStructure);
           * 
           * // Setting another attributes // meshModel.setIsModified(false); //
           * meshModel.setHasAttributes(false); // int nMdl =
           * ModelList.getMeshModelList().size() + 1; //
           * 
           * // meshModel.setName(geoModel.getName().replace(".geo", "") + "@M"
           * + nMdl); // meshModel.setPath(geoModel.getPath()); //
           * meshModel.setFileParent(geoModel.getFileParent()); //
           * meshModel.setId(geoModel.getId().replace(".igeo", "") + "@M");
           * 
           * // Setting the mesh name and path to the frame //
           * ((InsaneInterface)
           * intFrame.getOwner()).setMeshName(meshModel.getId()); //
           * frame.setPath(geoModel.getFileParent());
           * 
           * newIntFrame.getView().getController().setModel(intFrame.getView().
           * getController().getModel().clone());
           * newIntFrame.getView().getController().compose();
           * newIntFrame.setDefault(); //
           * newIntFrame.setTitle(bundle2.getString("gIntFrameMesh") +
           * meshModel.getId() + // " - v1"); newIntFrame.setName("v1");
           * 
           * // setting the IViewJOGL and the ViewStateJOGL
           * newIntFrame.setView(meshView); ((IView)
           * newIntFrame.getView()).setViewState(meshViewState);
           * 
           * ((InsaneInterface)
           * intFrame.getOwner()).getStatusBar().setModuleButtons(
           * InsaneConstants.MODULE_MESH); // ((InsaneInterface) //
           * intFrame.getOwner()).getStatusBar().addText(bundle2.getString(
           * "cmdNew_msg1") // + meshModel.getId() +
           * bundle2.getString("cmdNew_msg2"));
           * 
           * // Clear the undo list. ((InsaneInterface)
           * intFrame.getOwner()).getUndoCmd().getUndoList().clear(); ((IView)
           * newIntFrame.getView()).getDrawingArea().display();
           * 
           * intFrame.getOwner().addInternalFrame(newIntFrame);
           */

          close();
        }

      }
    });

    // cancel button
    cancelButton = new JButton();
    cancelButton.setText(bundle.getString("dlgCFMBtnCancel"));
    cancelButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(cancelButton);
    cancelButton.setBounds(220, 330, 80, 25);
    cancelButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText("Cancel");
        ((InsaneInterface) intFrame.getOwner()).getStatusBar().setModuleButtons(InsaneConstants.MODULE_GEOMETRY);
        close();
      }
    });

  } // end of initComponents

  /**
   * @return the combinable
   */
  public Combinable getCombinable() {
    return combinable;
  }

  /**
   * @param combinable the combinable to set
   */
  public void setCombinable(Combinable combinable) {
    this.combinable = combinable;
  }

  /**
   * The method disposes this dialog.
   */
  private void close() {
    this.dispose();

  }

  public InternalInterfaceMesh getNewIntFrame() {
    return newIntFrame;
  }

  public void setNewIntFrame(InternalInterfaceMesh newIntFrame) {
    this.newIntFrame = newIntFrame;
  }

}

/**
 * A class to specialize an abstract list.
 * 
 * @author Samuel Silva Penna
 */
class InnerListModel extends AbstractListModel<String> {

  private static final long serialVersionUID = 0L;

  private String[] strings = {};

  /**
   * The constructor of this class.
   * 
   * @param strings strings.
   */
  public InnerListModel(String[] strings) {
    this.strings = strings;
  }

  /**
   * The constructor of this class.
   */
  public InnerListModel() {

  }

  /**
   * @param addList addList.
   */
  public void add(String[] addList) {
    ArrayList<String> aux = toList(addList);
    ArrayList<String> temp = toList(strings);
    for (int i = 0; i < aux.size(); i++) {
      if (!temp.contains(aux.get(i))) {
        temp.add(aux.get(i));
      }
    }
    this.strings = toArray(temp);
  }

  /**
   * @param removeList removeList.
   */
  public void remove(String[] removeList) {
    ArrayList<String> aux = toList(removeList);
    ArrayList<String> temp = toList(strings);
    for (int i = 0; i < aux.size(); i++) {
      String s = aux.get(i);
      for (int j = 0; j < temp.size(); j++) {
        if (temp.get(j).equals(s)) {
          temp.remove(j);
        }
      }
    }
    this.strings = toArray(temp);
  }

  /**
   * @param temp temp.
   * @return a list.
   */
  public ArrayList<String> toList(String[] temp) {
    ArrayList<String> strings = new ArrayList<String>();
    for (int i = 0; i < temp.length; i++) {
      strings.add(temp[i]);
    }
    return strings;
  }

  /**
   * @param temp temp.
   * @return an array.
   */
  public String[] toArray(ArrayList<String> temp) {
    String[] strings = new String[temp.size()];
    for (int i = 0; i < temp.size(); i++) {
      strings[i] = temp.get(i);
    }
    return strings;
  }

  /**
   * @param index index.
   * @return length.
   */
  public String getElementAt(int index) {
    return strings[index];
  }

  /**
   * @return length.
   */
  public int getSize() {
    return strings.length;
  }

  /**
   * The method return the strings.
   * 
   * @return the strings.
   */
  public String[] getStrings() {
    return strings;
  }

  /**
   * Set the strings to strings.
   * 
   * @param strings the strings to set
   */
  public void setStrings(String[] strings) {
    this.strings = strings;
  }

}
