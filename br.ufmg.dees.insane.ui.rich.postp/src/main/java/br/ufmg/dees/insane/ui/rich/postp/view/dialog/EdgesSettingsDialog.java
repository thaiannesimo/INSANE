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
import br.ufmg.dees.insane.commons.visualizable.EdgeStateVisualizable;
import br.ufmg.dees.insane.commons.visualizable.EdgeVisualizable;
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
 * EdgesSettings Dialog.
 * @author Samuel Silva Penna
 * @since March 2007
 */
public class EdgesSettingsDialog extends JDialog {

  // Variables declaration - do not modify
  private ResourceBundle bundle;
  private JButton edgeColorChooseButton;
  private JButton stateEdgeColorChooseButton;
  private JButton viewButton;
  private JButton cancelButton;
  private JButton okButton;
  private JButton labelChooseColorButton;
  private JCheckBox labelOnCheckBox;
  private JCheckBox labelOffCheckBox;
  private JCheckBox allWindowsCheckBox;
  private JCheckBox selectedWindowsCheckBox;
  private JComboBox<String> fontComboBox;
  private JComboBox<String> fontSizeComboBox;
  private JLabel jLabel1;
  private JLabel jLabel2;
  private JLabel jLabel4;
  private JLabel jLabel5;
  private JLabel jLabel7;
  private JLabel jLabel8;
  private JLabel jLabel9;
  private JLabel jLabel10;
  private JLabel jLabel11;
  private JPanel labelSettingsPanel;
  private JPanel edgesSettingsPanel;
  private JPanel stateEdgesSettingsPanel;
  private JRadioButton plainRadioButton;
  private JRadioButton italicRadioButton;
  private JRadioButton boldRadioButton;
  private JTextField edgeLineWidthTextField;
  private JTextField intensityEdgeLineTextField;
  private JTextField intensityStateEdgeLineTextField;
  private JTextField edgeColorField;
  private JTextField stateEdgeLineWidthTextField;
  private JTextField stateEdgeColorField;
  private JTextField labelSettingsColorField;
  // End of variables declaration

  private GeneralInternalInterfacePostp intFrame;
  private PostpViewState state;

  private static final long serialVersionUID = 1L;

  /**
   * The Constructor method for this class creates new form
   * VerticesSettingsDialog.
   * 
   * @param parent The parent frame
   * @param modal modal
   */
  public EdgesSettingsDialog(Frame parent, boolean modal) {
    super(parent, modal);
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.ui.rich.postp.langpack.UiRichPostp",
        intFrame.getOwner().getLocale());
    initComponents();
  }

  /**
   * The Constructor method for this class creates new form FaceSettingsDialog.
   * 
   * @param parent The parent Frame
   * @param modal modal
   */
  public EdgesSettingsDialog(GeneralInternalInterfacePostp parent, boolean modal) {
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

    this.setSize(new Dimension(515, 270));
    this.setPreferredSize(new Dimension(515, 270));
    this.setMaximumSize(new Dimension(515, 270));
    this.setMinimumSize(new Dimension(515, 270));
    this.setResizable(false);
    this.setTitle(bundle.getString("dlgEdgesSettingsTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    labelSettingsPanel = new JPanel();
    jLabel1 = new JLabel();
    jLabel2 = new JLabel();
    fontComboBox = new JComboBox<String>();
    fontSizeComboBox = new JComboBox<String>();
    plainRadioButton = new JRadioButton();
    italicRadioButton = new JRadioButton();
    boldRadioButton = new JRadioButton();
    labelOnCheckBox = new JCheckBox();
    labelOffCheckBox = new JCheckBox();
    labelSettingsColorField = new JTextField();
    labelChooseColorButton = new JButton();
    jLabel9 = new JLabel();
    edgesSettingsPanel = new JPanel();
    jLabel4 = new JLabel();
    jLabel5 = new JLabel();
    edgeLineWidthTextField = new JTextField();
    intensityEdgeLineTextField = new JTextField();
    edgeColorChooseButton = new JButton();
    edgeColorField = new JTextField();
    stateEdgesSettingsPanel = new JPanel();
    jLabel7 = new JLabel();
    jLabel8 = new JLabel();
    jLabel10 = new JLabel();
    jLabel11 = new JLabel();
    stateEdgeLineWidthTextField = new JTextField();
    intensityStateEdgeLineTextField = new JTextField();
    stateEdgeColorChooseButton = new JButton();
    stateEdgeColorField = new JTextField();
    allWindowsCheckBox = new JCheckBox();
    selectedWindowsCheckBox = new JCheckBox();
    okButton = new JButton();
    cancelButton = new JButton();
    viewButton = new JButton();

    getContentPane().setLayout(null);

    setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
    labelSettingsPanel.setLayout(null);

    labelSettingsPanel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgEdgesSettingsLabelBorder"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));

    jLabel1.setText(bundle.getString("dlgEdgesSettingsFont"));
    jLabel1.setFont(new Font("Arial", Font.PLAIN, 11));
    labelSettingsPanel.add(jLabel1);
    jLabel1.setBounds(10, 20, 45, 20);

    fontComboBox.setModel(new DefaultComboBoxModel(new String[] { "Arial", "Monospaced", "SansSerif", "Time" }));
    fontComboBox.setSelectedItem(this.state.getEdgeVisualizable().getLabelFontType());
    fontComboBox.setFont(new Font("Arial", Font.PLAIN, 11));
    labelSettingsPanel.add(fontComboBox);
    fontComboBox.setBounds(60, 20, 140, 20);

    jLabel2.setText(bundle.getString("dlgEdgesSettingsSize"));
    jLabel2.setFont(new Font("Arial", Font.PLAIN, 11));
    labelSettingsPanel.add(jLabel2);
    jLabel2.setBounds(220, 20, 50, 20);

    fontSizeComboBox.setModel(new DefaultComboBoxModel(new String[] { "2", "4", "6", "8", "10", "12", "16", "18" }));
    fontSizeComboBox.setFont(new Font("Arial", Font.PLAIN, 11));
    fontSizeComboBox.setSelectedItem(this.state.getEdgeVisualizable().getLabelSize() + "");
    fontSizeComboBox.setEditable(true);
    labelSettingsPanel.add(fontSizeComboBox);
    fontSizeComboBox.setBounds(275, 20, 80, 20);

    if (this.state.getEdgeVisualizable().getLabelStyle() == 0) {
      plainRadioButton.setSelected(true);
      boldRadioButton.setSelected(false);
      italicRadioButton.setSelected(false);
    }
    if (this.state.getEdgeVisualizable().getLabelStyle() == 1) {
      plainRadioButton.setSelected(false);
      boldRadioButton.setSelected(true);
      italicRadioButton.setSelected(false);
    }
    if (this.state.getEdgeVisualizable().getLabelStyle() == 2) {
      plainRadioButton.setSelected(true);
      boldRadioButton.setSelected(false);
      italicRadioButton.setSelected(true);
    }
    if (this.state.getEdgeVisualizable().getLabelStyle() == 3) {
      plainRadioButton.setSelected(false);
      boldRadioButton.setSelected(true);
      italicRadioButton.setSelected(true);
    }

    labelOnCheckBox.setText(bundle.getString("dlgEdgesSettingsLabelOn"));
    labelOnCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
    labelOnCheckBox.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
    labelOnCheckBox.setMargin(new java.awt.Insets(0, 0, 0, 0));
    labelSettingsPanel.add(labelOnCheckBox);
    labelOnCheckBox.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (labelOnCheckBox.isSelected()) {
          labelOffCheckBox.setSelected(false);
        } else {
          labelOffCheckBox.setSelected(true);
        }
      }
    });
    labelOnCheckBox.setBounds(370, 20, 65, 20);

    labelOffCheckBox.setText(bundle.getString("dlgEdgesSettingsLabelOff"));
    labelOffCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
    labelOffCheckBox.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
    labelOffCheckBox.setMargin(new java.awt.Insets(0, 0, 0, 0));
    labelSettingsPanel.add(labelOffCheckBox);
    labelOffCheckBox.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (labelOffCheckBox.isSelected()) {
          labelOnCheckBox.setSelected(false);
        } else {
          labelOnCheckBox.setSelected(true);
        }
      }
    });
    labelOffCheckBox.setBounds(435, 20, 65, 20);

    // Style radio buttons
    plainRadioButton.setText(bundle.getString("dlgEdgesSettingsStylePlain"));
    plainRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    plainRadioButton.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
    plainRadioButton.setMargin(new java.awt.Insets(0, 0, 0, 0));
    plainRadioButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (plainRadioButton.isSelected()) {
          boldRadioButton.setSelected(false);
        } else {
          boldRadioButton.setSelected(true);
        }
      }
    });
    labelSettingsPanel.add(plainRadioButton);
    plainRadioButton.setBounds(10, 60, 50, 15);

    italicRadioButton.setText(bundle.getString("dlgEdgesSettingsStyleItalic"));
    italicRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    italicRadioButton.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
    italicRadioButton.setMargin(new java.awt.Insets(0, 0, 0, 0));
    labelSettingsPanel.add(italicRadioButton);
    italicRadioButton.setBounds(65, 60, 50, 15);

    boldRadioButton.setText(bundle.getString("dlgEdgesSettingsStyleBold"));
    boldRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
    boldRadioButton.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
    boldRadioButton.setMargin(new java.awt.Insets(0, 0, 0, 0));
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
    boldRadioButton.setBounds(120, 60, 65, 15);

    jLabel9.setText(bundle.getString("dlgEdgesSettingsLabelColor"));
    jLabel9.setFont(new Font("Arial", Font.PLAIN, 11));
    labelSettingsPanel.add(jLabel9);
    jLabel9.setBounds(215, 55, 60, 25);

    labelChooseColorButton.setText(bundle.getString("dlgEdgesSettingsChoose"));
    labelChooseColorButton.setFont(new Font("Arial", Font.PLAIN, 11));
    labelSettingsPanel.add(labelChooseColorButton);
    labelChooseColorButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        labelColorActionPerformed(e);
      }
    });
    labelChooseColorButton.setBounds(275, 55, 80, 25);

    labelSettingsColorField.setText("");
    labelSettingsColorField.setEditable(false);
    labelSettingsColorField.setFont(new Font("Arial", Font.PLAIN, 11));
    labelSettingsColorField.setBackground(this.state.getEdgeVisualizable().getLabelColor());
    labelSettingsPanel.add(labelSettingsColorField);
    labelSettingsColorField.setBounds(360, 55, 80, 25);

    getContentPane().add(labelSettingsPanel);
    labelSettingsPanel.setBounds(0, 0, 505, 90);

    // EdgesPanel
    edgesSettingsPanel.setLayout(null);
    edgesSettingsPanel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgEdgesSettingsEdgesBorder"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));

    jLabel5.setText(bundle.getString("dlgEdgesSettingsLineWidth"));
    jLabel5.setFont(new Font("Arial", 0, 11));
    edgesSettingsPanel.add(jLabel5);
    jLabel5.setBounds(10, 20, 55, 25);

    edgeLineWidthTextField.setText(this.state.getEdgeVisualizable().getWidth() + "");
    edgeLineWidthTextField.setFont(new Font("Arial", Font.PLAIN, 11));
    edgesSettingsPanel.add(edgeLineWidthTextField);
    edgeLineWidthTextField.setBounds(70, 20, 55, 25);

    jLabel10.setText("Blend");
    jLabel10.setFont(new Font("Arial", 0, 11));
    edgesSettingsPanel.add(jLabel10);
    jLabel10.setBounds(140, 20, 55, 25);

    intensityEdgeLineTextField.setText(this.state.getEdgeVisualizable().getIntensity() + "");
    intensityEdgeLineTextField.setFont(new Font("Arial", Font.PLAIN, 11));
    edgesSettingsPanel.add(intensityEdgeLineTextField);
    intensityEdgeLineTextField.setBounds(190, 20, 55, 25);

    jLabel4.setText(bundle.getString("dlgEdgesSettingsEdgesColor"));
    jLabel4.setFont(new Font("Arial", 0, 11));
    edgesSettingsPanel.add(jLabel4);
    jLabel4.setBounds(10, 55, 60, 25);

    edgeColorChooseButton.setText(bundle.getString("dlgEdgesSettingsChoose"));
    edgeColorChooseButton.setFont(new Font("Arial", Font.PLAIN, 11));
    edgesSettingsPanel.add(edgeColorChooseButton);
    edgeColorChooseButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        edgeColorActionPerformed(e);
      }
    });
    edgeColorChooseButton.setBounds(70, 55, 85, 25);

    edgeColorField.setText("");
    edgeColorField.setEditable(false);
    edgeColorField.setFont(new Font("Arial", Font.PLAIN, 11));
    edgeColorField.setBackground(this.state.getEdgeVisualizable().getColor());
    edgesSettingsPanel.add(edgeColorField);
    edgeColorField.setBounds(165, 55, 80, 25);

    getContentPane().add(edgesSettingsPanel);
    edgesSettingsPanel.setBounds(0, 90, 252, 90);

    // EdgesStatePanel
    stateEdgesSettingsPanel.setLayout(null);
    stateEdgesSettingsPanel
        .setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgEdgesSettingsEdgesStateBorder"),
            TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new java.awt.Font("Arial", 0, 11)));

    jLabel8.setText(bundle.getString("dlgEdgesSettingsLineWidth"));
    jLabel8.setFont(new Font("Arial", Font.PLAIN, 11));
    stateEdgesSettingsPanel.add(jLabel8);
    jLabel8.setBounds(10, 20, 55, 25);

    stateEdgeLineWidthTextField.setText(this.state.getEdgeStateVisualizable().getWidth() + "");
    stateEdgeLineWidthTextField.setFont(new Font("Arial", Font.PLAIN, 11));
    stateEdgesSettingsPanel.add(stateEdgeLineWidthTextField);
    stateEdgeLineWidthTextField.setBounds(70, 20, 60, 25);

    jLabel11.setText("Blend");
    jLabel11.setFont(new Font("Arial", 0, 11));
    stateEdgesSettingsPanel.add(jLabel11);
    jLabel11.setBounds(140, 20, 55, 25);

    intensityStateEdgeLineTextField.setText(this.state.getEdgeStateVisualizable().getIntensity() + "");
    intensityStateEdgeLineTextField.setFont(new Font("Arial", Font.PLAIN, 11));
    stateEdgesSettingsPanel.add(intensityStateEdgeLineTextField);
    intensityStateEdgeLineTextField.setBounds(190, 20, 55, 25);

    jLabel7.setText(bundle.getString("dlgEdgesSettingsStateColor"));
    jLabel7.setFont(new Font("Arial", Font.PLAIN, 11));
    stateEdgesSettingsPanel.add(jLabel7);
    jLabel7.setBounds(10, 55, 60, 25);

    stateEdgeColorChooseButton.setText(bundle.getString("dlgEdgesSettingsChoose"));
    stateEdgeColorChooseButton.setFont(new Font("Arial", Font.PLAIN, 11));
    stateEdgesSettingsPanel.add(stateEdgeColorChooseButton);
    stateEdgeColorChooseButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        edgeStateColorActionPerformed(e);
      }
    });
    stateEdgeColorChooseButton.setBounds(70, 55, 85, 25);

    stateEdgeColorField.setText("");
    stateEdgeColorField.setEditable(false);
    stateEdgeColorField.setFont(new Font("Arial", Font.PLAIN, 11));
    stateEdgeColorField.setBackground(this.state.getEdgeStateVisualizable().getColor());
    stateEdgesSettingsPanel.add(stateEdgeColorField);
    stateEdgeColorField.setBounds(165, 55, 80, 25);

    getContentPane().add(stateEdgesSettingsPanel);
    stateEdgesSettingsPanel.setBounds(253, 90, 252, 90);

    // Main panel
    allWindowsCheckBox.setText(bundle.getString("dlgEdgesSettingsModifyAll"));
    allWindowsCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
    allWindowsCheckBox.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    allWindowsCheckBox.setMargin(new Insets(0, 0, 0, 0));
    getContentPane().add(allWindowsCheckBox);
    allWindowsCheckBox.setBounds(5, 180, 160, 20);

    selectedWindowsCheckBox.setText(bundle.getString("dlgEdgesSettingsModifySelected"));
    selectedWindowsCheckBox.setSelected(true);
    selectedWindowsCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
    selectedWindowsCheckBox.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    selectedWindowsCheckBox.setMargin(new java.awt.Insets(0, 0, 0, 0));
    getContentPane().add(selectedWindowsCheckBox);
    selectedWindowsCheckBox.setBounds(175, 180, 160, 20);

    okButton.setText(bundle.getString("dlgEdgesSettingsOK"));
    okButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(okButton);
    okButton.setBounds(335, 210, 80, 25);

    cancelButton.setText(bundle.getString("dlgEdgesSettingsCancel"));
    cancelButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(cancelButton);
    cancelButton.setBounds(420, 210, 80, 25);

    viewButton.setText(bundle.getString("dlgEdgesSettingsView"));
    viewButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(viewButton);
    viewButton.setBounds(10, 210, 80, 25);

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
   * The method dispose the dialog.
   */
  private void close() {
    this.dispose();
  }

  /**
   * approvedPerform Method.
   */
  private void approvedPerform() {
    if (allWindowsCheckBox.isSelected()) {
      for (int i = 0; i < this.intFrame.getOwner().getDesktop().getAllFrames().length; i++) {
        if (this.intFrame.getOwner().getDesktop().getAllFrames()[i] instanceof GeneralInternalInterfacePostp) {
          EdgeVisualizable edgeVisualizable = ((PostpViewState) ((IView) ((GeneralInternalInterfacePostp) this.intFrame
              .getOwner().getDesktop().getAllFrames()[i]).getView()).getViewState()).getEdgeVisualizable();
          
          edgeVisualizable.setLabelFontType((String) this.fontComboBox.getSelectedItem());
          edgeVisualizable.setLabelSize(Integer.parseInt((String) this.fontSizeComboBox.getSelectedItem()));
          if (plainRadioButton.isSelected()) {
            edgeVisualizable.setLabelStyle((byte) (Font.PLAIN));
          }
          if (boldRadioButton.isSelected()) {
            edgeVisualizable.setLabelStyle((byte) (Font.BOLD));
          }
          if (italicRadioButton.isSelected()) {
            edgeVisualizable.setLabelStyle((byte) (Font.ITALIC));
          }
          if (boldRadioButton.isSelected() && italicRadioButton.isSelected()) {
            edgeVisualizable.setLabelStyle((byte) (Font.BOLD + Font.ITALIC));
          }
          edgeVisualizable.setLabelColor(this.labelSettingsColorField.getBackground());
          edgeVisualizable.setLabelOn(this.labelOnCheckBox.isSelected());
          edgeVisualizable.setLabelOn(!this.labelOffCheckBox.isSelected());

          float aux = Float.parseFloat(edgeLineWidthTextField.getText());
          edgeVisualizable.setWidth(aux);
          aux = Float.parseFloat(stateEdgeLineWidthTextField.getText());
          
          EdgeStateVisualizable edgeStateVisualizable = ((PostpViewState) ((IView) ((GeneralInternalInterfacePostp) this.intFrame
              .getOwner().getDesktop().getAllFrames()[i]).getView()).getViewState()).getEdgeStateVisualizable();
          edgeStateVisualizable.setWidth(aux);

          float intensity = Float.parseFloat(intensityEdgeLineTextField.getText());
          if (intensity > 1.0f) {
            intensity = 1.0f;
          } else if (intensity < 0.0f) {
            intensity = 0.0f;
          }
          edgeVisualizable.setIntensity(intensity);
          intensity = Float.parseFloat(intensityStateEdgeLineTextField.getText());
          if (intensity > 1.0f) {
            intensity = 1.0f;
          } else if (intensity < 0.0f) {
            intensity = 0.0f;
          }
          edgeStateVisualizable.setIntensity(intensity);

          edgeVisualizable.setColor(this.edgeColorField.getBackground());
          edgeStateVisualizable.setColor(this.stateEdgeColorField.getBackground());

          ((IView) ((GeneralInternalInterfacePostp) this.intFrame.getOwner().getDesktop().getAllFrames()[i]).getView())
              .getDrawingArea().recompose();
        }
      }
    } else if (selectedWindowsCheckBox.isSelected()) {
      EdgeVisualizable edgeVisualizable = ((PostpViewState) ((IView) this.intFrame.getView()).getViewState())
          .getEdgeVisualizable();

      edgeVisualizable.setLabelFontType((String) this.fontComboBox.getSelectedItem());
      edgeVisualizable.setLabelSize(Integer.parseInt((String) this.fontSizeComboBox.getSelectedItem()));
      if (plainRadioButton.isSelected()) {
        edgeVisualizable.setLabelStyle((byte) (Font.PLAIN));
      }
      if (boldRadioButton.isSelected()) {
        edgeVisualizable.setLabelStyle((byte) (Font.BOLD));
      }
      if (italicRadioButton.isSelected()) {
        edgeVisualizable.setLabelStyle((byte) (Font.ITALIC));
      }
      if (boldRadioButton.isSelected() && italicRadioButton.isSelected()) {
        edgeVisualizable.setLabelStyle((byte) (Font.BOLD + Font.ITALIC));
      }
      edgeVisualizable.setLabelColor(this.labelSettingsColorField.getBackground());
      edgeVisualizable.setLabelOn(this.labelOnCheckBox.isSelected());
      edgeVisualizable.setLabelOn(!this.labelOffCheckBox.isSelected());

      float aux = Float.parseFloat(edgeLineWidthTextField.getText());
      edgeVisualizable.setWidth(aux);
      aux = Float.parseFloat(stateEdgeLineWidthTextField.getText());
      
      EdgeStateVisualizable edgeStateVisualizable = ((PostpViewState) ((IView) this.intFrame.getView()).getViewState())
          .getEdgeStateVisualizable();
      edgeStateVisualizable.setWidth(aux);

      float intensity = Float.parseFloat(intensityEdgeLineTextField.getText());
      if (intensity > 1.0f) {
        intensity = 1.0f;
      } else if (intensity < 0.0f) {
        intensity = 0.0f;
      }
      edgeVisualizable.setIntensity(intensity);
      intensity = Float.parseFloat(intensityStateEdgeLineTextField.getText());
      if (intensity > 1.0f) {
        intensity = 1.0f;
      } else if (intensity < 0.0f) {
        intensity = 0.0f;
      }
      edgeStateVisualizable.setIntensity(intensity);

      edgeVisualizable.setColor(this.edgeColorField.getBackground());
      edgeStateVisualizable.setColor(this.stateEdgeColorField.getBackground());

      ((IView) this.intFrame.getView()).getDrawingArea().recompose();
      ((IView) this.intFrame.getView()).getDrawingArea().display();
    }

  }

  /**
   * The button action.
   * 
   * @param e The event
   */
  private void labelColorActionPerformed(ActionEvent e) {
    labelSettingsColorField.setBackground(JColorChooser.showDialog(this,
        bundle.getString("dlgEdgesSettingsChooseLabelColor"), labelSettingsColorField.getBackground()));
  }

  /**
   * The button action.
   * 
   * @param e The event
   */
  private void edgeColorActionPerformed(ActionEvent e) {
    edgeColorField.setBackground(JColorChooser.showDialog(this, bundle.getString("dlgEdgesSettingsChooseLabelColor"),
        edgeColorField.getBackground()));
  }

  /**
   * The button action.
   * 
   * @param e The event
   */
  private void edgeStateColorActionPerformed(ActionEvent e) {
    stateEdgeColorField.setBackground(JColorChooser.showDialog(this,
        bundle.getString("dlgEdgesSettingsChooseLabelColor"), stateEdgeColorField.getBackground()));
  }

} // end of this class
