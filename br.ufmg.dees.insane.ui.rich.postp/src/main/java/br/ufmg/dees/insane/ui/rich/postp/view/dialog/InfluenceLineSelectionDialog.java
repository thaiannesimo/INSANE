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

package br.ufmg.dees.insane.ui.rich.postp.view.dialog;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.postp.PostpModel;
import br.ufmg.dees.insane.ui.rich.postp.GeneralInternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.view.DiagramVisualizable;
import br.ufmg.dees.insane.ui.rich.postp.view.InfluenceLineVisualizable;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.swing.AbstractListModel;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.UIManager;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/**
 * InfluenceLineSelectionDialog.
 * @author Samuel Silva Penna.
 */
public class InfluenceLineSelectionDialog extends JFrame {

  private static final long serialVersionUID = 1L;

  // private ResourceBundle bundle;
  private PostpViewState state;
  private PostpModel postpModel;
  private HalfEdgeDataStructure model;
  private DiagramVisualizable visualizable;
  private GeneralInternalInterfacePostp intFrame;
  private String[] keysEffortsList;
  private String[] keysElmLabelsList;
  private String[] keysNodesList;
  private String[] keysSectionsList;
  private HashMap<String, String[]> sectionsMap = new HashMap<String, String[]>();
  private int pixelSize;
  private InnerListInfluenceLineModel listModel = new InnerListInfluenceLineModel();
  private final JComboBox<String> comboBox3 = new JComboBox<String>();
  private final JComboBox<Double> comboBox4 = new JComboBox<Double>();

  private final JPanel panel = new JPanel();
  private JList<Object> valuesList;
  private JList<Object> selectedValuesList;
  private JCheckBox openNewWindowJCheckBox;

  /**
   * The constructor of this class.
   * @param parent The parent interface.
   * @param keys The keys.
   */
  public InfluenceLineSelectionDialog(GeneralInternalInterfacePostp parent, String[] keys) {
    this.intFrame = parent;
    this.postpModel = this.intFrame.getPostpModel();
    this.model = ((GeneralInternalInterfacePostp) this.intFrame).getModel();
    this.state = (PostpViewState) ((IView) intFrame.getView()).getViewState();
    visualizable = this.state.getDiagramViewState();
    this.setTitle("Influence Line View Dialog");
    this.keysEffortsList = new String[keys.length + 1];
    for (int i = 0; i < this.keysEffortsList.length - 1; i++) {
      this.keysEffortsList[i] = keys[i];
    }
    this.keysEffortsList[keysEffortsList.length - 1] = "";
    this.intFrame = parent;
    this.state = (PostpViewState) ((IView) parent.getView()).getViewState();
    // this.bundle =
    // ResourceBundle.getBundle("UiRichPostp",
    // parent.getOwner().getLocale());
    new Thread(new Runnable() {
      public void run() {
        initComponents();
        setUp();
      }
    }).start();
  }

  /**
   * Create the frame.
   */
  public InfluenceLineSelectionDialog() {
    initComponents();
  }

  /**
   * Initializes the dialog.
   */
  @SuppressWarnings({ "unchecked", "rawtypes" })
  private void initComponents() {
    Dimension dim = new Dimension(519, 356);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    setResizable(false);
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    setBounds(100, 100, 519, 354);
    getContentPane().add(panel, BorderLayout.CENTER);
    panel.setLayout(null);

    JButton btnCopy = new JButton("Copy >>");
    btnCopy.setFont(new Font("Dialog", Font.PLAIN, 12));
    btnCopy.setBounds(198, 23, 117, 25);
    btnCopy.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent evt) {
        copy();
      }
    });
    panel.add(btnCopy);

    JButton removeButton = new JButton("<< Remove <<");
    removeButton.setFont(new Font("Dialog", Font.PLAIN, 12));
    removeButton.setBounds(198, 60, 117, 25);
    removeButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent evt) {
        remove();
      }
    });
    panel.add(removeButton);

    JButton btnReset = new JButton("Reset");
    btnReset.setFont(new Font("Dialog", Font.PLAIN, 12));
    btnReset.setBounds(198, 97, 117, 25);
    btnReset.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent evt) {
        reset();
      }
    });
    panel.add(btnReset);

    JButton btnReplace = new JButton("Replace");
    btnReplace.setFont(new Font("Dialog", Font.PLAIN, 12));
    btnReplace.setBounds(198, 134, 117, 25);
    btnReplace.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent evt) {
        replace();
      }
    });
    panel.add(btnReplace);

    JButton btnView = new JButton("View");
    btnView.setFont(new Font("Dialog", Font.PLAIN, 12));
    btnView.setBounds(198, 171, 117, 25);
    btnView.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent evt) {
        view();
      }
    });
    panel.add(btnView);

    JPanel panel1 = new JPanel();
    panel1.setBorder(new TitledBorder(new LineBorder(new Color(184, 207, 229)), "Values", TitledBorder.LEADING, TitledBorder.TOP, null, null));
    panel1.setBounds(8, 12, 180, 195);
    panel.add(panel1);
    panel1.setLayout(new BorderLayout(0, 0));

    valuesList = new JList<Object>(keysEffortsList);
    valuesList.setBackground(new Color(0, 0, 0));
    valuesList.setForeground(new Color(0, 255, 0));
    JScrollPane valueListScrollPane = new JScrollPane();
    valueListScrollPane.setViewportView(valuesList);
    panel1.add(valueListScrollPane, BorderLayout.CENTER);

    JPanel panel2 = new JPanel();
    panel2.setBorder(new TitledBorder(new LineBorder(new Color(184, 207, 229)), "Selected", TitledBorder.LEADING, TitledBorder.TOP, null, null));
    panel2.setBounds(327, 12, 180, 195);
    panel.add(panel2);
    panel2.setLayout(new GridLayout(1, 0, 0, 0));

    selectedValuesList = new JList<Object>();
    selectedValuesList.setModel(listModel);
    selectedValuesList.setBackground(new Color(0, 0, 0));
    selectedValuesList.setForeground(new Color(255, 153, 0));
    JScrollPane selectedValuesListScrollPane = new JScrollPane();
    selectedValuesListScrollPane.setViewportView(selectedValuesList);
    panel2.add(selectedValuesListScrollPane);

    openNewWindowJCheckBox = new JCheckBox("Open in a New Window");
    openNewWindowJCheckBox.setFont(new Font("Dialog", Font.PLAIN, 12));
    openNewWindowJCheckBox.setBounds(40, 286, 194, 23);
    panel.add(openNewWindowJCheckBox);

    JPanel panel3 = new JPanel();
    panel3.setBorder(new LineBorder(UIManager.getColor("Button.select"), 1, true));
    panel3.setBounds(12, 215, 188, 62);
    panel.add(panel3);
    panel3.setLayout(null);

    comboBox4.setFont(new Font("Dialog", Font.PLAIN, 12));
    comboBox4.setBounds(8, 34, 73, 24);
    comboBox4.setModel(new DefaultComboBoxModel(keysElmLabelsList));
    comboBox4.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        String label = (String) comboBox4.getSelectedItem();
        String[] sections = sectionsMap.get(label);
        comboBox3.setModel(new DefaultComboBoxModel(sections));
      }
    });
    panel3.add(comboBox4);

    comboBox3.setFont(new Font("Dialog", Font.PLAIN, 12));
    comboBox3.setBounds(101, 34, 73, 24);
    comboBox4.setSelectedIndex(0);
    comboBox3.setModel(new DefaultComboBoxModel(sectionsMap.get((String) comboBox4.getSelectedItem())));
    panel3.add(comboBox3);

    JCheckBox checkBox = new JCheckBox("Internal Values");
    checkBox.setFont(new Font("Dialog", Font.PLAIN, 12));
    checkBox.setBounds(8, 8, 129, 23);
    panel3.add(checkBox);

    JPanel panel4 = new JPanel();
    panel4.setBorder(new LineBorder(UIManager.getColor("Button.select"), 1, true));
    panel4.setLayout(null);
    panel4.setBounds(206, 215, 123, 62);
    panel.add(panel4);

    JComboBox<String> comboBox6 = new JComboBox<String>();
    comboBox6.setFont(new Font("Dialog", Font.PLAIN, 12));
    comboBox6.setBounds(8, 34, 73, 24);
    panel4.add(comboBox6);

    JCheckBox chckbxNodalValues = new JCheckBox("Nodal Values");
    chckbxNodalValues.setFont(new Font("Dialog", Font.PLAIN, 12));
    chckbxNodalValues.setBounds(8, 8, 109, 23);
    panel4.add(chckbxNodalValues);

    JPanel panel5 = new JPanel();
    panel5.setBorder(new TitledBorder(null, "Scale", TitledBorder.LEADING, TitledBorder.TOP, null, null));
    panel5.setBounds(335, 215, 173, 62);
    panel.add(panel5);
    panel5.setLayout(null);

    final JSlider influenceLineScaleSliderder = new JSlider();
    influenceLineScaleSliderder.addChangeListener(new ChangeListener() {
      public void stateChanged(ChangeEvent e) {
        pixelSize = influenceLineScaleSliderder.getValue();
        state.getInfluenceLineViewState().setDiagramSize(pixelSize);
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        ((IView) intFrame.getView()).getDrawingArea().display();
      }
    });
    influenceLineScaleSliderder.setValue(visualizable.getDiagramSize());
    influenceLineScaleSliderder.setBounds(8, 25, 155, 16);
    panel5.add(influenceLineScaleSliderder);

    JButton btnOk = new JButton("Ok");
    btnOk.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent evt) {
        view();
        close();
      }
    });
    btnOk.setFont(new Font("Dialog", Font.PLAIN, 12));
    btnOk.setBounds(259, 285, 117, 25);
    panel.add(btnOk);

    JButton btnCancel = new JButton("cancel");
    btnCancel.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent evt) {
        close();
      }
    });
    btnCancel.setFont(new Font("Dialog", Font.PLAIN, 12));
    btnCancel.setBounds(382, 285, 117, 25);
    panel.add(btnCancel);

    pack();
    this.setVisible(true);
    this.repaint();
  }

  /**
   * Sets the inicial dialog values.
   */
  private void setUp() {
    // this.lineOnOffJCheckBox.setSelected(visualizable.isLineOn());
    // this.fillOnOffJCheckBox.setSelected(visualizable.isFillOn());
    // if (visualizable.getKeyValues().size() != 0) {
    // this.listModel = new InnerListInfluenceLineModel();
    // listModel.setStrings(listModel.toArray(visualizable.getKeyValues()));
    // this.selectedValuesList.setModel(this.listModel);
    // }
  }

  /**
   * Close the dialog.
   */
  public void close() {
    this.dispose();
  }

  /**
   * Copy the selected values of the valuesList to the selectedValuesList.
   */
  private void copy() {
    List<Object> selectedValues = this.valuesList.getSelectedValuesList();
    String[] choices = new String[selectedValues.size()];
    for (int i = 0; i < selectedValues.size(); i++) {
      choices[i] = (String) selectedValues.get(i);
    }
    listModel = new InnerListInfluenceLineModel();
    listModel.add(((InnerListInfluenceLineModel) selectedValuesList.getModel()).getStrings());
    for (int i = 0; i < selectedValues.size(); i++) {
      listModel.add(choices);
    }
    selectedValuesList.setModel(listModel);
  }

  /**
   * Replace the selected values of the valuesList to the selectedValuesList.
   */
  private void replace() {
    List<Object> selectedValues = this.valuesList.getSelectedValuesList();
    String[] choices = new String[selectedValues.size()];
    for (int i = 0; i < selectedValues.size(); i++) {
      choices[i] = (String) selectedValues.get(i);
    }
    listModel = new InnerListInfluenceLineModel(choices);
    selectedValuesList.setModel(listModel);
    view();
  }

  /**
   * Copy the selected values of the valuesList to the selectedValuesList.
   */
  private void remove() {
    List<Object> selectedValues = this.selectedValuesList.getSelectedValuesList();
    String[] choices = new String[selectedValues.size()];
    for (int i = 0; i < selectedValues.size(); i++) {
      choices[i] = (String) selectedValues.get(i);
    }
    InnerListInfluenceLineModel temp = (InnerListInfluenceLineModel) this.selectedValuesList.getModel();
    temp.remove(choices);
    listModel = new InnerListInfluenceLineModel(temp.getStrings());
    selectedValuesList.setModel(listModel);
  }

  /**
   * Reset the valuesList.
   */
  private void reset() {
    listModel = new InnerListInfluenceLineModel();
    selectedValuesList.setModel(listModel);
  }

  /**
   * Show the results.
   */
  public void view() {
    if (this.openNewWindowJCheckBox.isSelected()) {
      GeneralInternalInterfacePostp intFrame = new GeneralInternalInterfacePostp();
      intFrame.validate();
      intFrame.setPostpModel(this.postpModel);
      intFrame.setModel(this.model);
      // intFrame.setModel(((StepPostp)
      // this.postpModel.getModelList().get(0)).getModel());
      intFrame.setTitle(postpModel.getLabel());
      ((InsaneInterface) this.intFrame.getOwner()).addInternalFrame(intFrame);
      intFrame.toFront();

      this.state = (PostpViewState) ((IView) intFrame.getView()).getViewState();
      InfluenceLineVisualizable visualizable = this.state.getInfluenceLineViewState();

      visualizable.setIsOn(true);
      visualizable.setKeyValues(((InnerListInfluenceLineModel) selectedValuesList.getModel()).toList(((InnerListInfluenceLineModel) selectedValuesList.getModel()).getStrings()));
      visualizable.setDiagramSize(pixelSize);
      visualizable.setDiagramOnOff(true);
      ((IView) intFrame.getView()).getDrawingArea().recompose();
    } else {
      this.state = (PostpViewState) ((IView) intFrame.getView()).getViewState();
      InfluenceLineVisualizable visualizable = this.state.getInfluenceLineViewState();

      visualizable.setElementLabel((String) comboBox4.getSelectedItem());
      visualizable.setSectionCoord(Double.parseDouble((String) comboBox3.getSelectedItem()));

      visualizable.setIsOn(true);
      visualizable.setKeyValues(((InnerListInfluenceLineModel) selectedValuesList.getModel()).toList(((InnerListInfluenceLineModel) selectedValuesList.getModel()).getStrings()));
      visualizable.setDiagramSize(pixelSize);
      visualizable.setDiagramOnOff(true);
      ((IView) intFrame.getView()).getDrawingArea().recompose();
    }
  }

  /**
   * The method return the postpModel.
   * @return the postpModel.
   */
  public PostpModel getPostpModel() {
    return postpModel;
  }

  /**
   * Set the postpModel to postpModel.
   * @param postpModel the postpModel to set
   */
  public void setPostpModel(PostpModel postpModel) {
    this.postpModel = postpModel;
  }

  /**
   * getKeysElmLabelsList.
   * @return Labels of elements which contains at least one sections of interest.
   */
  public String[] getKeysElmLabelsList() {
    return keysElmLabelsList;
  }

  /**
   * Sets labels of elements which contains at least one sections of interest.
   * @param keysElmLabelsList labels list.
   */
  public void setKeysElmLabelsList(String[] keysElmLabelsList) {
    this.keysElmLabelsList = keysElmLabelsList;
  }

  /**
   * getKeysNodesList.
   * @return Nodes labels list.
   */
  public String[] getKeysNodesList() {
    return keysNodesList;
  }

  /**
   * Sets keysNodesList.
   * @param keysNodesList nodes labels list
   */
  public void setKeysNodesList(String[] keysNodesList) {
    this.keysNodesList = keysNodesList;
  }

  /**
   * Returns Sections of interest.
   * @return Sections of interest.
   */
  public String[] getKeysSectionsList() {
    return keysSectionsList;
  }

  /**
   * setKeysSectionsList.
   * @param keysSectionsList sections.
   */
  public void setKeysSectionsList(String[] keysSectionsList) {
    this.keysSectionsList = keysSectionsList;
  }

  /**
   * getSectionsMap.
   * @return sections map.
   */
  public HashMap<String, String[]> getSectionsMap() {
    return sectionsMap;
  }

  /**
   * setSectionsMap.
   * @param sectionMap sections map.
   */
  public void setSectionsMap(HashMap<String, String[]> sectionMap) {
    this.sectionsMap = sectionMap;
  }

  /**
   * A class to specialize a abstract list.
   * @author Samuel Silva Penna
   */
  class InnerListInfluenceLineModel extends AbstractListModel<Object> {

    private static final long serialVersionUID = 0L;

    private String[] strings = {};

    /**
     * The constructor of this class.
     * @param strings strings.
     */
    public InnerListInfluenceLineModel(String[] strings) {
      this.strings = strings;
    }

    /**
     * The constructor of this class.
     */
    public InnerListInfluenceLineModel() {

    }

    /**
     * add.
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
     * remove.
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
     * toList.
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
     * toArray.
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
     * getElementAt.
     * @param index index.
     * @return length.
     */
    public Object getElementAt(int index) {
      return strings[index];
    }

    /**
     * getSize.
     * @return length.
     */
    public int getSize() {
      return strings.length;
    }

    /**
     * The method return the strings.
     * @return the strings.
     */
    public String[] getStrings() {
      return strings;
    }

    /**
     * Set the strings to strings.
     * @param strings the strings to set
     */
    public void setStrings(String[] strings) {
      this.strings = strings;
    }

  }

}