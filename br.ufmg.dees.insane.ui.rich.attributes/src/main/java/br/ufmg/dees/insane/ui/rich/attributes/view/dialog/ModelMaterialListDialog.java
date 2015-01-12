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
package br.ufmg.dees.insane.ui.rich.attributes.view.dialog;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Image;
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
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.TwoPanelsTable;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.inelasticLaw.InelasticLaw;
import br.ufmg.dees.insane.parser.combinations.Combinable;

/**
 * This class allows the user to create new materials.
 * @author Cordeiro, Debora & Pitangueira, Roque
 * @since 01/10/2007
 * @version 08/07/2009
 */
public class ModelMaterialListDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
	public static final int CANCEL_OPTION = 1;
	private JButton btnClose;
	private JButton btnAdd, btnRemove, btnModify, btnApply;

	private JPanel propertiesPanel;

	private JList<String> listPanel;
	private TwoPanelsTable table;
	private TwoPanelsTable table1;
	private InternalInterface intFrame;
	private InsaneInterface frame;
	private Combinable combinable;
	private int w;
	private Container container;
	private NumberFormat nf;
	private ResourceBundle bundle;
	private ArrayList<String> materialsList;
	private ArrayList<String> sectionsList;
	private int matIndex;
	private String[] columnName;
	private String[] materialNames;
	private JComboBox<String> cmbMatMedia;
	private JComboBox<String> cmbDamageLaw;
	
	/**
	 * Default constructor.
	 * @param parent The InternalInterface
	 */
	public ModelMaterialListDialog(InternalInterface parent) {
		this.intFrame = parent;
		this.frame = (InsaneInterface) intFrame.getOwner();
		this.combinable = intFrame.getCombinable();
		this.materialsList = combinable.getMaterialsKeys();
		this.sectionsList = combinable.getDegenerationsKeys();				
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		this.w = 500;
		columnName = new String[2];
		columnName[0] = bundle.getString("dlgMaterial_msg5");
		columnName[1] = bundle.getString("dlgMaterial_msg6");
		init();
		this.setTitle(bundle.getString("dlgMaterial_msg0"));
		this.setDimensionComponent(this, new Dimension(w, 455));
		this.setLocationRelativeTo(frame);
		this.setResizable(false);
		this.setModal(true);
		this.validate();	
	}

	/** Initializes the components of the dialog. */
	public void init() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);		
		nf = (DecimalFormat) NumberFormat.getNumberInstance(Locale.UK);
		nf.setMaximumFractionDigits(3);
		nf.setMinimumFractionDigits(3);

		// ......................................................................

		container = getContentPane();
		container.add(BorderLayout.NORTH, getMaterialPanel());
		container.add(BorderLayout.SOUTH, getButtonsPanel());
	}

	/** 
	 * Return the tab Restraints.
	 * @return sectionPanel
	 */
	private JPanel getMaterialPanel() {
		JPanel sectionPanel = new JPanel();
		this.setDimensionComponent(sectionPanel, new Dimension(w, 320));
		sectionPanel.setLayout(new BoxLayout(sectionPanel, BoxLayout.X_AXIS));
		sectionPanel.add(getMaterialListPanel());
		sectionPanel.add(getPropertiesPanel());

		return sectionPanel;
	}

	/**
	 * @return materialPanel
	 */
	private JPanel getMaterialListPanel() {
		Dimension dimMaterialPanel = new Dimension(200, 320);
		Dimension dimPanelCombo = new Dimension(200, 60);
		Dimension dimComboBox = new Dimension(180, 25);
		Dimension dimPanelList = new Dimension(200, 260);
		Dimension dimScrollPanel = new Dimension(180, 225);

		// ---------------------------------------------------------------------

		JPanel panel1 = new JPanel();
		panel1.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMaterial_msg1")));
		panel1.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 5));
		this.setDimensionComponent(panel1, dimPanelCombo);

		// ComboBox
		ArrayList<String> idMaterialList = combinable.getValidMaterialTypes();
		
		cmbMatMedia = new JComboBox<String>();
		for (int i = 0; i < idMaterialList.size(); i++) {
			cmbMatMedia.addItem(idMaterialList.get(i));
		}
		cmbMatMedia.setPreferredSize(dimComboBox);

		panel1.add(cmbMatMedia);

		// ----------------------------------------------------------------------

		JPanel panel2 = new JPanel();
		panel2.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMaterial_msg2")));
		panel2.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 5));
		this.setDimensionComponent(panel2, dimPanelList);

		listPanel = new JList<String>(updatesMaterialNames());
		listPanel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		listPanel.setSelectedIndex(0);
		listPanel.setVisibleRowCount(10);
		listPanel.setFixedCellHeight(20);
		listPanel.setAutoscrolls(true);
		listPanel.addListSelectionListener(new ListSelectionListener() {
			@SuppressWarnings("deprecation")
			public void valueChanged(ListSelectionEvent e) {
				if (listPanel.getSelectedValues().length != 0) {
					btnApply.setEnabled(false);
					btnAdd.setEnabled(true);
					btnRemove.setEnabled(true);
					btnModify.setEnabled(true);

					matIndex = listPanel.getSelectedIndex();

					ArrayList<String> matList = materialsList;
					String mat = matList.get(matIndex);
					setMaterialMediaToShow(mat);
					updateMatPropertiesPanel(mat);
				}
			}
		});

		JScrollPane scrollPanel = new JScrollPane(listPanel);
		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
		listPanel.setForeground(new Color(0, 255, 0));
		listPanel.setBackground(new Color(0, 0, 0));
		this.setDimensionComponent(scrollPanel, dimScrollPanel);

		panel2.add(scrollPanel);

		// ----------------------------------------------------------------------
		
		setMaterialMediaToShow(materialsList.get(listPanel.getSelectedIndex()));
		
		// ----------------------------------------------------------------------

		JPanel materialPanel = new JPanel();
		materialPanel.setLayout(new BoxLayout(materialPanel, BoxLayout.Y_AXIS));
		this.setDimensionComponent(materialPanel, dimMaterialPanel);

		materialPanel.add(panel1);
		materialPanel.add(panel2);

		return materialPanel;
	}

	/**
	 * @return propertiesPanel
	 */
	private JPanel getPropertiesPanel() {
		Dimension dimPanelC2 = new Dimension(290, 340);
	
		propertiesPanel = new JPanel();
		propertiesPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMaterial_msg3")));
		propertiesPanel.setLayout(new BoxLayout(propertiesPanel, BoxLayout.Y_AXIS));
		this.setDimensionComponent(propertiesPanel, dimPanelC2);
			
		if (materialsList.isEmpty()) {
			intFrame.getCombinable().addMaterial("Material", "LinearElasticIsotropic", intFrame.getCombinable().getValidMaterialMap("LinearElasticIsotropic"));
		}
		
		ArrayList<String> keys = new ArrayList<String>();
		HashMap<String, Double> matValues = combinable.getMaterialValues(materialsList.get(0));
		Iterator<String> itr = matValues.keySet().iterator();
		while (itr.hasNext()) {
			String st = itr.next();
			keys.add(st);
		}
		
		Collections.sort(keys);
		
		table = new TwoPanelsTable(propertiesPanel, keys, TwoPanelsTable.COMPONENT_JTEXTFIELD, 160);
		table.setHeader(bundle.getString("dlgMaterial_msg5"), bundle.getString("dlgMaterial_msg6"));
		table.setColors(Color.BLACK, Color.GREEN);
		table.enable();
		table.setEnabled(false);
		
		for (int i = 0; i < keys.size(); i++) {
			table.setComponentValue(i, matValues.get(keys.get(i)));
		}
		
		if (Material.requiresDamageLaw(combinable.getMaterialsMap().get(materialsList.get(0)))) {
			
			// ---------------------------------------------------------------------
			Dimension dimPanelCombo = new Dimension(290, 35);
			Dimension dimComboBox = new Dimension(270, 20);
			
			JPanel panel1 = new JPanel();
			panel1.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 5));
			this.setDimensionComponent(panel1, dimPanelCombo);

			// ComboBox
			ArrayList<String> idDamageLawList = combinable.getValidInelasticLawTypes();
			
			cmbDamageLaw = new JComboBox<String>();
			for (int i = 0; i < idDamageLawList.size(); i++) {
				cmbDamageLaw.addItem(idDamageLawList.get(i));
			}		
			
			try {
				cmbDamageLaw.setSelectedItem(InelasticLaw.getDescription(combinable.getMaterialsMap().get(materialsList.get(0)).getDamageLaw()));
			} catch (NullPointerException e) {
				// cmbDamageLaw.setSelectedIndex(0);
			}
			
			cmbDamageLaw.setPreferredSize(dimComboBox);
			cmbDamageLaw.setEnabled(false);
			cmbDamageLaw.addActionListener(this);
			panel1.add(cmbDamageLaw);
			
			propertiesPanel.add(panel1);
			
			// ----------------------------------------------------------------------
			
			ArrayList<String> keys1 = new ArrayList<String>();
			HashMap<String, Double> damValues;
			
			try {
				damValues = combinable.getMaterialsMap().get(materialsList.get(0)).getDamageLaw().getInelasticLawValues();
				Iterator<String> itr1 = damValues.keySet().iterator();
				while (itr1.hasNext()) {
					String st = itr1.next();
					keys1.add(st);
				}			
			} catch (NullPointerException e) {
				damValues = null;
				for (int i = 0; i < 6; i++) {
					keys1.add(" ");
				}			
			}
			
			Collections.sort(keys1);
			
			table1 = new TwoPanelsTable(propertiesPanel, keys1, TwoPanelsTable.COMPONENT_JTEXTFIELD, 160);
			table1.setHeader(bundle.getString("dlgMaterial_msg5"), bundle.getString("dlgMaterial_msg6"));
			table1.setColors(Color.BLACK, Color.GREEN);
			table1.enable();
			table1.setEnabled(false);
			
			try {
				for (int i = 0; i < keys1.size(); i++) {
					table1.setComponentValue(i, damValues.get(keys1.get(i)));
				}				
			} catch (NullPointerException e) {
				for (int i = 0; i < keys1.size(); i++) {
					table1.setComponentValue(i, keys1.get(i));
				}	
			}
		}
	
		return propertiesPanel;
	}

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

		btnClose = new JButton(bundle.getString("btnClose"));
		this.setDimensionComponent(btnClose, dimButtons);
		btnClose.addActionListener(this);
		getRootPane().setDefaultButton(btnClose);
				
		JPanel panelButtons2 = new JPanel();
		this.setDimensionComponent(panelButtons2, new Dimension(w, 35));
		panelButtons2.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 5));

		panelButtons2.add(btnClose);
		panelButtons.add(panelButtons1);
		panelButtons.add(panelButtons2);

		return panelButtons;
	}

	/** Updates the material names.
	 * @return materialNames
	 */
	private String[] updatesMaterialNames() {
		materialsList = combinable.getMaterialsKeys();

		int nMat = materialsList.size();
		materialNames = new String[nMat];

		for (int i = 0; i < nMat; i++) {
			materialNames[i] = materialsList.get(i);
		}

		return materialNames;		
	}

	/** 
	 * Updates the material properties. 
	 * @param mat The Material
	 */
	private void updateMatPropertiesPanel(String mat) {
		HashMap<String, Double> matValues = combinable.getMaterialValues(mat);
		 
		if (matValues != null) {
			ArrayList<String> keys = new ArrayList<String>();

			Iterator<String> itr = matValues.keySet().iterator();
			while (itr.hasNext()) {
				String st = itr.next();
				keys.add(st);
			}
			
			Collections.sort(keys);
			
			table.updateLeftList(keys);
			
			for (int i = 0; i < keys.size(); i++) {
				table.setComponentValue(i, matValues.get(keys.get(i)));
			}

			table.setEnabled(false);
			table.setForeground(new Color(0, 255, 0));
			table.setBackground(new Color(0, 0, 0));
			
			table.repaint();
			
			if (Material.requiresDamageLaw(combinable.getMaterialsMap().get(mat))) {	
				try {
					cmbDamageLaw.setSelectedItem(InelasticLaw.getDescription(combinable.getMaterialsMap().get(mat).getDamageLaw()));
				} catch (NullPointerException e) {
					// cmbDamageLaw.setSelectedIndex(0);
				}
				
				// ----------------------------------------------------------------------
				
				ArrayList<String> keys1 = new ArrayList<String>();
				HashMap<String, Double> damValues;
				
				try {
					damValues = combinable.getMaterialsMap().get(mat).getDamageLaw().getInelasticLawValues();
					Iterator<String> itr1 = damValues.keySet().iterator();
					while (itr1.hasNext()) {
						String st = itr1.next();
						keys1.add(st);
					}			
				} catch (NullPointerException e) {
					damValues = null;
					for (int i = 0; i < 6; i++) {
						keys1.add(" ");
					}			
				}
				
				Collections.sort(keys1);
				
				table1.updateLeftList(keys1);
				
				try {
					for (int i = 0; i < keys1.size(); i++) {
						table1.setComponentValue(i, damValues.get(keys1.get(i)));
					}					
				} catch (NullPointerException e) {
					for (int i = 0; i < keys1.size(); i++) {
						table1.setComponentValue(i, keys1.get(i));
					}					
				}
				
				table1.setEnabled(false);
				table1.setForeground(new Color(0, 255, 0));
				table1.setBackground(new Color(0, 0, 0));
				
				table1.repaint();
			}
		}
	}

	/** 
	 * Updates the parameters of the damage law. 
	 * @param dam The DamageLaw description
	 */
	private void updateDamageLawParameters(String dam) {
		HashMap<String, Double> damValues;
		
		try {
			if (dam.equals(InelasticLaw.getDescription(combinable.getMaterialsMap().get(materialsList.get(matIndex)).getDamageLaw()))) {
				damValues = combinable.getMaterialsMap().get(materialsList.get(matIndex)).getDamageLaw().getInelasticLawValues();
			} else {
				damValues = combinable.getInelasticLawParametersDefault(dam);	
			}
		} catch (NullPointerException e) {
			damValues = combinable.getInelasticLawParametersDefault(dam);
		}
		 
		if (damValues != null) {
			ArrayList<String> keys1 = new ArrayList<String>();

			Iterator<String> itr = damValues.keySet().iterator();
			while (itr.hasNext()) {
				String st = itr.next();
				keys1.add(st);
			}
			
			Collections.sort(keys1);
			
			table1.updateLeftList(keys1);
			
			for (int i = 0; i < keys1.size(); i++) {
				table1.setComponentValue(i, damValues.get(keys1.get(i)));
			}
		}
	}	
	
	/**
	 * Adds a new material.
	 */
	private void addMaterial() {
		String currentMatMedia = (String) (cmbMatMedia.getSelectedItem());
		MaterialNameDialog dlg = new MaterialNameDialog(frame, this, this.materialNames, currentMatMedia);

		if (dlg.getOptionButton() == 0) {
			
			String newName = dlg.getName();
		
			combinable.addMaterial(newName, currentMatMedia, combinable.getValidMaterialMap(currentMatMedia));
						
			listPanel.setListData(this.updatesMaterialNames());
			listPanel.repaint();
			listPanel.setSelectedValue(newName, true);
			matIndex = listPanel.getSelectedIndex();

			table.setEnabled(true);
			table.setForeground(new Color(0, 0, 0));
			table.setBackground(Color.WHITE);
			
			if (Material.requiresDamageLaw(combinable.getMaterialsMap().get(materialsList.get(matIndex)))) {
				cmbDamageLaw.setEnabled(true);
				table1.setEnabled(true);
				table1.setForeground(new Color(0, 0, 0));
				table1.setBackground(Color.WHITE);			
			}
			
			btnApply.setEnabled(true);
			btnAdd.setEnabled(false);
			btnRemove.setEnabled(false);
			btnModify.setEnabled(false);
			cmbMatMedia.setEnabled(false);
			listPanel.setEnabled(false);
		}
	}	

	/**
	 * Removes a material from the list, as long as it's not used.
	 */
	@SuppressWarnings("deprecation")
	private void removeMaterial() {
		if (listPanel.getSelectedValues().length != 0) {
			String matName = materialsList.get(matIndex);

			int value;
			value = JOptionPane.showConfirmDialog(this, bundle.getString("dlgMaterial_msg7") + matName, bundle.getString("dlgAlertMsg1"), JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

			if (value == JOptionPane.YES_OPTION) {
				int total = 0;
		
				if ((!sectionsList.isEmpty())) {
					
					for (int i = 0; i < combinable.getUsedMaterialsList().size(); i++) {
							if (materialsList.get(matIndex).equals(combinable.getUsedMaterialsList().get(i))) {
								total++;
								i = combinable.getUsedMaterialsList().size();
							}
					}
					
					if ((total != 0) || (materialsList.size() == 1.0)) {
						String msg = bundle.getString("dlgMaterial_msg14");
						frame.getStatusBar().addText(msg);
						JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
					} else {
						combinable.removeMaterial(materialsList.get(matIndex));
						materialsList = combinable.getMaterialsKeys();
						listPanel.setListData(this.updatesMaterialNames());
						listPanel.repaint();
						listPanel.setSelectedIndex(0);
					}
				} else {
					combinable.removeMaterial(materialsList.get(matIndex));
					materialsList = combinable.getMaterialsKeys();
					listPanel.setListData(this.updatesMaterialNames());
					listPanel.repaint();
					listPanel.setSelectedIndex(0);
				}			
			}
		}
	}	

	/** 
	 * Modifies a material from the list.
	 */
	@SuppressWarnings("deprecation")
	private void modifyMaterial() {
		if (listPanel.getSelectedValues().length != 0) {
			matIndex = listPanel.getSelectedIndex();
			
			table.setEnabled(true);
			table.setForeground(new Color(0, 0, 0));
			table.setBackground(Color.WHITE);
			
			if (Material.requiresDamageLaw(combinable.getMaterialsMap().get(materialsList.get(matIndex)))) {
				cmbDamageLaw.setEnabled(true);
				table1.setEnabled(true);
				table1.setForeground(new Color(0, 0, 0));
				table1.setBackground(Color.WHITE);			
			}
			
			btnApply.setEnabled(true);
			btnAdd.setEnabled(false);
			btnRemove.setEnabled(false);
			btnModify.setEnabled(false);
			cmbMatMedia.setEnabled(false);
			listPanel.setEnabled(false);
		}
	}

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

	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) {

		if (e.getSource() == btnApply) {		
			String mat = materialsList.get(this.matIndex);

			ArrayList<String> keys = new ArrayList<String>();
			Iterator<String> itr = combinable.getMaterialValues(mat).keySet().iterator();
			while (itr.hasNext()) {
				keys.add(itr.next());
			}
			
			Collections.sort(keys);

			int cont = combinable.getMaterialValues(mat).keySet().size();
			for (int i = 0; i < cont; i++) {
				Double value = ((Double) table.getComponentValue(i));
				combinable.getMaterialValues(mat).put(keys.get(i), value);
			}
			
			if (Material.requiresDamageLaw(combinable.getMaterialsMap().get(materialsList.get(matIndex)))) {
				if (cmbDamageLaw.getSelectedItem() != null) {
					String damageLaw = (String) cmbDamageLaw.getSelectedItem();
					
					HashMap<String, Double> parameters = new HashMap<String, Double>();
					
					ArrayList<String> keys1 = new ArrayList<String>();
					Iterator<String> itr1 = InelasticLaw.getParameters(damageLaw).keySet().iterator();
					while (itr1.hasNext()) {
						keys1.add(itr1.next());
					}
					
					Collections.sort(keys1);
					
					for (int i = 0; i < keys1.size(); i++) {
						Double value = ((Double) table1.getComponentValue(i));
						parameters.put(keys1.get(i), value);
					}
					
					this.combinable.getMaterialsMap().get(mat).setDamageLaw(InelasticLaw.createInstance(damageLaw, parameters));	
				}
			}
			
			table.setEnabled(false);
			
			if (Material.requiresDamageLaw(combinable.getMaterialsMap().get(materialsList.get(matIndex)))) {
				cmbDamageLaw.setEnabled(false);
				table1.setEnabled(false);
			}
			
			btnApply.setEnabled(false);
			btnAdd.setEnabled(true);
			btnRemove.setEnabled(true);
			btnModify.setEnabled(true);
			cmbMatMedia.setEnabled(true);
			listPanel.setEnabled(true);
				
			// this.setVisible(true);
			
		} else if (e.getSource() == btnAdd) {
			this.addMaterial();
			
		} else if (e.getSource() == btnRemove) {
			this.removeMaterial();
			
		} else if (e.getSource() == btnModify) {
			this.modifyMaterial();
			
		} else if (e.getSource() == cmbDamageLaw) {
			this.updateDamageLawParameters((String) cmbDamageLaw.getSelectedItem()); 
			
		} else {
			this.setVisible(false);
			this.dispose();		
		}
	}
	
	/** 
	 * Sets a material media to show. 
	 * @param mat The material
	 */			
	private void setMaterialMediaToShow(String mat) {
		for (int i = 0; i < cmbMatMedia.getItemCount(); i++) {
			if (cmbMatMedia.getItemAt(i).equals(Material.getNameOfInstance(combinable.getMaterialsMap().get(mat)))) {
				cmbMatMedia.setSelectedIndex(i);
				i = cmbMatMedia.getItemCount();
			}
		}
	}
}
