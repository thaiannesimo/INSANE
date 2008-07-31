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
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ListIterator;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.material.MeshMaterial;
import br.ufmg.dees.insane.model.prep.mesh.section.MeshMicroplaneSection;
import br.ufmg.dees.insane.model.prep.mesh.section.MeshSection;

/**
 * This class represents a dialog to set a microplane section to a MesModel.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 18/04/2008
 * @version 18/04/2008
 */
public class SectionMicroplaneDialog extends JDialog implements ActionListener {

	private static final long	serialVersionUID	= 1L;
	public static final int		OK_OPTION			= 0;
	public static final int		CANCEL_OPTION		= 1;
	private int					optionButton		= CANCEL_OPTION;

	private JButton				btnOk, btnCancel;
	private JTextField			txtfNumMicro, txtfRadius, txtfTh;
	private JTextField			txtfName;

	private int					w;
	private Container			container;
	private NumberFormat		nf;
	private ResourceBundle		bundle;
	private MeshPrepModel		meshModel;
	private ArrayList<String>	listNames;
	private JPanel				materialPanel;
	private MeshMicroplaneSection	currentSection, newSection;
	private JComboBox				cmbMaterial;

// ****************************************************************************

	/**
	 * Default constructor.
	 * @param frame The frame
	 * @param meshModel The MeshPrepModel
	 * @param currentSection The MeshSection
	 */
	public SectionMicroplaneDialog(InsaneInterface frame, MeshPrepModel meshModel, MeshSection currentSection) {
		this.currentSection = (MeshMicroplaneSection) currentSection;
		this.meshModel = meshModel;
		this.listNames = meshModel.getSectionsLabels();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
		this.w = 300;
		init();
		this.setTitle(bundle.getString("dlgCrossSec_msg29"));
		this.setDimensionComponent(this, new Dimension(w, 395));
		this.setLocationRelativeTo(frame);
		this.setResizable(false);
		this.setModal(true);
		this.validate();
		this.setVisible(true);
	}

// ****************************************************************************

	/** Initializes the components of the dialog. */
	public void init() {
		container = getContentPane();
		container.add(BorderLayout.NORTH, getMainPanel());
		container.add(BorderLayout.SOUTH, getButtonsPanel());
	}

// ****************************************************************************

	/** 
	 * Return the main panel. 
	 * @return mainPanel
	 */
	private JPanel getMainPanel() {
		JPanel mainPanel = new JPanel();
		this.setDimensionComponent(mainPanel, new Dimension(w, 325));
		mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));

		mainPanel.add(getNamePanel());
		mainPanel.add(getSectionPanel());
		this.updateFields();

		return mainPanel;
	}

// ****************************************************************************

	/** 
	 * Initializes the components of the dialog. 
	 * @return namePanel
	 */
	public JPanel getNamePanel() {
		Dimension dimPanel = new Dimension(w, 55);
		Dimension dimTxtf = new Dimension(w - 20, 25);

		JPanel namePanel = new JPanel();
		namePanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
		namePanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgCrossSec_msg4")));
		this.setDimensionComponent(namePanel, dimPanel);

		txtfName = new JTextField();
		this.setDimensionComponent(txtfName, dimTxtf);

		namePanel.add(txtfName);

		return namePanel;
	}

// ****************************************************************************

	/**
	 * @return sectionPanel
	 */
	private JPanel getSectionPanel() {
		Dimension dimPanel = new Dimension(w, 270);
		Dimension dimPanelLine = new Dimension(w - 20, 25);
		Dimension dimLbl = new Dimension(220, 20);
		Dimension dimTxtf = new Dimension(60, 20);

		JPanel sectionPanel = new JPanel();
		sectionPanel.setLayout(new BoxLayout(sectionPanel, BoxLayout.Y_AXIS));
		sectionPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgCrossSec_msg2")));
		this.setDimensionComponent(sectionPanel, dimPanel);

		JLabel lblNumMicro = new JLabel(bundle.getString("dlgSecMicroplane_msg1"));
		this.setDimensionComponent(lblNumMicro, dimLbl);
		
		JLabel lblRadius = new JLabel(bundle.getString("dlgSecMicroplane_msg2"));
		this.setDimensionComponent(lblRadius, dimLbl);
		
		JLabel lblTh = new JLabel(bundle.getString("dlgSecMicroplane_msg3"));
		this.setDimensionComponent(lblTh, dimLbl);
			
		txtfNumMicro = new JTextField("1");
		this.setDimensionComponent(txtfNumMicro, dimTxtf);
		
		txtfRadius = new JTextField("1.0");
		this.setDimensionComponent(txtfRadius, dimTxtf);

		txtfTh = new JTextField("1.0");
		this.setDimensionComponent(txtfTh, dimTxtf);

		// ----------------------------------------------------------------------

		FlowLayout flow1;
		flow1 = new FlowLayout();
		flow1.setAlignment(FlowLayout.LEFT);
		flow1.setVgap(5);
		flow1.setHgap(0);

		JPanel panelL1 = new JPanel();
		this.setDimensionComponent(panelL1, dimPanelLine);
		panelL1.setLayout(flow1);
		panelL1.add(lblNumMicro);
		panelL1.add(txtfNumMicro);
		
		JPanel panelL2 = new JPanel();
		this.setDimensionComponent(panelL2, dimPanelLine);
		panelL2.setLayout(flow1);
		panelL2.add(lblRadius);
		panelL2.add(txtfRadius);
		
		JPanel panelL3 = new JPanel();
		this.setDimensionComponent(panelL3, dimPanelLine);
		panelL3.setLayout(flow1);
		panelL3.add(lblTh);
		panelL3.add(txtfTh);

		JPanel panelL4 = new JPanel();
		this.setDimensionComponent(panelL4, new Dimension(280, 65));
		panelL4.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 10));
		panelL4.add(this.initMaterialPanel());

		sectionPanel.add(panelL1);
		sectionPanel.add(panelL2);
		sectionPanel.add(panelL3);
		sectionPanel.add(panelL4);

		return sectionPanel;
	}

// ****************************************************************************

	/**
	 * @return panelButtons
	 */
	private JPanel getButtonsPanel() {
		Dimension dimButtons = new Dimension(85, 25);

		JPanel panelButtons = new JPanel();
		this.setDimensionComponent(panelButtons, new Dimension(w, 35));
		panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 0));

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

// ****************************************************************************

	/**
	 * @return materialPanel
	 */
	private JPanel initMaterialPanel() {
		materialPanel = new JPanel();
		materialPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMaterial_msg0")));
		materialPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
		this.setDimensionComponent(materialPanel, new Dimension(275, 55));

		cmbMaterial = new JComboBox();

		if (meshModel.getMaterialsList().size() != 0) {
			for (int i = 0; i < meshModel.getMaterialsList().size(); i++) {
				cmbMaterial.addItem(meshModel.getMaterialsList().get(i).getLabel());
			}
		} else {
			cmbMaterial.addItem(bundle.getString("dlgMaterial_msg12"));
		}

		cmbMaterial.setPreferredSize(new Dimension(255, 25));
		cmbMaterial.setSelectedIndex(0);
		materialPanel.add(cmbMaterial);

		return materialPanel;
	}

// ****************************************************************************

	/** 
	 * Sets the dimensions for the components.
	 * @param comp The Component
	 * @param dim The Dimension
	 */
	private void setDimensionComponent(Component comp, Dimension dim) {
		comp.setSize(dim);
		comp.setPreferredSize(dim);
		comp.setMinimumSize(dim);
		comp.setMaximumSize(dim);
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) {

		if (e.getSource() == btnOk) {
			try {
				String currentLabel = newSection.getLabel();
				String newLabel = txtfName.getText();

				if (!currentLabel.equals(newLabel)) {
					LinkedList<Face> faceList = this.meshModel.getDataStructure().getFacesList();

					ListIterator<Face> itr = faceList.listIterator();
					while (itr.hasNext()) {
						Face face = itr.next();
						String sectionId = (String) face.getValue("CROSSSECTION");
						if (sectionId.equalsIgnoreCase(currentLabel)) {
							face.setValue("CROSSSECTION", newLabel);
						}
					}
				}

				newSection.setLabel(newLabel);
				newSection.setNumMicroplanes(Integer.valueOf(this.txtfNumMicro.getText()));
				newSection.setRadius(Double.valueOf(this.txtfRadius.getText()));
				newSection.setThickness(Double.valueOf(this.txtfTh.getText()));

				MeshMaterial mat = meshModel.getMaterialsList().get(this.cmbMaterial.getSelectedIndex());
				newSection.setMaterial(mat);

				this.setVisible(false);
				this.optionButton = OK_OPTION;
			} catch (Exception ex) {
				Toolkit.getDefaultToolkit().beep();
				String msg = bundle.getString("dlgAlertMsg2");
				JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
				this.setVisible(true);
			}
		} else {
			if (this.currentSection == null) {
				meshModel.getSectionsList().remove(newSection);
			}
			this.setVisible(false);
			this.optionButton = CANCEL_OPTION;
		}
	}

// ****************************************************************************

	/** Updates all fields of this dialog. */
	private void updateFields() {
		nf = (DecimalFormat) NumberFormat.getNumberInstance(Locale.UK);
		nf.setMaximumFractionDigits(3);
		nf.setMinimumFractionDigits(0);

		if (this.currentSection == null) {
			String label = bundle.getString("dlgCrossSec_msg5") + " " + (listNames.size() + 1);
			newSection = new MeshMicroplaneSection();
			newSection.setLabel(label);
			newSection.setType(bundle.getString("dlgCrossSec_msg30")); // Microplane
			newSection.setMaterial(meshModel.getMaterialsList().get(0));
			meshModel.getSectionsList().add(newSection);
			txtfName.setText(label);
			txtfNumMicro.setText(nf.format(1));
			txtfRadius.setText(nf.format(1.0));
			txtfTh.setText(nf.format(1.0));
		} else {
			newSection = currentSection;
			txtfName.setText(currentSection.getLabel());
			txtfNumMicro.setText(nf.format(currentSection.getNumMicroplanes()));
			txtfRadius.setText(nf.format(currentSection.getRadius()));
			txtfTh.setText(nf.format(currentSection.getThickness()));
			cmbMaterial.setSelectedItem(currentSection.getMaterial().getLabel());
		}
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

	/** Returns the section name. 
	 * @return txtfName
	 */
	public String getSectionName() {
		return this.txtfName.getText();
	}

// ****************************************************************************
}
