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
package br.ufmg.dees.insane.ui.rich.mesh.view.dialog;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JRadioButton;

import br.ufmg.dees.insane.commons.view.InsaneInterface;

/** This class represents a dialog to.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 14/12/2007
 * @version 14/12/2007
 */
public class MakeBoundaryDialog extends JDialog implements ActionListener {    
	
	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;
    private int optionButton = OK_OPTION;
    private JButton btnOk, btnCancel;
    private int w;
    private Container container;
    private ResourceBundle bundle;
    private JRadioButton rdbB1, rdbB2;
    private int boundaryShape = 2;

//	****************************************************************************  	
    
    /**
     * The default constructor.
     * @param frame The InsaneInterface.
     */
    public MakeBoundaryDialog(InsaneInterface frame) {
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
    	this.w = 350;
    	init();
    	this.setTitle(bundle.getString("dlgMakeBoundary_msg0"));
    	this.setDimensionComponent(this, new Dimension(w, 145)); 
        this.setLocationRelativeTo(frame); 
        this.setResizable(false);
        this.setModal(true);
        this.validate();
        this.setVisible(true);
	}
    
//	****************************************************************************     
    
    /** Initializes the components of the dialog. */
    public void init() {
        container = getContentPane();
        container.add(BorderLayout.NORTH,  getMainPanel());
        container.add(BorderLayout.SOUTH,  getButtonsPanel());
	} 
    
//  ****************************************************************************  
    
    /** Return the main panel. 
     * @return The mainPanel.
     */
    private JPanel getMainPanel() {
        JPanel mainPanel = new JPanel();
	    this.setDimensionComponent(mainPanel, new Dimension(w, 75));
	    mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
	    
	    mainPanel.add(getPanel1());

    	return mainPanel;
    }    
 
  
//  ****************************************************************************       
 
    /**
     * @return The panel1.
     */
    private JPanel getPanel1() {
    	Dimension dimPanel1     = new Dimension(w, 75);
    	
    	JPanel panel1 = new JPanel();
    	panel1.setLayout(new BoxLayout(panel1, BoxLayout.Y_AXIS));
    	panel1.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMakeBoundary_msg1")));
  		this.setDimensionComponent(panel1, dimPanel1);
    
		rdbB1 = new JRadioButton(bundle.getString("dlgMakeBoundary_msg2"));	
		rdbB2 = new JRadioButton(bundle.getString("dlgMakeBoundary_msg3"));	
		rdbB2.setSelected(true);

		ButtonGroup btnGrupo = new ButtonGroup();
		btnGrupo.add(rdbB1);
		btnGrupo.add(rdbB2);

		panel1.add(rdbB1);
		panel1.add(rdbB2);
        
    	return panel1;
    }
        
//  ****************************************************************************    
    
    /**
     * @return The panelButtons.
     */
    private JPanel getButtonsPanel() {
    	Dimension dimButtons  = new Dimension(100, 25);
    	
        JPanel panelButtons = new JPanel();
	    this.setDimensionComponent(panelButtons, new Dimension(w, 35));
	    panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 0 , 3));
    	
        btnOk = new JButton(bundle.getString("btnOk"));
        this.setDimensionComponent(btnOk, dimButtons);
        btnOk.addActionListener(this);

        btnCancel = new JButton(bundle.getString("btnCancel"));
        this.setDimensionComponent(btnCancel, dimButtons);
        btnCancel.addActionListener(this);
        getRootPane().setDefaultButton(btnCancel);
    	        
	    panelButtons.add(btnOk);
        //panelButtons.add(btnCancel);
        
    	return panelButtons;
    }

//  ****************************************************************************
    	
    /** Sets the dimensions for the components. 
     * @param comp The Component.
     * @param dim The Dimension.
     */
    private void setDimensionComponent(Component comp, Dimension dim) {
    	comp.setSize(dim);
    	comp.setPreferredSize(dim);
    	comp.setMinimumSize(dim);
    	comp.setMaximumSize(dim);
    }       
    	
//  ****************************************************************************

    /** The actionPerformed method. 
     *@param e The ActionEvent.
     */
    public void actionPerformed(ActionEvent e) {

    	if (e.getSource() == btnOk) {
    		if (rdbB1.isSelected()) { 
    			boundaryShape = 1; 
    		} else { 
    			boundaryShape = 2; 
    		}
    		this.optionButton = OK_OPTION;
    		this.setVisible(false);
    	}   
    } 
   
//  ****************************************************************************
    
    /**
     * @return the option_button.
     */
    public int getOptionButton() {
    	return this.optionButton;
    }

	/**
	 * @return the boundaryShape
	 */
	public int getBoundaryShape() {
		return boundaryShape;
	} 
    

//  ****************************************************************************
}
