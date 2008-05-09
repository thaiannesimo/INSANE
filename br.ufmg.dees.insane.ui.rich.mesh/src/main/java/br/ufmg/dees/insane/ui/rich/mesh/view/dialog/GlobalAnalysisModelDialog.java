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

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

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
 * @version 09/05/2008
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
	private String					gAnModelChoosed;
	private ResourceBundle			bundle;
	private final int 				w;
	private int 					nFramed, nPlane;
	private ArrayList<Face>			framedElemList, planeElemList;
	private ArrayList<String>       analysisModelList;
	private JList 					groupList, analisysModelList;
	private MeshPrepModel		    meshModel;
	

// ****************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceMesh
	 */
	public GlobalAnalysisModelDialog(InternalInterfaceMesh parent) {
		this.intFrame = parent;
		this.frame = (InsaneInterface) intFrame.getOwner();
		this.meshModel = intFrame.getModel();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	this.w = 450;
    	this.init();
    	this.setDimensionComponent(this, new Dimension(w, 390));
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
    	
		MeshAnalysisModel mam = new MeshAnalysisModel(bundle);
		analysisModelList = mam.getAnalysisModelList();
		gAnModelChoosed = analysisModelList.get(0);
		
        container = getContentPane();
        container.add(BorderLayout.NORTH, getAnalysisGroupPanel());
        container.add(BorderLayout.CENTER, getAnalysisTypePanel());
        container.add(BorderLayout.SOUTH, getPanelButtons());
    }
    
//  ****************************************************************************
    
    /** 
     * Returns the loading column 1 panel.
     * @return loadingColumn1Panel
     */
    private JPanel getAnalysisGroupPanel() {
    	Dimension dimGroupPanel     = new Dimension(w, 120);
    	Dimension dimScrollPanel    = new Dimension(w - 20, 90);
    	
    	JPanel anGroupPanel = new JPanel();
    	anGroupPanel.setLayout(new BoxLayout(anGroupPanel, BoxLayout.Y_AXIS));
    	anGroupPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgAnalysis_msg201")));
  		this.setDimensionComponent(anGroupPanel, dimGroupPanel);
  		
  		//----------------------------------------------------------------------
  		String[] analysisTypeOptions = null;
  		
  		if (meshModel.getCombinedElemType().equalsIgnoreCase("FRAMED")) {
  			analysisTypeOptions = new String[2];
  			analysisTypeOptions[0] = bundle.getString("dlgAnalysis_msg202"); // Framed elements
  			analysisTypeOptions[1] = bundle.getString("dlgAnalysis_msg206"); // Unidimensional elements
  			
  		} else if (meshModel.getCombinedElemType().equalsIgnoreCase("PLANE")) {
  			analysisTypeOptions = new String[3];
  			analysisTypeOptions[0] = bundle.getString("dlgAnalysis_msg203"); // Reissner Mindlin plates
  			analysisTypeOptions[1] = bundle.getString("dlgAnalysis_msg204"); // Kirchhoff Plates
  			analysisTypeOptions[2] = bundle.getString("dlgAnalysis_msg205"); // Plane elements
  		} else {
  	  		analysisTypeOptions = new String[1];
  	  		analysisTypeOptions[0] = bundle.getString("dlgAnalysis_msg207"); // Combined elements
  		}

  		groupList = new JList(analysisTypeOptions);
  		groupList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
  		groupList.setSelectedIndex(0);
  		groupList.setVisibleRowCount(6);
  		groupList.setFixedCellHeight(20);
  		groupList.setAutoscrolls(true);
  		groupList.addListSelectionListener(
                new ListSelectionListener() {
             	   public void valueChanged(ListSelectionEvent e) {
             		  updateAnalysisModelList();
 					}
 				});

  		JScrollPane scrollPanel = new JScrollPane(groupList);
  		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
  		scrollPanel.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
  		this.setDimensionComponent(scrollPanel, dimScrollPanel);

  		anGroupPanel.add(scrollPanel);
  		
  		return anGroupPanel;
    }  	
    
//  ****************************************************************************
    
    /** 
     * Returns the loading column 1 panel.
     * @return loadingColumn1Panel
     */
    private JPanel getAnalysisTypePanel() {
    	Dimension dimAnalysisPanel  = new Dimension(w, 190);
    	Dimension dimScrollPanel    = new Dimension(w - 20, 170);
    	
    	JPanel anTypePanel = new JPanel();
    	anTypePanel.setLayout(new BoxLayout(anTypePanel, BoxLayout.Y_AXIS));
    	anTypePanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgAnalysis_msg301")));
  		this.setDimensionComponent(anTypePanel, dimAnalysisPanel);
  		
  		//----------------------------------------------------------------------
  		
  		analisysModelList = new JList();
  		analisysModelList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
  		analisysModelList.setSelectedIndex(0);
  		analisysModelList.setVisibleRowCount(6);
  		analisysModelList.setFixedCellHeight(20);
  		analisysModelList.setAutoscrolls(true);
  		this.updateAnalysisModelList();

  		JScrollPane scrollPanel = new JScrollPane(analisysModelList);
  		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
  		scrollPanel.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
  		this.setDimensionComponent(scrollPanel, dimScrollPanel);

  		anTypePanel.add(scrollPanel);
  		
  		return anTypePanel;
    }  	
    
//  ****************************************************************************
    
    /**
     *  Updates the analysis model list component.
     */
    private void updateAnalysisModelList() {
    	String anTypeId = (String) groupList.getSelectedValue();
    	String[] anModelOptions = null;
    	
    	if (anTypeId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg202"))) { //  Framed elements
      		anModelOptions = new String[8];
      		anModelOptions[0] = analysisModelList.get(0);
      		anModelOptions[1] = analysisModelList.get(1);
      		anModelOptions[2] = analysisModelList.get(2);
      		anModelOptions[3] = analysisModelList.get(3);
      		anModelOptions[4] = analysisModelList.get(4);
      		anModelOptions[5] = analysisModelList.get(5);
      		anModelOptions[6] = analysisModelList.get(9);
      		anModelOptions[7] = analysisModelList.get(10);
      		
    	} else if (anTypeId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg206"))) { // Unidimensional
    		anModelOptions = new String[3];
    		anModelOptions[0] = analysisModelList.get(25);
    		anModelOptions[1] = analysisModelList.get(26);
    		anModelOptions[2] = analysisModelList.get(27);      		
    		
    	} else if (anTypeId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg203"))) { // Reissner Mindlin Plate
      		anModelOptions = new String[6];
      		anModelOptions[0]  = analysisModelList.get(11);
      		anModelOptions[1]  = analysisModelList.get(12);
      		anModelOptions[2]  = analysisModelList.get(13);
      		anModelOptions[3]  = analysisModelList.get(14);
      		anModelOptions[4]  = analysisModelList.get(15);
      		anModelOptions[5]  = analysisModelList.get(16);
      		
    	} else if (anTypeId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg204"))) { // Kirchhoff Plate
      		anModelOptions = new String[8];
      		anModelOptions[0]  = analysisModelList.get(17);
      		anModelOptions[1]  = analysisModelList.get(18);
      		anModelOptions[2]  = analysisModelList.get(19);
      		anModelOptions[3]  = analysisModelList.get(20);
      		anModelOptions[4] = analysisModelList.get(21);
      		anModelOptions[5] = analysisModelList.get(22);
      		anModelOptions[6] = analysisModelList.get(23);
      		anModelOptions[7] = analysisModelList.get(24);      		
    		
    	} else if (anTypeId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg205"))) { // Plane
      		anModelOptions = new String[5];
      		anModelOptions[0] = analysisModelList.get(6);
      		anModelOptions[1] = analysisModelList.get(7);
      		anModelOptions[2] = analysisModelList.get(8);
      		anModelOptions[3] = analysisModelList.get(29);
      		anModelOptions[4] = analysisModelList.get(30);

    	} else if (anTypeId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg207"))) { // Combined elements
    		anModelOptions = new String[3];
    		anModelOptions[0] = analysisModelList.get(31);
    		anModelOptions[1] = analysisModelList.get(32);
    		anModelOptions[2] = analysisModelList.get(33);
    	}
    	
		analisysModelList.setListData(anModelOptions);
		analisysModelList.setSelectedIndex(0);
		analisysModelList.repaint();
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
    		
    		boolean isPossible = false;
    		
      		if (meshModel.getCombinedElemType().equalsIgnoreCase("FRAMED")) {
      			isPossible = this.verifyFramedModel();
      			
      		} else if (meshModel.getCombinedElemType().equalsIgnoreCase("PLANE")) {
      			isPossible = this.verifyPlaneModel();
      			
      		} else {
      			isPossible = this.verifyCombinedModel();
      		}
    		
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
     * Verifies if the framed model has plane elements.
     * @return validModel
     */
    private Boolean verifyFramedModel() {
    	String anTypeId = (String) groupList.getSelectedValue();

		gAnModelChoosed  = (String) analisysModelList.getSelectedValue();
		
    	boolean validModel = true;

    	if ((anTypeId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg202")))    //  Framed elements
    	 || (anTypeId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg206")))) { //  Unidimensional
			if (nPlane != 0) {
				validModel = false;
				
				String msg = bundle.getString("dlgAnalysis_msg99") + gAnModelChoosed
						   + bundle.getString("dlgAnalysis_msg100")
						   + bundle.getString("dlgAnalysis_msg102");
				this.showMessage(msg);
			} else {
				validModel = this.verifyElemShapeInMesh(gAnModelChoosed);
			}
    	}
    	
		return validModel;
    }
    
// ****************************************************************************
    
    /**
     * Verifies if the plane model has framed elements.
     * @return validModel
     */
    private Boolean verifyPlaneModel() {
    	String anTypeId = (String) groupList.getSelectedValue();

		gAnModelChoosed  = (String) analisysModelList.getSelectedValue();
		
    	boolean validModel = true;
    	
    	if ((anTypeId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg203")))    // Reissner Mindlin Plate
    	 || (anTypeId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg204")))) { // Kirchhoff Plate
    		
    		if (nFramed != 0) {
    			validModel = false;
    			
    			String msg = bundle.getString("dlgAnalysis_msg99") + gAnModelChoosed
    			+ bundle.getString("dlgAnalysis_msg100")
    			+ bundle.getString("dlgAnalysis_msg101");
    			this.showMessage(msg);
    		} else {
    			validModel = this.verifyElemShapeInMesh(gAnModelChoosed);
    		}
    		
    	} else if (anTypeId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg205"))) { // Plane elements
			if (nFramed != 0) {
				validModel = false;
				
				String msg = bundle.getString("dlgAnalysis_msg99") + gAnModelChoosed
				   + bundle.getString("dlgAnalysis_msg100")
				   + bundle.getString("dlgAnalysis_msg101");
				this.showMessage(msg);
			}
    	}
    	
		return validModel;
    }    
    
// ****************************************************************************
    
    /**
     * @return validModel
     */
    private Boolean verifyCombinedModel() {
    	String anTypeId = (String) groupList.getSelectedValue();

		gAnModelChoosed = (String) analisysModelList.getSelectedValue();

    	boolean validModel = true;
    	if (nFramed != 0 && nPlane != 0) {
    		if (anTypeId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg207"))) { // Combined elements		
        		validModel = this.verifyElemShapeInMesh(gAnModelChoosed);
        	}
    	}
    	
    	return validModel;
    }
    
// ****************************************************************************	
    
    
    /**
     * Verify if the mesh has the correct element to the plate.
     * @param analysisModel The analysis model selected.
     * @return validPlate
     */
    private Boolean verifyElemShapeInMesh(String analysisModel) {
    	
    	String bestType = "";
    	boolean validPlate = true;

    	//......................................................................
    	// [12] Reissner Mindlin Thin Plate with Reduced Integration
    	// [13] Reissner Mindlin Thin Plate with Seletive Integration
    	// Only Q4, Q8 or Q9
    	if ((analysisModel.equalsIgnoreCase(analysisModelList.get(12)))
    	 || (analysisModel.equalsIgnoreCase(analysisModelList.get(13)))) {
    		int nT3  = this.getPlaneElemWithShapeFunc("T3");
    		int nT6  = this.getPlaneElemWithShapeFunc("T6");
    		int nT10 = this.getPlaneElemWithShapeFunc("T10");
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
    	if (analysisModel.equalsIgnoreCase(analysisModelList.get(14))) {
    		int nT3  = this.getPlaneElemWithShapeFunc("T3");
    		int nT10 = this.getPlaneElemWithShapeFunc("T10");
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
    	if ((analysisModel.equalsIgnoreCase(analysisModelList.get(15)))
    	 || (analysisModel.equalsIgnoreCase(analysisModelList.get(16)))) {
    		int nT3  = this.getPlaneElemWithShapeFunc("T3");
    		int nT6  = this.getPlaneElemWithShapeFunc("T6");
    		int nT10 = this.getPlaneElemWithShapeFunc("T10");
    		int nQ4  = this.getPlaneElemWithShapeFunc("Q4");
    		int nQ8  = this.getPlaneElemWithShapeFunc("Q8");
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
    	if ((analysisModel.equalsIgnoreCase(analysisModelList.get(17)))
    	 || (analysisModel.equalsIgnoreCase(analysisModelList.get(18)))
    	 || (analysisModel.equalsIgnoreCase(analysisModelList.get(19)))
    	 || (analysisModel.equalsIgnoreCase(analysisModelList.get(20)))) {
    		int nT3  = this.getPlaneElemWithShapeFunc("T3");
    		int nT6  = this.getPlaneElemWithShapeFunc("T6");
    		int nT10 = this.getPlaneElemWithShapeFunc("T10");
    		int nQ8  = this.getPlaneElemWithShapeFunc("Q8");
    		int nQ9  = this.getPlaneElemWithShapeFunc("Q9");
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
    	if ((analysisModel.equalsIgnoreCase(analysisModelList.get(21)))
    	 || (analysisModel.equalsIgnoreCase(analysisModelList.get(22)))
    	 || (analysisModel.equalsIgnoreCase(analysisModelList.get(23)))
    	 || (analysisModel.equalsIgnoreCase(analysisModelList.get(24)))) {
    		int nT6  = this.getPlaneElemWithShapeFunc("T6");
    		int nT10 = this.getPlaneElemWithShapeFunc("T10");
    		int nQ4  = this.getPlaneElemWithShapeFunc("Q4");
    		int nQ8  = this.getPlaneElemWithShapeFunc("Q8");
    		int nQ9  = this.getPlaneElemWithShapeFunc("Q9");
    		int sum = nT6 + nT10 + nQ4 + nQ8 + nQ9;
    		
    		if ((sum) != 0) {
    			bestType = "T3";
    			validPlate = false;
    		} else {
    			validPlate = true;
    		}
    	}
    	
    	//......................................................................
    	
    	// [00] Beam
    	// [01] Plane Frame
    	// [02] Plane Truss
    	// [03] Grid
    	// [04] Space Frame
    	// [05] Space Truss
    	// [33] Space Frame + Plane Stress
    	// Only L2
    	if ((analysisModel.equalsIgnoreCase(analysisModelList.get(0)))
    	 || (analysisModel.equalsIgnoreCase(analysisModelList.get(1)))
    	 || (analysisModel.equalsIgnoreCase(analysisModelList.get(2)))
    	 || (analysisModel.equalsIgnoreCase(analysisModelList.get(3)))
    	 || (analysisModel.equalsIgnoreCase(analysisModelList.get(4)))
    	 || (analysisModel.equalsIgnoreCase(analysisModelList.get(5)))
    	 || (analysisModel.equalsIgnoreCase(analysisModelList.get(33)))) {
    		int nL3  = this.getLineElemWithShapeFunc("L3");
    		int nL4  = this.getLineElemWithShapeFunc("L4");
    		int sum = nL3 + nL4;
    		
    		if ((sum) != 0) {
    			bestType = "L2";
    			validPlate = false;
    		} else {
    			validPlate = true;
    		}
    	}    	
    	
    	
    	//......................................................................

    	// [32] Euler Space Frame + Kirchhoff Thin Plate with MZC Element
    	// Only L2
    	if (analysisModel.equalsIgnoreCase(analysisModelList.get(32))) {
    		int nQ4  = this.getPlaneElemWithShapeFunc("Q4");
    		int nL3  = this.getLineElemWithShapeFunc("L3");
    		int nL4  = this.getLineElemWithShapeFunc("L4");
    		int sum = nL3 + nL4 + nQ4;
    		
    		if ((sum) != 0) {
    			bestType = "L2 / Q4";
    			validPlate = false;
    		} else {
    			validPlate = true;
    		}
    	}      	
    	
    	
    	//......................................................................
    	
    	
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
	 * Returns the number of 2D elements in the mesh with a specific shape.
	 * @param sh The String that represents the shape function
	 * @return cont
	 */
	private int getPlaneElemWithShapeFunc(String sh) {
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
	
	
// ****************************************************************************
	
	
	/**
	 * Returns the number of 1D elements in the mesh with a specific shape.
	 * @param sh The String that represents the shape function
	 * @return cont
	 */
	private int getLineElemWithShapeFunc(String sh) {
		int cont = 0;
		String faceType = "";
		MeshPrepModel meshModel = intFrame.getModel();
		PlanarSubdivision plnSub = meshModel.getDataStructure().getPlanarSubdivision();
		
		ListIterator<Face> itr = plnSub.getFaceList().listIterator();
		while (itr.hasNext()) {
			Face face = itr.next();
			faceType = (String) face.getValue("FACETYPE");
			if ((faceType.equals("L3")) || (faceType.equals("L4"))) {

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
	 * Returns a string to identifies the analysis type.
	 * @return the globalAnModelType
	 */
	public String getAnalysisTypeId() {
		return gAnModelChoosed;
	}  

//  ****************************************************************************
}
