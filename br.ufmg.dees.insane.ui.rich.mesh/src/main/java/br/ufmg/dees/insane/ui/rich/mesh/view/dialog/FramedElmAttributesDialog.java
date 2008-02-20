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
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;

/**
 * This is a dialog to set framed element attributes.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 20/02/2008
 * @version 20/02/2008
 */
public class FramedElmAttributesDialog extends JDialog implements ActionListener {

	private static final long		serialVersionUID	= 1L;
	public static final int			OK_OPTION			= 0;
	public static final int			CANCEL_OPTION		= 1;
	private static Dimension		dimLbl				= new Dimension(270, 20);
	private static Dimension		dimTxtf				= new Dimension(60, 20);
	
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

	private DecimalField			eqFx1Field;
	private DecimalField			eqFy1Field;
	private DecimalField			eqFz1Field;
	private DecimalField			eqMx1Field;
	private DecimalField			eqMy1Field;
	private DecimalField			eqMz1Field;
	private DecimalField			eqFx2Field;
	private DecimalField			eqFy2Field;
	private DecimalField			eqFz2Field;
	private DecimalField			eqMx2Field;
	private DecimalField			eqMy2Field;
	private DecimalField			eqMz2Field;
	private double					eqFx1;
	private double					eqFy1;
	private double					eqFz1;
	private double					eqMx1;
	private double					eqMy1;
	private double					eqMz1;
	private double					eqFx2;
	private double					eqFy2;
	private double					eqFz2;
	private double					eqMx2;
	private double					eqMy2;
	private double					eqMz2;

	private DecimalField			psDx1Field;
	private DecimalField			psDy1Field;
	private DecimalField			psDz1Field;
	private DecimalField			psRx1Field;
	private DecimalField			psRy1Field;
	private DecimalField			psRz1Field;
	private DecimalField			psDx2Field;
	private DecimalField			psDy2Field;
	private DecimalField			psDz2Field;
	private DecimalField			psRx2Field;
	private DecimalField			psRy2Field;
	private DecimalField			psRz2Field;
	private double					psDx1;
	private double					psDy1;
	private double					psDz1;
	private double					psRx1;
	private double					psRy1;
	private double					psRz1;
	private double					psDx2;
	private double					psDy2;
	private double					psDz2;
	private double					psRx2;
	private double					psRy2;
	private double					psRz2;

	private JCheckBox				liberationLdx1;
	private JCheckBox				liberationLdy1;
	private JCheckBox				liberationLdz1;
	private JCheckBox				liberationLrx1;
	private JCheckBox				liberationLry1;
	private JCheckBox				liberationLrz1;
	private JCheckBox				liberationLdx2;
	private JCheckBox				liberationLdy2;
	private JCheckBox				liberationLdz2;
	private JCheckBox				liberationLrx2;
	private JCheckBox				liberationLry2;
	private JCheckBox				liberationLrz2;
	private boolean					ldx1;
	private boolean					ldy1;
	private boolean					ldz1;
	private boolean					lrx1;
	private boolean					lry1;
	private boolean					lrz1;
	private boolean					ldx2;
	private boolean					ldy2;
	private boolean					ldz2;
	private boolean					lrx2;
	private boolean					lry2;
	private boolean					lrz2;

	private DecimalField			k1dxField, k1dyField, k1dzField;
	private DecimalField			k1rxField, k1ryField, k1rzField;
	private DecimalField			k2dxField, k2dyField, k2dzField;
	private DecimalField			k2rxField, k2ryField, k2rzField;
	private double					k1dx, k1dy, k1dz, k1rx, k1ry, k1rz;
	private double					k2dx, k2dy, k2dz, k2rx, k2ry, k2rz;

	private JTabbedPane				tabbedPane;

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
		this.htab = 235;
		init();
		this.setTitle(bundle.getString("cmdElemAttributes_msg0"));
		this.setDimensionComponent(this, new Dimension(w, 330));
		this.setLocationRelativeTo((InsaneInterface) intFrame.getOwner());
		this.setResizable(false);
		this.setModal(true);
		this.validate();
	}

// ****************************************************************************

	/** Initializes the components of the dialog. */
	public void init() {
		tabbedPane = new JTabbedPane();
		this.setDimensionComponent(tabbedPane, new Dimension(320, 260));
		tabbedPane.add(bundle.getString("cmdElemAttributes_msg11"), getTab1());
		tabbedPane.add(bundle.getString("cmdElemAttributes_msg12"), getTab2());
		tabbedPane.add(bundle.getString("cmdElemAttributes_msg13"), getTab3());
		tabbedPane.add(bundle.getString("cmdElemAttributes_msg14"), getTab4());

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
		}
		
		liberationLdx1.setEnabled(enableKey[0]);
		liberationLdy1.setEnabled(enableKey[1]);
		liberationLdz1.setEnabled(enableKey[2]);
		liberationLrx1.setEnabled(enableKey[3]);
		liberationLry1.setEnabled(enableKey[4]);
		liberationLrz1.setEnabled(enableKey[5]);
		
		liberationLdx2.setEnabled(enableKey[0]);
		liberationLdy2.setEnabled(enableKey[1]);
		liberationLdz2.setEnabled(enableKey[2]);
		liberationLrx2.setEnabled(enableKey[3]);
		liberationLry2.setEnabled(enableKey[4]);
		liberationLrz2.setEnabled(enableKey[5]);
	}
		
// ****************************************************************************

	/** 
	 * Returns the [ Temperature changes ] tab. 
	 * @return panel
	 */
	private JPanel getTab1() {
		Dimension	dimPanelC1	= new Dimension(270, htab);
		Dimension	dimPanelC2	= new Dimension(70, htab);
		
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
		this.setDimensionComponent(panel, new Dimension(w, htab));

		FlowLayout flow1;
		flow1 = new FlowLayout();
		flow1.setAlignment(FlowLayout.LEFT);
		flow1.setHgap(10);
		flow1.setVgap(10);
		
		JLabel lblTs = new JLabel("Ts");
		this.setDimensionComponent(lblTs, dimLbl);
		
		txtfTs = new JTextField("0");
		this.setDimensionComponent(txtfTs, dimTxtf);
		
		JLabel lblTn = new JLabel("Tn");
		this.setDimensionComponent(lblTn, dimLbl);
		
		txtfTn = new JTextField("0");
		this.setDimensionComponent(txtfTn, dimTxtf);
		
		JLabel lblTi = new JLabel("Ti");
		this.setDimensionComponent(lblTi, dimLbl);
		
		txtfTi = new JTextField("0");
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

		panel.add(panelC1);
		panel.add(panelC2);

		return panel;
	}	
	
	
// ****************************************************************************

	/** 
	 * Returns the [ Liberations at extremities ] tab.  
	 * @return panelLiberation
	 */
	private JPanel getTab2() {
		
		Dimension	dimPanelLine = new Dimension(w - 40, 35);
		
		JPanel panelLiberation = new JPanel();
		panelLiberation.setLayout(new BoxLayout(panelLiberation, BoxLayout.Y_AXIS));
		this.setDimensionComponent(panelLiberation, new Dimension(w, htab));

		//......................................................................
		
		JPanel panelA = new JPanel();
		panelA.setLayout(new BoxLayout(panelA, BoxLayout.Y_AXIS));
		panelA.setBorder(BorderFactory.createTitledBorder("Initial Node"));
		this.setDimensionComponent(panelA, new Dimension(w - 20, 105));
		
		JPanel panelB = new JPanel();
		panelB.setLayout(new BoxLayout(panelB, BoxLayout.Y_AXIS));
		panelB.setBorder(BorderFactory.createTitledBorder("Final Node"));
		this.setDimensionComponent(panelB, new Dimension(w - 20, 105));
		
		
		FlowLayout flow1;
		flow1 = new FlowLayout();
		flow1.setAlignment(FlowLayout.CENTER);
		flow1.setHgap(50);
		flow1.setVgap(10);
		
		liberationLdx1	= new JCheckBox("Dx");
		liberationLdy1	= new JCheckBox("Dy");
		liberationLdz1	= new JCheckBox("Dz");
		liberationLrx1	= new JCheckBox("Rx");
		liberationLry1	= new JCheckBox("Ry");
		liberationLrz1	= new JCheckBox("Rz");
		
		liberationLdx2	= new JCheckBox("Dx");
		liberationLdy2	= new JCheckBox("Dy");
		liberationLdz2	= new JCheckBox("Dz");
		liberationLrx2	= new JCheckBox("Rx");
		liberationLry2	= new JCheckBox("Ry");
		liberationLrz2	= new JCheckBox("Rz");
		
		
		JPanel panelAL1 = new JPanel();
		panelAL1.setLayout(flow1);
		this.setDimensionComponent(panelAL1, dimPanelLine);
		panelAL1.add(liberationLdx1);
		panelAL1.add(liberationLdy1);
		panelAL1.add(liberationLdz1);

		JPanel panelAL2 = new JPanel();
		panelAL2.setLayout(flow1);
		this.setDimensionComponent(panelAL2, dimPanelLine);
		panelAL2.add(liberationLrx1);
		panelAL2.add(liberationLry1);
		panelAL2.add(liberationLrz1);

		panelA.add(panelAL1);
		panelA.add(panelAL2);
		
		//......................................................................
		
		JPanel panelBL1 = new JPanel();
		panelBL1.setLayout(flow1);
		this.setDimensionComponent(panelBL1, dimPanelLine);
		panelBL1.add(liberationLdx2);
		panelBL1.add(liberationLdy2);
		panelBL1.add(liberationLdz2);

		JPanel panelBL2 = new JPanel();
		panelBL2.setLayout(flow1);
		this.setDimensionComponent(panelBL2, dimPanelLine);

		panelBL2.add(liberationLrx2);
		panelBL2.add(liberationLry2);
		panelBL2.add(liberationLrz2);
		panelB.add(panelBL1);
		panelB.add(panelBL2);
		
		//......................................................................
		
		panelLiberation.add(panelA);
		panelLiberation.add(panelB);

		return panelLiberation;
	}		
	
// ****************************************************************************

	/** 
	 * Returns the [ Pre-Strains ] tab. 
	 * @return panel
	 */
	private JPanel getTab3() {
		Dimension	dimPanelC1	= new Dimension(270, htab);
		Dimension	dimPanelC2	= new Dimension(70, htab);
		
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
		this.setDimensionComponent(panel, new Dimension(w, htab));

		FlowLayout flow1;
		flow1 = new FlowLayout();
		flow1.setAlignment(FlowLayout.LEFT);
		flow1.setHgap(10);
		flow1.setVgap(10);

		JPanel panelC1 = new JPanel();
		panelC1.setLayout(flow1);
		this.setDimensionComponent(panelC1, dimPanelC1);
		//panelC1.add(comp);

		JPanel panelC2 = new JPanel();
		panelC2.setLayout(flow1);	
		this.setDimensionComponent(panelC2, dimPanelC2);
		//panelC2.add(comp);

		panel.add(panelC1);
		panel.add(panelC2);

		return panel;
	}	
	
	
// ****************************************************************************

	/** 
	 * Returns the [ Initial equivalent node forces ] tab. 
	 * @return panel
	 */
	private JPanel getTab4() {
		Dimension	dimPanelC1	= new Dimension(270, htab);
		Dimension	dimPanelC2	= new Dimension(70, htab);
		
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
		this.setDimensionComponent(panel, new Dimension(w, htab));

		FlowLayout flow1;
		flow1 = new FlowLayout();
		flow1.setAlignment(FlowLayout.LEFT);
		flow1.setHgap(10);
		flow1.setVgap(10);

		JPanel panelC1 = new JPanel();
		panelC1.setLayout(flow1);
		this.setDimensionComponent(panelC1, dimPanelC1);
		//panelC1.add(comp);

		JPanel panelC2 = new JPanel();
		panelC2.setLayout(flow1);	
		this.setDimensionComponent(panelC2, dimPanelC2);
		//panelC2.add(comp);

		panel.add(panelC1);
		panel.add(panelC2);

		return panel;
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
	public void actionPerformed(ActionEvent e) {

		if (e.getSource() == btnOk) {
			this.optionButton = OK_OPTION;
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

// *****************************************************************************
}
