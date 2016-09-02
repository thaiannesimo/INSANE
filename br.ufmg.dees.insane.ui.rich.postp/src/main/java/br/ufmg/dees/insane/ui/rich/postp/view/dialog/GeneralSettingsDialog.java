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

import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.view.jogl.ViewState;
import br.ufmg.dees.insane.commons.visualizable.EdgeVisualizable;
import br.ufmg.dees.insane.commons.visualizable.FaceVisualizable;
import br.ufmg.dees.insane.commons.visualizable.VertexVisualizable;
import br.ufmg.dees.insane.ui.rich.postp.GeneralInternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpView;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.NumberFormat;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JColorChooser;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * A class representing creation dialog on screen.<br>
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since april 2005
 */
public final class GeneralSettingsDialog extends JDialog {

  private static final long serialVersionUID = 1L;

  private InsaneInterface desktop;
  private GeneralInternalInterfacePostp intFrame;
  private PostpViewState state;
  private Container container;
  private GridBagLayout layout;
  private GridBagConstraints constraints;
  private JComboBox<String> edgesLabelsFontCombo;
  private JComboBox<String> edgesLabelsFontStyleCombo;
  private JComboBox<String> verticesLabelsFontCombo;
  private JComboBox<String> verticesLabelsFontStyleCombo;
  private JComboBox<String> facesLabelsFontCombo;
  private JComboBox<String> facesLabelsFontStyleCombo;
  private JComboBox<String> facesFillTypeCombo;
  private JTextField edgesLabelsColorField = new JTextField();
  private JTextField edgesLinesColorField = new JTextField();
  private JTextField verticesLabelsColorField = new JTextField();
  private JTextField verticesMarksColorField = new JTextField();
  private JTextField facesLabelsColorField = new JTextField();
  private JTextField facesColorField = new JTextField();
  private final JTextField gridColorField = new JTextField();
  private final JTextField backgroundColorField = new JTextField();
  private DecimalField edgesLabelsFontSizeDecimalField;
  private DecimalField edgesLinesWidthDecimalField;
  private DecimalField verticesLabelsFontSizeDecimalField;
  private DecimalField verticesMarksSizeDecimalField;
  private DecimalField facesLabelsFontSizeDecimalField;
  private DecimalField gridwidthField;
  private DecimalField gridheightField;
  private final JCheckBox edgesLabelsOnCheckBox = new JCheckBox("");
  private final JCheckBox edgesLabelsOffCheckBox = new JCheckBox("");
  private final JCheckBox verticesLabelsOnCheckBox = new JCheckBox("");
  private final JCheckBox verticesLabelsOffCheckBox = new JCheckBox("");
  private final JCheckBox verticesCoordsOnCheckBox = new JCheckBox("");
  private final JCheckBox verticesCoordsOffCheckBox = new JCheckBox("");
  private final JCheckBox facesLabelsOnCheckBox = new JCheckBox("");
  private final JCheckBox facesLabelsOffCheckBox = new JCheckBox("");
  private JCheckBox allFrames = new JCheckBox("");
  private JCheckBox selectedFrame = new JCheckBox("");
  private JButton chooseEdgesLabelsColorButton = new JButton("Choose");
  private JButton chooseEdgesLinesColorButton = new JButton("Choose");
  private JButton chooseVerticesLabelsColorButton = new JButton("Choose");
  private JButton chooseVerticesMarksColorButton = new JButton("Choose");
  private JButton chooseFacesLabelsColorButton = new JButton("Choose");
  private JButton chooseFacesColorButton = new JButton("Choose");
  private JButton chooseGridColor = new JButton("Choose");
  private JButton chooseBackgroundColor = new JButton("Choose");
  private JButton okButton;
  private JButton cancelButton;
  private Color edgesLabelsColor;
  private Color edgesLinesColor;
  private Color verticesLabelsColor;
  private Color verticesMarksColor;
  private Color facesLabelsColor;
  private Color facesColor;
  private Color gridColor;
  private Color backgroundColor;
  private String[] textFontStr;
  private String[] fillTypeStr;
  private NumberFormat numberFormat;

  /**
   * The constructor of this class.
   * 
   * @param vs The view State.
   * @param parent The internal frame.
   */
  public GeneralSettingsDialog(ViewState vs, GeneralInternalInterfacePostp parent) {
    this.setTitle("General Settings");
    this.intFrame = parent;
    this.desktop = (InsaneInterface) intFrame.getOwner();
    this.state = (PostpViewState) vs;
    init();
  }

  /**
   * initialize the dialog.
   */
  public void init() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);
    this.setResizable(false);

    setUpFormat();

    container = this.getContentPane();
    this.setResizable(false);

    layout = new GridBagLayout();
    container.setLayout(layout);

    constraints = new GridBagConstraints();

    // creating components to be added to GridBagLayout
    // ******set the edges Pane********
    JPanel edgesPane = new JPanel();
    edgesPane.setLayout(new GridLayout(7, 2, 2, 2));
    edgesPane.setMaximumSize(new Dimension(350, 300));
    edgesPane.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createTitledBorder("Edges"), BorderFactory.createEmptyBorder(2, 2, 2, 2)));
    // set the title font
    textFontStr = new String[5];
    textFontStr[0] = "Arial";
    textFontStr[1] = "Monospaced";
    textFontStr[2] = "SansSerif";
    textFontStr[3] = "Time";
    textFontStr[4] = "NONE";
    edgesLabelsFontCombo = new JComboBox<String>(textFontStr);
    edgesPane.add(new JLabel("Labels font:"));
    edgesLabelsFontCombo.setMaximumSize(new Dimension(75, 25));
    edgesLabelsFontCombo.setPreferredSize(new Dimension(75, 25));
    edgesLabelsFontCombo.setMinimumSize(new Dimension(75, 25));
    edgesLabelsFontCombo.setSize(new Dimension(75, 25));
    edgesPane.add(edgesLabelsFontCombo);
    // title font size
    edgesPane.add(new JLabel("Font Size:"));
    edgesLabelsFontSizeDecimalField = new DecimalField(10.0, 10, numberFormat);
    edgesLabelsFontSizeDecimalField.setMaximumSize(new Dimension(75, 25));
    edgesLabelsFontSizeDecimalField.setPreferredSize(new Dimension(75, 25));
    edgesLabelsFontSizeDecimalField.setMinimumSize(new Dimension(75, 25));
    edgesLabelsFontSizeDecimalField.setSize(new Dimension(75, 25));
    edgesLabelsFontSizeDecimalField.setEditable(true);
    edgesPane.add(edgesLabelsFontSizeDecimalField);
    // title font Style
    String[] textStyle = new String[3];
    textStyle[0] = "Plain";
    textStyle[1] = "Bold";
    textStyle[2] = "Italic";
    edgesLabelsFontStyleCombo = new JComboBox<String>(textStyle);
    edgesPane.add(new JLabel("Font Style:"));
    edgesLabelsFontStyleCombo.setMaximumSize(new Dimension(75, 25));
    edgesLabelsFontStyleCombo.setPreferredSize(new Dimension(75, 25));
    edgesLabelsFontStyleCombo.setMinimumSize(new Dimension(75, 25));
    edgesLabelsFontStyleCombo.setSize(new Dimension(75, 25));
    edgesPane.add(edgesLabelsFontStyleCombo);
    // Sets the colors edgesLabels panel
    chooseEdgesLabelsColorButton = new JButton("Labels Color");
    edgesPane.add(chooseEdgesLabelsColorButton);
    chooseEdgesLabelsColorButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        edgesLabelsColorActionPerformed(e);
      }
    });
    edgesLabelsColorField = new JTextField();
    edgesLabelsColorField.setEditable(false);
    edgesLabelsColorField.setBackground(edgesLabelsColor);
    edgesPane.add(edgesLabelsColorField);
    // Sets the checkBoxes labelOn
    // Setting the checkBoxes
    ActionListener edgesLabelsListenerOn = new ChoiceListenerEdgesLabelOn();
    edgesLabelsOnCheckBox.setText("Label On");
    edgesLabelsOnCheckBox.addActionListener(edgesLabelsListenerOn);
    edgesPane.add(edgesLabelsOnCheckBox);
    ActionListener edgesLabelsListenerOff = new ChoiceListenerEdgesLabelOff();
    edgesLabelsOffCheckBox.setText("Label Off");
    edgesLabelsOffCheckBox.addActionListener(edgesLabelsListenerOff);
    edgesPane.add(edgesLabelsOffCheckBox);
    // Sets the edgesline width
    edgesPane.add(new JLabel("Line Width:"));
    edgesLinesWidthDecimalField = new DecimalField(1, 10, numberFormat);
    edgesLinesWidthDecimalField.setMaximumSize(new Dimension(75, 25));
    edgesLinesWidthDecimalField.setPreferredSize(new Dimension(75, 25));
    edgesLinesWidthDecimalField.setMinimumSize(new Dimension(75, 25));
    edgesLinesWidthDecimalField.setSize(new Dimension(75, 25));
    edgesLinesWidthDecimalField.setEditable(true);
    edgesPane.add(edgesLinesWidthDecimalField);
    // Sets the colors edgesLabels panel
    chooseEdgesLinesColorButton = new JButton("Line Color");
    edgesPane.add(chooseEdgesLinesColorButton);
    chooseEdgesLinesColorButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        edgesLinesColorActionPerformed(e);
      }
    });
    edgesLinesColorField = new JTextField();
    edgesLinesColorField.setEditable(false);
    edgesLinesColorField.setBackground(edgesLinesColor);
    edgesPane.add(edgesLinesColorField);

    // *******set the Vertices Pane****************
    JPanel verticesPane = new JPanel();
    verticesPane.setLayout(new GridLayout(8, 2, 2, 2));
    verticesPane.setMaximumSize(new Dimension(350, 300));
    verticesPane.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createTitledBorder("Vertices"), BorderFactory.createEmptyBorder(2, 2, 2, 2)));
    // set the title font
    verticesLabelsFontCombo = new JComboBox<String>(textFontStr);
    verticesPane.add(new JLabel("Labels font:"));
    verticesLabelsFontCombo.setMaximumSize(new Dimension(75, 25));
    verticesLabelsFontCombo.setPreferredSize(new Dimension(75, 25));
    verticesLabelsFontCombo.setMinimumSize(new Dimension(75, 25));
    verticesLabelsFontCombo.setSize(new Dimension(75, 25));
    verticesPane.add(verticesLabelsFontCombo);
    // title font size
    verticesPane.add(new JLabel("Font Size:"));
    verticesLabelsFontSizeDecimalField = new DecimalField(10.0, 10, numberFormat);
    verticesLabelsFontSizeDecimalField.setMaximumSize(new Dimension(75, 25));
    verticesLabelsFontSizeDecimalField.setPreferredSize(new Dimension(75, 25));
    verticesLabelsFontSizeDecimalField.setMinimumSize(new Dimension(75, 25));
    verticesLabelsFontSizeDecimalField.setSize(new Dimension(75, 25));
    verticesLabelsFontSizeDecimalField.setEditable(true);
    verticesPane.add(verticesLabelsFontSizeDecimalField);
    // title font Style
    verticesLabelsFontStyleCombo = new JComboBox<String>(textStyle);
    verticesPane.add(new JLabel("Font Style:"));
    verticesLabelsFontStyleCombo.setMaximumSize(new Dimension(75, 25));
    verticesLabelsFontStyleCombo.setPreferredSize(new Dimension(75, 25));
    verticesLabelsFontStyleCombo.setMinimumSize(new Dimension(75, 25));
    verticesLabelsFontStyleCombo.setSize(new Dimension(75, 25));
    verticesPane.add(verticesLabelsFontStyleCombo);
    // Sets the colors edgesLabels panel
    chooseVerticesLabelsColorButton = new JButton("Labels Color");
    verticesPane.add(chooseVerticesLabelsColorButton);
    chooseVerticesLabelsColorButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        verticesLabelsColorActionPerformed(e);
      }
    });
    verticesLabelsColorField = new JTextField();
    verticesLabelsColorField.setEditable(false);
    verticesLabelsColorField.setBackground(verticesLabelsColor);
    verticesPane.add(verticesLabelsColorField);
    // Sets the checkBoxes labelOn
    // Setting the checkBoxes
    ActionListener verticesLabelsListenerOn = new ChoiceListenerVerticesLabelOn();
    verticesLabelsOnCheckBox.setText("Label On");
    verticesLabelsOnCheckBox.addActionListener(verticesLabelsListenerOn);
    verticesPane.add(verticesLabelsOnCheckBox);
    ActionListener verticesLabelsListenerOff = new ChoiceListenerVerticesLabelOff();
    verticesLabelsOffCheckBox.setText("Label Off");
    verticesLabelsOffCheckBox.addActionListener(verticesLabelsListenerOff);
    verticesPane.add(verticesLabelsOffCheckBox);
    // Sets the checkBoxes coordsOn
    // Setting the checkBoxes
    ActionListener verticesCoordsListenerOn = new ChoiceListenerVerticesCoordsOn();
    verticesCoordsOnCheckBox.setText("Coords On");
    verticesCoordsOnCheckBox.addActionListener(verticesCoordsListenerOn);
    verticesPane.add(verticesCoordsOnCheckBox);
    ActionListener verticesCoordsListenerOff = new ChoiceListenerVerticesCoordsOff();
    verticesCoordsOffCheckBox.setText("Coords Off");
    verticesCoordsOffCheckBox.addActionListener(verticesCoordsListenerOff);
    verticesPane.add(verticesCoordsOffCheckBox);
    // set the sequences mark
    /*
     * marksTypeChosen = new String[10]; marksTypeChosen[0] = "VLINE";
     * marksTypeChosen[1] = "HLINE"; marksTypeChosen[2] = "PLUS";
     * marksTypeChosen[3] = "TIMES"; marksTypeChosen[4] = "STAR";
     * marksTypeChosen[5] = "CIRC"; marksTypeChosen[6] = "SQUARE";
     * marksTypeChosen[7] = "TRIANGLE"; marksTypeChosen[8] = "DIAMOND";
     * marksTypeChosen[9] = "NONE"; verticesMarksTypeCombo = new
     * JComboBox(marksTypeChosen); verticesPane.add(new JLabel("Marks Type"));
     * verticesMarksTypeCombo.setMaximumSize(new Dimension(75,25));
     * verticesMarksTypeCombo.setPreferredSize(new Dimension(75,25));
     * verticesMarksTypeCombo.setMinimumSize(new Dimension(75,25));
     * verticesMarksTypeCombo.setSize(new Dimension(75,25));
     * verticesPane.add(verticesMarksTypeCombo);
     */
    // Sets the vertices size
    verticesPane.add(new JLabel("Marks Size:"));
    verticesMarksSizeDecimalField = new DecimalField(1, 10, numberFormat);
    verticesMarksSizeDecimalField.setMaximumSize(new Dimension(75, 25));
    verticesMarksSizeDecimalField.setPreferredSize(new Dimension(75, 25));
    verticesMarksSizeDecimalField.setMinimumSize(new Dimension(75, 25));
    verticesMarksSizeDecimalField.setSize(new Dimension(75, 25));
    verticesMarksSizeDecimalField.setEditable(true);
    verticesPane.add(verticesMarksSizeDecimalField);
    // Sets the colors edgesLabels panel
    chooseVerticesMarksColorButton = new JButton("Marks Color");
    verticesPane.add(chooseVerticesMarksColorButton);
    chooseVerticesMarksColorButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        verticesMarksColorActionPerformed(e);
      }
    });
    verticesMarksColorField = new JTextField();
    verticesMarksColorField.setEditable(false);
    verticesMarksColorField.setBackground(verticesMarksColor);
    verticesPane.add(verticesMarksColorField);

    // ******set the faces Pane*******
    JPanel facesPane = new JPanel();
    facesPane.setLayout(new GridLayout(7, 2, 2, 2));
    facesPane.setMaximumSize(new Dimension(350, 300));
    facesPane.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createTitledBorder("Faces"), BorderFactory.createEmptyBorder(2, 2, 2, 2)));
    // set the title font
    facesLabelsFontCombo = new JComboBox<String>(textFontStr);
    facesPane.add(new JLabel("Labels font:"));
    facesLabelsFontCombo.setMaximumSize(new Dimension(75, 25));
    facesLabelsFontCombo.setPreferredSize(new Dimension(75, 25));
    facesLabelsFontCombo.setMinimumSize(new Dimension(75, 25));
    facesLabelsFontCombo.setSize(new Dimension(75, 25));
    facesPane.add(facesLabelsFontCombo);
    // title font size
    facesPane.add(new JLabel("Font Size:"));
    facesLabelsFontSizeDecimalField = new DecimalField(10.0, 10, numberFormat);
    facesLabelsFontSizeDecimalField.setMaximumSize(new Dimension(75, 25));
    facesLabelsFontSizeDecimalField.setPreferredSize(new Dimension(75, 25));
    facesLabelsFontSizeDecimalField.setMinimumSize(new Dimension(75, 25));
    facesLabelsFontSizeDecimalField.setSize(new Dimension(75, 25));
    facesLabelsFontSizeDecimalField.setEditable(true);
    facesPane.add(facesLabelsFontSizeDecimalField);
    // title font Style
    facesLabelsFontStyleCombo = new JComboBox<String>(textStyle);
    facesPane.add(new JLabel("Font Style:"));
    facesLabelsFontStyleCombo.setMaximumSize(new Dimension(75, 25));
    facesLabelsFontStyleCombo.setPreferredSize(new Dimension(75, 25));
    facesLabelsFontStyleCombo.setMinimumSize(new Dimension(75, 25));
    facesLabelsFontStyleCombo.setSize(new Dimension(75, 25));
    facesPane.add(facesLabelsFontStyleCombo);
    // Sets the colors edgesLabels panel
    chooseFacesLabelsColorButton = new JButton("Labels Color");
    facesPane.add(chooseFacesLabelsColorButton);
    chooseFacesLabelsColorButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        facesLabelsColorActionPerformed(e);
      }
    });
    facesLabelsColorField = new JTextField();
    facesLabelsColorField.setEditable(false);
    facesLabelsColorField.setBackground(facesLabelsColor);
    facesPane.add(facesLabelsColorField);
    // Sets the checkBoxes labelOn
    // Setting the checkBoxes
    ActionListener facesLabelsListenerOn = new ChoiceListenerFacesLabelOn();
    facesLabelsOnCheckBox.setText("Label On");
    facesLabelsOnCheckBox.addActionListener(facesLabelsListenerOn);
    facesPane.add(facesLabelsOnCheckBox);
    ActionListener facesLabelsListenerOff = new ChoiceListenerFacesLabelOff();
    facesLabelsOffCheckBox.setText("Label Off");
    facesLabelsOffCheckBox.addActionListener(facesLabelsListenerOff);
    facesPane.add(facesLabelsOffCheckBox);
    // Sets the fill type ComboBox
    fillTypeStr = new String[3];
    fillTypeStr[0] = "OPAQUE";
    fillTypeStr[1] = "TRANSPARENT";
    fillTypeStr[2] = "NONE";
    facesFillTypeCombo = new JComboBox<String>(fillTypeStr);
    facesPane.add(new JLabel("Fill Type:"));
    facesFillTypeCombo.setMaximumSize(new Dimension(75, 25));
    facesFillTypeCombo.setPreferredSize(new Dimension(75, 25));
    facesFillTypeCombo.setMinimumSize(new Dimension(75, 25));
    facesFillTypeCombo.setSize(new Dimension(75, 25));
    facesPane.add(facesFillTypeCombo);
    // Sets the colors edgesLabels panel
    chooseFacesColorButton = new JButton("Faces Color");
    facesPane.add(chooseFacesColorButton);
    chooseFacesColorButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        facesLinesColorActionPerformed(e);
      }
    });
    facesColorField = new JTextField();
    facesColorField.setEditable(false);
    facesColorField.setBackground(facesColor);
    facesPane.add(facesColorField);

    // ******set the grid Pane*******
    // Sets up the grid panel
    JPanel gridPane = new JPanel();
    gridPane.setLayout(new GridLayout(3, 2, 2, 2));
    gridPane.setMaximumSize(new Dimension(350, 300));
    gridPane.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder("Grid"),
        BorderFactory.createEmptyBorder(2, 2, 2, 2)));

    gridheightField = new DecimalField(1, 10, numberFormat);
    gridwidthField = new DecimalField(1, 10, numberFormat);
    gridPane.add(new JLabel(" Width Space:"));
    gridPane.add(new JLabel(" Heigt Space:"));
    gridPane.add(gridwidthField);
    gridPane.add(gridheightField);
    /*
     * gridPane.add(new JLabel("Line Width:")); lineWidthDecimalField = new
     * DecimalField(1,10,numberFormat); lineWidthDecimalField.setMaximumSize(new
     * Dimension(75,25)); lineWidthDecimalField.setPreferredSize(new
     * Dimension(75,25)); lineWidthDecimalField.setMinimumSize(new
     * Dimension(75,25)); lineWidthDecimalField.setSize(new Dimension(75,25));
     * lineWidthDecimalField.setEditable(true);
     * gridPane.add(lineWidthDecimalField);
     */
    gridColorField.setEditable(false);
    gridColorField.setBackground(gridColor);
    gridPane.add(gridColorField);
    chooseGridColor = new JButton("Grid Color");
    gridPane.add(chooseGridColor);
    chooseGridColor.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        gridColorActionPerformed(e);
      }
    });

    // ******set the background Pane*******
    // Sets up the background panel
    JPanel backgroundPane = new JPanel();
    backgroundPane.setLayout(new GridLayout(1, 2, 2, 2));
    backgroundPane.setMaximumSize(new Dimension(350, 300));
    backgroundPane.setBorder(
        BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder("Background"),
            BorderFactory.createEmptyBorder(2, 2, 2, 2)));
    backgroundColorField.setEditable(false);
    backgroundColorField.setBackground(backgroundColor);
    backgroundPane.add(backgroundColorField);
    chooseBackgroundColor = new JButton(" Color");
    backgroundPane.add(chooseBackgroundColor);
    chooseBackgroundColor.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        backgroundColorActionPerformed(e);
      }
    });
    // ******set the buttonsPane*******
    // Sets up the button panel
    JPanel buttonsPane = new JPanel();
    buttonsPane.setLayout(new GridLayout(1, 2, 2, 2));
    buttonsPane.setMaximumSize(new Dimension(200, 300));
    okButton = new JButton("    OK    ");
    cancelButton = new JButton("Cancel");
    buttonsPane.add(okButton);
    buttonsPane.add(cancelButton);

    // Sets up the button panel
    JPanel checBoxViewPane = new JPanel();
    checBoxViewPane.setLayout(new GridLayout(2, 1, 2, 2));
    checBoxViewPane.setMaximumSize(new Dimension(100, 100));
    allFrames = new JCheckBox("modify all views");
    ActionListener allframesSelected = new ChoiceListenerAllFrames();
    allFrames.addActionListener(allframesSelected);
    selectedFrame = new JCheckBox("modify selected view");
    ActionListener selectedFrameSelected = new ChoiceListenerSelcetedFrames();
    selectedFrame.addActionListener(selectedFrameSelected);
    checBoxViewPane.add(allFrames);
    checBoxViewPane.add(selectedFrame);

    // *******Criando Grid BagLayout

    // adicionando edgesPane
    constraints.fill = GridBagConstraints.BOTH;
    addComponent(edgesPane, 0, 0, 3, 7);
    // adicionando verticesPane
    constraints.fill = GridBagConstraints.BOTH;
    addComponent(verticesPane, 9, 0, 3, 7);
    // adicionando verticesPane
    constraints.fill = GridBagConstraints.BOTH;
    addComponent(facesPane, 0, 3, 3, 7);
    // adicionando gridPane
    constraints.fill = GridBagConstraints.BOTH;
    addComponent(gridPane, 7, 3, 3, 4);
    // adicionando gridPane
    constraints.fill = GridBagConstraints.BOTH;
    addComponent(backgroundPane, 11, 3, 3, 1);
    // adicionando viewcheckboxes
    constraints.fill = GridBagConstraints.BOTH;
    addComponent(checBoxViewPane, 12, 4, 2, 2);
    // adicionando okButton
    constraints.fill = GridBagConstraints.BOTH;
    addComponent(buttonsPane, 15, 4, 2, 1);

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

    this.setSize(500, 515);
    this.setLocationRelativeTo(this.intFrame.getOwner());
    this.setUpDialogValues();
    this.setVisible(true);

  }

  /**
   * Sets up the dialog values.
   */
  private void setUpDialogValues() {
    this.edgesLabelsFontCombo.setSelectedItem(this.state.getEdgeVisualizable().getLabelFontType());
    this.edgesLabelsColorField.setBackground(this.state.getEdgeVisualizable().getLabelColor());
    this.edgesLabelsFontStyleCombo
        .setSelectedIndex(this.state.getEdgeVisualizable().getLabelStyle());
    this.edgesLabelsFontSizeDecimalField.setValue(this.state.getEdgeVisualizable().getLabelSize());
    this.edgesLabelsOnCheckBox.setSelected(this.state.getEdgeVisualizable().isLabelOn());
    this.edgesLabelsOffCheckBox.setSelected(!this.state.getEdgeVisualizable().isLabelOn());
    this.edgesLinesColorField.setBackground(this.state.getEdgeVisualizable().getColor());
    this.edgesLinesWidthDecimalField
        .setValue(new Double(numberFormat.format(this.state.getEdgeVisualizable().getWidth())));

    this.verticesLabelsFontCombo
        .setSelectedItem(this.state.getVertexVisualizable().getLabelFontType());
    this.verticesLabelsFontSizeDecimalField
        .setValue(this.state.getVertexVisualizable().getLabelSize());
    this.verticesLabelsFontStyleCombo
        .setSelectedIndex(this.state.getVertexVisualizable().getLabelStyle());
    this.verticesLabelsColorField.setBackground(this.state.getVertexVisualizable().getLabelColor());
    this.verticesLabelsOnCheckBox.setSelected(this.state.getVertexVisualizable().isLabelOn());
    this.verticesLabelsOffCheckBox.setSelected(!this.state.getVertexVisualizable().isLabelOn());
    this.verticesCoordsOnCheckBox.setSelected(this.state.getVertexVisualizable().isCoordsOn());
    this.verticesCoordsOffCheckBox.setSelected(!this.state.getVertexVisualizable().isCoordsOn());
    this.verticesMarksColorField.setBackground(this.state.getVertexVisualizable().getColor());
    this.verticesMarksSizeDecimalField.setValue(this.state.getVertexVisualizable().getMarkSize());

    this.facesLabelsFontCombo.setSelectedItem(this.state.getFaceVisualizable().getLabelFontType());
    this.facesLabelsFontSizeDecimalField.setValue(this.state.getFaceVisualizable().getLabelSize());
    this.facesLabelsFontStyleCombo
        .setSelectedIndex(this.state.getFaceVisualizable().getLabelStyle());
    this.facesLabelsColorField.setBackground(this.state.getFaceVisualizable().getLabelColor());
    this.facesLabelsOnCheckBox.setSelected(this.state.getFaceVisualizable().isLabelOn());
    this.facesLabelsOffCheckBox.setSelected(!this.state.getFaceVisualizable().isLabelOn());
    this.facesFillTypeCombo.setSelectedItem(this.state.getFaceVisualizable().getFillType());
    // this.state.getFaceVisualizable().isFillOn();
    // this.state.getFaceVisualizable().isFillOn();
    this.facesColorField.setBackground(this.state.getFaceVisualizable().getColor());

    this.gridwidthField.setValue(this.state.getGridXInc());
    this.gridheightField.setValue(this.state.getGridYInc());
    this.gridColorField.setBackground(this.state.getGridColor());
    this.backgroundColorField.setBackground(this.state.getBgcolor());
    selectedFrame.setSelected(true);
    allFrames.setSelected(false);
  }

  /**
   * Add Component Without a Layout Manager (Absolute Positioning).
   * 
   * @param component The component to be added.
   * @param row The x position.
   * @param column The y position.
   * @param width The width of the component
   * @param height The height of the component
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
   * Close the dialog.
   */
  public void close() {
    this.dispose();
  }

  /**
   * The action of the dialog.
   */
  public void approvedPerform() {
    if (allFrames.isSelected()) {
      for (int i = 0; i < this.desktop.getDesktop().getAllFrames().length; i++) {
        if (this.desktop.getDesktop().getAllFrames()[i] instanceof GeneralInternalInterfacePostp) {
          EdgeVisualizable edgeState = ((PostpViewState) ((IView) ((GeneralInternalInterfacePostp) this.desktop
              .getDesktop().getAllFrames()[i]).getView()).getViewState()).getEdgeVisualizable();
          edgeState.setLabelFontType((String) this.edgesLabelsFontCombo.getSelectedItem());
          edgeState.setLabelSize((int) this.edgesLabelsFontSizeDecimalField.getValue());
          edgeState.setLabelStyle((byte) this.edgesLabelsFontStyleCombo.getSelectedIndex());
          edgeState.setLabelColor(this.edgesLabelsColorField.getBackground());
          edgeState.setLabelOn(this.edgesLabelsOnCheckBox.isSelected());
          edgeState.setLabelOn(!this.edgesLabelsOffCheckBox.isSelected());
          edgeState.setColor(this.edgesLinesColorField.getBackground());
          edgeState.setWidth((float) this.edgesLinesWidthDecimalField.getValue());

          VertexVisualizable vertexState = ((PostpViewState) ((IView) ((GeneralInternalInterfacePostp) this.desktop
              .getDesktop().getAllFrames()[i]).getView()).getViewState()).getVertexVisualizable();
          vertexState.setLabelFontType((String) this.verticesLabelsFontCombo.getSelectedItem());
          vertexState.setLabelSize((int) this.verticesLabelsFontSizeDecimalField.getValue());
          vertexState.setLabelStyle((byte) this.verticesLabelsFontStyleCombo.getSelectedIndex());
          vertexState.setLabelColor(this.verticesLabelsColorField.getBackground());
          vertexState.setLabelOn(this.verticesLabelsOnCheckBox.isSelected());
          vertexState.setLabelOn(!this.verticesLabelsOffCheckBox.isSelected());
          vertexState.setCoordsOn(this.verticesCoordsOnCheckBox.isSelected());
          vertexState.setCoordsOn(!this.verticesCoordsOffCheckBox.isSelected());
          vertexState.setColor(this.verticesMarksColorField.getBackground());
          vertexState.setMarkSize((int) this.verticesMarksSizeDecimalField.getValue());

          FaceVisualizable faceState = ((PostpViewState) ((IView) ((GeneralInternalInterfacePostp) this.desktop
              .getDesktop().getAllFrames()[i]).getView()).getViewState()).getFaceVisualizable();
          faceState.setLabelFontType((String) this.facesLabelsFontCombo.getSelectedItem());
          faceState.setLabelSize((int) this.facesLabelsFontSizeDecimalField.getValue());
          faceState.setLabelStyle((byte) this.facesLabelsFontStyleCombo.getSelectedIndex());
          faceState.setLabelColor(this.facesLabelsColorField.getBackground());
          faceState.setLabelOn(this.facesLabelsOnCheckBox.isSelected());
          faceState.setLabelOn(!this.facesLabelsOffCheckBox.isSelected());
          faceState.setFillType((String) this.facesFillTypeCombo.getSelectedItem());
          faceState.setColor(this.facesColorField.getBackground());

          PostpViewState vs = ((PostpViewState) ((IView) ((GeneralInternalInterfacePostp) this.desktop
              .getDesktop().getAllFrames()[i]).getView()).getViewState());
          vs.setGridIncrements(this.gridwidthField.getValue(), this.gridheightField.getValue(),
              this.gridheightField.getValue());
          vs.setGridColor(this.gridColorField.getBackground());
          vs.setBgcolor(this.backgroundColorField.getBackground());
          ((GeneralInternalInterfacePostp) this.desktop.getDesktop().getAllFrames()[i]).getView()
              .getDrawingArea().setGridColor(this.gridColorField.getBackground());
          ((GeneralInternalInterfacePostp) this.desktop.getDesktop().getAllFrames()[i]).getView()
              .getDrawingArea().setGridIncX(this.gridwidthField.getValue());
          ((GeneralInternalInterfacePostp) this.desktop.getDesktop().getAllFrames()[i]).getView()
              .getDrawingArea().setGridIncY(this.gridheightField.getValue());
          ((GeneralInternalInterfacePostp) this.desktop.getDesktop().getAllFrames()[i]).getView()
              .getDrawingArea().setGridIncZ(0.5);

          // ((InterfacePostp)this.desktop.getDesktop().getAllFrames()[i]).
          // interfaceSettingsUpdate();

          ((PostpView) ((GeneralInternalInterfacePostp) this.desktop.getDesktop().getAllFrames()[i])
              .getView()).getDrawingArea().display();
        }
      }

      this.state.getEdgeVisualizable()
          .setLabelFontType((String) this.edgesLabelsFontCombo.getSelectedItem());
      this.state.getEdgeVisualizable()
          .setLabelSize((int) this.edgesLabelsFontSizeDecimalField.getValue());
      this.state.getEdgeVisualizable()
          .setLabelStyle((byte) this.edgesLabelsFontStyleCombo.getSelectedIndex());
      this.state.getEdgeVisualizable().setLabelColor(this.edgesLabelsColorField.getBackground());
      this.state.getEdgeVisualizable().setLabelOn(this.edgesLabelsOnCheckBox.isSelected());
      this.state.getEdgeVisualizable().setLabelOn(!this.edgesLabelsOffCheckBox.isSelected());
      this.state.getEdgeVisualizable().setColor(this.edgesLinesColorField.getBackground());
      this.state.getEdgeVisualizable()
          .setWidth((float) this.edgesLinesWidthDecimalField.getValue());

      this.state.getVertexVisualizable()
          .setLabelFontType((String) this.verticesLabelsFontCombo.getSelectedItem());
      this.state.getVertexVisualizable()
          .setLabelSize((int) this.verticesLabelsFontSizeDecimalField.getValue());
      this.state.getVertexVisualizable()
          .setLabelStyle((byte) this.verticesLabelsFontStyleCombo.getSelectedIndex());
      this.state.getVertexVisualizable()
          .setLabelColor(this.verticesLabelsColorField.getBackground());
      this.state.getVertexVisualizable().setLabelOn(this.verticesLabelsOnCheckBox.isSelected());
      this.state.getVertexVisualizable().setLabelOn(!this.verticesLabelsOffCheckBox.isSelected());
      this.state.getVertexVisualizable().setCoordsOn(this.verticesCoordsOnCheckBox.isSelected());
      this.state.getVertexVisualizable().setCoordsOn(!this.verticesCoordsOffCheckBox.isSelected());
      this.state.getVertexVisualizable().setColor(this.verticesMarksColorField.getBackground());
      this.state.getVertexVisualizable()
          .setMarkSize((int) this.verticesMarksSizeDecimalField.getValue());

      this.state.getFaceVisualizable()
          .setLabelFontType((String) this.facesLabelsFontCombo.getSelectedItem());
      this.state.getFaceVisualizable()
          .setLabelSize((int) this.facesLabelsFontSizeDecimalField.getValue());
      this.state.getFaceVisualizable()
          .setLabelStyle((byte) this.facesLabelsFontStyleCombo.getSelectedIndex());
      this.state.getFaceVisualizable().setLabelColor(this.facesLabelsColorField.getBackground());
      this.state.getFaceVisualizable().setLabelOn(this.facesLabelsOnCheckBox.isSelected());
      this.state.getFaceVisualizable().setLabelOn(!this.facesLabelsOffCheckBox.isSelected());
      this.state.getFaceVisualizable()
          .setFillType((String) this.facesFillTypeCombo.getSelectedItem());
      this.state.getFaceVisualizable().setColor(this.facesColorField.getBackground());

      this.state.setGridIncrements(this.gridwidthField.getValue(), this.gridheightField.getValue(),
          this.gridheightField.getValue());
      this.state.setGridColor(this.gridColorField.getBackground());
      this.state.setBgcolor(this.backgroundColorField.getBackground());

      this.desktop.repaint();
      for (int i = 0; i < this.desktop.getDesktop().getAllFrames().length; i++) {
        if (this.desktop.getDesktop().getAllFrames()[i] instanceof GeneralInternalInterfacePostp) {
          ((PostpView) ((GeneralInternalInterfacePostp) this.desktop.getDesktop()
              .getSelectedFrame()).getView()).getDrawingArea().display();
        }
      }
    } else if (selectedFrame.isSelected()) {
      EdgeVisualizable edgeState = ((PostpViewState) ((IView) ((GeneralInternalInterfacePostp) this.desktop
          .getDesktop().getSelectedFrame()).getView()).getViewState()).getEdgeVisualizable();
      edgeState.setLabelFontType((String) this.edgesLabelsFontCombo.getSelectedItem());
      edgeState.setLabelSize((int) this.edgesLabelsFontSizeDecimalField.getValue());
      edgeState.setLabelStyle((byte) this.edgesLabelsFontStyleCombo.getSelectedIndex());
      edgeState.setLabelColor(this.edgesLabelsColorField.getBackground());
      edgeState.setLabelOn(this.edgesLabelsOnCheckBox.isSelected());
      edgeState.setLabelOn(!this.edgesLabelsOffCheckBox.isSelected());
      edgeState.setColor(this.edgesLinesColorField.getBackground());
      edgeState.setWidth((float) this.edgesLinesWidthDecimalField.getValue());

      VertexVisualizable vertexState = ((PostpViewState) ((IView) ((GeneralInternalInterfacePostp) this.desktop
          .getDesktop().getSelectedFrame()).getView()).getViewState()).getVertexVisualizable();
      vertexState.setLabelFontType((String) this.verticesLabelsFontCombo.getSelectedItem());
      vertexState.setLabelSize((int) this.verticesLabelsFontSizeDecimalField.getValue());
      vertexState.setLabelStyle((byte) this.verticesLabelsFontStyleCombo.getSelectedIndex());
      vertexState.setLabelColor(this.verticesLabelsColorField.getBackground());
      vertexState.setLabelOn(this.verticesLabelsOnCheckBox.isSelected());
      vertexState.setLabelOn(!this.verticesLabelsOffCheckBox.isSelected());
      vertexState.setCoordsOn(this.verticesCoordsOnCheckBox.isSelected());
      vertexState.setCoordsOn(!this.verticesCoordsOffCheckBox.isSelected());
      vertexState.setColor(this.verticesMarksColorField.getBackground());
      vertexState.setMarkSize((int) this.verticesMarksSizeDecimalField.getValue());

      FaceVisualizable faceState = ((PostpViewState) ((IView) ((GeneralInternalInterfacePostp) this.desktop
          .getDesktop().getSelectedFrame()).getView()).getViewState()).getFaceVisualizable();
      faceState.setLabelFontType((String) this.facesLabelsFontCombo.getSelectedItem());
      faceState.setLabelSize((int) this.facesLabelsFontSizeDecimalField.getValue());
      faceState.setLabelStyle((byte) this.facesLabelsFontStyleCombo.getSelectedIndex());
      faceState.setLabelColor(this.facesLabelsColorField.getBackground());
      faceState.setLabelOn(this.facesLabelsOnCheckBox.isSelected());
      faceState.setLabelOn(!this.facesLabelsOffCheckBox.isSelected());
      faceState.setFillType((String) this.facesFillTypeCombo.getSelectedItem());
      faceState.setColor(this.facesColorField.getBackground());

      PostpViewState vs = ((PostpViewState) ((IView) ((GeneralInternalInterfacePostp) this.desktop
          .getDesktop().getSelectedFrame()).getView()).getViewState());
      vs.setGridIncrements(this.gridwidthField.getValue(), this.gridheightField.getValue(),
          this.gridheightField.getValue());
      vs.setGridColor(this.gridColorField.getBackground());
      vs.setBgcolor(this.backgroundColorField.getBackground());
      // ((InterfacePostp)this.desktop.getDesktop().getSelectedFrame()).interfaceSettingsUpdate
      // ();
      ((PostpView) ((GeneralInternalInterfacePostp) this.desktop.getDesktop().getSelectedFrame())
          .getView()).getDrawingArea().setGridColor(this.gridColorField.getBackground());
      // ((PostpJOGLView)((InternalInterfacePostpJOGL)
      // this.desktop.getDesktop().getSelectedFrame()).getView()).getDrawingAreaJOGL().setGridIncs(this.gridwidthField.getValue(),
      // this.gridheightField.getValue());
      ((PostpView) ((GeneralInternalInterfacePostp) this.desktop.getDesktop().getSelectedFrame())
          .getView()).getDrawingArea().repaint();

      this.state.getEdgeVisualizable()
          .setLabelFontType((String) this.edgesLabelsFontCombo.getSelectedItem());
      this.state.getEdgeVisualizable()
          .setLabelSize((int) this.edgesLabelsFontSizeDecimalField.getValue());
      this.state.getEdgeVisualizable()
          .setLabelStyle((byte) this.edgesLabelsFontStyleCombo.getSelectedIndex());
      this.state.getEdgeVisualizable().setLabelColor(this.edgesLabelsColorField.getBackground());
      this.state.getEdgeVisualizable().setLabelOn(this.edgesLabelsOnCheckBox.isSelected());
      this.state.getEdgeVisualizable().setLabelOn(!this.edgesLabelsOffCheckBox.isSelected());
      this.state.getEdgeVisualizable().setColor(this.edgesLinesColorField.getBackground());
      this.state.getEdgeVisualizable()
          .setWidth((float) this.edgesLinesWidthDecimalField.getValue());

      this.state.getVertexVisualizable()
          .setLabelFontType((String) this.verticesLabelsFontCombo.getSelectedItem());
      this.state.getVertexVisualizable()
          .setLabelSize((int) this.verticesLabelsFontSizeDecimalField.getValue());
      this.state.getVertexVisualizable()
          .setLabelStyle((byte) this.verticesLabelsFontStyleCombo.getSelectedIndex());
      this.state.getVertexVisualizable()
          .setLabelColor(this.verticesLabelsColorField.getBackground());
      this.state.getVertexVisualizable().setLabelOn(this.verticesLabelsOnCheckBox.isSelected());
      this.state.getVertexVisualizable().setLabelOn(!this.verticesLabelsOffCheckBox.isSelected());
      this.state.getVertexVisualizable().setCoordsOn(this.verticesCoordsOnCheckBox.isSelected());
      this.state.getVertexVisualizable().setCoordsOn(!this.verticesCoordsOffCheckBox.isSelected());
      this.state.getVertexVisualizable()
          .setLabelColor(this.verticesMarksColorField.getBackground());
      this.state.getVertexVisualizable()
          .setMarkSize((int) this.verticesMarksSizeDecimalField.getValue());

      this.state.getFaceVisualizable()
          .setLabelFontType((String) this.facesLabelsFontCombo.getSelectedItem());
      this.state.getFaceVisualizable()
          .setLabelSize((int) this.facesLabelsFontSizeDecimalField.getValue());
      this.state.getFaceVisualizable()
          .setLabelStyle((byte) this.facesLabelsFontStyleCombo.getSelectedIndex());
      this.state.getFaceVisualizable().setLabelColor(this.facesLabelsColorField.getBackground());
      this.state.getFaceVisualizable().setLabelOn(this.facesLabelsOnCheckBox.isSelected());
      this.state.getFaceVisualizable().setLabelOn(!this.facesLabelsOffCheckBox.isSelected());
      this.state.getFaceVisualizable()
          .setFillType((String) this.facesFillTypeCombo.getSelectedItem());
      this.state.getFaceVisualizable().setColor(this.facesColorField.getBackground());

      this.state.setGridIncrements(this.gridwidthField.getValue(), this.gridheightField.getValue(),
          this.gridheightField.getValue());
      this.state.setGridColor(this.gridColorField.getBackground());
      this.state.setBgcolor(this.backgroundColorField.getBackground());

      this.desktop.repaint();
      ((PostpView) ((GeneralInternalInterfacePostp) this.desktop.getDesktop().getSelectedFrame())
          .getView()).getDrawingArea().display();
    }

  }

  /**
   * The action of the field.
   * 
   * @param e the event.
   */
  private void edgesLabelsColorActionPerformed(ActionEvent e) {
    edgesLabelsColorField.setBackground(JColorChooser.showDialog(this, "Choose Label Color",
        edgesLabelsColorField.getBackground()));
  }

  /**
   * The action of the field.
   * 
   * @param e the event.
   */
  private void edgesLinesColorActionPerformed(ActionEvent e) {
    edgesLinesColorField.setBackground(
        JColorChooser.showDialog(this, "Choose Line Color", edgesLinesColorField.getBackground()));
  }

  /**
   * The action of the field.
   * 
   * @param e the event.
   */
  private void verticesLabelsColorActionPerformed(ActionEvent e) {
    verticesLabelsColorField.setBackground(JColorChooser.showDialog(this, "Choose Label Color",
        verticesLabelsColorField.getBackground()));
  }

  /**
   * The action of the field.
   * 
   * @param e the event.
   */
  private void verticesMarksColorActionPerformed(ActionEvent e) {
    verticesMarksColorField.setBackground(JColorChooser.showDialog(this, "Choose Marks Color",
        verticesMarksColorField.getBackground()));
  }

  /**
   * The action of the field.
   * 
   * @param e the event.
   */
  private void facesLabelsColorActionPerformed(ActionEvent e) {
    facesLabelsColorField.setBackground(JColorChooser.showDialog(this, "Choose Label Color",
        facesLabelsColorField.getBackground()));
  }

  /**
   * The action of the field.
   * 
   * @param e the event.
   */
  private void facesLinesColorActionPerformed(ActionEvent e) {
    facesColorField.setBackground(
        JColorChooser.showDialog(this, "Choose Line Color", facesColorField.getBackground()));
  }

  /**
   * The action of the field.
   * 
   * @param e the event.
   */
  private void gridColorActionPerformed(ActionEvent e) {
    gridColorField.setBackground(
        JColorChooser.showDialog(this, "Choose Grid Color", gridColorField.getBackground()));
  }

  /**
   * The action of the field.
   * 
   * @param e the event.
   */
  private void backgroundColorActionPerformed(ActionEvent e) {
    backgroundColorField.setBackground(JColorChooser.showDialog(this, "Choose Background Color",
        backgroundColorField.getBackground()));
  }

  /**
   * Auxiliary class.
   */
  private class ChoiceListenerEdgesLabelOn implements ActionListener {
    /** {@inheritDoc} */
    public void actionPerformed(ActionEvent event) {
      if (edgesLabelsOnCheckBox.isSelected()) {
        edgesLabelsOnCheckBox.setSelected(true);
        edgesLabelsOffCheckBox.setSelected(false);
      } else {
        edgesLabelsOnCheckBox.setSelected(false);
        edgesLabelsOffCheckBox.setSelected(true);
      }
    }
  }

  /**
   * Auxiliary class.
   */
  private class ChoiceListenerEdgesLabelOff implements ActionListener {
    /** {@inheritDoc} */
    public void actionPerformed(ActionEvent event) {
      if (edgesLabelsOffCheckBox.isSelected()) {
        edgesLabelsOnCheckBox.setSelected(false);
        edgesLabelsOffCheckBox.setSelected(true);
      } else {
        edgesLabelsOnCheckBox.setSelected(true);
        edgesLabelsOffCheckBox.setSelected(false);
      }
    }
  }

  /**
   * Auxiliary class.
   */
  private class ChoiceListenerVerticesLabelOn implements ActionListener {
    /** {@inheritDoc} */
    public void actionPerformed(ActionEvent event) {
      if (verticesLabelsOnCheckBox.isSelected()) {
        verticesLabelsOnCheckBox.setSelected(true);
        verticesLabelsOffCheckBox.setSelected(false);
      } else {
        verticesLabelsOnCheckBox.setSelected(false);
        verticesLabelsOffCheckBox.setSelected(true);
      }
    }
  }

  /**
   * Auxiliary class.
   */
  private class ChoiceListenerVerticesLabelOff implements ActionListener {
    /** {@inheritDoc} */
    public void actionPerformed(ActionEvent event) {
      if (verticesLabelsOffCheckBox.isSelected()) {
        verticesLabelsOnCheckBox.setSelected(false);
        verticesLabelsOffCheckBox.setSelected(true);
      } else {
        verticesLabelsOnCheckBox.setSelected(true);
        verticesLabelsOffCheckBox.setSelected(false);
      }
    }
  }

  /**
   * Auxiliary class.
   */
  private class ChoiceListenerVerticesCoordsOn implements ActionListener {
    /** {@inheritDoc} */
    public void actionPerformed(ActionEvent event) {
      if (verticesCoordsOnCheckBox.isSelected()) {
        verticesCoordsOnCheckBox.setSelected(true);
        verticesCoordsOffCheckBox.setSelected(false);
      } else {
        verticesCoordsOnCheckBox.setSelected(false);
        verticesCoordsOffCheckBox.setSelected(true);
      }
    }
  }

  /**
   * Auxiliary class.
   */
  private class ChoiceListenerVerticesCoordsOff implements ActionListener {
    /** {@inheritDoc} */
    public void actionPerformed(ActionEvent event) {
      if (verticesCoordsOffCheckBox.isSelected()) {
        verticesCoordsOnCheckBox.setSelected(false);
        verticesCoordsOffCheckBox.setSelected(true);
      } else {
        verticesCoordsOnCheckBox.setSelected(true);
        verticesCoordsOffCheckBox.setSelected(false);
      }
    }
  }

  /**
   * Auxiliary class.
   */
  private class ChoiceListenerFacesLabelOn implements ActionListener {
    /** {@inheritDoc} */
    public void actionPerformed(ActionEvent event) {
      if (facesLabelsOnCheckBox.isSelected()) {
        facesLabelsOnCheckBox.setSelected(true);
        facesLabelsOffCheckBox.setSelected(false);
      } else {
        facesLabelsOnCheckBox.setSelected(false);
        facesLabelsOffCheckBox.setSelected(true);
      }
    }
  }

  /**
   * Auxiliary class.
   */
  private class ChoiceListenerFacesLabelOff implements ActionListener {
    /** {@inheritDoc} */
    public void actionPerformed(ActionEvent event) {
      if (facesLabelsOffCheckBox.isSelected()) {
        facesLabelsOnCheckBox.setSelected(false);
        facesLabelsOffCheckBox.setSelected(true);
      } else {
        facesLabelsOnCheckBox.setSelected(true);
        facesLabelsOffCheckBox.setSelected(false);
      }
    }
  }

  /**
   * Auxiliary class.
   */
  private class ChoiceListenerAllFrames implements ActionListener {
    /** {@inheritDoc} */
    public void actionPerformed(ActionEvent event) {
      if (allFrames.isSelected()) {
        allFrames.setSelected(true);
        selectedFrame.setSelected(false);
      } else {
        allFrames.setSelected(false);
        selectedFrame.setSelected(true);
      }
    }
  }

  /**
   * Auxiliary class.
   */
  private class ChoiceListenerSelcetedFrames implements ActionListener {
    /** {@inheritDoc} */
    public void actionPerformed(ActionEvent event) {
      if (selectedFrame.isSelected()) {
        allFrames.setSelected(false);
        selectedFrame.setSelected(true);
      } else {
        allFrames.setSelected(true);
        selectedFrame.setSelected(false);
      }
    }
  }

  /**
   * Sets the number format.
   */
  private void setUpFormat() {
    numberFormat = NumberFormat.getNumberInstance(Locale.UK);
    numberFormat.setMaximumFractionDigits(3);
  }

  /**
   * The method return the desktop.
   * 
   * @return Returns The desktop.
   */
  public InsaneInterface getDesktop() {
    return desktop;
  }

  /**
   * @param desktop The desktop to set.
   */
  public void setDesktop(InsaneInterface desktop) {
    this.desktop = desktop;
  }

  /**
   * The method return the intFrame.
   * 
   * @return Returns The intFrame.
   */
  public JInternalFrame getIntFrame() {
    return intFrame;
  }

}
