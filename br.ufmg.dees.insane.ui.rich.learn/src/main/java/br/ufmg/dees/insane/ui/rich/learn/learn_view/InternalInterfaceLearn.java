package br.ufmg.dees.insane.ui.rich.learn.learn_view;


import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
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

// ****************************************************************************
/**
 * This class makes an Intenalframe for a Desktop
 * @author Fernández, Luiz
 * @since june 2007
 */
public class InternalInterfaceLearn extends InsaneInternalInterface {

	private static final long serialVersionUID = 1L;

	private LearnView view = new LearnView(this);
	private InsaneProperties properties = new InsaneProperties();
	private JPanel drawArea = new JPanel();

		
// ****************************************************************************
//  								Menu Itens   
// ****************************************************************************	
	
	
	private static JMenu menuEdit = new JMenu();
		private static CmdMenu itemUndo = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Undo16.gif")));
		private static CmdMenu itemRedo = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redo16.gif")));
		private static CmdMenu itemCut = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Cut16.gif")));
		private static CmdMenu itemCopy = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Copy16.gif")));
		private static CmdMenu itemPaste = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Paste16.gif")));
	    private static CmdMenu itemSelectAll = new CmdMenu();
	    private static CmdMenu itemDelete = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Delete16.gif")));

	    
	private static JMenu menuView = new JMenu();
	    private static CmdMenu itemWindow = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Zoom16.gif")));
	    private static CmdMenu itemZoomIn = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomIn16.gif")));
	    private static CmdMenu itemZoomOut = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomOut16.gif")));
	    private static CmdMenu itemExtents = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomExtents16.gif")));
	    private static CmdMenu itemAll = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomAll16.gif")));
	    private static CmdMenu itemLastZoom = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomPrevious16.gif")));
	    private static CmdMenu itemRedraw = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redraw16.gif")));
	
		
	private static JMenu menuSettings = new JMenu();
	    private static CmdMenu itemSettings = new CmdMenu(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Settings16.gif")));
	    private static CmdMenu itemGenSettings = new CmdMenu();
	    private static CmdMenu itemLimSettings = new CmdMenu();
	    private static CmdMenu itemGridSettings = new CmdMenu();
	    private static CmdMenu itemScaSettings = new CmdMenu();
		
		
	private static JMenu menuInteractiveProc = new JMenu();
	
	
	private static JMenu menuEquations = new JMenu();
		private static CmdMenu itemAutoEquations = new CmdMenu();
		private static CmdMenu itemShowSelEquations = new CmdMenu();
		private static CmdMenu itemNBNEquations = new CmdMenu();
		private static CmdMenu itemEquationsHelp = new CmdMenu();
	
	
	private static JMenu menuDisplacements = new JMenu();
		private static CmdMenu itemMatricialShape = new CmdMenu();
		private static CmdMenu itemGetU = new CmdMenu();
		private static CmdMenu itemDisplacementsHelp = new CmdMenu();
	
	
	private static JMenu menuStrainXDisplacements = new JMenu();
		private static CmdMenu itemBMatrix = new CmdMenu();
		private static CmdMenu itemGetStrain = new CmdMenu();
		private static CmdMenu itemStrainXDisplacementsHelp = new CmdMenu();
	
	
	private static JMenu menuStressXStrain = new JMenu();
		private static CmdMenu itemDMatrix = new CmdMenu();
		private static CmdMenu itemGetStress = new CmdMenu();
		private static CmdMenu itemStressXStrainHelp = new CmdMenu();
	
	
	private static JMenu menuElementEquilibrium = new JMenu();
		private static CmdMenu itemElementEquilibrium = new CmdMenu();
		private static CmdMenu itemCompleteStiffness = new CmdMenu();
		private static CmdMenu itemReducedStiffness = new CmdMenu();
		private static CmdMenu itemCompleteForces = new CmdMenu();
		private static CmdMenu itemReducedForces = new CmdMenu();
		private static CmdMenu itemElementEquilibriumHelp = new CmdMenu();

		
	private static JMenu menuModelEquilibrium = new JMenu();
		private static CmdMenu itemModelStiffness = new CmdMenu();
		private static CmdMenu itemModelReducedStiffness = new CmdMenu();
		private static CmdMenu itemModelForces = new CmdMenu();
		private static CmdMenu itemModelReducedForces = new CmdMenu();
		private static CmdMenu itemModelNodalForces = new CmdMenu();
		private static CmdMenu itemModelReducedNodalForces = new CmdMenu();
		private static CmdMenu itemModelEquilibrium = new CmdMenu();
		private static CmdMenu itemModelEquilibriumHelp = new CmdMenu();
	
	
	private static JMenu menuModelSolution = new JMenu();
		private static CmdMenu itemGetSolution = new CmdMenu();
		private static CmdMenu itemModelSolutionHelp = new CmdMenu();
	
	
	private static JMenu menuElementSolution = new JMenu();
		private static CmdMenu itemElementStress = new CmdMenu();
		private static CmdMenu itemElementStrain = new CmdMenu();
		private static CmdMenu itemElementDisplacements = new CmdMenu();
		private static CmdMenu itemElementSolutionHelp = new CmdMenu();
	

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

		public void setAllLabels(Locale currentLocale) 
		{
			ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichLearn", currentLocale);
			
			menuEdit.setText(bundle.getString("uiMenuEdit"));
			itemUndo.setText(bundle.getString("uiItemUndo"));
			itemRedo.setText(bundle.getString("uiItemRedo"));
			itemCut.setText(bundle.getString("uiItemCut"));
			itemCopy.setText(bundle.getString("uiItemCopy"));
			itemPaste.setText(bundle.getString("uiItemPaste"));
			itemSelectAll.setText(bundle.getString("uiItemSelectAll"));
			itemDelete.setText(bundle.getString("uiItemDelete"));
			
		    menuView.setText(bundle.getString("uiMenuView"));
		    itemWindow.setText(bundle.getString("uiItemWindow"));
		    itemZoomIn.setText(bundle.getString("uiItemZoomIn"));
		    itemZoomOut.setText(bundle.getString("uiItemZoomOut"));
		    itemExtents.setText(bundle.getString("uiItemExtents"));
		    itemAll.setText(bundle.getString("uiItemAll"));
		    itemLastZoom.setText(bundle.getString("uiItemLastZoom"));
		    itemRedraw.setText(bundle.getString("uiItemRedraw"));
		    
		    menuSettings.setText(bundle.getString("uiMenuSettings"));
		    itemSettings.setText(bundle.getString("uiItemSettings"));
		    itemGenSettings.setText(bundle.getString("uiItemGenSettings"));
		    itemLimSettings.setText(bundle.getString("uiItemLimSettings"));
		    itemGridSettings.setText(bundle.getString("uiItemGridSettings"));
		    itemScaSettings.setText(bundle.getString("uiItemScaSettings"));
			
		    menuInteractiveProc.setText(bundle.getString("uiMenuInteractiveProc"));
		    
		    menuEquations.setText(bundle.getString("uiMenuEquations"));
		    itemAutoEquations.setText(bundle.getString("uiItemAutoEquations"));
		    itemShowSelEquations.setText(bundle.getString("uiItemShowSelEquations"));
		    itemNBNEquations.setText(bundle.getString("uiItemNBNEquations"));
		    itemEquationsHelp.setText(bundle.getString("uiItemEquationsHelp"));
		    
		    menuDisplacements.setText(bundle.getString("uiMenuDisplacements"));
		    itemMatricialShape.setText(bundle.getString("uiItemMatricialShape"));
		    itemGetU.setText(bundle.getString("uiItemGetU"));
		    itemDisplacementsHelp.setText(bundle.getString("uiItemDisplacementsHelp"));
		    
		    menuStrainXDisplacements.setText(bundle.getString("uiMenuStrainXDisplacements"));
		    itemBMatrix.setText(bundle.getString("uiItemBMatrix"));
		    itemGetStrain.setText(bundle.getString("uiItemGetStrain"));
		    itemStrainXDisplacementsHelp.setText(bundle.getString("uiItemStrainXDisplacementsHelp"));
		    
		    menuStressXStrain.setText(bundle.getString("uiMenuStressXStrain"));
		    itemDMatrix.setText(bundle.getString("uiItemDMatrix"));
		    itemGetStress.setText(bundle.getString("uiItemGetStress"));
		    itemStressXStrainHelp.setText(bundle.getString("uiItemStressXStrainHelp"));
		    
		    menuElementEquilibrium.setText(bundle.getString("uiMenuElementEquilibrium"));
		    itemElementEquilibrium.setText(bundle.getString("uiItemElementEquilibrium"));
		    itemCompleteStiffness.setText(bundle.getString("uiItemCompleteStiffness"));
		    itemReducedStiffness.setText(bundle.getString("uiItemReducedStiffness"));
		    itemCompleteForces.setText(bundle.getString("uiItemCompleteForces"));
		    itemReducedForces.setText(bundle.getString("uiItemReducedForces"));
		    itemElementEquilibriumHelp.setText(bundle.getString("uiItemElementEquilibriumHelp"));
		    
		    menuModelEquilibrium.setText(bundle.getString("uiMenuModelEquilibrium"));
		    itemModelEquilibrium.setText(bundle.getString("uiItemModelEquilibrium"));
		    itemModelStiffness.setText(bundle.getString("uiItemModelStiffness"));
		    itemModelReducedStiffness.setText(bundle.getString("uiItemModelReducedStiffness"));
		    itemModelForces.setText(bundle.getString("uiItemModelForces"));
		    itemModelReducedForces.setText(bundle.getString("uiItemModelReducedForces"));
		    itemModelNodalForces.setText(bundle.getString("uiItemModelNodalForces"));
		    itemModelReducedNodalForces.setText(bundle.getString("uiItemModelReducedNodalForces"));
		    itemModelEquilibriumHelp.setText(bundle.getString("uiItemModelEquilibriumHelp"));
		    
		    menuModelSolution.setText(bundle.getString("uiMenuModelSolution"));
		    itemGetSolution.setText(bundle.getString("uiItemGetSolution"));
		    itemModelSolutionHelp.setText(bundle.getString("uiItemModelSolutionHelp"));
		    
		    menuElementSolution.setText(bundle.getString("uiMenuElementSolution"));
		    itemElementStress.setText(bundle.getString("uiItemElementStress"));
		    itemElementStrain.setText(bundle.getString("uiItemElementStrain"));
		    itemElementDisplacements.setText(bundle.getString("uiItemElementDisplacements"));
		    itemElementSolutionHelp.setText(bundle.getString("uiItemElementSolutionHelp"));
		    
		    
		    fileToolBar.setName(bundle.getString("uiFileToolBar"));
		    btnOpen.setToolTipText(bundle.getString("uiBtnOpen"));
		    btnSave.setToolTipText(bundle.getString("uiBtnSave"));
		    btnSaveAs.setToolTipText(bundle.getString("uiBtnSaveAs"));
		    btnPrint.setToolTipText(bundle.getString("uiBtnPrint"));
		    		    
		    editToolBar.setName(bundle.getString("uiEditToolBar"));
		    btnUndo.setToolTipText(bundle.getString("uiBtnUndo"));
		    btnRedo.setToolTipText(bundle.getString("uiBtnRedo"));
		    btnCut.setToolTipText(bundle.getString("uiBtnCut"));
		    btnCopy.setToolTipText(bundle.getString("uiBtnCopy"));
		    btnPaste.setToolTipText(bundle.getString("uiBtnPaste"));
		    btnDelete.setToolTipText(bundle.getString("uiBtnDelete"));
		    
		    zoomToolBar.setName(bundle.getString("uiZoomToolBar"));
		    btnZoom.setToolTipText(bundle.getString("uiBtnZoom"));
		    btnZoomIn.setToolTipText(bundle.getString("uiBtnZoomIn"));
		    btnZoomOut.setToolTipText(bundle.getString("uiBtnZoomOut"));
		    btnZoomAll.setToolTipText(bundle.getString("uiBtnZoomAll"));
		    btnFit.setToolTipText(bundle.getString("uiBtnFit"));
		    btnZoomPrevious.setToolTipText(bundle.getString("uiBtnZoomPrevious"));
		    btnRedraw.setToolTipText(bundle.getString("uiBtnRedraw"));
		    
		    interactiveProcToolBar.setName(bundle.getString("uiInteractiveProcToolBar"));
		    btnEquations.setToolTipText(bundle.getString("uiBtnEquations"));
		    btnDisplacements.setToolTipText(bundle.getString("uiBtnDisplacements"));
		    btnStrainXDisplacements.setToolTipText(bundle.getString("uiBtnStrainXDisplacements"));
		    btnStressXStrain.setToolTipText(bundle.getString("uiBtnStressXStrain"));
		    btnElementEquilibrium.setToolTipText(bundle.getString("uiBtnElementEquilibrium"));
		    btnModelEquilibrium.setToolTipText(bundle.getString("uiBtnModelEquilibrium"));
		    btnModelSolution.setToolTipText(bundle.getString("uiBtnModelSolution"));
		    btnElementSolution.setToolTipText(bundle.getString("uiBtnElementSolution"));
		    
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
		menus.add(getMenuInteractiveProc());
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
		menuEdit.removeAll();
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
		menuView.removeAll();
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
		menuSettings.removeAll();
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
	private JMenu getMenuInteractiveProc() 
	{  
		menuInteractiveProc.removeAll();
		menuInteractiveProc.setMnemonic(KeyEvent.VK_E);
	    
		menuInteractiveProc.add(getMenuEquations());
	    
		menuInteractiveProc.add(getMenuDisplacements());
	    
		menuInteractiveProc.add(getMenuStrainXDisplacements());
	    
		menuInteractiveProc.add(getMenuStressXStrain());
	    
		menuInteractiveProc.add(getMenuElementEquilibrium());
	    
		menuInteractiveProc.add(getMenuModelEquilibrium());
	    
		menuInteractiveProc.add(getMenuModelSolutionm());
	    
		menuInteractiveProc.add(getMenuElementSolution());

	return menuInteractiveProc;
	
	}	
	
// ****************************************************************************

	/** Makes the Equations menu with its components. 
	 * @return menuEquations Menu Equations
	 */
	private JMenu getMenuEquations() 
	{  
		menuEquations.removeAll();
		
		menuEquations.add(itemAutoEquations);
			itemAutoEquations.addActionListener(this);
		
		menuEquations.add(itemShowSelEquations);
			itemShowSelEquations.addActionListener(this);
		
		menuEquations.add(itemNBNEquations);
			itemNBNEquations.addActionListener(this);
				
		menuEquations.addSeparator();
		
		menuEquations.add(itemEquationsHelp);
			itemEquationsHelp.addActionListener(this);
		
	return menuEquations;
	
	}
	
// ****************************************************************************

	/** Makes the Displacements menu with its components. 
	 * @return menuDisplacements Menu Displacements
	 */
	private JMenu getMenuDisplacements() 
	{  
		menuDisplacements.removeAll();
		
		menuDisplacements.add(itemMatricialShape);
			itemMatricialShape.addActionListener(this);
		
		menuDisplacements.add(itemGetU);
			itemGetU.addActionListener(this);
				
		menuDisplacements.addSeparator();
		
		menuDisplacements.add(itemDisplacementsHelp);
			itemDisplacementsHelp.addActionListener(this);
		
	return menuDisplacements;

	}
	
// ****************************************************************************

	/** Makes the Strain X Displacements menu with its components. 
	 * @return menuStrainXDisplacements Menu Strain X Displacements
	 */
	private JMenu getMenuStrainXDisplacements() 
	{  
		menuStrainXDisplacements.removeAll();
		
		menuStrainXDisplacements.add(itemBMatrix);
			itemBMatrix.addActionListener(this);
		
		menuStrainXDisplacements.add(itemGetStrain);
			itemGetStrain.addActionListener(this);
				
		menuStrainXDisplacements.addSeparator();
		
		menuStrainXDisplacements.add(itemStrainXDisplacementsHelp);
			itemStrainXDisplacementsHelp.addActionListener(this);
		
	return menuStrainXDisplacements;

	}
	
// ****************************************************************************

	/** Makes the Stress X Strain menu with its components. 
	 * @return menuStressXStrain Menu Stress X Strain
	 */
	private JMenu getMenuStressXStrain() 
	{  
		menuStressXStrain.removeAll();
		
		menuStressXStrain.add(itemDMatrix);
			itemDMatrix.addActionListener(this);
		
		menuStressXStrain.add(itemGetStress);
			itemGetStress.addActionListener(this);
				
			menuStressXStrain.addSeparator();
		
		menuStressXStrain.add(itemStressXStrainHelp);
			itemStressXStrainHelp.addActionListener(this);
		
	return menuStressXStrain;

	}
	
// ****************************************************************************

	/** Makes the Element Equilibrium menu with its components. 
	 * @return menuElementEquilibrium Menu Element Equilibrium
	 */
	private JMenu getMenuElementEquilibrium() 
	{  
		menuElementEquilibrium.removeAll();
		
		menuElementEquilibrium.add(itemElementEquilibrium);
			itemElementEquilibrium.addActionListener(this);
		
		menuElementEquilibrium.add(itemCompleteStiffness);
			itemCompleteStiffness.addActionListener(this);
		
		menuElementEquilibrium.add(itemReducedStiffness);
			itemReducedStiffness.addActionListener(this);
			
		menuElementEquilibrium.add(itemCompleteForces);
			itemCompleteForces.addActionListener(this);
		
		menuElementEquilibrium.add(itemReducedForces);
			itemReducedForces.addActionListener(this);
				
		menuElementEquilibrium.addSeparator();
		
		menuElementEquilibrium.add(itemElementEquilibriumHelp);
			itemElementEquilibriumHelp.addActionListener(this);
		
	return menuElementEquilibrium;
	
	}	
	
// ****************************************************************************

	/** Makes the Model Equilibrium menu with its components. 
	 * @return menuModelEquilibrium Menu Model Equilibrium
	 */
	private JMenu getMenuModelEquilibrium() 
	{  
		menuModelEquilibrium.removeAll();
		
		menuModelEquilibrium.add(itemModelEquilibrium);
			itemModelEquilibrium.addActionListener(this);
			
		menuModelEquilibrium.add(itemModelStiffness);
			itemModelStiffness.addActionListener(this);
		
		menuModelEquilibrium.add(itemModelReducedStiffness);
			itemModelReducedStiffness.addActionListener(this);
			
		menuModelEquilibrium.add(itemModelForces);
			itemModelForces.addActionListener(this);
			
		menuModelEquilibrium.add(itemModelReducedForces);
			itemModelReducedForces.addActionListener(this);
		
		menuModelEquilibrium.add(itemModelNodalForces);
			itemModelNodalForces.addActionListener(this);
			
		menuModelEquilibrium.add(itemModelReducedNodalForces);
			itemModelReducedNodalForces.addActionListener(this);
				
		menuModelEquilibrium.addSeparator();
		
		menuModelEquilibrium.add(itemModelEquilibriumHelp);
			itemModelEquilibriumHelp.addActionListener(this);
		
	return menuModelEquilibrium;

	}
	
// ****************************************************************************

	/** Makes the Model Solutionm menu with its components. 
	 * @return menuModelSolution Menu Model Solutionm
	 */
	private JMenu getMenuModelSolutionm() 
	{  
		menuModelSolution.removeAll();
		
		menuModelSolution.add(itemGetSolution);
			itemGetSolution.addActionListener(this);
				
		menuModelSolution.addSeparator();
		
		menuModelSolution.add(itemModelSolutionHelp);
			itemModelSolutionHelp.addActionListener(this);
		
	return menuModelSolution;
	
	}
	
// ****************************************************************************

	/** Makes the Element Solutionm menu with its components. 
	 * @return menuElementSolution Menu Element Solutionm
	 */
	private JMenu getMenuElementSolution() 
	{  
		menuElementSolution.removeAll();
		
		menuElementSolution.add(itemElementStress);
			itemElementStress.addActionListener(this);
			
		menuElementSolution.add(itemElementStrain);
			itemElementStrain.addActionListener(this);
			
		menuElementSolution.add(itemElementDisplacements);
			itemElementDisplacements.addActionListener(this);
				
		menuElementSolution.addSeparator();
		
		menuElementSolution.add(itemElementSolutionHelp);
			itemElementSolutionHelp.addActionListener(this);
		
	return menuElementSolution;
	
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
	  		btnOpen.addActionListener(this);

  		fileToolBar.add(btnSave);
  			btnSave.removeListeners();
	  		btnSave.addActionListener(this);

  		fileToolBar.add(btnSaveAs);
  			btnSaveAs.removeListeners();
	  		btnSaveAs.addActionListener(this);

	  	fileToolBar.add(btnPrint);
  			btnPrint.removeListeners();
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
	  		btnUndo.addActionListener(this);
  
  		editToolBar.add(btnRedo);
	  		btnRedo.removeListeners();
	  		btnRedo.addActionListener(this);
  
	  	editToolBar.add(btnCut);
		  	btnCut.removeListeners();
		  	btnCut.addActionListener(this);
  
	  	editToolBar.add(btnCopy);
		  	btnCopy.removeListeners();
		  	btnCopy.addActionListener(this);
  
		editToolBar.add(btnPaste);
			btnPaste.removeListeners();
			btnPaste.addActionListener(this);
  
		editToolBar.add(btnDelete);
			btnDelete.removeListeners();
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
  			btnZoom.addActionListener(this);
  
  		zoomToolBar.add(btnZoomIn);
	  		btnZoomIn.removeListeners();
	  		btnZoomIn.addActionListener(this);
  
  		zoomToolBar.add(btnZoomOut);
	  		btnZoomOut.removeListeners();
	  		btnZoomOut.addActionListener(this);
  
		zoomToolBar.add(btnZoomAll);
			btnZoomAll.removeListeners();
			btnZoomAll.addActionListener(this);
  
		zoomToolBar.add(btnFit);
			btnFit.removeListeners();
			btnFit.addActionListener(this);
  
		zoomToolBar.add(btnZoomPrevious);
			btnZoomPrevious.removeListeners();
			btnZoomPrevious.addActionListener(this);
	
		zoomToolBar.add(btnRedraw);
			btnRedraw.removeListeners();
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
}//end of this class
