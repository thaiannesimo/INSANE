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
import br.ufmg.dees.insane.commons.view.ModelList;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.model.postp.PostpModel;
import br.ufmg.dees.insane.model.postp.StepPostp;
import br.ufmg.dees.insane.ui.rich.postp.GeneralInternalInterfacePostp;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JInternalFrame;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

/**
 * A class representing creation dialog on screen.<br>
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since september 2004
 */
public class ModelSelectionDialog extends JDialog {

  private static final long serialVersionUID = 1L;

  private final ResourceBundle bundle;
  private final InsaneInterface owner;
  private final JPanel modelPane = new JPanel();
  private final JPanel buttonPane = new JPanel();
  private final JPanel okButtonPane = new JPanel();
  private final ModelSelectionDialog thisDialog = this;
  private JList<String> panelList;
  private JButton viewButton;
  private JButton closeButton;
  private JButton delButton;
  private JButton okButton;
  private JScrollPane scroll;
  private String[] keysList;
  private PostpModel postpModel;

  /**
   * Constructor method, calling super with the specific title.
   * 
   * @param parent The parent of the class.
   * @see gui.Interface
   */
  public ModelSelectionDialog(InsaneInterface parent) {
    this.owner = parent;
    keysList = new String[ModelList.getModelList().size()];
    for (int i = 0; i < keysList.length; i++) {
      keysList[i] = (String) (ModelList.getModelList().keySet().toArray()[i]);
    }
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.ui.rich.postp.langpack.UiRichPostp", owner.getLocale());
    this.init();
  }

  /**
   * Initializes the dialog.
   */
  public void init() {

    this.setTitle(bundle.getString("dlgModelSelectionTitle"));
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    // Sets up the grid panel
    JPanel mainPane = new JPanel();
    mainPane.setLayout(new BoxLayout(mainPane, BoxLayout.Y_AXIS));
    mainPane.add(modelPane);
    modelPane.setLayout(new GridLayout(1, 2, 2, 2));
    modelPane.setPreferredSize(new Dimension(300, 300));
    modelPane.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createTitledBorder(bundle.getString("dlgModelSelectionBorder")),
        BorderFactory.createEmptyBorder(2, 2, 2, 2)));

    panelList = new JList<String>(keysList);
    panelList.setSize(200, 300);
    panelList.setBackground(Color.BLACK);
    panelList.setForeground(Color.GREEN);
    panelList.setVisibleRowCount(5);
    panelList.setFixedCellHeight(20);
    panelList.setFixedCellWidth(300);
    panelList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    panelList.setAutoscrolls(true);

    scroll = new JScrollPane(panelList);

    modelPane.add(scroll);

    mainPane.add(buttonPane);
    buttonPane.setLayout(new GridLayout(1, 3, 1, 1));
    buttonPane.setPreferredSize(new Dimension(300, 30));
    viewButton = new JButton(bundle.getString("dlgModelSelectionView"));
    closeButton = new JButton(bundle.getString("dlgModelSelectionClose"));
    delButton = new JButton(bundle.getString("dlgModelSelectionDelete"));
    viewButton.setSize(new Dimension(100, 30));
    closeButton.setSize(new Dimension(100, 30));
    delButton.setSize(new Dimension(100, 30));
    buttonPane.add(viewButton);
    buttonPane.add(closeButton);
    buttonPane.add(delButton);

    JPanel emptyPane = new JPanel();
    emptyPane.setSize(new Dimension(300, 10));
    emptyPane.setPreferredSize(new Dimension(300, 10));
    mainPane.add(emptyPane);

    mainPane.add(okButtonPane);
    okButtonPane.setLayout(new BoxLayout(okButtonPane, BoxLayout.X_AXIS));
    okButtonPane.setPreferredSize(new Dimension(10, 30));
    okButton = new JButton(bundle.getString("dlgOK1"));
    okButton.setPreferredSize(new Dimension(100, 30));
    okButton.setSize(new Dimension(100, 30));
    okButtonPane.add(okButton);

    getContentPane().add(mainPane);

    viewButton.addActionListener(new ActionListener() {
      @SuppressWarnings("deprecation")
      public void actionPerformed(ActionEvent event) {
        if (panelList.getSelectedValues().length != 0) {
          postpModel = (PostpModel) (ModelList.getModelList().get(panelList.getSelectedValues()[0]));
          GeneralInternalInterfacePostp newIntFrame = new GeneralInternalInterfacePostp();
          newIntFrame.validate();
          newIntFrame.setPostpModel(postpModel);
          newIntFrame.setModel(((StepPostp) postpModel.getModelList().get(0)).getModel());
          newIntFrame.setTitle(postpModel.getLabel());
          owner.addInternalFrame(newIntFrame);
          newIntFrame.toFront();
          ((IView) newIntFrame.getView()).getController().fit();
        } else {
          String message = bundle.getString("dlgError4");
          JOptionPane.showMessageDialog(owner, message, bundle.getString("dlgErrorMessage4"),
              JOptionPane.ERROR_MESSAGE);
        }
      }
    });

    closeButton.addActionListener(new ActionListener() {

      @SuppressWarnings("deprecation")
      public void actionPerformed(ActionEvent event) {
        if (panelList.getSelectedValues().length != 0) {
          ArrayList<JInternalFrame> intFramesTemp = new ArrayList<JInternalFrame>();
          for (int i = 0; i < owner.getDesktop().getAllFrames().length; i++) {
            if (!((GeneralInternalInterfacePostp) owner.getDesktop().getAllFrames()[i]).getPostpModel().getLabel()
                .equals(panelList.getSelectedValues()[0])) {
              intFramesTemp.add(owner.getDesktop().getAllFrames()[i]);
            }
          }
          owner.getDesktop().removeAll();
          for (int i = 0; i < intFramesTemp.size(); i++) {
            owner.getDesktop().add(intFramesTemp.get(i));
          }
          owner.getDesktop().repaint();
        } else {
          String message = bundle.getString("dlgError4");
          JOptionPane.showMessageDialog(owner, message, bundle.getString("dlgErrorMessage4"),
              JOptionPane.ERROR_MESSAGE);
        }
      }
    });

    delButton.addActionListener(new ActionListener() {

      @SuppressWarnings("deprecation")
      public void actionPerformed(ActionEvent event) {
        if (panelList.getSelectedValues().length != 0) {
          ArrayList<JInternalFrame> intFramesTemp = new ArrayList<JInternalFrame>();
          for (int i = 0; i < owner.getDesktop().getAllFrames().length; i++) {
            System.out.println(
                ((GeneralInternalInterfacePostp) owner.getDesktop().getAllFrames()[0]).getPostpModel().getLabel());
            System.out.println(((String) panelList.getSelectedValues()[0]));
            if (!((GeneralInternalInterfacePostp) owner.getDesktop().getAllFrames()[i]).getPostpModel().getLabel()
                .equals(panelList.getSelectedValues()[0])) {
              intFramesTemp.add(owner.getDesktop().getAllFrames()[i]);
            }
          }
          owner.getDesktop().removeAll();
          for (int i = 0; i < intFramesTemp.size(); i++) {
            owner.getDesktop().add(intFramesTemp.get(i));
          }
          owner.getDesktop().repaint();

          ModelList.getModelList().remove(panelList.getSelectedValues()[0]);
          keysList = new String[ModelList.getModelList().size()];
          for (int i = 0; i < keysList.length; i++) {
            keysList[i] = (String) (ModelList.getModelList().keySet().toArray()[i]);
          }
          panelList.setListData(keysList);
          panelList.repaint();
        } else {
          // String message = bundle.getString("dlgError4");
          // JOptionPane.showMessageDialog(owner, message,
          // bundle.getString("dlgErrorMessage4"), JOptionPane.ERROR_MESSAGE);
          JOptionPane.showMessageDialog(thisDialog, "Selecionar um modelo", "Erro", JOptionPane.ERROR_MESSAGE);
        }
      }
    });

    okButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        close();
      }
    });

    this.setSize(new Dimension(300, 370));
    this.setLocationRelativeTo(this.owner);
    this.setResizable(false);
    // this.setAlwaysOnTop(true);
    this.setVisible(true);

  }

  /**
   * Closes the dialog.
   */
  public void close() {
    this.dispose();
  }

  /**
   * Show the dialog.
   * 
   * @return An integer.
   */
  /*
   * public int showDialog() { return super.showDialog(owner,
   * bundle.getString("dlgModelSelectionTitle")); }
   */

  /**
   * This method is executed on OK button click.
   */
  /*
   * @Override public void approvedPerform() { try {
   * 
   * } catch (Exception err) { Toolkit.getDefaultToolkit().beep();
   * this.setVisible(false); } }
   */

}
