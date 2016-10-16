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
import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.InsaneProperties;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.CommandHolder;
import br.ufmg.dees.insane.commons.command.CopyObjectsCommand;
import br.ufmg.dees.insane.commons.command.DivideEdgesCommand;
import br.ufmg.dees.insane.commons.command.DrawArcCommand;
import br.ufmg.dees.insane.commons.command.DrawCubicCommand;
import br.ufmg.dees.insane.commons.command.DrawEdgeCommand;
import br.ufmg.dees.insane.commons.command.DrawFaceCirCommand;
import br.ufmg.dees.insane.commons.command.DrawFaceRecCommand;
import br.ufmg.dees.insane.commons.command.DrawMultilineCommand;
import br.ufmg.dees.insane.commons.command.DrawQuadCommand;
import br.ufmg.dees.insane.commons.command.DrawRegionCommand;
import br.ufmg.dees.insane.commons.command.DrawVertexCommand;
import br.ufmg.dees.insane.commons.command.DrawingAreaSettingsCommand;
import br.ufmg.dees.insane.commons.command.HideSelectionCommand;
import br.ufmg.dees.insane.commons.command.LastZoomCommand;
import br.ufmg.dees.insane.commons.command.LockZCommand;
import br.ufmg.dees.insane.commons.command.MakeCircularHoleCommand;
import br.ufmg.dees.insane.commons.command.MakePolygonalHoleCommand;
import br.ufmg.dees.insane.commons.command.MakeRectangularHoleCommand;
import br.ufmg.dees.insane.commons.command.MirrorObjectCommand;
import br.ufmg.dees.insane.commons.command.MoveEdgeCommand;
import br.ufmg.dees.insane.commons.command.MoveObjectsCommand;
import br.ufmg.dees.insane.commons.command.MoveVertexCommand;
import br.ufmg.dees.insane.commons.command.OffsetObjectCommand;
import br.ufmg.dees.insane.commons.command.RedrawCommand;
import br.ufmg.dees.insane.commons.command.RemoveObjectsCommand;
import br.ufmg.dees.insane.commons.command.RotateObjectCommand;
import br.ufmg.dees.insane.commons.command.ScaleObjectCommand;
import br.ufmg.dees.insane.commons.command.SelectAllCommand;
import br.ufmg.dees.insane.commons.command.SelectAllEdgesCommand;
import br.ufmg.dees.insane.commons.command.SelectAllFacesCommand;
import br.ufmg.dees.insane.commons.command.SelectAllVerticesCommand;
import br.ufmg.dees.insane.commons.command.SelectMouseCommand;
import br.ufmg.dees.insane.commons.command.SelectWindowCommand;
import br.ufmg.dees.insane.commons.command.SetMoveMouseCommand;
import br.ufmg.dees.insane.commons.command.SetRotationMouseCommand;
import br.ufmg.dees.insane.commons.command.SetSelectEdgeCommand;
import br.ufmg.dees.insane.commons.command.SetSelectFaceCommand;
import br.ufmg.dees.insane.commons.command.SetSelectVertexCommand;
import br.ufmg.dees.insane.commons.command.SettingsCommand;
import br.ufmg.dees.insane.commons.command.ShowAllCommand;
import br.ufmg.dees.insane.commons.command.ShowDefaultCommand;
import br.ufmg.dees.insane.commons.command.ShowEdgesCommand;
import br.ufmg.dees.insane.commons.command.ShowEdgesLabelCommand;
import br.ufmg.dees.insane.commons.command.ShowFacesCommand;
import br.ufmg.dees.insane.commons.command.ShowFacesLabelCommand;
import br.ufmg.dees.insane.commons.command.ShowSelectionCommand;
import br.ufmg.dees.insane.commons.command.ShowVerticesCommand;
import br.ufmg.dees.insane.commons.command.ShowVerticesCoordsCommand;
import br.ufmg.dees.insane.commons.command.ShowVerticesLabelCommand;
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
import br.ufmg.dees.insane.ui.rich.crosssection.controller.CrossSectionController;
import br.ufmg.dees.insane.ui.rich.crosssection.model.CrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crosssection.model.GenericPolygonCrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crosssection.view.CrossSectionView;
import br.ufmg.dees.insane.ui.rich.crosssection.view.command.ChooseFacesMaterialCommand;
import br.ufmg.dees.insane.ui.rich.crosssection.view.command.ClearSelectionCommand;
import br.ufmg.dees.insane.ui.rich.crosssection.view.command.CreateMaterialCommand;
import br.ufmg.dees.insane.ui.rich.crosssection.view.command.CrossSectionPropertiesCommand;
import br.ufmg.dees.insane.ui.rich.crosssection.view.command.DiscretizeCrossSectionCommand;
import br.ufmg.dees.insane.ui.rich.crosssection.view.command.DrawCBeamCommand;
import br.ufmg.dees.insane.ui.rich.crosssection.view.command.DrawLBeamCommand;
import br.ufmg.dees.insane.ui.rich.crosssection.view.command.DrawPolygonCommand;
import br.ufmg.dees.insane.ui.rich.crosssection.view.command.DrawRectangleCommand;
import br.ufmg.dees.insane.ui.rich.crosssection.view.command.DrawTBeamCommand;
import br.ufmg.dees.insane.ui.rich.crosssection.view.command.DrawUniversalBeamCommand;
import br.ufmg.dees.insane.ui.rich.crosssection.view.command.ExportPrescribedDegenerationCommand;
import br.ufmg.dees.insane.ui.rich.crosssection.view.command.IsCrossSectionValidCommand;
import br.ufmg.dees.insane.ui.rich.crosssection.view.command.OpenCommand;
import br.ufmg.dees.insane.ui.rich.crosssection.view.command.SaveFileAsCommand;
import br.ufmg.dees.insane.ui.rich.crosssection.view.command.SaveFileCommand;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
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
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;
import javax.swing.event.InternalFrameEvent;
import javax.swing.event.InternalFrameListener;

/**
 * The Internal Interface CrossSection.
 * 
 * @author Penna, Samuel & Cordeiro, Debora
 * @since 29/05/2007
 */
public class InternalInterfaceCrossSection extends InsaneInternalInterface
    implements InternalFrameListener {

  private static final long serialVersionUID = 1L;
  private CrossSectionGeometricModel model =    new GenericPolygonCrossSectionGeometricModel();
  private Locale currentLocale;
  private ResourceBundle bundle;
  private IView view = new CrossSectionView(this);
  private InsaneProperties properties = new InsaneProperties();
  private NumberFormat numberFormat;
  private JPanel drawArea = new JPanel();

  // menus
  // Menu View
  private static JMenu menuView = new JMenu("View");

  private static CmdMenu itemDisplay = new CmdMenu("Display");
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

  private static CmdCheckBoxMenu itemViewGlobalAxis = new CmdCheckBoxMenu("View Global Axis");
  private final CmdCheckBoxMenu itemViewLocalAxis = new CmdCheckBoxMenu("View Local Axis");

  // menu show/hide
  private static JMenu menuShowHide = new JMenu("Show/Hide");

  private static CmdCheckBoxMenu showVerticesM = new CmdCheckBoxMenu();
  private static CmdCheckBoxMenu showEdgesM = new CmdCheckBoxMenu();
  private static CmdCheckBoxMenu showFacesM = new CmdCheckBoxMenu();
  private static CmdCheckBoxMenu showVerticesCoordsM = new CmdCheckBoxMenu();
  private static CmdCheckBoxMenu showVerticesLabelM = new CmdCheckBoxMenu();
  private static CmdCheckBoxMenu showEdgesLabelM = new CmdCheckBoxMenu();
  private static CmdCheckBoxMenu showFacesLabelM = new CmdCheckBoxMenu();
  private static CmdCheckBoxMenu showAllM = new CmdCheckBoxMenu();
  private static CmdCheckBoxMenu showDefaultM = new CmdCheckBoxMenu();
  private static CmdCheckBoxMenu showSelectionM = new CmdCheckBoxMenu();
  private static CmdCheckBoxMenu hideSelectionM = new CmdCheckBoxMenu();

  // Menu Draw
  private static JMenu menuDraw = new JMenu("Draw");

  private static CmdMenu drawRectangleM = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Rectangle.gif")));
  private static CmdMenu drawPolygonM = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Rectangle.gif")));
  private static CmdMenu drawUniversalBeamM = new CmdMenu(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CrossSection16.gif")));
  private static CmdMenu drawTBeamM = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CrossSectionT.gif")));
  private static CmdMenu drawLBeamM = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CrossSectionL.gif")));
  private static CmdMenu drawCBeamM = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CrossSectionC.gif")));

  private static CmdMenu drawRectangleMCommandM = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Face.gif")));
  private static CmdMenu drawCircleMCommandM = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CircleS16.gif")));

  private static CmdMenu btnVertexM = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Point16.gif")));
  private static CmdMenu btnEdgeM = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Line16.gif")));
  private static CmdMenu btnMultilineM = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Polyline16.gif")));
  private static CmdMenu btnQuadCurveM = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Quad16.gif")));
  private static CmdMenu btnCubicCurveM = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Cubic16.gif")));
  private static CmdMenu btnArcM = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ArcCSE.gif")));

  private static CmdMenu btnMakeCrossSectionM = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MakeFace.gif")));

  private static CmdMenu itemMakeHole = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Hole.gif")));
  private static CmdMenu itemMakeHoleRec = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/HoleCir.gif")));
  private static CmdMenu itemMakeHoleCir = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/HolePoly.gif")));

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
  private static CmdMenu itemJoinFrames = new CmdMenu();
  private static CmdMenu itemDivide = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Divide16.gif")));
  private static CmdMenu itemMirror = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Mirror.gif")));
  private static CmdMenu itemRotate = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Rotate16.gif")));
  private static CmdMenu itemScale = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Scale16.gif")));

  // Menu Selection
  private static JMenu menuSelect = new JMenu("Select");
  private static CmdMenu selectWindowButtonM = new CmdMenu(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionWindow.gif")));
  private static CmdMenu selectButtonM = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Selection.gif")));
  private static CmdMenu vertexSelectButtonM = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionV16.gif")));
  private static CmdMenu edgeSelectButtonM = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionE16.gif")));
  private static CmdMenu faceSelectButtonM = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionF16.gif")));
  private static CmdMenu allVerticesSelectButtonM = new CmdMenu(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionAllV16.gif")));
  private static CmdMenu allEdgesSelectButtonM = new CmdMenu(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionAllE16.gif")));
  private static CmdMenu allFacesSelectButtonM = new CmdMenu(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionAllF16.gif")));
  private static CmdMenu selectAllM = new CmdMenu();
  private static CmdMenu clearSelectionButtonM = new CmdMenu(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionClear16.gif")));
  private static CmdMenu btnDeleteM = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Delete16.gif")));

  private static JMenu menuSettings = new JMenu();
  // private static CmdMenu itemToolBars = new CmdMenu();
  private static CmdMenu itemShowAxis = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/AxisXYZ.gif")));
  private static CmdMenu itemGrid = new CmdMenu(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LimitsSettings.gif")));
  private static CmdMenu itemLimits = new CmdMenu();
  private static CmdMenu itemVEF = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SettingsVEF.gif")));
  // private static CmdMenu itemLockZ = new CmdMenu(new
  // ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LockZ.gif")));

  // Menu CrossSection
  private static JMenu menuCrossSection = new JMenu("CrossSection");
  private static CmdMenu verifyCSM = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SettingsVEF.gif")));
  private static CmdMenu crossSectionPropertiesM = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/About16.gif")));
  private static CmdMenu discretizeCrossSectionM = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Mesh16.gif")));
  private static CmdMenu chooseFacesMaterialM = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Triangulate.gif")));
  private static CmdMenu createMaterialM = new CmdMenu(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Material.gif")));

  // Select ToolBar
  private static JToolBar selectToolBar = new JToolBar();
  private static CmdButton selectWindowButton = new CmdButton(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionWindow.gif")));
  private static CmdButton selectButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Selection.gif")));
  private static CmdButton vertexSelectButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionV16.gif")));
  private static CmdButton edgeSelectButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionE16.gif")));
  private static CmdButton faceSelectButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionF16.gif")));
  private static CmdButton allVerticesSelectButton = new CmdButton(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionAllV16.gif")));
  private static CmdButton allEdgesSelectButton = new CmdButton(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionAllE16.gif")));
  private static CmdButton allFacesSelectButton = new CmdButton(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionAllF16.gif")));
  private static CmdButton clearSelectionButton = new CmdButton(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionClear16.gif")));
  private static CmdButton btnDelete = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Delete16.gif")));

  // ToolBar Show
  private static JToolBar showToolBar = new JToolBar();
  private static CmdButton showVerticesButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowNodesG.gif")));
  private static CmdButton showEdgesButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowEdge.gif")));
  private static CmdButton showFacesButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowElement.gif")));
  private static CmdButton showVerticesCoordsButton = new CmdButton(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowNodesCoordG.gif")));
  private static CmdButton showVerticesLabelButton = new CmdButton(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowNodesLabelG.gif")));
  private static CmdButton showEdgesLabelButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowEdgeLabel.gif")));
  private static CmdButton showFacesLabelButton = new CmdButton(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowElementLabel.gif")));
  private static CmdButton showAllButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowAll.gif")));
  private static CmdButton showDefaultButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowDefault.gif")));
  private static CmdButton showSelectionButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowSelection.gif")));
  private static CmdButton hideSelectionButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/HideSelection.gif")));

  // zoom Tool bar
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

  // mouse Tool Bar
  private static JToolBar mouseToolBar = new JToolBar();

  private static CmdButton moveButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PanOpenIcon.gif")));
  private static CmdButton scaleButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ScaleIcon.gif")));
  private static CmdButton spinButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SpinIcon.gif")));
  private static CmdButton rotationButton = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateIcon.gif")));

  // file tool Bar
  private static JToolBar fileToolBar = new JToolBar();

  private static CmdButton open = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Open16.gif")));
  private static CmdButton save = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Save16.gif")));
  private static CmdButton saveAs = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SaveAs16.gif")));

  // north tool bar
  private static JToolBar northtoolBar = new JToolBar();
  private static CmdButton crossSectionPropertiesCommand = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/About16.gif")));
  private static CmdButton discretizeCrossSectionCommand = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Mesh16.gif")));
  private static CmdButton createMaterialBtn = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Material.gif")));
  private static CmdButton chooseFacesMaterialCommand = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Triangulate.gif")));
  private static CmdButton verifyCSBtn = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SettingsVEF.gif")));
  private static CmdButton exportModelBtn = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Export16.gif")));
  // settings tool bar
  private static JToolBar settingsToolBar = new JToolBar();
  private static CmdButton changeColor = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Colors16.gif")));
  private static CmdButton setLimitsCommand = new CmdButton(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PerspectivePlate.gif")));
  private static CmdButton btnGeneralSettings = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SettingsVEF.gif")));
  private static CmdButton lockZ = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LockZ.gif")));
  // draw tool bar
  private static JToolBar drawToolBar = new JToolBar();

  private static CmdButton drawRectangleCommand = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Face.gif")));
  private static CmdButton drawPolygonCommand = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Face.gif")));
  private static CmdButton drawUniversalBeamCommand = new CmdButton(new ImageIcon(
      ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CrossSection16.gif")));
  private static CmdButton drawTBeamCommand = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CrossSectionT.gif")));
  private static CmdButton drawLBeamCommand = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CrossSectionL.gif")));
  private static CmdButton drawCBeamCommand = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CrossSectionC.gif")));

  // mouse draw tool bar
  private static JToolBar mouseDrawToolBar = new JToolBar();

  private static CmdButton drawRectangleMCommand = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Face.gif")));
  private static CmdButton drawCircleMCommand = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CircleS16.gif")));

  private static CmdButton btnVertex = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Point16.gif")));
  private static CmdButton btnEdge = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Line16.gif")));
  private static CmdButton btnMultiline = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Polyline16.gif")));
  private static CmdButton btnQuadCurve = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Quad16.gif")));
  private static CmdButton btnCubicCurve = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Cubic16.gif")));
  private static CmdButton btnArc = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ArcCSE.gif")));

  private static CmdButton btnMakeCrossSection = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MakeFace.gif")));

  private static CmdButton btnMakeRecHole = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Hole.gif")));
  private static CmdButton btnMakeCircularHole = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/HoleCir.gif")));
  private static CmdButton btnMakePolygonalHole = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/HolePoly.gif")));

  // ToolBar Modify
  private static JToolBar modifyToolBar = new JToolBar();
  private static CmdButton btnCopyObj = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CopyObj16.gif")));
  private static CmdButton btnMoveObj = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Move16.gif")));
  private static CmdButton btnMoveV = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MoveVertex.gif")));
  private static CmdButton btnMoveE = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MoveEdge.gif")));
  private static CmdButton btnMirror = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Mirror.gif")));
  private static CmdButton btnRotate = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Rotate16.gif")));
  private static CmdButton btnScale = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Scale16.gif")));
  private static CmdButton btnDivide = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Divide16.gif")));
  private static CmdButton btnParalela = new CmdButton(
      new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Offset.gif")));

  // Commands

  // Command file
  private final Command openCmd = new OpenCommand(this);
  private final Command saveFileCmd = new SaveFileCommand(this);
  private final Command saveFileAsCmd = new SaveFileAsCommand(this);
  // private final Command closeCmd = new CloseCommand(this);

  // Command draw
  private Command addCmdR = new DrawRectangleCommand(this);
  private Command addCmdP = new DrawPolygonCommand(this);
  private Command addCmdIbeam = new DrawUniversalBeamCommand(this);
  private Command addCmdTbeam = new DrawTBeamCommand(this);
  private Command addCmdLbeam = new DrawLBeamCommand(this);
  private Command addCmdCbeam = new DrawCBeamCommand(this);

  // Command Settings

  private Command lockZCmd = new LockZCommand(this);
  private Command cmdSettings = new SettingsCommand(this, true);
  private Command cmdDrawingAreaSettings = new DrawingAreaSettingsCommand(this);
  private Command cmdGridSettings; // = new GridSettingsCommand(this);
  private Command cmdAxisSettings; // = new AxisSettingsCommand(this);

  // Command CrossSection
  private Command addCmdProp = new CrossSectionPropertiesCommand(this);
  private Command addCmdD = new DiscretizeCrossSectionCommand(this);
  private Command addCmdCM = new ChooseFacesMaterialCommand(this);
  private Command createMaterialCmd = new CreateMaterialCommand(this);
  private Command verifyCSCmd = new IsCrossSectionValidCommand(this);
  private Command exportModelCmd = new ExportPrescribedDegenerationCommand(this);

  // Command Zoom
  private Command redrawCmd = new RedrawCommand(this);
  private Command zoomCmd = new ZoomCommand(this);
  private Command addCmdZI = new ZoomInCommand(this);
  private Command addCmdZO = new ZoomOutCommand(this);
  private Command zoomAllCdm = new ZoomAllCommand(this);
  private Command addCmdZE = new ZoomExtentsCommand(this);
  private Command zoonPreviousCmd = new LastZoomCommand(this);

  private final Command setRotationMouseCmd = new SetRotationMouseCommand(this);
  private final Command setMoveMouseCmd = new SetMoveMouseCommand(this);

  // Command Select
  private Command cmdSelectwindow = new SelectWindowCommand(this);
  private Command addCmdSel = new SelectMouseCommand(this);
  private Command addCmdVSel = new SetSelectVertexCommand(this);
  private Command addCmdESel = new SetSelectEdgeCommand(this);
  private Command addCmdFSel = new SetSelectFaceCommand(this);
  private Command addCmdClearSel = new ClearSelectionCommand(this);
  private Command cmdSelectAllFaces = new SelectAllFacesCommand(this);
  private Command cmdSelectAllEdges = new SelectAllEdgesCommand(this);
  private Command cmdSelectAllVertices = new SelectAllVerticesCommand(this);
  private Command cmdSelectAll = new SelectAllCommand(this);
  private Command cmdDelete = new RemoveObjectsCommand(this, true);

  // Command Show
  private Command cdmShowVertices = new ShowVerticesCommand(this);
  private Command cdmShowEdges = new ShowEdgesCommand(this);
  private Command cdmShowFaces = new ShowFacesCommand(this);
  private Command cdmShowAll = new ShowAllCommand(this);
  private Command cdmShowDefaut = new ShowDefaultCommand(this);
  private Command cmdShowSelection = new ShowSelectionCommand(this);
  private Command cmdHideSelection = new HideSelectionCommand(this);

  private Command cdmShowVerticesCoords = new ShowVerticesCoordsCommand(this);
  private Command cdmShowVerticesLabel = new ShowVerticesLabelCommand(this);
  private Command cdmShowEdgesLabel = new ShowEdgesLabelCommand(this);
  private Command cdmShowFacesLabel = new ShowFacesLabelCommand(this);

  // Command draw

  private Command addcmdDrawMultiline = new DrawMultilineCommand(this, true);
  private Command cmdDrawCircularFace = new DrawFaceCirCommand(this);
  private Command cmdDrawEdge = new DrawEdgeCommand(this);
  private Command cmdDrawRectangularFace = new DrawFaceRecCommand(this);
  private Command cmdDrawVertex = new DrawVertexCommand(this);
  private Command cmdDrawQuadCurve = new DrawQuadCommand(this, true);
  private Command cmdDrawCubicCurve = new DrawCubicCommand(this, true);
  private Command cmdDrawArc = new DrawArcCommand(this, true);

  private Command cmdDrawRegion = new DrawRegionCommand(this);

  private Command cmdMakeRecHole = new MakeRectangularHoleCommand(this);
  private Command cmdMakeHole = new MakePolygonalHoleCommand(this);
  private Command cmdMakeCircularHole = new MakeCircularHoleCommand(this);

  // Modify Commands
  private Command cmdCopyObj = new CopyObjectsCommand(this, true);
  private Command cmdMoveObj = new MoveObjectsCommand(this, true);
  private Command cmdMirror = new MirrorObjectCommand(this);
  private Command cmdRotate = new RotateObjectCommand(this);
  private Command cmdScale = new ScaleObjectCommand(this);

  private Command cmdOffset = new OffsetObjectCommand(this);
  private Command cmdMoveEdge = new MoveEdgeCommand(this);
  private Command cmdMoveVertex = new MoveVertexCommand(this);
  private Command cmdDivideFrames = new DivideEdgesCommand(this);

  /**
   * The constructor.
   */
  public InternalInterfaceCrossSection() {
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
    return "InternalInterfaceCrossSection";
  }

  /**
   * It's called by the constructor. <br>
   * Sets Panels, components and provides a window listener.
   * 
   * @throws Exception the exception
   */
  private void init() throws Exception {

    if (this.getCombinable() == null) {

      this.setCombinable(new FramedStaticLinearAnalysis());
    }

    setUpFormat();
    this.setFonts();
    this.setTitle("" + InsaneProperties.getVersion());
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

    ((CrossSectionController) ((IView) this.view).getController()).setCrossSection(model);
    ((CrossSectionController) ((IView) this.view).getController()).init();

    // Setting the initial limits to use at the zoom commands...
    ((IView) this.view).getViewState().setLimits(((IView) this.view).getViewState().getWidth(),
        ((IView) this.view).getViewState().getHeight(),
        ((IView) this.view).getViewState().getWidth() * 3.0);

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

  /** {@inheritDoc} */
  public int getModule() {
    return InsaneConstants.MODULE_CROSSSECTION;
  }

  /**
   * Returns the properties.
   * 
   * @return The properties.
   */
  public InsaneProperties getProperties() {
    return properties;
  }

  /** {@inheritDoc} */
  public ArrayList<JMenu> getMenuList() {
    ArrayList<JMenu> menus = new ArrayList<JMenu>();

    // menu draw
    menuDraw.removeAll();

    menuDraw.add(drawRectangleM);
    drawRectangleM.setCommand(addCmdR);
    drawRectangleM.removeListeners();
    drawRectangleM.addActionListener(this);

    menuDraw.add(drawPolygonM);
    drawPolygonM.setCommand(addCmdP);
    drawPolygonM.removeListeners();
    drawPolygonM.addActionListener(this);

    menuDraw.add(drawUniversalBeamM);
    drawUniversalBeamM.setCommand(addCmdIbeam);
    drawUniversalBeamM.removeListeners();
    drawUniversalBeamM.addActionListener(this);

    menuDraw.add(drawTBeamM);
    drawTBeamM.setCommand(addCmdTbeam);
    drawTBeamM.removeListeners();
    drawTBeamM.addActionListener(this);

    menuDraw.add(drawLBeamM);
    drawLBeamM.setCommand(addCmdLbeam);
    drawLBeamM.removeListeners();
    drawLBeamM.addActionListener(this);

    menuDraw.add(drawCBeamM);
    drawCBeamM.setCommand(addCmdCbeam);
    drawCBeamM.removeListeners();
    drawCBeamM.addActionListener(this);

    menuDraw.addSeparator();

    menuDraw.add(drawRectangleMCommandM);
    drawRectangleMCommandM.removeListeners();
    drawRectangleMCommandM.setCommand(cmdDrawRectangularFace);
    drawRectangleMCommandM.addActionListener(this);

    menuDraw.add(drawCircleMCommandM);
    drawCircleMCommandM.removeListeners();
    drawCircleMCommandM.setCommand(cmdDrawCircularFace);
    drawCircleMCommandM.addActionListener(this);

    menuDraw.addSeparator();

    menuDraw.add(btnVertexM);
    btnVertexM.removeListeners();
    btnVertexM.setCommand(cmdDrawVertex);
    btnVertexM.addActionListener(this);

    menuDraw.add(btnEdgeM);
    btnEdgeM.removeListeners();
    btnEdgeM.setCommand(cmdDrawEdge);
    btnEdgeM.addActionListener(this);

    menuDraw.add(btnMultilineM);
    btnMultilineM.removeListeners();
    btnMultilineM.setCommand(addcmdDrawMultiline);
    btnMultilineM.addActionListener(this);

    menuDraw.add(btnQuadCurveM);
    btnQuadCurveM.removeListeners();
    btnQuadCurveM.setCommand(cmdDrawQuadCurve);
    btnQuadCurveM.addActionListener(this);

    menuDraw.add(btnCubicCurveM);
    btnCubicCurveM.removeListeners();
    btnCubicCurveM.setCommand(cmdDrawCubicCurve);
    btnCubicCurveM.addActionListener(this);

    menuDraw.add(btnArcM);
    btnArcM.removeListeners();
    btnArcM.setCommand(cmdDrawArc);
    btnArcM.addActionListener(this);

    menuDraw.addSeparator();

    menuDraw.add(btnMakeCrossSectionM);
    btnMakeCrossSectionM.removeListeners();
    btnMakeCrossSectionM.setCommand(cmdDrawRegion);
    btnMakeCrossSectionM.addActionListener(this);
    btnMakeCrossSectionM.setAccelerator(KeyStroke.getKeyStroke("R"));

    menuDraw.add(itemMakeHoleRec);
    itemMakeHoleRec.removeListeners();
    itemMakeHoleRec.setCommand(cmdMakeRecHole);
    itemMakeHoleRec.addActionListener(this);

    menuDraw.add(itemMakeHoleCir);
    itemMakeHoleCir.removeListeners();
    itemMakeHoleCir.setCommand(cmdMakeCircularHole);
    itemMakeHoleCir.addActionListener(this);

    menuDraw.add(btnMakePolygonalHole);
    itemMakeHole.removeListeners();
    itemMakeHole.setCommand(cmdMakeHole);
    itemMakeHole.addActionListener(this);

    menuDraw.add(btnMakePolygonalHole);
    btnMakePolygonalHole.removeListeners();
    btnMakePolygonalHole.setCommand(cmdMakeHole);
    btnMakePolygonalHole.addActionListener(this);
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

    menuModify.add(itemMoveVertex);
    itemMoveVertex.removeListeners();
    itemMoveVertex.setCommand(cmdMoveVertex);
    itemMoveVertex.addActionListener(this);

    menuModify.add(itemMoveEdge);
    itemMoveEdge.removeListeners();
    itemMoveEdge.setCommand(cmdMoveEdge);
    itemMoveEdge.addActionListener(this);

    menuModify.addSeparator();

    menuModify.add(itemDivide);
    itemDivide.removeListeners();
    itemDivide.setCommand(cmdDivideFrames);
    itemDivide.addActionListener(this);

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

    // menu Selection

    menuSelect.removeAll();

    menuSelect.add(selectWindowButtonM);
    selectWindowButtonM.setCommand(cmdSelectwindow);
    selectWindowButtonM.removeListeners();
    selectWindowButtonM.setAccelerator(KeyStroke.getKeyStroke("F4"));
    selectWindowButtonM.addActionListener(this);

    menuSelect.add(selectButtonM);
    selectButtonM.setCommand(addCmdSel);
    selectButtonM.removeListeners();
    selectButtonM.addActionListener(this);

    menuSelect.add(vertexSelectButtonM);
    vertexSelectButtonM.setCommand(addCmdVSel);
    vertexSelectButtonM.removeListeners();
    vertexSelectButtonM.addActionListener(this);

    menuSelect.add(edgeSelectButtonM);
    edgeSelectButtonM.removeListeners();
    edgeSelectButtonM.setCommand(addCmdESel);
    edgeSelectButtonM.addActionListener(this);

    menuSelect.add(faceSelectButtonM);
    faceSelectButtonM.removeListeners();
    faceSelectButtonM.setCommand(addCmdFSel);
    faceSelectButtonM.addActionListener(this);

    menuSelect.add(allVerticesSelectButtonM);
    allVerticesSelectButtonM.setCommand(cmdSelectAllVertices);
    allVerticesSelectButtonM.removeListeners();
    allVerticesSelectButtonM.setAccelerator(KeyStroke.getKeyStroke("F5"));
    allVerticesSelectButtonM.addActionListener(this);

    menuSelect.add(allEdgesSelectButtonM);
    allEdgesSelectButtonM.removeListeners();
    allEdgesSelectButtonM.setCommand(cmdSelectAllEdges);
    allEdgesSelectButtonM.setAccelerator(KeyStroke.getKeyStroke("F6"));
    allEdgesSelectButtonM.addActionListener(this);

    menuSelect.add(allFacesSelectButtonM);
    allFacesSelectButtonM.removeListeners();
    allFacesSelectButtonM.setCommand(cmdSelectAllFaces);
    allFacesSelectButtonM.setAccelerator(KeyStroke.getKeyStroke("F7"));
    allFacesSelectButtonM.addActionListener(this);

    menuSelect.add(selectAllM);
    selectAllM.removeListeners();
    selectAllM.setCommand(cmdSelectAll);
    selectAllM.addActionListener(this);
    selectAllM.setAccelerator(KeyStroke.getKeyStroke("F8"));

    menuSelect.add(clearSelectionButtonM);
    clearSelectionButtonM.setCommand(addCmdClearSel);
    clearSelectionButtonM.removeListeners();
    clearSelectionButtonM.addActionListener(this);

    menuSelect.add(btnDeleteM);
    btnDeleteM.removeListeners();
    btnDeleteM.setCommand(cmdDelete);
    btnDeleteM.addActionListener(this);
    btnDeleteM.setAccelerator(KeyStroke.getKeyStroke("DELETE"));

    // menu Cross Section

    menuCrossSection.add(verifyCSM);
    verifyCSM.setCommand(verifyCSCmd);
    verifyCSM.removeListeners();
    verifyCSM.addActionListener(this);

    menuCrossSection.add(crossSectionPropertiesM);
    crossSectionPropertiesM.setCommand(addCmdProp);
    crossSectionPropertiesM.removeListeners();
    crossSectionPropertiesM.addActionListener(this);

    menuCrossSection.add(createMaterialM);
    createMaterialM.setCommand(createMaterialCmd);
    createMaterialM.removeListeners();
    createMaterialM.addActionListener(this);

    menuCrossSection.add(chooseFacesMaterialM);
    chooseFacesMaterialM.setCommand(addCmdCM);
    chooseFacesMaterialM.removeListeners();
    chooseFacesMaterialM.addActionListener(this);

    menuCrossSection.add(discretizeCrossSectionM);
    discretizeCrossSectionM.setCommand(addCmdD);
    discretizeCrossSectionM.removeListeners();
    discretizeCrossSectionM.addActionListener(this);

    // Setting menu View
    menuView.removeAll();
    menuView.setMnemonic(KeyEvent.VK_M);

    menuView.addSeparator();

    menuView.add(itemRedraw);
    itemRedraw.setCommand(redrawCmd);
    itemRedraw.removeListeners();
    itemRedraw.addActionListener(this);

    menuView.add(itemWindow);
    itemWindow.setCommand(zoomCmd);
    itemWindow.removeListeners();
    itemWindow.addActionListener(this);

    menuView.add(itemZoomIn);
    itemZoomIn.setCommand(addCmdZI);
    itemZoomIn.removeListeners();
    itemZoomIn.addActionListener(this);

    menuView.add(itemZoomOut);
    itemZoomOut.setCommand(addCmdZO);
    itemZoomOut.removeListeners();
    itemZoomOut.addActionListener(this);

    menuView.add(itemAll);
    itemAll.setCommand(zoomAllCdm);
    itemAll.removeListeners();
    itemAll.addActionListener(this);

    menuView.add(itemExtents);
    itemExtents.setCommand(addCmdZE);
    itemExtents.removeListeners();
    itemExtents.addActionListener(this);

    menuView.add(itemLastZoom);
    itemLastZoom.setCommand(zoonPreviousCmd);
    itemLastZoom.removeListeners();
    itemLastZoom.addActionListener(this);

    menuView.addSeparator();

    menuShowHide.removeAll();

    showVerticesM.setSelected(true);
    showEdgesM.setSelected(true);
    showFacesM.setSelected(true);
    showVerticesCoordsM.setSelected(false);
    showVerticesLabelM.setSelected(false);
    showEdgesLabelM.setSelected(false);
    showFacesLabelM.setSelected(false);
    showAllM.setSelected(false);
    showDefaultM.setSelected(true);
    showSelectionM.setSelected(false);
    hideSelectionM.setSelected(false);

    menuShowHide.add(showVerticesM);
    showVerticesM.setCommand(cdmShowVertices);
    showVerticesM.removeListeners();
    showVerticesM.addActionListener(this);

    menuShowHide.add(showEdgesM);
    showEdgesM.setCommand(cdmShowEdges);
    showEdgesM.removeListeners();
    showEdgesM.addActionListener(this);

    menuShowHide.add(showFacesM);
    showFacesM.setCommand(cdmShowFaces);
    showFacesM.removeListeners();
    showFacesM.addActionListener(this);

    menuShowHide.add(showVerticesCoordsM);
    showVerticesCoordsM.setCommand(cdmShowVerticesCoords);
    showVerticesCoordsM.removeListeners();
    showVerticesCoordsM.addActionListener(this);

    menuShowHide.add(showVerticesLabelM);
    showVerticesLabelM.setCommand(cdmShowVerticesLabel);
    showVerticesLabelM.removeListeners();
    showVerticesLabelM.addActionListener(this);

    menuShowHide.add(showEdgesLabelM);
    showEdgesLabelM.setCommand(cdmShowEdgesLabel);
    showEdgesLabelM.removeListeners();
    showEdgesLabelM.addActionListener(this);

    showToolBar.add(showFacesLabelM);
    showFacesLabelM.setCommand(cdmShowFacesLabel);
    showFacesLabelM.removeListeners();
    showFacesLabelM.addActionListener(this);

    menuShowHide.addSeparator();

    menuShowHide.add(showAllM);
    showAllM.setCommand(cdmShowAll);
    showAllM.removeListeners();
    showAllM.addActionListener(this);

    menuShowHide.add(showDefaultM);
    showDefaultM.setCommand(cdmShowDefaut);
    showDefaultM.removeListeners();
    showDefaultM.addActionListener(this);

    menuShowHide.addSeparator();

    menuShowHide.add(showSelectionM);
    showSelectionM.setCommand(cmdShowSelection);
    showSelectionM.removeListeners();
    showSelectionM.addActionListener(this);

    menuShowHide.add(hideSelectionM);
    hideSelectionM.setCommand(cmdHideSelection);
    hideSelectionM.removeListeners();
    hideSelectionM.addActionListener(this);

    menuView.add(menuShowHide);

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

    menus.add(menuDraw);
    menus.add(menuSelect);
    menus.add(menuCrossSection);
    menus.add(getMenuSettings());
    menus.add(menuView);

    this.setStateButtons();

    return menus;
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

  /** {@inheritDoc} */
  public ArrayList<JToolBar> getNorthToolBarList() {
    // Setting tools
    ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();

    // Setting file tool bar
    fileToolBar.removeAll();
    fileToolBar.setFloatable(true);

    fileToolBar.add(open);
    setDimensionButtons(open);
    open.setCommand(openCmd);
    open.removeListeners();
    open.addActionListener(this);
    open.setEnabled(true);

    fileToolBar.add(save);
    setDimensionButtons(save);
    save.setCommand(saveFileCmd);
    save.removeListeners();
    save.addActionListener(this);
    save.setEnabled(true);

    fileToolBar.add(saveAs);
    setDimensionButtons(saveAs);
    saveAs.setCommand(saveFileAsCmd);
    saveAs.removeListeners();
    saveAs.addActionListener(this);
    saveAs.setEnabled(true);

    settingsToolBar.removeAll();
    settingsToolBar.setFloatable(true);

    settingsToolBar.add(btnGeneralSettings);
    setDimensionButtons(btnGeneralSettings);
    btnGeneralSettings.setCommand(cmdDrawingAreaSettings);
    btnGeneralSettings.removeListeners();
    btnGeneralSettings.addActionListener(this);

    settingsToolBar.add(changeColor);
    setDimensionButtons(changeColor);
    changeColor.setCommand(cmdSettings);
    changeColor.removeListeners();
    changeColor.addActionListener(this);

    settingsToolBar.add(lockZ);
    setDimensionButtons(lockZ);
    lockZ.setCommand(lockZCmd);
    lockZ.removeListeners();
    lockZ.addActionListener(this);

    drawToolBar.removeAll();
    drawToolBar.setFloatable(true);

    drawToolBar.add(drawRectangleCommand);
    setDimensionButtons(drawRectangleCommand);
    drawRectangleCommand.setCommand(addCmdR);
    drawRectangleCommand.removeListeners();
    drawRectangleCommand.addActionListener(this);

    drawToolBar.add(drawPolygonCommand);
    setDimensionButtons(drawPolygonCommand);
    drawPolygonCommand.setCommand(addCmdP);
    drawPolygonCommand.removeListeners();
    drawPolygonCommand.addActionListener(this);

    drawToolBar.add(drawUniversalBeamCommand);
    setDimensionButtons(drawUniversalBeamCommand);
    drawUniversalBeamCommand.setCommand(addCmdIbeam);
    drawUniversalBeamCommand.removeListeners();
    drawUniversalBeamCommand.addActionListener(this);

    drawToolBar.add(drawTBeamCommand);
    setDimensionButtons(drawTBeamCommand);
    drawTBeamCommand.setCommand(addCmdTbeam);
    drawTBeamCommand.removeListeners();
    drawTBeamCommand.addActionListener(this);

    drawToolBar.add(drawLBeamCommand);
    setDimensionButtons(drawLBeamCommand);
    drawLBeamCommand.setCommand(addCmdLbeam);
    drawLBeamCommand.removeListeners();
    drawLBeamCommand.addActionListener(this);

    drawToolBar.add(drawCBeamCommand);
    setDimensionButtons(drawCBeamCommand);
    drawCBeamCommand.setCommand(addCmdCbeam);
    drawCBeamCommand.removeListeners();
    drawCBeamCommand.addActionListener(this);

    // Mouse Draw tool bar
    mouseDrawToolBar.removeAll();
    mouseDrawToolBar.setFloatable(true);

    mouseDrawToolBar.add(drawRectangleMCommand);
    setDimensionButtons(drawRectangleMCommand);
    drawRectangleMCommand.removeListeners();
    drawRectangleMCommand.setCommand(cmdDrawRectangularFace);
    drawRectangleMCommand.addActionListener(this);

    mouseDrawToolBar.add(drawCircleMCommand);
    setDimensionButtons(drawCircleMCommand);
    drawCircleMCommand.removeListeners();
    drawCircleMCommand.setCommand(cmdDrawCircularFace);
    drawCircleMCommand.addActionListener(this);

    mouseDrawToolBar.add(btnVertex);
    setDimensionButtons(btnVertex);
    btnVertex.removeListeners();
    btnVertex.setCommand(cmdDrawVertex);
    btnVertex.addActionListener(this);

    mouseDrawToolBar.add(btnEdge);
    setDimensionButtons(btnEdge);
    btnEdge.removeListeners();
    btnEdge.setCommand(cmdDrawEdge);
    btnEdge.addActionListener(this);

    mouseDrawToolBar.add(btnMultiline);
    setDimensionButtons(btnMultiline);
    btnMultiline.removeListeners();
    btnMultiline.setCommand(addcmdDrawMultiline);
    btnMultiline.addActionListener(this);

    mouseDrawToolBar.add(btnQuadCurve);
    setDimensionButtons(btnQuadCurve);
    btnQuadCurve.removeListeners();
    btnQuadCurve.setCommand(cmdDrawQuadCurve);
    btnQuadCurve.addActionListener(this);

    mouseDrawToolBar.add(btnCubicCurve);
    setDimensionButtons(btnCubicCurve);
    btnCubicCurve.removeListeners();
    btnCubicCurve.setCommand(cmdDrawCubicCurve);
    btnCubicCurve.addActionListener(this);

    mouseDrawToolBar.add(btnArc);
    setDimensionButtons(btnArc);
    btnArc.removeListeners();
    btnArc.setCommand(cmdDrawArc);
    btnArc.addActionListener(this);

    mouseDrawToolBar.addSeparator();

    mouseDrawToolBar.add(btnMakeCrossSection);
    setDimensionButtons(btnMakeCrossSection);
    btnMakeCrossSection.removeListeners();
    btnMakeCrossSection.setCommand(cmdDrawRegion);
    btnMakeCrossSection.addActionListener(this);

    mouseDrawToolBar.addSeparator();

    mouseDrawToolBar.add(btnMakeRecHole);
    setDimensionButtons(btnMakeRecHole);
    btnMakeRecHole.removeListeners();
    btnMakeRecHole.setCommand(cmdMakeRecHole);
    btnMakeRecHole.addActionListener(this);

    mouseDrawToolBar.add(btnMakeCircularHole);
    setDimensionButtons(btnMakeCircularHole);
    btnMakeCircularHole.removeListeners();
    btnMakeCircularHole.setCommand(cmdMakeCircularHole);
    btnMakeCircularHole.addActionListener(this);

    mouseDrawToolBar.add(btnMakePolygonalHole);
    setDimensionButtons(btnMakePolygonalHole);
    btnMakePolygonalHole.removeListeners();
    btnMakePolygonalHole.setCommand(cmdMakeHole);
    btnMakePolygonalHole.addActionListener(this);

    northtoolBar.add(createMaterialBtn);
    setDimensionButtons(createMaterialBtn);
    createMaterialBtn.setCommand(createMaterialCmd);
    createMaterialBtn.removeListeners();
    createMaterialBtn.addActionListener(this);

    northtoolBar.add(chooseFacesMaterialCommand);
    setDimensionButtons(chooseFacesMaterialCommand);
    chooseFacesMaterialCommand.setCommand(addCmdCM);
    chooseFacesMaterialCommand.removeListeners();
    chooseFacesMaterialCommand.addActionListener(this);

    northtoolBar.add(verifyCSBtn);
    setDimensionButtons(verifyCSBtn);
    verifyCSBtn.setCommand(verifyCSCmd);
    verifyCSBtn.removeListeners();
    verifyCSBtn.addActionListener(this);

    northtoolBar.add(crossSectionPropertiesCommand);
    setDimensionButtons(crossSectionPropertiesCommand);
    crossSectionPropertiesCommand.setCommand(addCmdProp);
    crossSectionPropertiesCommand.removeListeners();
    crossSectionPropertiesCommand.addActionListener(this);

    northtoolBar.add(discretizeCrossSectionCommand);
    setDimensionButtons(discretizeCrossSectionCommand);
    discretizeCrossSectionCommand.setCommand(addCmdD);
    discretizeCrossSectionCommand.removeListeners();
    discretizeCrossSectionCommand.addActionListener(this);

    northtoolBar.add(exportModelBtn);
    setDimensionButtons(exportModelBtn);
    exportModelBtn.setCommand(exportModelCmd);
    exportModelBtn.removeListeners();
    exportModelBtn.addActionListener(this);

    tbs.add(fileToolBar);
    tbs.add(settingsToolBar);
    tbs.add(drawToolBar);
    tbs.add(mouseDrawToolBar);
    tbs.add(northtoolBar);
    return tbs;
  }

  /** {@inheritDoc} */
  public ArrayList<JToolBar> getEastToolBarList() {
    ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();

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
    zoomIn.setCommand(addCmdZI);
    zoomIn.removeListeners();
    zoomIn.addActionListener(this);

    zoomToolBar.add(zoomOut);
    setDimensionButtons(zoomOut);
    zoomOut.setCommand(addCmdZO);
    zoomOut.removeListeners();
    zoomOut.addActionListener(this);

    zoomToolBar.add(zoomAll);
    setDimensionButtons(zoomAll);
    zoomAll.setCommand(zoomAllCdm);
    zoomAll.removeListeners();
    zoomAll.addActionListener(this);

    zoomToolBar.add(fit);
    setDimensionButtons(fit);
    fit.setCommand(addCmdZE);
    fit.removeListeners();
    fit.addActionListener(this);

    zoomToolBar.add(zoomPrevious);
    setDimensionButtons(zoomPrevious);
    zoomPrevious.setCommand(zoonPreviousCmd);
    zoomPrevious.removeListeners();
    zoomPrevious.addActionListener(this);
    zoomPrevious.setEnabled(true);

    // Setting tool bar
    mouseToolBar.removeAll();
    mouseToolBar.setFloatable(true);

    mouseToolBar.add(scaleButton);
    setDimensionButtons(scaleButton);
    // scaleButton.setCommand(setScaleMouseCmd);
    scaleButton.removeListeners();
    scaleButton.addActionListener(this);
    scaleButton.setEnabled(false);

    mouseToolBar.add(rotationButton);
    setDimensionButtons(rotationButton);
    rotationButton.setCommand(setRotationMouseCmd);
    rotationButton.removeListeners();
    rotationButton.addActionListener(this);
    rotationButton.setEnabled(true);

    mouseToolBar.add(moveButton);
    setDimensionButtons(moveButton);
    moveButton.setCommand(setMoveMouseCmd);
    moveButton.removeListeners();
    moveButton.addActionListener(this);
    moveButton.setEnabled(false);

    modifyToolBar.add(btnCopyObj);
    setDimensionButtons(btnCopyObj);
    btnCopyObj.removeListeners();
    btnCopyObj.setCommand(cmdCopyObj);
    btnCopyObj.addActionListener(this);
    btnCopyObj.setEnabled(true);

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
    btnMoveObj.setEnabled(true);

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

    modifyToolBar.add(btnDivide);
    setDimensionButtons(btnDivide);
    btnDivide.removeListeners();
    btnDivide.setCommand(cmdDivideFrames);
    btnDivide.addActionListener(this);

    tbs.add(zoomToolBar);
    tbs.add(mouseToolBar);
    tbs.add(modifyToolBar);

    return tbs;
  }

  /** {@inheritDoc} */
  public ArrayList<JToolBar> getWestToolBarList() {
    ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();

    selectToolBar.removeAll();
    selectToolBar.setFloatable(true);

    selectToolBar.add(selectWindowButton);
    setDimensionButtons(selectWindowButton);
    selectWindowButton.setCommand(cmdSelectwindow);
    selectWindowButton.removeListeners();
    selectWindowButton.addActionListener(this);

    selectToolBar.add(selectButton);
    setDimensionButtons(selectButton);
    selectButton.setCommand(addCmdSel);
    selectButton.removeListeners();
    selectButton.addActionListener(this);

    selectToolBar.add(vertexSelectButton);
    setDimensionButtons(vertexSelectButton);
    vertexSelectButton.setCommand(addCmdVSel);
    vertexSelectButton.removeListeners();
    vertexSelectButton.addActionListener(this);

    selectToolBar.add(edgeSelectButton);
    setDimensionButtons(edgeSelectButton);
    edgeSelectButton.removeListeners();
    edgeSelectButton.setCommand(addCmdESel);
    edgeSelectButton.addActionListener(this);

    selectToolBar.add(faceSelectButton);
    setDimensionButtons(faceSelectButton);
    faceSelectButton.removeListeners();
    faceSelectButton.setCommand(addCmdFSel);
    faceSelectButton.addActionListener(this);

    selectToolBar.add(allVerticesSelectButton);
    setDimensionButtons(allVerticesSelectButton);
    allVerticesSelectButton.setCommand(cmdSelectAllVertices);
    allVerticesSelectButton.removeListeners();
    allVerticesSelectButton.addActionListener(this);

    selectToolBar.add(allEdgesSelectButton);
    setDimensionButtons(edgeSelectButton);
    allEdgesSelectButton.removeListeners();
    allEdgesSelectButton.setCommand(cmdSelectAllEdges);
    allEdgesSelectButton.addActionListener(this);

    selectToolBar.add(allFacesSelectButton);
    setDimensionButtons(faceSelectButton);
    allFacesSelectButton.removeListeners();
    allFacesSelectButton.setCommand(cmdSelectAllFaces);
    allFacesSelectButton.addActionListener(this);

    selectToolBar.add(clearSelectionButton);
    setDimensionButtons(clearSelectionButton);
    clearSelectionButton.setCommand(addCmdClearSel);
    clearSelectionButton.removeListeners();
    clearSelectionButton.addActionListener(this);

    selectToolBar.add(btnDelete);
    setDimensionButtons(btnDelete);
    btnDelete.removeListeners();
    btnDelete.setCommand(cmdDelete);
    btnDelete.addActionListener(this);

    // Show tool bar
    showToolBar.removeAll();
    showToolBar.setFloatable(true);

    showToolBar.add(showVerticesButton);
    setDimensionButtons(showVerticesButton);
    showVerticesButton.setCommand(cdmShowVertices);
    showVerticesButton.removeListeners();
    showVerticesButton.addActionListener(this);

    showToolBar.add(showEdgesButton);
    setDimensionButtons(showEdgesButton);
    showEdgesButton.setCommand(cdmShowEdges);
    showEdgesButton.removeListeners();
    showEdgesButton.addActionListener(this);

    showToolBar.add(showFacesButton);
    setDimensionButtons(showFacesButton);
    showFacesButton.setCommand(cdmShowFaces);
    showFacesButton.removeListeners();
    showFacesButton.addActionListener(this);

    showToolBar.add(showVerticesCoordsButton);
    setDimensionButtons(showVerticesCoordsButton);
    showVerticesCoordsButton.setCommand(cdmShowVerticesCoords);
    showVerticesCoordsButton.removeListeners();
    showVerticesCoordsButton.addActionListener(this);

    showToolBar.add(showVerticesLabelButton);
    setDimensionButtons(showVerticesLabelButton);
    showVerticesLabelButton.setCommand(cdmShowVerticesLabel);
    showVerticesLabelButton.removeListeners();
    showVerticesLabelButton.addActionListener(this);

    showToolBar.add(showEdgesLabelButton);
    setDimensionButtons(showEdgesLabelButton);
    showEdgesLabelButton.setCommand(cdmShowEdgesLabel);
    showEdgesLabelButton.removeListeners();
    showEdgesLabelButton.addActionListener(this);

    showToolBar.add(showFacesLabelButton);
    setDimensionButtons(showFacesLabelButton);
    showFacesLabelButton.setCommand(cdmShowFacesLabel);
    showFacesLabelButton.removeListeners();
    showFacesLabelButton.addActionListener(this);

    showToolBar.addSeparator();

    showToolBar.add(showAllButton);
    showAllButton.setBackground(Color.orange);
    setDimensionButtons(showAllButton);
    showAllButton.setCommand(cdmShowAll);
    showAllButton.removeListeners();
    showAllButton.addActionListener(this);

    showToolBar.add(showDefaultButton);
    showDefaultButton.setBackground(Color.orange);
    setDimensionButtons(showDefaultButton);
    showDefaultButton.setCommand(cdmShowDefaut);
    showDefaultButton.removeListeners();
    showDefaultButton.addActionListener(this);

    showToolBar.addSeparator();

    showToolBar.add(showSelectionButton);
    showSelectionButton.setBackground(new Color(153, 153, 255));
    setDimensionButtons(showSelectionButton);
    showSelectionButton.setCommand(cmdShowSelection);
    showSelectionButton.removeListeners();
    showSelectionButton.addActionListener(this);

    showToolBar.add(hideSelectionButton);
    hideSelectionButton.setBackground(new Color(153, 153, 255));
    setDimensionButtons(hideSelectionButton);
    hideSelectionButton.setCommand(cmdHideSelection);
    hideSelectionButton.removeListeners();
    hideSelectionButton.addActionListener(this);

    tbs.add(selectToolBar);
    tbs.add(showToolBar);

    return tbs;
  }

  /** {@inheritDoc} */
  public void setInitialInterface() {

  }

  /** {@inheritDoc} */
  public void setAllLabels(Locale currrentLoc) {
    this.currentLocale = currrentLoc;
    bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.ui.rich.crosssection.langpack.UiRichCrosssection",
        currentLocale);
    ResourceBundle bundle2 = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.UiRichPrep",
        currentLocale);
    this.setTitle(bundle.getString("INSANECrossSectionTitle") + InsaneProperties.getVersion());

    // menu draw
    menuDraw.setText(bundle.getString("menuDraw"));
    drawRectangleM.setText(bundle.getString("textDrawRectangleM"));
    drawPolygonM.setText(bundle.getString("textDrawPolygonM"));
    drawUniversalBeamM.setText(bundle.getString("textDrawUniversalBeamM"));
    drawTBeamM.setText(bundle.getString("textDrawTBeamM"));
    drawLBeamM.setText(bundle.getString("textDrawLBeamM"));
    drawCBeamM.setText(bundle.getString("textDrawCBeamM"));
    drawRectangleMCommandM.setText(bundle.getString("textDrawRectangleMCommandM"));
    drawCircleMCommandM.setText(bundle.getString("textDrawCircleMCommandM"));
    btnVertexM.setText(bundle.getString("textBtnVertexM"));
    btnEdgeM.setText(bundle.getString("textBtnEdgeM"));
    btnMultilineM.setText(bundle.getString("textBtnMultilineM"));
    btnQuadCurveM.setText(bundle.getString("textBtnQuadCurveM"));
    btnCubicCurveM.setText(bundle.getString("textBtnCubicCurveM"));
    btnArcM.setText(bundle.getString("textBtnArcM"));
    btnMakeCrossSectionM.setText(bundle.getString("textBtnMakeCrossSectionM"));
    itemMakeHole.setText(bundle.getString("makeHole"));
    itemMakeHoleCir.setText(bundle.getString("makeCircularHole"));
    itemMakeHoleRec.setText(bundle.getString("makeRectangularHole"));

    // MenuCrossSection
    menuCrossSection.setText(bundle.getString("menuCrossSection"));
    crossSectionPropertiesM.setText(bundle.getString("textCrossSectionpropertiesM"));
    discretizeCrossSectionM.setText(bundle.getString("textDiscretizeCrossSectionM"));
    chooseFacesMaterialM.setText(bundle.getString("toolTipChooseFacesMaterial"));
    verifyCSM.setText(bundle.getString("textVerifyCS"));
    createMaterialM.setText(bundle.getString("textCreateMaterial"));

    // menu Select
    menuSelect.setText(bundle.getString("selectToolBarName"));
    selectWindowButtonM.setText(bundle.getString("toolTipSelectWindow"));
    selectButtonM.setText(bundle.getString("toolTipSelect"));
    vertexSelectButtonM.setText(bundle.getString("toolTipSelectVertex"));
    edgeSelectButtonM.setText(bundle.getString("toolTipSelectEdge"));
    faceSelectButtonM.setText(bundle.getString("toolTipSelectFace"));
    allVerticesSelectButtonM.setText(bundle.getString("toolTipAllVerticesSelect"));
    allEdgesSelectButtonM.setText(bundle.getString("toolTipAllEdgesSelect"));
    allFacesSelectButtonM.setText(bundle.getString("toolTipAllFacesSelect"));
    selectAllM.setText(bundle.getString("toolTipSelectAll"));
    clearSelectionButtonM.setText(bundle.getString("toolTipClearSelection"));
    btnDeleteM.setText(bundle.getString("toolTipDelete"));

    // Menu Settings
    menuSettings.setText(bundle.getString("uiMenuSettings"));
    itemVEF.setText(bundle.getString("uiItemGenSettings"));
    itemLimits.setText(bundle.getString("uiItemLimitsSettings"));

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

    itemMoveDialog.setText(bundle.getString("uiItemMove"));
    itemViewGlobalAxis.setText(bundle.getString("uiItemGlobalAxis"));
    itemViewLocalAxis.setText(bundle.getString("uiItemLocalAxis"));

    // menu show/hide
    menuShowHide.setName(bundle.getString("menuShowHideName"));
    showVerticesM.setText(bundle.getString("toolTipShowVertices"));
    showEdgesM.setText(bundle.getString("toolTipShowEdges"));
    showFacesM.setText(bundle.getString("toolTipShowFaces"));
    showVerticesCoordsM.setText(bundle.getString("toolTipShowVerticesCoords"));
    showVerticesLabelM.setText(bundle.getString("toolTipShowVerticesLabel"));
    showEdgesLabelM.setText(bundle.getString("toolTipShowEdgesLabel"));
    showFacesLabelM.setText(bundle.getString("toolTipShowFacesLabel"));
    showAllM.setText(bundle.getString("toolTipShowAll"));
    showDefaultM.setText(bundle.getString("toolTipShowDefaut"));
    showSelectionM.setText(bundle.getString("toolTipShowSelection"));
    hideSelectionM.setText(bundle.getString("toolTipHideSelection"));

    // File tool bar
    fileToolBar.setName(bundle.getString("uiMenuFile"));
    open.setToolTipText(bundle.getString("uiItemOpen"));
    save.setToolTipText(bundle.getString("uiItemSave"));
    saveAs.setToolTipText(bundle.getString("uiItemSave As"));

    // Select Tool Bar
    selectToolBar.setName(bundle.getString("selectToolBarName"));
    selectWindowButton.setToolTipText(bundle.getString("toolTipSelectWindow"));
    selectButton.setToolTipText(bundle.getString("toolTipSelect"));
    vertexSelectButton.setToolTipText(bundle.getString("toolTipSelectVertex"));
    edgeSelectButton.setToolTipText(bundle.getString("toolTipSelectEdge"));
    faceSelectButton.setToolTipText(bundle.getString("toolTipSelectFace"));
    allVerticesSelectButton.setToolTipText(bundle.getString("toolTipAllVerticesSelect"));
    allEdgesSelectButton.setToolTipText(bundle.getString("toolTipAllEdgesSelect"));
    allFacesSelectButton.setToolTipText(bundle.getString("toolTipAllFacesSelect"));
    clearSelectionButton.setToolTipText(bundle.getString("toolTipClearSelection"));
    btnDelete.setToolTipText(bundle.getString("toolTipDelete"));

    // northToolbar
    setLimitsCommand.setToolTipText(bundle.getString("toolTipSetLimits"));
    crossSectionPropertiesCommand.setToolTipText(bundle.getString("toolTipCrossSectionproperties"));
    discretizeCrossSectionCommand.setToolTipText(bundle.getString("toolTipDiscretizeCrossSection"));
    changeColor.setToolTipText(bundle.getString("toolTipChangeColor"));
    chooseFacesMaterialCommand.setToolTipText(bundle.getString("toolTipChooseFacesMaterial"));
    createMaterialBtn.setToolTipText(bundle.getString("textCreateMaterial"));
    verifyCSBtn.setToolTipText(bundle.getString("tooltipVerifyCS"));
    exportModelBtn.setToolTipText(bundle.getString("textExport"));

    // drawToolBar
    drawRectangleCommand.setToolTipText(bundle.getString("toolTipDrawRectangle"));
    drawPolygonCommand.setToolTipText(bundle.getString("toolTipDrawPolygon"));
    drawUniversalBeamCommand.setToolTipText(bundle.getString("toolTipDrawUniversalBeam"));
    drawTBeamCommand.setToolTipText(bundle.getString("toolTipDrawTBeam"));
    drawLBeamCommand.setToolTipText(bundle.getString("toolTipDrawLBeam"));
    drawCBeamCommand.setToolTipText(bundle.getString("toolTipDrawCBeam"));

    drawRectangleMCommand.setToolTipText(bundle.getString("toolTipDrawRectangleMCommand"));
    drawCircleMCommand.setToolTipText(bundle.getString("toolTipDrawCircleMCommand"));
    btnVertex.setToolTipText(bundle.getString("toolTipBtnVertex"));
    btnEdge.setToolTipText(bundle.getString("toolTipBtnEdge"));
    btnMultiline.setToolTipText(bundle.getString("toolTipBtnMultiline"));
    btnQuadCurve.setToolTipText(bundle.getString("toolTipBtnQuadCurve"));
    btnCubicCurve.setToolTipText(bundle.getString("toolTipBtnCubicCurve"));
    btnArc.setToolTipText(bundle.getString("toolTipBtnArc"));
    btnMakeCrossSection.setToolTipText(bundle.getString("toolTipBtnMakeCrossSection"));
    btnMakePolygonalHole.setToolTipText(bundle.getString("makeHole"));
    btnMakeCircularHole.setToolTipText(bundle.getString("makeCircularHole"));
    btnMakeRecHole.setToolTipText(bundle.getString("makeRectangularHole"));

    // show/hide tool bar
    showToolBar.setName(bundle.getString("showToolBarName"));
    showVerticesButton.setToolTipText(bundle.getString("toolTipShowVertices"));
    showEdgesButton.setToolTipText(bundle.getString("toolTipShowEdges"));
    showFacesButton.setToolTipText(bundle.getString("toolTipShowFaces"));
    showVerticesCoordsButton.setToolTipText(bundle.getString("toolTipShowVerticesCoords"));
    showVerticesLabelButton.setToolTipText(bundle.getString("toolTipShowVerticesLabel"));
    showEdgesLabelButton.setToolTipText(bundle.getString("toolTipShowEdgesLabel"));
    showFacesLabelButton.setToolTipText(bundle.getString("toolTipShowFacesLabel"));
    showAllButton.setToolTipText(bundle.getString("toolTipShowAll"));
    showDefaultButton.setToolTipText(bundle.getString("toolTipShowDefaut"));
    showSelectionButton.setToolTipText(bundle.getString("toolTipShowSelection"));
    hideSelectionButton.setToolTipText(bundle.getString("toolTipHideSelection"));

    // Zoom Tool Bar
    redraw.setToolTipText(bundle.getString("toolTipRedraw"));
    zoom.setToolTipText(bundle.getString("toolTipZoomWindow"));
    zoomIn.setToolTipText(bundle.getString("toolTipZoomIn"));
    zoomOut.setToolTipText(bundle.getString("toolTipZoomOut"));
    zoomAll.setToolTipText(bundle.getString("toolTipZoomAll"));
    fit.setToolTipText(bundle.getString("toolTipFit"));
    zoomPrevious.setToolTipText(bundle.getString("toolTipZoomPrevious"));

    // View toll bar
    scaleButton.setToolTipText("Scale");

    // Settings tool bar
    lockZ.setToolTipText(bundle.getString("lockZ"));
    btnGeneralSettings.setToolTipText(bundle.getString("uiItemGenSettings"));

    scaleButton.setToolTipText(bundle.getString("toolTipScale"));
    spinButton.setToolTipText(bundle.getString("toolTipSpin"));
    rotationButton.setToolTipText(bundle.getString("toolTipRotate"));
    moveButton.setToolTipText(bundle.getString("toolTipMove"));

    // modify tool bar
    // Menu and Toolbar Modify
    menuModify.setText(bundle2.getString("uiMnuModify"));
    modifyToolBar.setName(bundle2.getString("uiModifyToolBar"));

    itemOffset.setText(bundle2.getString("uiParallel"));
    btnParalela.setToolTipText(bundle2.getString("uiParallel"));

    itemCopyObj.setText(bundle2.getString("uiCopyObj"));
    btnCopyObj.setToolTipText(bundle2.getString("uiCopyObj"));

    itemMoveObj.setText(bundle2.getString("uiMoveObj"));
    btnMoveObj.setToolTipText(bundle2.getString("uiMoveObj"));

    itemMoveEdge.setText(bundle2.getString("uiMove"));
    btnMoveE.setToolTipText(bundle2.getString("uiMove"));

    itemMoveVertex.setText(bundle2.getString("uiMoveNodes"));
    btnMoveV.setToolTipText(bundle2.getString("uiMoveNodes"));

    itemJoinFrames.setText(bundle2.getString("uiJoin"));
    itemDivide.setText(bundle2.getString("uiDivide"));

    itemMirror.setText(bundle2.getString("uiReflexion"));
    btnMirror.setToolTipText(bundle2.getString("uiReflexion"));

    itemRotate.setText(bundle2.getString("uiRotation"));
    btnRotate.setToolTipText(bundle2.getString("uiRotation"));

    itemScale.setText(bundle2.getString("uiScale"));
    btnScale.setToolTipText(bundle2.getString("uiScale"));

    itemDivide.setText(bundle2.getString("uiDivide"));
    btnDivide.setToolTipText(bundle2.getString("uiDivide"));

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
   * Sets the number formatter.
   */
  private void setUpFormat() {
    numberFormat = NumberFormat.getNumberInstance(Locale.UK);
    numberFormat.setMaximumFractionDigits(0);
  }

  /**
   * Method which executes the desired action to each command.
   * 
   * @param evt the event
   */
  @Override
  public void actionPerformed(ActionEvent evt) {

    if (showAllM.isSelected()) {
      showEdgesM.setSelected(true);
      showFacesM.setSelected(true);
      showVerticesM.setSelected(true);
      showDefaultM.setSelected(false);
      showVerticesCoordsM.setSelected(true);
      showVerticesLabelM.setSelected(true);
      showEdgesLabelM.setSelected(true);
      showFacesLabelM.setSelected(true);
    }

    if (showDefaultM.isSelected()) {
      showEdgesM.setSelected(true);
      showFacesM.setSelected(true);
      showVerticesM.setSelected(true);
      showAllM.setSelected(false);
      showVerticesCoordsM.setSelected(false);
      showVerticesLabelM.setSelected(false);
      showEdgesLabelM.setSelected(false);
      showFacesLabelM.setSelected(false);
    }

    if (view.getViewState().getEdgeVisualizable().isOn()) {
      showEdgesM.setSelected(true);
    }
    if (view.getViewState().getEdgeVisualizable().isLabelOn()) {
      showEdgesLabelM.setSelected(true);
    }

    if (view.getViewState().getFaceVisualizable().isOn()) {
      showFacesM.setSelected(true);
    }
    if (view.getViewState().getFaceVisualizable().isLabelOn()) {
      showFacesLabelM.setSelected(true);
    }

    if (view.getViewState().getVertexVisualizable().isOn()) {
      showVerticesM.setSelected(true);
    }
    if (view.getViewState().getVertexVisualizable().isLabelOn()) {
      showVerticesLabelM.setSelected(true);
    }
    if (view.getViewState().getVertexVisualizable().isCoordsOn()) {
      showVerticesCoordsM.setSelected(true);
    }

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

    frame.getStatusBar().getSnapButton().setEnabled(true);
    frame.getStatusBar().getSnapButton().setSelected(false);

    frame.getStatusBar().getKeyBoardButton().setEnabled(true);
    frame.getStatusBar().getKeyBoardButton().setSelected(false);
  }

  /**
   * This method sets the button's dimensions.
   * 
   * @param btn the CdmButton
   */
  private void setDimensionButtons(CmdButton btn) {
    Dimension dim = new Dimension(30, 30);
    btn.setSize(dim);
    btn.setPreferredSize(dim);
    btn.setMinimumSize(dim);
    btn.setMaximumSize(dim);
  }

  /** {@inheritDoc} */
  public IView getView() {
    return view;
  }

  /**
   * @param viewGL the view
   */
  public void setViewL(IView viewGL) {
    this.view = viewGL;
  }

  /** {@inheritDoc} */
  public void setStateUndoRedo() {
    // TODO Auto-generated method stub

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

  /**
   * @return the showVerticesM
   */
  public static CmdCheckBoxMenu getShowVerticesM() {
    return showVerticesM;
  }

  /**
   * @param showVerticesM the showVerticesM to set
   */
  public static void setShowVerticesM(CmdCheckBoxMenu showVerticesM) {
    InternalInterfaceCrossSection.showVerticesM = showVerticesM;
  }

  /**
   * @return the showEdgesM
   */
  public static CmdCheckBoxMenu getShowEdgesM() {
    return showEdgesM;
  }

  /**
   * @param showEdgesM the showEdgesM to set
   */
  public static void setShowEdgesM(CmdCheckBoxMenu showEdgesM) {
    InternalInterfaceCrossSection.showEdgesM = showEdgesM;
  }

  /**
   * @return the showFacesM
   */
  public static CmdCheckBoxMenu getShowFacesM() {
    return showFacesM;
  }

  /**
   * @param showFacesM the showFacesM to set
   */
  public static void setShowFacesM(CmdCheckBoxMenu showFacesM) {
    InternalInterfaceCrossSection.showFacesM = showFacesM;
  }

  @Override
  public void setModel(HalfEdgeDataStructure model) {
    // TODO Auto-generated method stub

  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.commons.view.InternalInterface#getModel()
   * @return HEDS
   */
  public HalfEdgeDataStructure getModel() {
    // TODO Auto-generated method stub
    return null;
  }

} // end of this class
