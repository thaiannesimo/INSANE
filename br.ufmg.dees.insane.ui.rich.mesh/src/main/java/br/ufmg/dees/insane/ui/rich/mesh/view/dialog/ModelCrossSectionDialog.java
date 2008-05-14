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
import java.util.ListIterator;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ScrollPaneConstants;
import javax.swing.table.DefaultTableModel;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.section.MeshSection;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;

/**
 * This class represents a dialog to set a cross section to MeshModel.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 23/10/2007
 * @version 23/10/2007
 */
public class ModelCrossSectionDialog extends JDialog implements ActionListener {

	private static final long		serialVersionUID	= 1L;
	public static final int			OK_OPTION			= 0;
	public static final int			CANCEL_OPTION		= 1;
	private JButton					btnClose;
	private JButton					btnAdd, btnRemove, btnModify;
	private InternalInterfaceMesh	intFrame;
	private InsaneInterface			frame;
	private int						w;
	private Container				container;
	private NumberFormat			nf;
	private ResourceBundle			bundle;
	private MeshPrepModel			meshModel;
	private int						secIndex;
	private JComboBox				cmbDegeneration;
	private JCheckBox				chkLabelOn;
	private JTable					tableSection;
	private DTableModel				sectionTabModel;
	private String[]				columnName;
	private PrepViewState			state;

// ****************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceMesh
	 */
	public ModelCrossSectionDialog(InternalInterfaceMesh parent) {
		this.intFrame = parent;
		this.frame = (InsaneInterface) intFrame.getOwner();
		this.meshModel = intFrame.getController().getMeshModel();
		this.state = (PrepViewState) this.intFrame.getView().getViewState();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		this.w = 485;
		init();
		this.setTitle(bundle.getString("dlgCrossSec_msg0"));
		this.setDimensionComponent(this, new Dimension(w, 400));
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

		container = getContentPane();
		container.add(BorderLayout.NORTH, getMainPanel());
		container.add(BorderLayout.SOUTH, getButtonsPanel());
	}

// ****************************************************************************

	/**
	 * Return the tab Restraints.
	 * @return mainPanel
	 */ 
	private JPanel getMainPanel() {
		JPanel mainPanel = new JPanel();
		this.setDimensionComponent(mainPanel, new Dimension(w, 330));
		mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));

		mainPanel.add(getSectionsModePanel());
		mainPanel.add(getSectionsPanel());

		return mainPanel;
	}

// ****************************************************************************

	/**
	 * @return sectionsModePanel
	 */
	private JPanel getSectionsModePanel() {
		Dimension dimPanel = new Dimension(w, 55);
		Dimension dimComboBox = new Dimension(w - 20, 25);

		JPanel sectionsModePanel = new JPanel();
		sectionsModePanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgCrossSec_msg15")));
		sectionsModePanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
		this.setDimensionComponent(sectionsModePanel, dimPanel);

		// ComboBox
		cmbDegeneration = new JComboBox();
		cmbDegeneration.addItem(bundle.getString("dlgCrossSec_msg16")); // Generic
																		// section
		cmbDegeneration.addItem(bundle.getString("dlgCrossSec_msg17")); // Retangular
																		// section
																		// ( b e
																		// h = ?
																		// )
		cmbDegeneration.addItem(bundle.getString("dlgCrossSec_msg18")); // Circular
																		// section
																		// ( R =
																		// ? )
		cmbDegeneration.addItem(bundle.getString("dlgCrossSec_msg19")); // Shape
																		// I (
																		// bf,
																		// tf,
																		// h, tw
																		// = ? )
		cmbDegeneration.addItem(bundle.getString("dlgCrossSec_msg20")); // Section
																		// generate
																		// by an
																		// editor
		cmbDegeneration.addItem(bundle.getString("dlgCrossSec_msg21")); // Section
																		// with
																		// only
																		// one
																		// layer
																		// ( t =
																		// ? )
		cmbDegeneration.addItem(bundle.getString("dlgCrossSec_msg22")); // Section
																		// with
																		// more
																		// layers
																		// ( t =
																		// t1+t2+...tn
																		// )
		cmbDegeneration.addItem(bundle.getString("dlgCrossSec_msg29")); // Microplane
																		// section
		cmbDegeneration.setPreferredSize(dimComboBox);
		cmbDegeneration.setSelectedIndex(0);

		sectionsModePanel.add(cmbDegeneration);

		return sectionsModePanel;
	}

// ****************************************************************************

	/**
	 * @return sectionsPanel
	 */
	private JPanel getSectionsPanel() {
		Dimension dimSectionsPanel = new Dimension(w, 275);

		Dimension dimPanel1a = new Dimension(345, 245);
		Dimension dimScrollPanel = new Dimension(345, 245);
		Dimension dimTable = new Dimension(320, 245);

		Dimension dimPanel1b = new Dimension(100, 245);
		Dimension dimButtons = new Dimension(100, 25);

		JPanel sectionsPanel = new JPanel();
		sectionsPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgCrossSec_msg1")));
		sectionsPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 0));
		this.setDimensionComponent(sectionsPanel, dimSectionsPanel);

		// ----------------------------------------------------------------------

		JPanel panel1a = new JPanel();
		panel1a.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
		this.setDimensionComponent(panel1a, dimPanel1a);

		Object[][] cells = new Object[0][3];
		columnName = new String[3];
		columnName[0] = "N";
		columnName[1] = bundle.getString("dlgCrossSec_msg4");
		columnName[2] = bundle.getString("dlgCrossSec_msg9");

		sectionTabModel = new DTableModel(0, 3);
		sectionTabModel.setDataVector(cells, columnName);

		tableSection = new JTable(sectionTabModel);
		tableSection.setVisible(true);
		tableSection.setRowHeight(25);
		tableSection.setRowSelectionAllowed(true);
		tableSection.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

		this.setTableColumnsSize();
		this.setDimensionComponent(tableSection, dimTable);

		JScrollPane scrollPanel = new JScrollPane(tableSection);
		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
		scrollPanel.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
		this.setDimensionComponent(scrollPanel, dimScrollPanel);

		panel1a.add(scrollPanel);

		this.updateSectionTable();

		// ----------------------------------------------------------------------

		JPanel panel1b = new JPanel();
		panel1b.setLayout(new BoxLayout(panel1b, BoxLayout.Y_AXIS));
		this.setDimensionComponent(panel1b, dimPanel1b);

		btnAdd = new JButton(bundle.getString("btnAdd..."));
		this.setDimensionComponent(btnAdd, dimButtons);
		btnAdd.addActionListener(this);

		btnRemove = new JButton(bundle.getString("btnRemove..."));
		this.setDimensionComponent(btnRemove, dimButtons);
		btnRemove.addActionListener(this);

		btnModify = new JButton(bundle.getString("btnModify"));
		this.setDimensionComponent(btnModify, dimButtons);
		btnModify.addActionListener(this);

		chkLabelOn = new JCheckBox();
		this.setDimensionComponent(chkLabelOn, dimButtons);
		chkLabelOn.setText(bundle.getString("dlgCrossSec_msg27"));
		chkLabelOn.setSelected(state.getFaceVisualizable().isSectionIdOn());
		chkLabelOn.addActionListener(this);

		if (meshModel.getSectionsList().isEmpty()) {
			btnAdd.setEnabled(true);
			btnRemove.setEnabled(false);
			btnModify.setEnabled(false);
		} else {
			btnAdd.setEnabled(true);
			btnRemove.setEnabled(true);
			btnModify.setEnabled(true);
		}

		panel1b.add(btnAdd);
		panel1b.add(this.includeSpace());
		panel1b.add(btnModify);
		panel1b.add(this.includeSpace());
		panel1b.add(btnRemove);
		panel1b.add(this.includeSpace());
		panel1b.add(chkLabelOn);

		// ----------------------------------------------------------------------

		sectionsPanel.add(panel1a);
		sectionsPanel.add(panel1b);

		return sectionsPanel;
	}

// ****************************************************************************

	/**
	 * @return panelButtons
	 */
	private JPanel getButtonsPanel() {
		Dimension dimButtons = new Dimension(100, 25);

		btnClose = new JButton(bundle.getString("btnClose"));
		this.setDimensionComponent(btnClose, dimButtons);
		btnClose.addActionListener(this);
		getRootPane().setDefaultButton(btnClose);

		JPanel panelButtons = new JPanel();
		this.setDimensionComponent(panelButtons, new Dimension(w, 35));
		panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 5));

		panelButtons.add(btnClose);

		return panelButtons;
	}

// ****************************************************************************

	/** Adds a new cross section to a FEM Model. */
	private void addCrossSection() {
		if (!meshModel.getMaterialsList().isEmpty()) {
			switch (cmbDegeneration.getSelectedIndex()) {
				case 0: // Generic
					SectionGenericDialog dlg0 = new SectionGenericDialog(frame, meshModel, null);
					if (dlg0.getOptionButton() == 0) {
						updateSectionTable();
						btnRemove.setEnabled(true);
						btnModify.setEnabled(true);
					}
					break;
				case 1: // Retangular
					SectionRetangularDialog dlg1 = new SectionRetangularDialog(frame, meshModel, null);
					if (dlg1.getOptionButton() == 0) {
						updateSectionTable();
						btnRemove.setEnabled(true);
						btnModify.setEnabled(true);
					}
					break;
				case 2: // Circular
					SectionCircularDialog dlg2 = new SectionCircularDialog(frame, meshModel, null);
					if (dlg2.getOptionButton() == 0) {
						updateSectionTable();
						btnRemove.setEnabled(true);
						btnModify.setEnabled(true);
					}
					break;
				case 3: // Shape I
					SectionShapeIDialog dlg3 = new SectionShapeIDialog(frame, meshModel, null);
					if (dlg3.getOptionButton() == 0) {
						updateSectionTable();
						btnRemove.setEnabled(true);
						btnModify.setEnabled(true);
					}
					break;
				case 4: // Discrete
					JOptionPane.showMessageDialog(this, "Not implemented yet", bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
					break;
				case 5: // Thickness
					SectionThicknessDialog dlg5 = new SectionThicknessDialog(frame, meshModel, null);
					if (dlg5.getOptionButton() == 0) {
						updateSectionTable();
						btnRemove.setEnabled(true);
						btnModify.setEnabled(true);
					}
					break;
				case 6: // Layers (Thickness)
					SectionLayersDialog dlg6 = new SectionLayersDialog(frame, meshModel, null);
					if (dlg6.getOptionButton() == 0) {
						updateSectionTable();
						btnRemove.setEnabled(true);
						btnModify.setEnabled(true);
					}
					break;
				case 7: // Microplane
					SectionMicroplaneDialog dlg7 = new SectionMicroplaneDialog(frame, meshModel, null);
					if (dlg7.getOptionButton() == 0) {
						updateSectionTable();
						btnRemove.setEnabled(true);
						btnModify.setEnabled(true);
					}
					break;
				default:
					break;
			}
		} else {
			Toolkit.getDefaultToolkit().beep();
			String msg = bundle.getString("dlgMaterial_msg13");
			frame.getStatusBar().addText(msg);
			JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
		}
	}

// ****************************************************************************

	/** 
	 * Removes a cross section from a FEM Model. 
	 */
	private void removeCrossSection() {
		if (!meshModel.getSectionsList().isEmpty()) {
			secIndex = tableSection.getSelectedRow();
			String sectionToRemove = meshModel.getSectionsList().get(secIndex).getLabel();

			int value;
			value = JOptionPane.showConfirmDialog(this, bundle.getString("dlgCrossSec_msg6") + sectionToRemove, bundle.getString("dlgAlertMsg1"), JOptionPane.YES_NO_OPTION,
					JOptionPane.WARNING_MESSAGE);
			if (value == JOptionPane.YES_OPTION) {
				meshModel.getSectionsList().remove(secIndex);
				updateSectionTable();

				HalfEdgeDataStructure dataStructure = this.meshModel.getDataStructure();
				ListIterator<Face> itr = dataStructure.getFacesList().listIterator();
				while (itr.hasNext()) {
					Face face = itr.next();
					String sectionId = (String) face.getValue("CROSSSECTION");
					if (sectionId.equals(sectionToRemove)) {
						face.setValue("CROSSSECTION", bundle.getString("dlgCrossSec_msg26")); // Nenhuma
					}
				}
				this.intFrame.getView().getDrawingArea().repaint();

				if (meshModel.getSectionsList().isEmpty()) {
					btnRemove.setEnabled(false);
					btnModify.setEnabled(false);
				}
			}
		}
	}

// ****************************************************************************

	/** 
	 * Modifies a cross section from a FEM Model. 
	 */
	private void modifyCrossSection() {
		secIndex = tableSection.getSelectedRow();

		if (secIndex >= 0) {
			MeshSection section = meshModel.getSectionsList().get(secIndex);

			if (section.getType().equalsIgnoreCase(bundle.getString("dlgCrossSec_msg10"))) { // Gen�rica
				SectionGenericDialog dlg = new SectionGenericDialog(frame, meshModel, section);
				if (dlg.getOptionButton() == 0) {
					updateSectionTable();
				}
			} else if (section.getType().equalsIgnoreCase(bundle.getString("dlgCrossSec_msg11"))) { // Retangular
				SectionRetangularDialog dlg = new SectionRetangularDialog(frame, meshModel, section);
				if (dlg.getOptionButton() == 0) {
					updateSectionTable();
				}
			} else if (section.getType().equalsIgnoreCase(bundle.getString("dlgCrossSec_msg24"))) { // Circular
				SectionCircularDialog dlg = new SectionCircularDialog(frame, meshModel, section);
				if (dlg.getOptionButton() == 0) {
					updateSectionTable();
				}
			} else if (section.getType().equalsIgnoreCase(bundle.getString("dlgCrossSec_msg25"))) { // Perfil
																									// I
				SectionShapeIDialog dlg = new SectionShapeIDialog(frame, meshModel, section);
				if (dlg.getOptionButton() == 0) {
					updateSectionTable();
				}
			} else if (section.getType().equalsIgnoreCase(bundle.getString("dlgCrossSec_msg13"))) { // Espessura
				SectionThicknessDialog dlg = new SectionThicknessDialog(frame, meshModel, section);
				if (dlg.getOptionButton() == 0) {
					updateSectionTable();
				}
			} else if (section.getType().equalsIgnoreCase(bundle.getString("dlgCrossSec_msg14"))) { // Camadas
				SectionLayersDialog dlg = new SectionLayersDialog(frame, meshModel, section);
				if (dlg.getOptionButton() == 0) {
					updateSectionTable();
				}
			} else if (section.getType().equalsIgnoreCase(bundle.getString("dlgCrossSec_msg30"))) { // Microplanos
				SectionMicroplaneDialog dlg = new SectionMicroplaneDialog(frame, meshModel, section);
				if (dlg.getOptionButton() == 0) {
					updateSectionTable();
				}
			}
		}
	}

// ****************************************************************************

	/** Sets the dimensions for the components.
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

		if (e.getSource() == btnAdd) {
			this.addCrossSection();
		} else if (e.getSource() == btnRemove) {
			this.removeCrossSection();
		} else if (e.getSource() == btnModify) {
			this.modifyCrossSection();
		} else if (e.getSource() == chkLabelOn) {
			state.getFaceVisualizable().setSectionIdOn(chkLabelOn.isSelected());
			intFrame.getView().getDrawingArea().repaint();
		} else {
			intFrame.getView().getDrawingArea().repaint();
			this.setVisible(false);
			this.dispose();
		}
	}

// ****************************************************************************

	/** Updates the name of the load cases by combination. */
	private void updateSectionTable() {
		if (!meshModel.getSectionsList().isEmpty()) {
			ArrayList<MeshSection> sectionList = meshModel.getSectionsList();

			int nSec = sectionList.size();
			Object[][] cells = new Object[nSec][3];

			for (int i = 0; i < nSec; i++) {
				cells[i][0] = i + 1;
				cells[i][1] = sectionList.get(i).getLabel();
				cells[i][2] = sectionList.get(i).getType();
			}
			sectionTabModel = new DTableModel(nSec, 3);
			sectionTabModel.setDataVector(cells, columnName);
			tableSection.setModel(sectionTabModel);
			this.setDimensionComponent(tableSection, new Dimension(320, nSec * 25));
			this.setTableColumnsSize();
			tableSection.repaint();

			meshModel.setIsModified(true);
			intFrame.setTitle("<+>  " + meshModel.getName() + " - " + intFrame.getName());
			intFrame.setFemModel(null);
			intFrame.updateMenuAndToolBarModel();
		} else {
			Object[][] cells = new Object[0][3];
			sectionTabModel = new DTableModel(0, 3);
			sectionTabModel.setDataVector(cells, columnName);
			tableSection.setModel(sectionTabModel);
			this.setTableColumnsSize();
			tableSection.repaint();
		}
	}

// ****************************************************************************

	/** Sets the size of all columns table. */
	private void setTableColumnsSize() {
		tableSection.getColumnModel().getColumn(0).setPreferredWidth(30);
		tableSection.getColumnModel().getColumn(1).setPreferredWidth(200);
		tableSection.getColumnModel().getColumn(2).setPreferredWidth(90);
	}

// ****************************************************************************

	/** This class represents a table model. */
	private class DTableModel extends DefaultTableModel {

		private static final long	serialVersionUID	= 1L;

		/**
		 * 
		 * Default constructor.
		 * @param nRows The number of rows
		 * @param nColumns The number of columns
		 */
		public DTableModel(int nRows, int nColumns) {
			super.setRowCount(nRows);
			super.setColumnCount(nColumns);
		}

		/**
		 * {@inheritDoc}
		 */
		public boolean isCellEditable(int row, int col) {
			return false;
		}
	}

// ****************************************************************************

	/** 
	 * Return a JLabel called space and put it between the buttons.
	 * @return space
	 */
	private JLabel includeSpace() {
		JLabel space = new JLabel();
		this.setDimensionComponent(space, new Dimension(10, 10));
		return space;
	}

// ****************************************************************************
}
