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

package br.ufmg.dees.insane.xyzplot.view;

import br.ufmg.dees.insane.commons.CmdButton;
import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.InsaneProperties;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.CommandHolder;
import br.ufmg.dees.insane.commons.command.LastZoomCommand;
import br.ufmg.dees.insane.commons.command.RedrawCommand;
import br.ufmg.dees.insane.commons.command.SetMoveMouseCommand;
import br.ufmg.dees.insane.commons.command.SetRotationMouseCommand;
import br.ufmg.dees.insane.commons.command.ZoomAllCommand;
import br.ufmg.dees.insane.commons.command.ZoomCommand;
import br.ufmg.dees.insane.commons.command.ZoomExtentsCommand;
import br.ufmg.dees.insane.commons.command.ZoomInCommand;
import br.ufmg.dees.insane.commons.command.ZoomOutCommand;
import br.ufmg.dees.insane.commons.command.ZoomWheelCommand;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.view.jogl.PrintableGridCanvas;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.util.plotmodel.ISequence;
import br.ufmg.dees.insane.util.plotmodel.PlotModel;
import br.ufmg.dees.insane.xyzplot.controller.XyzPlotController;
import br.ufmg.dees.insane.xyzplot.view.command.AddSequencesCommand;
import br.ufmg.dees.insane.xyzplot.view.command.BackwardIndexCommand;
import br.ufmg.dees.insane.xyzplot.view.command.ControlSequencesDialogCommand;
import br.ufmg.dees.insane.xyzplot.view.command.ForwardIndexCommand;
import br.ufmg.dees.insane.xyzplot.view.command.ListDataCommand;
import br.ufmg.dees.insane.xyzplot.view.command.MediaCurveCommand;
import br.ufmg.dees.insane.xyzplot.view.command.OpenMaxValuesCommand;
import br.ufmg.dees.insane.xyzplot.view.command.OpenPlotModelCommand;
import br.ufmg.dees.insane.xyzplot.view.command.SavePlotModelCommand;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.geom.Rectangle2D;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Observable;
import java.util.Observer;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JComboBox;
import javax.swing.JMenu;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.WindowConstants;
import javax.swing.event.InternalFrameEvent;
import javax.swing.event.InternalFrameListener;

/**
 * Interface for xyzplot.
 * 
 * @author Samuel Silva Penna
 */
public class InternalInterfaceXyzPlot extends InsaneInternalInterface implements ActionListener, InternalFrameListener, Observer {

  private static final long serialVersionUID = 1L;
  
  private Locale currentLocale;
  private InsaneProperties properties = new InsaneProperties();
  private IView view = new XyzPlotView(this);
  private XyzPlotController controller;
  private JPanel drawArea = new JPanel();
  private PlotModel model;
  private NumberFormat numberFormat;

  // Commands
  private final Command saveSequencesAsCmd = new SavePlotModelCommand(this);
  private final Command openSequencesCmd = new OpenPlotModelCommand(this);
  private final Command addSequencesCmd = new AddSequencesCommand(this);
  private final Command controlSeqsCmd = new ControlSequencesDialogCommand(this);
  private final Command openMaxValuesCmd = new OpenMaxValuesCommand(this);
  
  private final Command mediaCurveCmd = new MediaCurveCommand(this);
  
  private final Command listDataCmd = new ListDataCommand(this);

  private final Command forwardIndexCmd = new ForwardIndexCommand(this);
  private final Command backwardIndexCmd = new BackwardIndexCommand(this);
  
  // Command Zoom
  private Command redrawCmd = new RedrawCommand(this);
  private Command zoomCmd = new ZoomCommand(this);
  private Command zoomInCmd = new ZoomInCommand(this);
  private Command zoomOutCmd = new ZoomOutCommand(this);
  private Command fitCmd = new ZoomExtentsCommand(this);
  private Command zoomAllCmd = new ZoomAllCommand(this);
  private Command lastZoomCmd = new LastZoomCommand(this);

  private Command setRotationMouseCmd = new SetRotationMouseCommand(this);
  private Command setMoveMouseCmd = new SetMoveMouseCommand(this);

  private static JToolBar settingsBar = new JToolBar();
  // Buttons
  private static CmdButton saveSeqs = new CmdButton("Save");
  private static CmdButton openSequences = new CmdButton("Open");
  private static CmdButton listData = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/iNotePadIcon.gif")));
  private static CmdButton controlSeqs = new CmdButton("ControlSeqs");
  private static CmdButton addSeqs = new CmdButton("AddSequences");
  private static CmdButton openMaxValues = new CmdButton("OpenMaxValues");
  
  private static CmdButton mediaCurve = new CmdButton("mediaCurve");
  
  //Navigation buttons
  private static JToolBar indexModeToolBar = new JToolBar();
  private static CmdButton forwardIndexButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ArrowRight.gif")));
  private static JTextField currentStepField = new JTextField();
  private static CmdButton backwardIndexButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ArrowLeft.gif")));
  private static CmdButton goToIndexButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/GoToStep.gif")));
  private static JComboBox<String> setIndexField = new JComboBox<String>();

  // Tool bar zoom
  private static JToolBar zoomToolBar = new JToolBar();
  private static CmdButton fit = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomExtents16.gif")));
  private static CmdButton zoom = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Zoom16.gif")));
  private static CmdButton zoomIn = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomIn16.gif")));
  private static CmdButton zoomOut = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomOut16.gif")));
  private static CmdButton zoomAll = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomAll16.gif")));
  private static CmdButton zoomPrevious = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomPrevious16.gif")));
  private static CmdButton redraw = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redraw16.gif")));

  // Tool bar plan
  private static JToolBar mouseToolBar = new JToolBar();
  private static CmdButton moveButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PanOpenIcon.gif")));
  private static CmdButton rotationButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateIcon.gif")));

  /**
   * The constructor method. <br>
   * Calls the init() method throwing an exception.
   */
  public InternalInterfaceXyzPlot() {
    try {
      init();
    } catch (Exception exc) {
      exc.printStackTrace();
    }
  }

  /**
   * It's called by the constructor. <br>
   * Sets Panels, components and provides a window listener.
   * 
   * @throws Exception An Exception can be thrown
   */
  private void init() throws Exception {
    setUpFormat();
    this.setFonts();
    this.setTitle("INSANE XYZPLOT " + InsaneProperties.getVersion());
    this.setMaximizable(true);
    this.setClosable(true);
    this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    this.getContentPane().setLayout(new BorderLayout());
    this.drawArea.setLayout(new GridLayout());
    this.drawArea.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    this.drawArea.add(((IView) this.view).getDrawingArea(), BorderLayout.CENTER);
    this.view.getViewState().setBgcolor(Color.BLACK);
    this.getContentPane().add(drawArea, BorderLayout.CENTER);
    this.setInitialInterface();
    ((XyzPlotController) ((IView) this.view).getController()).init();
  }

  /**
   * Sets the Model.
   * 
   * @param mdl The Model to be set.
   */
  public void setPlotModel(PlotModel mdl) {
    this.model = mdl;
    ((XyzPlotController) ((XyzPlotView) this.view).getController()).setPlotModel(mdl);
    ((XyzPlotController) ((XyzPlotView) this.view).getController()).setView(view);
    initViewState(mdl);
    ((IView) this.view).getController().init();
    Rectangle2D.Double limits = ((IView) this.view).getController().findMinMax();
    double width = Math.abs(limits.width - limits.x);
    double height = Math.abs(limits.height - limits.y);
    double dim = 0.0;
    if (width >= height) {
      dim = width;
    } else {
      dim = height;
    }
    ((IView) this.view).getViewState().setLimits(1.1 * width, 1.1 * height, 10 * dim);
    ((IView) this.view).getDrawingArea().setLimits(1.1 * width, 1.1 * height, 10 * dim);

    ((IView) this.view).getViewState().getGeneralVisualizable().setDrawUnit(dim / 800.0);

    this.view.getDrawingArea().setWheelCommand(new ZoomWheelCommand(this));

    ((PrintableGridCanvas) ((XyzPlotView) this.view).getDrawingArea()).setDistort(true);
    ((XyzPlotView) this.view).getDrawingArea().display();
  }

  
  private void initViewState(PlotModel mdl) {
    ArrayList<ISequence> sequences = mdl.getSequencesList();
    ArrayList<SequenceVisualizable> sequencesVisualizable = new ArrayList<SequenceVisualizable>();
    for (int i = 0; i < sequences.size(); i++) {
      sequencesVisualizable.add(new SequenceVisualizable());
    }
    ((XyzPlotViewState) this.view.getViewState()).setSequenceVisualizable(sequencesVisualizable);
  }
  
  /**
   * Returns the properties.
   * 
   * @return The properties.
   */
  public InsaneProperties getProperties() {
    return properties;
  }

  @Override
  public IView getView() {
    return (XyzPlotView) this.view;
  }

  @Override
  public void setInitialInterface() {

  }

  /**
   * Adds a Command to the undoList.
   * 
   * @param cmd a the desired command
   */
  public void addToUndo(Command cmd) {

  }

  /**
   * Adds a Command to the redoList.
   * 
   * @param cmd a the desired command
   */
  public void addToRedo(Command cmd) {

  }

  /**
   * Disables the redo command.
   */
  public void nothingToRedo() {

  }

  /**
   * Disables the undo command.
   */
  public void nothingToUndo() {

  }

  /**
   * Sets the Status Bar coord text.
   * 
   * @param xcoord The first "X" coordinate.
   * @param ycoord The second "Y" coordinate.
   */
  public void setCoord(String xcoord, String ycoord) {
    InsaneInterface owner = ((InsaneInterface) this.getOwner());
    owner.setCoord(xcoord, ycoord, "0");
  }

  /**
   * Sets the Status Bar message.
   * 
   * @param str The text to be shown
   */
  public void setMessage(String str) {
  }

  /**
   * Sets the number formater.
   */
  private void setUpFormat() {
    numberFormat = NumberFormat.getNumberInstance(Locale.UK);
    numberFormat.setMaximumFractionDigits(0);
  }

  @Override
  public void actionPerformed(ActionEvent evt) {
    CommandHolder obj = (CommandHolder) evt.getSource();
    obj.getCommand().execute();
  }

  /**
   * Sets the StateButtons of this Interface.
   */
  public void stateButtons() {
    InsaneInterface frame = (InsaneInterface) this.getOwner();
    frame.getStatusBar().setEnabled(false);
  }

  @Override
  public void update(Observable arg0, Object arg1) {
    try {
      this.getView().getController().fit();
    } catch (Exception exc) {
      exc.getMessage();
    }
  }

  /**
   * The method return the model.
   * 
   * @return Returns The model.
   */
  public PlotModel getPlotModel() {
    return model;
  }

  @Override
  public int getModule() {
    return InsaneConstants.MODULE_POSTPROCESSOR;
  }

  @Override
  public ArrayList<JToolBar> getEastToolBarList() {

    // Setting Zoom bar
    zoomToolBar.removeAll();
    zoomToolBar.setFloatable(true);

    zoomToolBar.add(redraw);
    setDimensionButtons(redraw);
    redraw.setToolTipText("Redraw");
    redraw.setCommand(redrawCmd);
    redraw.removeListeners();
    redraw.addActionListener(this);

    zoomToolBar.add(zoom);
    setDimensionButtons(zoom);
    zoom.setToolTipText("Zoom Window");
    zoom.setCommand(zoomCmd);
    zoom.removeListeners();
    zoom.addActionListener(this);

    zoomToolBar.add(zoomIn);
    setDimensionButtons(zoomIn);
    zoomIn.setToolTipText("Zoom In");
    zoomIn.setCommand(zoomInCmd);
    zoomIn.removeListeners();
    zoomIn.addActionListener(this);

    zoomToolBar.add(zoomOut);
    setDimensionButtons(zoomOut);
    zoomOut.setToolTipText("Zoom Out");
    zoomOut.setCommand(zoomOutCmd);
    zoomOut.removeListeners();
    zoomOut.addActionListener(this);

    zoomToolBar.add(zoomAll);
    setDimensionButtons(zoomAll);
    zoomAll.setToolTipText("Zoom All");
    zoomAll.setCommand(zoomAllCmd);
    zoomAll.removeListeners();
    zoomAll.addActionListener(this);

    zoomToolBar.add(fit);
    setDimensionButtons(fit);
    fit.setToolTipText("Zoom Extents");
    fit.setCommand(fitCmd);
    fit.removeListeners();
    fit.addActionListener(this);

    zoomToolBar.add(zoomPrevious);
    setDimensionButtons(zoomPrevious);
    zoomPrevious.setToolTipText("Zoom Last");
    zoomPrevious.setCommand(lastZoomCmd);
    zoomPrevious.removeListeners();
    zoomPrevious.addActionListener(this);

    // Setting tool bar
    mouseToolBar.removeAll();
    mouseToolBar.setFloatable(true);

    mouseToolBar.add(rotationButton);
    setDimensionButtons(rotationButton);
    rotationButton.setToolTipText("Rotate");
    rotationButton.setCommand(setRotationMouseCmd);
    rotationButton.removeListeners();
    rotationButton.addActionListener(this);

    mouseToolBar.add(moveButton);
    setDimensionButtons(moveButton);
    moveButton.setToolTipText("Move");
    moveButton.setCommand(setMoveMouseCmd);
    moveButton.removeListeners();
    moveButton.addActionListener(this);

    ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();
    tbs.add(zoomToolBar);
    tbs.add(mouseToolBar);

    return tbs;
  }

  @Override
  public ArrayList<JMenu> getMenuList() {
    // Setting Menus
    ArrayList<JMenu> menus = new ArrayList<JMenu>();

    return menus;
  }

  @Override
  public ArrayList<JToolBar> getNorthToolBarList() {
    // Setting settings bar
    settingsBar.removeAll();

    settingsBar.add(saveSeqs);
    saveSeqs.setToolTipText("Save");
    saveSeqs.setCommand(saveSequencesAsCmd);
    saveSeqs.removeListeners();
    saveSeqs.addActionListener(this);

    settingsBar.add(openSequences);
    openSequences.setToolTipText("Open");
    openSequences.setCommand(openSequencesCmd);
    openSequences.removeListeners();
    openSequences.addActionListener(this);

    settingsBar.add(addSeqs);
    addSeqs.setToolTipText("Add Sequences");
    addSeqs.setCommand(addSequencesCmd);
    addSeqs.removeListeners();
    addSeqs.addActionListener(this);

    settingsBar.add(controlSeqs);
    controlSeqs.setToolTipText("Control Sequences");
    controlSeqs.setCommand(controlSeqsCmd);
    controlSeqs.removeListeners();
    controlSeqs.addActionListener(this);

    settingsBar.add(openMaxValues);
    openMaxValues.setToolTipText("Open MaxValues");
    openMaxValues.setCommand(openMaxValuesCmd);
    openMaxValues.removeListeners();
    openMaxValues.addActionListener(this);

    
    settingsBar.add(mediaCurve);
    mediaCurve.setToolTipText("MediaCurve");
    mediaCurve.setCommand(mediaCurveCmd);
    mediaCurve.removeListeners();
    mediaCurve.addActionListener(this);
    
    settingsBar.add(listData);
    listData.setToolTipText("List Data");
    listData.setCommand(listDataCmd);
    listData.removeListeners();
    listData.addActionListener(this);
    

 // Setting stepModeBar tool bar
    indexModeToolBar.removeAll();
    indexModeToolBar.setFloatable(true);
    indexModeToolBar.setSize(new Dimension(300, 30));
    indexModeToolBar.setMaximumSize(new Dimension(300, 30));
    indexModeToolBar.setMinimumSize(new Dimension(300, 30));
    indexModeToolBar.setPreferredSize(new Dimension(300, 30));

    indexModeToolBar.add(backwardIndexButton);
    setDimensionButtons(backwardIndexButton);
    backwardIndexButton.setToolTipText("Backward");
    backwardIndexButton.setCommand(backwardIndexCmd);
    backwardIndexButton.setMnemonic(KeyEvent.VK_B);
    backwardIndexButton.removeListeners();
    backwardIndexButton.addActionListener(this);

//    // currentStepField.setColumns(10);
//    // currentStepField.setFormat(numberFormat);
//    currentStepField.setText(((PostpViewState) ((IView) this.view).getViewState()).getCurrentStep());
//    currentStepField.setSize(40, 30);
//    currentStepField.setMinimumSize(new Dimension(40, 30));
//    currentStepField.setMaximumSize(new Dimension(40, 30));
//    currentStepField.setPreferredSize(new Dimension(40, 30));
//    currentStepField.setEditable(false);
//    currentStepField.setBackground(Color.WHITE);
//    currentStepField.setHorizontalAlignment(JTextField.CENTER);
//    currentStepField.setToolTipText("Current Step");
//    // currentStepField.removeListeners();
//    currentStepField.addActionListener(this);
//    indexModeToolBar.add(currentStepField);
//
    indexModeToolBar.add(forwardIndexButton);
    setDimensionButtons(forwardIndexButton);
    forwardIndexButton.setToolTipText("Next Step");
    forwardIndexButton.setCommand(forwardIndexCmd);
    forwardIndexButton.setMnemonic(KeyEvent.VK_F);
    forwardIndexButton.removeListeners();
    forwardIndexButton.addActionListener(this);
//
//    indexModeToolBar.add(new JLabel("   "));
//
//    indexModeToolBar.add(goToIndexButton);
//    setDimensionButtons(goToIndexButton);
//    goToIndexButton.setToolTipText("Set Step");
//    goToIndexButton.setCommand(setStepCmd);
//    goToIndexButton.removeListeners();
//    goToIndexButton.addActionListener(this);
//
//    setIndexField.setSize(60, 30);
//    setIndexField.setMinimumSize(new Dimension(60, 30));
//    setIndexField.setMaximumSize(new Dimension(60, 30));
//    setIndexField.setPreferredSize(new Dimension(60, 30));
//    setIndexField.setEditable(false);
//    setIndexField.setBackground(Color.WHITE);
//    setIndexField.setAutoscrolls(true);
//    setIndexField.setModel(new DefaultComboBoxModel(stepLabels));
//    stepModeToolBar.add(setIndexField);
//    setIndexField.setToolTipText("Set Step");
//    
    
    
    

    // Setting tool bar
    ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();
    tbs.add(settingsBar);
    tbs.add(indexModeToolBar);

    return tbs;
  }

  /**
   * The method set the dimensions of a button.
   * 
   * @param btn The button.
   */
  private void setDimensionButtons(CmdButton btn) {
    Dimension dim = new Dimension(30, 30);
    btn.setSize(dim);
    btn.setPreferredSize(dim);
    btn.setMinimumSize(dim);
    btn.setMaximumSize(dim);
  }

  @Override
  public ArrayList<JToolBar> getWestToolBarList() {
    // Setting tool bar
    ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();

    return tbs;
  }

  /**
   * Sets all labels.
   * 
   * @param currentLocale current locale
   */
  public void setAllLabels(Locale currentLocale) {

  }

  @Override
  public void setStateUndoRedo() {

  }

  /**
   * The currentLocale.
   * 
   * @return the currentLocale.
   */
  public Locale getCurrentLocale() {
    return currentLocale;
  }

  /**
   * setCurrentLocale.
   * 
   * @param currentLocale the currentLocale to set.
   */
  public void setCurrentLocale(Locale currentLocale) {
    this.currentLocale = currentLocale;
  }

  /**
   * (non-Javadoc).
   * 
   * @param arg0 arg.
   */
  public void internalFrameActivated(InternalFrameEvent arg0) {
    this.getView().getDrawingArea().display();
  }

  /**
   * (non-Javadoc).
   * 
   * @param arg0 arg.
   */
  public void internalFrameClosed(InternalFrameEvent arg0) {
    this.getView().getDrawingArea().display();
  }

  /**
   * (non-Javadoc).
   * 
   * @param arg0 arg.
   */
  public void internalFrameClosing(InternalFrameEvent arg0) {
    this.getView().getDrawingArea().display();
  }

  /**
   * (non-Javadoc).
   * 
   * @param arg0 arg.
   */
  public void internalFrameDeactivated(InternalFrameEvent arg0) {
    this.getView().getDrawingArea().display();
  }

  /**
   * (non-Javadoc).
   * 
   * @param arg0 arg.
   */
  public void internalFrameDeiconified(InternalFrameEvent arg0) {
    this.getView().getDrawingArea().display();
  }

  /**
   * (non-Javadoc).
   * 
   * @param arg0 arg.
   */
  public void internalFrameIconified(InternalFrameEvent arg0) {
    this.getView().getDrawingArea().display();
  }

  /**
   * (non-Javadoc).
   * 
   * @param arg0 arg.
   */
  public void internalFrameOpened(InternalFrameEvent arg0) {
    this.getView().getDrawingArea().display();
  }

  /**
   * (non-Javadoc).
   * 
   * @return HEDS
   */
  public HalfEdgeDataStructure getModel() {
    return null;
  }

  @Override
  public void setModel(HalfEdgeDataStructure model) {

  }

  public XyzPlotController getController() {
    return controller;
  }

  public void setController(XyzPlotController controller) {
   this.getView().setController(controller);
    this.controller = controller;
  }
  
  @Override
  public void setView(IView view) {
   this.view = view;
  }

}
