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
import br.ufmg.dees.insane.model.prep.mesh.analysis.MeshAnalysisModel;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;

/**
 * An abstract class extending JDialog representing a dialog on screen.
 * @author Ferreira, Reginaldo & Fonseca, Flavio & Pitangueira, Roque
 * @see gui.Interface
 * @since April 2004
 * @version 18/03/2008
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
	private int 					nFramed, nPlane;
	private ArrayList<Face>			framedElemList, planeElemList;
	private ArrayList<String>       analysisModelList;
	

// ****************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceMesh
	 */
	public GlobalAnalysisModelDialog(InternalInterfaceMesh parent) {
		this.intFrame = parent;
		this.frame = (InsaneInterface) intFrame.getOwner();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	this.w = 450;
    	this.init();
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
	    
		MeshAnalysisModel mam = new MeshAnalysisModel(bundle);
		analysisModelList = mam.getAnalysisModelList();
		
		cmbAnModel = new JComboBox();
		for (int i = 0; i < analysisModelList.size(); i++) {
			cmbAnModel.addItem(analysisModelList.get(i));
		}
		cmbAnModel.setPreferredSize(new Dimension(w - 20, 26));
		cmbAnModel.setSelectedIndex(0);
		cmbAnModel.setMaximumRowCount(15);

		analysisModel = analysisModelList.get(0);
		
	    analysisPanel.add(cmbAnModel);
	    
	    return analysisPanel;
    }
    
//  ****************************************************************************    
    
    /**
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
        
        btnCancel = new JButton(bundle.getString("btnCancel"));
        this.setDimensionComponent(btnCancel, dimButtons);
        btnCancel.addActionListener(this);
       
        panelButtons.add(btnOk);
        panelButtons.add(btnCancel);
        
    	return panelButtons;
    }   
 	
// ****************************************************************************
    
// Analysis Model List    
// [00] Beam
// [01] Plane Frame
// [02] Plane Truss
// [03] Grid
// [04] Space Frame
// [05] Space Truss
// [06] Plane Stress
// [07] Plane Strain
// [08] Axisymmetric
// [09] Euler Space Frame
// [10] Timoshenko Space Frame
// [11] Reissner Mindlin Thick Plate
// [12] Reissner Mindlin Thin Plate with Reduced Integration
// [13] Reissner Mindlin Thin Plate with Seletive Integration
// [14] Reissner Mindlin Thin Plate with Substitutive Shear Strain
// [15] Reissner Mindlin Heterosis Thin Plate with Reduced Integration
// [16] Reissner Mindlin Heterosis Thin Plate with Substitutive Integration
// [17] Kirchhoff MZC Thin Plate with Numeric Integration
// [18] Kirchhoff MZC Thin Plate with Analytic Integration
// [19] Kirchhoff BFS Thin Plate with Numeric Integration
// [20] Kirchhoff BFS Thin Plate with Analytic Integration
// [21] Kirchhoff CKZ Thin Plate with Numeric Integration
// [22] Kirchhoff CKZ Thin Plate with Analytic Integration
// [23] Kirchhoff Cowper Thin Plate with Numeric Integration
// [24] Kirchhoff Cowper Thin Plate with Analytic Integration   
// [25] 1D Straight Line
// [26] 2D Straight Line
// [27] 3D Straight Line
// [28] Solid
// [29] Micropolar Continua Plane Stress
// [30] Micropolar Continua Plane Strain
// [101] Framed + Plane

    /** {@inheritDoc} */
    public void actionPerformed(ActionEvent e) {
		
    	if (e.getSource() == btnOk) {
    		
    		boolean isPossible = this.verifyChoose();
    		
    		if (isPossible) {
    			this.optionButton = OK_OPTION;
    			this.setVisible(false);
    			this.dispose(); 
    		} else {
    			this.optionButton = CANCEL_OPTION;
    			this.setVisible(true);
    		}
   	
    	} else {
			this.optionButton = CANCEL_OPTION;
			this.setVisible(false);
			this.dispose();
		} 
	}
    
// ****************************************************************************
    
    /**
     * @return validModel
     */
    private Boolean verifyChoose() {
    	int analysisGroup = 1;
		int sel = cmbAnModel.getSelectedIndex();
		analysisModel = analysisModelList.get(sel);
		
		if ((sel == 0) || (sel == 1) || (sel == 2) || (sel == 3) 
		 || (sel == 4) || (sel == 5) || (sel == 9) || (sel == 10) 
		 || (sel == 25) || (sel == 26) || (sel == 27)) {
			 analysisGroup = 1; // Only Framed elements
			
		} else if ((sel == 6)  || (sel == 7)  || (sel == 8)  || (sel == 11)
			    || (sel == 12) || (sel == 13) || (sel == 14) || (sel == 15)
			    || (sel == 16) || (sel == 17) || (sel == 18) || (sel == 19)
			    || (sel == 20) || (sel == 21) || (sel == 22) || (sel == 23)
			    || (sel == 24) || (sel == 28) || (sel == 29) || (sel == 30)) {
			    analysisGroup = 2; // Only Plane elements
			
		} else if (sel == 31) {
			analysisGroup = 3; // Frame + Plane
		}
		
    	boolean validModel = true;
    	
    	if (analysisGroup == 1) { // Only Framed elements
			if (nPlane != 0) {
				validModel = false;
				String msg = bundle.getString("dlgAnalysis_msg99") + analysisModel
						   + bundle.getString("dlgAnalysis_msg100")
						   + bundle.getString("dlgAnalysis_msg102");
				this.showMessage(msg);
			}
		
    	} else if (analysisGroup == 2) { // Only Plane elements
			if (nFramed != 0) {
				validModel = false;
				String msg = bundle.getString("dlgAnalysis_msg99") + analysisModel
				   + bundle.getString("dlgAnalysis_msg100")
				   + bundle.getString("dlgAnalysis_msg101");
				this.showMessage(msg);
			} else {
				validModel = this.verifyElemShapeInMesh(sel);
			}
		
    	} else if (analysisGroup == 3) { // Frame + Plane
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
     * Verify if the mesh has the correct element to the plate.
     * @param sel The analysis model selected.
     * @return validPlate
     */
    private Boolean verifyElemShapeInMesh(int sel) {
    	
    	String bestType = "";
    	boolean validPlate = true;

    	//......................................................................
    	// [12] Reissner Mindlin Thin Plate with Reduced Integration
    	// [13] Reissner Mindlin Thin Plate with Seletive Integration
    	// Only Q4, Q8 or Q9
    	if ((sel == 12) || (sel == 13)) {
    		int nT3  = this.getElemWithShapeFunc("T3");
    		int nT6  = this.getElemWithShapeFunc("T6");
    		int nT10 = this.getElemWithShapeFunc("T10");
    		int sum = nT3 + nT6 + nT10;
   
    		if ((sum) != 0) {
    			bestType = "Q4  /  Q8  /  Q9";
    			validPlate = false;
    		} else {
    			validPlate = true;
    		}
    	}
    	
    	
    	//......................................................................
    	// [14] Reissner Mindlin Thin Plate with Substitutive Shear Strain
    	// Only Q4, Q8, Q9 or T6
    	if (sel == 14) {
    		int nT3  = this.getElemWithShapeFunc("T3");
    		int nT10 = this.getElemWithShapeFunc("T10");
    		int sum = nT3 + nT10;
    		
    		if ((sum) != 0) {
    			bestType = "T6  / Q4  /  Q8  /  Q9";
    			validPlate = false;
    		} else {
    			validPlate = true;
    		}
    	}
    	
    	
    	//......................................................................
    	// [15] Reissner Mindlin Heterosis Thin Plate with Reduced Integration
    	// [16] Reissner Mindlin Heterosis Thin Plate with Substitutive Integration
    	// Only Q9
    	if ((sel == 15) || (sel == 16)) {
    		int nT3  = this.getElemWithShapeFunc("T3");
    		int nT6  = this.getElemWithShapeFunc("T6");
    		int nT10 = this.getElemWithShapeFunc("T10");
    		int nQ4  = this.getElemWithShapeFunc("Q4");
    		int nQ8  = this.getElemWithShapeFunc("Q8");
    		int sum = nT3 + nT6 + nT10 + nQ4 + nQ8;
    		
    		if ((sum) != 0) {
    			bestType = "Q9";
    			validPlate = false;
    		} else {
    			validPlate = true;
    		}
    	}
    	
    	
    	//......................................................................
    	
    	// [17] Kirchhoff MZC Thin Plate with Numeric Integration
    	// [18] Kirchhoff MZC Thin Plate with Analytic Integration
    	// [19] Kirchhoff BFS Thin Plate with Numeric Integration
    	// [20] Kirchhoff BFS Thin Plate with Analytic Integration
    	// Only Q4
    	if ((sel == 17) || (sel == 18) || (sel == 19) || (sel == 20)) {
    		int nT3  = this.getElemWithShapeFunc("T3");
    		int nT6  = this.getElemWithShapeFunc("T6");
    		int nT10 = this.getElemWithShapeFunc("T10");
    		int nQ8  = this.getElemWithShapeFunc("Q8");
    		int nQ9  = this.getElemWithShapeFunc("Q9");
    		int sum = nT3 + nT6 + nT10 + nQ8 + nQ9;
    		
    		if ((sum) != 0) {
    			bestType = "Q4";
    			validPlate = false;
    		} else {
    			validPlate = true;
    		}
    	}
    	
    	//......................................................................
    	
    	// [21] Kirchhoff CKZ Thin Plate with Numeric Integration
    	// [22] Kirchhoff CKZ Thin Plate with Analytic Integration
    	// [23] Kirchhoff Cowper Thin Plate with Numeric Integration
    	// [24] Kirchhoff Cowper Thin Plate with Analytic Integration  
    	// Only T3
    	if ((sel == 21) || (sel == 22) || (sel == 23) || (sel == 24)) {
    		int nT6  = this.getElemWithShapeFunc("T6");
    		int nT10 = this.getElemWithShapeFunc("T10");
    		int nQ4  = this.getElemWithShapeFunc("Q4");
    		int nQ8  = this.getElemWithShapeFunc("Q8");
    		int nQ9  = this.getElemWithShapeFunc("Q9");
    		int sum = nT6 + nT10 + nQ4 + nQ8 + nQ9;
    		
    		if ((sum) != 0) {
    			bestType = "T3";
    			validPlate = false;
    		} else {
    			validPlate = true;
    		}
    	}
    	
    	if (!validPlate) {
			String msg = bundle.getString("dlgAnalysis_msg104")
			           + bundle.getString("dlgAnalysis_msg105") + bestType;
			this.showMessage(msg);
    	}

    	return validPlate;
    }

// ****************************************************************************	
	
	/**
	 * Shows a message.
	 * @param msg A string.
	 */
	private void showMessage(String msg) {
		frame.getStatusBar().addText(msg);
		JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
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
	
// ****************************************************************************
	
	
	/**
	 * Returns the number of elements in the mesh with a specific shape.
	 * @param sh The String that represents the shape function
	 * @return cont
	 */
	private int getElemWithShapeFunc(String sh) {
		int cont = 0;
		String faceType = "";
		MeshPrepModel meshModel = intFrame.getModel();
		PlanarSubdivision plnSub = meshModel.getDataStructure().getPlanarSubdivision();
		
		ListIterator<Face> itr = plnSub.getFaceList().listIterator();
		while (itr.hasNext()) {
			Face face = itr.next();
			faceType = (String) face.getValue("FACETYPE");
			if (faceType.equals("AREA")) {

				String shapeTxt = (String) face.getValue("SHAPE");
				if (shapeTxt.equals(sh)) {
					cont++;
				}
			}
		}
		return cont;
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
