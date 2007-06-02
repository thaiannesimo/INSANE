package br.ufmg.dees.insane.ui.rich.learn.learn_view;


import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JMenu;
import javax.swing.JPanel;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;

import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.InsaneProperties;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.CommandHolder;
import br.ufmg.dees.insane.commons.view.CmdButton;
import br.ufmg.dees.insane.commons.view.CmdMenu;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.commons.view.ViewState;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.LearnController;

public class InternalInterfaceLearn extends InsaneInternalInterface {

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	private LearnView view = new LearnView(this);
	private InsaneProperties properties = new InsaneProperties();
	private JPanel drawArea = new JPanel();

		
// ****************************************************************************
//  								Menu Itens   
// ****************************************************************************	
	
	
	private static JMenu menuEdit = new JMenu("Edit");
		private static CmdMenu itemUndo = new CmdMenu("Undo", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Undo16.gif")));
		private static CmdMenu itemRedo = new CmdMenu("Redo", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redo16.gif")));
		private static CmdMenu itemCut = new CmdMenu("Cut", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Cut16.gif")));
		private static CmdMenu itemCopy = new CmdMenu("Copy", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Copy16.gif")));
		private static CmdMenu itemPaste = new CmdMenu("Paste", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Paste16.gif")));
	    private static CmdMenu itemSelectAll = new CmdMenu("Select All");
	    private static CmdMenu itemDelete = new CmdMenu("Delete", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Delete16.gif")));

	    
	private static JMenu menuView = new JMenu("View");
	    private static CmdMenu itemWindow = new CmdMenu("Window", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Zoom16.gif")));
	    private static CmdMenu itemZoomIn = new CmdMenu("In", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomIn16.gif")));
	    private static CmdMenu itemZoomOut = new CmdMenu("Out", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomOut16.gif")));
	    private static CmdMenu itemExtents = new CmdMenu("Extents", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomExtents16.gif")));
	    private static CmdMenu itemAll = new CmdMenu("All", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomAll16.gif")));
	    private static CmdMenu itemLastZoom = new CmdMenu("Last", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomPrevious16.gif")));
	    private static CmdMenu itemRedraw = new CmdMenu("Redraw", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redraw16.gif")));
	
		
	private static JMenu menuSettings = new JMenu("Settings");
	    private static CmdMenu itemSettings = new CmdMenu("Settings", new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Settings16.gif")));
	    private static CmdMenu itemGenSettings = new CmdMenu("General Settings");
	    private static CmdMenu itemLimSettings = new CmdMenu("Limits Settings");
	    private static CmdMenu itemGridSettings = new CmdMenu("Grid Settings");
	    private static CmdMenu itemScaSettings = new CmdMenu("Scales Settings");
		
		
	private static JMenu menuProcInteractive = new JMenu("Interactive");
	    private static JMenu menuEquations = new JMenu("Equations");
		private static JMenu menuDisplacements = new JMenu("Displacements");
		private static JMenu menuStrainXDisplacements = new JMenu("StrainXDisplacements");
		private static JMenu menuStressXStrain = new JMenu("StressXStrain");
		private static JMenu menuElementEquilibrium = new JMenu("Element Equilibrium");
		private static JMenu menuModelEquilibrium = new JMenu("Model Equilibrium");
		private static JMenu menuModelSolution = new JMenu("Model Solution");
		private static JMenu menuElementSolution = new JMenu("Element Solution");
		
		
// ****************************************************************************
//								ToolBars Butons  
// ****************************************************************************	

		
	private static JToolBar fileToolBar = new JToolBar();
		private static CmdButton btnOpen = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Open16.gif")));
		private static CmdButton btnSave = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Save16.gif")));
		private static CmdButton btnSaveAs = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SaveAs16.gif")));
		private static CmdButton btnPrint = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Print16.gif")));
	
		
	private static JToolBar zoomToolBar = new JToolBar();
		private static CmdButton btnRedraw = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redraw16.gif")));
		private static CmdButton btnFit = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomExtents16.gif")));
		private static CmdButton btnZoom = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Zoom16.gif")));
		private static CmdButton btnZoomIn = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomIn16.gif")));
		private static CmdButton btnZoomOut = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomOut16.gif")));
		private static CmdButton btnZoomAll = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomAll16.gif")));
		private static CmdButton btnZoomPrevious = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomPrevious16.gif")));
	
		
	private static JToolBar editToolBar = new JToolBar();
		private static CmdButton btnUndo = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Undo16.gif")));
		private static CmdButton btnRedo = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redo16.gif")));
		private static CmdButton btnCut = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Cut16.gif")));
		private static CmdButton btnCopy = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Copy16.gif")));
		private static CmdButton btnPaste = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Paste16.gif")));
		private static CmdButton btnDelete = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Delete16.gif")));
		
	private static JToolBar interactiveProcToolBar = new JToolBar();
		private static CmdButton btnEquations = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Equations16.gif")));
		private static CmdButton btnDisplacements = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Displacements16.gif")));
		private static CmdButton btnStrainXDisplacements = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/StrainXDisplacements16.gif")));
		private static CmdButton btnStressXStrain = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/StressXStrain16.gif")));
		private static CmdButton btnElementEquilibrium = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ElementEquilibrium16.gif")));
		private static CmdButton btnModelEquilibrium = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ModelEquilibrium16.gif")));
		private static CmdButton btnModelSolution = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ModelSolution16.gif")));
		private static CmdButton btnElementSolution = new CmdButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ElementSolution16.gif")));
	
	
// ****************************************************************************

	/**
	 * The Constructor: construct this internal inteface
	 */
	public InternalInterfaceLearn()	
	{
		try{
			init();
		}catch(Exception e) {
			e.printStackTrace();
		}
	}

// ****************************************************************************

	/**
	 *  It's called by the constructor.
	 *  Sets Panels, components and provides a window listener.
	 */
	private void init() throws Exception 
	{
		this.setTitle("INSANE LEARN " + this.getProperties().getVersion());
		this.setFonts();
		this.setSize(new Dimension(800,640));
		this.setMaximizable(true);
		this.setClosable(true);
		this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		this.getContentPane().setLayout(new BorderLayout());

		this.getView().getDrawingArea().setSize(this.getSize());
		this.getView().getDrawingArea().setPreferredSize(this.getSize());
		this.getView().getDrawingArea().setMaximumSize(this.getSize());
		this.getView().getDrawingArea().setMinimumSize(this.getSize());
		this.getView().getDrawingArea().setSize(this.getSize());

		this.drawArea.setLayout(new BorderLayout());
		this.drawArea.setBorder(BorderFactory.createEmptyBorder(0,0,0,0));
		this.drawArea.add(this.view.getDrawingArea(), BorderLayout.CENTER);
		this.getContentPane().add(drawArea, BorderLayout.CENTER);
		this.setInitialInterface();
	}

//	 ****************************************************************************

	/** Sets the initial Interface. */
	public void setInitialInterface() 
	{
		((LearnViewState)this.view.getViewState()).setDistort(true);
		(this.view).getDrawingArea().setDistort(true);
		((LearnView)this.view).getDrawingArea().setRepainting(true);
		((LearnView)this.view).getDrawingArea().repaint();
		drawArea.removeAll();
		drawArea.add(((LearnView)this.view).getDrawingArea(), BorderLayout.CENTER);
		((LearnView)this.view).getDrawingArea().removeAllCommands();
		((LearnView)this.view).getDrawingArea().setCursor();
		drawArea.repaint();
		drawArea.updateUI(); 
		this.repaint();
	}

// ****************************************************************************

	@Override
	public int getModule() 
	{
		return InsaneConstants.MODULE_POSTPROCESSOR;
	}

// ****************************************************************************

	/** Sets the Model.
	 *  @param mdl The Model to be set.
	 */
	public void setModel() 
	{
		((LearnController)this.view.getController()).setView(this.view);
		((LearnView)this.view).getDrawingArea().setZoom(((LearnViewState)this.view.getViewState()).getLimits());
		((LearnView)this.view).getDrawingArea().setPrecision(((LearnViewState)this.view.getViewState()).getPrecision());
		((LearnView)this.view).getDrawingArea().setSnap(false);
		((LearnView)this.view).getDrawingArea().setGridColor(((LearnViewState)this.view.getViewState()).gridColor);
		((LearnView)this.view).getDrawingArea().setGrid(((ViewState)this.view.getViewState()).isGridOn());
		((LearnView)this.view).getDrawingArea().setGrid(false);
		((LearnView)this.view).getDrawingArea().setGridIncs(((LearnViewState)this.view.getViewState()).getGridXInc(),((LearnViewState)this.view.getViewState()).getGridYInc());
		((LearnView)this.view).getDrawingArea().setBackground(((LearnViewState)this.view.getViewState()).bgcolor);
		this.getView().getViewState().setDistort(false);
		this.getView().getDrawingArea().setDistort(false);
		this.view.getController().compose();
		this.view.getController().fit();
	}

// ****************************************************************************

	/** Returns the properties.
	 *@return The properties.
	 */
	public InsaneProperties getProperties() 
	{
		return properties;
	}

// ****************************************************************************

	public void setAllLabels(Locale arg0) 
	{
		// TODO Auto-generated method stub
	}

// ****************************************************************************

	/** Adds a Command to the undoList.
	 * @param cmd a the desired command
	 **/
	public void addToUndo(Command cmd) 
	{

	}

// ****************************************************************************

	/** Adds a Command to the redoList.
	 * @param cmd a the desired command
	 */
	public void addToRedo(Command cmd) 
	{

	}

// ****************************************************************************

	/** Disables the redo command.*/
	public void nothingToRedo() 
	{

	}

// ****************************************************************************

	/** Disables the undo command.*/
	public void nothingToUndo() 
	{

	}

// ****************************************************************************

	/**
	 * Sets the Status Bar coord text.
	 * @param x The first "X" coordinate.
	 * @param y The second "Y" coordinate.
	 */
	public void setCoord(String x, String y) 
	{
		InsaneInterface owner = ((InsaneInterface)this.getOwner());
		owner.setCoord(x, y, "");
	}

// ****************************************************************************

	/**
	 * Sets the Status Bar message.
	 * @param str The text to be shown
	 */
	public void setMessage(String str) 
	{
		//	this.messageField.setText(str);
	}

// ****************************************************************************

	/** Method which executes the desired action to each command.*
	 * @param evt Action Event
	 */
	public void actionPerformed(ActionEvent evt) 
	{
		CommandHolder obj = (CommandHolder)evt.getSource();
		obj.getCommand().execute();
	}

// ****************************************************************************

	public LearnView getView() 
	{
		return view;
	}

// ****************************************************************************

	public void setView(LearnView view) 
	{
		this.view = view;
	}
	
	
// ****************************************************************************
// 									Menus
// ****************************************************************************
	
	
	/** Adds the Menus on Desktop. 
	 * @return menus All menus to be added
	 */
	public ArrayList<JMenu> getMenuList() 
	{
		ArrayList<JMenu> menus = new ArrayList<JMenu>();
		menus.add(getMenuEdit());
		menus.add(getMenuView());	
		menus.add(getMenuSettings());
		menus.add(getMenuProcInteractive());
		this.setMenuFile();
		this.stateButtons();
		
		return menus;
		
	}

// ****************************************************************************
	
	/** Makes the File menu with its components. */
	private void setMenuFile()
	{

	}

// ****************************************************************************

	/** Makes the Edit menu with its components. 
	 * @return menuEdit Menu Edit
	 */
	private JMenu getMenuEdit() 
	{  
		
	    menuEdit.setMnemonic(KeyEvent.VK_E);
	    
	    menuEdit.add(itemUndo);
	    itemUndo.addActionListener(this);
	    itemUndo.setMnemonic(KeyEvent.VK_U);
	    itemUndo.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, ActionEvent.CTRL_MASK));
	    
	    menuEdit.add(itemRedo);
	    itemRedo.addActionListener(this);
	    itemRedo.setMnemonic(KeyEvent.VK_R);
	    itemRedo.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Y, ActionEvent.CTRL_MASK));
	    
	    menuEdit.addSeparator();
	    
	    menuEdit.add(itemCut);
	    itemCut.addActionListener(this);
	    itemCut.setMnemonic(KeyEvent.VK_C);
	    itemCut.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_X, ActionEvent.CTRL_MASK));
	    
	    menuEdit.add(itemCopy);
	    itemDelete.addActionListener(this);
	    itemCopy.setMnemonic(KeyEvent.VK_O);
	    itemCopy.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_C, ActionEvent.CTRL_MASK));
	    
	    menuEdit.add(itemPaste);
	    itemPaste.addActionListener(this);
	    itemPaste.setMnemonic(KeyEvent.VK_P);
	    itemPaste.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_V, ActionEvent.CTRL_MASK));
	    
	    menuEdit.addSeparator();
	    
	    menuEdit.add(itemSelectAll);
	    itemSelectAll.addActionListener(this);
	    itemSelectAll.setMnemonic(KeyEvent.VK_A);
	    itemSelectAll.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_A, ActionEvent.CTRL_MASK));
	    
	    menuEdit.add(itemDelete);
	    itemDelete.addActionListener(this);
	    itemDelete.setMnemonic(KeyEvent.VK_D);
	    itemDelete.setAccelerator(KeyStroke.getKeyStroke("DELETE"));
		
	return menuEdit;
	
	}
	
// ****************************************************************************

	/** Makes the View menu with its components. 
	 * @return menuView Menu View
	 */
	private JMenu getMenuView() 
	{  
		
	    menuView.setMnemonic(KeyEvent.VK_V);
	    
	    menuView.add(itemWindow);
	    itemWindow.addActionListener(this);
	    itemWindow.setMnemonic(KeyEvent.VK_W);
	    itemWindow.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, ActionEvent.SHIFT_MASK));
	    
	    menuView.add(itemZoomIn);
	    itemZoomIn.addActionListener(this);
	    itemZoomIn.setMnemonic(KeyEvent.VK_I);
	    itemZoomIn.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_EQUALS, ActionEvent.SHIFT_MASK));
		
	    menuView.add(itemZoomOut);
	    itemZoomOut.addActionListener(this);
	    itemZoomOut.setMnemonic(KeyEvent.VK_O);
		itemZoomOut.setAccelerator(KeyStroke.getKeyStroke("MINUS"));
	    
		menuView.add(itemAll);
	    itemAll.addActionListener(this);
	    itemAll.setMnemonic(KeyEvent.VK_A);
	    itemAll.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_A, ActionEvent.SHIFT_MASK));
		
	    menuView.add(itemExtents);
	    itemExtents.addActionListener(this);
	    itemExtents.setMnemonic(KeyEvent.VK_E);
	    itemExtents.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_E, ActionEvent.SHIFT_MASK));
	    
	    menuView.add(itemLastZoom);
	    itemLastZoom.addActionListener(this);
	    itemLastZoom.setMnemonic(KeyEvent.VK_L);
	    itemLastZoom.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_L, ActionEvent.SHIFT_MASK));
		
		menuView.addSeparator();
		
		menuView.add(itemRedraw);
		itemLastZoom.addActionListener(this);
	    itemRedraw.setMnemonic(KeyEvent.VK_R);
	    itemLastZoom.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_R, ActionEvent.SHIFT_MASK));
		
	return menuView;
	
	}
	
// ****************************************************************************

	/** Makes the Settings menu with its components. ]
	 * @return menuSettings Menu Settings
	 */
	private JMenu getMenuSettings() 
	{  
		
	    menuSettings.setMnemonic(KeyEvent.VK_S);
		
		menuSettings.add(itemSettings);
		itemSettings.setMnemonic(KeyEvent.VK_S);
	    itemSettings.addActionListener(this);
		
		menuSettings.addSeparator();
		
		menuSettings.add(itemGenSettings);
		itemGenSettings.setMnemonic(KeyEvent.VK_G);
	    itemGenSettings.addActionListener(this);
		
		menuSettings.add(itemLimSettings);
		itemLimSettings.setMnemonic(KeyEvent.VK_L);
	    itemLimSettings.addActionListener(this);
		
		menuSettings.add(itemGridSettings);
		itemGridSettings.setMnemonic(KeyEvent.VK_G);
	    itemGridSettings.addActionListener(this);
		
		menuSettings.add(itemScaSettings);
		itemScaSettings.setMnemonic(KeyEvent.VK_C);
	    itemScaSettings.addActionListener(this);
		
	return menuSettings;
	
	}	
	
// ****************************************************************************
	
	/** Makes the Interactive Processor menu with its components. 
	 * @return menuProcInteractive Menu Interactive Processor
	 */
	private JMenu getMenuProcInteractive() 
	{  
		
		menuProcInteractive.setMnemonic(KeyEvent.VK_E);
	    
		menuProcInteractive.add(menuEquations);
	    
	    menuProcInteractive.add(menuDisplacements);
	    
	    menuProcInteractive.add(menuStrainXDisplacements);
	    
	    menuProcInteractive.add(menuStressXStrain);
	    
	    menuProcInteractive.add(menuElementEquilibrium);
	    
	    menuProcInteractive.add(menuModelEquilibrium);
	    
	    menuProcInteractive.add(menuModelSolution);
	    
	    menuProcInteractive.add(menuElementSolution);

	return menuProcInteractive;
	
	}	
	

// ****************************************************************************
//								ToolBars 
// ****************************************************************************	

	
	/** Sets the StateButtons of this Interface. */
	public void stateButtons() 
	{
		InsaneInterface frame = (InsaneInterface)this.getOwner();
  		frame.getStatusBar().enableStateButtons();
	}

// ****************************************************************************

	/** Sets the Button's Dimension. 
	 * @param btn A Command Button 
	 */
	private void setDimensionButtons(CmdButton btn) 
	{
		Dimension dim = new Dimension(40,30);
		btn.setSize(dim);
		btn.setPreferredSize(dim);
		btn.setMinimumSize(dim);
		btn.setMaximumSize(dim);
	}

//	 ****************************************************************************
	/** Inserts the Northern ToolBars.
	 * @return tbs Northern ToolBars
	 */
	public ArrayList<JToolBar> getNorthToolBarList() 
	{
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();
		tbs.add(getToolBarFile());
		tbs.add(getToolBarEdit());
		tbs.add(getToolBarZoom());
		tbs.add(getToolBarInteractiveProc());

		return tbs;
	}

// ****************************************************************************

	/** Inserts the Eastern ToolBars.
	 * @return tbs Eastern ToolBars
	 */
	public ArrayList<JToolBar> getEastToolBarList() 
	{
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();

		return tbs;
		
	}

// ****************************************************************************
	
	/** Inserts the Western ToolBars.
	 * @return tbs Western ToolBars
	 */
	public ArrayList<JToolBar> getWestToolBarList() 
	{
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();

		return tbs;
		
	}
	
// ****************************************************************************
	
  	/** Makes the ToolBar File with its components.
  	 * @return fileToolBar File ToolBar 
  	 */
  	private JToolBar getToolBarFile()
  	{   
  		fileToolBar.removeAll();
  		fileToolBar.setFloatable(true);

  		fileToolBar.add(btnOpen);
  			btnOpen.removeListeners();
	  		btnOpen.setToolTipText("Open Model");
	  		btnOpen.addActionListener(this);

  		fileToolBar.add(btnSave);
  			btnSave.removeListeners();
	  		btnSave.setToolTipText("Save Model");
	  		btnSave.addActionListener(this);

  		fileToolBar.add(btnSaveAs);
  			btnSaveAs.removeListeners();
	  		btnSaveAs.setToolTipText("Save Model As");
	  		btnSaveAs.addActionListener(this);

	  	fileToolBar.add(btnPrint);
  			btnPrint.removeListeners();
  			btnPrint.setToolTipText("Print");
  			btnPrint.addActionListener(this); 
  			
  		return fileToolBar;
  	}
	
// ****************************************************************************		
	
  	/** Makes the ToolBar Edit with its components. 
  	 * @return editToolBar Edit ToolBar
  	 */
  	private JToolBar getToolBarEdit()
  	{   
  		editToolBar.removeAll();
  		editToolBar.setFloatable(true);
  		
  		editToolBar.add(btnUndo);
	  		btnUndo.removeListeners();
	  		btnUndo.setToolTipText("Undo");
	  		btnUndo.addActionListener(this);
  
  		editToolBar.add(btnRedo);
	  		btnRedo.removeListeners();
	  		btnRedo.setToolTipText("Redo");
	  		btnRedo.addActionListener(this);
  
	  	editToolBar.add(btnCut);
		  	btnCut.removeListeners();
		  	btnCut.setToolTipText("Cut");
		  	btnCut.addActionListener(this);
  
	  	editToolBar.add(btnCopy);
		  	btnCopy.removeListeners();
		  	btnCopy.setToolTipText("Copy");
		  	btnCopy.addActionListener(this);
  
		editToolBar.add(btnPaste);
			btnPaste.removeListeners();
			btnPaste.setToolTipText("Paste");
			btnPaste.addActionListener(this);
  
		editToolBar.add(btnDelete);
			btnDelete.removeListeners();
			btnDelete.setToolTipText("Delete");
			btnDelete.addActionListener(this);
	
  		return editToolBar;
  		
  	} 	
  	
// ****************************************************************************		
	
  	/** Makes the ToolBar Zoom with its components. 
  	 * @return zoomToolBar Zoom ToolBar 
  	 */
  	private JToolBar getToolBarZoom()
  	{   
  		zoomToolBar.removeAll();
  		zoomToolBar.setFloatable(true);
  		
  		zoomToolBar.add(btnZoom);
  			btnZoom.removeListeners();
  			btnZoom.setToolTipText("Zoom Window");
  			btnZoom.addActionListener(this);
  
  		zoomToolBar.add(btnZoomIn);
	  		btnZoomIn.removeListeners();
	  		btnZoomIn.setToolTipText("Zoom In");
	  		btnZoomIn.addActionListener(this);
  
  		zoomToolBar.add(btnZoomOut);
	  		btnZoomOut.removeListeners();
	  		btnZoomOut.setToolTipText("Zoom Out");
	  		btnZoomOut.addActionListener(this);
  
		zoomToolBar.add(btnZoomAll);
			btnZoomAll.removeListeners();
			btnZoomAll.setToolTipText("Zoom All");
			btnZoomAll.addActionListener(this);
  
		zoomToolBar.add(btnFit);
			btnFit.removeListeners();
			btnFit.setToolTipText("Zoom Extents");
			btnFit.addActionListener(this);
  
		zoomToolBar.add(btnZoomPrevious);
			btnZoomPrevious.removeListeners();
			btnZoomPrevious.setToolTipText("Zoom Last");
			btnZoomPrevious.addActionListener(this);
	
		zoomToolBar.add(btnRedraw);
			btnRedraw.removeListeners();
			btnRedraw.setToolTipText("Redraw All");
			btnRedraw.addActionListener(this);
			
  		return zoomToolBar;
  		
  	}
// ****************************************************************************		
	
  	/** Makes the ToolBar Interactive Processor with its components. 
  	 * @return interactiveProcToolBar Interactive Processor ToolBar 
  	 */
  	private JToolBar getToolBarInteractiveProc()
  	{   
  		interactiveProcToolBar.removeAll();
  		interactiveProcToolBar.setFloatable(true);
  		
  		interactiveProcToolBar.add(btnEquations);
  			btnEquations.removeListeners();
	  		btnEquations.setToolTipText("Equations");
	  		btnEquations.addActionListener(this);
  
  		interactiveProcToolBar.add(btnDisplacements);
  			btnDisplacements.removeListeners();
  			btnDisplacements.setToolTipText("Displacements");
  			btnDisplacements.addActionListener(this);
  
	  	interactiveProcToolBar.add(btnStrainXDisplacements);
	  		btnStrainXDisplacements.removeListeners();
	  		btnStrainXDisplacements.setToolTipText("Strain X Displacements");
	  		btnStrainXDisplacements.addActionListener(this);
  
	  	interactiveProcToolBar.add(btnStressXStrain);
	  		btnStressXStrain.removeListeners();
	  		btnStressXStrain.setToolTipText("Stress X Strain");
	  		btnStressXStrain.addActionListener(this);
  
		interactiveProcToolBar.add(btnElementEquilibrium);
			btnElementEquilibrium.removeListeners();
			btnElementEquilibrium.setToolTipText("Element Equilibriums");
			btnElementEquilibrium.addActionListener(this);
  
		interactiveProcToolBar.add(btnModelEquilibrium);
			btnModelEquilibrium.removeListeners();
			btnModelEquilibrium.setToolTipText("Model Equilibrium");
			btnModelEquilibrium.addActionListener(this);
	
		interactiveProcToolBar.add(btnModelSolution);
			btnModelSolution.removeListeners();
			btnModelSolution.setToolTipText("Model Solution");
			btnModelSolution.addActionListener(this);
			
		interactiveProcToolBar.add(btnElementSolution);
			btnElementSolution.removeListeners();
			btnElementSolution.setToolTipText("Element Solution");
			btnElementSolution.addActionListener(this);
			
  		return interactiveProcToolBar;
  		
  	}
  	
// ****************************************************************************		
	
	
// ****************************************************************************	
}//end of this class
