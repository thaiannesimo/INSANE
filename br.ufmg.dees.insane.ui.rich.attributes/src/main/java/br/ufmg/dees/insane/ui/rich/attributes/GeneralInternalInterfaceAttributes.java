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

package br.ufmg.dees.insane.ui.rich.attributes;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.geom.Rectangle2D;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Observable;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JMenu;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;
import javax.swing.event.InternalFrameEvent;
import javax.swing.event.InternalFrameListener;

import br.ufmg.dees.insane.analysismodel.Plane;
import br.ufmg.dees.insane.analysismodel.Plate;
import br.ufmg.dees.insane.commons.CmdButton;
import br.ufmg.dees.insane.commons.CmdMenu;
import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.command.ColorSettingsCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.CommandHolder;
import br.ufmg.dees.insane.commons.command.DrawingAreaSettingsCommand;
import br.ufmg.dees.insane.commons.command.HideSelectionCommand;
import br.ufmg.dees.insane.commons.command.LastZoomCommand;
import br.ufmg.dees.insane.commons.command.ListElementsCommand;
import br.ufmg.dees.insane.commons.command.ObjectsInfoCommand;
import br.ufmg.dees.insane.commons.command.RedrawCommand;
import br.ufmg.dees.insane.commons.command.SelectAllBarsCommand;
import br.ufmg.dees.insane.commons.command.SelectAllCommand;
import br.ufmg.dees.insane.commons.command.SelectAllEdgesCommand;
import br.ufmg.dees.insane.commons.command.SelectAllFacesCommand;
import br.ufmg.dees.insane.commons.command.SelectAllVerticesCommand;
import br.ufmg.dees.insane.commons.command.SelectByNameCommand;
import br.ufmg.dees.insane.commons.command.SelectClearCommand;
import br.ufmg.dees.insane.commons.command.SelectCommand;
import br.ufmg.dees.insane.commons.command.SelectLineCommand;
import br.ufmg.dees.insane.commons.command.SelectMouseCommand;
import br.ufmg.dees.insane.commons.command.SelectWindowCommand;
import br.ufmg.dees.insane.commons.command.SetMoveMouseCommand;
import br.ufmg.dees.insane.commons.command.SetPerspectiveSeCommand;
import br.ufmg.dees.insane.commons.command.SetPerspectiveSwCommand;
import br.ufmg.dees.insane.commons.command.SetPlanXyCommand;
import br.ufmg.dees.insane.commons.command.SetPlanXzCommand;
import br.ufmg.dees.insane.commons.command.SetPlanYzCommand;
import br.ufmg.dees.insane.commons.command.SetRotationMouseCommand;
import br.ufmg.dees.insane.commons.command.SetRotationXCommand;
import br.ufmg.dees.insane.commons.command.SetRotationYCommand;
import br.ufmg.dees.insane.commons.command.SetRotationZCommand;
import br.ufmg.dees.insane.commons.command.SetSelectBarCommand;
import br.ufmg.dees.insane.commons.command.SetSelectEdgeCommand;
import br.ufmg.dees.insane.commons.command.SetSelectFaceCommand;
import br.ufmg.dees.insane.commons.command.SetSelectVertexCommand;
import br.ufmg.dees.insane.commons.command.ShowAllCommand;
import br.ufmg.dees.insane.commons.command.ShowDistanceBetweenVerticesCommand;
import br.ufmg.dees.insane.commons.command.ShowEdgesAxisCommand;
import br.ufmg.dees.insane.commons.command.ShowEdgesLabelCommand;
import br.ufmg.dees.insane.commons.command.ShowFacesLabelCommand;
import br.ufmg.dees.insane.commons.command.ShowSelectionCommand;
import br.ufmg.dees.insane.commons.command.ShowVerticesCoordsCommand;
import br.ufmg.dees.insane.commons.command.ShowVerticesLabelCommand;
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
import br.ufmg.dees.insane.parser.combinations.PlaneStaticAnalysis;
import br.ufmg.dees.insane.ui.rich.attributes.controller.AttributesController;
import br.ufmg.dees.insane.ui.rich.attributes.view.AttributesView;
import br.ufmg.dees.insane.ui.rich.attributes.view.AttributesViewState;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.ChooseConstitutiveModelCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.CreateCrossSectionCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.CreateDiscontinuityCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.CreateEnrichmentCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.CreateMaterialCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.CreateSteelReinforcingBarsCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.ElementAttributesCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.ElementsAreaLoadsCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.ElementsConcentradedLoadsCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.ElementsDistributedLoadsCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.LoadCaseCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.LoadCombinationsCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.NodalLoadsCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.NodeAttributesCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.OpenAttributesCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.PopUpCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.SaveFileAsAttributesCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.SaveFileAttributesCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.SetDistributionFunctionCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.SettingsCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.ShowCrossSectionsCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.ShowElementLoadsCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.ShowNodalLoadsCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.VerifyDataConsistenceCommand;
import br.ufmg.dees.insane.ui.rich.attributes.view.command.VisibleLoadCombinationCommand;

/**
 * This class makes an Intenalframe for a Desktop.
 * 
 * @author Igor
 * @since 10 July 2011
 */
public class GeneralInternalInterfaceAttributes extends InternalInterfaceAttributes implements InternalFrameListener {

  private static final long serialVersionUID = 1L;
  private Locale currentLocale;
  private IView view = new AttributesView(this);
  private static DecimalField dcfAngIncr = new DecimalField();
  private ArrayList<HalfEdgeDataStructure> halfEdgeModelList;
  private GeneralInternalInterfaceAttributes intFrame = this;
  private NumberFormat numberFormat;

  // private Command cmdInformation = new NotImplementedCommand(this);

  // File Commands
  private Command cmdOpenMesh = new OpenAttributesCommand(this);
  private Command cmdSaveFile = new SaveFileAttributesCommand(this);
  private Command cmdSaveFileAs = new SaveFileAsAttributesCommand(this);
  private Command cmdClose; // = new CloseCommand(this);
  private Command cmdExit; // = new ExitCommand(this);

  // Windows Commands
  private Command cmdTileView; // = new TileViewCommand(this);
  private Command cmdCascadeView; // = new CascadeViewCommand(this);
  private Command cmdAddView; // = new NewViewCommand(this);
  private Command cmdModelsAndViews; // = new MeshModelListCommand(this);

  // View Commands
  private Command cmdPan = new SetMoveMouseCommand(this); // REVISAO:
                                                          // desconversado!
  private Command cmdZoom = new ZoomCommand(this);
  private Command cmdZoomIn = new ZoomInCommand(this);
  private Command cmdZoomOut = new ZoomOutCommand(this);
  // private Command cmdZoomWheel = new ZoomWheelCommand(this);
  private Command cmdZoomFit = new ZoomExtentsCommand(this);
  private Command cmdZoomAll = new ZoomAllCommand(this);
  private Command cmdLastZoom = new LastZoomCommand(this);
  private Command cmdRedraw = new RedrawCommand(this);
  private Command setScaleMouseCmd; // = new SetScaleMouseCommand(this);
  private Command setRotationMouseCmd = new SetRotationMouseCommand(this);
  private Command setSpinMouseCmd; // = new SetSpinMouseCommand(this);

  private Command cmdSetPlanXY = new SetPlanXyCommand(this);
  private Command cmdSetPlanXZ = new SetPlanXzCommand(this);
  private Command cmdSetPlanYZ = new SetPlanYzCommand(this);
  private Command cmdRotationX = new SetRotationXCommand(this);
  private Command cmdRotationY = new SetRotationYCommand(this);
  private Command cmdRotationZ = new SetRotationZCommand(this);
  private Command cmdPerspectiveSE = new SetPerspectiveSeCommand(this);
  private Command cmdPerspectiveSW = new SetPerspectiveSwCommand(this);
  private Command cmdHideSelected = new HideSelectionCommand(this);
  private Command cmdShowSelected = new ShowSelectionCommand(this);
  private Command cmdShowAll = new ShowAllCommand(this);

  // Select Commands
  private Command cmdSelectObj = new SelectMouseCommand(this);
  private Command cmdSelectByLine = new SelectLineCommand(this);
  private Command cmdSelectByWindow = new SelectWindowCommand(this);
  private Command cmdSelectByName = new SelectByNameCommand(this, true);
  private Command cmdSelectAllFaces = new SelectAllFacesCommand(this);
  private Command cmdSelectAllBars = new SelectAllBarsCommand(this);  
  private Command cmdSelectAllEdges = new SelectAllEdgesCommand(this);
  private Command cmdSelectAllVertex = new SelectAllVerticesCommand(this);
  private Command cmdSelectAll = new SelectAllCommand(this);
  private Command cmdSelectClear = new SelectClearCommand(this);
  private Command cmdSelectOnlyVertex = new SetSelectVertexCommand(this);
  private Command cmdSelectOnlyEdges = new SetSelectEdgeCommand(this);
  private Command cmdSelectOnlyBars = new SetSelectBarCommand(this);
  private Command cmdSelectOnlyFaces = new SetSelectFaceCommand(this);

  // Node Attribute Commands
  private Command cmdNodeAttributes = new NodeAttributesCommand(this, 0);
  private Command cmdRestraints = new NodeAttributesCommand(this, 0);
  private Command cmdSprings = new NodeAttributesCommand(this, 1);
  private Command cmdDsiplacement = new NodeAttributesCommand(this, 2);
  private Command cmdGFEMEnrichment = new NodeAttributesCommand(this, 3);
  private Command cmdNodalLoads = new NodalLoadsCommand(this);

  private Command cmdEnrichmentList = new CreateEnrichmentCommand(this);
  private Command cmdDiscontinuityList = new CreateDiscontinuityCommand(this);
  private Command cmdReinforcingBars = new CreateSteelReinforcingBarsCommand(this);
  
  // Adicionando o comando
  private Command cmdFunctions = new SetDistributionFunctionCommand(this);
  // Element Attribute Commands
  private Command cmdElementConcLoad = new ElementsConcentradedLoadsCommand(this);
  private Command cmdElementLineLoads = new ElementsDistributedLoadsCommand(this);
  private Command cmdElementDistAreaLoads = new ElementsAreaLoadsCommand(this);
  private Command cmdElAttributes = new ElementAttributesCommand(this, 0);
  private Command cmdTempChanges = new ElementAttributesCommand(this, 1);
  private Command cmdEndReleases = new ElementAttributesCommand(this, 2);
  private Command cmdPreStrains = new ElementAttributesCommand(this, 3);
  private Command cmdIniEqNodalForces = new ElementAttributesCommand(this, 4);

  // Inquiry Commands
  private Command cmdDistance = new ShowDistanceBetweenVerticesCommand(this);
  private Command cmdInquiry = new ObjectsInfoCommand(this, true);

  // Settings Commands
  private Command cmdSettings = new SettingsCommand(this);
  private Command cmdDrawingAreaSettings = new DrawingAreaSettingsCommand(this);
  private Command cmdGridSettings; // = new GridSettingsCommand(this);
  private Command cmdAxisSettings; // = new AxisSettingsCommand(this);
  private Command cmdColorsSettings = new ColorSettingsCommand(this, true);

  // Mesh Commands
  private Command cmdCrossSectionList = new CreateCrossSectionCommand(this);
  private Command cmdMaterialList = new CreateMaterialCommand(this);
  private Command cmdLoadCombinations = new LoadCombinationsCommand(this);
  private Command cmdLoadCases = new LoadCaseCommand(this);
  private Command cmdChooseLoadingsToShow = new VisibleLoadCombinationCommand(this);
  private Command cmdListElements = new ListElementsCommand(this);

  private Command cmdChooseConstitutiveModel = new ChooseConstitutiveModelCommand(this);

  private Command cmdCheckData = new VerifyDataConsistenceCommand(this);
  // private Command cmdExportFemModel = new ExportXMLCommand(intFrame);

  private Command showNodalLoadsCmd = new ShowNodalLoadsCommand(this);
  private Command showElementLoadsCmd = new ShowElementLoadsCommand(this);

  private Command cmdShowNodesLabels = new ShowVerticesLabelCommand(this);
  private Command cmdShowNodesCoords = new ShowVerticesCoordsCommand(this);
  private Command cmdShowEdgesLabels = new ShowEdgesLabelCommand(this);
  private Command cmdShowFacesLabels = new ShowFacesLabelCommand(this);
  private Command cmdShowElementsAxis = new ShowEdgesAxisCommand(this);
  private Command cmdShowElementsSection = new ShowCrossSectionsCommand(this);

  // Menu Itens

  // Menu File
  private static JMenu menuFile = new JMenu();
  private static CmdMenu itemOpen = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Open16.gif")));
  private static CmdMenu itemSave = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Save16.gif")));
  private static CmdMenu itemSaveAs = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SaveAs16.gif")));
  private static CmdMenu itemClose = new CmdMenu();
  private static CmdMenu itemPrint = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Print16.gif")));
  private static CmdMenu itemExit = new CmdMenu();

  // Menu Inquiry
  private static JMenu menuInquiry = new JMenu();
  private static CmdMenu itemInquiry = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Information24.gif")));
  private static CmdMenu itemDist = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Distance.gif")));
  private static CmdMenu itemListElements = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Report16.gif")));

  // Menu Window
  private static JMenu menuWindow = new JMenu();
  private static CmdMenu itemCascade = new CmdMenu();
  private static CmdMenu itemTile = new CmdMenu();

  // Menu Settings
  private static JMenu menuSettings = new JMenu();
  private static CmdMenu itemToolBars = new CmdMenu();
  private static CmdMenu itemShowAxis = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/AxisXYZ.gif")));
  private static CmdMenu itemGrid = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LimitsSettings.gif")));
  private static CmdMenu itemLimits = new CmdMenu();
  private static CmdMenu itemVEF = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SettingsVEF.gif")));
  private static CmdMenu itemColors = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Colors16.gif")));

  // Menu Edit
  private static JMenu menuEdit = new JMenu();
  private static CmdMenu itemUndo = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Undo16.gif")));
  private static CmdMenu itemRedo = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redo16.gif")));
  private static CmdMenu itemCut = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Cut16.gif")));
  private static CmdMenu itemCopy = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Copy16.gif")));
  private static CmdMenu itemPaste = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Paste16.gif")));

  // Menu Select
  private static JMenu menuSelect = new JMenu();
  private static CmdMenu itemSelect = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Selection.gif")));
  private static CmdMenu itemSelectByLine = new CmdMenu();
  private static CmdMenu itemSelectByWindow = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionWindow.gif")));
  private static CmdMenu itemSelectByName = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectAllText16.gif")));
  private static CmdMenu itemSelAllVertex = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionAllV16.gif")));
  private static CmdMenu itemSelAllEdges = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionAllE16.gif")));
  private static CmdMenu itemSelAllBars = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RemoveElem.gif")));
  private static CmdMenu itemSelAllFaces = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionAllF16.gif")));
  private static CmdMenu itemSelAllBoundaries = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectBoundary.gif")));
  private static CmdMenu itemSelectAll = new CmdMenu();
  private static CmdMenu itemDeSelectAll = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionClear16.gif")));

  // Menu View
  private static JMenu menuView = new JMenu();
  private static CmdMenu itemAddView = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/AddView16.gif")));
  private static CmdMenu itemViews = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MdlView.gif")));

  private static CmdMenu itemShowSelected = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowSelection.gif")));
  private static CmdMenu itemHideSelected = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/HideSelection.gif")));
  private static CmdMenu itemShowAll = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowAll.gif")));
  private static CmdMenu itemChooseLoadingToShow = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/VisibleLoadComb.gif")));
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
  private static CmdMenu itemLastZoom = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomPrevious16.gif")));
  private static CmdMenu itemRedraw = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redraw16.gif")));
  private static CmdMenu itemPan = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PanOpenIcon.gif")));
  private static CmdMenu itemScale = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ScaleIcon.gif")));
  private static CmdMenu itemSpin = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SpinIcon.gif")));
  private static CmdMenu itemRotation = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateIcon.gif")));

  private static CmdMenu itemXYPlan = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-XY.gif")));
  private static CmdMenu itemXZPlan = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-XZ.gif")));
  private static CmdMenu itemYZPlan = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-YZ.gif")));
  private static CmdMenu itemPerspectSE = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Iso-SE.gif")));
  private static CmdMenu itemPerspectSW = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Iso-SW.gif")));
  private static CmdMenu itemRotationX = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateX.gif")));
  private static CmdMenu itemRotationY = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateY.gif")));
  private static CmdMenu itemRotationZ = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateZ.gif")));

  // Menu Model
  private static JMenu menuModel = new JMenu();
  private static CmdMenu itemListData = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Report16.gif")));
  private static CmdMenu itemCheckData = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Settings16.gif")));
  private static CmdMenu itemExportFEM = new CmdMenu();
  private static CmdMenu itemSetConstitutiveModel = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Db.png")));
  private static CmdMenu itemModelEnrList = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/FormElement.gif")));
  private static CmdMenu itemDiscontinuityList = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/FaceDSelection.gif")));
  private static CmdMenu itemReinforcingBars = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Elemento16.gif")));

  // Menu Node
  private static JMenu menuNode = new JMenu();
  private static CmdMenu itemNodeAttributes = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/NodeParameters16.gif")));
  private static CmdMenu itemNodeRestraints = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Restraint16.gif")));
  private static CmdMenu itemNodeSprings = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Spring16.gif")));
  private static CmdMenu itemNodeDisplacement = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Displace16.gif")));
  private static CmdMenu itemNodeGFEMEnrichment = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/TensorElement.gif")));

  // Menu Element
  private static JMenu menuElement = new JMenu();
  private static CmdMenu itemElemAttr = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ElmAttributes16.gif")));
  private static CmdMenu itemModelMatList = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Material.gif")));
  private static CmdMenu itemModelSecList = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Section.gif")));
  private static CmdMenu itemElemEndReleases = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Liberation16.gif")));
  private static CmdMenu itemElemTempChanges = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/TempChange16.gif")));
  private static CmdMenu itemElemPreStrains = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PreStrains16.gif")));
  private static CmdMenu itemElemIniEqNForce = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/IniEqForce16.gif")));

  // Menu Loads
  private static JMenu menuLoads = new JMenu();
  private static CmdMenu itemLoadCombinations = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadComb16.gif")));
  private static CmdMenu itemLoadCases = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadCase.gif")));
  private static CmdMenu itemNodalLoads = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadNC16.gif")));
  private static CmdMenu itemElemPtLoads = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadEC16.gif")));
  private static CmdMenu itemElemLineLoads = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadED16.gif")));
  private static CmdMenu itemElemDistAreaLoads = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadSup16.gif")));

  // ToolBars Butons

  // ToolBar File
  private static JToolBar fileToolBar = new JToolBar();
  private static CmdButton btnOpen = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Open16.gif")));
  private static CmdButton btnSave = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Save16.gif")));
  private static CmdButton btnSaveAs = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SaveAs16.gif")));
  private static CmdButton btnUndo = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Undo16.gif")));
  private static CmdButton btnRedo = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redo16.gif")));

  // ToolBar Zoom
  private static JToolBar zoomToolBar = new JToolBar();
  private static CmdButton btnZoomExtents = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomExtents16.gif")));
  private static CmdButton btnZoom = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Zoom16.gif")));
  private static CmdButton btnZoomIn = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomIn16.gif")));
  private static CmdButton btnZoomOut = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomOut16.gif")));
  private static CmdButton btnZoomAll = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomAll16.gif")));
  private static CmdButton btnZoomPrevious = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomPrevious16.gif")));
  private static CmdButton btnRedraw = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redraw16.gif")));

  // ToolBar Mouse Motion
  private static JToolBar mouseToolBar = new JToolBar();
  private static CmdButton btnPan = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PanOpenIcon.gif")));
  private static CmdButton btnScale = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ScaleIcon.gif")));
  private static CmdButton btnSpin = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SpinIcon.gif")));
  private static CmdButton btnRotation = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateIcon.gif")));

  // ToolBar View
  private static JToolBar viewToolBar = new JToolBar();
  private static CmdButton btnAddView = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/AddView16.gif")));
  private static CmdButton btnMdlViews = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MdlView.gif")));
  private static CmdButton btnXY = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-XY.gif")));
  private static CmdButton btnXZ = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-XZ.gif")));
  private static CmdButton btnYZ = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-YZ.gif")));
  private static CmdButton btnIsoSE = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Iso-SE.gif")));
  private static CmdButton btnIsoSW = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Iso-SW.gif")));
  private static CmdButton btnRotationX = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateX.gif")));
  private static CmdButton btnRotationY = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateY.gif")));
  private static CmdButton btnRotationZ = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateZ.gif")));

  // ToolBar Select
  private static JToolBar selectToolBar = new JToolBar();
  private static CmdButton btnSelect = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Selection.gif")));
  private static CmdButton btnSelectVertex = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionV16.gif")));
  private static CmdButton btnSelectEdge = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionE16.gif")));
  private static CmdButton btnSelectBar = new CmdButton(
	      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionE16.gif")));
  private static CmdButton btnSelectFace = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionF16.gif")));
  private static CmdButton btnSelectBoundary = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectBoundary.gif")));
  private static CmdButton btnSelectClear = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionClear16.gif")));

  // ToolBar Inquiry
  private static JToolBar inquiryToolBar = new JToolBar();
  private static CmdButton btnDistance = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Distance.gif")));
  private static CmdButton btnListObject = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Information24.gif")));

  // ToolBar Settings
  private static JToolBar settingsToolBar = new JToolBar();
  private static CmdButton btnAxis = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/AxisXYZ.gif")));
  private static CmdButton btnVEF = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SettingsVEF.gif")));
  private static CmdButton btnColors = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Colors16.gif")));

  private static JToolBar nodeToolBar = new JToolBar();
  private static CmdButton btnNodeAttributes = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/NodeParameters16.gif")));
  private static CmdButton btnNodeRestraints = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Restraint16.gif")));
  private static CmdButton btnNodeSprings = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Spring16.gif")));
  private static CmdButton btnNodeDisplacement = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Displace16.gif")));
  private static CmdButton btnNodeGFEMEnrichment = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/TensorElement.gif")));

  private static JToolBar elmToolBar = new JToolBar();
  private static CmdButton btnElmAttributes = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ElmAttributes16.gif")));
  private static CmdButton btnEndReleases = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Liberation16.gif")));
  private static CmdButton btnTempChanges = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/TempChange16.gif")));
  private static CmdButton btnPreStrains = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PreStrains16.gif")));
  private static CmdButton btnIniEqNForce = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/IniEqForce16.gif")));

  private static JToolBar loadsToolBar = new JToolBar();
  private static CmdButton btnLoadCombinations = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadComb16.gif")));
  private static CmdButton btnLoadCases = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadCase.gif")));
  private static CmdButton btnNodalLoads = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadNC16.gif")));
  private static CmdButton btnElemPtLoads = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadEC16.gif")));
  private static CmdButton btnElemLineLoads = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadED16.gif")));
  private static CmdButton btnElemDistAreaLoads = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadSup16.gif")));

  private static JToolBar secmatToolBar = new JToolBar();
  private static CmdButton btnSectionList = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Section.gif")));
  private static CmdButton btnMaterialList = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Material.gif")));
  private static CmdButton btnfunctions = new CmdButton(" F");

  private static JToolBar modelToolBar = new JToolBar();
  private static CmdButton btnCheckData = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Settings16.gif")));
  private static CmdButton btnExportXMLFem = new CmdButton("E");
  private static CmdButton btnSetConstitutiveModel = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Db.png")));
  private static CmdButton btnEnrichmentList = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/FormElement.gif")));
  private static CmdButton btnDiscontinuityList = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/FaceDSelection.gif")));
  private static CmdButton btnReinforcingBars = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Elemento16.gif")));

  // ToolBar OnOff
  private static JToolBar onOffToolBar = new JToolBar();
  private static CmdButton showElementLoadsButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowElementLoad.gif")));
  private static CmdButton showNodalLoadsButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowNodalLoad.gif")));
  private static CmdButton btnChooseLoadingsToShow = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/VisibleLoadComb.gif")));

  // ToolBar Show
  private static JToolBar showToolBar = new JToolBar();
  private static CmdButton showNodesLabelButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowNodesLabel.gif")));
  private static CmdButton showNodesCoordsButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowNodesCoord.gif")));
  private static CmdButton showElementsLabelsButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowElementLabel.gif")));
  private static CmdButton showElementsAxisButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/AxisXYZ.gif")));
  private static CmdButton showElementsSectionButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SectionList.gif")));
  private static CmdButton btnShowSelected = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowSelection.gif")));
  private static CmdButton btnShowAll = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowAll.gif")));
  private static CmdButton btnHideSelected = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/HideSelection.gif")));
  private String[] stepLabels;

  /**
   * The constructor method. <br>
   * Calls the setInitialInterface() method throwing an exception.
   */
  public GeneralInternalInterfaceAttributes() {
    try {
      init();
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  /**
   * @return the internal interface label's.
   */
  public String getLabel() {
    return "InternalInterfaceAttributes";
  }

  /**
   * Initializes the internal frame.
   * 
   * @throws Exception The txt
   */
  private void init() throws Exception {
    setUpFormat();
    this.setFonts();
    this.setMaximizable(true);
    this.setClosable(true);
    this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    this.getContentPane().setLayout(new BorderLayout());

    this.getDrawArea().setLayout(new GridLayout());
    this.getDrawArea().setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    this.getDrawArea().add(((IView) this.view).getDrawingArea(), BorderLayout.CENTER);
    this.getContentPane().add(this.getDrawArea(), BorderLayout.CENTER);
    this.addInternalFrameListener(this);
    this.setInitialInterface();
  }

  /** Sets the initial Interface. */
  public void setInitialInterface() {
    ((AttributesView) view).getDrawingArea().repaint();
    this.getDrawArea().removeAll();
    this.getDrawArea().add(((AttributesView) view).getDrawingArea(), BorderLayout.CENTER);
    ((AttributesView) view).getDrawingArea().removeAllCommands();
    ((AttributesView) view).getDrawingArea().setCursor();
    ((AttributesView) view).getDrawingArea().setClickedCommand(new SelectCommand(this));
    this.getDrawArea().repaint();
    this.getDrawArea().updateUI();
    this.repaint();

    // Setting visible the defaut load combination
    if (!((AttributesViewState) ((IView) this.view).getViewState()).getVisibleLoads().containsKey("LoadCombination1")) {
      ((AttributesViewState) ((IView) this.view).getViewState()).getVisibleLoads().put("LoadCombination1",
          new ArrayList<String>());
      ((AttributesViewState) ((IView) this.view).getViewState()).setVisibleLoadCombination("LoadCombination1");
    }

  }

  /**
   * Sets the coordinates to the status bar.
   * 
   * @param x The String x
   * @param y The String y
   */
  public void setCoord(String x, String y) {
    NumberFormat nf = (DecimalFormat) NumberFormat.getNumberInstance(Locale.UK);
    nf.setMaximumFractionDigits(2);
    nf.setMinimumFractionDigits(2);
    nf.setMaximumIntegerDigits(3);
    nf.setMinimumIntegerDigits(1);

    InsaneInterface owner = ((InsaneInterface) this.getOwner());
    owner.setCoord("X= " + x, " |  Y= " + y, " |  Z= ");
  }

  /**
   * The method sets the Model.
   * 
   * @param model The Model to be set.
   */
  public void setModel(HalfEdgeDataStructure model) {

    for (int i = 0; i < model.getVerticesList().size(); i++) {
      model.getVerticesList().get(i).setId((i + 1) + "");
    }
    if (this.getCombinable().getAnalysisModel() instanceof Plane
        || this.getCombinable().getAnalysisModel() instanceof Plate) {
      for (int i = 0; i < model.getEdgesList().size(); i++) {
        model.getEdgesList().get(i).setId((i + 1) + "");
      }
      for (int i = 0; i < model.getFacesList().size(); i++) {
        model.getFacesList().get(i).setIndex("E" + (i + 1) + "");
      }
    } else {
      for (int i = 0; i < model.getEdgesList().size(); i++) {
        model.getEdgesList().get(i).setId("E" + (i + 1) + "");
      }
    }

    this.halfEdgeModelList = new ArrayList<HalfEdgeDataStructure>();
    this.halfEdgeModelList.add(model);

    ((AttributesController) ((AttributesView) this.view).getController()).setIntFrame(this);
    ((AttributesController) ((AttributesView) this.view).getController()).setModel(model);
    ((AttributesController) ((AttributesView) this.view).getController()).setVertices(model.getVerticesList());
    ((AttributesController) ((AttributesView) this.view).getController()).setView(((AttributesView) this.view));
    ((AttributesController) ((AttributesView) this.view).getController()).init();

    ((AttributesView) this.view).getDrawingArea().setRightClickedCommand(new PopUpCommand(this));
    ((AttributesView) this.view).getDrawingArea().setClickedCommand(new SelectCommand(this));
    ((AttributesView) this.view).getDrawingArea().setWheelCommand(new ZoomWheelCommand(this));

    ((AttributesView) this.view).getDrawingArea().setSnapOn(false);
    ((AttributesView) this.view).getDrawingArea()
        .setGridColor(((AttributesView) this.view).getViewState().getGridColor());
    ((AttributesView) this.view).getDrawingArea().setGridOn(false);

    ((AttributesView) this.view).getDrawingArea()
        .setBackground(((AttributesView) this.view).getViewState().getBgcolor());
    ((AttributesView) this.view).getController().compose();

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
    ((AttributesView) this.view).getController().fit();
    ((AttributesView) this.view).getController().compose();
    ((AttributesView) this.view).getDrawingArea().display();

    setDefault();
  }

  /**
   * sets Defaults.
   */
  public void setDefault() {
    ((AttributesViewState) ((AttributesView) this.view).getViewState()).getFaceVisualizable().setIsOn(true);
    ((AttributesViewState) ((AttributesView) this.view).getViewState()).getEdgeVisualizable().setIsOn(true);
    ((AttributesViewState) ((AttributesView) this.view).getViewState()).getVertexVisualizable().setIsOn(true);
    ((AttributesViewState) ((AttributesView) this.view).getViewState()).getRestraintsVisualizable().setIsOn(true);
    ((AttributesViewState) ((AttributesView) this.view).getViewState()).getSpringsVisualizable().setIsOn(true);
    ((AttributesViewState) ((AttributesView) this.view).getViewState()).getPreDispVisualizable().setIsOn(true);
    ((AttributesViewState) ((AttributesView) this.view).getViewState()).getReleasesVisualizable().setIsOn(true);
    ((AttributesViewState) ((AttributesView) this.view).getViewState()).getTemperatureVisualizable().setIsOn(true);
    ((AttributesViewState) ((AttributesView) this.view).getViewState()).getPreStrainVisualizable().setIsOn(true);
    ((AttributesViewState) ((AttributesView) this.view).getViewState()).getNodalLoadVisualizable().setIsOn(true);
    ((AttributesViewState) ((AttributesView) this.view).getViewState()).getElementLoadVisualizable().setIsOn(true);
  }

  /**
   * Gets the Geometric Model.
   * 
   * @return MeshPrepModel
   */
  public HalfEdgeDataStructure getModel() {
    return ((AttributesController) ((AttributesView) this.getView()).getController()).getModel();
  }

  /**
   * Returns the current controller.
   * 
   * @return The current controller.
   */
  public AttributesController getController() {
    return (AttributesController) ((AttributesView) this.getView()).getController();
  }

  @Override
  public void update(Observable arg0, Object arg1) {
    ((IView) this.getView()).getDrawingArea().recompose();
    // this.getModel().setIsModified(true);
    // this.setTitle("<+> " + ((IViewJOGL)
    // this.view).getControllerJOGL().getModel().getId() + " - " +
    // this.getName());
  }

  /**
   * Return the name of the internal frame.
   * 
   * @return this.getName()
   */
  public String getIntFrameName() {
    return this.getName();
  }

  @Override
  public int getModule() {
    return InsaneConstants.MODULE_ATTRIBUTES;
  }

  @Override
  public ArrayList<JMenu> getMenuList() {

    ArrayList<JMenu> menus = new ArrayList<JMenu>();

    menus.add(getMenuEdit());
    menus.add(getMenuView());
    menus.add(getMenuSelect());
    menus.add(getMenuSettings());
    menus.add(getMenuModel());
    menus.add(getMenuNode());
    menus.add(getMenuElement());
    menus.add(getMenuWindow());

    ((IView) this.getView()).getDrawingArea().removeAllCommands();
    this.setMenuFile();
    this.setStateButtons();

    return menus;
  }

  @Override
  public ArrayList<JToolBar> getNorthToolBarList() {

    ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();

    tbs.add(getToolBarFile());
    tbs.add(getToolBarSettings());
    tbs.add(getToolBarSecMat());
    tbs.add(getToolBarLoads());
    tbs.add(getToolBarNode());
    tbs.add(getToolBarElement());
    tbs.add(getToolBarModel());

    return tbs;
  }

  @Override
  public ArrayList<JToolBar> getEastToolBarList() {
    ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();
    tbs.add(getToolBarZoom());
    tbs.add(getToolBarView());
    tbs.add(getToolBarMouse());
    return tbs;
  }

  @Override
  public ArrayList<JToolBar> getWestToolBarList() {
    ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();
    tbs.add(getToolBarSelect());
    tbs.add(getToolBarInquiry());
    tbs.add(getToolBarOnOff());
    tbs.add(getToolBarShowHideObjects());
    return tbs;
  }

  /** Makes the File menu with its components. */
  private void setMenuFile() {
    InsaneInterface frame = (InsaneInterface) this.getOwner();
    frame.getItemSave().setCommand(cmdSaveFile);
    frame.getItemSaveAs().setCommand(cmdSaveFileAs);
    frame.getItemClose().setCommand(cmdClose);
    frame.getItemExit().setCommand(cmdExit);
    frame.getItemOpenMesh().setCommand(cmdOpenMesh);
  }

  @Override
  public void setStateUndoRedo() {
    InsaneInterface frame = ((InsaneInterface) this.getOwner());

    int contUndo = frame.getUndoCmd().getUndoList().size();
    if (contUndo == 0) {
      itemUndo.setEnabled(false);
      btnUndo.setEnabled(false);
    } else {
      itemUndo.setEnabled(true);
      btnUndo.setEnabled(true);
    }

    int contRedo = frame.getRedoCmd().getRedoList().size();
    if (contRedo == 0) {
      itemRedo.setEnabled(false);
      btnRedo.setEnabled(false);
    } else {
      itemRedo.setEnabled(true);
      btnRedo.setEnabled(true);
    }
  }

  /** Sets the state of the buttons Grid / Snap / Keyboard. */
  private void setStateButtons() {
    InsaneInterface frame = (InsaneInterface) this.getOwner();
    frame.getStatusBar().enableStateButtons();
    frame.getStatusBar().setStateButtons();
    frame.getStatusBar().getKeyBoardButton().setEnabled(true); // REVISAO:
                                                               // false --> true
    frame.getStatusBar().getKeyBoardButton().setSelected(false);
  }

  @Override
  public void setAllLabels(Locale currentLoc) {
    this.currentLocale = currentLoc;
    ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.UiRichPrep", currentLocale);

    this.setTitle(bundle.getString("attributes") + ": " + this.getModelName());

    // Menu File
    menuFile.setText(bundle.getString("uiMnuFile"));
    itemOpen.setText(bundle.getString("uiOpen"));
    itemSave.setText(bundle.getString("uiSave"));
    itemSaveAs.setText(bundle.getString("uiSave As"));
    itemClose.setText(bundle.getString("uiClose"));
    itemPrint.setText(bundle.getString("uiPrint"));
    itemExit.setText(bundle.getString("uiExit"));

    // Menu Inquiry
    menuInquiry.setText(bundle.getString("uiMnuInquiry"));

    itemInquiry.setText(bundle.getString("uiSelectElement"));
    btnListObject.setToolTipText(bundle.getString("uiSelectElement"));

    itemDist.setText(bundle.getString("uiDistance"));
    btnDistance.setToolTipText(bundle.getString("uiDistance"));

    itemListElements.setText(bundle.getString("uiPlanarSubdivision"));

    // Menu Node
    menuNode.setText(bundle.getString("uiFem_Node"));
    itemNodeAttributes.setText(bundle.getString("uiFem_NodeAtt"));
    itemNodeRestraints.setText(bundle.getString("uiFem_Restraints"));
    itemNodeSprings.setText(bundle.getString("uiFem_Spring"));
    itemNodeDisplacement.setText(bundle.getString("uiFem_PreDisplac"));
    itemNodeGFEMEnrichment.setText(bundle.getString("dlgNodeAttr_msg44"));

    nodeToolBar.setName(bundle.getString("uiFem_Node"));
    btnNodeAttributes.setToolTipText(bundle.getString("uiFem_NodeAtt"));
    btnNodeRestraints.setToolTipText(bundle.getString("uiFem_Restraints"));
    btnNodeSprings.setToolTipText(bundle.getString("uiFem_Spring"));
    btnNodeDisplacement.setToolTipText(bundle.getString("uiFem_PreDisplac"));
    btnNodeGFEMEnrichment.setToolTipText(bundle.getString("dlgNodeAttr_msg44"));

    // Menu Model
    menuModel.setText(bundle.getString("uiModel"));
    itemListData.setText(bundle.getString("uiModel_DataStructute"));
    itemCheckData.setText(bundle.getString("uiModel_CheckDate"));
    itemExportFEM.setText(bundle.getString("uiModel_ExportFEM"));
    itemSetConstitutiveModel.setText("Define constitutive model");
    itemModelEnrList.setText(bundle.getString("uiFem_EnrichmentList"));
    itemDiscontinuityList.setText("Create discontinuities");
    itemReinforcingBars.setText("Create steel reinforcing bars");

    btnCheckData.setToolTipText(bundle.getString("uiModel_CheckDate"));
    btnExportXMLFem.setToolTipText(bundle.getString("uiModel_ExportFEM"));
    btnSetConstitutiveModel.setToolTipText("Define constitutive model");
    btnEnrichmentList.setToolTipText(bundle.getString("uiFem_EnrichmentList"));
    btnDiscontinuityList.setToolTipText("Create discontinuities");
    btnReinforcingBars.setToolTipText("Create steel reinforcing bars");

    // Menu Element
    menuElement.setText(bundle.getString("uiFem_Element"));
    itemElemAttr.setText(bundle.getString("uiFem_ElemAtt"));
    itemModelMatList.setText(bundle.getString("uiFem_MaterialList"));
    itemModelSecList.setText(bundle.getString("uiFem_SectionList"));
    itemElemEndReleases.setText(bundle.getString("uiFem_EndReleases"));
    itemElemTempChanges.setText(bundle.getString("uiFem_TempChanges"));
    itemElemPreStrains.setText(bundle.getString("uiFem_PreStrains"));
    itemElemIniEqNForce.setText(bundle.getString("uiFem_IniEquiNodeForces"));

    elmToolBar.setName(bundle.getString("uiFem_Element"));
    btnElmAttributes.setToolTipText(bundle.getString("uiFem_ElemAtt"));
    btnEndReleases.setToolTipText(bundle.getString("uiFem_EndReleases"));
    btnTempChanges.setToolTipText(bundle.getString("uiFem_TempChanges"));
    btnPreStrains.setToolTipText(bundle.getString("uiFem_PreStrains"));
    btnIniEqNForce.setToolTipText(bundle.getString("uiFem_IniEquiNodeForces"));

    // ToolBar Section/Material
    secmatToolBar.setName(bundle.getString("uiSecMatToolBar"));
    btnMaterialList.setToolTipText(bundle.getString("uiFem_MaterialList"));
    btnSectionList.setToolTipText(bundle.getString("uiFem_SectionList"));

    // Menu Loads
    menuLoads.setText(bundle.getString("uiFem_Load"));
    itemLoadCombinations.setText(bundle.getString("uiFem_Combin"));
    /**************************************************************/
    itemLoadCases.setText("Set load cases");
    /**************************************************************/
    itemNodalLoads.setText(bundle.getString("uiFem_NForces"));
    if (this.getCombinable().getAnalysisModel() instanceof Plane
        || this.getCombinable().getAnalysisModel() instanceof Plate) {
      itemElemPtLoads.setText(bundle.getString("uiFem_PECForces"));
      itemElemLineLoads.setText(bundle.getString("uiFem_PEDForces"));
    } else {
      itemElemPtLoads.setText(bundle.getString("uiFem_ECForces"));
      itemElemLineLoads.setText(bundle.getString("uiFem_EDForces"));
    }
    itemElemDistAreaLoads.setText(bundle.getString("uiFem_ESForces"));

    loadsToolBar.setName(bundle.getString("uiFem_Load"));
    btnLoadCombinations.setToolTipText(bundle.getString("uiFem_Combin"));
    /**************************************************************/
    btnLoadCases.setToolTipText("Set load cases");
    /**************************************************************/
    btnNodalLoads.setToolTipText(bundle.getString("uiFem_NForces"));
    if (this.getCombinable().getAnalysisModel() instanceof Plane
        || this.getCombinable().getAnalysisModel() instanceof Plate) {
      btnElemPtLoads.setToolTipText(bundle.getString("uiFem_PECForces"));
      btnElemLineLoads.setToolTipText(bundle.getString("uiFem_PEDForces"));
    } else {
      btnElemPtLoads.setToolTipText(bundle.getString("uiFem_ECForces"));
      btnElemLineLoads.setToolTipText(bundle.getString("uiFem_EDForces"));
    }
    btnElemDistAreaLoads.setToolTipText(bundle.getString("uiFem_ESForces"));

    // Menu Window
    menuWindow.setText(bundle.getString("uiMnuWindow"));
    itemCascade.setText(bundle.getString("uiCascade"));
    itemTile.setText(bundle.getString("uiTile"));

    // Menu Settings
    menuSettings.setText(bundle.getString("uiMnuSettings"));

    itemShowAxis.setText(bundle.getString("uiShowAxis"));
    btnAxis.setToolTipText(bundle.getString("uiShowAxis"));

    itemToolBars.setText(bundle.getString("uiToolBars"));
    itemGrid.setText(bundle.getString("uiGridSpacing"));
    itemLimits.setText(bundle.getString("uiDrawingArea"));

    itemVEF.setText(bundle.getString("uiVEF"));
    btnVEF.setToolTipText(bundle.getString("uiVEF"));

    itemColors.setText(bundle.getString("uiColors"));
    btnColors.setToolTipText(bundle.getString("uiColors"));

    // Menu Edit
    menuEdit.setText(bundle.getString("uiMnuEdit"));
    itemUndo.setText(bundle.getString("uiUndo"));
    itemRedo.setText(bundle.getString("uiRedo"));
    itemCut.setText(bundle.getString("uiCut"));
    itemCopy.setText(bundle.getString("uiCopy"));
    itemPaste.setText(bundle.getString("uiPaste"));
    itemUndo.setText(bundle.getString("uiUndo"));
    btnUndo.setToolTipText(bundle.getString("uiUndo"));
    itemRedo.setText(bundle.getString("uiRedo"));
    btnRedo.setToolTipText(bundle.getString("uiRedo"));

    // Menu Select
    menuSelect.setText(bundle.getString("uiMnuSelect"));
    itemSelect.setText(bundle.getString("uiSelect"));
    itemSelectByLine.setText(bundle.getString("uiSelectByLine"));
    itemSelectByWindow.setText(bundle.getString("uiSelectByWindow"));
    itemSelectByName.setText(bundle.getString("uiSelectByName"));
    itemSelectAll.setText(bundle.getString("uiSelectAll"));
    itemDeSelectAll.setText(bundle.getString("uiUnselectAll"));
    itemSelAllVertex.setText(bundle.getString("uiSelectAllNodes"));
    if (this.getCombinable().getAnalysisModel() instanceof Plane || this.getCombinable().getAnalysisModel() instanceof Plate) {
      itemSelAllEdges.setText("All edges");
    } else {
      itemSelAllEdges.setText(bundle.getString("uiSelectAllBarElem"));
    }
    itemSelAllBars.setText("All bar elements");
    itemSelAllFaces.setText(bundle.getString("uiSelectAllParElem"));
    itemSelAllBoundaries.setText(bundle.getString("uiSelectAllBoundary"));

    selectToolBar.setName(bundle.getString("uiSelectToolBar"));
    btnSelect.setToolTipText(bundle.getString("uiMnuSelect"));
    btnSelectVertex.setToolTipText(bundle.getString("cmdSelect_msg23"));
    btnSelectEdge.setToolTipText(bundle.getString("cmdSelect_msg24"));
    btnSelectBar.setToolTipText("Select only bar element");
    btnSelectFace.setToolTipText(bundle.getString("cmdSelect_msg25"));
    btnSelectBoundary.setToolTipText(bundle.getString("cmdSelect_msg29"));
    btnSelectClear.setToolTipText(bundle.getString("uiUnselectAll"));

    // Menu View
    menuView.setText(bundle.getString("uiMnuView"));
    itemAddView.setText(bundle.getString("uiAddView"));
    btnAddView.setToolTipText(bundle.getString("uiAddView"));

    itemViews.setText(bundle.getString("uiModelsAndViews"));
    btnMdlViews.setToolTipText(bundle.getString("uiModelsAndViews"));

    itemShowSelected.setText(bundle.getString("uiShowSelected"));
    btnShowSelected.setToolTipText(bundle.getString("uiShowSelected"));

    itemHideSelected.setText(bundle.getString("uiHideSelected"));
    btnHideSelected.setToolTipText(bundle.getString("uiHideSelected"));

    itemShowAll.setText(bundle.getString("uiShowAll"));
    btnShowAll.setToolTipText(bundle.getString("uiShowAll"));

    itemWindow.setText(bundle.getString("uiWindow"));
    btnZoom.setToolTipText(bundle.getString("uiWindow"));

    itemZoomIn.setText(bundle.getString("uiIn"));
    btnZoomIn.setToolTipText(bundle.getString("uiIn"));

    itemZoomOut.setText(bundle.getString("uiOut"));
    btnZoomOut.setToolTipText(bundle.getString("uiOut"));

    itemExtents.setText(bundle.getString("uiExtents"));
    btnZoomExtents.setToolTipText(bundle.getString("uiExtents"));

    itemAll.setText(bundle.getString("uiAll"));
    btnZoomAll.setToolTipText(bundle.getString("uiAll"));

    itemLastZoom.setText(bundle.getString("uiLast"));
    btnZoomPrevious.setToolTipText(bundle.getString("uiLast"));

    itemRedraw.setText(bundle.getString("uiRedraw"));
    btnRedraw.setToolTipText(bundle.getString("uiRedraw"));

    itemPan.setText(bundle.getString("uiPan"));
    btnPan.setToolTipText(bundle.getString("uiPan"));

    itemScale.setText(bundle.getString("uiViewScale"));
    btnScale.setToolTipText(bundle.getString("uiViewScale"));

    itemSpin.setText(bundle.getString("uiViewSpin"));
    btnSpin.setToolTipText(bundle.getString("uiViewSpin"));

    itemRotation.setText(bundle.getString("uiViewRotation"));
    btnRotation.setToolTipText(bundle.getString("uiViewRotation"));

    itemXYPlan.setText(bundle.getString("uiProjectionXY"));
    btnXY.setToolTipText(bundle.getString("uiProjectionXY"));

    itemXZPlan.setText(bundle.getString("uiProjectionXZ"));
    btnXZ.setToolTipText(bundle.getString("uiProjectionXZ"));

    itemYZPlan.setText(bundle.getString("uiProjectionYZ"));
    btnYZ.setToolTipText(bundle.getString("uiProjectionYZ"));

    itemPerspectSE.setText(bundle.getString("uiIsometricSEView"));
    itemPerspectSW.setText(bundle.getString("uiIsometricSEView"));
    btnIsoSE.setToolTipText(bundle.getString("uiIsometricSEView"));
    btnIsoSW.setToolTipText(bundle.getString("uiIsometricSWView"));

    itemRotationX.setText(bundle.getString("uiRotateinXaxis"));
    btnRotationX.setToolTipText(bundle.getString("uiRotateinXaxis"));

    itemRotationY.setText(bundle.getString("uiRotateinYaxis"));
    btnRotationY.setToolTipText(bundle.getString("uiRotateinYaxis"));

    itemRotationZ.setText(bundle.getString("uiRotateinZaxis"));
    btnRotationZ.setToolTipText(bundle.getString("uiRotateinZaxis"));

    showNodesLabelButton.setToolTipText(bundle.getString("uiShowNodeLabels"));
    showNodesCoordsButton.setToolTipText(bundle.getString("uiShowNodeCoords"));
    showElementsLabelsButton.setToolTipText(bundle.getString("uiShowElementCoords"));
    showElementsAxisButton.setToolTipText(bundle.getString("uiShowAxisCoords"));
    showElementsSectionButton.setToolTipText(bundle.getString("uiShowSectionId"));

  }

  @Override
  public void actionPerformed(ActionEvent evt) {
    CommandHolder obj = (CommandHolder) evt.getSource();
    obj.getCommand().execute();
  }

  /**
   * Makes the Window menu with its components.
   * 
   * @return menuWindow
   */
  private JMenu getMenuWindow() {
    menuWindow.removeAll();
    menuWindow.setMnemonic(KeyEvent.VK_W);

    menuWindow.add(itemCascade);
    itemCascade.setCommand(cmdCascadeView);
    itemCascade.addActionListener(this);
    itemCascade.setMnemonic(KeyEvent.VK_C);
    itemCascade.setEnabled(false);

    menuWindow.add(itemTile);
    itemTile.setCommand(cmdTileView);
    itemTile.addActionListener(this);
    itemTile.setMnemonic(KeyEvent.VK_T);
    itemTile.setEnabled(false);

    return menuWindow;
  }

  // ***************************************************************************

  /**
   * Makes the Settings menu with its components.
   * 
   * @return menuSettings
   */
  private JMenu getMenuSettings() {
    menuSettings.removeAll();
    menuSettings.setMnemonic(KeyEvent.VK_S);

    menuSettings.add(itemShowAxis);
    itemShowAxis.removeListeners();
    itemShowAxis.setCommand(cmdAxisSettings);
    itemShowAxis.addActionListener(this);
    itemShowAxis.setEnabled(false);

    menuSettings.add(itemVEF);
    itemVEF.removeListeners();
    itemVEF.setCommand(cmdSettings);
    itemVEF.addActionListener(this);

    menuSettings.add(itemColors);
    itemColors.removeListeners();
    itemColors.setCommand(cmdColorsSettings);
    itemColors.addActionListener(this);

    menuSettings.addSeparator();

    menuSettings.add(itemLimits);
    itemLimits.removeListeners();
    itemLimits.setCommand(cmdDrawingAreaSettings);
    itemLimits.addActionListener(this);

    menuSettings.add(itemGrid);
    itemGrid.removeListeners();
    itemGrid.setCommand(cmdGridSettings);
    itemGrid.addActionListener(this);
    itemGrid.setEnabled(false);

    return menuSettings;
  }

  // ***************************************************************************

  /**
   * Makes the View menu with its components.
   * 
   * @return menuView
   */
  private JMenu getMenuView() {
    menuView.removeAll();
    menuView.setMnemonic(KeyEvent.VK_V);

    menuView.add(itemAddView);
    itemAddView.removeListeners();
    itemAddView.setCommand(cmdAddView);
    itemAddView.addActionListener(this);
    itemAddView.setEnabled(false);

    menuView.add(itemViews);
    itemViews.removeListeners();
    itemViews.setToolTipText("Manager Models and Views.");
    itemViews.setCommand(cmdModelsAndViews);
    itemViews.addActionListener(this);
    itemViews.setEnabled(false);

    menuView.addSeparator();

    menuView.add(itemRedraw);
    itemRedraw.removeListeners();
    itemRedraw.setCommand(cmdRedraw);
    itemRedraw.addActionListener(this);

    menuView.add(itemWindow);
    itemWindow.removeListeners();
    itemWindow.setCommand(cmdZoom);
    itemWindow.addActionListener(this);

    menuView.add(itemZoomIn);
    itemZoomIn.removeListeners();
    itemZoomIn.setCommand(cmdZoomIn);
    itemZoomIn.addActionListener(this);

    menuView.add(itemZoomOut);
    itemZoomOut.removeListeners();
    itemZoomOut.setCommand(cmdZoomOut);
    itemZoomOut.addActionListener(this);

    menuView.add(itemAll);
    itemAll.removeListeners();
    itemAll.setCommand(cmdZoomAll);
    itemAll.addActionListener(this);

    menuView.add(itemExtents);
    itemExtents.removeListeners();
    itemExtents.setCommand(cmdZoomFit);
    itemExtents.addActionListener(this);

    menuView.add(itemLastZoom);
    itemLastZoom.removeListeners();
    itemLastZoom.setCommand(cmdLastZoom);
    itemLastZoom.addActionListener(this);

    menuView.addSeparator();

    menuView.add(itemShowSelected);
    itemShowSelected.removeListeners();
    itemShowSelected.setCommand(cmdShowSelected);
    itemShowSelected.addActionListener(this);

    menuView.add(itemHideSelected);
    itemHideSelected.removeListeners();
    itemHideSelected.setCommand(cmdHideSelected);
    itemHideSelected.addActionListener(this);

    menuView.add(itemShowAll);
    itemShowAll.removeListeners();
    itemShowAll.setCommand(cmdShowAll);
    itemShowAll.addActionListener(this);

    menuView.add(itemChooseLoadingToShow);
    itemChooseLoadingToShow.removeListeners();
    itemChooseLoadingToShow.setCommand(cmdChooseLoadingsToShow);
    itemChooseLoadingToShow.addActionListener(this);

    menuView.addSeparator();

    menuView.add(itemXYPlan);
    itemXYPlan.removeListeners();
    itemXYPlan.setCommand(cmdSetPlanXY);
    itemXYPlan.addActionListener(this);

    menuView.add(itemXZPlan);
    itemXZPlan.removeListeners();
    itemXZPlan.setCommand(cmdSetPlanXZ);
    itemXZPlan.addActionListener(this);

    menuView.add(itemYZPlan);
    itemYZPlan.removeListeners();
    itemYZPlan.setCommand(cmdSetPlanYZ);
    itemYZPlan.addActionListener(this);

    menuView.add(itemPerspectSE);
    itemPerspectSE.removeListeners();
    itemPerspectSE.setCommand(cmdPerspectiveSE);
    itemPerspectSE.addActionListener(this);

    menuView.add(itemPerspectSW);
    itemPerspectSW.removeListeners();
    itemPerspectSW.setCommand(cmdPerspectiveSW);
    itemPerspectSW.addActionListener(this);

    menuView.addSeparator();

    menuView.add(itemRotationX);
    itemRotationX.removeListeners();
    itemRotationX.setCommand(cmdRotationX);
    itemRotationX.addActionListener(this);

    menuView.add(itemRotationY);
    itemRotationY.removeListeners();
    itemRotationY.setCommand(cmdRotationY);
    itemRotationY.addActionListener(this);

    menuView.add(itemRotationZ);
    itemRotationZ.removeListeners();
    itemRotationZ.setCommand(cmdRotationZ);
    itemRotationZ.addActionListener(this);

    menuView.add(itemPan);
    itemPan.removeListeners();
    itemPan.setCommand(cmdPan);
    itemPan.addActionListener(this);
    // itemPan.setEnabled(false); // REVIS�O: "Conversado"

    menuView.add(itemScale);
    itemScale.removeListeners();
    itemScale.setCommand(setScaleMouseCmd);
    itemScale.addActionListener(this);
    itemScale.setEnabled(false);

    menuView.add(itemSpin);
    itemSpin.removeListeners();
    itemSpin.setCommand(setSpinMouseCmd);
    itemSpin.addActionListener(this);
    itemSpin.setEnabled(false);

    menuView.add(itemRotation);
    itemRotation.removeListeners();
    itemRotation.setCommand(setRotationMouseCmd);
    itemRotation.addActionListener(this);

    return menuView;
  }

  /**
   * Makes the Edit menu with its components.
   * 
   * @return menuEdit
   */
  private JMenu getMenuEdit() {
    menuEdit.removeAll();
    menuEdit.setMnemonic(KeyEvent.VK_E);

    menuEdit.add(itemUndo);
    itemUndo.removeListeners();
    itemUndo.setEnabled(true);
    itemUndo.setCommand(((InsaneInterface) this.getOwner()).getUndoCmd());
    itemUndo.addActionListener(this);

    menuEdit.add(itemRedo);
    itemRedo.removeListeners();
    itemRedo.setEnabled(true);
    itemRedo.setCommand(((InsaneInterface) this.getOwner()).getRedoCmd());
    itemRedo.addActionListener(this);

    menuEdit.addSeparator();

    menuEdit.add(itemCut);
    itemCut.setEnabled(true);
    itemCut.addActionListener(this);

    menuEdit.add(itemCopy);
    itemCopy.setEnabled(true);
    itemCopy.addActionListener(this);

    menuEdit.add(itemPaste);
    itemPaste.setEnabled(true);
    itemPaste.addActionListener(this);

    return menuEdit;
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
    
    if (this.getCombinable().getAnalysisModel() instanceof Plane) {
      menuSelect.add(itemSelAllBars);
      itemSelAllBars.removeListeners();
      itemSelAllBars.setCommand(cmdSelectAllBars);
      itemSelAllBars.addActionListener(this);
      itemSelAllBars.setAccelerator(KeyStroke.getKeyStroke("F7"));    
    }

    if (this.getCombinable().getAnalysisModel() instanceof Plane || this.getCombinable().getAnalysisModel() instanceof Plate) {
      menuSelect.add(itemSelAllFaces);
      itemSelAllFaces.removeListeners();
      itemSelAllFaces.setCommand(cmdSelectAllFaces);
      itemSelAllFaces.addActionListener(this);
      itemSelAllFaces.setAccelerator(KeyStroke.getKeyStroke("F8"));
      itemSelAllFaces.setEnabled(true);      
    }

    menuSelect.addSeparator();

    menuSelect.add(itemSelectAll);
    itemSelectAll.removeListeners();
    itemSelectAll.setCommand(cmdSelectAll);
    itemSelectAll.addActionListener(this);
    itemSelectAll.setAccelerator(KeyStroke.getKeyStroke("F9"));

    menuSelect.addSeparator();

    menuSelect.add(itemDeSelectAll);
    itemDeSelectAll.removeListeners();
    itemDeSelectAll.setCommand(cmdSelectClear);
    itemDeSelectAll.addActionListener(this);
    itemDeSelectAll.setAccelerator(KeyStroke.getKeyStroke("F10"));

    return menuSelect;
  }

  /**
   * Returns the Model menu with its components.
   * 
   * @return menuModel
   */
  private JMenu getMenuModel() {
    menuModel.removeAll();
    menuModel.setMnemonic(KeyEvent.VK_M);

    if (this.getCombinable().getConstitutiveModelTypes().length != 0) {
      menuModel.addSeparator();

      menuModel.add(itemSetConstitutiveModel);
      itemSetConstitutiveModel.removeListeners();
      itemSetConstitutiveModel.setCommand(cmdChooseConstitutiveModel);
      itemSetConstitutiveModel.addActionListener(this);
    }

    menuModel.add(itemModelMatList);
    itemModelMatList.removeListeners();
    itemModelMatList.setCommand(cmdMaterialList);
    itemModelMatList.addActionListener(this);

    menuModel.add(itemModelSecList);
    itemModelSecList.removeListeners();
    itemModelSecList.setCommand(cmdCrossSectionList);
    itemModelSecList.addActionListener(this);

    if (this.getCombinable() instanceof PlaneStaticAnalysis) {
      menuModel.add(itemModelEnrList);
      itemModelEnrList.removeListeners();
      itemModelEnrList.setCommand(cmdEnrichmentList);
      itemModelEnrList.addActionListener(this);
      itemModelEnrList.setEnabled(true);

      menuModel.add(itemDiscontinuityList);
      itemDiscontinuityList.removeListeners();
      itemDiscontinuityList.setCommand(cmdDiscontinuityList);
      itemDiscontinuityList.addActionListener(this);
      itemDiscontinuityList.setEnabled(true);
      
      menuModel.add(itemReinforcingBars);
      itemReinforcingBars.removeListeners();
      itemReinforcingBars.setCommand(cmdReinforcingBars);
      itemReinforcingBars.addActionListener(this);
      itemReinforcingBars.setEnabled(true);
    }

    menuModel.addSeparator();

    menuModel.add(itemLoadCombinations);
    itemLoadCombinations.removeListeners();
    itemLoadCombinations.setCommand(cmdLoadCombinations);
    itemLoadCombinations.addActionListener(this);

    menuModel.add(itemLoadCases);
    itemLoadCases.removeListeners();
    itemLoadCases.setCommand(cmdLoadCases);
    itemLoadCases.addActionListener(this);

    menuModel.addSeparator();

    menuModel.add(itemListData);
    itemListData.removeListeners();
    itemListData.setCommand(cmdListElements);
    itemListData.addActionListener(this);

    menuModel.addSeparator();

    menuModel.add(itemCheckData);
    itemCheckData.removeListeners();
    itemCheckData.setCommand(cmdCheckData);
    itemCheckData.addActionListener(this);

    // menuModel.add(itemExportFEM);
    // itemExportFEM.removeListeners();
    // itemExportFEM.setCommand(cmdExportFemModel);
    // itemExportFEM.addActionListener(this);

    return menuModel;
  }

  /**
   * Makes the Node menu with its components.
   * 
   * @return menuNode
   */
  private JMenu getMenuNode() {
    menuNode.removeAll();
    menuNode.setMnemonic(KeyEvent.VK_N);

    menuNode.add(itemNodeAttributes);
    itemNodeAttributes.removeListeners();
    itemNodeAttributes.setCommand(cmdNodeAttributes);
    itemNodeAttributes.addActionListener(this);

    menuNode.add(itemNodalLoads);
    itemNodalLoads.removeListeners();
    itemNodalLoads.setCommand(cmdNodalLoads);
    itemNodalLoads.addActionListener(this);
    itemNodalLoads.setEnabled(true);

    menuNode.add(itemNodeRestraints);
    itemNodeRestraints.removeListeners();
    itemNodeRestraints.setCommand(cmdRestraints);
    itemNodeRestraints.addActionListener(this);
    itemNodeRestraints.setEnabled(true);

    menuNode.add(itemNodeSprings);
    itemNodeSprings.removeListeners();
    itemNodeSprings.setCommand(cmdSprings);
    itemNodeSprings.addActionListener(this);
    itemNodeSprings.setEnabled(true);

    menuNode.add(itemNodeDisplacement);
    itemNodeDisplacement.removeListeners();
    itemNodeDisplacement.setCommand(cmdDsiplacement);
    itemNodeDisplacement.addActionListener(this);
    itemNodeDisplacement.setEnabled(true);

    if (this.getCombinable() instanceof PlaneStaticAnalysis) {
      menuNode.add(itemNodeGFEMEnrichment);
      itemNodeGFEMEnrichment.removeListeners();
      itemNodeGFEMEnrichment.setCommand(cmdGFEMEnrichment);
      itemNodeGFEMEnrichment.addActionListener(this);
      itemNodeGFEMEnrichment.setEnabled(true);
    }

    return menuNode;
  }

  /**
   * Makes the Element menu with its components.
   * 
   * @return MenuElement
   */
  private JMenu getMenuElement() {
    menuElement.removeAll();
    menuElement.setMnemonic(KeyEvent.VK_N);

    menuElement.add(itemElemAttr);
    itemElemAttr.removeListeners();
    itemElemAttr.setCommand(cmdElAttributes);
    itemElemAttr.addActionListener(this);
    itemElemAttr.setMnemonic(KeyEvent.VK_A);

    menuElement.add(itemElemPtLoads);
    itemElemPtLoads.removeListeners();
    itemElemPtLoads.setCommand(cmdElementConcLoad);
    itemElemPtLoads.addActionListener(this);
    itemElemPtLoads.setEnabled(true);

    menuElement.add(itemElemLineLoads);
    itemElemLineLoads.removeListeners();
    itemElemLineLoads.setCommand(cmdElementLineLoads);
    itemElemLineLoads.addActionListener(this);
    itemElemLineLoads.setEnabled(true);

    if (this.getCombinable().getAnalysisModel() instanceof Plane
        || this.getCombinable().getAnalysisModel() instanceof Plate) {
      menuElement.add(itemElemDistAreaLoads);
      itemElemDistAreaLoads.removeListeners();
      itemElemDistAreaLoads.setCommand(cmdElementDistAreaLoads);
      itemElemDistAreaLoads.addActionListener(this);
      itemElemDistAreaLoads.setEnabled(true);
    }

    if (!(this.getCombinable().getAnalysisModel() instanceof Plane)
        && !(this.getCombinable().getAnalysisModel() instanceof Plate)) {
      menuElement.addSeparator();

      menuElement.add(itemElemTempChanges);
      itemElemTempChanges.removeListeners();
      itemElemTempChanges.setCommand(cmdTempChanges);
      itemElemTempChanges.addActionListener(this);
      itemElemTempChanges.setEnabled(true);

      menuElement.add(itemElemEndReleases);
      itemElemEndReleases.removeListeners();
      itemElemEndReleases.setCommand(cmdEndReleases);
      itemElemEndReleases.addActionListener(this);

      menuElement.add(itemElemPreStrains);
      itemElemPreStrains.removeListeners();
      itemElemPreStrains.setCommand(cmdPreStrains);
      itemElemPreStrains.addActionListener(this);

      menuElement.add(itemElemIniEqNForce);
      itemElemIniEqNForce.removeListeners();
      itemElemIniEqNForce.setCommand(cmdIniEqNodalForces);
      itemElemIniEqNForce.addActionListener(this);
      itemElemIniEqNForce.setEnabled(true);
    }

    return menuElement;
  }

  // ToolBars

  /**
   * Makes the ToolBar File with its components.
   * 
   * @return fileToolBar
   */
  private JToolBar getToolBarFile() {
    fileToolBar.removeAll();
    fileToolBar.setFloatable(true);

    fileToolBar.add(btnOpen);
    setDimensionButtons(btnOpen);
    btnOpen.removeListeners();
    btnOpen.setCommand(cmdOpenMesh);
    btnOpen.addActionListener(this);

    fileToolBar.add(btnSave);
    setDimensionButtons(btnSave);
    btnSave.removeListeners();
    btnSave.setCommand(cmdSaveFile);
    btnSave.addActionListener(this);

    fileToolBar.add(btnSaveAs);
    setDimensionButtons(btnSaveAs);
    btnSaveAs.removeListeners();
    btnSaveAs.setCommand(cmdSaveFileAs);
    btnSaveAs.addActionListener(this);

    fileToolBar.addSeparator();

    fileToolBar.add(btnUndo);
    setDimensionButtons(btnUndo);
    btnUndo.removeListeners();
    btnUndo.setCommand(((InsaneInterface) this.getOwner()).getUndoCmd());
    btnUndo.addActionListener(this);
    btnUndo.setEnabled(false);

    fileToolBar.add(btnRedo);
    setDimensionButtons(btnRedo);
    btnRedo.removeListeners();
    btnRedo.setCommand(((InsaneInterface) this.getOwner()).getRedoCmd());
    btnRedo.addActionListener(this);
    btnRedo.setEnabled(false);

    fileToolBar.addSeparator();

    fileToolBar.add(btnMdlViews);
    setDimensionButtons(btnMdlViews);
    btnMdlViews.removeListeners();
    btnMdlViews.setCommand(cmdModelsAndViews);
    btnMdlViews.addActionListener(this);
    btnMdlViews.setEnabled(false);

    fileToolBar.add(btnAddView);
    setDimensionButtons(btnAddView);
    btnAddView.removeListeners();
    btnAddView.setCommand(cmdAddView);
    btnAddView.addActionListener(this);
    btnAddView.setEnabled(false);

    return fileToolBar;
  }

  /**
   * Makes the ToolBar Model with its components.
   * 
   * @return modelToolBar
   */
  private JToolBar getToolBarModel() {
    modelToolBar.removeAll();
    modelToolBar.setFloatable(true);

    modelToolBar.add(btnCheckData);
    setDimensionButtons(btnCheckData);
    btnCheckData.removeListeners();
    btnCheckData.setCommand(cmdCheckData);
    btnCheckData.addActionListener(this);

    // modelToolBar.add(btnExportXMLFem);
    // setDimensionButtons(btnExportXMLFem);
    // btnExportXMLFem.removeListeners();
    // btnExportXMLFem.setCommand(cmdExportFemModel);
    // btnExportXMLFem.addActionListener(this);

    return modelToolBar;
  }

  /**
   * Makes the ToolBar Node with its components.
   * 
   * @return nodeToolBar
   */
  private JToolBar getToolBarNode() {
    nodeToolBar.removeAll();
    nodeToolBar.setFloatable(true);

    nodeToolBar.add(btnNodeAttributes);
    setDimensionButtons(btnNodeAttributes);
    btnNodeAttributes.removeListeners();
    btnNodeAttributes.setCommand(cmdNodeAttributes);
    btnNodeAttributes.addActionListener(this);

    nodeToolBar.add(btnNodeRestraints);
    setDimensionButtons(btnNodeAttributes);
    btnNodeRestraints.removeListeners();
    btnNodeRestraints.setCommand(cmdRestraints);
    btnNodeRestraints.addActionListener(this);

    nodeToolBar.add(btnNodeSprings);
    setDimensionButtons(btnNodeAttributes);
    btnNodeSprings.removeListeners();
    btnNodeSprings.setCommand(cmdSprings);
    btnNodeSprings.addActionListener(this);

    nodeToolBar.add(btnNodeDisplacement);
    setDimensionButtons(btnNodeDisplacement);
    btnNodeDisplacement.removeListeners();
    btnNodeDisplacement.setCommand(cmdDsiplacement);
    btnNodeDisplacement.addActionListener(this);

    if (this.getCombinable() instanceof PlaneStaticAnalysis) {
      nodeToolBar.add(btnNodeGFEMEnrichment);
      setDimensionButtons(btnNodeGFEMEnrichment);
      btnNodeGFEMEnrichment.removeListeners();
      btnNodeGFEMEnrichment.setCommand(cmdGFEMEnrichment);
      btnNodeGFEMEnrichment.addActionListener(this);
    }

    return nodeToolBar;
  }

  /**
   * Makes the ToolBar Element with its components.
   * 
   * @return elmToolBar
   */
  private JToolBar getToolBarElement() {
    elmToolBar.removeAll();
    elmToolBar.setFloatable(true);

    elmToolBar.add(btnElmAttributes);
    setDimensionButtons(btnElmAttributes);
    btnElmAttributes.removeListeners();
    btnElmAttributes.setCommand(cmdElAttributes);
    btnElmAttributes.addActionListener(this);

    if (!(this.getCombinable().getAnalysisModel() instanceof Plane)
        && !(this.getCombinable().getAnalysisModel() instanceof Plate)) {
      elmToolBar.add(btnTempChanges);
      setDimensionButtons(btnTempChanges);
      btnTempChanges.removeListeners();
      btnTempChanges.setCommand(cmdTempChanges);
      btnTempChanges.addActionListener(this);
      btnTempChanges.setEnabled(true);

      elmToolBar.add(btnEndReleases);
      setDimensionButtons(btnEndReleases);
      btnEndReleases.removeListeners();
      btnEndReleases.setCommand(cmdEndReleases);
      btnEndReleases.addActionListener(this);

      elmToolBar.add(btnPreStrains);
      setDimensionButtons(btnPreStrains);
      btnPreStrains.removeListeners();
      btnPreStrains.setCommand(cmdPreStrains);
      btnPreStrains.addActionListener(this);

      elmToolBar.add(btnIniEqNForce);
      setDimensionButtons(btnIniEqNForce);
      btnIniEqNForce.removeListeners();
      btnIniEqNForce.setCommand(cmdIniEqNodalForces);
      btnIniEqNForce.addActionListener(this);
      btnIniEqNForce.setEnabled(true);
    }

    return elmToolBar;
  }

  /**
   * Makes the ToolBar Section/Material with its components.
   * 
   * @return secmatToolBar
   */
  private JToolBar getToolBarSecMat() {
    secmatToolBar.removeAll();
    secmatToolBar.setFloatable(true);

    if (this.getCombinable().getConstitutiveModelTypes().length != 0) {
      secmatToolBar.add(btnSetConstitutiveModel);
      setDimensionButtons(btnSetConstitutiveModel);
      btnSetConstitutiveModel.removeListeners();
      btnSetConstitutiveModel.setCommand(cmdChooseConstitutiveModel);
      btnSetConstitutiveModel.addActionListener(this);
    }

    secmatToolBar.add(btnMaterialList);
    setDimensionButtons(btnMaterialList);
    btnMaterialList.removeListeners();
    btnMaterialList.setCommand(cmdMaterialList);
    btnMaterialList.addActionListener(this);

    secmatToolBar.add(btnSectionList);
    setDimensionButtons(btnSectionList);
    btnSectionList.removeListeners();
    btnSectionList.setCommand(cmdCrossSectionList);
    btnSectionList.addActionListener(this);
    btnSectionList.setEnabled(true);

    if (this.getCombinable() instanceof PlaneStaticAnalysis) {
      secmatToolBar.add(btnEnrichmentList);
      setDimensionButtons(btnEnrichmentList);
      btnEnrichmentList.removeListeners();
      btnEnrichmentList.setCommand(cmdEnrichmentList);
      btnEnrichmentList.addActionListener(this);

      secmatToolBar.add(btnDiscontinuityList);
      setDimensionButtons(btnDiscontinuityList);
      btnDiscontinuityList.removeListeners();
      btnDiscontinuityList.setCommand(cmdDiscontinuityList);
      btnDiscontinuityList.addActionListener(this);
      
      secmatToolBar.add(btnReinforcingBars);
      setDimensionButtons(btnReinforcingBars);
      btnReinforcingBars.removeListeners();
      btnReinforcingBars.setCommand(cmdReinforcingBars);
      btnReinforcingBars.addActionListener(this);

      // Adicionando o botão F
      secmatToolBar.add(btnfunctions);
      setDimensionButtons(btnfunctions);
      btnfunctions.removeListeners();
      btnfunctions.setCommand(cmdFunctions);
      btnfunctions.addActionListener(this);

    }

    return secmatToolBar;
  }

  /**
   * Makes the ToolBar Loads with its components.
   * 
   * @return loadsToolBar
   */
  private JToolBar getToolBarLoads() {
    loadsToolBar.removeAll();
    loadsToolBar.setFloatable(true);

    loadsToolBar.add(btnLoadCombinations);
    setDimensionButtons(btnLoadCombinations);
    btnLoadCombinations.removeListeners();
    btnLoadCombinations.setCommand(cmdLoadCombinations);
    btnLoadCombinations.addActionListener(this);
    btnLoadCombinations.setEnabled(true);

    loadsToolBar.add(btnLoadCases);
    setDimensionButtons(btnLoadCases);
    btnLoadCases.removeListeners();
    btnLoadCases.setCommand(cmdLoadCases);
    btnLoadCases.addActionListener(this);
    btnLoadCases.setEnabled(true);

    loadsToolBar.add(btnNodalLoads);
    setDimensionButtons(btnNodalLoads);
    btnNodalLoads.removeListeners();
    btnNodalLoads.setCommand(cmdNodalLoads);
    btnNodalLoads.addActionListener(this);
    btnNodalLoads.setEnabled(true);

    loadsToolBar.add(btnElemPtLoads);
    setDimensionButtons(btnElemPtLoads);
    btnElemPtLoads.removeListeners();
    btnElemPtLoads.setCommand(cmdElementConcLoad);
    btnElemPtLoads.addActionListener(this);
    btnElemPtLoads.setEnabled(true);

    loadsToolBar.add(btnElemLineLoads);
    setDimensionButtons(btnElemLineLoads);
    btnElemLineLoads.removeListeners();
    btnElemLineLoads.setCommand(cmdElementLineLoads);
    btnElemLineLoads.addActionListener(this);
    btnElemLineLoads.setEnabled(true);

    if (this.getCombinable().getAnalysisModel() instanceof Plane
        || this.getCombinable().getAnalysisModel() instanceof Plate) {
      loadsToolBar.add(btnElemDistAreaLoads);
      setDimensionButtons(btnElemDistAreaLoads);
      btnElemDistAreaLoads.removeListeners();
      btnElemDistAreaLoads.setCommand(cmdElementDistAreaLoads);
      btnElemDistAreaLoads.addActionListener(this);
      btnElemDistAreaLoads.setEnabled(true);
    }

    return loadsToolBar;
  }

  /**
   * Makes the ToolBar Settings with its components.
   * 
   * @return settingsToolBar
   */
  private JToolBar getToolBarSettings() {
    settingsToolBar.removeAll();
    settingsToolBar.setFloatable(true);

    settingsToolBar.add(btnAxis);
    setDimensionButtons(btnAxis);
    btnAxis.removeListeners();
    btnAxis.setCommand(cmdAxisSettings);
    btnAxis.addActionListener(this);
    btnAxis.setEnabled(false);

    settingsToolBar.add(btnVEF);
    setDimensionButtons(btnVEF);
    btnVEF.removeListeners();
    btnVEF.setCommand(cmdSettings);
    btnVEF.addActionListener(this);

    settingsToolBar.add(btnColors);
    setDimensionButtons(btnColors);
    btnColors.removeListeners();
    btnColors.setCommand(cmdColorsSettings);
    btnColors.addActionListener(this);

    return settingsToolBar;
  }

  /**
   * Makes the ToolBar Zoom with its components.
   * 
   * @return zoomToolBar
   */
  private JToolBar getToolBarZoom() {
    zoomToolBar.removeAll();
    zoomToolBar.setFloatable(true);

    zoomToolBar.add(btnRedraw);
    setDimensionButtons(btnRedraw);
    btnRedraw.removeListeners();
    btnRedraw.setCommand(cmdRedraw);
    btnRedraw.addActionListener(this);

    zoomToolBar.add(btnZoom);
    setDimensionButtons(btnZoom);
    btnZoom.removeListeners();
    btnZoom.setCommand(cmdZoom);
    btnZoom.addActionListener(this);

    zoomToolBar.add(btnZoomIn);
    setDimensionButtons(btnZoomIn);
    btnZoomIn.removeListeners();
    btnZoomIn.setCommand(cmdZoomIn);
    btnZoomIn.addActionListener(this);

    zoomToolBar.add(btnZoomOut);
    setDimensionButtons(btnZoomOut);
    btnZoomOut.removeListeners();
    btnZoomOut.setCommand(cmdZoomOut);
    btnZoomOut.addActionListener(this);

    zoomToolBar.add(btnZoomAll);
    setDimensionButtons(btnZoomAll);
    btnZoomAll.removeListeners();
    btnZoomAll.setCommand(cmdZoomAll);
    btnZoomAll.addActionListener(this);

    zoomToolBar.add(btnZoomExtents);
    setDimensionButtons(btnZoomExtents);
    btnZoomExtents.removeListeners();
    btnZoomExtents.setCommand(cmdZoomFit);
    btnZoomExtents.addActionListener(this);

    zoomToolBar.add(btnZoomPrevious);
    setDimensionButtons(btnZoomPrevious);
    btnZoomPrevious.removeListeners();
    btnZoomPrevious.setCommand(cmdLastZoom);
    btnZoomPrevious.addActionListener(this);

    return zoomToolBar;
  }

  /**
   * Makes the ToolBar Mouse with its components.
   * 
   * @return mouseToolBar
   */
  private JToolBar getToolBarMouse() {
    mouseToolBar.removeAll();
    mouseToolBar.setFloatable(true);

    mouseToolBar.add(btnPan);
    setDimensionButtons(btnPan);
    btnPan.removeListeners();
    btnPan.setCommand(cmdPan);
    btnPan.addActionListener(this);
    // btnPan.setEnabled(false); // REVIS�O: "Conversado"

    mouseToolBar.add(btnScale);
    setDimensionButtons(btnScale);
    btnScale.removeListeners();
    btnScale.setCommand(setScaleMouseCmd);
    btnScale.addActionListener(this);
    btnScale.setEnabled(false);

    mouseToolBar.add(btnSpin);
    setDimensionButtons(btnSpin);
    btnSpin.removeListeners();
    btnSpin.setCommand(setSpinMouseCmd);
    btnSpin.addActionListener(this);
    btnSpin.setEnabled(false);

    mouseToolBar.add(btnRotation);
    setDimensionButtons(btnRotation);
    btnRotation.removeListeners();
    btnRotation.setCommand(setRotationMouseCmd);
    btnRotation.addActionListener(this);

    return mouseToolBar;
  }

  /**
   * Makes the ToolBar View with its components.
   * 
   * @return viewToolBar
   */
  private JToolBar getToolBarView() {
    viewToolBar.removeAll();
    viewToolBar.setFloatable(true);
    viewToolBar.setRollover(true);

    viewToolBar.add(btnXY);
    setDimensionButtons(btnXY);
    btnXY.removeListeners();
    btnXY.setCommand(cmdSetPlanXY);
    btnXY.addActionListener(this);

    viewToolBar.add(btnYZ);
    setDimensionButtons(btnYZ);
    btnYZ.removeListeners();
    btnYZ.setCommand(cmdSetPlanYZ);
    btnYZ.addActionListener(this);

    viewToolBar.add(btnXZ);
    setDimensionButtons(btnXZ);
    btnXZ.removeListeners();
    btnXZ.setCommand(cmdSetPlanXZ);
    btnXZ.addActionListener(this);

    viewToolBar.add(btnIsoSE);
    setDimensionButtons(btnIsoSE);
    btnIsoSE.removeListeners();
    btnIsoSE.setCommand(cmdPerspectiveSE);
    btnIsoSE.addActionListener(this);

    viewToolBar.add(btnIsoSW);
    setDimensionButtons(btnIsoSW);
    btnIsoSW.removeListeners();
    btnIsoSW.setCommand(cmdPerspectiveSW);
    btnIsoSW.addActionListener(this);

    NumberFormat numberFormat = (DecimalFormat) NumberFormat.getNumberInstance(Locale.UK);
    numberFormat.setMaximumFractionDigits(0);
    Dimension dim = new Dimension(30, 30);
    dcfAngIncr.setFormat(numberFormat);
    dcfAngIncr.setColumns(4);
    dcfAngIncr.setValue(10);
    dcfAngIncr.setSize(dim);
    dcfAngIncr.setPreferredSize(dim);
    dcfAngIncr.setMinimumSize(dim);
    dcfAngIncr.setMaximumSize(dim);
    dcfAngIncr.setAlignmentX(0.0F);
    dcfAngIncr.setAlignmentY(0.0F);
    dcfAngIncr.setHorizontalAlignment(JTextField.CENTER);
    // viewToolBar.add(dcfAngIncr); REVIS�O: Conversado!
    dcfAngIncr.removeListeners();
    dcfAngIncr.addActionListener(this);
    dcfAngIncr.setEditable(false);

    viewToolBar.add(btnRotationX);
    setDimensionButtons(btnRotationX);
    btnRotationX.removeListeners();
    btnRotationX.setCommand(cmdRotationX);
    btnRotationX.addActionListener(this);

    viewToolBar.add(btnRotationY);
    setDimensionButtons(btnRotationY);
    btnRotationY.removeListeners();
    btnRotationY.setCommand(cmdRotationY);
    btnRotationY.addActionListener(this);

    viewToolBar.add(btnRotationZ);
    setDimensionButtons(btnRotationZ);
    btnRotationZ.removeListeners();
    btnRotationZ.setCommand(cmdRotationZ);
    btnRotationZ.addActionListener(this);

    return viewToolBar;
  }

  /**
   * Makes the ToolBar Inquiry with its components.
   * 
   * @return inquiryToolBar
   */
  private JToolBar getToolBarInquiry() {
    inquiryToolBar.removeAll();

    inquiryToolBar.add(btnDistance);
    setDimensionButtons(btnDistance);
    btnDistance.removeListeners();
    btnDistance.setCommand(cmdDistance);
    btnDistance.addActionListener(this);

    inquiryToolBar.add(btnListObject);
    setDimensionButtons(btnListObject);
    btnListObject.removeListeners();
    btnListObject.setCommand(cmdInquiry);
    btnListObject.addActionListener(this);

    return inquiryToolBar;
  }

  /**
   * Makes the ToolBar Select with its components.
   * 
   * @return selectToolBar
   */
  private JToolBar getToolBarSelect() {
    selectToolBar.removeAll();
    selectToolBar.setFloatable(true);

    selectToolBar.add(btnSelect);
    setDimensionButtons(btnSelect);
    btnSelect.removeListeners();
    btnSelect.setCommand(cmdSelectObj);
    btnSelect.addActionListener(this);

    selectToolBar.add(btnSelectVertex);
    setDimensionButtons(btnSelectVertex);
    btnSelectVertex.removeListeners();
    btnSelectVertex.setCommand(cmdSelectOnlyVertex);
    btnSelectVertex.addActionListener(this);

    selectToolBar.add(btnSelectEdge);
    setDimensionButtons(btnSelectEdge);
    btnSelectEdge.removeListeners();
    btnSelectEdge.setCommand(cmdSelectOnlyEdges);
    btnSelectEdge.addActionListener(this);
    
    if (this.getCombinable() instanceof PlaneStaticAnalysis) {
        selectToolBar.add(btnSelectBar);
        setDimensionButtons(btnSelectBar);
        btnSelectBar.removeListeners();
        btnSelectBar.setCommand(cmdSelectOnlyBars);
        btnSelectBar.addActionListener(this);    	
    }
    
    selectToolBar.add(btnSelectFace);
    setDimensionButtons(btnSelectFace);
    btnSelectFace.removeListeners();
    btnSelectFace.setCommand(cmdSelectOnlyFaces);
    btnSelectFace.addActionListener(this);
    // btnSelectFace.setEnabled(false); // REVIS�O: "Conversado"

    selectToolBar.add(btnSelectClear);
    setDimensionButtons(btnSelectClear);
    btnSelectClear.removeListeners();
    btnSelectClear.setCommand(cmdSelectClear);
    btnSelectClear.addActionListener(this);

    return selectToolBar;
  }

  /**
   * Makes the Show/Hide ToolBar with its components.
   * 
   * @return loadsToolBar
   */
  private JToolBar getToolBarOnOff() {
    onOffToolBar.removeAll();
    onOffToolBar.setFloatable(true);

    onOffToolBar.add(showNodalLoadsButton);
    setDimensionButtons(showNodalLoadsButton);
    showNodalLoadsButton.removeListeners();
    showNodalLoadsButton.setCommand(showNodalLoadsCmd);
    showNodalLoadsButton.addActionListener(this);

    onOffToolBar.add(showElementLoadsButton);
    setDimensionButtons(showElementLoadsButton);
    showElementLoadsButton.removeListeners();
    showElementLoadsButton.setCommand(showElementLoadsCmd);
    showElementLoadsButton.addActionListener(this);

    onOffToolBar.add(btnChooseLoadingsToShow);
    setDimensionButtons(btnChooseLoadingsToShow);
    btnChooseLoadingsToShow.removeListeners();
    btnChooseLoadingsToShow.setCommand(cmdChooseLoadingsToShow);
    btnChooseLoadingsToShow.addActionListener(this);

    onOffToolBar.add(showElementsSectionButton);
    setDimensionButtons(showElementsSectionButton);
    showElementsSectionButton.removeListeners();
    showElementsSectionButton.setCommand(cmdShowElementsSection);
    showElementsSectionButton.addActionListener(this);

    onOffToolBar.add(showNodesLabelButton);
    setDimensionButtons(showNodesLabelButton);
    showNodesLabelButton.removeListeners();
    showNodesLabelButton.setCommand(cmdShowNodesLabels);
    showNodesLabelButton.addActionListener(this);

    onOffToolBar.add(showNodesCoordsButton);
    setDimensionButtons(showNodesCoordsButton);
    showNodesCoordsButton.removeListeners();
    showNodesCoordsButton.setCommand(cmdShowNodesCoords);
    showNodesCoordsButton.addActionListener(this);

    onOffToolBar.add(showElementsLabelsButton);
    setDimensionButtons(showElementsLabelsButton);
    showElementsLabelsButton.removeListeners();
    if (!(this.getCombinable().getAnalysisModel() instanceof Plane)
        && !(this.getCombinable().getAnalysisModel() instanceof Plate)) {
      showElementsLabelsButton.setCommand(cmdShowEdgesLabels);
    } else {
      showElementsLabelsButton.setCommand(cmdShowFacesLabels);
    }
    showElementsLabelsButton.addActionListener(this);

    onOffToolBar.add(showElementsAxisButton);
    setDimensionButtons(showElementsAxisButton);
    showElementsAxisButton.removeListeners();
    showElementsAxisButton.setCommand(cmdShowElementsAxis);
    showElementsAxisButton.addActionListener(this);

    this.updateShowButtons();

    return onOffToolBar;
  }

  /**
   * Makes the Show/Hide Element ToolBar with its components.
   * 
   * @return showElemToolBar
   */
  private JToolBar getToolBarShowHideObjects() {
    showToolBar.removeAll();
    showToolBar.setFloatable(true);

    showToolBar.add(btnShowSelected);
    setDimensionButtons(btnShowSelected);
    btnShowSelected.removeListeners();
    btnShowSelected.setCommand(cmdShowSelected);
    btnShowSelected.addActionListener(this);

    showToolBar.add(btnShowAll);
    setDimensionButtons(btnShowAll);
    btnShowAll.removeListeners();
    btnShowAll.setCommand(cmdShowAll);
    btnShowAll.addActionListener(this);

    showToolBar.add(btnHideSelected);
    setDimensionButtons(btnHideSelected);
    btnHideSelected.removeListeners();
    btnHideSelected.setCommand(cmdHideSelected);
    btnHideSelected.addActionListener(this);

    return showToolBar;
  }

  /**
   * Return the angle increment to rotations.
   * 
   * @return dcfAngIncr
   */
  public double getAngIncr() {
    ((IView) this.view).getViewState().setAngleStep(Double.valueOf(dcfAngIncr.getText()));
    return Double.valueOf(dcfAngIncr.getText());
  }

  /**
   * Sets the dimension for the buttons.
   * 
   * @param btn The CmdButton
   */
  private void setDimensionButtons(CmdButton btn) {
    Dimension dim = new Dimension(30, 30);
    btn.setSize(dim);
    btn.setPreferredSize(dim);
    btn.setMinimumSize(dim);
    btn.setMaximumSize(dim);
  }

  /**
   * Enables the load buttons.
   * 
   * @param op The boolean option
   */
  public void enableLoadButtons(Boolean op) {
    btnElemPtLoads.setEnabled(op);
    btnElemLineLoads.setEnabled(op);

    itemElemPtLoads.setEnabled(op);
    itemElemLineLoads.setEnabled(op);
  }

  /**
   * @return the view
   */
  public IView getView() {
    return view;
  }

  /**
   * @param view the view to set
   */
  public void setView(IView view) {
    this.view = view;
  }

  /**
   * @return the btnSelect
   */
  public static CmdButton getBtnSelect() {
    return btnSelect;
  }

  /**
   * @return the btnSelectEdge
   */
  public static CmdButton getBtnSelectEdge() {
    return btnSelectEdge;
  }

  /**
   * @return the btnSelectEdge
   */
  public static CmdButton getBtnSelectBar() {
    return btnSelectBar;
  }
  
  /**
   * @return the btnSelectFace
   */
  public static CmdButton getBtnSelectFace() {
    return btnSelectFace;
  }

  /**
   * @return the btnSelectVertex
   */
  public static CmdButton getBtnSelectVertex() {
    return btnSelectVertex;
  }

  /**
   * @return the btnSelectBoundary
   */
  public static CmdButton getBtnSelectBoundary() {
    return btnSelectBoundary;
  }

  /**
   * The method return the getShowNodesButton.
   * 
   * @return the showNodesButton
   */
  public static CmdButton getShowNodalLoadsButton() {
    return showNodalLoadsButton;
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
   * @return the showNodesLabelButton
   */
  public static CmdButton getShowNodesLabelButton() {
    return showNodesLabelButton;
  }

  /**
   * @return the showNodesCoordsButton
   */
  public static CmdButton getShowNodesCoordsButton() {
    return showNodesCoordsButton;
  }

  /**
   * @return the showElementsLabelsButton
   */
  public static CmdButton getShowElementsLabelsButton() {
    return showElementsLabelsButton;
  }

  /**
   * @return the showElementsAxisButton
   */
  public static CmdButton getShowElementsAxisButton() {
    return showElementsAxisButton;
  }

  /**
   * @return the showElementsSectionButton
   */
  public static CmdButton getShowElementsSectionButton() {
    return showElementsSectionButton;
  }

  /**
   * @return the itemSelAllVertex
   */
  public static CmdMenu getItemSelAllVertex() {
    return itemSelAllVertex;
  }

  /**
   * @return the itemSelAllEdges
   */
  public static CmdMenu getItemSelAllEdges() {
    return itemSelAllEdges;
  }

  /**
   * @return the itemSelAllBars
   */
  public static CmdMenu getItemSelAllBars() {
    return itemSelAllBars;
  }
  
  /**
   * @return the itemSelAllFaces
   */
  public static CmdMenu getItemSelAllFaces() {
    return itemSelAllFaces;
  }

  /**
   * @return the btnExportXMLFem
   */
  public CmdButton getBtnExportXMLFem() {
    return btnExportXMLFem;
  }

  /**
   * @return the itemExportFEM
   */
  public CmdMenu getItemExportFEM() {
    return itemExportFEM;
  }

  /**
   * Updates the state of the show buttons.
   */
  private void updateShowButtons() {

    Color c = new Color(238, 238, 238);
    if (this.getView().getViewState().getNodalLoadVisualizable().isOn()) {
      GeneralInternalInterfaceAttributes.getShowNodalLoadsButton().setBackground(Color.cyan);
    } else {
      GeneralInternalInterfaceAttributes.getShowNodalLoadsButton().setBackground(c);
    }

    if (this.getView().getViewState().getElementLoadVisualizable().isOn()) {
      GeneralInternalInterfaceAttributes.getShowElementLoadsButton().setBackground(Color.cyan);
    } else {
      GeneralInternalInterfaceAttributes.getShowElementLoadsButton().setBackground(c);
    }

    if (this.getView().getViewState().getVertexVisualizable().isLabelOn()) {
      GeneralInternalInterfaceAttributes.getShowNodesLabelButton().setBackground(Color.cyan);
    } else {
      GeneralInternalInterfaceAttributes.getShowNodesLabelButton().setBackground(c);
    }

    if (this.getView().getViewState().getVertexVisualizable().isCoordsOn()) {
      GeneralInternalInterfaceAttributes.getShowNodesCoordsButton().setBackground(Color.cyan);
    } else {
      GeneralInternalInterfaceAttributes.getShowNodesCoordsButton().setBackground(c);
    }

    if (this.getView().getViewState().getElementLoadVisualizable().isLabelOn()) {
      GeneralInternalInterfaceAttributes.getShowElementsLabelsButton().setBackground(Color.cyan);
    } else {
      GeneralInternalInterfaceAttributes.getShowElementsLabelsButton().setBackground(c);
    }

    if (this.getView().getViewState().getElementLoadVisualizable().isAxisOn()) {
      GeneralInternalInterfaceAttributes.getShowElementsAxisButton().setBackground(Color.cyan);
    } else {
      GeneralInternalInterfaceAttributes.getShowElementsAxisButton().setBackground(c);
    }

    if (this.getView().getViewState().getFaceVisualizable().isSectionIdOn()) {
      GeneralInternalInterfaceAttributes.getShowElementsSectionButton().setBackground(Color.cyan);
    } else {
      GeneralInternalInterfaceAttributes.getShowElementsSectionButton().setBackground(c);
    }
  }

  @Override
  public void internalFrameActivated(InternalFrameEvent e) {
    // TODO Auto-generated method stub

  }

  @Override
  public void internalFrameClosed(InternalFrameEvent e) {
    // TODO Auto-generated method stub

  }

  @Override
  public void internalFrameClosing(InternalFrameEvent e) {
    // TODO Auto-generated method stub

  }

  @Override
  public void internalFrameDeactivated(InternalFrameEvent e) {
    // TODO Auto-generated method stub

  }

  @Override
  public void internalFrameDeiconified(InternalFrameEvent e) {
    // TODO Auto-generated method stub

  }

  @Override
  public void internalFrameIconified(InternalFrameEvent e) {
    // TODO Auto-generated method stub

  }

  @Override
  public void internalFrameOpened(InternalFrameEvent e) {
    // TODO Auto-generated method stub

  }

  /**
   * @return labels.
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
   * Sets the number formater.
   */
  private void setUpFormat() {
    numberFormat = NumberFormat.getNumberInstance(Locale.UK);
    numberFormat.setMaximumFractionDigits(0);
  }

} // end of this class
