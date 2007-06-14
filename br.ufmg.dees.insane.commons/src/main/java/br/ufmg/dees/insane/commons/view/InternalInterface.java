/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2006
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
import java.util.ArrayList;
import java.util.Observable;
import java.util.Observer;

import javax.swing.JInternalFrame;
import javax.swing.JMenu;
import javax.swing.JPanel;
import javax.swing.JToolBar;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.command.CommandHolder;

/**
 * A class representing an Internal Interface shown in an Interface 
 * 
 * @author Samuel Penna, Flavio Fonseca
 * @since September 2006 - Modified April 2007
 */
public abstract class InternalInterface extends JInternalFrame implements ActionListener, Observer, InterfaceComponent {
	
	protected Interface owner;
	protected IView view;
	protected JPanel drawArea = new JPanel();
	private boolean keyboard_state = false;
	
	/**
	 * The constructor method. <br>
	 * Calls the init() method throwing an exception.
	 */
	public InternalInterface() {
	}

	/**
	 * Sets the fonts used by this InternalInterface
	 */
	public void setFonts() {
		
		try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            
            Font fontCurrent = UIManager.getFont("Button.font");
            String name = fontCurrent.getName();
            
            //Creates similar font with the specified style and size
            FontUIResource fontResourceNew = new FontUIResource(name, Font.PLAIN, 12);
            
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

	/**
	 * Returns the current view.
	 * @return The current view.
	 */
	public IView getView() {
		return this.view;
	}
	
	/** 
	 * Sets the initial Interface.
	 */
	public abstract void setInitialInterface();
	
	/**
	 * Method which executes the desired action to each command.
	 * */
	public void actionPerformed(ActionEvent evt) {
		CommandHolder obj = (CommandHolder)evt.getSource();
		obj.getCommand().execute();
	}
	
	/**
	 * Updates this InternalInterface
	 */
	public void update(Observable arg0, Object arg1) {}
	
	/**
	 * Returns this InternalInterface's parent
	 * @return This InternalInterface's parent
	 */
	public Interface getOwner() {
		return owner;
	}
	
	/**
	 * Set this InternalInterface's owner
	 * @param parent This InternalInterface's owner
	 */
	public void setOwner(Interface owner) {
		this.owner = owner;
	}
	
	/**
	 * Set this InternalInterface's keyboard_state
	 * @param state This InternalInterface's keyboard_state
	 */
	public void setKeyboardState(boolean state) {
		this.keyboard_state = state;
	}
	
	/**
	 * Returns this InternalInterface's keyboard_state
	 * @return This InternalInterface's keyboard_state
	 */
	public boolean isKeyboardOn() {
		return this.keyboard_state;
	}
	
	/**
	 * Updates this InternalInterface's owner. <br>
	 * This method is called by the event handler when 
	 * a internalFrameActivated event happens.
	 */
	public void updateOwner() {
		owner.addMenu(this.getMenuList());
		owner.addToolbar(this.getNorthToolBarList(), InsaneConstants.TOOLBAR_NORTH);
		owner.addToolbar(this.getEastToolBarList(), InsaneConstants.TOOLBAR_EAST);
		owner.addToolbar(this.getWestToolBarList(), InsaneConstants.TOOLBAR_WEST);
		owner.repaint();
	}
	
	/**
	 * Returns the JMenus to be added to its owner
	 * @return The JMenus to be added to its owner
	 */
	public abstract ArrayList<JMenu> getMenuList();
	
	/**
	 * Return the JToolBars to be added to its owner in North ToolBar
	 * @return The JToolBars to be added to its owner in North ToolBar
	 */
	public abstract ArrayList<JToolBar> getNorthToolBarList();
	
	/**
	 * Return the JToolBars to be added to its owner in East ToolBar
	 * @return The JToolBars to be added to its owner in East ToolBar
	 */
	public abstract ArrayList<JToolBar> getEastToolBarList();
	
	/**
	 * Return the JToolBars to be added to its owner in West ToolBar
	 * @return The JToolBars to be added to its owner in West ToolBar
	 */
	public abstract ArrayList<JToolBar> getWestToolBarList();
	
	public abstract void setStateUndoRedo();

//************************************************************************************************************
}