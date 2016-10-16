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
package br.ufmg.dees.insane.ui.rich.postp;

import br.ufmg.dees.insane.commons.CmdButton;
import br.ufmg.dees.insane.commons.CmdCheckBoxMenu;
import br.ufmg.dees.insane.commons.CmdMenu;
import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.InsaneProperties;
import br.ufmg.dees.insane.commons.command.CascadeViewCommand;
import br.ufmg.dees.insane.commons.command.CloseCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.CommandHolder;
import br.ufmg.dees.insane.commons.command.DrawingAreaSettingsCommand;
import br.ufmg.dees.insane.commons.command.LastZoomCommand;
import br.ufmg.dees.insane.commons.command.LimitsDialogCommand;
import br.ufmg.dees.insane.commons.command.SelectAllCommand;
import br.ufmg.dees.insane.commons.command.SelectAllEdgesCommand;
import br.ufmg.dees.insane.commons.command.SelectAllFacesCommand;
import br.ufmg.dees.insane.commons.command.SelectAllVerticesCommand;
import br.ufmg.dees.insane.commons.command.SelectByNameCommand;
import br.ufmg.dees.insane.commons.command.SelectCommand;
import br.ufmg.dees.insane.commons.command.SelectLineCommand;
import br.ufmg.dees.insane.commons.command.SelectMouseCommand;
import br.ufmg.dees.insane.commons.command.SelectWindowCommand;
import br.ufmg.dees.insane.commons.command.SetMoveMouseCommand;
import br.ufmg.dees.insane.commons.command.SetPerspectiveCommand;
import br.ufmg.dees.insane.commons.command.SetPerspectiveSECommand;
import br.ufmg.dees.insane.commons.command.SetPerspectiveSWCommand;
import br.ufmg.dees.insane.commons.command.SetPlanXYCommand;
import br.ufmg.dees.insane.commons.command.SetPlanXZCommand;
import br.ufmg.dees.insane.commons.command.SetPlanYZCommand;
import br.ufmg.dees.insane.commons.command.SetRotationMouseCommand;
import br.ufmg.dees.insane.commons.command.SetRotationXCommand;
import br.ufmg.dees.insane.commons.command.SetRotationYCommand;
import br.ufmg.dees.insane.commons.command.SetRotationZCommand;
import br.ufmg.dees.insane.commons.command.TileViewCommand;
import br.ufmg.dees.insane.commons.command.ZoomAllCommand;
import br.ufmg.dees.insane.commons.command.ZoomCommand;
import br.ufmg.dees.insane.commons.command.ZoomExtentsCommand;
import br.ufmg.dees.insane.commons.command.ZoomInCommand;
import br.ufmg.dees.insane.commons.command.ZoomOutCommand;
import br.ufmg.dees.insane.commons.command.ZoomWheelCommand;
import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.postp.PostpModel;
import br.ufmg.dees.insane.ui.rich.postp.controller.PostpController;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpView;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;
import br.ufmg.dees.insane.ui.rich.postp.view.command.AnimationStartStepCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.AnimationStopStepCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.BackgroundCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.DiagramSelectionCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.DiscontinuosElementsContourSelectionCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.DisplayCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.EdgesSettingsCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.EigenvaluesNodalsCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.ElementsSelectionCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.FaceSettingsCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.GaussSelectionCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.GeneralSettingsCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.GraphicCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.HideSelectionCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.InfluenceLineSelectionCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.InformationCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.ListDataCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.MeshStateOnCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.MeshStateScaleCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.ModelSelectionCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.MoveCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.NodalContourSelectionCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.NodesSelectionCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.OpenCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.PopUpCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.SaveFileAsCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.SaveFileCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.ScaleColorsSettingsCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.SelectClearCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.SetSelectCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.SetStepCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.ShowAllCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.ShowDefaultCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.ShowDegenerationsCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.ShowElementLoadsCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.ShowElementsCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.ShowElementsLabelsCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.ShowMeshCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.ShowNodalLoadsCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.ShowNodesCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.ShowNodesCoordsCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.ShowNodesLabelsCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.ShowRestoreSelectionCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.ShowRestraintsCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.ShowSelectionCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.StepBackwardCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.StepForwardCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.VerticesSettingsCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.ViewGlobalAxisCommand;
import br.ufmg.dees.insane.ui.rich.postp.view.command.ViewLocalAxisCommand;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.geom.Rectangle2D;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Observable;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.ToolTipManager;
import javax.swing.WindowConstants;
import javax.swing.event.InternalFrameEvent;
import javax.swing.event.InternalFrameListener;

/**
 * @author Samuel Penna, Roque Pitangueira
 * @since 29/10/2008
 */
public class GeneralInternalInterfacePostp extends InternalInterfacePostp
    implements InternalFrameListener {

  private static final long serialVersionUID = 1L;

  private Locale currentLocale;
  private InsaneProperties properties = new InsaneProperties();
  private IView view = new PostpView(this);
  private JPanel drawArea = new JPanel();
  private ArrayList<HalfEdgeDataStructure> halfEdgeModelList;
  private PostpModel postpModel;
  private HalfEdgeDataStructure model;
  private GeneralInternalInterfacePostp intFrame = this;
  private NumberFormat numberFormat;

  // Commands

  // Report command
  // private final Command cmdReport = new GenerateReportCommand(this);

  // Results commands
  private final Command meshStateOnCommand = new MeshStateOnCommand(this);
  private final Command meshStateScaleCommand = new MeshStateScaleCommand(this);
  private final Command nodalPlotContoursCmd = new NodalContourSelectionCommand(this);
  private final Command eigevaluesNodalsCmd = new EigenvaluesNodalsCommand(this);
  private final Command diagramCmd = new DiagramSelectionCommand(this);
  private final Command influenceLineCmd = new InfluenceLineSelectionCommand(this);
  private final Command discontinuosElementsPlotContoursCmd = new DiscontinuosElementsContourSelectionCommand(
      this);
  private final Command graphicCmd = new GraphicCommand(this);

  // File commands
  private final Command openCmd = new OpenCommand(this);
  private final Command saveFileCmd = new SaveFileCommand(this);
  private final Command saveFileAsCmd = new SaveFileAsCommand(this);
  private final Command closeCmd = new CloseCommand(this);

  private final Command listDataCmd = new ListDataCommand(this);
  private final Command informationCmd = new InformationCommand(this);

  private final Command genSettingsCmd = new GeneralSettingsCommand(this);
  private final Command limitsSettingsCmd = new DrawingAreaSettingsCommand(this);
  private final Command scaleColorsSettingsCmd = new ScaleColorsSettingsCommand(this);
  private final Command faceSettingsCmd = new FaceSettingsCommand(this);
  private final Command edgeSettingsCmd = new EdgesSettingsCommand(this);
  private final Command verticesSettingsCmd = new VerticesSettingsCommand(this);

  private final Command tileViewCmd = new TileViewCommand(this);
  private final Command cascadeViewCmd = new CascadeViewCommand(this);

  private final Command modelSelectionCmd = new ModelSelectionCommand(this);
  private final Command displayCmd = new DisplayCommand(this);
  private final Command backgroundCmd = new BackgroundCommand(this);
  private final Command moveCmd = new MoveCommand(this);
  private final Command viewGlobalAxisCmd = new ViewGlobalAxisCommand(this);
  private final Command viewLocalAxisCmd = new ViewLocalAxisCommand(this);
  // private final Command setScaleMouseCmd = new SetScaleMouseCommand(this);
  private final Command setRotationMouseCmd = new SetRotationMouseCommand(this);
  // private final Command setSpinMouseCmd = new SetSpinMouseCommand(this);
  private final Command setMoveMouseCmd = new SetMoveMouseCommand(this);

  // Selection commands
  private final Command selectCmd = new SetSelectCommand();
  private final Command elementsSelectionCmd = new ElementsSelectionCommand();
  private final Command nodesSelectionCmd = new NodesSelectionCommand();
  private final Command gaussSelectionCmd = new GaussSelectionCommand();
  private final Command clearSelectionCmd = new SelectClearCommand();

  // Show commands
  private final Command showNodesCmd = new ShowNodesCommand();
  private final Command showElementsCmd = new ShowElementsCommand();
  private final Command showDegenerationsCmd = new ShowDegenerationsCommand();
  private final Command showMeshCmd = new ShowMeshCommand();
  private final Command showRestraintsCmd = new ShowRestraintsCommand();
  private final Command showNodalLoadsCmd = new ShowNodalLoadsCommand();
  private final Command showElementLoadsCmd = new ShowElementLoadsCommand();
  private final Command showNodesLabelsCmd = new ShowNodesLabelsCommand();
  private final Command showNodesCoordsCmd = new ShowNodesCoordsCommand();
  private final Command showElementsLabelsCmd = new ShowElementsLabelsCommand();
  private final Command showAllCmd = new ShowAllCommand();
  private final Command showDefaultCmd = new ShowDefaultCommand();
  private final Command showSelectionCmd = new ShowSelectionCommand();
  private final Command showRestoreSelectionCmd = new ShowRestoreSelectionCommand();
  private final Command hideSelectionCmd = new HideSelectionCommand();

  // Select Commands
  private Command cmdSelectObj = new SelectMouseCommand(this);
  private Command cmdSelectByLine = new SelectLineCommand(this);
  private Command cmdSelectByWindow = new SelectWindowCommand(this);
  private Command cmdSelectByName = new SelectByNameCommand(this, false);
  private Command cmdSelectAllFaces = new SelectAllFacesCommand(this);
  private Command cmdSelectAllEdges = new SelectAllEdgesCommand(this);
  private Command cmdSelectAllVertex = new SelectAllVerticesCommand(this);
  private Command cmdSelectAll = new SelectAllCommand(this);
  private Command cmdSelectClear = new SelectClearCommand(this);

  // Command Zoom
  // private Command redrawCmd = new RedrawCommandJOGL(this);
  private Command zoomCmd = new ZoomCommand(this);
  private Command zoomInCmd = new ZoomInCommand(this);
  private Command zoomOutCmd = new ZoomOutCommand(this);
  private Command fitCmd = new ZoomExtentsCommand(this);
  private final Command zoomAllCmd = new ZoomAllCommand(this);
  private final Command lastZoomCmd = new LastZoomCommand(this);
  private final Command redrawCmd = new LimitsDialogCommand();

  private final Command setPlanXYCmd = new SetPlanXYCommand();
  private final Command setPlanXZCmd = new SetPlanXZCommand();
  private final Command setPlanYZCmd = new SetPlanYZCommand();
  private final Command setPerspectiveSECmd = new SetPerspectiveSECommand();
  private final Command setPerspectiveSWCmd = new SetPerspectiveSWCommand();
  private final Command setPerspectiveCmd = new SetPerspectiveCommand();
  private final Command setRotationXCmd = new SetRotationXCommand();
  private final Command setRotationYCmd = new SetRotationYCommand();
  private final Command setRotationZCmd = new SetRotationZCommand();

  private final Command forwardStepCmd = new StepForwardCommand();
  private final Command backwardStepCmd = new StepBackwardCommand();
  private final Command setStepCmd = new SetStepCommand();
  private final Command startAnimationStepCmd = new AnimationStartStepCommand();
  private final Command stopAnimationStepCmd = new AnimationStopStepCommand();

  /********************************************************************************/
  // Menu Report
  // private static JMenu menuRealReport = new JMenu("Report");
  // private static CmdMenu itemReport = new CmdMenu();
  /********************************************************************************/

  // Menu Select
  private static JMenu menuSelect = new JMenu("Select");
  private static CmdMenu itemSelect = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Selection.gif")));
  private static CmdMenu itemSelectByLine = new CmdMenu();
  private static CmdMenu itemSelectByWindow = new CmdMenu(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionWindow.gif")));
  private static CmdMenu itemSelectByName = new CmdMenu(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectAllText16.gif")));
  private static CmdMenu itemSelAllFaces = new CmdMenu(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionAllF16.gif")));
  private static CmdMenu itemSelAllEdges = new CmdMenu(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionAllE16.gif")));
  private static CmdMenu itemSelAllVertex = new CmdMenu(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionAllV16.gif")));
  private static CmdMenu itemSelectAll = new CmdMenu();
  private static CmdMenu itemDeSelectAll = new CmdMenu(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionClear16.gif")));

  // Menu View
  private static JMenu menuView = new JMenu("View");
  private static CmdMenu itemModelsSelection = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MDSelection.gif")));
  private static CmdMenu itemDisplay = new CmdMenu("Display");
  private static CmdCheckBoxMenu itemBackgroundDefault = new CmdCheckBoxMenu("Background 1");
  private static CmdCheckBoxMenu itemBackground = new CmdCheckBoxMenu("Background 2");
  private static JMenu menuZoom = new JMenu("Zoom");
  private static CmdMenu itemWindow = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Zoom16.gif")));
  private static CmdMenu itemZoomIn = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomIn16.gif")));
  private static CmdMenu itemZoomOut = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomOut16.gif")));
  private static CmdMenu itemExtents = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomExtents16.gif")));
  private static CmdMenu itemAll = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomAll16.gif")));
  private static CmdMenu itemLastZoom = new CmdMenu(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomPrevious16.gif")));
  private static CmdMenu itemRedraw = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redraw16.gif")));
  private static CmdMenu itemMoveDialog = new CmdMenu("Move");
  private static CmdMenu itemShowSelection = new CmdMenu("Show only the selected");
  private static CmdMenu itemHideSelection = new CmdMenu("Hide the selected");
  private static CmdMenu itemShowAll = new CmdMenu("Show all");
  private static CmdMenu itemProjectionXY = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-XY.gif")));
  private static CmdMenu itemProjectionYZ = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-YZ.gif")));
  private static CmdMenu itemProjectionXZ = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-XZ.gif")));
  private static CmdMenu itemPerpectiveSE = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Iso-SE.gif")));
  private static CmdMenu itemPerpectiveSW = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Iso-SW.gif")));
  private static CmdMenu itemPerpective = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Perspective.gif")));
  private static CmdMenu itemRotationX = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateX.gif")));
  private static CmdMenu itemRotationY = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateY.gif")));
  private static CmdMenu itemRotationZ = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateZ.gif")));
  private static CmdCheckBoxMenu itemViewGlobalAxis = new CmdCheckBoxMenu("View Global Axis");
  private static CmdCheckBoxMenu itemViewLocalAxis = new CmdCheckBoxMenu("View Local Axis");

  // Menu Settings
  private static JMenu menuSettings = new JMenu("Settings");
  private static CmdMenu itemGenSettings = new CmdMenu("General Settings");
  private static CmdMenu itemLimitsSettings = new CmdMenu("Limits Settings");
  private static CmdMenu itemScaleColorsSettings = new CmdMenu("Scale Colors Settings");
  private static CmdMenu itemFaceSettings = new CmdMenu("Face Settings");
  private static CmdMenu itemEdgesSettings = new CmdMenu("Edge Settings");
  private static CmdMenu itemVertexSettings = new CmdMenu("Vertex Settings");

  // Menu View Results
  private static JMenu menuResults = new JMenu("Results");
  private static CmdMenu itemNodalPlotContours = new CmdMenu("Nodal Contours");
  private static CmdMenu itemNodalEigenvalues = new CmdMenu("Compose Eigenvalues Results");
  // private static CmdMenu itemNodalVector = new CmdMenu("Compose Vectors
  // Results");
  // private static CmdMenu itemElementsPlotContours = new CmdMenu("Smootheness
  // Contours");
  // private static CmdMenu itemElementEigenvalues = new CmdMenu("Compose
  // Eigenvalues");
  // private static CmdMenu itemElementVector = new CmdMenu("Compose Vectors
  // Results");
  private static CmdMenu itemDiscontinuousElementsPlotContours = new CmdMenu(
      "Discontinuos Contours");
  private static CmdMenu itemGraph = new CmdMenu("Graphic");
  private static CmdMenu itemMeshState = new CmdMenu("Mesh State");
  private static CmdMenu itemInformation = new CmdMenu("Information");

  // Menu Report
  private static JMenu menuReport = new JMenu("Report");
  // private static CmdMenu itemJPEG = new CmdMenu("JPEG Image", new
  // ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Export16.gif")));
  // private static CmdMenu itemPNG = new CmdMenu("PNG Image", new
  // ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Export16.gif")));
  // private static CmdMenu itemPS = new CmdMenu("PostScript", new
  // ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Export16.gif")));
  private static CmdMenu itemXML = new CmdMenu("XML File",
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Export16.gif")));
  private static CmdMenu itemListData = new CmdMenu("List Data");

  // Menu Window
  private static JMenu menuWindow = new JMenu();
  private static CmdMenu itemCascade = new CmdMenu();
  private static CmdMenu itemTile = new CmdMenu();

  // ToolBar Select
  private static JToolBar selectToolBar = new JToolBar();
  private static CmdButton selectButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Selection.gif")));
  private static CmdButton nodeSelectButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionV16.gif")));
  private static CmdButton elementSelectButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionF16.gif")));
  private static CmdButton degenerationSelectButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/GaussPoint.gif")));
  private static CmdButton clearSelectionButton = new CmdButton(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionClear16.gif")));

  // ToolBar Show
  private static JToolBar showToolBar = new JToolBar();
  private static CmdButton showNodesButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowNodes.gif")));
  private static CmdButton showElementsButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowElement.gif")));
  private static CmdButton showDegenerationsButton = new CmdButton(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowGaussPoint.gif")));
  private static CmdButton showMeshButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowMesh.gif")));
  private static CmdButton showRestraintsButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowRestraint.gif")));
  private static CmdButton showNodalLoadsButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowNodalLoad.gif")));
  private static CmdButton showElementLoadsButton = new CmdButton(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowElementLoad.gif")));
  private static CmdButton showNodesLabelButton = new CmdButton(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowNodesLabel.gif")));
  private static CmdButton showNodesCoordsButton = new CmdButton(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowNodesCoord.gif")));
  private static CmdButton showElementsLabelsButton = new CmdButton(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowElementLabel.gif")));
  private static CmdButton showAllButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowAll.gif")));
  private static CmdButton showDefaultButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowDefault.gif")));
  private static CmdButton showSelectionButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowSelection.gif")));
  private static CmdButton showRestoreSelectionButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectAll.gif")));
  private static CmdButton hideSelectionButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/HideSelection.gif")));
  private static CmdButton distortButton = new CmdButton("Ds");

  // Tool bar zoom
  private static JToolBar zoomToolBar = new JToolBar();
  private static CmdButton fit = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomExtents16.gif")));
  private static CmdButton zoom = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Zoom16.gif")));
  private static CmdButton zoomIn = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomIn16.gif")));
  private static CmdButton zoomOut = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomOut16.gif")));
  private static CmdButton zoomAll = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomAll16.gif")));
  private static CmdButton zoomPrevious = new CmdButton(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomPrevious16.gif")));
  private static CmdButton redraw = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redraw16.gif")));

  // Tool bar plan
  private static JToolBar viewToolBar = new JToolBar();
  private static CmdButton xyPlanButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-XY.gif")));
  private static CmdButton xzPlanButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-XZ.gif")));
  private static CmdButton yzPlanButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-YZ.gif")));
  private static CmdButton isoSEButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Iso-SE.gif")));
  private static CmdButton isoSWButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Iso-SW.gif")));
  private static CmdButton perspectiveButton = new CmdButton(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PerspectivePlate.gif")));
  private static CmdButton xRotationButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateX.gif")));
  private static CmdButton yRotationButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateY.gif")));
  private static CmdButton zRotationButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateZ.gif")));
  private static DecimalField setAngleStepField = new DecimalField();
  private static DecimalField setMoveStepField = new DecimalField();

  private static JToolBar stepModeToolBar = new JToolBar();
  private static CmdButton nextStepButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ArrowRight.gif")));
  private static JTextField currentStepField = new JTextField();
  private static CmdButton previousStepButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ArrowLeft.gif")));
  private static CmdButton goToStepButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/GoToStep.gif")));
  private static JComboBox<String> setStepField = new JComboBox<String>();
  private static CmdButton startButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Play.gif")));
  private static CmdButton stopButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Stop.gif")));

  private static JToolBar resultsToolBar = new JToolBar();
  private static CmdButton nodalResultsButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/StressRes.gif")));
  // private static CmdButton nodalVectorButton = new CmdButton(new
  // ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Vector.gif")));
  // private static CmdButton nodalTensorButton = new CmdButton(new
  // ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Tensor.gif")));
  // private static CmdButton elementsResultsButton = new CmdButton(new
  // ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/StressElementRes.gif")));
  // private static CmdButton elementsVectorButton = new CmdButton(new
  // ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/VectorElement.gif")));
  // private static CmdButton elementsTensorButton = new CmdButton(new
  // ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/TensorElement.gif")));
  private static CmdButton elementsDiscontinuousResultsButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/StressDicon.gif")));
  private static CmdButton diagramResultsButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Form.gif")));
  private static CmdButton influenceLineResultsButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Form.gif")));
  private static CmdButton meshStateButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MeshState.gif")));
  private static CmdButton meshStateScaleButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Scale16.gif")));
  private static CmdButton graphButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/graph.gif")));
  private static CmdButton infoButton = new CmdButton(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ListInformation.gif")));

  private static JToolBar mouseToolBar = new JToolBar();
  private static CmdButton moveButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PanOpenIcon.gif")));
  private static CmdButton scaleButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ScaleIcon.gif")));
  private static CmdButton spinButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SpinIcon.gif")));
  private static CmdButton rotationButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateIcon.gif")));

  private static JToolBar fileToolBar = new JToolBar();
  private static CmdButton open = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Open16.gif")));
  private static CmdButton save = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Save16.gif")));
  private static CmdButton saveAs = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SaveAs16.gif")));
  private static CmdButton modelSelectionButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MDSelection.gif")));

  private static JToolBar settingsToolBar = new JToolBar();
  private static CmdButton genSettingsBtn = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/GenSettings.gif")));
  private static CmdButton faceSettingsBtn = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/FaceSettings.gif")));
  private static CmdButton edgesSettingsBtn = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/EdgesSettings.gif")));
  private static CmdButton vertexSettingsBtn = new CmdButton(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/VertexSettings.gif")));
  private static CmdButton scaleColorsSettingsBtn = new CmdButton(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ScaleColorsSettings.gif")));
  private static CmdButton limitsSettingsBtn = new CmdButton(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LimitsSettings.gif")));

  private static JLabel angle = new JLabel("Angle:");
  private String[] stepLabels;

  /**
   * The Constructor.
   */
  public GeneralInternalInterfacePostp() {
    try {
      init();
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  /**
   * It's called by the constructor. <br>
   * Sets Panels, components and provides a window listener.
   * 
   * @throws Exception exception.
   */
  private void init() throws Exception {
    setUpFormat();
    this.setFonts();
    this.setTitle("INSANE Cross Section " + InsaneProperties.getVersion());
    this.setMaximizable(true);
    this.setClosable(true);
    this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    this.getContentPane().setLayout(new BorderLayout());

    this.drawArea.setLayout(new GridLayout());
    this.drawArea.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    this.drawArea.add(((IView) this.view).getDrawingArea(), BorderLayout.CENTER);
    this.getContentPane().add(drawArea, BorderLayout.CENTER);
    this.addInternalFrameListener(this);
    this.setInitialInterface();
    setDefault();
  }

  /**
   * The method sets the Model.
   * 
   * @param model The Model to be set.
   */
  public void setModel(HalfEdgeDataStructure model) {
    // this.stepPostp = stepPostp;
    // parser = new ParserHalfEdge(stepPostp);
    // this.halfEdgeModelList = parser.getHalfEdgeList();
    // if (this.halfEdgeModelList != null) {
    // ((PostpJOGLController) ((PostpJOGLView)
    // this.view).getControllerJOGL()).setModel(this.halfEdgeModelList);
    // }
    this.halfEdgeModelList = new ArrayList<HalfEdgeDataStructure>();
    this.halfEdgeModelList.add(model);
    this.model = model;
    ((PostpController) ((PostpView) this.view).getController()).setModel(model);
    ((PostpController) ((PostpView) this.view).getController()).setIntFrame(this);
    ((PostpController) ((PostpView) this.view).getController()).setView(((PostpView) this.view));
    ((PostpController) ((PostpView) this.view).getController()).init();
    setDefault();

    ((PostpView) this.view).getDrawingArea().setRightClickedCommand(new PopUpCommand(this));
    ((PostpView) this.view).getDrawingArea().setClickedCommand(new SelectCommand(this));
    ((PostpView) this.view).getDrawingArea().setWheelCommand(new ZoomWheelCommand(this));
    // ((PostpJOGLView)this.view).getDrawingAreaJOGL().setMouseWheelDraggedCmd(new
    // SetWheelMoveMouseCommand(this));

    // ((PostpJOGLView)
    // this.view).getDrawingAreaJOGL().setPrecision(((PostpJOGLViewState)
    // ((PostpJOGLView) this.view).getViewStateJOGL()).getPrecision());

    // this.view).getControllerJOGL().getBarycenter().getCoords());
    ((PostpView) this.view).getDrawingArea().setSnapOn(false);
    ((PostpView) this.view).getDrawingArea()
        .setGridColor(((PostpView) this.view).getViewState().getGridColor());
    ((PostpView) this.view).getDrawingArea().setGridOn(false);
    // ((PostpJOGLView)
    // this.view).getDrawingAreaJOGL().setGridIncs(((PostpJOGLView)
    // this.view).getViewStateJOGL().getGridXInc(), ((PostpJOGLView)
    // this.view).getViewState().getGridYInc());
    ((PostpView) this.view).getDrawingArea()
        .setBackground(((PostpView) this.view).getViewState().getBgcolor());
    ((PostpView) this.view).getController().compose();
    this.stepLabels = getStepLabels();

    ((IView) this.view).getController().init();
    Rectangle2D.Double limits = ((IView) this.view).getController().findMinMax();
    double w = Math.abs(limits.width - limits.x);
    double h = Math.abs(limits.height - limits.y);
    double d = 0.0;
    if (w >= h) {
      d = w;
    } else {
      d = h;
    }

    ((IView) this.view).getViewState().getGeneralVisualizable().setDrawUnit(d / 100.0);
    ((IView) this.view).getViewState().setLimits(1.0 * w, 1.0 * h, 10 * d);
    ((IView) this.view).getDrawingArea().setLimits(1.0 * w, 1.0 * h, 10 * d);

    ((IView) intFrame.getView()).getController().computeBarycenter();
    ((IView) intFrame.getView()).getViewState()
        .setBasePoint(((IView) intFrame.getView()).getController().getBarycenter());
    ((PostpView) this.view).getController().fit();
    ((PostpView) this.view).getController().compose();
    ((PostpView) this.view).getDrawingArea().display();

    this.stepLabels = getStepsLabels();
  }

  /**
   * The method sets the default visualizable.
   */
  public void setDefault() {
    ((PostpViewState) ((PostpView) this.view).getViewState()).getMeshVisualizable().setIsOn(false);
    ((PostpViewState) ((PostpView) this.view).getViewState()).getMeshVisualizable()
        .setMeshOnOff(true);
    ((PostpViewState) ((PostpView) this.view).getViewState()).getMeshVisualizable()
        .setMeshStateOnOff(false);

    ((PostpViewState) ((PostpView) this.view).getViewState()).getFaceVisualizable().setIsOn(true);
    ((PostpViewState) ((PostpView) this.view).getViewState()).getFaceStateVisualizable()
        .setIsOn(false);

    ((PostpViewState) ((PostpView) this.view).getViewState()).getEdgeVisualizable().setIsOn(true);
    ((PostpViewState) ((PostpView) this.view).getViewState()).getEdgeStateVisualizable()
        .setIsOn(false);

    ((PostpViewState) ((PostpView) this.view).getViewState()).getVertexVisualizable().setIsOn(true);
    ((PostpViewState) ((PostpView) this.view).getViewState()).getVertexStateVisualizable()
        .setIsOn(false);

    ((PostpViewState) ((PostpView) this.view).getViewState()).getRestraintsVisualizable()
        .setIsOn(true);
    ((PostpViewState) ((PostpView) this.view).getViewState()).getRestraintsStateVisualizable()
        .setIsOn(false);

    ((PostpViewState) ((PostpView) this.view).getViewState()).getNodalLoadVisualizable()
        .setIsOn(true);
    ((PostpViewState) ((PostpView) this.view).getViewState()).getNodalLoadVisualizable()
        .setStateOn(false);

    ((PostpViewState) ((PostpView) this.view).getViewState()).getElementLoadVisualizable()
        .setIsOn(false);

    ((PostpViewState) ((PostpView) this.view).getViewState()).getDegenerationVisualizable()
        .setIsOn(false);

    ((PostpViewState) ((PostpView) this.view).getViewState()).getDiagramViewState().setIsOn(false);
    ((PostpViewState) ((PostpView) this.view).getViewState()).getDiagramViewState()
        .setDiagramOnOff(false);

    ((PostpViewState) ((PostpView) this.view).getViewState()).getInfluenceLineViewState()
        .setIsOn(false);
    ((PostpViewState) ((PostpView) this.view).getViewState()).getInfluenceLineViewState()
        .setDiagramOnOff(false);

    ((PostpViewState) ((PostpView) this.view).getViewState()).getNodalsPlotContoursViewState()
        .setIsOn(false);
    ((PostpViewState) ((PostpView) this.view).getViewState()).getNodalsPlotContoursViewState()
        .setContourMeshStateOnOff(false);

    ((PostpViewState) ((PostpView) this.view).getViewState()).getElementsPlotContoursViewState()
        .setIsOn(false);
    ((PostpViewState) ((PostpView) this.view).getViewState()).getElementsPlotContoursViewState()
        .setContourMeshStateOnOff(false);

    ((PostpViewState) ((PostpView) this.view).getViewState()).getScaleColorsViewState()
        .setIsOn(false);

    ((PostpViewState) ((PostpView) this.view).getViewState()).getMaterialsVisualizable()
        .setIsOn(false);

    ((PostpViewState) ((PostpView) this.view).getViewState()).getNodalLoadVisualizable()
        .setIsOn(true);
  }

  /**
   * @param model step.
   */
  public synchronized void setStep(HalfEdgeDataStructure model) {
    // this.stepPostp = stepPostp;
    // parser = new ParserHalfEdge(this.stepPostp);
    // this.halfEdgeModelList = parser.getHalfEdgeList();
    // if (this.halfEdgeModelList != null) {
    // ((PostpJOGLController) ((PostpJOGLView)
    // this.view).getControllerJOGL()).setModel(this.halfEdgeModelList);
    // }
    this.model = model;
    ((PostpController) ((PostpView) this.view).getController()).setModel(model);

    // ((PostpController) this.view.getController()).setIntFrame(this);
    // ((PostpController) this.view.getController()).setView(this.view);
    // ((PostpJOGLController) ((PostpJOGLView)
    // this.view).getControllerJOGL()).init();
    // (this.view).getDrawingArea().setClickedCommand(new
    // SelectCommand(this));
    // (this.view).getDrawingArea().setRightClickedCommand(new
    // PopUpCommand(this));
    // ((PostpJOGLView) this.view).getDrawingAreaJOGL().setWheelCommand(new
    // ZoomWheelCommand(this));
    // (this.view).getDrawingArea().setMouseWheelDraggedCmd(new
    // SetWheelMoveMouseCommand(this));
    // this.getView().getViewState().setDistort(false);
    // this.getView().getDrawingArea().setDistort(false);
    // ((PostpJOGLController) ((PostpJOGLView)
    // this.view).getControllerJOGL()).compose();
    // ((DrawingAreaJOGL) ((PostpJOGLView)
    // this.view).getDrawingAreaJOGL()).recompose();
  }

  /** {@inheritDoc} */
  public int getModule() {
    return InsaneConstants.MODULE_POSTPROCESSOR;
  }

  /**
   * Returns the properties.
   * 
   * @return The properties.
   */
  public InsaneProperties getProperties() {
    return properties;
  }

  /** Makes the File menu with its components. */
  private void setMenuFile() {
    InsaneInterface owner = (InsaneInterface) this.getOwner();
    owner.getItemSave().setCommand(saveFileCmd);
    owner.getItemSaveAs().setCommand(saveFileAsCmd);
    owner.getItemClose().setCommand(closeCmd);
  }

  /** {@inheritDoc} */
  @Override
  public ArrayList<JMenu> getMenuList() {
    // Setting Menus
    ArrayList<JMenu> menus = new ArrayList<JMenu>();
    setMenuFile();

    // ************************************************************
    // Report Menu
    // menuRealReport.removeAll();
    // menuRealReport.setMnemonic(KeyEvent.VK_R);

    // menuRealReport.add(itemReport);
    // itemReport.setCommand(cmdReport);
    // itemReport.removeListeners();
    // itemReport.addActionListener(this);
    // ************************************************************

    // Setting menu Settings
    menuSettings.removeAll();
    menuSettings.setMnemonic(KeyEvent.VK_S);

    menuSettings.add(itemGenSettings);
    // itemGenSettings.setCommand(genSettingsCmd);
    itemGenSettings.setMnemonic(KeyEvent.VK_G);
    itemGenSettings.removeListeners();
    itemGenSettings.addActionListener(this);

    menuSettings.add(itemLimitsSettings);
    // itemLimitsSettings.setCommand(limitsSettingsCmd);
    itemLimitsSettings.setMnemonic(KeyEvent.VK_S);
    itemLimitsSettings.removeListeners();
    itemLimitsSettings.addActionListener(this);

    menuSettings.add(itemScaleColorsSettings);
    // itemScaleColorsSettings.setCommand(scaleColorsSettingsCmd);
    itemScaleColorsSettings.setMnemonic(KeyEvent.VK_H);
    itemScaleColorsSettings.removeListeners();
    itemScaleColorsSettings.addActionListener(this);

    menuSettings.addSeparator();

    menuSettings.add(itemFaceSettings);
    // itemFaceSettings.setCommand(faceSettingsCmd);
    itemFaceSettings.setMnemonic(KeyEvent.VK_F);
    itemFaceSettings.removeListeners();
    itemFaceSettings.addActionListener(this);

    menuSettings.add(itemEdgesSettings);
    // itemEdgesSettings.setCommand(edgeSettingsCmd);
    itemEdgesSettings.setMnemonic(KeyEvent.VK_G);
    itemEdgesSettings.removeListeners();
    itemEdgesSettings.addActionListener(this);

    menuSettings.add(itemVertexSettings);
    // itemVertexSettings.setCommand(verticesSettingsCmd);
    itemVertexSettings.setMnemonic(KeyEvent.VK_G);
    itemVertexSettings.removeListeners();
    itemVertexSettings.addActionListener(this);

    // Setting menu ViewResults
    menuResults.removeAll();
    menuResults.setMnemonic(KeyEvent.VK_T);

    menuResults.add(itemNodalPlotContours);
    itemNodalPlotContours.setMnemonic(KeyEvent.VK_L);
    itemNodalPlotContours.setCommand(nodalPlotContoursCmd);
    itemNodalPlotContours.removeListeners();
    itemNodalPlotContours.addActionListener(this);

    // menuResults.add(itemNodalVector);
    // // itemNodalVector.setCommand(vectorsResultsNodalsCmd);
    // itemNodalVector.setMnemonic(KeyEvent.VK_I);
    // itemNodalVector.removeListeners();
    // itemNodalVector.addActionListener(this);
    //
    menuResults.add(itemNodalEigenvalues);
    itemNodalEigenvalues.setCommand(eigevaluesNodalsCmd);
    itemNodalEigenvalues.setMnemonic(KeyEvent.VK_I);
    itemNodalEigenvalues.removeListeners();
    itemNodalEigenvalues.addActionListener(this);
    //
    // menuResults.addSeparator();
    //
    // menuResults.add(itemElementsPlotContours);
    // itemElementsPlotContours.setCommand(elementsPlotContoursCmd);
    // itemElementsPlotContours.setMnemonic(KeyEvent.VK_R);
    // itemElementsPlotContours.removeListeners();
    // itemElementsPlotContours.addActionListener(this);

    menuResults.add(itemDiscontinuousElementsPlotContours);
    itemDiscontinuousElementsPlotContours.setCommand(discontinuosElementsPlotContoursCmd);
    itemDiscontinuousElementsPlotContours.setMnemonic(KeyEvent.VK_R);
    itemDiscontinuousElementsPlotContours.removeListeners();
    itemDiscontinuousElementsPlotContours.addActionListener(this);

    // menuResults.add(itemElementEigenvalues);
    // itemElementEigenvalues.setCommand(eigevaluesElementsCmd);
    // itemElementEigenvalues.setMnemonic(KeyEvent.VK_R);
    // itemElementEigenvalues.removeListeners();
    // itemElementEigenvalues.addActionListener(this);
    //
    // menuResults.add(itemElementVector);
    // itemElementVector.setCommand(vectorsResultsElementssCmd);
    // itemElementVector.setMnemonic(KeyEvent.VK_R);
    // itemElementVector.removeListeners();
    // itemElementVector.addActionListener(this);

    menuResults.addSeparator();

    menuResults.add(itemGraph);
    itemGraph.setCommand(graphicCmd);
    itemGraph.setMnemonic(KeyEvent.VK_G);
    itemGraph.removeListeners();
    itemGraph.addActionListener(this);

    menuResults.add(itemMeshState);
    itemMeshState.setCommand(meshStateOnCommand);
    itemMeshState.setMnemonic(KeyEvent.VK_D);
    itemMeshState.removeListeners();
    itemMeshState.addActionListener(this);

    // Setting menu Report
    menuReport.removeAll();
    menuReport.setMnemonic(KeyEvent.VK_R);

    // menuReport.add(itemPNG);
    // itemPNG.setCommand(exportPNGCmd);
    // itemPNG.setMnemonic(KeyEvent.VK_J);
    // itemPNG.removeListeners();
    // itemPNG.addActionListener(this);

    // menuReport.add(itemJPEG);
    // itemJPEG.setCommand(exportJPEGCmd);
    // itemJPEG.setMnemonic(KeyEvent.VK_J);
    // itemJPEG.removeListeners();
    // itemJPEG.addActionListener(this);

    // menuReport.add(itemPS);
    // itemPS.setCommand(exportPSCmd);
    // itemPS.setMnemonic(KeyEvent.VK_P);
    // itemPS.removeListeners();
    // itemPS.addActionListener(this);

    // menuReport.addSeparator();

    // menuReport.add(itemXML);
    // itemXML.setCommand(exportXMLCmd);
    // itemXML.setMnemonic(KeyEvent.VK_X);
    // itemXML.removeListeners();
    // itemXML.addActionListener(this);

    // menuReport.addSeparator();

    menuReport.add(itemListData);
    itemListData.setCommand(listDataCmd);
    itemListData.setMnemonic(KeyEvent.VK_D);
    itemListData.removeListeners();
    itemListData.addActionListener(this);

    menuReport.add(itemInformation);
    itemInformation.setCommand(informationCmd);
    itemInformation.setMnemonic(KeyEvent.VK_D);
    itemInformation.removeListeners();
    itemInformation.addActionListener(this);

    // Menu window

    menuWindow.removeAll();
    menuWindow.setMnemonic(KeyEvent.VK_W);

    menuWindow.add(itemCascade);
    itemCascade.setCommand(cascadeViewCmd);
    itemCascade.removeListeners();
    itemCascade.addActionListener(this);
    itemCascade.setMnemonic(KeyEvent.VK_C);

    menuWindow.add(itemTile);
    itemTile.setCommand(tileViewCmd);
    itemTile.removeListeners();
    itemTile.addActionListener(this);
    itemTile.setMnemonic(KeyEvent.VK_T);

    menus.add(getMenuView());
    menus.add(getMenuSelect());
    // ****************************
    // menus.add(menuRealReport);
    // ****************************
    menus.add(menuSettings);
    menus.add(menuResults);
    menus.add(menuReport);
    menus.add(menuWindow);

    this.setStateButtons();

    return menus;
  }

  /**
   * Auxiliar method.
   * 
   * @return the menu view.
   */
  private JMenu getMenuView() {
    // Setting menu View
    menuView.removeAll();
    menuView.setMnemonic(KeyEvent.VK_M);

    menuView.add(itemModelsSelection);
    // itemModelsSelection.setCommand(modelSelectionCmd);
    itemModelsSelection.setMnemonic(KeyEvent.VK_S);
    itemModelsSelection.removeListeners();
    itemModelsSelection.addActionListener(this);

    menuView.addSeparator();

    menuView.add(itemDisplay);
    itemDisplay.setCommand(displayCmd);
    itemDisplay.setMnemonic(KeyEvent.VK_S);
    itemDisplay.removeListeners();
    itemDisplay.addActionListener(this);

    menuView.add(itemBackgroundDefault);
    itemBackgroundDefault.setCommand(backgroundCmd);
    itemBackgroundDefault.removeListeners();
    itemBackgroundDefault.addActionListener(this);

    menuView.add(itemBackground);
    itemBackground.setCommand(backgroundCmd);
    itemBackground.removeListeners();
    itemBackground.addActionListener(this);

    menuView.addSeparator();

    menuView.add(itemRedraw);
    itemRedraw.setToolTipText("Redraw");
    itemRedraw.setText("Redraw");
    itemRedraw.setCommand(redrawCmd);
    itemRedraw.removeListeners();
    itemRedraw.addActionListener(this);

    menuView.add(itemWindow);
    itemWindow.setToolTipText("Window");
    itemWindow.setText("Window");
    itemWindow.setCommand(zoomCmd);
    itemWindow.removeListeners();
    itemWindow.addActionListener(this);

    menuView.add(itemZoomIn);
    itemZoomIn.setToolTipText("In");
    itemZoomIn.setText("In");
    itemZoomIn.setCommand(zoomInCmd);
    itemZoomIn.removeListeners();
    itemZoomIn.addActionListener(this);

    menuView.add(itemZoomOut);
    itemZoomOut.setToolTipText("Out");
    itemZoomOut.setText("Out");
    itemZoomOut.setCommand(zoomOutCmd);
    itemZoomOut.removeListeners();
    itemZoomOut.addActionListener(this);

    menuView.add(itemAll);
    itemAll.setToolTipText("All");
    itemAll.setText("All");
    itemAll.setCommand(zoomAllCmd);
    itemAll.removeListeners();
    itemAll.addActionListener(this);

    menuView.add(itemExtents);
    itemExtents.setToolTipText("Extends");
    itemExtents.setText("Extends");
    itemExtents.setCommand(fitCmd);
    itemExtents.removeListeners();
    itemExtents.addActionListener(this);

    menuView.add(itemLastZoom);
    itemLastZoom.setToolTipText("Last");
    itemLastZoom.setText("Last");
    itemLastZoom.setCommand(lastZoomCmd);
    itemLastZoom.removeListeners();
    itemLastZoom.addActionListener(this);

    menuView.addSeparator();

    menuView.add(itemShowSelection);
    itemShowSelection.removeListeners();
    itemShowSelection.setCommand(showSelectionCmd);
    itemShowSelection.addActionListener(this);

    menuView.add(itemHideSelection);
    itemHideSelection.removeListeners();
    itemHideSelection.setCommand(hideSelectionCmd);
    itemHideSelection.addActionListener(this);

    menuView.add(itemShowAll);
    itemShowAll.removeListeners();
    itemShowAll.setCommand(showAllCmd);
    itemShowAll.addActionListener(this);

    menuView.addSeparator();

    menuView.add(itemProjectionXY);
    itemProjectionXY.removeListeners();
    itemProjectionXY.setCommand(setPlanXYCmd);
    itemProjectionXY.addActionListener(this);

    menuView.add(itemProjectionYZ);
    itemProjectionYZ.removeListeners();
    itemProjectionYZ.setCommand(setPlanYZCmd);
    itemProjectionYZ.addActionListener(this);

    menuView.add(itemProjectionXZ);
    itemProjectionXZ.removeListeners();
    itemProjectionXZ.setCommand(setPlanXZCmd);
    itemProjectionXZ.addActionListener(this);

    menuView.add(itemPerpectiveSE);
    itemPerpectiveSE.removeListeners();
    itemPerpectiveSE.setCommand(setPerspectiveSECmd);
    itemPerpectiveSE.addActionListener(this);

    menuView.add(itemPerpectiveSW);
    itemPerpectiveSW.removeListeners();
    itemPerpectiveSW.setCommand(setPerspectiveSWCmd);
    itemPerpectiveSW.addActionListener(this);

    menuView.add(itemPerpective);
    itemPerpective.removeListeners();
    itemPerpective.setCommand(setPerspectiveCmd);
    itemPerpective.addActionListener(this);

    menuView.addSeparator();

    menuView.add(itemRotationX);
    itemRotationX.removeListeners();
    itemRotationX.setCommand(setRotationXCmd);
    itemRotationX.addActionListener(this);

    menuView.add(itemRotationY);
    itemRotationY.removeListeners();
    itemRotationY.setCommand(setRotationYCmd);
    itemRotationY.addActionListener(this);

    menuView.add(itemRotationZ);
    itemRotationZ.removeListeners();
    itemRotationZ.setCommand(setRotationZCmd);
    itemRotationZ.addActionListener(this);

    menuView.addSeparator();

    menuView.add(itemMoveDialog);
    itemMoveDialog.setCommand(moveCmd);
    itemMoveDialog.setMnemonic(KeyEvent.VK_M);
    itemMoveDialog.removeListeners();
    itemMoveDialog.addActionListener(this);

    menuView.addSeparator();

    menuView.add(itemViewLocalAxis);
    itemViewLocalAxis.setCommand(viewLocalAxisCmd);
    itemViewLocalAxis.setMnemonic(KeyEvent.VK_M);
    itemViewLocalAxis.removeListeners();
    itemViewLocalAxis.addActionListener(this);

    menuView.add(itemViewGlobalAxis);
    itemViewGlobalAxis.setCommand(viewGlobalAxisCmd);
    itemViewGlobalAxis.setMnemonic(KeyEvent.VK_M);
    itemViewGlobalAxis.removeListeners();
    itemViewGlobalAxis.addActionListener(this);

    return menuView;
  }

  /**
   * Makes the Select menu.
   * 
   * @return menuSelectxt
   */
  private JMenu getMenuSelect() {
    menuSelect.removeAll();
    menuSelect.setMnemonic(KeyEvent.VK_S);

    menuSelect.add(itemSelect);
    itemSelect.removeListeners();
    itemSelect.setCommand(cmdSelectObj);
    itemSelect.addActionListener(this);
    itemSelect.setAccelerator(KeyStroke.getKeyStroke("F2"));

    menuSelect.add(itemSelectByLine);
    itemSelectByLine.removeListeners();
    itemSelectByLine.setCommand(cmdSelectByLine);
    itemSelectByLine.addActionListener(this);
    itemSelectByLine.setAccelerator(KeyStroke.getKeyStroke("F3"));

    menuSelect.add(itemSelectByWindow);
    itemSelectByWindow.removeListeners();
    itemSelectByWindow.setCommand(cmdSelectByWindow);
    itemSelectByWindow.addActionListener(this);
    itemSelectByWindow.setAccelerator(KeyStroke.getKeyStroke("F4"));

    menuSelect.add(itemSelectByName);
    itemSelectByName.removeListeners();
    itemSelectByName.setCommand(cmdSelectByName);
    itemSelectByName.addActionListener(this);

    menuSelect.addSeparator();

    menuSelect.add(itemSelAllVertex);
    itemSelAllVertex.removeListeners();
    itemSelAllVertex.setCommand(cmdSelectAllVertex);
    itemSelAllVertex.addActionListener(this);
    itemSelAllVertex.setAccelerator(KeyStroke.getKeyStroke("F5"));

    menuSelect.add(itemSelAllEdges);
    itemSelAllEdges.removeListeners();
    itemSelAllEdges.setCommand(cmdSelectAllEdges);
    itemSelAllEdges.addActionListener(this);
    itemSelAllEdges.setAccelerator(KeyStroke.getKeyStroke("F6"));

    menuSelect.add(itemSelAllFaces);
    itemSelAllFaces.removeListeners();
    itemSelAllFaces.setCommand(cmdSelectAllFaces);
    itemSelAllFaces.addActionListener(this);
    itemSelAllFaces.setAccelerator(KeyStroke.getKeyStroke("F7"));

    menuSelect.addSeparator();

    menuSelect.add(itemSelectAll);
    itemSelectAll.removeListeners();
    itemSelectAll.setCommand(cmdSelectAll);
    itemSelectAll.addActionListener(this);
    itemSelectAll.setAccelerator(KeyStroke.getKeyStroke("F7"));

    menuSelect.addSeparator();

    menuSelect.add(itemDeSelectAll);
    itemDeSelectAll.removeListeners();
    itemDeSelectAll.setCommand(cmdSelectClear);
    itemDeSelectAll.addActionListener(this);
    itemDeSelectAll.setAccelerator(KeyStroke.getKeyStroke("F8"));

    return menuSelect;
  }

  /** {@inheritDoc} */
  @SuppressWarnings({ "unchecked", "rawtypes" })
  @Override
  public ArrayList<JToolBar> getNorthToolBarList() {
    // Setting tools
    ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();

    // Setting file tool bar
    fileToolBar.removeAll();
    fileToolBar.setFloatable(true);

    fileToolBar.add(open);
    setDimensionButtons(open);
    open.setToolTipText("Open Model");
    open.setCommand(openCmd);
    open.removeListeners();
    open.addActionListener(this);

    fileToolBar.add(save);
    setDimensionButtons(save);
    save.setToolTipText("Save Model");
    save.setCommand(saveFileCmd);
    save.removeListeners();
    save.addActionListener(this);

    fileToolBar.add(saveAs);
    setDimensionButtons(saveAs);
    saveAs.setToolTipText("Save Model As");
    saveAs.setCommand(saveFileAsCmd);
    saveAs.removeListeners();
    saveAs.addActionListener(this);

    fileToolBar.addSeparator();

    fileToolBar.add(modelSelectionButton);
    setDimensionButtons(modelSelectionButton);
    modelSelectionButton.setToolTipText("Model Selection");
    modelSelectionButton.setCommand(modelSelectionCmd);
    modelSelectionButton.removeListeners();
    modelSelectionButton.addActionListener(this);

    // Setting tool bar
    settingsToolBar.removeAll();
    settingsToolBar.setFloatable(true);

    settingsToolBar.add(genSettingsBtn);
    setDimensionButtons(genSettingsBtn);
    genSettingsBtn.setToolTipText("General Settings");
    genSettingsBtn.setCommand(genSettingsCmd);
    genSettingsBtn.removeListeners();
    genSettingsBtn.addActionListener(this);

    settingsToolBar.add(faceSettingsBtn);
    setDimensionButtons(faceSettingsBtn);
    faceSettingsBtn.setToolTipText("Face Settings");
    faceSettingsBtn.setCommand(faceSettingsCmd);
    faceSettingsBtn.removeListeners();
    faceSettingsBtn.addActionListener(this);

    settingsToolBar.add(edgesSettingsBtn);
    setDimensionButtons(edgesSettingsBtn);
    edgesSettingsBtn.setToolTipText("Edges Settings");
    edgesSettingsBtn.setCommand(edgeSettingsCmd);
    edgesSettingsBtn.removeListeners();
    edgesSettingsBtn.addActionListener(this);

    settingsToolBar.add(vertexSettingsBtn);
    setDimensionButtons(vertexSettingsBtn);
    vertexSettingsBtn.setToolTipText("Vertices Settings");
    vertexSettingsBtn.setCommand(verticesSettingsCmd);
    vertexSettingsBtn.removeListeners();
    vertexSettingsBtn.addActionListener(this);

    settingsToolBar.add(scaleColorsSettingsBtn);
    setDimensionButtons(scaleColorsSettingsBtn);
    scaleColorsSettingsBtn.setToolTipText("Bounds Settings");
    scaleColorsSettingsBtn.setCommand(scaleColorsSettingsCmd);
    scaleColorsSettingsBtn.removeListeners();
    scaleColorsSettingsBtn.addActionListener(this);

    settingsToolBar.add(limitsSettingsBtn);
    setDimensionButtons(limitsSettingsBtn);
    limitsSettingsBtn.setToolTipText("Drawing Area Settings");
    limitsSettingsBtn.setCommand(limitsSettingsCmd);
    limitsSettingsBtn.removeListeners();
    limitsSettingsBtn.addActionListener(this);

    // Setting resultsToolBar
    resultsToolBar.removeAll();
    resultsToolBar.setFloatable(true);

    resultsToolBar.add(nodalResultsButton);
    setDimensionButtons(nodalResultsButton);
    nodalResultsButton.setToolTipText("Nodal Results");
    nodalResultsButton.setCommand(nodalPlotContoursCmd);
    nodalResultsButton.removeListeners();
    nodalResultsButton.addActionListener(this);

    // resultsToolBar.add(nodalVectorButton);
    // setDimensionButtons(nodalVectorButton);
    // nodalVectorButton.setToolTipText("Nodal Vector Results");
    // nodalVectorButton.setCommand(vectorsResultsNodalsCmd);
    // nodalVectorButton.removeListeners();
    // nodalVectorButton.addActionListener(this);
    //
    // resultsToolBar.add(nodalTensorButton);
    // setDimensionButtons(nodalTensorButton);
    // nodalTensorButton.setToolTipText("Nodal Tensor Results");
    // nodalTensorButton.setCommand(eigevaluesNodalsCmd);
    // nodalTensorButton.removeListeners();
    // nodalTensorButton.addActionListener(this);
    //
    // resultsToolBar.addSeparator();
    //
    // resultsToolBar.add(elementsResultsButton);
    // setDimensionButtons(elementsResultsButton);
    // elementsResultsButton.setToolTipText("Element Results");
    // elementsResultsButton.setCommand(elementsPlotContoursCmd);
    // elementsResultsButton.removeListeners();
    // elementsResultsButton.addActionListener(this);
    //
    // resultsToolBar.add(elementsVectorButton);
    // setDimensionButtons(elementsVectorButton);
    // elementsVectorButton.setToolTipText("Element Results");
    // elementsVectorButton.setCommand(vectorsResultsElementssCmd);
    // elementsVectorButton.removeListeners();
    // elementsVectorButton.addActionListener(this);
    //
    // resultsToolBar.add(elementsTensorButton);
    // setDimensionButtons(elementsTensorButton);
    // elementsTensorButton.setToolTipText("Element Results");
    // elementsTensorButton.setCommand(eigevaluesElementsCmd);
    // elementsTensorButton.removeListeners();
    // elementsTensorButton.addActionListener(this);

    resultsToolBar.add(elementsDiscontinuousResultsButton);
    setDimensionButtons(elementsDiscontinuousResultsButton);
    elementsDiscontinuousResultsButton.setToolTipText("Discontinuous Results");
    elementsDiscontinuousResultsButton.setCommand(discontinuosElementsPlotContoursCmd);
    elementsDiscontinuousResultsButton.removeListeners();
    elementsDiscontinuousResultsButton.addActionListener(this);

    resultsToolBar.add(diagramResultsButton);
    setDimensionButtons(diagramResultsButton);
    diagramResultsButton.setToolTipText("Diagrams");
    diagramResultsButton.setCommand(diagramCmd);
    diagramResultsButton.removeListeners();
    diagramResultsButton.addActionListener(this);

    resultsToolBar.add(influenceLineResultsButton);
    setDimensionButtons(influenceLineResultsButton);
    influenceLineResultsButton.setToolTipText("Influence Line");
    influenceLineResultsButton.setCommand(influenceLineCmd);
    influenceLineResultsButton.removeListeners();
    influenceLineResultsButton.addActionListener(this);

    resultsToolBar.add(meshStateButton);
    setDimensionButtons(meshStateButton);
    meshStateButton.setToolTipText("Mesh State");
    meshStateButton.setCommand(meshStateOnCommand);
    meshStateButton.removeListeners();
    meshStateButton.addActionListener(this);

    resultsToolBar.add(meshStateScaleButton);
    setDimensionButtons(meshStateScaleButton);
    meshStateScaleButton.setToolTipText("Scale");
    meshStateScaleButton.setCommand(meshStateScaleCommand);
    meshStateScaleButton.removeListeners();
    meshStateScaleButton.addActionListener(this);

    resultsToolBar.add(graphButton);
    setDimensionButtons(graphButton);
    graphButton.setToolTipText("Add graphic");
    graphButton.setCommand(graphicCmd);
    graphButton.removeListeners();
    graphButton.addActionListener(this);

    resultsToolBar.add(infoButton);
    setDimensionButtons(infoButton);
    infoButton.setToolTipText("Information");
    infoButton.setCommand(informationCmd);
    infoButton.removeListeners();
    infoButton.addActionListener(this);

    // Setting stepModeBar tool bar
    stepModeToolBar.removeAll();
    stepModeToolBar.setFloatable(true);
    stepModeToolBar.setSize(new Dimension(300, 30));
    stepModeToolBar.setMaximumSize(new Dimension(300, 30));
    stepModeToolBar.setMinimumSize(new Dimension(300, 30));
    stepModeToolBar.setPreferredSize(new Dimension(300, 30));

    stepModeToolBar.add(previousStepButton);
    setDimensionButtons(previousStepButton);
    previousStepButton.setToolTipText("Backward");
    previousStepButton.setCommand(backwardStepCmd);
    previousStepButton.setMnemonic(KeyEvent.VK_B);
    previousStepButton.removeListeners();
    previousStepButton.addActionListener(this);

    // currentStepField.setColumns(10);
    // currentStepField.setFormat(numberFormat);
    currentStepField
        .setText(((PostpViewState) ((IView) this.view).getViewState()).getCurrentStep());
    currentStepField.setSize(40, 30);
    currentStepField.setMinimumSize(new Dimension(40, 30));
    currentStepField.setMaximumSize(new Dimension(40, 30));
    currentStepField.setPreferredSize(new Dimension(40, 30));
    currentStepField.setEditable(false);
    currentStepField.setBackground(Color.WHITE);
    currentStepField.setHorizontalAlignment(JTextField.CENTER);
    currentStepField.setToolTipText("Current Step");
    // currentStepField.removeListeners();
    currentStepField.addActionListener(this);
    stepModeToolBar.add(currentStepField);

    stepModeToolBar.add(nextStepButton);
    setDimensionButtons(nextStepButton);
    nextStepButton.setToolTipText("Next Step");
    nextStepButton.setCommand(forwardStepCmd);
    nextStepButton.setMnemonic(KeyEvent.VK_F);
    nextStepButton.removeListeners();
    nextStepButton.addActionListener(this);

    stepModeToolBar.add(new JLabel("   "));

    stepModeToolBar.add(goToStepButton);
    setDimensionButtons(goToStepButton);
    goToStepButton.setToolTipText("Set Step");
    goToStepButton.setCommand(setStepCmd);
    goToStepButton.removeListeners();
    goToStepButton.addActionListener(this);

    setStepField.setSize(60, 30);
    setStepField.setMinimumSize(new Dimension(60, 30));
    setStepField.setMaximumSize(new Dimension(60, 30));
    setStepField.setPreferredSize(new Dimension(60, 30));
    setStepField.setEditable(false);
    setStepField.setBackground(Color.WHITE);
    setStepField.setAutoscrolls(true);
    setStepField.setModel(new DefaultComboBoxModel(stepLabels));
    stepModeToolBar.add(setStepField);
    setStepField.setToolTipText("Set Step");

    stepModeToolBar.add(new JLabel("   "));

    stepModeToolBar.add(startButton);
    setDimensionButtons(startButton);
    startButton.setToolTipText("Start");
    startButton.setCommand(startAnimationStepCmd);
    startButton.removeListeners();
    startButton.addActionListener(this);

    stepModeToolBar.add(stopButton);
    setDimensionButtons(stopButton);
    stopButton.setToolTipText("Stop");
    stopButton.setCommand(stopAnimationStepCmd);
    stopButton.removeListeners();
    stopButton.addActionListener(this);

    // stepModeToolBar.add(triangulateButton);
    // setDimensionButtons(triangulateButton);
    // triangulateButton.setToolTipText("T");
    // triangulateButton.setCommand(triangulateCmd);
    // triangulateButton.removeListeners();
    // triangulateButton.addActionListener(this);

    tbs.add(fileToolBar);
    tbs.add(settingsToolBar);
    tbs.add(resultsToolBar);
    tbs.add(stepModeToolBar);

    return tbs;
  }

  /** {@inheritDoc} */
  @Override
  public ArrayList<JToolBar> getEastToolBarList() {
    ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();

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

    // Setting the PlanBar
    viewToolBar.removeAll();
    viewToolBar.setFloatable(true);

    viewToolBar.add(xyPlanButton);
    setDimensionButtons(xyPlanButton);
    xyPlanButton.setToolTipText("XY");
    xyPlanButton.setCommand(setPlanXYCmd);
    xyPlanButton.removeListeners();
    xyPlanButton.addActionListener(this);

    viewToolBar.add(yzPlanButton);
    setDimensionButtons(yzPlanButton);
    yzPlanButton.setToolTipText("YZ");
    yzPlanButton.setCommand(setPlanYZCmd);
    yzPlanButton.removeListeners();
    yzPlanButton.addActionListener(this);

    viewToolBar.add(xzPlanButton);
    setDimensionButtons(xzPlanButton);
    xzPlanButton.setToolTipText("XZ");
    xzPlanButton.setCommand(setPlanXZCmd);
    xzPlanButton.removeListeners();
    xzPlanButton.addActionListener(this);

    viewToolBar.add(isoSEButton);
    setDimensionButtons(isoSEButton);
    isoSEButton.setToolTipText("Perspective SE");
    isoSEButton.setCommand(setPerspectiveSECmd);
    isoSEButton.removeListeners();
    isoSEButton.addActionListener(this);

    viewToolBar.add(isoSWButton);
    setDimensionButtons(isoSWButton);
    isoSWButton.setToolTipText("Perspective SW");
    isoSWButton.setCommand(setPerspectiveSWCmd);
    isoSWButton.removeListeners();
    isoSWButton.addActionListener(this);

    viewToolBar.add(perspectiveButton);
    setDimensionButtons(perspectiveButton);
    perspectiveButton.setToolTipText("Perspective");
    perspectiveButton.setCommand(setPerspectiveCmd);
    perspectiveButton.removeListeners();
    perspectiveButton.addActionListener(this);

    // Angle textfield
    angle.setFont(new Font("Arial", Font.PLAIN, 9));
    viewToolBar.add(angle);

    setAngleStepField.setFormat(numberFormat);
    setAngleStepField
        .setValue(((PostpViewState) ((IView) this.view).getViewState()).getAngleStep());
    setAngleStepField.setSize(30, 30);
    setAngleStepField.setMinimumSize(new Dimension(30, 30));
    setAngleStepField.setMaximumSize(new Dimension(30, 30));
    setAngleStepField.setPreferredSize(new Dimension(30, 30));
    setAngleStepField.setEditable(true);
    setAngleStepField.setBackground(Color.WHITE);
    setAngleStepField.setAlignmentX(0.0F);
    setAngleStepField.setAlignmentY(0.0F);
    setAngleStepField.setHorizontalAlignment(JTextField.CENTER);
    viewToolBar.add(setAngleStepField);
    setAngleStepField.setToolTipText("Angle Step");
    setAngleStepField.removeListeners();
    setAngleStepField.addActionListener(this);

    viewToolBar.add(xRotationButton);
    setDimensionButtons(xRotationButton);
    xRotationButton.setToolTipText("Rotation in X");
    xRotationButton.setCommand(setRotationXCmd);
    xRotationButton.removeListeners();
    xRotationButton.addActionListener(this);

    viewToolBar.add(yRotationButton);
    setDimensionButtons(yRotationButton);
    yRotationButton.setToolTipText("Rotation in Y");
    yRotationButton.setCommand(setRotationYCmd);
    yRotationButton.removeListeners();
    yRotationButton.addActionListener(this);

    viewToolBar.add(zRotationButton);
    setDimensionButtons(zRotationButton);
    zRotationButton.setToolTipText("Rotation in Z");
    zRotationButton.setCommand(setRotationZCmd);
    zRotationButton.removeListeners();
    zRotationButton.addActionListener(this);

    // Setting tool bar
    mouseToolBar.removeAll();
    mouseToolBar.setFloatable(true);

    mouseToolBar.add(scaleButton);
    setDimensionButtons(scaleButton);
    scaleButton.setToolTipText("Scale");
    // scaleButton.setCommand(setScaleMouseCmd);
    scaleButton.removeListeners();
    scaleButton.addActionListener(this);

    mouseToolBar.add(spinButton);
    setDimensionButtons(spinButton);
    spinButton.setToolTipText("Spin");
    // spinButton.setCommand(setSpinMouseCmd);
    spinButton.removeListeners();
    spinButton.addActionListener(this);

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

    tbs.add(zoomToolBar);
    tbs.add(viewToolBar);
    tbs.add(mouseToolBar);

    return tbs;
  }

  /** {@inheritDoc} */
  @Override
  public ArrayList<JToolBar> getWestToolBarList() {
    ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();

    selectToolBar.removeAll();
    selectToolBar.setFloatable(true);

    ToolTipManager.sharedInstance().setEnabled(false);

    selectToolBar.add(selectButton);
    setDimensionButtons(selectButton);
    selectButton.setToolTipText("Select");
    selectButton.setCommand(selectCmd);
    selectButton.removeListeners();
    selectButton.addActionListener(this);

    selectToolBar.add(nodeSelectButton);
    setDimensionButtons(nodeSelectButton);
    nodeSelectButton.setToolTipText("Select Nodes");
    nodeSelectButton.setCommand(nodesSelectionCmd);
    nodeSelectButton.removeListeners();
    nodeSelectButton.addActionListener(this);

    selectToolBar.add(elementSelectButton);
    setDimensionButtons(elementSelectButton);
    elementSelectButton.setToolTipText("Select Elements");
    elementSelectButton.setCommand(elementsSelectionCmd);
    elementSelectButton.removeListeners();
    elementSelectButton.addActionListener(this);

    selectToolBar.add(degenerationSelectButton);
    setDimensionButtons(degenerationSelectButton);
    degenerationSelectButton.setToolTipText("Select Degenerations");
    degenerationSelectButton.setCommand(gaussSelectionCmd);
    degenerationSelectButton.removeListeners();
    degenerationSelectButton.addActionListener(this);

    selectToolBar.add(clearSelectionButton);
    setDimensionButtons(clearSelectionButton);
    clearSelectionButton.setToolTipText("Clear Selection");
    clearSelectionButton.setCommand(clearSelectionCmd);
    clearSelectionButton.removeListeners();
    clearSelectionButton.addActionListener(this);

    // Setting Show toolbar
    showToolBar.removeAll();
    showToolBar.setFloatable(true);

    showToolBar.add(showNodesButton);
    setDimensionButtons(showNodesButton);
    showNodesButton.setToolTipText("Show Nodes");
    showNodesButton.setCommand(showNodesCmd);
    showNodesButton.removeListeners();
    showNodesButton.addActionListener(this);

    showToolBar.add(showElementsButton);
    setDimensionButtons(showElementsButton);
    showElementsButton.setToolTipText("Show Elements");
    showElementsButton.setCommand(showElementsCmd);
    showElementsButton.removeListeners();
    showElementsButton.addActionListener(this);

    showToolBar.add(showDegenerationsButton);
    setDimensionButtons(showDegenerationsButton);
    showDegenerationsButton.setToolTipText("Show Degenerations");
    showDegenerationsButton.setCommand(showDegenerationsCmd);
    showDegenerationsButton.removeListeners();
    showDegenerationsButton.addActionListener(this);

    showToolBar.add(showMeshButton);
    setDimensionButtons(showMeshButton);
    showMeshButton.setToolTipText("Show Mesh");
    showMeshButton.setCommand(showMeshCmd);
    showMeshButton.removeListeners();
    showMeshButton.addActionListener(this);

    showToolBar.add(showRestraintsButton);
    setDimensionButtons(showRestraintsButton);
    showRestraintsButton.setToolTipText("Show Restraints");
    showRestraintsButton.setCommand(showRestraintsCmd);
    showRestraintsButton.removeListeners();
    showRestraintsButton.addActionListener(this);

    showToolBar.add(showNodalLoadsButton);
    setDimensionButtons(showNodalLoadsButton);
    showNodalLoadsButton.setToolTipText("Show Nodal Loads");
    showNodalLoadsButton.setCommand(showNodalLoadsCmd);
    showNodalLoadsButton.removeListeners();
    showNodalLoadsButton.addActionListener(this);

    showToolBar.add(showElementLoadsButton);
    setDimensionButtons(showElementLoadsButton);
    showElementLoadsButton.setToolTipText("Show Loads");
    showElementLoadsButton.setCommand(showElementLoadsCmd);
    showElementLoadsButton.removeListeners();
    showElementLoadsButton.addActionListener(this);

    showToolBar.add(showNodesLabelButton);
    setDimensionButtons(showNodesLabelButton);
    showNodesLabelButton.setToolTipText("Show Nodes Label");
    showNodesLabelButton.setCommand(showNodesLabelsCmd);
    showNodesLabelButton.removeListeners();
    showNodesLabelButton.addActionListener(this);

    showToolBar.add(showNodesCoordsButton);
    setDimensionButtons(showNodesCoordsButton);
    showNodesCoordsButton.setToolTipText("Show Nodes Coords");
    showNodesCoordsButton.setCommand(showNodesCoordsCmd);
    showNodesCoordsButton.removeListeners();
    showNodesCoordsButton.addActionListener(this);

    showToolBar.add(showElementsLabelsButton);
    setDimensionButtons(showElementsLabelsButton);
    showElementsLabelsButton.setToolTipText("Show Elements Label");
    showElementsLabelsButton.setCommand(showElementsLabelsCmd);
    showElementsLabelsButton.removeListeners();
    showElementsLabelsButton.addActionListener(this);

    showToolBar.addSeparator();

    showToolBar.add(showAllButton);
    // showAllButton.setBackground(Color.orange);
    setDimensionButtons(showAllButton);
    showAllButton.setToolTipText("Show All");
    showAllButton.setCommand(showAllCmd);
    showAllButton.removeListeners();
    showAllButton.addActionListener(this);

    showToolBar.add(showDefaultButton);
    // showDefaultButton.setBackground(Color.orange);
    setDimensionButtons(showDefaultButton);
    showDefaultButton.setToolTipText("Show Default");
    showDefaultButton.setCommand(showDefaultCmd);
    showDefaultButton.removeListeners();
    showDefaultButton.addActionListener(this);

    showToolBar.addSeparator();

    showToolBar.add(showSelectionButton);
    // showSelectionButton.setBackground(new Color(153, 153, 255));
    setDimensionButtons(showSelectionButton);
    showSelectionButton.setToolTipText("Show Selection");
    showSelectionButton.setCommand(showSelectionCmd);
    showSelectionButton.removeListeners();
    showSelectionButton.addActionListener(this);

    showToolBar.add(showRestoreSelectionButton);
    // showRestoreSelectionButton.setBackground(new Color(153, 153, 255));
    setDimensionButtons(showRestoreSelectionButton);
    showRestoreSelectionButton.setToolTipText("Restore");
    showRestoreSelectionButton.setCommand(showRestoreSelectionCmd);
    showRestoreSelectionButton.removeListeners();
    showRestoreSelectionButton.addActionListener(this);

    showToolBar.add(hideSelectionButton);
    // hideSelectionButton.setBackground(new Color(153, 153, 255));
    setDimensionButtons(hideSelectionButton);
    hideSelectionButton.setToolTipText("Hide Selection");
    hideSelectionButton.setCommand(hideSelectionCmd);
    hideSelectionButton.removeListeners();
    hideSelectionButton.addActionListener(this);

    tbs.add(selectToolBar);
    tbs.add(showToolBar);

    return tbs;
  }

  /** {@inheritDoc} */
  @Override
  public void setInitialInterface() {
    ((PostpView) view).getDrawingArea().repaint();
    drawArea.removeAll();
    drawArea.add(((PostpView) view).getDrawingArea(), BorderLayout.CENTER);
    ((PostpView) view).getDrawingArea().removeAllCommands();
    ((PostpView) view).getDrawingArea().setCursor();
    ((PostpView) view).getDrawingArea().setClickedCommand(new SelectCommand(this));
    drawArea.repaint();
    drawArea.updateUI();
    this.repaint();
  }

  /**
   * The method sets the Interface in use.
   */
  public void setInterfaceCommands() {
    // ((ZoomCommand) this.zoomCmd).setParent((InternalInterfacePostpJOGL)
    // this.getOwner().getDesktop().getSelectedFrame());
    // ((ZoomInCommand)
    // this.zoomInCmd).setParent((InternalInterfacePostpJOGL)
    // this.getOwner().getDesktop().getSelectedFrame());
    // ((ZoomOutCommand)
    // this.zoomOutCmd).setParent((InternalInterfacePostpJOGL)
    // this.getOwner().getDesktop().getSelectedFrame());
    // ((FitCommand) this.fitCmd).setParent((InternalInterfacePostpJOGL)
    // this.getOwner().getDesktop().getSelectedFrame());
    // ((ZoomAllCommand)
    // this.zoomAllCmd).setParent((InternalInterfacePostpJOGL)
    // this.getOwner().getDesktop().getSelectedFrame());
    // ((LastZoomCommand)
    // this.lastZoomCmd).setParent((InternalInterfacePostpJOGL)
    // this.getOwner().getDesktop().getSelectedFrame());
    ((LimitsDialogCommand) this.redrawCmd)
        .setParent((GeneralInternalInterfacePostp) this.getOwner().getDesktop().getSelectedFrame());

    ((SetPlanXYCommand) this.setPlanXYCmd)
        .setParent((GeneralInternalInterfacePostp) this.getOwner().getDesktop().getSelectedFrame());
    ((SetPlanXZCommand) this.setPlanXZCmd)
        .setParent((GeneralInternalInterfacePostp) this.getOwner().getDesktop().getSelectedFrame());
    ((SetPlanYZCommand) this.setPlanYZCmd)
        .setParent((GeneralInternalInterfacePostp) this.getOwner().getDesktop().getSelectedFrame());
    ((SetPerspectiveSECommand) this.setPerspectiveSECmd)
        .setParent((GeneralInternalInterfacePostp) this.getOwner().getDesktop().getSelectedFrame());
    ((SetPerspectiveSWCommand) this.setPerspectiveSWCmd)
        .setParent((GeneralInternalInterfacePostp) this.getOwner().getDesktop().getSelectedFrame());
    ((SetPerspectiveCommand) this.setPerspectiveCmd)
        .setParent((GeneralInternalInterfacePostp) this.getOwner().getDesktop().getSelectedFrame());
    ((SetRotationXCommand) this.setRotationXCmd)
        .setParent((GeneralInternalInterfacePostp) this.getOwner().getDesktop().getSelectedFrame());
    ((SetRotationYCommand) this.setRotationYCmd)
        .setParent((GeneralInternalInterfacePostp) this.getOwner().getDesktop().getSelectedFrame());
    ((SetRotationZCommand) this.setRotationZCmd)
        .setParent((GeneralInternalInterfacePostp) this.getOwner().getDesktop().getSelectedFrame());

    ((StepForwardCommand) this.forwardStepCmd)
        .setParent((GeneralInternalInterfacePostp) this.getOwner().getDesktop().getSelectedFrame());
    ((StepBackwardCommand) this.backwardStepCmd)
        .setParent((GeneralInternalInterfacePostp) this.getOwner().getDesktop().getSelectedFrame());
    ((SetStepCommand) this.setStepCmd)
        .setParent((GeneralInternalInterfacePostp) this.getOwner().getDesktop().getSelectedFrame());
    ((AnimationStartStepCommand) this.startAnimationStepCmd)
        .setParent((GeneralInternalInterfacePostp) this.getOwner().getDesktop().getSelectedFrame());
    ((AnimationStopStepCommand) this.stopAnimationStepCmd)
        .setParent((GeneralInternalInterfacePostp) this.getOwner().getDesktop().getSelectedFrame());

    ((SetSelectCommand) this.selectCmd)
        .setParent((GeneralInternalInterfacePostp) this.getOwner().getDesktop().getSelectedFrame());
    ((ElementsSelectionCommand) this.elementsSelectionCmd)
        .setParent((GeneralInternalInterfacePostp) this.getOwner().getDesktop().getSelectedFrame());
    ((NodesSelectionCommand) this.nodesSelectionCmd)
        .setParent((GeneralInternalInterfacePostp) this.getOwner().getDesktop().getSelectedFrame());
    ((GaussSelectionCommand) this.gaussSelectionCmd)
        .setParent((GeneralInternalInterfacePostp) this.getOwner().getDesktop().getSelectedFrame());
    ((SelectClearCommand) this.clearSelectionCmd)
        .setParent((GeneralInternalInterfacePostp) this.getOwner().getDesktop().getSelectedFrame());

    ((ShowNodesCommand) this.showNodesCmd)
        .setParent((GeneralInternalInterfacePostp) this.getOwner().getDesktop().getSelectedFrame());
    ((ShowElementsCommand) this.showElementsCmd)
        .setParent((GeneralInternalInterfacePostp) this.getOwner().getDesktop().getSelectedFrame());
    ((ShowDegenerationsCommand) this.showDegenerationsCmd)
        .setParent((GeneralInternalInterfacePostp) this.getOwner().getDesktop().getSelectedFrame());
    ((ShowMeshCommand) this.showMeshCmd)
        .setParent((GeneralInternalInterfacePostp) this.getOwner().getDesktop().getSelectedFrame());
    ((ShowRestraintsCommand) this.showRestraintsCmd)
        .setParent((GeneralInternalInterfacePostp) this.getOwner().getDesktop().getSelectedFrame());
    ((ShowNodalLoadsCommand) this.showNodalLoadsCmd)
        .setParent((GeneralInternalInterfacePostp) this.getOwner().getDesktop().getSelectedFrame());
    ((ShowElementLoadsCommand) this.showElementLoadsCmd)
        .setParent((GeneralInternalInterfacePostp) this.getOwner().getDesktop().getSelectedFrame());
    ((ShowNodesLabelsCommand) this.showNodesLabelsCmd)
        .setParent((GeneralInternalInterfacePostp) this.getOwner().getDesktop().getSelectedFrame());
    ((ShowNodesCoordsCommand) this.showNodesCoordsCmd)
        .setParent((GeneralInternalInterfacePostp) this.getOwner().getDesktop().getSelectedFrame());
    ((ShowElementsLabelsCommand) this.showElementsLabelsCmd)
        .setParent((GeneralInternalInterfacePostp) this.getOwner().getDesktop().getSelectedFrame());
    ((ShowAllCommand) this.showAllCmd)
        .setParent((GeneralInternalInterfacePostp) this.getOwner().getDesktop().getSelectedFrame());
    ((ShowDefaultCommand) this.showDefaultCmd)
        .setParent((GeneralInternalInterfacePostp) this.getOwner().getDesktop().getSelectedFrame());
    ((ShowSelectionCommand) this.showSelectionCmd)
        .setParent((GeneralInternalInterfacePostp) this.getOwner().getDesktop().getSelectedFrame());
    ((ShowRestoreSelectionCommand) this.showRestoreSelectionCmd)
        .setParent((GeneralInternalInterfacePostp) this.getOwner().getDesktop().getSelectedFrame());
    ((HideSelectionCommand) this.hideSelectionCmd)
        .setParent((GeneralInternalInterfacePostp) this.getOwner().getDesktop().getSelectedFrame());
  }

  /** {@inheritDoc} */
  public void setAllLabels(Locale currentLoc) {
    this.currentLocale = currentLoc;
    ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.ui.rich.postp.langpack.UiRichPostp",
        currentLocale);

    this.setTitle(bundle.getString("postProcessor") + ": " + postpModel.getLabel());

    // Menu View
    menuView.setText(bundle.getString("uiMenuView"));
    itemModelsSelection.setText(bundle.getString("uiItemModelSelection"));
    itemDisplay.setText(bundle.getString("uiItemDisplay"));

    menuZoom.setText(bundle.getString("uiMenuZoom"));
    itemWindow.setText(bundle.getString("uiItemWindow"));
    itemZoomIn.setText(bundle.getString("uiItemZoomIn"));
    itemZoomOut.setText(bundle.getString("uiItemZoomOut"));
    itemExtents.setText(bundle.getString("uiItemZoomExtends"));
    itemAll.setText(bundle.getString("uiItemZoomAll"));
    itemLastZoom.setText(bundle.getString("uiItemLastZoom"));
    itemRedraw.setText(bundle.getString("uiItemRedraw"));

    itemShowSelection.setText(bundle.getString("uiItemShowSelection"));
    itemHideSelection.setText(bundle.getString("uiItemHideSelection"));
    itemShowAll.setText(bundle.getString("uiItemShowAll"));
    itemProjectionXY.setText(bundle.getString("uiItemProjectionXY"));
    itemProjectionYZ.setText(bundle.getString("uiItemProjectionYZ"));
    itemProjectionXZ.setText(bundle.getString("uiItemProjectionXZ"));
    itemPerpectiveSE.setText(bundle.getString("uiItemPerspectiveSE"));
    itemPerpectiveSW.setText(bundle.getString("uiItemPerspectiveSW"));
    itemPerpective.setText(bundle.getString("uiItemPerspective"));
    itemRotationX.setText(bundle.getString("uiItemRotationX"));
    itemRotationY.setText(bundle.getString("uiItemRotationY"));
    itemRotationZ.setText(bundle.getString("uiItemRotationZ"));

    itemMoveDialog.setText(bundle.getString("uiItemMove"));
    itemViewGlobalAxis.setText(bundle.getString("uiItemGlobalAxis"));
    itemViewLocalAxis.setText(bundle.getString("uiItemLocalAxis"));

    // Menu Settings
    menuSettings.setText(bundle.getString("uiMenuSettings"));
    itemGenSettings.setText(bundle.getString("uiItemGenSettings"));
    itemLimitsSettings.setText(bundle.getString("uiItemLimitsSettings"));
    itemFaceSettings.setText(bundle.getString("uiItemFaceSettings"));
    itemEdgesSettings.setText(bundle.getString("uiItemEdgeSettings"));
    itemVertexSettings.setText(bundle.getString("uiItemVertexSettings"));
    itemScaleColorsSettings.setText(bundle.getString("uiItemScaleColorsSettings"));

    // Menu View Results
    menuResults.setText(bundle.getString("uiMenuResults"));

    itemNodalPlotContours.setText(bundle.getString("uiItemNodalContours"));
    itemNodalEigenvalues.setText(bundle.getString("uiItemNodalEigenvalues"));
    // itemNodalVector.setText(bundle.getString("uiItemNodalVector"));
    //
    // itemElementsPlotContours.setText(bundle.getString("uiItemElementContours"));
    // itemElementEigenvalues.setText(bundle.getString("uiItemElementEigenvalues"));
    // itemElementVector.setText(bundle.getString("uiElementVector"));
    itemDiscontinuousElementsPlotContours.setText(bundle.getString("uiItemDiscontinuous"));

    itemGraph.setText(bundle.getString("uiItemGraph"));
    itemMeshState.setText(bundle.getString("uiItemMeshState"));
    itemInformation.setText(bundle.getString("uiItemInformation"));

    // Menu Report
    menuReport.setText(bundle.getString("uiMenuReport"));
    // itemJPEG.setText(bundle.getString("uiItemJPEG"));
    // itemPNG.setText(bundle.getString("uiItemPNG"));
    // itemPS.setText(bundle.getString("uiItemPS"));
    itemXML.setText(bundle.getString("uiItemXML"));
    itemListData.setText(bundle.getString("uiItemListData"));

    // Menu window
    menuWindow.setText(bundle.getString("uiMenuWindow"));
    itemCascade.setText(bundle.getString("uiItemCascade"));
    itemTile.setText(bundle.getString("uiItemTile"));

    // Interface Buttons
    // NorthToolBar

    // Setting file tool bar
    fileToolBar.setName(bundle.getString("fileToolBarName"));
    open.setToolTipText(bundle.getString("toolTipOpen"));
    save.setToolTipText(bundle.getString("toolTipSave"));
    saveAs.setToolTipText(bundle.getString("toolTipSaveAs"));
    modelSelectionButton.setToolTipText(bundle.getString("toolTipModelselection"));

    // Setting tool bar
    settingsToolBar.setName(bundle.getString("settingsToolBarName"));
    genSettingsBtn.setToolTipText(bundle.getString("toolTipGenSettings"));
    faceSettingsBtn.setToolTipText(bundle.getString("toolTipFaceSettings"));
    edgesSettingsBtn.setToolTipText(bundle.getString("toolTipEdgesSettings"));
    vertexSettingsBtn.setToolTipText(bundle.getString("toolTipVertexSettings"));
    scaleColorsSettingsBtn.setToolTipText(bundle.getString("toolTipScaleColorsSettings"));
    limitsSettingsBtn.setToolTipText(bundle.getString("toolTipLimitsSettings"));

    // Setting resultsToolBar
    resultsToolBar.setName(bundle.getString("resultsToolBarName"));
    nodalResultsButton.setToolTipText(bundle.getString("toolTipNodalResults"));
    // elementsResultsButton.setToolTipText(bundle.getString("toolTipElementResults"));
    meshStateButton.setToolTipText(bundle.getString("toolTipMeshState"));
    graphButton.setToolTipText(bundle.getString("toolTipAddGraph"));
    infoButton.setToolTipText(bundle.getString("toolTipInformation"));

    // Setting stepModeBar tool bar
    stepModeToolBar.setName(bundle.getString("stepModeToolBarName"));
    previousStepButton.setToolTipText(bundle.getString("toolTipPreviousStep"));
    currentStepField.setToolTipText(bundle.getString("toolTipCurrentStep"));
    nextStepButton.setToolTipText(bundle.getString("toolTipNextStep"));
    goToStepButton.setToolTipText(bundle.getString("toolTipGoToStep"));
    setStepField.setToolTipText(bundle.getString("toolTipSetStep"));
    startButton.setToolTipText(bundle.getString("toolTipStart"));
    stopButton.setToolTipText(bundle.getString("toolTipStop"));

    // WestToolBar

    // Select Tool Bar
    selectToolBar.setName(bundle.getString("selectToolBarName"));
    // selectButton.setToolTipText(bundle.getString("toolTipSelect"));
    nodeSelectButton.setToolTipText(bundle.getString("toolTipSelectNodes"));
    elementSelectButton.setToolTipText(bundle.getString("toolTipSelectElements"));
    degenerationSelectButton.setToolTipText(bundle.getString("toolTipSelectDegenerations"));
    clearSelectionButton.setToolTipText(bundle.getString("toolTipClearSelection"));

    // Setting Show toolbar
    showToolBar.setName(bundle.getString("showToolBarName"));
    showNodesButton.setToolTipText(bundle.getString("toolTipShowNodes"));
    showElementsButton.setToolTipText(bundle.getString("toolTipShowElements"));
    showDegenerationsButton.setToolTipText(bundle.getString("toolTipShowDegenerations"));

    // EastToolBar

    // Zoom Tool Bar
    // zoomToolBar.setName(bundle.getString("zoomToolBarName"));
    redraw.setToolTipText(bundle.getString("toolTipRedraw"));
    zoom.setToolTipText(bundle.getString("toolTipZoomWindow"));
    zoomIn.setToolTipText(bundle.getString("toolTipZoomIn"));
    zoomOut.setToolTipText(bundle.getString("toolTipZoomOut"));
    zoomAll.setToolTipText(bundle.getString("toolTipZoomAll"));
    fit.setToolTipText(bundle.getString("toolTipFit"));
    zoomPrevious.setToolTipText(bundle.getString("toolTipZoomPrevious"));

    // Setting the PlanBar
    // viewToolBar.setName(bundle.getString("viewToolBarName"));
    xyPlanButton.setToolTipText(bundle.getString("toolTipXYPlane"));
    xzPlanButton.setToolTipText(bundle.getString("toolTipXZPlane"));
    yzPlanButton.setToolTipText(bundle.getString("toolTipYZPlane"));
    isoSEButton.setToolTipText(bundle.getString("toolTipPerspectiveSE"));
    isoSWButton.setToolTipText(bundle.getString("toolTipPerspectiveSW"));
    perspectiveButton.setToolTipText(bundle.getString("toolTipPerspective"));
    xRotationButton.setToolTipText(bundle.getString("toolTipRotationX"));
    yRotationButton.setToolTipText(bundle.getString("toolTipRotationY"));
    zRotationButton.setToolTipText(bundle.getString("toolTipRotationZ"));
    angle.setText(bundle.getString("angleJLabel"));
    setAngleStepField.setToolTipText(bundle.getString("toolTipAngleStep"));

    // Setting tool bar
    // mouseToolBar.setName(bundle.getString("mouseToolBar"));
    scaleButton.setToolTipText(bundle.getString("toolTipScale"));
    spinButton.setToolTipText(bundle.getString("toolTipSpin"));
    rotationButton.setToolTipText(bundle.getString("toolTipRotate"));
    moveButton.setToolTipText(bundle.getString("toolTipMove"));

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

  /** Disables the redo command. */
  public void nothingToRedo() {

  }

  /** Disables the undo command. */
  public void nothingToUndo() {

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

  /**
   * Sets the Status Bar message.
   * 
   * @param str The text to be shown
   */
  public void setMessage(String str) {
    // this.messageField.setText(str);
  }

  /**
   * Sets the number formater.
   */
  private void setUpFormat() {
    numberFormat = NumberFormat.getNumberInstance(Locale.UK);
    numberFormat.setMaximumFractionDigits(0);
  }

  /** Method which executes the desired action to each command. */
  /** {@inheritDoc} */
  @Override
  public void actionPerformed(ActionEvent evt) {
    this.setInterfaceCommands();
    CommandHolder obj = (CommandHolder) evt.getSource();
    obj.getCommand().execute();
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

    frame.getStatusBar().getKeyBoardButton().setEnabled(false);
    frame.getStatusBar().getKeyBoardButton().setSelected(false);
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
    ((PostpController) ((PostpView) this.view).getController()).setPostpModel(postpModel);
    this.postpModel = postpModel;
  }

  /** Sets the AxisCheckBoxes of this Interface. */
  public void setAxisCheckBoxes() {
    itemViewGlobalAxis
        .setSelected(((PostpViewState) ((PostpView) view).getViewState()).isGlobalAxisOn());
    itemViewLocalAxis
        .setSelected(((PostpViewState) ((PostpView) view).getViewState()).isLocalAxisOn());
  }

  /** Sets the AxisCheckBoxes of this Interface. */
  public void setBackgroundBoxes() {
    itemBackgroundDefault
        .setSelected(((PostpViewState) ((PostpView) view).getViewState()).isBackgroundDefault());
    itemBackground
        .setSelected(!((PostpViewState) ((PostpView) view).getViewState()).isBackgroundDefault());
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

  /** {@inheritDoc} */
  @Override
  public void update(Observable arg0, Object arg1) {
    try {
      // StepPostp step = ((FemModelToPostpModel) arg0).getStepPostp();
      // this.setStep(step);
      // this.postpModel.addStep(step);
      // Thread.sleep(100);
    } catch (Exception e) {
      System.out.println("Thread Error");
    }
  }

  /** {@inheritDoc} */
  public void internalFrameOpened(InternalFrameEvent e) {
    // TODO Auto-generated method stub
  }

  /** {@inheritDoc} */
  public void internalFrameClosing(InternalFrameEvent e) {
    // TODO Auto-generated method stub
  }

  /** {@inheritDoc} */
  public void internalFrameClosed(InternalFrameEvent e) {
    // TODO Auto-generated method stub
  }

  /** {@inheritDoc} */
  public void internalFrameIconified(InternalFrameEvent e) {
    // TODO Auto-generated method stub
  }

  /** {@inheritDoc} */
  public void internalFrameDeiconified(InternalFrameEvent e) {
    // TODO Auto-generated method stub
  }

  /** {@inheritDoc} */
  public void internalFrameActivated(InternalFrameEvent e) {
    getOwner().getDesktop().setSelectedFrame(e.getInternalFrame());
    setInternalFrame();
  }

  /**
   * Set the internal frame buttons.
   */
  public void setInternalFrame() {
    intFrame.setAxisCheckBoxes();
    intFrame.setBackgroundBoxes();
    Color c = new Color(238, 238, 238);

    if (((PostpViewState) ((PostpView) view).getViewState()).getVertexVisualizable().isOn()) {
      GeneralInternalInterfacePostp.getShowNodesButton().setBackground(Color.cyan);
    } else {
      GeneralInternalInterfacePostp.getShowNodesButton().setBackground(c);
    }

    if (((PostpViewState) ((PostpView) view).getViewState()).getFaceVisualizable()
        .getFillType() == "TRANSPARENT") {
      GeneralInternalInterfacePostp.getShowElementsButton().setBackground(Color.cyan);
    } else {
      GeneralInternalInterfacePostp.getShowElementsButton().setBackground(c);
    }

    if (((PostpViewState) ((PostpView) view).getViewState()).getDegenerationVisualizable().isOn()) {
      GeneralInternalInterfacePostp.getShowDegenerationsButton().setBackground(Color.cyan);
    } else {
      GeneralInternalInterfacePostp.getShowDegenerationsButton().setBackground(c);
    }

    if (((PostpViewState) ((PostpView) view).getViewState()).getMeshVisualizable().isMeshOnOff()) {
      GeneralInternalInterfacePostp.getShowMeshButton().setBackground(Color.cyan);
    } else {
      GeneralInternalInterfacePostp.getShowMeshButton().setBackground(c);
    }

    if (((PostpViewState) ((PostpView) view).getViewState()).getRestraintsVisualizable().isOn()) {
      GeneralInternalInterfacePostp.getShowRestraintsButton().setBackground(Color.cyan);
    } else {
      GeneralInternalInterfacePostp.getShowRestraintsButton().setBackground(c);
    }

    if (((PostpViewState) ((PostpView) view).getViewState()).getNodalLoadVisualizable().isOn()) {
      GeneralInternalInterfacePostp.getShowNodalLoadsButton().setBackground(Color.cyan);
    } else {
      GeneralInternalInterfacePostp.getShowNodalLoadsButton().setBackground(c);
    }

    if (((PostpViewState) ((PostpView) view).getViewState()).getElementLoadVisualizable().isOn()) {
      GeneralInternalInterfacePostp.getShowElementLoadsButton().setBackground(Color.cyan);
    } else {
      GeneralInternalInterfacePostp.getShowElementLoadsButton().setBackground(c);
    }

    if (((PostpViewState) ((PostpView) view).getViewState()).getVertexVisualizable().isLabelOn()) {
      GeneralInternalInterfacePostp.getShowNodesLabelButton().setBackground(Color.cyan);
    } else {
      GeneralInternalInterfacePostp.getShowNodesLabelButton().setBackground(c);
    }

    if (((PostpViewState) ((PostpView) view).getViewState()).getVertexVisualizable().isCoordsOn()) {
      GeneralInternalInterfacePostp.getShowNodesCoordsButton().setBackground(Color.cyan);
    } else {
      GeneralInternalInterfacePostp.getShowNodesCoordsButton().setBackground(c);
    }

    if (((PostpViewState) ((PostpView) view).getViewState()).getFaceVisualizable().isLabelOn()) {
      GeneralInternalInterfacePostp.getShowElementsLabelsButton().setBackground(Color.cyan);
    } else {
      GeneralInternalInterfacePostp.getShowElementsLabelsButton().setBackground(c);
    }

  }

  /** {@inheritDoc} */
  public void internalFrameDeactivated(InternalFrameEvent e) {
    // TODO Auto-generated method stub
  }

  /**
   * @return the steps labels.
   */
  public String[] getStepsLabels() {
    String[] labels = new String[this.postpModel.getModelList().size()];
    for (int i = 0; i < labels.length; i++) {
      labels[i] = this.postpModel.getModelList().get(i).getLabel();
    }
    return labels;
  }

  /** {@inheritDoc} */
  @Override
  public IView getView() {
    return view;
  }

  /**
   * This Method set the view.
   * 
   * @param view the view
   */
  public void setView(PostpView view) {
    this.view = view;
  }

  /**
   * The method return a decimal field.
   * 
   * @return the decimalfield
   */
  public static DecimalField getSetAngleStepField() {
    return setAngleStepField;
  }

  /**
   * This Method set the view.
   * 
   * @param setAngleStepField the setAngleStepField
   */
  public static void setSetAngleStepField(DecimalField setAngleStepField) {
    GeneralInternalInterfacePostp.setAngleStepField = setAngleStepField;
  }

  /**
   * The method returns the move step field.
   * 
   * @return the step field
   */
  public static DecimalField getSetMoveStepField() {
    return setMoveStepField;
  }

  /**
   * The method set the move step filed.
   * 
   * @param setMoveStepField the setMoveStepField.
   */
  public static void setSetMoveStepField(DecimalField setMoveStepField) {
    GeneralInternalInterfacePostp.setMoveStepField = setMoveStepField;
  }

  /**
   * The method returns the step field.
   * 
   * @return the step field
   */
  public static JComboBox<String> getSetStepField() {
    return setStepField;
  }

  /**
   * The method sets the step field.
   * 
   * @param setStepField the step field.
   */
  public static void setSetStepField(JComboBox<String> setStepField) {
    GeneralInternalInterfacePostp.setStepField = setStepField;
  }

  /**
   * The method returns the current step field.
   * 
   * @return the step field
   */
  public static JTextField getCurrentStepField() {
    return currentStepField;
  }

  /**
   * The method set the current step field.
   * 
   * @param currentStepField the field
   */
  public static void setCurrentStepField(DecimalField currentStepField) {
    GeneralInternalInterfacePostp.currentStepField = currentStepField;
  }

  /**
   * The method returns the distort button.
   * 
   * @return the distort button
   */
  public static CmdButton getDistortButton() {
    return distortButton;
  }

  /**
   * The method sets the distort button.
   * 
   * @param distortButton the button
   */
  public static void setDistortButton(CmdButton distortButton) {
    GeneralInternalInterfacePostp.distortButton = distortButton;
  }

  /** {@inheritDoc} */
  @Override
  public void setStateUndoRedo() {
    // TODO Auto-generated method stub
  }

  /**
   * The method return the getSelectButton.
   * 
   * @return the selectButton
   */
  public static CmdButton getSelectButton() {
    return selectButton;
  }

  /**
   * The method sets the CmdButton.
   * 
   * @param selectButton the selectButton to set
   */
  public static void setSelectButton(CmdButton selectButton) {
    GeneralInternalInterfacePostp.selectButton = selectButton;
  }

  /**
   * The method return the getNodeSelectButton.
   * 
   * @return the nodeSelectButton
   */
  public static CmdButton getNodeSelectButton() {
    return nodeSelectButton;
  }

  /**
   * The method sets the CmdButton.
   * 
   * @param nodeSelectButton the nodeSelectButton to set
   */
  public static void setNodeSelectButton(CmdButton nodeSelectButton) {
    GeneralInternalInterfacePostp.nodeSelectButton = nodeSelectButton;
  }

  /**
   * The method return the getElementSelectButton.
   * 
   * @return the elementSelectButton
   */
  public static CmdButton getElementSelectButton() {
    return elementSelectButton;
  }

  /**
   * The method sets the CmdButton.
   * 
   * @param elementSelectButton the elementSelectButton to set
   */
  public static void setElementSelectButton(CmdButton elementSelectButton) {
    GeneralInternalInterfacePostp.elementSelectButton = elementSelectButton;
  }

  /**
   * The method return the getDegenerationSelectButton.
   * 
   * @return the degenerationSelectButton
   */
  public static CmdButton getDegenerationSelectButton() {
    return degenerationSelectButton;
  }

  /**
   * The method sets the CmdButton.
   * 
   * @param degenerationSelectButton the degenerationSelectButton to set
   */
  public static void setDegenerationSelectButton(CmdButton degenerationSelectButton) {
    GeneralInternalInterfacePostp.degenerationSelectButton = degenerationSelectButton;
  }

  /**
   * The method return the getShowNodesButton.
   * 
   * @return the showNodesButton
   */
  public static CmdButton getShowNodesButton() {
    return showNodesButton;
  }

  /**
   * The method sets the CmdButton.
   * 
   * @param showNodesButton the showNodesButton to set
   */
  public static void setShowNodesButton(CmdButton showNodesButton) {
    GeneralInternalInterfacePostp.showNodesButton = showNodesButton;
  }

  /**
   * The method return the getShowElementsButton.
   * 
   * @return the showElementsButton
   */
  public static CmdButton getShowElementsButton() {
    return showElementsButton;
  }

  /**
   * The method sets the CmdButton.
   * 
   * @param showElementsButton the showElementsButton to set
   */
  public static void setShowElementsButton(CmdButton showElementsButton) {
    GeneralInternalInterfacePostp.showElementsButton = showElementsButton;
  }

  /**
   * The method return the getShowDegenerationsButton.
   * 
   * @return the showDegenerationsButton
   */
  public static CmdButton getShowDegenerationsButton() {
    return showDegenerationsButton;
  }

  /**
   * The method sets the CmdButton.
   * 
   * @param showDegenerationsButton the showDegenerationsButton to set
   */
  public static void setShowDegenerationsButton(CmdButton showDegenerationsButton) {
    GeneralInternalInterfacePostp.showDegenerationsButton = showDegenerationsButton;
  }

  /**
   * The method return the getShowRestraintsButton.
   * 
   * @return the showRestraintsButton
   */
  public static CmdButton getShowRestraintsButton() {
    return showRestraintsButton;
  }

  /**
   * The method sets the CmdButton.
   * 
   * @param showRestraintsButton the showRestraintsButton to set
   */
  public static void setShowRestraintsButton(CmdButton showRestraintsButton) {
    GeneralInternalInterfacePostp.showRestraintsButton = showRestraintsButton;
  }

  /**
   * The method return the getShowLoadsButton.
   * 
   * @return the showLoadsButton
   */
  public static CmdButton getShowNodalLoadsButton() {
    return showNodalLoadsButton;
  }

  /**
   * The method sets the CmdButton.
   * 
   * @param showNodalLoadsButton the showLoadsButton to set
   */
  public static void setShowNodalLoadsButton(CmdButton showNodalLoadsButton) {
    GeneralInternalInterfacePostp.showNodalLoadsButton = showNodalLoadsButton;
  }

  /**
   * The method return the getShowLoadsButton.
   * 
   * @return the showElementLoadsButton
   */
  public static CmdButton getShowElementLoadsButton() {
    return showElementLoadsButton;
  }

  /**
   * The method sets the CmdButton.
   * 
   * @param showElementLoadsButton the showLoadsButton to set
   */
  public static void setShowLoadsButton(CmdButton showElementLoadsButton) {
    GeneralInternalInterfacePostp.showElementLoadsButton = showElementLoadsButton;
  }

  /**
   * The method return the getShowNodesLabelButton.
   * 
   * @return the showNodesLabelButton
   */
  public static CmdButton getShowNodesLabelButton() {
    return showNodesLabelButton;
  }

  /**
   * The method sets the CmdButton.
   * 
   * @param showNodesLabelButton the showNodesLabelButton to set
   */
  public static void setShowNodesLabelButton(CmdButton showNodesLabelButton) {
    GeneralInternalInterfacePostp.showNodesLabelButton = showNodesLabelButton;
  }

  /**
   * The method return the getShowNodesCoordsButton.
   * 
   * @return the showNodesCoordsButton
   */
  public static CmdButton getShowNodesCoordsButton() {
    return showNodesCoordsButton;
  }

  /**
   * The method sets the CmdButton.
   * 
   * @param showNodesCoordsButton the showNodesCoordsButton to set
   */
  public static void setShowNodesCoordsButton(CmdButton showNodesCoordsButton) {
    GeneralInternalInterfacePostp.showNodesCoordsButton = showNodesCoordsButton;
  }

  /**
   * The method return the getShowElementsLabelsButton.
   * 
   * @return the showElementsLabelsButton
   */
  public static CmdButton getShowElementsLabelsButton() {
    return showElementsLabelsButton;
  }

  /**
   * The method sets the CmdButton.
   * 
   * @param showElementsLabelsButton the showElementsLabelsButton to set
   */
  public static void setShowElementsLabelsButton(CmdButton showElementsLabelsButton) {
    GeneralInternalInterfacePostp.showElementsLabelsButton = showElementsLabelsButton;
  }

  /**
   * The method return the getShowAllButton.
   * 
   * @return the showAllButton
   */
  public static CmdButton getShowAllButton() {
    return showAllButton;
  }

  /**
   * The method sets the CmdButton.
   * 
   * @param showAllButton the showAllButton to set
   */
  public static void setShowAllButton(CmdButton showAllButton) {
    GeneralInternalInterfacePostp.showAllButton = showAllButton;
  }

  /**
   * The method return the getShowDefaultButton.
   * 
   * @return the showDefaultButton
   */
  public static CmdButton getShowDefaultButton() {
    return showDefaultButton;
  }

  /**
   * The method sets the CmdButton.
   * 
   * @param showDefaultButton the showDefaultButton to set
   */
  public static void setShowDefaultButton(CmdButton showDefaultButton) {
    GeneralInternalInterfacePostp.showDefaultButton = showDefaultButton;
  }

  /**
   * The method return the getShowMeshButton.
   * 
   * @return the showMeshButton
   */
  public static CmdButton getShowMeshButton() {
    return showMeshButton;
  }

  /**
   * The method sets the CmdButton.
   * 
   * @param showMeshButton the showMeshButton to set
   */
  public static void setShowMeshButton(CmdButton showMeshButton) {
    GeneralInternalInterfacePostp.showMeshButton = showMeshButton;
  }

  /**
   * @return the step labels.
   */
  public String[] getStepLabels() {
    return stepLabels;
  }

  /**
   * @param stepLabels labels.
   */
  public void setStepLabels(String[] stepLabels) {
    this.stepLabels = stepLabels;
  }

  /**
   * @return halfEdgeModelList
   */
  public ArrayList<HalfEdgeDataStructure> getDataStructures() {
    return halfEdgeModelList;
  }

  /**
   * Return the HalfEdgeDataStructure.
   * 
   * @return the model the HalfEdgeDataStructure.
   */
  public HalfEdgeDataStructure getModel() {
    return model;
  }

  /**
   * @return itemBackgroundDefault
   */
  public static CmdCheckBoxMenu getItemBackgroundDefault() {
    return itemBackgroundDefault;
  }

  /**
   * @param itemBackgroundDefault BackgroundDefault
   */
  public static void setItemBackgroundDefault(CmdCheckBoxMenu itemBackgroundDefault) {
    GeneralInternalInterfacePostp.itemBackgroundDefault = itemBackgroundDefault;
  }

  /**
   * @return itemBackground
   */
  public static CmdCheckBoxMenu getItemBackground() {
    return itemBackground;
  }

  /**
   * @param itemBackground itemBackground
   */
  public static void setItemBackground(CmdCheckBoxMenu itemBackground) {
    GeneralInternalInterfacePostp.itemBackground = itemBackground;
  }

} // end of this class
