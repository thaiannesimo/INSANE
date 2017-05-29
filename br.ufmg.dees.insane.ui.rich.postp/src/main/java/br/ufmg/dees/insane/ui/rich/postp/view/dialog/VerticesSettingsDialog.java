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

import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.visualizable.VertexStateVisualizable;
import br.ufmg.dees.insane.commons.visualizable.VertexVisualizable;
import br.ufmg.dees.insane.ui.rich.postp.GeneralInternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JColorChooser;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

/**
 * This class represents a dialog to set the vertices properties.
 * 
 * @author Samuel Silva Penna
 * @since March 2006.
 */
public class VerticesSettingsDialog extends JDialog {

  private static final long serialVersionUID = 1L;

  // Variables declaration - do not modify
  private final ResourceBundle bundle;
  private JButton verticesColorChooseButton;
  private JButton verticesStateColorChooseButton;
  private JButton viewButton;
  private JButton cancelButton;
  private JButton okButton;
  private JButton fontColorChooseButton;
  private JCheckBox labelOnCheckBox;
  private JCheckBox labelOffCheckBox;
  private JCheckBox allWindowsCheckBox;
  private JCheckBox selectedWindowCheckBox;
  private JCheckBox coordsOnCheckBox;
  private JCheckBox coordsOffCheckBox;
  private JComboBox<Object> fontComboBox;
  private JComboBox<Object> fontSizeComboBox;
  private JLabel jLabel1;
  private JLabel jLabel2;
  private JLabel jLabel4;
  private JLabel jLabel5;
  private JLabel jLabel6;
  private JLabel jLabel7;
  private JLabel jLabel9;
  private JPanel labelSettingsPanel;
  private JPanel verticesPanel;
  private JPanel verticesStatePanel;
  private JRadioButton plainRadioButton;
  private JRadioButton italicRadioButton;
  private JRadioButton boldRadioButton;
  private JTextField markSizeTextField;
  private JTextField verticesColorField;
  private JTextField markStateSizeTextField;
  private JTextField verticesStateColorField;
  private JTextField fontColorField;
  // End of variables declaration

  private GeneralInternalInterfacePostp intFrame;
  private PostpViewState state;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public VerticesSettingsDialog(Frame parent, boolean modal) {
    super(parent, modal);
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.ui.rich.postp.langpack.UiRichPostp",
        intFrame.getOwner().getLocale());
    initComponents();
  }

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public VerticesSettingsDialog(GeneralInternalInterfacePostp parent, boolean modal) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.state = (PostpViewState) ((IView) this.intFrame.getView()).getViewState();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.ui.rich.postp.langpack.UiRichPostp",
        intFrame.getOwner().getLocale());
    initComponents();
  }

  /**
   * This method is called from within the constructor to initialize the form.
   */
  private void initComponents() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    this.setSize(new Dimension(470, 355));
    this.setPreferredSize(new Dimension(470, 355));
    this.setMaximumSize(new Dimension(470, 355));
    this.setMinimumSize(new Dimension(470, 355));

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgVerticesSettingsTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    labelSettingsPanel = new JPanel();
    jLabel1 = new JLabel();
    jLabel2 = new JLabel();
    fontComboBox = new JComboBox<Object>();
    fontSizeComboBox = new JComboBox<Object>();
    plainRadioButton = new JRadioButton();
    italicRadioButton = new JRadioButton();
    boldRadioButton = new JRadioButton();
    labelOnCheckBox = new JCheckBox();
    labelOffCheckBox = new JCheckBox();
    fontColorField = new JTextField();
    fontColorChooseButton = new JButton();
    jLabel9 = new JLabel();
    coordsOnCheckBox = new JCheckBox();
    coordsOffCheckBox = new JCheckBox();
    verticesPanel = new JPanel();
    jLabel4 = new JLabel();
    jLabel5 = new JLabel();
    markSizeTextField = new JTextField();
    verticesColorChooseButton = new JButton();
    verticesColorField = new JTextField();
    allWindowsCheckBox = new JCheckBox();
    selectedWindowCheckBox = new JCheckBox();
    viewButton = new JButton();
    okButton = new JButton();
    cancelButton = new JButton();
    verticesStatePanel = new JPanel();
    jLabel6 = new JLabel();
    jLabel7 = new JLabel();
    markStateSizeTextField = new JTextField();
    verticesStateColorChooseButton = new JButton();
    verticesStateColorField = new JTextField();

    getContentPane().setLayout(null);

    // Label SettingsPanel
    labelSettingsPanel.setLayout(null);
    labelSettingsPanel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgVerticesSettingsBorder1"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));

    jLabel1.setText(bundle.getString("dlgVerticesSettingsFont"));
    jLabel1.setFont(new Font("Arial", 0, 11));
    labelSettingsPanel.add(jLabel1);
    jLabel1.setBounds(10, 20, 30, 25);

    fontComboBox
        .setModel(new DefaultComboBoxModel<Object>(new String[] { "Arial", "Monospaced", "SansSerif", "Time" }));
    fontComboBox.setSelectedItem(this.state.getVertexVisualizable().getLabelFontType());
    fontComboBox.setFont(new Font("Arial", 0, 12));
    labelSettingsPanel.add(fontComboBox);
    fontComboBox.setBounds(55, 20, 140, 25);

    jLabel2.setText(bundle.getString("dlgVerticesSettingsSize"));
    jLabel2.setFont(new Font("Arial", 0, 11));
    labelSettingsPanel.add(jLabel2);
    jLabel2.setBounds(225, 20, 55, 25);

    fontSizeComboBox
        .setModel(new DefaultComboBoxModel<Object>(new String[] { "2", "4", "6", "8", "10", "12", "16", "18" }));
    fontSizeComboBox.setSelectedItem(this.state.getVertexVisualizable().getLabelSize() + "");
    fontSizeComboBox.setFont(new Font("Arial", Font.PLAIN, 12));
    fontSizeComboBox.setEditable(true);
    labelSettingsPanel.add(fontSizeComboBox);
    fontSizeComboBox.setBounds(280, 20, 80, 25);

    plainRadioButton.setText(bundle.getString("dlgVerticesSettingsPlain"));
    plainRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    plainRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    plainRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (plainRadioButton.isSelected()) {
          boldRadioButton.setSelected(false);
        } else {
          boldRadioButton.setSelected(true);
        }
      }
    });
    plainRadioButton.setMargin(new Insets(0, 0, 0, 0));
    labelSettingsPanel.add(plainRadioButton);
    plainRadioButton.setBounds(10, 60, 50, 20);

    italicRadioButton.setText(bundle.getString("dlgVerticesSettingsItalic"));
    italicRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    italicRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    italicRadioButton.setMargin(new Insets(0, 0, 0, 0));
    labelSettingsPanel.add(italicRadioButton);
    italicRadioButton.setBounds(75, 60, 50, 20);

    boldRadioButton.setText(bundle.getString("dlgVerticesSettingsBold"));
    boldRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    boldRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    boldRadioButton.setMargin(new Insets(0, 0, 0, 0));
    boldRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (boldRadioButton.isSelected()) {
          plainRadioButton.setSelected(false);
        } else {
          plainRadioButton.setSelected(true);
        }
      }
    });
    labelSettingsPanel.add(boldRadioButton);
    boldRadioButton.setBounds(140, 60, 60, 20);

    if (this.state.getVertexVisualizable().getLabelStyle() == 0) {
      plainRadioButton.setSelected(true);
      boldRadioButton.setSelected(false);
      italicRadioButton.setSelected(false);
    }
    if (this.state.getVertexVisualizable().getLabelStyle() == 1) {
      plainRadioButton.setSelected(false);
      boldRadioButton.setSelected(true);
      italicRadioButton.setSelected(false);
    }
    if (this.state.getVertexVisualizable().getLabelStyle() == 2) {
      plainRadioButton.setSelected(true);
      boldRadioButton.setSelected(false);
      italicRadioButton.setSelected(true);
    }
    if (this.state.getVertexVisualizable().getLabelStyle() == 3) {
      plainRadioButton.setSelected(false);
      boldRadioButton.setSelected(true);
      italicRadioButton.setSelected(true);
    }

    labelOnCheckBox.setText(bundle.getString("dlgVerticesSettingsLabelOn"));
    labelOnCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
    labelOnCheckBox.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    labelOnCheckBox.setMargin(new Insets(0, 0, 0, 0));
    labelOnCheckBox.setSelected(this.state.getVertexVisualizable().isLabelOn());
    labelOnCheckBox.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (labelOnCheckBox.isSelected()) {
          labelOffCheckBox.setSelected(false);
        } else {
          labelOffCheckBox.setSelected(true);
        }
      }
    });
    labelSettingsPanel.add(labelOnCheckBox);
    labelOnCheckBox.setBounds(255, 70, 90, 20);

    labelOffCheckBox.setText(bundle.getString("dlgVerticesSettingsLabelOff"));
    labelOffCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
    labelOffCheckBox.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
    labelOffCheckBox.setMargin(new java.awt.Insets(0, 0, 0, 0));
    labelOffCheckBox.setSelected(!this.state.getVertexVisualizable().isLabelOn());
    labelOffCheckBox.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (labelOffCheckBox.isSelected()) {
          labelOnCheckBox.setSelected(false);
        } else {
          labelOnCheckBox.setSelected(true);
        }
      }
    });
    labelSettingsPanel.add(labelOffCheckBox);
    labelOffCheckBox.setBounds(355, 70, 90, 20);

    coordsOnCheckBox.setText(bundle.getString("dlgVerticesSettingsCoordsOn"));
    coordsOnCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
    coordsOnCheckBox.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    coordsOnCheckBox.setMargin(new Insets(0, 0, 0, 0));
    coordsOnCheckBox.setSelected(this.state.getVertexVisualizable().isCoordsOn());
    coordsOnCheckBox.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (coordsOnCheckBox.isSelected()) {
          coordsOffCheckBox.setSelected(false);
        } else {
          coordsOffCheckBox.setSelected(true);
        }
      }
    });
    labelSettingsPanel.add(coordsOnCheckBox);
    coordsOnCheckBox.setBounds(255, 100, 90, 20);

    coordsOffCheckBox.setText(bundle.getString("dlgVerticesSettingsCoordsOff"));
    coordsOffCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
    coordsOffCheckBox.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    coordsOffCheckBox.setMargin(new Insets(0, 0, 0, 0));
    coordsOffCheckBox.setSelected(!this.state.getVertexVisualizable().isCoordsOn());
    coordsOffCheckBox.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (coordsOffCheckBox.isSelected()) {
          coordsOnCheckBox.setSelected(false);
        } else {
          coordsOnCheckBox.setSelected(true);
        }
      }
    });
    labelSettingsPanel.add(coordsOffCheckBox);
    coordsOffCheckBox.setBounds(355, 100, 95, 20);

    fontColorField.setText("");
    fontColorField.setEditable(false);
    fontColorField.setBackground(this.state.getVertexVisualizable().getLabelColor());
    labelSettingsPanel.add(fontColorField);
    fontColorField.setBounds(155, 90, 80, 25);

    fontColorChooseButton.setText(bundle.getString("dlgVerticesSettingsChoose"));
    fontColorChooseButton.setFont(new Font("Arial", Font.PLAIN, 11));
    labelSettingsPanel.add(fontColorChooseButton);
    fontColorChooseButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        fontColorActionPerformed(e);
      }
    });
    fontColorChooseButton.setBounds(70, 90, 80, 25);

    jLabel9.setText(bundle.getString("dlgVerticesSettingsLabelColor"));
    jLabel9.setFont(new Font("Arial", Font.PLAIN, 11));
    labelSettingsPanel.add(jLabel9);
    jLabel9.setBounds(10, 90, 60, 25);

    getContentPane().add(labelSettingsPanel);
    labelSettingsPanel.setBounds(0, 0, 460, 130);

    // vertices SettingsPanel
    verticesPanel.setLayout(null);
    verticesPanel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgVerticesSettingsBorder2"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));

    jLabel5.setText(bundle.getString("dlgVerticesSettingsMarkSize"));
    jLabel5.setFont(new Font("Arial", 0, 11));
    verticesPanel.add(jLabel5);
    jLabel5.setBounds(10, 20, 100, 25);

    markSizeTextField.setText(this.state.getVertexVisualizable().getMarkSize() + "");
    markSizeTextField.setFont(new Font("Arial", 0, 12));
    verticesPanel.add(markSizeTextField);
    markSizeTextField.setBounds(115, 20, 60, 25);

    jLabel4.setText(bundle.getString("dlgVerticesSettingsVerticesColor"));
    jLabel4.setFont(new Font("Arial", 0, 11));
    verticesPanel.add(jLabel4);
    jLabel4.setBounds(210, 20, 70, 25);

    verticesColorChooseButton.setText(bundle.getString("dlgVerticesSettingsChoose"));
    verticesColorChooseButton.setFont(new Font("Arial", Font.PLAIN, 11));
    verticesPanel.add(verticesColorChooseButton);
    verticesColorChooseButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        verticesColorActionPerformed(e);
      }
    });
    verticesColorChooseButton.setBounds(285, 20, 80, 25);

    verticesColorField.setText("");
    verticesColorField.setEditable(false);
    verticesColorField.setBackground(this.state.getVertexVisualizable().getColor());
    verticesPanel.add(verticesColorField);
    verticesColorField.setBounds(370, 20, 80, 25);

    getContentPane().add(verticesPanel);
    verticesPanel.setBounds(0, 130, 460, 60);

    // verticesStatePanel
    verticesStatePanel.setLayout(null);
    verticesStatePanel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgVerticesSettingsBorder3"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new java.awt.Font("Arial", 0, 11)));

    jLabel7.setText(bundle.getString("dlgVerticesSettingsMarkSize"));
    jLabel7.setFont(new Font("Arial", Font.PLAIN, 11));
    verticesStatePanel.add(jLabel7);
    jLabel7.setBounds(10, 20, 100, 25);

    markStateSizeTextField.setText(this.state.getVertexStateVisualizable().getMarkSize() + "");
    markStateSizeTextField.setFont(new Font("Arial", Font.PLAIN, 12));
    verticesStatePanel.add(markStateSizeTextField);
    markStateSizeTextField.setBounds(115, 20, 60, 25);

    jLabel6.setText(bundle.getString("dlgVerticesSettingsVerticesStateColor"));
    jLabel6.setFont(new Font("Arial", Font.PLAIN, 11));
    verticesStatePanel.add(jLabel6);
    jLabel6.setBounds(210, 20, 70, 25);

    verticesStateColorChooseButton.setText(bundle.getString("dlgVerticesSettingsChoose"));
    verticesStateColorChooseButton.setFont(new Font("Arial", Font.PLAIN, 11));
    verticesStatePanel.add(verticesStateColorChooseButton);
    verticesStateColorChooseButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        verticesStateColorActionPerformed(e);
      }
    });
    verticesStateColorChooseButton.setBounds(285, 20, 80, 25);

    verticesStateColorField.setText("");
    verticesStateColorField.setEditable(false);
    verticesStateColorField.setBackground(this.state.getVertexStateVisualizable().getColor());
    verticesStatePanel.add(verticesStateColorField);
    verticesStateColorField.setBounds(370, 20, 80, 25);

    getContentPane().add(verticesStatePanel);
    verticesStatePanel.setBounds(0, 190, 460, 60);

    // Setting buttons
    allWindowsCheckBox.setText(bundle.getString("dlgVerticesSettingsModifyAll"));
    allWindowsCheckBox.setFont(new Font("Arial", 0, 11));
    allWindowsCheckBox.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    allWindowsCheckBox.setMargin(new Insets(0, 0, 0, 0));
    allWindowsCheckBox.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (allWindowsCheckBox.isSelected()) {
          selectedWindowCheckBox.setSelected(false);
        } else {
          selectedWindowCheckBox.setSelected(true);
        }
      }
    });
    getContentPane().add(allWindowsCheckBox);
    allWindowsCheckBox.setBounds(10, 250, 150, 25);

    selectedWindowCheckBox.setText(bundle.getString("dlgVerticesSettingsModifySelected"));
    selectedWindowCheckBox.setFont(new Font("Arial", 0, 11));
    selectedWindowCheckBox.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    selectedWindowCheckBox.setMargin(new Insets(0, 0, 0, 0));
    selectedWindowCheckBox.setSelected(true);
    selectedWindowCheckBox.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (selectedWindowCheckBox.isSelected()) {
          allWindowsCheckBox.setSelected(false);
        } else {
          allWindowsCheckBox.setSelected(true);
        }
      }
    });
    getContentPane().add(selectedWindowCheckBox);
    selectedWindowCheckBox.setBounds(175, 250, 170, 25);

    viewButton.setText("View");
    viewButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(viewButton);
    viewButton.setBounds(10, 290, 70, 25);

    okButton.setText(bundle.getString("dlgOK9"));
    okButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(okButton);
    okButton.setBounds(290, 290, 80, 25);

    cancelButton.setText(bundle.getString("dlgCancel9"));
    cancelButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(cancelButton);
    cancelButton.setBounds(375, 290, 80, 25);

    viewButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        approvedPerform();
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

  }

  /**
   * The method dispose this dialog.
   */
  private void close() {
    this.dispose();
  }

  /**
   * approvedPerform method.
   */
  private void approvedPerform() {
    if (allWindowsCheckBox.isSelected()) {
      for (int i = 0; i < (this.intFrame.getOwner().getDesktop()).getAllFrames().length; i++) {
        if ((this.intFrame.getOwner().getDesktop()).getAllFrames()[i] instanceof GeneralInternalInterfacePostp) {
          VertexVisualizable vertexVisualizable = ((PostpViewState) ((IView) ((GeneralInternalInterfacePostp) (this.intFrame
              .getOwner().getDesktop()).getAllFrames()[i]).getView()).getViewState()).getVertexVisualizable();
          vertexVisualizable.setLabelFontType((String) this.fontComboBox.getSelectedItem());
          vertexVisualizable.setLabelSize(Integer.parseInt((String) this.fontSizeComboBox.getSelectedItem()));
          if (plainRadioButton.isSelected()) {
            vertexVisualizable.setLabelStyle((byte) (Font.PLAIN));
          }
          if (boldRadioButton.isSelected()) {
            vertexVisualizable.setLabelStyle((byte) (Font.BOLD));
          }
          if (italicRadioButton.isSelected()) {
            vertexVisualizable.setLabelStyle((byte) (Font.ITALIC));
          }
          if (boldRadioButton.isSelected() && italicRadioButton.isSelected()) {
            vertexVisualizable.setLabelStyle((byte) (Font.BOLD + Font.ITALIC));
          }
          vertexVisualizable.setLabelColor(this.fontColorField.getBackground());

          vertexVisualizable.setLabelOn(this.labelOnCheckBox.isSelected());
          vertexVisualizable.setLabelOn(!this.labelOffCheckBox.isSelected());
          vertexVisualizable.setCoordsOn(this.coordsOnCheckBox.isSelected());
          vertexVisualizable.setCoordsOn(!this.coordsOffCheckBox.isSelected());

          vertexVisualizable.setMarkSize(Integer.parseInt(this.markSizeTextField.getText()));
          vertexVisualizable.setColor(this.verticesColorField.getBackground());
          
          VertexStateVisualizable vertexStateVisualizable = ((PostpViewState) ((IView) ((GeneralInternalInterfacePostp) (this.intFrame
              .getOwner().getDesktop()).getAllFrames()[i]).getView()).getViewState()).getVertexStateVisualizable();
          
          vertexStateVisualizable.setMarkSize(Integer.parseInt(this.markStateSizeTextField.getText()));
          vertexStateVisualizable.setColor(this.verticesStateColorField.getBackground());

          ((GeneralInternalInterfacePostp) (this.intFrame.getOwner().getDesktop()).getAllFrames()[i]).getView()
              .getDrawingArea().repaint();
          this.intFrame.repaint();

        }
      }

    } else if (selectedWindowCheckBox.isSelected()) {
      VertexVisualizable vertexVisualizable = ((PostpViewState) ((IView) this.intFrame.getView()).getViewState())
          .getVertexVisualizable();

      vertexVisualizable.setLabelFontType((String) this.fontComboBox.getSelectedItem());
      vertexVisualizable.setLabelSize(Integer.parseInt((String) this.fontSizeComboBox.getSelectedItem()));
      if (plainRadioButton.isSelected()) {
        vertexVisualizable.setLabelStyle((byte) (Font.PLAIN));
      }
      if (boldRadioButton.isSelected()) {
        vertexVisualizable.setLabelStyle((byte) (Font.BOLD));
      }
      if (italicRadioButton.isSelected()) {
        vertexVisualizable.setLabelStyle((byte) (Font.ITALIC));
      }
      if (boldRadioButton.isSelected() && italicRadioButton.isSelected()) {
        vertexVisualizable.setLabelStyle((byte) (Font.BOLD + Font.ITALIC));
      }
      vertexVisualizable.setLabelColor(this.fontColorField.getBackground());

      vertexVisualizable.setLabelOn(this.labelOnCheckBox.isSelected());
      vertexVisualizable.setLabelOn(!this.labelOffCheckBox.isSelected());
      vertexVisualizable.setCoordsOn(this.coordsOnCheckBox.isSelected());
      vertexVisualizable.setCoordsOn(!this.coordsOffCheckBox.isSelected());

      vertexVisualizable.setMarkSize(Integer.parseInt(this.markSizeTextField.getText()));
      vertexVisualizable.setColor(this.verticesColorField.getBackground());
      
      VertexStateVisualizable vertexStateVisualizable = ((PostpViewState) ((IView) this.intFrame.getView())
          .getViewState()).getVertexStateVisualizable();
      
      vertexStateVisualizable.setMarkSize(Integer.parseInt(this.markStateSizeTextField.getText()));
      vertexStateVisualizable.setColor(this.verticesStateColorField.getBackground());

      ((IView) this.intFrame.getView()).getDrawingArea().display();
      this.intFrame.repaint();
    }

  }

  /**
   * The button action.
   * 
   * @param e the event
   */
  private void fontColorActionPerformed(ActionEvent e) {
    fontColorField.setBackground(
        JColorChooser.showDialog(this, bundle.getString("dlgVerticesSettingsChoose"), fontColorField.getBackground()));
  }

  /**
   * The button action.
   * 
   * @param e the event
   */
  private void verticesColorActionPerformed(ActionEvent e) {
    verticesColorField.setBackground(JColorChooser.showDialog(this, bundle.getString("dlgVerticesSettingsChoose"),
        verticesColorField.getBackground()));
  }

  /**
   * The button action.
   * 
   * @param e the event
   */
  private void verticesStateColorActionPerformed(ActionEvent e) {
    verticesStateColorField.setBackground(JColorChooser.showDialog(this, bundle.getString("dlgVerticesSettingsChoose"),
        verticesStateColorField.getBackground()));
  }

  /**
   * main class.
   * @param args the command line arguments
   */
  public static void main(String[] args) {
    java.awt.EventQueue.invokeLater(new Runnable() {

      public void run() {
        new VerticesSettingsDialog(new javax.swing.JFrame(), true).setVisible(true);
      }
    });
  }

} // end of this class
