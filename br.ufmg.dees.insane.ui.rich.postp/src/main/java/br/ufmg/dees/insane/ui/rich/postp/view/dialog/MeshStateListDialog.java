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
import br.ufmg.dees.insane.model.postp.PostpModel;
import br.ufmg.dees.insane.model.postp.StepPostp;
import br.ufmg.dees.insane.ui.rich.postp.GeneralInternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpView;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

/**
 * MeshStateListDialog class.
 * @author Samuel Penna, Roque Pitangueira
 * @since March 2007
 */
public class MeshStateListDialog extends JDialog {

  private static final long serialVersionUID = 1L;

  private final ResourceBundle bundle;
  private GeneralInternalInterfacePostp intFrame;
  private PostpViewState state;
  private PostpModel postpModel;
  private StepPostp stepPostp;

  private Container container;
  private GridBagLayout layout;
  private GridBagConstraints constraints;

  private JList<String> panelList;

  private JLabel label1;
  private JLabel label2;
  private JLabel label3;

  private JButton copyButton1;
  private JButton copyButton2;
  private JButton copyButton3;
  private JButton setScalesButton;
  private JButton viewButton;
  private JButton okButton;
  private JButton cancelButton;

  private JTextField textField1;
  private JTextField textField2;
  private JTextField textField3;

  private final JCheckBox openNewWindowCheckBox = new JCheckBox("Open In a New Window");

  private String[] keysList;

  private JScrollPane scroll;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param keys the keys
   */
  public MeshStateListDialog(GeneralInternalInterfacePostp parent, String[] keys) {
    this.intFrame = parent;
    this.keysList = new String[keys.length + 1];
    this.keysList = keys;
    this.keysList[keysList.length - 1] = "";
    this.state = (PostpViewState) ((PostpView) ((IView) this.intFrame.getView())).getViewState();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.ui.rich.postp.langpack.UiRichPostp",
        parent.getLocale());
    new Thread(new Runnable() {
      public void run() {
        init();
      }
    }).start();
    this.setTitle(bundle.getString("dlgMeshStateTitle"));
  }

  /**
   * This method is called from within the constructor to initialize the form.
   */
  public void init() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);
    this.setSize(675, 250);
    this.setLocationRelativeTo(intFrame.getOwner());

    container = this.getContentPane();
    this.setResizable(false);

    layout = new GridBagLayout();
    container.setLayout(layout);

    constraints = new GridBagConstraints();

    panelList = new JList<String>(keysList);
    panelList.setSize(100, 100);
    panelList.setBackground(Color.BLACK);
    panelList.setForeground(Color.GREEN);
    panelList.setVisibleRowCount(5);
    panelList.setFixedCellHeight(20);
    panelList.setFixedCellWidth(300);
    panelList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    panelList.setAutoscrolls(true);
    scroll = new JScrollPane(panelList);
    
    JPanel listPane = new JPanel();
    listPane.add(scroll);

    copyButton1 = new JButton(bundle.getString("dlgMeshStateCopy"));
    copyButton2 = new JButton(bundle.getString("dlgMeshStateCopy"));
    copyButton3 = new JButton(bundle.getString("dlgMeshStateCopy"));
    setScalesButton = new JButton(bundle.getString("dlgMeshStateScale"));
    viewButton = new JButton(bundle.getString("dlgMeshStateView"));
    okButton = new JButton(bundle.getString("dlgOK7"));
    cancelButton = new JButton(bundle.getString("dlgCancel7"));

    textField1 = new JTextField();
    textField1.setBackground(Color.BLACK);
    textField1.setForeground(Color.GREEN);
    textField1.setEditable(false);
    textField1.setPreferredSize(new Dimension(150, 20));
    textField2 = new JTextField();
    textField2.setBackground(Color.BLACK);
    textField2.setForeground(Color.GREEN);
    textField2.setEditable(false);
    textField2.setPreferredSize(new Dimension(150, 20));
    textField3 = new JTextField();
    textField3.setBackground(Color.BLACK);
    textField3.setForeground(Color.GREEN);
    textField3.setEditable(false);
    textField3.setPreferredSize(new Dimension(150, 20));
    label1 = new JLabel(bundle.getString("dlgMeshStateLabelX"));
    label2 = new JLabel(bundle.getString("dlgMeshStateLabelY"));
    label3 = new JLabel(bundle.getString("dlgMeshStateLabelZ"));

    openNewWindowCheckBox.setText(bundle.getString("dlgMeshStateOpenInNewWindow"));

    // adding scroll
    constraints.fill = GridBagConstraints.BOTH;
    addComponent(listPane, 0, 0, 4, 6);
    // adding vertical blank in scroll and buttons
    constraints.fill = GridBagConstraints.BOTH;
    addComponent(new JLabel("   "), 0, 5, 1, 6);
    // adding copyButton1
    constraints.fill = GridBagConstraints.BOTH;
    addComponent(copyButton1, 0, 6, 1, 1);
    // adding blanks
    constraints.fill = GridBagConstraints.BOTH;
    addComponent(new JLabel("   "), 1, 6, 1, 1);
    // adding copyButton2
    constraints.fill = GridBagConstraints.BOTH;
    addComponent(copyButton2, 2, 6, 1, 1);
    // adding espacos
    constraints.fill = GridBagConstraints.BOTH;
    addComponent(new JLabel("   "), 3, 6, 1, 1);
    // adding copyButton3
    constraints.fill = GridBagConstraints.BOTH;
    addComponent(copyButton3, 4, 6, 1, 1);
    // adding label1
    constraints.fill = GridBagConstraints.BOTH;
    addComponent(label1, 0, 7, 1, 1);
    // adding label2
    constraints.fill = GridBagConstraints.BOTH;
    addComponent(label2, 2, 7, 1, 1);
    // adding label3
    constraints.fill = GridBagConstraints.BOTH;
    addComponent(label3, 4, 7, 1, 1);
    // adding textField1
    constraints.fill = GridBagConstraints.BOTH;
    addComponent(textField1, 0, 8, 3, 1);
    // adding blanks
    constraints.fill = GridBagConstraints.BOTH;
    addComponent(new JLabel("  "), 1, 8, 1, 1);
    // adding textField2
    constraints.fill = GridBagConstraints.BOTH;
    addComponent(textField2, 2, 8, 3, 1);
    // adding blanks
    constraints.fill = GridBagConstraints.BOTH;
    addComponent(new JLabel("  "), 3, 8, 1, 1);
    // adding textField3
    constraints.fill = GridBagConstraints.BOTH;
    addComponent(textField3, 4, 8, 3, 1);
    // adding blanks
    constraints.fill = GridBagConstraints.BOTH;
    addComponent(new JLabel("  "), 7, 0, 1, 2);

    // adding checkBox
    constraints.fill = GridBagConstraints.BOTH;
    addComponent(openNewWindowCheckBox, 8, 0, 2, 1);
    // adding blanks
    constraints.fill = GridBagConstraints.BOTH;
    addComponent(new JLabel("  "), 9, 0, 1, 1);
    // adding JLabel Scales Settings
    constraints.fill = GridBagConstraints.BOTH;
    addComponent(new JLabel(bundle.getString("dlgMeshStateScaleSettings")), 10, 0, 1, 1);
    // adding setScalesButton
    constraints.fill = GridBagConstraints.BOTH;
    addComponent(setScalesButton, 10, 1, 1, 1);
    // adicionando blanks
    constraints.fill = GridBagConstraints.BOTH;
    addComponent(new JLabel(bundle.getString("dlgMeshStateScaleSettings")), 10, 2, 1, 1);
    // adding viewButton
    constraints.fill = GridBagConstraints.BOTH;
    addComponent(viewButton, 10, 3, 1, 1);
    // adding blanks
    constraints.fill = GridBagConstraints.BOTH;
    addComponent(new JLabel("  "), 10, 4, 1, 1);

    // adding blanks
    constraints.fill = GridBagConstraints.BOTH;
    addComponent(new JLabel("  "), 10, 5, 1, 1);
    // adding okButton
    constraints.fill = GridBagConstraints.BOTH;
    addComponent(okButton, 10, 8, 1, 1);
    // adding blanks
    constraints.fill = GridBagConstraints.BOTH;
    addComponent(new JLabel("   "), 10, 8, 1, 1);
    // adding cancelButton
    constraints.fill = GridBagConstraints.BOTH;
    addComponent(cancelButton, 10, 9, 1, 1);

    copyButton1.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        textField1.setText(addText(panelList));
      }
    });

    copyButton2.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        textField2.setText(addText(panelList));
      }
    });

    copyButton3.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        textField3.setText(addText(panelList));
      }
    });

    setScalesButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        new MeshStateScalesDialog((InsaneInterface) intFrame.getOwner(), state);
      }
    });

    viewButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        view();
      }
    });

    okButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        approvedPerform();
        close();
      }
    });

    cancelButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        close();
      }
    });

    this.setAlwaysOnTop(true);
    this.setVisible(true);
    this.repaint();

  }

  /**
   * The method return a selected text of a JList.
   * 
   * @param list the Jlist
   * @return the text selected
   */
  @SuppressWarnings("deprecation")
  public String addText(JList<String> list) {
    String text = "";

    for (int i = 0; i < list.getSelectedValues().length; i++) {
      text += ((String) list.getSelectedValues()[i]);
    }

    return text;
  }

  /**
   * The add a component into a container.
   * 
   * @param component the component
   * @param row the specified row
   * @param column the specified column
   * @param width the width
   * @param height the height
   */
  private void addComponent(Component component, int row, int column, int width, int height) {
    constraints.gridx = column;
    constraints.gridy = row;

    constraints.gridwidth = width;
    constraints.gridheight = height;

    layout.setConstraints(component, constraints);
    container.add(component);

  }

  /**
   * The method dispose the dialog.
   */
  public void close() {
    this.dispose();
  }

  /**
   * view method.
   */
  public void view() {
    this.state.setDeformedOn(true);
    this.state.getMeshVisualizable().setMeshStateOnOff(true);
    this.state.getEdgeStateVisualizable().setIsOn(true);
    this.state.getFaceStateVisualizable().setIsOn(true);
    this.state.getVertexStateVisualizable().setIsOn(false);
    this.state.getMeshVisualizable().setXKey(this.textField1.getText());
    this.state.getMeshVisualizable().setYKey(this.textField2.getText());
    this.state.getMeshVisualizable().setZKey(this.textField3.getText());
    ((IView) ((IView) this.intFrame.getView())).getDrawingArea().recompose();
  }

  /**
   * Show a err message.
   * 
   * @param event the event
   */
  public void showErrMessage(ActionEvent event) {
    JOptionPane.showMessageDialog(this, "Set the X and Y fields at least!", "Error Message", JOptionPane.ERROR_MESSAGE);
  }

  /**
   * The method executes the dialog actions.
   */
  public void approvedPerform() {
    this.state.setDeformedOn(true);
    if (this.openNewWindowCheckBox.isSelected()) {
      GeneralInternalInterfacePostp intFrame = new GeneralInternalInterfacePostp();
      intFrame.validate();
      intFrame.setPostpModel(this.postpModel);
      intFrame.setModel(((StepPostp) this.postpModel.getModelList().get(0)).getModel());
      intFrame.setTitle(postpModel.getLabel());
      this.intFrame.getOwner().addInternalFrame(intFrame);
      intFrame.toFront();
      this.state = (PostpViewState) ((PostpView) ((IView) this.intFrame.getView())).getViewState();
      this.state.setDeformedOn(true);
      this.state.getMeshVisualizable().setMeshStateOnOff(true);
      this.state.getEdgeStateVisualizable().setIsOn(true);
      this.state.getFaceStateVisualizable().setIsOn(true);
      this.state.getMeshVisualizable().setXKey(this.textField1.getText());
      this.state.getMeshVisualizable().setYKey(this.textField2.getText());
      this.state.getMeshVisualizable().setZKey(this.textField3.getText());
      ((IView) ((IView) this.intFrame.getView())).getDrawingArea().recompose();
    } else {
      this.state.setDeformedOn(true);
      this.state.getMeshVisualizable().setMeshStateOnOff(true);
      this.state.getEdgeStateVisualizable().setIsOn(true);
      this.state.getFaceStateVisualizable().setIsOn(true);
      this.state.getMeshVisualizable().setXKey(this.textField1.getText());
      this.state.getMeshVisualizable().setYKey(this.textField2.getText());
      this.state.getMeshVisualizable().setZKey(this.textField3.getText());
      ((IView) ((IView) this.intFrame.getView())).getDrawingArea().recompose();
    }
  }

  /**
   * The method return the intFrame.
   * 
   * @return Returns The intFrame.
   */
  public JInternalFrame getIntFrame() {
    return intFrame;
  }

  /**
   * The method return the postpModel.
   * 
   * @return Returns The postpModel.
   */
  public PostpModel getPostpModel() {
    return postpModel;
  }

  /**
   * The method set the field postpModel from the parameter postpModel.
   * 
   * @param postpModel The postpModel to set.
   */
  public void setPostpModel(PostpModel postpModel) {
    this.postpModel = postpModel;
  }

  /**
   * The method return the stePostp.
   * 
   * @return Returns The stePostp.
   */
  public StepPostp getStePostp() {
    return stepPostp;
  }

  /**
   * The method set the field stePostp from the parameter stePostp.
   * 
   * @param stePostp The stePostp to set.
   */
  public void setStePostp(StepPostp stePostp) {
    this.stepPostp = stePostp;
  }

}
