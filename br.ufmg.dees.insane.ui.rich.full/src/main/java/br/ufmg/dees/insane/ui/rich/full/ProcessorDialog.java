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
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JRadioButton;

import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.learn.LearnModel;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;

/**
 * This is a dialog to define the solution type..
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 08/02/2008
 * @version 09/02/2008
 */
public class ProcessorDialog extends JDialog implements ActionListener {
	
	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;
    private int optionButton = CANCEL_OPTION;
    private JButton btnCancel, btnOk;
    private final InternalInterfaceMesh intFrame;
	private JComboBox cmbSolutionType;
	private JCheckBox chkBin, chkXml;
	private JRadioButton rdbAuto, rdbInter, rdbRemote;
	private int processorType = 1;
	public static final int AUTOMATIC_PROCESSOR = 1;
	public static final int INTERACTIVE_PROCESSOR = 2;
	public static final int REMOTE_PROCESSOR = 3;
	private final ResourceBundle bundle;
	private final int w;
	private Container container;
	private String solutionId;

	
//  ****************************************************************************
	
	
	/**
	 * The default constructor.
	 * @param parent the active InternalInterfaceMesh.
	 */
	public ProcessorDialog(InternalInterfaceMesh parent) {
		this.intFrame = parent;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	this.w = 365;
    	init();
    	this.setTitle(bundle.getString("dlgProcessor_msg0"));
    	this.setDimensionComponent(this, new Dimension(w, 180));
    	this.setLocationRelativeTo(intFrame.getOwner()); 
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
	    this.setDimensionComponent(mainPanel, new Dimension(w, 110));
	    
	    mainPanel.add(getProcessorModePanel());
	    mainPanel.add(getSolutionTypePanel());
	    //mainPanel.add(getPersistenceModePanel());
	    
	    return mainPanel;
    }   
    
//  ****************************************************************************
    
    /**
     * Returns the analysis model panel.
     * @return elemAnalysisPanel
     */
    private JPanel getSolutionTypePanel() {
        
    	Dimension dimSolPanel  = new Dimension(w, 55);
    	Dimension dimComboBox  = new Dimension(w - 20, 25);
    	
    	JPanel solutionTypePanel = new JPanel();
    	solutionTypePanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    	solutionTypePanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgProcessor_msg1")));
    	this.setDimensionComponent(solutionTypePanel, dimSolPanel);

    	cmbSolutionType = new JComboBox();
		cmbSolutionType.addItem("SteadyState");
		cmbSolutionType.setSelectedItem("SteadyState");
		
		this.setDimensionComponent(cmbSolutionType, dimComboBox);

		solutionTypePanel.add(cmbSolutionType);
        
	    return solutionTypePanel;
    }  
    
//  ****************************************************************************     
	
    /**
     * Returns the analysis model panel.
     * @return elemAnalysisPanel
     */
    private JPanel getProcessorModePanel() {
    	
    	Dimension dimProcPanel    = new Dimension(w, 55);
    	Dimension dimRadioButton  = new Dimension(110, 25);
    	
    	JPanel procModelPanel = new JPanel();
    	procModelPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 0));
    	procModelPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgProcessor_msg2")));
    	this.setDimensionComponent(procModelPanel, dimProcPanel);
    	
    	rdbAuto = new JRadioButton();
		rdbAuto.setText(bundle.getString("dlgProcessor_msg3"));
		rdbAuto.setSelected(true);
		rdbAuto.addActionListener(this);
		this.setDimensionComponent(rdbAuto, dimRadioButton);
		
    	rdbInter = new JRadioButton();
    	rdbInter.setText(bundle.getString("dlgProcessor_msg4"));
    	rdbInter.addActionListener(this);
		this.setDimensionComponent(rdbInter, dimRadioButton);
		
		rdbRemote = new JRadioButton();
		rdbRemote.setText(bundle.getString("dlgProcessor_msg11"));
		//rdbRemote.addActionListener(this);
		rdbRemote.setEnabled(false);
		this.setDimensionComponent(rdbRemote, dimRadioButton);
		
    	
		ButtonGroup btnGrupo = new ButtonGroup();
		btnGrupo.add(rdbAuto);
		btnGrupo.add(rdbInter);
		btnGrupo.add(rdbRemote);
    	
    	procModelPanel.add(rdbAuto);
    	procModelPanel.add(rdbInter);
    	procModelPanel.add(rdbRemote);
    	
	    return procModelPanel;
    }
    
    
//  ****************************************************************************
    
//    /**
//     * Returns the persistence panel.
//     * @return persistencePanel
//     */
//    private JPanel getPersistenceModePanel() {
//        
//    	Dimension dimPersistPanel  = new Dimension(w, 55);
//    	Dimension dimCheckBox      = new Dimension(110, 25);
//    	
//    	JPanel persistencePanel = new JPanel();
//    	persistencePanel.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 0));
//    	persistencePanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgProcessor_msg5")));
//    	this.setDimensionComponent(persistencePanel, dimPersistPanel);  
//    	
//    	chkBin = new JCheckBox();
//    	chkBin.setText(bundle.getString("dlgProcessor_msg7"));
//    	chkBin.setSelected(true);
//    	this.setDimensionComponent(chkBin, dimCheckBox);
//    	
//    	chkXml = new JCheckBox();
//    	chkXml.setText(bundle.getString("dlgProcessor_msg8"));
//    	chkXml.setSelected(true);
//    	this.setDimensionComponent(chkXml, dimCheckBox);
//    	
//    	persistencePanel.add(chkBin);
//    	persistencePanel.add(chkXml);
//    	
//	    return persistencePanel;
//    }

//  ****************************************************************************    
    
    /**
     * Returns the buttons panel.
     * @return panelButtons
     */
    private JPanel getPanelButtons() {
    	Dimension dimButtons = new Dimension(100, 25);
    	
        JPanel panelButtons = new JPanel();
	    this.setDimensionComponent(panelButtons, new Dimension(w, 35));
        panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 25, 3));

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
    		this.solutionId = (String) cmbSolutionType.getSelectedItem();
    		this.optionButton = OK_OPTION;
    		if (processorType == ProcessorDialog.AUTOMATIC_PROCESSOR) {

    		} else if (processorType == ProcessorDialog.INTERACTIVE_PROCESSOR) {
    			FemModel femModel = intFrame.getFemModel();
    			FemAssembler femAssembler = new FemAssembler();
    			femAssembler.setModel(femModel);
    			SteadyState solution = new SteadyState();
    			solution.setAssembler(femAssembler);
    			LearnModel learnModel = new LearnModel(femModel);
				InternalInterfaceLearn learnIntFrame = new InternalInterfaceLearn(learnModel, solution);
				learnIntFrame.setTitle(((MeshPrepController) intFrame.getView().getController()).getMeshModel().getName());
				intFrame.getOwner().addInternalFrame(learnIntFrame);
			}
    		this.setVisible(false);
    		this.dispose();
    		
		} else if (e.getSource() == rdbAuto) {
			this.processorType = ProcessorDialog.AUTOMATIC_PROCESSOR;
			cmbSolutionType.setEnabled(true);

			
		} else if (e.getSource() == rdbInter) {
			this.processorType = ProcessorDialog.INTERACTIVE_PROCESSOR;    		
			cmbSolutionType.setSelectedItem("SteadyState");
			cmbSolutionType.setEnabled(false);

		} else if (e.getSource() == rdbRemote) {
			this.processorType = ProcessorDialog.REMOTE_PROCESSOR;    		
			cmbSolutionType.setEnabled(false);
			
    	} else {
    		this.optionButton = CANCEL_OPTION;
    		this.setVisible(false);
    		this.dispose();
    	} 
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
    
    /** 
     * Returns the option_button.
     * @return option_Button
     */
    public int getOptionButton() {
    	return this.optionButton;
    }

    
	/**
	 * @return the solutionId
	 */
	public String getSolutionId() {
		return solutionId;
	}

	/**
	 * @return the chkInteractive
	 */
	public int getProcessorType() {
		return processorType;
	}

	/**
	 * @return the chkBin
	 */
	public JCheckBox getChkBin() {
		return chkBin;
	}

	/**
	 * @return the chkXml
	 */
	public JCheckBox getChkXml() {
		return chkXml;
	}
	

//  ****************************************************************************
}
