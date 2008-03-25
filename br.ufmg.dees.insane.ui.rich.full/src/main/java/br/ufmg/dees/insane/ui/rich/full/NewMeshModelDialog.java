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
package br.ufmg.dees.insane.ui.rich.full;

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
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;

import br.ufmg.dees.insane.commons.view.InsaneInterface;

/**
 * This is a dialog to choose the elements combination to compose the meshModel.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 29/11/2007
 * @version 29/11/2007
 */
public class NewMeshModelDialog extends JDialog implements ActionListener {
	
	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;
    private int optionButton = CANCEL_OPTION;
    private JButton btnCancel, btnOk;
    private InsaneInterface frame;
	private ResourceBundle bundle;
	private int w, nVertex, nEdges, nFaces;
	private Container container;
	private JRadioButton rdbFramed, rdbPlane, rdbComb;
	private String combOption;

//  ****************************************************************************
	
	/**
	 * The default constructor.
	 * @param parent the active InternalInterfaceMesh.
	 * @param nV the number of vertex.
	 * @param nEd the number of edges.
	 * @param nFc the number of faces (regions).
	 */
	public NewMeshModelDialog(InsaneInterface parent, int nV, int nEd, int nFc) {
		this.frame = parent;
		this.nVertex = nV;
		this.nEdges = nEd;
		this.nFaces = nFc;	
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
    	this.w = 270;
    	init();
    	this.setTitle(bundle.getString("cmdParserGM_msg0"));
    	this.setDimensionComponent(this, new Dimension(w, 230));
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
        container.add(BorderLayout.NORTH, getMainPanel());
        container.add(BorderLayout.SOUTH, getPanelButtons());
    }
	
//  ****************************************************************************  
    
    /**
     * Gets the main panel.
     * @return mainPanel
     */
    private JPanel getMainPanel() {
        
    	JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
	    this.setDimensionComponent(mainPanel, new Dimension(w, 160));
	    
	    mainPanel.add(getModelDatePanel());
	    mainPanel.add(getCombPanel());
	    
	    return mainPanel;
    }
    
//  ****************************************************************************
    
    /**
     * Returns the model date panel.
     * @return modelDatePanel
     */
    private JPanel getModelDatePanel() {
    	
    	Dimension dimPanel      = new Dimension(w, 55);
    	Dimension dimTxtF       = new Dimension(w - 20, 25);
    	
        JPanel modelDatePanel = new JPanel();
        modelDatePanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
        modelDatePanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("cmdParserGM_msg1")));
  		this.setDimensionComponent(modelDatePanel, dimPanel);

  		JLabel txtfGeoData = new JLabel("");
  		this.setDimensionComponent(txtfGeoData, dimTxtF);
  		txtfGeoData.setText(" " + bundle.getString("cmdParserGM_msg2") + nVertex
  				           + "   " + bundle.getString("cmdParserGM_msg3") + nEdges
		                   + "   " + bundle.getString("cmdParserGM_msg4") + nFaces);
  		modelDatePanel.add(txtfGeoData);
		
	    return modelDatePanel;
    }
    
//  ****************************************************************************
    
    /**
     * Returns the combination panel.
     * @return combPanel
     */
    private JPanel getCombPanel() {
    	
    	Dimension dimCombPanel      = new Dimension(w, 105);
    	Dimension dimPanelLine      = new Dimension(w - 20, 25);
    	
        JPanel combPanel = new JPanel();
        combPanel.setLayout(new BoxLayout(combPanel, BoxLayout.Y_AXIS));
        combPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("cmdParserGM_msg5")));
  		this.setDimensionComponent(combPanel, dimCombPanel);

		rdbFramed = new JRadioButton(bundle.getString("cmdParserGM_msg6"));			
		rdbPlane  = new JRadioButton(bundle.getString("cmdParserGM_msg7"));
		rdbComb   = new JRadioButton(bundle.getString("cmdParserGM_msg8"));
		
		if (nFaces == 0) {
			rdbFramed.setEnabled(true);
			rdbPlane.setEnabled(false);
			rdbComb.setEnabled(false);
			
			rdbFramed.setSelected(true);
		} else {
			rdbFramed.setEnabled(false);
			rdbPlane.setEnabled(true);
			rdbComb.setEnabled(true);

			rdbPlane.setSelected(true);
		}

		ButtonGroup btnGrupo = new ButtonGroup();
		btnGrupo.add(rdbFramed);
		btnGrupo.add(rdbPlane);
		btnGrupo.add(rdbComb);
		
        JPanel panelL1 = new JPanel();
	    this.setDimensionComponent(panelL1, dimPanelLine);
        panelL1.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelL1.add(rdbFramed);
        
        JPanel panelL2 = new JPanel();
	    this.setDimensionComponent(panelL2, dimPanelLine);
        panelL2.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelL2.add(rdbPlane);
        
        JPanel panelL3 = new JPanel();
	    this.setDimensionComponent(panelL3, dimPanelLine);
        panelL3.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelL3.add(rdbComb);
		
		combPanel.add(panelL1);
		combPanel.add(panelL2);
		combPanel.add(panelL3);
		
	    return combPanel;
    }    

//  ****************************************************************************    
    
    /**
     * Returns the buttons panel.
     * @return panelButtons
     */
    private JPanel getPanelButtons() {
    	Dimension dimButtons = new Dimension(100, 25);
    	
        JPanel panelButtons = new JPanel();
	    this.setDimensionComponent(panelButtons, new Dimension(w, 35));
        panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 3));

    	btnOk = new JButton(bundle.getString("btnOk"));
        this.setDimensionComponent(btnOk, dimButtons);
        btnOk.addActionListener(this);
        getRootPane().setDefaultButton(btnOk);

        btnCancel = new JButton(bundle.getString("btnCancel"));
        this.setDimensionComponent(btnCancel, dimButtons);
        btnCancel.addActionListener(this);
        
        panelButtons.add(btnOk);
        panelButtons.add(btnCancel);
        
    	return panelButtons;
    } 	    
    
//  ****************************************************************************
	
    /** {@inheritDoc} */
    public void actionPerformed(ActionEvent e) {
    	
    	if (e.getSource() == btnOk) {
    		if (rdbFramed.isSelected()) {
    			combOption = "FRAMED";
    		} else if (rdbPlane.isSelected()) {
    			combOption = "PLANE";
    		} else {
    			combOption = "COMB";
    		}
    		this.optionButton = OK_OPTION;
    		this.setVisible(false);
    		this.dispose();
    	} else {
    		this.optionButton = CANCEL_OPTION;
    		this.setVisible(false);
    		this.dispose();
    	} 
	}
    
//  ****************************************************************************    
    
	/**
	 * @return the combOption (FRAMED or PLANE or COMB). 
	 */
	public String getCombOption() {
		return combOption;
	}  
	
//  ****************************************************************************
    
    /** 
     * Returns the option_button.
     * @return option_Button
     */
    public int getOptionButton() {
    	return this.optionButton;
    }	
	
//  ****************************************************************************
	
    /** 
     * Sets the dimensions for the components.
     * @param comp the component that will be dimensioned.
     * @param dim the value of dimension.
     */
    private void setDimensionComponent(Component comp, Dimension dim) {
    	comp.setSize(dim);
    	comp.setPreferredSize(dim);
    	comp.setMinimumSize(dim);
    	comp.setMaximumSize(dim);
    }  
    
//  ****************************************************************************
}
