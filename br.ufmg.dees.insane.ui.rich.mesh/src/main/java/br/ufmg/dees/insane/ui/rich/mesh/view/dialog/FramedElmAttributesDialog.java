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
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshInitialEquivalentNodalLoad;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoading;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;

/**
 * This is a dialog to set framed element attributes.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 20/02/2008
 * @version 08/03/2008
 */
public class FramedElmAttributesDialog extends JDialog implements ActionListener {

	private static final long		serialVersionUID	= 1L;
	public static final int			OK_OPTION			= 0;
	public static final int			CANCEL_OPTION		= 1;
	
	private int						optionButton		= CANCEL_OPTION;
	private JButton					btnCancel, btnOk;
	private InternalInterfaceMesh	intFrame;
	private ResourceBundle			bundle;
	private MeshPrepModel			meshModel;
	private ArrayList<Face>			elemList;
	private Face					firstElem;
	private int						w, htab;
	private Container				container;
	private NumberFormat			nf;

	private String					analysisType;

	private JTextField				txtfTs, txtfTn, txtfTi;
	private double					ts, tn, ti;

	private JTextField				eqFx1Field, eqFy1Field, eqFz1Field;
	private JTextField				eqMx1Field, eqMy1Field, eqMz1Field;
	private JTextField				eqFx2Field, eqFy2Field, eqFz2Field;
	private JTextField				eqMx2Field, eqMy2Field, eqMz2Field;
	private double					eqFx1, eqFy1, eqFz1, eqMx1, eqMy1, eqMz1;
	private double					eqFx2, eqFy2, eqFz2, eqMx2, eqMy2, eqMz2;

	private JTextField				psDx1Field, psDy1Field, psDz1Field;
	private JTextField				psRx1Field, psRy1Field, psRz1Field;
	private JTextField				psDx2Field, psDy2Field, psDz2Field;
	private JTextField				psRx2Field, psRy2Field, psRz2Field;
	private double					psDx1, psDy1, psDz1, psRx1, psRy1, psRz1;
	private double					psDx2, psDy2, psDz2, psRx2, psRy2, psRz2;

	private JCheckBox				endReleaseLdx1, endReleaseLdy1, endReleaseLdz1;
	private JCheckBox				endReleaseLrx1, endReleaseLry1, endReleaseLrz1;
	private JCheckBox				endReleaseLdx2, endReleaseLdy2, endReleaseLdz2;
	private JCheckBox				endReleaseLrx2, endReleaseLry2, endReleaseLrz2;

	private JTabbedPane				tabbedPane;
	private JComboBox				cmbLoadingTemp, cmbLoadingIniEqNL;

// *****************************************************************************

	/**
	 * The default constructor.
	 * @param parent the active InternalInterfaceMesh.
	 * @param elementList the ArrayList of selected elements.
	 */
	public FramedElmAttributesDialog(InternalInterfaceMesh parent, ArrayList<Face> elementList) {
		this.intFrame = parent;
		this.elemList = elementList;
		this.firstElem = elementList.get(0);
		this.meshModel = intFrame.getController().getMeshModel();
		this.analysisType = meshModel.getGlobalAnalysisModel();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		this.w = 360;
		this.htab = 395;
		init();
		this.setTitle(bundle.getString("dlgFramedAttr_msg0"));
		this.setDimensionComponent(this, new Dimension(w, 490));
		this.setLocationRelativeTo((InsaneInterface) intFrame.getOwner());
		this.setResizable(false);
		this.setModal(true);
		this.validate();
	}

// ****************************************************************************

	/** Initializes the components of the dialog. */
	public void init() {
		tabbedPane = new JTabbedPane();
		this.setDimensionComponent(tabbedPane, new Dimension(320, 420));
		tabbedPane.add(bundle.getString("cmdElemAttributes_msg11"), getTabTemperature());
		tabbedPane.add(bundle.getString("cmdElemAttributes_msg14"), getTabEqNodalForces());
		tabbedPane.add(bundle.getString("cmdElemAttributes_msg12"), getTabEndReleases());
		tabbedPane.add(bundle.getString("cmdElemAttributes_msg13"), getTabPreStrains());

		nf = (DecimalFormat) NumberFormat.getNumberInstance(Locale.UK);
		nf.setMaximumFractionDigits(3);
		nf.setMinimumFractionDigits(3);
		
		this.updateFields();

		container = getContentPane();
		container.add(BorderLayout.CENTER, tabbedPane);
		container.add(BorderLayout.SOUTH, this.getPanelButtons());
	}
	
	// ****************************************************************************

	/** Initializes all fields. */
	private void updateFields() {
		boolean[] enableKey     = new boolean[6];
		
		if (analysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg1"))) { // Beam
			enableKey[0] = false;
			enableKey[1] = true;
			enableKey[2] = false;
			enableKey[3] = false;
			enableKey[4] = false;
			enableKey[5] = true;
		} else if (analysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg2"))) { // Plane Frame
			enableKey[0] = true;
			enableKey[1] = true;
			enableKey[2] = false;
			enableKey[3] = false;
			enableKey[4] = false;
			enableKey[5] = true;
		} else if (analysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg3"))) { // Plane Truss
			enableKey[0] = true;
			enableKey[1] = true;
			enableKey[2] = false;
			enableKey[3] = false;
			enableKey[4] = false;
			enableKey[5] = false;
		} else if (analysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg4"))) { // Grid
			enableKey[0] = false;
			enableKey[1] = true;
			enableKey[2] = false;
			enableKey[3] = true;
			enableKey[4] = false;
			enableKey[5] = true;
		} else if (analysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg5"))) { // Space Frame
			enableKey[0] = true;
			enableKey[1] = true;
			enableKey[2] = true;
			enableKey[3] = true;
			enableKey[4] = true;
			enableKey[5] = true;
		} else if (analysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg6"))) { // Space Truss
			enableKey[0] = true;
			enableKey[1] = true;
			enableKey[2] = true;
			enableKey[3] = false;
			enableKey[4] = false;
			enableKey[5] = false;
		} else {
			enableKey[0] = false;
			enableKey[1] = false;
			enableKey[2] = false;
			enableKey[3] = false;
			enableKey[4] = false;
			enableKey[5] = false;
		}
		
		//......................................................................
		
		endReleaseLdx1.setEnabled(enableKey[0]);
		endReleaseLdy1.setEnabled(enableKey[1]);
		endReleaseLdz1.setEnabled(enableKey[2]);
		endReleaseLrx1.setEnabled(enableKey[3]);
		endReleaseLry1.setEnabled(enableKey[4]);
		endReleaseLrz1.setEnabled(enableKey[5]);
		
		endReleaseLdx2.setEnabled(enableKey[0]);
		endReleaseLdy2.setEnabled(enableKey[1]);
		endReleaseLdz2.setEnabled(enableKey[2]);
		endReleaseLrx2.setEnabled(enableKey[3]);
		endReleaseLry2.setEnabled(enableKey[4]);
		endReleaseLrz2.setEnabled(enableKey[5]);
		
		BooleanPointValues bpvNoI = (BooleanPointValues) firstElem.getValue("ENDRELEASE-I");
		if (bpvNoI != null) {
			endReleaseLdx1.setSelected(bpvNoI.getBooleanPointValue(0));
			endReleaseLdy1.setSelected(bpvNoI.getBooleanPointValue(1));
			endReleaseLdz1.setSelected(bpvNoI.getBooleanPointValue(2));
			endReleaseLrx1.setSelected(bpvNoI.getBooleanPointValue(3));
			endReleaseLry1.setSelected(bpvNoI.getBooleanPointValue(4));
			endReleaseLrz1.setSelected(bpvNoI.getBooleanPointValue(5));
		} else {
			endReleaseLdx1.setSelected(false);
			endReleaseLdy1.setSelected(false);
			endReleaseLdz1.setSelected(false);
			endReleaseLrx1.setSelected(false);
			endReleaseLry1.setSelected(false);
			endReleaseLrz1.setSelected(false);
		}
		
		BooleanPointValues bpvNoJ = (BooleanPointValues) firstElem.getValue("ENDRELEASE-J");
		if (bpvNoJ != null) {
			endReleaseLdx2.setSelected(bpvNoJ.getBooleanPointValue(0));
			endReleaseLdy2.setSelected(bpvNoJ.getBooleanPointValue(1));
			endReleaseLdz2.setSelected(bpvNoJ.getBooleanPointValue(2));
			endReleaseLrx2.setSelected(bpvNoJ.getBooleanPointValue(3));
			endReleaseLry2.setSelected(bpvNoJ.getBooleanPointValue(4));
			endReleaseLrz2.setSelected(bpvNoJ.getBooleanPointValue(5));
		} else {
			endReleaseLdx2.setSelected(false);
			endReleaseLdy2.setSelected(false);
			endReleaseLdz2.setSelected(false);
			endReleaseLrx2.setSelected(false);
			endReleaseLry2.setSelected(false);
			endReleaseLrz2.setSelected(false);
		}
			
		
		//......................................................................
		
		psDx1Field.setEnabled(enableKey[0]);
		psDy1Field.setEnabled(enableKey[1]);
		psDz1Field.setEnabled(enableKey[2]);
		psRx1Field.setEnabled(enableKey[3]);
		psRy1Field.setEnabled(enableKey[4]);
		psRz1Field.setEnabled(enableKey[5]);
		
		psDx2Field.setEnabled(enableKey[0]);
		psDy2Field.setEnabled(enableKey[1]);
		psDz2Field.setEnabled(enableKey[2]);
		psRx2Field.setEnabled(enableKey[3]);
		psRy2Field.setEnabled(enableKey[4]);
		psRz2Field.setEnabled(enableKey[5]);
		
		DoublePointValues dpvPSNoI = (DoublePointValues) firstElem.getValue("PRE-DISPLACEMENTS-I");
		if (dpvPSNoI != null) {
			psDx1Field.setText(nf.format(dpvPSNoI.getDoublePointValue(0)));
			psDy1Field.setText(nf.format(dpvPSNoI.getDoublePointValue(1)));
			psDz1Field.setText(nf.format(dpvPSNoI.getDoublePointValue(2)));
			psRx1Field.setText(nf.format(dpvPSNoI.getDoublePointValue(3)));
			psRy1Field.setText(nf.format(dpvPSNoI.getDoublePointValue(4)));
			psRz1Field.setText(nf.format(dpvPSNoI.getDoublePointValue(5)));
		} else {
			psDx1Field.setText(nf.format(0.0));
			psDy1Field.setText(nf.format(0.0));
			psDz1Field.setText(nf.format(0.0));
			psRx1Field.setText(nf.format(0.0));
			psRy1Field.setText(nf.format(0.0));
			psRz1Field.setText(nf.format(0.0));
		}
		DoublePointValues dpvPSNoJ = (DoublePointValues) firstElem.getValue("PRE-DISPLACEMENTS-J");
		if (dpvPSNoJ != null) {
			psDx2Field.setText(nf.format(dpvPSNoJ.getDoublePointValue(0)));
			psDy2Field.setText(nf.format(dpvPSNoJ.getDoublePointValue(1)));
			psDz2Field.setText(nf.format(dpvPSNoJ.getDoublePointValue(2)));
			psRx2Field.setText(nf.format(dpvPSNoJ.getDoublePointValue(3)));
			psRy2Field.setText(nf.format(dpvPSNoJ.getDoublePointValue(4)));
			psRz2Field.setText(nf.format(dpvPSNoJ.getDoublePointValue(5)));
		} else {
			psDx2Field.setText(nf.format(0.0));
			psDy2Field.setText(nf.format(0.0));
			psDz2Field.setText(nf.format(0.0));
			psRx2Field.setText(nf.format(0.0));
			psRy2Field.setText(nf.format(0.0));
			psRz2Field.setText(nf.format(0.0));
		}

		
		//......................................................................
		
		eqFx1Field.setEnabled(enableKey[0]);
		eqFy1Field.setEnabled(enableKey[1]);
		eqFz1Field.setEnabled(enableKey[2]);
		eqMx1Field.setEnabled(enableKey[3]);
		eqMy1Field.setEnabled(enableKey[4]);
		eqMz1Field.setEnabled(enableKey[5]);
		
		eqFx2Field.setEnabled(enableKey[0]);
		eqFy2Field.setEnabled(enableKey[1]);
		eqFz2Field.setEnabled(enableKey[2]);
		eqMx2Field.setEnabled(enableKey[3]);
		eqMy2Field.setEnabled(enableKey[4]);
		eqMz2Field.setEnabled(enableKey[5]);
		
		ArrayList<MeshLoading> loadings = meshModel.getLoadingList();
		
		if (!loadings.isEmpty()) {
			
			MeshLoading loadingIniEqNL = loadings.get(0);
			ArrayList<MeshInitialEquivalentNodalLoad> eqnList = loadingIniEqNL.getIniEqNodalLoad();
			
			for (int i = 0; i < eqnList.size(); i++) {
				String elId = eqnList.get(i).getElement();
				
				if (elId.equalsIgnoreCase(firstElem.getId())) {
					
					if (!eqnList.isEmpty()) {
						DoublePointValues dpv1 = eqnList.get(i).getLoads();
						eqFx1Field.setText(nf.format(dpv1.getDoublePointValue(0)));
						eqFy1Field.setText(nf.format(dpv1.getDoublePointValue(1)));
						eqFz1Field.setText(nf.format(dpv1.getDoublePointValue(2)));
						eqMx1Field.setText(nf.format(dpv1.getDoublePointValue(3)));
						eqMy1Field.setText(nf.format(dpv1.getDoublePointValue(4)));
						eqMz1Field.setText(nf.format(dpv1.getDoublePointValue(5)));
						
						DoublePointValues dpv2 = eqnList.get(i + 1).getLoads();
						eqFx2Field.setText(nf.format(dpv2.getDoublePointValue(0)));
						eqFy2Field.setText(nf.format(dpv2.getDoublePointValue(1)));
						eqFz2Field.setText(nf.format(dpv2.getDoublePointValue(2)));
						eqMx2Field.setText(nf.format(dpv2.getDoublePointValue(3)));
						eqMy2Field.setText(nf.format(dpv2.getDoublePointValue(4)));
						eqMz2Field.setText(nf.format(dpv2.getDoublePointValue(5)));
					}
				return;
				}
			}
		} else {
			eqFx1Field.setText(nf.format(0.0));
			eqFy1Field.setText(nf.format(0.0));
			eqFz1Field.setText(nf.format(0.0));
			eqMx1Field.setText(nf.format(0.0));
			eqMy1Field.setText(nf.format(0.0));
			eqMz1Field.setText(nf.format(0.0));
			
			eqFx2Field.setText(nf.format(0.0));
			eqFy2Field.setText(nf.format(0.0));
			eqFz2Field.setText(nf.format(0.0));
			eqMx2Field.setText(nf.format(0.0));
			eqMy2Field.setText(nf.format(0.0));
			eqMz2Field.setText(nf.format(0.0));	
		}

		//......................................................................

		if (loadings.isEmpty()) {
			txtfTs.setEnabled(false);
			txtfTn.setEnabled(false);
			txtfTi.setEnabled(false);
		} else {
			txtfTs.setEnabled(true);
			txtfTn.setEnabled(true);
			txtfTi.setEnabled(true);
			
			MeshLoading loadingTemp = loadings.get(0);
			DoublePointValues dpvT = loadingTemp.getElmThermalLoad(firstElem.getId());
			if (dpvT != null) {
				txtfTs.setText(nf.format(dpvT.getDoublePointValue(0)));
				txtfTn.setText(nf.format(dpvT.getDoublePointValue(1)));
				txtfTi.setText(nf.format(dpvT.getDoublePointValue(2)));
			} else {
				txtfTs.setText(nf.format(0.0));
				txtfTn.setText(nf.format(0.0));
				txtfTi.setText(nf.format(0.0));
			}
		}
	}
		
// ****************************************************************************

	/** 
	 * Returns the [ Temperature changes ] tab. 
	 * @return panel
	 */
	private JPanel getTabTemperature() {
		Dimension	dimPanelC1	= new Dimension(250, 105);
		Dimension	dimPanelC2	= new Dimension(80, 105);
		Dimension	dimLbl		= new Dimension(230, 20);
		Dimension	dimTxtf		= new Dimension(60, 20);
		
		JPanel panelTemp = new JPanel();
		panelTemp.setLayout(new BoxLayout(panelTemp, BoxLayout.Y_AXIS));
		this.setDimensionComponent(panelTemp, new Dimension(w, htab));
		
		//......................................................................
		
		JPanel loadingPanel = new JPanel();
		loadingPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgFramedAttr_msg7")));
		loadingPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 5));
		this.setDimensionComponent(loadingPanel, new Dimension(w - 20, 60));
		
		cmbLoadingTemp = new JComboBox();
		cmbLoadingTemp.setPreferredSize(new Dimension(w - 40, 25));
		for (int i = 0; i < meshModel.getLoadingList().size(); i++) {
			MeshLoading loading = meshModel.getLoadingList().get(i);
			cmbLoadingTemp.addItem(loading.getLabel());
		}
		cmbLoadingTemp.setSelectedIndex(0);
		cmbLoadingTemp.addActionListener(this);
		loadingPanel.add(cmbLoadingTemp);

		//......................................................................
		
		JPanel imagePanel = new JPanel();
        imagePanel.setLayout(new GridLayout(1, 1, 2, 2));
        imagePanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgFramedAttr_msg6")));
        this.setDimensionComponent(imagePanel, new Dimension(w - 20, 130));
        imagePanel.add(new JLabel(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/TempChange100.gif"))));
		
        //......................................................................
		
        JPanel panelTempValues = new JPanel();
        panelTempValues.setLayout(new BoxLayout(panelTempValues, BoxLayout.X_AXIS));
        panelTempValues.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgFramedAttr_msg8")));
		this.setDimensionComponent(panelTempValues, new Dimension(w - 20, 140));

		FlowLayout flow1;
		flow1 = new FlowLayout();
		flow1.setAlignment(FlowLayout.LEFT);
		flow1.setHgap(10);
		flow1.setVgap(10);
		
		JLabel lblTs = new JLabel(bundle.getString("dlgFramedAttr_msg1"));
		this.setDimensionComponent(lblTs, dimLbl);
		
		txtfTs = new JTextField("0.000");
		this.setDimensionComponent(txtfTs, dimTxtf);
		
		JLabel lblTn = new JLabel(bundle.getString("dlgFramedAttr_msg2"));
		this.setDimensionComponent(lblTn, dimLbl);
		
		txtfTn = new JTextField("0.000");
		this.setDimensionComponent(txtfTn, dimTxtf);
		
		JLabel lblTi = new JLabel(bundle.getString("dlgFramedAttr_msg3"));
		this.setDimensionComponent(lblTi, dimLbl);
		
		txtfTi = new JTextField("0.000");
		this.setDimensionComponent(txtfTi, dimTxtf);

		JPanel panelC1 = new JPanel();
		panelC1.setLayout(flow1);
		this.setDimensionComponent(panelC1, dimPanelC1);
		panelC1.add(lblTs);
		panelC1.add(lblTn);
		panelC1.add(lblTi);

		JPanel panelC2 = new JPanel();
		panelC2.setLayout(flow1);	
		this.setDimensionComponent(panelC2, dimPanelC2);
		panelC2.add(txtfTs);
		panelC2.add(txtfTn);
		panelC2.add(txtfTi);

		
		panelTempValues.add(panelC1);
		panelTempValues.add(panelC2);
		
		panelTemp.add(imagePanel);
		panelTemp.add(loadingPanel);
		panelTemp.add(panelTempValues);

		return panelTemp;
	}	
	
	
// ****************************************************************************

	/** 
	 * Returns the [ endReleases at extremities ] tab.  
	 * @return panelendRelease
	 */
	private JPanel getTabEndReleases() {
		
		Dimension	dimPanelLine = new Dimension(w - 40, 35);
		
		JPanel panelendRelease = new JPanel();
		panelendRelease.setLayout(new BoxLayout(panelendRelease, BoxLayout.Y_AXIS));
		this.setDimensionComponent(panelendRelease, new Dimension(w, htab));

		//......................................................................
        
		JPanel imagePanel = new JPanel();
        imagePanel.setLayout(new GridLayout(1, 1, 2, 2));
        imagePanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgFramedAttr_msg6")));
        this.setDimensionComponent(imagePanel, new Dimension(w - 20, 105));
        imagePanel.add(new JLabel(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Liberation100.gif"))));
		
		JPanel panelA = new JPanel();
		panelA.setLayout(new BoxLayout(panelA, BoxLayout.Y_AXIS));
		panelA.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgFramedAttr_msg4")));
		this.setDimensionComponent(panelA, new Dimension(w - 20, 105));
		
		JPanel panelB = new JPanel();
		panelB.setLayout(new BoxLayout(panelB, BoxLayout.Y_AXIS));
		panelB.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgFramedAttr_msg5")));
		this.setDimensionComponent(panelB, new Dimension(w - 20, 105));
		
		
		FlowLayout flow1;
		flow1 = new FlowLayout();
		flow1.setAlignment(FlowLayout.CENTER);
		flow1.setHgap(50);
		flow1.setVgap(10);
		
		endReleaseLdx1	= new JCheckBox("Dx");
		endReleaseLdy1	= new JCheckBox("Dy");
		endReleaseLdz1	= new JCheckBox("Dz");
		endReleaseLrx1	= new JCheckBox("Rx");
		endReleaseLry1	= new JCheckBox("Ry");
		endReleaseLrz1	= new JCheckBox("Rz");
		
		endReleaseLdx2	= new JCheckBox("Dx");
		endReleaseLdy2	= new JCheckBox("Dy");
		endReleaseLdz2	= new JCheckBox("Dz");
		endReleaseLrx2	= new JCheckBox("Rx");
		endReleaseLry2	= new JCheckBox("Ry");
		endReleaseLrz2	= new JCheckBox("Rz");
		
		
		JPanel panelAL1 = new JPanel();
		panelAL1.setLayout(flow1);
		this.setDimensionComponent(panelAL1, dimPanelLine);
		panelAL1.add(endReleaseLdx1);
		panelAL1.add(endReleaseLdy1);
		panelAL1.add(endReleaseLdz1);

		JPanel panelAL2 = new JPanel();
		panelAL2.setLayout(flow1);
		this.setDimensionComponent(panelAL2, dimPanelLine);
		panelAL2.add(endReleaseLrx1);
		panelAL2.add(endReleaseLry1);
		panelAL2.add(endReleaseLrz1);

		panelA.add(panelAL1);
		panelA.add(panelAL2);
		
		//......................................................................
		
		JPanel panelBL1 = new JPanel();
		panelBL1.setLayout(flow1);
		this.setDimensionComponent(panelBL1, dimPanelLine);
		panelBL1.add(endReleaseLdx2);
		panelBL1.add(endReleaseLdy2);
		panelBL1.add(endReleaseLdz2);

		JPanel panelBL2 = new JPanel();
		panelBL2.setLayout(flow1);
		this.setDimensionComponent(panelBL2, dimPanelLine);

		panelBL2.add(endReleaseLrx2);
		panelBL2.add(endReleaseLry2);
		panelBL2.add(endReleaseLrz2);
		panelB.add(panelBL1);
		panelB.add(panelBL2);
		
		//......................................................................
		
		panelendRelease.add(imagePanel);
		panelendRelease.add(panelA);
		panelendRelease.add(panelB);

		return panelendRelease;
	}		
	
// ****************************************************************************

	/** 
	 * Returns the [ Pre-Strains ] tab. 
	 * @return panel
	 */
	private JPanel getTabPreStrains() {

		Dimension	dimPanelLine = new Dimension(w - 40, 35);
		Dimension	dimTxtf		 = new Dimension(60, 20);
		
		JPanel panelPreStrain = new JPanel();
		panelPreStrain.setLayout(new BoxLayout(panelPreStrain, BoxLayout.Y_AXIS));
		this.setDimensionComponent(panelPreStrain, new Dimension(w, htab));

		//......................................................................
		
        JPanel imagePanel = new JPanel();
        imagePanel.setLayout(new GridLayout(1, 1, 2, 2));
        imagePanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgFramedAttr_msg6")));
        this.setDimensionComponent(imagePanel, new Dimension(w - 20, 105));
        imagePanel.add(new JLabel(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PreStrains100.gif"))));
		
		JPanel panelA = new JPanel();
		panelA.setLayout(new BoxLayout(panelA, BoxLayout.Y_AXIS));
		panelA.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgFramedAttr_msg4")));
		this.setDimensionComponent(panelA, new Dimension(w - 20, 105));
		
		JPanel panelB = new JPanel();
		panelB.setLayout(new BoxLayout(panelB, BoxLayout.Y_AXIS));
		panelB.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgFramedAttr_msg5")));
		this.setDimensionComponent(panelB, new Dimension(w - 20, 105));
		
		FlowLayout flow1;
		flow1 = new FlowLayout();
		flow1.setAlignment(FlowLayout.CENTER);
		flow1.setHgap(10);
		flow1.setVgap(10);

		psDx1Field = new JTextField("0");
		this.setDimensionComponent(psDx1Field, dimTxtf);
		
		psDy1Field = new JTextField("0");
		this.setDimensionComponent(psDy1Field, dimTxtf);
		
		psDz1Field = new JTextField("0");
		this.setDimensionComponent(psDz1Field, dimTxtf);
		
		psRx1Field = new JTextField("0");
		this.setDimensionComponent(psRx1Field, dimTxtf);
		
		psRy1Field = new JTextField("0");
		this.setDimensionComponent(psRy1Field, dimTxtf);
		
		psRz1Field = new JTextField("0");
		this.setDimensionComponent(psRz1Field, dimTxtf);
		
		psDx2Field = new JTextField("0");
		this.setDimensionComponent(psDx2Field, dimTxtf);
		
		psDy2Field = new JTextField("0");
		this.setDimensionComponent(psDy2Field, dimTxtf);
		
		psDz2Field = new JTextField("0");
		this.setDimensionComponent(psDz2Field, dimTxtf);
		
		psRx2Field = new JTextField("0");
		this.setDimensionComponent(psRx2Field, dimTxtf);
		
		psRy2Field = new JTextField("0");
		this.setDimensionComponent(psRy2Field, dimTxtf);
		
		psRz2Field = new JTextField("0");
		this.setDimensionComponent(psRz2Field, dimTxtf);
		
		
		JPanel panelAL1 = new JPanel();
		panelAL1.setLayout(flow1);
		this.setDimensionComponent(panelAL1, dimPanelLine);
		panelAL1.add(new JLabel("Dx"));
		panelAL1.add(psDx1Field);
		panelAL1.add(new JLabel("Dy"));
		panelAL1.add(psDy1Field);
		panelAL1.add(new JLabel("Dz"));
		panelAL1.add(psDz1Field);

		JPanel panelAL2 = new JPanel();
		panelAL2.setLayout(flow1);
		this.setDimensionComponent(panelAL2, dimPanelLine);
		panelAL2.add(new JLabel("Rx"));
		panelAL2.add(psRx1Field);
		panelAL2.add(new JLabel("Ry"));
		panelAL2.add(psRy1Field);
		panelAL2.add(new JLabel("Rz"));
		panelAL2.add(psRz1Field);

		panelA.add(panelAL1);
		panelA.add(panelAL2);
		
		//......................................................................
		
		JPanel panelBL1 = new JPanel();
		panelBL1.setLayout(flow1);
		this.setDimensionComponent(panelBL1, dimPanelLine);
		panelBL1.add(new JLabel("Dx"));
		panelBL1.add(psDx2Field);
		panelBL1.add(new JLabel("Dy"));
		panelBL1.add(psDy2Field);
		panelBL1.add(new JLabel("Dz"));
		panelBL1.add(psDz2Field);

		JPanel panelBL2 = new JPanel();
		panelBL2.setLayout(flow1);
		this.setDimensionComponent(panelBL2, dimPanelLine);
		panelBL2.add(new JLabel("Rx"));
		panelBL2.add(psRx2Field);
		panelBL2.add(new JLabel("Ry"));
		panelBL2.add(psRy2Field);
		panelBL2.add(new JLabel("Rz"));
		panelBL2.add(psRz2Field);
		
		panelB.add(panelBL1);
		panelB.add(panelBL2);
		
		//......................................................................
		
		panelPreStrain.add(imagePanel);
		panelPreStrain.add(panelA);
		panelPreStrain.add(panelB);
		
		return panelPreStrain;
	}	
	
// ****************************************************************************

	/** 
	 * Returns the [ Initial equivalent node forces ] tab. 
	 * @return panel
	 */
	private JPanel getTabEqNodalForces() {

		Dimension	dimPanelLine = new Dimension(w - 40, 35);
		Dimension	dimTxtf		 = new Dimension(60, 20);
		
		JPanel panelEqNodeForce = new JPanel();
		panelEqNodeForce.setLayout(new BoxLayout(panelEqNodeForce, BoxLayout.Y_AXIS));
		this.setDimensionComponent(panelEqNodeForce, new Dimension(w, htab));

		//......................................................................
		
		JPanel loadingPanel = new JPanel();
		loadingPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgFramedAttr_msg7")));
		loadingPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 5));
		this.setDimensionComponent(loadingPanel, new Dimension(w - 20, 60));
		
		cmbLoadingIniEqNL = new JComboBox();
		cmbLoadingIniEqNL.setPreferredSize(new Dimension(w - 40, 25));
		for (int i = 0; i < meshModel.getLoadingList().size(); i++) {
			MeshLoading loading = meshModel.getLoadingList().get(i);
			cmbLoadingIniEqNL.addItem(loading.getLabel());
		}
		cmbLoadingIniEqNL.setSelectedIndex(0);
		cmbLoadingIniEqNL.addActionListener(this);
		loadingPanel.add(cmbLoadingIniEqNL);
		
		//......................................................................
        
		JPanel imagePanel = new JPanel();
        imagePanel.setLayout(new GridLayout(1, 1, 2, 2));
        imagePanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgFramedAttr_msg6")));
        this.setDimensionComponent(imagePanel, new Dimension(w - 20, 105));
        imagePanel.add(new JLabel(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/IniEqForce100.gif"))));
		
		JPanel panelA = new JPanel();
		panelA.setLayout(new BoxLayout(panelA, BoxLayout.Y_AXIS));
		panelA.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgFramedAttr_msg4")));
		this.setDimensionComponent(panelA, new Dimension(w - 20, 105));
		
		JPanel panelB = new JPanel();
		panelB.setLayout(new BoxLayout(panelB, BoxLayout.Y_AXIS));
		panelB.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgFramedAttr_msg5")));
		this.setDimensionComponent(panelB, new Dimension(w - 20, 105));
		
		FlowLayout flow1;
		flow1 = new FlowLayout();
		flow1.setAlignment(FlowLayout.CENTER);
		flow1.setHgap(10);
		flow1.setVgap(10);
		
		eqFx1Field = new JTextField("0");
		this.setDimensionComponent(eqFx1Field, dimTxtf);
		
		eqFy1Field = new JTextField("0");
		this.setDimensionComponent(eqFy1Field, dimTxtf);
		
		eqFz1Field = new JTextField("0");
		this.setDimensionComponent(eqFz1Field, dimTxtf);
		
		eqMx1Field = new JTextField("0");
		this.setDimensionComponent(eqMx1Field, dimTxtf);
		
		eqMy1Field = new JTextField("0");
		this.setDimensionComponent(eqMy1Field, dimTxtf);
		
		eqMz1Field = new JTextField("0");
		this.setDimensionComponent(eqMz1Field, dimTxtf);
		
		eqFx2Field = new JTextField("0");
		this.setDimensionComponent(eqFx2Field, dimTxtf);
		
		eqFy2Field = new JTextField("0");
		this.setDimensionComponent(eqFy2Field, dimTxtf);
		
		eqFz2Field = new JTextField("0");
		this.setDimensionComponent(eqFz2Field, dimTxtf);
		
		eqMx2Field = new JTextField("0");
		this.setDimensionComponent(eqMx2Field, dimTxtf);
		
		eqMy2Field = new JTextField("0");
		this.setDimensionComponent(eqMy2Field, dimTxtf);
		
		eqMz2Field = new JTextField("0");
		this.setDimensionComponent(eqMz2Field, dimTxtf);
		
		JPanel panelAL1 = new JPanel();
		panelAL1.setLayout(flow1);
		this.setDimensionComponent(panelAL1, dimPanelLine);
		panelAL1.add(new JLabel("Fx"));
		panelAL1.add(eqFx1Field);
		panelAL1.add(new JLabel("Fy"));
		panelAL1.add(eqFy1Field);
		panelAL1.add(new JLabel("Fz"));
		panelAL1.add(eqFz1Field);

		JPanel panelAL2 = new JPanel();
		panelAL2.setLayout(flow1);
		this.setDimensionComponent(panelAL2, dimPanelLine);
		panelAL2.add(new JLabel("Mx"));
		panelAL2.add(eqMx1Field);
		panelAL2.add(new JLabel("My"));
		panelAL2.add(eqMy1Field);
		panelAL2.add(new JLabel("Mz"));
		panelAL2.add(eqMz1Field);

		panelA.add(panelAL1);
		panelA.add(panelAL2);
		
		//......................................................................
		
		JPanel panelBL1 = new JPanel();
		panelBL1.setLayout(flow1);
		this.setDimensionComponent(panelBL1, dimPanelLine);
		panelBL1.add(new JLabel("Fx"));
		panelBL1.add(eqFx2Field);
		panelBL1.add(new JLabel("Fy"));
		panelBL1.add(eqFy2Field);
		panelBL1.add(new JLabel("Fz"));
		panelBL1.add(eqFz2Field);

		JPanel panelBL2 = new JPanel();
		panelBL2.setLayout(flow1);
		this.setDimensionComponent(panelBL2, dimPanelLine);
		panelBL2.add(new JLabel("Mx"));
		panelBL2.add(eqMx2Field);
		panelBL2.add(new JLabel("My"));
		panelBL2.add(eqMy2Field);
		panelBL2.add(new JLabel("Mz"));
		panelBL2.add(eqMz2Field);
		
		panelB.add(panelBL1);
		panelB.add(panelBL2);
		
		//......................................................................
		
		panelEqNodeForce.add(imagePanel);
		panelEqNodeForce.add(loadingPanel);
		panelEqNodeForce.add(panelA);
		panelEqNodeForce.add(panelB);
		
		return panelEqNodeForce;		
		
	}	
	
// ****************************************************************************

	/**
	 * Returns the panel buttons.
	 * @return panelButtons
	 */
	private JPanel getPanelButtons() {
		Dimension	dimButtons	= new Dimension(85, 25);
		
		btnOk = new JButton(bundle.getString("btnOk"));
		this.setDimensionComponent(btnOk, dimButtons);
		btnOk.addActionListener(this);
		getRootPane().setDefaultButton(btnOk);

		btnCancel = new JButton(bundle.getString("btnCancel"));
		this.setDimensionComponent(btnCancel, dimButtons);
		btnCancel.addActionListener(this);

		FlowLayout flow = new FlowLayout();
		flow.setAlignment(FlowLayout.CENTER);
		flow.setHgap(15);

		JPanel panelButtons = new JPanel();
		this.setDimensionComponent(panelButtons, new Dimension(w, 35));
		panelButtons.setLayout(flow);

		panelButtons.add(btnOk);
		panelButtons.add(btnCancel);

		return panelButtons;
	}	

// ****************************************************************************

	/** {@inheritDoc} */
	@SuppressWarnings("unchecked")
	public void actionPerformed(ActionEvent e) {

		if (e.getSource() == btnOk) {
			try {
				ts = Double.valueOf(this.txtfTs.getText());
				tn = Double.valueOf(this.txtfTn.getText());
				ti = Double.valueOf(this.txtfTi.getText());
				
				DoublePointValues dpvTemp = new DoublePointValues();
				dpvTemp.addPointValue(ts);
				dpvTemp.addPointValue(tn);
				dpvTemp.addPointValue(ti);
				
				for (int i = 0; i < this.elemList.size(); i++) {
					Face elem = elemList.get(i);
					MeshLoading loadingTemp = meshModel.getLoading((String) cmbLoadingTemp.getSelectedItem());
					loadingTemp.setElmThermalLoad(elem.getId(), dpvTemp);
				}

				//..............................................................
				
				for (int i = 0; i < this.elemList.size(); i++) {
					Face elem = elemList.get(i);
					BooleanPointValues bpv = new BooleanPointValues();
					bpv.addPointValue(endReleaseLdx1.isSelected());
					bpv.addPointValue(endReleaseLdy1.isSelected());
					bpv.addPointValue(endReleaseLdz1.isSelected());
					bpv.addPointValue(endReleaseLrx1.isSelected());
					bpv.addPointValue(endReleaseLry1.isSelected());
					bpv.addPointValue(endReleaseLrz1.isSelected());
					elem.setValue("ENDRELEASE-I", bpv);
				}
				for (int i = 0; i < this.elemList.size(); i++) {
					Face elem = elemList.get(i);
					BooleanPointValues bpv = new BooleanPointValues();
					bpv.addPointValue(endReleaseLdx2.isSelected());
					bpv.addPointValue(endReleaseLdy2.isSelected());
					bpv.addPointValue(endReleaseLdz2.isSelected());
					bpv.addPointValue(endReleaseLrx2.isSelected());
					bpv.addPointValue(endReleaseLry2.isSelected());
					bpv.addPointValue(endReleaseLrz2.isSelected());
					elem.setValue("ENDRELEASE-J", bpv);
				}
				
				//..............................................................

				eqFx1 = Double.valueOf(this.eqFx1Field.getText());
				eqFy1 = Double.valueOf(this.eqFy1Field.getText());
				eqFz1 = Double.valueOf(this.eqFz1Field.getText());
				eqMx1 = Double.valueOf(this.eqMx1Field.getText());
				eqMy1 = Double.valueOf(this.eqMy1Field.getText());
				eqMz1 = Double.valueOf(this.eqMz1Field.getText());
				DoublePointValues dpvNoI = new DoublePointValues();
				dpvNoI.addPointValue(eqFx1);
				dpvNoI.addPointValue(eqFy1);
				dpvNoI.addPointValue(eqFz1);
				dpvNoI.addPointValue(eqMx1);
				dpvNoI.addPointValue(eqMy1);
				dpvNoI.addPointValue(eqMz1);
				
				eqFx2 = Double.valueOf(this.eqFx2Field.getText());
				eqFy2 = Double.valueOf(this.eqFy2Field.getText());
				eqFz2 = Double.valueOf(this.eqFz2Field.getText());
				eqMx2 = Double.valueOf(this.eqMx2Field.getText());
				eqMy2 = Double.valueOf(this.eqMy2Field.getText());
				eqMz2 = Double.valueOf(this.eqMz2Field.getText());
				DoublePointValues dpvNoJ = new DoublePointValues();
				dpvNoJ.addPointValue(eqFx2);
				dpvNoJ.addPointValue(eqFy2);
				dpvNoJ.addPointValue(eqFz2);
				dpvNoJ.addPointValue(eqMx2);
				dpvNoJ.addPointValue(eqMy2);
				dpvNoJ.addPointValue(eqMz2);
				
				for (int i = 0; i < this.elemList.size(); i++) {
					Face elem = elemList.get(i);
					MeshLoading loadingTemp = meshModel.getLoading((String) cmbLoadingIniEqNL.getSelectedItem());
					
					ArrayList<String> incidList = (ArrayList<String>) elem.getValue("INCIDENCE");
					
					ArrayList<MeshInitialEquivalentNodalLoad> iniEqLoadList = new ArrayList<MeshInitialEquivalentNodalLoad>();
					
					MeshInitialEquivalentNodalLoad eqnl1 = new MeshInitialEquivalentNodalLoad();
					eqnl1.setElement(elem.getId());
					eqnl1.setNodeLabel(incidList.get(0));
					eqnl1.setLoad(dpvNoI);
					iniEqLoadList.add(eqnl1);

					MeshInitialEquivalentNodalLoad eqnl2 = new MeshInitialEquivalentNodalLoad();
					eqnl2.setElement(elem.getId());
					eqnl2.setNodeLabel(incidList.get(incidList.size() - 1));
					eqnl2.setLoad(dpvNoJ);
					iniEqLoadList.add(eqnl2);
					
					loadingTemp.setIniEqNodalLoad(iniEqLoadList);
				}
				
				//..............................................................
				
				psDx1 = Double.valueOf(this.psDx1Field.getText());
				psDy1 = Double.valueOf(this.psDy1Field.getText());
				psDz1 = Double.valueOf(this.psDz1Field.getText());
				psRx1 = Double.valueOf(this.psRx1Field.getText());
				psRy1 = Double.valueOf(this.psRy1Field.getText());
				psRz1 = Double.valueOf(this.psRz1Field.getText());
				psDx2 = Double.valueOf(this.psDx2Field.getText());
				psDy2 = Double.valueOf(this.psDy2Field.getText());
				psDz2 = Double.valueOf(this.psDz2Field.getText());
				psRx2 = Double.valueOf(this.psRx2Field.getText());
				psRy2 = Double.valueOf(this.psRy2Field.getText());
				psRz2 = Double.valueOf(this.psRz2Field.getText());
				
				for (int i = 0; i < this.elemList.size(); i++) {
					Face elem = elemList.get(i);
					DoublePointValues dpv = new DoublePointValues();
					dpv.addPointValue(psDx1);
					dpv.addPointValue(psDy1);
					dpv.addPointValue(psDz1);
					dpv.addPointValue(psRx1);
					dpv.addPointValue(psRy1);
					dpv.addPointValue(psRz1);
					elem.setValue("PRE-DISPLACEMENTS-I", dpv);
				}
				for (int i = 0; i < this.elemList.size(); i++) {
					Face elem = elemList.get(i);
					DoublePointValues dpv = new DoublePointValues();
					dpv.addPointValue(psDx2);
					dpv.addPointValue(psDy2);
					dpv.addPointValue(psDz2);
					dpv.addPointValue(psRx2);
					dpv.addPointValue(psRy2);
					dpv.addPointValue(psRz2);
					elem.setValue("PRE-DISPLACEMENTS-J", dpv);
				}
				
				//..............................................................
				
				this.optionButton = OK_OPTION;
				this.setVisible(false);
				this.dispose();
			} catch (Exception ex) {
				Toolkit.getDefaultToolkit().beep();
				String msg = bundle.getString("dlgAlertMsg2");
				JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
				this.setVisible(true);
			}
		} else if (e.getSource() == cmbLoadingTemp) {	
			MeshLoading loadingTemp = meshModel.getLoading((String) cmbLoadingTemp.getSelectedItem());
			DoublePointValues dpv = loadingTemp.getElmThermalLoad(firstElem.getId());
			if (dpv != null) {
				txtfTs.setText(nf.format(dpv.getDoublePointValue(0)));
				txtfTn.setText(nf.format(dpv.getDoublePointValue(1)));
				txtfTi.setText(nf.format(dpv.getDoublePointValue(2)));
			} 
		
		} else if (e.getSource() == cmbLoadingIniEqNL) {	
			MeshLoading loadingIniEqNL = meshModel.getLoading((String) cmbLoadingIniEqNL.getSelectedItem());
			ArrayList<MeshInitialEquivalentNodalLoad> eqnList = loadingIniEqNL.getIniEqNodalLoad();
			
			for (int i = 0; i < eqnList.size(); i++) {
				String elId = eqnList.get(i).getElement();
				
				if (elId.equalsIgnoreCase(firstElem.getId())) {
					
					if (!eqnList.isEmpty()) {
						DoublePointValues dpv1 = eqnList.get(i).getLoads();
						eqFx1Field.setText(nf.format(dpv1.getDoublePointValue(0)));
						eqFy1Field.setText(nf.format(dpv1.getDoublePointValue(1)));
						eqFz1Field.setText(nf.format(dpv1.getDoublePointValue(2)));
						eqMx1Field.setText(nf.format(dpv1.getDoublePointValue(3)));
						eqMy1Field.setText(nf.format(dpv1.getDoublePointValue(4)));
						eqMz1Field.setText(nf.format(dpv1.getDoublePointValue(5)));
						
						DoublePointValues dpv2 = eqnList.get(i + 1).getLoads();
						eqFx2Field.setText(nf.format(dpv2.getDoublePointValue(0)));
						eqFy2Field.setText(nf.format(dpv2.getDoublePointValue(1)));
						eqFz2Field.setText(nf.format(dpv2.getDoublePointValue(2)));
						eqMx2Field.setText(nf.format(dpv2.getDoublePointValue(3)));
						eqMy2Field.setText(nf.format(dpv2.getDoublePointValue(4)));
						eqMz2Field.setText(nf.format(dpv2.getDoublePointValue(5)));
					}
				return;
				}
			}
 
		} else {
			this.optionButton = CANCEL_OPTION;
			this.setVisible(false);
			this.dispose();
		}
	}
	
// ****************************************************************************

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
	
// ****************************************************************************

	/** 
	 * Returns the option_button. 
	 * @return optionButton
	 */
	public int getOptionButton() {
		return this.optionButton;
	}	

	
// ****************************************************************************
	
	/**
	 * @return the tabbedPane
	 */
	public JTabbedPane getTabbedPane() {
		return tabbedPane;
	}
	
//  ****************************************************************************	

	/**
	 * @return the ts
	 */
	public double getTs() {
		return ts;
	}

	/**
	 * @return the tn
	 */
	public double getTn() {
		return tn;
	}

	/**
	 * @return the ti
	 */
	public double getTi() {
		return ti;
	}

//  ****************************************************************************
	
	/**
	 * @return the eqFx1
	 */
	public double getEqFx1() {
		return eqFx1;
	}

	/**
	 * @return the eqFy1
	 */
	public double getEqFy1() {
		return eqFy1;
	}

	/**
	 * @return the eqFz1
	 */
	public double getEqFz1() {
		return eqFz1;
	}
	/**
	 * @return the eqMx1
	 */
	public double getEqMx1() {
		return eqMx1;
	}

	/**
	 * @return the eqMy1
	 */
	public double getEqMy1() {
		return eqMy1;
	}

	/**
	 * @return the eqMz1
	 */
	public double getEqMz1() {
		return eqMz1;
	}

	/**
	 * @return the eqFx2
	 */
	public double getEqFx2() {
		return eqFx2;
	}

	/**
	 * @return the eqFy2
	 */
	public double getEqFy2() {
		return eqFy2;
	}

	/**
	 * @return the eqFz2
	 */
	public double getEqFz2() {
		return eqFz2;
	}
	/**
	 * @return the eqMx2
	 */
	public double getEqMx2() {
		return eqMx2;
	}

	/**
	 * @return the eqMy2
	 */
	public double getEqMy2() {
		return eqMy2;
	}

	/**
	 * @return the eqMz2
	 */
	public double getEqMz2() {
		return eqMz2;
	}

//  ****************************************************************************
	
	/**
	 * @return the psDx1
	 */
	public double getPsDx1() {
		return psDx1;
	}

	/**
	 * @return the psDy1
	 */
	public double getPsDy1() {
		return psDy1;
	}


	/**
	 * @return the psDz1
	 */
	public double getPsDz1() {
		return psDz1;
	}

	/**
	 * @return the psRx1
	 */
	public double getPsRx1() {
		return psRx1;
	}

	/**
	 * @return the psRy1
	 */
	public double getPsRy1() {
		return psRy1;
	}

	/**
	 * @return the psRz1
	 */
	public double getPsRz1() {
		return psRz1;
	}

	/**
	 * @return the psDx2
	 */
	public double getPsDx2() {
		return psDx2;
	}

	/**
	 * @return the psDy2
	 */
	public double getPsDy2() {
		return psDy2;
	}

	/**
	 * @return the psDz2
	 */
	public double getPsDz2() {
		return psDz2;
	}

	/**
	 * @return the psRx2
	 */
	public double getPsRx2() {
		return psRx2;
	}
	
	/**
	 * @return the psRy2
	 */
	public double getPsRy2() {
		return psRy2;
	}

	/**
	 * @return the psRz2
	 */
	public double getPsRz2() {
		return psRz2;
	}

// *****************************************************************************
}
