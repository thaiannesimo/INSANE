package br.ufmg.dees.insane.ui.rich.geo.view;

import java.awt.BorderLayout;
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
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JTextField;
import javax.swing.JToolBar;

import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.command.CancelCommand;
import br.ufmg.dees.insane.commons.command.CascadeViewCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.CommandHolder;
import br.ufmg.dees.insane.commons.command.FitCommand;
import br.ufmg.dees.insane.commons.command.LastZoomCommand;
import br.ufmg.dees.insane.commons.command.RedrawCommand;
import br.ufmg.dees.insane.commons.command.SelectAllCommand;
import br.ufmg.dees.insane.commons.command.SetMoveMouseCommand;
import br.ufmg.dees.insane.commons.command.SetPerspectiveSECommand;
import br.ufmg.dees.insane.commons.command.SetPerspectiveSWCommand;
import br.ufmg.dees.insane.commons.command.SetPlanXYCommand;
import br.ufmg.dees.insane.commons.command.SetPlanXZCommand;
import br.ufmg.dees.insane.commons.command.SetPlanYZCommand;
import br.ufmg.dees.insane.commons.command.SetRotationMouseCommand;
import br.ufmg.dees.insane.commons.command.SetScaleMouseCommand;
import br.ufmg.dees.insane.commons.command.SetSpinMouseCommand;
import br.ufmg.dees.insane.commons.command.SetWheelMoveMouseB2Command;
import br.ufmg.dees.insane.commons.command.TileViewCommand;
import br.ufmg.dees.insane.commons.command.ZoomAllCommand;
import br.ufmg.dees.insane.commons.command.ZoomCommand;
import br.ufmg.dees.insane.commons.command.ZoomInCommand;
import br.ufmg.dees.insane.commons.command.ZoomOutCommand;
import br.ufmg.dees.insane.commons.command.ZoomWheelCommand;
import br.ufmg.dees.insane.commons.view.CmdButton;
import br.ufmg.dees.insane.commons.view.CmdMenu;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.model.prep.PrepModel;
import br.ufmg.dees.insane.model.prep.geo.GeoPrepModel;
import br.ufmg.dees.insane.ui.rich.geo.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.geo.view.command.AxisSettingsCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.BreakAtCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.BreakAtLinesIntersectionCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.BreakRelativeCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.CloseCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.ColorsSettingsCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.DeleteCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.DivideEdgesCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.DrawArcCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.DrawBeamCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.DrawCircleCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.DrawCubicCurveCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.DrawFaceCirCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.DrawFaceCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.DrawFrameCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.DrawGridCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.DrawLineCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.DrawPointCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.DrawPolyLineCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.DrawQuadCurveCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.DrawRectangleCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.DrawRegionCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.ExitCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.GeoModelListCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.GridSettingsCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.HideSelectedCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.InquiryCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.JoinFramesCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.LimitsSettingsCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.ListElementsCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.MirrorCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.MoveFramesCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.MoveNodesCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.NewGeoModelCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.NewViewCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.OffSetCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.OpenCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.RotateCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.SaveFileAsCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.SaveFileCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.ScaleCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.SelectAllEdgesCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.SelectAllFacesCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.SelectAllVertexCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.SelectClearCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.SetCopyObjCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.SetDistanceCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.SetHoleCirCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.SetHoleCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.SetHoleRectCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.SetMoveObjCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.SetRemoveHoleCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.SetRotationXCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.SetRotationYCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.SetRotationZCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.SetSelectByLineCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.SetSelectByWindowCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.SetSelectCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.SetSelectEdgesCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.SetSelectFacesCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.SetSelectVertexCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.SetStretchCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.SettingsCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.ShowAllCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.command.ShowOnlyCommand;
import br.ufmg.dees.insane.ui.rich.geo.view.dialog.DecimalField;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;


//  ****************************************************************************
/**
 * This class makes an Intenal Interface to Prep Module.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since october 2006
 * @version 01/08/2007
 */
public class InternalInterfaceGeo extends InsaneInternalInterface {
	
	private static final long serialVersionUID = 1L;
	private Locale currentLocale;
	private static DecimalField dcf_angIncr = new DecimalField();
	private static DecimalField zCoord = new DecimalField();
	private static JLabel lbl_zCoord = new JLabel();
	
    // File Commands 
    private Command cmdOpen = new OpenCommand(this);
    private Command cmdSaveFile = new SaveFileCommand(this);
    private Command cmdSaveFileAs = new SaveFileAsCommand(this);
    private Command cmdClose = new CloseCommand(this);
    private Command cmdExit = new ExitCommand(this);
    private Command cmdNewModel = new NewGeoModelCommand((InsaneInterface)this.getOwner());
   
    // Windows Commands
	private Command cmdTileView = new TileViewCommand(this);
	private Command cmdCascadeView = new CascadeViewCommand(this);
    private Command cmdAddView = new NewViewCommand(this);
    private Command cmdModelView = new GeoModelListCommand(this);
    
    
    // View Commands
	private Command cmdPan = new SetMoveMouseCommand(this);
	private Command cmdZoom = new ZoomCommand(this);
	private Command cmdZoomIn = new ZoomInCommand(this);
	private Command cmdZoomOut = new ZoomOutCommand(this);
	private Command cmdZoomWheel = new ZoomWheelCommand(this);
	private Command cmdZoomFit = new FitCommand(this);
	private Command cmdZoomAll = new ZoomAllCommand(this);
	private Command cmdLastZoom = new LastZoomCommand(this);
	private Command cmdRedraw = new RedrawCommand(this);
	private Command cmdSetPlanXY = new SetPlanXYCommand(this);
	private Command cmdSetPlanXZ = new SetPlanXZCommand(this);
	private Command cmdSetPlanYZ = new SetPlanYZCommand(this);
	private Command cmdRotationX = new SetRotationXCommand(this);
	private Command cmdRotationY = new SetRotationYCommand(this);
	private Command cmdRotationZ = new SetRotationZCommand(this);
	private Command cmdPerspectiveSE = new SetPerspectiveSECommand(this);
	private Command cmdPerspectiveSW = new SetPerspectiveSWCommand(this);
	private Command cmdShowOnly = new ShowOnlyCommand(this);
	private Command cmdHideSelected = new HideSelectedCommand(this);
	private Command cmdShowAll = new ShowAllCommand(this);
	private Command setScaleMouseCmd = new SetScaleMouseCommand(this);
	private Command setRotationMouseCmd = new SetRotationMouseCommand(this);
	private Command setSpinMouseCmd = new SetSpinMouseCommand(this);

	
    // Modify Commands
	private Command cmdCancel = new CancelCommand(this);
	private Command cmdCopyObj = new SetCopyObjCommand(this);
	private Command cmdMoveObj = new SetMoveObjCommand(this);
	private Command cmdMirror = new MirrorCommand(this);
	private Command cmdRotate = new RotateCommand(this);
	private Command cmdScale = new ScaleCommand(this);
	private Command cmdDelete = new DeleteCommand(this);
	private Command cmdDistance = new SetDistanceCommand(this);
	private Command cmdOffset = new OffSetCommand(this);
	private Command cmdMoveEdge = new MoveFramesCommand(this);
	private Command cmdMoveVertex = new MoveNodesCommand(this);
	private Command cmdStretch = new SetStretchCommand(this);
	private Command cmdBreakAt = new BreakAtCommand(this);
	private Command cmdBreakRelative = new BreakRelativeCommand(this);
	private Command cmdBreakAtLineInters = new BreakAtLinesIntersectionCommand(this);
	private Command cmdJoinFrames = new JoinFramesCommand(this);
	private Command cmdDivideFrames = new DivideEdgesCommand(this);
	private Command cmdMakeHole = new SetHoleCommand(this);
	private Command cmdMakeCircularHole = new SetHoleCirCommand(this);
	private Command cmdMakeRetangularHole = new SetHoleRectCommand(this);
	private Command cmdRemoveHole = new SetRemoveHoleCommand(this);
	
	
	// Draw Commands
    private Command cmdPolyEdge = new DrawPolyLineCommand(this);
    private Command cmdEdge = new DrawLineCommand(this);
    private Command cmdVertex = new DrawPointCommand(this);
    private Command cmdRegion = new DrawRegionCommand(this);
    private Command cmdFace = new DrawFaceCommand(this);
    private Command cmdFaceCir = new DrawFaceCirCommand(this);
    private Command cmdDrawBeam = new DrawBeamCommand(this);
    private Command cmdDrawFrame = new DrawFrameCommand(this);
    private Command cmdDrawGrid = new DrawGridCommand(this);
    private Command cmdDrawRectangle = new DrawRectangleCommand(this);
    private Command cmdDrawQuadCurve = new DrawQuadCurveCommand(this);
    private Command cmdDrawCubicCurve = new DrawCubicCurveCommand(this);
    private Command cmdDrawCircle = new DrawCircleCommand(this);
    private Command cmdDrawArc = new DrawArcCommand(this);
    
    
    // Settings Commands
	private Command cmdSettings = new SettingsCommand(this);
	private Command cmdLimitsSettings = new LimitsSettingsCommand(this);
	private Command cmdGridSettings = new GridSettingsCommand(this);
	private Command cmdAxisSettings = new AxisSettingsCommand(this);
	private Command cmdColorsSettings = new ColorsSettingsCommand(this);
	
	
	// Select Commands
	private Command cmdSelectObj = new SetSelectCommand(this);
	private Command cmdSelectByLine = new SetSelectByLineCommand(this);
	private Command cmdSelectByWindow = new SetSelectByWindowCommand(this);
	private Command cmdSelectAll = new SelectAllCommand(this);
	private Command cmdSelectAllFaces = new SelectAllFacesCommand(this);
	private Command cmdSelectAllEdges = new SelectAllEdgesCommand(this);
	private Command cmdSelectAllVertex = new SelectAllVertexCommand(this);
	private Command cmdSelectClear = new SelectClearCommand(this);
	private Command cmdSelectOnlyVertex = new SetSelectVertexCommand(this);
	private Command cmdSelectOnlyEdges = new SetSelectEdgesCommand(this);
	private Command cmdSelectOnlyFaces = new SetSelectFacesCommand(this);
	
	
	// Inquiry Commands
    private Command cmdList = new InquiryCommand(this);
    private Command cmdListElements = new ListElementsCommand(this);
    
    
	// WorkPlane Command
    //private Command cmdWorkPlane = new SetWorkPlaneCommand(this);
  
	//private Command cmdOpenHelp = new OpenHelpCommand();

    
//	****************************************************************************
//                            Menu Itens
//  ****************************************************************************	
	

    // Menu Modify
	private static JMenu menuModify = new JMenu();
	private static CmdMenu itemOffset = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Offset.gif")));
	private static CmdMenu itemMoveObj = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Move16.gif")));
	private static CmdMenu itemCopyObj = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CopyObj16.gif")));
	private static CmdMenu itemMoveEdge = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MoveEdge.gif")));
	private static CmdMenu itemMoveVertex = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MoveVertex.gif")));
	private static CmdMenu itemStretch = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Stretch.gif")));
	private static CmdMenu itemJoinFrames = new CmdMenu();
	private static CmdMenu itemDivide = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Divide16.gif")));
	private static CmdMenu itemMirror = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Mirror.gif")));
	private static CmdMenu itemRotate = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Rotate16.gif")));
	private static CmdMenu itemScale = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Scale16.gif")));
	private static CmdMenu itemMakeRegion = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MakeFace.gif")));

	private static CmdMenu itemMakeHole = new CmdMenu();
	private static CmdMenu itemMakeHoleRet = new CmdMenu();
	private static CmdMenu itemMakeHoleCir = new CmdMenu();
	private static CmdMenu itemRemoveHole = new CmdMenu();
	
	// Menu Inquiry
	private static JMenu menuInquiry = new JMenu();
	private static CmdMenu itemInquiry = new CmdMenu();
	private static CmdMenu itemDist = new CmdMenu();
	private static CmdMenu itemListElements = new CmdMenu();
	
	// Menu Break
	private static JMenu menuBreak = new JMenu();
	private static CmdMenu itemBreakAt = new CmdMenu();
	private static CmdMenu itemBreakRelative = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Break16.gif")));
	private static CmdMenu itemBreakAtLineInters = new CmdMenu();

	
	// Menu Window
	private static JMenu menuWindow = new JMenu();
    private static CmdMenu itemCascade = new CmdMenu();
    private static CmdMenu itemTile = new CmdMenu();
    private static CmdMenu itemHelp = new CmdMenu();
    
    
    // Menu Settings
	private static JMenu menuSettings = new JMenu();
    private static CmdMenu itemToolBars = new CmdMenu();
    private static CmdMenu itemShowAxis = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/AxisXYZ.gif")));
    private static CmdMenu itemGrid = new CmdMenu();
    private static CmdMenu itemLimits = new CmdMenu();
    private static CmdMenu itemVEF = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SettingsVEF.gif")));
    private static CmdMenu itemColors = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Colors16.gif")));
 
    
    // Menu Draw
	private static JMenu menuDraw = new JMenu();
    private static CmdMenu itemDrawVertex = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Point16.gif")));
    private static CmdMenu itemDrawEdge   = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Line16.gif")));
    private static CmdMenu itemDrawFaceR  = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Face.gif")));
    private static CmdMenu itemDrawFaceC = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CircleS16.gif")));
	private static CmdMenu itemPolyline   = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Polyline16.gif")));
	private static CmdMenu itemRectangle  = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Rectangle.gif")));
	private static CmdMenu itemQuad       = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Quad16.gif")));
	private static CmdMenu itemCubic      = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Cubic16.gif")));
	private static CmdMenu itemDrawCircle = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Circle.gif")));
	private static CmdMenu itemDrawArc    = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ArcCSE.gif")));
	private static CmdMenu itemDrawBeam   = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/VigaCont16.gif")));
	private static CmdMenu itemDrawFrame  = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Frame.gif")));
	private static CmdMenu itemDrawGrid  = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Grid16.gif")));
	
	// Menu Edit
    private static JMenu menuEdit = new JMenu();
    private static CmdMenu itemUndo = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Undo16.gif")));
    private static CmdMenu itemRedo = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redo16.gif")));
    private static CmdMenu itemCut = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Cut16.gif")));
    private static CmdMenu itemCopy = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Copy16.gif")));
    private static CmdMenu itemPaste = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Paste16.gif")));
    private static CmdMenu itemDelete = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Delete16.gif")));
    private static CmdMenu itemCancel = new CmdMenu();
    
    
    // Menu Select
	private static JMenu menuSelect = new JMenu();
	private static CmdMenu itemSelect = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Selection.gif")));
	private static CmdMenu itemSelectByLine = new CmdMenu();
	private static CmdMenu itemSelectByWindow = new CmdMenu();
	private static CmdMenu itemSelAllFaces = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionF16.gif")));
	private static CmdMenu itemSelAllEdges = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionE16.gif")));
	private static CmdMenu itemSelAllVertex = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionV16.gif")));
	private static CmdMenu itemSelectAll = new CmdMenu();
	private static CmdMenu itemUnSelectAll = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionClear16.gif")));
   
    // Menu View
	private static JMenu menuView = new JMenu();
	private static CmdMenu itemAddView = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/AddView16.gif")));
	private static CmdMenu itemViews = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MdlView.gif")));
	private static CmdMenu itemShowOnly = new CmdMenu();
	private static CmdMenu itemHideSelected = new CmdMenu();
	private static CmdMenu itemShowAll = new CmdMenu();
	private static CmdMenu itemWindow = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Zoom16.gif")));
	private static CmdMenu itemZoomIn = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomIn16.gif")));
	private static CmdMenu itemZoomOut = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomOut16.gif")));
	private static CmdMenu itemExtents = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomExtents16.gif")));
	private static CmdMenu itemAll = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomAll16.gif")));
	private static CmdMenu itemLastZoom = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomPrevious16.gif")));
	private static CmdMenu itemRedraw = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redraw16.gif")));
	private static CmdMenu itemPan = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PanOpenIcon.gif")));
	private static CmdMenu itemXYPlan = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-XY.gif")));
	private static CmdMenu itemXZPlan = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-XZ.gif")));
	private static CmdMenu itemYZPlan = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-YZ.gif")));
	private static CmdMenu itemPerspectSE = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Iso-SE.gif")));
	private static CmdMenu itemPerspectSW = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Iso-SW.gif")));
	private static CmdMenu itemRotationX = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateX.gif")));
	private static CmdMenu itemRotationY = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateY.gif")));
	private static CmdMenu itemRotationZ = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateZ.gif")));
	
	
//	****************************************************************************
//                       ToolBars 
//  ****************************************************************************
	
	// ToolBar File
	private static JToolBar fileToolBar = new JToolBar();
	private static CmdButton btnNewMdl = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/New16.gif")));
	private static CmdButton btnOpen = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Open16.gif")));
	private static CmdButton btnSave = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Save16.gif")));
	private static CmdButton btnSaveAs = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SaveAs16.gif")));
	
	// ToolBar Zoom	
	private static JToolBar zoomToolBar = new JToolBar();
	private static CmdButton btnZoomExtents = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomExtents16.gif")));
	private static CmdButton btnZoom = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Zoom16.gif")));
	private static CmdButton btnZoomIn = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomIn16.gif")));
	private static CmdButton btnZoomOut = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomOut16.gif")));
	private static CmdButton btnZoomAll = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomAll16.gif")));
	private static CmdButton btnZoomPrevious = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomPrevious16.gif")));
    private static CmdButton btnRedraw = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redraw16.gif")));
	
    
	// ToolBar Mouse Motion
	private static JToolBar mouseToolBar = new JToolBar("MouseMotion");
    private static CmdButton btnPan = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PanOpenIcon.gif")));
	private static CmdButton btnScaleView = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ScaleIcon.gif")));
	private static CmdButton btnSpin = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SpinIcon.gif")));
	private static CmdButton btnRotation = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateIcon.gif")));	
	        
    
	// ToolBar View
	private static JToolBar viewToolBar = new JToolBar();
    private static CmdButton btnAddView = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/AddView16.gif")));
	private static CmdButton btnMdlViews = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MdlView.gif")));
	private static CmdButton btnXY = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-XY.gif")));
	private static CmdButton btnXZ = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-XZ.gif")));
	private static CmdButton btnYZ = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Project-YZ.gif")));
	private static CmdButton btnIsoSE = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Iso-SE.gif")));
	private static CmdButton btnIsoSW = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Iso-SW.gif")));
	private static CmdButton btnRotationX = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateX.gif")));
	private static CmdButton btnRotationY = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateY.gif")));
	private static CmdButton btnRotationZ = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/RotateZ.gif")));

	
	// ToolBar Draw	
    private static JToolBar drawToolBar    = new JToolBar();
    private static CmdButton btnVertex     = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Point16.gif")));
    private static CmdButton btnEdge       = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Line16.gif")));
    private static CmdButton btnPolyEdge   = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Polyline16.gif")));
    private static CmdButton btnFace       = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Face.gif")));
    private static CmdButton btnFaceC      = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CircleS16.gif")));
    private static CmdButton btnRectangle  = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Rectangle.gif")));
    private static CmdButton btnRegion     = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MakeFace.gif")));
    private static CmdButton btnFrame      = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Frame.gif")));
    private static CmdButton btnBeam       = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/VigaCont16.gif")));
    private static CmdButton btnGrid       = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Grid16.gif")));
    private static CmdButton btnQuadCurve  = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Quad16.gif")));
    private static CmdButton btnCubicCurve = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Cubic16.gif")));
    private static CmdButton btnCircle     = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Circle.gif")));
    private static CmdButton btnArc        = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ArcCSE.gif")));
    

	// ToolBar Select
    private static JToolBar selectToolBar = new JToolBar();
    private static CmdButton btnSelect = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Selection.gif")));
    private static CmdButton btnSelectVertex = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionV16.gif")));
    private static CmdButton btnSelectEdge = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionE16.gif")));
    private static CmdButton btnSelectFace = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionF16.gif")));
    private static CmdButton btnSelectClear = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionClear16.gif")));
        
    
	// ToolBar Modify
    private static JToolBar modifyToolBar = new JToolBar();
    private static CmdButton btnDelete = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Delete16.gif")));
    private static CmdButton btnCopyObj = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CopyObj16.gif")));
    private static CmdButton btnMoveObj = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Move16.gif")));
    private static CmdButton btnMoveV = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MoveVertex.gif")));
    private static CmdButton btnMoveE = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MoveEdge.gif")));
    private static CmdButton btnStretch = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Stretch.gif")));
    private static CmdButton btnMirror = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Mirror.gif")));
    private static CmdButton btnRotate = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Rotate16.gif")));
    private static CmdButton btnScale = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Scale16.gif")));
    private static CmdButton btnBreakRelative = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Break16.gif")));
    private static CmdButton btnDivide = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Divide16.gif"))); 
    private static CmdButton btnUndo = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Undo16.gif")));
    private static CmdButton btnRedo = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redo16.gif")));
    private static CmdButton btnParalela = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Offset.gif")));
    private static CmdButton btnMakeHole = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Hole.gif")));
    
	// ToolBar Inquiry
    private static JToolBar inquiryToolBar = new JToolBar(); 
    private static CmdButton btnDistance = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Distance.gif")));
    private static CmdButton btnListObject = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ListObject.gif")));
    
    // ToolBar Settings
    private static JToolBar settingsToolBar = new JToolBar(); 
    private static CmdButton btnAxis   = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/AxisXYZ.gif")));
    private static CmdButton btnVEF    = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SettingsVEF.gif")));
    private static CmdButton btnColors = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Colors16.gif")));
    
    
	// ToolBar WorkPlane	
	private static JToolBar workPlaneToolBar = new JToolBar();
	private static CmdButton btnWorkPlane = new CmdButton("Plano XY - Z= 0.00");
	
	// ToolBar Elevation	
	private static JToolBar elevToolBar = new JToolBar();
    
    //private static CmdButton cut = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Cut16.gif")));
    //private static CmdButton copy = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Copy16.gif")));
    //private static CmdButton paste = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Paste16.gif")));
    
  
// *****************************************************************************
    
	/**
	 * The constructor method. <br>
	 * Calls the setInitialInterface() method throwing an exception.
	 */
	public InternalInterfaceGeo() {
	    try {
	    	init();
	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	}	
	
//	****************************************************************************

	/**
	 *  Initializes the internal frame.
	 */	
	private void init() throws Exception
	{
        this.validate();
		this.getContentPane().add(this.drawArea, BorderLayout.CENTER);
		this.setFonts();
        this.setInitialInterface();
	}	

//  ****************************************************************************
	
	/** Sets the initial Interface. */
	public void setInitialInterface()
	{
		this.view =  new GeoView(this);
		
		// Makes the panelDraw
        this.drawArea.setLayout(new BorderLayout());
        this.drawArea.removeAll();
        this.drawArea.add(((GeoView)this.view).getDrawingArea(), BorderLayout.CENTER);
        this.drawArea.repaint();
        this.drawArea.updateUI(); 
        	
        
		// Updates the DrawingArea
        DrawingArea da = ((GeoView)this.view).getDrawingArea();

        da.setBackground(this.view.getViewState().bgcolor);
        da.setGridColor(this.view.getViewState().gridColor);
        da.removeAllCommands();
        da.setWheelCommand(cmdZoomWheel);
        da.setMouseWheelDraggedCmd(new SetWheelMoveMouseB2Command(this));
        da.setCursor();
        da.setClickedCommand(null);
        da.setZoom(((PrepViewState)this.view.getViewState()).getLimits());
		da.setRepainting(true);
		da.setGrid(true);
		da.setSnap(true);
		da.recompose();
		da.repaint();
				
		this.repaint();	
	}
		
//  ****************************************************************************	
	
	/** Sets the coordinates to the status bar. */
	public void setCoord(String x, String y)
	{
		NumberFormat nf = (DecimalFormat)NumberFormat.getNumberInstance(Locale.UK);
		nf.setMaximumFractionDigits(2);
		nf.setMinimumFractionDigits(2);
		nf.setMaximumIntegerDigits(3);
		nf.setMinimumIntegerDigits(1);

		InsaneInterface owner = ((InsaneInterface)this.getOwner());
		owner.setCoord("X= " + x, " |  Y= " + y, " |  Z= " + zCoord.getText());
		
		//IPoint3d p3d = this.getView().getDrawingArea().getSpacePoint();
		//owner.setCoord("X= " + nf.format(p3d.x), " |  Y= " + nf.format(p3d.y),
		//		       " |  Z= " + nf.format(p3d.z));

	}

	
//	****************************************************************************

	/** Sets the Model.
	*  @param mdl The Model to be set.
	*/
	public void setModel(PrepModel mdl)
	{
        this.getController().setModel(mdl);
        this.getController().init();
        this.getController().compose();
	}
	
//	****************************************************************************

	/** Gets the Geometric Model. */
	public GeoPrepModel getModel()
	{
		GeoPrepModel mdl;
        mdl = ((GeoPrepController)this.view.getController()).getModel();
        return mdl;
	}
	
//  ****************************************************************************
	
	/** Returns the current controller.
	*@return The current controller.
	*/
    public GeoPrepController getController()
    {
        return (GeoPrepController)view.getController();
    }
    
//  ****************************************************************************  
    
	/** It's called after the model changes */
	public void update(Observable arg0, Object arg1) {
		
		this.getView().getDrawingArea().recompose();
		this.getView().getDrawingArea().repaint();
		this.getModel().setIsModified(true);
		this.setTitle("<+>  " + this.getModel().getName() + " - " + this.getName());
	}	
	
//  ****************************************************************************
	
	/** Return the name of the internal frame. */
	public String getIntFrameName()
	{
		return this.getName();
	}
	
//  ****************************************************************************

	@Override
	public int getModule() {
		return InsaneConstants.MODULE_GEOMETRY;
	}
	
//  ****************************************************************************
	
	@Override
	public ArrayList<JMenu> getMenuList()
	{
		ArrayList<JMenu> menus = new ArrayList<JMenu>();
		menus.add(getMenuEdit());
		menus.add(getMenuView());	
		menus.add(getMenuSelect());
		menus.add(getMenuSettings());
		menus.add(getMenuDraw());
		menus.add(getMenuModify());
		menus.add(getMenuWindow());
		
		this.view.getDrawingArea().removeAllCommands();
		this.setMenuFile();
		this.stateButtons();
		
		return menus;
	}
	
//  ****************************************************************************
	
	@Override
	public ArrayList<JToolBar> getNorthToolBarList()
	{
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();
		tbs.add(getToolBarFile());
		tbs.add(getToolBarSettings());
		tbs.add(getToolBarZPlane());
		tbs.add(getToolBarDraw());
	
		return tbs;
	}
	
//  ****************************************************************************
	
	@Override
	public ArrayList<JToolBar> getEastToolBarList()
	{
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();
		tbs.add(getToolBarZoom());
		tbs.add(getToolBarView());
		tbs.add(getToolBarMouse());
		return tbs;
	}
	
//  ****************************************************************************
	
	@Override
	public ArrayList<JToolBar> getWestToolBarList()
	{
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();
		tbs.add(getToolBarSelect());
		tbs.add(getToolBarModify());
		tbs.add(getToolBarInquiry());
		return tbs;
	}
	
	
//  ****************************************************************************
    
  	/** Makes the File menu with its components. */
	private void setMenuFile()
  	{
  		InsaneInterface frame = (InsaneInterface)this.getOwner();
  		frame.getItemSave().setCommand(cmdSaveFile);
  		frame.getItemSaveAs().setCommand(cmdSaveFileAs);
  		frame.getItemClose().setCommand(cmdClose);
  		frame.getItemExit().setCommand(cmdExit);
  		frame.getItemOpenGeometry().setCommand(cmdOpen);
  	}
	
	/** Enable the Undo CmdMenu and CmdButton.
	 * @param op: true or false.
	 **/
	public void setStateUndoRedo()
	{
		InsaneInterface frame = ((InsaneInterface)this.getOwner());
		
		int contUndo = frame.getUndoCmd().getUndoList().size();
	    if (contUndo == 0)
	    {
	    	itemUndo.setEnabled(false);
	    	btnUndo.setEnabled(false);
	    }
	    else
	    {
	    	itemUndo.setEnabled(true);
	    	btnUndo.setEnabled(true);
	    }


		int contRedo = frame.getRedoCmd().getRedoList().size();
	    if (contRedo == 0)
	    {
	    	itemRedo.setEnabled(false);
	    	btnRedo.setEnabled(false);
	    }
	    else
	    {
	    	itemRedo.setEnabled(true);
	    	btnRedo.setEnabled(true);
	    }
	}	
	
//  ****************************************************************************
	
  	/** Sets the state of the buttons Grid / Snap / Keyboard. */
	private void stateButtons()
  	{
  		InsaneInterface frame = (InsaneInterface)this.getOwner();
  		frame.getStatusBar().enableStateButtons();
  	}		
	
//  ****************************************************************************
	
    /** Sets the label of all components. */
	public void setAllLabels(Locale currentLoc) 
	{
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
		
		itemMakeHole.setText(bundle.getString("uiMakeHole"));
		btnMakeHole.setToolTipText(bundle.getString("uiMakeHole"));
		
		itemMakeHoleCir.setText(bundle.getString("uiMakeHoleCir"));
		itemMakeHoleRet.setText(bundle.getString("uiMakeHoleRet"));
		itemRemoveHole.setText(bundle.getString("uiRemoveHole"));
		
	    itemMakeRegion.setText(bundle.getString("uiRegion"));
	    btnRegion.setToolTipText(bundle.getString("uiRegion"));
	    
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
		
		itemInquiry.setText(bundle.getString("uiSelectElement"));
		btnListObject.setToolTipText(bundle.getString("uiSelectElement"));
		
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
		
		
		
		// Menu Draw
		menuDraw.setText(bundle.getString("uiMnuDraw"));
		drawToolBar.setName(bundle.getString("uiDrawToolBar"));
		
	    itemDrawVertex.setText(bundle.getString("uiVertex"));
	    btnVertex.setToolTipText(bundle.getString("uiVertex"));
	    
	    itemDrawEdge.setText(bundle.getString("uiEdge"));
	    btnEdge.setToolTipText(bundle.getString("uiEdge"));
	    
	    itemDrawFaceR.setText(bundle.getString("uiFace"));
	    btnFace.setToolTipText(bundle.getString("uiFace"));
	    
	    itemDrawFaceC.setText(bundle.getString("uiFaceC"));
	    btnFaceC.setToolTipText(bundle.getString("uiFaceC"));
	    
		itemPolyline.setText(bundle.getString("uiPolyline"));
		btnPolyEdge.setToolTipText(bundle.getString("uiPolyline"));
		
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
		btnBeam.setToolTipText(bundle.getString("uiBeam"));
		btnFrame.setToolTipText(bundle.getString("uiFrame"));
		btnGrid.setToolTipText(bundle.getString("uiGrid"));
		lbl_zCoord.setText(bundle.getString("uiZPlane"));
		
		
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
		itemSelAllFaces.setText(bundle.getString("uiSelectAllFaces"));
		itemSelAllEdges.setText(bundle.getString("uiSelectAllEdges"));
		itemSelAllVertex.setText(bundle.getString("uiSelectAllVertex"));
		itemSelectAll.setText(bundle.getString("uiSelectAll"));
		itemUnSelectAll.setText(bundle.getString("uiUnselectAll"));
		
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
		
		dcf_angIncr.setToolTipText(bundle.getString("uiAngIncr"));
		
		itemShowOnly.setText(bundle.getString("uiShowSelected"));
		itemHideSelected.setText(bundle.getString("uiHideSelected"));
		itemShowAll.setText(bundle.getString("uiShowAll"));
		
		
		// Work Plane ToolBar
		workPlaneToolBar.setName(bundle.getString("uiWorkPlaneToolBar"));
		
		String msg1 = bundle.getString("cmdSetWorkPlane_msg1");
		String msg2 = "";
		String msg3 = "";

		DrawingArea da = this.getView().getDrawingArea();

		switch (da.getWorkPlane())
		{
			case 1: // work plane = XY / Z = constant
				{ msg2 = " XY - Z= "; break; }
			case 2: // work plane = XZ / Y = constant
				{ msg2 = " XZ - Y=  "; break; }
			case 3: // work plane = YZ / X = constant
				{ msg2 = " YZ - X=  "; break; }
		}
		msg3 = "" + da.getFixedCoord();
		btnWorkPlane.setText(msg1 + msg2 + msg3);
	}
	
	
//  ****************************************************************************	
	
	/** Method which executes the desired action to each command.*/
	public void actionPerformed(ActionEvent evt)
	{
		((NewGeoModelCommand)this.cmdNewModel).setFrame((InsaneInterface)this.getOwner());
		CommandHolder obj = (CommandHolder)evt.getSource();
		obj.getCommand().execute();
	}
		
//  ****************************************************************************
//                                  Menus
//  ****************************************************************************
	
  	/** Makes the Models menu with its components. */
  	private JMenu getMenuInquiry()
  	{  	
  		menuInquiry.removeAll();
  		menuInquiry.setMnemonic(KeyEvent.VK_T);
  		
    	menuInquiry.add(itemInquiry);
    		itemInquiry.removeListeners();
    		itemInquiry.setCommand(cmdList); 
    		itemInquiry.addActionListener(this);
    		itemInquiry.setMnemonic(KeyEvent.VK_I);
    		  		
  		
    	menuInquiry.add(itemDist);
    		itemDist.removeListeners();
  			itemDist.setCommand(cmdDistance); 
  			itemDist.addActionListener(this);
  			itemDist.setMnemonic(KeyEvent.VK_D);
  			
    		
        menuInquiry.add(itemListElements); 
        	itemListElements.removeListeners();
    		itemListElements.setCommand(cmdListElements); 
    		itemListElements.addActionListener(this);
    		itemListElements.setMnemonic(KeyEvent.VK_L);
    		
  		return menuInquiry;
  	}
  	
//	****************************************************************************
  	
  	/** Makes the Break menu with its components. */
  	private JMenu getMenuBreak()
  	{  	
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
  	
//	****************************************************************************
  	
  	/** Makes the Models menu with its components. */
  	private JMenu getMenuModify()
  	{
  		
  		 menuModify.removeAll();
         menuModify.setMnemonic(KeyEvent.VK_V); 
        
         menuModify.add(itemDelete);
      		itemDelete.removeListeners();
      		itemDelete.setCommand(cmdDelete);
      		itemDelete.addActionListener(this);
      		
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

         menuModify.add(itemStretch);  
         	itemStretch.removeListeners();
         	itemStretch.setCommand(cmdStretch); 
         	itemStretch.addActionListener(this);         	
         	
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
        
        menuModify.add(itemMakeRegion);
	  		itemMakeRegion.removeListeners();
	  		itemMakeRegion.setCommand(cmdRegion);
	  		itemMakeRegion.addActionListener(this);
	  		
	    menuModify.addSeparator(); 	  		

        menuModify.add(itemMakeHole);  
        	itemMakeHole.removeListeners();
        	itemMakeHole.setCommand(cmdMakeHole); 
        	itemMakeHole.addActionListener(this);
        	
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
        	itemRemoveHole.addActionListener(this); 
            
         menuModify.addSeparator();          	
         	
         menuModify.add(getMenuInquiry());             
    		    		
  		return menuModify;
  	}
  		
//  ****************************************************************************
  	
  	 /** Makes the Window menu with its components. */
  	 private JMenu getMenuWindow()
  	 {
  		 menuWindow.removeAll();
         menuWindow.setMnemonic(KeyEvent.VK_W);	
         
         menuWindow.add(itemCascade);
         	itemCascade.setCommand(cmdCascadeView);
         	itemCascade.addActionListener(this);
         	itemCascade.setMnemonic(KeyEvent.VK_C);
         	
         
         menuWindow.add(itemTile);
         	itemTile.setCommand(cmdTileView);
         	itemTile.addActionListener(this);
         	itemTile.setMnemonic(KeyEvent.VK_T);
         	
//        menuWindow.add(itemHelp);
//        	itemHelp.setCommand(cmdOpenHelp);
//        	itemHelp.addActionListener(this);        	
         	
  	  	return menuWindow;	
  	 }
  	 
//   ***************************************************************************  	 
  	
  	 /** Makes the Settings menu with its components. */
      private JMenu getMenuSettings()
      {	 
    	 menuSettings.removeAll();
         menuSettings.setMnemonic(KeyEvent.VK_S);
          
         menuSettings.add(itemShowAxis);
          	itemShowAxis.removeListeners();
          	itemShowAxis.setCommand(cmdAxisSettings);
          	itemShowAxis.addActionListener(this); 
                	                 		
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
         	itemLimits.setCommand(cmdLimitsSettings);
         	itemLimits.addActionListener(this);      	    
      	     	
         menuSettings.add(itemGrid);
             itemGrid.removeListeners();
             itemGrid.setCommand(cmdGridSettings);
             itemGrid.addActionListener(this);          	
         		
    	 return menuSettings;
      }
      
//   ***************************************************************************       
  	/** Makes the View menu with its components. */
  	private JMenu getMenuView()
  	{
  		menuView.removeAll();
  		menuView.setMnemonic(KeyEvent.VK_V);
  		
  		menuView.add(itemAddView);
  			itemAddView.removeListeners();
  			itemAddView.setCommand(cmdAddView);
  			itemAddView.addActionListener(this);
  			
  			  			
  		menuView.add(itemViews);   
  			itemViews.removeListeners();
            itemViews.setToolTipText("Manager Models and Views.");
    		itemViews.setCommand(cmdModelView);
    		itemViews.addActionListener(this);
    		
    					
  		menuView.addSeparator();
  		
  		menuView.add(itemRedraw);
			itemRedraw.removeListeners();
			itemRedraw.setCommand(cmdRedraw);
			itemRedraw.addActionListener(this);
			
			
	  	menuView.add(itemPan);
	  		itemPan.removeListeners();
	  		itemPan.setCommand(cmdPan);
	  		itemPan.addActionListener(this);			
  		
  		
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
  	  	
  	  	menuView.add(itemShowOnly);
  	  		itemShowOnly.removeListeners();
  	  		itemShowOnly.setCommand(cmdShowOnly);
  	  		itemShowOnly.addActionListener(this);
  	  		
  	  		
  	  			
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
  			
  	    return menuView;					
  	}

//    ****************************************************************************
  	
  	/** Makes the Draw menu with its components. */
  	private JMenu getMenuDraw()
  	{
  		menuDraw.removeAll();
  		menuDraw.setMnemonic(KeyEvent.VK_D);
  		
  		menuDraw.add(itemDrawVertex);
  			itemDrawVertex.removeListeners();
  			itemDrawVertex.setCommand(cmdVertex);
  			itemDrawVertex.addActionListener(this);
  		
  		menuDraw.add(itemDrawEdge);
  			itemDrawEdge.removeListeners();
  			itemDrawEdge.setCommand(cmdEdge);
  			itemDrawEdge.addActionListener(this);
  			
  	   menuDraw.add(itemPolyline);
  	    	itemPolyline.removeListeners();
  	        itemPolyline.setCommand(cmdPolyEdge);
  			itemPolyline.addActionListener(this); 
  			
  	  menuDraw.addSeparator();  			
  			
  	    menuDraw.add(itemRectangle);
  	  	    itemRectangle.removeListeners();
  	  	    itemRectangle.setCommand(cmdDrawRectangle);
  	  	    itemRectangle.addActionListener(this);  			
  			  	  		
  	  	menuDraw.add(itemDrawFaceR);
  	  		itemDrawFaceR.removeListeners();
  	  		itemDrawFaceR.setCommand(cmdFace);
  	  		itemDrawFaceR.addActionListener(this); 
  	  		
  	    menuDraw.add(itemDrawFaceC);
  	  		itemDrawFaceC.removeListeners();
  	  		itemDrawFaceC.setCommand(cmdFaceCir);
  	  		itemDrawFaceC.addActionListener(this);   	  		
  	  		
  	  	menuDraw.addSeparator();
  	  	
  		menuDraw.add(itemQuad);
  			itemQuad.removeListeners();
  	        itemQuad.setCommand(cmdDrawQuadCurve);
  			itemQuad.addActionListener(this);
  			
  		menuDraw.add(itemCubic);
  			itemCubic.removeListeners();
  	        itemCubic.setCommand(cmdDrawCubicCurve);
  			itemCubic.addActionListener(this); 
  			
  	  	menuDraw.add(itemDrawCircle);
  	  		itemDrawCircle.removeListeners();
  	  		itemDrawCircle.setCommand(cmdDrawCircle);
  	  		itemDrawCircle.addActionListener(this);
  	  		
  	  	menuDraw.add(itemDrawArc);
  	  		itemDrawArc.removeListeners();
  	  		itemDrawArc.setCommand(cmdDrawArc);
  	  		itemDrawArc.addActionListener(this);   	  		
  	        
  	    menuDraw.addSeparator();
  	    
	  	menuDraw.add(itemDrawBeam);
	  	itemDrawBeam.removeListeners();
	  	itemDrawBeam.setCommand(cmdDrawBeam);
	  	itemDrawBeam.setEnabled(true);
	  	itemDrawBeam.addActionListener(this);   	    
  	    
  	  	menuDraw.add(itemDrawFrame);
  	  		itemDrawFrame.removeListeners();
  	  		itemDrawFrame.setCommand(cmdDrawFrame);
  	  		itemDrawFrame.setEnabled(true);
  	  		itemDrawFrame.addActionListener(this); 
  	  		
  	  	menuDraw.add(itemDrawGrid);
  	  		itemDrawGrid.removeListeners();
  	  		itemDrawGrid.setCommand(cmdDrawGrid);
  	  		itemDrawGrid.setEnabled(true);
  	  		itemDrawGrid.addActionListener(this);   	  		
  			
  	    return menuDraw;	
  	}
  	
//  ****************************************************************************
  	
  	/** Makes the Edit menu with its components. */
  	private JMenu getMenuEdit()
  	{	
  		menuEdit.removeAll();
  		menuEdit.setMnemonic(KeyEvent.VK_E);
  		
      	menuEdit.add(itemUndo);
      		itemUndo.removeListeners();
      		itemUndo.setEnabled(true);
          	itemUndo.setCommand(((InsaneInterface)this.getOwner()).getUndoCmd());
          	itemUndo.addActionListener(this);          	
          
          menuEdit.add(itemRedo);
          	itemRedo.removeListeners();
          	itemRedo.setEnabled(true);
          	itemRedo.setCommand(((InsaneInterface)this.getOwner()).getRedoCmd());
          	itemRedo.addActionListener(this);
          
          menuEdit.addSeparator();
          
          menuEdit.add(itemCut);
          	itemCut.setEnabled(false);
          	itemCut.addActionListener(this);
          	
          menuEdit.add(itemCopy);
          	itemCopy.setEnabled(false);
          	itemDelete.addActionListener(this);
          	          
          menuEdit.add(itemPaste);
          	itemPaste.setEnabled(false);
          	itemPaste.addActionListener(this);
          	          
          menuEdit.addSeparator();          	
          
          menuEdit.add(itemDelete);
          	itemDelete.removeListeners();
      		itemDelete.setCommand(cmdDelete);
      		itemDelete.addActionListener(this);    
          
          menuEdit.add(itemCancel);
          	itemCancel.removeListeners();
          	itemCancel.setCommand(cmdCancel);
          	itemCancel.addActionListener(this);  
          	//itemCancel.setAccelerator(KeyStroke.getKeyStroke("Esc"));
  		
  	    return menuEdit;	
  	}
  	
//  **************************************************************************** 
  	
  	/** Makes the Select menu. */
  	private JMenu getMenuSelect()
  	{
  		menuSelect.removeAll();
  		menuSelect.setMnemonic(KeyEvent.VK_S);
  		
  		menuSelect.add(itemSelect);
  		    itemSelect.removeListeners();
  			itemSelect.setCommand(cmdSelectObj);
  			itemSelect.addActionListener(this);
  			
  			
  		menuSelect.add(itemSelectByLine); 			
  			itemSelectByLine.removeListeners();
  			itemSelectByLine.setCommand(cmdSelectByLine);
  			itemSelectByLine.addActionListener(this);
  			
  	  	menuSelect.add(itemSelectByWindow); 			
  			itemSelectByWindow.removeListeners();
  			itemSelectByWindow.setCommand(cmdSelectByWindow);
  			itemSelectByWindow.addActionListener(this); 	  			
  			
  		menuSelect.addSeparator();
  		
       	menuSelect.add(itemSelAllVertex);
      		itemSelAllVertex.removeListeners();
      		itemSelAllVertex.setCommand(cmdSelectAllVertex);
      		itemSelAllVertex.addActionListener(this); 			  		
  		
  		menuSelect.add(itemSelAllEdges);
  			itemSelAllEdges.removeListeners();
      		itemSelAllEdges.setCommand(cmdSelectAllEdges);
      		itemSelAllEdges.addActionListener(this);

      	menuSelect.add(itemSelAllFaces);
      		itemSelAllFaces.removeListeners();
      		itemSelAllFaces.setCommand(cmdSelectAllFaces);
      		itemSelAllFaces.addActionListener(this);   
      		
      	menuSelect.addSeparator();      		
      	
      	menuSelect.add(itemSelectAll);
  		itemSelectAll.removeListeners();
			itemSelectAll.setCommand(cmdSelectAll);
			itemSelectAll.addActionListener(this);
			
	    menuSelect.addSeparator();
			
        menuSelect.add(itemUnSelectAll);
        	itemUnSelectAll.removeListeners();
      		itemUnSelectAll.setCommand(cmdSelectClear);
      		itemUnSelectAll.addActionListener(this);
      		      				
  		return menuSelect;
  	}	
  	
  	
//	****************************************************************************
//	                             ToolBars   
//	****************************************************************************      

  	/** Makes the ToolBar File with its components. */
  	private JToolBar getToolBarFile()
  	{   
  		fileToolBar.removeAll();
  		fileToolBar.setFloatable(true);

  		fileToolBar.add(btnNewMdl);
  		setDimensionButtons(btnNewMdl);
	  		btnNewMdl.removeListeners();
	  		btnNewMdl.setCommand(cmdNewModel);
	  		btnNewMdl.addActionListener(this);    	  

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
	  		btnUndo.setCommand(((InsaneInterface)this.getOwner()).getUndoCmd());
	  		btnUndo.addActionListener(this);
	  	
		fileToolBar.add(btnRedo);
			setDimensionButtons(btnRedo);
			btnRedo.removeListeners();
			btnRedo.setCommand(((InsaneInterface)this.getOwner()).getRedoCmd());
			btnRedo.addActionListener(this);
			
		fileToolBar.addSeparator();				
			
		fileToolBar.add(btnMdlViews);
	  		setDimensionButtons(btnMdlViews);
	  		btnMdlViews.removeListeners();
	  		btnMdlViews.setCommand(cmdModelView);
	  		btnMdlViews.addActionListener(this);	

	  	fileToolBar.add(btnAddView);
	  		setDimensionButtons(btnAddView);
	  		btnAddView.removeListeners();
	  		btnAddView.setCommand(cmdAddView);
	  		btnAddView.addActionListener(this);				

  		return fileToolBar;
  	}
  	
//	****************************************************************************  	

  	/** Makes the ToolBar Zoom with its components. */
  	private JToolBar getToolBarSettings()
  	{	
  		settingsToolBar.removeAll();
  		settingsToolBar.setFloatable(true);
  		
  		settingsToolBar.add(btnAxis);
  			setDimensionButtons(btnAxis);
  			btnAxis.removeListeners();
  			btnAxis.setCommand(cmdAxisSettings);
  			btnAxis.addActionListener(this);
  	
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

//	****************************************************************************  	

  	/** Makes the ToolBar Zoom with its components. */
  	private JToolBar getToolBarZoom()
  	{	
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
  	
  	
//	****************************************************************************  	

  	/** Makes the ToolBar MouseMotion with its components. */
  	private JToolBar getToolBarMouse()
  	{	  		
  		mouseToolBar.removeAll();
  		mouseToolBar.setFloatable(true);
  		
  		mouseToolBar.add(btnPan);
  			setDimensionButtons(btnPan);
	  		btnPan.removeListeners();
	  		btnPan.setCommand(cmdPan);
	  		btnPan.addActionListener(this); 
	
	  	mouseToolBar.add(btnScaleView);
	  		setDimensionButtons(btnScaleView);
	  		btnScaleView.removeListeners();
	  		btnScaleView.setCommand(setScaleMouseCmd);
	  		btnScaleView.addActionListener(this);
		
   		mouseToolBar.add(btnSpin);
   			setDimensionButtons(btnSpin);
   			btnSpin.removeListeners();
   			btnSpin.setCommand(setSpinMouseCmd);
   			btnSpin.addActionListener(this);
		
   		mouseToolBar.add(btnRotation);
   			setDimensionButtons(btnRotation);
   			btnRotation.removeListeners();
   			btnRotation.setCommand(setRotationMouseCmd);
   			btnRotation.addActionListener(this);  
   		
  		return mouseToolBar;
  	}
  	
//	****************************************************************************  	

  	/** Makes the ToolBar GeoTransform with its components. */
  	private JToolBar getToolBarView()
  	{	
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
  			
  					
  		NumberFormat numberFormat = (DecimalFormat)NumberFormat.getNumberInstance(Locale.UK);
  		numberFormat.setMaximumFractionDigits(0);
  		Dimension dim = new Dimension(30,30);
  		dcf_angIncr.setFormat(numberFormat);
  		dcf_angIncr.setColumns(4);
  		dcf_angIncr.setValue(10);
  		dcf_angIncr.setSize(dim);
  		dcf_angIncr.setPreferredSize(dim);
  		dcf_angIncr.setMinimumSize(dim);
  		dcf_angIncr.setMaximumSize(dim); 
  		dcf_angIncr.setAlignmentX(0.0F);
  		dcf_angIncr.setAlignmentY(0.0F);
  		dcf_angIncr.setHorizontalAlignment(JTextField.CENTER);
  		viewToolBar.add(dcf_angIncr);
		dcf_angIncr.removeListeners();
  		dcf_angIncr.addActionListener(this); 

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
  	
  	
//	****************************************************************************  	

  	/** Makes the ToolBar Work Plane. */
//  	private JToolBar getToolBarWorkPlane()
//  	{
//  		workPlaneToolBar.removeAll();
//  		workPlaneToolBar.setFloatable(true);
//  		  		
//  		Dimension dim = new Dimension(115,30);
//  		btnWorkPlane.setSize(dim);
//  		btnWorkPlane.setPreferredSize(dim);
//  		btnWorkPlane.setMinimumSize(dim);
//  		btnWorkPlane.setMaximumSize(dim);
//
//  		workPlaneToolBar.add(btnWorkPlane);
//  			btnWorkPlane.removeListeners();
//  			btnWorkPlane.setCommand(cmdWorkPlane);
//  			btnWorkPlane.addActionListener(this);
//  		
//  		return workPlaneToolBar;
//  	} 
  	
//	****************************************************************************  	

  	/** Makes the ToolBar Elev. */
  	private JToolBar getToolBarZPlane()
  	{
  		elevToolBar.removeAll();
  		elevToolBar.setFloatable(true);
  		
  		NumberFormat numberFormat = (DecimalFormat)NumberFormat.getNumberInstance(Locale.UK);
  		numberFormat.setMaximumFractionDigits(2);
  		numberFormat.setMinimumFractionDigits(2);
  		Dimension dim = new Dimension(50,28);
  		zCoord.setFormat(numberFormat);
  		zCoord.setColumns(6);
  		zCoord.setValue(0.00);
  		zCoord.setSize(dim);
  		zCoord.setPreferredSize(dim);
  		zCoord.setMinimumSize(dim);
  		zCoord.setMaximumSize(dim); 
  		
  		zCoord.setHorizontalAlignment(JTextField.CENTER);
		zCoord.removeListeners();
  		zCoord.addActionListener(this); 
  		
  		dim = new Dimension(55,28);
  		lbl_zCoord.setSize(dim);
  		lbl_zCoord.setPreferredSize(dim);
  		lbl_zCoord.setMinimumSize(dim);
  		lbl_zCoord.setMaximumSize(dim);
  		elevToolBar.add(lbl_zCoord);
  		elevToolBar.add(zCoord);
  		
  		return elevToolBar;
  	}  	


//	****************************************************************************

  	/** Makes the ToolBar Draw with its components. */
  	private JToolBar getToolBarDraw()
  	{
  		drawToolBar.removeAll();
  		drawToolBar.setFloatable(true);

  		drawToolBar.add(btnVertex);
  		setDimensionButtons(btnVertex);
  			btnVertex.removeListeners();
  			btnVertex.setCommand(cmdVertex);
  			btnVertex.addActionListener(this);

  		drawToolBar.add(btnEdge);
  			setDimensionButtons(btnEdge);
  			btnEdge.removeListeners();
  			btnEdge.setCommand(cmdEdge);
  			btnEdge.addActionListener(this);
  			
  	    drawToolBar.add(btnPolyEdge);
  	    setDimensionButtons(btnPolyEdge);
  	    	btnPolyEdge.removeListeners();
        	btnPolyEdge.setCommand(cmdPolyEdge);
        	btnPolyEdge.addActionListener(this);
        	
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
        	
    	drawToolBar.add(btnFaceC);
    		setDimensionButtons(btnFaceC);
        	btnFaceC.removeListeners();
			btnFaceC.setCommand(cmdFaceCir);
			btnFaceC.addActionListener(this);        	
        	
        drawToolBar.add(btnRectangle);
        	setDimensionButtons(btnRectangle);
        	btnRectangle.removeListeners();
        	btnRectangle.setCommand(cmdDrawRectangle);
        	btnRectangle.addActionListener(this);         	
        	  		
        drawToolBar.add(btnFace);
        	setDimensionButtons(btnFace);
        	btnFace.removeListeners();
			btnFace.setCommand(cmdFace);
			btnFace.addActionListener(this);
			
		drawToolBar.add(btnBeam);
			setDimensionButtons(btnBeam);
			btnBeam.removeListeners();
			btnBeam.setCommand(cmdDrawBeam);
			btnBeam.addActionListener(this); 			
			
		drawToolBar.add(btnFrame);
			setDimensionButtons(btnFrame);
		    btnFrame.removeListeners();
    		btnFrame.setCommand(cmdDrawFrame);
    		btnFrame.addActionListener(this);
    		
    	drawToolBar.add(btnGrid);
			setDimensionButtons(btnGrid);
		    btnGrid.removeListeners();
    		btnGrid.setCommand(cmdDrawGrid);
    		btnGrid.addActionListener(this);     		

  		return drawToolBar;
  	}
  	
//	****************************************************************************	

  	/** Makes the ToolBar Select with its components. */
  	private JToolBar getToolBarSelect()
  	{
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
  	
//	****************************************************************************	

  	/** Makes the ToolBar Modify with its components. */
  	private JToolBar getToolBarInquiry()
  	{
  		inquiryToolBar.removeAll();
  		
  		inquiryToolBar.add(btnDistance);
  			setDimensionButtons(btnDistance);
  			btnDistance.removeListeners();
  			btnDistance.setCommand(cmdDistance);
  			btnDistance.addActionListener(this);
  			
  	  	inquiryToolBar.add(btnListObject);
  	  		setDimensionButtons(btnListObject);
  	  		btnListObject.removeListeners();
  	  		btnListObject.setCommand(cmdList);
  	  		btnListObject.addActionListener(this);  			
			
  		return inquiryToolBar;
  	}
  
//	****************************************************************************	

  	/** Makes the ToolBar Modify with its components. */
  	private JToolBar getToolBarModify()
  	{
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
  	  		  	  		  		
  	  	modifyToolBar.add(btnStretch);
  	  		setDimensionButtons(btnStretch);
  	  		btnStretch.removeListeners();
  	  		btnStretch.setCommand(cmdStretch);
  	  		btnStretch.addActionListener(this);   	  		
  	  		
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
  	  	 	
  	  	 modifyToolBar.add(btnRegion);
  	  	 	setDimensionButtons(btnRegion);
        	btnRegion.removeListeners();
        	btnRegion.setCommand(cmdRegion);
        	btnRegion.addActionListener(this);
        	
     	 modifyToolBar.add(btnMakeHole);
     	 	setDimensionButtons(btnMakeHole);
     	 	btnMakeHole.removeListeners();
     	 	btnMakeHole.setCommand(cmdMakeHole);
     	 	btnMakeHole.addActionListener(this);          	
  				
  		return modifyToolBar;
  	}
  	
//  ****************************************************************************
  	
  	/** Return the angle increment to rotations. */
  	public double getAngIncr()
  	{
  		return Double.valueOf(dcf_angIncr.getText());
  	}
 
//  ****************************************************************************  	
  	
  	/**
	 * @return the btnWorkPlane
	 */
	public static CmdButton getBtnWorkPlane() {
		return btnWorkPlane;
	}  	
	
//  ****************************************************************************
  	
  	/** Return the current Z coord. */
  	public double getZCoord()
  	{
  		return zCoord.getValue();
  	}	
  	
//  ****************************************************************************

	/** Sets the dimension for the buttons. */
  	private void setDimensionButtons(CmdButton btn)
  	{
  		Dimension dim = new Dimension(30,30);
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
	
}//end of this class