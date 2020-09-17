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

package br.ufmg.dees.insane.ui.rich.crosssection;

import br.ufmg.dees.insane.commons.CmdButton;
import br.ufmg.dees.insane.commons.CmdCheckBoxMenu;
import br.ufmg.dees.insane.commons.CmdMenu;
import br.ufmg.dees.insane.commons.InsaneProperties;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.LastZoomCommand;
import br.ufmg.dees.insane.commons.command.RedrawCommand;
import br.ufmg.dees.insane.commons.command.SelectMouseCommand;
import br.ufmg.dees.insane.commons.command.SetRotationMouseCommand;
import br.ufmg.dees.insane.commons.command.ZoomAllCommand;
import br.ufmg.dees.insane.commons.command.ZoomCommand;
import br.ufmg.dees.insane.commons.command.ZoomExtentsCommand;
import br.ufmg.dees.insane.commons.command.ZoomInCommand;
import br.ufmg.dees.insane.commons.command.ZoomOutCommand;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.parser.combinations.FramedStaticLinearAnalysis;
import br.ufmg.dees.insane.ui.rich.crosssection.controller.DiscreteCrossSectionController;
import br.ufmg.dees.insane.ui.rich.crosssection.model.DiscreteCrossSectionModel;
import br.ufmg.dees.insane.ui.rich.crosssection.view.DiscreteCrossSectionView;
import br.ufmg.dees.insane.ui.rich.crosssection.view.command.ChoseCrossSectionMaterialCommand;
import br.ufmg.dees.insane.ui.rich.crosssection.view.command.ClearSelectionCommand;
import br.ufmg.dees.insane.ui.rich.crosssection.view.command.CreateMaterialCommand;
import br.ufmg.dees.insane.ui.rich.crosssection.view.command.DiscreteCrossSectionPropertiesCommand;
import br.ufmg.dees.insane.ui.rich.crosssection.view.command.ExportCrossSectionCommand;
import br.ufmg.dees.insane.ui.rich.crosssection.view.command.OpenCommand;
import br.ufmg.dees.insane.ui.rich.crosssection.view.command.SaveFileAsDiscreteCommand;
import br.ufmg.dees.insane.ui.rich.crosssection.view.command.SaveFileDiscreteCommand;
import br.ufmg.dees.insane.ui.rich.crosssection.view.command.SetLimitsCommand;
import br.ufmg.dees.insane.ui.rich.crosssection.view.command.ShowMaterialInformationCommand;
import br.ufmg.dees.insane.ui.rich.crosssection.view.command.ShowMaterialPointsCoords;
import br.ufmg.dees.insane.ui.rich.crosssection.view.command.ShowMaterialPointsLabels;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.KeyEvent;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JMenu;
import javax.swing.JPanel;
import javax.swing.JToolBar;
import javax.swing.WindowConstants;
import javax.swing.event.InternalFrameEvent;
import javax.swing.event.InternalFrameListener;

/**
 * The Internal Interface for a discrete CrossSection.
 * 
 * @author Débora Cordeiro
 * @since 2008
 */
public class InternalInterfaceDiscreteCrossSection extends InsaneInternalInterface implements InternalFrameListener {

  private static final long serialVersionUID = 1L;
  private Locale currentLocale;
  private ResourceBundle bundle;
  private IView view = new DiscreteCrossSectionView(this);
  private JPanel drawArea = new JPanel();
  private static JToolBar toolBar = new JToolBar();
  private NumberFormat numberFormat;
  private DiscreteCrossSectionModel model;

  // menus
  // Menu View
  private static JMenu menuView = new JMenu("View");

  private static CmdMenu itemDisplay = new CmdMenu("Display");
  private static JMenu menuZoom = new JMenu("Zoom");
  private static CmdMenu itemWindow = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Zoom16.gif")));
  private static CmdMenu itemZoomIn = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomIn16.gif")));
  private static CmdMenu itemZoomOut = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomOut16.gif")));
  private static CmdMenu itemExtents = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomExtents16.gif")));
  private static CmdMenu itemAll = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomAll16.gif")));
  private static CmdMenu itemLastZoom = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomPrevious16.gif")));
  private static CmdMenu itemRedraw = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redraw16.gif")));
  private static CmdMenu itemMoveDialog = new CmdMenu("Move");
  private static CmdMenu showMaterialPointsLabelM = new CmdMenu();
  private static CmdMenu showMaterialPointsCoordsM = new CmdMenu();
  private static CmdMenu showMaterialInformationCommandM = new CmdMenu();
  private static CmdCheckBoxMenu itemViewGlobalAxis = new CmdCheckBoxMenu("View Global Axis");
  private final CmdCheckBoxMenu itemViewLocalAxis = new CmdCheckBoxMenu("View Local Axis");

  // Menu Settings
  private static JMenu menuSettings = new JMenu("Settings");
  private static CmdMenu itemLimitsSettings = new CmdMenu("Limits Settings");

  // menu DicreteCrossSection
  private static JMenu menuDiscreteCrossSection = new JMenu();
  private static CmdMenu discreteCrossSectionPropertiesM = new CmdMenu();
  private static CmdMenu createMaterialM = new CmdMenu();
  private static CmdMenu chooseMaterialsM = new CmdMenu();
  private static CmdMenu exportCrossSectionM = new CmdMenu();

  // Select ToolBar
  private static JToolBar selectToolBar = new JToolBar();

  private static CmdButton selectButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Selection.gif")));
  private static CmdButton clearSelectionButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionClear16.gif")));

  // ToolBar Show
  private static JToolBar showToolBar = new JToolBar();

  // view Tool Bar
  private static JToolBar viewToolBar = new JToolBar();
  // mouse Tool Bar
  private static JToolBar mouseToolBar = new JToolBar();

  private static CmdButton moveButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PanOpenIcon.gif")));
  private static CmdButton scaleButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ScaleIcon.gif")));
  private static CmdButton spinButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SpinIcon.gif")));
  private static CmdButton rotationButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateIcon.gif")));

  // file tool Bar
  private static JToolBar fileToolBar = new JToolBar();

  private static CmdButton open = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Open16.gif")));
  private static CmdButton save = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Save16.gif")));
  private static CmdButton saveAs = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SaveAs16.gif")));

  private static JToolBar northtoolBar = new JToolBar();
  // DiscreteCrossSectionToolBar
  private static CmdButton discreteCrossSectionPropertiesCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/About16.gif")));
  private static CmdButton chooseCrossSectionMaterialCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Triangulate.gif")));
  private static CmdButton showMaterialPointsLabelButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowNodesLabel.gif")));
  private static CmdButton showMaterialPointsCoordsButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowNodesCoord.gif")));
  private static CmdButton showMaterialInformationCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Material16.gif")));
  private static CmdButton createMaterialBtn = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Material.gif")));
  private static CmdButton exportModelBtn = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Export16.gif")));
  // zoom Tool bar
  private static JToolBar zoomToolBar = new JToolBar();

  private static CmdButton fit = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomExtents16.gif")));
  private static CmdButton zoom = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Zoom16.gif")));
  private static CmdButton zoomIn = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomIn16.gif")));
  private static CmdButton zoomOut = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomOut16.gif")));
  private static CmdButton zoomAll = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomAll16.gif")));
  private static CmdButton zoomPrevious = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomPrevious16.gif")));
  private static CmdButton redraw = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redraw16.gif")));

  // Commands
  private Command addCmdDisProp = new DiscreteCrossSectionPropertiesCommand(this);
  private Command addCmdCm = new ChoseCrossSectionMaterialCommand(this);
  private Command addCmdSel = new SelectMouseCommand(this);
  private Command addCmdClearSelection = new ClearSelectionCommand(this);
  private Command addCmdShowLabels = new ShowMaterialPointsLabels(this);
  private Command cdmShowVerticesCoords = new ShowMaterialPointsCoords(this);
  private Command cmdShowMatInfo = new ShowMaterialInformationCommand(this);
  private Command addCmdL = new SetLimitsCommand(this);
  private final Command setRotationMouseCmd = new SetRotationMouseCommand(this);
  private Command redrawCmd = new RedrawCommand(this);
  private Command zoomCmd = new ZoomCommand(this);
  private Command addCmdZi = new ZoomInCommand(this);
  private Command addCmdZo = new ZoomOutCommand(this);
  private Command zoomAllCmd = new ZoomAllCommand(this);
  private Command addCmdZe = new ZoomExtentsCommand(this);
  private Command zoonPreviousCmd = new LastZoomCommand(this);
  private Command createMaterialCmd = new CreateMaterialCommand(this);
  private Command exportModelCmd = new ExportCrossSectionCommand(this);
  // Command file
  private final Command openCmd = new OpenCommand(this);
  private final Command saveFileCmd = new SaveFileDiscreteCommand(this);
  private final Command saveFileAsCmd = new SaveFileAsDiscreteCommand(this);
  // private final Command closeCmd = new CloseCommand(this);

  /**
   * The Constructor method for this class.
   */
  public InternalInterfaceDiscreteCrossSection() {
    try {
      init();
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  /**
   * Returns the internal interface label's.
   * 
   * @return the internal interface label's
   */
  public String getLabel() {
    return "InternalInterfaceDiscreteCrossSection";
  }

  /**
   * It's called by the constructor. <br>
   * Sets Panels, components and provides a window listener.
   * 
   * @throws Exception the exception
   */
  private void init() throws Exception {
    setUpFormat();
    this.setTitle("INSANE Discrete Cross Section " + InsaneProperties.getVersion());
    this.setFonts();
    this.setMaximizable(true);
    this.setClosable(true);
    this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    this.getContentPane().setLayout(new BorderLayout());

    this.drawArea.setLayout(new BorderLayout());
    this.drawArea.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    this.drawArea.add(((IView) view).getDrawingArea(), BorderLayout.CENTER);
    this.getContentPane().add(drawArea, BorderLayout.CENTER);

    this.addInternalFrameListener(this);
    this.setInitialInterface();

  }

  /**
   * Sets model.
   * 
   * @param model the model to set
   */
  public void setModel(DiscreteCrossSectionModel model) {

    this.setTitle("" + InsaneProperties.getVersion());
    this.setFonts();
    this.setMaximizable(true);
    this.setClosable(true);
    this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    this.getContentPane().setLayout(new BorderLayout());

    this.drawArea.setLayout(new BorderLayout());
    this.drawArea.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    this.drawArea.add(((IView) view).getDrawingArea(), BorderLayout.CENTER);
    this.getContentPane().add(drawArea, BorderLayout.CENTER);

    ((DiscreteCrossSectionController) ((IView) view).getController()).setModel(model);
    ((DiscreteCrossSectionController) ((IView) view).getController()).init();
    this.addInternalFrameListener(new IntFrameListner());
    this.setInitialInterface();
    // (((IViewJOGL) view).getDrawingAreaJogl()).setLimits(50, 50, 50);

    double[] initialLimits = new double[6];

    initialLimits[0] = (((IView) this.view).getViewState().getLimits())[0];
    initialLimits[1] = (((IView) this.view).getViewState().getLimits())[1];
    initialLimits[2] = (((IView) this.view).getViewState().getLimits())[2];
    initialLimits[3] = (((IView) this.view).getViewState().getLimits())[3];
    initialLimits[4] = (((IView) this.view).getViewState().getLimits())[4];
    initialLimits[5] = (((IView) this.view).getViewState().getLimits())[5];

    ((IView) this.view).getViewState().setFirstLimits(initialLimits);
    System.out.println("initialLimits" + "w: " + initialLimits[3] + " h:" + initialLimits[4]);

    ((IView) this.view).getViewState().getPreviousLimits().add(initialLimits);

    ((IView) this.view).getDrawingArea().setView((IView) view);
    ((IView) this.view).getDrawingArea().setLimits(((IView) this.view).getViewState().getWidth(), ((IView) this.view).getViewState().getHeight(), ((IView) this.view).getViewState().getWidth());

    this.model = model;
  }

  @Override
  public void setModel(HalfEdgeDataStructure model) {
    // TODO Auto-generated method stub
  }

  /**
   * Returns the model.
   * 
   * @return the model
   */
  public DiscreteCrossSectionModel getModelCrossSection() {
    return model;
  }

  @Override
  public int getModule() {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public ArrayList<JToolBar> getEastToolBarList() {

    zoomToolBar.removeAll();
    zoomToolBar.setFloatable(true);

    // Setting Zoom bar
    zoomToolBar.removeAll();
    zoomToolBar.setFloatable(true);

    zoomToolBar.add(redraw);
    setDimensionButtons(redraw);
    redraw.setCommand(redrawCmd);
    redraw.removeListeners();
    redraw.addActionListener(this);

    zoomToolBar.add(zoom);
    setDimensionButtons(zoom);
    zoom.setCommand(zoomCmd);
    zoom.removeListeners();
    zoom.addActionListener(this);

    zoomToolBar.add(zoomIn);
    setDimensionButtons(zoomIn);
    zoomIn.setCommand(addCmdZi);
    zoomIn.removeListeners();
    zoomIn.addActionListener(this);

    zoomToolBar.add(zoomOut);
    setDimensionButtons(zoomOut);
    zoomOut.setCommand(addCmdZo);
    zoomOut.removeListeners();
    zoomOut.addActionListener(this);

    zoomToolBar.add(zoomAll);
    setDimensionButtons(zoomAll);
    zoomAll.setCommand(zoomAllCmd);
    zoomAll.removeListeners();
    zoomAll.addActionListener(this);

    zoomToolBar.add(fit);
    setDimensionButtons(fit);
    fit.setCommand(addCmdZe);
    fit.removeListeners();
    fit.addActionListener(this);

    zoomToolBar.add(zoomPrevious);
    setDimensionButtons(zoomPrevious);
    zoomPrevious.setCommand(zoonPreviousCmd);
    zoomPrevious.removeListeners();
    zoomPrevious.addActionListener(this);
    zoomPrevious.setEnabled(true);

    // Setting the PlanBar
    viewToolBar.removeAll();
    viewToolBar.setFloatable(true);

    // Setting tool bar
    mouseToolBar.removeAll();
    mouseToolBar.setFloatable(true);

    mouseToolBar.add(scaleButton);
    setDimensionButtons(scaleButton);
    scaleButton.setToolTipText("Scale");
    // scaleButton.setCommand(setScaleMouseCmd);
    scaleButton.removeListeners();
    scaleButton.addActionListener(this);
    scaleButton.setEnabled(false);

    mouseToolBar.add(spinButton);
    setDimensionButtons(spinButton);
    spinButton.setToolTipText("Spin");
    // spinButton.setCommand(setSpinMouseCmd);
    spinButton.removeListeners();
    spinButton.addActionListener(this);
    spinButton.setEnabled(false);

    mouseToolBar.add(rotationButton);
    setDimensionButtons(rotationButton);
    rotationButton.setToolTipText("Rotate");
    rotationButton.setCommand(setRotationMouseCmd);
    rotationButton.removeListeners();
    rotationButton.addActionListener(this);
    rotationButton.setEnabled(true);

    mouseToolBar.add(moveButton);
    setDimensionButtons(moveButton);
    moveButton.setToolTipText("Move");
    // moveButton.setCommand(setMoveMouseCmd);
    moveButton.removeListeners();
    moveButton.addActionListener(this);
    moveButton.setEnabled(false);

    ArrayList<JToolBar> toolBars = new ArrayList<JToolBar>();
    toolBars.add(zoomToolBar);
    toolBars.add(viewToolBar);
    toolBars.add(mouseToolBar);

    return toolBars;
  }

  @Override
  public ArrayList<JMenu> getMenuList() {

    menuDiscreteCrossSection.removeAll();

    menuDiscreteCrossSection.add(discreteCrossSectionPropertiesM);
    discreteCrossSectionPropertiesM.setCommand(addCmdDisProp);
    discreteCrossSectionPropertiesM.setText(bundle.getString("textDiscreteCrossSectionPropertiesM"));
    discreteCrossSectionPropertiesM.removeListeners();
    discreteCrossSectionPropertiesM.addActionListener(this);

    menuDiscreteCrossSection.add(createMaterialM);
    createMaterialM.setCommand(createMaterialCmd);
    createMaterialM.setText(bundle.getString("textCreateMaterial"));
    createMaterialM.removeListeners();
    createMaterialM.addActionListener(this);

    menuDiscreteCrossSection.add(chooseMaterialsM);
    chooseMaterialsM.setCommand(addCmdCm);
    chooseMaterialsM.setText(bundle.getString("textChooseCrossSectionMaterialsM"));
    chooseMaterialsM.removeListeners();
    chooseMaterialsM.addActionListener(this);

    menuDiscreteCrossSection.add(exportCrossSectionM);
    exportCrossSectionM.setCommand(addCmdDisProp);
    exportCrossSectionM.setText(bundle.getString("textExport"));
    exportCrossSectionM.removeListeners();
    exportCrossSectionM.addActionListener(this);

    // Setting menu Settings
    menuSettings.removeAll();
    menuSettings.setMnemonic(KeyEvent.VK_S);

    menuSettings.add(itemLimitsSettings);
    itemLimitsSettings.setCommand(addCmdL);
    itemLimitsSettings.setMnemonic(KeyEvent.VK_S);
    itemLimitsSettings.removeListeners();
    itemLimitsSettings.addActionListener(this);

    // Setting menu View
    menuView.removeAll();
    menuView.setMnemonic(KeyEvent.VK_M);

    menuView.add(itemRedraw);
    itemRedraw.setCommand(redrawCmd);
    itemRedraw.removeListeners();
    itemRedraw.addActionListener(this);

    menuView.add(itemWindow);
    itemWindow.setCommand(zoomCmd);
    itemWindow.removeListeners();
    itemWindow.addActionListener(this);

    menuView.add(itemZoomIn);
    itemZoomIn.setCommand(addCmdZi);
    itemZoomIn.removeListeners();
    itemZoomIn.addActionListener(this);

    menuView.add(itemZoomOut);
    itemZoomOut.setCommand(addCmdZo);
    itemZoomOut.removeListeners();
    itemZoomOut.addActionListener(this);

    menuView.add(itemAll);
    itemAll.setCommand(zoomAllCmd);
    itemAll.removeListeners();
    itemAll.addActionListener(this);
    itemAll.setEnabled(true);

    menuView.add(itemExtents);
    itemExtents.setCommand(addCmdZe);
    itemExtents.removeListeners();
    itemExtents.addActionListener(this);

    menuView.add(itemLastZoom);
    itemLastZoom.setCommand(zoonPreviousCmd);
    itemLastZoom.removeListeners();
    itemLastZoom.addActionListener(this);
    itemLastZoom.setEnabled(true);

    menuView.addSeparator();

    menuView.add(showMaterialPointsLabelM);
    showMaterialPointsLabelM.setCommand(addCmdShowLabels);
    showMaterialPointsLabelM.removeListeners();
    showMaterialPointsLabelM.addActionListener(this);

    menuView.add(showMaterialPointsCoordsM);
    showMaterialPointsCoordsM.setCommand(cdmShowVerticesCoords);
    showMaterialPointsCoordsM.removeListeners();
    showMaterialPointsCoordsM.addActionListener(this);

    menuView.add(showMaterialInformationCommandM);
    showMaterialInformationCommandM.setCommand(cmdShowMatInfo);
    showMaterialInformationCommandM.setText(bundle.getString("toolTipShowMaterialInfo"));
    showMaterialInformationCommandM.removeListeners();
    showMaterialInformationCommandM.addActionListener(this);

    menuView.addSeparator();

    menuView.add(itemViewLocalAxis);
    // itemViewLocalAxis.setCommand(viewLocalAxisCmd);
    itemViewLocalAxis.setMnemonic(KeyEvent.VK_M);
    itemViewLocalAxis.removeListeners();
    itemViewLocalAxis.addActionListener(this);
    itemViewLocalAxis.setEnabled(false);

    menuView.add(itemViewGlobalAxis);
    // itemViewGlobalAxis.setCommand(viewGlobalAxisCmd);
    itemViewGlobalAxis.setMnemonic(KeyEvent.VK_M);
    itemViewGlobalAxis.removeListeners();
    itemViewGlobalAxis.addActionListener(this);
    itemViewGlobalAxis.setEnabled(false);

    ArrayList<JMenu> menus = new ArrayList<JMenu>();
    menus.add(menuDiscreteCrossSection);
    menus.add(menuSettings);
    menus.add(menuView);
    return menus;
  }

  @Override
  public ArrayList<JToolBar> getNorthToolBarList() {

    // Setting file tool bar
    fileToolBar.removeAll();
    fileToolBar.setFloatable(true);

    fileToolBar.add(open);
    setDimensionButtons(open);
    open.setCommand(openCmd);
    open.removeListeners();
    open.addActionListener(this);

    fileToolBar.add(save);
    setDimensionButtons(save);
    save.setCommand(saveFileCmd);
    save.removeListeners();
    save.addActionListener(this);

    fileToolBar.add(saveAs);
    setDimensionButtons(saveAs);
    saveAs.setCommand(saveFileAsCmd);
    saveAs.removeListeners();
    saveAs.addActionListener(this);

    fileToolBar.addSeparator();

    northtoolBar.removeAll();
    northtoolBar.setFloatable(false);

    northtoolBar.add(discreteCrossSectionPropertiesCommand);
    setDimensionButtons(discreteCrossSectionPropertiesCommand);
    discreteCrossSectionPropertiesCommand.setToolTipText(bundle.getString("toolTipDiscreteCrossSectionproperties"));
    discreteCrossSectionPropertiesCommand.setCommand(addCmdDisProp);
    discreteCrossSectionPropertiesCommand.removeListeners();
    discreteCrossSectionPropertiesCommand.addActionListener(this);

    northtoolBar.add(createMaterialBtn);
    setDimensionButtons(createMaterialBtn);
    createMaterialBtn.setToolTipText(bundle.getString("textCreateMaterial"));
    createMaterialBtn.setCommand(createMaterialCmd);
    createMaterialBtn.removeListeners();
    createMaterialBtn.addActionListener(this);
    if (this.getCombinable() instanceof FramedStaticLinearAnalysis) {
      createMaterialBtn.setEnabled(false);
    }

    northtoolBar.add(chooseCrossSectionMaterialCommand);
    setDimensionButtons(chooseCrossSectionMaterialCommand);
    chooseCrossSectionMaterialCommand.setToolTipText(bundle.getString("textChooseCrossSectionMaterialsM"));
    chooseCrossSectionMaterialCommand.setCommand(addCmdCm);
    chooseCrossSectionMaterialCommand.removeListeners();
    chooseCrossSectionMaterialCommand.addActionListener(this);
    if (this.getCombinable() instanceof FramedStaticLinearAnalysis) {
      chooseCrossSectionMaterialCommand.setEnabled(false);
    }
    northtoolBar.add(exportModelBtn);
    setDimensionButtons(exportModelBtn);
    exportModelBtn.setToolTipText(bundle.getString("textExport"));
    exportModelBtn.setCommand(exportModelCmd);
    exportModelBtn.removeListeners();
    exportModelBtn.addActionListener(this);

    ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();
    tbs.add(fileToolBar);
    tbs.add(northtoolBar);
    return tbs;
  }

  @Override
  public ArrayList<JToolBar> getWestToolBarList() {

    selectToolBar.removeAll();
    selectToolBar.setFloatable(true);

    selectToolBar.add(selectButton);
    setDimensionButtons(selectButton);
    selectButton.setCommand(addCmdSel);
    selectButton.removeListeners();
    selectButton.addActionListener(this);

    selectToolBar.add(clearSelectionButton);
    setDimensionButtons(clearSelectionButton);
    clearSelectionButton.setCommand(addCmdClearSelection);
    clearSelectionButton.removeListeners();
    clearSelectionButton.addActionListener(this);

    // Setting Show tool bar
    showToolBar.removeAll();
    showToolBar.setFloatable(true);

    toolBar.add(showMaterialPointsLabelButton);
    setDimensionButtons(clearSelectionButton);
    showMaterialPointsLabelButton.setCommand(addCmdShowLabels);
    showMaterialPointsLabelButton.removeListeners();
    showMaterialPointsLabelButton.addActionListener(this);

    toolBar.add(showMaterialPointsCoordsButton);
    setDimensionButtons(clearSelectionButton);
    showMaterialPointsCoordsButton.setCommand(cdmShowVerticesCoords);
    showMaterialPointsCoordsButton.removeListeners();
    showMaterialPointsCoordsButton.addActionListener(this);

    toolBar.add(showMaterialInformationCommand);
    setDimensionButtons(showMaterialInformationCommand);
    showMaterialInformationCommand.setCommand(cmdShowMatInfo);
    showMaterialInformationCommand.removeListeners();
    showMaterialInformationCommand.addActionListener(this);

    ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();
    tbs.add(selectToolBar);
    tbs.add(showToolBar);
    tbs.add(toolBar);

    return tbs;
  }

  /**
   * This method sets the number format.
   **/
  private void setUpFormat() {
    numberFormat = NumberFormat.getNumberInstance(Locale.UK);
    numberFormat.setMaximumFractionDigits(0);
  }

  /**
   * IntFrameListner inner class.
   * 
   * @author Debora Cordeiro
   * @since 2008
   */
  class IntFrameListner implements InternalFrameListener {
    @Override
    public void internalFrameOpened(InternalFrameEvent e) {

    }

    @Override
    public void internalFrameClosing(InternalFrameEvent e) {

    }

    @Override
    public void internalFrameClosed(InternalFrameEvent e) {

    }

    @Override
    public void internalFrameIconified(InternalFrameEvent e) {

    }

    @Override
    public void internalFrameDeiconified(InternalFrameEvent e) {

    }

    @Override
    public void internalFrameActivated(InternalFrameEvent e) {

    }

    @Override
    public void internalFrameDeactivated(InternalFrameEvent e) {

    }

  }

  /**
   * Returns the view.
   * 
   * @return the view
   */
  public IView getView() {
    return view;
  }

  /**
   * sets the view.
   * 
   * @param view the view to set
   */
  public void setView(IView view) {
    this.view = view;
  }

  @Override
  public void setInitialInterface() {
    // TODO Auto-generated method stub

  }

  @Override
  public void setStateUndoRedo() {
    // TODO Auto-generated method stub

  }

  @Override
  public void setAllLabels(Locale currentLoc) {
    this.currentLocale = currentLoc;
    bundle = ResourceBundle.getBundle("UiRichCrossSection", currentLocale);

    this.setTitle(bundle.getString("INSANEDiscreteCrossSectionTitle") + InsaneProperties.getVersion());

    menuDiscreteCrossSection.setText(bundle.getString("menuDiscreteCrossSection"));

    // Menu View
    menuView.setText(bundle.getString("uiMenuView"));
    itemDisplay.setText(bundle.getString("uiItemDisplay"));

    menuZoom.setText(bundle.getString("uiMenuZoom"));
    itemWindow.setText(bundle.getString("uiItemWindow"));
    itemZoomIn.setText(bundle.getString("uiItemZoomIn"));
    itemZoomOut.setText(bundle.getString("uiItemZoomOut"));
    itemExtents.setText(bundle.getString("uiItemZoomExtends"));
    itemAll.setText(bundle.getString("uiItemZoomAll"));
    itemLastZoom.setText(bundle.getString("uiItemLastZoom"));
    itemRedraw.setText(bundle.getString("uiItemRedraw"));

    showMaterialPointsCoordsM.setText(bundle.getString("toolTipShowMatPointsCoords"));
    showMaterialPointsLabelM.setText(bundle.getString("toolTipShowMatPointsLabel"));

    itemMoveDialog.setText(bundle.getString("uiItemMove"));
    itemViewGlobalAxis.setText(bundle.getString("uiItemGlobalAxis"));
    itemViewLocalAxis.setText(bundle.getString("uiItemLocalAxis"));

    // Menu Settings
    menuSettings.setText(bundle.getString("uiMenuSettings"));
    itemLimitsSettings.setText(bundle.getString("uiItemLimitsSettings"));

    // File tool bar
    fileToolBar.setName(bundle.getString("uiMenuFile"));
    open.setToolTipText(bundle.getString("uiItemOpen"));
    save.setToolTipText(bundle.getString("uiItemSave"));
    saveAs.setToolTipText(bundle.getString("uiItemSaveAs"));

    // Select Tool Bar
    selectToolBar.setName(bundle.getString("selectToolBarName"));
    selectButton.setToolTipText(bundle.getString("toolTipSelect"));
    clearSelectionButton.setToolTipText(bundle.getString("toolTipClearSelection"));

    // Show toolbar
    showToolBar.setName(bundle.getString("showToolBarName"));
    showMaterialPointsCoordsButton.setToolTipText(bundle.getString("toolTipShowMatPointsCoords"));
    showMaterialPointsLabelButton.setToolTipText(bundle.getString("toolTipShowMaterialPointsLabel"));
    showMaterialInformationCommand.setToolTipText(bundle.getString("toolTipShowMaterialInfo"));

    // Zoom Tool Bar
    redraw.setToolTipText(bundle.getString("toolTipRedraw"));
    zoom.setToolTipText(bundle.getString("toolTipZoomWindow"));
    zoomIn.setToolTipText(bundle.getString("toolTipZoomIn"));
    zoomOut.setToolTipText(bundle.getString("toolTipZoomOut"));
    zoomAll.setToolTipText(bundle.getString("toolTipZoomAll"));
    fit.setToolTipText(bundle.getString("toolTipFit"));
    zoomPrevious.setToolTipText(bundle.getString("toolTipZoomPrevious"));

    // Setting tool bar
    scaleButton.setToolTipText(bundle.getString("toolTipScale"));
    spinButton.setToolTipText(bundle.getString("toolTipSpin"));
    rotationButton.setToolTipText(bundle.getString("toolTipRotate"));
    moveButton.setToolTipText(bundle.getString("toolTipMove"));

  }

  /**
   * Sets the Status Bar message.
   * 
   * @param str The text to be shown
   */
  public void setMessage(String str) {
    // this.messageField.setText(str);
  }

  /**
   * Sets the Status Bar coord text.
   * 
   * @param x The first "X" coordinate.
   * @param y The second "Y" coordinate.
   */
  public void setCoord(String x, String y) {
    InsaneInterface owner = ((InsaneInterface) this.getOwner());
    owner.setCoord("", "", "");
  }

  /** Sets the StateButtons of this Interface. */
  public void setStateButtons() {
    InsaneInterface frame = (InsaneInterface) this.getOwner();
    frame.getStatusBar().enableStateButtons();
    frame.getStatusBar().setStateButtons();

    frame.getStatusBar().getGridButton().setEnabled(true);
    frame.getStatusBar().getGridButton().setSelected(false);

    frame.getStatusBar().getSnapButton().setEnabled(false);
    frame.getStatusBar().getSnapButton().setSelected(false);

    frame.getStatusBar().getKeyboardButton().setEnabled(false);
    frame.getStatusBar().getKeyboardButton().setSelected(false);
  }

  /**
   * This method sets the buttons dimensions.
   * 
   * @param btn the button
   */
  private void setDimensionButtons(CmdButton btn) {
    Dimension dim = new Dimension(30, 30);
    btn.setSize(dim);
    btn.setPreferredSize(dim);
    btn.setMinimumSize(dim);
    btn.setMaximumSize(dim);
  }

  @Override
  public HalfEdgeDataStructure getModel() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void internalFrameOpened(InternalFrameEvent e) {
    // TODO Auto-generated method stub

  }

  @Override
  public void internalFrameClosing(InternalFrameEvent e) {
    // TODO Auto-generated method stub

  }

  @Override
  public void internalFrameClosed(InternalFrameEvent e) {
    // TODO Auto-generated method stub

  }

  @Override
  public void internalFrameIconified(InternalFrameEvent e) {
    // TODO Auto-generated method stub

  }

  @Override
  public void internalFrameDeiconified(InternalFrameEvent e) {
    // TODO Auto-generated method stub

  }

  @Override
  public void internalFrameActivated(InternalFrameEvent e) {
    // TODO Auto-generated method stub

  }

  @Override
  public void internalFrameDeactivated(InternalFrameEvent e) {
    // TODO Auto-generated method stub

  }

}