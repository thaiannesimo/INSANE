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

import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.JDesktopPane;
import javax.swing.JFrame;
import javax.swing.JInternalFrame;
import javax.swing.JMenuBar;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

import br.ufmg.dees.insane.commons.InsaneProperties;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.CommandHolder;

/**
 * A class representing the main window on the screen and the manager of the program.<br>
 * All users' processes come through this class.<br>
 * It's used to manage the whole program in order to have an efficient kind of consistence.
 *
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @version 1.0
 * @since November 2003
 */
public abstract class Interface extends JFrame implements ActionListener {
    
	protected static final long serialVersionUID = 1L;
	
	protected static final int NORTH = 1;
	protected static final int EAST = 2;
	protected static final int WEST = 3;
	
	protected InsaneProperties properties;
	
	protected JDesktopPane desktop = new JDesktopPane();
	protected JMenuBar menuBar = new JMenuBar();
	protected JPanel toolPanelN = new JPanel();
	protected JPanel toolPanelE = new JPanel();
	protected JPanel toolPanelW = new JPanel();
	
	protected ArrayList views = new ArrayList();
    protected int internalFramesCount = 0;
    protected ArrayList<InterfaceComponent> interfaceComponents = new ArrayList<InterfaceComponent>();
    
	//  For internationalization
	protected Locale currentLocale;
	protected ResourceBundle bundle;
	
    /**
     * The constructor method.
     */
    public Interface(){
    	currentLocale = getLocale();
    	bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.InsaneLangPack", currentLocale);
    	desktop.setDragMode(JDesktopPane.OUTLINE_DRAG_MODE);
    }
    
    /**
     * The constructor method.
     */
    public Interface(Locale locale){
    	currentLocale = locale;
    	bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.InsaneLangPack", currentLocale);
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
    
    /** Sets the initial Interface. */
    public abstract void setInitialInterface();
    
    /** Adds a Command to the undoList.*/
    public abstract void addToUndo(Command cmd);
    
    /** Adds a Command to the redoList.*/
    public abstract void addToRedo(Command cmd);
	
    /** Disables the redo command.*/
    public abstract void nothingToRedo();
    
    /** Disables the undo command.*/
    public abstract void nothingToUndo();
    
    /** Updates all labels to current locale ones.*/
	public abstract void setAllLabels();
    
    /**
     * Sets the Status Bar message.
     * @param str The text to be shown
     */
    public abstract void setMessage(String str);
	
    /**
     * Appends a message to the output panel.
     * @param str The message to be appended.
     */
    public abstract void addOutputText(String str);
    
    /** Sets the initial Interface. */
    public abstract InternalInterface getActiveInternalFrame();
    
    /** Method which executes the desired action to each command.*/
    public void actionPerformed(ActionEvent evt) {
        CommandHolder obj = (CommandHolder)evt.getSource();
		obj.getCommand().execute();
    }
	
	/**Returns this interface's ResourceBundle
	*@return This interface's ResourceBundle
	*/
	public ResourceBundle getResourceBundle(){
		return bundle;
	}

	/**Sets this interface's Locale
	*@param loc The Locale to be set
	*/
	public void setLocale(Locale loc){
		currentLocale = loc;
		bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.InsaneLangPack", currentLocale);
		properties = new InsaneProperties(bundle);
	}
	
	/**Gets this interface's Locale
	*@return The current Locale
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
	
	/** Adds a Command to the undoList.
	 * @param cmd a the desired command
	 **/
	public void addInternalFrame(JInternalFrame F) {
		this.repaint();
		F.pack();
		F.setVisible(true);
		F.setIconifiable(true);
		F.setPreferredSize(new Dimension(desktop.getWidth(),desktop.getHeight()));
		F.setSize(this.getWidth()/2-5,this.getHeight()/2-this.menuBar.getHeight()-(int)(this.toolPanelN.getHeight()/1.5));
		F.setLocation(0,0);
		
		if(internalFramesCount==0){
			F.setLocation(0,0);
			internalFramesCount++;
		}else if(internalFramesCount==1){
			F.setLocation(this.getWidth()/2-5,0);
			internalFramesCount++;
		}else if(internalFramesCount==2){
			F.setLocation(0,this.getHeight()/2-this.menuBar.getHeight()-(int)(this.toolPanelN.getHeight()/1.5));
			internalFramesCount++;
		}else if(internalFramesCount==3){
			F.setLocation(this.getWidth()/2-5,this.getHeight()/2-this.menuBar.getHeight()-(int)(this.toolPanelN.getHeight()/1.5));
			internalFramesCount = 0;
		}
		
		F.setResizable(true);
		F.setMaximizable(true);
		
		desktop.add(F);
		if(F instanceof InternalInterface){
			((InternalInterface)F).setOwner(this);
		}
		desktop.setVisible(true);
		desktop.repaint();
		desktop.updateUI();
		
	}
	
	/**
	 * Returns the tool panel related to the specified position.
	 * @param position The position desired. Options: Inteface.NORTH, Inteface.EAST and Inteface.WEST 
	 * @return The tool panel related to the specified position.
	 */
	protected JPanel getToolPane(int position){
		if (position == Interface.NORTH) {
			return this.toolPanelN;
		}else if (position == Interface.EAST) {
			return this.toolPanelE;
		}else if (position == Interface.WEST) {
			return this.toolPanelW;
		}
		return null;
	}
}
