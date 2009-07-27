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
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JPanel;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.BFSKirchhoffPlate;
import br.ufmg.dees.insane.analysisModel.CowperKirchhoffPlate;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;

/** This class represents a dialog to set the plate's bend restraints.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 03/04/2008
 * @version 03/04/2008
 */
public class PlateBendDialog extends JDialog implements ActionListener {    
	
	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;
    private int optionButton = CANCEL_OPTION;
    private JButton btnOk, btnCancel;
    private int w;
    private Container container;
    private ResourceBundle bundle;
	private JCheckBox restraintWxx, restraintWxy, restraintWyy;
	private InternalInterfaceMesh intFrame;
	private boolean bendWxx, bendWxy, bendWyy;
	private AnalysisModel	gAnalysisModel;

//	****************************************************************************  	
    
    /**
     * Default constructor.
     * @param parent The InternalInterfaceMesh
     * @param anModel The AnalysisModel
     */
    public PlateBendDialog(InternalInterfaceMesh parent, AnalysisModel anModel) {
    	this.intFrame = parent;
    	this.gAnalysisModel = anModel;
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	this.w = 240;
    	init();
    	this.setTitle(bundle.getString("dlgNodeAttr_msg0"));
    	this.setDimensionComponent(this, new Dimension(w, 160)); 
        this.setLocationRelativeTo((InsaneInterface) intFrame.getOwner()); 
        this.setResizable(false);
        this.setModal(true);
        this.validate();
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
	    this.setDimensionComponent(mainPanel, new Dimension(w, 90));
	    mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
	    
	    mainPanel.add(getPanel1());

    	return mainPanel;
    }    
 
//  ****************************************************************************       
 
    /**
     * @return The panel1.
     */
    private JPanel getPanel1() {
    	
    	Dimension dimPanel1      = new Dimension(w, 90);
    	Dimension dimCheckBox    = new Dimension(w - 20, 20);
    	
    	JPanel panel1 = new JPanel();
    	panel1.setLayout(new BoxLayout(panel1, BoxLayout.Y_AXIS));
    	panel1.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgNodeAttr_msg43")));
  		this.setDimensionComponent(panel1, dimPanel1);
    
		restraintWxx = new JCheckBox(bundle.getString("dlgNodeAttr_msg40"));
		this.setDimensionComponent(restraintWxx, dimCheckBox);

		restraintWxy = new JCheckBox(bundle.getString("dlgNodeAttr_msg41"));
		this.setDimensionComponent(restraintWxy, dimCheckBox);

		restraintWyy = new JCheckBox(bundle.getString("dlgNodeAttr_msg42"));
		this.setDimensionComponent(restraintWyy, dimCheckBox);

		
		if (gAnalysisModel instanceof BFSKirchhoffPlate) {
			restraintWxx.setEnabled(false);
			restraintWxy.setEnabled(true);
			restraintWyy.setEnabled(false);
		
		} else if (gAnalysisModel instanceof CowperKirchhoffPlate) {
			restraintWxx.setEnabled(true);
			restraintWxy.setEnabled(true);
			restraintWyy.setEnabled(true);
	    
		} else {
			restraintWxx.setEnabled(false);
			restraintWxy.setEnabled(false);
			restraintWyy.setEnabled(false);
	    }

  		panel1.add(restraintWxx);
  		panel1.add(restraintWxy);
  		panel1.add(restraintWyy);
        
    	return panel1;
    }
        
//  ****************************************************************************    
    
    /**
     * @return The panelButtons.
     */
    private JPanel getButtonsPanel() {
    	Dimension dimButtons  = new Dimension(85, 25);
    	
        JPanel panelButtons = new JPanel();
	    this.setDimensionComponent(panelButtons, new Dimension(w, 35));
	    panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 15 , 0));
    	
        btnOk = new JButton(bundle.getString("btnOk"));
        this.setDimensionComponent(btnOk, dimButtons);
        btnOk.addActionListener(this);

        btnCancel = new JButton(bundle.getString("btnCancel"));
        this.setDimensionComponent(btnCancel, dimButtons);
        btnCancel.addActionListener(this);
        getRootPane().setDefaultButton(btnCancel);
    	        
	    panelButtons.add(btnOk);
        panelButtons.add(btnCancel);
        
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
    		bendWxx = restraintWxx.isSelected();
    		bendWxy = restraintWxy.isSelected();
    		bendWyy = restraintWyy.isSelected();
			this.optionButton = OK_OPTION;
			
			this.setVisible(false);
    	
    	} else { 
    		this.setVisible(false); 
        	this.optionButton = CANCEL_OPTION;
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
	 * @return the bendWxx
	 */
	public boolean isBendWxx() {
		return bendWxx;
	}

	/**
	 * @return the bendWxy
	 */
	public boolean isBendWxy() {
		return bendWxy;
	}

	/**
	 * @return the bendWyy
	 */
	public boolean isBendWyy() {
		return bendWyy;
	}


	/**
	 * @return the restraintWxx
	 */
	public JCheckBox getRestraintWxx() {
		return restraintWxx;
	}

	/**
	 * @return the restraintWxy
	 */
	public JCheckBox getRestraintWxy() {
		return restraintWxy;
	}

	/**
	 * @return the restraintWyy
	 */
	public JCheckBox getRestraintWyy() {
		return restraintWyy;
	}

//  ****************************************************************************
}
