/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.dees.ufmg.br/insane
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
package br.ufmg.dees.insane.commons.view;

import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyVetoException;
import java.util.ArrayList;
import java.util.Locale;

import javax.swing.JDesktopPane;
import javax.swing.JFrame;
import javax.swing.JInternalFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JPanel;
import javax.swing.JToolBar;
import javax.swing.UIManager;
import javax.swing.event.InternalFrameEvent;
import javax.swing.event.InternalFrameListener;
import javax.swing.plaf.FontUIResource;

import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.InsaneProperties;
import br.ufmg.dees.insane.commons.command.CascadeViewCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.CommandHolder;
import br.ufmg.dees.insane.commons.command.TileViewCommand;

/**
 * A class representing the main window on the screen and the manager of the program.<br>
 * All users' processes come through this class.<br>
 * It's used to manage the whole program in order to have an efficient kind of consistence.
 *
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @version April 2007
 * @since November 2003
 */
public abstract class Interface extends JFrame implements ActionListener, InternalFrameListener {

	protected static final long serialVersionUID = 1L;

	protected InsaneProperties properties = new InsaneProperties();

	protected JDesktopPane desktop = new JDesktopPane();
	protected JMenuBar menuBar = new JMenuBar();
	protected JPanel toolPanelN = new JPanel();
	protected JPanel toolPanelE = new JPanel();
	protected JPanel toolPanelW = new JPanel();

	private ArrayList<IView> views = new ArrayList<IView>();
	protected int internalFramesCount = 0;
	private InternalInterface activeFrame;
	private ArrayList<InterfaceComponent> interfaceComponents = new ArrayList<InterfaceComponent>();

	//  For internationalization
	protected Locale currentLocale;

	/**
	 * The constructor method.
	 */
	public Interface(){
		currentLocale = getLocale();
		desktop.setDragMode(JDesktopPane.OUTLINE_DRAG_MODE);
	}

	/**
	 * The constructor method.
	 */
	public Interface(Locale locale){
		currentLocale = locale;
		desktop.setDragMode(JDesktopPane.OUTLINE_DRAG_MODE);
	}

	protected void setFonts() {
		try {
			UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
			Font fontCurrent = UIManager.getFont("Courier");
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

	/** Returns the properties.
	 *@return The properties.
	 */
	public InsaneProperties getProperties(){
		return properties;
	}

	/** Returns the ToolPanel North.
	 *@return toolPanelN.
	 */
	public JPanel getToolPaneN()
	{
		return this.toolPanelN;
	}


	/** Returns the ToolPanel West.
	 *@return toolPanelW.
	 */
	public JPanel getToolPaneW()
	{
		return this.toolPanelW;
	}


	/** Returns the ToolPanel East.
	 *@return toolPanelE.
	 */
	public JPanel getToolPaneE()
	{
		return this.toolPanelE;
	}    


	/** 
	 * Sets the initial Interface. 
	 */
	public abstract void setInitialInterface();

	/** 
	 * Adds a Command to the undoList.
	 */
	public abstract void addToUndo(Command cmd);

	/** 
	 * Adds a Command to the redoList.
	 */
	public abstract void addToRedo(Command cmd);

	/** 
	 * Disables the redo command.
	 */
	public abstract void nothingToRedo();

	/** 
	 * Disables the undo command.
	 */
	public abstract void nothingToUndo();

	/** 
	 * Updates all labels to current locale ones.
	 */
	public abstract void setAllLabels();

	/**
	 * Appends a message to the output panel.
	 * @param str The message to be appended.
	 */
	public abstract void addOutputText(String str);

	/** 
	 * Method which executes the desired action to each command.
	 */
	public void actionPerformed(ActionEvent evt) {
		CommandHolder obj = (CommandHolder)evt.getSource();
		obj.getCommand().execute();
	}

	/**
	 * Sets this interface's Locale
	 * @param loc The Locale to be set
	 */
	public void setLocale(Locale loc){
		currentLocale = loc;
	}

	/**
	 * Gets this interface's Locale
	 * @return The current Locale
	 */
	public Locale getLocale(){
		return currentLocale;
	}

	/**
	 * Returns the JDesktopPane of this Interface.
	 * @return The JDesktopPane of this Interface.
	 */
	public JDesktopPane getDesktop(){
		return desktop;	
	}

	/**
	 * Returns the views array.
	 * @return Returns the views.
	 */
	public ArrayList<IView> getViews() {
		return views;
	}

	/**
	 * Sets the views array.
	 * @param views The views to set.
	 */
	public void setViews(ArrayList<IView> views) {
		this.views = views;
	}

	/**
	 * Adds an IView to the views array.
	 * @param views The views to set.
	 */
	public void addView(IView view) {
		this.views.add(view);
	}

	/**
	 * Returns the views array.
	 * @return Returns the views.
	 */
	public ArrayList<InterfaceComponent> getInterfaceComponents() {
		return interfaceComponents;
	}

	/**
	 * Sets the views array.
	 * @param views The views to set.
	 */
	public void setInterfaceComponents(ArrayList<InterfaceComponent> interfaceComponents) {
		this.interfaceComponents = interfaceComponents;
	}

	/**
	 * Adds an IView to the views array.
	 * @param views The views to set.
	 */
	public void addInterfaceComponent(InterfaceComponent interfaceComponent) {
		this.interfaceComponents.add(interfaceComponent);
	}

	/** Adds an JInternalFrame to the desktop.
	 * @param intFrame the JInternalFrame to be added.
	 */
	public void addInternalFrame(JInternalFrame intFrame) {
		this.repaint();
		intFrame.setVisible(true);
		intFrame.setIconifiable(true);
		intFrame.setResizable(true);
		intFrame.setMaximizable(true);
		intFrame.setClosable(true);
		intFrame.pack();
		intFrame.setSize(this.getWidth() - (this.toolPanelW.getWidth() + this.toolPanelE.getWidth() + 5),
				         this.getHeight() - (this.menuBar.getHeight() + (this.toolPanelN.getHeight()) + 95));
		//intFrame.setLocation(0,0);
		intFrame.addInternalFrameListener(this);
		
		desktop.add(intFrame);
		if(intFrame instanceof InternalInterface)
		{
			((InternalInterface)intFrame).setOwner(this);
			this.addInterfaceComponent((InternalInterface)intFrame);
			((InternalInterface)intFrame).setAllLabels(currentLocale);
		}
		desktop.setVisible(true);
		desktop.repaint();
		desktop.updateUI();

		try{
			intFrame.setSelected(true);
		}catch (PropertyVetoException e){
			e.printStackTrace();
		}
		
		intFrame.toFront();
		
		if(desktop.getAllFrames().length<=6)
		{
			TileViewCommand cmd = new TileViewCommand(this.getDesktop().getSelectedFrame());
			cmd.execute();
		}else{
			CascadeViewCommand cmd = new CascadeViewCommand(this.getDesktop().getSelectedFrame());
			cmd.execute();
		}
		
	}	
	
//	/** 
//	 * Adds an JInternalFrame to the desktop.
//	 * @param f the JInternalFrame to be added
//	 **/
//	public void addInternalFrame(JInternalFrame f) {
//		this.repaint();
//		f.pack();
//		f.setVisible(true);
//		f.setIconifiable(true);
//		f.setPreferredSize(new Dimension(desktop.getWidth(),desktop.getHeight()));
//		f.setSize(desktop.getWidth()/2, desktop.getHeight()/2);
//		f.setLocation(0,0);
//		f.addInternalFrameListener(this);
//
//		if(internalFramesCount==0){
//			f.setLocation(0,0);
//			internalFramesCount++;
//		}else if(internalFramesCount==1){
//			f.setLocation(desktop.getWidth()/2,0);
//			internalFramesCount++;
//		}else if(internalFramesCount==2){
//			f.setLocation(0, desktop.getHeight()/2);
//			internalFramesCount++;
//		}else if(internalFramesCount==3){
//			f.setLocation(desktop.getWidth()/2, desktop.getHeight()/2);
//			internalFramesCount = 0;
//		}
//
//		f.setResizable(true);
//		f.setMaximizable(true);
//		f.setClosable(true);
//
//		desktop.add(f);
//		if(f instanceof InternalInterface)
//		{
//			((InternalInterface)f).setOwner(this);
//			this.addInterfaceComponent((InternalInterface)f);
//			((InternalInterface)f).setAllLabels(currentLocale);
//		}
//
//		f.setPreferredSize(new Dimension(desktop.getWidth(),desktop.getHeight()));
//		f.setSize(desktop.getWidth()/2, desktop.getHeight()/2);
//
//		desktop.setVisible(true);
//		desktop.repaint();
//		desktop.updateUI();
//
//		try {
//			f.setSelected(true);
//		} catch (PropertyVetoException e) {}
//
//	}

	/**
	 * Returns the tool panel related to the specified position.
	 * @param position The position desired. Options: Inteface.NORTH, Inteface.EAST and Inteface.WEST 
	 * @return The tool panel related to the specified position.
	 */
	protected JPanel getToolPane(int position){
		if (position == InsaneConstants.TOOLBAR_NORTH) {
			return this.toolPanelN;
		}else if (position == InsaneConstants.TOOLBAR_EAST) {
			return this.toolPanelE;
		}else if (position == InsaneConstants.TOOLBAR_WEST) {
			return this.toolPanelW;
		}
		return null;
	}

	/**
	 * Return the active InternalFrame
	 * @return The active InternalFrame
	 */
	public InternalInterface getActiveInternalFrame() {
		return this.activeFrame;
	}

	/**
	 * Sets the active InternalFrame
	 * @param activeFrame The new activeInternalFrame
	 */
	public void setActiveInternalFrame(InternalInterface activeFrame) {
		this.activeFrame = activeFrame;
	}

	/**
	 * Adds the menus in the specified ArrayList to the menu bar.<br>
	 * They will be placed with the menus defined by the interface.
	 * @param menus the menus to be added 
	 */
	public abstract void addMenu(ArrayList<JMenu> menus);

	/**
	 * Adds the specified menu to the menu bar.<br>
	 * It will be placed after the already existing menus.
	 * @param menu the menu to be added 
	 */
	public abstract void addMenu(JMenu menu);

	/**
	 * Adds the toolbars in the specified ArrayList to the north toolbar bar.<br>
	 * They will be placed with the toolbars defined by the interface.
	 * @param toolbars the toolbars to be added 
	 */
	public abstract void addToolbar(ArrayList<JToolBar> toolbars);

	/**
	 * Adds the specified toolbar to the north toolbar bar.<br>
	 * It will be placed after already existing toolbars.
	 * @param toolbar the toolbar to be added 
	 */
	public abstract void addToolbar(JToolBar toolbar);

	/**
	 * Adds the toolbars in the specified ArrayList to the specified toolbar bar panel.<br>
	 * They will be placed with the toolbars defined by the interface.
	 * @param toolbars the toolbars to be added 
	 * @param position a flag indicating to which toolbar panel they must be added
	 */
	public abstract void addToolbar(ArrayList<JToolBar> toolbars, int position);

	/**
	 * Adds the specified toolbar to the specified toolbar bar panel.<br>
	 * It will be placed after the already existing toolbars.
	 * @param toolbar the toolbar to be added 
	 * @param position a flag indicating to which toolbar panel they must be added
	 */
	public abstract void addToolbar(JToolBar toolbars, int position);

	/* (non-Javadoc)
	 * @see javax.swing.event.InternalFrameListener#internalFrameActivated(javax.swing.event.InternalFrameEvent)
	 */
	public void internalFrameActivated(InternalFrameEvent e) {
		InternalInterface f = (InternalInterface)e.getInternalFrame();
		f.getOwner().setActiveInternalFrame(f);
		f.updateOwner();
	}

	/* (non-Javadoc)
	 * @see javax.swing.event.InternalFrameListener#internalFrameClosed(javax.swing.event.InternalFrameEvent)
	 */
	public void internalFrameClosed(InternalFrameEvent e) {
	}

	/* (non-Javadoc)
	 * @see javax.swing.event.InternalFrameListener#internalFrameClosing(javax.swing.event.InternalFrameEvent)
	 */
	public void internalFrameClosing(InternalFrameEvent e) {
	}

	/* (non-Javadoc)
	 * @see javax.swing.event.InternalFrameListener#internalFrameDeactivated(javax.swing.event.InternalFrameEvent)
	 */
	public void internalFrameDeactivated(InternalFrameEvent e) {
	}

	/* (non-Javadoc)
	 * @see javax.swing.event.InternalFrameListener#internalFrameDeiconified(javax.swing.event.InternalFrameEvent)
	 */
	public void internalFrameDeiconified(InternalFrameEvent e) {
	}

	/* (non-Javadoc)
	 * @see javax.swing.event.InternalFrameListener#internalFrameIconified(javax.swing.event.InternalFrameEvent)
	 */
	public void internalFrameIconified(InternalFrameEvent e) {
	}

	/* (non-Javadoc)
	 * @see javax.swing.event.InternalFrameListener#internalFrameOpened(javax.swing.event.InternalFrameEvent)
	 */
	public void internalFrameOpened(InternalFrameEvent e) {
	}
}
