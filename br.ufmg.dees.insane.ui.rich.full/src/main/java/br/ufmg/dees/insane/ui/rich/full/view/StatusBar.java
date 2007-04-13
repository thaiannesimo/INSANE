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
package br.ufmg.dees.insane.ui.rich.full.view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.JTextField;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.CmdToggleButton;
import br.ufmg.dees.insane.commons.view.InterfaceComponent;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.TextAreaPanel;
import br.ufmg.dees.insane.ui.rich.full.view.command.GridCommand;
import br.ufmg.dees.insane.ui.rich.full.view.command.KeyboardCommand;
import br.ufmg.dees.insane.ui.rich.full.view.command.SnapCommand;

public class StatusBar extends JPanel implements InterfaceComponent {

	private static final long serialVersionUID = 1L;
	private InsaneInterface parent;
	private CmdToggleButton grid = new CmdToggleButton();
	private CmdToggleButton snap = new CmdToggleButton();
	private CmdToggleButton kbd = new CmdToggleButton();
	private JTextField messageField = new JTextField(21);
	private JTextField coordField = new JTextField(1);
	private TextAreaPanel textArea;
	
	private Command gridCmd;
	private Command snapCmd;
	private Command kbdCmd;
	
	/**
	 * Constructor for the StatusBar
	 * @param parent This status bar parent
	 */
	public StatusBar(InsaneInterface parent) {
		
		super(new BorderLayout(6,0));
		
		this.parent = parent;
		JPanel statusBar = new JPanel();
		JPanel state = new JPanel();

		textArea = new TextAreaPanel(parent);

		statusBar.setLayout(new BoxLayout(statusBar, BoxLayout.X_AXIS));

		messageField.setEditable(false);
		messageField.setBorder(BorderFactory.createEmptyBorder(2,3,1,3));
		coordField.setEditable(false);
		coordField.setBorder(BorderFactory.createEmptyBorder(2,3,1,3));
		state.setLayout(new GridLayout(1,3,1,1));

		gridCmd = new GridCommand(parent);
		snapCmd = new SnapCommand(parent);
		kbdCmd = new KeyboardCommand(parent);
		
		grid.setMargin(new Insets(0,1,0,1));
		grid.setCommand(gridCmd);
		grid.addActionListener(parent);
		state.add(grid);

		snap.setMargin(new Insets(0,1,0,1));
		snap.setCommand(snapCmd);
		snap.addActionListener(parent);
		state.add(snap);

		kbd.setMargin(new Insets(0,1,0,1));
		kbd.setCommand(kbdCmd);
		kbd.addActionListener(parent);
		state.add(kbd);

		statusBar.add(coordField);
		statusBar.add(state);
		statusBar.add(messageField);
		
		this.setAllLabels(parent.getLocale());
		
		this.add(BorderLayout.SOUTH, statusBar);
		this.add(BorderLayout.NORTH, textArea);
	}
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.view.InterfaceComponent#setAllLabels(java.util.ResourceBundle)
	 */
	public void setAllLabels(Locale currentLocale){
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.InsaneLangPack-ui-rich-full", currentLocale);
		grid.setText(bundle.getString("gGrid"));
		snap.setText(bundle.getString("gSnap"));
		kbd.setText(bundle.getString("gKeyboard"));
		coordField.setText(bundle.getString("gCoords") + " :");
		
		this.textArea.setAllLabels(currentLocale);
	}
	
	/** 
	 * Appends a text to the TextAreaPanel.
	 * @param str The text to append. 
	 */
	public void addText(String str) {
		textArea.addText(str);
	}
	
	/** 
	 * Sets the text to appear in the TextAreaPanel.
	 * @param str The text to be set. 
	 */
	public void setText(String str) {
		textArea.setText(str);
	}
	
	/** 
	 * Sets the StateButtons of this StatusBar. 
	 */
	public void setStateButtons() {
		InternalInterface intFrame = parent.getActiveInternalFrame(); 
		
		if (intFrame != null) {
			grid.setSelected(intFrame.getView().getViewState().isGridOn());
			snap.setSelected(intFrame.getView().getViewState().isSnapOn());
			kbd.setSelected(intFrame.isKeyboardOn());
		}		
		
	}
	
	/**
     * Sets the Status Bar coord text.
     * @param x The first "X" coordinate.
     * @param y The second "Y" coordinate.
     */
	public void setCoord(String x, String y) {
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.InsaneLangPack-ui-rich-full", parent.getLocale());
		this.coordField.setText(bundle.getString("gCoords") + ": " + x + ", " + y);
	}
	
	 /**
     * Sets the Status Bar message.
     * @param str The text to be shown
     */
    public void setMessage(String str) {
        this.messageField.setText(str);
	}
    
}
