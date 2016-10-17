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

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.swing.AbstractListModel;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;

/**
 * @author spenna
 *
 */
public class InfluenceLineTextValues extends JFrame {

  /**
   * 
   */
  private static final long serialVersionUID = 1L;
  private JPanel contentPane;
  // private String[] sectionsEffortsList;
  // private String[] selectedEffortsList;
  private HashMap<String, String[]> sectionsMap = new HashMap<String, String[]>();
  private InnerListInfluenceLineModel listModel = new InnerListInfluenceLineModel();
  private InnerListInfluenceLineModel selectedListModel = new InnerListInfluenceLineModel();
  private JList<Object> selectedSectionsList = new JList<Object>();
  private final JList<Object> sectionList = new JList<Object>();

  /**
   * @param sectionsMap sections.
   */
  public InfluenceLineTextValues(HashMap<String, String[]> sectionsMap) {
    this.sectionsMap = sectionsMap;
    initComponents();
  }

  /**
   * Create the frame.
   */
  /**
   * 
   * 
   */
  /**
   * 
   */
  /**
   * 
   */
  @SuppressWarnings({ "unchecked", "rawtypes" })
  public void initComponents() {
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    setBounds(100, 100, 449, 312);
    contentPane = new JPanel();
    contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
    contentPane.setLayout(null);
    setContentPane(contentPane);

    JPanel panel = new JPanel();
    contentPane.add(panel, BorderLayout.CENTER);

    JScrollPane sectionListScrollPane = new JScrollPane();
    sectionList.setBackground(Color.BLACK);
    sectionList.setForeground(Color.green);
    sectionListScrollPane.setBounds(12, 42, 142, 178);
    sectionListScrollPane.setViewportView(sectionList);
    contentPane.add(sectionListScrollPane);

    selectedSectionsList.setModel(selectedListModel);
    selectedSectionsList.setBackground(Color.BLACK);
    selectedSectionsList.setForeground(Color.green);
    selectedSectionsList.setBounds(295, 42, 141, 178);
    contentPane.add(selectedSectionsList);

    JButton btnNewButton = new JButton("Copy >>");
    btnNewButton.setBounds(166, 52, 117, 25);
    btnNewButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent evt) {
        copy();
      }
    });
    contentPane.add(btnNewButton);

    JButton button = new JButton("<< Remove");
    button.setBounds(166, 89, 117, 25);
    button.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent evt) {
        remove();
      }
    });
    contentPane.add(button);

    JButton btnView = new JButton("View");
    btnView.setBounds(166, 182, 117, 25);
    contentPane.add(btnView);

    final JComboBox comboBox = new JComboBox();
    comboBox.setBackground(Color.WHITE);
    comboBox.setBounds(12, 5, 142, 25);
    comboBox.setModel(new DefaultComboBoxModel((sectionsMap.keySet().toArray())));
    comboBox.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        String label = (String) comboBox.getSelectedItem();
        String[] sections = sectionsMap.get(label);
        listModel.setStrings(sections);
        sectionList.setModel(listModel);
        sectionList.updateUI();
      }
    });
    contentPane.add(comboBox);

    JButton btnNewButton1 = new JButton("Cancel");
    btnNewButton1.setBounds(319, 247, 117, 25);
    contentPane.add(btnNewButton1);

    JButton btnOk = new JButton("Ok");
    btnOk.setBounds(200, 247, 117, 25);
    contentPane.add(btnOk);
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
    List<Object> selectedValues = this.sectionList.getSelectedValuesList();
    String[] choices = new String[selectedValues.size()];
    for (int i = 0; i < selectedValues.size(); i++) {
      choices[i] = (String) selectedValues.get(i);
    }
    selectedListModel = new InnerListInfluenceLineModel();
    selectedListModel.add(((InnerListInfluenceLineModel) selectedSectionsList.getModel()).getStrings());
    for (int i = 0; i < selectedValues.size(); i++) {
      selectedListModel.add(choices);
    }
    selectedSectionsList.setModel(selectedListModel);
  }

  /**
   * Copy the selected values of the valuesList to the selectedValuesList.
   */
  private void remove() {
    List<Object> selectedValues = this.selectedSectionsList.getSelectedValuesList();
    String[] choices = new String[selectedValues.size()];
    for (int i = 0; i < selectedValues.size(); i++) {
      choices[i] = (String) selectedValues.get(i);
    }
    InnerListInfluenceLineModel temp = (InnerListInfluenceLineModel) this.selectedSectionsList.getModel();
    temp.remove(choices);
    selectedListModel = new InnerListInfluenceLineModel(temp.getStrings());
    selectedSectionsList.setModel(selectedListModel);
  }

  // public String[] getSectionsEffortsList() {
  // return sectionsEffortsList;
  // }
  //
  // public void setSectionsEffortsList(String[] keysEffortsList) {
  // this.sectionsEffortsList = keysEffortsList;
  // }

  /**
   * @return sections.
   */
  public HashMap<String, String[]> getSectionsMap() {
    return sectionsMap;
  }

  /**
   * @param sectionsMap sections.
   */
  public void setSectionsMap(HashMap<String, String[]> sectionsMap) {
    this.sectionsMap = sectionsMap;
  }

  /**
   * A class to specialize a abstract list.
   * 
   * @author Samuel Silva Penna
   */
  class InnerListInfluenceLineModel extends AbstractListModel<Object> {

    private static final long serialVersionUID = 0L;

    private String[] strings = {};

    /**
     * The constructor of this class.
     * 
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
    public Object getElementAt(int index) {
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
}