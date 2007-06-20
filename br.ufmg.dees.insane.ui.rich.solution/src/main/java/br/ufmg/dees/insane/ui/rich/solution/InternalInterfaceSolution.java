package br.ufmg.dees.insane.ui.rich.solution;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

import javax.swing.JMenu;
import javax.swing.JToolBar;
import javax.swing.WindowConstants;
import javax.swing.event.InternalFrameEvent;
import javax.swing.event.InternalFrameListener;

import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.InsaneProperties;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.CommandHolder;
import br.ufmg.dees.insane.commons.view.CmdButton;
import br.ufmg.dees.insane.commons.view.CmdMenu;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.model.postp.StepPostp;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.command.OpenLearnCommand;
import br.ufmg.dees.insane.ui.rich.solution.view.SolutionView;
import br.ufmg.dees.insane.ui.rich.solution.view.command.LoadSolverCommand;
import br.ufmg.dees.insane.ui.rich.solution.view.command.LoadSolverRemoteCommand;

/**
 * @author Penna, Samuel
 * @since 29/05/2007
 *
 */
public class InternalInterfaceSolution extends InsaneInternalInterface{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;
	private IView view = new SolutionView(this);
	private InsaneProperties properties = new InsaneProperties();
	private NumberFormat numberFormat;

	//Commands
	private Command openCmd = new OpenLearnCommand((InsaneInternalInterface)this);
	private Command loadSolverCmd = new LoadSolverCommand(this);
	private Command loadSolverRemoteCmd = new LoadSolverRemoteCommand(this);
	
	//Menu Solution
	private static JMenu menuSolution = new JMenu("Solution");
	private static CmdMenu itemLearn = new CmdMenu("Open Learn");
	private static CmdMenu itemSolver = new CmdMenu("Load Solver");
	private static CmdMenu itemSolverRemote = new CmdMenu("Remote Solver");


	public InternalInterfaceSolution(){
		try{
			init();
		}catch(Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 *  It's called by the constructor. <br>
	 *  Sets Panels, components and provides a window listener.
	 */
	private void init() throws Exception {
		setUpFormat();
		this.setTitle("INSANE SOLUTION " + this.getProperties().getVersion());
		this.setFonts();
		this.setSize(new Dimension(800,640));
		this.setMaximizable(true);
		this.setClosable(true);
		this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		this.getContentPane().setLayout(new BorderLayout());
		this.setInitialInterface();
	}

	@Override
	public int getModule() {
		return InsaneConstants.MODULE_PROCESSOR;
	}

	/** Sets the Model.
	 *  @param mdl The Model to be set.
	 */
	public void setModel(StepPostp stepPostp) {

	}

	/** Returns the properties.
	 *@return The properties.
	 */
	public InsaneProperties getProperties() {
		return properties;
	}

	@Override
	public ArrayList<JMenu> getMenuList() {
		ArrayList<JMenu> menus = new ArrayList<JMenu>();

		//Setting menu Solution
		menuSolution.removeAll();
		menuSolution.setMnemonic(KeyEvent.VK_M);
		
		menuSolution.add(itemLearn);
		itemLearn.setCommand(openCmd);
		itemLearn.setMnemonic(KeyEvent.VK_O);
		itemLearn.removeListeners();
		itemLearn.addActionListener(this);
		
		menuSolution.addSeparator();
		
		menuSolution.add(itemSolver);
		itemSolver.setCommand(loadSolverCmd);
		itemSolver.setMnemonic(KeyEvent.VK_S);
		itemSolver.removeListeners();
		itemSolver.addActionListener(this);

		menuSolution.add(itemSolverRemote);
		itemSolverRemote.setCommand(loadSolverRemoteCmd);
		itemSolverRemote.setMnemonic(KeyEvent.VK_R);
		itemSolverRemote.removeListeners();
		itemSolverRemote.addActionListener(this);

		menus.add(menuSolution);
		return menus;
	}

	public ArrayList<JToolBar> getNorthToolBarList() {
		//Setting tools
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();



		return tbs;
	}

	@Override
	public ArrayList<JToolBar> getEastToolBarList() {
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();


		return tbs;
	}

	public ArrayList<JToolBar> getWestToolBarList() {
		ArrayList<JToolBar> tbs = new ArrayList<JToolBar>();


		return tbs;
	}

	@Override
	public void setInitialInterface() {

		
		
		
	}

	public void setAllLabels(Locale arg0) {
		
		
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
	 * @param x The first "X" coordinate.
	 * @param y The second "Y" coordinate.
	 */
	public void setCoord(String x, String y) {
    	InsaneInterface owner = ((InsaneInterface)this.getOwner());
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
	 * Sets the number formater
	 */
	private void setUpFormat() {
		numberFormat = (DecimalFormat)NumberFormat.getNumberInstance(Locale.UK);
		numberFormat.setMaximumFractionDigits(0);
	}

	/** Method which executes the desired action to each command.*/
	public void actionPerformed(ActionEvent evt) {
		((OpenLearnCommand)openCmd).setOwner((InsaneInterface)this.getOwner());
		
		CommandHolder obj = (CommandHolder)evt.getSource();
		obj.getCommand().execute();
	}

	/** Sets the StateButtons of this Interface. */
	public void setStateButtons() {

	}

	@SuppressWarnings("unused")
	private void setDimensionButtons(CmdButton btn){
		Dimension dim = new Dimension(40,30);
		btn.setSize(dim);
		btn.setPreferredSize(dim);
		btn.setMinimumSize(dim);
		btn.setMaximumSize(dim);
	}

	
	/**
	 * This class add a internal frame listner on this internal interface
	 * @author Penna, Samuel
	 *
	 */
	class IntFrameListner implements InternalFrameListener {

		public void internalFrameOpened(InternalFrameEvent e) {

		}

		public void internalFrameClosing(InternalFrameEvent e) {

		}

		public void internalFrameClosed(InternalFrameEvent e) {

		}

		public void internalFrameIconified(InternalFrameEvent e) {

		}

		public void internalFrameDeiconified(InternalFrameEvent e) {

		}

		public void internalFrameActivated(InternalFrameEvent e) {

		}

		public void internalFrameDeactivated(InternalFrameEvent e) {

		}

	}// end of this class


	public IView getView() {
		return view;
	}

	public void setView(IView view) {
		this.view = view;
	}

	@Override
	public void setStateUndoRedo() {
		// TODO Auto-generated method stub
		
	}

//	*************************************************************************
}//end of this class
