package br.ufmg.dees.insane.ui.rich.prep.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Observable;
import java.util.ResourceBundle;

import javax.swing.ImageIcon;
import javax.swing.JMenu;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;

import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.CommandHolder;
import br.ufmg.dees.insane.commons.command.TileViewCommand;
import br.ufmg.dees.insane.commons.view.CmdButton;
import br.ufmg.dees.insane.commons.view.CmdMenu;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepGeoController;
import br.ufmg.dees.insane.ui.rich.prep.view.command.BreakAtCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.CascadeViewCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.CloseCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.DeleteCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.DistanceCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.DivideFrameCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.DrawFaceCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.DrawFrameCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.DrawLineCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.DrawPointCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.DrawPolyLineCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.DrawRectangleCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.DrawRegionCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.ExitCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.HideSelectedCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.InquiryCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.JoinFramesCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.LastZoomCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.ListElementsCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.MirrorCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.ModelSelectionCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.MoveFramesCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.MoveNodesCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.NewModelCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.NewViewCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.OffSetCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.OpenCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.RedrawCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.RotateCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.SaveFileAsCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.SaveFileCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.SelectAllCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.SelectAllEdgesCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.SelectAllFacesCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.SelectAllVertexCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.SelectByLineCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.SelectByWindowCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.SelectObjCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.SetPerspectiveCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.SetPlanXYCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.SetPlanXZCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.SetPlanYZCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.SetRotationXCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.SetRotationYCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.SetRotationZCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.SettingsCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.ShowAllCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.ShowOnlyCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.TransformCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.UnSelectAllCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.ZoomAllCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.ZoomCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.ZoomFitCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.ZoomInCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.ZoomOutCommand;

//  ****************************************************************************
/**
 * This class makes an Intenalframe for a Desktop
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since october 2006
 */
public class InternalInterfacePrep extends InsaneInternalInterface {
	
	private static final long serialVersionUID = 1L;
	
    // Commands 
    private Command cmdOpen = new OpenCommand(this);
    private Command cmdSaveFile = new SaveFileCommand(this);
    private Command cmdSaveFileAs = new SaveFileAsCommand(this);
    private Command cmdClose = new CloseCommand(this);
    private Command cmdExit = new ExitCommand(this);
    private Command cmdNewModel = new NewModelCommand((InsaneInterface)this.getOwner());
	private Command cmdTileView = new TileViewCommand(this);
	private Command cmdCascadeView = new CascadeViewCommand(this);
    private Command cmdModelView = new ModelSelectionCommand(this);
    private Command cmdListElements = new ListElementsCommand(this);
    private Command cmdTransform = new TransformCommand(this);
    private Command cmdAddView = new NewViewCommand(this);
    
	private Command cmdZoom = new ZoomCommand(this);
	private Command cmdZoomIn = new ZoomInCommand(this);
	private Command cmdZoomOut = new ZoomOutCommand(this);
	private Command cmdZoomFit = new ZoomFitCommand(this);
	private Command cmdZoomAll = new ZoomAllCommand(this);
	private Command cmdLastZoom = new LastZoomCommand(this);
	private Command cmdRedraw = new RedrawCommand(this);
	private Command cmdSetPlanXY = new SetPlanXYCommand(this);
	private Command cmdSetPlanXZ = new SetPlanXZCommand(this);
	private Command cmdSetPlanYZ = new SetPlanYZCommand(this);
	private Command cmdRotationX = new SetRotationXCommand(this);
	private Command cmdRotationY = new SetRotationYCommand(this);
	private Command cmdRotationZ = new SetRotationZCommand(this);
	private Command cmdPerspective = new SetPerspectiveCommand(this);
	
	private Command cmdMirror = new MirrorCommand(this);
	private Command cmdRotate = new RotateCommand(this);
    
    private Command cmdPolyEdge = new DrawPolyLineCommand(this);
    private Command cmdEdge = new DrawLineCommand(this);
    private Command cmdVertex = new DrawPointCommand(this);
    private Command cmdRegion = new DrawRegionCommand(this);
    private Command cmdFace = new DrawFaceCommand(this);
    private Command cmdDrawFrame = new DrawFrameCommand(this);
    private Command cmdDrawRectangle = new DrawRectangleCommand(this);
 
	private Command cmdSelectObj = new SelectObjCommand(this);
	private Command cmdSelectByLine = new SelectByLineCommand(this);
	private Command cmdSelectByWindow = new SelectByWindowCommand(this);
	private Command cmdSelectAll = new SelectAllCommand(this);
	private Command cmdSelectAllFaces = new SelectAllFacesCommand(this);
	private Command cmdSelectAllEdges = new SelectAllEdgesCommand(this);
	private Command cmdSelectAllVertex = new SelectAllVertexCommand(this);
	private Command cmdUnSelectAll = new UnSelectAllCommand(this);
	
    private Command cmdList = new InquiryCommand(this);
	private Command cmdDelete = new DeleteCommand(this);
	private DistanceCommand cmdDistance = new DistanceCommand(this);
	private OffSetCommand cmdCopyFrames = new OffSetCommand(this);
	private MoveFramesCommand cmdMoveFrames = new MoveFramesCommand(this);
	private MoveNodesCommand cmdMoveNodes = new MoveNodesCommand(this);
	private BreakAtCommand cmdBreakFrame = new BreakAtCommand(this);
	private JoinFramesCommand cmdJoinFrames = new JoinFramesCommand(this);
	private DivideFrameCommand cmdDivideFrames = new DivideFrameCommand(this);
	private ShowOnlyCommand cmdShowOnly = new ShowOnlyCommand(this);
	private HideSelectedCommand cmdHideSelected = new HideSelectedCommand(this);
	private ShowAllCommand cmdShowAll = new ShowAllCommand(this);
	private Command cmdSettings = new SettingsCommand(this);	
    
//	****************************************************************************
//                Menu Itens  and  ToolBars Butons  
//  ****************************************************************************	
	
	// Menu File
	private static JMenu menuFile = new JMenu();
	private static CmdMenu itemNewModel = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/New16.gif")));
	private static CmdMenu itemOpen = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Open16.gif")));
    private static CmdMenu itemSave = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Save16.gif")));
    private static CmdMenu itemSaveAs = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SaveAs16.gif")));
    private static CmdMenu itemClose = new CmdMenu();
    private static CmdMenu itemPrint = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Print16.gif")));
    private static CmdMenu itemExit = new CmdMenu();
    
    
    // Menu Modify
	private static JMenu menuModify = new JMenu();
	private static CmdMenu itemCopyFrames = new CmdMenu();
	private static CmdMenu itemMoveFrames = new CmdMenu();
	private static CmdMenu itemMoveNodes = new CmdMenu();
	private static CmdMenu itemBreakFrame = new CmdMenu();
	private static CmdMenu itemJoinFrames = new CmdMenu();
	private static CmdMenu itemDivideFrames = new CmdMenu();
	private static CmdMenu itemMirror = new CmdMenu();
	private static CmdMenu itemRotate = new CmdMenu();
	
	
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
    private static CmdMenu itemGrid = new CmdMenu();
    private static CmdMenu itemLimits = new CmdMenu();
    private static CmdMenu itemVEF = new CmdMenu();
    
    
    // Menu Draw
	private static JMenu menuDraw = new JMenu();
    private static CmdMenu itemDrawVertex = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Point16.gif")));
    private static CmdMenu itemDrawEdge = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Line16.gif")));
    private static CmdMenu itemDrawRegion = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Region.gif")));
    private static CmdMenu itemDrawFaceR = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Face.gif")));
	private static CmdMenu itemPolyline = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Polyline16.gif")));
	private static CmdMenu itemRectangle = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Rectangle.gif")));
	private static CmdMenu itemQuad = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Quad16.gif")));
	private static CmdMenu itemCubic = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Cubic16.gif")));
	private static CmdMenu itemDrawFrame = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Frame.gif")));

	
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
	private static CmdMenu itemSelAllFaces = new CmdMenu();
	private static CmdMenu itemSelAllEdges = new CmdMenu();
	private static CmdMenu itemSelAllVertex = new CmdMenu();
	private static CmdMenu itemSelectAll = new CmdMenu();
	private static CmdMenu itemUnSelectAll = new CmdMenu();
   
    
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
	private static CmdMenu itemXYPlan = new CmdMenu();
	private static CmdMenu itemXZPlan = new CmdMenu();
	private static CmdMenu itemYZPlan = new CmdMenu();
	private static CmdMenu itemPerspect = new CmdMenu(); 
	private static CmdMenu itemRotationX = new CmdMenu();
	private static CmdMenu itemRotationY = new CmdMenu();
	private static CmdMenu itemRotationZ = new CmdMenu();
	private static CmdMenu itemTransform = new CmdMenu();
	
	
	// ToolBar File
	private static JToolBar fileToolBar = new JToolBar("File");
	private static CmdButton btnNewMdl = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/New16.gif")));
	private static CmdButton btnOpen = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Open16.gif")));
	private static CmdButton btnSave = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Save16.gif")));
	private static CmdButton btnSaveAs = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SaveAs16.gif")));
	

	
	// ToolBar Zoom	
	private static JToolBar zoomToolBar = new JToolBar("Zoom");
	private static CmdButton btnZoomFit = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomExtents16.gif")));
	private static CmdButton btnZoom = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Zoom16.gif")));
	private static CmdButton btnZoomIn = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomIn16.gif")));
	private static CmdButton btnZoomOut = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomOut16.gif")));
	private static CmdButton btnZoomAll = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomAll16.gif")));
	private static CmdButton btnZoomPrevious = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomPrevious16.gif")));
    private static CmdButton btnRedraw = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redraw16.gif")));

	
	// ToolBar View
	private static JToolBar viewToolBar = new JToolBar("View");
	private static CmdButton btnTransform = new CmdButton("VT");
    private static CmdButton btnAddView = new CmdButton("+V");
	private static CmdButton btnMdlViews = new CmdButton("Md");
	private static CmdButton btnXY = new CmdButton("XY");
	private static CmdButton btnXZ = new CmdButton("XZ");
	private static CmdButton btnYZ = new CmdButton("YZ");
	private static CmdButton btn3D = new CmdButton("3D");
	private static CmdButton btnRotationX = new CmdButton("rX");
	private static CmdButton btnRotationY = new CmdButton("rY");
	private static CmdButton btnRotationZ = new CmdButton("rZ");
	
	
	// ToolBar Draw	
    private static JToolBar drawToolBar    = new JToolBar("Draw");
    private static CmdButton btnVertex     = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Point16.gif")));
    private static CmdButton btnEdge       = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Line16.gif")));
    private static CmdButton btnPolyEdge   = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Polyline16.gif")));
    private static CmdButton btnFace       = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Face.gif")));
    private static CmdButton btnRectangle  = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Rectangle.gif")));
    private static CmdButton btnRegion     = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Region.gif")));
    private static CmdButton btnFrame      = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Frame.gif")));
    private static CmdButton btnHeSettings = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SettingsPr16.gif")));
    
    
	// ToolBar Edit
    private static JToolBar editToolBar = new JToolBar("Modify");
    private static CmdButton btnDelete = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Delete16.gif")));
    private static CmdButton btnSelect = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Selection.gif")));
    private static CmdButton btnMoveV = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MoveVertex.gif")));
    private static CmdButton btnMoveE = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/MoveEdge.gif")));
    private static CmdButton btnMirror = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Mirror.gif")));
    private static CmdButton btnUndo = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Undo16.gif")));
    private static CmdButton btnRedo = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redo16.gif")));
    private static CmdButton btnParalela = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Offset.gif")));
    
	// ToolBar Inquiry
    private static JToolBar inquiryToolBar = new JToolBar("Inquiry"); 
    private static CmdButton btnDistance = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Distance.gif")));
    private static CmdButton btnListObject = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ListObject.gif")));
    
    
    //private static CmdButton cut = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Cut16.gif")));
    //private static CmdButton copy = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Copy16.gif")));
    //private static CmdButton paste = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Paste16.gif")));
    
  
// *****************************************************************************
    
	/**
	 * The constructor method. <br>
	 * Calls the setInitialInterface() method throwing an exception.
	 */
	public InternalInterfacePrep() {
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
		this.view =  new PrepView(this);
		
		// Makes the panelDraw
        this.drawArea.setLayout(new BorderLayout());
        this.drawArea.removeAll();
        this.drawArea.add(((PrepView)this.view).getDrawingArea(), BorderLayout.CENTER);
        this.drawArea.repaint();
        this.drawArea.updateUI(); 
        	
		// Updates the DrawingArea
        DrawingArea da = ((PrepView)this.view).getDrawingArea();
		da.setBackground(Color.black);
        da.removeAllCommands();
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

	/** Enable the Undo CmdMenu and CmdButton.
	 * @param op: true or false.
	 **/
	public void setStateBtnUndoRedo()
	{
		InsaneInterface owner = ((InsaneInterface)this.getOwner());
		int contUndo = owner.getUndoCmd().getUndoList().size();
		if (contUndo >= 0)
		{
	        itemUndo.setEnabled(true);
	        btnUndo.setEnabled(true);
		}
		else
		{
	        itemUndo.setEnabled(false);
	        btnUndo.setEnabled(false);
		}
		
		int contRedo = owner.getRedoCmd().getRedoList().size();
		if (contRedo >= 0)
		{
	        itemRedo.setEnabled(true);
	        btnRedo.setEnabled(true);
		}
		else
		{
	        itemRedo.setEnabled(false);
	        btnRedo.setEnabled(false);
		}
		
	}
	
//  ****************************************************************************	
	
	/** Sets the coordinates to the status bar. */
	public void setCoord(String x, String y)
	{
		InsaneInterface owner = ((InsaneInterface)this.getOwner());
		owner.setCoord(x, y, "0");
	}	
	

//	****************************************************************************

	/** Sets the Model.
	*  @param mdl The Model to be set.
	*/
	public void setModel(GeoPrepModel mdl)
	{
        ((PrepGeoController)this.view.getController()).setModel(mdl); 
	}
	
//	****************************************************************************

	/** Gets the Geometric Model. */
	public GeoPrepModel getModel()
	{
		GeoPrepModel mdl;
        mdl = ((PrepGeoController)this.view.getController()).getModel();
        return mdl;
	}
	
//  ****************************************************************************
	
	/** Returns the current controller.
	*@return The current controller.
	*/
    public PrepGeoController getController()
    {
        return (PrepGeoController)view.getController();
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
		menus.add(getMenuSelect());
		menus.add(getMenuView());	
		menus.add(getMenuDraw());
		menus.add(getMenuModify());
		menus.add(getMenuSettings());
		menus.add(getMenuWindow());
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
		tbs.add(getToolBarDraw());
		tbs.add(getToolBarZoom());
		
		return tbs;
	}
	
//  ****************************************************************************
	
	@Override
	public ArrayList<JToolBar> getEastToolBarList()
	{
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();
		tbs.add(getToolBarView());
		return tbs;
	}
	
//  ****************************************************************************
	
	@Override
	public ArrayList<JToolBar> getWestToolBarList()
	{
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();
		tbs.add(getToolBarEdit());
		tbs.add(getToolBarInquiry());
		return tbs;
	}
	
	
//  ****************************************************************************
    
  	/** Makes the File menu with its components. */
	private void setMenuFile()
  	{
  		InsaneInterface frame = (InsaneInterface)this.getOwner();
  		frame.getItemSave().setCommand(cmdSaveFile);
  		frame.getItemSaveAs().setCommand(cmdSaveFile);
  		frame.getItemClose().setCommand(cmdClose);
  		frame.getItemExit().setCommand(cmdExit);
  		frame.getItemOpenGeometry().setCommand(cmdOpen);
  	}
	
//  ****************************************************************************
	
  	/** Makes the File menu with its components. */
	private void stateButtons()
  	{
  		InsaneInterface frame = (InsaneInterface)this.getOwner();
  		frame.getStatusBar().enableStateButtons();
  	}		
	
//  ****************************************************************************
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.view.InterfaceComponent#setAllLabels(java.util.Locale)
	 */
	public void setAllLabels(Locale currentLocale) {
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", currentLocale);
		menuFile.setText(bundle.getString("uiMnuFile"));
		itemNewModel.setText(bundle.getString("uiItemNew"));
		itemOpen.setText(bundle.getString("uiOpen"));
		itemSave.setText(bundle.getString("uiSave"));
		itemSaveAs.setText(bundle.getString("uiSave As"));
		itemClose.setText(bundle.getString("uiClose"));
		itemPrint.setText(bundle.getString("uiPrint"));
		itemExit.setText(bundle.getString("uiExit"));
		
		menuModify.setText(bundle.getString("uiMnuModify"));
		itemCopyFrames.setText(bundle.getString("uiParallel"));
		itemMoveFrames.setText(bundle.getString("uiMove"));
		itemMoveNodes.setText(bundle.getString("uiMoveNodes"));
		itemBreakFrame.setText(bundle.getString("uiBreakAt"));
		itemJoinFrames.setText(bundle.getString("uiJoin"));
		itemDivideFrames.setText(bundle.getString("uiDivide"));
		itemMirror.setText(bundle.getString("uiReflexion"));
		itemRotate.setText(bundle.getString("uiRotation"));
		
		menuInquiry.setText(bundle.getString("uiMnuInquiry"));
		itemInquiry.setText(bundle.getString("uiSelectElement"));
		itemDist.setText(bundle.getString("uiDistance"));
		itemListElements.setText(bundle.getString("uiPlanarSubdivision"));
		
		menuWindow.setText(bundle.getString("uiMnuWindow"));
	    itemCascade.setText(bundle.getString("uiCascade"));
	    itemTile.setText(bundle.getString("uiTile"));
	   
		menuSettings.setText(bundle.getString("uiMnuSettings"));
		itemToolBars.setText(bundle.getString("uiToolBars"));
		itemGrid.setText(bundle.getString("uiGridSpacing"));
		itemLimits.setText(bundle.getString("uiDrawingArea"));
		itemVEF.setText(bundle.getString("uiVEF"));
		
		menuDraw.setText(bundle.getString("uiMnuDraw"));
	    itemDrawVertex.setText(bundle.getString("uiVertex"));
	    itemDrawEdge.setText(bundle.getString("uiEdge"));
	    itemDrawFaceR.setText(bundle.getString("uiFace"));
	    itemDrawRegion.setText(bundle.getString("uiRegion"));
		itemPolyline.setText(bundle.getString("uiPolyline"));
		itemRectangle.setText(bundle.getString("uiRectangle"));
		itemQuad.setText(bundle.getString("uiQuadraticCurve"));
		itemCubic.setText(bundle.getString("uiCubicCurve"));
		itemDrawFrame.setText(bundle.getString("uiFrame"));
		
	    menuEdit.setText(bundle.getString("uiMnuEdit"));
	    itemUndo.setText(bundle.getString("uiUndo"));
	    itemRedo.setText(bundle.getString("uiRedo"));
	    itemCut.setText(bundle.getString("uiCut"));
	    itemCopy.setText(bundle.getString("uiCopy"));
	    itemPaste.setText(bundle.getString("uiPaste"));
	    itemDelete.setText(bundle.getString("uiErase"));
	    
		menuSelect.setText(bundle.getString("uiMnuSelect"));
		itemSelect.setText(bundle.getString("uiSelect"));
		itemSelectByLine.setText(bundle.getString("uiSelectByLine"));
		itemSelectByWindow.setText(bundle.getString("uiSelectByWindow"));
		itemSelAllFaces.setText(bundle.getString("uiSelectAllFaces"));
		itemSelAllEdges.setText(bundle.getString("uiSelectAllEdges"));
		itemSelAllVertex.setText(bundle.getString("uiSelectAllVertex"));
		itemSelectAll.setText(bundle.getString("uiSelectAll"));
		itemUnSelectAll.setText(bundle.getString("uiUnselectAll"));
		
		menuView.setText(bundle.getString("uiMnuView"));
		itemAddView.setText(bundle.getString("uiAddView"));
		itemViews.setText(bundle.getString("uiModelsAndViews"));
		itemShowOnly.setText(bundle.getString("uiShowSelected"));
		itemHideSelected.setText(bundle.getString("uiHideSelected"));
		itemShowAll.setText(bundle.getString("uiShowAll"));
		itemWindow.setText(bundle.getString("uiWindow"));
		itemZoomIn.setText(bundle.getString("uiIn"));
		itemZoomOut.setText(bundle.getString("uiOut"));
		itemExtents.setText(bundle.getString("uiExtents"));
		itemAll.setText(bundle.getString("uiAll"));
		itemLastZoom.setText(bundle.getString("uiLast"));
		itemRedraw.setText(bundle.getString("uiRedraw"));
		itemXYPlan.setText(bundle.getString("uiProjectionXY"));
		itemXZPlan.setText(bundle.getString("uiProjectionXZ"));
		itemYZPlan.setText(bundle.getString("uiProjectionYZ"));
		itemPerspect.setText(bundle.getString("uiIsometricView"));
		itemRotationX.setText(bundle.getString("uiRotateinXaxis"));
		itemRotationY.setText(bundle.getString("uiRotateinYaxis"));
		itemRotationZ.setText(bundle.getString("uiRotateinZaxis"));
		itemTransform.setText(bundle.getString("uiTransfor"));	
	   
	}
	
	
//  ****************************************************************************	
	
	/** Method which executes the desired action to each command.*/
	public void actionPerformed(ActionEvent evt)
	{
		((NewModelCommand)this.cmdNewModel).setFrame((InsaneInterface)this.getOwner());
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
    		itemInquiry.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_I, ActionEvent.CTRL_MASK));  		
  		
    	menuInquiry.add(itemDist);
    		itemDist.removeListeners();
  			itemDist.setCommand(cmdDistance); 
  			itemDist.addActionListener(this);
  			itemDist.setMnemonic(KeyEvent.VK_D);
  			itemDist.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_D, ActionEvent.CTRL_MASK));
    		
        menuInquiry.add(itemListElements); 
        	itemListElements.removeListeners();
    		itemListElements.setCommand(cmdListElements); 
    		itemListElements.addActionListener(this);
    		itemListElements.setMnemonic(KeyEvent.VK_L);
    		itemListElements.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_L, ActionEvent.CTRL_MASK));
        
  		return menuInquiry;
  	}
  	
//	****************************************************************************
  	
  	/** Makes the Models menu with its components. */
  	private JMenu getMenuModify()
  	{
  		
  		menuModify.removeAll();
        menuModify.setMnemonic(KeyEvent.VK_V);        	
        
        menuModify.add(itemCopyFrames);  
        	itemCopyFrames.removeListeners();
            itemCopyFrames.setToolTipText("Make parallel copies.");
         	itemCopyFrames.setCommand(cmdCopyFrames); 
         	itemCopyFrames.addActionListener(this);
         	itemCopyFrames.setMnemonic(KeyEvent.VK_C);
         	itemCopyFrames.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_C, ActionEvent.CTRL_MASK));
         	
         menuModify.addSeparator();         	
         		
         menuModify.add(itemMoveNodes);  
         	itemMoveNodes.removeListeners();
         	itemMoveNodes.setToolTipText("Move the selected nodes.");
         	itemMoveNodes.setCommand(cmdMoveNodes); 
         	itemMoveNodes.addActionListener(this);
         	itemMoveNodes.setMnemonic(KeyEvent.VK_N);
         	itemMoveNodes.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, ActionEvent.CTRL_MASK));
         	
         menuModify.add(itemMoveFrames);  
         	itemMoveFrames.removeListeners();
         	itemMoveFrames.setToolTipText("Move the selected frames.");
         	itemMoveFrames.setCommand(cmdMoveFrames); 
         	itemMoveFrames.addActionListener(this);
         	itemMoveFrames.setMnemonic(KeyEvent.VK_F);
         	itemMoveFrames.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F, ActionEvent.CTRL_MASK));
         	
         menuModify.addSeparator();
         
         menuModify.add(itemBreakFrame); 
         	itemBreakFrame.removeListeners();
         	itemBreakFrame.setToolTipText("Break a frame at a specified position.");
         	itemBreakFrame.setCommand(cmdBreakFrame); 
         	itemBreakFrame.addActionListener(this);
         	itemBreakFrame.setMnemonic(KeyEvent.VK_B);
         	itemBreakFrame.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_B, ActionEvent.CTRL_MASK));

         menuModify.add(itemDivideFrames); 
         	itemDivideFrames.removeListeners();
         	itemDivideFrames.setToolTipText("Divide a frame in n parts.");
         	itemDivideFrames.setCommand(cmdDivideFrames); 
         	itemDivideFrames.addActionListener(this);
         	itemDivideFrames.setMnemonic(KeyEvent.VK_D);
         	itemDivideFrames.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_D, ActionEvent.CTRL_MASK));         	
         	
         menuModify.addSeparator(); 
         
         menuModify.add(itemJoinFrames);  
         	itemJoinFrames.removeListeners();
         	itemJoinFrames.setToolTipText("Join two frames.");
         	itemJoinFrames.setCommand(cmdJoinFrames); 
         	itemJoinFrames.addActionListener(this);
         	itemJoinFrames.setMnemonic(KeyEvent.VK_M);
         	itemJoinFrames.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_M, ActionEvent.CTRL_MASK));
         	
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
         	itemCascade.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_C, ActionEvent.CTRL_MASK));
         
         menuWindow.add(itemTile);
         	itemTile.setCommand(cmdTileView);
         	itemTile.addActionListener(this);
         	itemTile.setMnemonic(KeyEvent.VK_T);
         	itemTile.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_T, ActionEvent.CTRL_MASK));
         	
  	  	return menuWindow;	
  	 }
  	 
//   ***************************************************************************  	 
  	
  	 /** Makes the Settings menu with its components. */
      private JMenu getMenuSettings()
      {	 
    	  menuSettings.removeAll();
          menuSettings.setMnemonic(KeyEvent.VK_S);
          
          menuSettings.add(itemToolBars);
          	itemToolBars.setEnabled(false);
      	    itemToolBars.setCommand(null);
      	    itemToolBars.addActionListener(this);
      	     	
          menuSettings.add(itemGrid);
          	itemGrid.setEnabled(false);
             itemGrid.setCommand(null);
             itemGrid.addActionListener(this);
             		
          menuSettings.add(itemLimits);
          	itemLimits.setEnabled(false);
         	itemLimits.setCommand(null);
         	itemLimits.addActionListener(this);

          menuSettings.add(itemVEF);
          	itemVEF.removeListeners();
          	itemVEF.setCommand(cmdSettings);
          	itemVEF.addActionListener(this);         		
         		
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
  			itemAddView.setMnemonic(KeyEvent.VK_D);
  			itemAddView.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_D, ActionEvent.SHIFT_MASK));
  			
  		menuView.add(itemViews);   
  			itemViews.removeListeners();
            itemViews.setToolTipText("Manager Models and Views.");
    		itemViews.setCommand(cmdModelView);
    		itemViews.addActionListener(this);
    		itemViews.setMnemonic(KeyEvent.VK_M);
    		itemViews.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_M, ActionEvent.CTRL_MASK));  			
  			
  		menuView.addSeparator();
  		
  		menuView.add(itemWindow);
  			itemWindow.removeListeners();
  			itemWindow.setCommand(cmdZoom);
  			itemWindow.addActionListener(this);
  			itemWindow.setMnemonic(KeyEvent.VK_W);
  			itemWindow.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_W, ActionEvent.SHIFT_MASK));
  		
  		menuView.add(itemZoomIn);
  			itemZoomIn.removeListeners();
  			itemZoomIn.setCommand(cmdZoomIn);
  			itemZoomIn.addActionListener(this);
  			itemZoomIn.setMnemonic(KeyEvent.VK_I);
  			itemZoomIn.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_I, ActionEvent.SHIFT_MASK));
  		
  		menuView.add(itemZoomOut);
  			itemZoomOut.removeListeners();
  			itemZoomOut.setCommand(cmdZoomOut);
  			itemZoomOut.addActionListener(this);
  			itemZoomOut.setMnemonic(KeyEvent.VK_O);
  			itemZoomOut.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, ActionEvent.SHIFT_MASK));
  		
  		menuView.add(itemAll);
  			itemAll.removeListeners();
  			itemAll.setCommand(cmdZoomAll);
  			itemAll.addActionListener(this);
  			itemAll.setMnemonic(KeyEvent.VK_A);
  			itemAll.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_A, ActionEvent.SHIFT_MASK));
  		
  		menuView.add(itemExtents);
  			itemExtents.removeListeners();
  			itemExtents.setCommand(cmdZoomFit);
  			itemExtents.addActionListener(this);
  			itemExtents.setMnemonic(KeyEvent.VK_E);
  			itemExtents.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_E, ActionEvent.SHIFT_MASK));
  		
  		menuView.add(itemLastZoom);
  			itemLastZoom.removeListeners();
  			itemLastZoom.setCommand(cmdLastZoom);
  			itemLastZoom.addActionListener(this);
  			itemLastZoom.setMnemonic(KeyEvent.VK_L);
  			itemLastZoom.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_L, ActionEvent.SHIFT_MASK));
  		
  		menuView.add(itemRedraw);
  			itemRedraw.removeListeners();
  			itemRedraw.setCommand(cmdRedraw);
  			itemRedraw.addActionListener(this);
  			itemRedraw.setMnemonic(KeyEvent.VK_R);
  			itemRedraw.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_R, ActionEvent.SHIFT_MASK));
  			
  	  	menuView.addSeparator();  	  	  		
  	  	
  	  	menuView.add(itemShowOnly);
  	  		itemShowOnly.removeListeners();
  	  		itemShowOnly.setCommand(cmdShowOnly);
  	  		itemShowOnly.addActionListener(this);
  	  		itemShowOnly.setMnemonic(KeyEvent.VK_S);
  	  		itemShowOnly.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, ActionEvent.SHIFT_MASK));
  	  			
  	    menuView.add(itemHideSelected);
  	    	itemHideSelected.removeListeners();
  	    	itemHideSelected.setCommand(cmdHideSelected);
  	    	itemHideSelected.addActionListener(this);
  	    	itemHideSelected.setMnemonic(KeyEvent.VK_T);
  	    	itemHideSelected.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_T, ActionEvent.SHIFT_MASK));  	  			
  	  		
  	  	menuView.add(itemShowAll);
  	  		itemShowAll.removeListeners();
  	  		itemShowAll.setCommand(cmdShowAll);
  	  		itemShowAll.addActionListener(this);
  	  		itemShowAll.setMnemonic(KeyEvent.VK_H);
  	  		itemShowAll.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_H, ActionEvent.SHIFT_MASK)); 
  	  		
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
  			
  	  	menuView.add(itemPerspect);
  	  		itemPerspect.removeListeners();
  			itemPerspect.setCommand(cmdPerspective);
  			itemPerspect.addActionListener(this);  			
  			
  		//menuView.add(itemRotationX);
  			//itemRotationX.setCommand(cmdRotationX);
  			itemRotationX.addActionListener(this);	
  			
  		//menuView.add(itemRotationY);
  			//itemRotationY.setCommand(cmdRotationY);
  			itemRotationY.addActionListener(this);	
  			
  		//menuView.add(itemRotationZ);
  			//itemRotationZ.setCommand(cmdRotationZ);
  			itemRotationZ.addActionListener(this);	
  			
  		//menuView.addSeparator();  	
  		
  		menuView.add(itemTransform);
  			itemTransform.removeListeners();
  			itemTransform.setCommand(cmdTransform);
  			itemTransform.addActionListener(this);	
	  			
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
  			
  	  	menuDraw.add(itemDrawRegion);
  	  		itemDrawRegion.removeListeners();
  	  		itemDrawRegion.setCommand(cmdRegion);
  	  		itemDrawRegion.addActionListener(this); 
  	  		
  	  	menuDraw.add(itemDrawFaceR);
  	  		itemDrawFaceR.removeListeners();
  	  		itemDrawFaceR.setCommand(cmdFace);
  	  		itemDrawFaceR.addActionListener(this);   	  		
  	  		
  	  	menuDraw.addSeparator();
  	  	
  		menuDraw.add(itemQuad);
  			itemQuad.removeListeners();
  	        itemQuad.setCommand(null);//(quadCmd);
  	        itemQuad.setEnabled(false);
  			//itemQuad.addActionListener(this);
  			
  		menuDraw.add(itemCubic);
  			itemCubic.removeListeners();
  	        itemCubic.setCommand(null);//(cubicCmd);
  	        itemCubic.setEnabled(false);
  			//itemCubic.addActionListener(this);  		
  	        
  	    menuDraw.addSeparator();
  	    
  	  	menuDraw.add(itemDrawFrame);
  	  		itemDrawFrame.removeListeners();
  	  		itemDrawFrame.setCommand(cmdDrawFrame);
  	  		itemDrawFrame.setEnabled(true);
  	  		itemDrawFrame.addActionListener(this);   	        
  			
  	    return menuDraw;	
  	}
  	
//  ****************************************************************************
  	
  	/** Makes the Edit menu with its components. */
  	private JMenu getMenuEdit()
  	{
      	InsaneInterface frame = (InsaneInterface)this.getOwner();
      	
  		menuEdit.removeAll();
  		menuEdit.setMnemonic(KeyEvent.VK_E);
  		
      	menuEdit.add(itemUndo);
      		itemUndo.removeListeners();
      		itemUndo.setEnabled(true);
          	itemUndo.setCommand(frame.getUndoCmd());
          	itemUndo.addActionListener(this);
          	itemUndo.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, ActionEvent.CTRL_MASK));
          
          menuEdit.add(itemRedo);
          	itemRedo.removeListeners();
          	itemRedo.setEnabled(true);
          	itemRedo.setCommand(frame.getRedoCmd());
          	itemRedo.addActionListener(this);
          	itemRedo.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Y, ActionEvent.CTRL_MASK));
          
          menuEdit.addSeparator();
          
          menuEdit.add(itemCut);
          	itemCut.setEnabled(false);
          	itemCut.addActionListener(this);
          	itemCut.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_X, ActionEvent.CTRL_MASK));
          
          menuEdit.add(itemCopy);
          	itemCopy.setEnabled(false);
          	itemDelete.addActionListener(this);
          	itemCopy.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_C, ActionEvent.CTRL_MASK));
          
          menuEdit.add(itemPaste);
          	itemPaste.setEnabled(false);
          	itemPaste.addActionListener(this);
          	itemPaste.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_V, ActionEvent.CTRL_MASK));
          
          menuEdit.addSeparator();
	
          menuEdit.add(itemDelete);
          	itemDelete.removeListeners();
      		itemDelete.setCommand(cmdDelete);
      		itemDelete.addActionListener(this);           	
  		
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
  			itemSelect.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, ActionEvent.CTRL_MASK));
  			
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
  			itemSelAllFaces.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F, ActionEvent.CTRL_MASK));  		
  		
  		menuSelect.add(itemSelAllEdges);
  			itemSelAllEdges.removeListeners();
      		itemSelAllEdges.setCommand(cmdSelectAllEdges);
      		itemSelAllEdges.addActionListener(this);
      		itemSelAllEdges.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_E, ActionEvent.CTRL_MASK));
      		
      	menuSelect.add(itemSelAllVertex);
      		itemSelAllVertex.removeListeners();
      		itemSelAllVertex.setCommand(cmdSelectAllVertex);
      		itemSelAllVertex.addActionListener(this);
      		itemSelAllVertex.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_V, ActionEvent.CTRL_MASK));
      		
      	menuSelect.addSeparator();
      	
      	menuSelect.add(itemSelectAll);
  		itemSelectAll.removeListeners();
			itemSelectAll.setCommand(cmdSelectAll);
			itemSelectAll.addActionListener(this);
			itemSelectAll.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_A, ActionEvent.CTRL_MASK));
      	
        menuSelect.add(itemUnSelectAll);
        	itemUnSelectAll.removeListeners();
      		itemUnSelectAll.setCommand(cmdUnSelectAll);
      		itemUnSelectAll.addActionListener(this);
      		itemUnSelectAll.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_U, ActionEvent.CTRL_MASK));      		
      		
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
	  		btnNewMdl.removeListeners();
	  		btnNewMdl.setToolTipText("New Model");
	  		btnNewMdl.setCommand(cmdNewModel);
	  		btnNewMdl.addActionListener(this);    	  

  		fileToolBar.add(btnOpen);
  			btnOpen.removeListeners();
	  		btnOpen.setToolTipText("Open Model");
	  		btnOpen.setCommand(cmdOpen);
	  		btnOpen.addActionListener(this);

  		fileToolBar.add(btnSave);
  			btnSave.removeListeners();
	  		btnSave.setToolTipText("Save Model");
	  		btnSave.setCommand(cmdSaveFile);
	  		btnSave.addActionListener(this);

  		fileToolBar.add(btnSaveAs);
  			btnSaveAs.removeListeners();
	  		btnSaveAs.setToolTipText("Save Model As");
	  		btnSaveAs.setCommand(cmdSaveFileAs);
	  		btnSaveAs.addActionListener(this);

  		return fileToolBar;
  	}

//	****************************************************************************  	

  	/** Makes the ToolBar Zoom with its components. */
  	private JToolBar getToolBarZoom()
  	{	
  		zoomToolBar.removeAll();
  		zoomToolBar.setFloatable(true);

  		zoomToolBar.add(btnRedraw);
  			btnRedraw.removeListeners();
  			btnRedraw.setToolTipText("Redraw");
  			btnRedraw.setCommand(cmdRedraw);
  			btnRedraw.addActionListener(this);

  		zoomToolBar.add(btnZoom);
  			btnZoom.removeListeners();
  			btnZoom.setToolTipText("Zoom Window");
  			btnZoom.setCommand(cmdZoom);
  			btnZoom.addActionListener(this);

  		zoomToolBar.add(btnZoomIn);
  			btnZoomIn.removeListeners();
  			btnZoomIn.setToolTipText("Zoom In");
  			btnZoomIn.setCommand(cmdZoomIn);
  			btnZoomIn.addActionListener(this);

  		zoomToolBar.add(btnZoomOut);
  			btnZoomOut.removeListeners();
  			btnZoomOut.setToolTipText("Zoom Out");
  			btnZoomOut.setCommand(cmdZoomOut);
  			btnZoomOut.addActionListener(this);

  		zoomToolBar.add(btnZoomAll);
  			btnZoomAll.removeListeners();
  			btnZoomAll.setToolTipText("Zoom All");
  			btnZoomAll.setCommand(cmdZoomAll);
  			btnZoomAll.addActionListener(this);

  		zoomToolBar.add(btnZoomFit);
  			btnZoomFit.removeListeners();
  			btnZoomFit.setToolTipText("Zoom Extents");
  			btnZoomFit.setCommand(cmdZoomFit);
  			btnZoomFit.addActionListener(this);

  		zoomToolBar.add(btnZoomPrevious);
  			btnZoomPrevious.removeListeners();
  			btnZoomPrevious.setToolTipText("Zoom Last");
  			btnZoomPrevious.setCommand(cmdLastZoom);
  			btnZoomPrevious.addActionListener(this);

  		return zoomToolBar;
  	}  	

//	****************************************************************************  	

  	/** Makes the ToolBar GeoTransform with its components. */
  	private JToolBar getToolBarView()
  	{	
  		viewToolBar.removeAll();
  		viewToolBar.setFloatable(true);
  		viewToolBar.setRollover(true);

  		viewToolBar.add(btnMdlViews);
  		setDimensionButtons(btnMdlViews);
  			btnMdlViews.removeListeners();
  			btnMdlViews.setToolTipText("Models and Views");
  			btnMdlViews.setCommand(cmdModelView);
  			btnMdlViews.addActionListener(this);	

  		viewToolBar.add(btnAddView);
  			setDimensionButtons(btnAddView);
  			btnAddView.removeListeners();
  			btnAddView.setToolTipText("Add a View");
  			btnAddView.setCommand(cmdAddView);
  			btnAddView.addActionListener(this);	

  		viewToolBar.addSeparator();	

  	  	viewToolBar.add(btnXY);
  			setDimensionButtons(btnXY);
  			btnXY.removeListeners();
  			btnXY.setToolTipText("Projection XY");
  			btnXY.setCommand(cmdSetPlanXY);
  			btnXY.addActionListener(this);
  			
  		viewToolBar.add(btnYZ);
			setDimensionButtons(btnYZ);
			btnYZ.removeListeners();
  			btnYZ.setToolTipText("Projection YZ");
  			btnYZ.setCommand(cmdSetPlanYZ);
  			btnYZ.addActionListener(this);  
  			
  		viewToolBar.add(btnXZ);
  			setDimensionButtons(btnXZ);
  			btnXZ.removeListeners();
  			btnXZ.setToolTipText("Projection XZ");
  			btnXZ.setCommand(cmdSetPlanXZ);
  			btnXZ.addActionListener(this);  			

  		viewToolBar.add(btn3D);
  			setDimensionButtons(btn3D);
  			btn3D.removeListeners();
  			btn3D.setToolTipText("Isometric View");
  			btn3D.setCommand(cmdPerspective);
  			btn3D.addActionListener(this); 
  			
  	  	viewToolBar.add(btnTransform);
  			setDimensionButtons(btnTransform);
  			btnTransform.removeListeners();
  			btnTransform.setToolTipText("View Transform");
  			btnTransform.setCommand(cmdTransform);
  			btnTransform.addActionListener(this);	  			


//		viewToolBar.add(new JLabel(" "));

		viewToolBar.add(btnRotationX);
			setDimensionButtons(btnRotationX);
			btnRotationX.removeListeners();
  			btnRotationX.setToolTipText("Rotation in X");
  			btnRotationX.setCommand(cmdRotationX);
  			btnRotationX.addActionListener(this);

		viewToolBar.add(btnRotationY);
			setDimensionButtons(btnRotationY);
			btnRotationY.removeListeners();
  			btnRotationY.setToolTipText("Rotation in Y");
  			btnRotationY.setCommand(cmdRotationY);
  			btnRotationY.addActionListener(this);

		viewToolBar.add(btnRotationZ);
			setDimensionButtons(btnRotationZ);
			btnRotationZ.removeListeners();
  			btnRotationZ.setToolTipText("Rotation in Z");
  			btnRotationZ.setCommand(cmdRotationZ);
  			btnRotationZ.addActionListener(this);

  		return viewToolBar;
  	} 


//	****************************************************************************

  	/** Makes the ToolBar Draw with its components. */
  	private JToolBar getToolBarDraw()
  	{
  		drawToolBar.removeAll();
  		drawToolBar.setFloatable(true);

  		drawToolBar.add(btnVertex);
  			btnVertex.removeListeners();
  			btnVertex.setToolTipText("Draw Vertex");
  			btnVertex.setCommand(cmdVertex);
  			btnVertex.addActionListener(this);

  		drawToolBar.add(btnEdge);
  			btnEdge.removeListeners();
  			btnEdge.setToolTipText("Draw Edge");
  			btnEdge.setCommand(cmdEdge);
  			btnEdge.addActionListener(this);
  			
  	    drawToolBar.add(btnPolyEdge);
  	    	btnPolyEdge.removeListeners();
        	btnPolyEdge.setToolTipText("Draw PolyEdge");
        	btnPolyEdge.setCommand(cmdPolyEdge);
        	btnPolyEdge.addActionListener(this);
        	
        drawToolBar.add(btnRectangle);
        	btnRectangle.removeListeners();
        	btnRectangle.setCommand(cmdDrawRectangle);
        	btnRectangle.addActionListener(this);         	
        	
        drawToolBar.add(btnRegion);
        	btnRegion.removeListeners();
        	btnRegion.setCommand(cmdRegion);
        	btnRegion.addActionListener(this);        	
  		
        drawToolBar.add(btnFace);
        	btnFace.removeListeners();
			btnFace.setCommand(cmdFace);
			btnFace.addActionListener(this);
		
		drawToolBar.add(btnFrame);
		    btnFrame.removeListeners();
    		btnFrame.setToolTipText("Draw Frame...");
    		btnFrame.setCommand(cmdDrawFrame);
    		btnFrame.addActionListener(this);  

  		drawToolBar.addSeparator();

  		drawToolBar.add(btnHeSettings);
  			btnHeSettings.removeListeners();
  			btnHeSettings.setToolTipText("Half-edge Settings");
  			btnHeSettings.setCommand(cmdSettings);
  			btnHeSettings.addActionListener(this);  

  		return drawToolBar;
  	}
  	
//	****************************************************************************	

  	/** Makes the ToolBar Modify with its components. */
  	private JToolBar getToolBarInquiry()
  	{
  		inquiryToolBar.removeAll();
  		
  		inquiryToolBar.add(btnDistance);
  			btnDistance.removeListeners();
  			btnDistance.setCommand(cmdDistance);
  			btnDistance.addActionListener(this);
  			
  	  	inquiryToolBar.add(btnListObject);
  	  		btnListObject.removeListeners();
  	  		btnListObject.setCommand(cmdList);
  	  		btnListObject.addActionListener(this);  			
			
  		return inquiryToolBar;
  	}
  
//	****************************************************************************	

  	/** Makes the ToolBar Modify with its components. */
  	private JToolBar getToolBarEdit()
  	{
  		editToolBar.removeAll();
  		editToolBar.setFloatable(true);

  		editToolBar.add(btnSelect);
  			btnSelect.removeListeners();
  			btnSelect.setToolTipText("Select Element");
  			btnSelect.setCommand(cmdSelectObj);
  			btnSelect.addActionListener(this);

  		editToolBar.add(btnDelete);
  			btnDelete.removeListeners();
  			btnDelete.setToolTipText("Delete");
  			btnDelete.setCommand(cmdDelete);
  			btnDelete.addActionListener(this);
  			
  	  	editToolBar.add(btnParalela);
  	  		btnParalela.removeListeners();
  			btnParalela.setCommand(this.cmdCopyFrames);
  			btnParalela.addActionListener(this);  
  			
  		editToolBar.add(btnMoveV);
  			btnMoveV.removeListeners();
  			btnMoveV.setCommand(this.cmdMoveNodes);
  			btnMoveV.addActionListener(this);  
  			
  	  	editToolBar.add(btnMoveE);
  	  		btnMoveE.removeListeners();
  	  		btnMoveE.setCommand(this.cmdMoveFrames);
  	  		btnMoveE.addActionListener(this); 
  	  	
  	  	editToolBar.add(btnMirror);
  	  		btnMirror.removeListeners();
  	  		btnMirror.setCommand(this.cmdMirror);
  	  		btnMirror.addActionListener(this);     	  	
  				
  		return editToolBar;
  	}	 
  	
//  ****************************************************************************
  	
  	/** Sets the dimension for the buttons. */
  	private void setDimensionButtons(CmdButton btn)
  	{
  		Dimension dim = new Dimension(35,25);
  		btn.setSize(dim);
  		btn.setPreferredSize(dim);
  		btn.setMinimumSize(dim);
  		btn.setMaximumSize(dim);
  	}
	
//  ****************************************************************************
}//end of this class