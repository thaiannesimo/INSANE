/*
 * > /*
>  * INSANE - Interactive Structural Analysis Environment
>  *
>  * Copyright (C) 2003-2004
>  * Universidade Federal de Minas Gerais
>  * Escola de Engenharia
>  * Departamento de Engenharia de Estruturas
>  *
>  * Author's email :     insane@dees.ufmg.br
>  * Author's Website :   http://www.dees.ufmg.br/insane
>  *
>  * This program is free software; you can redistribute it and/or
>  * modify it under the terms of the GNU General Public License
>  * as published by the Free Software Foundation; either version 2
>  * of the License, or any later version.
>  *
>  * This program is distributed in the hope that it will be useful,
>  * but WITHOUT ANY WARRANTY; without even the implied warranty of
>  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
>  * GNU General Public License for more details.
>  *
>  * You should have received a copy of the GNU General Public License
>  * along with this program; if not, write to the Free Software
>  * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-
> 1307, USA.
 *
 */

package br.ufmg.dees.insane.ui.rich.prep.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.beans.PropertyVetoException;
import java.net.URL;
import java.util.ArrayList;
import java.util.ListIterator;
import java.util.Locale;

import javax.help.HelpSet;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JDesktopPane;
import javax.swing.JFrame;
import javax.swing.JInternalFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.UIManager;
import javax.swing.WindowConstants;
import javax.swing.plaf.FontUIResource;

import br.ufmg.dees.insane.commons.InsaneProperties;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.CommandHolder;
import br.ufmg.dees.insane.commons.view.CmdButton;
import br.ufmg.dees.insane.commons.view.CmdMenu;
import br.ufmg.dees.insane.commons.view.CmdToggleButton;
import br.ufmg.dees.insane.commons.view.ViewState;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.ui.rich.prep.view.command.AddFaceMouseCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.BreakAtCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.CascadeViewCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.CloseCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.CopyFrameCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.DeleteCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.DistanceCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.DistortCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.DivideFrameCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.DrawFrameCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.ExitCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.FitCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.GridCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.HideSelectedCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.InquiryCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.JoinFramesCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.KeyboardCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.LastZoomCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.LineCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.ListElementsCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.ModelSelectionCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.MoveFramesCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.MoveNodesCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.NewModelCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.NewViewCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.OpenCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.PointCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.RedoCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.RedrawCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.SaveFileAsCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.SaveFileCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.SaveOnExitCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.SelectAllCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.SelectAllEdgesCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.SelectAllFacesCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.SelectAllVertexCommand;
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
import br.ufmg.dees.insane.ui.rich.prep.view.command.SnapCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.TileViewCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.TransformCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.UnSelectAllCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.UndoCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.ZoomAllCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.ZoomCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.ZoomInCommand;
import br.ufmg.dees.insane.ui.rich.prep.view.command.ZoomOutCommand;

/**
 * This class makes a Desktop
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since october 2006
 */

public class DesktopPrep extends JFrame implements ActionListener {
    
	private static final long serialVersionUID = 1L;
	
    private ArrayList views = new ArrayList();
	private ArrayList<GeoPrepModel> modelList = new ArrayList<GeoPrepModel>();
    private InsaneProperties  properties = new InsaneProperties();
    private Locale currentLocale;

    // Main panel
	private JDesktopPane desktopPane = new JDesktopPane();
	
	// Panels
	private JPanel panelStatusBar = new JPanel();
	
    // Commands 
    private Command cmdOpen = new OpenCommand(this);
    private Command cmdSaveFile = new SaveFileCommand(this);
    private Command cmdSaveFileAs = new SaveFileAsCommand(this);
    private Command cmdClose = new CloseCommand(this);
	private Command cmdExit = new ExitCommand(this);
	private Command cmdNewModel = new NewModelCommand(this);
	private Command cmdTileView = new TileViewCommand(this);
	private Command cmdCascadeView = new CascadeViewCommand(this);
	//private Command cmdHelp = new HelpCommand(this);
    private Command cmdModelView = new ModelSelectionCommand(this);
    private Command cmdListElements = new ListElementsCommand(this);
    private Command cmdTransform = new TransformCommand(this);
    private Command cmdAddView = new NewViewCommand(this);
    
    
    // Commands that act on the selected internal frame
	private Command cmdZoom = new ZoomCommand();
	private Command cmdZoomIn = new ZoomInCommand();
	private Command cmdZoomOut = new ZoomOutCommand();
	private Command cmdZoomFit = new FitCommand();
	private Command cmdZoomAll = new ZoomAllCommand();
	private Command cmdLastZoom = new LastZoomCommand();
	private Command cmdRedraw = new RedrawCommand();
	private Command cmdSetPlanXY = new SetPlanXYCommand();
	private Command cmdSetPlanXZ = new SetPlanXZCommand();
	private Command cmdSetPlanYZ = new SetPlanYZCommand();
	private Command cmdRotationX = new SetRotationXCommand();
	private Command cmdRotationY = new SetRotationYCommand();
	private Command cmdRotationZ = new SetRotationZCommand();
	private Command cmdPerspective = new SetPerspectiveCommand();
    private Command cmdEdge = new LineCommand();
    private Command cmdVertex = new PointCommand();
    private Command cmdFace = new AddFaceMouseCommand();
    private Command cmdDrawFrame = new DrawFrameCommand();
	private Command cmdGrid = new GridCommand();
    private Command cmdSnap = new SnapCommand();
    private Command cmdDistort = new DistortCommand();
    private Command cmdKeyboard = new KeyboardCommand();
	private Command cmdDelete = new DeleteCommand();
	private Command cmdSelectObj = new SelectObjCommand();
	private Command cmdSelectAll = new SelectAllCommand();
	private Command cmdSelectAllFaces = new SelectAllFacesCommand();
	private Command cmdSelectAllEdges = new SelectAllEdgesCommand();
	private Command cmdSelectAllVertex = new SelectAllVertexCommand();
	private Command cmdUnSelectAll = new UnSelectAllCommand();
    private UndoCommand cmdUndo = new UndoCommand();
    private RedoCommand cmdRedo = new RedoCommand(); 
    private Command cmdInquiry = new InquiryCommand();
    private DistanceCommand cmdDistance = new DistanceCommand();
    private CopyFrameCommand cmdCopyFrames = new CopyFrameCommand();
    private MoveFramesCommand cmdMoveFrames = new MoveFramesCommand();
    private MoveNodesCommand cmdMoveNodes = new MoveNodesCommand();
    private BreakAtCommand cmdBreakFrame = new BreakAtCommand();
    private JoinFramesCommand cmdJoinFrames = new JoinFramesCommand();
    private DivideFrameCommand cmdDivideFrames = new DivideFrameCommand();
    private ShowOnlyCommand cmdShowOnly = new ShowOnlyCommand();
    private HideSelectedCommand cmdHideSelected = new HideSelectedCommand();
    private ShowAllCommand cmdShowAll = new ShowAllCommand();
    private Command cmdSettings = new SettingsCommand();
    
	
	// Menus
	private JMenuBar menuBar = new JMenuBar();
	
	
	// Menu File
	private JMenu menuFile = new JMenu("File");
	private CmdMenu itemNewModel = new CmdMenu("New",new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/New16.gif")));
	private CmdMenu itemOpen = new CmdMenu("Open", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Open16.gif")));
    private CmdMenu itemSave = new CmdMenu("Save", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Save16.gif")));
    private CmdMenu itemSaveAs = new CmdMenu("Save As", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SaveAs16.gif")));
    private CmdMenu itemClose = new CmdMenu("Close");
    private CmdMenu itemPrint = new CmdMenu("Print", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Print16.gif")));
    private CmdMenu itemExit = new CmdMenu("Exit");
    
    
    // Menu Model
	private JMenu menuGeometry = new JMenu("Geometry");
	private CmdMenu itemCopyFrames = new CmdMenu("Parallel Copies...");
	private CmdMenu itemMoveFrames = new CmdMenu("Move Frames...");
	private CmdMenu itemMoveNodes = new CmdMenu("Move Nodes...");
	private CmdMenu itemBreakFrame = new CmdMenu("Break at...");
	private CmdMenu itemJoinFrames = new CmdMenu("Join Two Frames");
	private CmdMenu itemDivideFrames = new CmdMenu("Divide...");
	
	private JMenu menuInquiry = new JMenu("Inquiry");
	private CmdMenu itemInquiry = new CmdMenu("Selected Element");
	private CmdMenu itemDist = new CmdMenu("Distance");
	private CmdMenu itemListElements = new CmdMenu("Planar Subdivision...");

	
	// Menu Window
	private JMenu menuWindow = new JMenu("Window");
    private CmdMenu itemCascade = new CmdMenu("Cascade");
    private CmdMenu itemTile = new CmdMenu("Tile");
    
    
    // Menu Settings
	private JMenu menuSettings = new JMenu("Settings");
    private CmdMenu itemToolBars = new CmdMenu("ToolBars");
    private CmdMenu itemGrid = new CmdMenu("Grid Spacing");
    private CmdMenu itemLimits = new CmdMenu("Drawing Area...");
    private CmdMenu itemVEF = new CmdMenu("Vertex / Edge / Face...");
    
    
    // Menu Draw
	private JMenu menuDraw = new JMenu("Draw");
    private CmdMenu itemDrawVertex = new CmdMenu("Vertex", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Point16.gif")));
    private CmdMenu itemDrawEdge = new CmdMenu("Edge", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Line16.gif")));
    private CmdMenu itemDrawFace = new CmdMenu("Face", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Face16.gif")));    
	private CmdMenu itemPolyline = new CmdMenu("Polyline", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Polyline16.gif")));
	private CmdMenu itemQuad = new CmdMenu("Quadratic Curve", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Quad16.gif")));
	private CmdMenu itemCubic = new CmdMenu("Cubic Curve", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Cubic16.gif")));
	private CmdMenu itemDrawFrame = new CmdMenu("Frame...", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Frame16.gif")));

	
	// Menu Edit
    private JMenu menuEdit = new JMenu("Edit");
    private CmdMenu itemUndo = new CmdMenu("Undo", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Undo16.gif")));
    private CmdMenu itemRedo = new CmdMenu("Redo", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redo16.gif")));
    private CmdMenu itemCut = new CmdMenu("Cut", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Cut16.gif")));
    private CmdMenu itemCopy = new CmdMenu("Copy", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Copy16.gif")));
    private CmdMenu itemPaste = new CmdMenu("Paste", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Paste16.gif")));
    private CmdMenu itemDelete = new CmdMenu("Erase Element", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Delete16.gif")));
    
    
    // Menu Select
	private JMenu menuSelect = new JMenu("Select");
	private CmdMenu itemSelect = new CmdMenu("Select", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Selection.gif")));
	private CmdMenu itemSelAllFaces = new CmdMenu("Select All Faces");
	private CmdMenu itemSelAllEdges = new CmdMenu("Select All Edges");
	private CmdMenu itemSelAllVertex = new CmdMenu("Select All Vertex");
	private CmdMenu itemSelectAll = new CmdMenu("Select All");
	private CmdMenu itemUnSelectAll = new CmdMenu("Unselect All");
   
    
    // Menu View
	private JMenu menuView = new JMenu("View");
	private CmdMenu itemAddView = new CmdMenu("Add View");
	private CmdMenu itemViews = new CmdMenu("Models and Views...");
	private CmdMenu itemShowOnly = new CmdMenu("Show Selected");
	private CmdMenu itemHideSelected = new CmdMenu("Hide Selected");
	private CmdMenu itemShowAll = new CmdMenu("Show All");
	private CmdMenu itemWindow = new CmdMenu("Window", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Zoom16.gif")));
	private CmdMenu itemZoomIn = new CmdMenu("In", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomIn16.gif")));
	private CmdMenu itemZoomOut = new CmdMenu("Out", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomOut16.gif")));
	private CmdMenu itemExtents = new CmdMenu("Extents", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomExtents16.gif")));
	private CmdMenu itemAll = new CmdMenu("All", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomAll16.gif")));
	private CmdMenu itemLastZoom = new CmdMenu("Last", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomPrevious16.gif")));
	private CmdMenu itemRedraw = new CmdMenu("Redraw", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redraw16.gif")));
	private CmdMenu itemXYPlan = new CmdMenu("Projection in XY plane");
	private CmdMenu itemXZPlan = new CmdMenu("Projection XZ");
	private CmdMenu itemYZPlan = new CmdMenu("Projection YZ");
	private CmdMenu itemPerspect = new CmdMenu("Isometric View"); 
	private CmdMenu itemRotationX = new CmdMenu("Rotate in X axis");
	private CmdMenu itemRotationY = new CmdMenu("Rotate in  Y axis");
	private CmdMenu itemRotationZ = new CmdMenu("Rotate in  Z axis");
	private CmdMenu itemTransform = new CmdMenu("Transformations...");
   
	
	// Menu Help
    private JMenu menuHelp = new JMenu("Help");
    //private CmdMenu itemHelp = new CmdMenu("Open", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Open16.gif")));
	private CmdMenu itemHelpTopics = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Help16.gif")));
	private CmdMenu itemBugReport = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Bug16.gif")));
	private CmdMenu itemAbout = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/About16.gif")));
	
    
	// Tools
	private JPanel toolPanel = new JPanel();
	
	
	// ToolBar File
	private JToolBar fileToolBar = new JToolBar("File");
	private CmdButton btnNewMdl = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/New16.gif")));
	private CmdButton btnOpen = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Open16.gif")));
	private CmdButton btnSave = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Save16.gif")));
	private CmdButton btnSaveAs = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SaveAs16.gif")));
	

	
	// ToolBar Zoom	
	private JToolBar zoomToolBar = new JToolBar("Zoom");
	private CmdButton btnZoomFit = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomExtents16.gif")));
	private CmdButton btnZoom = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Zoom16.gif")));
	private CmdButton btnZoomIn = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomIn16.gif")));
	private CmdButton btnZoomOut = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomOut16.gif")));
	private CmdButton btnZoomAll = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomAll16.gif")));
	private CmdButton btnZoomPrevious = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomPrevious16.gif")));
    private CmdButton btnRedraw = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redraw16.gif")));

	
	// ToolBar View
	private JToolBar viewToolBar = new JToolBar("View");
	private CmdButton btnTransform = new CmdButton("VT");
    private CmdButton btnAddView = new CmdButton("+V");
	private CmdButton btnMdlViews = new CmdButton("Md");
	private CmdButton btnXY = new CmdButton("XY");
	private CmdButton btnXZ = new CmdButton("XZ");
	private CmdButton btnYZ = new CmdButton("YZ");
	private CmdButton btn3D = new CmdButton("3D");
	private CmdButton btnRotationX = new CmdButton(" Rot X ");
	private CmdButton btnRotationY = new CmdButton(" Rot Y ");
	private CmdButton btnRotationZ = new CmdButton(" Rot Z ");
	
	
	// ToolBar Draw	
    private JToolBar drawToolBar = new JToolBar("Draw");
    private CmdButton btnVertex = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Point16.gif")));
    private CmdButton btnEdge = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Line16.gif")));
    private CmdButton btnFace = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Face16.gif")));
    private CmdButton btnHeSettings = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SettingsPr16.gif")));
    
	// ToolBar Edit
    private JToolBar editToolBar = new JToolBar("Modify");
    private CmdButton btnDelete = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Delete16.gif")));
    private CmdButton btnSelect = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Selection.gif")));
    private CmdButton btnUndo = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Undo16.gif")));
    private CmdButton btnRedo = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redo16.gif")));
    //private CmdButton cut = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Cut16.gif")));
    //private CmdButton copy = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Copy16.gif")));
    //private CmdButton paste = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Paste16.gif")));

    
	// Componentes JavaHelp
	//private HelpSet helpset;
    //private HelpBroker helpBroker;
    
    
    // TextArea
    private TextAreaPanel textArea = new TextAreaPanel(this);
    
    
    // TextFields
	private JTextField txf_msg = new JTextField(21);
	private JTextField txf_coord = new JTextField("Coords :",1);
    
	
	// ToggleButtons
	private CmdToggleButton btn_grid = new CmdToggleButton("Grid");
    private CmdToggleButton btn_snap = new CmdToggleButton("Snap");
    private CmdToggleButton btn_distort = new CmdToggleButton("Dst");
    private CmdToggleButton btn_keyboard = new CmdToggleButton("Kbd");
    
//  ****************************************************************************
	
	/**
	 * The constructor method. <br>
	 * Calls the init() method throwing an exception.
	 */
	public DesktopPrep() {
	    try {
	    	init();
	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	}
	
//  ****************************************************************************
	
	/**
	 *  It's called by the constructor. <br>
	 *  Sets Panels, components and provides a window listener.
	 */
	private void init() throws Exception {
		
		setHelp("br/ufmg/dees/insane/help/helpset.hs");
        //linkHelp();
        
        this.setFonts();

		this.setTitle("INSANE PREP " + this.getProperties().getVersion());
        this.setResizable(true);
        this.setSize(Toolkit.getDefaultToolkit().getScreenSize().width - 100, Toolkit.getDefaultToolkit().getScreenSize().height-100);
        this.setSize(new Dimension(800, 640));
        this.setExtendedState(JFrame.MAXIMIZED_BOTH);
		
        this.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
		this.addWindowListener(new WindowAdapter() {
		    public void windowClosing(WindowEvent e)
		    {
		    	closeAllModels();
		        System.exit(JFrame.EXIT_ON_CLOSE);
		    }
		});
		
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);
		
		this.setJMenuBar(menuBar);

		this.getContentPane().setLayout(new BorderLayout());
		this.getContentPane().add(toolPanel, BorderLayout.NORTH);
		this.getContentPane().add(desktopPane, BorderLayout.CENTER);
		this.getContentPane().add(panelStatusBar,BorderLayout.SOUTH);

		this.setInitialInterface();
	}
		
//  ****************************************************************************
	
	/**
	 * The method sets the initial Interface
	 */
	public void setInitialInterface() {

		// Makes the MenuBar
		this.getJMenuBar().updateUI();
	    menuBar.setBackground(Color.WHITE);
		menuBar.setForeground(Color.BLACK);
		menuBar.removeAll();
		menuBar.add(getMenuFile());
		menuBar.add(getMenuEdit());
		menuBar.add(getMenuSelect());
		menuBar.add(getMenuView());	
		menuBar.add(getMenuDraw());
		menuBar.add(getmenuGeometry());
		menuBar.add(getMenuSettings());
		menuBar.add(getMenuWindow());
		menuBar.add(getMenuHelp()); 
		

		// Makes the ToolBar
        toolPanel.removeAll();
		toolPanel.setLayout(new BoxLayout(toolPanel, BoxLayout.LINE_AXIS));
        toolPanel.add(getToolBarFile());
        toolPanel.add(getToolBarDraw());
        toolPanel.add(getToolBarEdit());
        toolPanel.add(getToolBarZoom());
        toolPanel.add(getToolBarView());
        
        
		// Makes the panelStatusBar
		this.getPanelStatusBar();
		
		// Initialize the textArea
		textArea.addText("To start a design section, choose [ File>>New ]  " +
				         "or  [ File>>Open ].");
		
		// Toggle Buttons
		this.btn_grid.setForeground(Color.LIGHT_GRAY);
		this.btn_grid.setSelected(true);
		
		this.btn_snap.setForeground(Color.LIGHT_GRAY);
		this.btn_snap.setSelected(true);
		
		this.btn_distort.setForeground(Color.LIGHT_GRAY);
		this.btn_distort.setSelected(true);
		
		this.btn_keyboard.setForeground(Color.LIGHT_GRAY);
		this.btn_keyboard.setSelected(true);
		
		
		// Set the state of the menus
		this.setInterface(false);
		
		
        // Updates de desktopPane
		desktopPane.removeAll();
		desktopPane.setBackground(Color.LIGHT_GRAY);
		desktopPane.repaint();
		desktopPane.updateUI();
		
		this.repaint();
	}

//	****************************************************************************
	
	/** Enable or not any buttons and menus. */
	public void setInterface(Boolean st)
	{
		// Menus
		this.menuEdit.setEnabled(st);
		this.menuSelect.setEnabled(st);
		this.menuView.setEnabled(st);
		this.menuDraw.setEnabled(st);
		this.menuGeometry.setEnabled(st);
		this.menuSettings.setEnabled(st);
		this.menuWindow.setEnabled(st);
		this.itemClose.setEnabled(st);
		this.itemSave.setEnabled(st);
		this.itemSaveAs.setEnabled(st);
		
		// Toolbars
	    this.zoomToolBar.setVisible(st);
	    this.viewToolBar.setVisible(st);
	    this.drawToolBar.setVisible(st);
	    this.editToolBar.setVisible(st);	
	}
	
//  ****************************************************************************
	
	public void setFonts() {
		try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            // UIManager.setLookAndFeel(UIManager.getInstalledLookAndFeels()[0].getClassName());
            Font fontCurrent = UIManager.getFont("Button.font");
            String name = fontCurrent.getName();
            
            //Creates similar font with the specified style and size
            FontUIResource fontResourceNew  = new FontUIResource(name, Font.PLAIN, 12);
            
            //Sets all items fonts
            UIManager.put("Button.font", fontResourceNew);
            UIManager.put("CheckBox.font", fontResourceNew);
            UIManager.put("CheckBoxMenuItem.font", fontResourceNew);
            UIManager.put("ColorChooser.font", fontResourceNew);
            UIManager.put("ComboBox.font", fontResourceNew);
            UIManager.put("DesktopIcon.font", fontResourceNew);
            UIManager.put("EditorPane.font", fontResourceNew);
            UIManager.put("InternalFrame.font", fontResourceNew);
            UIManager.put("Label.font", fontResourceNew);
            UIManager.put("List.font", fontResourceNew);
            UIManager.put("MenuBar.font", fontResourceNew);
            UIManager.put("Menu.font", fontResourceNew);
            UIManager.put("MenuItem.font", fontResourceNew);
            UIManager.put("OptionPane.font", fontResourceNew);
            UIManager.put("PasswordField.font", fontResourceNew);
            UIManager.put("PopupMenu.font", fontResourceNew);
            UIManager.put("ProgressBar.font", fontResourceNew);
            UIManager.put("RadioButton.font", fontResourceNew);
            UIManager.put("RadioButtonMenuItem.font", fontResourceNew);
            UIManager.put("ScrollPane.font", fontResourceNew);
            UIManager.put("TabbedPane.font", fontResourceNew);
            UIManager.put("TableHeader.font", fontResourceNew);
            UIManager.put("TextArea.font", fontResourceNew);
            UIManager.put("TextField.font", fontResourceNew);
            UIManager.put("TextPane.font", fontResourceNew);
            UIManager.put("TitledBorder.font", fontResourceNew);
            UIManager.put("ToggleButton.font", fontResourceNew);
            UIManager.put("ToolBar.font", fontResourceNew);
            UIManager.put("ToolTip.font", fontResourceNew);
            UIManager.put("Tree.font", fontResourceNew);
            UIManager.put("Viewport.font", fontResourceNew);
        }
        catch (Exception e){}
	}
	
//  ****************************************************************************
	
	/** Returns the properties.
	*@return The properties.
	*/
	public InsaneProperties getProperties() {
		return properties;
	}

//	****************************************************************************
	
	/** Adds a Command to the undoList.
	 * @param cmd a the desired command
	 **/
	public void addInternalFrame(InterfacePrep intFrame) {
		this.repaint();
		intFrame.setVisible(true);
		intFrame.setIconifiable(true);
		intFrame.setResizable(true);
		intFrame.setMaximizable(true);
		intFrame.setClosable(true);
		intFrame.pack();
		intFrame.setSize(this.getWidth()-5, this.getHeight() - (this.menuBar.getHeight() + (this.toolPanel.getHeight()) + (this.panelStatusBar.getHeight() + 35)));
		intFrame.setLocation(0,0);
		intFrame.setDesktopFrame(this);


		desktopPane.add(intFrame);
		
		try{
			intFrame.setSelected(true);
		}catch (PropertyVetoException e){
			e.printStackTrace();
		}
		
//		try {
//			intFrame.setMaximum(true);
//		} catch (PropertyVetoException e) {
//			e.printStackTrace();
//		}
		
	    this.setStateButtons();
		
		desktopPane.setVisible(true);
		desktopPane.repaint();
		desktopPane.updateUI();
		intFrame.toFront();
	}
	
//  ****************************************************************************
     
  	/** Sets the panel StateButtons of this Interface. */
  	public void setStateButtons()
  	{
  		InterfacePrep intFrame = (InterfacePrep)this.desktopPane.getSelectedFrame();
  		// Grid state
  		if (((ViewState)intFrame.getView().getViewState()).isGridOn())
  		{
  			this.btn_grid.setForeground(Color.BLUE);
  		    this.btn_grid.setSelected(false);
  		}
  		else
  		{
  			this.btn_grid.setForeground(Color.GRAY);
  			this.btn_grid.setSelected(true);
  		}
  		
  		
  		// Snap state
  		if (((ViewState)intFrame.getView().getViewState()).isSnapOn())
  		{
  			this.btn_snap.setForeground(Color.BLUE);
  			this.btn_snap.setSelected(false);
  		}
  		else
  		{
  			this.btn_snap.setForeground(Color.GRAY);
  			this.btn_snap.setSelected(true);
  		}
  		
  		
  		// Distort state
  		if (((ViewState)intFrame.getView().getViewState()).isDistort())
  		{
  			this.btn_distort.setForeground(Color.BLUE);
  			this.btn_distort.setSelected(false);
  		}
  		else
  		{
  			this.btn_distort.setForeground(Color.GRAY);
  		    this.btn_distort.setSelected(true);
  		}
  			
  		// Keybord state
  		if (intFrame.isKeyboardOn() == true)
  		{
  		    btn_keyboard.setForeground(Color.BLUE);
  		    this.btn_keyboard.setSelected(false);
  		}
  		else
  		{
  		    btn_keyboard.setForeground(Color.GRAY);
  		    this.btn_keyboard.setSelected(true);
  		}
      }   	
	
//  ****************************************************************************

	/** Adds a Command to the undoList.
	 * @param cmd a the desired command
	 **/
	public void addToUndo(Command cmd) {
        cmdUndo.add(cmd);
        itemUndo.setEnabled(true);
        btnUndo.setEnabled(true);	
	}
	
//  ****************************************************************************	
	
	/** Return the last command executed. */
	public Command getLastCommand()
	{
		return this.cmdUndo.getLast();
	}

//  ****************************************************************************

	/** Adds a Command to the redoList.
	 * @param cmd a the desired command
	 */
	public void addToRedo(Command cmd) {
        if (!(cmd instanceof DeleteCommand)){
            cmdRedo.add(cmd);
            itemRedo.setEnabled(true);
            btnRedo.setEnabled(true);
        }	
	}

//  ****************************************************************************

	/** Disables the redo command.*/
	public void nothingToRedo() {
        cmdRedo.clear();
        itemRedo.setEnabled(false);
        btnRedo.setEnabled(false);		
	}

//  ****************************************************************************

	/** Disables the undo command.*/
	public void nothingToUndo() {
        cmdUndo.clear();
        itemUndo.setEnabled(false);
        btnUndo.setEnabled(false);		
	}  	
  	
//  ****************************************************************************
	
	/**
	* Sets the Status Bar coord text.
	* @param x The first "X" coordinate.
	* @param y The second "Y" coordinate.
	*/
	public void setCoord(String x, String y)
	{
		this.txf_coord.setText("Coords: " + x + ", " + y);
	}
	
//  ****************************************************************************
	
	/**
	* Sets the Status Bar message.
	* @param str The text to be shown
	*/
//	public void setMessage(String str)
//	{
//		this.txf_msg.setText(str);
//	}	
	
//  ****************************************************************************
  	
	/** Return the desktopPane's CoordField. */
    public JTextField getCoordField()
    {
    	return this.txf_coord;
    }
    
//  ****************************************************************************
  	
    /** Return the desktopPane's MsgField. */
    public JTextField getMsgField()
    {
    	return this.txf_msg;
    }
    
//  ****************************************************************************
    
	public void setInterfaceCommands()
	{
		InterfacePrep intFrame = (InterfacePrep)desktopPane.getSelectedFrame();

	    ((LineCommand)this.cmdEdge).setParent(intFrame, this);
	    ((PointCommand)this.cmdVertex).setParent(intFrame, this);
	    ((AddFaceMouseCommand)this.cmdFace).setParent(intFrame, this);
	    ((DrawFrameCommand)this.cmdDrawFrame).setParent(intFrame, this);

		((DeleteCommand)this.cmdDelete).setParent(intFrame, this);
		((CopyFrameCommand)this.cmdCopyFrames).setParent(intFrame, this);
		((MoveFramesCommand)this.cmdMoveFrames).setParent(intFrame, this);
		((MoveNodesCommand)this.cmdMoveNodes).setParent(intFrame, this);
		((BreakAtCommand)this.cmdBreakFrame).setParent(intFrame, this);
		((JoinFramesCommand)this.cmdJoinFrames).setParent(intFrame, this);
		((DivideFrameCommand)this.cmdDivideFrames).setParent(intFrame, this);
		
		((SelectObjCommand)this.cmdSelectObj).setParent(intFrame, this);
		((SelectAllCommand)this.cmdSelectAll).setParent(intFrame, this);
		((SelectAllFacesCommand)this.cmdSelectAllFaces).setParent(intFrame, this);
		((SelectAllEdgesCommand)this.cmdSelectAllEdges).setParent(intFrame, this);
		((SelectAllVertexCommand)this.cmdSelectAllVertex).setParent(intFrame, this);
		((UnSelectAllCommand)this.cmdUnSelectAll).setParent(intFrame, this);
		
		((GridCommand)this.cmdGrid).setParent(intFrame, this);
		((SnapCommand)this.cmdSnap).setParent(intFrame, this);
		((DistortCommand)this.cmdDistort).setParent(intFrame, this);
		((KeyboardCommand)this.cmdKeyboard).setParent(intFrame, this);
		
		((InquiryCommand)this.cmdInquiry).setParent(intFrame, this);
		((DistanceCommand)this.cmdDistance).setParent(intFrame, this);
		
		((ZoomCommand)this.cmdZoom).setParent(intFrame, this);
		((ZoomInCommand)this.cmdZoomIn).setParent(intFrame, this);
		((ZoomOutCommand)this.cmdZoomOut).setParent(intFrame, this);
		((FitCommand)this.cmdZoomFit).setParent(intFrame, this);
		((ZoomAllCommand)this.cmdZoomAll).setParent(intFrame, this);
		((LastZoomCommand)this.cmdLastZoom).setParent(intFrame, this);
		((RedrawCommand)this.cmdRedraw).setParent(intFrame, this);
		
		((SetPlanXYCommand)this.cmdSetPlanXY).setParent(intFrame, this); 
		((SetPlanXZCommand)this.cmdSetPlanXZ).setParent(intFrame, this);
		((SetPlanYZCommand)this.cmdSetPlanYZ).setParent(intFrame, this);
		((SetRotationXCommand)this.cmdRotationX).setParent(intFrame, this);
		((SetRotationYCommand)this.cmdRotationY).setParent(intFrame, this);
		((SetRotationZCommand)this.cmdRotationZ).setParent(intFrame, this);
		((SetPerspectiveCommand)this.cmdPerspective).setParent(intFrame, this);
		
		((UndoCommand)this.cmdUndo).setParent(intFrame, this);
		((RedoCommand)this.cmdRedo).setParent(intFrame, this);
		
		((ShowOnlyCommand)this.cmdShowOnly).setParent(intFrame, this);
		((HideSelectedCommand)this.cmdHideSelected).setParent(intFrame, this);
		((ShowAllCommand)this.cmdShowAll).setParent(intFrame, this);
		
		((SettingsCommand)this.cmdSettings).setParent(intFrame, this);
		
	}
	
//  ****************************************************************************
	
	/** Method which executes the desired action to each command.*/
	public void actionPerformed(ActionEvent evt)
	{
		this.setInterfaceCommands();
		CommandHolder obj = (CommandHolder)evt.getSource();
		obj.getCommand().execute();
	}

//  ****************************************************************************	
	
//	public void windowListener(ActionEvent evt)
//	{
//		
//	}

//  ***************************************************************************
	
	/** Returns the textArea of the desktopPane. */
	public TextAreaPanel getDesktopTextArea() {
		return textArea;
	};
	
//  ****************************************************************************
	
	/** Returns the views. */
	public ArrayList getViews() {
		return views;
	}

//  ****************************************************************************
	
	/**
	 * @param views The views to set.
	 */
	public void setViews(ArrayList views) {
		this.views = views;
	}

//  ****************************************************************************
	
	/**
	 * @return Returns the desktopPane.
	 */
	public JDesktopPane getDesktop() {
		return desktopPane;
	}

//  ****************************************************************************
	
	/**
	 * @param desktopPane The desktop to set.
	 */
	public void setDesktop(JDesktopPane desktop) {
		this.desktopPane = desktop;
	}
	
//  ****************************************************************************	
	
	/**
	 * The method return the modelList.
	 * @return Returns The modelList.
	 */
	public ArrayList getModelList() {
		return modelList;
	}
	
//  ****************************************************************************
	
	/**
	 * The method set the field modelList from the parameter model.
	 * @param model The model to set.
	 */
	public void addModelList(GeoPrepModel model) {
		modelList.add(model);
	}
	
//  ****************************************************************************
	
	/**
	 * The method remove from the field modelList the parameter model.
	 * @param model The model to remove.
	 */
	public void removeModelList(GeoPrepModel model) {
		modelList.remove(model);
	}	

//  ****************************************************************************
	
	/**
	 * The method return the itemHelp.
	 * @return Returns The itemHelp.
	 */
	public CmdMenu getItemHelp() {
		return null;//itemHelp;
	}
	
//  ****************************************************************************
	
	/**
	 * The method set the field itemHelp from the parameter itemHelp.
	 * @param itemHelp The itemHelp to set.
	 */

	public void setItemHelp(CmdMenu itemHelp) {
		//this.itemHelp = itemHelp;
	}
	
//  ****************************************************************************
	
	/** This method is used by the ExitCommand.
	  *  It closes all models.
	  */
	public void closeAllModels()
	{
		GeoPrepModel model;
		
	    ListIterator iterator = this.getModelList().listIterator();
	    while (iterator.hasNext())
	    {
	    	model = (GeoPrepModel)iterator.next();  
	    	if (model.isModified() == true)
	    	{
	        	int value = 10;
	            value = JOptionPane.showConfirmDialog(this,
	                    "Save the changes in " + model.getName() + " ?", "Exit and Save",
	                    JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
	            
	            if (value == JOptionPane.YES_OPTION)
	            {
	            	SaveOnExitCommand save = new SaveOnExitCommand(this, model);
	            	save.execute();
	            }
	    	}
	    }// while
	}
	
//  ****************************************************************************
	
	/** This method is used by the CloseCommand.
	 *  It closes only one Model.
     */
    public void closeModel(GeoPrepModel model)
    {
		String msg = "Close the  [ " + model.getName() + " ]  and its views ?";
		int resp = JOptionPane.showConfirmDialog(null, msg, "Confirmation", 0);
	
		if (resp == 0)
		{
			if (model.isModified() == true)
			{
				int value = 10;
				value = JOptionPane.showConfirmDialog(this,
						"Save the changes in " + model.getName() + " before close it ?", "Save changes and Close",
						JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        
				if (value == JOptionPane.YES_OPTION)
				{
					SaveOnExitCommand save = new SaveOnExitCommand(this, model);
					save.execute();
				}
			}
    	
			JInternalFrame[] desktopViews = this.getDesktop().getAllFrames();
			int nViewsDtk = desktopViews.length;
			InterfacePrep view;
		
			for (int k=0; k<nViewsDtk; k++)
			{
				view = ((InterfacePrep)desktopViews[k]);
				if (view.getModel().equals(model) == true)
					this.getDesktop().remove(view);
			}
			model.deleteObservers();
			this.removeModelList(model);
			this.getDesktop().repaint();
			this.getDesktopTextArea().addText("The model  [ " + model.getName() + " ]  was closed.");
			desktopViews = this.getDesktop().getAllFrames();
			if (desktopViews.length != 0)
				this.getDesktop().setSelectedFrame(desktopViews[0]);
		}
    }	
	
//  ****************************************************************************
	
	/**
	 * The method set the field menuHelp from the parameter menuHelp.
	 * @param menuHelp The menuHelp to set.
	 */
	public void setMenuHelp(JMenu menuHelp) {
		this.menuHelp = menuHelp;
	}
	
//  ****************************************************************************
	
	public void setHelp(String helpSetName)
	{
        // Encontra o arquivo HelpSet e cria o HelpBroker
        ClassLoader loader = DesktopPrep.class.getClassLoader();
        try {
          @SuppressWarnings("unused")
		URL url = HelpSet.findHelpSet(loader, helpSetName, currentLocale);
          //helpset = new HelpSet(loader, url);
          //helpBroker = helpset.createHelpBroker();
		} catch (Exception e) {
			//ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.InsaneLangPack-ui-rich-full", currentLocale);
			//this.getDesktopTextArea().addText("HelpSet " + helpSetName + " " + bundle.getString("gNotFound"));
		}
		// Creates HelpBroker
		//helpBroker = helpset.createHelpBroker();
		// Sets the font and size
		//helpBroker.setFont(UIManager.getFont("Courier"));
      }
	      

//  **************************************************************************** 
      
    public JMenuBar getDesktopMenuBar()
    {
    	return this.menuBar;
    }
 
//  **************************************************************************** 
    
    public JPanel getDesktopStatusBar()
    {
    	return this.panelStatusBar;
    }   
    
//  **************************************************************************** 
    
    public JPanel getDesktopToolPanel()
    {
    	return this.toolPanel;
    } 
    
//  ****************************************************************************
//  Métodos para montar os Menus e as Toolbars	
//  ****************************************************************************
      
  	/** Makes the File menu with its components. */
  	private JMenu getMenuFile()
  	{
        menuFile.setMnemonic(KeyEvent.VK_F);
        menuFile.add(itemNewModel);	    
    	itemNewModel.setCommand(cmdNewModel);
    	itemNewModel.addActionListener(this);
    	itemNewModel.setMnemonic(KeyEvent.VK_N);
    	itemNewModel.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, ActionEvent.CTRL_MASK));    
        
        
        menuFile.add(itemOpen);
        	itemOpen.setCommand(cmdOpen);
        	itemOpen.addActionListener(this);
        	itemOpen.setMnemonic(KeyEvent.VK_O);
        	itemOpen.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, ActionEvent.CTRL_MASK));
        
        menuFile.add(itemSave);
        	itemSave.setCommand(cmdSaveFile);
        	itemSave.addActionListener(this);
        	itemSave.setMnemonic(KeyEvent.VK_S);
        	itemSave.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, ActionEvent.CTRL_MASK));
        
        menuFile.add(itemSaveAs);
        	itemSaveAs.setCommand(cmdSaveFileAs);
        	itemSaveAs.addActionListener(this);
        	itemSaveAs.setMnemonic(KeyEvent.VK_A);
        	itemSaveAs.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, ActionEvent.SHIFT_MASK));
        	
       menuFile.addSeparator(); 	
        	
            menuFile.add(itemClose);
            itemClose.setCommand(cmdClose);
            itemClose.addActionListener(this);
            itemClose.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_W, ActionEvent.CTRL_MASK));        	
        
        menuFile.addSeparator();
        
        menuFile.add(itemPrint);
        	//itemPrint.setCommand(printCmd);
        	itemPrint.setEnabled(false);
        	itemPrint.addActionListener(this);
        	itemPrint.setMnemonic(KeyEvent.VK_P);
        	itemPrint.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_P, ActionEvent.CTRL_MASK));
        
		menuFile.addSeparator();

		menuFile.add(itemExit);
        	itemExit.setCommand(cmdExit);
        	itemExit.addActionListener(this);
        	itemExit.setMnemonic(KeyEvent.VK_X);
        	itemPrint.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, ActionEvent.CTRL_MASK));
        	
        return menuFile;
  	}
 
  	
//	****************************************************************************
  	
  	/** Makes the Models menu with its components. */
  	private JMenu getMenuInquiry()
  	{  	
  		menuInquiry.setMnemonic(KeyEvent.VK_T);
    	menuInquiry.add(itemInquiry);
    		itemInquiry.setCommand(cmdInquiry); 
    		itemInquiry.addActionListener(this);
    		itemInquiry.setMnemonic(KeyEvent.VK_I);
    		itemInquiry.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_I, ActionEvent.CTRL_MASK));  		
  		
    	menuInquiry.add(itemDist);
  			itemDist.setCommand(cmdDistance); 
  			itemDist.addActionListener(this);
  			itemDist.setMnemonic(KeyEvent.VK_D);
  			itemDist.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_D, ActionEvent.CTRL_MASK));
    		
        menuInquiry.add(itemListElements);         	
    		itemListElements.setCommand(cmdListElements); 
    		itemListElements.addActionListener(this);
    		itemListElements.setMnemonic(KeyEvent.VK_L);
    		itemListElements.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_L, ActionEvent.CTRL_MASK));
        
  		return menuInquiry;
  	}
  	
//	****************************************************************************
  	
  	/** Makes the Models menu with its components. */
  	private JMenu getmenuGeometry()
  	{
        menuGeometry.setMnemonic(KeyEvent.VK_V);        	
        
        menuGeometry.add(itemCopyFrames);  
            itemCopyFrames.setToolTipText("Make parallel copies.");
         	itemCopyFrames.setCommand(cmdCopyFrames); 
         	itemCopyFrames.addActionListener(this);
         	itemCopyFrames.setMnemonic(KeyEvent.VK_C);
         	itemCopyFrames.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_C, ActionEvent.CTRL_MASK));
         	
         menuGeometry.addSeparator();         	
         		
         menuGeometry.add(itemMoveNodes);  
         	itemMoveNodes.setToolTipText("Move the selected nodes.");
         	itemMoveNodes.setCommand(cmdMoveNodes); 
         	itemMoveNodes.addActionListener(this);
         	itemMoveNodes.setMnemonic(KeyEvent.VK_N);
         	itemMoveNodes.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, ActionEvent.CTRL_MASK));
         	
         menuGeometry.add(itemMoveFrames);  
         	itemMoveFrames.setToolTipText("Move the selected frames.");
         	itemMoveFrames.setCommand(cmdMoveFrames); 
         	itemMoveFrames.addActionListener(this);
         	itemMoveFrames.setMnemonic(KeyEvent.VK_F);
         	itemMoveFrames.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F, ActionEvent.CTRL_MASK));
         	
         menuGeometry.addSeparator();
         
         menuGeometry.add(itemBreakFrame);  
         	itemBreakFrame.setToolTipText("Break a frame at a specified position.");
         	itemBreakFrame.setCommand(cmdBreakFrame); 
         	itemBreakFrame.addActionListener(this);
         	itemBreakFrame.setMnemonic(KeyEvent.VK_B);
         	itemBreakFrame.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_B, ActionEvent.CTRL_MASK));

         menuGeometry.add(itemDivideFrames);  
         	itemDivideFrames.setToolTipText("Divide a frame in n parts.");
         	itemDivideFrames.setCommand(cmdDivideFrames); 
         	itemDivideFrames.addActionListener(this);
         	itemDivideFrames.setMnemonic(KeyEvent.VK_D);
         	itemDivideFrames.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_D, ActionEvent.CTRL_MASK));         	
         	
         menuGeometry.addSeparator(); 
         
         menuGeometry.add(itemJoinFrames);  
         	itemJoinFrames.setToolTipText("Join two frames.");
         	itemJoinFrames.setCommand(cmdJoinFrames); 
         	itemJoinFrames.addActionListener(this);
         	itemJoinFrames.setMnemonic(KeyEvent.VK_M);
         	itemJoinFrames.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_M, ActionEvent.CTRL_MASK));         	
 
         menuGeometry.addSeparator();          	
         	
         menuGeometry.add(getMenuInquiry());         	
    		    		
  		return menuGeometry;
  	}
  		
//  ****************************************************************************
  	
  	 /** Makes the Window menu with its components. */
  	 private JMenu getMenuWindow()
  	 {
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
          	itemVEF.setCommand(cmdSettings);
          	itemVEF.addActionListener(this);         		
         		
    	  return menuSettings;
      }
      
//   ***************************************************************************       
  	/** Makes the View menu with its components. */
  	private JMenu getMenuView()
  	{
  		menuView.setMnemonic(KeyEvent.VK_V);
  		
  		menuView.add(itemAddView);
  			itemAddView.setCommand(cmdAddView);
  			itemAddView.addActionListener(this);
  			itemAddView.setMnemonic(KeyEvent.VK_D);
  			itemAddView.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_D, ActionEvent.SHIFT_MASK));
  			
  		menuView.add(itemViews);   
            itemViews.setToolTipText("Manager Models and Views.");
    		itemViews.setCommand(cmdModelView); 
    		itemViews.addActionListener(this);
    		itemViews.setMnemonic(KeyEvent.VK_M);
    		itemViews.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_M, ActionEvent.CTRL_MASK));  			
  			
  		menuView.addSeparator();
  		
  		menuView.add(itemWindow);
  			itemWindow.setCommand(cmdZoom);
  			itemWindow.addActionListener(this);
  			itemWindow.setMnemonic(KeyEvent.VK_W);
  			itemWindow.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_W, ActionEvent.SHIFT_MASK));
  		
  		menuView.add(itemZoomIn);
  			itemZoomIn.setCommand(cmdZoomIn);
  			itemZoomIn.addActionListener(this);
  			itemZoomIn.setMnemonic(KeyEvent.VK_I);
  			itemZoomIn.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_I, ActionEvent.SHIFT_MASK));
  		
  		menuView.add(itemZoomOut);
  			itemZoomOut.setCommand(cmdZoomOut);
  			itemZoomOut.addActionListener(this);
  			itemZoomOut.setMnemonic(KeyEvent.VK_O);
  			itemZoomOut.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, ActionEvent.SHIFT_MASK));
  		
  		menuView.add(itemAll);
  			itemAll.setCommand(cmdZoomAll);
  			itemAll.addActionListener(this);
  			itemAll.setMnemonic(KeyEvent.VK_A);
  			itemAll.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_A, ActionEvent.SHIFT_MASK));
  		
  		menuView.add(itemExtents);
  			itemExtents.setCommand(cmdZoomFit);
  			itemExtents.addActionListener(this);
  			itemExtents.setMnemonic(KeyEvent.VK_E);
  			itemExtents.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_E, ActionEvent.SHIFT_MASK));
  		
  		menuView.add(itemLastZoom);
  			itemLastZoom.setCommand(cmdLastZoom);
  			itemLastZoom.addActionListener(this);
  			itemLastZoom.setMnemonic(KeyEvent.VK_L);
  			itemLastZoom.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_L, ActionEvent.SHIFT_MASK));
  		
  		menuView.add(itemRedraw);
  			itemRedraw.setCommand(cmdRedraw);
  			itemRedraw.addActionListener(this);
  			itemRedraw.setMnemonic(KeyEvent.VK_R);
  			itemRedraw.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_R, ActionEvent.SHIFT_MASK));
  			
  	  	menuView.addSeparator();  	  	  		
  	  	
  	  	menuView.add(itemShowOnly);
  	  			itemShowOnly.setCommand(cmdShowOnly);
  	  			itemShowOnly.addActionListener(this);
  	  			itemShowOnly.setMnemonic(KeyEvent.VK_S);
  	  			itemShowOnly.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, ActionEvent.SHIFT_MASK));
  	  			
  	    menuView.add(itemHideSelected);
  	    		itemHideSelected.setCommand(cmdHideSelected);
  	    		itemHideSelected.addActionListener(this);
  	    		itemHideSelected.setMnemonic(KeyEvent.VK_T);
  	    		itemHideSelected.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_T, ActionEvent.SHIFT_MASK));  	  			
  	  		
  	  	menuView.add(itemShowAll);
  	  		itemShowAll.setCommand(cmdShowAll);
  	  		itemShowAll.addActionListener(this);
  	  		itemShowAll.setMnemonic(KeyEvent.VK_H);
  	  		itemShowAll.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_H, ActionEvent.SHIFT_MASK)); 
  	  		
  	   menuView.addSeparator();
  			
  		menuView.add(itemXYPlan);
  			itemXYPlan.setCommand(cmdSetPlanXY);
  			itemXYPlan.addActionListener(this);
  			
  		//menuView.add(itemXZPlan);
  			itemXZPlan.setCommand(cmdSetPlanXZ);
  			itemXZPlan.addActionListener(this);
  			
  		//menuView.add(itemYZPlan);
  			itemYZPlan.setCommand(cmdSetPlanYZ);
  			itemYZPlan.addActionListener(this);
  			
  	  	menuView.add(itemPerspect);
  			itemPerspect.setCommand(cmdPerspective);
  			itemPerspect.addActionListener(this);  			
  			
  		//menuView.add(itemRotationX);
  			itemRotationX.setCommand(cmdRotationX);
  			itemRotationX.addActionListener(this);	
  			
  		//menuView.add(itemRotationY);
  			itemRotationY.setCommand(cmdRotationY);
  			itemRotationY.addActionListener(this);	
  			
  		//menuView.add(itemRotationZ);
  			itemRotationZ.setCommand(cmdRotationZ);
  			itemRotationZ.addActionListener(this);	
  			
  		//menuView.addSeparator();  	
  		
  		menuView.add(itemTransform);
  			itemTransform.setCommand(cmdTransform);
  			itemTransform.addActionListener(this);	
	  			
  	    return menuView;					
  	}

//    ****************************************************************************
  	
  	/** Makes the Draw menu with its components. */
  	private JMenu getMenuDraw()
  	{
  		menuDraw.setMnemonic(KeyEvent.VK_D);
  		menuDraw.add(itemDrawVertex);
  			itemDrawVertex.setCommand(cmdVertex);
  			itemDrawVertex.addActionListener(this);
  		
  		menuDraw.add(itemDrawEdge);
  			itemDrawEdge.setCommand(cmdEdge);
  			itemDrawEdge.addActionListener(this);
  			
  	  	menuDraw.add(itemDrawFace);
  	  		itemDrawFace.setCommand(cmdFace);
  	  		itemDrawFace.addActionListener(this); 
  	  		
  	  	menuDraw.addSeparator();
  			
  	    menuDraw.add(itemPolyline);
  	        itemPolyline.setCommand(null);//(polylineCmd);
  	        itemPolyline.setEnabled(false);
  			//itemPolyline.addActionListener(this);
  			
  		menuDraw.add(itemQuad);
  	        itemQuad.setCommand(null);//(quadCmd);
  	        itemQuad.setEnabled(false);
  			//itemQuad.addActionListener(this);
  			
  		menuDraw.add(itemCubic);
  	        itemCubic.setCommand(null);//(cubicCmd);
  	        itemCubic.setEnabled(false);
  			//itemCubic.addActionListener(this);  		
  	        
  	    menuDraw.addSeparator();
  	    
  	  	menuDraw.add(itemDrawFrame);
  	  		itemDrawFrame.setCommand(cmdDrawFrame);
  	  		itemDrawFrame.setEnabled(true);
  	  		itemDrawFrame.addActionListener(this);   	        
  			
  	    return menuDraw;	
  	}
  	
//  ****************************************************************************
  	
  	/** Makes the Edit menu with its components. */
  	private JMenu getMenuEdit()
  	{
  		menuEdit.setMnemonic(KeyEvent.VK_E);
      	menuEdit.add(itemUndo);
          	itemUndo.setEnabled(true);
          	itemUndo.setCommand(cmdUndo);
          	itemUndo.addActionListener(this);
          	itemUndo.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, ActionEvent.CTRL_MASK));
          
          menuEdit.add(itemRedo);
          	itemRedo.setEnabled(false);
          	itemRedo.setCommand(cmdRedo);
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
      		itemDelete.setCommand(cmdDelete);
      		itemDelete.addActionListener(this);           	
  		
  	    return menuEdit;	
  	}
  	
//  **************************************************************************** 
  	
  	/** Makes the Select menu. */
  	private JMenu getMenuSelect()
  	{
  		menuSelect.setMnemonic(KeyEvent.VK_S);
  		menuSelect.add(itemSelect);
  			itemSelect.setCommand(cmdSelectObj);
  			itemSelect.addActionListener(this);
  			itemSelect.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, ActionEvent.CTRL_MASK));
  			
  		menuSelect.addSeparator();
  		
      	menuSelect.add(itemSelectAll);
  		itemSelectAll.setCommand(cmdSelectAll);
  		itemSelectAll.addActionListener(this);
  		itemSelectAll.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_A, ActionEvent.CTRL_MASK));
  			
  		menuSelect.add(itemSelAllFaces);
  			itemSelAllFaces.setCommand(cmdSelectAllFaces);
  			itemSelAllFaces.addActionListener(this);
  			itemSelAllFaces.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F, ActionEvent.CTRL_MASK));  		
  		
  		menuSelect.add(itemSelAllEdges);
      		itemSelAllEdges.setCommand(cmdSelectAllEdges);
      		itemSelAllEdges.addActionListener(this);
      		itemSelAllEdges.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_E, ActionEvent.CTRL_MASK));
      		
      	menuSelect.add(itemSelAllVertex);
      		itemSelAllVertex.setCommand(cmdSelectAllVertex);
      		itemSelAllVertex.addActionListener(this);
      		itemSelAllVertex.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_V, ActionEvent.CTRL_MASK));
      		
      	menuSelect.addSeparator();
      	
        menuSelect.add(itemUnSelectAll);
      		itemUnSelectAll.setCommand(cmdUnSelectAll);
      		itemUnSelectAll.addActionListener(this);
      		itemUnSelectAll.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_U, ActionEvent.CTRL_MASK));      		
      		
  		return menuSelect;
  	}
            
//  ****************************************************************************  	 
    	
      /** Makes the Help menu with its components. */
      private JMenu getMenuHelp()
      {	
        menuHelp.setMnemonic(KeyEvent.VK_H);   
	    menuHelp.add(itemHelpTopics);
    		itemHelpTopics.setCommand(null);
    		//itemHelpTopics.addActionListener(this);
    		
        menuHelp.add(itemBugReport);   
        
        menuHelp.add(itemAbout);
		
	    return menuHelp;
      }

      
//  ****************************************************************************
  	
  	/** Makes the ToolBar File with its components. */
  	private JToolBar getToolBarFile()
  	{   
  		fileToolBar.setFloatable(true);
  		
        fileToolBar.add(btnNewMdl);
        btnNewMdl.setToolTipText("New Model");
        btnNewMdl.setCommand(cmdNewModel);
        btnNewMdl.addActionListener(this);    	  
    	  
        fileToolBar.add(btnOpen);
        btnOpen.setToolTipText("Open Model");
        btnOpen.setCommand(cmdOpen);
        btnOpen.addActionListener(this);
        
        fileToolBar.add(btnSave);
        btnSave.setToolTipText("Save Model");
        btnSave.setCommand(cmdSaveFile);
        btnSave.addActionListener(this);
        
        fileToolBar.add(btnSaveAs);
        btnSaveAs.setToolTipText("Save Model As");
        btnSaveAs.setCommand(cmdSaveFileAs);
        btnSaveAs.addActionListener(this);
        
  		return fileToolBar;
  	}
      
//  ****************************************************************************  	
	
  	/** Makes the ToolBar Zoom with its components. */
	private JToolBar getToolBarZoom()
	{	
		zoomToolBar.setFloatable(true);
	
		zoomToolBar.add(btnRedraw);
			btnRedraw.setToolTipText("Redraw");
			btnRedraw.setCommand(cmdRedraw);
			btnRedraw.addActionListener(this);
		
		zoomToolBar.add(btnZoom);
			btnZoom.setToolTipText("Zoom Window");
			btnZoom.setCommand(cmdZoom);
			btnZoom.addActionListener(this);
		
		zoomToolBar.add(btnZoomIn);
			btnZoomIn.setToolTipText("Zoom In");
			btnZoomIn.setCommand(cmdZoomIn);
			btnZoomIn.addActionListener(this);
		
		zoomToolBar.add(btnZoomOut);
			btnZoomOut.setToolTipText("Zoom Out");
			btnZoomOut.setCommand(cmdZoomOut);
			btnZoomOut.addActionListener(this);
		
		zoomToolBar.add(btnZoomAll);
			btnZoomAll.setToolTipText("Zoom All");
			btnZoomAll.setCommand(cmdZoomAll);
			btnZoomAll.addActionListener(this);
		
		zoomToolBar.add(btnZoomFit);
			btnZoomFit.setToolTipText("Zoom Extents");
			btnZoomFit.setCommand(cmdZoomFit);
			btnZoomFit.addActionListener(this);
		
		zoomToolBar.add(btnZoomPrevious);
			btnZoomPrevious.setToolTipText("Zoom Last");
			btnZoomPrevious.setCommand(cmdLastZoom);
			btnZoomPrevious.addActionListener(this);

		return zoomToolBar;
	}  	
  	
//  ****************************************************************************  	
	
	/** Makes the ToolBar GeoTransform with its components. */
	private JToolBar getToolBarView()
	{	
		viewToolBar.setFloatable(true);
		viewToolBar.setRollover(true);

		viewToolBar.add(btnMdlViews);
			btnMdlViews.setToolTipText("Models and Views");
			btnMdlViews.setCommand(cmdModelView);
			btnMdlViews.addActionListener(this);	
			
		viewToolBar.add(btnAddView);
			btnAddView.setToolTipText("Add a View");
			btnAddView.setCommand(cmdAddView);
			btnAddView.addActionListener(this);	
			
		viewToolBar.addSeparator();	
	
		viewToolBar.add(btnXY);
			btnXY.setToolTipText("Projection XY");
			btnXY.setCommand(cmdSetPlanXY);
			btnXY.addActionListener(this);
			
		viewToolBar.add(btn3D);
			btn3D.setToolTipText("Isometric View");
			btn3D.setCommand(cmdPerspective);
			btn3D.addActionListener(this);
			
		viewToolBar.add(btnTransform);
			btnTransform.setToolTipText("View Transform");
			btnTransform.setCommand(cmdTransform);
			btnTransform.addActionListener(this);			
								
		//viewToolBar.add(btnXZ);
			btnXZ.setToolTipText("Projection XZ");
			btnXZ.setCommand(cmdSetPlanXZ);
			btnXZ.addActionListener(this);
		
		//viewToolBar.add(btnYZ);
			btnYZ.setToolTipText("Projection YZ");
			btnYZ.setCommand(cmdSetPlanYZ);
			btnYZ.addActionListener(this);

		
		//viewToolBar.add(new JLabel(" "));
		
		//viewToolBar.add(btnRotationX);
			btnRotationX.setToolTipText("Rotation in X");
			btnRotationX.setCommand(cmdRotationX);
			btnRotationX.addActionListener(this);
		
		//viewToolBar.add(btnRotationY);
			btnRotationY.setToolTipText("Rotation in Y");
			btnRotationY.setCommand(cmdRotationY);
			btnRotationY.addActionListener(this);
		
		//viewToolBar.add(btnRotationZ);
			btnRotationZ.setToolTipText("Rotation in Z");
			btnRotationZ.setCommand(cmdRotationZ);
			btnRotationZ.addActionListener(this);
			
		return viewToolBar;
	} 
	
	
//  ****************************************************************************
	
	/** Makes the ToolBar Draw with its components. */
	private JToolBar getToolBarDraw()
	{
		drawToolBar.setFloatable(true);
		
        drawToolBar.add(btnVertex);
        	btnVertex.setToolTipText("Draw Vertex");
        	btnVertex.setCommand(cmdVertex);
        	btnVertex.addActionListener(this);
    
    	drawToolBar.add(btnEdge);
    		btnEdge.setToolTipText("Draw Edge");
    		btnEdge.setCommand(cmdEdge);
    		btnEdge.addActionListener(this);
    		
        drawToolBar.add(btnFace);
    		btnFace.setToolTipText("Draw Face");
    		btnFace.setCommand(cmdFace);
    		btnFace.addActionListener(this);
    		
    	drawToolBar.addSeparator();
    		
    	drawToolBar.add(btnHeSettings);
    		btnHeSettings.setToolTipText("Half-edge Settings");
    		btnHeSettings.setCommand(cmdSettings);
    		btnHeSettings.addActionListener(this);  
    		
		return drawToolBar;
	}	
	
//  ****************************************************************************	
	
	/** Makes the ToolBar Modify with its components. */
	private JToolBar getToolBarEdit()
	{
		editToolBar.setFloatable(true);
		
		editToolBar.add(btnSelect);
		btnSelect.setToolTipText("Select Element");
		btnSelect.setCommand(cmdSelectObj);
		btnSelect.addActionListener(this);
		
		editToolBar.add(btnDelete);
			btnDelete.setToolTipText("Delete");
			btnDelete.setCommand(cmdDelete);
			btnDelete.addActionListener(this);

		return editToolBar;
	}	
  
//  ****************************************************************************
      
      private JPanel getPanelStatusBar()
      {
    	  //--------------------
    	  //Setting status bar	
    	  txf_msg.setEditable(false);
    	  txf_msg.setBorder(BorderFactory.createEmptyBorder(3,3,1,3));
    	  txf_msg.setText(" Escola de Engenharia da UFMG");
    	  
    	  txf_coord.setEditable(false);
    	  txf_coord.setBorder(BorderFactory.createEmptyBorder(3,3,1,3));
    	  this.setCoord("" + 0.0, "" + 0.0);
    	  
    	  btn_grid.setMargin(new Insets(0,1,0,1));
    	  btn_grid.setCommand(cmdGrid);
    	  btn_grid.addActionListener(this);
    	  
    	  btn_snap.setMargin(new Insets(0,1,0,1));
    	  btn_snap.setCommand(cmdSnap);
    	  btn_snap.addActionListener(this);
    	  
    	  btn_distort.setMargin(new Insets(0,1,0,1));
    	  btn_distort.setToolTipText("Distort the Grid");
    	  btn_distort.setCommand(cmdDistort);
    	  btn_distort.addActionListener(this);
    	  
    	  btn_keyboard.setMargin(new Insets(0,1,0,1));
    	  btn_keyboard.setToolTipText("Keyboard");
    	  btn_keyboard.setCommand(cmdKeyboard);
    	  btn_keyboard.addActionListener(this);
    	  
    	  JPanel PanelButtons = new JPanel();
    	  PanelButtons.setLayout(new GridLayout(1,4,1,1));
    	  PanelButtons.add(btn_keyboard);
    	  PanelButtons.add(btn_grid);
    	  PanelButtons.add(btn_snap);
    	  PanelButtons.add(btn_distort);
    	  
    	  JPanel PanelLine1 = new JPanel();
    	  PanelLine1.setLayout(new BoxLayout(PanelLine1, BoxLayout.X_AXIS));
    	  PanelLine1.setBorder(BorderFactory.createRaisedBevelBorder());
    	  PanelLine1.add(txf_coord);
    	  PanelLine1.add(PanelButtons);
    	  PanelLine1.add(txf_msg);
    	  
    	  JPanel PanelLine2 = new JPanel();
    	  PanelLine2.setLayout(new BoxLayout(PanelLine2, BoxLayout.X_AXIS));
    	  PanelLine2.add(textArea);
    	  
    	  panelStatusBar.setLayout(new BoxLayout(panelStatusBar, BoxLayout.Y_AXIS));
    	  panelStatusBar.add(PanelLine2);
    	  panelStatusBar.add(PanelLine1);

    	  return panelStatusBar;
      }
         
 
//  ****************************************************************************
}//end of this class

