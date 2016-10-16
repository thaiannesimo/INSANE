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

package br.ufmg.dees.insane.ui.rich.mesh;

import br.ufmg.dees.insane.commons.CmdButton;
import br.ufmg.dees.insane.commons.CmdMenu;
import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.command.CancelCommand;
import br.ufmg.dees.insane.commons.command.CloseAndSaveCommand;
import br.ufmg.dees.insane.commons.command.ColorSettingsCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.CommandHolder;
import br.ufmg.dees.insane.commons.command.CopyObjectsCommand;
import br.ufmg.dees.insane.commons.command.DrawingAreaSettingsCommand;
import br.ufmg.dees.insane.commons.command.ExitCommand;
import br.ufmg.dees.insane.commons.command.GridSettingsCommand;
import br.ufmg.dees.insane.commons.command.HideSelectionCommand;
import br.ufmg.dees.insane.commons.command.LastZoomCommand;
import br.ufmg.dees.insane.commons.command.ListElementsCommand;
import br.ufmg.dees.insane.commons.command.LoadXmlCommand;
import br.ufmg.dees.insane.commons.command.MirrorObjectCommand;
import br.ufmg.dees.insane.commons.command.MoveEdgeCommand;
import br.ufmg.dees.insane.commons.command.MoveObjectsCommand;
import br.ufmg.dees.insane.commons.command.MoveVertexCommand;
import br.ufmg.dees.insane.commons.command.ObjectsInfoCommand;
import br.ufmg.dees.insane.commons.command.OffsetObjectCommand;
import br.ufmg.dees.insane.commons.command.RedrawCommand;
import br.ufmg.dees.insane.commons.command.RemoveObjectsCommand;
import br.ufmg.dees.insane.commons.command.RotateObjectCommand;
import br.ufmg.dees.insane.commons.command.SaveAsXmlCommand;
import br.ufmg.dees.insane.commons.command.SaveXmlCommand;
import br.ufmg.dees.insane.commons.command.ScaleObjectCommand;
import br.ufmg.dees.insane.commons.command.SelectAllCommand;
import br.ufmg.dees.insane.commons.command.SelectAllEdgesCommand;
import br.ufmg.dees.insane.commons.command.SelectAllFacesCommand;
import br.ufmg.dees.insane.commons.command.SelectAllVerticesCommand;
import br.ufmg.dees.insane.commons.command.SelectByNameCommand;
import br.ufmg.dees.insane.commons.command.SelectClearCommand;
import br.ufmg.dees.insane.commons.command.SelectLineCommand;
import br.ufmg.dees.insane.commons.command.SelectMouseCommand;
import br.ufmg.dees.insane.commons.command.SelectWindowCommand;
import br.ufmg.dees.insane.commons.command.SetMoveMouseCommand;
import br.ufmg.dees.insane.commons.command.SetPerspectiveSECommand;
import br.ufmg.dees.insane.commons.command.SetPerspectiveSWCommand;
import br.ufmg.dees.insane.commons.command.SetPlanXYCommand;
import br.ufmg.dees.insane.commons.command.SetPlanXZCommand;
import br.ufmg.dees.insane.commons.command.SetPlanYZCommand;
import br.ufmg.dees.insane.commons.command.SetRotationMouseCommand;
import br.ufmg.dees.insane.commons.command.SetRotationXCommand;
import br.ufmg.dees.insane.commons.command.SetRotationYCommand;
import br.ufmg.dees.insane.commons.command.SetRotationZCommand;
import br.ufmg.dees.insane.commons.command.SetSelectEdgeCommand;
import br.ufmg.dees.insane.commons.command.SetSelectFaceCommand;
import br.ufmg.dees.insane.commons.command.SetSelectVertexCommand;
import br.ufmg.dees.insane.commons.command.SettingsCommand;
import br.ufmg.dees.insane.commons.command.ShowAllCommand;
import br.ufmg.dees.insane.commons.command.ShowDistanceBetweenVerticesCommand;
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
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshJOGLController;
import br.ufmg.dees.insane.ui.rich.mesh.view.MeshJOGLView;
import br.ufmg.dees.insane.ui.rich.mesh.view.MeshJOGLViewState;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.DivideAndCreateMeshCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.GenerateGridBasedMeshCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.GenerateRandomMeshCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.GenerateRandomMeshVariableDistanceCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.LineBasedMeshCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.MeshRefinementCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.PointBasedMeshCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.SetDivisionsCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.SetNodalDistanceCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.SetTransfiniteReferenceCommand;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Observable;
import java.util.ResourceBundle;

import javax.swing.ImageIcon;
import javax.swing.JMenu;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.event.InternalFrameEvent;
import javax.swing.event.InternalFrameListener;

/**
 * Class represents a Internal Internal frame for generate mesh in plane
 * domains.
 * 
 * @author Samuel Silva Penna, Gabriel Neves, Leandro Lopes
 * @since January 2015
 */
public class InternalInterfacePlaneMesh extends InternalInterfaceMesh
    implements InternalFrameListener {

  private static final long serialVersionUID = 1L;

  private String extension = "imesh";

  private IView view = new MeshJOGLView(this);
  private Locale currentLocale;
  private String meshType;
  private static DecimalField dcfAngIncr = new DecimalField();

  // File Commands
  private Command cmdClose = new CloseAndSaveCommand(this, this.extension);
  private Command cmdExit = new ExitCommand(this);
  private Command cmdSaveFile = new SaveXmlCommand(this, this.extension);
  private Command cmdSaveFileAs = new SaveAsXmlCommand(this, this.extension);
  private Command cmdOpenMesh = new LoadXmlCommand(this, this.extension);

  // Windows Commands
  private Command cmdTileView;
  private Command cmdCascadeView;
  private Command cmdAddView;
  private Command cmdModelsAndViews;

  // View Commands
  private Command cmdPan = new SetMoveMouseCommand(this);
  private Command cmdZoom = new ZoomCommand(this);
  private Command cmdZoomIn = new ZoomInCommand(this);
  private Command cmdZoomOut = new ZoomOutCommand(this);
  private Command cmdZoomWheel = new ZoomWheelCommand(this);
  private Command cmdZoomFit = new ZoomExtentsCommand(this);
  private Command cmdZoomAll = new ZoomAllCommand(this);
  private Command cmdLastZoom = new LastZoomCommand(this);
  private Command cmdRedraw = new RedrawCommand(this);
  private Command setScaleMouseCmd; // = new SetScaleMouseCommand(this);
  private Command setRotationMouseCmd = new SetRotationMouseCommand(this);
  private Command setSpinMouseCmd; // = new SetSpinMouseCommand(this);

  private Command cmdSetPlanXY = new SetPlanXYCommand(this);
  private Command cmdSetPlanXZ = new SetPlanXZCommand(this);
  private Command cmdSetPlanYZ = new SetPlanYZCommand(this);
  private Command cmdRotationX = new SetRotationXCommand(this);
  private Command cmdRotationY = new SetRotationYCommand(this);
  private Command cmdRotationZ = new SetRotationZCommand(this);
  private Command cmdPerspectiveSE = new SetPerspectiveSECommand(this);
  private Command cmdPerspectiveSW = new SetPerspectiveSWCommand(this);
  private Command cmdHideSelected = new HideSelectionCommand(this);
  private Command cmdShowSelected = new ShowSelectionCommand(this);
  private Command cmdShowAll = new ShowAllCommand(this);

  // Modify Commands
  private Command cmdCopyObj = new CopyObjectsCommand(this, true);
  private Command cmdMoveObj = new MoveObjectsCommand(this, true);
  private Command cmdMirror = new MirrorObjectCommand(this);
  private Command cmdRotate = new RotateObjectCommand(this);
  private Command cmdScale = new ScaleObjectCommand(this);
  private Command cmdOffset = new OffsetObjectCommand(this);
  private Command cmdMoveEdge = new MoveEdgeCommand(this);
  private Command cmdMoveVertex = new MoveVertexCommand(this);
  // private Command cmdBreakAt = new BreakEdgeUsingVertexCommand(this);
  // private Command cmdBreakRelative = new BreakEdgeRelativeCommand(this);
  // private Command cmdBreakAtLineInters = new
  // BreakEdgeAtIntersectionCommand(this);
  // private Command cmdJoinFrames = new JoinEdgesCommand(this);
  // private Command cmdDivideFrames = new DivideEdgesCommand(this);
  // private Command cmdMakeHole = new MakePolygonalHoleCommand(this);
  // private Command cmdMakeCircularHole = new MakeCircularHoleCommand(this);
  // private Command cmdMakeRetangularHole = new
  // MakeRectangularHoleCommand(this);
  // private Command cmdRemoveHole = new RemoveHoleCommand(this);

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
  private Command cmdSelectOnlyVertex = new SetSelectVertexCommand(this);
  private Command cmdSelectOnlyEdges = new SetSelectEdgeCommand(this);
  private Command cmdSelectOnlyFaces = new SetSelectFaceCommand(this);

  // Mesh Commands
  // private Command cmdSetAttributes = new ChooseAnalysisModelCommand(this);
  // private Command cmdBreakRelative = new BreakEdgeRelativeCommand(this);
  private Command cmdSetDivisions = new SetDivisionsCommand(this);
  private Command cmdSetTransfiniteReference = new SetTransfiniteReferenceCommand(this);
  private Command cmdDelete = new RemoveObjectsCommand(this, true);
  private Command cmdDivideAndCreateMesh = new DivideAndCreateMeshCommand(this);
  private Command cmdCavendish = new GenerateRandomMeshCommand(this);
  private Command cmdSetNodalDistance = new SetNodalDistanceCommand(this);
  private Command cmdVDCavendish = new GenerateRandomMeshVariableDistanceCommand(this);
  private Command cmdGridBased = new GenerateGridBasedMeshCommand(this);
  private Command cmdRefinement = new MeshRefinementCommand(this);
  private Command cmdLineBased = new LineBasedMeshCommand(this);
  private Command cmdPointBased = new PointBasedMeshCommand(this);

  // Inquiry Commands
  private Command cmdDistance = new ShowDistanceBetweenVerticesCommand(this);
  private Command cmdInquiry = new ObjectsInfoCommand(this, true);

  // Settings Commands
  private Command cmdSettings = new SettingsCommand(this, true);
  private Command cmdDrawingAreaSettings = new DrawingAreaSettingsCommand(this);
  private Command cmdGridSettings = new GridSettingsCommand(this);
  private Command cmdAxisSettings; // = new AxisSettingsCommand(this);
  private Command cmdColorsSettings = new ColorSettingsCommand(this, false);

  private Command cmdListElements = new ListElementsCommand(this);

  private Command cmdShowNodesLabels = new ShowVerticesLabelCommand(this);
  private Command cmdShowNodesCoords = new ShowVerticesCoordsCommand(this);
  private Command cmdShowElementsLabels = new ShowFacesLabelCommand(this);

  private Command cmdCancel = new CancelCommand(this);

  // ****************************************************************************
  // Menu Itens
  // ****************************************************************************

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
  private static CmdMenu itemGrid = new CmdMenu(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LimitsSettings.gif")));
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
  private static CmdMenu itemRemoveElem = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Delete16.gif")));
  private static CmdMenu itemCancel = new CmdMenu();

  // Menu Select
  private static JMenu menuSelect = new JMenu();
  private static CmdMenu itemSelect = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Selection.gif")));
  private static CmdMenu itemSelectByLine = new CmdMenu();
  private static CmdMenu itemSelectByWindow = new CmdMenu(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionWindow.gif")));
  private static CmdMenu itemSelectByName = new CmdMenu(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectAllText16.gif")));
  private static CmdMenu itemSelAllVertex = new CmdMenu(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionAllV16.gif")));
  private static CmdMenu itemSelAllEdges = new CmdMenu(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionAllE16.gif")));
  private static CmdMenu itemSelAllFaces = new CmdMenu(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionAllF16.gif")));
  private static CmdMenu itemSelAllBoundaries = new CmdMenu(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectBoundary.gif")));
  private static CmdMenu itemSelectAll = new CmdMenu();
  private static CmdMenu itemDeSelectAll = new CmdMenu(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionClear16.gif")));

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

  // Menu Mesh
  private static JMenu menuMesh = new JMenu();
  private static CmdMenu itemBreak = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Break16.gif")));
  private static CmdMenu itemDivideFramed = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Divide16.gif")));
  private static CmdMenu itemSetTransfiniteReferences = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/size16.gif")));
  private static CmdMenu itemDivideAndCreateMesh = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/tfm25.gif")));
  private static CmdMenu itemCavendish = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/rdm25.gif")));
  private static CmdMenu itemLineBased = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/lbm25.gif")));
  private static CmdMenu itemPointBased = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/pbm25.gif")));
  private static CmdMenu itemSetNodalDistance = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/size16.gif")));
  private static CmdMenu itemCavendishVD = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/cam25.gif")));
  private static CmdMenu itemGridBased = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/grd25.gif")));
  private static CmdMenu itemRefinement = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ref25.gif")));

  // ****************************************************************************
  // ToolBars Butons
  // ****************************************************************************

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
  private static CmdButton btnZoomPrevious = new CmdButton(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomPrevious16.gif")));
  private static CmdButton btnRedraw = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redraw16.gif")));

  // ToolBar Mouse Motion
  private static JToolBar mouseToolBar = new JToolBar();
  private static CmdButton btnPan = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PanOpenIcon.gif")));
  private static CmdButton btnViewScale = new CmdButton(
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
  private static CmdButton btnSelectFace = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionF16.gif")));
  private static CmdButton btnSelectBoundary = new CmdButton(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectBoundary.gif")));
  private static CmdButton btnSelectClear = new CmdButton(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionClear16.gif")));

  // ToolBar Modify
  private static JToolBar modifyToolBar = new JToolBar();
  private static CmdButton btnDelete = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Delete16.gif")));
  private static CmdButton btnCopyObj = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CopyObj16.gif")));
  private static CmdButton btnMoveObj = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Move16.gif")));
  private static CmdButton btnMoveV = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MoveVertex.gif")));
  private static CmdButton btnMoveE = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MoveEdge.gif")));
  private static CmdButton btnStretch = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Stretch.gif")));
  private static CmdButton btnMirror = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Mirror.gif")));
  private static CmdButton btnRotate = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Rotate16.gif")));
  private static CmdButton btnScale = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Scale16.gif")));
  // private static CmdButton btnBreakRelative = new CmdButton(new
  // ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Break16.gif")));
  // private static CmdButton btnDivide = new CmdButton(new
  // ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Divide16.gif")));
  // private static CmdButton btnUndo = new CmdButton(new
  // ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Undo16.gif")));
  // private static CmdButton btnRedo = new CmdButton(new
  // ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redo16.gif")));
  private static CmdButton btnParalela = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Offset.gif")));
  // private static CmdButton btnMakeHole = new CmdButton(new
  // ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Hole.gif")));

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

  // ToolBar Mesh
  private static JToolBar meshToolBar = new JToolBar();
  private static CmdButton btnBreak = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Break16.gif")));
  private static CmdButton btnDivideFramed = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Divide16.gif")));
  private static CmdButton btnSetTransfiniteReferences = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/size16.gif")));
  private static CmdButton btnDivideAndCreateMesh = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/tfm25.gif")));
  private static CmdButton btnCavendish = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/rdm25.gif")));
  private static CmdButton btnPointBased = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/pbm25.gif")));
  private static CmdButton btnLineBased = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/lbm25.gif")));
  private static CmdButton btnSetNodalDistance = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/size16.gif")));
  private static CmdButton btnCavendishVD = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/cam25.gif")));
  private static CmdButton btnGridBased = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/grd25.gif")));
  private static CmdButton btnRefinement = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ref25.gif")));

  // ToolBar OnOff
  private static JToolBar onOffToolBar = new JToolBar();
  private static CmdButton showElementLoadsButton = new CmdButton(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowElementLoad.gif")));
  private static CmdButton showNodalLoadsButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowNodalLoad.gif")));

  // ToolBar Show
  private static JToolBar showToolBar = new JToolBar();
  private static CmdButton showNodesLabelButton = new CmdButton(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowNodesLabel.gif")));
  private static CmdButton showNodesCoordsButton = new CmdButton(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowNodesCoord.gif")));
  private static CmdButton showElementsLabelsButton = new CmdButton(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowElementLabel.gif")));
  private static CmdButton showElementsSectionButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SectionList.gif")));
  private static CmdButton btnShowSelected = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowSelection.gif")));
  private static CmdButton btnShowAll = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowAll.gif")));
  private static CmdButton btnHideSelected = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/HideSelection.gif")));

  // *****************************************************************************

  /**
   * The constructor method. <br>
   * Calls the setInitialInterface() method throwing an exception.
   */
  public InternalInterfacePlaneMesh() {
    // DefineMeshTypeDialog dlg = new DefineMeshTypeDialog(this, true);
    // dlg.setVisible(true);
    this.getView().getViewState().getEdgeVisualizable().setMarkOn(false);
    this.getView().getDrawingArea().recompose();
    this.getView().getDrawingArea().display();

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
    return "InternalInterfaceMeshJOGL";
  }

  /**
   * Initializes the internal frame.
   * 
   * @throws Exception The txt
   */
  public void init() throws Exception {
    this.validate();
    this.getContentPane().add(this.getDrawArea(), BorderLayout.CENTER);
    this.setFonts();
    this.setInitialInterface();
    this.addInternalFrameListener(new InternalFrameListener() {

      public void internalFrameOpened(InternalFrameEvent e) {
        // TODO Auto-generated method stub

      }

      public void internalFrameClosing(InternalFrameEvent e) {
        cmdClose.execute();

      }

      public void internalFrameClosed(InternalFrameEvent e) {
        // TODO Auto-generated method stub

      }

      public void internalFrameIconified(InternalFrameEvent e) {
        // TODO Auto-generated method stub

      }

      public void internalFrameDeiconified(InternalFrameEvent e) {
        // TODO Auto-generated method stub

      }

      public void internalFrameActivated(InternalFrameEvent e) {
        // TODO Auto-generated method stub

      }

      public void internalFrameDeactivated(InternalFrameEvent e) {
        // TODO Auto-generated method stub

      }

    });
  }

  /** Sets the initial Interface. */
  public void setInitialInterface() {
    this.addInternalFrameListener(this);
    // Makes the panelDraw
    this.getDrawArea().setLayout(new BorderLayout());
    this.getDrawArea().removeAll();
    this.getDrawArea().add(((MeshJOGLView) this.view).getDrawingArea(), BorderLayout.CENTER);
    this.getDrawArea().repaint();
    this.getDrawArea().updateUI();

    // Updates the DrawingArea
    DrawingArea da = ((MeshJOGLView) this.view).getDrawingArea();

    da.setBackground(((IView) this.view).getViewState().getBgcolor());
    da.setGridColor(((IView) this.view).getViewState().getGridColor());
    da.removeAllCommands();
    da.setWheelCommand(cmdZoomWheel);
    // da.setMouseWheelDraggedCmd(new SetWheelMoveMouseB2Command(this));
    da.setCursor();
    da.setClickedCommand(null);

    ((MeshJOGLController) ((IView) this.view).getController()).init();
    // Setting the initial limits to use at the zoom commands...
    ((IView) this.view).getViewState().setLimits(((IView) this.view).getViewState().getWidth(),
        ((IView) this.view).getViewState().getHeight(),
        ((IView) this.view).getViewState().getWidth() * 9.0);

    double[] initialLimits = new double[6];

    initialLimits[0] = (((IView) this.view).getViewState().getLimits())[0];
    initialLimits[1] = (((IView) this.view).getViewState().getLimits())[1];
    initialLimits[2] = (((IView) this.view).getViewState().getLimits())[2];
    initialLimits[3] = (((IView) this.view).getViewState().getLimits())[3];
    initialLimits[4] = (((IView) this.view).getViewState().getLimits())[4];
    initialLimits[5] = (((IView) this.view).getViewState().getLimits())[5];

    ((IView) this.view).getViewState().setFirstLimits(initialLimits);

    ((IView) this.view).getViewState().getPreviousLimits().add(initialLimits);

    ((IView) this.view).getDrawingArea().setView((IView) view);
    ((IView) this.view).getDrawingArea().setLimits(((IView) this.view).getViewState().getWidth(),
        ((IView) this.view).getViewState().getHeight(),
        ((IView) this.view).getViewState().getWidth() * 2);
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
   * Sets the Mesh Model to this Internal Interface.
   * 
   * @param dataStructure the half-edge data structure
   */
  public void setMeshModel(HalfEdgeDataStructure dataStructure) {
    ((IView) this.view).getController().setModel(dataStructure);
    ((IView) this.view).getController().init();
    ((IView) this.view).getController().compose();
  }

  /**
   * sets Defaults.
   */
  public void setDefault() {
    ((MeshJOGLViewState) ((MeshJOGLView) this.view).getViewState()).getFaceVisualizable()
        .setIsOn(true);
    ((MeshJOGLViewState) ((MeshJOGLView) this.view).getViewState()).getEdgeVisualizable()
        .setIsOn(true);
    ((MeshJOGLViewState) ((MeshJOGLView) this.view).getViewState()).getEdgeVisualizable()
        .setMarkOn(false);
    ((MeshJOGLViewState) ((MeshJOGLView) this.view).getViewState()).getVertexVisualizable()
        .setIsOn(true);
  }

  /**
   * Gets the Geometric Model.
   * 
   * @return MeshPrepModel
   */
  public HalfEdgeDataStructure getModel() {
    HalfEdgeDataStructure dataStructure;
    dataStructure = ((MeshJOGLController) ((MeshJOGLView) this.getView()).getController())
        .getModel();
    return dataStructure;
  }

  /**
   * Returns the current controller.
   * 
   * @return The current controller.
   */
  public MeshJOGLController getController() {
    return (MeshJOGLController) ((MeshJOGLView) this.getView()).getController();
  }

  /** {@inheritDoc} */
  public void update(Observable arg0, Object arg1) {
    this.getView().getDrawingArea().recompose();
    // this.getModel().setIsModified(true);
    this.setTitle(
        "<+>  " + ((IView) this.view).getController().getModel().getId() + " - " + this.getName());
  }

  /**
   * Return the name of the internal frame.
   * 
   * @return this.getName()
   */
  public String getIntFrameName() {
    return this.getName();
  }

  /** {@inheritDoc} */
  public int getModule() {
    return InsaneConstants.MODULE_MESH;
  }

  /** {@inheritDoc} */
  public ArrayList<JMenu> getMenuList() {
    ArrayList<JMenu> menus = new ArrayList<JMenu>();
    menus.add(getMenuEdit());
    menus.add(getMenuView());
    menus.add(getMenuSelect());
    menus.add(getMenuSettings());
    menus.add(getMenuMesh());
    // menus.add(getMenuModel());
    menus.add(getMenuWindow());
    // itemDivideFramed.setEnabled(true);
    // itemBreak.setEnabled(true);

    ((IView) this.view).getDrawingArea().removeAllCommands();
    this.setMenuFile();
    this.setStateButtons();

    return menus;
  }

  /** {@inheritDoc} */
  public ArrayList<JToolBar> getNorthToolBarList() {
    ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();

    tbs.add(getToolBarFile());
    tbs.add(getToolBarSettings());
    tbs.add(getToolBarMesh());
    // tbs.add(getToolBarModel());
    // btnDivideFramed.setEnabled(true);
    // btnBreak.setEnabled(true);

    return tbs;
  }

  /** {@inheritDoc} */
  public ArrayList<JToolBar> getEastToolBarList() {
    ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();
    tbs.add(getToolBarZoom());
    tbs.add(getToolBarView());
    tbs.add(getToolBarMouse());
    return tbs;
  }

  /** {@inheritDoc} */
  public ArrayList<JToolBar> getWestToolBarList() {
    ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();
    tbs.add(getToolBarSelect());
    tbs.add(getToolBarModify());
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

  /** {@inheritDoc} */
  public void setStateUndoRedo() {
    InsaneInterface frame = ((InsaneInterface) this.getOwner());
    int contUndo = frame.getUndoCmd().getUndoList().size();
    if (contUndo == 0) {
      itemUndo.setEnabled(false);
      btnUndo.setEnabled(false);
    } else {
      // itemUndo.setEnabled(true);
      // btnUndo.setEnabled(true);
    }

    int contRedo = frame.getRedoCmd().getRedoList().size();
    if (contRedo == 0) {
      itemRedo.setEnabled(false);
      btnRedo.setEnabled(false);
    } else {
      // itemRedo.setEnabled(true);
      // btnRedo.setEnabled(true);
    }
  }

  /** Sets the state of the buttons Grid / Snap / Keyboard. */
  private void setStateButtons() {
    InsaneInterface frame = (InsaneInterface) this.getOwner();
    frame.getStatusBar().enableStateButtons();
    frame.getStatusBar().setStateButtons();
    frame.getStatusBar().getKeyBoardButton().setEnabled(true);
    frame.getStatusBar().getKeyBoardButton().setSelected(false);
  }

  /** {@inheritDoc} */
  public void setAllLabels(Locale currentLoc) {
    this.currentLocale = currentLoc;
    ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.UiRichPrep",
        currentLocale);

    this.setTitle(bundle.getString("mesh") + ": " + this.getModelName());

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

    // Menu Mesh
    menuMesh.setText(bundle.getString("uiMesh"));

    itemDivideFramed.setText(bundle.getString("uiDivide"));
    btnDivideFramed.setToolTipText(bundle.getString("uiDivide"));

    itemSetTransfiniteReferences.setText("Difine Transfinite References");
    btnSetTransfiniteReferences.setToolTipText("Difine Transfinite References");

    itemBreak.setText(bundle.getString("uiBreak"));
    btnBreak.setToolTipText(bundle.getString("uiBreak"));

    itemDivideAndCreateMesh.setText("Transfinite Mapping");
    btnDivideAndCreateMesh.setToolTipText("Transfinite Mapping");

    btnCavendish.setToolTipText("Random Mesh");
    itemCavendish.setText("Random Mesh");

    btnLineBased.setToolTipText("Line Based Mesh");
    itemLineBased.setText("Line Based Mesh");

    btnPointBased.setToolTipText("Point Based Mesh");
    itemPointBased.setText("Point Based Mesh");

    btnSetNodalDistance.setToolTipText("Set nodal distance");
    itemSetNodalDistance.setText("Set nodal distance");

    btnCavendishVD.setToolTipText("Concentrated Asymetric Mesh");
    itemCavendishVD.setText("Concentrated Asymetric Mesh");

    btnGridBased.setToolTipText("Grid Based Mesh");
    itemGridBased.setText("Grid Based Mesh");

    btnRefinement.setToolTipText("Mesh Refinement");
    itemRefinement.setText("Mesh Refinement");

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
    itemCancel.setText(bundle.getString("uiCancel"));

    // Menu Select
    menuSelect.setText(bundle.getString("uiMnuSelect"));
    itemSelect.setText(bundle.getString("uiSelect"));
    itemSelectByLine.setText(bundle.getString("uiSelectByLine"));
    itemSelectByWindow.setText(bundle.getString("uiSelectByWindow"));
    itemSelectByName.setText(bundle.getString("uiSelectByName"));
    itemSelectAll.setText(bundle.getString("uiSelectAll"));
    itemDeSelectAll.setText(bundle.getString("uiUnselectAll"));
    itemSelAllVertex.setText(bundle.getString("uiSelectAllNodes"));
    itemSelAllEdges.setText(bundle.getString("uiSelectAllEdges"));
    itemSelAllFaces.setText(bundle.getString("uiSelectAllParElem"));
    itemSelAllBoundaries.setText(bundle.getString("uiSelectAllBoundary"));

    selectToolBar.setName(bundle.getString("uiSelectToolBar"));
    btnSelect.setToolTipText(bundle.getString("uiMnuSelect"));
    btnSelectVertex.setToolTipText(bundle.getString("cmdSelect_msg23"));
    btnSelectEdge.setToolTipText(bundle.getString("cmdSelect_msg21"));
    btnSelectFace.setToolTipText(bundle.getString("cmdSelect_msg25"));
    btnSelectBoundary.setToolTipText(bundle.getString("cmdSelect_msg29"));
    btnSelectClear.setToolTipText(bundle.getString("uiUnselectAll"));

    // Menu and Toolbar Modify
    // menuModify.setText(bundle.getString("uiMnuModify"));
    modifyToolBar.setName(bundle.getString("uiModifyToolBar"));
    //
    // itemOffset.setText(bundle.getString("uiParallel"));
    // btnParalela.setToolTipText(bundle.getString("uiParallel"));
    //
    // itemCopyObj.setText(bundle.getString("uiCopyObj"));
    btnCopyObj.setToolTipText(bundle.getString("uiCopyObj"));
    //
    // itemMoveObj.setText(bundle.getString("uiMoveObj"));
    btnMoveObj.setToolTipText(bundle.getString("uiMoveObj"));
    //
    // itemMoveEdge.setText(bundle.getString("uiMove"));
    btnMoveE.setToolTipText(bundle.getString("uiMove"));
    //
    // itemMoveVertex.setText(bundle.getString("uiMoveNodes"));
    btnMoveV.setToolTipText(bundle.getString("uiMoveNodes"));
    //
    // itemStretch.setText(bundle.getString("uiStretch"));
    btnStretch.setToolTipText(bundle.getString("uiStretch"));
    //
    // itemJoinFrames.setText(bundle.getString("uiJoin"));
    // itemDivide.setText(bundle.getString("uiDivide"));
    //
    // itemMirror.setText(bundle.getString("uiReflexion"));
    btnMirror.setToolTipText(bundle.getString("uiReflexion"));
    //
    // itemRotate.setText(bundle.getString("uiRotation"));
    btnRotate.setToolTipText(bundle.getString("uiRotation"));
    //
    // itemScale.setText(bundle.getString("uiScale"));
    btnScale.setToolTipText(bundle.getString("uiScale"));
    //
    // itemMakeHole.setText(bundle.getString("uiMakeHole"));
    // btnMakeHole.setToolTipText(bundle.getString("uiMakeHole"));
    //
    // itemMakeHoleCir.setText(bundle.getString("uiMakeHoleCir"));
    // itemMakeHoleRet.setText(bundle.getString("uiMakeHoleRet"));
    // itemRemoveHole.setText(bundle.getString("uiRemoveHole"));
    //
    // itemMakeRegion.setText(bundle.getString("uiRegion"));
    // btnRegion.setToolTipText(bundle.getString("uiRegion"));
    //
    // itemDivide.setText(bundle.getString("uiDivide"));
    // btnDivide.setToolTipText(bundle.getString("uiDivide"));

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
    btnViewScale.setToolTipText(bundle.getString("uiViewScale"));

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
    showElementsSectionButton.setToolTipText(bundle.getString("uiShowSectionId"));

  }

  /** {@inheritDoc} */
  public void actionPerformed(ActionEvent evt) {
    // ((NewModelMeshCommand)this.cmdNewModel).setFrame((InsaneInterface)this.getOwner());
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
    itemGrid.setEnabled(true);

    return menuSettings;
  }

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
    itemPan.setEnabled(true);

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
    itemUndo.setEnabled(false);
    itemUndo.setCommand(((InsaneInterface) this.getOwner()).getUndoCmd());
    itemUndo.addActionListener(this);

    menuEdit.add(itemRedo);
    itemRedo.removeListeners();
    itemRedo.setEnabled(false);
    itemRedo.setCommand(((InsaneInterface) this.getOwner()).getRedoCmd());
    itemRedo.addActionListener(this);

    menuEdit.addSeparator();

    menuEdit.add(itemCut);
    itemCut.setEnabled(false);
    itemCut.addActionListener(this);

    menuEdit.add(itemCopy);
    itemCopy.setEnabled(false);
    itemCopy.addActionListener(this);

    menuEdit.add(itemPaste);
    itemPaste.setEnabled(false);
    itemPaste.addActionListener(this);

    menuEdit.add(itemCancel);
    itemCancel.removeListeners();
    itemCancel.setCommand(cmdCancel);
    itemCancel.addActionListener(this);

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
    itemSelectAll.setAccelerator(KeyStroke.getKeyStroke("F8"));

    menuSelect.addSeparator();

    menuSelect.add(itemDeSelectAll);
    itemDeSelectAll.removeListeners();
    itemDeSelectAll.setCommand(cmdSelectClear);
    itemDeSelectAll.addActionListener(this);
    itemDeSelectAll.setAccelerator(KeyStroke.getKeyStroke("F9"));

    return menuSelect;
  }

  /**
   * Makes the Mesh menu with its components.
   * 
   * @return menuMesh
   */
  private JMenu getMenuMesh() {
    menuMesh.removeAll();
    menuMesh.setMnemonic(KeyEvent.VK_N);

    // menuMesh.add(itemBreak);
    // itemBreak.removeListeners();
    // itemBreak.setCommand(cmdBreakRelative);
    // itemBreak.addActionListener(this);

    // if (meshType.equalsIgnoreCase("transfiniteMapping")) {
    menuMesh.add(itemDivideFramed);
    itemDivideFramed.removeListeners();
    itemDivideFramed.setCommand(cmdSetDivisions);
    itemDivideFramed.addActionListener(this);

    menuMesh.add(itemSetTransfiniteReferences);
    itemSetTransfiniteReferences.removeListeners();
    itemSetTransfiniteReferences.setCommand(cmdSetTransfiniteReference);
    itemSetTransfiniteReferences.addActionListener(this);

    menuMesh.add(itemDivideAndCreateMesh);
    itemDivideAndCreateMesh.removeListeners();
    itemDivideAndCreateMesh.setCommand(cmdDivideAndCreateMesh);
    itemDivideAndCreateMesh.addActionListener(this);
    // }

    menuMesh.addSeparator();

    // if (meshType.equalsIgnoreCase("randomNodeGeneration")) {
    menuMesh.add(itemCavendish);
    itemCavendish.removeListeners();
    itemCavendish.setCommand(cmdCavendish);
    itemCavendish.addActionListener(this);
    // }

    menuMesh.addSeparator();

    menuMesh.add(itemPointBased);
    itemPointBased.removeListeners();
    itemPointBased.setCommand(cmdPointBased);
    itemPointBased.addActionListener(this);

    menuMesh.addSeparator();

    menuMesh.add(itemLineBased);
    itemLineBased.removeListeners();
    itemLineBased.setCommand(cmdLineBased);
    itemLineBased.addActionListener(this);

    menuMesh.addSeparator();

    // if (meshType.equalsIgnoreCase("randomNodeGenerationVariableDistance")) {
    menuMesh.add(itemSetNodalDistance);
    itemSetNodalDistance.removeListeners();
    itemSetNodalDistance.setCommand(cmdSetNodalDistance);
    itemSetNodalDistance.addActionListener(this);

    menuMesh.add(itemCavendishVD);
    itemCavendishVD.removeListeners();
    itemCavendishVD.setCommand(cmdVDCavendish);
    itemCavendishVD.addActionListener(this);
    // }

    menuMesh.addSeparator();

    // if (meshType.equalsIgnoreCase("gridBased")) {
    menuMesh.add(itemGridBased);
    itemGridBased.removeListeners();
    itemGridBased.setCommand(cmdGridBased);
    itemGridBased.addActionListener(this);
    // }

    menuMesh.addSeparator();

    menuMesh.add(itemRefinement);
    itemRefinement.removeListeners();
    itemRefinement.setCommand(cmdRefinement);
    itemRefinement.addActionListener(this);

    menuMesh.addSeparator();

    menuMesh.add(itemRemoveElem);
    itemRemoveElem.removeListeners();
    itemRemoveElem.setCommand(cmdDelete);
    itemRemoveElem.addActionListener(this);
    itemRemoveElem.setAccelerator(KeyStroke.getKeyStroke("DELETE"));

    menuMesh.addSeparator();

    // menuMesh.add(itemSetAttributes);
    // itemSetAttributes.removeListeners();
    // itemSetAttributes.setCommand(cmdSetAttributes);
    // itemSetAttributes.addActionListener(this);

    menuMesh.addSeparator();

    menuMesh.add(itemListElements);
    itemListElements.removeListeners();
    itemListElements.setCommand(cmdListElements);
    itemListElements.addActionListener(this);

    return menuMesh;
  }

  // ****************************************************************************
  // ToolBars
  // ****************************************************************************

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
    btnUndo.setEnabled(true);

    fileToolBar.add(btnRedo);
    setDimensionButtons(btnRedo);
    btnRedo.removeListeners();
    btnRedo.setCommand(((InsaneInterface) this.getOwner()).getRedoCmd());
    btnRedo.addActionListener(this);
    btnRedo.setEnabled(true);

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
   * Makes the ToolBar Mesh with its components.
   * 
   * @return meshToolBar
   */
  private JToolBar getToolBarMesh() {
    meshToolBar.removeAll();
    meshToolBar.setFloatable(true);

    // meshToolBar.add(btnBreak);
    // setDimensionButtons(btnBreak);
    // btnBreak.removeListeners();
    // btnBreak.setCommand(cmdBreakRelative);
    // btnBreak.addActionListener(this);

    // if (meshType.equalsIgnoreCase("transfiniteMapping")) {
    meshToolBar.add(btnDivideFramed);
    setDimensionButtons(btnDivideFramed);
    btnDivideFramed.removeListeners();
    btnDivideFramed.setCommand(cmdSetDivisions);
    btnDivideFramed.addActionListener(this);

    meshToolBar.add(btnSetTransfiniteReferences);
    setDimensionButtons(btnSetTransfiniteReferences);
    btnSetTransfiniteReferences.removeListeners();
    btnSetTransfiniteReferences.setCommand(cmdSetTransfiniteReference);
    btnSetTransfiniteReferences.addActionListener(this);

    meshToolBar.add(btnDivideAndCreateMesh);
    setDimensionButtons(btnDivideAndCreateMesh);
    btnDivideAndCreateMesh.removeListeners();
    btnDivideAndCreateMesh.setCommand(cmdDivideAndCreateMesh);
    btnDivideAndCreateMesh.addActionListener(this);

    ((MeshJOGLViewState) ((MeshJOGLView) this.view).getViewState()).getEdgeVisualizable()
        .setMarkOn(false);
    this.getView().getDrawingArea().recompose();
    this.getView().getDrawingArea().display();
    // }

    meshToolBar.addSeparator();

    // if (meshType.equalsIgnoreCase("randomNodeGeneration")) {
    meshToolBar.add(btnCavendish);
    setDimensionButtons(btnCavendish);
    btnCavendish.removeListeners();
    btnCavendish.setCommand(cmdCavendish);
    btnCavendish.addActionListener(this);

    // ((MeshJOGLViewState) ((MeshJOGLView)
    // this.view).getViewState()).getEdgeVisualizable().setMarkOn(false);
    // this.getView().getDrawingArea().recompose();
    // this.getView().getDrawingArea().display();
    // }

    meshToolBar.addSeparator();

    // if (meshType.equalsIgnoreCase("randomNodeGeneration")) {
    meshToolBar.add(btnPointBased);
    setDimensionButtons(btnPointBased);
    btnPointBased.removeListeners();
    btnPointBased.setCommand(cmdPointBased);
    btnPointBased.addActionListener(this);

    meshToolBar.addSeparator();

    meshToolBar.add(btnLineBased);
    setDimensionButtons(btnLineBased);
    btnLineBased.removeListeners();
    btnLineBased.setCommand(cmdLineBased);
    btnLineBased.addActionListener(this);

    meshToolBar.addSeparator();

    // if (meshType.equalsIgnoreCase("randomNodeGenerationVariableDistance")) {
    meshToolBar.add(btnSetNodalDistance);
    setDimensionButtons(btnSetNodalDistance);
    btnSetNodalDistance.removeListeners();
    btnSetNodalDistance.setCommand(cmdSetNodalDistance);
    btnSetNodalDistance.addActionListener(this);

    meshToolBar.add(btnCavendishVD);
    setDimensionButtons(btnCavendishVD);
    btnCavendishVD.removeListeners();
    btnCavendishVD.setCommand(cmdVDCavendish);
    btnCavendishVD.addActionListener(this);

    ((MeshJOGLViewState) ((MeshJOGLView) this.view).getViewState()).getVertexVisualizable()
        .setIsOn(true);
    // ((MeshJOGLViewState) ((MeshJOGLView)
    // this.view).getViewState()).getEdgeVisualizable().setMarkOn(false);
    // this.getView().getDrawingArea().recompose();
    // this.getView().getDrawingArea().display();
    // }

    meshToolBar.addSeparator();

    // if (meshType.equalsIgnoreCase("gridBased")) {
    meshToolBar.add(btnGridBased);
    setDimensionButtons(btnGridBased);
    btnGridBased.removeListeners();
    btnGridBased.setCommand(cmdGridBased);
    btnGridBased.addActionListener(this);

    // ((MeshJOGLViewState) ((MeshJOGLView)
    // this.view).getViewState()).getEdgeVisualizable().setMarkOn(false);
    // this.getView().getDrawingArea().recompose();
    // this.getView().getDrawingArea().display();
    // }

    meshToolBar.addSeparator();

    meshToolBar.add(btnRefinement);
    setDimensionButtons(btnRefinement);
    btnRefinement.removeListeners();
    btnRefinement.setCommand(cmdRefinement);
    btnRefinement.addActionListener(this);

    meshToolBar.addSeparator();

    // meshToolBar.add(btnSetAttributes);
    // setDimensionButtons(btnSetAttributes);
    // btnSetAttributes.removeListeners();
    // btnSetAttributes.setCommand(cmdSetAttributes);
    // btnSetAttributes.addActionListener(this);

    return meshToolBar;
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
    btnPan.setEnabled(true);

    mouseToolBar.add(btnViewScale);
    setDimensionButtons(btnViewScale);
    btnViewScale.removeListeners();
    btnViewScale.setCommand(setScaleMouseCmd);
    btnViewScale.addActionListener(this);
    btnViewScale.setEnabled(false);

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
    // viewToolBar.add(dcfAngIncr);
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
   * Makes the ToolBar Modify with its components.
   * 
   * @return modifyToolBar
   */
  private JToolBar getToolBarModify() {
    modifyToolBar.removeAll();
    modifyToolBar.setFloatable(true);

    modifyToolBar.add(btnDelete);
    setDimensionButtons(btnDelete);
    btnDelete.removeListeners();
    btnDelete.setCommand(cmdDelete);
    btnDelete.addActionListener(this);

    modifyToolBar.add(btnCopyObj);
    setDimensionButtons(btnCopyObj);
    btnCopyObj.removeListeners();
    btnCopyObj.setCommand(cmdCopyObj);
    btnCopyObj.addActionListener(this);

    modifyToolBar.add(btnParalela);
    setDimensionButtons(btnParalela);
    btnParalela.removeListeners();
    btnParalela.setCommand(cmdOffset);
    btnParalela.addActionListener(this);

    modifyToolBar.add(btnMoveObj);
    setDimensionButtons(btnMoveObj);
    btnMoveObj.removeListeners();
    btnMoveObj.setCommand(cmdMoveObj);
    btnMoveObj.addActionListener(this);

    modifyToolBar.add(btnMoveV);
    setDimensionButtons(btnMoveV);
    btnMoveV.removeListeners();
    btnMoveV.setCommand(cmdMoveVertex);
    btnMoveV.addActionListener(this);

    modifyToolBar.add(btnMoveE);
    setDimensionButtons(btnMoveE);
    btnMoveE.removeListeners();
    btnMoveE.setCommand(cmdMoveEdge);
    btnMoveE.addActionListener(this);

    modifyToolBar.add(btnMirror);
    setDimensionButtons(btnMirror);
    btnMirror.removeListeners();
    btnMirror.setCommand(this.cmdMirror);
    btnMirror.addActionListener(this);

    modifyToolBar.add(btnRotate);
    setDimensionButtons(btnRotate);
    btnRotate.removeListeners();
    btnRotate.setCommand(cmdRotate);
    btnRotate.addActionListener(this);

    modifyToolBar.add(btnScale);
    setDimensionButtons(btnScale);
    btnScale.removeListeners();
    btnScale.setCommand(cmdScale);
    btnScale.addActionListener(this);

    // modifyToolBar.add(btnDivide);
    // setDimensionButtons(btnDivide);
    // btnDivide.removeListeners();
    // btnDivide.setCommand(cmdDivideFrames);
    // btnDivide.addActionListener(this);
    //
    // modifyToolBar.add(btnBreakRelative);
    // setDimensionButtons(btnBreakRelative);
    // btnBreakRelative.removeListeners();
    // btnBreakRelative.setCommand(this.cmdBreakRelative);
    // btnBreakRelative.addActionListener(this);
    //
    // modifyToolBar.add(btnRegion);
    // setDimensionButtons(btnRegion);
    // btnRegion.removeListeners();
    // btnRegion.setCommand(cmdDrawRegion);
    // btnRegion.addActionListener(this);
    //
    // modifyToolBar.add(btnMakeHole);
    // setDimensionButtons(btnMakeHole);
    // btnMakeHole.removeListeners();
    // btnMakeHole.setCommand(cmdMakeRetangularHole);
    // btnMakeHole.addActionListener(this);

    return modifyToolBar;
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

    selectToolBar.add(btnSelectFace);
    setDimensionButtons(btnSelectFace);
    btnSelectFace.removeListeners();
    btnSelectFace.setCommand(cmdSelectOnlyFaces);
    btnSelectFace.addActionListener(this);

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
    showElementsLabelsButton.setCommand(cmdShowElementsLabels);
    showElementsLabelsButton.addActionListener(this);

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
   * @return the itemSelAllFaces
   */
  public static CmdMenu getItemSelAllFaces() {
    return itemSelAllFaces;
  }

  /**
   * Updates the state of the show buttons.
   */
  private void updateShowButtons() {
    Color c = new Color(238, 238, 238);
    if (this.getView().getViewState().getNodalLoadVisualizable().isOn()) {
      InternalInterfaceUnidimensionalMesh.getShowNodalLoadsButton().setBackground(Color.cyan);
    } else {
      InternalInterfaceUnidimensionalMesh.getShowNodalLoadsButton().setBackground(c);
    }

    if (this.getView().getViewState().getElementLoadVisualizable().isOn()) {
      InternalInterfaceUnidimensionalMesh.getShowElementLoadsButton().setBackground(Color.cyan);
    } else {
      InternalInterfaceUnidimensionalMesh.getShowElementLoadsButton().setBackground(c);
    }

    if (this.getView().getViewState().getVertexVisualizable().isLabelOn()) {
      InternalInterfaceUnidimensionalMesh.getShowNodesLabelButton().setBackground(Color.cyan);
    } else {
      InternalInterfaceUnidimensionalMesh.getShowNodesLabelButton().setBackground(c);
    }

    if (this.getView().getViewState().getVertexVisualizable().isCoordsOn()) {
      InternalInterfaceUnidimensionalMesh.getShowNodesCoordsButton().setBackground(Color.cyan);
    } else {
      InternalInterfaceUnidimensionalMesh.getShowNodesCoordsButton().setBackground(c);
    }

    if (this.getView().getViewState().getFaceVisualizable().isLabelOn()) {
      InternalInterfaceUnidimensionalMesh.getShowElementsLabelsButton().setBackground(Color.cyan);
    } else {
      InternalInterfaceUnidimensionalMesh.getShowElementsLabelsButton().setBackground(c);
    }

    if (this.getView().getViewState().getFaceVisualizable().isSectionIdOn()) {
      InternalInterfaceUnidimensionalMesh.getShowElementsSectionButton().setBackground(Color.cyan);
    } else {
      InternalInterfaceUnidimensionalMesh.getShowElementsSectionButton().setBackground(c);
    }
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

  /** {@inheritDoc} */
  public void internalFrameActivated(InternalFrameEvent e) {
    // TODO Auto-generated method stub

  }

  /** {@inheritDoc} */
  public void internalFrameClosed(InternalFrameEvent e) {
    // TODO Auto-generated method stub

  }

  /** {@inheritDoc} */
  public void internalFrameClosing(InternalFrameEvent e) {
    // TODO Auto-generated method stub

  }

  /** {@inheritDoc} */
  public void internalFrameDeactivated(InternalFrameEvent e) {
    // TODO Auto-generated method stub

  }

  /** {@inheritDoc} */
  public void internalFrameDeiconified(InternalFrameEvent e) {
    // TODO Auto-generated method stub

  }

  /** {@inheritDoc} */
  public void internalFrameIconified(InternalFrameEvent e) {
    // TODO Auto-generated method stub

  }

  /** {@inheritDoc} */
  public void internalFrameOpened(InternalFrameEvent e) {
    // TODO Auto-generated method stub

  }

  @Override
  public void setModel(HalfEdgeDataStructure model) {
    // TODO Auto-generated method stub

  }

  /**
   * @return meshType
   */
  public String getMeshType() {
    return meshType;
  }

  /**
   * @param meshType type
   */
  public void setMeshType(String meshType) {
    this.meshType = meshType;
  }

}