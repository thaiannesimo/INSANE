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

package br.ufmg.dees.insane.ui.rich.geoJOGL;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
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

import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.InsaneProperties;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.CommandHolder;
import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.CmdButton;
import br.ufmg.dees.insane.commons.view.CmdMenu;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
//import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.command.AxisSettingsCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.BreakEdgeAtIntersectionCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.BreakEdgeRelativeCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.BreakEdgeUsingVertexCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.CancelCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ColorSettingsCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.CopyObjectsCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.DivideEdgesCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.DrawArcCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.DrawBuildedUpBeamCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.DrawBuildedUpFrameCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.DrawBuildedUpGridCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.DrawBuildedUpTrussCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.DrawCircleCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.DrawCubicCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.DrawEdgeCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.DrawFaceRecCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.DrawFrameCylindricalShellCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.DrawFramePlaneShellCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.DrawFrameSectionCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.DrawFrameSlabCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.DrawFrameSphericalDomeCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.DrawFrameWallCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.DrawMultilineCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.DrawQuadCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.DrawRectangleCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.DrawVertexCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.DrawingAreaSetttingsCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.HideSelectionCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.JoinEdgesCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.LastZoomCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ListElementsCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.MirrorObjectCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.MoveEdgeCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.MoveObjectsCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.MoveVertexCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ObjectsInfoCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.OffsetObjectCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.RedrawCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.RemoveObjectsCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.RotateObjectCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ScaleObjectCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SelectAllCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SelectAllEdgesCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SelectAllVerticesCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SelectByNameCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SelectClearCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SelectCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SelectLineCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SelectMouseCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SelectWindowCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SetMoveMouseCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SetMoveWheelCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SetPerspectiveSECommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SetPerspectiveSWCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SetPlanXYCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SetPlanXZCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SetPlanYZCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SetRotationMouseCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SetRotationXCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SetRotationYCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SetRotationZCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SetSelectEdgeCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SetSelectFaceCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SetSelectVertexCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SettingsCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ShowAllCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ShowDistanceBetweenVerticesCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ShowSelectionCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ZoomAllCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ZoomCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ZoomExtentsCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ZoomInJOGLCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ZoomOutJOGLCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ZoomWheelCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.ControllerJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.ViewStateJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.ui.rich.geoJOGL.controller.GeoJOGLPrepController;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLView;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.command.OpenGeoCommand;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.command.SaveFileAsGeoCommand;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.command.SaveFileGeoCommand;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

public class FramedStaticLinearInternalInterfaceGeoJOGL extends InternalInterfaceGeoJOGL implements InternalFrameListener{

	private static final long 	serialVersionUID		= 1L;
	private Locale				currentLocale;

	private IView	 			view					= new GeoJOGLView(this);
	private InsaneProperties 	properties				= new InsaneProperties();
	private JPanel 				drawArea				= new JPanel();
	private ArrayList<Command> 	undoList				= new ArrayList<Command>();
	
	private NumberFormat 		numberFormat;
	
	private static DecimalField	dcfAngIncr				= new DecimalField();

	// File Commands
	private Command				cmdOpen					=  new OpenGeoCommand(this);
	private Command				cmdSaveFile				=  new SaveFileGeoCommand(this);
	private Command				cmdSaveFileAs			=  new SaveFileAsGeoCommand(this);
	private Command				cmdClose;				//= new CloseCommand(this);
	private Command				cmdExit;				//= new ExitCommand(this);
	private Command				cmdNewModel;			//= new NewGeoModelCommand((InsaneInterface) this.getOwner());

	// Windows Commands
	private Command				cmdTileView;			//= new TileViewCommand(this);
	private Command				cmdCascadeView;			//= new CascadeViewCommand(this);
	private Command				cmdAddView;				//= new NewViewCommand(this);
	private Command				cmdModelView;			//= new GeoModelListCommand(this);

	// View Commands
	private Command				cmdPan					= new SetMoveMouseCommandJOGL(this);
	private Command				cmdZoom					= new ZoomCommand(this);
	private Command				cmdZoomIn				= new ZoomInJOGLCommand(this);
	private Command				cmdZoomOut				= new ZoomOutJOGLCommand(this);
	private Command				cmdZoomFit				= new ZoomExtentsCommandJOGL(this);
	private Command				cmdZoomAll				= new ZoomAllCommand(this);
	private Command				cmdLastZoom				= new LastZoomCommand(this);
	private Command				cmdRedraw				= new RedrawCommandJOGL(this);
	private Command				cmdSetPlanXY			= new SetPlanXYCommandJOGL(this);
	private Command				cmdSetPlanXZ			= new SetPlanXZCommandJOGL(this);
	private Command				cmdSetPlanYZ			= new SetPlanYZCommandJOGL(this);
	private Command				cmdRotationX			= new SetRotationXCommandJOGL(this);
	private Command				cmdRotationY			= new SetRotationYCommandJOGL(this);
	private Command				cmdRotationZ			= new SetRotationZCommandJOGL(this);
	private Command				cmdPerspectiveSE		= new SetPerspectiveSECommandJOGL(this);
	private Command				cmdPerspectiveSW		= new SetPerspectiveSWCommandJOGL(this);
	private Command				cmdShowSelected			= new ShowSelectionCommand(this);
	private Command				cmdHideSelected			= new HideSelectionCommand(this);
	private Command				cmdShowAll				= new ShowAllCommand(this);
	private Command				setScaleMouseCmd;		//= new SetScaleMouseCommand(this);
	private Command				setRotationMouseCmd		= new SetRotationMouseCommandJOGL(this);
	private Command				setSpinMouseCmd;		//= new SetSpinMouseCommandJOGL(this);

	// Modify Commands
	private Command				cmdCancel				= new CancelCommandJOGL(this);
	private Command				cmdCopyObj				= new CopyObjectsCommand(this);
	private Command				cmdMoveObj				= new MoveObjectsCommand(this);
	private Command				cmdMirror				= new MirrorObjectCommand(this);
	private Command				cmdRotate				= new RotateObjectCommand(this);
	private Command				cmdScale				= new ScaleObjectCommand(this);
	private Command 			cmdDelete 				= new RemoveObjectsCommand(this);
	private Command				cmdDistance				= new ShowDistanceBetweenVerticesCommand(this);
	private Command				cmdOffset				= new OffsetObjectCommand(this);
	private Command				cmdMoveEdge				= new MoveEdgeCommand(this);
	private Command				cmdMoveVertex			= new MoveVertexCommand(this);
	private Command				cmdBreakAt				= new BreakEdgeUsingVertexCommand(this);
	private Command				cmdBreakRelative		= new BreakEdgeRelativeCommand(this);
	private Command				cmdBreakAtLineInters	= new BreakEdgeAtIntersectionCommand(this);
	private Command				cmdJoinFrames			= new JoinEdgesCommand(this);
	private Command				cmdDivideFrames			= new DivideEdgesCommand(this);
	//private Command				cmdMakeHole				= new MakePolygonalHoleCommand(this);
	//private Command				cmdMakeCircularHole		= new MakeCircularHoleCommand(this);
	//private Command				cmdMakeRetangularHole	= new MakeRectangularHoleCommand(this);
	//private Command				cmdRemoveHole			= new RemoveHoleCommand(this);

	// Draw Commands
	private Command				cmdDrawMultiline		= new DrawMultilineCommand(this);
	private Command				cmdDrawEdge				= new DrawEdgeCommand(this);
	private Command				cmdDrawVertex			= new DrawVertexCommand(this);
	//private Command				cmdDrawRegion			= new DrawRegionCommand(this);
	private Command				cmdDrawRectangularFace	= new DrawFaceRecCommand(this);
	//private Command				cmdDrawCircularFace		= new DrawFaceCirCommand(this);
	private Command				cmdDrawRectangle		= new DrawRectangleCommand(this);
	private Command				cmdDrawQuadCurve		= new DrawQuadCommand(this);
	private Command				cmdDrawCubicCurve		= new DrawCubicCommand(this);
	private Command				cmdDrawCircle			= new DrawCircleCommand(this);
	private Command				cmdDrawArc				= new DrawArcCommand(this);

	private Command cmdDrawFWall            = new DrawFrameWallCommand(this); 
	private Command cmdDrawFSlab            = new DrawFrameSlabCommand(this);
	private Command cmdDrawFSphericalDome   = new DrawFrameSphericalDomeCommand(this);
	private Command cmdDrawFPlaneShell      = new DrawFramePlaneShellCommand(this);
	private Command cmdDrawFCylindricalShell= new DrawFrameCylindricalShellCommand(this);
	private Command cmdDrawFSection         = new DrawFrameSectionCommand(this);
	
	// Settings Commands
	private Command				cmdSettings				= new SettingsCommand(this, true);
	private Command				cmdDrawingAreaSettings	= new DrawingAreaSetttingsCommand(this);
	private Command				cmdGridSettings;		//= new GridSettingsCommand(this);
	private Command				cmdAxisSettings		    = new AxisSettingsCommand(this);
	private Command				cmdColorsSettings		= new ColorSettingsCommand(this);

	// Select Commands
	private Command				cmdSelectObj			= new SelectMouseCommandJOGL(this);
	private Command				cmdSelectByLine			= new SelectLineCommand(this);
	private Command				cmdSelectByWindow		= new SelectWindowCommand(this);
	private Command				cmdSelectAll			= new SelectAllCommand(this);
	//private Command				cmdSelectAllFaces		= new SelectAllFacesCommand(this);
	private Command				cmdSelectAllEdges		= new SelectAllEdgesCommand(this);
	private Command				cmdSelectAllVertex		= new SelectAllVerticesCommand(this);
	private Command				cmdSelectClear			= new SelectClearCommand(this);
	private Command				cmdSelectOnlyVertex		= new SetSelectVertexCommand(this);
	private Command				cmdSelectOnlyEdges		= new SetSelectEdgeCommand(this);
	private Command				cmdSelectOnlyFaces		= new SetSelectFaceCommand(this);
	private Command				cmdSelectByName			= new SelectByNameCommand(this);

	// Inquiry Commands
	private Command				cmdListElements			= new ListElementsCommand(this);
	private Command 			cmdObjectsInfo			= new ObjectsInfoCommand(this);

	//Builded-Up Structures Commands
	private Command             cmdBuildUpBeam          = new DrawBuildedUpBeamCommand(this);
	private Command             cmdBuildUpFrame         = new DrawBuildedUpFrameCommand(this);
	private Command             cmdBuildUpGrid          = new DrawBuildedUpGridCommand(this);
	private Command             cmdBuildUpTruss         = new DrawBuildedUpTrussCommand(this);
	
	// WorkPlane Command
//	private Command 			cmdWorkPlane; 			//= new SetWorkPlaneCommand(this);

	// Help Command
//	private Command 			cmdOpenHelp; 			//= new OpenHelpCommand();

// ****************************************************************************
// Menu Itens
// ****************************************************************************

	// Menu Modify
	private static JMenu		menuModify				= new JMenu();
	private static CmdMenu		itemDelete				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Delete16.gif")));
	private static CmdMenu		itemOffset				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Offset.gif")));
	private static CmdMenu		itemMoveObj				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Move16.gif")));
	private static CmdMenu		itemCopyObj				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CopyObj16.gif")));
	private static CmdMenu		itemMoveEdge			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MoveEdge.gif")));
	private static CmdMenu		itemMoveVertex			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MoveVertex.gif")));
	private static CmdMenu		itemStretch				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Stretch.gif")));
	private static CmdMenu		itemJoinFrames			= new CmdMenu();
	private static CmdMenu		itemDivide				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Divide16.gif")));
	private static CmdMenu		itemMirror				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Mirror.gif")));
	private static CmdMenu		itemRotate				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Rotate16.gif")));
	private static CmdMenu		itemScale				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Scale16.gif")));
	//private static CmdMenu		itemMakeRegion			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MakeFace.gif")));

	//private static CmdMenu		itemMakeHole			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/HolePoly.gif")));
	//private static CmdMenu		itemMakeHoleRet			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Hole.gif")));
	//private static CmdMenu		itemMakeHoleCir			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/HoleCir.gif")));
	//private static CmdMenu		itemRemoveHole			= new CmdMenu();

	// Menu Inquiry
	private static JMenu		menuInquiry				= new JMenu();
	private static CmdMenu		itemObjectInfo		    = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Information24.gif")));
	private static CmdMenu		itemDist				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Distance.gif")));
	private static CmdMenu		itemListElements		= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Report16.gif")));

	// Menu Break
	private static JMenu		menuBreak				= new JMenu();
	private static CmdMenu		itemBreakAt				= new CmdMenu();
	private static CmdMenu		itemBreakRelative		= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Break16.gif")));
	private static CmdMenu		itemBreakAtLineInters	= new CmdMenu();

	// Menu Window
	private static JMenu		menuWindow				= new JMenu();
	private static CmdMenu		itemCascade				= new CmdMenu();
	private static CmdMenu		itemTile				= new CmdMenu();
	private static CmdMenu		itemHelp				= new CmdMenu();

	// Menu Settings
	private static JMenu		menuSettings			= new JMenu();
	private static CmdMenu		itemToolBars			= new CmdMenu();
	private static CmdMenu		itemShowAxis			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/AxisXYZ.gif")));
	private static CmdMenu		itemGrid				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LimitsSettings.gif")));
	private static CmdMenu		itemLimits				= new CmdMenu();
	private static CmdMenu		itemVEF					= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SettingsVEF.gif")));
	private static CmdMenu		itemColors				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Colors16.gif")));
	private static CmdMenu		itemLockZ				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LockZ.gif")));

	// Menu Draw
	private static JMenu		menuDraw				= new JMenu();
	private static CmdMenu		itemDrawVertex			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Point16.gif")));
	private static CmdMenu		itemDrawEdge			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Line16.gif")));
	private static CmdMenu		itemDrawFaceR			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Face.gif")));
	//private static CmdMenu		itemDrawFaceC			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CircleS16.gif")));
	private static CmdMenu		itemMultiline			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Polyline16.gif")));
	private static CmdMenu		itemRectangle			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Rectangle.gif")));
	private static CmdMenu		itemQuad				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Quad16.gif")));
	private static CmdMenu		itemCubic				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Cubic16.gif")));
	private static CmdMenu		itemDrawCircle			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Circle.gif")));
	private static CmdMenu		itemDrawArc				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ArcCSE.gif")));
	private static CmdMenu		itemDrawBeam			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/VigaCont16.gif")));
	private static CmdMenu		itemDrawFrame			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Frame.gif")));
	private static CmdMenu		itemDrawGrid			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Grid16.gif")));
	private static CmdMenu      itemDrawTruss           = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Frame16.gif")));

	private static CmdMenu      itemDrawFWall           = new CmdMenu();
	private static CmdMenu      itemDrawFSlab           = new CmdMenu();
	private static CmdMenu      itemDrawFSphericalDome  = new CmdMenu();
	private static CmdMenu      itemDrawFPlaneShell     = new CmdMenu();
	private static CmdMenu      itemDrawFCyShell        = new CmdMenu();
	private static CmdMenu      itemDrawFSection        = new CmdMenu();
	
	// Menu Edit
	private static JMenu		menuEdit				= new JMenu();
	private static CmdMenu		itemUndo				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Undo16.gif")));
	private static CmdMenu		itemRedo				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redo16.gif")));
	private static CmdMenu		itemCut					= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Cut16.gif")));
	private static CmdMenu		itemCopy				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Copy16.gif")));
	private static CmdMenu		itemPaste				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Paste16.gif")));
	private static CmdMenu		itemCancel				= new CmdMenu();

	// Menu Select
	private static JMenu		menuSelect				= new JMenu();
	private static CmdMenu		itemSelect				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Selection.gif")));
	private static CmdMenu		itemSelectByLine		= new CmdMenu();
	private static CmdMenu		itemSelectByWindow		= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionWindow.gif")));
	private static CmdMenu		itemSelectByName		= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectAllText16.gif")));
	//private static CmdMenu		itemSelAllFaces			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionAllF16.gif")));
	private static CmdMenu		itemSelAllEdges			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionAllE16.gif")));
	private static CmdMenu		itemSelAllVertex		= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionAllV16.gif")));
	private static CmdMenu		itemSelectAll			= new CmdMenu();
	private static CmdMenu		itemDeSelectAll			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionClear16.gif")));

	// Menu View
	private static JMenu		menuView				= new JMenu();
	private static CmdMenu		itemAddView				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/AddView16.gif")));
	private static CmdMenu		itemViews				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MdlView.gif")));
	private static CmdMenu		itemShowSelected		= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowSelection.gif")));
	private static CmdMenu		itemHideSelected		= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/HideSelection.gif")));
	private static CmdMenu		itemShowAll				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowAll.gif")));

	private static CmdMenu		itemWindow				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Zoom16.gif")));
	private static CmdMenu		itemZoomIn				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomIn16.gif")));
	private static CmdMenu		itemZoomOut				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomOut16.gif")));
	private static CmdMenu		itemExtents				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomExtents16.gif")));
	private static CmdMenu		itemAll					= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomAll16.gif")));
	private static CmdMenu		itemLastZoom			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomPrevious16.gif")));
	private static CmdMenu		itemRedraw				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redraw16.gif")));
	private static CmdMenu		itemPan					= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PanOpenIcon.gif")));
	private static CmdMenu		itemViewScale			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ScaleIcon.gif")));
	private static CmdMenu		itemSpin				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SpinIcon.gif")));
	private static CmdMenu		itemRotation			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateIcon.gif")));
	private static CmdMenu		itemXYPlan				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-XY.gif")));
	private static CmdMenu		itemXZPlan				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-XZ.gif")));
	private static CmdMenu		itemYZPlan				= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-YZ.gif")));
	private static CmdMenu		itemPerspectSE			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Iso-SE.gif")));
	private static CmdMenu		itemPerspectSW			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Iso-SW.gif")));
	private static CmdMenu		itemRotationX			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateX.gif")));
	private static CmdMenu		itemRotationY			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateY.gif")));
	private static CmdMenu		itemRotationZ			= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateZ.gif")));

// ****************************************************************************
// ToolBars
// ****************************************************************************

	// ToolBar File
	private static JToolBar		fileToolBar				= new JToolBar();
	private static CmdButton	btnNewMdl				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/New16.gif")));
	private static CmdButton	btnOpen					= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Open16.gif")));
	private static CmdButton	btnSave					= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Save16.gif")));
	private static CmdButton	btnSaveAs				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SaveAs16.gif")));

	// ToolBar Zoom
	private static JToolBar		zoomToolBar				= new JToolBar();
	private static CmdButton	btnZoomExtents			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomExtents16.gif")));
	private static CmdButton	btnZoom					= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Zoom16.gif")));
	private static CmdButton	btnZoomIn				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomIn16.gif")));
	private static CmdButton	btnZoomOut				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomOut16.gif")));
	private static CmdButton	btnZoomAll				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomAll16.gif")));
	private static CmdButton	btnZoomPrevious			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomPrevious16.gif")));
	private static CmdButton	btnRedraw				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redraw16.gif")));

	// ToolBar Mouse Motion
	private static JToolBar		mouseToolBar			= new JToolBar("MouseMotion");
	private static CmdButton	btnPan					= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PanOpenIcon.gif")));
	private static CmdButton	btnScaleView			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ScaleIcon.gif")));
	private static CmdButton	btnSpin					= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SpinIcon.gif")));
	private static CmdButton	btnRotation				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateIcon.gif")));

	// ToolBar View
	private static JToolBar		viewToolBar				= new JToolBar();
	private static CmdButton	btnAddView				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/AddView16.gif")));
	private static CmdButton	btnMdlViews				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MdlView.gif")));
	private static CmdButton	btnXY					= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-XY.gif")));
	private static CmdButton	btnXZ					= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-XZ.gif")));
	private static CmdButton	btnYZ					= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-YZ.gif")));
	private static CmdButton	btnIsoSE				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Iso-SE.gif")));
	private static CmdButton	btnIsoSW				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Iso-SW.gif")));
	private static CmdButton	btnRotationX			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateX.gif")));
	private static CmdButton	btnRotationY			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateY.gif")));
	private static CmdButton	btnRotationZ			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateZ.gif")));

	// ToolBar Draw
	private static JToolBar		drawToolBar				= new JToolBar();
	private static CmdButton	btnVertex				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Point16.gif")));
	private static CmdButton	btnEdge					= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Line16.gif")));
	private static CmdButton	btnMultiline			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Polyline16.gif")));
	private static CmdButton	btnFaceR				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Face.gif")));
	//private static CmdButton	btnFaceC				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CircleS16.gif")));
	private static CmdButton	btnRectangle			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Rectangle.gif")));
	//private static CmdButton	btnRegion				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MakeFace.gif")));
	private static CmdButton	btnQuadCurve			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Quad16.gif")));
	private static CmdButton	btnCubicCurve			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Cubic16.gif")));
	private static CmdButton	btnCircle				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Circle.gif")));
	private static CmdButton	btnArc					= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ArcCSE.gif")));

	// ToolBar Select
	private static JToolBar		selectToolBar			= new JToolBar();
	private static CmdButton	btnSelect				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Selection.gif")));
	private static CmdButton	btnSelectVertex			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionV16.gif")));
	private static CmdButton	btnSelectEdge			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionE16.gif")));
	private static CmdButton	btnSelectFace			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionF16.gif")));
	private static CmdButton	btnSelectClear			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionClear16.gif")));

	// ToolBar Modify
	private static JToolBar		modifyToolBar			= new JToolBar();
	private static CmdButton	btnDelete				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Delete16.gif")));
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
	private static CmdButton	btnUndo					= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Undo16.gif")));
	private static CmdButton	btnRedo					= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redo16.gif")));
	private static CmdButton	btnParalela				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Offset.gif")));
	//private static CmdButton	btnMakeHole				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Hole.gif")));

	// ToolBar Inquiry
	private static JToolBar		inquiryToolBar			= new JToolBar();
	private static CmdButton	btnDistance				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Distance.gif")));
	private static CmdButton	btnObjectInfo			= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Information24.gif")));

	// ToolBar Settings
	private static JToolBar		settingsToolBar			= new JToolBar();
	private static CmdButton	btnAxis					= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/AxisXYZ.gif")));
	private static CmdButton	btnVEF					= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SettingsVEF.gif")));
	private static CmdButton	btnColors				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Colors16.gif")));
	private static CmdButton	btnLockZ				= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LockZ.gif")));

	// ToolBar WorkPlane
	private static JToolBar		workPlaneToolBar		= new JToolBar();
//	private static CmdButton	btnWorkPlane			= new CmdButton("Plano XY - Z = 0.00");

	// ToolBar Show
	private static JToolBar		showElemToolBar			= new JToolBar();
	private static CmdButton 	btnShowSelected 	    = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowSelection.gif")));
	private static CmdButton 	btnShowAll         		= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ShowAll.gif")));
	private static CmdButton 	btnHideSelected    		= new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/HideSelection.gif")));
	
	//ToolBar BuildedUp Structures
	private static JToolBar     buildUpStructures       = new JToolBar();
	private static CmdButton    btnBuildUpFrame         = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Frame.gif"))); 
	private static CmdButton    btnBuildUpGrid          = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Grid16.gif")));
	private static CmdButton    btnBuildUpBeam          = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/VigaCont16.gif")));
	private static CmdButton    btnBuildUpTruss         = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Frame16.gif")));
	
	
	private static CmdButton    btnFWall                = new CmdButton();
	private static CmdButton    btnFSlab                = new CmdButton();
	private static CmdButton    btnFSphericalDome       = new CmdButton();
	private static CmdButton    btnFPlaneShell          = new CmdButton();
	private static CmdButton    btnFCylindricalShell    = new CmdButton();
	private static CmdButton    btnFSection             = new CmdButton();
	
//	private static CmdButton cut = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Cut16.gif")));
//	private static CmdButton copy = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Copy16.gif")));
//	private static CmdButton paste = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Paste16.gif")));
	
	/**
	 * The constructor.
	 */
	public FramedStaticLinearInternalInterfaceGeoJOGL() {
		try {
			init();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 *  It's called by the constructor. <br>
	 *  Sets Panels, components and provides a window listener.
	 *  @throws Exception an exception
	 */
	private void init() throws Exception {
		setUpFormat();
		this.setTitle("INSANE Geometry " + InsaneProperties.getVersion());
		this.setFonts();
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
		
		((GeoJOGLPrepController) ((GeoJOGLView) this.view).getControllerJOGL()).init();
		((GeoJOGLView) this.view).getViewStateJOGL().setLimits(((GeoJOGLView) this.view).getViewStateJOGL().getWidth(), ((GeoJOGLView) this.view).getViewStateJOGL().getHeight(), ((GeoJOGLView) this.view).getViewStateJOGL().getWidth() * 9);
		
		double[] initialLimits = new double[6];
		
		initialLimits[0] =  (((GeoJOGLView) this.view).getViewStateJOGL().getLimits())[0];
		initialLimits[1] =  (((GeoJOGLView) this.view).getViewStateJOGL().getLimits())[1];
		initialLimits[2] =  (((GeoJOGLView) this.view).getViewStateJOGL().getLimits())[2];
		initialLimits[3] =  (((GeoJOGLView) this.view).getViewStateJOGL().getLimits())[3];
		initialLimits[4] =  (((GeoJOGLView) this.view).getViewStateJOGL().getLimits())[4];
		initialLimits[5] =  (((GeoJOGLView) this.view).getViewStateJOGL().getLimits())[5];
		
		((GeoJOGLView) this.view).getViewStateJOGL().setFirstLimits(initialLimits);		
				
		((GeoJOGLView) this.view).getViewStateJOGL().getPreviousLimits().add(initialLimits); 
		
		((GeoJOGLView) this.view).getDrawingAreaJOGL().setView((GeoJOGLView) view);
		((GeoJOGLView) this.view).getDrawingAreaJOGL().setLimits(((GeoJOGLView) this.view).getViewStateJOGL().getWidth(), ((GeoJOGLView) this.view).getViewStateJOGL().getHeight(), ((GeoJOGLView) this.view).getViewStateJOGL().getWidth() * 2);
		
		((GeoJOGLView) this.view).getDrawingAreaJOGL().setWheelCommand(new ZoomWheelCommand(this));
		((GeoJOGLView) this.view).getDrawingAreaJOGL().setWheelMousePressedCommand(new SetMoveWheelCommandJOGL(this));
		//((GeoJOGLView) this.view).getDrawingAreaJOGL().setGridOn(true);
		//((GeoJOGLView) this.view).getDrawingAreaJOGL().setSnapOn(true);
		
	}

	public HalfEdgeDataStructure getModel(){	
		
		HalfEdgeDataStructure dataStructure;
		dataStructure = ((ControllerJOGL) ((IViewJOGL) this.getView()).getControllerJOGL()).getDataStructure();
		return dataStructure;
	}
	
	/**
	 * Sets the Geometry Model to this Internal Interface.
	 * @param dataStructure the half-edge data structure
	 */
	public void setModel(HalfEdgeDataStructure dataStructure) {
		((GeoJOGLView) this.view).getControllerJOGL().setDataStructure(dataStructure);
		((GeoJOGLView) this.view).getControllerJOGL().init();
		((GeoJOGLView) this.view).getControllerJOGL().compose();
	}
	
	/** {@inheritDoc} */
	public int getModule() {
		return InsaneConstants.MODULE_GEOMETRY;
	}

	/** {@inheritDoc} */
	public InsaneProperties getProperties() {
		return properties;
	}

	/** {@inheritDoc} */
	public ArrayList<JMenu> getMenuList() {
		ArrayList<JMenu> menus = new ArrayList<JMenu>();
		menus.add(getMenuEdit());
		menus.add(getMenuView());
		menus.add(getMenuSelect());
		menus.add(getMenuSettings());
		menus.add(getMenuDraw());
		menus.add(getMenuModify());
		menus.add(getMenuWindow());

		((DrawingAreaJOGL) ((GeoJOGLView) this.view).getDrawingAreaJOGL()).removeAllCommands();
		this.setMenuFile();
		this.setStateButtons();

		return menus;
	}

	/** {@inheritDoc} */
	public ArrayList<JToolBar> getNorthToolBarList() {
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();
		tbs.add(getToolBarFile());
		tbs.add(getToolBarSettings());
		tbs.add(getToolBarDraw());
		tbs.add(getToolBarBuildedUpStructures());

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
		tbs.add(getToolBarShowElement());
		return tbs;
	}

	/** Makes the File menu with its components. */
	private void setMenuFile() {
		InsaneInterface frame = (InsaneInterface) this.getOwner();
		frame.getItemSave().setCommand(cmdSaveFile);
		frame.getItemSaveAs().setCommand(cmdSaveFileAs);
		frame.getItemClose().setCommand(cmdClose);
		frame.getItemExit().setCommand(cmdExit);
		frame.getItemOpenGeometry().setCommand(cmdOpen);
	}

	/** {@inheritDoc} */
	public void setAllLabels(Locale currentLoc) {
		this.currentLocale = currentLoc;
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", currentLocale);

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

		/*itemMakeHole.setText(bundle.getString("uiMakeHole"));
		btnMakeHole.setToolTipText(bundle.getString("uiMakeHole"));

		itemMakeHoleCir.setText(bundle.getString("uiMakeHoleCir"));
		itemMakeHoleRet.setText(bundle.getString("uiMakeHoleRet"));
		itemRemoveHole.setText(bundle.getString("uiRemoveHole"));

		itemMakeRegion.setText(bundle.getString("uiRegion"));
		btnRegion.setToolTipText(bundle.getString("uiRegion"));*/

		itemDivide.setText(bundle.getString("uiDivide"));
		btnDivide.setToolTipText(bundle.getString("uiDivide"));

		// Menu Break
		menuBreak.setText(bundle.getString("uiMnuBreak"));
		itemBreakAt.setText(bundle.getString("uiBreakAt"));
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

		itemVEF.setText(bundle.getString("uiVEF"));
		btnVEF.setToolTipText(bundle.getString("uiVEF"));

		itemColors.setText(bundle.getString("uiColors"));
		btnColors.setToolTipText(bundle.getString("uiColors"));
		
		itemLockZ.setText("Lock Z");
		btnLockZ.setToolTipText("Lock Z");

		// Menu Draw
		menuDraw.setText(bundle.getString("uiMnuDraw"));
		drawToolBar.setName(bundle.getString("uiDrawToolBar"));

		itemDrawVertex.setText(bundle.getString("uiVertex"));
		btnVertex.setToolTipText(bundle.getString("uiVertex"));

		itemDrawEdge.setText(bundle.getString("uiEdge"));
		btnEdge.setToolTipText(bundle.getString("uiEdge"));

		itemDrawFaceR.setText(bundle.getString("uiFace"));
		btnFaceR.setToolTipText(bundle.getString("uiFace"));

		/*itemDrawFaceC.setText(bundle.getString("uiFaceC"));
		btnFaceC.setToolTipText(bundle.getString("uiFaceC"));*/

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

		itemDrawBeam.setText(bundle.getString("uiBeam"));
		itemDrawFrame.setText(bundle.getString("uiFrame"));
		itemDrawGrid.setText(bundle.getString("uiGrid"));
		itemDrawTruss.setText(bundle.getString("uiTruss"));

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
		//itemSelAllFaces.setText(bundle.getString("uiSelectAllFaces"));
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
		buildUpStructures.setName(bundle.getString("uiBuildedUpStructures"));
		btnBuildUpBeam.setToolTipText(bundle.getString("uiBeam"));
		btnBuildUpFrame.setToolTipText(bundle.getString("uiFrame"));
		btnBuildUpTruss.setToolTipText(bundle.getString("uiTruss"));
		btnBuildUpGrid.setToolTipText(bundle.getString("uiGrid"));
		
		
		itemDrawFWall.setText(bundle.getString("uiFWall"));
		btnFWall.setToolTipText(bundle.getString("uiFWall"));
		
		itemDrawFSlab.setText(bundle.getString("uiFSlab"));
		btnFSlab.setToolTipText(bundle.getString("uiFSlab"));
		
		itemDrawFSphericalDome.setText(bundle.getString("uiFSphericalD"));
		btnFSphericalDome.setToolTipText(bundle.getString("uiFSphericalD"));
		
		itemDrawFCyShell.setText(bundle.getString("uiFCylindricalShell"));
		btnFCylindricalShell.setToolTipText(bundle.getString("uiFCylindricalShell"));
		
		itemDrawFPlaneShell.setText(bundle.getString("uiFPlaneShell"));
		btnFPlaneShell.setToolTipText(bundle.getString("uiFPlaneShell"));
		
		itemDrawFSection.setText(bundle.getString("uiFSection"));
		btnFSection.setToolTipText(bundle.getString("uiFSection"));
		

		
	}
	
	// ****************************************************************************
	// Menus
	// ****************************************************************************

		/** 
		 * Makes the Models menu with its components. 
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
		 * @return menuBreak
		 */
		private JMenu getMenuBreak() {
			menuBreak.removeAll();
			menuBreak.setMnemonic(KeyEvent.VK_T);

			menuBreak.add(itemBreakAt);
			itemBreakAt.removeListeners();
			itemBreakAt.setCommand(cmdBreakAt);
			itemBreakAt.addActionListener(this);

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
			
			menuModify.add(itemMoveVertex);
			itemMoveVertex.removeListeners();
			itemMoveVertex.setCommand(cmdMoveVertex);
			itemMoveVertex.addActionListener(this);

			menuModify.add(itemMoveEdge);
			itemMoveEdge.removeListeners();
			itemMoveEdge.setCommand(cmdMoveEdge);
			itemMoveEdge.addActionListener(this);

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

			/*menuModify.add(itemMakeRegion);
			itemMakeRegion.removeListeners();
			itemMakeRegion.setCommand(cmdDrawRegion);
			itemMakeRegion.addActionListener(this);
			itemMakeRegion.setAccelerator(KeyStroke.getKeyStroke("R"));
			
			menuModify.addSeparator();

			menuModify.add(itemMakeHole);
			itemMakeHole.removeListeners();
			itemMakeHole.setCommand(cmdMakeHole);
			itemMakeHole.addActionListener(this);
			itemMakeHole.setAccelerator(KeyStroke.getKeyStroke("H"));

			menuModify.add(itemMakeHoleRet);
			itemMakeHoleRet.removeListeners();
			itemMakeHoleRet.setCommand(cmdMakeRetangularHole);
			itemMakeHoleRet.addActionListener(this);
			
			menuModify.add(itemMakeHoleCir);
			itemMakeHoleCir.removeListeners();
			itemMakeHoleCir.setCommand(cmdMakeCircularHole);
			itemMakeHoleCir.addActionListener(this);
			
			menuModify.add(itemRemoveHole);
			itemRemoveHole.removeListeners();
			itemRemoveHole.setCommand(cmdRemoveHole);
			itemRemoveHole.addActionListener(this);*/

			//menuModify.addSeparator();

			menuModify.add(getMenuInquiry());

			return menuModify;
		}

		/** 
		 * Makes the Window menu with its components. 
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
			itemGrid.setEnabled(false);

			return menuSettings;
		}

		/** 
		 * Makes the View menu with its components. 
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
			itemViews.setCommand(cmdModelView);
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
			
			menuView.add(itemViewScale);
			itemViewScale.removeListeners();
			itemViewScale.setCommand(setScaleMouseCmd);
			itemViewScale.addActionListener(this);
			itemViewScale.setEnabled(false);
			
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
		 * Makes the Draw menu with its components. 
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

			menuDraw.addSeparator();

			menuDraw.add(itemRectangle);
			itemRectangle.removeListeners();
			itemRectangle.setCommand(cmdDrawRectangle);
			itemRectangle.addActionListener(this);
			itemRectangle.setAccelerator(KeyStroke.getKeyStroke("T"));
			
			menuDraw.add(itemDrawFaceR);
			itemDrawFaceR.removeListeners();
			itemDrawFaceR.setCommand(cmdDrawRectangularFace);
			itemDrawFaceR.addActionListener(this);

			menuDraw.add(itemDrawCircle);
			itemDrawCircle.removeListeners();
			itemDrawCircle.setCommand(cmdDrawCircle);
			itemDrawCircle.addActionListener(this);
			itemDrawCircle.setAccelerator(KeyStroke.getKeyStroke("C"));
			
			/*menuDraw.add(itemDrawFaceC);
			itemDrawFaceC.removeListeners();
			itemDrawFaceC.setCommand(cmdDrawCircularFace);
			itemDrawFaceC.addActionListener(this);*/
			
			menuDraw.add(itemDrawBeam);
			itemDrawBeam.removeListeners();
			itemDrawBeam.setCommand(cmdBuildUpBeam);
			itemDrawBeam.addActionListener(this);
			
			menuDraw.add(itemDrawFrame);
			itemDrawFrame.removeListeners();
			itemDrawFrame.setCommand(cmdBuildUpFrame);
			itemDrawFrame.addActionListener(this);
			
			menuDraw.add(itemDrawGrid);
			itemDrawGrid.removeListeners();
			itemDrawGrid.setCommand(cmdBuildUpGrid);
			itemDrawGrid.addActionListener(this);
			
			menuDraw.add(itemDrawTruss);
			itemDrawTruss.removeListeners();
			itemDrawTruss.setCommand(cmdBuildUpTruss);
			itemDrawTruss.addActionListener(this);
			
			menuDraw.addSeparator();
			
			menuDraw.add(itemDrawFWall);
			itemDrawFWall.removeListeners();
			itemDrawFWall.setCommand(cmdDrawFWall);
			itemDrawFWall.addActionListener(this);
			
			menuDraw.add(itemDrawFSlab);
			itemDrawFSlab.removeListeners();
			itemDrawFSlab.setCommand(cmdDrawFSlab);
			itemDrawFSlab.addActionListener(this);
			
			menuDraw.add(itemDrawFSphericalDome);
			itemDrawFSphericalDome.removeListeners();
			itemDrawFSphericalDome.setCommand(cmdDrawFSphericalDome);
			itemDrawFSphericalDome.addActionListener(this);
			
			menuDraw.add(itemDrawFPlaneShell);
			itemDrawFPlaneShell.removeListeners();
			itemDrawFPlaneShell.setCommand(cmdDrawFPlaneShell);
			itemDrawFPlaneShell.addActionListener(this);
			
			menuDraw.add(itemDrawFCyShell);
			itemDrawFCyShell.removeListeners();
			itemDrawFCyShell.setCommand(cmdDrawFCylindricalShell);
			itemDrawFCyShell.addActionListener(this);
			
			menuDraw.add(itemDrawFSection);
			itemDrawFSection.removeListeners();
			itemDrawFSection.setCommand(cmdDrawFSection);
			itemDrawFSection.addActionListener(this);
			
			
			return menuDraw;
		}

		/** 
		 * Makes the Edit menu with its components. 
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
			itemUndo.setEnabled(false);

			menuEdit.add(itemRedo);
			itemRedo.removeListeners();
			itemRedo.setEnabled(true);
			itemRedo.setCommand(((InsaneInterface) this.getOwner()).getRedoCmd());
			itemRedo.addActionListener(this);
			itemRedo.setEnabled(false);

			menuEdit.addSeparator();

			menuEdit.add(itemCut);
			itemCut.addActionListener(this);
			itemCut.setEnabled(false);
			
			menuEdit.add(itemCopy);
			itemCopy.addActionListener(this);
			itemCopy.setEnabled(false);

			menuEdit.add(itemPaste);
			itemPaste.addActionListener(this);
			itemPaste.setEnabled(false);
			
			menuEdit.addSeparator();

			menuEdit.add(itemDelete);
			itemDelete.removeListeners();
			itemDelete.setCommand(cmdDelete);
			itemDelete.addActionListener(this);
			itemDelete.setAccelerator(KeyStroke.getKeyStroke("DELETE"));

			menuEdit.add(itemCancel);
			itemCancel.removeListeners();
			itemCancel.setCommand(cmdCancel);
			itemCancel.addActionListener(this);
			
			return menuEdit;
		}

		/** 
		 * Makes the Select menu. 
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
			
			/*menuSelect.add(itemSelAllFaces);
			itemSelAllFaces.removeListeners();
			itemSelAllFaces.setCommand(cmdSelectAllFaces);
			itemSelAllFaces.addActionListener(this);
			itemSelAllFaces.setAccelerator(KeyStroke.getKeyStroke("F7"));*/
			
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
		 * @return fileToolBar
		 */
		private JToolBar getToolBarFile() {
			fileToolBar.removeAll();
			fileToolBar.setFloatable(true);

			fileToolBar.add(btnNewMdl);
			setDimensionButtons(btnNewMdl);
			btnNewMdl.removeListeners();
			btnNewMdl.setCommand(cmdNewModel);
			btnNewMdl.addActionListener(this);
			btnNewMdl.setEnabled(false);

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
			btnMdlViews.setCommand(cmdModelView);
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
		 * Makes the ToolBar Zoom with its components. 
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
			
			return settingsToolBar;
		}

		/** 
		 * Makes the ToolBar Zoom with its components. 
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
			
			mouseToolBar.add(btnScaleView);
			setDimensionButtons(btnScaleView);
			btnScaleView.removeListeners();
			btnScaleView.setCommand(setScaleMouseCmd);
			btnScaleView.addActionListener(this);
			btnScaleView.setEnabled(false);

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
		 * Makes the ToolBar GeoTransform with its components. 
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
			dcfAngIncr.setValue(((ViewStateJOGL) ((IViewJOGL) this.view).getViewStateJOGL()).getAngleStep());
			dcfAngIncr.setSize(dim);
			dcfAngIncr.setPreferredSize(dim);
			dcfAngIncr.setMinimumSize(dim);
			dcfAngIncr.setMaximumSize(dim);
			dcfAngIncr.setAlignmentX(0.0F);
			dcfAngIncr.setAlignmentY(0.0F);
			dcfAngIncr.setHorizontalAlignment(JTextField.CENTER);
			viewToolBar.add(dcfAngIncr);
			dcfAngIncr.removeListeners();
			dcfAngIncr.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					((ViewStateJOGL) ((IViewJOGL) view).getViewStateJOGL()).setAngleStep(dcfAngIncr.getValue());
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

			/*drawToolBar.add(btnFaceC);
			setDimensionButtons(btnFaceC);
			btnFaceC.removeListeners();
			btnFaceC.setCommand(cmdDrawCircularFace);
			btnFaceC.addActionListener(this);*/
			
			drawToolBar.add(btnRectangle);
			setDimensionButtons(btnRectangle);
			btnRectangle.removeListeners();
			btnRectangle.setCommand(cmdDrawRectangle);
			btnRectangle.addActionListener(this);
			
			drawToolBar.add(btnFaceR);
			setDimensionButtons(btnFaceR);
			btnFaceR.removeListeners();
			btnFaceR.setCommand(cmdDrawRectangularFace);
			btnFaceR.addActionListener(this);
			
			
			return drawToolBar;
		}

		/** 
		 * Makes the ToolBar Select with its components. 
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
		 * Makes the ToolBar Modify with its components.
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

			/*modifyToolBar.add(btnRegion);
			setDimensionButtons(btnRegion);
			btnRegion.removeListeners();
			btnRegion.setCommand(cmdDrawRegion);
			btnRegion.addActionListener(this);
			
			modifyToolBar.add(btnMakeHole);
			setDimensionButtons(btnMakeHole);
			btnMakeHole.removeListeners();
			btnMakeHole.setCommand(cmdMakeRetangularHole);
			btnMakeHole.addActionListener(this);*/

			return modifyToolBar;
		}

		/** 
		 * Makes the ToolBar Builded-Up Structures with its components.
		 * @return getToolBarBuildedUpStructures
		 */
		private JToolBar getToolBarBuildedUpStructures() {
			buildUpStructures.removeAll();
			buildUpStructures.setFloatable(true);
			
			buildUpStructures.add(btnBuildUpBeam);
			setDimensionButtons(btnBuildUpBeam);
			btnBuildUpBeam.removeListeners();
			btnBuildUpBeam.setCommand(cmdBuildUpBeam);
			btnBuildUpBeam.addActionListener(this);
			
			buildUpStructures.add(btnBuildUpFrame);
			setDimensionButtons(btnBuildUpFrame);
			btnBuildUpFrame.removeListeners();
			btnBuildUpFrame.setCommand(cmdBuildUpFrame);
			btnBuildUpFrame.addActionListener(this);
			
			buildUpStructures.add(btnBuildUpTruss);
			setDimensionButtons(btnBuildUpTruss);
			btnBuildUpTruss.removeListeners();
			btnBuildUpTruss.setCommand(cmdBuildUpTruss);
			btnBuildUpTruss.addActionListener(this);
			
			buildUpStructures.add(btnBuildUpGrid);
			setDimensionButtons(btnBuildUpGrid);
			btnBuildUpGrid.removeListeners();
			btnBuildUpGrid.setCommand(cmdBuildUpGrid);
			btnBuildUpGrid.addActionListener(this);
			

			drawToolBar.add(btnFWall);
			setDimensionButtons(btnFWall);
			btnFWall.removeListeners();
			btnFWall.setCommand(cmdDrawFWall);
			btnFWall.addActionListener(this);
			
			drawToolBar.add(btnFSlab);
			setDimensionButtons(btnFSlab);
			btnFSlab.removeListeners();
			btnFSlab.setCommand(cmdDrawFSlab);
			btnFSlab.addActionListener(this);
			
			drawToolBar.add(btnFSphericalDome);
			setDimensionButtons(btnFSphericalDome);
			btnFSphericalDome.removeListeners();
			btnFSphericalDome.setCommand(cmdDrawFSphericalDome);
			btnFSphericalDome.addActionListener(this);
			
			drawToolBar.add(btnFPlaneShell);
			setDimensionButtons(btnFPlaneShell);
			btnFPlaneShell.removeListeners();
			btnFPlaneShell.setCommand(cmdDrawFPlaneShell);
			btnFPlaneShell.addActionListener(this);
			
			drawToolBar.add(btnFCylindricalShell);
			setDimensionButtons(btnFCylindricalShell);
			btnFCylindricalShell.removeListeners();
			btnFCylindricalShell.setCommand(cmdDrawFCylindricalShell);
			btnFCylindricalShell.addActionListener(this);
			
			drawToolBar.add(btnFSection);
			setDimensionButtons(btnFSection);
			btnFSection.removeListeners();
			btnFSection.setCommand(cmdDrawFSection);
			btnFSection.addActionListener(this);
			
			
			return buildUpStructures;
		}
		
		
	/** {@inheritDoc} */
	public void setInitialInterface() {
		((GeoJOGLView) view).getDrawingAreaJOGL().recompose();
		drawArea.removeAll();
		drawArea.add(((GeoJOGLView) view).getDrawingAreaJOGL(), BorderLayout.CENTER);
		((GeoJOGLView) view).getDrawingAreaJOGL().removeAllCommands();
		((GeoJOGLView) view).getDrawingAreaJOGL().setCursor();
		((GeoJOGLView) view).getDrawingAreaJOGL().setClickedCommand(new SelectCommandJOGL(this));
		drawArea.repaint();
		drawArea.updateUI();
		this.repaint();
	}

	/** Adds a Command to the undoList.
	 * @param cmd a the desired command
	 **/
	public void addToUndo(Command cmd) {

	}

	/** Adds a Command to the redoList.
	 * @param cmd a the desired command
	 */
	public void addToRedo(Command cmd) {

	}

	/** Disables the redo command.*/
	public void nothingToRedo() {

	}

	/** Disables the undo command.*/
	public void nothingToUndo() {

	}

	/**
	 * Sets the Status Bar coord text.
	 * @param x The "X" coord
	 * @param y The "Y" coord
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
		//	this.messageField.setText(str);
	}

	/**
	 * Sets the number formatter.
	 */
	private void setUpFormat() {
		numberFormat = NumberFormat.getNumberInstance(Locale.UK);
		numberFormat.setMaximumFractionDigits(0);
	}

	/** Method which executes the desired action to each command. */
	/** {@inheritDoc} */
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
		
		frame.getStatusBar().getGridButton().setEnabled(false);
		frame.getStatusBar().getGridButton().setSelected(false);
		
		frame.getStatusBar().getSnapButton().setEnabled(false);
		frame.getStatusBar().getSnapButton().setSelected(false);
		
		frame.getStatusBar().getKeyBoardButton().setEnabled(true);
		frame.getStatusBar().getKeyBoardButton().setSelected(false);
		
		frame.getStatusBar().getMeshBtn().setEnabled(true);
		frame.getStatusBar().getMeshBtn().setSelected(false);
	}

	/**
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
	 * @author Penna, Samuel
	 *
	 */
	class IntFrameListner implements InternalFrameListener {

		/**
		 * @param e the Internal Frame Event 
		 */
		public void internalFrameOpened(InternalFrameEvent e) {

		}

		/**
		 * @param e the Internal Frame Event 
		 */
		public void internalFrameClosing(InternalFrameEvent e) {

		}

		/**
		 * @param e the Internal Frame Event 
		 */
		public void internalFrameClosed(InternalFrameEvent e) {

		}

		/**
		 * @param e the Internal Frame Event 
		 */
		public void internalFrameIconified(InternalFrameEvent e) {

		}

		/**
		 * @param e the Internal Frame Event 
		 */
		public void internalFrameDeiconified(InternalFrameEvent e) {

		}

		/**
		 * @param e the Internal Frame Event 
		 */
		public void internalFrameActivated(InternalFrameEvent e) {

		}

		/**
		 * @param e the Internal Frame Event 
		 */
		public void internalFrameDeactivated(InternalFrameEvent e) {

		}

	} // end of this class

	/**
	 * @return view
	 */
	public IView getView() {
		return view;
	}

	/**
	 * @param viewGL the view GL 
	 */
	public void setViewGL(GeoJOGLView viewGL) {
		this.view = viewGL;
	}

	/**	 */
	public void setStateUndoRedo() {
		// TODO Auto-generated method stub

	}

	/**
	 * @return the undoList
	 */
	public ArrayList<Command> getUndoList() {
		return undoList;
	}

	/**
	 * @param undoList the undoList to set
	 */
	public void setUndoList(ArrayList<Command> undoList) {
		this.undoList = undoList;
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

	/** {@inheritDoc} */
	public void internalFrameActivated(InternalFrameEvent e) {
		getOwner().getDesktop().setSelectedFrame(e.getInternalFrame());
		setInternalFrame();
	}
	
	/**
	 * Set the internal frame buttons.
	 */
	public void setInternalFrame() {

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
	
	
}