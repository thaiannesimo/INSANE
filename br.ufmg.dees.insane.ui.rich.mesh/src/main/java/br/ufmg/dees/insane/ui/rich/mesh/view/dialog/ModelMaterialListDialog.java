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
import java.awt.Color;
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
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableColumn;
import javax.swing.table.TableModel;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.analysis.MeshAnalysisModel;
import br.ufmg.dees.insane.model.prep.mesh.material.MeshBilinearPlasticIsotropic;
import br.ufmg.dees.insane.model.prep.mesh.material.MeshCarreiraIngraffea;
import br.ufmg.dees.insane.model.prep.mesh.material.MeshConcreteCarreira;
import br.ufmg.dees.insane.model.prep.mesh.material.MeshConcreteEC2;
import br.ufmg.dees.insane.model.prep.mesh.material.MeshConcreteIzzudin2002;
import br.ufmg.dees.insane.model.prep.mesh.material.MeshConcreteNB1;
import br.ufmg.dees.insane.model.prep.mesh.material.MeshConcreteSun1993;
import br.ufmg.dees.insane.model.prep.mesh.material.MeshLinearElasticIsotropic;
import br.ufmg.dees.insane.model.prep.mesh.material.MeshLinearElasticOrthotropic;
import br.ufmg.dees.insane.model.prep.mesh.material.MeshLinearPlasticIsotropic;
import br.ufmg.dees.insane.model.prep.mesh.material.MeshMaterial;
import br.ufmg.dees.insane.model.prep.mesh.material.MeshPolarLinearElasticIsotropic;
import br.ufmg.dees.insane.model.prep.mesh.material.MeshPolarVonMises;
import br.ufmg.dees.insane.model.prep.mesh.material.MeshVonMises;
import br.ufmg.dees.insane.model.prep.mesh.section.MeshLayersSection;
import br.ufmg.dees.insane.model.prep.mesh.section.MeshSection;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;

/**
 * This class represents a dialog to set a material in a FEM Model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 01/10/2007
 * @version 05/10/2007
 */
public class ModelMaterialListDialog extends JDialog implements ActionListener {

	private static final long		serialVersionUID	= 1L;
	public static final int			OK_OPTION			= 0;
	public static final int			CANCEL_OPTION		= 1;
	private JButton					btnClose;
	private JButton					btnAdd, btnRemove, btnModify, btnApply;

	private JPanel					propertiesPanel;

	private JList					listPanel;
	private JTable					tableMat;
	private InternalInterfaceMesh	intFrame;
	private InsaneInterface			frame;
	private int						w;
	private Container				container;
	private NumberFormat			nf;
	private ResourceBundle			bundle;
	private MeshPrepModel			meshModel;
	private int						matIndex;
	private String[]				columnName;
	private Object[][]				tabLines;
	private String[]				materialNames;
	private JComboBox				cmbMatMedia;

// ****************************************************************************
	
	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceMesh
	 */
	public ModelMaterialListDialog(InternalInterfaceMesh parent) {
		this.intFrame = parent;
		this.frame = (InsaneInterface) intFrame.getOwner();
		this.meshModel = intFrame.getController().getMeshModel();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		this.w = 500;
		columnName = new String[2];
		columnName[0] = bundle.getString("dlgMaterial_msg5");
		columnName[1] = bundle.getString("dlgMaterial_msg6");
		init();
		this.setTitle(bundle.getString("dlgMaterial_msg0"));
		this.setDimensionComponent(this, new Dimension(w, 405));
		this.setLocationRelativeTo(frame);
		this.setResizable(false);
		this.setModal(true);
		this.validate();
		this.setVisible(true);
	}

// ****************************************************************************

	/** Initializes the components of the dialog. */
	public void init() {
		nf = (DecimalFormat) NumberFormat.getNumberInstance(Locale.UK);
		nf.setMaximumFractionDigits(3);
		nf.setMinimumFractionDigits(3);

		// ......................................................................

		container = getContentPane();
		container.add(BorderLayout.NORTH, getMaterialPanel());
		container.add(BorderLayout.SOUTH, getButtonsPanel());
	}

// ****************************************************************************

	/** 
	 * Return the tab Restraints.
	 * @return sectionPanel
	 */
	private JPanel getMaterialPanel() {
		JPanel sectionPanel = new JPanel();
		this.setDimensionComponent(sectionPanel, new Dimension(w, 270));
		sectionPanel.setLayout(new BoxLayout(sectionPanel, BoxLayout.X_AXIS));
		sectionPanel.add(getMaterialListPanel());
		sectionPanel.add(getPropertiesPanel());

		return sectionPanel;
	}

// ****************************************************************************

	/**
	 * @return materialPanel
	 */
	private JPanel getMaterialListPanel() {
		Dimension dimMaterialPanel = new Dimension(200, 270);
		Dimension dimPanelCombo = new Dimension(200, 60);
		Dimension dimComboBox = new Dimension(180, 25);
		Dimension dimPanelList = new Dimension(200, 210);
		Dimension dimScrollPanel = new Dimension(180, 175);

		// ---------------------------------------------------------------------

		JPanel panel1 = new JPanel();
		panel1.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMaterial_msg1")));
		panel1.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 5));
		this.setDimensionComponent(panel1, dimPanelCombo);

		// ComboBox
		MeshAnalysisModel mam = new MeshAnalysisModel(bundle);
		mam.makeAnalysis(meshModel.getGlobalAnalysisModel());
		ArrayList<String> idMaterialList = mam.getIdMaterialList();
		
		cmbMatMedia = new JComboBox();
		for (int i = 0; i < idMaterialList.size(); i++) {
			cmbMatMedia.addItem(idMaterialList.get(i));
		}
		cmbMatMedia.setPreferredSize(dimComboBox);
		cmbMatMedia.setSelectedIndex(0);

		panel1.add(cmbMatMedia);

		// ----------------------------------------------------------------------

		JPanel panel2 = new JPanel();
		panel2.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMaterial_msg2")));
		panel2.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 5));
		this.setDimensionComponent(panel2, dimPanelList);

		listPanel = new JList(updatesMaterialNames());
		listPanel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		listPanel.setSelectedIndex(0);
		listPanel.setVisibleRowCount(10);
		listPanel.setFixedCellHeight(20);
		listPanel.setAutoscrolls(true);
		listPanel.addListSelectionListener(new ListSelectionListener() {
			public void valueChanged(ListSelectionEvent e) {

				if (listPanel.getSelectedValues().length != 0) {
					btnApply.setEnabled(false);
					btnAdd.setEnabled(true);
					btnRemove.setEnabled(true);
					btnModify.setEnabled(true);

					matIndex = listPanel.getSelectedIndex();

					ArrayList<MeshMaterial> matList = meshModel.getMaterialsList();
					MeshMaterial mat = matList.get(matIndex);
					updateMatPropertiesPanel(mat);
				}
			}
		});

		JScrollPane scrollPanel = new JScrollPane(listPanel);
		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
		this.setDimensionComponent(scrollPanel, dimScrollPanel);

		panel2.add(scrollPanel);

		// ----------------------------------------------------------------------

		JPanel materialPanel = new JPanel();
		materialPanel.setLayout(new BoxLayout(materialPanel, BoxLayout.Y_AXIS));
		this.setDimensionComponent(materialPanel, dimMaterialPanel);

		materialPanel.add(panel1);
		materialPanel.add(panel2);

		return materialPanel;
	}

// ****************************************************************************

	/**
	 * @return propertiesPanel
	 */
	private JPanel getPropertiesPanel() {
		Dimension dimPanelC2 = new Dimension(290, 270);
		Dimension dimScrollPanel = new Dimension(270, 240);
		Dimension dimTable = new Dimension(260, 240);

		propertiesPanel = new JPanel();
		propertiesPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMaterial_msg3")));
		propertiesPanel.setLayout(new BoxLayout(propertiesPanel, BoxLayout.Y_AXIS));
		this.setDimensionComponent(propertiesPanel, dimPanelC2);

		// ----------------------------------------------------------------------

		tabLines = new Object[11][2];

		TableModel tblModel = new MaterialTableModel(tabLines, columnName);

		tableMat = new JTable(tblModel);
		tableMat.setVisible(true);
		tableMat.setRowHeight(20);
		tableMat.setAutoCreateColumnsFromModel(true);
		tableMat.setShowGrid(true);
		tableMat.setColumnSelectionAllowed(true);
		tableMat.setRowSelectionAllowed(true);
		tableMat.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

		this.setDimensionComponent(tableMat, dimTable);

		JScrollPane scrollPanel = new JScrollPane(tableMat);
		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
		this.setDimensionComponent(scrollPanel, dimScrollPanel);

		propertiesPanel.add(scrollPanel);

		ArrayList<MeshMaterial> matList = meshModel.getMaterialsList();
		if (!matList.isEmpty()) {
			MeshMaterial mat = matList.get(0);
			this.updateMatPropertiesPanel(mat);
		}

		return propertiesPanel;
	}

// ****************************************************************************

	/**
	 * @return panelButtons
	 */
	private JPanel getButtonsPanel() {
		JPanel panelButtons = new JPanel();
		panelButtons.setLayout(new BoxLayout(panelButtons, BoxLayout.Y_AXIS));
		this.setDimensionComponent(panelButtons, new Dimension(w, 100));

		// ----------------------------------------------------------------------
		Dimension dimButtons = new Dimension(100, 25);

		btnAdd = new JButton(bundle.getString("btnAdd"));
		this.setDimensionComponent(btnAdd, dimButtons);
		btnAdd.addActionListener(this);

		btnRemove = new JButton(bundle.getString("btnRemove"));
		this.setDimensionComponent(btnRemove, dimButtons);
		btnRemove.addActionListener(this);

		btnModify = new JButton(bundle.getString("btnModify"));
		this.setDimensionComponent(btnModify, dimButtons);
		btnModify.addActionListener(this);

		JPanel panelButtons1 = new JPanel();
		panelButtons1.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMaterial_msg4")));
		panelButtons1.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 0));
		this.setDimensionComponent(panelButtons1, new Dimension(w, 60));

		btnApply = new JButton(bundle.getString("btnApply"));
		this.setDimensionComponent(btnApply, dimButtons);
		btnApply.addActionListener(this);
		getRootPane().setDefaultButton(btnApply);

		panelButtons1.add(btnAdd);
		panelButtons1.add(btnRemove);
		panelButtons1.add(btnModify);
		panelButtons1.add(btnApply);

		btnApply.setEnabled(false);
		btnAdd.setEnabled(true);
		btnRemove.setEnabled(true);
		btnModify.setEnabled(true);

		// ----------------------------------------------------------------------

		btnClose = new JButton(bundle.getString("btnClose"));
		this.setDimensionComponent(btnClose, dimButtons);
		btnClose.addActionListener(this);
		getRootPane().setDefaultButton(btnClose);

		JPanel panelButtons2 = new JPanel();
		this.setDimensionComponent(panelButtons2, new Dimension(w, 35));
		panelButtons2.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 5));

		panelButtons2.add(btnClose);

		// ----------------------------------------------------------------------

		panelButtons.add(panelButtons1);
		panelButtons.add(panelButtons2);

		return panelButtons;
	}

// ****************************************************************************

	/** Updates the material names.
	 * @return materialNames
	 */
	private String[] updatesMaterialNames() {
		ArrayList<MeshMaterial> materialList = meshModel.getMaterialsList();

		int nMat = materialList.size();
		materialNames = new String[nMat];

		for (int i = 0; i < nMat; i++) {
			materialNames[i] = materialList.get(i).getLabel();
		}

		return materialNames;
	}

// ****************************************************************************

	/** 
	 * Updates the names CrossSections. 
	 * @param mat The MeshMaterial
	 */
	private void updateMatPropertiesPanel(MeshMaterial mat) {
		HashMap<String, Double> matValues = mat.getMaterialValues();
		 
		if (matValues != null) {
			ArrayList<String> keys = new ArrayList<String>();

			Iterator<String> itr = matValues.keySet().iterator();
			while (itr.hasNext()) {
				String st = itr.next();
				keys.add(st);
			}
			Collections.sort(keys);

			tabLines = new Object[keys.size()][2];

			TableModel tblModel = new MaterialTableModel(tabLines, columnName);
			tableMat.setModel(tblModel);

			for (int i = 0; i < keys.size(); i++) {
				tableMat.setValueAt(keys.get(i), i, 0);
				tableMat.setValueAt(matValues.get(keys.get(i)), i, 1);
			}

			tableMat.setEnabled(false);
			tableMat.setBackground(new Color(255, 255, 204));
			TableColumn column0 = tableMat.getColumnModel().getColumn(0);
			TableColumn column1 = tableMat.getColumnModel().getColumn(1);

			column0.setPreferredWidth(140);
			column1.setPreferredWidth(30);
			tableMat.repaint();
		}
	}

// ****************************************************************************

	/**
	 * Adds a new material media to a FEM Model.
	 */
	private void addMaterial() {
		String currentMatMedia = (String) cmbMatMedia.getSelectedItem();
		MaterialNameDialog dlg = new MaterialNameDialog(frame, this, this.materialNames, currentMatMedia);

		if (dlg.getOptionButton() == 0) {
			MeshMaterial mat = null;
			String newName = dlg.getName();
			double shearmod = 0.4167; // = 1.0 / [ 2 x (1 + 0.2) ]

			if (currentMatMedia.equals("LinearElasticIsotropic")) {
				// ( elast, shearmod, ni, shearfactor, thermalcoeff )
				mat = new MeshLinearElasticIsotropic(1.0, shearmod, 0.2, 1.0, 1.0);
				mat.setLabel(newName);
				mat.setMaterialMedia("LinearElasticIsotropic");
				meshModel.getMaterialsList().add(mat);
			
			} else if (currentMatMedia.equals("PolarLinearElasticIsotropic")) {
				// ( elast, shearmod, ni, thermalcoeff, alpha, eta, lf, lt )
				mat = new MeshPolarLinearElasticIsotropic(1.0, shearmod, 0.2, 1.0, 1.0, 1.0, 1.0, 1.0);
				mat.setLabel(newName);
				mat.setMaterialMedia("PolarLinearElasticIsotropic");
				meshModel.getMaterialsList().add(mat);
			
			} else if (currentMatMedia.equals("LinearElasticOrthotropic")) {
				// ( E1, E2, E3, nu12, nu13, nu23, G12, G13, G23, thermalcoeff,
				// shearfactor )
				mat = new MeshLinearElasticOrthotropic(1.0, 1.0, 1.0, 0.2, 0.2, 0.2, shearmod, shearmod, shearmod, 1.0, 1.0);
				mat.setLabel(newName);
				mat.setMaterialMedia("LinearElasticOrthotropic");
				meshModel.getMaterialsList().add(mat);
			
			} else if (currentMatMedia.equals("LinearPlasticIsotropic")) {
				// ( elast, shearmod, ni, fy, thermalcoeff, shearfactor )
				mat = new MeshLinearPlasticIsotropic(1.0, shearmod, 0.2, 1.0, 1.0, 1.0);
				mat.setLabel(newName);
				mat.setMaterialMedia("LinearPlasticIsotropic");
				meshModel.getMaterialsList().add(mat);
			
			} else if (currentMatMedia.equals("BilinearPlasticIsotropic")) {
				// ( elast, shearmod, ni, fy, thermalcoeff )
				mat = new MeshBilinearPlasticIsotropic(1.0, shearmod, 0.2, 1.0, 1.0);
				mat.setLabel(newName);
				mat.setMaterialMedia("BilinearPlasticIsotropic");
				meshModel.getMaterialsList().add(mat);
			
			} else if (currentMatMedia.equals("ConcreteNB1")) {
				// ( fck, ni, shearfactor )
				mat = new MeshConcreteNB1(1.0, 0.2, 1.0);
				mat.setLabel(newName);
				mat.setMaterialMedia("ConcreteNB1");
				meshModel.getMaterialsList().add(mat);
			
			} else if (currentMatMedia.equals("ConcreteEC2")) {
				// ( Ecm, Fcm, Dc1, Dcu, ni, shearfactor )
				mat = new MeshConcreteEC2(1.0, 1.0, 1.0, 1.0, 0.2, 1.0);
				mat.setLabel(newName);
				mat.setMaterialMedia("ConcreteEC2");
				meshModel.getMaterialsList().add(mat);
			
			} else if (currentMatMedia.equals("ConcreteCarreira")) {
				// ( E0, Fc, ec, Ft, et, ni, shearfactor)
				mat = new MeshConcreteCarreira(1.0, 1.0, 1.0, 1.0, 1.0, 0.2, 1.0);
				mat.setLabel(newName);
				mat.setMaterialMedia("ConcreteCarreira");
				meshModel.getMaterialsList().add(mat);
			
			} else if (currentMatMedia.equals("ConcreteIzzudin2002")) {
				// ( Fc, Ec0, ni, shearfactor )
				mat = new MeshConcreteIzzudin2002(1.0, 1.0, 0.2, 1.0);
				mat.setLabel(newName);
				mat.setMaterialMedia("ConcreteIzzudin2002");
				meshModel.getMaterialsList().add(mat);
			
			} else if (currentMatMedia.equals("ConcreteSun1993")) {
				// ( Fc, ni, shearfactor )
				mat = new MeshConcreteSun1993(1.0, 0.2, 1.0);
				mat.setLabel(newName);
				mat.setMaterialMedia("ConcreteSun1993");
				meshModel.getMaterialsList().add(mat);
				
			} else if (currentMatMedia.equals("CarreiraIngraffea")) {
				// (e0, es, nu, fc, ec, ft, gf, b )
				mat = new MeshCarreiraIngraffea(1.0, 1.0, 0.2, 1.0, 1.0, 1.0, 1.0, 1.0);
				mat.setLabel(newName);
				mat.setMaterialMedia("CarreiraIngraffea");
				meshModel.getMaterialsList().add(mat);
			
			} else if (currentMatMedia.equals("VonMises")) {
				// (elast, hardening, ni, fy )
				mat = new MeshVonMises(1.0, 1.0, 0.2, 1.0);
				mat.setLabel(newName);
				mat.setMaterialMedia("VonMises");
				meshModel.getMaterialsList().add(mat);
			
			} else if (currentMatMedia.equals("PolarVonMises")) {
				// (elast, hardening, ni, fy, alpha, eta, lf, lt)
				mat = new MeshPolarVonMises(1.0, 1.0, 0.2, 1.0, 1.0, 1.0, 1.0, 1.0);
				mat.setLabel(newName);
				mat.setMaterialMedia("PolarVonMises");
				meshModel.getMaterialsList().add(mat);
						
			} else if (currentMatMedia.equals("Carol")) {
				mat = new MeshMaterial(); // << corrigir
				mat.setLabel(newName);
				mat.setMaterialMedia("Carol");
				meshModel.getMaterialsList().add(mat);
				
			} else if (currentMatMedia.equals("Kuhl")) {
				mat = new MeshMaterial(); // << corrigir
				mat.setLabel(newName);
				mat.setMaterialMedia("Kuhl");
				meshModel.getMaterialsList().add(mat);
				
			} else if (currentMatMedia.equals("OzboltPTV")) {
				mat = new MeshMaterial(); // << corrigir
				mat.setLabel(newName);
				mat.setMaterialMedia("OzboltPTV");
				meshModel.getMaterialsList().add(mat);
			}

			listPanel.setListData(this.updatesMaterialNames());
			listPanel.repaint();
			listPanel.setSelectedValue(newName, true);
			matIndex = listPanel.getSelectedIndex();

			tableMat.setEnabled(true);
			tableMat.setBackground(Color.WHITE);

			btnApply.setEnabled(true);
			btnAdd.setEnabled(false);
			btnRemove.setEnabled(false);
			btnModify.setEnabled(false);

			intFrame.setFemModel(null);
			intFrame.updateMenuAndToolBarModel();
		}

	}

	// ****************************************************************************

	/**
	 * Removes a cross section from a FEM Model.
	 */
	private void removeMaterial() {
		if (listPanel.getSelectedValues().length != 0) {
			String matName = meshModel.getMaterialsList().get(matIndex).getLabel();

			int value;
			value = JOptionPane.showConfirmDialog(this, bundle.getString("dlgMaterial_msg7") + matName, bundle.getString("dlgAlertMsg1"), JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

			if (value == JOptionPane.YES_OPTION) {
				int total = 0;
				ArrayList<MeshSection> sectionList = meshModel.getSectionsList();

				if (!sectionList.isEmpty()) {
					for (int i = 0; i < sectionList.size(); i++) {

						MeshSection sec = sectionList.get(i);

						if (sec instanceof MeshLayersSection) {

							MeshLayersSection mLayerSec = (MeshLayersSection) sec;
							ArrayList<MeshMaterial> matList = mLayerSec.getLayerMaterial();
							for (int j = 0; j < matList.size(); j++) {
								MeshMaterial matSearch = matList.get(j);
								if (matSearch.getLabel().equalsIgnoreCase(matName)) {
									total++;
								}
							}
						} else {
							if (sec.getMaterial().getLabel().equalsIgnoreCase(matName)) {
								total++;
							}
						}
					}
					if (total != 0) {
						String msg = bundle.getString("dlgMaterial_msg14");
						frame.getStatusBar().addText(msg);
						JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
					} else {
						meshModel.getMaterialsList().remove(matIndex);
						listPanel.setListData(this.updatesMaterialNames());
						listPanel.repaint();
						listPanel.setSelectedIndex(0);
					}
				} else {
					meshModel.getMaterialsList().remove(matIndex);
					listPanel.setListData(this.updatesMaterialNames());
					listPanel.repaint();
					listPanel.setSelectedIndex(0);
				}
				intFrame.setFemModel(null);
				intFrame.updateMenuAndToolBarModel();
			}
		}
		if (listPanel.getSelectedValues().length == 0) {
			tabLines = new Object[11][2];
			TableModel tblModel = new MaterialTableModel(tabLines, columnName);
			tableMat.setModel(tblModel);
			tableMat.repaint();
		}
	}

	// ****************************************************************************

	/** 
	 * Modifies a cross section from a FEM Model.
	 */
	private void modifyMaterial() {
		if (listPanel.getSelectedValues().length != 0) {
			matIndex = listPanel.getSelectedIndex();

			tableMat.setEnabled(true);
			tableMat.setBackground(Color.WHITE);
			btnApply.setEnabled(true);
			btnAdd.setEnabled(false);
			btnRemove.setEnabled(false);
			btnModify.setEnabled(false);
		}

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

		if (e.getSource() == btnApply) {
			MeshMaterial mat = meshModel.getMaterialsList().get(this.matIndex);

			ArrayList<String> keys = new ArrayList<String>();
			Iterator<String> itr = mat.getMaterialValues().keySet().iterator();
			while (itr.hasNext()) {
				keys.add(itr.next());
			}
			Collections.sort(keys);

			int cont = mat.getMaterialValues().keySet().size();
			for (int i = 0; i < cont; i++) {
				Double value = ((Double) tableMat.getModel().getValueAt(i, 1));
				mat.setMaterialValues(keys.get(i), value);
			}
			this.updateShearModulus(mat);

			tableMat.setEnabled(false);
			tableMat.setBackground(new Color(255, 255, 204));

			btnApply.setEnabled(false);
			btnAdd.setEnabled(true);
			btnRemove.setEnabled(true);
			btnModify.setEnabled(true);

			MeshPrepModel meshModel = intFrame.getController().getMeshModel();
			meshModel.setIsModified(true);
			intFrame.setTitle("<+>  " + meshModel.getName() + " - " + intFrame.getName());
			intFrame.setFemModel(null);
			intFrame.updateMenuAndToolBarModel();

			this.setVisible(true);
		} else if (e.getSource() == btnAdd) {
			this.addMaterial();
		} else if (e.getSource() == btnRemove) {
			this.removeMaterial();
		} else if (e.getSource() == btnModify) {
			this.modifyMaterial();
		} else {
			this.setVisible(false);
		}
	}
	
// ****************************************************************************
	
	
	/**
	 * @param mat The MeshMaterial
	 */
	private void updateShearModulus(MeshMaterial mat) {
		
		String matMedia = mat.getMaterialMedia();
		if ((matMedia.equals("LinearElasticIsotropic"))
		 || (matMedia.equals("PolarLinearElasticIsotropic"))
		 || (matMedia.equals("LinearPlasticIsotropic")) 
		 || (matMedia.equals("BilinearPlasticIsotropic"))) {
			double elast    = mat.getMaterialValues(MeshMaterial.ELASTICITY);
			double ni       = mat.getMaterialValues(MeshMaterial.POISSON);
			double shearMod = elast / (2 * (1 + ni));
			mat.setMaterialValues(MeshMaterial.SHEAR_MODULUS, shearMod);
			this.updateMatPropertiesPanel(mat);
		
		} else if (matMedia.equals("LinearElasticOrthotropic")) {	
			double modE1    = mat.getMaterialValues(MeshMaterial.ELASTICITY);
			double modE2    = mat.getMaterialValues(MeshMaterial.ELASTICITY22);
			double modE3    = mat.getMaterialValues(MeshMaterial.ELASTICITY33);
			
			double nu12       = mat.getMaterialValues(MeshMaterial.POISSON12);
			double nu13       = mat.getMaterialValues(MeshMaterial.POISSON13);
			double nu23       = mat.getMaterialValues(MeshMaterial.POISSON23);
			
			double modG12 = modE1 / (2 * (1 + nu12));
			double modG13 = modE2 / (2 * (1 + nu13));
			double modG23 = modE3 / (2 * (1 + nu23));
			
			mat.setMaterialValues(MeshMaterial.SHEAR_MODULUS, modG12);
			mat.setMaterialValues(MeshMaterial.SHEAR_MODULUS13, modG13);
			mat.setMaterialValues(MeshMaterial.SHEAR_MODULUS23, modG23);
			this.updateMatPropertiesPanel(mat);
		}
	}

// ****************************************************************************

	
	/**
	 * @author Reginaldo
	 *
	 */
	private class MaterialTableModel extends AbstractTableModel {

		private static final long	serialVersionUID	= 1L;
		private String[]			columnNames;
		private Object[][]			cell;

		/**
		 * 
		 * Default constructor.
		 * @param cell The Object[][]
		 * @param columnNames The String[]
		 */
		public MaterialTableModel(Object[][] cell, String[] columnNames) {
			this.cell = cell;
			this.columnNames = columnNames;
		}

		/**
		 * {@inheritDoc}
		 */
		public int getColumnCount() {
			return columnNames.length;
		}

		/**
		 * {@inheritDoc}
		 */
		public int getRowCount() {
			return cell.length;
		}

		/**
		 * {@inheritDoc}
		 */
		public Object getValueAt(int row, int col) {
			return cell[row][col];
		}

		/**
		 * {@inheritDoc}
		 */
		public String getColumnName(int col) {
			return columnNames[col];
		}

		/**
		 * {@inheritDoc}
		 */
		public boolean isCellEditable(int row, int col) {
			if (col > 1) {
				return true;
			}
			return true;
		}

		/**
		 * {@inheritDoc}
		 */
		public void setValueAt(Object value, int row, int col) {
			if ((col == 1) && (value instanceof String)) {
				try {
					cell[row][col] = (Double.parseDouble((String) value));
				} catch (Exception ex) {
					Toolkit.getDefaultToolkit().beep();
					String msg = bundle.getString("dlgMaterial_msg11");
					JOptionPane.showMessageDialog(null, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
				}
			} else {
				cell[row][col] = value;
			}
			fireTableCellUpdated(row, col);
		}

	}

// ****************************************************************************
}
