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

package br.ufmg.dees.insane.ui.rich.full;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.problemdriver.Frame;
import br.ufmg.dees.insane.model.femmodel.problemdriver.FrameGeometricallyNonLinear;
import br.ufmg.dees.insane.model.femmodel.problemdriver.GeometricallyNonLinearTl;
import br.ufmg.dees.insane.model.femmodel.problemdriver.GeometricallyNonLinearUl;
import br.ufmg.dees.insane.model.femmodel.problemdriver.MfreePhysicallyNonLinear;
import br.ufmg.dees.insane.model.femmodel.problemdriver.Parametric;
import br.ufmg.dees.insane.model.femmodel.problemdriver.PhysicallyNonLinear;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.femmodel.problemdriver.RMThinPlateSubstituteShearStrain;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ReissnerMindlinThinPlate;
import br.ufmg.dees.insane.solution.AccelerationSuperposition;
import br.ufmg.dees.insane.solution.CentralDifference;
import br.ufmg.dees.insane.solution.DisplacementSuperposition;
import br.ufmg.dees.insane.solution.ModalVibration;
import br.ufmg.dees.insane.solution.NewmarkBeta;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.solution.WilsonTheta;
import br.ufmg.dees.insane.solution.iterativestrategy.CilindricalArcLengthControl;
import br.ufmg.dees.insane.solution.iterativestrategy.DisplacementControl;
import br.ufmg.dees.insane.solution.iterativestrategy.GeneralizedDisplacementControl;
import br.ufmg.dees.insane.solution.iterativestrategy.InitialOrthogonalArcLengthControl;
import br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.iterativestrategy.LoadControl;
import br.ufmg.dees.insane.solution.iterativestrategy.OrthogonalResidueControl;
import br.ufmg.dees.insane.solution.iterativestrategy.UpdateOrthogonalArcLengthControl;
import br.ufmg.dees.insane.solution.iterativestrategy.WorkControl;
import br.ufmg.dees.insane.solution.step.ModifiedNewtonRaphson;
import br.ufmg.dees.insane.solution.step.OrthogonalResidueStandardNewtonRaphson;
import br.ufmg.dees.insane.solution.step.StandardNewtonRaphson;
import br.ufmg.dees.insane.solution.step.Step;
import br.ufmg.dees.insane.ui.rich.attributes.GeneralInternalInterfaceAttributes;
import br.ufmg.dees.insane.util.eigenvaluesolver.EigenvalueSolver;
import br.ufmg.dees.insane.util.eigenvaluesolver.InverseIteration;
import br.ufmg.dees.insane.util.eigenvaluesolver.SubspaceIteration;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;

/**
 * This is a dialog to define the solution type.
 * 
 * @author Pitangueira, Roque & Cordeiro, Debora & Belem, Carlos
 * @since 13/01/2010
 */
public class ProcessorFullDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  public static final int OK_OPTION = 0;
  public static final int CANCEL_OPTION = 1;
  private int optionButton = CANCEL_OPTION;
  private JButton btnCancel, btnOk, btnCheck;
  private final GeneralInternalInterfaceAttributes intFrame;
  private JComboBox<String> cmbSolutionAnalysis, cmbSolutionType, cmbConvType;
  private JComboBox<String> cmbStep, cmbDampingType, cmbModalProblem, cmbDirectionControl;
  private JCheckBox chkBin, chkXml;
  private JRadioButton rdbAuto, rdbInter, rdbRemote;
  private int processorType = 1;
  private final ResourceBundle bundle;
  private int w, w2, h;
  private Container container;
  private Solution solution;
  private Step step;
  private EigenvalueSolver eigenvalueSolver;
  private Integer directionControl;
  private String dampingType;
  private String problemDriverKey = "All";
  private JTextField txtfEndTime;
  private JTextField txtfTimeStepLength;
  private JTextField txtfPrecision;
  private JTextField txtfNumberOfModes;
  private JTextField txtfHilberFactor;
  private JTextField txtfNewmarkFactor;
  private JTextField txtfThetaFactor;
  private JTextField txtfNumericalDampingFactor;
  private JTextField txtfNumMaxSteps;
  private JTextField txtfNumMaxIterations;
  private JTextField txtfTolerance;
  private JTextField txtfLoadFactor;
  private JTextField txtfNodeControl;
  private JTextField txtfActualDeltaTime;
  private JTextField txtfPrintStepIncr;
  private double endTime;
  private double timeStepLength;
  private double precision;
  private int numberOfModes;
  private double hilberFactor;
  private double newmarkFactor;
  private double thetaFactor;
  private double numericalDampingFactor;
  private int numMaxSteps;
  private int numMaxIterations;
  private double tolerance;
  private double loadFactor;
  private String nodeControl;
  private double actualDeltaTime;
  private int printStepIncr;
  private byte convType = 1;

  /**
   * The default constructor.
   * 
   * @param parent the active InternalInterfaceMesh.
   */
  public ProcessorFullDialog(GeneralInternalInterfaceAttributes parent) {
    this.intFrame = parent;
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.UiRichPrep",
        intFrame.getOwner().getLocale());
    this.w = 700;
    this.h = 555;
    this.w2 = w / 2;
    init();
    this.setTitle(bundle.getString("dlgProcessor_msg0"));
    this.setDimensionComponent(this, new Dimension(w, h));
    this.setLocationRelativeTo(null);
    this.setResizable(false);
    this.setModal(true);
    this.validate();
    this.setVisible(true);
  }

  /** Initializes the components of the dialog. */
  public void init() {

    container = getContentPane();
    container.add(BorderLayout.NORTH, getAnalysisPanel());
    container.add(BorderLayout.CENTER, getMainPanel());
    container.add(BorderLayout.SOUTH, getPanelButtons());

    this.enableSolutionParameters(bundle.getString("dlgSolution_msg1"));
  }

  /**
   * Returns the analysis model panel.
   * 
   * @return elemAnalysisPanel
   */
  private JPanel getAnalysisPanel() {

    Dimension dimAnalysisPanel = new Dimension(w, 45);
    Dimension dimTxtf = new Dimension(w - 20, 20);

    JPanel elemAnalysisPanel = new JPanel();
    elemAnalysisPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    elemAnalysisPanel
        .setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgAnalysis_msg0")));
    this.setDimensionComponent(elemAnalysisPanel, dimAnalysisPanel);

    JLabel label = new JLabel(intFrame.getFemModel().getAnalysisModelsList().get(0).getLabel());
    this.setDimensionComponent(label, dimTxtf);

    elemAnalysisPanel.add(label);

    return elemAnalysisPanel;
  }

  /**
   * Gets the main panel.
   * 
   * @return mainPanel
   */
  private JPanel getMainPanel() {

    JPanel mainPanel = new JPanel();
    mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.X_AXIS));
    this.setDimensionComponent(mainPanel, new Dimension(w, h - 70));

    JPanel column1Panel = new JPanel();
    column1Panel.setLayout(new BoxLayout(column1Panel, BoxLayout.Y_AXIS));
    this.setDimensionComponent(column1Panel, new Dimension(w2, h - 70));
    column1Panel.add(getProcessorModePanel());
    column1Panel.add(getSolutionAnalysisPanel());
    column1Panel.add(getSolutionTypePanel());
    column1Panel.add(getCheckPanel());
    column1Panel.add(getConvTypePanel());
    column1Panel.add(getStepPanel());
    column1Panel.add(getDampingTypePanel());
    column1Panel.add(getModalProblemPanel());
    column1Panel.add(getDirectionControlPanel());

    JPanel column2Panel = new JPanel();
    column2Panel.setLayout(new BoxLayout(column2Panel, BoxLayout.Y_AXIS));
    this.setDimensionComponent(column2Panel, new Dimension(w2, h - 70));
    column2Panel.add(getParametersPanel());

    mainPanel.add(column1Panel);
    mainPanel.add(column2Panel);

    return mainPanel;
  }

  /**
   * Returns the analysis model panel.
   * 
   * @return elemAnalysisPanel
   */
  private JPanel getCheckPanel() {

    JPanel checkPanel = new JPanel();
    checkPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 10));
    this.setDimensionComponent(checkPanel, new Dimension(w2, 35));

    Dimension dimButtons = new Dimension(w2 - 5, 20);
    btnCheck = new JButton(bundle.getString("dlgAnalysis_msg302"));
    this.setDimensionComponent(btnCheck, dimButtons);
    btnCheck.addActionListener(this);

    checkPanel.add(btnCheck);

    return checkPanel;

  }

  /**
   * Returns the analysis model panel.
   * 
   * @return elemAnalysisPanel
   */
  private JPanel getProcessorModePanel() {

    Dimension dimProcPanel = new Dimension(w, 50);
    Dimension dimRadioButton = new Dimension(100, 20);

    JPanel procModelPanel = new JPanel();
    procModelPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 0));
    procModelPanel
        .setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgProcessor_msg2")));
    this.setDimensionComponent(procModelPanel, dimProcPanel);

    rdbAuto = new JRadioButton();
    rdbAuto.setText(bundle.getString("dlgProcessor_msg3"));
    rdbAuto.setSelected(true);
    rdbAuto.addActionListener(this);
    this.setDimensionComponent(rdbAuto, dimRadioButton);

    rdbInter = new JRadioButton();
    rdbInter.setText(bundle.getString("dlgProcessor_msg4"));
    rdbInter.addActionListener(this);
    this.setDimensionComponent(rdbInter, dimRadioButton);

    rdbRemote = new JRadioButton();
    rdbRemote.setText(bundle.getString("dlgProcessor_msg11"));
    // rdbRemote.addActionListener(this);
    rdbRemote.setEnabled(false);
    this.setDimensionComponent(rdbRemote, dimRadioButton);

    ButtonGroup btnGrupo = new ButtonGroup();
    btnGrupo.add(rdbAuto);
    btnGrupo.add(rdbInter);
    btnGrupo.add(rdbRemote);

    procModelPanel.add(rdbAuto);
    procModelPanel.add(rdbInter);
    procModelPanel.add(rdbRemote);

    return procModelPanel;
  }

  /**
   * Returns the solution case panel.
   * 
   * @return solutionCasePanel
   */
  private JPanel getSolutionAnalysisPanel() {

    Dimension dimSolPanel = new Dimension(w2, 50);
    Dimension dimComboBox = new Dimension(w2 - 20, 20);

    JPanel solutionCasePanel = new JPanel();
    solutionCasePanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    solutionCasePanel
        .setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgProcessor_msg1")));
    this.setDimensionComponent(solutionCasePanel, dimSolPanel);

    cmbSolutionAnalysis = new JComboBox<String>();
    cmbSolutionAnalysis.addItem(bundle.getString("dlgSolution_msg1")); // Linear
                                                                       // Static
                                                                       // Analisys
    cmbSolutionAnalysis.addItem(bundle.getString("dlgSolution_msg2")); // Physically
                                                                       // Non-Linear
                                                                       // Static
                                                                       // Analysis
    cmbSolutionAnalysis.addItem(bundle.getString("dlgSolution_msg51")); // Geometrically
                                                                        // Non-Linear
                                                                        // Static
                                                                        // Analysis
                                                                        // (Framed)
    cmbSolutionAnalysis.addItem(bundle.getString("dlgSolution_msg3")); // Geometrically
                                                                       // Non-Linear
                                                                       // Static
                                                                       // Analysis
                                                                       // (TL)
    cmbSolutionAnalysis.addItem(bundle.getString("dlgSolution_msg4")); // Geometrically
                                                                       // Non-Linear
                                                                       // Static
                                                                       // Analysis
                                                                       // (UL)
    cmbSolutionAnalysis.addItem(bundle.getString("dlgSolution_msg5")); // Dynamic
                                                                       // Linear
                                                                       // Analysis
    cmbSolutionAnalysis.addActionListener(this);

    this.setDimensionComponent(cmbSolutionAnalysis, dimComboBox);

    solutionCasePanel.add(cmbSolutionAnalysis);

    return solutionCasePanel;
  }

  /**
   * Returns the solution type panel.
   * 
   * @return solutionTypePanel
   */
  private JPanel getSolutionTypePanel() {

    Dimension dimSolPanel = new Dimension(w2, 50);
    Dimension dimComboBox = new Dimension(w2 - 20, 20);

    JPanel solutionTypePanel = new JPanel();
    solutionTypePanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    solutionTypePanel
        .setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgSolution_msg0")));
    this.setDimensionComponent(solutionTypePanel, dimSolPanel);

    cmbSolutionType = new JComboBox<String>();
    cmbSolutionType.addItem(bundle.getString("dlgSolution_msg1")); // Linear
                                                                   // Static
                                                                   // Analisys
    cmbSolutionType.setEnabled(false);
    cmbSolutionType.addActionListener(this);

    this.setDimensionComponent(cmbSolutionType, dimComboBox);

    solutionTypePanel.add(cmbSolutionType);

    return solutionTypePanel;
  }

  /**
   * Returns the temp panel.
   * 
   * @return tempPanel
   */
  private JPanel getStepPanel() {

    Dimension dimSolPanel = new Dimension(w2, 50);
    Dimension dimComboBox = new Dimension(w2 - 20, 20);

    JPanel tempPanel = new JPanel();
    tempPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    tempPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgSolution_msg20")));
    this.setDimensionComponent(tempPanel, dimSolPanel);

    cmbStep = new JComboBox<String>();
    cmbStep.addItem(bundle.getString("dlgSolution_msg21")); // Standard Newton
                                                            // Raphson
    cmbStep.addItem(bundle.getString("dlgSolution_msg22")); // Modified Newton
                                                            // Raphson
    this.setDimensionComponent(cmbStep, dimComboBox);

    tempPanel.add(cmbStep);

    return tempPanel;
  }

  /**
   * Returns the convergence type panel.
   * 
   * @return tempPanel
   */
  private JPanel getConvTypePanel() {

    Dimension dimConvTypePanel = new Dimension(w2, 50);
    Dimension dimComboBox = new Dimension(w2 - 20, 20);

    JPanel tempPanel = new JPanel();
    tempPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    tempPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgSolution_msg218")));
    this.setDimensionComponent(tempPanel, dimConvTypePanel);

    cmbConvType = new JComboBox<String>();
    cmbConvType.addItem(bundle.getString("dlgSolution_msg219")); // Force
    cmbConvType.addItem(bundle.getString("dlgSolution_msg220")); // Displacement
    cmbConvType.addItem(bundle.getString("dlgSolution_msg221")); // Force and
                                                                 // Displacement
    this.setDimensionComponent(cmbConvType, dimComboBox);

    tempPanel.add(cmbConvType);

    return tempPanel;
  }

  /**
   * Returns the temp panel.
   * 
   * @return tempPanel
   */
  private JPanel getDampingTypePanel() {

    Dimension dimSolPanel = new Dimension(w2, 50);
    Dimension dimComboBox = new Dimension(w2 - 20, 20);

    JPanel tempPanel = new JPanel();
    tempPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    tempPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgSolution_msg24")));
    this.setDimensionComponent(tempPanel, dimSolPanel);

    cmbDampingType = new JComboBox<String>();
    cmbDampingType.addItem(bundle.getString("dlgSolution_msg25")); // prescribed
    cmbDampingType.addItem(bundle.getString("dlgSolution_msg26")); // material
    cmbDampingType.addItem(bundle.getString("dlgSolution_msg27")); // rayleigh
    this.setDimensionComponent(cmbDampingType, dimComboBox);

    tempPanel.add(cmbDampingType);

    return tempPanel;
  }

  /**
   * Returns the temp panel.
   * 
   * @return tempPanel
   */
  private JPanel getModalProblemPanel() {

    Dimension dimSolPanel = new Dimension(w2, 50);
    Dimension dimComboBox = new Dimension(w2 - 20, 20);

    JPanel tempPanel = new JPanel();
    tempPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    tempPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgSolution_msg28")));
    this.setDimensionComponent(tempPanel, dimSolPanel);

    cmbModalProblem = new JComboBox<String>();
    cmbModalProblem.addItem(bundle.getString("dlgSolution_msg29")); // Inverse
                                                                    // Iteration
    cmbModalProblem.addItem(bundle.getString("dlgSolution_msg30")); // Subspace
                                                                    // Iteration
    this.setDimensionComponent(cmbModalProblem, dimComboBox);

    tempPanel.add(cmbModalProblem);

    return tempPanel;
  }

  /**
   * Returns the temp panel.
   * 
   * @return tempPanel
   */
  private JPanel getDirectionControlPanel() {

    Dimension dimSolPanel = new Dimension(w2, 50);
    Dimension dimComboBox = new Dimension(w2 - 20, 20);

    JPanel tempPanel = new JPanel();
    tempPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    tempPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgSolution_msg31")));
    this.setDimensionComponent(tempPanel, dimSolPanel);

    cmbDirectionControl = new JComboBox<String>();
    cmbDirectionControl.addItem(bundle.getString("dlgSolution_msg32")); // Direction
                                                                        // X
    cmbDirectionControl.addItem(bundle.getString("dlgSolution_msg33")); // Direction
                                                                        // Y
    cmbDirectionControl.addItem(bundle.getString("dlgSolution_msg34")); // Direction
                                                                        // Z
    this.setDimensionComponent(cmbDirectionControl, dimComboBox);

    tempPanel.add(cmbDirectionControl);

    return tempPanel;
  }

  /**
   * Returns the solution fields panel.
   * 
   * @return fieldsTablePanel
   */
  private JPanel getParametersPanel() {

    Dimension dimParPanel = new Dimension(w2 - 10, 435);

    Dimension dimPanelC1 = new Dimension(250, 410);
    Dimension dimLbl = new Dimension(240, 20);

    Dimension dimPanelC2 = new Dimension(80, 410);
    Dimension dimTxtf = new Dimension(70, 20);

    JPanel parametersPanel = new JPanel();
    parametersPanel.setLayout(new BoxLayout(parametersPanel, BoxLayout.X_AXIS));
    parametersPanel
        .setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgSolution_msg104")));
    this.setDimensionComponent(parametersPanel, dimParPanel);

    JLabel lbl1 = new JLabel(bundle.getString("dlgSolution_msg201")); // "End
                                                                      // Time"
    this.setDimensionComponent(lbl1, dimLbl);

    JLabel lbl2 = new JLabel(bundle.getString("dlgSolution_msg202")); // "Time
                                                                      // Step
                                                                      // Length"
    this.setDimensionComponent(lbl2, dimLbl);

    JLabel lbl3 = new JLabel(bundle.getString("dlgSolution_msg203")); // "Precision"
    this.setDimensionComponent(lbl3, dimLbl);

    JLabel lbl4 = new JLabel(bundle.getString("dlgSolution_msg204")); // "Number
                                                                      // Of
                                                                      // Modes"
    this.setDimensionComponent(lbl4, dimLbl);

    JLabel lbl5 = new JLabel(bundle.getString("dlgSolution_msg205")); // "Hilber
                                                                      // Factor"
    this.setDimensionComponent(lbl5, dimLbl);

    JLabel lbl6 = new JLabel(bundle.getString("dlgSolution_msg206")); // "Newmark
                                                                      // Factor"
    this.setDimensionComponent(lbl6, dimLbl);

    JLabel lbl7 = new JLabel(bundle.getString("dlgSolution_msg207")); // "Theta
                                                                      // Factor"
    this.setDimensionComponent(lbl7, dimLbl);

    JLabel lbl8 = new JLabel(bundle.getString("dlgSolution_msg208")); // "Numerical
                                                                      // Damping
                                                                      // Factor"
    this.setDimensionComponent(lbl8, dimLbl);

    JLabel lbl9 = new JLabel(bundle.getString("dlgSolution_msg209")); // "Num
                                                                      // Max
                                                                      // Steps"
    this.setDimensionComponent(lbl9, dimLbl);

    JLabel lbl10 = new JLabel(bundle.getString("dlgSolution_msg210")); // "Num
                                                                       // Max
                                                                       // Iterations"
    this.setDimensionComponent(lbl10, dimLbl);

    JLabel lbl11 = new JLabel(bundle.getString("dlgSolution_msg211")); // "Tolerance"
    this.setDimensionComponent(lbl11, dimLbl);

    JLabel lbl12 = new JLabel(bundle.getString("dlgSolution_msg212")); // "Load
                                                                       // Factor"
    this.setDimensionComponent(lbl12, dimLbl);

    JLabel lbl13 = new JLabel(bundle.getString("dlgSolution_msg213")); // "Node
                                                                       // Control"
    this.setDimensionComponent(lbl13, dimLbl);

    JLabel lbl14 = new JLabel(bundle.getString("dlgSolution_msg214")); // "ActualDeltaTime"
    this.setDimensionComponent(lbl14, dimLbl);

    JLabel lbl15 = new JLabel(bundle.getString("dlgSolution_msg222")); // "Print
                                                                       // Step
                                                                       // Increment"
    this.setDimensionComponent(lbl14, dimLbl);

    // JLabel lbl3 = new JLabel(); // "Modal Damping Vector"
    // this.setDimensionComponent(lbl3, dimLbl);

    // JLabel lbl13 = new JLabel(); // "Convergence Type"
    // this.setDimensionComponent(lbl13, dimLbl);

    // JLabel lbl16 = new JLabel(); // "Displacement Max"
    // this.setDimensionComponent(lbl16, dimLbl);

    txtfEndTime = new JTextField("1.0");
    this.setDimensionComponent(txtfEndTime, dimTxtf);

    txtfTimeStepLength = new JTextField("1.0");
    this.setDimensionComponent(txtfTimeStepLength, dimTxtf);

    txtfPrecision = new JTextField("1.0");
    this.setDimensionComponent(txtfPrecision, dimTxtf);

    txtfNumberOfModes = new JTextField("1");
    this.setDimensionComponent(txtfNumberOfModes, dimTxtf);

    txtfHilberFactor = new JTextField("1.0");
    this.setDimensionComponent(txtfHilberFactor, dimTxtf);

    txtfNewmarkFactor = new JTextField("1.0");
    this.setDimensionComponent(txtfNewmarkFactor, dimTxtf);

    txtfThetaFactor = new JTextField("1.0");
    this.setDimensionComponent(txtfThetaFactor, dimTxtf);

    txtfNumericalDampingFactor = new JTextField("1.0");
    this.setDimensionComponent(txtfNumericalDampingFactor, dimTxtf);

    txtfNumMaxSteps = new JTextField("1");
    this.setDimensionComponent(txtfNumMaxSteps, dimTxtf);

    txtfNumMaxIterations = new JTextField("1");
    this.setDimensionComponent(txtfNumMaxIterations, dimTxtf);

    txtfTolerance = new JTextField("0.0001");
    this.setDimensionComponent(txtfTolerance, dimTxtf);

    txtfLoadFactor = new JTextField("1.0");
    this.setDimensionComponent(txtfLoadFactor, dimTxtf);

    txtfNodeControl = new JTextField("");
    this.setDimensionComponent(txtfNodeControl, dimTxtf);

    txtfActualDeltaTime = new JTextField("1.0");
    this.setDimensionComponent(txtfActualDeltaTime, dimTxtf);

    txtfPrintStepIncr = new JTextField("1");
    this.setDimensionComponent(txtfPrintStepIncr, dimTxtf);

    // txtfModalDampingVector = new JTextField("1.0");
    // this.setDimensionComponent(txtfModalDampingVector, dimTxtf);

    // txtfDisplacementMax = new JTextField("1.0");
    // this.setDimensionComponent(txtfDisplacementMax, dimTxtf);

    // txtfConvergenceType = new JTextField("1.0");
    // this.setDimensionComponent(txtfConvergenceType, dimTxtf);

    FlowLayout flow1;
    flow1 = new FlowLayout();
    flow1.setAlignment(FlowLayout.LEFT);
    flow1.setVgap(7);

    JPanel panelC1 = new JPanel();
    this.setDimensionComponent(panelC1, dimPanelC1);
    panelC1.setLayout(flow1);
    panelC1.add(lbl1);
    panelC1.add(lbl2);
    panelC1.add(lbl3);
    panelC1.add(lbl4);
    panelC1.add(lbl5);
    panelC1.add(lbl6);
    panelC1.add(lbl7);
    panelC1.add(lbl8);
    panelC1.add(lbl9);
    panelC1.add(lbl10);
    panelC1.add(lbl11);
    panelC1.add(lbl12);
    panelC1.add(lbl13);
    panelC1.add(lbl14);
    panelC1.add(lbl15);

    JPanel panelC2 = new JPanel();
    this.setDimensionComponent(panelC2, dimPanelC2);
    panelC2.setLayout(flow1);
    panelC2.add(txtfEndTime);
    panelC2.add(txtfTimeStepLength);
    panelC2.add(txtfPrecision);
    panelC2.add(txtfNumberOfModes);
    panelC2.add(txtfHilberFactor);
    panelC2.add(txtfNewmarkFactor);
    panelC2.add(txtfThetaFactor);
    panelC2.add(txtfNumericalDampingFactor);
    panelC2.add(txtfNumMaxSteps);
    panelC2.add(txtfNumMaxIterations);
    panelC2.add(txtfTolerance);
    panelC2.add(txtfLoadFactor);
    panelC2.add(txtfNodeControl);
    panelC2.add(txtfActualDeltaTime);
    panelC2.add(txtfPrintStepIncr);

    parametersPanel.add(panelC1);
    parametersPanel.add(panelC2);

    return parametersPanel;
  }

  /**
   * Returns the buttons panel.
   * 
   * @return panelButtons
   */
  private JPanel getPanelButtons() {
    Dimension dimButtons = new Dimension(100, 25);

    JPanel panelButtons = new JPanel();
    this.setDimensionComponent(panelButtons, new Dimension(w, 35));
    panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 25, 3));

    btnOk = new JButton(bundle.getString("btnOk"));
    this.setDimensionComponent(btnOk, dimButtons);
    btnOk.addActionListener(this);

    btnCancel = new JButton(bundle.getString("btnCancel"));
    this.setDimensionComponent(btnCancel, dimButtons);
    btnCancel.addActionListener(this);
    getRootPane().setDefaultButton(btnCancel);

    panelButtons.add(btnOk);
    panelButtons.add(btnCancel);

    return panelButtons;
  }

  /** {@inheritDoc} */
  public void actionPerformed(ActionEvent e) {

    if (e.getSource() == rdbAuto) {
      this.processorType = 1;
      this.cmbSolutionAnalysis.setSelectedIndex(0);
      this.cmbSolutionType.setSelectedIndex(0);
      this.cmbSolutionAnalysis.setEnabled(true);
      this.cmbSolutionType.setEnabled(false);
      this.btnCheck.setEnabled(true);
      this.btnOk.setEnabled(true);

    } else if (e.getSource() == rdbInter) {
      this.processorType = 2;
      this.cmbSolutionAnalysis.setSelectedIndex(0);
      this.cmbSolutionType.setSelectedIndex(0);
      this.cmbSolutionAnalysis.setEnabled(false);
      this.cmbSolutionType.setEnabled(false);
      this.btnCheck.setEnabled(false);
      this.btnOk.setEnabled(true);

    } else if (e.getSource() == rdbRemote) {
      this.processorType = 3;
      this.cmbSolutionType.setEnabled(false);
      this.btnCheck.setEnabled(true);

    } else if (e.getSource() == this.cmbSolutionAnalysis) {
      this.lockAllParameters();
      this.btnOk.setEnabled(false);
      this.updateSolutionTypeCombo((String) cmbSolutionAnalysis.getSelectedItem());

    } else if (e.getSource() == this.cmbSolutionType) {
      this.lockAllParameters();
      this.btnOk.setEnabled(false);

    } else if (e.getSource() == btnCheck) {
      String solutionAnalysis = (String) cmbSolutionAnalysis.getSelectedItem();
      String solutionType = (String) cmbSolutionType.getSelectedItem();

      boolean isPossible = this.checkAnalysisModel(solutionAnalysis, solutionType);

      if (isPossible) {
        this.btnOk.setEnabled(true);
        this.enableSolutionParameters((String) cmbSolutionType.getSelectedItem());
        String msg = bundle.getString("dlgSolution_msg302");
        JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgInfoMsg"),
            JOptionPane.INFORMATION_MESSAGE);
      } else {
        this.enableSolutionParameters(bundle.getString("dlgSolution_msg1"));
        this.btnOk.setEnabled(false);
        Toolkit.getDefaultToolkit().beep();
        String msg = bundle.getString("dlgSolution_msg301");
        JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"),
            JOptionPane.WARNING_MESSAGE);
      }

    } else if (e.getSource() == btnOk) {

      boolean validValues = true;

      try {
        endTime = Double.valueOf(txtfEndTime.getText());
        timeStepLength = Double.valueOf(txtfTimeStepLength.getText());
        precision = Double.valueOf(txtfPrecision.getText());
        numberOfModes = Integer.valueOf(txtfNumberOfModes.getText());
        hilberFactor = Double.valueOf(txtfHilberFactor.getText());
        newmarkFactor = Double.valueOf(txtfNewmarkFactor.getText());
        thetaFactor = Double.valueOf(txtfThetaFactor.getText());
        numericalDampingFactor = Double.valueOf(txtfNumericalDampingFactor.getText());
        numMaxSteps = Integer.valueOf(txtfNumMaxSteps.getText());
        numMaxIterations = Integer.valueOf(txtfNumMaxIterations.getText());
        tolerance = Double.valueOf(txtfTolerance.getText());
        loadFactor = Double.valueOf(txtfLoadFactor.getText());
        nodeControl = txtfNodeControl.getText();
        actualDeltaTime = Double.valueOf(txtfActualDeltaTime.getText());
        printStepIncr = Integer.valueOf(txtfPrintStepIncr.getText());

      } catch (Exception ex) {
        validValues = false;
        Toolkit.getDefaultToolkit().beep();
        String msg = bundle.getString("dlgAlertMsg2");
        JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"),
            JOptionPane.INFORMATION_MESSAGE);
        this.setVisible(false);
      }

      // after try/catch
      if (validValues) {

        ((InsaneInterface) intFrame.getOwner()).setPrintStepIncr(printStepIncr);

        this.makeConvergType();
        this.makeStep();
        this.makeModalProblem();
        this.makeDampingType();
        this.makeDirectionControl();
        this.makeSolution();

        if (!problemDriverKey.equals("All")) {
          this.makeProblemDriver();
        }

        this.optionButton = OK_OPTION;
        this.setVisible(false);
        this.dispose();
      }

    } else {
      this.optionButton = CANCEL_OPTION;
      this.setVisible(false);
      this.dispose();
    }
  }

  /**
   * Verifies if the load case is incremental.
   */
  private void checkIncrementalLoad() {

    int totalIncrLoad = 0;
    InsaneInterface frame = (InsaneInterface) intFrame.getOwner();
    frame.getStatusBar().addText("\n");

    FemModel femModel = intFrame.getFemModel();

    ArrayList<LoadCombination> femCombList = femModel.getLoadCombinationsList();

    for (int i = 0; i < femCombList.size(); i++) {
      LoadCombination combination = femCombList.get(i);

      int cont = 0;
      ArrayList<LoadCase> combLoadCases = combination.getLoadCasesList();
      for (int j = 0; j < combLoadCases.size(); j++) {
        LoadCase lc = combLoadCases.get(j);
        if (!lc.isIncremental()) {
          cont++;
        }
      }
      if (combLoadCases.size() == cont) {
        String msg = bundle.getString("dlgSolution_msg303") + combination.getLabel()
            + bundle.getString("dlgSolution_msg304");
        frame.getStatusBar().addText(msg);
        totalIncrLoad++;
      }
    }

    if (femCombList.size() == totalIncrLoad) {
      this.optionButton = CANCEL_OPTION;
      this.setVisible(false);
      this.dispose();

      String msg = bundle.getString("dlgSolution_msg305");
      frame.getStatusBar().addText(msg);
      JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"),
          JOptionPane.WARNING_MESSAGE);

      // new ModelLoadingListDialog(intFrame);
    }
  }

  /**
   * Makes the convergence type.
   */
  private void makeConvergType() {
    int option = cmbConvType.getSelectedIndex();

    if (option == 0) {
      convType = 1;
    } else if (option == 1) {
      convType = 2;
    } else {
      convType = 3;
    }
  }

  /**
   * Makes the Step.
   */
  private void makeStep() {
    String stepId = (String) cmbStep.getSelectedItem();

    // Standard Newton Raphson
    if (stepId.equals(bundle.getString("dlgSolution_msg21"))) {
      this.step = new StandardNewtonRaphson();
      this.step.setConvType(convType);

      // Modified Newton Raphson
    } else {
      this.step = new ModifiedNewtonRaphson();
      this.step.setConvType(convType);
    }

    // Orthogonal Residue Standard Newton Raphson
    // } else {
    // this.step = new OrthogonalResidueStandardNewtonRaphson();
    // }
  }

  /**
   * Makes the ModalProblem.
   */
  private void makeModalProblem() {
    String modalProblemId = (String) cmbModalProblem.getSelectedItem();

    if (modalProblemId.equals(bundle.getString("dlgSolution_msg29"))) { // Inverse
                                                                        // Iteration
      eigenvalueSolver = new InverseIteration();

    } else { // Subspace Iteration
      eigenvalueSolver = new SubspaceIteration();
    }
  }

  /**
   * Makes the Damping Type.
   */
  private void makeDampingType() {
    dampingType = (String) this.cmbDampingType.getSelectedItem();
  }

  /**
   * Makes the Damping Type.
   */
  private void makeDirectionControl() {
    directionControl = this.cmbDirectionControl.getSelectedIndex() + 1;
  }

  /**
   * Makes the ProblemDriver and set it to the FEM Model elements.
   */
  private void makeProblemDriver() {

    ProblemDriver problemDriver = null;

    if (problemDriverKey.equals("PhysicallyNonLinear")) {
      problemDriver = new PhysicallyNonLinear();

    } else if (problemDriverKey.equals("MfreePhysicallyNonLinear")) {
      problemDriver = new MfreePhysicallyNonLinear();

    } else if (problemDriverKey.equals("FrameGeometricallyNonLinear")) {
      problemDriver = new FrameGeometricallyNonLinear();

    } else if (problemDriverKey.equals("GeometricallyNonLinearTL")) {
      problemDriver = new GeometricallyNonLinearTl();

    } else if (problemDriverKey.equals("GeometricallyNonLinearUL")) {
      problemDriver = new GeometricallyNonLinearUl();

    } else if (problemDriverKey.equals("Frame")) {
      problemDriver = new Frame();

    } else if (problemDriverKey.equals("Parametric")) {
      problemDriver = new Parametric();

    } else if (problemDriverKey.equals("ReissnerMindlinThinPlate")) {
      problemDriver = new ReissnerMindlinThinPlate();

    } else if (problemDriverKey.equals("RMThinPlateSubstituteShearStrain")) {
      problemDriver = new RMThinPlateSubstituteShearStrain();

    }

    if (problemDriver != null) {
      FemModel femModel = intFrame.getFemModel();

      ArrayList<Element> femElemList = femModel.getElementsList();
      for (int i = 0; i < femElemList.size(); i++) {
        Element elem = femElemList.get(i);
        elem.setProblemDriver(problemDriver);
      }
    }
  }

  /**
   * @param solCase The String that represents the solution case.
   */
  private void updateSolutionTypeCombo(String solCase) {
    cmbSolutionType.removeAllItems();

    // Linear Static Analysis
    if (solCase.equals(bundle.getString("dlgSolution_msg1"))) {
      cmbSolutionType.addItem(bundle.getString("dlgSolution_msg1"));
      cmbSolutionType.setSelectedItem(bundle.getString("dlgSolution_msg1"));
      cmbSolutionType.setEnabled(false);

      // Physically Non-Linear Analysis or
      // Static Geometrically Non-Linear Analysis
    } else if ((solCase.equals(bundle.getString("dlgSolution_msg2"))) // Physically
                                                                      // Non-Linear
                                                                      // Static
                                                                      // Analysis
        || (solCase.equals(bundle.getString("dlgSolution_msg3"))) // Geometrically
                                                                  // Non-Linear
                                                                  // Static
                                                                  // Analysis
                                                                  // (TL)
        || (solCase.equals(bundle.getString("dlgSolution_msg4"))) // Geometrically
                                                                  // Non-Linear
                                                                  // Static
                                                                  // Analysis
                                                                  // (UL)
        || (solCase.equals(bundle.getString("dlgSolution_msg51")))) { // Geometrically
                                                                      // Non-Linear
                                                                      // Static
                                                                      // Analysis
                                                                      // (Frame)

      cmbSolutionType.addItem(bundle.getString("dlgSolution_msg6"));
      cmbSolutionType.addItem(bundle.getString("dlgSolution_msg7"));
      cmbSolutionType.addItem(bundle.getString("dlgSolution_msg8"));
      cmbSolutionType.addItem(bundle.getString("dlgSolution_msg9"));
      cmbSolutionType.addItem(bundle.getString("dlgSolution_msg10"));
      cmbSolutionType.addItem(bundle.getString("dlgSolution_msg11"));
      cmbSolutionType.addItem(bundle.getString("dlgSolution_msg12"));
      cmbSolutionType.addItem(bundle.getString("dlgSolution_msg13"));
      cmbSolutionType.setSelectedItem(bundle.getString("dlgSolution_msg6"));
      cmbSolutionType.setEnabled(true);

      this.checkIncrementalLoad();

      // Dynamic Linear Analysis
    } else if (solCase.equals(bundle.getString("dlgSolution_msg5"))) {

      cmbSolutionType.addItem(bundle.getString("dlgSolution_msg14"));
      cmbSolutionType.addItem(bundle.getString("dlgSolution_msg15"));
      cmbSolutionType.addItem(bundle.getString("dlgSolution_msg16"));
      cmbSolutionType.addItem(bundle.getString("dlgSolution_msg17"));
      cmbSolutionType.addItem(bundle.getString("dlgSolution_msg18"));
      cmbSolutionType.addItem(bundle.getString("dlgSolution_msg19"));
      cmbSolutionType.setSelectedItem(bundle.getString("dlgSolution_msg14"));
      cmbSolutionType.setEnabled(true);
    }
  }

  /**
   * Verify if the Analysis Model is compatible with the solution type.
   * 
   * @param solutionAnalysis The String that represents the solution analysis
   * @param solutionType The String that represents the solution type
   * @return isPossible
   */
  private boolean checkAnalysisModel(String solutionAnalysis, String solutionType) {
    boolean isPossible = true;
    FemModel model = intFrame.getFemModel();
    String anModelId = model.getAnalysisModelsList().get(0).getLabel();

    // ......................................................................
    // Linear Static Analysis
    // ......................................................................
    if (solutionAnalysis.equals(bundle.getString("dlgSolution_msg1"))) {
      isPossible = true;
      problemDriverKey = "All";

      // ......................................................................
      // Physically Non-Linear Static Analysis
      // ......................................................................
    } else if (solutionAnalysis.equals(bundle.getString("dlgSolution_msg2"))) {

      if ((anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg7"))) // Plane
                                                                             // Stress
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg8"))) // Plane
                                                                                // Strain
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg9"))) // Axisymmetric
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg10"))) // Euler
                                                                                 // Space
                                                                                 // Frame
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg11"))) // Timoshenko
                                                                                 // Space
                                                                                 // Frame
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg26"))) // 1D
                                                                                 // Straight
                                                                                 // Line
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg27"))) // 2D
                                                                                 // Straight
                                                                                 // Line
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg28"))) // 3D
                                                                                 // Straight
                                                                                 // Line
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg29"))) // Solid
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg30"))) // Micropolar
                                                                                 // Continua
                                                                                 // Plane
                                                                                 // Stress
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg31")))) { // Micropolar
                                                                                    // Continua
                                                                                    // Plane
                                                                                    // Strain
        isPossible = true;
        problemDriverKey = "PhysicallyNonLinear";
      }

      // ......................................................................
      // Geometrically Non-Linear Static Analysis (Framed)
      // ......................................................................
    } else if ((solutionAnalysis.equals(bundle.getString("dlgSolution_msg51")))
        && (solutionType.equals(bundle.getString("dlgSolution_msg6")))
        || (solutionType.equals(bundle.getString("dlgSolution_msg7")))
        || (solutionType.equals(bundle.getString("dlgSolution_msg8")))
        || (solutionType.equals(bundle.getString("dlgSolution_msg9")))) {

      if ((anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg2"))) // Plane
                                                                             // Frame
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg3"))) // Plane
                                                                                // Truss
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg6")))) { // Space
                                                                                   // Truss
        isPossible = true;
        problemDriverKey = "FrameGeometricallyNonLinear";
      }

      // ......................................................................
      // Geometrically Non-Linear Static Analysis (TL) / Work Control
      // Geometrically Non-Linear Static Analysis (TL) / Cilindrical Arc Length
      // Control
      // ......................................................................
    } else if ((solutionAnalysis.equals(bundle.getString("dlgSolution_msg3")))
        && (solutionType.equals(bundle.getString("dlgSolution_msg10")))
        || (solutionType.equals(bundle.getString("dlgSolution_msg11")))) {

      if ((anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg7"))) // Plane
                                                                             // Stress
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg8"))) // Plane
                                                                                // Strain
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg9"))) // Axisymmetric
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg26"))) // 1D
                                                                                 // Straight
                                                                                 // Line
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg27"))) // 2D
                                                                                 // Straight
                                                                                 // Line
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg28"))) // 3D
                                                                                 // Straight
                                                                                 // Line
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg29")))) { // Solid
        isPossible = true;
        problemDriverKey = "GeometricallyNonLinearTL";
      }

      // ......................................................................
      // Geometrically Non-Linear Static Analysis (UL) / Work Control
      // Geometrically Non-Linear Static Analysis (UL) / Cilindrical Arc Length
      // Control
      // ......................................................................
    } else if ((solutionAnalysis.equals(bundle.getString("dlgSolution_msg4")))
        && (solutionType.equals(bundle.getString("dlgSolution_msg12")))
        || (solutionType.equals(bundle.getString("dlgSolution_msg13")))) {

      if ((anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg7"))) // Plane
                                                                             // Stress
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg8"))) // Plane
                                                                                // Strain
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg9"))) // Axisymmetric
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg26"))) // 1D
                                                                                 // Straight
                                                                                 // Line
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg27"))) // 2D
                                                                                 // Straight
                                                                                 // Line
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg28"))) // 3D
                                                                                 // Straight
                                                                                 // Line
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg29")))) { // Solid
        isPossible = true;
        problemDriverKey = "GeometricallyNonLinearUL";
      }

      // ......................................................................
      // Dynamic Linear Analysis / Modal Vibration
      // Dynamic Linear Analysis / Displacement Superposition
      // Dynamic Linear Analysis / Aceleration Superposition
      // ......................................................................
    } else if ((solutionAnalysis.equals(bundle.getString("dlgSolution_msg5")))
        && ((solutionType.equals(bundle.getString("dlgSolution_msg14"))) // "Modal
                                                                         // Vibration"
            || (solutionType.equals(bundle.getString("dlgSolution_msg15"))) // "Displacement
                                                                            // Superposition"
            || (solutionType.equals(bundle.getString("dlgSolution_msg16"))))) { // "Aceleration
                                                                                // Superposition"

      if ((anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg1"))) // Beam
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg2"))) // Plane
                                                                                // Frame
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg3"))) // Plane
                                                                                // Truss
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg4"))) // Grid
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg5"))) // Space
                                                                                // Frame
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg6")))) { // Space
                                                                                   // Truss
        isPossible = true;
        problemDriverKey = "Frame";
      }

      // ......................................................................
      // Dynamic Linear Analysis / Newmark-Betha
      // ......................................................................
    } else if ((solutionAnalysis.equals(bundle.getString("dlgSolution_msg5"))) // Dynamic
                                                                               // Linear
                                                                               // Analysis
        && (solutionType.equals(bundle.getString("dlgSolution_msg17")))) { // Newmark-Betha

      if ((anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg7"))) // Plane
                                                                             // Stress
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg8"))) // Plane
                                                                                // Strain
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg9"))) // Axisymmetric
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg10"))) // Euler
                                                                                 // Space
                                                                                 // Frame
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg11"))) // Timoshenko
                                                                                 // Space
                                                                                 // Frame
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg12"))) // Reissner
                                                                                 // Mindlin
                                                                                 // Thick
                                                                                 // Plate
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg13"))) // Reissner
                                                                                 // Mindlin
                                                                                 // Thin
                                                                                 // Plate
                                                                                 // with
                                                                                 // Reduced
                                                                                 // Integration
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg16"))) // Reissner
                                                                                 // Mindlin
                                                                                 // Heterosis
                                                                                 // Thin
                                                                                 // Plate
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg18"))) // Kirchhoff
                                                                                 // MZC
                                                                                 // Thin
                                                                                 // Plate
                                                                                 // with
                                                                                 // Numeric
                                                                                 // Integration
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg20"))) // Kirchhoff
                                                                                 // BFS
                                                                                 // Thin
                                                                                 // Plate
                                                                                 // with
                                                                                 // Numeric
                                                                                 // Integration
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg22"))) // Kirchhoff
                                                                                 // CKZ
                                                                                 // Thin
                                                                                 // Plate
                                                                                 // with
                                                                                 // Numeric
                                                                                 // Integration
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg24"))) // Kirchhoff
                                                                                 // Cowper
                                                                                 // Thin
                                                                                 // Plate
                                                                                 // with
                                                                                 // Numeric
                                                                                 // Integration
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg26"))) // 1D
                                                                                 // Straight
                                                                                 // Line
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg27"))) // 2D
                                                                                 // Straight
                                                                                 // Line
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg28"))) // 3D
                                                                                 // Straight
                                                                                 // Line
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg29"))) // Solid
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg30"))) // Micropolar
                                                                                 // Continua
                                                                                 // Plane
                                                                                 // Stress
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg31")))) { // Micropolar
                                                                                    // Continua
                                                                                    // Plane
                                                                                    // Strain
        isPossible = true;
        problemDriverKey = "Parametric";
      }

      // ......................................................................
      // Dynamic Linear Analysis / Wilson-Theta
      // ......................................................................
    } else if ((solutionAnalysis.equals(bundle.getString("dlgSolution_msg5"))) // Dynamic
                                                                               // Linear
                                                                               // Analysis
        && (solutionType.equals(bundle.getString("dlgSolution_msg18")))) { // Wilson-Theta

      if ((anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg14"))) // Reissner
                                                                              // Mindlin
                                                                              // Thin
                                                                              // Plate
                                                                              // with
                                                                              // Seletive
                                                                              // Integration
          || (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg17")))) { // Reissner
                                                                                    // Mindlin
                                                                                    // Heterosis
                                                                                    // Thin
                                                                                    // Plate
                                                                                    // with
                                                                                    // Reduced
                                                                                    // Integration
        isPossible = true;
        problemDriverKey = "ReissnerMindlinThinPlate";
      }

      // ......................................................................
      // Dynamic Linear Analysis / Central Difference
      // ......................................................................
    } else if ((solutionAnalysis.equals(bundle.getString("dlgSolution_msg5"))) // Dynamic
                                                                               // Linear
                                                                               // Analysis
        && (solutionType.equals(bundle.getString("dlgSolution_msg19")))) { // Central
                                                                           // Difference

      if (anModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg15"))) { // Reissner
                                                                               // Mindlin
                                                                               // Thin
                                                                               // Plate
                                                                               // with
                                                                               // Substitutive
                                                                               // Shear
                                                                               // Strain
        isPossible = true;
        problemDriverKey = "RMThinPlateSubstituteShearStrain";
      }

      // ......................................................................
    } // fim do if 1

    return isPossible;
  }

  // ****************************************************************************

  /**
   * Locks all solution parameters.
   */
  private void lockAllParameters() {
    txtfEndTime.setEnabled(false);
    txtfTimeStepLength.setEnabled(false);
    txtfPrecision.setEnabled(false);
    txtfNumberOfModes.setEnabled(false);
    txtfHilberFactor.setEnabled(false);
    txtfNewmarkFactor.setEnabled(false);
    txtfThetaFactor.setEnabled(false);
    txtfNumericalDampingFactor.setEnabled(false);
    txtfNumMaxSteps.setEnabled(false);
    txtfNumMaxIterations.setEnabled(false);
    txtfTolerance.setEnabled(false);
    txtfLoadFactor.setEnabled(false);
    txtfNodeControl.setEnabled(false);
    txtfActualDeltaTime.setEnabled(false);
    cmbStep.setEnabled(false);
    cmbModalProblem.setEnabled(false);
    cmbDampingType.setEnabled(false);
    cmbDirectionControl.setEnabled(false);
    cmbConvType.setEnabled(false);
    txtfActualDeltaTime.setEnabled(false);
    txtfPrintStepIncr.setEnabled(false);
  }

  // ****************************************************************************

  /**
   * @param solType The String that represents the solution type.
   */
  private void enableSolutionParameters(String solType) {

    if (solType == null) {
      solType = bundle.getString("dlgSolution_msg6");
    }

    // Linear Static Analysis
    if (solType.equals(bundle.getString("dlgSolution_msg1"))) {
      this.lockAllParameters();

    } else if ((solType.equals(bundle.getString("dlgSolution_msg6"))) // Load
                                                                      // Control
        || (solType.equals(bundle.getString("dlgSolution_msg8"))) // Generalized
                                                                  // Displacement
                                                                  // Control
        || (solType.equals(bundle.getString("dlgSolution_msg10"))) // Work
                                                                   // Control
        || (solType.equals(bundle.getString("dlgSolution_msg11"))) // Cilindrical
                                                                   // Arc Length
                                                                   // Control
        || (solType.equals(bundle.getString("dlgSolution_msg12"))) // Initialy
                                                                   // Orthogonal
                                                                   // Arc Length
                                                                   // Control
        || (solType.equals(bundle.getString("dlgSolution_msg13")))) { // Iteratively
                                                                      // Orthogonal
                                                                      // Arc
                                                                      // Length
                                                                      // Control

      txtfEndTime.setEnabled(false);
      txtfTimeStepLength.setEnabled(false);
      txtfPrecision.setEnabled(false);
      txtfNumberOfModes.setEnabled(false);
      txtfHilberFactor.setEnabled(false);
      txtfNewmarkFactor.setEnabled(false);
      txtfThetaFactor.setEnabled(false);
      txtfNumericalDampingFactor.setEnabled(false);
      txtfNumMaxSteps.setEnabled(true);
      txtfNumMaxIterations.setEnabled(true);
      txtfTolerance.setEnabled(true);
      txtfLoadFactor.setEnabled(true);
      txtfNodeControl.setEnabled(false);
      txtfActualDeltaTime.setEnabled(false);
      cmbStep.setEnabled(true);
      cmbModalProblem.setEnabled(false);
      cmbDampingType.setEnabled(false);
      cmbDirectionControl.setEnabled(false);
      cmbConvType.setEnabled(true);
      txtfActualDeltaTime.setEnabled(false);
      txtfPrintStepIncr.setEnabled(true);

      // Orthogonal Residue Control
    } else if (solType.equals(bundle.getString("dlgSolution_msg9"))) {
      txtfEndTime.setEnabled(false);
      txtfTimeStepLength.setEnabled(false);
      txtfPrecision.setEnabled(false);
      txtfNumberOfModes.setEnabled(false);
      txtfHilberFactor.setEnabled(false);
      txtfNewmarkFactor.setEnabled(false);
      txtfThetaFactor.setEnabled(false);
      txtfNumericalDampingFactor.setEnabled(false);
      txtfNumMaxSteps.setEnabled(true);
      txtfNumMaxIterations.setEnabled(true);
      txtfTolerance.setEnabled(true);
      txtfLoadFactor.setEnabled(true);
      txtfNodeControl.setEnabled(false);
      txtfActualDeltaTime.setEnabled(false);
      cmbStep.setEnabled(false);
      cmbModalProblem.setEnabled(false);
      cmbDampingType.setEnabled(false);
      cmbDirectionControl.setEnabled(false);
      cmbConvType.setEnabled(true);
      txtfActualDeltaTime.setEnabled(false);
      txtfPrintStepIncr.setEnabled(true);

      // Direct Displacement Control
    } else if (solType.equals(bundle.getString("dlgSolution_msg7"))) {
      txtfEndTime.setEnabled(false);
      txtfTimeStepLength.setEnabled(false);
      txtfPrecision.setEnabled(false);
      txtfNumberOfModes.setEnabled(false);
      txtfHilberFactor.setEnabled(false);
      txtfNewmarkFactor.setEnabled(false);
      txtfThetaFactor.setEnabled(false);
      txtfNumericalDampingFactor.setEnabled(false);
      txtfNumMaxSteps.setEnabled(true);
      txtfNumMaxIterations.setEnabled(true);
      txtfTolerance.setEnabled(true);
      txtfLoadFactor.setEnabled(true);
      txtfNodeControl.setEnabled(true);
      txtfActualDeltaTime.setEnabled(false);
      cmbStep.setEnabled(true);
      cmbModalProblem.setEnabled(false);
      cmbDampingType.setEnabled(false);
      cmbConvType.setEnabled(true);
      cmbDirectionControl.setEnabled(true);
      txtfActualDeltaTime.setEnabled(false);
      txtfPrintStepIncr.setEnabled(true);

      // Modal Vibration
    } else if (solType.equals(bundle.getString("dlgSolution_msg14"))) {
      txtfEndTime.setEnabled(false);
      txtfTimeStepLength.setEnabled(false);
      txtfPrecision.setEnabled(true);
      txtfNumberOfModes.setEnabled(true);
      txtfHilberFactor.setEnabled(false);
      txtfNewmarkFactor.setEnabled(false);
      txtfThetaFactor.setEnabled(false);
      txtfNumericalDampingFactor.setEnabled(false);
      txtfNumMaxSteps.setEnabled(false);
      txtfNumMaxIterations.setEnabled(false);
      txtfTolerance.setEnabled(false);
      txtfLoadFactor.setEnabled(false);
      txtfNodeControl.setEnabled(false);
      txtfActualDeltaTime.setEnabled(false);
      cmbStep.setEnabled(false);
      cmbModalProblem.setEnabled(true);
      cmbDampingType.setEnabled(false);
      cmbDirectionControl.setEnabled(false);
      cmbConvType.setEnabled(false);
      txtfActualDeltaTime.setEnabled(false);
      txtfPrintStepIncr.setEnabled(false);

      // Displacement Superposition or Aceleration Superposition
    } else if ((solType.equals(bundle.getString("dlgSolution_msg15")))
        || (solType.equals(bundle.getString("dlgSolution_msg16")))) {
      txtfEndTime.setEnabled(true);
      txtfTimeStepLength.setEnabled(true);
      txtfPrecision.setEnabled(true);
      txtfNumberOfModes.setEnabled(true);
      txtfHilberFactor.setEnabled(false);
      txtfNewmarkFactor.setEnabled(false);
      txtfThetaFactor.setEnabled(false);
      txtfNumericalDampingFactor.setEnabled(false);
      txtfNumMaxSteps.setEnabled(true);
      txtfNumMaxIterations.setEnabled(true);
      txtfTolerance.setEnabled(false);
      txtfLoadFactor.setEnabled(false);
      txtfNodeControl.setEnabled(false);
      txtfActualDeltaTime.setEnabled(true);
      cmbStep.setEnabled(false);
      cmbModalProblem.setEnabled(true);
      cmbDampingType.setEnabled(true);
      cmbDirectionControl.setEnabled(false);
      cmbConvType.setEnabled(false);
      txtfActualDeltaTime.setEnabled(false);
      txtfPrintStepIncr.setEnabled(true);

      // Newmark-Betha
    } else if (solType.equals(bundle.getString("dlgSolution_msg17"))) {
      txtfEndTime.setEnabled(true);
      txtfTimeStepLength.setEnabled(true);
      txtfPrecision.setEnabled(false);
      txtfNumberOfModes.setEnabled(false);
      txtfHilberFactor.setEnabled(true);
      txtfNewmarkFactor.setEnabled(true);
      txtfThetaFactor.setEnabled(false);
      txtfNumericalDampingFactor.setEnabled(true);
      txtfNumMaxSteps.setEnabled(true);
      txtfNumMaxIterations.setEnabled(false);
      txtfTolerance.setEnabled(false);
      txtfLoadFactor.setEnabled(false);
      txtfNodeControl.setEnabled(false);
      txtfActualDeltaTime.setEnabled(true);
      cmbStep.setEnabled(false);
      cmbModalProblem.setEnabled(false);
      cmbDampingType.setEnabled(true);
      cmbDirectionControl.setEnabled(false);
      cmbConvType.setEnabled(false);
      txtfActualDeltaTime.setEnabled(false);
      txtfPrintStepIncr.setEnabled(true);

      // Wilson-Theta
    } else if (solType.equals(bundle.getString("dlgSolution_msg18"))) {
      txtfEndTime.setEnabled(true);
      txtfTimeStepLength.setEnabled(true);
      txtfPrecision.setEnabled(false);
      txtfNumberOfModes.setEnabled(false);
      txtfHilberFactor.setEnabled(false);
      txtfNewmarkFactor.setEnabled(false);
      txtfThetaFactor.setEnabled(true);
      txtfNumericalDampingFactor.setEnabled(false);
      txtfNumMaxSteps.setEnabled(true);
      txtfNumMaxIterations.setEnabled(false);
      txtfTolerance.setEnabled(false);
      txtfLoadFactor.setEnabled(false);
      txtfNodeControl.setEnabled(false);
      txtfActualDeltaTime.setEnabled(true);
      cmbStep.setEnabled(false);
      cmbModalProblem.setEnabled(false);
      cmbDampingType.setEnabled(true);
      cmbDirectionControl.setEnabled(false);
      cmbConvType.setEnabled(false);
      txtfActualDeltaTime.setEnabled(false);
      txtfPrintStepIncr.setEnabled(true);

      // Central Difference
    } else if (solType.equals(bundle.getString("dlgSolution_msg19"))) {
      txtfEndTime.setEnabled(true);
      txtfTimeStepLength.setEnabled(true);
      txtfPrecision.setEnabled(false);
      txtfNumberOfModes.setEnabled(false);
      txtfHilberFactor.setEnabled(false);
      txtfNewmarkFactor.setEnabled(false);
      txtfThetaFactor.setEnabled(false);
      txtfNumericalDampingFactor.setEnabled(false);
      txtfNumMaxSteps.setEnabled(true);
      txtfNumMaxIterations.setEnabled(false);
      txtfTolerance.setEnabled(false);
      txtfLoadFactor.setEnabled(false);
      txtfNodeControl.setEnabled(false);
      txtfActualDeltaTime.setEnabled(true);
      cmbStep.setEnabled(false);
      cmbModalProblem.setEnabled(false);
      cmbDampingType.setEnabled(true);
      cmbDirectionControl.setEnabled(false);
      cmbConvType.setEnabled(false);
      txtfActualDeltaTime.setEnabled(false);
      txtfPrintStepIncr.setEnabled(true);
    }
  }

  // ****************************************************************************

  /**
   * Makes the solution.
   */
  private void makeSolution() {

    String solType = null;
    int sel = cmbSolutionType.getSelectedIndex();

    if (sel != -1) {
      solType = (String) cmbSolutionType.getSelectedItem();
    } else {
      solType = bundle.getString("dlgSolution_msg6");
    }

    // Load Control
    if (solType.equals(bundle.getString("dlgSolution_msg6"))) {
      LoadControl is = new LoadControl();
      is.setLoadFactor(loadFactor);
      is.setStep(step);

      IterativeStrategy[] isVector = new IterativeStrategy[1];
      isVector[0] = is;

      StaticEquilibriumPath sol = new StaticEquilibriumPath();
      sol.setStep(step);
      sol.setNumMaxSteps(numMaxSteps);
      sol.setNumMaxIterations(numMaxIterations);
      sol.setTolerance(tolerance);
      sol.setIterativeStrategy(isVector);
      this.solution = sol;

      // Direct Displacement Control
    } else if (solType.equals(bundle.getString("dlgSolution_msg7"))) {

      DisplacementControl is = new DisplacementControl();
      is.setLoadFactor(loadFactor);
      is.setNodeControl(nodeControl);
      is.setDirectionControl(directionControl);
      is.setStep(step);

      IterativeStrategy[] isVector = new IterativeStrategy[1];
      isVector[0] = is;

      StaticEquilibriumPath sol = new StaticEquilibriumPath();
      sol.setStep(step);
      sol.setNumMaxSteps(numMaxSteps);
      sol.setNumMaxIterations(numMaxIterations);
      sol.setTolerance(tolerance);
      sol.setIterativeStrategy(isVector);
      this.solution = sol;

      // Generalized Displacement Control
    } else if (solType.equals(bundle.getString("dlgSolution_msg8"))) {

      GeneralizedDisplacementControl is = new GeneralizedDisplacementControl();
      is.setLoadFactor(loadFactor);
      is.setStep(step);

      IterativeStrategy[] isVector = new IterativeStrategy[1];
      isVector[0] = is;

      StaticEquilibriumPath sol = new StaticEquilibriumPath();
      sol.setStep(step);
      sol.setNumMaxSteps(numMaxSteps);
      sol.setNumMaxIterations(numMaxIterations);
      sol.setTolerance(tolerance);
      sol.setIterativeStrategy(isVector);
      this.solution = sol;

      // Orthogonal Residue Control
    } else if (solType.equals(bundle.getString("dlgSolution_msg9"))) {

      OrthogonalResidueControl is = new OrthogonalResidueControl();
      is.setLoadFactor(loadFactor);
      this.step = new OrthogonalResidueStandardNewtonRaphson();
      this.makeConvergType();
      this.step.setConvType(convType);
      is.setStep(step);

      IterativeStrategy[] isVector = new IterativeStrategy[1];
      isVector[0] = is;

      StaticEquilibriumPath sol = new StaticEquilibriumPath();
      sol.setStep(step);
      sol.setNumMaxSteps(numMaxSteps);
      sol.setNumMaxIterations(numMaxIterations);
      sol.setTolerance(tolerance);
      sol.setIterativeStrategy(isVector);
      this.solution = sol;

      // Work Control
    } else if (solType.equals(bundle.getString("dlgSolution_msg10"))) {
      WorkControl is = new WorkControl();
      is.setLoadFactor(loadFactor);
      is.setStep(step);

      IterativeStrategy[] isVector = new IterativeStrategy[1];
      isVector[0] = is;

      StaticEquilibriumPath sol = new StaticEquilibriumPath();
      sol.setStep(step);
      sol.setNumMaxSteps(numMaxSteps);
      sol.setNumMaxIterations(numMaxIterations);
      sol.setTolerance(tolerance);
      sol.setIterativeStrategy(isVector);
      this.solution = sol;

      // Cilindrical Arc Length Control
    } else if (solType.equals(bundle.getString("dlgSolution_msg11"))) {

      CilindricalArcLengthControl is = new CilindricalArcLengthControl();
      is.setLoadFactor(loadFactor);
      is.setStep(step);

      IterativeStrategy[] isVector = new IterativeStrategy[1];
      isVector[0] = is;

      StaticEquilibriumPath sol = new StaticEquilibriumPath();
      sol.setStep(step);
      sol.setNumMaxSteps(numMaxSteps);
      sol.setNumMaxIterations(numMaxIterations);
      sol.setTolerance(tolerance);
      sol.setIterativeStrategy(isVector);
      this.solution = sol;

      // Initialy Orthogonal Arc Length Control
    } else if (solType.equals(bundle.getString("dlgSolution_msg12"))) {

      InitialOrthogonalArcLengthControl is = new InitialOrthogonalArcLengthControl();
      is.setLoadFactor(loadFactor);
      is.setStep(step);

      IterativeStrategy[] isVector = new IterativeStrategy[1];
      isVector[0] = is;

      StaticEquilibriumPath sol = new StaticEquilibriumPath();
      sol.setStep(step);
      sol.setNumMaxSteps(numMaxSteps);
      sol.setNumMaxIterations(numMaxIterations);
      sol.setTolerance(tolerance);
      sol.setIterativeStrategy(isVector);
      this.solution = sol;

      // Iteratively Orthogonal Arc Length Control
    } else if (solType.equals(bundle.getString("dlgSolution_msg13"))) {

      UpdateOrthogonalArcLengthControl is = new UpdateOrthogonalArcLengthControl();
      is.setLoadFactor(loadFactor);
      is.setLoadFactor(loadFactor);
      is.setStep(step);

      IterativeStrategy[] isVector = new IterativeStrategy[1];
      isVector[0] = is;

      StaticEquilibriumPath sol = new StaticEquilibriumPath();
      sol.setStep(step);
      sol.setNumMaxSteps(numMaxSteps);
      sol.setNumMaxIterations(numMaxIterations);
      sol.setTolerance(tolerance);
      sol.setIterativeStrategy(isVector);
      this.solution = sol;

      // Modal Vibration
    } else if (solType.equals(bundle.getString("dlgSolution_msg14"))) {

      ModalVibration sol = new ModalVibration();
      sol.setModalSolver(eigenvalueSolver);
      sol.setPrecision(precision);
      sol.setNumberOfModes(numberOfModes);
      this.solution = sol;

      // Displacement Superposition
    } else if (solType.equals(bundle.getString("dlgSolution_msg15"))) {

      DisplacementSuperposition sol = new DisplacementSuperposition();
      sol.setActualDeltaTime(actualDeltaTime);
      sol.setDampingType(dampingType);
      sol.setEndTime(endTime);
      sol.setModalSolver(eigenvalueSolver);
      sol.setNumberOfModes(numberOfModes);
      sol.setNumMaxSteps(numMaxSteps);
      sol.setNumOfIntegrationPoints(numMaxIterations);
      sol.setPrecision(precision);
      sol.setTimeStepLength(timeStepLength);
      this.solution = sol;

      // Aceleration Superposition
    } else if (solType.equals(bundle.getString("dlgSolution_msg16"))) {

      AccelerationSuperposition sol = new AccelerationSuperposition();
      sol.setActualDeltaTime(actualDeltaTime);
      sol.setDampingType(dampingType);
      sol.setEndTime(endTime);
      sol.setModalSolver(eigenvalueSolver);
      sol.setNumberOfModes(numberOfModes);
      sol.setNumMaxSteps(numMaxSteps);
      sol.setNumOfIntegrationPoints(numMaxIterations);
      sol.setPrecision(precision);
      sol.setTimeStepLength(timeStepLength);
      this.solution = sol;

      // Newmark-Betha
    } else if (solType.equals(bundle.getString("dlgSolution_msg17"))) {

      NewmarkBeta sol = new NewmarkBeta();
      sol.setActualDeltaTime(actualDeltaTime);
      sol.setDampingType(dampingType);
      sol.setEndTime(endTime);
      sol.setHilberFactor(hilberFactor);
      sol.setNewmarkFactor(newmarkFactor);
      sol.setNumericalDampingFactor(numericalDampingFactor);
      sol.setNumMaxSteps(numMaxSteps);
      sol.setTimeStepLength(timeStepLength);
      this.solution = sol;

      // Wilson-Theta
    } else if (solType.equals(bundle.getString("dlgSolution_msg18"))) {

      WilsonTheta sol = new WilsonTheta();
      sol.setActualDeltaTime(actualDeltaTime);
      sol.setDampingType(dampingType);
      sol.setEndTime(endTime);
      sol.setNumMaxSteps(numMaxSteps);
      sol.setThetaFactor(thetaFactor);
      sol.setTimeStepLength(timeStepLength);
      this.solution = sol;

      // Central Difference
    } else if (solType.equals(bundle.getString("dlgSolution_msg19"))) {

      CentralDifference sol = new CentralDifference();
      sol.setActualDeltaTime(actualDeltaTime);
      sol.setDampingType(dampingType);
      sol.setEndTime(endTime);
      sol.setNumMaxSteps(numMaxSteps);
      sol.setTimeStepLength(timeStepLength);
      this.solution = sol;

      // Linear Static Analysis
    } else {
      SteadyState sol = new SteadyState();
      this.solution = sol;
    }
  }

  // ****************************************************************************

  /**
   * Sets the dimensions for the components.
   * 
   * @param comp the component that will be dimensioned.
   * @param dim the value of dimension.
   */
  private void setDimensionComponent(Component comp, Dimension dim) {
    comp.setSize(dim);
    comp.setPreferredSize(dim);
    comp.setMinimumSize(dim);
    comp.setMaximumSize(dim);
  }

  // ****************************************************************************

  /**
   * Returns the option_button.
   * 
   * @return option_Button
   */
  public int getOptionButton() {
    return this.optionButton;
  }

  /**
   * @return the solution
   */
  public Solution getSolution() {
    return solution;
  }

  /**
   * @return the problemDriverKey
   */
  public String getProblemDriverKey() {
    return problemDriverKey;
  }

  /**
   * @return the chkInteractive
   */
  public int getProcessorType() {
    return processorType;
  }

  /**
   * @return the chkBin
   */
  public JCheckBox getChkBin() {
    return chkBin;
  }

  /**
   * @return the chkXml
   */
  public JCheckBox getChkXml() {
    return chkXml;
  }

  // ****************************************************************************
}
