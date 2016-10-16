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
import br.ufmg.dees.insane.commons.view.jogl.ViewState;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Solid;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.model.postp.PostpModel;
import br.ufmg.dees.insane.ui.rich.postp.GeneralInternalInterfacePostp;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.plotmodel.Axis;
import br.ufmg.dees.insane.util.plotmodel.ISequence;
import br.ufmg.dees.insane.util.plotmodel.PlotModel;
import br.ufmg.dees.insane.xyzplot.view.InternalInterfaceXyzPlot;
import br.ufmg.dees.insane.xyzplot.view.XyzPlotViewState;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

/**
 * A dialog used to create and show sequences in a graphic.
 * 
 * @author Samuel Penna, Roque Pitangueira
 */
public class AddGraphicDialog extends JDialog {

  private static final long serialVersionUID = 1L;

  private ResourceBundle bundle;
  private GeneralInternalInterfacePostp intFrame;
  private XyzPlotViewState xyPlotViewState;
  private PostpModel postpModel;
  private JList<String> createdSequencesList;
  private JTextField nodeLabelField;
  private JTextField sequenceTitleField;
  private JComboBox<String> xAxisValuesCombo;
  private JComboBox<String> yAxisValuesCombo;
  private JButton newButton;
  private JButton addButton;
  private JButton deleteSequenceButton;
  private JButton modifySequenceButton;
  private JButton viewSequenceButton;
  private JButton clearSelectionButton;
  private JComboBox<String> initialStepField;
  private JComboBox<String> finalStepField;
  private JButton okButton;
  private JButton cancelButton;
  private JCheckBox onNodes;
  private JCheckBox onDegeneration;
  private JScrollPane scrollCreate;
  private final JPanel createPane = new JPanel();
  private JPanel contentPane;
  private String[] keysValues;
  private String[] keysValuesDG;
  private ArrayList<Vertex> selection = new ArrayList<Vertex>();
  private final ArrayList<ISequence> sequences = new ArrayList<ISequence>();
  private Axis xAxis;
  private Axis yAxis;
  private int ini;
  private int fin;
  private final String[] stepLabels;

  /**
   * The constructor of this class.
   * 
   * @param parent The parent interface.
   * @param vs The view state.
   */
  public AddGraphicDialog(GeneralInternalInterfacePostp parent, ViewState vs) {
    this.intFrame = parent;
    this.postpModel = this.intFrame.getPostpModel();
    this.xyPlotViewState = new XyzPlotViewState();
    stepLabels = this.intFrame.getStepLabels();
    this.ini = 0;
    this.fin = this.intFrame.getPostpModel().getModelList().size() - 1;
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.ui.rich.postp.langpack.UiRichPostp",
        intFrame.getOwner().getLocale());
    this.setTitle(bundle.getString("dlgAddGraphicTitle"));
  }

  /**
   * Initializes the dialog.
   */
  @SuppressWarnings({ "unchecked", "rawtypes" })
  public void init() {
    this.setTitle(
        bundle.getString("dlgAddGraphicTitle") + " - " + this.intFrame.getPostpModel().getLabel());
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    // Sets up the create panel
    JPanel sPane = new JPanel();
    sPane.setLayout(new BoxLayout(sPane, BoxLayout.Y_AXIS));
    sPane.add(createPane);
    createPane.setLayout(new GridLayout(5, 2, 2, 2));
    createPane.setMaximumSize(new Dimension(400, 125));
    createPane.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createTitledBorder(bundle.getString("dlgCreateSequence")),
        BorderFactory.createEmptyBorder(2, 2, 2, 2)));

    createPane.add(new JLabel(bundle.getString("dlgNodeLabel")));
    nodeLabelField = new JTextField();
    nodeLabelField.setBackground(Color.WHITE);
    nodeLabelField.setForeground(Color.BLACK);
    nodeLabelField.setEditable(true);
    nodeLabelField.setEnabled(false);
    createPane.add(nodeLabelField);

    xAxisValuesCombo = new JComboBox<String>(keysValues);
    createPane.add(new JLabel(bundle.getString("dlgXAxisValue")));
    xAxisValuesCombo.setMaximumSize(new Dimension(150, 25));
    xAxisValuesCombo.setPreferredSize(new Dimension(150, 25));
    xAxisValuesCombo.setMinimumSize(new Dimension(150, 25));
    xAxisValuesCombo.setSize(new Dimension(150, 25));
    xAxisValuesCombo.setEnabled(false);
    createPane.add(xAxisValuesCombo);

    yAxisValuesCombo = new JComboBox<String>(keysValues);
    createPane.add(new JLabel(bundle.getString("dlgYAxisValue")));
    yAxisValuesCombo.setMaximumSize(new Dimension(150, 25));
    yAxisValuesCombo.setPreferredSize(new Dimension(150, 25));
    yAxisValuesCombo.setMinimumSize(new Dimension(150, 25));
    yAxisValuesCombo.setSize(new Dimension(150, 25));
    yAxisValuesCombo.setEnabled(false);
    createPane.add(yAxisValuesCombo);

    createPane.add(new JLabel(bundle.getString("dlgSequenceTitle")));
    sequenceTitleField = new JTextField();
    sequenceTitleField.setBackground(Color.WHITE);
    sequenceTitleField.setForeground(Color.BLACK);
    sequenceTitleField.setEditable(true);
    sequenceTitleField.setEnabled(false);
    createPane.add(sequenceTitleField);

    onNodes = new JCheckBox(bundle.getString("dlgOnNodes"));
    onNodes.setSelected(true);
    onNodes.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        if (onNodes.isSelected()) {
          xAxisValuesCombo.setModel(new DefaultComboBoxModel(keysValues));
          yAxisValuesCombo.setModel(new DefaultComboBoxModel(keysValues));
          onNodes.setSelected(true);
          onDegeneration.setSelected(false);
        } else {
          xAxisValuesCombo.setModel(new DefaultComboBoxModel(keysValuesDG));
          yAxisValuesCombo.setModel(new DefaultComboBoxModel(keysValuesDG));
          onNodes.setSelected(false);
          onDegeneration.setSelected(true);
        }
      }
    });
    createPane.add(onNodes);

    onDegeneration = new JCheckBox(bundle.getString("dlgOnDegeneration"));
    onDegeneration.setSelected(false);
    onDegeneration.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        if (onDegeneration.isSelected()) {
          xAxisValuesCombo.setModel(new DefaultComboBoxModel(keysValuesDG));
          yAxisValuesCombo.setModel(new DefaultComboBoxModel(keysValuesDG));
          onNodes.setSelected(false);
          onDegeneration.setSelected(true);
        } else {
          xAxisValuesCombo.setModel(new DefaultComboBoxModel(keysValues));
          yAxisValuesCombo.setModel(new DefaultComboBoxModel(keysValues));
          onNodes.setSelected(true);
          onDegeneration.setSelected(false);
        }

      }
    });
    createPane.add(onDegeneration);

    // setting the createdSequencesPane
    JPanel createdSequencesPane = new JPanel();
    createdSequencesPane.setSize(new Dimension(500, 500));
    createdSequencesPane.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createTitledBorder(bundle.getString("dlgSequencesList")),
        BorderFactory.createEmptyBorder(2, 2, 2, 2)));
    createdSequencesPane.setLayout(new BoxLayout(createdSequencesPane, BoxLayout.Y_AXIS));
    createdSequencesList = new JList<String>();
    createdSequencesList.setBackground(Color.BLACK);
    createdSequencesList.setForeground(Color.GREEN);
    createdSequencesList.setVisibleRowCount(5);
    createdSequencesList.setFixedCellHeight(20);
    createdSequencesList.setFixedCellWidth(300);
    createdSequencesList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
    createdSequencesList.setAutoscrolls(true);
    scrollCreate = new JScrollPane(createdSequencesList);
    createdSequencesPane.add(scrollCreate);

    newButton = new JButton(bundle.getString("dlgNew"));
    addButton = new JButton(bundle.getString("dlgAdd"));
    modifySequenceButton = new JButton(bundle.getString("dlgModify"));
    deleteSequenceButton = new JButton(bundle.getString("dlgDelete"));
    viewSequenceButton = new JButton(bundle.getString("dlgViewSelection"));
    clearSelectionButton = new JButton(bundle.getString("dlgClearSelection"));
    okButton = new JButton(bundle.getString("dlgOK1"));
    cancelButton = new JButton(bundle.getString("dlgCancel1"));

    contentPane = (JPanel) this.getContentPane();

    scrollCreate.setViewportView(createdSequencesList);

    if (this.selection.size() != 0) {
      nodeLabelField.setText(null);
      nodeLabelField.setEnabled(true);
      xAxisValuesCombo.setEnabled(true);
      yAxisValuesCombo.setEnabled(true);
      sequenceTitleField.setText(bundle.getString("dlgSequence") + " " + (sequences.size() + 1));
      sequenceTitleField.setEnabled(true);
      createPane.setEnabled(true);
      String text = "";
      // for(int i=0;i<this.selection.size();i++){
      text += this.selection.get(0).getId();
      // }
      nodeLabelField.setText(text);
    }

    newButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        nodeLabelField.setText(null);
        nodeLabelField.setEnabled(true);
        xAxisValuesCombo.setEnabled(true);
        yAxisValuesCombo.setEnabled(true);
        sequenceTitleField.setText(bundle.getString("dlgSequence") + " " + (sequences.size() + 1));
        sequenceTitleField.setEnabled(true);
        createPane.setEnabled(true);
      }
    });

    addButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        boolean b = createSequence();

        if (b) {
          nodeLabelField.setEnabled(false);
          xAxisValuesCombo.setEnabled(false);
          yAxisValuesCombo.setEnabled(false);
          sequenceTitleField.setEnabled(false);
          createPane.setEnabled(false);
        }

      }
    });

    modifySequenceButton.addActionListener(new ActionListener() {

      @SuppressWarnings("deprecation")
      public void actionPerformed(ActionEvent event) {
        if (createdSequencesList.getSelectedValues().length == 1) {
          ISequence seq = getSequence((String) createdSequencesList.getSelectedValues()[0]);
          nodeLabelField.setText(bundle.getString("dlgNewNode"));
          sequenceTitleField.setText(seq.getLabel());

          nodeLabelField.setEnabled(true);
          xAxisValuesCombo.setEnabled(true);
          yAxisValuesCombo.setEnabled(true);
          sequenceTitleField.setEnabled(true);
          createPane.setEnabled(true);

        } else {
          modifyErrMessage();
        }

      }
    });

    deleteSequenceButton.addActionListener(new ActionListener() {
      @SuppressWarnings("deprecation")
      public void actionPerformed(ActionEvent event) {
        for (int i = 0; i < createdSequencesList.getSelectedValues().length; i++) {
          removeSequence((String) createdSequencesList.getSelectedValues()[i]);
        }
        setUpSequencesLabelsList();
      }
    });

    viewSequenceButton.addActionListener(new ActionListener() {
      @SuppressWarnings("deprecation")
      public void actionPerformed(ActionEvent event) {
        viewGraphic(createdSequencesList.getSelectedValues());
      }
    });

    clearSelectionButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        createdSequencesList.clearSelection();
      }
    });

    JLabel iniStep = new JLabel(bundle.getString("dlgStep") + " i");

    initialStepField = new JComboBox<String>();
    initialStepField.setEditable(false);
    initialStepField.setBackground(Color.WHITE);
    initialStepField.setAutoscrolls(true);
    initialStepField.setModel(new DefaultComboBoxModel(this.stepLabels));
    initialStepField.setSelectedIndex(0);

    JLabel finStep = new JLabel(bundle.getString("dlgStep") + " j");

    finalStepField = new JComboBox<String>();
    finalStepField.setEditable(false);
    finalStepField.setBackground(Color.WHITE);
    finalStepField.setAutoscrolls(true);
    finalStepField.setModel(new DefaultComboBoxModel(this.stepLabels));
    finalStepField.setSelectedIndex(this.stepLabels.length - 1);

    okButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        nodeLabelField.setText("");
        close();
      }
    });

    cancelButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        close();
      }
    });

    //
    // Adding components in the contentPane
    //
    contentPane.setLayout(null);
    addComponent(contentPane, createPane, 5, 5, 310, 175);
    addComponent(contentPane, newButton, 25, 185, 80, 25);
    addComponent(contentPane, addButton, 205, 185, 95, 25);
    addComponent(contentPane, createdSequencesPane, 320, 5, 240, 175);
    addComponent(contentPane, modifySequenceButton, 340, 185, 95, 25);
    addComponent(contentPane, deleteSequenceButton, 445, 185, 95, 25);
    addComponent(contentPane, viewSequenceButton, 580, 30, 125, 25);
    addComponent(contentPane, clearSelectionButton, 580, 60, 125, 25);

    addComponent(contentPane, iniStep, 580, 90, 75, 25);
    addComponent(contentPane, finStep, 655, 90, 75, 25);
    addComponent(contentPane, initialStepField, 580, 120, 75, 25);
    addComponent(contentPane, finalStepField, 655, 120, 75, 25);

    addComponent(contentPane, okButton, 580, 185, 85, 25);
    addComponent(contentPane, cancelButton, 670, 185, 85, 25);

    this.setSize(new Dimension(780, 255));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    this.setResizable(false);
    this.setAlwaysOnTop(true);
    // this.setVisible(true);

  }

  /**
   * Err message.
   */
  public void modifyErrMessage() {
    JOptionPane.showMessageDialog(this, bundle.getString("dlgError1"),
        bundle.getString("dlgErrorMessage1"), JOptionPane.ERROR_MESSAGE);
  }

  /**
   * Add Component Without a Layout Manager (Absolute Positioning).
   * 
   * @param container The frame container.
   * @param c The componente to be added.
   * @param x The x positon.
   * @param y The y position.
   * @param width The width of the component
   * @param height The height of the component
   */
  private void addComponent(Container container, Component c, int x, int y, int width, int height) {
    c.setBounds(x, y, width, height);
    container.add(c);
  }

  /**
   * The method creates a new sequence.
   * 
   * @return true or false.
   */
  @SuppressWarnings("unchecked")
  public boolean createSequence() {

    ini = this.intFrame.getPostpModel().getModelList().indexOf(
        this.intFrame.getPostpModel().getModelList().get(initialStepField.getSelectedIndex()));
    fin = this.intFrame.getPostpModel().getModelList().indexOf(
        this.intFrame.getPostpModel().getModelList().get(finalStepField.getSelectedIndex()));

    HalfEdgeDataStructure step = new HalfEdgeDataStructure();
    Vertex pointModel;
    ArrayList<IPoint3d> pointList = new ArrayList<IPoint3d>();
    ISequence sequence = new ISequence();

    boolean pointExist = true;
    boolean sequenceNameOk = true;

    this.postpModel = this.intFrame.getPostpModel();
    for (int i = ini; i <= fin; i++) {
      step = this.postpModel.getModelList().get(i).getModel();
      // on nodes list
      if (onNodes.isSelected()) {
        Vertex v = step.getVertex(nodeLabelField.getText(), step.getVerticesList());
        if (v != null) {
          pointModel = v;
          IPoint3d seqPoint = new IPoint3d();

          // Check if pointModel contains the respective value
          if (pointModel.getValues().containsKey(this.xAxisValuesCombo.getSelectedItem())) {
            if ((pointModel
                .getValue((String) this.xAxisValuesCombo.getSelectedItem())) instanceof Double) {
              double n = (Double) (pointModel
                  .getValue((String) this.xAxisValuesCombo.getSelectedItem()));
              seqPoint.setX(n);
            } else {
              seqPoint.setX(0.0);
            }
          }
          if (pointModel.getValues().containsKey(this.yAxisValuesCombo.getSelectedItem())) {
            if ((pointModel
                .getValue((String) this.yAxisValuesCombo.getSelectedItem())) instanceof Double) {
              double n = (Double) (pointModel
                  .getValue((String) this.yAxisValuesCombo.getSelectedItem()));
              seqPoint.setY(n);
            } else {
              seqPoint.setY(0.0);
            }
          }

          if (step.getValues().containsKey(this.xAxisValuesCombo.getSelectedItem())) {
            if ((step
                .getValue((String) this.xAxisValuesCombo.getSelectedItem())) instanceof Double) {
              double n = ((Double) step.getValue((String) this.xAxisValuesCombo.getSelectedItem()));
              seqPoint.setX(n);
            } else {
              seqPoint.setX(0.0);
            }
          }
          if (step.getValues().containsKey(this.yAxisValuesCombo.getSelectedItem())) {
            if ((step
                .getValue((String) this.yAxisValuesCombo.getSelectedItem())) instanceof Double) {
              double n = ((Double) step.getValue((String) this.yAxisValuesCombo.getSelectedItem()));
              seqPoint.setY(n);
            } else {
              seqPoint.setY(0.0);
            }
          }
          pointList.add(seqPoint);
        }
      } else {
        String nid = nodeLabelField.getText();
        LinkedList<Solid> fList = step.getSolidsList();
        for (int k = 0; k < fList.size(); k++) {
          Solid solid = fList.get(k);
          LinkedList<Vertex> gaussPoints = (LinkedList<Vertex>) solid
              .getValue("DegenerationsPoints");
          for (int m = 0; m < gaussPoints.size(); m++) {
            Vertex v = gaussPoints.get(m);
            if (v.getId().equals(nid)) {
              pointModel = v;
              IPoint3d seqPoint = new IPoint3d();

              // Check if pointModel contains the respective value
              if (pointModel.getValues().containsKey(this.xAxisValuesCombo.getSelectedItem())) {
                if ((pointModel.getValue(
                    (String) this.xAxisValuesCombo.getSelectedItem())) instanceof Double) {
                  seqPoint.setX((Double) pointModel
                      .getValue((String) this.xAxisValuesCombo.getSelectedItem()));
                } else {
                  seqPoint.setX(0.0);
                }
              }
              if (pointModel.getValues().containsKey(this.yAxisValuesCombo.getSelectedItem())) {
                if ((pointModel.getValue(
                    (String) this.yAxisValuesCombo.getSelectedItem())) instanceof Double) {
                  seqPoint.setY((Double) pointModel
                      .getValue((String) this.yAxisValuesCombo.getSelectedItem()));
                } else {
                  seqPoint.setY(0.0);
                }
              }

              if (step.getValues().containsKey(this.xAxisValuesCombo.getSelectedItem())) {

                if ((step.getValue(
                    (String) this.xAxisValuesCombo.getSelectedItem())) instanceof Double) {
                  seqPoint.setX(
                      (Double) step.getValue((String) this.xAxisValuesCombo.getSelectedItem()));
                } else {
                  seqPoint.setX(0.0);
                }
              }
              if (step.getValues().containsKey(this.yAxisValuesCombo.getSelectedItem())) {

                if ((step.getValue(
                    (String) this.yAxisValuesCombo.getSelectedItem())) instanceof Double) {
                  seqPoint.setY(
                      (Double) step.getValue((String) this.yAxisValuesCombo.getSelectedItem()));
                } else {
                  seqPoint.setY(0.0);
                }
              }
              pointList.add(seqPoint);

            }
          }

        }
      }

    }

    if (pointList.size() == 0) {
      JOptionPane.showMessageDialog(this, bundle.getString("dlgError2"),
          bundle.getString("dlgErrorMessage2"), JOptionPane.ERROR_MESSAGE);
      pointExist = false;
    }
    if (sequenceTitleField.getText().equals(" ") || sequenceTitleField.getText().equals("")) {
      JOptionPane.showMessageDialog(this, bundle.getString("dlgError5"),
          bundle.getString("dlgErrorMessage2"), JOptionPane.ERROR_MESSAGE);
      sequenceNameOk = false;
    }

    if (pointExist && sequenceNameOk) {
      Rectangle2D.Double minMax = findMinMax(pointList);

      IPoint3d inf = new IPoint3d(minMax.x, minMax.y);
      IPoint3d sup = new IPoint3d(minMax.width, minMax.height);

      sequence = new ISequence(sequenceTitleField.getText(), pointList, inf, sup);
    }

    if (pointExist && sequenceNameOk) {
      if (getSequence(sequence.getLabel()) == null) {
        addSequence(sequence);
        setUpSequencesLabelsList();
      } else if (getSequence(sequence.getLabel()) != null) {
        removeSequence(sequence.getLabel());
        addSequence(sequence);
        setUpSequencesLabelsList();
      }
    }
    return true;
  }

  /**
   * Show the graphics.
   * 
   * @param sequencesLabels The labels of the sequences.
   */
  @SuppressWarnings("deprecation")
  public void viewGraphic(Object[] sequencesLabels) {
    ArrayList<ISequence> sequencesSelection = new ArrayList<ISequence>();

    for (int i = 0; i < sequencesLabels.length; i++) {
      sequencesSelection.add(getSequence((String) sequencesLabels[i]));
    }

    double xMin = (sequencesSelection.get(0)).getPointsList().get(0).getX();
    double yMin = (sequencesSelection.get(0)).getPointsList().get(0).getY();
    double xMax = (sequencesSelection.get(0)).getPointsList().get(0).getX();
    double yMax = (sequencesSelection.get(0)).getPointsList().get(0).getY();

    if (createdSequencesList.getSelectedValues().length == 0) {
      JOptionPane.showMessageDialog(this, bundle.getString("dlgError3"),
          bundle.getString("dlgErrorMessage3"), JOptionPane.ERROR_MESSAGE);
    } else {
      for (int i = 0; i < sequencesSelection.size(); i++) {
        Rectangle2D.Double minMax = findMinMax(
            (ArrayList<IPoint3d>) (sequencesSelection.get(i)).getPointsList());
        if (minMax.x <= xMin) {
          xMin = minMax.x;
        }
        if (minMax.y <= yMin) {
          yMin = minMax.y;
        }
        if (minMax.width >= xMax) {
          xMax = minMax.width;
        }
        if (minMax.height >= yMax) {
          yMax = minMax.height;
        }
      }

      // creating Axis
      IPoint3d originX = new IPoint3d(xMin, yMin);
      IPoint3d endX = new IPoint3d(xMax, yMin);

      Axis xx = new Axis((xAxisValuesCombo.getSelectedItem() + "").trim(), originX, endX);
      xx.setMainMark(Math.abs(xMax - xMin) / 10);
      xx.setSecondaryMark(Math.abs(xMax - xMin) / 20);

      IPoint3d originY = new IPoint3d(xMin, yMin);
      IPoint3d endY = new IPoint3d(xMin, yMax);

      Axis yy = new Axis((yAxisValuesCombo.getSelectedItem() + "").trim(), originY, endY);
      yy.setMainMark(Math.abs(yMax - yMin) / 10);
      yy.setSecondaryMark(Math.abs(xMax - xMin) / 20);

      ArrayList<Axis> axis = new ArrayList<Axis>();
      axis.add(xx);
      axis.add(yy);

      // Creating a XYPLot
      PlotModel graphicTest = new PlotModel(postpModel.getLabel(),
          (yAxisValuesCombo.getSelectedItem() + "_x_" + xAxisValuesCombo.getSelectedItem()).trim(),
          axis, sequencesSelection);
      InternalInterfaceXyzPlot xyPlotIntFrame = new InternalInterfaceXyzPlot();
      xyPlotIntFrame.setPlotModel(graphicTest);
      xyPlotIntFrame.validate();
      xyPlotIntFrame.show();
      this.intFrame.getOwner().addInternalFrame(xyPlotIntFrame);
    }
    ((IView) this.intFrame.getView()).getController().getSelections().clear();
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
    double xMin = 0.0;
    double yMin = 0.0;
    double xMax = 0.0;
    double yMax = 0.0;

    for (int i = 0; i < sequences.size(); i++) {
      Rectangle2D.Double minMax = findMinMax(
          (ArrayList<IPoint3d>) (sequences.get(i)).getPointsList());
      if (minMax.getMinX() <= xMin) {
        xMin = minMax.getMinX();
      }
      if (minMax.getMinY() <= yMin) {
        yMin = minMax.getMinY();
      }
      if (minMax.getMaxX() >= xMax) {
        xMax = minMax.getMaxX();
      }
      if (minMax.getMaxY() >= yMax) {
        yMax = minMax.getMaxY();
      }
    }

    // creating Axis
    IPoint3d originX = new IPoint3d(xMin, 0);
    IPoint3d endX = new IPoint3d(xMax, 0);

    Axis xx = new Axis((xAxisValuesCombo.getSelectedItem() + "").trim(), originX, endX);
    xx.setMainMark(Math.abs(Math.abs(xMax) - Math.abs(xMin)) / 10);
    xx.setSecondaryMark(Math.abs(xMax - xMin) / 20);

    IPoint3d originY = new IPoint3d(0, yMin);
    IPoint3d endY = new IPoint3d(0, yMax);

    Axis yy = new Axis((yAxisValuesCombo.getSelectedItem() + "").trim(), originY, endY);
    yy.setMainMark(Math.abs(Math.abs(yMax) - Math.abs(yMin)) / 10);
    yy.setSecondaryMark(Math.abs(xMax - xMin) / 20);

    ArrayList<Axis> axis = new ArrayList<Axis>();
    axis.add(xx);
    axis.add(yy);

    // Creating a XYPLot
    PlotModel graphicTest = new PlotModel(postpModel.getLabel(),
        (xAxisValuesCombo.getSelectedItem() + " - " + yAxisValuesCombo.getSelectedItem()).trim(),
        axis, sequences);
    InternalInterfaceXyzPlot xyPlotIntFrame = new InternalInterfaceXyzPlot();
    xyPlotIntFrame.validate();
    xyPlotIntFrame.show();
    xyPlotIntFrame.setPlotModel(graphicTest);
    this.intFrame.getOwner().addInternalFrame(xyPlotIntFrame);

    ((IView) this.intFrame.getView()).getController().getSelections().clear();

  }

  /**
   * Sets the sequences labels in the selection list.
   */
  public void setUpSequencesLabelsList() {
    String[] createdSequences = new String[this.sequences.size()];
    for (int i = 0; i < this.sequences.size(); i++) {
      createdSequences[i] = (this.sequences.get(i)).getLabel();
    }
    this.createdSequencesList.setListData(createdSequences);
    createdSequences = new String[0];
  }

  /**
   * The method find the max and minimum to x and y coordinates of the draw's
   * points.
   * 
   * @return limits the draw's limits
   * @param pointsList The list of points.
   */
  public Rectangle2D.Double findMinMax(ArrayList<IPoint3d> pointsList) {

    double xMin = pointsList.get(0).getX();
    double yMin = pointsList.get(0).getY();
    double xMax = pointsList.get(0).getX();
    double yMax = pointsList.get(0).getY();

    for (int i = 0; i < pointsList.size(); i++) {
      if ((pointsList.get(i)).getX() <= xMin) {
        xMin = (pointsList.get(i)).getX();
      }
      if ((pointsList.get(i)).getY() <= yMin) {
        yMin = (pointsList.get(i)).getY();
      }
      if ((pointsList.get(i)).getX() >= xMax) {
        xMax = (pointsList.get(i)).getX();
      }
      if ((pointsList.get(i)).getY() >= yMax) {
        yMax = (pointsList.get(i)).getY();
      }
    }

    if (yMax == yMin) {
      yMin -= yMin / 10;
      yMax += yMax / 10;
    }
    if (xMax == xMin) {
      xMin -= xMin / 10;
      xMax += xMax / 10;
    }

    Rectangle2D.Double limits = new Rectangle2D.Double(xMin, yMin, xMax, yMax);
    return limits;

  }

  /**
   * @param sequence The sequence to e added.
   */
  public void addSequence(ISequence sequence) {
    this.sequences.add(sequence);
  }

  /**
   * @param sequence The sequence to be removed.
   */
  public void removeSequence(ISequence sequence) {
    this.sequences.remove(sequence);
  }

  /**
   * @param seqLabel The label of the sequence to be removed.
   */
  public void removeSequence(String seqLabel) {
    for (int i = 0; i < this.sequences.size(); i++) {
      if (seqLabel.equals((this.sequences.get(i)).getLabel())) {
        this.sequences.remove(i);
      }
    }
  }

  /**
   * Return a sequence with an specified label.
   * 
   * @param seqLabel The label of the sequence.
   * @return The specified sequence.
   */
  public ISequence getSequence(String seqLabel) {
    ISequence sequence;
    for (int i = 0; i < this.sequences.size(); i++) {
      if (seqLabel.equals((this.sequences.get(i)).getLabel())) {
        sequence = this.sequences.get(i);
        return sequence;
      }
    }
    return null;
  }

  /**
   * The method returns the postpModel.
   * 
   * @return the postpModel
   */
  public PostpModel getPostpModel() {
    return postpModel;
  }

  /**
   * Set PostpModel to postpModel.
   * 
   * @param postpModel the postpModel to set
   */
  public void setPostpModel(PostpModel postpModel) {
    this.postpModel = postpModel;
  }

  /**
   * The method returns the keysValues.
   * 
   * @return the keysValues
   */
  public String[] getKeysValues() {
    return keysValues;
  }

  /**
   * Set String[] to keysValues.
   * 
   * @param keysValues the keysValues to set
   */
  public void setKeysValues(String[] keysValues) {
    this.keysValues = keysValues;
  }

  /**
   * The method returns the keysValuesDG.
   * 
   * @return the keysValuesDG
   */
  public String[] getKeysValuesDG() {
    return keysValuesDG;
  }

  /**
   * Set String[] to keysValuesDG.
   * 
   * @param keysValuesDG the keysValuesDG to set
   */
  public void setKeysValuesDG(String[] keysValuesDG) {
    this.keysValuesDG = keysValuesDG;
  }

  /**
   * The method returns the xAxis.
   * 
   * @return the xAxis
   */
  public Axis getXAxis() {
    return xAxis;
  }

  /**
   * Set Axis to axis.
   * 
   * @param axis the xAxis to set
   */
  public void setXAxis(Axis axis) {
    xAxis = axis;
  }

  /**
   * The method returns the yAxis.
   * 
   * @return the yAxis
   */
  public Axis getYAxis() {
    return yAxis;
  }

  /**
   * Set Axis to axis.
   * 
   * @param axis the yAxis to set
   */
  public void setYAxis(Axis axis) {
    yAxis = axis;
  }

  /**
   * The method returns the intFrame.
   * 
   * @return the intFrame
   */
  public GeneralInternalInterfacePostp getIntFrame() {
    return intFrame;
  }

  /**
   * The method returns the xyPlotViewState.
   * 
   * @return the xyPlotViewState
   */
  public XyzPlotViewState getXYZPlotViewState() {
    return xyPlotViewState;
  }

  /**
   * The method returns the selection.
   * 
   * @return the selection
   */
  public ArrayList<Vertex> getSelection() {
    return selection;
  }

  /**
   * Set ArrayList to selection.
   * 
   * @param selection the selection to set
   */
  public void setSelection(ArrayList<Vertex> selection) {
    this.selection = selection;
  }

  /**
   * The method returns the sequences.
   * 
   * @return the sequences
   */
  public ArrayList<ISequence> getSequences() {
    return sequences;
  }

  /**
   * Return the JCheckBox.
   * 
   * @return the onNodes the JCheckBox.
   */
  public JCheckBox getOnNodes() {
    return onNodes;
  }

  /**
   * Set the JCheckBox to onNodes.
   * 
   * @param onNodes the onNodes to set
   */
  public void setOnNodes(JCheckBox onNodes) {
    this.onNodes = onNodes;
  }

  /**
   * Return the JCheckBox.
   * 
   * @return the onDegeneration the JCheckBox.
   */
  public JCheckBox getOnDegeneration() {
    return onDegeneration;
  }

  /**
   * Set the JCheckBox to onDegeneration.
   * 
   * @param onDegeneration the onDegeneration to set
   */
  public void setOnDegeneration(JCheckBox onDegeneration) {
    this.onDegeneration = onDegeneration;
  }

  /**
   * Return the JComboBox.
   * 
   * @return the xAxisValuesCombo the JComboBox.
   */
  public JComboBox<String> getxAxisValuesCombo() {
    return xAxisValuesCombo;
  }

  /**
   * Set the JComboBox to xAxisValuesCombo.
   * 
   * @param xAxisValuesCombo the xAxisValuesCombo to set
   */
  public void setxAxisValuesCombo(JComboBox<String> xAxisValuesCombo) {
    this.xAxisValuesCombo = xAxisValuesCombo;
  }

  /**
   * Return the JComboBox.
   * 
   * @return the yAxisValuesCombo the JComboBox.
   */
  public JComboBox<String> getyAxisValuesCombo() {
    return yAxisValuesCombo;
  }

  /**
   * Set the JComboBox to yAxisValuesCombo.
   * 
   * @param yAxisValuesCombo the yAxisValuesCombo to set
   */
  public void setyAxisValuesCombo(JComboBox<String> yAxisValuesCombo) {
    this.yAxisValuesCombo = yAxisValuesCombo;
  }

}
