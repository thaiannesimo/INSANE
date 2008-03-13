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
import java.util.ArrayList;
import java.util.ListIterator;
import java.util.ResourceBundle;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;

/**
 * An abstract class extending JDialog representing a dialog on screen.
 * @author Ferreira, Reginaldo & Fonseca, Flavio & Pitangueira, Roque
 * @see gui.Interface
 * @since April 2004
 * @version 30/10/2007
 */
public class GlobalAnalysisModelDialog extends JDialog implements ActionListener { 

	private static final long	serialVersionUID	= 1L;
	public static final int	OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;
    private int optionButton = CANCEL_OPTION;
    private JButton btnOk, btnCancel;
    private Container container;
	private InternalInterfaceMesh	intFrame;
	private InsaneInterface			frame;
	private JComboBox				cmbAnModel;
	private String					analysisModel;
	private ResourceBundle			bundle;
	private final int 				w;
	private int 					nFramed, nPlane, anType;
	private ArrayList<Face>			framedElemList, planeElemList;

// ****************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceMesh
	 */
	public GlobalAnalysisModelDialog(InternalInterfaceMesh parent) {
		this.intFrame = parent;
		this.frame = (InsaneInterface) intFrame.getOwner();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	this.w = 220;
    	init();
    	this.setDimensionComponent(this, new Dimension(w, 105));
    	this.setLocationRelativeTo(intFrame.getOwner()); 
    	this.setResizable(false);
        this.setModal(true);
        this.validate();
        this.setVisible(true);
	}
	
//	****************************************************************************     
    
    /** Initializes the components of the dialog. */
    public void init() {    	

    	this.setTitle(bundle.getString("dlgAnalysis_msg0"));
    	
    	this.makeFrameElemList();
    	this.makePlaneElemList();
    	
    	anType = 1;
		nFramed = framedElemList.size();
		nPlane  = planeElemList.size();
		
        container = getContentPane();
        container.add(BorderLayout.NORTH, getAnalysisPanel());
        container.add(BorderLayout.SOUTH, getPanelButtons());
    }
    
//  **************************************************************************** 
    
    /**
     * Returns the analysisPanel.
     * @return analysisPanel
     */
    private JPanel getAnalysisPanel() {
        JPanel analysisPanel = new JPanel();
	    this.setDimensionComponent(analysisPanel, new Dimension(w, 35));
	    
		cmbAnModel = new JComboBox();
		cmbAnModel.addItem(bundle.getString("dlgAnalysis_msg1"));
		cmbAnModel.addItem(bundle.getString("dlgAnalysis_msg2"));
		cmbAnModel.addItem(bundle.getString("dlgAnalysis_msg3"));
		cmbAnModel.addItem(bundle.getString("dlgAnalysis_msg4"));
		cmbAnModel.addItem(bundle.getString("dlgAnalysis_msg5"));
		cmbAnModel.addItem(bundle.getString("dlgAnalysis_msg6"));
		cmbAnModel.addItem(bundle.getString("dlgAnalysis_msg7"));
		cmbAnModel.addItem(bundle.getString("dlgAnalysis_msg8"));
		cmbAnModel.addItem(bundle.getString("dlgAnalysis_msg9"));
		cmbAnModel.addItem(bundle.getString("dlgAnalysis_msg1001"));
		cmbAnModel.setPreferredSize(new Dimension(w - 20, 26));
		cmbAnModel.setSelectedIndex(0);
		cmbAnModel.addActionListener(this);
		
		analysisModel = bundle.getString("dlgAnalysis_msg1"); // Plane Frame
		
	    analysisPanel.add(cmbAnModel);
	    
	    return analysisPanel;
    }
    
//  ****************************************************************************    
    
    /**
     * @return panelButtons
     */
    private JPanel getPanelButtons() {
    	Dimension dimButtons = new Dimension(85, 25);
    	
        JPanel panelButtons = new JPanel();
	    this.setDimensionComponent(panelButtons, new Dimension(w, 35));
        panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 3));
        
        btnOk = new JButton(bundle.getString("btnOk"));
        this.setDimensionComponent(btnOk, dimButtons);
        btnOk.addActionListener(this);
        
        btnCancel = new JButton(bundle.getString("btnCancel"));
        this.setDimensionComponent(btnCancel, dimButtons);
        btnCancel.addActionListener(this);
       
        panelButtons.add(btnOk);
        panelButtons.add(btnCancel);
        
    	return panelButtons;
    }   
 	
// ****************************************************************************


    /** {@inheritDoc} */
    public void actionPerformed(ActionEvent e) {
		if (e.getSource() == cmbAnModel) {
			switch (cmbAnModel.getSelectedIndex()) {
				case 0: // Beam
					analysisModel = bundle.getString("dlgAnalysis_msg1");
					anType = 1;
					break;
				case 1: // Plane Frame
					analysisModel = bundle.getString("dlgAnalysis_msg2");
					anType = 1;
					break;
				case 2: // Plane Truss
					analysisModel = bundle.getString("dlgAnalysis_msg3");
					anType = 1;
					break;
				case 3: // Grid
					analysisModel = bundle.getString("dlgAnalysis_msg4");
					anType = 1;
					break;
				case 4: // Space Frame
					analysisModel = bundle.getString("dlgAnalysis_msg5");
					anType = 1;
					break;
				case 5: // Space Truss
					analysisModel = bundle.getString("dlgAnalysis_msg6");
					anType = 1;
					break;
				case 6: // Plane Stress
					analysisModel = bundle.getString("dlgAnalysis_msg7");
					anType = 2;
					break;
				case 7: // Plane Strain
					analysisModel = bundle.getString("dlgAnalysis_msg8");
					anType = 2;
					break;
				case 8: // Axisymmetric
					analysisModel = bundle.getString("dlgAnalysis_msg9");
					anType = 2;
					break;					
				case 9: // Floor (Framed + Plane)
					analysisModel = bundle.getString("dlgAnalysis_msg1001");
					anType = 3;
					break;					
				default:
					break;
			}
		} else if (e.getSource() == btnOk) {
			boolean valid = this.isPossible(anType);
			
			if (valid) {
				this.optionButton = OK_OPTION;
			} else {
				this.optionButton = CANCEL_OPTION;
			}
			this.setVisible(false);
			this.dispose();    		
		} else {
			this.optionButton = CANCEL_OPTION;
			this.setVisible(false);
			this.dispose();
		} 
	}
    
// ****************************************************************************
    
    /**
     * Verify if the analysis model is possible.
     * @param anType The type of analysis model
     * @return validModel
     */
    private boolean isPossible(int anType) {
    	boolean validModel = true;
    	
    	if (anType == 1) { // Only Framed elements
			if (nPlane != 0) {
				validModel = false;
				String msg = bundle.getString("dlgAnalysis_msg99") + analysisModel
						   + bundle.getString("dlgAnalysis_msg100")
						   + bundle.getString("dlgAnalysis_msg102");
				this.showMessage(msg);
			}
		} else if (anType == 2) { // Only Plane elements
			if (nFramed != 0) {
				validModel = false;
				String msg = bundle.getString("dlgAnalysis_msg99") + analysisModel
				   + bundle.getString("dlgAnalysis_msg100")
				   + bundle.getString("dlgAnalysis_msg101");
				this.showMessage(msg);
			}
		} else if (anType == 3) { // Frame + Plane
			if ((nFramed == 0 && nPlane != 0) || (nFramed != 0 && nPlane == 0)) {
				validModel = false;
				String msg = bundle.getString("dlgAnalysis_msg99") + analysisModel
				   		  + bundle.getString("dlgAnalysis_msg103");
				this.showMessage(msg);
			}
		}
    	
    	return validModel;
    }
    
  
// ****************************************************************************	
	
	/**
	 * Shows a message.
	 * @param msg A string.
	 */
	private void showMessage(String msg) {
		frame.getStatusBar().addText(msg);
		JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
	}
	
// ****************************************************************************	
	
	/**
	 * Gets the number of plane elements at the MeshModel.
	 */
	private void makePlaneElemList() {
		String faceType = "";
		MeshPrepModel meshModel = intFrame.getModel();
		PlanarSubdivision plnSub = meshModel.getDataStructure().getPlanarSubdivision();
    	planeElemList  = new ArrayList<Face>();
		
    	ListIterator<Face> itr = plnSub.getFaceList().listIterator();
		while (itr.hasNext()) {
			Face face = itr.next();
			faceType = (String) face.getValue("FACETYPE");
			if (faceType.equals("AREA")) {
				planeElemList.add(face);
			}
		}
	}

// ****************************************************************************	
	
	/**
	 * Gets the number of plane elements at the MeshModel.
	 */
	private void makeFrameElemList() {
		String faceType = "";
		MeshPrepModel meshModel = intFrame.getModel();
		PlanarSubdivision plnSub = meshModel.getDataStructure().getPlanarSubdivision();
    	framedElemList = new ArrayList<Face>();
		
		ListIterator<Face> itr = plnSub.getFaceList().listIterator();
		while (itr.hasNext()) {
			Face face = itr.next();
			faceType = (String) face.getValue("FACETYPE");
			if (faceType.equals("L2") || faceType.equals("L3") || faceType.equals("L4")) {
		    	framedElemList.add(face);
			}
		}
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

	/** 
	 * Returns the analysisModel variable.
	 * @return analysisModel
	 */
	public String getAnalysisModel() {
		return this.analysisModel;
	}

//  ****************************************************************************
}
