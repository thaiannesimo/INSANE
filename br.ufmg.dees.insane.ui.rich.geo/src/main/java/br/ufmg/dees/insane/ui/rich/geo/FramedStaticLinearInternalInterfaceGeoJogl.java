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

package br.ufmg.dees.insane.ui.rich.geo;

import br.ufmg.dees.insane.commons.CmdButton;
import br.ufmg.dees.insane.commons.CmdMenu;
import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.InsaneProperties;
import br.ufmg.dees.insane.commons.command.AxisSettingsCommand;
import br.ufmg.dees.insane.commons.command.BreakEdgeAtIntersectionCommand;
import br.ufmg.dees.insane.commons.command.BreakEdgeRelativeCommand;
import br.ufmg.dees.insane.commons.command.ColorSettingsCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.CommandHolder;
import br.ufmg.dees.insane.commons.command.CopyObjectsCommand;
import br.ufmg.dees.insane.commons.command.DivideEdgesCommand;
import br.ufmg.dees.insane.commons.command.DrawArcCommand;
import br.ufmg.dees.insane.commons.command.DrawBeamCommand;
import br.ufmg.dees.insane.commons.command.DrawCircleCommand;
import br.ufmg.dees.insane.commons.command.DrawCubicCommand;
import br.ufmg.dees.insane.commons.command.DrawEdgeCommand;
import br.ufmg.dees.insane.commons.command.DrawFrameCylindricalShellCommand;
import br.ufmg.dees.insane.commons.command.DrawFrameSphericalDomeCommand;
import br.ufmg.dees.insane.commons.command.DrawGridCommand;
import br.ufmg.dees.insane.commons.command.DrawHoweTrussCommand;
import br.ufmg.dees.insane.commons.command.DrawMultilineCommand;
import br.ufmg.dees.insane.commons.command.DrawPlaneFrameCommand;
import br.ufmg.dees.insane.commons.command.DrawPrattTrussCommand;
import br.ufmg.dees.insane.commons.command.DrawQuadCommand;
import br.ufmg.dees.insane.commons.command.DrawRectangleCommand;
import br.ufmg.dees.insane.commons.command.DrawRectangularHoweTrussCommand;
import br.ufmg.dees.insane.commons.command.DrawRectangularPrattTrussCommand;
import br.ufmg.dees.insane.commons.command.DrawSpaceFrameCommand;
import br.ufmg.dees.insane.commons.command.DrawVertexCommand;
import br.ufmg.dees.insane.commons.command.DrawingAreaSettingsCommand;
import br.ufmg.dees.insane.commons.command.GridSettingsCommand;
import br.ufmg.dees.insane.commons.command.HideSelectionCommand;
import br.ufmg.dees.insane.commons.command.JoinEdgesCommand;
import br.ufmg.dees.insane.commons.command.LastZoomCommand;
import br.ufmg.dees.insane.commons.command.ListElementsCommand;
import br.ufmg.dees.insane.commons.command.LoadXmlCommand;
import br.ufmg.dees.insane.commons.command.MirrorObjectCommand;
import br.ufmg.dees.insane.commons.command.MoveObjectsCommand;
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
import br.ufmg.dees.insane.commons.command.SelectAllVerticesCommand;
import br.ufmg.dees.insane.commons.command.SelectByNameCommand;
import br.ufmg.dees.insane.commons.command.SelectClearCommand;
import br.ufmg.dees.insane.commons.command.SelectCommand;
import br.ufmg.dees.insane.commons.command.SelectLineCommand;
import br.ufmg.dees.insane.commons.command.SelectMouseCommand;
import br.ufmg.dees.insane.commons.command.SelectWindowCommand;
import br.ufmg.dees.insane.commons.command.SetMoveMouseCommand;
import br.ufmg.dees.insane.commons.command.SetMoveWheelCommand;
import br.ufmg.dees.insane.commons.command.SetPerspectiveSeCommand;
import br.ufmg.dees.insane.commons.command.SetPerspectiveSwCommand;
import br.ufmg.dees.insane.commons.command.SetPlanXyCommand;
import br.ufmg.dees.insane.commons.command.SetPlanXzCommand;
import br.ufmg.dees.insane.commons.command.SetPlanYzCommand;
import br.ufmg.dees.insane.commons.command.SetRotationMouseCommand;
import br.ufmg.dees.insane.commons.command.SetRotationXCommand;
import br.ufmg.dees.insane.commons.command.SetRotationYCommand;
import br.ufmg.dees.insane.commons.command.SetRotationZCommand;
import br.ufmg.dees.insane.commons.command.SetSelectEdgeCommand;
import br.ufmg.dees.insane.commons.command.SetSelectVertexCommand;
import br.ufmg.dees.insane.commons.command.SettingsCommand;
import br.ufmg.dees.insane.commons.command.ShowAllCommand;
import br.ufmg.dees.insane.commons.command.ShowDistanceBetweenVerticesCommand;
import br.ufmg.dees.insane.commons.command.ShowSelectionCommand;
import br.ufmg.dees.insane.commons.command.ZoomAllCommand;
import br.ufmg.dees.insane.commons.command.ZoomCommand;
import br.ufmg.dees.insane.commons.command.ZoomExtentsCommand;
import br.ufmg.dees.insane.commons.command.ZoomInCommand;
import br.ufmg.dees.insane.commons.command.ZoomOutCommand;
import br.ufmg.dees.insane.commons.command.ZoomWheelCommand;
import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.view.jogl.ViewState;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.ui.rich.geo.controller.GeoJoglPrepController;
import br.ufmg.dees.insane.ui.rich.geo.view.GeoJoglView;
import br.ufmg.dees.insane.ui.rich.geo.view.command.CloseFrameGeoCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.ExitGeoFrameCommand;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.KeyEvent;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JMenu;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;
import javax.swing.event.InternalFrameEvent;
import javax.swing.event.InternalFrameListener;

/**
 * FramedStaticLinearInternalInterfaceGeoJogl class.
 * @author Carlos Henrique Belem Vilela, Samuel Silva Penna & Roque Pitangueira
 * @since 17 out 2008
 */
public class FramedStaticLinearInternalInterfaceGeoJogl extends InternalInterfaceGeoJogl
    implements InternalFrameListener {

  private static final long serialVersionUID = 1L;
  private Locale currentLocale;

  private IView view = new GeoJoglView(this);
  private InsaneProperties properties = new InsaneProperties();
  private JPanel drawArea = new JPanel();
  private ArrayList<Command> undoList = new ArrayList<Command>();

  private NumberFormat numberFormat;

  private static DecimalField dcfAngIncr = new DecimalField();
  private DecimalField zLockField = new DecimalField();

  // File Commands
  private Command cmdOpen = new LoadXmlCommand(this, "igeo");
  private Command cmdSaveFile = new SaveXmlCommand(this, "igeo");
  private Command cmdSaveFileAs = new SaveAsXmlCommand(this, "igeo");
  private Command cmdClose = new CloseFrameGeoCommand(this);
  private Command cmdExit = new ExitGeoFrameCommand(this);

  // View Commands
  private Command cmdPan = new SetMoveMouseCommand(this);
  private Command cmdZoom = new ZoomCommand(this);
  private Command cmdZoomIn = new ZoomInCommand(this);
  private Command cmdZoomOut = new ZoomOutCommand(this);
  private Command cmdZoomFit = new ZoomExtentsCommand(this);
  private Command cmdZoomAll = new ZoomAllCommand(this);
  private Command cmdLastZoom = new LastZoomCommand(this);
  private Command cmdRedraw = new RedrawCommand(this);
  private Command cmdSetPlanXy = new SetPlanXyCommand(this);
  private Command cmdSetPlanXz = new SetPlanXzCommand(this);
  private Command cmdSetPlanYz = new SetPlanYzCommand(this);
  private Command cmdRotationX = new SetRotationXCommand(this);
  private Command cmdRotationY = new SetRotationYCommand(this);
  private Command cmdRotationZ = new SetRotationZCommand(this);
  private Command cmdPerspectiveSe = new SetPerspectiveSeCommand(this);
  private Command cmdPerspectiveSw = new SetPerspectiveSwCommand(this);
  private Command cmdShowSelected = new ShowSelectionCommand(this);
  private Command cmdHideSelected = new HideSelectionCommand(this);
  private Command cmdShowAll = new ShowAllCommand(this);
  private Command setRotationMouseCmd = new SetRotationMouseCommand(this);

  // Modify Commands
  private Command cmdCopyObj = new CopyObjectsCommand(this, false);
  private Command cmdMoveObj = new MoveObjectsCommand(this, false);
  private Command cmdMirror = new MirrorObjectCommand(this);
  private Command cmdRotate = new RotateObjectCommand(this);
  private Command cmdScale = new ScaleObjectCommand(this);
  private Command cmdDelete = new RemoveObjectsCommand(this, false);
  private Command cmdDistance = new ShowDistanceBetweenVerticesCommand(this);
  private Command cmdOffset = new OffsetObjectCommand(this);
  private Command cmdBreakRelative = new BreakEdgeRelativeCommand(this);
  private Command cmdBreakAtLineInters = new BreakEdgeAtIntersectionCommand(this);
  private Command cmdJoinFrames = new JoinEdgesCommand(this);
  private Command cmdDivideFrames = new DivideEdgesCommand(this);

  // Draw Commands
  private Command cmdDrawMultiline = new DrawMultilineCommand(this, false);
  private Command cmdDrawEdge = new DrawEdgeCommand(this);
  private Command cmdDrawVertex = new DrawVertexCommand(this);
  private Command cmdDrawRectangle = new DrawRectangleCommand(this);
  private Command cmdDrawQuadCurve = new DrawQuadCommand(this, false);
  private Command cmdDrawCubicCurve = new DrawCubicCommand(this, false);
  private Command cmdDrawCircle = new DrawCircleCommand(this, false);
  private Command cmdDrawArc = new DrawArcCommand(this, false);

  // Settings Commands
  private Command cmdSettings = new SettingsCommand(this, false);
  private Command cmdDrawingAreaSettings = new DrawingAreaSettingsCommand(this);
  private Command cmdGridSettings = new GridSettingsCommand(this);
  private Command cmdAxisSettings = new AxisSettingsCommand(this);
  private Command cmdColorsSettings = new ColorSettingsCommand(this, false);

  // Select Commands
  private Command cmdSelectObj = new SelectMouseCommand(this);
  private Command cmdSelectByLine = new SelectLineCommand(this);
  private Command cmdSelectByWindow = new SelectWindowCommand(this);
  private Command cmdSelectAll = new SelectAllCommand(this);
  private Command cmdSelectAllEdges = new SelectAllEdgesCommand(this);
  private Command cmdSelectAllVertex = new SelectAllVerticesCommand(this);
  private Command cmdSelectClear = new SelectClearCommand(this);
  private Command cmdSelectOnlyVertex = new SetSelectVertexCommand(this);
  private Command cmdSelectOnlyEdges = new SetSelectEdgeCommand(this);
  private Command cmdSelectByName = new SelectByNameCommand(this, false);

  // Inquiry Commands
  private Command cmdListElements = new ListElementsCommand(this);
  private Command cmdObjectsInfo = new ObjectsInfoCommand(this, false);

  // Builded-Up Structures Commands
  private Command cmdDrawPlaneFrame = new DrawPlaneFrameCommand(this);
  private Command cmdDrawSpaceFrame = new DrawSpaceFrameCommand(this);
  private Command cmdDrawGrid = new DrawGridCommand(this);
  private Command cmdDrawBeam = new DrawBeamCommand(this);
  private Command cmdDrawPrattTruss = new DrawPrattTrussCommand(this);
  private Command cmdDrawRPrattTruss = new DrawRectangularPrattTrussCommand(this);
  private Command cmdDrawHoweTruss = new DrawHoweTrussCommand(this);
  private Command cmdDrawRHoweTruss = new DrawRectangularHoweTrussCommand(this);
  private Command cmdDrawFSphericalDome = new DrawFrameSphericalDomeCommand(this);
  private Command cmdDrawFCyShell = new DrawFrameCylindricalShellCommand(this);

  // WorkPlane Command
  // private Command cmdWorkPlane; //= new SetWorkPlaneCommand(this);

  // Help Command
  // private Command cmdOpenHelp; //= new OpenHelpCommand();

  // ****************************************************************************
  // Menu Itens
  // ****************************************************************************

  // Menu Modify
  private static JMenu menuModify = new JMenu();
  private static CmdMenu itemDelete = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Delete16.gif")));
  private static CmdMenu itemOffset = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Offset.gif")));
  private static CmdMenu itemMoveObj = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Move16.gif")));
  private static CmdMenu itemCopyObj = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CopyObj16.gif")));
  private static CmdMenu itemMoveEdge = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MoveEdge.gif")));
  private static CmdMenu itemMoveVertex = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MoveVertex.gif")));
  private static CmdMenu itemStretch = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Stretch.gif")));
  private static CmdMenu itemJoinFrames = new CmdMenu();
  private static CmdMenu itemDivide = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Divide16.gif")));
  private static CmdMenu itemMirror = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Mirror.gif")));
  private static CmdMenu itemRotate = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Rotate16.gif")));
  private static CmdMenu itemScale = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Scale16.gif")));

  // Menu Inquiry
  private static JMenu menuInquiry = new JMenu();
  private static CmdMenu itemObjectInfo = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Information24.gif")));
  private static CmdMenu itemDist = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Distance.gif")));
  private static CmdMenu itemListElements = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Report16.gif")));

  // Menu Break
  private static JMenu menuBreak = new JMenu();
  private static CmdMenu itemBreakRelative = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Break16.gif")));
  private static CmdMenu itemBreakAtLineInters = new CmdMenu();

  // Menu Window
  private static JMenu menuWindow = new JMenu();
  private static CmdMenu itemCascade = new CmdMenu();
  private static CmdMenu itemTile = new CmdMenu();
  private static CmdMenu itemHelp = new CmdMenu();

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
  private static CmdMenu itemLockZ = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LockZ.gif")));

  // Menu Draw
  private static JMenu menuDraw = new JMenu();
  private static CmdMenu itemDrawVertex = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Point16.gif")));
  private static CmdMenu itemDrawEdge = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Line16.gif")));
  private static CmdMenu itemMultiline = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Polyline16.gif")));
  private static CmdMenu itemRectangle = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Rectangle.gif")));
  private static CmdMenu itemQuad = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Quad16.gif")));
  private static CmdMenu itemCubic = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Cubic16.gif")));
  private static CmdMenu itemDrawCircle = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Circle.gif")));
  private static CmdMenu itemDrawArc = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ArcCSE.gif")));

  private static CmdMenu itemDrawPFrame = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Frame.gif")));
  private static CmdMenu itemDrawSpaceFrame = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SpaceFrame.gif")));
  private static CmdMenu itemDrawGrid = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Grid16.gif")));
  private static CmdMenu itemDrawBeam = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/VigaCont16.gif")));
  private static CmdMenu itemDrawPrattTruss = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PrattTruss.png")));
  private static CmdMenu itemDrawRPrattTruss = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RectangularPrattTruss1.png")));
  private static CmdMenu itemDrawHoweTruss = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/HoweTruss.png")));
  private static CmdMenu itemDrawRHoweTruss = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RectangularHoweTruss1.png")));
  private static CmdMenu itemDrawFSphericalDome = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SphericalDome.gif")));
  private static CmdMenu itemDrawFCyShell = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/FrameCylindricalShell.gif")));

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
  private static CmdMenu itemCancel = new CmdMenu();

  // Menu Select
  private static JMenu menuSelect = new JMenu();
  private static CmdMenu itemSelect = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Selection.gif")));
  private static CmdMenu itemSelectByLine = new CmdMenu();
  private static CmdMenu itemSelectByWindow = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionWindow.gif")));
  private static CmdMenu itemSelectByName = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectAllText16.gif")));
  private static CmdMenu itemSelAllEdges = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionAllE16.gif")));
  private static CmdMenu itemSelAllVertex = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionAllV16.gif")));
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
  private static CmdMenu itemViewScale = new CmdMenu(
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

  // ****************************************************************************
  // ToolBars
  // ****************************************************************************

  // ToolBar File
  private static JToolBar fileToolBar = new JToolBar();
  private static CmdButton btnNewMdl = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/New16.gif")));
  private static CmdButton btnOpen = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Open16.gif")));
  private static CmdButton btnSave = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Save16.gif")));
  private static CmdButton btnSaveAs = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SaveAs16.gif")));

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
  private static JToolBar mouseToolBar = new JToolBar("MouseMotion");
  private static CmdButton btnPan = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PanOpenIcon.gif")));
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

  // ToolBar Draw
  private static JToolBar drawToolBar = new JToolBar();
  private static CmdButton btnVertex = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Point16.gif")));
  private static CmdButton btnEdge = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Line16.gif")));
  private static CmdButton btnMultiline = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Polyline16.gif")));
  private static CmdButton btnRectangle = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Rectangle.gif")));
  private static CmdButton btnQuadCurve = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Quad16.gif")));
  private static CmdButton btnCubicCurve = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Cubic16.gif")));
  private static CmdButton btnCircle = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Circle.gif")));
  private static CmdButton btnArc = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ArcCSE.gif")));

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
  private static CmdButton btnSelectClear = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionClear16.gif")));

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
  private static CmdButton btnBreakRelative = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Break16.gif")));
  private static CmdButton btnDivide = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Divide16.gif")));
  private static CmdButton btnUndo = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Undo16.gif")));
  private static CmdButton btnRedo = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redo16.gif")));
  private static CmdButton btnParalela = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Offset.gif")));

  // ToolBar Inquiry
  private static JToolBar inquiryToolBar = new JToolBar();
  private static CmdButton btnDistance = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Distance.gif")));
  private static CmdButton btnObjectInfo = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Information24.gif")));

  // ToolBar Settings
  private static JToolBar settingsToolBar = new JToolBar();
  private static CmdButton btnAxis = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/AxisXYZ.gif")));
  private static CmdButton btnVEF = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SettingsVEF.gif")));
  private static CmdButton btnColors = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Colors16.gif")));
  private static CmdButton btnLockZ = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LockZ.gif")));

  // ToolBar WorkPlane
  private static JToolBar workPlaneToolBar = new JToolBar();
  // private static CmdButton btnWorkPlane = new CmdButton("Plano XY - Z =
  // 0.00");

  // ToolBar Show
  private static JToolBar showElemToolBar = new JToolBar();
  private static CmdButton btnShowSelected = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowSelection.gif")));
  private static CmdButton btnShowAll = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowAll.gif")));
  private static CmdButton btnHideSelected = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/HideSelection.gif")));

  // ToolBar BuildedUp Structures
  private static JToolBar buildUpStructures = new JToolBar();
  private static CmdButton btnPlaneFrame = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Frame.gif")));
  private static CmdButton btnSpaceFrame = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SpaceFrame.gif")));
  private static CmdButton btnGrid = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Grid16.gif")));
  private static CmdButton btnBeam = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/VigaCont16.gif")));
  private static CmdButton btnPrattTruss = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PrattTruss.png")));
  private static CmdButton btnRPrattTruss = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RectangularPrattTruss1.png")));
  private static CmdButton btnHoweTruss = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/HoweTruss.png")));
  private static CmdButton btnRHoweTruss = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RectangularHoweTruss1.png")));
  private static CmdButton btnFSphericalDome = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SphericalDome.gif")));
  private static CmdButton btnFCylindricalShell = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/FrameCylindricalShell.gif")));

  // private static CmdButton cut = new CmdButton(new
  // ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Cut16.gif")));
  // private static CmdButton copy = new CmdButton(new
  // ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Copy16.gif")));
  // private static CmdButton paste = new CmdButton(new
  // ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Paste16.gif")));

  /**
   * The constructor.
   */
  public FramedStaticLinearInternalInterfaceGeoJogl() {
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
   * @throws Exception an exception
   */
  private void init() throws Exception {
    setUpFormat();
    this.setTitle("INSANE Geometry " + InsaneProperties.getVersion());
    this.setFonts();
    this.setMaximizable(true);
    this.setClosable(true);
    this.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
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
    this.getContentPane().setLayout(new BorderLayout());

    this.drawArea.setLayout(new GridLayout());
    this.drawArea.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    this.drawArea.add(((IView) this.view).getDrawingArea(), BorderLayout.CENTER);
    this.getContentPane().add(drawArea, BorderLayout.CENTER);
    this.addInternalFrameListener(this);
    this.setInitialInterface();

    ((GeoJoglPrepController) ((GeoJoglView) this.view).getController()).init();
    ((GeoJoglView) this.view).getViewState().setLimits(((GeoJoglView) this.view).getViewState().getWidth(),
        ((GeoJoglView) this.view).getViewState().getHeight(), ((GeoJoglView) this.view).getViewState().getWidth() * 9);

    double[] initialLimits = new double[6];

    initialLimits[0] = (((GeoJoglView) this.view).getViewState().getLimits())[0];
    initialLimits[1] = (((GeoJoglView) this.view).getViewState().getLimits())[1];
    initialLimits[2] = (((GeoJoglView) this.view).getViewState().getLimits())[2];
    initialLimits[3] = (((GeoJoglView) this.view).getViewState().getLimits())[3];
    initialLimits[4] = (((GeoJoglView) this.view).getViewState().getLimits())[4];
    initialLimits[5] = (((GeoJoglView) this.view).getViewState().getLimits())[5];

    ((GeoJoglView) this.view).getViewState().setFirstLimits(initialLimits);

    ((GeoJoglView) this.view).getViewState().getPreviousLimits().add(initialLimits);

    ((GeoJoglView) this.view).getDrawingArea().setView((GeoJoglView) view);
    ((GeoJoglView) this.view).getDrawingArea().setLimits(((GeoJoglView) this.view).getViewState().getWidth(),
        ((GeoJoglView) this.view).getViewState().getHeight(), ((GeoJoglView) this.view).getViewState().getWidth() * 2);

    ((GeoJoglView) this.view).getDrawingArea().setWheelCommand(new ZoomWheelCommand(this));
    ((GeoJoglView) this.view).getDrawingArea().setWheelMousePressedCommand(new SetMoveWheelCommand(this));
    // ((GeoJOGLView) this.view).getDrawingAreaJogl().setGridOn(true);
    // ((GeoJOGLView) this.view).getDrawingAreaJogl().setSnapOn(true);
    ((GeoJoglView) this.view).getController().setVertices(this.view.getController().getModel().getVerticesList());

  }

  /**
   * Returns model.
   * @return model
   */
  public HalfEdgeDataStructure getModel() {
    HalfEdgeDataStructure dataStructure;
    dataStructure = ((Controller) ((IView) this.getView()).getController()).getModel();
    return dataStructure;
  }

  /**
   * Sets the Geometry Model to this Internal Interface.
   * 
   * @param dataStructure the half-edge data structure
   */
  public void setModel(HalfEdgeDataStructure dataStructure) {
    ((GeoJoglView) this.view).getController().setModel(dataStructure);
    ((GeoJoglView) this.view).getController().setVertices(dataStructure.getVerticesList());
    ((GeoJoglView) this.view).getController().init();
    ((GeoJoglView) this.view).getController().compose();
  }

  @Override
  public int getModule() {
    return InsaneConstants.MODULE_GEOMETRY;
  }

  public InsaneProperties getProperties() {
    return properties;
  }

  @Override
  public ArrayList<JMenu> getMenuList() {
    ArrayList<JMenu> menus = new ArrayList<JMenu>();
    menus.add(getMenuView());
    menus.add(getMenuSelect());
    menus.add(getMenuSettings());
    menus.add(getMenuDraw());
    menus.add(getMenuModify());

    ((DrawingArea) ((GeoJoglView) this.view).getDrawingArea()).removeAllCommands();
    this.setMenuFile();
    this.setStateButtons();

    return menus;
  }

  @Override
  public ArrayList<JToolBar> getNorthToolBarList() {
    ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();
    tbs.add(getToolBarFile());
    tbs.add(getToolBarSettings());
    tbs.add(getToolBarDraw());
    tbs.add(getToolBarBuildedUpStructures());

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
    tbs.add(getToolBarModify());
    tbs.add(getToolBarInquiry());
    tbs.add(getToolBarShowElement());
    return tbs;
  }

  /** Makes the File menu with its components. */
  private void setMenuFile() {

    InsaneInterface frame = (InsaneInterface) this.getOwner();

    // Menu file
    frame.getItemSave().setCommand(cmdSaveFile);
    frame.getItemSaveAs().setCommand(cmdSaveFileAs);
    frame.getItemClose().setCommand(cmdClose);
    frame.getItemExit().setCommand(cmdExit);

    // Menu File-Open
    frame.getItemOpen().setCommand(null);
    frame.getItemOpenGeometry().setCommand(cmdOpen);
    frame.getItemOpenMesh().setCommand(null);
  }

  @Override
  public void setAllLabels(Locale currentLoc) {
    this.currentLocale = currentLoc;
    ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.UiRichPrep", currentLocale);

    this.setTitle(bundle.getString("geometry") + ": " + this.getModelName());

    // ToolBar File
    fileToolBar.setName(bundle.getString("uiFileToolBar"));
    btnNewMdl.setToolTipText(bundle.getString("uiItemNew"));
    btnOpen.setToolTipText(bundle.getString("uiOpen"));
    btnSave.setToolTipText(bundle.getString("uiSave"));
    btnSaveAs.setToolTipText(bundle.getString("uiSave As"));

    // Menu and Toolbar Modify
    menuModify.setText(bundle.getString("uiMnuModify"));
    modifyToolBar.setName(bundle.getString("uiModifyToolBar"));

    itemOffset.setText(bundle.getString("uiParallel"));
    btnParalela.setToolTipText(bundle.getString("uiParallel"));

    itemCopyObj.setText(bundle.getString("uiCopyObj"));
    btnCopyObj.setToolTipText(bundle.getString("uiCopyObj"));

    itemMoveObj.setText(bundle.getString("uiMoveObj"));
    btnMoveObj.setToolTipText(bundle.getString("uiMoveObj"));

    itemMoveEdge.setText(bundle.getString("uiMove"));
    btnMoveE.setToolTipText(bundle.getString("uiMove"));

    itemMoveVertex.setText(bundle.getString("uiMoveNodes"));
    btnMoveV.setToolTipText(bundle.getString("uiMoveNodes"));

    itemStretch.setText(bundle.getString("uiStretch"));
    btnStretch.setToolTipText(bundle.getString("uiStretch"));

    itemJoinFrames.setText(bundle.getString("uiJoin"));
    itemDivide.setText(bundle.getString("uiDivide"));

    itemMirror.setText(bundle.getString("uiReflexion"));
    btnMirror.setToolTipText(bundle.getString("uiReflexion"));

    itemRotate.setText(bundle.getString("uiRotation"));
    btnRotate.setToolTipText(bundle.getString("uiRotation"));

    itemScale.setText(bundle.getString("uiScale"));
    btnScale.setToolTipText(bundle.getString("uiScale"));

    itemDivide.setText(bundle.getString("uiDivide"));
    btnDivide.setToolTipText(bundle.getString("uiDivide"));

    // Menu Break
    menuBreak.setText(bundle.getString("uiMnuBreak"));
    itemBreakRelative.setText(bundle.getString("uiBreakRelative"));
    btnBreakRelative.setToolTipText(bundle.getString("uiBreak"));
    itemBreakAtLineInters.setText(bundle.getString("uiBreakAtLineInters"));

    // Menu Inquiry
    menuInquiry.setText(bundle.getString("uiMnuInquiry"));
    inquiryToolBar.setName(bundle.getString("uiInquiryToolBar"));

    itemObjectInfo.setText(bundle.getString("uiSelectElement"));
    btnObjectInfo.setToolTipText(bundle.getString("uiSelectElement"));

    itemDist.setText(bundle.getString("uiDistance"));
    btnDistance.setToolTipText(bundle.getString("uiDistance"));

    itemListElements.setText(bundle.getString("uiPlanarSubdivision"));

    // Menu Window
    menuWindow.setText(bundle.getString("uiMnuWindow"));
    itemCascade.setText(bundle.getString("uiCascade"));
    itemTile.setText(bundle.getString("uiTile"));
    itemHelp.setText("Teste Help");

    // Menu Settings
    menuSettings.setText(bundle.getString("uiMnuSettings"));
    settingsToolBar.setName(bundle.getString("uiSettingsToolBar"));

    itemShowAxis.setText(bundle.getString("uiShowAxis"));
    btnAxis.setToolTipText(bundle.getString("uiShowAxis"));

    itemToolBars.setText(bundle.getString("uiToolBars"));
    itemGrid.setText(bundle.getString("uiGridSpacing"));
    itemLimits.setText(bundle.getString("uiDrawingArea"));

    itemVEF.setText(bundle.getString("uiFVEF"));
    btnVEF.setToolTipText(bundle.getString("uiFVEF"));

    itemColors.setText(bundle.getString("uiColors"));
    btnColors.setToolTipText(bundle.getString("uiColors"));

    itemLockZ.setText("Lock Z");
    btnLockZ.setToolTipText("Lock Z");

    // Menu Draw
    menuDraw.setText(bundle.getString("uiMnuDraw"));
    drawToolBar.setName(bundle.getString("uiDrawToolBar"));

    buildUpStructures.setName(bundle.getString("uiBuildUpStructures"));

    itemDrawVertex.setText(bundle.getString("uiVertex"));
    btnVertex.setToolTipText(bundle.getString("uiVertex"));

    itemDrawEdge.setText(bundle.getString("uiEdge"));
    btnEdge.setToolTipText(bundle.getString("uiEdge"));

    itemMultiline.setText(bundle.getString("uiPolyline"));
    btnMultiline.setToolTipText(bundle.getString("uiPolyline"));

    itemRectangle.setText(bundle.getString("uiRectangle"));
    btnRectangle.setToolTipText(bundle.getString("uiRectangle"));

    itemQuad.setText(bundle.getString("uiQuadraticCurve"));
    btnQuadCurve.setToolTipText(bundle.getString("uiQuadraticCurve"));

    itemCubic.setText(bundle.getString("uiCubicCurve"));
    btnCubicCurve.setToolTipText(bundle.getString("uiCubicCurve"));

    itemDrawCircle.setText(bundle.getString("uiCircle"));
    btnCircle.setToolTipText(bundle.getString("uiCircle"));

    itemDrawArc.setText(bundle.getString("uiArc"));
    btnArc.setToolTipText(bundle.getString("uiArc"));

    // Menu Edit
    menuEdit.setText(bundle.getString("uiMnuEdit"));
    itemUndo.setText(bundle.getString("uiUndo"));
    itemRedo.setText(bundle.getString("uiRedo"));
    itemCut.setText(bundle.getString("uiCut"));
    itemCopy.setText(bundle.getString("uiCopy"));
    itemPaste.setText(bundle.getString("uiPaste"));

    itemDelete.setText(bundle.getString("uiErase"));
    btnDelete.setToolTipText(bundle.getString("uiErase"));

    itemCancel.setText(bundle.getString("uiCancel"));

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
    itemSelAllEdges.setText(bundle.getString("uiSelectAllEdges"));
    itemSelAllVertex.setText(bundle.getString("uiSelectAllVertex"));
    itemSelectAll.setText(bundle.getString("uiSelectAll"));
    itemDeSelectAll.setText(bundle.getString("uiUnselectAll"));

    selectToolBar.setName(bundle.getString("uiSelectToolBar"));
    btnSelect.setToolTipText(bundle.getString("uiMnuSelect"));
    btnSelectVertex.setToolTipText(bundle.getString("cmdSelect_msg20"));
    btnSelectEdge.setToolTipText(bundle.getString("cmdSelect_msg21"));
    btnSelectFace.setToolTipText(bundle.getString("cmdSelect_msg22"));
    btnSelectClear.setToolTipText(bundle.getString("uiUnselectAll"));

    // Menu View and, Toolbar View and Toolbar Zoom
    menuView.setText(bundle.getString("uiMnuView"));
    viewToolBar.setName(bundle.getString("uiViewToolBar"));
    zoomToolBar.setName(bundle.getString("uiZoomToolBar"));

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

    itemViewScale.setText(bundle.getString("uiViewScale"));
    btnScale.setToolTipText(bundle.getString("uiViewScale"));

    itemSpin.setText(bundle.getString("uiViewSpin"));
    btnSpin.setToolTipText(bundle.getString("uiViewSpin"));

    itemRotation.setText(bundle.getString("uiViewRotation"));
    btnRotation.setToolTipText(bundle.getString("uiViewRotation"));

    itemAddView.setText(bundle.getString("uiAddView"));
    btnAddView.setToolTipText(bundle.getString("uiAddView"));

    itemViews.setText(bundle.getString("uiModelsAndViews"));
    btnMdlViews.setToolTipText(bundle.getString("uiModelsAndViews"));

    itemXYPlan.setText(bundle.getString("uiProjectionXY"));
    btnXY.setToolTipText(bundle.getString("uiProjectionXY"));

    itemXZPlan.setText(bundle.getString("uiProjectionXZ"));
    btnXZ.setToolTipText(bundle.getString("uiProjectionXZ"));

    itemYZPlan.setText(bundle.getString("uiProjectionYZ"));
    btnYZ.setToolTipText(bundle.getString("uiProjectionYZ"));

    itemPerspectSE.setText(bundle.getString("uiIsometricSEView"));
    itemPerspectSW.setText(bundle.getString("uiIsometricSWView"));
    btnIsoSE.setToolTipText(bundle.getString("uiIsometricSEView"));
    btnIsoSW.setToolTipText(bundle.getString("uiIsometricSWView"));

    itemRotationX.setText(bundle.getString("uiRotateinXaxis"));
    btnRotationX.setToolTipText(bundle.getString("uiRotateinXaxis"));

    itemRotationY.setText(bundle.getString("uiRotateinYaxis"));
    btnRotationY.setToolTipText(bundle.getString("uiRotateinYaxis"));

    itemRotationZ.setText(bundle.getString("uiRotateinZaxis"));
    btnRotationZ.setToolTipText(bundle.getString("uiRotateinZaxis"));

    dcfAngIncr.setToolTipText(bundle.getString("uiAngIncr"));

    itemShowSelected.setText(bundle.getString("uiShowSelected"));
    btnShowSelected.setToolTipText(bundle.getString("uiShowSelected"));

    itemHideSelected.setText(bundle.getString("uiHideSelected"));
    btnHideSelected.setToolTipText(bundle.getString("uiHideSelected"));

    itemShowAll.setText(bundle.getString("uiShowAll"));
    btnShowAll.setToolTipText(bundle.getString("uiShowAll"));

    // Work Plane ToolBar
    workPlaneToolBar.setName(bundle.getString("uiWorkPlaneToolBar"));

    // Builded-Up Structures ToolBar
    itemDrawBeam.setText(bundle.getString("uiBeam"));
    btnBeam.setToolTipText(bundle.getString("uiBeam"));

    itemDrawPFrame.setText(bundle.getString("uiPFrame"));
    btnPlaneFrame.setToolTipText(bundle.getString("uiPFrame"));

    itemDrawSpaceFrame.setText(bundle.getString("uiSFrame"));
    btnSpaceFrame.setToolTipText(bundle.getString("uiSFrame"));

    itemDrawPrattTruss.setText(bundle.getString("uiPTruss"));
    btnPrattTruss.setToolTipText(bundle.getString("uiPTruss"));

    itemDrawRPrattTruss.setText(bundle.getString("uiRPTruss"));
    btnRPrattTruss.setToolTipText(bundle.getString("uiRPTruss"));

    itemDrawHoweTruss.setText(bundle.getString("uiHTruss"));
    btnHoweTruss.setToolTipText(bundle.getString("uiHTruss"));

    itemDrawRHoweTruss.setText(bundle.getString("uiRHTruss"));
    btnRHoweTruss.setToolTipText(bundle.getString("uiRHTruss"));

    itemDrawGrid.setText(bundle.getString("uiGrid"));
    btnGrid.setToolTipText(bundle.getString("uiGrid"));

    itemDrawFSphericalDome.setText(bundle.getString("uiFSphericalD"));
    btnFSphericalDome.setToolTipText(bundle.getString("uiFSphericalD"));

    itemDrawFCyShell.setText(bundle.getString("uiFCylindricalShell"));
    btnFCylindricalShell.setToolTipText(bundle.getString("uiFCylindricalShell"));

  }

  // ****************************************************************************
  // Menus
  // ****************************************************************************

  /**
   * Makes the Models menu with its components.
   * 
   * @return menuInquiry
   */
  private JMenu getMenuInquiry() {
    menuInquiry.removeAll();
    menuInquiry.setMnemonic(KeyEvent.VK_T);

    menuInquiry.add(itemDist);
    itemDist.removeListeners();
    itemDist.setCommand(cmdDistance);
    itemDist.addActionListener(this);
    itemDist.setMnemonic(KeyEvent.VK_D);

    menuInquiry.add(itemObjectInfo);
    itemObjectInfo.removeListeners();
    itemObjectInfo.setCommand(cmdObjectsInfo);
    itemObjectInfo.addActionListener(this);
    itemObjectInfo.setMnemonic(KeyEvent.VK_I);

    menuInquiry.add(itemListElements);
    itemListElements.removeListeners();
    itemListElements.setCommand(cmdListElements);
    itemListElements.addActionListener(this);
    itemListElements.setMnemonic(KeyEvent.VK_L);

    return menuInquiry;
  }

  /**
   * Makes the Break menu with its components.
   * 
   * @return menuBreak
   */
  private JMenu getMenuBreak() {
    menuBreak.removeAll();
    menuBreak.setMnemonic(KeyEvent.VK_T);

    menuBreak.add(itemBreakRelative);
    itemBreakRelative.removeListeners();
    itemBreakRelative.setCommand(cmdBreakRelative);
    itemBreakRelative.addActionListener(this);

    menuBreak.add(itemBreakAtLineInters);
    itemBreakAtLineInters.removeListeners();
    itemBreakAtLineInters.setCommand(cmdBreakAtLineInters);
    itemBreakAtLineInters.addActionListener(this);

    return menuBreak;
  }

  /**
   * Makes the Models menu with its components.
   * 
   * @return menuModify
   */
  private JMenu getMenuModify() {

    menuModify.removeAll();
    menuModify.setMnemonic(KeyEvent.VK_V);

    menuModify.add(itemDelete);
    itemDelete.removeListeners();
    itemDelete.setCommand(cmdDelete);
    itemDelete.addActionListener(this);
    itemDelete.setAccelerator(KeyStroke.getKeyStroke("DELETE"));

    menuModify.addSeparator();

    menuModify.add(itemCopyObj);
    itemCopyObj.removeListeners();
    itemCopyObj.setCommand(cmdCopyObj);
    itemCopyObj.addActionListener(this);

    menuModify.add(itemOffset);
    itemOffset.removeListeners();
    itemOffset.setCommand(cmdOffset);
    itemOffset.addActionListener(this);

    menuModify.addSeparator();

    menuModify.add(itemMoveObj);
    itemMoveObj.removeListeners();
    itemMoveObj.setCommand(cmdMoveObj);
    itemMoveObj.addActionListener(this);

    menuModify.addSeparator();

    menuModify.add(getMenuBreak());

    menuModify.addSeparator();

    menuModify.add(itemDivide);
    itemDivide.removeListeners();
    itemDivide.setCommand(cmdDivideFrames);
    itemDivide.addActionListener(this);

    menuModify.add(itemJoinFrames);
    itemJoinFrames.removeListeners();
    itemJoinFrames.setCommand(cmdJoinFrames);
    itemJoinFrames.addActionListener(this);

    menuModify.addSeparator();

    menuModify.add(itemScale);
    itemScale.removeListeners();
    itemScale.setCommand(cmdScale);
    itemScale.addActionListener(this);

    menuModify.add(itemMirror);
    itemMirror.removeListeners();
    itemMirror.setCommand(cmdMirror);
    itemMirror.addActionListener(this);

    menuModify.add(itemRotate);
    itemRotate.removeListeners();
    itemRotate.setCommand(cmdRotate);
    itemRotate.addActionListener(this);

    menuModify.addSeparator();

    menuModify.add(getMenuInquiry());

    return menuModify;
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
    itemShowAxis.setEnabled(true);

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
    itemXYPlan.setCommand(cmdSetPlanXy);
    itemXYPlan.addActionListener(this);

    menuView.add(itemXZPlan);
    itemXZPlan.removeListeners();
    itemXZPlan.setCommand(cmdSetPlanXz);
    itemXZPlan.addActionListener(this);

    menuView.add(itemYZPlan);
    itemYZPlan.removeListeners();
    itemYZPlan.setCommand(cmdSetPlanYz);
    itemYZPlan.addActionListener(this);

    menuView.add(itemPerspectSE);
    itemPerspectSE.removeListeners();
    itemPerspectSE.setCommand(cmdPerspectiveSe);
    itemPerspectSE.addActionListener(this);

    menuView.add(itemPerspectSW);
    itemPerspectSW.removeListeners();
    itemPerspectSW.setCommand(cmdPerspectiveSw);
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

    menuView.add(itemRotation);
    itemRotation.removeListeners();
    itemRotation.setCommand(setRotationMouseCmd);
    itemRotation.addActionListener(this);

    return menuView;
  }

  /**
   * Makes the Draw menu with its components.
   * 
   * @return menuDraw
   */
  private JMenu getMenuDraw() {
    menuDraw.removeAll();
    menuDraw.setMnemonic(KeyEvent.VK_D);

    menuDraw.add(itemDrawVertex);
    itemDrawVertex.removeListeners();
    itemDrawVertex.setCommand(cmdDrawVertex);
    itemDrawVertex.addActionListener(this);
    itemDrawVertex.setAccelerator(KeyStroke.getKeyStroke("V"));

    menuDraw.add(itemDrawEdge);
    itemDrawEdge.removeListeners();
    itemDrawEdge.setCommand(cmdDrawEdge);
    itemDrawEdge.addActionListener(this);
    itemDrawEdge.setAccelerator(KeyStroke.getKeyStroke("E"));

    menuDraw.add(itemMultiline);
    itemMultiline.removeListeners();
    itemMultiline.setCommand(cmdDrawMultiline);
    itemMultiline.addActionListener(this);
    itemMultiline.setAccelerator(KeyStroke.getKeyStroke("M"));

    menuDraw.addSeparator();

    menuDraw.add(itemDrawArc);
    itemDrawArc.removeListeners();
    itemDrawArc.setCommand(cmdDrawArc);
    itemDrawArc.addActionListener(this);
    itemDrawArc.setAccelerator(KeyStroke.getKeyStroke("A"));

    menuDraw.add(itemQuad);
    itemQuad.removeListeners();
    itemQuad.setCommand(cmdDrawQuadCurve);
    itemQuad.addActionListener(this);
    itemQuad.setAccelerator(KeyStroke.getKeyStroke("Q"));

    menuDraw.add(itemCubic);
    itemCubic.removeListeners();
    itemCubic.setCommand(cmdDrawCubicCurve);
    itemCubic.addActionListener(this);
    itemCubic.setAccelerator(KeyStroke.getKeyStroke("B"));

    menuDraw.add(itemDrawCircle);
    itemDrawCircle.removeListeners();
    itemDrawCircle.setCommand(cmdDrawCircle);
    itemDrawCircle.addActionListener(this);
    itemDrawCircle.setAccelerator(KeyStroke.getKeyStroke("C"));

    menuDraw.add(itemRectangle);
    itemRectangle.removeListeners();
    itemRectangle.setCommand(cmdDrawRectangle);
    itemRectangle.addActionListener(this);
    itemRectangle.setAccelerator(KeyStroke.getKeyStroke("T"));

    menuDraw.addSeparator();

    menuDraw.add(itemDrawBeam);
    itemDrawBeam.removeListeners();
    itemDrawBeam.setCommand(cmdDrawBeam);
    itemDrawBeam.addActionListener(this);

    menuDraw.add(itemDrawPFrame);
    itemDrawPFrame.removeListeners();
    itemDrawPFrame.setCommand(cmdDrawSpaceFrame);
    itemDrawPFrame.addActionListener(this);

    menuDraw.add(itemDrawSpaceFrame);
    itemDrawSpaceFrame.removeListeners();
    itemDrawSpaceFrame.setCommand(cmdDrawSpaceFrame);
    itemDrawSpaceFrame.addActionListener(this);

    menuDraw.add(itemDrawPrattTruss);
    itemDrawPrattTruss.removeListeners();
    itemDrawPrattTruss.setCommand(cmdDrawPrattTruss);
    itemDrawPrattTruss.addActionListener(this);

    menuDraw.add(itemDrawRPrattTruss);
    itemDrawRPrattTruss.removeListeners();
    itemDrawRPrattTruss.setCommand(cmdDrawRPrattTruss);
    itemDrawRPrattTruss.addActionListener(this);

    menuDraw.add(itemDrawHoweTruss);
    itemDrawHoweTruss.removeListeners();
    itemDrawHoweTruss.setCommand(cmdDrawHoweTruss);
    itemDrawHoweTruss.addActionListener(this);

    menuDraw.add(itemDrawRHoweTruss);
    itemDrawRHoweTruss.removeListeners();
    itemDrawRHoweTruss.setCommand(cmdDrawRHoweTruss);
    itemDrawRHoweTruss.addActionListener(this);

    menuDraw.add(itemDrawGrid);
    itemDrawGrid.removeListeners();
    itemDrawGrid.setCommand(cmdDrawGrid);
    itemDrawGrid.addActionListener(this);

    menuDraw.add(itemDrawFSphericalDome);
    itemDrawFSphericalDome.removeListeners();
    itemDrawFSphericalDome.setCommand(cmdDrawFSphericalDome);
    itemDrawFSphericalDome.addActionListener(this);

    menuDraw.add(itemDrawFCyShell);
    itemDrawFCyShell.removeListeners();
    itemDrawFCyShell.setCommand(cmdDrawFCyShell);
    itemDrawFCyShell.addActionListener(this);

    return menuDraw;
  }

  /**
   * Makes the Select menu.
   * 
   * @return menuSelect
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

    fileToolBar.add(btnNewMdl);
    setDimensionButtons(btnNewMdl);
    btnNewMdl.removeListeners();
    btnNewMdl.setCommand(((InsaneInterface) this.getOwner()).getItemNew().getCommand());
    btnNewMdl.addActionListener(this);
    btnNewMdl.setEnabled(true);

    fileToolBar.add(btnOpen);
    setDimensionButtons(btnOpen);
    btnOpen.removeListeners();
    btnOpen.setCommand(cmdOpen);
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

    return fileToolBar;
  }

  /**
   * Makes the ToolBar Zoom with its components.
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
    btnAxis.setEnabled(true);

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

    settingsToolBar.add(btnLockZ);
    setDimensionButtons(btnLockZ);
    btnLockZ.removeListeners();
    btnLockZ.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (zLockField.isEnabled()) {
          ((ViewState) ((IView) view).getViewState()).setZLocked(false);
          zLockField.setEnabled(false);
        } else {
          ((ViewState) ((IView) view).getViewState()).setZLocked(true);
          zLockField.setEnabled(true);
          try {
            ((ViewState) ((IView) view).getViewState()).setZ(zLockField.getValue());
          } catch (Exception exc) {
            ((ViewState) ((IView) view).getViewState()).setZ(0);
          }
        }
      }
    });

    settingsToolBar.add(zLockField);
    NumberFormat numberFormat = (DecimalFormat) NumberFormat.getNumberInstance(Locale.UK);
    numberFormat.setMaximumFractionDigits(3);
    Dimension dim = new Dimension(50, 30);
    zLockField.setFormat(numberFormat);
    zLockField.setColumns(4);
    zLockField.setValue(((ViewState) ((IView) this.view).getViewState()).getZ());
    zLockField.setSize(dim);
    zLockField.setPreferredSize(dim);
    zLockField.setMinimumSize(dim);
    zLockField.setMaximumSize(dim);
    zLockField.setHorizontalAlignment(JTextField.CENTER);
    zLockField.setFormat(numberFormat);
    if (((ViewState) ((IView) view).getViewState()).isZLocked()) {
      zLockField.setText(String.valueOf(((ViewState) ((IView) this.view).getViewState()).getZ()));
    } else {
      zLockField.setText("0");
    }
    zLockField.setFont(new Font("Arial", Font.PLAIN, 11));
    zLockField.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        try {
          ((ViewState) ((IView) view).getViewState()).setZ(Double.parseDouble(zLockField.getText()));
        } catch (NumberFormatException ex) {
          Toolkit.getDefaultToolkit().beep();
          zLockField.setText(String.valueOf(((ViewState) ((IView) view).getViewState()).getZ()));
        }
      }
    });
    zLockField.addFocusListener(new FocusListener() {

      public void focusGained(FocusEvent e) {
        zLockField.setSelectionStart(0);
        zLockField.setSelectionEnd(zLockField.getText().length());
      }

      public void focusLost(FocusEvent e) {
        // TODO Auto-generated method stub

      }

    });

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
   * Makes the ToolBar MouseMotion with its components.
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

    mouseToolBar.add(btnRotation);
    setDimensionButtons(btnRotation);
    btnRotation.removeListeners();
    btnRotation.setCommand(setRotationMouseCmd);
    btnRotation.addActionListener(this);

    return mouseToolBar;
  }

  /**
   * Makes the ToolBar GeoTransform with its components.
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
    btnXY.setCommand(cmdSetPlanXy);
    btnXY.addActionListener(this);

    viewToolBar.add(btnYZ);
    setDimensionButtons(btnYZ);
    btnYZ.removeListeners();
    btnYZ.setCommand(cmdSetPlanYz);
    btnYZ.addActionListener(this);

    viewToolBar.add(btnXZ);
    setDimensionButtons(btnXZ);
    btnXZ.removeListeners();
    btnXZ.setCommand(cmdSetPlanXz);
    btnXZ.addActionListener(this);

    viewToolBar.add(btnIsoSE);
    setDimensionButtons(btnIsoSE);
    btnIsoSE.removeListeners();
    btnIsoSE.setCommand(cmdPerspectiveSe);
    btnIsoSE.addActionListener(this);

    viewToolBar.add(btnIsoSW);
    setDimensionButtons(btnIsoSW);
    btnIsoSW.removeListeners();
    btnIsoSW.setCommand(cmdPerspectiveSw);
    btnIsoSW.addActionListener(this);

    NumberFormat numberFormat = (DecimalFormat) NumberFormat.getNumberInstance(Locale.UK);
    numberFormat.setMaximumFractionDigits(0);
    Dimension dim = new Dimension(30, 30);
    dcfAngIncr.setFormat(numberFormat);
    dcfAngIncr.setColumns(4);
    dcfAngIncr.setValue(((ViewState) ((IView) this.view).getViewState()).getAngleStep());
    dcfAngIncr.setSize(dim);
    dcfAngIncr.setPreferredSize(dim);
    dcfAngIncr.setMinimumSize(dim);
    dcfAngIncr.setMaximumSize(dim);
    dcfAngIncr.setAlignmentX(0.0F);
    dcfAngIncr.setAlignmentY(0.0F);
    dcfAngIncr.setHorizontalAlignment(JTextField.CENTER);
    // viewToolBar.add(dcfAngIncr);
    dcfAngIncr.removeListeners();
    dcfAngIncr.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        ((ViewState) ((IView) view).getViewState()).setAngleStep(dcfAngIncr.getValue());
      }
    });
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
   * Makes the ToolBar Draw with its components.
   * 
   * @return drawToolBar
   */
  private JToolBar getToolBarDraw() {
    drawToolBar.removeAll();
    drawToolBar.setFloatable(true);

    drawToolBar.add(btnVertex);
    setDimensionButtons(btnVertex);
    btnVertex.removeListeners();
    btnVertex.setCommand(cmdDrawVertex);
    btnVertex.addActionListener(this);

    drawToolBar.add(btnEdge);
    setDimensionButtons(btnEdge);
    btnEdge.removeListeners();
    btnEdge.setCommand(cmdDrawEdge);
    btnEdge.addActionListener(this);

    drawToolBar.add(btnMultiline);
    setDimensionButtons(btnMultiline);
    btnMultiline.removeListeners();
    btnMultiline.setCommand(cmdDrawMultiline);
    btnMultiline.addActionListener(this);

    drawToolBar.add(btnQuadCurve);
    setDimensionButtons(btnQuadCurve);
    btnQuadCurve.removeListeners();
    btnQuadCurve.setCommand(cmdDrawQuadCurve);
    btnQuadCurve.addActionListener(this);

    drawToolBar.add(btnCubicCurve);
    setDimensionButtons(btnCubicCurve);
    btnCubicCurve.removeListeners();
    btnCubicCurve.setCommand(cmdDrawCubicCurve);
    btnCubicCurve.addActionListener(this);

    drawToolBar.add(btnArc);
    setDimensionButtons(btnArc);
    btnArc.removeListeners();
    btnArc.setCommand(cmdDrawArc);
    btnArc.addActionListener(this);

    drawToolBar.add(btnCircle);
    setDimensionButtons(btnCircle);
    btnCircle.removeListeners();
    btnCircle.setCommand(cmdDrawCircle);
    btnCircle.addActionListener(this);

    drawToolBar.add(btnRectangle);
    setDimensionButtons(btnRectangle);
    btnRectangle.removeListeners();
    btnRectangle.setCommand(cmdDrawRectangle);
    btnRectangle.addActionListener(this);

    return drawToolBar;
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

    selectToolBar.add(btnSelectClear);
    setDimensionButtons(btnSelectClear);
    btnSelectClear.removeListeners();
    btnSelectClear.setCommand(cmdSelectClear);
    btnSelectClear.addActionListener(this);

    return selectToolBar;
  }

  /**
   * Makes the ToolBar Modify with its components.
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

    inquiryToolBar.add(btnObjectInfo);
    setDimensionButtons(btnObjectInfo);
    btnObjectInfo.removeListeners();
    btnObjectInfo.setCommand(cmdObjectsInfo);
    btnObjectInfo.addActionListener(this);

    return inquiryToolBar;
  }

  /**
   * Makes the Show/Hide Element ToolBar with its components.
   * 
   * @return showElemToolBar
   */
  private JToolBar getToolBarShowElement() {
    showElemToolBar.removeAll();
    showElemToolBar.setFloatable(true);

    showElemToolBar.add(btnShowSelected);
    setDimensionButtons(btnShowSelected);
    btnShowSelected.removeListeners();
    btnShowSelected.setCommand(cmdShowSelected);
    btnShowSelected.addActionListener(this);

    showElemToolBar.add(btnHideSelected);
    setDimensionButtons(btnHideSelected);
    btnHideSelected.removeListeners();
    btnHideSelected.setCommand(cmdHideSelected);
    btnHideSelected.addActionListener(this);

    showElemToolBar.add(btnShowAll);
    setDimensionButtons(btnShowAll);
    btnShowAll.removeListeners();
    btnShowAll.setCommand(cmdShowAll);
    btnShowAll.addActionListener(this);

    return showElemToolBar;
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

    modifyToolBar.add(btnDivide);
    setDimensionButtons(btnDivide);
    btnDivide.removeListeners();
    btnDivide.setCommand(cmdDivideFrames);
    btnDivide.addActionListener(this);

    modifyToolBar.add(btnBreakRelative);
    setDimensionButtons(btnBreakRelative);
    btnBreakRelative.removeListeners();
    btnBreakRelative.setCommand(this.cmdBreakRelative);
    btnBreakRelative.addActionListener(this);

    return modifyToolBar;
  }

  /**
   * Makes the ToolBar Builded-Up Structures with its components.
   * 
   * @return getToolBarBuildedUpStructures
   */
  private JToolBar getToolBarBuildedUpStructures() {
    buildUpStructures.removeAll();
    buildUpStructures.setFloatable(true);

    buildUpStructures.add(btnBeam);
    setDimensionButtons(btnBeam);
    btnBeam.removeListeners();
    btnBeam.setCommand(cmdDrawBeam);
    btnBeam.addActionListener(this);

    buildUpStructures.add(btnPlaneFrame);
    setDimensionButtons(btnPlaneFrame);
    btnPlaneFrame.removeListeners();
    btnPlaneFrame.setCommand(cmdDrawPlaneFrame);
    btnPlaneFrame.addActionListener(this);

    buildUpStructures.add(btnSpaceFrame);
    setDimensionButtons(btnSpaceFrame);
    btnSpaceFrame.removeListeners();
    btnSpaceFrame.setCommand(cmdDrawSpaceFrame);
    btnSpaceFrame.addActionListener(this);

    buildUpStructures.add(btnPrattTruss);
    setDimensionButtons(btnPrattTruss);
    btnPrattTruss.removeListeners();
    btnPrattTruss.setCommand(cmdDrawPrattTruss);
    btnPrattTruss.addActionListener(this);

    buildUpStructures.add(btnHoweTruss);
    setDimensionButtons(btnHoweTruss);
    btnHoweTruss.removeListeners();
    btnHoweTruss.setCommand(cmdDrawHoweTruss);
    btnHoweTruss.addActionListener(this);

    buildUpStructures.add(btnRPrattTruss);
    setDimensionButtons(btnRPrattTruss);
    btnRPrattTruss.removeListeners();
    btnRPrattTruss.setCommand(cmdDrawRPrattTruss);
    btnRPrattTruss.addActionListener(this);

    buildUpStructures.add(btnRHoweTruss);
    setDimensionButtons(btnRHoweTruss);
    btnRHoweTruss.removeListeners();
    btnRHoweTruss.setCommand(cmdDrawRHoweTruss);
    btnRHoweTruss.addActionListener(this);

    buildUpStructures.add(btnGrid);
    setDimensionButtons(btnGrid);
    btnGrid.removeListeners();
    btnGrid.setCommand(cmdDrawGrid);
    btnGrid.addActionListener(this);

    buildUpStructures.add(btnFSphericalDome);
    setDimensionButtons(btnFSphericalDome);
    btnFSphericalDome.removeListeners();
    btnFSphericalDome.setCommand(cmdDrawFSphericalDome);
    btnFSphericalDome.addActionListener(this);

    buildUpStructures.add(btnFCylindricalShell);
    setDimensionButtons(btnFCylindricalShell);
    btnFCylindricalShell.removeListeners();
    btnFCylindricalShell.setCommand(cmdDrawFCyShell);
    btnFCylindricalShell.addActionListener(this);

    return buildUpStructures;
  }

  @Override
  public void setInitialInterface() {
    ((GeoJoglView) view).getDrawingArea().recompose();
    drawArea.removeAll();
    drawArea.add(((GeoJoglView) view).getDrawingArea(), BorderLayout.CENTER);
    ((GeoJoglView) view).getDrawingArea().removeAllCommands();
    ((GeoJoglView) view).getDrawingArea().setCursor();
    ((GeoJoglView) view).getDrawingArea().setClickedCommand(new SelectCommand(this));
    drawArea.repaint();
    drawArea.updateUI();
    this.repaint();
  }

  /**
   * Adds a Command to the undoList.
   * 
   * @param cmd a the desired command
   **/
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
   * @param x The "X" coord
   * @param y The "Y" coord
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
   * Sets the number formatter.
   */
  private void setUpFormat() {
    numberFormat = NumberFormat.getNumberInstance(Locale.UK);
    numberFormat.setMaximumFractionDigits(0);
  }

  /** Method which executes the desired action to each command. */
  @Override
  public void actionPerformed(ActionEvent evt) {
    CommandHolder obj = (CommandHolder) evt.getSource();
    obj.getCommand().execute();
  }

  /** Sets the StateButtons of this Interface. */
  private void setStateButtons() {
    InsaneInterface frame = (InsaneInterface) this.getOwner();
    frame.getStatusBar().enableStateButtons();
    frame.getStatusBar().setStateButtons();

    frame.getStatusBar().getGridButton().setEnabled(true); 
    frame.getStatusBar().getGridButton().setSelected(false);

    frame.getStatusBar().getSnapButton().setEnabled(true); 
    frame.getStatusBar().getSnapButton().setSelected(false);

    frame.getStatusBar().getKeyboardButton().setEnabled(true);
    frame.getStatusBar().getKeyboardButton().setSelected(false);

    frame.getStatusBar().getMeshBtn().setEnabled(true);
    frame.getStatusBar().getMeshBtn().setSelected(false);
  }

  /**
   * Sets DimensionButtons.
   * @param btn CmdButton
   */
  private void setDimensionButtons(CmdButton btn) {
    Dimension dim = new Dimension(30, 30);
    btn.setSize(dim);
    btn.setPreferredSize(dim);
    btn.setMinimumSize(dim);
    btn.setMaximumSize(dim);
  }

  /**
   * This class adds an internal frame listener on this internal interface.
   * 
   * @author Penna, Samuel
   *
   */
  class IntFrameListner implements InternalFrameListener {

    /**
     * internalFrameOpened.
     * @param e the Internal Frame Event
     */
    public void internalFrameOpened(InternalFrameEvent e) {

    }

    /**
     * internalFrameClosing.
     * @param e the Internal Frame Event
     */
    public void internalFrameClosing(InternalFrameEvent e) {

    }

    /**
     * internalFrameClosed.
     * @param e the Internal Frame Event
     */
    public void internalFrameClosed(InternalFrameEvent e) {

    }

    /**
     * internalFrameIconified.
     * @param e the Internal Frame Event
     */
    public void internalFrameIconified(InternalFrameEvent e) {

    }

    /**
     * internalFrameDeiconified.
     * @param e the Internal Frame Event
     */
    public void internalFrameDeiconified(InternalFrameEvent e) {

    }

    /**
     * internalFrameActivated.
     * @param e the Internal Frame Event
     */
    public void internalFrameActivated(InternalFrameEvent e) {

    }

    /**
     * internalFrameDeactivated.
     * @param e the Internal Frame Event
     */
    public void internalFrameDeactivated(InternalFrameEvent e) {

    }

  } // end of this class

  /**
   * Returns view.
   * @return view
   */
  public IView getView() {
    return view;
  }

  /**
   * Sets the view GL.
   * @param viewGl the view GL
   */
  public void setViewGl(GeoJoglView viewGl) {
    this.view = viewGl;
  }

  /**
   * Sets StateUndoRedo.
   **/
  public void setStateUndoRedo() {
    // TODO Auto-generated method stub

  }

  /**
   * Returns the undoList.
   * @return the undoList
   */
  public ArrayList<Command> getUndoList() {
    return undoList;
  }

  /**
   * Sets the undoList.
   * @param undoList the undoList to set
   */
  public void setUndoList(ArrayList<Command> undoList) {
    this.undoList = undoList;
  }

  /**
   * Returns the btnSelect.
   * @return the btnSelect
   */
  public static CmdButton getBtnSelect() {
    return btnSelect;
  }

  /**
   * Returns the btnSelectEdge.
   * @return the btnSelectEdge
   */
  public static CmdButton getBtnSelectEdge() {
    return btnSelectEdge;
  }

  /**
   * Returns the btnSelectFace.
   * @return the btnSelectFace
   */
  public static CmdButton getBtnSelectFace() {
    return btnSelectFace;
  }

  /**
   * Returns the btnSelectVertex.
   * @return the btnSelectVertex
   */
  public static CmdButton getBtnSelectVertex() {
    return btnSelectVertex;

  }

  @Override
  public void internalFrameActivated(InternalFrameEvent e) {
    getOwner().getDesktop().setSelectedFrame(e.getInternalFrame());
    setInternalFrame();
  }

  /**
   * Set the internal frame buttons.
   */
  public void setInternalFrame() {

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

}