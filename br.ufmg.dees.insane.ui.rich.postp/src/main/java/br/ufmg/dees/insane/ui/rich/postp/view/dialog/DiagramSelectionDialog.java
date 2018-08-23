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
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import javax.swing.AbstractListModel;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.WindowConstants;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/**
 * A dialog to select diagrams to show.
 * 
 * @author Samuel Silva Penna
 */
public class DiagramSelectionDialog extends JDialog {

  private static final long serialVersionUID = 1L;

  // Variables declaration - do not modify
  private JButton copyButton;
  private JButton removeButton;
  private JButton viewButton;
  private JButton scaleButton;
  private JButton cancelButton;
  private JButton okButton;
  private JButton resetButton;
  private JButton replaceButton;
  private JList<String> valuesList;
  private JList<String> selectedValuesList;
  private JPanel mainPanel;
  private JPanel valuesPanel;
  private JPanel selectedValueListPanel;
  private JPanel diagramSizePanel;
  private JScrollPane valueListScrollPane;
  private JScrollPane selectedValuesListScrollPane;
  private JSlider diagramSizeSlider;
  private JCheckBox fillOnOffJCheckBox;
  private JCheckBox valuesOnOffJCheckBox;
  private JCheckBox lineOnOffJCheckBox;
  private JCheckBox openNewWindowJCheckBox;
  // End of variables declaration
  private PostpViewState state;
  private PostpModel postpModel;
  // private StepPostp stepPostp;
  private GeneralInternalInterfacePostp intFrame;
  private String[] keysList;
  private int pixelSize;
  private InnerListModel listModel = new InnerListModel();

  private HalfEdgeDataStructure model;

  /**
   * The constructor of this class.
   * 
   * @param parent The parent interface.
   * @param keys The keys.
   */
  public DiagramSelectionDialog(GeneralInternalInterfacePostp parent, String[] keys) {
    this.intFrame = parent;
    this.postpModel = this.intFrame.getPostpModel();
    this.model = ((GeneralInternalInterfacePostp) this.intFrame).getModel();

    this.setTitle("Contours Range");
    this.keysList = new String[keys.length + 1];
    for (int i = 0; i < this.keysList.length - 1; i++) {
      this.keysList[i] = keys[i];
    }
    this.keysList[keysList.length - 1] = "";
    this.intFrame = parent;
    this.state = (PostpViewState) ((IView) parent.getView()).getViewState();
    // this.bundle =
    // ResourceBundle.getBundle("UiRichPostp",
    // parent.getOwner().getLocale());
    // initComponents();
    // setUp();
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
   * The constructor of this class.
   * 
   * @param parent parent.
   * @param modal boolean.
   */
  public DiagramSelectionDialog(Frame parent, boolean modal) {
    super(parent, modal);
    initComponents();
  }

  /**
   * Initializes the dialog.
   */
  private void initComponents() {
    this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    this.setTitle(" - " + this.intFrame.getPostpModel().getLabel());
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    mainPanel = new JPanel();
    selectedValueListPanel = new JPanel();
    selectedValuesListScrollPane = new JScrollPane();
    selectedValuesList = new JList<String>();
    copyButton = new JButton();
    removeButton = new JButton();
    viewButton = new JButton();
    scaleButton = new JButton();
    cancelButton = new JButton();
    okButton = new JButton();
    valuesPanel = new JPanel();
    valueListScrollPane = new JScrollPane();
    valuesList = new JList<String>();
    resetButton = new JButton();
    replaceButton = new JButton();
    diagramSizePanel = new JPanel();
    diagramSizeSlider = new JSlider();
    fillOnOffJCheckBox = new JCheckBox();
    valuesOnOffJCheckBox = new JCheckBox();
    lineOnOffJCheckBox = new JCheckBox();
    openNewWindowJCheckBox = new JCheckBox();

    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    getContentPane().setLayout(new GridLayout());

    Dimension dim = new Dimension(465, 325);
    this.setSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);
    this.setPreferredSize(dim);
    this.setResizable(false);
    this.setLocationRelativeTo(this.intFrame);
    this.setAlwaysOnTop(true);

    mainPanel.setLayout(null);

    valuesPanel.setBorder(BorderFactory.createTitledBorder(""));
    valuesPanel.setLayout(new GridLayout());

    valuesList = new JList<String>(keysList);
    valuesList.setBackground(new Color(0, 0, 0));
    valuesList.setForeground(new Color(0, 255, 0));
    valueListScrollPane.setViewportView(valuesList);

    valuesPanel.add(valueListScrollPane);

    mainPanel.add(valuesPanel);
    valuesPanel.setBounds(10, 10, 150, 200);

    Font font = new Font("Arial", Font.PLAIN, 10);
    JLabel cpLabel = new JLabel(">> Copy >>");
    cpLabel.setFont(font);
    copyButton.setFont(font);
    copyButton.setText(cpLabel.getText());
    copyButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent evt) {
        copy();
      }
    });
    mainPanel.add(copyButton);
    copyButton.setBounds(175, 20, 110, 23);

    removeButton.setText("<< Remove <<");
    removeButton.setFont(font);
    removeButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent evt) {
        remove();
      }
    });
    mainPanel.add(removeButton);
    removeButton.setBounds(175, 60, 110, 23);

    resetButton.setText("Reset");
    resetButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent evt) {
        reset();
      }
    });
    mainPanel.add(resetButton);
    resetButton.setBounds(175, 100, 110, 23);

    replaceButton.setText("Replace");
    replaceButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent evt) {
        replace();
      }
    });
    mainPanel.add(replaceButton);
    replaceButton.setBounds(175, 140, 110, 23);

    viewButton.setText("View");
    viewButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent evt) {
        view();
      }
    });
    mainPanel.add(viewButton);
    viewButton.setBounds(175, 180, 110, 23);

    selectedValueListPanel.setBorder(BorderFactory.createTitledBorder(""));
    selectedValueListPanel.setLayout(new GridLayout());

    selectedValuesList.setModel(listModel);
    selectedValuesList.setBackground(new Color(0, 0, 0));
    selectedValuesList.setForeground(new Color(255, 153, 0));
    selectedValuesListScrollPane.setViewportView(selectedValuesList);

    selectedValueListPanel.add(selectedValuesListScrollPane);

    mainPanel.add(selectedValueListPanel);
    selectedValueListPanel.setBounds(300, 10, 150, 200);

    scaleButton.setText("Scale");
    scaleButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        new DeformedShapeScalesDialog((InsaneInterface) intFrame.getOwner(), state);
      }
    });
    mainPanel.add(scaleButton);
    scaleButton.setBounds(190, 230, 80, 25);

    diagramSizePanel.setBorder(BorderFactory.createTitledBorder("Diagram size:"));
    diagramSizePanel.setLayout(new GridLayout());
    diagramSizePanel.setBounds(10, 215, 150, 50);

    diagramSizeSlider.addChangeListener(new ChangeListener() {
      public void stateChanged(ChangeEvent e) {
        pixelSize = diagramSizeSlider.getValue();

        state.getDiagramViewState().setDiagramSize(pixelSize);
        ((IView) intFrame.getView()).getDrawingArea().recompose();
      }
    });

    diagramSizePanel.add(diagramSizeSlider);
    mainPanel.add(diagramSizePanel);

    cancelButton.setText("Cancel");
    cancelButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent evt) {
        close();
      }
    });
    mainPanel.add(cancelButton);
    cancelButton.setBounds(380, 230, 75, 25);

    okButton.setText("OK");
    okButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent evt) {
        view();
        close();
      }
    });
    mainPanel.add(okButton);
    okButton.setBounds(300, 230, 75, 25);

    JLabel fillOnOfLabel = new JLabel("Fill On/Off");
    fillOnOfLabel.setBounds(30, 270, 70, 25);
    mainPanel.add(fillOnOfLabel);
    mainPanel.add(fillOnOffJCheckBox);
    fillOnOffJCheckBox.setBounds(10, 270, 20, 25);
    
    JLabel valuesOnOfLabel = new JLabel("Values On/Off");
    valuesOnOfLabel.setBounds(30, 300, 70, 25);
    mainPanel.add(valuesOnOfLabel);
    mainPanel.add(valuesOnOffJCheckBox);
    valuesOnOffJCheckBox.setBounds(10, 300, 20, 25);

    JLabel lineOnOfLabel = new JLabel("Line On/Off");
    lineOnOfLabel.setBounds(125, 270, 70, 25);
    mainPanel.add(lineOnOfLabel);
    mainPanel.add(lineOnOffJCheckBox);
    lineOnOffJCheckBox.setBounds(105, 270, 20, 25);

    JLabel label = new JLabel("Open in a new Window");
    label.setBounds(220, 270, 170, 25);
    mainPanel.add(label);
    mainPanel.add(openNewWindowJCheckBox);
    openNewWindowJCheckBox.setBounds(200, 270, 20, 25);

    getContentPane().add(mainPanel);

    pack();

    this.setVisible(true);
    this.repaint();

  } // </editor-fold>

  /**
   * Close the dialog.
   */
  public void close() {
    this.dispose();
  }

  /**
   * Copy the selected values of the valuesList to the selectedValuesList.
   */
  @SuppressWarnings("deprecation")
  private void copy() {
    Object[] selectedValues = this.valuesList.getSelectedValues();
    String[] choices = new String[selectedValues.length];
    for (int i = 0; i < selectedValues.length; i++) {
      choices[i] = (String) selectedValues[i];
    }
    listModel = new InnerListModel();
    listModel.add(((InnerListModel) selectedValuesList.getModel()).getStrings());
    for (int i = 0; i < selectedValues.length; i++) {

      listModel.add(choices);
    }
    selectedValuesList.setModel(listModel);
  }

  /**
   * Replace the selected values of the valuesList to the selectedValuesList.
   */
  @SuppressWarnings("deprecation")
  private void replace() {
    Object[] selectedValues = this.valuesList.getSelectedValues();
    String[] choices = new String[selectedValues.length];
    for (int i = 0; i < selectedValues.length; i++) {
      choices[i] = (String) selectedValues[i];
    }
    listModel = new InnerListModel(choices);
    selectedValuesList.setModel(listModel);
    view();
  }

  /**
   * Copy the selected values of the valuesList to the selectedValuesList.
   */
  @SuppressWarnings("deprecation")
  private void remove() {
    Object[] selectedValues = this.selectedValuesList.getSelectedValues();
    String[] choices = new String[selectedValues.length];
    for (int i = 0; i < selectedValues.length; i++) {
      choices[i] = (String) selectedValues[i];
    }
    InnerListModel temp = (InnerListModel) this.selectedValuesList.getModel();
    temp.remove(choices);
    listModel = new InnerListModel(temp.getStrings());
    selectedValuesList.setModel(listModel);
  }

  /**
   * Reset the valuesList.
   */
  private void reset() {
    listModel = new InnerListModel();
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
      DiagramVisualizable visualizable = this.state.getDiagramViewState();
      // InfluenceLineVisualizable visualizable =
      // this.state.getInfluenceLineViewState();

      visualizable.setKeyValues(((InnerListModel) selectedValuesList.getModel())
          .toList(((InnerListModel) selectedValuesList.getModel()).getStrings()));
      visualizable.setDiagramSize(pixelSize);
      visualizable.setDiagramOnOff(true);
      visualizable.setLineOn(this.lineOnOffJCheckBox.isSelected());
      visualizable.setFillOn(this.fillOnOffJCheckBox.isSelected());
      visualizable.setValuesOn(this.valuesOnOffJCheckBox.isSelected());
      ((IView) intFrame.getView()).getDrawingArea().recompose();
    } else {
      this.state = (PostpViewState) ((IView) intFrame.getView()).getViewState();
      DiagramVisualizable visualizable = this.state.getDiagramViewState();

      // InfluenceLineVisualizable visualizable =
      // this.state.getInfluenceLineViewState();

      visualizable.setKeyValues(((InnerListModel) selectedValuesList.getModel())
          .toList(((InnerListModel) selectedValuesList.getModel()).getStrings()));
      visualizable.setDiagramSize(pixelSize);
      visualizable.setDiagramOnOff(true);
      visualizable.setLineOn(this.lineOnOffJCheckBox.isSelected());
      visualizable.setFillOn(this.fillOnOffJCheckBox.isSelected());
      visualizable.setValuesOn(this.valuesOnOffJCheckBox.isSelected());
      ((IView) intFrame.getView()).getDrawingArea().recompose();
    }
  }

  /**
   * Show the results.
   */
  private void setUp() {
    this.state = (PostpViewState) ((IView) intFrame.getView()).getViewState();
    DiagramVisualizable visualizable = this.state.getDiagramViewState();
    pixelSize = visualizable.getDiagramSize();
    diagramSizeSlider.setValue(pixelSize);
    this.lineOnOffJCheckBox.setSelected(visualizable.isLineOn());
    this.fillOnOffJCheckBox.setSelected(visualizable.isFillOn());
    this.valuesOnOffJCheckBox.setSelected(visualizable.isValuesOn());
    if (visualizable.getKeyValues().size() != 0) {
      this.listModel = new InnerListModel();
      listModel.setStrings(listModel.toArray(visualizable.getKeyValues()));
      this.selectedValuesList.setModel(this.listModel);
    }
  }

  /**
   * The method return the state.
   * 
   * @return the state.
   */
  public PostpViewState getState() {
    return state;
  }

  /**
   * Set the state to state.
   * 
   * @param state the state to set
   */
  public void setState(PostpViewState state) {
    this.state = state;
  }

  /**
   * The method return the postpModel.
   * 
   * @return the postpModel.
   */
  public PostpModel getPostpModel() {
    return postpModel;
  }

  /**
   * Set the postpModel to postpModel.
   * 
   * @param postpModel the postpModel to set
   */
  public void setPostpModel(PostpModel postpModel) {
    this.postpModel = postpModel;
  }

  /**
   * Returns the model.
   * @return the model
   */
  public HalfEdgeDataStructure getModel() {
    return model;
  }

  /**
   * Sets the model.
   * @param model the model to set
   */
  public void setModel(HalfEdgeDataStructure model) {
    this.model = model;
  }

  /**
   * The method return the stepPostp.
   * 
   * @return the stepPostp.
   */
  // public StepPostp getStepPostp() {
  // return stepPostp;
  // }
  //
  // /**
  // * Set the stepPostp to stepPostp.
  // * @param stepPostp the stepPostp to set
  // */
  // public void setStepPostp(StepPostp stepPostp) {
  // this.stepPostp = stepPostp;
  // }

  /**
   * A class to specialize a abstract list.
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
    public String getElementAt(int index) {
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