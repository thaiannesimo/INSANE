/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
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
package br.ufmg.dees.insane.commons.dialogs;

import br.ufmg.dees.insane.commons.view.InternalInterface;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * An abstract class extending JDialog representing a dialog on screen.
 * @author Fonseca, Flavio & Vilela, Carlos Henrique Belem & Pitangueira, Roque & Penna, Samuel. 
 * @see gui.InsaneInterface
 * @since April 2004
 * @version 27/08/2007
 */
public abstract class SimpleDialog extends JComponent implements ActionListener {
	
	private static final long serialVersionUID = 1L;
	
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;
	private int command;
	private JPanel mainPane = new JPanel();
	private JDialog dlg;
	private JPanel confirmationPane = new JPanel();
    private JButton btnOk;
    private JButton btnCancel;
    private ResourceBundle bundle;
	
    /** 
     * Shows this dialog.
	* @param parent This dialog's parent
	* @param title The title of this dialog
	* @return The associated command
	*/
    public int showDialog(InternalInterface parent, String title) {
    	bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.Commons", parent.getLocale());
    	
		dlg = new JDialog(parent.getOwner(), title, true);
		dlg.setModal(true);
		dlg.setTitle(title);
		dlg.setSize(new Dimension(300, 200));
		
		dlg.setLocationRelativeTo(parent);
		
		dlg.setResizable(false);
        dlg.getContentPane().setLayout(new BorderLayout());
        dlg.getContentPane().add(mainPane, BorderLayout.CENTER);
        dlg.getContentPane().add(confirmationPane, BorderLayout.SOUTH);
        dlg.getRootPane().setDefaultButton(btnOk);
		
        // Buttons
        Dimension dimButtons = new Dimension(85, 25);
        
        btnOk = new JButton(bundle.getString("btnOk"));
        this.setDimensionComponent(btnOk, dimButtons);
        btnOk.addActionListener(this);

        btnCancel = new JButton(bundle.getString("btnCancel"));
        this.setDimensionComponent(btnCancel, dimButtons);
        btnCancel.addActionListener(this);
        
        //Sets up confirmation pane
        confirmationPane.add(btnOk);
        confirmationPane.add(btnCancel);

		dlg.pack();
        dlg.setVisible(true);
        
        return command;
    }
    
	/** Shows this dialog.
	* @param parent This dialog's parent
	* @param title The title of this dialog
	* @return The associated command
	*/
	public int showDialog(JFrame parent, String title) {
		bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.UiRichPrep", parent.getLocale());
		
		dlg = new JDialog(parent, title, true);
		dlg.setSize(new Dimension(300, 200));
		
		dlg.setLocationRelativeTo(parent);
		
		dlg.setResizable(false);
        dlg.getContentPane().setLayout(new BorderLayout());
        dlg.getContentPane().add(mainPane, BorderLayout.CENTER);
        dlg.getContentPane().add(confirmationPane, BorderLayout.SOUTH);
        dlg.getRootPane().setDefaultButton(btnCancel);
		
        // Buttons
        Dimension dimButtons = new Dimension(85, 25);
        
        btnOk = new JButton(bundle.getString("btnOk"));
        this.setDimensionComponent(btnOk, dimButtons);
        btnOk.addActionListener(this);

        btnCancel = new JButton(bundle.getString("btnCancel"));
        this.setDimensionComponent(btnCancel, dimButtons);
        btnCancel.addActionListener(this);
        
        //Sets up confirmation pane
        confirmationPane.add(btnOk);
        confirmationPane.add(btnCancel);

		dlg.pack();
        dlg.setVisible(true);
        return command;
    }
	
	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnOk) {
            command = OK_OPTION;
            approvedPerform();
        } else {
            command = CANCEL_OPTION;
        }
        dlg.setVisible(false);
    }
	
	/** Does something when OK button is pressed. */
    public abstract void approvedPerform();
	
    
	/**
  	 * Sets the JPane for the dialog.
	 * @param pane The pane
	 */
	public void setPane(JPanel pane) {
		mainPane = pane;
	}
	
	/**
	 * Sets the button Enabled.
	 * @param val True = enabled or false = disabled
	 */
	public void setButtonsEnabled(boolean val) {
		btnCancel.setEnabled(val);
		btnCancel.setEnabled(val);
	}
	
  	/** 
  	 * Sets the dimensions for the components.
  	 * @param comp The component
  	 * @param dim The dimension
  	 */
  	private void setDimensionComponent(Component comp, Dimension dim) {
  		comp.setSize(dim);
  		comp.setPreferredSize(dim);
  		comp.setMinimumSize(dim);
  		comp.setMaximumSize(dim);
  	}  	
	
}
