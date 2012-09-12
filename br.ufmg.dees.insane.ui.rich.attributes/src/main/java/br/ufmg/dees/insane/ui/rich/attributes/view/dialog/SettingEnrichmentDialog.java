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
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import br.ufmg.dees.insane.commons.view.GeneralPanelsTable;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;

/**
 * This class allows the user to create new materials.
 * @author Cordeiro, Debora & Pitangueira, Roque
 * @since 01/10/2007
 * @version 08/07/2009
 */
public class SettingEnrichmentDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
	public static final int CANCEL_OPTION = 1;
	private JButton btnClose;
	private JButton btnAdd, btnRemove, btnModify, btnApply;

	private JPanel propertiesPanel;
	private JPanel propMonPanel;
	private JPanel sectionPanel;
	private JScrollPane jScrollPane;

	private JList<String> listPanel;
	private GeneralPanelsTable table;
	private InternalInterface intFrame;
	private InsaneInterface frame;
	private int w;
	private Container container;
	private NumberFormat nf;
	private ResourceBundle bundle;
	private ArrayList<String> enrichmentList;
	private ArrayList<String> sectionsList;
	private int enrIndex;
	private String[] enrichmentNames;
	private JComboBox<String> cmbMatMedia;
	private ArrayList<String> keys = new ArrayList<String>();
	private ArrayList<String> header;
	private int numMon;

	// Gambiarra
	private ArrayList<String> gambiarra = new ArrayList<String>();

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceCrossSection
	 */
	public SettingEnrichmentDialog(InternalInterface parent) {
		this.intFrame = parent;
		this.frame = (InsaneInterface) intFrame.getOwner();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		this.gambiarra.add("E1-Polinomial");
		this.enrichmentList = new ArrayList<String>();
		enrichmentList.add(bundle.getString("dlgEnrichment_msg0"));
		enrichmentList.add(bundle.getString("dlgEnrichment_msg1"));
		enrichmentList.add(bundle.getString("dlgEnrichment_msg2"));
		this.w = 500;
		this.setTitle(bundle.getString("dlgEnrichment_msg3"));
		this.setDimensionComponent(this, new Dimension(w, 355));
		this.setLocationRelativeTo(frame);
		this.setResizable(false);
		this.setModal(true);
		this.validate();
		init();
	}

	/** Initializes the components of the dialog. */
	public void init() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);
		nf = (DecimalFormat) NumberFormat.getNumberInstance(Locale.UK);
		nf.setMaximumFractionDigits(3);
		nf.setMinimumFractionDigits(3);
		this.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
		container = getContentPane();
		container.add(BorderLayout.NORTH, getEnrichmentPanel());
		container.add(BorderLayout.SOUTH, getButtonsPanel());
	}

	/**
	 * Return the tab Restraints.
	 * @return sectionPanel
	 */
	private JPanel getEnrichmentPanel() {
		sectionPanel = new JPanel();

		this.setDimensionComponent(sectionPanel, new Dimension(w, 220));
		sectionPanel.setLayout(new BoxLayout(sectionPanel, BoxLayout.X_AXIS));
		sectionPanel.add(getEnrichmentListPanel());
		sectionPanel.add(getPropertiesPanel());

		return sectionPanel;
	}

	/**
	 * @return materialPanel
	 */
	private JPanel getEnrichmentListPanel() {
		Dimension dimMaterialPanel = new Dimension(200, 220);
		Dimension dimPanelCombo = new Dimension(200, 60);
		Dimension dimComboBox = new Dimension(180, 25);
		Dimension dimPanelList = new Dimension(200, 160);
		Dimension dimScrollPanel = new Dimension(180, 125);

		// ---------------------------------------------------------------------

		JPanel panel1 = new JPanel();
		panel1.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgEnrichment_msg4")));
		panel1.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 5));
		this.setDimensionComponent(panel1, dimPanelCombo);

		// ComboBox
		ArrayList<String> idEnrichmentList = new ArrayList<String>();
		idEnrichmentList.add(bundle.getString("dlgEnrichment_msg0"));
		idEnrichmentList.add(bundle.getString("dlgEnrichment_msg1"));
		idEnrichmentList.add(bundle.getString("dlgEnrichment_msg2"));

		cmbMatMedia = new JComboBox<String>();
		for (int i = 0; i < idEnrichmentList.size(); i++) {
			cmbMatMedia.addItem(idEnrichmentList.get(i));
		}
		cmbMatMedia.setPreferredSize(dimComboBox);
		cmbMatMedia.setSelectedIndex(0);

		panel1.add(cmbMatMedia);

		// ----------------------------------------------------------------------

		JPanel panel2 = new JPanel();
		panel2.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMaterial_msg2")));
		panel2.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 5));
		this.setDimensionComponent(panel2, dimPanelList);

		listPanel = new JList<String>(updatesEnrichmentNames());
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

					enrIndex = listPanel.getSelectedIndex();

					ArrayList<String> enrList = gambiarra;
					String enr = enrList.get(enrIndex);
					updateEnrPropertiesPanel(enr);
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

		JPanel enrichmentPanel = new JPanel();
		enrichmentPanel.setLayout(new BoxLayout(enrichmentPanel, BoxLayout.Y_AXIS));
		this.setDimensionComponent(enrichmentPanel, dimMaterialPanel);

		enrichmentPanel.add(panel1);
		enrichmentPanel.add(panel2);

		return enrichmentPanel;
	}

	/**
	 * @return propertiesPanel
	 */
	private JPanel getPropertiesPanel() {
		propMonPanel = new JPanel();
		Dimension dimPanelP = new Dimension(290, 220);
		propMonPanel.setLayout(new BoxLayout(propMonPanel, BoxLayout.Y_AXIS));
		this.setDimensionComponent(propMonPanel, dimPanelP);

		propertiesPanel = new JPanel();
		Dimension dimPanelC2 = new Dimension(290, 170);
		propertiesPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMaterial_msg3")));
		propertiesPanel.setLayout(new BoxLayout(propertiesPanel, BoxLayout.X_AXIS));
		this.setDimensionComponent(propertiesPanel, dimPanelC2);

		jScrollPane = new JScrollPane();
		jScrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
		jScrollPane.setSize(290, 220);
		jScrollPane.setPreferredSize(new Dimension(290, 220));
		jScrollPane.setAutoscrolls(true);

		propertiesPanel.add(jScrollPane);

		header = new ArrayList<String>();
		header.add("X");
		header.add("Y");
		header.add("Z");
		keys = new ArrayList<String>();
		keys.add("");

		table = new GeneralPanelsTable(header, keys, GeneralPanelsTable.COMPONENT_JTEXTFIELD, 85);

		jScrollPane.setViewportView(table);

		// if (enrichmentList.isEmpty()) {
		// intFrame.getCombinable().addMaterial("Material", "LinearElasticIsotropic",
		// intFrame.getCombinable().getValidMaterialMap("LinearElasticIsotropic"));
		// }

		JPanel panelMonomios = new JPanel();
		Dimension dimPanelM = new Dimension(290, 50);
		panelMonomios.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgEnrichment_msg5")));
		this.setDimensionComponent(panelMonomios, dimPanelM);
		panelMonomios.setLayout(null);

		JLabel label1 = new JLabel(bundle.getString("dlgEnrichment_msg6"));
		label1.setBounds(10, 15, 200, 25);
		panelMonomios.add(label1);

		JTextField textMon = new JTextField();
		textMon.setBounds(175, 13, 75, 30);
		textMon.setForeground(Color.black);
		textMon.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent evt) {
				try {
					// propertiesPanel.removeAll();
					String s = evt.getActionCommand();
					numMon = Integer.parseInt(s);
					keys = new ArrayList<String>(numMon);
					for (int i = 0; i < numMon; i++) {
						keys.add("");
					}
					header = new ArrayList<String>();

					header.add("X");
					header.add("Y");
					header.add("Z");

					jScrollPane.remove(table);
					// propertiesPanel.remove(table.getjScrollPane());
					// table.getjScrollPane().removeAll();
					table = new GeneralPanelsTable(header, keys, GeneralPanelsTable.COMPONENT_JTEXTFIELD, 85);

					jScrollPane.setViewportView(table);

					jScrollPane.repaint();
					jScrollPane.updateUI();
				} catch (Exception e) {
					JOptionPane.showMessageDialog(propMonPanel, bundle.getString("dlgEnrichment_msg7"));
				}
			}

		});
		panelMonomios.add(textMon);

		propMonPanel.add(panelMonomios);
		propMonPanel.add(propertiesPanel);

		// HashMap<String, Double> matValues = combinable.getMaterialValues(enrichmentList.get(0));
		// Iterator<String> itr = matValues.keySet().iterator();
		// while (itr.hasNext()) {
		// String st = itr.next();
		// keys.add(st);
		// }

		return propMonPanel;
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
		btnClose.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent evt) {
				dispose();

			}
		});

		JPanel panelButtons2 = new JPanel();
		this.setDimensionComponent(panelButtons2, new Dimension(w, 35));
		panelButtons2.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 5));

		panelButtons2.add(btnClose);
		panelButtons.add(panelButtons1);
		panelButtons.add(panelButtons2);

		return panelButtons;
	}

	/**
	 * Updates the material names.
	 * @return materialNames
	 */
	private String[] updatesEnrichmentNames() {
		// materialsList = combinable.getMaterialsKeys();
		int nEnrch = gambiarra.size();
		enrichmentNames = new String[nEnrch];

		for (int i = 0; i < nEnrch; i++) {
			enrichmentNames[i] = gambiarra.get(i);
		}
		return enrichmentNames;

	}

	/**
	 * Updates the names CrossSections.
	 * @param enr The MeshMaterial
	 */
	private void updateEnrPropertiesPanel(String enr) {

		// HashMap<String, Double> matValues = combinable.getMaterialValues(enr);
		//
		// if (matValues != null) {
		// ArrayList<String> keys = new ArrayList<String>();
		//
		// Iterator<String> itr = matValues.keySet().iterator();
		// while (itr.hasNext()) {
		// String st = itr.next();
		// keys.add(st);
		// }
		// Collections.sort(keys);
		//
		//
		// for (int i = 0; i < keys.size(); i++) {
		// table.setComponentValue(i, matValues.get(keys.get(i)));
		// }
		//
		// table.setEnabled(false);
		// table.setForeground(new Color(0, 255, 0));
		// table.setBackground(new Color(0, 0, 0));
		//
		// table.repaint();
		// }
	}

	/**
	 * Adds a new material.
	 */
	private void addEnriquecimento() {
		String currentEnrMedia = (String) (cmbMatMedia.getSelectedItem());
		EnrichmentNameDialog dlg = new EnrichmentNameDialog(frame, this, this.enrichmentNames, currentEnrMedia);

		if (dlg.getOptionButton() == 0) {
			String newName = dlg.getName();

			// combinable.addMaterial(newName, currentMatMedia,
			// combinable.getValidMaterialMap(currentMatMedia));

			gambiarra.add(newName);

			listPanel.setListData(this.updatesEnrichmentNames());
			listPanel.repaint();
			listPanel.setSelectedValue(newName, true);
			enrIndex = listPanel.getSelectedIndex();

			table.setEnabled(true);
			table.setForeground(new Color(0, 0, 0));
			table.setBackground(Color.WHITE);

			btnApply.setEnabled(true);
			btnAdd.setEnabled(false);
			btnRemove.setEnabled(false);
			btnModify.setEnabled(false);
		}

	}

	/**
	 * Removes a material from the list, as long as it's not used.
	 */
	@SuppressWarnings("deprecation")
	private void removeMaterial() {
		if (listPanel.getSelectedValues().length != 0) {
			String matName = gambiarra.get(enrIndex);

			int value;
			value = JOptionPane.showConfirmDialog(this, "" + matName, "", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

			if (value == JOptionPane.YES_OPTION) {
				int total = 0;

				if ((!sectionsList.isEmpty())) {

					// for (int i = 0; i < combinable.getUsedMaterialsList().size(); i++) {
					// if (combinable.getUsedMaterialsList().get(i).equals(gambiarra.get(enrIndex)))
					// {
					// total++;
					// i = sectionsList.size();
					// }
					// }

					if ((total != 0) || (gambiarra.size() == 1.0)) {
						String msg = "";
						frame.getStatusBar().addText(msg);
						JOptionPane.showMessageDialog(this, msg, "", JOptionPane.WARNING_MESSAGE);
					} else {
						// combinable.removeMaterial(gambiarra.get(enrIndex));
						// enrichmentList = combinable.getMaterialsKeys();
						listPanel.setListData(this.updatesEnrichmentNames());
						listPanel.repaint();
						listPanel.setSelectedIndex(0);
					}
				} else {
					// combinable.removeMaterial(gambiarra.get(enrIndex));
					// enrichmentList = combinable.getMaterialsKeys();
					listPanel.setListData(this.updatesEnrichmentNames());
					listPanel.repaint();
					listPanel.setSelectedIndex(0);
				}

			}
		}

	}

	/**
	 * Modifies a cross section from a FEM Model.
	 */
	@SuppressWarnings("deprecation")
	private void modifyMaterial() {
		if (listPanel.getSelectedValues().length != 0) {
			enrIndex = listPanel.getSelectedIndex();

			table.setEnabled(true);
			table.setForeground(new Color(0, 0, 0));
			table.setBackground(Color.WHITE);
			btnApply.setEnabled(true);
			btnAdd.setEnabled(false);
			btnRemove.setEnabled(false);
			btnModify.setEnabled(false);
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
			table.setEnabled(false);

			btnApply.setEnabled(false);
			btnAdd.setEnabled(true);
			btnRemove.setEnabled(true);
			btnModify.setEnabled(true);

			this.setVisible(true);
		} else if (e.getSource() == btnAdd) {
			this.addEnriquecimento();
		} else if (e.getSource() == btnRemove) {
			this.removeMaterial();
		} else if (e.getSource() == btnModify) {
			this.modifyMaterial();
		} else {
			this.setVisible(false);
			this.dispose();
		}
	}

	// public static void main(String[] args) {
	//
	// InternalInterface intInt = new InternalInterface();
	// SettingEnrichmentDialog dlg = new SettingEnrichmentDialog(intInt);
	// dlg.setVisible(true);
	//
	// }

}
