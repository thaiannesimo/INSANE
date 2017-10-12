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
import br.ufmg.dees.insane.commons.visualizable.FaceStateVisualizable;
import br.ufmg.dees.insane.commons.visualizable.FaceVisualizable;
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
 * The class represents a face settings dialog.
 * 
 * @author Samuel Silva Penna.
 * @since March 2006.
 */
public class FaceSettingsDialog extends JDialog {

  private static final long serialVersionUID = 1L;
  private ResourceBundle bundle;
  // Variables declaration - do not modify
  private JButton faceColorChooseButton;
  private JButton faceStateColorChooseButton;
  private JButton viewButton;
  private JButton cancelButton;
  private JButton okButton;
  private JButton labelColorChooseButton;
  private JCheckBox labelOnCheckBox;
  private JCheckBox labelOffCheckBox;
  private JCheckBox modifyAllCheckBox;
  private JCheckBox modifySelectedCheckBox;
  private JComboBox<String> fontComboBox;
  private JComboBox<String> fontSizeComboBox;
  private JComboBox<String> fillTypeFaceComboBox;
  private JComboBox<String> fillTypeStateFaceComboBox;
  private JLabel jLabel1;
  private JLabel jLabel2;
  private JLabel jLabel3;
  private JLabel jLabel4;
  private JLabel jLabel5;
  private JLabel jLabel6;
  private JLabel jLabel7;
  private JLabel jLabel8;
  private JLabel jLabel9;
  private JPanel labelPanel;
  private JPanel faceSettingsPanel;
  private JPanel stateFacePanel;
  private JRadioButton plainRadioButton;
  private JRadioButton italicRadioButton;
  private JRadioButton boldRadioButton;
  private JTextField intensityFillFaceTextField;
  private JTextField faceColorTextField;
  private JTextField intensityFillStateFaceTextField;
  private JTextField faceStateColorTextField;
  private JTextField labelColorTextField;
  // End of variables declaration

  private GeneralInternalInterfacePostp intFrame;
  private PostpViewState state;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public FaceSettingsDialog(Frame parent, boolean modal) {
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
  public FaceSettingsDialog(GeneralInternalInterfacePostp parent, boolean modal) {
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
  @SuppressWarnings({ "unchecked", "rawtypes" })
  private void initComponents() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);
    Dimension dim = new Dimension(380, 410);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);
    this.setResizable(false);
    this.setTitle(bundle.getString("dlgFaceSettingsTitle") + this.intFrame.getPostpModel().getLabel());
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    labelPanel = new JPanel();
    jLabel1 = new JLabel();
    jLabel2 = new JLabel();
    fontComboBox = new JComboBox<String>();
    fontSizeComboBox = new JComboBox<String>();
    plainRadioButton = new JRadioButton();
    italicRadioButton = new JRadioButton();
    boldRadioButton = new JRadioButton();
    labelOnCheckBox = new JCheckBox();
    labelOffCheckBox = new JCheckBox();
    labelColorTextField = new JTextField();
    labelColorChooseButton = new JButton();
    jLabel9 = new JLabel();
    faceSettingsPanel = new JPanel();
    jLabel3 = new JLabel();
    fillTypeFaceComboBox = new JComboBox<String>();
    jLabel4 = new JLabel();
    jLabel5 = new JLabel();
    intensityFillFaceTextField = new JTextField();
    faceColorChooseButton = new JButton();
    faceColorTextField = new JTextField();
    stateFacePanel = new JPanel();
    jLabel6 = new JLabel();
    fillTypeStateFaceComboBox = new JComboBox<String>();
    jLabel7 = new JLabel();
    jLabel8 = new JLabel();
    intensityFillStateFaceTextField = new JTextField();
    faceStateColorChooseButton = new JButton();
    faceStateColorTextField = new JTextField();
    viewButton = new JButton();
    cancelButton = new JButton();
    okButton = new JButton();
    modifyAllCheckBox = new JCheckBox();
    modifySelectedCheckBox = new JCheckBox();

    getContentPane().setLayout(null);

    // Label Panel
    labelPanel.setLayout(null);
    labelPanel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgFaceSettingsLabelBorder"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));

    jLabel1.setText(bundle.getString("dlgFaceSettingsFont"));
    jLabel1.setFont(new Font("Arial", Font.PLAIN, 11));
    labelPanel.add(jLabel1);
    jLabel1.setBounds(10, 20, 35, 25);

    fontComboBox.setModel(new DefaultComboBoxModel(new String[] { "Arial", "Monospaced", "SansSerif", "Time" }));
    fontComboBox.setSelectedItem(this.state.getFaceVisualizable().getLabelFontType());
    fontComboBox.setFont(new Font("Arial", Font.PLAIN, 11));
    labelPanel.add(fontComboBox);
    fontComboBox.setBounds(50, 20, 120, 25);

    jLabel2.setText(bundle.getString("dlgFaceSettingsSize"));
    jLabel2.setFont(new Font("Arial", Font.PLAIN, 11));
    labelPanel.add(jLabel2);
    jLabel2.setBounds(220, 20, 50, 25);

    fontSizeComboBox.setModel(new DefaultComboBoxModel(new String[] { "2", "4", "6", "8", "10", "12", "16", "18" }));
    fontSizeComboBox.setSelectedItem(this.state.getFaceVisualizable().getLabelSize() + "");
    fontSizeComboBox.setFont(new Font("Arial", Font.PLAIN, 11));
    fontSizeComboBox.setEditable(true);
    labelPanel.add(fontSizeComboBox);
    fontSizeComboBox.setBounds(270, 20, 60, 25);

    plainRadioButton.setText(bundle.getString("dlgFaceSettingsStylePlain"));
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
    labelPanel.add(plainRadioButton);
    plainRadioButton.setBounds(10, 60, 50, 20);

    italicRadioButton.setText(bundle.getString("dlgFaceSettingsStyleItalic"));
    italicRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    italicRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    italicRadioButton.setMargin(new Insets(0, 0, 0, 0));
    labelPanel.add(italicRadioButton);
    italicRadioButton.setBounds(70, 60, 50, 20);

    boldRadioButton.setText(bundle.getString("dlgFaceSettingsStyleBold"));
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
    labelPanel.add(boldRadioButton);
    boldRadioButton.setBounds(125, 60, 60, 20);

    if (this.state.getFaceVisualizable().getLabelStyle() == 0) {
      plainRadioButton.setSelected(true);
      boldRadioButton.setSelected(false);
      italicRadioButton.setSelected(false);
    }
    if (this.state.getFaceVisualizable().getLabelStyle() == 1) {
      plainRadioButton.setSelected(false);
      boldRadioButton.setSelected(true);
      italicRadioButton.setSelected(false);
    }
    if (this.state.getFaceVisualizable().getLabelStyle() == 2) {
      plainRadioButton.setSelected(true);
      boldRadioButton.setSelected(false);
      italicRadioButton.setSelected(true);
    }
    if (this.state.getFaceVisualizable().getLabelStyle() == 3) {
      plainRadioButton.setSelected(false);
      boldRadioButton.setSelected(true);
      italicRadioButton.setSelected(true);
    }

    labelOnCheckBox.setText(bundle.getString("dlgFaceSettingsLabelOn"));
    labelOnCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
    labelOnCheckBox.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    labelOnCheckBox.setMargin(new Insets(0, 0, 0, 0));
    labelOnCheckBox.setSelected(this.state.getFaceVisualizable().isLabelOn());
    labelOnCheckBox.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (labelOnCheckBox.isSelected()) {
          labelOffCheckBox.setSelected(false);
        } else {
          labelOffCheckBox.setSelected(true);
        }
      }
    });
    labelPanel.add(labelOnCheckBox);
    labelOnCheckBox.setBounds(200, 60, 60, 20);

    labelOffCheckBox.setText(bundle.getString("dlgFaceSettingsLabelOff"));
    labelOffCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
    labelOffCheckBox.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
    labelOffCheckBox.setMargin(new java.awt.Insets(0, 0, 0, 0));
    labelOffCheckBox.setSelected(!this.state.getFaceVisualizable().isLabelOn());
    labelOffCheckBox.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (labelOffCheckBox.isSelected()) {
          labelOnCheckBox.setSelected(false);
        } else {
          labelOnCheckBox.setSelected(true);
        }
      }
    });
    labelPanel.add(labelOffCheckBox);
    labelOffCheckBox.setBounds(270, 60, 85, 20);

    jLabel9.setText(bundle.getString("dlgFaceSettingsLabelColor"));
    jLabel9.setFont(new Font("Arial", Font.PLAIN, 11));
    labelPanel.add(jLabel9);
    jLabel9.setBounds(115, 90, 90, 25);

    labelColorChooseButton.setText(bundle.getString("dlgFaceSettingsChoose"));
    labelColorChooseButton.setFont(new Font("Arial", Font.PLAIN, 11));
    labelPanel.add(labelColorChooseButton);
    labelColorChooseButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        faceLabelsColorActionPerformed(e);
      }
    });
    labelColorChooseButton.setBounds(190, 90, 80, 25);

    labelColorTextField.setText("");
    labelColorTextField.setEditable(false);
    labelColorTextField.setBackground(this.state.getFaceVisualizable().getLabelColor());
    labelPanel.add(labelColorTextField);
    labelColorTextField.setBounds(275, 90, 80, 25);

    getContentPane().add(labelPanel);
    labelPanel.setBounds(0, 0, 370, 125);

    // Face settings Panel
    faceSettingsPanel.setLayout(null);
    faceSettingsPanel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgFaceSettingsFaceBorder"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));

    jLabel3.setText(bundle.getString("dlgFaceSettingsFillType"));
    jLabel3.setFont(new Font("Arial", 0, 11));
    faceSettingsPanel.add(jLabel3);
    jLabel3.setBounds(10, 20, 80, 25);

    fillTypeFaceComboBox
        .setModel(new javax.swing.DefaultComboBoxModel(new String[] { "NONE", "TRANSPARENT", "OPAQUE" }));
    fillTypeFaceComboBox.setFont(new Font("Arial", 0, 11));
    fillTypeFaceComboBox.setSelectedItem(this.state.getFaceVisualizable().getFillType());
    faceSettingsPanel.add(fillTypeFaceComboBox);
    fillTypeFaceComboBox.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (fillTypeFaceComboBox.getSelectedItem() == "TRANSPARENT") {
          intensityFillFaceTextField.setEnabled(true);
        } else {
          intensityFillFaceTextField.setEnabled(false);
        }
      }
    });
    fillTypeFaceComboBox.setBounds(100, 20, 110, 25);

    jLabel5.setText(bundle.getString("dlgFaceSettingsIntensity"));
    jLabel5.setFont(new Font("Arial", 0, 11));
    faceSettingsPanel.add(jLabel5);
    jLabel5.setBounds(240, 20, 65, 25);

    intensityFillFaceTextField.setText(this.state.getFaceVisualizable().getIntensity() + "");
    // if (fillTypeFaceComboBox.getSelectedItem() == "TRANSPARENT") {
    // intensityFillFaceTextField.setEnabled(true);
    // } else {
    // intensityFillFaceTextField.setEnabled(false);
    // }
    intensityFillFaceTextField.setFont(new Font("Arial", 0, 11));
    faceSettingsPanel.add(intensityFillFaceTextField);
    intensityFillFaceTextField.setBounds(300, 20, 60, 25);

    jLabel4.setText(bundle.getString("dlgFaceSettingsFaceColor"));
    jLabel4.setFont(new Font("Arial", 0, 11));
    faceSettingsPanel.add(jLabel4);
    jLabel4.setBounds(115, 60, 90, 25);

    faceColorChooseButton.setText(bundle.getString("dlgFaceSettingsChoose"));
    faceColorChooseButton.setFont(new Font("Arial", 0, 11));
    faceSettingsPanel.add(faceColorChooseButton);
    faceColorChooseButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        faceColorActionPerformed(e);
      }
    });
    faceColorChooseButton.setBounds(190, 60, 80, 25);

    faceColorTextField.setText("");
    faceColorTextField.setEditable(false);
    faceColorTextField.setBackground(this.state.getFaceVisualizable().getColor());
    faceColorChooseButton.setFont(new Font("Arial", 0, 11));
    faceSettingsPanel.add(faceColorTextField);
    faceColorTextField.setBounds(275, 60, 80, 25);

    getContentPane().add(faceSettingsPanel);
    faceSettingsPanel.setBounds(0, 125, 370, 95);

    // State Settings Panel
    stateFacePanel.setLayout(null);
    stateFacePanel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgFaceSettingsStateBorder"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));

    jLabel6.setText(bundle.getString("dlgFaceSettingsFillType"));
    jLabel6.setFont(new Font("Arial", 0, 11));
    stateFacePanel.add(jLabel6);
    jLabel6.setBounds(10, 20, 80, 25);

    fillTypeStateFaceComboBox
        .setModel(new javax.swing.DefaultComboBoxModel(new String[] { "NONE", "TRANSPARENT", "OPAQUE" }));
    fillTypeStateFaceComboBox.setSelectedItem(this.state.getFaceStateVisualizable().getFillType());
    fillTypeStateFaceComboBox.setFont(new Font("Arial", 0, 11));
    stateFacePanel.add(fillTypeStateFaceComboBox);
    fillTypeStateFaceComboBox.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (fillTypeStateFaceComboBox.getSelectedItem() == "TRANSPARENT") {
          intensityFillStateFaceTextField.setEnabled(true);
        } else {
          intensityFillStateFaceTextField.setEnabled(false);
        }
      }
    });
    fillTypeStateFaceComboBox.setBounds(100, 20, 110, 25);

    jLabel8.setText(bundle.getString("dlgFaceSettingsIntensity"));
    jLabel8.setFont(new Font("Arial", 0, 11));
    stateFacePanel.add(jLabel8);
    jLabel8.setBounds(240, 20, 65, 25);

    intensityFillStateFaceTextField.setText(this.state.getFaceStateVisualizable().getIntensity() + "");
    if (fillTypeStateFaceComboBox.getSelectedItem() == "TRANSPARENT") {
      intensityFillStateFaceTextField.setEnabled(true);
    } else {
      intensityFillStateFaceTextField.setEnabled(false);
    }
    intensityFillStateFaceTextField.setFont(new Font("Arial", 0, 11));
    stateFacePanel.add(intensityFillStateFaceTextField);
    intensityFillStateFaceTextField.setBounds(300, 20, 60, 25);

    jLabel7.setText(bundle.getString("dlgFaceSettingsStateColor"));
    jLabel7.setFont(new Font("Arial", 0, 11));
    stateFacePanel.add(jLabel7);
    jLabel7.setBounds(115, 60, 90, 25);

    faceStateColorChooseButton.setText(bundle.getString("dlgFaceSettingsChoose"));
    faceStateColorChooseButton.setFont(new Font("Arial", 0, 11));
    stateFacePanel.add(faceStateColorChooseButton);
    faceStateColorChooseButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        faceStateColorActionPerformed(e);
      }
    });
    faceStateColorChooseButton.setBounds(190, 60, 80, 25);

    faceStateColorTextField.setText("");
    faceStateColorTextField.setEditable(false);
    faceStateColorTextField.setBackground(this.state.getFaceStateVisualizable().getColor());
    faceStateColorTextField.setFont(new Font("Arial", 0, 11));
    stateFacePanel.add(faceStateColorTextField);
    faceStateColorTextField.setBounds(275, 60, 80, 25);

    getContentPane().add(stateFacePanel);
    stateFacePanel.setBounds(0, 220, 370, 95);

    // Setting buttons
    modifyAllCheckBox.setText(bundle.getString("dlgFaceSettingsModifyAll"));
    modifyAllCheckBox.setFont(new Font("Arial", 0, 11));
    modifyAllCheckBox.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
    modifyAllCheckBox.setMargin(new java.awt.Insets(0, 0, 0, 0));
    modifyAllCheckBox.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (modifyAllCheckBox.isSelected()) {
          modifySelectedCheckBox.setSelected(false);
        } else {
          modifySelectedCheckBox.setSelected(true);
        }
      }
    });
    getContentPane().add(modifyAllCheckBox);
    modifyAllCheckBox.setBounds(10, 315, 150, 25);

    modifySelectedCheckBox.setText(bundle.getString("dlgFaceSettingsModifySelected"));
    modifySelectedCheckBox.setFont(new Font("Arial", 0, 11));
    modifySelectedCheckBox.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
    modifySelectedCheckBox.setMargin(new java.awt.Insets(0, 0, 0, 0));
    modifySelectedCheckBox.setSelected(true);
    modifySelectedCheckBox.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (modifySelectedCheckBox.isSelected()) {
          modifyAllCheckBox.setSelected(false);
        } else {
          modifyAllCheckBox.setSelected(true);
        }
      }
    });
    getContentPane().add(modifySelectedCheckBox);
    modifySelectedCheckBox.setBounds(165, 315, 170, 25);

    viewButton.setText(bundle.getString("dlgFaceSettingsView"));
    viewButton.setFont(new Font("Arial", 0, 11));
    getContentPane().add(viewButton);
    viewButton.setBounds(10, 350, 70, 25);

    okButton.setText(bundle.getString("dlgFaceSettingsOK"));
    okButton.setFont(new Font("Arial", 0, 11));
    getContentPane().add(okButton);
    okButton.setBounds(205, 350, 80, 25);

    cancelButton.setText(bundle.getString("dlgFaceSettingsCancel"));
    cancelButton.setFont(new Font("Arial", 0, 11));
    getContentPane().add(cancelButton);
    cancelButton.setBounds(290, 350, 80, 25);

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
    if (modifyAllCheckBox.isSelected()) {
      for (int i = 0; i < this.intFrame.getOwner().getDesktop().getAllFrames().length; i++) {
        if (this.intFrame.getOwner().getDesktop().getAllFrames()[i] instanceof GeneralInternalInterfacePostp) {
          FaceVisualizable faceVisualizable = ((PostpViewState) ((IView) ((GeneralInternalInterfacePostp) this.intFrame
              .getOwner().getDesktop().getAllFrames()[i]).getView()).getViewState()).getFaceVisualizable();

          faceVisualizable.setLabelFontType((String) this.fontComboBox.getSelectedItem());
          faceVisualizable.setLabelSize(Integer.parseInt((String) this.fontSizeComboBox.getSelectedItem()));
          if (plainRadioButton.isSelected()) {
            faceVisualizable.setLabelStyle((byte) (Font.PLAIN));
          }
          if (boldRadioButton.isSelected()) {
            faceVisualizable.setLabelStyle((byte) (Font.BOLD));
          }
          if (italicRadioButton.isSelected()) {
            faceVisualizable.setLabelStyle((byte) (Font.ITALIC));
          }
          if (boldRadioButton.isSelected() && italicRadioButton.isSelected()) {
            faceVisualizable.setLabelStyle((byte) (Font.BOLD + Font.ITALIC));
          }
          faceVisualizable.setLabelColor(this.labelColorTextField.getBackground());
          faceVisualizable.setLabelOn(this.labelOnCheckBox.isSelected());
          faceVisualizable.setLabelOn(!this.labelOffCheckBox.isSelected());

          faceVisualizable.setFillType((String) this.fillTypeFaceComboBox.getSelectedItem());
          faceVisualizable.setColor(this.faceColorTextField.getBackground());
          float aux = Float.parseFloat(intensityFillFaceTextField.getText());
          if (aux > 1.0f) {
            aux = 1.0f;
          } else if (aux < 0) {
            aux = 0f;
          }
          faceVisualizable.setIntensity(aux);
          
          FaceStateVisualizable faceStateVisualizable = ((PostpViewState) ((IView) ((GeneralInternalInterfacePostp) this.intFrame
              .getOwner().getDesktop().getAllFrames()[i]).getView()).getViewState()).getFaceStateVisualizable();
          faceStateVisualizable.setFillType((String) this.fillTypeStateFaceComboBox.getSelectedItem());
          faceStateVisualizable.setColor(this.faceStateColorTextField.getBackground());
          aux = Float.parseFloat(intensityFillStateFaceTextField.getText());
          if (aux > 1.0f) {
            aux = 1.0f;
          } else if (aux < 0) {
            aux = 0f;
          }
          faceStateVisualizable.setIntensity(aux);

          ((IView) ((GeneralInternalInterfacePostp) this.intFrame.getOwner().getDesktop().getAllFrames()[i]).getView())
              .getDrawingArea().recompose();
        }
      }

    } else if (modifySelectedCheckBox.isSelected()) {
      FaceVisualizable faceVisualizable = ((PostpViewState) ((IView) this.intFrame.getView()).getViewState())
          .getFaceVisualizable();

      faceVisualizable.setLabelFontType((String) this.fontComboBox.getSelectedItem());
      faceVisualizable.setLabelSize(Integer.parseInt((String) this.fontSizeComboBox.getSelectedItem()));
      if (plainRadioButton.isSelected()) {
        faceVisualizable.setLabelStyle((byte) (Font.PLAIN));
      }
      if (boldRadioButton.isSelected()) {
        faceVisualizable.setLabelStyle((byte) (Font.BOLD));
      }
      if (italicRadioButton.isSelected()) {
        faceVisualizable.setLabelStyle((byte) (Font.ITALIC));
      }
      if (boldRadioButton.isSelected() && italicRadioButton.isSelected()) {
        faceVisualizable.setLabelStyle((byte) (Font.BOLD + Font.ITALIC));
      }
      faceVisualizable.setLabelColor(this.labelColorTextField.getBackground());
      faceVisualizable.setLabelOn(this.labelOnCheckBox.isSelected());
      faceVisualizable.setLabelOn(!this.labelOffCheckBox.isSelected());

      faceVisualizable.setFillType((String) this.fillTypeFaceComboBox.getSelectedItem());
      faceVisualizable.setColor(this.faceColorTextField.getBackground());
      float aux = Float.parseFloat(intensityFillFaceTextField.getText());
      if (aux > 1.0f) {
        aux = 1.0f;
      } else if (aux < 0) {
        aux = 0f;
      }
      faceVisualizable.setIntensity(aux);
      
      FaceStateVisualizable faceStateVisualizable = ((PostpViewState) ((IView) this.intFrame.getView()).getViewState())
          .getFaceStateVisualizable();
      faceStateVisualizable.setFillType((String) this.fillTypeStateFaceComboBox.getSelectedItem());
      faceStateVisualizable.setColor(this.faceStateColorTextField.getBackground());
      aux = Float.parseFloat(intensityFillStateFaceTextField.getText());
      if (aux > 1.0f) {
        aux = 1.0f;
      } else if (aux < 0) {
        aux = 0f;
      }
      faceStateVisualizable.setIntensity(aux);

      this.intFrame.repaint();
      ((IView) this.intFrame.getView()).getDrawingArea().display();
    }

  }

  /**
   * The button.
   * 
   * @param e the event
   */
  private void faceLabelsColorActionPerformed(ActionEvent e) {
    labelColorTextField.setBackground(JColorChooser.showDialog(this,
        bundle.getString("dlgFaceSettingsChooseLabelColor"), labelColorTextField.getBackground()));
  }

  /**
   * The button.
   * 
   * @param e the event
   */
  private void faceColorActionPerformed(ActionEvent e) {
    faceColorTextField.setBackground(JColorChooser.showDialog(this, bundle.getString("dlgFaceSettingsChooseLabelColor"),
        faceColorTextField.getBackground()));
  }

  /**
   * The button.
   * 
   * @param e the event
   */
  private void faceStateColorActionPerformed(ActionEvent e) {
    faceStateColorTextField.setBackground(JColorChooser.showDialog(this,
        bundle.getString("dlgFaceSettingsChooseLabelColor"), faceStateColorTextField.getBackground()));
  }

  /**
   * The method return the getState.
   * 
   * @return the state
   */
  public PostpViewState getState() {
    return state;
  }

  /**
   * The method sets the PostpViewState.
   * 
   * @param state the state to set
   */
  public void setState(PostpViewState state) {
    this.state = state;
  }

} // end of this class
