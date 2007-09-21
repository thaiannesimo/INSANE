package br.ufmg.dees.insane.ui.rich.mesh.view;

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

import br.ufmg.dees.insane.commons.InsaneConstants;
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
import br.ufmg.dees.insane.model.prep.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.PrepModel;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.AxisSettingsCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.BreakRelativeCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.CloseCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.ColorsSettingsCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.DivideEdgesCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.ExitCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.HideSelectedCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.ListElementsCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.MeshModelListCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.MeshToFramedMdlCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.NewViewCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.NodeForcesCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.NodePreDisplacementsCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.NodeRestraintsCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.NodeSpringCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.NotImplementedCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.OpenMeshCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.SaveFileAsCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.SaveFileCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.SelectAllEdgesCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.SelectAllFacesCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.SelectAllVertexCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.SelectClearCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.SetDistanceCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.SetRotationXCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.SetRotationYCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.SetRotationZCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.SetSelectByLineCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.SetSelectByWindowCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.SetSelectCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.SetSelectEdgesCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.SetSelectFacesCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.SetSelectVertexCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.SettingsCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.ShowAllCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.ShowOnlyCommand;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.DecimalField;

//  ****************************************************************************
/**
 * This class makes an Intenalframe for a Desktop
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since october 2006
 * @version 11/09/2007
 */
public class InternalInterfaceMesh extends InsaneInternalInterface {
	
	private static final long serialVersionUID = 1L;
	
	private Locale currentLocale;
	private static DecimalField dcf_angIncr = new DecimalField();
	
	private Command cmdInformation = new NotImplementedCommand(this);
	
    // File Commands 
    private Command cmdOpenMesh = new OpenMeshCommand(this);
    private Command cmdSaveFile = new SaveFileCommand(this);
    private Command cmdSaveFileAs = new SaveFileAsCommand(this);
    private Command cmdClose = new CloseCommand(this);
    private Command cmdExit = new ExitCommand(this);
	
    
    // Windows Commands
    private Command cmdTileView = new TileViewCommand(this);
	private Command cmdCascadeView = new CascadeViewCommand(this);
    private Command cmdAddView = new NewViewCommand(this);
    private Command cmdModelsAndViews = new MeshModelListCommand(this);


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
	private Command setScaleMouseCmd = new SetScaleMouseCommand(this);
	private Command setRotationMouseCmd = new SetRotationMouseCommand(this);
	private Command setSpinMouseCmd = new SetSpinMouseCommand(this);

	private Command cmdSetPlanXY = new SetPlanXYCommand(this);
	private Command cmdSetPlanXZ = new SetPlanXZCommand(this);
	private Command cmdSetPlanYZ = new SetPlanYZCommand(this);
	private Command cmdRotationX = new SetRotationXCommand(this);
	private Command cmdRotationY = new SetRotationYCommand(this);
	private Command cmdRotationZ = new SetRotationZCommand(this);
	private Command cmdPerspectiveSE = new SetPerspectiveSECommand(this);
	private Command cmdPerspectiveSW = new SetPerspectiveSWCommand(this);
	private Command cmdHideSelected = new HideSelectedCommand(this);
	private Command cmdShowOnly = new ShowOnlyCommand(this);
	private Command cmdShowAll = new ShowAllCommand(this);

	
    // Select Commands
	private Command cmdSelectObj = new SetSelectCommand(this);
	private Command cmdSelectByLine = new SetSelectByLineCommand(this);
	private Command cmdSelectByWindow = new SetSelectByWindowCommand(this);
	private Command cmdSelectAllFaces = new SelectAllFacesCommand(this);
	private Command cmdSelectAllEdges = new SelectAllEdgesCommand(this);
	private Command cmdSelectAllVertex = new SelectAllVertexCommand(this);
	private Command cmdSelectAll = new SelectAllCommand(this);
	private Command cmdSelectClear = new SelectClearCommand(this);
	private Command cmdSelectOnlyVertex = new SetSelectVertexCommand(this);
	private Command cmdSelectOnlyEdges = new SetSelectEdgesCommand(this);
	private Command cmdSelectOnlyFaces = new SetSelectFacesCommand(this);
	
	// Mesh Command
	private Command cmdBreakRelative = new BreakRelativeCommand(this);
	private Command cmdDivideFrames = new DivideEdgesCommand(this);
	
	
	// Node Attribute Commands
	private Command nodeRestraintsCmd = new NodeRestraintsCommand(this);
	private Command nodeForcesCmd = new NodeForcesCommand(this);
	private Command nodePreDisplacementsCmd = new NodePreDisplacementsCommand(this);
	private Command nodeSpringCmd = new NodeSpringCommand(this);
	
	
	// Inqyuiry Commands
	//  private Command cmdList = new InquiryCommand(this);
	private Command cmdDistance = new SetDistanceCommand(this);

	
    // Settings Commands
	private Command cmdSettings = new SettingsCommand(this);
	private Command cmdAxisSettings = new AxisSettingsCommand(this);
	private Command cmdColorsSettings = new ColorsSettingsCommand(this);
		
		
    // Mesh Commnads
	private Command cmdTransformToFem = new MeshToFramedMdlCommand(this);
	
	
    private Command cmdListElements = new ListElementsCommand(this);
	
    
//	****************************************************************************
//                           Menu Itens
//  ****************************************************************************	
	
	// Menu File
	private static JMenu menuFile = new JMenu();
	private static CmdMenu itemOpen = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Open16.gif")));
    private static CmdMenu itemSave = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Save16.gif")));
    private static CmdMenu itemSaveAs = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SaveAs16.gif")));
    private static CmdMenu itemClose = new CmdMenu();
    private static CmdMenu itemPrint = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Print16.gif")));
    private static CmdMenu itemExit = new CmdMenu();
    
    
	// Menu Inquiry
	private static JMenu menuInquiry = new JMenu();
	private static CmdMenu itemInquiry = new CmdMenu();
	private static CmdMenu itemDist = new CmdMenu();
	private static CmdMenu itemListElements = new CmdMenu();

	
	// Menu Window
	private static JMenu menuWindow = new JMenu();
    private static CmdMenu itemCascade = new CmdMenu();
    private static CmdMenu itemTile = new CmdMenu();
    
    
    // Menu Settings
	private static JMenu menuSettings = new JMenu();
    private static CmdMenu itemToolBars = new CmdMenu();
    private static CmdMenu itemShowAxis = new CmdMenu();
    private static CmdMenu itemGrid = new CmdMenu();
    private static CmdMenu itemLimits = new CmdMenu();
    private static CmdMenu itemVEF = new CmdMenu();
    private static CmdMenu itemColors = new CmdMenu();
    
   
	// Menu Edit
    private static JMenu menuEdit = new JMenu();
    private static CmdMenu itemUndo = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Undo16.gif")));
    private static CmdMenu itemRedo = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redo16.gif")));
    private static CmdMenu itemCut = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Cut16.gif")));
    private static CmdMenu itemCopy = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Copy16.gif")));
    private static CmdMenu itemPaste = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Paste16.gif")));
    private static CmdMenu itemDelete = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Delete16.gif")));

   
    // Menu Select
	private static JMenu menuSelect = new JMenu();
	private static CmdMenu itemSelect = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Selection.gif")));
	private static CmdMenu itemSelectByLine = new CmdMenu();
	private static CmdMenu itemSelectByWindow = new CmdMenu();
	public static CmdMenu itemSelAllVertex = new CmdMenu();
	public static CmdMenu itemSelAllEdges = new CmdMenu();
	public static CmdMenu itemSelAllFaces = new CmdMenu();
	private static CmdMenu itemSelectAll = new CmdMenu();
	private static CmdMenu itemUnSelectAll = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionClear16.gif")));
   
    
    // Menu View
	private static JMenu menuView = new JMenu();
	private static CmdMenu itemAddView = new CmdMenu();
	private static CmdMenu itemViews = new CmdMenu();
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
	private static CmdMenu itemXYPlan = new CmdMenu();
	private static CmdMenu itemXZPlan = new CmdMenu();
	private static CmdMenu itemYZPlan = new CmdMenu();
	private static CmdMenu itemPerspectSE = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Iso-SE.gif")));
	private static CmdMenu itemPerspectSW = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Iso-SW.gif")));
	private static CmdMenu itemRotationX = new CmdMenu();
	private static CmdMenu itemRotationY = new CmdMenu();
	private static CmdMenu itemRotationZ = new CmdMenu();
	
	
	// Menu Mesh
    private static JMenu menuMesh = new JMenu();
    private static CmdMenu itemBreak = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Break16.gif")));
    private static CmdMenu itemDivide = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Divide16.gif")));
    private static CmdMenu itemTransformToFEM = new CmdMenu();
    private static CmdMenu itemMkCurve = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/AddCurve16.gif")));
	private static CmdMenu itemMkRegion2 = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Lofting16.gif")));
	private static CmdMenu itemMkRegion3 = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Trilinear16.gif")));
	private static CmdMenu itemMkRegion4 = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Bilinear16.gif"))); 
	//private static CmdMenu itemAnalysisModel = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/AnalysisModel16.gif")));
	
	
	// Menu Node
    private static JMenu menuNode = new JMenu();
    //private static CmdMenu itemNAngle = new CmdMenu("Angle", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/NodeAngle16.gif")));
	private static CmdMenu itemNRestraints = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Restraint16.gif")));
	private static CmdMenu itemNPreDisplacements = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Displace16.gif")));
	private static CmdMenu itemNSpring = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Spring16.gif")));
    
    
	// Menu Elemento
	private static JMenu menuElement = new JMenu();
	//private static CmdMenu itemEAnalysis = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/AnalysisModel16.gif")));
	private static CmdMenu itemEMaterial = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Material16.gif")));
	private static CmdMenu itemECrossSection = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CrossSection16.gif")));
	private static CmdMenu itemELiberations = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Liberation16.gif")));
	private static CmdMenu itemETempChanges = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/TempChange16.gif")));
	private static CmdMenu itemEPreStrains = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PreStrains16.gif")));
	private static CmdMenu itemEIniEqNForce = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/IniEqForce16.gif")));
	private static CmdMenu itemEElasticConnections = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ElasticConnections16.gif")));
	
	
	// Menu Elemento
	private static JMenu menuLoads = new JMenu();
	private static CmdMenu itemCombin = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadComb16.gif")));
	private static CmdMenu itemNForces = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadNC16.gif")));
	private static CmdMenu itemECForces = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadEC16.gif")));
	private static CmdMenu itemEDForces= new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadED16.gif")));
	
	
//	****************************************************************************
//                              ToolBars Butons  
//  ****************************************************************************		
	
	// ToolBar File
	private static JToolBar fileToolBar = new JToolBar();
	private static CmdButton btnOpen = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Open16.gif")));
	private static CmdButton btnSave = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Save16.gif")));
	private static CmdButton btnSaveAs = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SaveAs16.gif")));
    private static CmdButton btnUndo = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Undo16.gif")));
    private static CmdButton btnRedo = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redo16.gif")));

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
	private static JToolBar mouseToolBar = new JToolBar();
    private static CmdButton btnPan = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PanOpenIcon.gif")));
	private static CmdButton btnScale = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ScaleIcon.gif")));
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
	
	
	// ToolBar Select
    private static JToolBar selectToolBar = new JToolBar();
    private static CmdButton btnSelect = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Selection.gif")));
    private static CmdButton btnSelectVertex = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionV16.gif")));
    private static CmdButton btnSelectEdge = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionE16.gif")));
    private static CmdButton btnSelectFace = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionF16.gif")));
    private static CmdButton btnSelectClear = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SelectionClear16.gif")));
    
	// ToolBar Inquiry
    private static JToolBar inquiryToolBar = new JToolBar(); 
    private static CmdButton btnDistance = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Distance.gif")));
    private static CmdButton btnListObject = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ListObject.gif")));
    
    // ToolBar Settings
    private static JToolBar settingsToolBar = new JToolBar(); 
    private static CmdButton btnAxis   = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/AxisXYZ.gif")));
    private static CmdButton btnVEF    = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SettingsVEF.gif")));
    private static CmdButton btnColors = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Colors16.gif")));
    
    
    // ToolBar Mesh
    private static JToolBar meshToolBar = new JToolBar(); 
    private static CmdButton btnBreak = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Break16.gif")));
    private static CmdButton btnDivide = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Divide16.gif")));    
	private static CmdButton btnMkCurve = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/AddCurve16.gif")));
	private static CmdButton btnMkRegion2 = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Lofting16.gif")));
	private static CmdButton btnMkRegion3 = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Trilinear16.gif")));
	private static CmdButton btnMkRegion4 = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Bilinear16.gif")));
	//private static CmdButton btnAnalysisModel = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/AnalysisModel16.gif")));
	
	private static JToolBar nodeToolBar = new JToolBar();
    //private static CmdButton nodeAttributes = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/NodeParameters16.gif")));
	//private static CmdButton nodeAngle = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/NodeAngle16.gif")));
	private static CmdButton btnRestraints = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Restraint16.gif")));
	private static CmdButton btnPreDisplacements = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Displace16.gif")));
	private static CmdButton btnSpring = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Spring16.gif")));
	
	private static JToolBar elmToolBar = new JToolBar();
    //private static CmdButton elmAttributes = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ElmAttributes16.gif")));
	//private static CmdButton elmAnalysisModel = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/AnalysisModel16.gif")));
	private static CmdButton btnMaterial = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Material.gif")));
	private static CmdButton btnCrossSection = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Section.gif")));
	private static CmdButton btnLiberations = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Liberation16.gif")));	
	private static CmdButton btnTempChanges = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/TempChange16.gif")));
	private static CmdButton btnPreStrains = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PreStrains16.gif")));
	private static CmdButton btnIniEqNForce = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/IniEqForce16.gif")));
	private static CmdButton btnElasticConnections = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ElasticConnections16.gif")));
	
	
	private static JToolBar loadsToolBar = new JToolBar();	
	private static CmdButton btnCombin = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadComb16.gif")));
	private static CmdButton btnForces = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadNC16.gif")));
	private static CmdButton btnCForces = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadEC16.gif")));
	private static CmdButton btnDForces = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/LoadED16.gif")));

	private static JToolBar secmatToolBar = new JToolBar();	
	private static CmdButton btnSectionList = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SectionList.gif")));
	private static CmdButton btnMaterialList = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MaterialList.gif")));
		
	  
// *****************************************************************************
    
	/**
	 * The constructor method. <br>
	 * Calls the setInitialInterface() method throwing an exception.
	 */
	public InternalInterfaceMesh() {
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
		this.view =  new MeshView(this);
		
		// Makes the panelDraw
        this.drawArea.setLayout(new BorderLayout());
        this.drawArea.removeAll();
        this.drawArea.add(((MeshView)this.view).getDrawingArea(), BorderLayout.CENTER);
        this.drawArea.repaint();
        this.drawArea.updateUI(); 
        	
		// Updates the DrawingArea
        DrawingArea da = ((MeshView)this.view).getDrawingArea();
		da.setBackground(Color.black);
        da.removeAllCommands();
        da.setWheelCommand(cmdZoomWheel);
        da.setMouseWheelDraggedCmd(new SetWheelMoveMouseB2Command(this));
        da.setCursor();
        da.setClickedCommand(null);
        da.setZoom(((MeshViewState)this.view.getViewState()).getLimits());
		da.setRepainting(true);
		da.setGrid(false);
		da.setSnap(false);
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
		owner.setCoord("X= " + x, " |  Y= " + y, " |  Z= " );
	}	
	

//	****************************************************************************

	/** Sets the Mesh Model to this Internal Interface. */
	public void setMeshModel(PrepModel mdl)
	{
		MeshPrepController controller = (MeshPrepController)this.view.getController();
		controller.setMeshModel(mdl); 
	}
	
//  ****************************************************************************
	
	/** Returns the current controller.
	*@return The current controller.
	*/
    public MeshPrepController getController()
    {
        return (MeshPrepController)view.getController();
    }
    
//  ****************************************************************************  
    
	/** It's called after the model changes */
	public void update(Observable arg0, Object arg1) {
		
		this.getView().getDrawingArea().recompose();
		this.getView().getDrawingArea().repaint();
		
		MeshPrepModel meshModel = this.getController().getMeshModel();
		if (meshModel.hasChanged()) { meshModel.setIsModified(true); }

		this.setTitle("<+>  " + this.getController().getMeshModel().getName() + " - " + this.getName());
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
		return InsaneConstants.MODULE_MESH;
	}
	
//  ****************************************************************************
	
	@Override
	public ArrayList<JMenu> getMenuList()
	{
		ArrayList<JMenu> menus = new ArrayList<JMenu>();
		if (this.getController().getMeshModel().getFemModel() == null)
		{
			menus.add(getMenuEdit());
			menus.add(getMenuView());
			menus.add(getMenuSelect());
			menus.add(getMenuSettings());
			menus.add(getMenuMesh());
			menus.add(getMenuWindow());
		}
		else
		{
			menus.add(getMenuEdit());
			menus.add(getMenuView());
			menus.add(getMenuSelect());
			menus.add(getMenuSettings());
			menus.add(getMenuNode());
			menus.add(getMenuElement());
			menus.add(getMenuLoads());
			menus.add(getMenuWindow());
		}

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
		if (this.getController().getMeshModel().getFemModel() == null)
		{
			tbs.add(getToolBarFile());
			tbs.add(getToolBarSettings());
			tbs.add(getToolBarMesh());
		}
		else
		{
			tbs.add(getToolBarFile());
			tbs.add(getToolBarSettings());
			tbs.add(getToolBarSecMat());
			tbs.add(getToolBarNode());
			tbs.add(getToolBarLoads());
			tbs.add(getToolBarElement());
		}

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
  		frame.getItemOpenMesh().setCommand(cmdOpenMesh);
  	}
	
//  ****************************************************************************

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
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.view.InterfaceComponent#setAllLabels(java.util.Locale)
	 */
	public void setAllLabels(Locale currentLoc) 
	{
		this.currentLocale = currentLoc;
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", currentLocale);
		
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
		
		itemDivide.setText(bundle.getString("uiDivide"));
		itemBreak.setText(bundle.getString("uiBreak"));
		
		btnDivide.setToolTipText(bundle.getString("uiDivide"));
		btnBreak.setToolTipText(bundle.getString("uiBreak"));
		
		itemTransformToFEM.setText(bundle.getString("uiMesh_TransfToFEM"));
		
		itemMkCurve.setText(bundle.getString("uiMesh_MkCurve")); 
		itemMkRegion2.setText(bundle.getString("uiMesh_MkRegion2"));
		itemMkRegion3.setText(bundle.getString("uiMesh_MkRegion3"));
		itemMkRegion4.setText(bundle.getString("uiMesh_MkRegion4"));
		
		btnMkCurve.setToolTipText(bundle.getString("uiMesh_MkCurve"));
		btnMkRegion2.setToolTipText(bundle.getString("uiMesh_MkRegion2"));
		btnMkRegion3.setToolTipText(bundle.getString("uiMesh_MkRegion3"));
		btnMkRegion4.setToolTipText(bundle.getString("uiMesh_MkRegion4"));
		
		
		// Menu Node
		menuNode.setText(bundle.getString("uiFem_Node"));
		itemNRestraints.setText(bundle.getString("uiFem_Restraints"));
		itemNPreDisplacements.setText(bundle.getString("uiFem_PreDisplac"));
		itemNSpring.setText(bundle.getString("uiFem_Spring"));
		
		nodeToolBar.setName(bundle.getString("uiFem_Node"));
		btnRestraints.setToolTipText(bundle.getString("uiFem_Restraints"));
		btnPreDisplacements.setToolTipText(bundle.getString("uiFem_PreDisplac"));
		btnSpring.setToolTipText(bundle.getString("uiFem_Spring"));
		
		
		
		// Menu Element
		menuElement.setText(bundle.getString("uiFem_Element"));
		itemEMaterial.setText(bundle.getString("uiFem_Material"));
		itemECrossSection.setText(bundle.getString("uiFem_CrossSection"));
		itemELiberations.setText(bundle.getString("uiFem_Liberations"));
		itemETempChanges.setText(bundle.getString("uiFem_TempChanges"));
		itemEPreStrains.setText(bundle.getString("uiFem_PreStrains"));
		itemEIniEqNForce.setText(bundle.getString("uiFem_IniEquiNodeForces"));
		itemEElasticConnections.setText(bundle.getString("uiFem_ElasticConnec"));
		
		elmToolBar.setName(bundle.getString("uiFem_Element"));
		btnMaterial.setToolTipText(bundle.getString("uiFem_Material"));
		btnCrossSection.setToolTipText(bundle.getString("uiFem_CrossSection"));
		btnLiberations.setToolTipText(bundle.getString("uiFem_Liberations"));
		btnTempChanges.setToolTipText(bundle.getString("uiFem_TempChanges"));
		btnPreStrains.setToolTipText(bundle.getString("uiFem_PreStrains"));
		btnIniEqNForce.setToolTipText(bundle.getString("uiFem_IniEquiNodeForces"));
		btnElasticConnections.setToolTipText(bundle.getString("uiFem_ElasticConnec"));
		
		
		// ToolBar Section/Material
		secmatToolBar.setName(bundle.getString("uiSecMatToolBar"));
		btnMaterialList.setToolTipText(bundle.getString("uiFem_MaterialList"));
		btnSectionList.setToolTipText(bundle.getString("uiFem_SectionList"));
					

		// Menu Loads
		menuLoads.setText(bundle.getString("uiFem_Load"));
		itemCombin.setText(bundle.getString("uiFem_Combin"));
		itemNForces.setText(bundle.getString("uiFem_NForces"));
		itemECForces.setText(bundle.getString("uiFem_ECForces"));
		itemEDForces.setText(bundle.getString("uiFem_EDForces"));
		
		loadsToolBar.setName(bundle.getString("uiFem_Load"));
		btnCombin.setToolTipText(bundle.getString("uiFem_Combin"));
		btnForces.setToolTipText(bundle.getString("uiFem_NForces"));
		btnCForces.setToolTipText(bundle.getString("uiFem_ECForces"));
		btnDForces.setToolTipText(bundle.getString("uiFem_EDForces"));

		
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
		itemSelectAll.setText(bundle.getString("uiSelectAll"));
		itemUnSelectAll.setText(bundle.getString("uiUnselectAll"));
		
		selectToolBar.setName(bundle.getString("uiSelectToolBar"));
		btnSelect.setToolTipText(bundle.getString("uiMnuSelect"));
		btnSelectVertex.setToolTipText(bundle.getString("cmdSelect_msg20"));
		btnSelectEdge.setToolTipText(bundle.getString("cmdSelect_msg21"));
		btnSelectFace.setToolTipText(bundle.getString("cmdSelect_msg22"));
		btnSelectClear.setToolTipText(bundle.getString("uiUnselectAll"));
		
		if (this.getController().getMeshModel().getFemModel() == null)
		{
			itemSelAllVertex.setText(bundle.getString("uiSelectAllVertex"));
			itemSelAllEdges.setText(bundle.getString("uiSelectAllEdges"));
			itemSelAllFaces.setText(bundle.getString("uiSelectAllFaces"));
		}
		else
		{
			itemSelAllVertex.setText(bundle.getString("uiSelectAllNodes"));
			itemSelAllEdges.setText(bundle.getString("uiSelectAllBarElem"));
			itemSelAllFaces.setText(bundle.getString("uiSelectAllParElem"));
		}
		
		
		// Menu View
		menuView.setText(bundle.getString("uiMnuView"));
		itemAddView.setText(bundle.getString("uiAddView"));
		btnAddView.setToolTipText(bundle.getString("uiAddView"));
		
		itemViews.setText(bundle.getString("uiModelsAndViews"));
		btnMdlViews.setToolTipText(bundle.getString("uiModelsAndViews"));
		
		itemShowOnly.setText(bundle.getString("uiShowSelected"));
		itemHideSelected.setText(bundle.getString("uiHideSelected"));
		itemShowAll.setText(bundle.getString("uiShowAll"));
		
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
		
	}
	
	
//  ****************************************************************************	
	
	/** Method which executes the desired action to each command.*/
	public void actionPerformed(ActionEvent evt)
	{
		//((NewModelMeshCommand)this.cmdNewModel).setFrame((InsaneInterface)this.getOwner());
		CommandHolder obj = (CommandHolder)evt.getSource();
		obj.getCommand().execute();
	}
		
//  ****************************************************************************
//                                  Menus
//  ****************************************************************************

//  	/** Makes the Models menu with its components. */
//  	private JMenu getMenuInquiry()
//  	{  	
//  		menuInquiry.removeAll();
//  		menuInquiry.setMnemonic(KeyEvent.VK_T);
//  		
//    	menuInquiry.add(itemInquiry);
//    		itemInquiry.removeListeners();
//    		itemInquiry.setCommand(cmdInformation);//cmdList); 
//    		itemInquiry.addActionListener(this);
//    		itemInquiry.setMnemonic(KeyEvent.VK_I);
//    		  		
//  		
//    	menuInquiry.add(itemDist);
//    		itemDist.removeListeners();
//  			itemDist.setCommand(cmdInformation);//cmdDistance); 
//  			itemDist.addActionListener(this);
//  			itemDist.setMnemonic(KeyEvent.VK_D);
//  			
//  		return menuInquiry;
//  	}
  	

  		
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
                	    
         menuSettings.add(itemLimits);
          	itemLimits.removeListeners();
         	itemLimits.setCommand(cmdInformation);//cmdLimitsSettings);
         	itemLimits.addActionListener(this);      	    
      	     	
         menuSettings.add(itemGrid);
             itemGrid.removeListeners();
             itemGrid.setCommand(cmdInformation);//cmdGridSettings);
             itemGrid.addActionListener(this);
             		
         menuSettings.add(itemVEF);
          	itemVEF.removeListeners();
          	itemVEF.setCommand(cmdSettings);
          	itemVEF.addActionListener(this); 
          	
         menuSettings.add(itemColors);
          	itemColors.removeListeners();
          	itemColors.setCommand(cmdColorsSettings);
          	itemColors.addActionListener(this);          	
         		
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
    		itemViews.setCommand(cmdModelsAndViews);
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

  		menuSelect.add(itemSelAllFaces);
  			itemSelAllFaces.removeListeners();
  			itemSelAllFaces.setCommand(cmdSelectAllFaces);
  			itemSelAllFaces.addActionListener(this);
  			  		
  		
  		menuSelect.add(itemSelAllEdges);
  			itemSelAllEdges.removeListeners();
      		itemSelAllEdges.setCommand(cmdSelectAllEdges);
      		itemSelAllEdges.addActionListener(this);
      		
      		
      	menuSelect.add(itemSelAllVertex);
      		itemSelAllVertex.removeListeners();
      		itemSelAllVertex.setCommand(cmdSelectAllVertex);
      		itemSelAllVertex.addActionListener(this);
      		      	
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
  	
//  ****************************************************************************
  	
	 /** Makes the Mesh menu with its components. */
	 private JMenu getMenuMesh()
	 {
		menuMesh.removeAll();
		menuMesh.setMnemonic(KeyEvent.VK_N);
		
    	menuMesh.add(itemBreak);
	     	itemBreak.removeListeners();
	     	itemBreak.setCommand(cmdBreakRelative);
	     	itemBreak.addActionListener(this);   
		 
		menuMesh.add(itemDivide);
    		itemDivide.removeListeners();
    		itemDivide.setCommand(cmdDivideFrames);
    		itemDivide.addActionListener(this);
    		
    	menuMesh.addSeparator();  
    	
    	menuMesh.add(itemMkCurve);
    		itemMkCurve.removeListeners();
    		itemMkCurve.setCommand(cmdInformation);
    		itemMkCurve.addActionListener(this);    

    	menuMesh.add(itemMkRegion2);
    		itemMkRegion2.removeListeners();
    		itemMkRegion2.setCommand(cmdInformation);
    		itemMkRegion2.addActionListener(this);  

    	menuMesh.add(itemMkRegion3);
    		itemMkRegion3.removeListeners();
    		itemMkRegion3.setCommand(cmdInformation);
    		itemMkRegion3.addActionListener(this);  

    	menuMesh.add(itemMkRegion4);
    		itemMkRegion4.removeListeners();
    		itemMkRegion4.setCommand(cmdInformation);
    		itemMkRegion4.addActionListener(this);  
    	
  	    menuMesh.addSeparator();
  	     
  	    menuMesh.add(itemTransformToFEM);
		   	itemTransformToFEM.removeListeners();
		   	itemTransformToFEM.setCommand(cmdTransformToFem);
		   	itemTransformToFEM.addActionListener(this);  
		   
		menuMesh.addSeparator();		
		
		menuMesh.add(itemListElements); 
        	itemListElements.removeListeners();
    		itemListElements.setCommand(cmdListElements); 
    		itemListElements.addActionListener(this);	
    		
  		if (this.getController().getMeshModel().getDataStructure().getNumberOfFaces() == 0)
  		{
  			itemMkRegion2.setEnabled(false);
  			itemMkRegion3.setEnabled(false);
  			itemMkRegion4.setEnabled(false);
  		}
  		else
  		{
  			itemMkRegion3.setEnabled(true);
  			itemMkRegion3.setEnabled(true);
  			itemMkRegion4.setEnabled(true);
  		}    		

		 return menuMesh;
	 }
  	
//  ****************************************************************************
  	
 	 /** Makes the Node menu with its components. */
 	 private JMenu getMenuNode()
 	 {
 		menuNode.removeAll();
        menuNode.setMnemonic(KeyEvent.VK_N);
        
//        menuNode.add(itemNAngle);
//        itemNAngle.setCommand(cmdInformation);//nodeAngleCmd);
//        itemNAngle.addActionListener(this);
        
        menuNode.add(itemNRestraints);
        	itemNRestraints.setCommand(nodeRestraintsCmd);
        	itemNRestraints.addActionListener(this);
        
        menuNode.add(itemNPreDisplacements);
        	itemNPreDisplacements.setCommand(nodePreDisplacementsCmd);
        	itemNPreDisplacements.addActionListener(this);
		
		menuNode.add(itemNSpring);
        	itemNSpring.setCommand(nodeSpringCmd);
        	itemNSpring.addActionListener(this);
        
  		return menuNode;
 	 }
 	 
//   ****************************************************************************
   	
 	 /** Makes the Node menu with its components. */
 	 private JMenu getMenuElement()
 	 {
 		menuElement.removeAll();
 		menuElement.setMnemonic(KeyEvent.VK_N);
 		 
//		menuElement.add(itemEAnalysis);
//        itemEAnalysis.setCommand(cmdInformation);//elmAnalysisModelCmd);
//        itemEAnalysis.addActionListener(this);
//        itemEAnalysis.setMnemonic(KeyEvent.VK_A);
//		
		menuElement.add(itemEMaterial);
        	itemEMaterial.setCommand(cmdInformation);//elmMaterialCmd);
        	itemEMaterial.addActionListener(this);
		
		menuElement.add(itemECrossSection);
        	itemECrossSection.setCommand(cmdInformation);//elmCrossSectionCmd);
        	itemECrossSection.addActionListener(this);
				
		menuElement.add(itemETempChanges);
        	itemETempChanges.setCommand(cmdInformation);//elmTempChangesCmd);
        	itemETempChanges.addActionListener(this);
		
		menuElement.add(itemELiberations);
        	itemELiberations.setCommand(cmdInformation);//elmLiberationsCmd);
        	itemELiberations.addActionListener(this);
		
		menuElement.add(itemEPreStrains);
        	itemEPreStrains.setCommand(cmdInformation);//elmPreStrainsCmd);
        	itemEPreStrains.addActionListener(this);
		
		menuElement.add(itemEIniEqNForce);
        	itemEIniEqNForce.setCommand(cmdInformation);//elmIniEqNodalForcesCmd);
        	itemEIniEqNForce.addActionListener(this);
		
		menuElement.add(itemEElasticConnections);
        	itemEElasticConnections.setCommand(cmdInformation);//elmElasticConnectionsCmd);
        	itemEElasticConnections.addActionListener(this);
        	itemEElasticConnections.setEnabled(false); //Retirar quando corretamente implementado
		 		
   		return menuElement;
 	 }
 	 
//   ****************************************************************************
    	
 	 /** Makes the Load menu with its components. */
 	 private JMenu getMenuLoads()
 	 {
 		menuLoads.removeAll();
 		menuLoads.setMnemonic(KeyEvent.VK_L);
 		
 		menuLoads.add(itemCombin);
 		itemCombin.setCommand(cmdInformation);
 		itemCombin.addActionListener(this);
		
 		menuLoads.addSeparator();
 		
 		menuLoads.add(itemNForces);
        	itemNForces.setCommand(nodeForcesCmd);
        	itemNForces.addActionListener(this);
 		
 		menuLoads.add(itemECForces);
 			itemECForces.setCommand(cmdInformation);//elmConcForcesCmd);
 			itemECForces.addActionListener(this);
		
        menuLoads.add(itemEDForces);
        	itemEDForces.setCommand(cmdInformation);//elmDistForcesCmd);
        	itemEDForces.addActionListener(this);
 		
   		return menuLoads;
 	 }

//	****************************************************************************
//	                             ToolBars   
//	****************************************************************************      

  	/** Makes the ToolBar File with its components. */
  	private JToolBar getToolBarFile()
  	{   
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
  			btnMdlViews.setCommand(cmdModelsAndViews);
  			btnMdlViews.addActionListener(this);	

  		fileToolBar.add(btnAddView);
  			setDimensionButtons(btnAddView);
  			btnAddView.removeListeners();
  			btnAddView.setCommand(cmdAddView);
  			btnAddView.addActionListener(this);				

  		return fileToolBar;
  	}
  	
//	****************************************************************************  	

  	/** Makes the ToolBar Mesh1 with its components. */
  	private JToolBar getToolBarMesh()
  	{
  		meshToolBar.removeAll();
  		meshToolBar.setFloatable(true);
  		
  		meshToolBar.add(btnBreak);
			setDimensionButtons(btnBreak);
			btnBreak.removeListeners();
			btnBreak.setCommand(cmdBreakRelative);
			btnBreak.addActionListener(this);
		
		meshToolBar.add(btnDivide);
			setDimensionButtons(btnDivide);
			btnDivide.removeListeners();
			btnDivide.setCommand(cmdDivideFrames);
			btnDivide.addActionListener(this); 
			
		meshToolBar.addSeparator();	

  		meshToolBar.add(btnMkCurve);
  			setDimensionButtons(btnMkCurve);
  			btnMkCurve.removeListeners();
  			btnMkCurve.setCommand(cmdInformation);
  			btnMkCurve.addActionListener(this);

  		meshToolBar.add(btnMkRegion2);
  			setDimensionButtons(btnMkRegion2);
  			btnMkRegion2.removeListeners();
  			btnMkRegion2.setCommand(cmdInformation);
  			btnMkRegion2.addActionListener(this);

  		meshToolBar.add(btnMkRegion3);
  			setDimensionButtons(btnMkRegion3);
  			btnMkRegion3.removeListeners();
  			btnMkRegion3.setCommand(cmdInformation);
  			btnMkRegion3.addActionListener(this);

  		meshToolBar.add(btnMkRegion4);
  			setDimensionButtons(btnMkRegion4);
  			btnMkRegion4.removeListeners();
  			btnMkRegion4.setCommand(cmdInformation);
  			btnMkRegion4.addActionListener(this);
  			
  		if (this.getController().getMeshModel().getDataStructure().getNumberOfFaces() == 0)
  		{
  			btnMkRegion2.setEnabled(false);
  			btnMkRegion3.setEnabled(false);
  			btnMkRegion4.setEnabled(false);
  		}
  		else
  		{
  			btnMkRegion2.setEnabled(true);
  			btnMkRegion3.setEnabled(true);
  			btnMkRegion4.setEnabled(true);
  		}
  	
  		return meshToolBar;
  	}
  	
//	****************************************************************************  	

  	/** Makes the ToolBar Node with its components. */
  	private JToolBar getToolBarNode()
  	{
  		nodeToolBar.removeAll();
  		nodeToolBar.setFloatable(true);
  		
//  		nodeToolBar.add(btnAttributes);
//			setDimensionButtons(nodeAttributes);
//			btnAttributes.removeListeners();
//	  		btnAttributes.setCommand(cmdInformation);//btnAttributesCmd);
//	  		btnAttributes.addActionListener(this);
//
//  		nodeToolBar.add(btnAngle);
//			setDimensionButtons(btnAngle);
//			btnAngle.removeListeners();
//	  		btnAngle.addActionListener(this);
//	  		btnAngle.setCommand(cmdInformation);//btnAngleCmd);

  		nodeToolBar.add(btnRestraints);
			setDimensionButtons(btnRestraints);
			btnRestraints.removeListeners();
	  		btnRestraints.setCommand(nodeRestraintsCmd);
	  		btnRestraints.addActionListener(this);

  		nodeToolBar.add(btnPreDisplacements);
			setDimensionButtons(btnPreDisplacements);
			btnPreDisplacements.removeListeners();
	  		btnPreDisplacements.setCommand(nodePreDisplacementsCmd);
	  		btnPreDisplacements.addActionListener(this);

  		nodeToolBar.add(btnSpring);
			setDimensionButtons(btnSpring);
			btnSpring.removeListeners();
	  		btnSpring.setCommand(nodeSpringCmd);  
	  		btnSpring.addActionListener(this);
	
		return nodeToolBar;
  	}	
  	
//	****************************************************************************  	
  	
  	/** Makes the ToolBar Element with its components. */
  	private JToolBar getToolBarElement()
  	{
  		elmToolBar.removeAll();
  		elmToolBar.setFloatable(true);

//  		elmToolBar.add(btnAttributes);
//			setDimensionButtons(btnAttributes);
//			btnAttributes.removeListeners();
//	  		btnAttributes.setCommand(cmdInformation);//btnAttributesCmd);
//	  		btnAttributes.addActionListener(this);
//  		
//  		elmToolBar.add(btnAnalysisModel);
//			setDimensionButtons(btnAnalysisModel);
//			btnAnalysisModel.removeListeners();
//	  		btnAnalysisModel.setCommand(cmdInformation);//btnAnalysisModelCmd);
//	  		btnAnalysisModel.addActionListener(this);
  		
  		elmToolBar.add(btnMaterial);
			setDimensionButtons(btnMaterial);
			btnMaterial.removeListeners();
	  		btnMaterial.setCommand(cmdInformation);//btnMaterialCmd);
	  		btnMaterial.addActionListener(this);
  		
  		elmToolBar.add(btnCrossSection);
			setDimensionButtons(btnCrossSection);
			btnCrossSection.removeListeners();
	  		btnCrossSection.setCommand(cmdInformation);//btnCrossSectionCmd);
	  		btnCrossSection.addActionListener(this);
  		  		
	  		elmToolBar.add(btnTempChanges);
			setDimensionButtons(btnTempChanges);
			btnTempChanges.removeListeners();
	  		btnTempChanges.setCommand(cmdInformation);//btnTempChangesCmd);
	  		btnTempChanges.addActionListener(this);
  		
  		elmToolBar.add(btnLiberations);
			setDimensionButtons(btnLiberations);
			btnLiberations.removeListeners();
	  		btnLiberations.setCommand(cmdInformation);//btnLiberationsCmd);
	  		btnLiberations.addActionListener(this);
  		
  		elmToolBar.add(btnPreStrains);
			setDimensionButtons(btnPreStrains);
			btnPreStrains.removeListeners();
	  		btnPreStrains.setCommand(cmdInformation);//btnPreStrainsCmd);
	  		btnPreStrains.addActionListener(this);
  		
  		elmToolBar.add(btnIniEqNForce);
			setDimensionButtons(btnIniEqNForce);
			btnIniEqNForce.removeListeners();
	  		btnIniEqNForce.setCommand(cmdInformation);//btnIniEqNodalForcesCmd);
	  		btnIniEqNForce.addActionListener(this);
  		
  		elmToolBar.add(btnElasticConnections);
			setDimensionButtons(btnElasticConnections);
			btnElasticConnections.removeListeners();
	  		btnElasticConnections.setCommand(cmdInformation);//btnElasticConnectionsCmd);
	  		btnElasticConnections.addActionListener(this);
	  		btnElasticConnections.setEnabled(false); //Retirar quando corretamente implementado
	
  		return elmToolBar;
  	}	

//	****************************************************************************  	

  	/** Makes the ToolBar Section/Material with its components. */
  	private JToolBar getToolBarSecMat()
  	{
  		secmatToolBar.removeAll();
  		secmatToolBar.setFloatable(true);
  		
  		secmatToolBar.add(btnMaterialList);
			setDimensionButtons(btnMaterialList);
			btnMaterialList.removeListeners();
			btnMaterialList.setCommand(cmdInformation);
			btnMaterialList.addActionListener(this);
  		
  		secmatToolBar.add(btnSectionList);
			setDimensionButtons(btnSectionList);
			btnSectionList.removeListeners();
			btnSectionList.setCommand(cmdInformation);
			btnSectionList.addActionListener(this);
  		
  		return secmatToolBar;
  	}
  	
  	
  	
//	****************************************************************************  	

  	/** Makes the ToolBar Loads with its components. */
  	private JToolBar getToolBarLoads()
  	{
  		loadsToolBar.removeAll();
  		loadsToolBar.setFloatable(true);
  		
  		loadsToolBar.add(btnCombin);
  			setDimensionButtons(btnCombin);
  			btnCombin.removeListeners();
  			btnCombin.setCommand(cmdInformation);
  			btnCombin.addActionListener(this);
  		
  		loadsToolBar.add(btnForces);
			setDimensionButtons(btnForces);
			btnForces.removeListeners();
	  		btnForces.setCommand(nodeForcesCmd);
	  		btnForces.addActionListener(this);
	  		
	  	loadsToolBar.add(btnCForces);
			setDimensionButtons(btnCForces);
			btnCForces.removeListeners();
	  		btnCForces.setCommand(cmdInformation);//btnConcForcesCmd);
	  		btnCForces.addActionListener(this);
  		
	  	loadsToolBar.add(btnDForces);
			setDimensionButtons(btnDForces);
			btnDForces.removeListeners();
	  		btnDForces.setCommand(cmdInformation);//btnDistForcesCmd);
	  		btnDForces.addActionListener(this);	
  		
  		return loadsToolBar;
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
	
	  	mouseToolBar.add(btnScale);
			setDimensionButtons(btnScale);
			btnScale.removeListeners();
			btnScale.setCommand(setScaleMouseCmd);
   			btnScale.addActionListener(this);
		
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
  	  		btnListObject.setCommand(cmdInformation);//cmdList);
  	  		btnListObject.addActionListener(this);  			
			
  		return inquiryToolBar;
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
  	  	
//  ****************************************************************************
  	
  	/** Return the angle increment to rotations. */
  	public double getAngIncr()
  	{
  		return Double.valueOf(dcf_angIncr.getText());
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

//  ****************************************************************************
  	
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

//  ****************************************************************************
}//end of this class