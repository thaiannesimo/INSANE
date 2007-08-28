/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2005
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
package br.ufmg.dees.insane.commons.dialogs;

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

import br.ufmg.dees.insane.commons.view.InternalInterface;

/**
 * An abstract class extending JDialog representing a dialog on screen.
 *
 * @author Ferreira, Reginaldo & Fonseca, Flavio & Pitangueira, Roque
 * @see gui.InsaneInterface
 * @since April 2004
 * @version 27/08/2007
 */
public abstract class SimpleDialog extends JComponent implements ActionListener {
	
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;
	private int command;
	private JPanel mainPane = new JPanel();
	private JDialog dlg;
	private JPanel confirmationPane = new JPanel();
    private JButton btn_Ok, btn_Cancel;
    private ResourceBundle bundle;
	
//*****************************************************************************

    public int showDialog(InternalInterface parent, String title) 
    {
    	bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.Commons", parent.getLocale());
    	
		dlg = new JDialog(parent.getOwner(), title, true);
		dlg.setModal(true);
		dlg.setTitle(title);
		dlg.setSize(new Dimension(300, 200));
		
		dlg.setLocationRelativeTo(parent);
		
		dlg.setResizable(false);
        dlg.getContentPane().setLayout(new BorderLayout());
        dlg.getContentPane().add(mainPane, BorderLayout.CENTER);
        dlg.getContentPane().add(confirmationPane, BorderLayout.SOUTH);
        dlg.getRootPane().setDefaultButton(btn_Ok);
		
        // Buttons
        Dimension dimButtons = new Dimension(85,25);
        
        btn_Ok = new JButton(bundle.getString("btnOk"));
        this.setDimensionComponent(btn_Ok, dimButtons);
        btn_Ok.addActionListener(this);

        btn_Cancel = new JButton(bundle.getString("btnCancel"));
        this.setDimensionComponent(btn_Cancel, dimButtons);
        btn_Cancel.addActionListener(this);
        
        //Sets up confirmation pane
        confirmationPane.add(btn_Ok);
        confirmationPane.add(btn_Cancel);

		dlg.pack();
        dlg.setVisible(true);
        
        return command;
    }
    
	/** Shows this dialog.
	* @param parent This dialog's parent
	* @param title The title of this dialog
	*/
	public int showDialog(JFrame parent, String title) 
	{
		bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", parent.getLocale());
		
		dlg = new JDialog(parent, title, true);
		dlg.setSize(new Dimension(300, 200));
		
		dlg.setLocationRelativeTo(parent);
		
		dlg.setResizable(false);
        dlg.getContentPane().setLayout(new BorderLayout());
        dlg.getContentPane().add(mainPane, BorderLayout.CENTER);
        dlg.getContentPane().add(confirmationPane, BorderLayout.SOUTH);
        dlg.getRootPane().setDefaultButton(btn_Ok);
		
        // Buttons
        Dimension dimButtons = new Dimension(85,25);
        
        btn_Ok = new JButton(bundle.getString("btnOk"));
        this.setDimensionComponent(btn_Ok, dimButtons);
        btn_Ok.addActionListener(this);

        btn_Cancel = new JButton(bundle.getString("btnCancel"));
        this.setDimensionComponent(btn_Cancel, dimButtons);
        btn_Cancel.addActionListener(this);
        
        //Sets up confirmation pane
        confirmationPane.add(btn_Ok);
        confirmationPane.add(btn_Cancel);

		dlg.pack();
        dlg.setVisible(true);
        return command;
    }
	
//*****************************************************************************
	
	/** Implements method actionPerformed(ActionEvent e) of ActionListener class.
	* @see ActionListener
	*/
	public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btn_Ok) {
            command = OK_OPTION;
            approvedPerform();
        }else{
            command = CANCEL_OPTION;
        }
        dlg.setVisible(false);
    }
	
//*****************************************************************************
	
	/** Does something when OK button is pressed. */
    public abstract void approvedPerform();
	
//*****************************************************************************
	
	public void setPane(JPanel pane) {
		mainPane = pane;
	}
	
//*****************************************************************************
	
	public void setButtonsEnabled(boolean val) {
		btn_Cancel.setEnabled(val);
		btn_Cancel.setEnabled(val);
	}
	
//*****************************************************************************
  	
  	/** Sets the dimensions for the components. */
  	private void setDimensionComponent(Component comp, Dimension dim)
  	{
  		comp.setSize(dim);
  		comp.setPreferredSize(dim);
  		comp.setMinimumSize(dim);
  		comp.setMaximumSize(dim);
  	}  	
	
//*****************************************************************************
}
