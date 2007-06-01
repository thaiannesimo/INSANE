package br.ufmg.dees.insane.ui.rich.learn.learn_view;


import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JMenu;
import javax.swing.JPanel;
import javax.swing.JToolBar;
import javax.swing.WindowConstants;

import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.InsaneProperties;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.CommandHolder;
import br.ufmg.dees.insane.commons.view.CmdButton;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.commons.view.ViewState;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.LearnController;

public class InternalInterfaceLearn extends InsaneInternalInterface{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	private LearnView view = new LearnView(this);
	private InsaneProperties properties = new InsaneProperties();
	private JPanel drawArea = new JPanel();



	/**
	 * The Constructor: construct this internal inteface
	 */
	public InternalInterfaceLearn(){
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

	@Override
	public int getModule() {
		return InsaneConstants.MODULE_POSTPROCESSOR;
	}

	/** Sets the Model.
	 *  @param mdl The Model to be set.
	 */
	public void setModel() {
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

	/** Returns the properties.
	 *@return The properties.
	 */
	public InsaneProperties getProperties() {
		return properties;
	}

	@Override
	public ArrayList<JMenu> getMenuList() {
		//Setting Menus
		ArrayList<JMenu> menus = new ArrayList<JMenu>();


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


	public void setAllLabels(Locale arg0) {
		// TODO Auto-generated method stub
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
		owner.setCoord(x, y, "");
	}

	/**
	 * Sets the Status Bar message.
	 * @param str The text to be shown
	 */
	public void setMessage(String str) {
		//	this.messageField.setText(str);
	}

	/** Method which executes the desired action to each command.*/
	public void actionPerformed(ActionEvent evt) {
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

	public LearnView getView() {
		return view;
	}



	public void setView(LearnView view) {
		this.view = view;
	}

//	*************************************************************************
}//end of this class
