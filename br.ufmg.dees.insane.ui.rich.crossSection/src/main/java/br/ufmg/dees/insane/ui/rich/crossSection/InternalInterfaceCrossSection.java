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
package br.ufmg.dees.insane.ui.rich.crossSection;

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

import javax.media.opengl.GLJPanel;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JMenu;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;
import javax.swing.event.InternalFrameEvent;
import javax.swing.event.InternalFrameListener;

import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.InsaneProperties;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.CommandHolder;
import br.ufmg.dees.insane.commons.view.CmdButton;
import br.ufmg.dees.insane.commons.view.CmdCheckBoxMenu;
import br.ufmg.dees.insane.commons.view.CmdMenu;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.command.CancelCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.CopyObjectCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.HideSelectionCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.MakeCircularHoleCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.MakePolygonalHoleCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.MirrorObjectCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.MoveEdgeCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.MoveObjectCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.MoveVertexCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.OffsetObjectCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.RedrawCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.RemoveObjectsCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.RotateObjectCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ScaleObjectCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SelectMouseCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SelectWindowCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SetSelectEdgeCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SetSelectFaceCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SetSelectVertexCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ShowAllCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ShowDefautCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ShowEdgesCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ShowEdgesLabelCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ShowFacesCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ShowFacesLabelCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ShowSelectionCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ShowVerticesCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ShowVerticesCoordsCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ShowVerticesLabelCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ZoomCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ZoomExtendsCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ZoomInJOGLCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ZoomOutJOGLCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.crossSection.controller.CrossSectionController;
import br.ufmg.dees.insane.ui.rich.crossSection.model.CrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crossSection.model.GenericPolygonCrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crossSection.view.CrossSectionView;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.ChangeColorCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.ChooseFacesMaterialCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.ClearSelectionCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.CrossSectionPropertiesCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.DiscretizeCrossSectionCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.DivideEdgesCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.DrawArcCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.DrawCBeamCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.DrawCubicCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.DrawEdgeCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.DrawFaceCirCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.DrawFaceCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.DrawFaceRecCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.DrawLBeamCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.DrawMultilineCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.DrawPolygonCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.DrawQuadCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.DrawRectangleCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.DrawTBeamCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.DrawUniversalBeamCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.DrawVertexCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.MakeRectangularHoleCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.SelectAllEdgesCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.SelectAllFacesCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.SelectAllVerticesCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.SetLimitsCommand;

/**
 * The Internal Interface CrossSection.
 * @author Penna, Samuel & Cordeiro, Debora
 * @since 29/05/2007
 */
public class InternalInterfaceCrossSection extends InsaneInternalInterface implements InternalFrameListener {

	private static final long serialVersionUID = 1L;
	private CrossSectionGeometricModel model = new GenericPolygonCrossSectionGeometricModel();
	private Locale currentLocale;
	private ResourceBundle bundle;
	private IView view = new CrossSectionView(this);
	private InsaneProperties properties = new InsaneProperties();
	private NumberFormat numberFormat;
	private GLJPanel drawArea = new GLJPanel();

	// menus
	// Menu View
	private static JMenu menuView = new JMenu("View");

	private static CmdMenu itemModelsSelection = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MDSelection.gif")));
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
	private static CmdMenu itemProjectionXY = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-XY.gif")));
	private static CmdMenu itemProjectionYZ = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-YZ.gif")));
	private static CmdMenu itemProjectionXZ = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-XZ.gif")));
	private static CmdMenu itemPerpectiveSE = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Iso-SE.gif")));
	private static CmdMenu itemPerpectiveSW = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Iso-SW.gif")));
	private static CmdMenu itemPerpective = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Perspective.gif")));
	private static CmdMenu itemRotationX = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateX.gif")));
	private static CmdMenu itemRotationY = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateY.gif")));
	private static CmdMenu itemRotationZ = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateZ.gif")));
	private static CmdCheckBoxMenu itemViewGlobalAxis = new CmdCheckBoxMenu("View Global Axis");
	private final CmdCheckBoxMenu itemViewLocalAxis = new CmdCheckBoxMenu("View Local Axis");

	//menu show/hide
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
	//private static CmdCheckBoxMenu showRestoreSelectionButton = new CmdCheckBoxMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectAll.gif")));
	private static CmdCheckBoxMenu hideSelectionM = new CmdCheckBoxMenu();
	//private static CmdButton distortButton = new CmdButton("Ds");
	
	// Menu Settings
	private static JMenu menuSettings = new JMenu("Settings");

	private static CmdMenu itemGenSettings = new CmdMenu("General Settings");
	private static CmdMenu itemLimitsSettings = new CmdMenu("Limits Settings");
	private static CmdMenu itemScaleColorsSettings = new CmdMenu("Scale Colors Settings");
	private static CmdMenu itemFaceSettings = new CmdMenu("Face Settings");
	private static CmdMenu itemEdgesSettings = new CmdMenu("Edge Settings");
	private static CmdMenu itemVertexSettings = new CmdMenu("Vertex Settings");

	// Menu Draw
	private static JMenu menuDraw = new JMenu("Draw");

	private static CmdMenu drawRectangleM = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Rectangle.gif")));
	private static CmdMenu drawPolygonM = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Rectangle.gif")));
	private static CmdMenu drawUniversalBeamM = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CrossSection16.gif")));
	private static CmdMenu drawTBeamM = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CrossSection16.gif")));
	private static CmdMenu drawLBeamM = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CrossSection16.gif")));
	private static CmdMenu drawCBeamM = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CrossSection16.gif")));
	
	private static CmdMenu drawRectangleMCommandM = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Face.gif")));
	private static CmdMenu drawCircleMCommandM = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CircleS16.gif")));

	private static CmdMenu btnVertexM = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Point16.gif")));
	private static CmdMenu btnEdgeM = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Line16.gif")));
	private static CmdMenu btnMultilineM = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Polyline16.gif")));
	private static CmdMenu btnQuadCurveM = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Quad16.gif")));
	private static CmdMenu btnCubicCurveM = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Cubic16.gif")));
	private static CmdMenu btnArcM = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ArcCSE.gif")));

	private static CmdMenu btnMakeCrossSectionM = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MakeFace.gif")));
	
	private static CmdMenu itemMakeHole = new CmdMenu();
	private static CmdMenu itemMakeHoleRec = new CmdMenu();
	private static CmdMenu itemMakeHoleCir = new CmdMenu();
	//private static CmdMenu itemRemoveHole = new CmdMenu();
	
	
	
	// Menu Selection
	private static JMenu menuSelect = new JMenu("Select");
    private static CmdMenu selectWindowButtonM = new CmdMenu("SW");
	private static CmdMenu selectButtonM = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Selection.gif")));
	private static CmdMenu vertexSelectButtonM = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionV16.gif")));
	private static CmdMenu edgeSelectButtonM = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionE16.gif")));
	private static CmdMenu faceSelectButtonM = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionF16.gif")));
	private static CmdMenu allVerticesSelectButtonM = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionV16.gif")));
	private static CmdMenu allEdgesSelectButtonM = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionE16.gif")));
	private static CmdMenu allFacesSelectButtonM = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionF16.gif")));
	private static CmdMenu clearSelectionButtonM = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionClear16.gif")));
	private static CmdMenu btnDeleteM = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Delete16.gif")));
	
	
	// Menu CrossSection
	private static JMenu menuCrossSection = new JMenu("CrossSection");

	private static CmdMenu changeColorM = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Colors16.gif")));
	private static CmdMenu setLimitsM = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PerspectivePlate.gif")));
	private static CmdMenu crossSectionPropertiesM = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/About16.gif")));
	private static CmdMenu discretizeCrossSectionM = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Mesh16.gif")));
	private static CmdMenu chooseFacesMaterialM	= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Triangulate.gif")));
	
	// Select ToolBar
	private static JToolBar selectToolBar = new JToolBar();
    private static CmdButton selectWindowButton = new CmdButton("SW");
	private static CmdButton selectButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Selection.gif")));
	private static CmdButton vertexSelectButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionV16.gif")));
	private static CmdButton edgeSelectButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionE16.gif")));
	private static CmdButton faceSelectButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionF16.gif")));
	private static CmdButton allVerticesSelectButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionV16.gif")));
	private static CmdButton allEdgesSelectButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionE16.gif")));
	private static CmdButton allFacesSelectButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionF16.gif")));
	private static CmdButton clearSelectionButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionClear16.gif")));
	private static CmdButton btnDelete = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Delete16.gif")));
	// ToolBar Show
	private static JToolBar showToolBar = new JToolBar();

	private static CmdButton showVerticesButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowNodes.gif")));
	private static CmdButton showEdgesButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionE16.gif")));
	private static CmdButton showFacesButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowElement.gif")));
	private static CmdButton showVerticesCoordsButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowNodesCoord.gif")));
	private static CmdButton showVerticesLabelButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowNodesLabel.gif")));
	private static CmdButton showEdgesLabelButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowNodesLabel.gif")));
	private static CmdButton showFacesLabelButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowElementLabel.gif")));
	private static CmdButton showAllButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowAll.gif")));
	private static CmdButton showDefaultButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowDefault.gif")));
	private static CmdButton showSelectionButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowSelection.gif")));
	//private static CmdButton showRestoreSelectionButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectAll.gif")));
	private static CmdButton hideSelectionButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/HideSelection.gif")));
	//private static CmdButton distortButton = new CmdButton("Ds");

	// zoom Tool bar
	private static JToolBar zoomToolBar = new JToolBar();

	private static CmdButton fit = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomExtents16.gif")));
	private static CmdButton zoom = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Zoom16.gif")));
	private static CmdButton zoomIn = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomIn16.gif")));
	private static CmdButton zoomOut = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomOut16.gif")));
	private static CmdButton zoomAll = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomAll16.gif")));
	private static CmdButton zoomPrevious = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomPrevious16.gif")));
	private static CmdButton redraw = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redraw16.gif")));

	// view Tool Bar
	private static JToolBar viewToolBar = new JToolBar();

	private static CmdButton xyPlanButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-XY.gif")));
	private static CmdButton xzPlanButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-XZ.gif")));
	private static CmdButton yzPlanButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-YZ.gif")));
	private static CmdButton isoSEButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Iso-SE.gif")));
	private static CmdButton isoSWButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Iso-SW.gif")));
	private static CmdButton perspectiveButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PerspectivePlate.gif")));
	private static CmdButton xRotationButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateX.gif")));
	private static CmdButton yRotationButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateY.gif")));
	private static CmdButton zRotationButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateZ.gif")));
	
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
	private static CmdButton modelSelectionButton = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MDSelection.gif")));
	
	// north tool bar
	private static JToolBar northtoolBar = new JToolBar();
	
	private static CmdButton changeColor = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Colors16.gif")));
	private static CmdButton setLimitsCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PerspectivePlate.gif")));
	private static CmdButton crossSectionPropertiesCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/About16.gif")));
	private static CmdButton discretizeCrossSectionCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Mesh16.gif")));
	private static CmdButton chooseFacesMaterialCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Triangulate.gif")));

	// draw tool bar
	private static JToolBar drawToolBar = new JToolBar();

	private static CmdButton drawRectangleCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Face.gif")));
	private static CmdButton drawPolygonCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Face.gif")));
	private static CmdButton drawUniversalBeamCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CrossSection16.gif")));
	private static CmdButton drawTBeamCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CrossSection16.gif")));
	private static CmdButton drawLBeamCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CrossSection16.gif")));
	private static CmdButton drawCBeamCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CrossSection16.gif")));

	// mouse draw tool bar
	private static JToolBar mouseDrawToolBar = new JToolBar();

	private static CmdButton drawRectangleMCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Face.gif")));
	private static CmdButton drawCircleMCommand = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CircleS16.gif")));

	private static CmdButton btnVertex = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Point16.gif")));
	private static CmdButton btnEdge = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Line16.gif")));
	private static CmdButton btnMultiline = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Polyline16.gif")));
	private static CmdButton btnQuadCurve = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Quad16.gif")));
	private static CmdButton btnCubicCurve = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Cubic16.gif")));
	private static CmdButton btnArc = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ArcCSE.gif")));

	private static CmdButton btnMakeCrossSection = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MakeFace.gif")));
	
	private static CmdButton btnMakeRecHole = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Hole.gif")));
	private static CmdButton btnMakeCircularHole = new CmdButton("CH");
	private static CmdButton btnMakePolygonalHole = new CmdButton("PH");
	
	// ToolBar Modify
	private static JToolBar		modifyToolBar			= new JToolBar();
	private static CmdButton	btnCopyObj				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CopyObj16.gif")));
	private static CmdButton	btnMoveObj				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Move16.gif")));
	private static CmdButton	btnMoveV				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MoveVertex.gif")));
	private static CmdButton	btnMoveE				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MoveEdge.gif")));
	private static CmdButton	btnStretch				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Stretch.gif")));
	private static CmdButton	btnMirror				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Mirror.gif")));
	private static CmdButton	btnRotate				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Rotate16.gif")));
	private static CmdButton	btnScale				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Scale16.gif")));
	private static CmdButton	btnBreakRelative		= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Break16.gif")));
	private static CmdButton	btnDivide				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Divide16.gif")));
	private static CmdButton	btnParalela				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Offset.gif")));
	private static CmdButton	btnMakeHole				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Hole.gif")));
	
	// Commands
	// Command draw
	private Command addCmdR = new DrawRectangleCommand(this);
	private Command addCmdP = new DrawPolygonCommand(this);
	private Command addCmdIbeam = new DrawUniversalBeamCommand(this);
	private Command addCmdTbeam = new DrawTBeamCommand(this);
	private Command addCmdLbeam = new DrawLBeamCommand(this);
	private Command addCmdCbeam = new DrawCBeamCommand(this);

	// Command CrossSection
	private Command addCmdC = new ChangeColorCommand(this);
	private Command addCmdL = new SetLimitsCommand(this);
	private Command addCmdProp = new CrossSectionPropertiesCommand(this);
	private Command addCmdD = new DiscretizeCrossSectionCommand(this);
	private Command addCmdCM = new ChooseFacesMaterialCommand(this);

	// Command Zoom
	private Command redrawCmd = new RedrawCommandJOGL(this);
	private Command zoomCmd = new ZoomCommand(this);
	private Command addCmdZI = new ZoomInJOGLCommand(this);
	private Command addCmdZO = new ZoomOutJOGLCommand(this);
	private Command addCmdZE = new ZoomExtendsCommandJOGL(this);
	
	// Command Select
	private Command cmdSelectwindow = new SelectWindowCommand(this);
	private Command addCmdSel = new SelectMouseCommandJOGL(this);
	private Command addCmdVSel = new SetSelectVertexCommand(this);
	private Command addCmdESel = new SetSelectEdgeCommand(this);
	private Command addCmdFSel = new SetSelectFaceCommand(this);
	private Command addCmdClearSel = new ClearSelectionCommand(this);
	private Command cmdSelectAllFaces = new SelectAllFacesCommand(this);
	private Command cmdSelectAllEdges = new SelectAllEdgesCommand(this);
	private Command cmdSelectAllVertices = new SelectAllVerticesCommand(this);
	private Command cmdDelete = new RemoveObjectsCommand(this);

	// Command Show
	private Command cdmShowVertices = new ShowVerticesCommand(this);
	private Command cdmShowEdges = new ShowEdgesCommand(this);
	private Command cdmShowFaces = new ShowFacesCommand(this);
	private Command cdmShowAll = new ShowAllCommand(this);
	private Command cdmShowDefaut = new ShowDefautCommand(this);
	private Command cmdShowSelection = new ShowSelectionCommand(this);
	private Command cmdHideSelection = new HideSelectionCommand(this);
	
	private Command cdmShowVerticesCoords = new ShowVerticesCoordsCommand(this);
	private Command cdmShowVerticesLabel = new ShowVerticesLabelCommand(this);
	private Command cdmShowEdgesLabel = new ShowEdgesLabelCommand(this);
	private Command cdmShowFacesLabel = new ShowFacesLabelCommand(this);

	// Command draw
	
	private Command addcmdDrawMultiline = new DrawMultilineCommand(this);
	private Command cmdDrawCircularFace = new DrawFaceCirCommand(this);
	private Command cmdDrawEdge = new DrawEdgeCommand(this);
	private Command cmdDrawRectangularFace = new DrawFaceRecCommand(this);
	private Command cmdDrawVertex = new DrawVertexCommand(this);
	private Command cmdDrawQuadCurve = new DrawQuadCommand(this);
	private Command cmdDrawCubicCurve = new DrawCubicCommand(this);
	private Command cmdDrawArc = new DrawArcCommand(this);
	
	private Command cmdDrawRegion = new DrawFaceCommand(this);
	
	private Command cmdMakeRecHole = new MakeRectangularHoleCommand(this);
	private Command cmdMakeHole = new MakePolygonalHoleCommand(this);
	private Command cmdMakeCircularHole = new MakeCircularHoleCommand(this);
	private Command	cmdDivideEdges	= new DivideEdgesCommand(this);
	
	// Modify Commands
	private Command				cmdCancel				= new CancelCommandJOGL(this);
	private Command				cmdCopyObj				= new CopyObjectCommand(this);
	private Command				cmdMoveObj				= new MoveObjectCommand(this);
	private Command				cmdMirror				= new MirrorObjectCommand(this);
	private Command				cmdRotate				= new RotateObjectCommand(this);
	private Command				cmdScale				= new ScaleObjectCommand(this);
	
	private Command				cmdDistance;			//= new SetDistanceCommand(this);
	private Command				cmdOffset				= new OffsetObjectCommand(this);
	private Command				cmdMoveEdge				= new MoveEdgeCommand(this);
	private Command				cmdMoveVertex			= new MoveVertexCommand(this);
	private Command				cmdBreakAt;				//= new BreakAtCommand(this);
	private Command				cmdBreakRelative;		//= new BreakRelativeCommand(this);
	private Command				cmdBreakAtLineInters;	//= new BreakAtLinesIntersectionCommand(this);
	private Command				cmdJoinFrames;			//= new JoinFramesCommand(this);
	private Command				cmdDivideFrames			= new DivideEdgesCommand(this);
	private Command				cmdRemoveHole;			//= new SetRemoveHoleCommand(this);
	
	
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
	 * It's called by the constructor. <br>
	 * Sets Panels, components and provides a window listener.
	 * @throws Exception the exception
	 */
	private void init() throws Exception {
		setUpFormat();
		this.setFonts();
		this.setTitle("" + InsaneProperties.getVersion());
		this.setMaximizable(true);
		this.setClosable(true);
		this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		this.getContentPane().setLayout(new BorderLayout());

		this.drawArea.setLayout(new GridLayout());
		this.drawArea.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		this.drawArea.add(((IViewJOGL) this.view).getDrawingAreaJOGL(), BorderLayout.CENTER);
		this.getContentPane().add(drawArea, BorderLayout.CENTER);
		this.addInternalFrameListener(this);
		this.setInitialInterface();

				
		((CrossSectionController) ((IViewJOGL) this.view).getControllerJOGL()).setCrossSection(model);
		((CrossSectionController) ((IViewJOGL) this.view).getControllerJOGL()).init();
		((IViewJOGL) this.view).getViewStateJOGL().setLimits(((IViewJOGL) this.view).getViewStateJOGL().getWidth(), ((IViewJOGL) this.view).getViewStateJOGL().getHeight(), ((IViewJOGL) this.view).getViewStateJOGL().getDepth());
		((IViewJOGL) this.view).getDrawingAreaJOGL().setView((IViewJOGL) view);
		((IViewJOGL) this.view).getDrawingAreaJOGL().setLimits(((IViewJOGL) this.view).getViewStateJOGL().getWidth(), ((IViewJOGL) this.view).getViewStateJOGL().getHeight(), ((IViewJOGL) this.view).getViewStateJOGL().getDepth());
		
	}

	/** {@inheritDoc} */
	public int getModule() {
		return InsaneConstants.MODULE_PROCESSOR;
	}

	/**
	 * Returns the properties.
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
		
		//menu Selection
		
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
		
		menuSelect.add(clearSelectionButtonM);
		clearSelectionButtonM.setCommand(addCmdClearSel);
		clearSelectionButtonM.removeListeners();
		clearSelectionButtonM.addActionListener(this);
		
		menuSelect.add(btnDeleteM);
		btnDeleteM.removeListeners();
		btnDeleteM.setCommand(cmdDelete);
		btnDeleteM.addActionListener(this);
				
		//menu Cross Section
		menuCrossSection.removeAll();
		menuCrossSection.add(changeColorM);
		changeColorM.setCommand(addCmdC);
		changeColorM.removeListeners();
		changeColorM.addActionListener(this);
		
		menuCrossSection.add(crossSectionPropertiesM);
		crossSectionPropertiesM.setCommand(addCmdProp);
		crossSectionPropertiesM.removeListeners();
		crossSectionPropertiesM.addActionListener(this);
		
		menuCrossSection.add(discretizeCrossSectionM);
		discretizeCrossSectionM.setCommand(addCmdD);
		discretizeCrossSectionM.removeListeners();
		discretizeCrossSectionM.addActionListener(this);
		
		menuCrossSection.add(setLimitsM);
		setLimitsM.setCommand(addCmdL);
		setLimitsM.removeListeners();
		setLimitsM.addActionListener(this);
		
		menuCrossSection.add(chooseFacesMaterialM);
		chooseFacesMaterialM.setCommand(addCmdCM);
		chooseFacesMaterialM.removeListeners();
		chooseFacesMaterialM.addActionListener(this);
				
		//menu Settings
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
		// itemDisplay.setCommand(displayCmd);
		itemDisplay.setMnemonic(KeyEvent.VK_S);
		itemDisplay.removeListeners();
		itemDisplay.addActionListener(this);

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
		//itemAll.setCommand(zoomAllCmd);
		itemAll.removeListeners();
		itemAll.addActionListener(this);
		itemAll.setEnabled(false);
		
		menuView.add(itemExtents);
		itemExtents.setCommand(addCmdZE);
		itemExtents.removeListeners();
		itemExtents.addActionListener(this);

		menuView.add(itemLastZoom);
		//itemLastZoom.setCommand(lastZoomCmd);
		itemLastZoom.removeListeners();
		itemLastZoom.addActionListener(this);
		itemLastZoom.setEnabled(false);

		menuView.addSeparator();
		
		menuShowHide.removeAll();
					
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

		menuView.add(itemProjectionXY);
		itemProjectionXY.removeListeners();
		// itemProjectionXY.setCommand(setPlanXYCmd);
		itemProjectionXY.addActionListener(this);
		itemProjectionXY.setEnabled(false);
		
		menuView.add(itemProjectionYZ);
		itemProjectionYZ.removeListeners();
		// itemProjectionYZ.setCommand(setPlanYZCmd);
		itemProjectionYZ.addActionListener(this);
		itemProjectionYZ.setEnabled(false);
		
		menuView.add(itemProjectionXZ);
		itemProjectionXZ.removeListeners();
		// itemProjectionXZ.setCommand(setPlanXZCmd);
		itemProjectionXZ.addActionListener(this);
		itemProjectionXZ.setEnabled(false);
	
		menuView.add(itemPerpectiveSE);
		itemPerpectiveSE.removeListeners();
		// itemPerpectiveSE.setCommand(setPerspectiveSECmd);
		itemPerpectiveSE.addActionListener(this);
		itemPerpectiveSE.setEnabled(false);
		
		menuView.add(itemPerpectiveSW);
		itemPerpectiveSW.removeListeners();
		// itemPerpectiveSW.setCommand(setPerspectiveSWCmd);
		itemPerpectiveSW.addActionListener(this);
		itemPerpectiveSW.setEnabled(false);
		
		menuView.add(itemPerpective);
		itemPerpective.removeListeners();
		// itemPerpective.setCommand(setPerspectiveCmd);
		itemPerpective.addActionListener(this);
		itemPerpective.setEnabled(false);
		
		menuView.addSeparator();

		menuView.add(itemRotationX);
		itemRotationX.removeListeners();
		// itemRotationX.setCommand(setRotationXCmd);
		itemRotationX.addActionListener(this);
		itemRotationX.setEnabled(false);	
		
		menuView.add(itemRotationY);
		itemRotationY.removeListeners();
		// itemRotationY.setCommand(setRotationYCmd);
		itemRotationY.addActionListener(this);
		itemRotationY.setEnabled(false);
		
		menuView.add(itemRotationZ);
		itemRotationZ.removeListeners();
		// itemRotationZ.setCommand(setRotationZCmd);
		itemRotationZ.addActionListener(this);
		itemRotationZ.setEnabled(false);
		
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
		menus.add(menuSettings);
		menus.add(menuView);
		
		this.setStateButtons();
		
		return menus;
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
		open.setToolTipText("Open Model");
		//open.setCommand(openCmd);
		open.removeListeners();
		open.addActionListener(this);
		open.setEnabled(false);

		fileToolBar.add(save);
		setDimensionButtons(save);
		save.setToolTipText("Save Model");
		//save.setCommand(saveFileCmd);
		save.removeListeners();
		save.addActionListener(this);
		save.setEnabled(false);
		
		fileToolBar.add(saveAs);
		setDimensionButtons(saveAs);
		saveAs.setToolTipText("Save Model As");
		//saveAs.setCommand(saveFileAsCmd);
		saveAs.removeListeners();
		saveAs.addActionListener(this);
		saveAs.setEnabled(false);
		
		fileToolBar.addSeparator();

		fileToolBar.add(modelSelectionButton);
		setDimensionButtons(modelSelectionButton);
		modelSelectionButton.setToolTipText("Model Selection");
		//modelSelectionButton.setCommand(modelSelectionCmd);
		modelSelectionButton.removeListeners();
		modelSelectionButton.addActionListener(this);
		modelSelectionButton.setEnabled(false);
		
		northtoolBar.add(setLimitsCommand);
		setDimensionButtons(setLimitsCommand);
		setLimitsCommand.setCommand(addCmdL);
		setLimitsCommand.removeListeners();
		setLimitsCommand.addActionListener(this);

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
		
		northtoolBar.add(changeColor);
		setDimensionButtons(changeColor);
		changeColor.setCommand(addCmdC);
		changeColor.removeListeners();
		changeColor.addActionListener(this);
				
		northtoolBar.add(chooseFacesMaterialCommand);
		setDimensionButtons(chooseFacesMaterialCommand);
		chooseFacesMaterialCommand.setCommand(addCmdCM);
		chooseFacesMaterialCommand.removeListeners();
		chooseFacesMaterialCommand.addActionListener(this);
		
		// Setting drawToolBar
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
		
		mouseDrawToolBar.add(btnDivide);
		setDimensionButtons(btnDivide);
		btnDivide.removeListeners();
		btnDivide.setCommand(cmdDivideEdges);
		btnDivide.addActionListener(this);
		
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
		btnBreakRelative.setEnabled(false);
		
		tbs.add(fileToolBar);
		tbs.add(northtoolBar);
		tbs.add(drawToolBar);
		tbs.add(mouseDrawToolBar);
		tbs.add(modifyToolBar);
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
		zoomIn.setCommand(addCmdZI);
		zoomIn.removeListeners();
		zoomIn.addActionListener(this);

		zoomToolBar.add(zoomOut);
		setDimensionButtons(zoomOut);
		zoomOut.setToolTipText("Zoom Out");
		zoomOut.setCommand(addCmdZO);
		zoomOut.removeListeners();
		zoomOut.addActionListener(this);

		zoomToolBar.add(zoomAll);
		setDimensionButtons(zoomAll);
		zoomAll.setToolTipText("Zoom All");
		//zoomAll.setCommand(addCmdZE);
		zoomAll.removeListeners();
		zoomAll.addActionListener(this);

		zoomToolBar.add(fit);
		setDimensionButtons(fit);
		fit.setToolTipText("Zoom Extents");
		fit.setCommand(addCmdZE);
		fit.removeListeners();
		fit.addActionListener(this);

		zoomToolBar.add(zoomPrevious);
		setDimensionButtons(zoomPrevious);
		zoomPrevious.setToolTipText("Zoom Last");
		//zoomPrevious.setCommand(lastZoomCmd);
		zoomPrevious.removeListeners();
		zoomPrevious.addActionListener(this);
		zoomPrevious.setEnabled(false);
		
		// Setting the PlanBar
		viewToolBar.removeAll();
		viewToolBar.setFloatable(true);

		viewToolBar.add(xyPlanButton);
		setDimensionButtons(xyPlanButton);
		xyPlanButton.setToolTipText("XY");
		//xyPlanButton.setCommand(setPlanXYCmd);
		xyPlanButton.removeListeners();
		xyPlanButton.addActionListener(this);
		xyPlanButton.setEnabled(false);

		viewToolBar.add(yzPlanButton);
		setDimensionButtons(yzPlanButton);
		yzPlanButton.setToolTipText("YZ");
		//yzPlanButton.setCommand(setPlanYZCmd);
		yzPlanButton.removeListeners();
		yzPlanButton.addActionListener(this);
		yzPlanButton.setEnabled(false);

		viewToolBar.add(xzPlanButton);
		setDimensionButtons(xzPlanButton);
		xzPlanButton.setToolTipText("XZ");
		//xzPlanButton.setCommand(setPlanXZCmd);
		xzPlanButton.removeListeners();
		xzPlanButton.addActionListener(this);
		xzPlanButton.setEnabled(false);

		viewToolBar.add(isoSEButton);
		setDimensionButtons(isoSEButton);
		isoSEButton.setToolTipText("Perspective SE");
		//isoSEButton.setCommand(setPerspectiveSECmd);
		isoSEButton.removeListeners();
		isoSEButton.addActionListener(this);
		isoSEButton.setEnabled(false);

		viewToolBar.add(isoSWButton);
		setDimensionButtons(isoSWButton);
		isoSWButton.setToolTipText("Perspective SW");
		//isoSWButton.setCommand(setPerspectiveSWCmd);
		isoSWButton.removeListeners();
		isoSWButton.addActionListener(this);
		isoSWButton.setEnabled(false);

		viewToolBar.add(perspectiveButton);
		setDimensionButtons(perspectiveButton);
		perspectiveButton.setToolTipText("Perspective");
		//perspectiveButton.setCommand(setPerspectiveCmd);
		perspectiveButton.removeListeners();
		perspectiveButton.addActionListener(this);
		perspectiveButton.setEnabled(false);
		
		viewToolBar.add(xRotationButton);
		setDimensionButtons(xRotationButton);
		xRotationButton.setToolTipText("Rotation in X");
		//xRotationButton.setCommand(setRotationXCmd);
		xRotationButton.removeListeners();
		xRotationButton.addActionListener(this);
		xRotationButton.setEnabled(false);
		
		viewToolBar.add(yRotationButton);
		setDimensionButtons(yRotationButton);
		yRotationButton.setToolTipText("Rotation in Y");
		//yRotationButton.setCommand(setRotationYCmd);
		yRotationButton.removeListeners();
		yRotationButton.addActionListener(this);
		yRotationButton.setEnabled(false);

		viewToolBar.add(zRotationButton);
		setDimensionButtons(zRotationButton);
		zRotationButton.setToolTipText("Rotation in Z");
		//zRotationButton.setCommand(setRotationZCmd);
		zRotationButton.removeListeners();
		zRotationButton.addActionListener(this);
		zRotationButton.setEnabled(false);

		// Setting tool bar
		mouseToolBar.removeAll();
		mouseToolBar.setFloatable(true);

		mouseToolBar.add(scaleButton);
		setDimensionButtons(scaleButton);
		scaleButton.setToolTipText("Scale");
		//scaleButton.setCommand(setScaleMouseCmd);
		scaleButton.removeListeners();
		scaleButton.addActionListener(this);
		scaleButton.setEnabled(false);

		mouseToolBar.add(spinButton);
		setDimensionButtons(spinButton);
		spinButton.setToolTipText("Spin");
		//spinButton.setCommand(setSpinMouseCmd);
		spinButton.removeListeners();
		spinButton.addActionListener(this);
		spinButton.setEnabled(false);
		
		mouseToolBar.add(rotationButton);
		setDimensionButtons(rotationButton);
		rotationButton.setToolTipText("Rotate");
		//rotationButton.setCommand(setRotationMouseCmd);
		rotationButton.removeListeners();
		rotationButton.addActionListener(this);
		rotationButton.setEnabled(false);
		
		mouseToolBar.add(moveButton);
		setDimensionButtons(moveButton);
		moveButton.setToolTipText("Move");
		//moveButton.setCommand(setMoveMouseCmd);
		moveButton.removeListeners();
		moveButton.addActionListener(this);
		moveButton.setEnabled(false);
		
		tbs.add(zoomToolBar);
		tbs.add(viewToolBar);
		tbs.add(mouseToolBar);

		return tbs;
	}

	/** {@inheritDoc} */
	public ArrayList<JToolBar> getWestToolBarList() {
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();
		
		selectToolBar.removeAll();
		selectToolBar.setFloatable(true);
		
		selectToolBar.add(selectWindowButton);
		setDimensionButtons(selectWindowButton);
		selectWindowButton.setToolTipText("Select what's inside the window");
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
		setDimensionButtons(vertexSelectButton);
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
					
		//Show tool bar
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
			bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichCrossSection", currentLocale);
			
			this.setTitle(bundle.getString("INSANECrossSectionTitle") + InsaneProperties.getVersion());
			
			//menu draw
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
			
			//MenuCrossSection
			menuCrossSection.setText(bundle.getString("menuCrossSection"));
			changeColorM.setText(bundle.getString("textChangeColorM"));
			crossSectionPropertiesM.setText(bundle.getString("textCrossSectionpropertiesM"));
			discretizeCrossSectionM.setText(bundle.getString("textDiscretizeCrossSectionM"));
			setLimitsM.setText(bundle.getString("textSetLimitsM"));
			chooseFacesMaterialM.setText(bundle.getString("toolTipChooseFacesMaterial"));
			
			// menu Select
			menuSelect.setText(bundle.getString("selectToolBarName"));
			selectButtonM.setText(bundle.getString("toolTipSelect"));
			vertexSelectButtonM.setText(bundle.getString("toolTipSelectVertex"));
			edgeSelectButtonM.setText(bundle.getString("toolTipSelectEdge"));
			faceSelectButtonM.setText(bundle.getString("toolTipSelectFace"));
			allVerticesSelectButtonM.setText(bundle.getString("toolTipAllVerticesSelect"));
			allEdgesSelectButtonM.setText(bundle.getString("toolTipAllEdgesSelect"));
			allFacesSelectButtonM.setText(bundle.getString("toolTipAllFacesSelect"));
			clearSelectionButtonM.setText(bundle.getString("toolTipClearSelection"));
			btnDeleteM.setText(bundle.getString("toolTipDelete"));
			
			// Menu Settings
			menuSettings.setText(bundle.getString("uiMenuSettings"));
			itemGenSettings.setText(bundle.getString("uiItemGenSettings"));
			itemLimitsSettings.setText(bundle.getString("uiItemLimitsSettings"));
			itemFaceSettings.setText(bundle.getString("uiItemFaceSettings"));
			itemEdgesSettings.setText(bundle.getString("uiItemEdgeSettings"));
			itemVertexSettings.setText(bundle.getString("uiItemVertexSettings"));
			itemScaleColorsSettings.setText(bundle.getString("uiItemScaleColorsSettings"));
			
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
							
			// Select Tool Bar
			selectToolBar.setName(bundle.getString("selectToolBarName"));
			selectButton.setToolTipText(bundle.getString("toolTipSelect"));
			vertexSelectButton.setToolTipText(bundle.getString("toolTipSelectVertex"));
			edgeSelectButton.setToolTipText(bundle.getString("toolTipSelectEdge"));
			faceSelectButton.setToolTipText(bundle.getString("toolTipSelectFace"));
			allVerticesSelectButton.setToolTipText(bundle.getString("toolTipAllVerticesSelect"));
			allEdgesSelectButton.setToolTipText(bundle.getString("toolTipAllEdgesSelect"));
			vertexSelectButton.setToolTipText(bundle.getString("toolTipAllFacesSelect"));
			clearSelectionButton.setToolTipText(bundle.getString("toolTipClearSelection"));
			btnDelete.setToolTipText(bundle.getString("toolTipDelete"));

			//northToolbar
			setLimitsCommand.setToolTipText(bundle.getString("toolTipSetLimits"));
			crossSectionPropertiesCommand.setToolTipText(bundle.getString("toolTipCrossSectionproperties"));
			discretizeCrossSectionCommand.setToolTipText(bundle.getString("toolTipDiscretizeCrossSection"));
			changeColor.setToolTipText(bundle.getString("toolTipChangeColor"));
			chooseFacesMaterialCommand.setToolTipText(bundle.getString("toolTipChooseFacesMaterial"));
			
			//drawToolBar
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
			// zoomToolBar.setName(bundle.getString("zoomToolBarName"));
			redraw.setToolTipText(bundle.getString("toolTipRedraw"));
			zoom.setToolTipText(bundle.getString("toolTipZoomWindow"));
			zoomIn.setToolTipText(bundle.getString("toolTipZoomIn"));
			zoomOut.setToolTipText(bundle.getString("toolTipZoomOut"));
			zoomAll.setToolTipText(bundle.getString("toolTipZoomAll"));
			fit.setToolTipText(bundle.getString("toolTipFit"));
			zoomPrevious.setToolTipText(bundle.getString("toolTipZoomPrevious"));
			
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
			
			// Setting tool bar
			// mouseToolBar.setName(bundle.getString("mouseToolBar"));
			scaleButton.setToolTipText(bundle.getString("toolTipScale"));
			spinButton.setToolTipText(bundle.getString("toolTipSpin"));
			rotationButton.setToolTipText(bundle.getString("toolTipRotate"));
			moveButton.setToolTipText(bundle.getString("toolTipMove"));
			
	}

	/**
	 * Adds a Command to the undoList.
	 * @param cmd a the desired command
	 */
	public void addToUndo(Command cmd) {

	}

	/**
	 * Adds a Command to the redoList.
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
	 * @param x The first "X" coordinate.
	 * @param y The second "Y" coordinate.
	 */
	public void setCoord(String x, String y) {
		InsaneInterface owner = ((InsaneInterface) this.getOwner());
		owner.setCoord("", "", "");
	}

	/**
	 * Sets the Status Bar message.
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

	/** Method which executes the desired action to each command. 
	 * @param evt the event
	 * */
	@Override
	public void actionPerformed(ActionEvent evt) {
		
		
			if (showEdgesM.isSelected()) {
				showFacesM.setSelected(false);
				showVerticesM.setSelected(false);
				showAllM.setSelected(false);
				showDefaultM.setSelected(false);
			}
			
			if (showFacesM.isSelected()) {
				showEdgesM.setSelected(false);
				showVerticesM.setSelected(false);
				showAllM.setSelected(false);
				showDefaultM.setSelected(false);
			}
			
			if (showVerticesM.isSelected()) {
				showEdgesM.setSelected(false);
				showFacesM.setSelected(false);
				showAllM.setSelected(false);
				showDefaultM.setSelected(false);
			}
			
			if (showAllM.isSelected()) {
				showEdgesM.setSelected(false);
				showFacesM.setSelected(false);
				showVerticesM.setSelected(false);
				showDefaultM.setSelected(false);
			}
			
			if (showDefaultM.isSelected()) {
				showEdgesM.setSelected(false);
				showFacesM.setSelected(false);
				showVerticesM.setSelected(false);
				showAllM.setSelected(false);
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
	 * @param btn the CdmButton
	 */
	private void setDimensionButtons(CmdButton btn) {
		Dimension dim = new Dimension(40, 30);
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

} // end of this class
