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
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoadCase;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoadCombination;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoading;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.util.scalarFunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarFunction.HarmonicFunction;
import br.ufmg.dees.insane.util.scalarFunction.RampFunction;
import br.ufmg.dees.insane.util.scalarFunction.ScalarFunction;

/**
 * This class represents a dialog to set loading/combination to a FEM Model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 12/10/2007
 * @version 19/10/2007
 */
public class ModelLoadingListDialog extends JDialog implements ActionListener {

	private static final long		serialVersionUID	= 1L;
	public static final int			OK_OPTION			= 0;
	public static final int			CANCEL_OPTION		= 1;
	private JButton					btnClose, btnUpdate;
	private JButton					btnAddLoading, btnRemoveLoading;
	private JButton					btnAddComb, btnRemoveComb, btnModifyComb;
	private JTextField				txtfLoadingName;
	private JList					combinationList;
	private InternalInterfaceMesh	intFrame;
	private InsaneInterface			frame;
	private int						w;
	private Container				container;
	private NumberFormat			nf;
	private ResourceBundle			bundle;
	private MeshPrepModel			meshModel;
	private int						combIndex			= 0;
	private int						loadCaseIndex		= 0;
	private JComboBox				cmbLoadType;
	private JTable					tableLoadCase, tableLoading;
	private DTableModel				loadCaseTabModel;
	private LoadingTabModel 		loadingTabModel;
	private String[]				columnName;

// ****************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceMesh
	 */
	public ModelLoadingListDialog(InternalInterfaceMesh parent) {
		this.intFrame = parent;
		this.frame = (InsaneInterface) intFrame.getOwner();
		this.meshModel = intFrame.getController().getMeshModel();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
		this.w = 440;
		this.setTitle(bundle.getString("dlgLoading_msg0"));
		this.setDimensionComponent(this, new Dimension(w, 560));
		init();
		this.setLocationRelativeTo(frame);
		this.setResizable(false);
		//this.setModal(true);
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
		
		this.verifyExistentLoadings();
	}

// ****************************************************************************

	/** 
	 * Return the main panel.
	 * @return mainPanel
	 */
	private JPanel getMainPanel() {
		JPanel mainPanel = new JPanel();
		this.setDimensionComponent(mainPanel, new Dimension(w, 490));
		mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));

		mainPanel.add(getLoadingPanel());
		mainPanel.add(getCombinationPanel());
		mainPanel.add(getLoadCasePanel());
		
		//this.updateLoadingList();

		return mainPanel;
	}

// ****************************************************************************

	/** 
	 * Return the loading panel. 
	 * @return loadingPanel
	 */
	private JPanel getLoadingPanel() {
		JPanel loadingPanel = new JPanel();
		this.setDimensionComponent(loadingPanel, new Dimension(w, 190));
		loadingPanel.setLayout(new BoxLayout(loadingPanel, BoxLayout.Y_AXIS));
		loadingPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgLoading_msg1")));
		loadingPanel.add(getLoadingPanel1());
		loadingPanel.add(getLoadingPanel2());

		return loadingPanel;
	}

// ****************************************************************************

	/**
	 * @return loadingPanel1
	 */
	private JPanel getLoadingPanel1() {
		Dimension dimLoadingPanel1 = new Dimension(w, 40);
		Dimension dimLoadingComboBox = new Dimension(160, 25);
		Dimension dimLoadingName = new Dimension(240, 25);

		JPanel loadingPanel1 = new JPanel();
		loadingPanel1.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 5));
		this.setDimensionComponent(loadingPanel1, dimLoadingPanel1);

		cmbLoadType = new JComboBox();
		cmbLoadType.addItem(bundle.getString("dlgLoading_msg5")); // Nenhum
		cmbLoadType.addItem(bundle.getString("dlgLoading_msg6")); // Peso Próprio
		cmbLoadType.addItem(bundle.getString("dlgLoading_msg7")); // Permanente
		cmbLoadType.addItem(bundle.getString("dlgLoading_msg8")); // Sobrecarga
		cmbLoadType.addItem(bundle.getString("dlgLoading_msg9")); // Vento
		cmbLoadType.addItem(bundle.getString("dlgLoading_msg10")); // Dinámico
		cmbLoadType.addItem(bundle.getString("dlgLoading_msg11")); // Sismo
		cmbLoadType.addItem(bundle.getString("dlgLoading_msg12")); // Neve
		cmbLoadType.addItem(bundle.getString("dlgLoading_msg13")); // Outro
		cmbLoadType.setPreferredSize(dimLoadingComboBox);
		cmbLoadType.setSelectedIndex(0);
		cmbLoadType.addActionListener(this);

		txtfLoadingName = new JTextField(bundle.getString("dlgLoading_msg5"));
		this.setDimensionComponent(txtfLoadingName, dimLoadingName);

		loadingPanel1.add(cmbLoadType);
		loadingPanel1.add(txtfLoadingName);

		return loadingPanel1;
	}

// ****************************************************************************

	/**
	 * @return loadingPanel2
	 */
	private JPanel getLoadingPanel2() {
		Dimension dimLoadingPanel2 		= new Dimension(w, 120);

		Dimension dimLoadingPanel2a 	= new Dimension(300, 120);
		Dimension dimLoadingScrollPanel = new Dimension(300, 120);

		Dimension dimLoadingPanel2b 	= new Dimension(100, 120);
		Dimension dimLoadingButtons 	= new Dimension(100, 25);
		
		Dimension dimTable          	= new Dimension(275, 120);

		JPanel loadingPanel2 = new JPanel();
		loadingPanel2.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 0));
		this.setDimensionComponent(loadingPanel2, dimLoadingPanel2);

		// ----------------------------------------------------------------------

		JPanel panel2a = new JPanel();
		panel2a.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
		this.setDimensionComponent(panel2a, dimLoadingPanel2a);

		String[] columnName = { "Load", "On", "Color" };
		Object[][] cells = new Object[0][3];

		loadingTabModel = new LoadingTabModel(0, 3);
		loadingTabModel.setDataVector(cells, columnName);

		tableLoading = new JTable(loadingTabModel);
		tableLoading.setVisible(true);
		tableLoading.setRowHeight(20);
		tableLoading.setRowSelectionAllowed(true);
		tableLoading.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
		tableLoading.getColumnModel().getColumn(0).setPreferredWidth(185);
		tableLoading.getColumnModel().getColumn(1).setPreferredWidth(30);
		tableLoading.getColumnModel().getColumn(2).setPreferredWidth(60);
		this.setDimensionComponent(tableLoading, dimTable);
		
		tableLoading.setDefaultRenderer(Color.class, new ColorTableCellRenderer());
		tableLoading.setDefaultEditor(Color.class, new ColorTableCellEditor());
		
		ArrayList<MeshLoading> loadingList = meshModel.getLoadingList();
		if (!loadingList.isEmpty()) {
			int nL = loadingList.size();
			Object[] newLine = new Object[3];
			
			for (int i = 0; i < nL; i++) {
				newLine[0] = loadingList.get(i).getLabel();
				newLine[1] = loadingList.get(i).getIsVisible();
				newLine[2] = loadingList.get(i).getColor();
				this.loadingTabModel.addRow(newLine);
			}
			this.setDimensionComponent(tableLoading, new Dimension(255, nL * 20));
		}


		JScrollPane scrollPanel = new JScrollPane(tableLoading);
		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
		scrollPanel.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
		this.setDimensionComponent(scrollPanel, dimLoadingScrollPanel);

		panel2a.add(scrollPanel);

		// ----------------------------------------------------------------------

		JPanel panel2b = new JPanel();
		panel2b.setLayout(new BoxLayout(panel2b, BoxLayout.Y_AXIS));
		this.setDimensionComponent(panel2b, dimLoadingPanel2b);

		btnAddLoading = new JButton(bundle.getString("btnAdd"));
		this.setDimensionComponent(btnAddLoading, dimLoadingButtons);
		btnAddLoading.addActionListener(this);

		btnRemoveLoading = new JButton(bundle.getString("btnRemove"));
		this.setDimensionComponent(btnRemoveLoading, dimLoadingButtons);
		btnRemoveLoading.addActionListener(this);
		
		btnUpdate = new JButton(bundle.getString("btnUpdate"));
		this.setDimensionComponent(btnUpdate, dimLoadingButtons);
		btnUpdate.addActionListener(this);

		panel2b.add(btnAddLoading);
		panel2b.add(this.includeSpace());
		panel2b.add(btnRemoveLoading);
		panel2b.add(this.includeSpace());
		panel2b.add(btnUpdate);

		if (meshModel.getLoadingList().isEmpty()) {
			btnRemoveLoading.setEnabled(false);
		} else {
			btnRemoveLoading.setEnabled(true);
		}

		// ----------------------------------------------------------------------

		loadingPanel2.add(panel2a);
		loadingPanel2.add(panel2b);
		
		return loadingPanel2;
	}

// ****************************************************************************

	/** Return the combination panel. 
	 * @return combinationPanel
	 */
	private JPanel getCombinationPanel() {
		Dimension dimCombPanel1 = new Dimension(w, 150);

		Dimension dimCombPanel1a = new Dimension(300, 120);
		Dimension dimCombScrollPanel = new Dimension(300, 120);

		Dimension dimCombPanel1b = new Dimension(100, 120);
		Dimension dimCombButtons = new Dimension(100, 25);

		JPanel combinationPanel = new JPanel();
		combinationPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 0));
		combinationPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgLoading_msg14")));
		this.setDimensionComponent(combinationPanel, dimCombPanel1);

		// ----------------------------------------------------------------------

		JPanel combPanel1a = new JPanel();
		combPanel1a.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
		this.setDimensionComponent(combPanel1a, dimCombPanel1a);

		combinationList = new JList(updateCombinationList());
		combinationList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		combinationList.setSelectedIndex(0);
		combinationList.setVisibleRowCount(10);
		combinationList.setFixedCellHeight(20);
		combinationList.setAutoscrolls(true);
		combinationList.addListSelectionListener(new ListSelectionListener() {
			public void valueChanged(ListSelectionEvent e) {

				if (combinationList.getSelectedValues().length != 0) {
					combIndex = combinationList.getSelectedIndex();
					updateLoadCaseTable();
				}
			}
		});

		JScrollPane scrollPanel = new JScrollPane(combinationList);

		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
		scrollPanel.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
		this.setDimensionComponent(scrollPanel, dimCombScrollPanel);

		combPanel1a.add(scrollPanel);

		// ----------------------------------------------------------------------

		JPanel combPanel1b = new JPanel();
		combPanel1b.setLayout(new BoxLayout(combPanel1b, BoxLayout.Y_AXIS));
		this.setDimensionComponent(combPanel1b, dimCombPanel1b);

		btnAddComb = new JButton(bundle.getString("btnAdd..."));
		this.setDimensionComponent(btnAddComb, dimCombButtons);
		btnAddComb.addActionListener(this);

		btnRemoveComb = new JButton(bundle.getString("btnRemove..."));
		this.setDimensionComponent(btnRemoveComb, dimCombButtons);
		btnRemoveComb.addActionListener(this);

		btnModifyComb = new JButton(bundle.getString("btnModify"));
		this.setDimensionComponent(btnModifyComb, dimCombButtons);
		btnModifyComb.addActionListener(this);

		combPanel1b.add(btnAddComb);
		combPanel1b.add(this.includeSpace());
		combPanel1b.add(btnModifyComb);
		combPanel1b.add(this.includeSpace());
		combPanel1b.add(btnRemoveComb);

		if (meshModel.getLoadingList().isEmpty()) {
			btnAddComb.setEnabled(false);
			btnRemoveComb.setEnabled(false);
			btnModifyComb.setEnabled(false);
		} else {
			btnAddComb.setEnabled(true);
		}

		if (meshModel.getLoadCombinationsList().isEmpty()) {
			btnRemoveComb.setEnabled(false);
			btnModifyComb.setEnabled(false);
		} else {
			btnRemoveComb.setEnabled(true);
			btnModifyComb.setEnabled(true);
		}

		// ----------------------------------------------------------------------

		combinationPanel.add(combPanel1a);
		combinationPanel.add(combPanel1b);

		return combinationPanel;
	}

// ****************************************************************************

	/** 
	 * Return the combination panel. 
	 * @return loadCasePanel
	 */
	private JPanel getLoadCasePanel() {
		Dimension dimLoadCasePanel1 = new Dimension(w, 150);

		Dimension dimLoadCasePanel1a = new Dimension(w - 20, 120);
		Dimension dimLoadCaseScrollPanel = new Dimension(w - 20, 120);
		Dimension dimTable = new Dimension(w - 45, 120);

		JPanel loadCasePanel = new JPanel();
		loadCasePanel.setLayout(new BoxLayout(loadCasePanel, BoxLayout.Y_AXIS));
		loadCasePanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgLoading_msg20")));
		this.setDimensionComponent(loadCasePanel, dimLoadCasePanel1);

		// ----------------------------------------------------------------------

		JPanel combPanel1a = new JPanel();
		combPanel1a.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
		this.setDimensionComponent(combPanel1a, dimLoadCasePanel1a);

		Object[][] cells = new Object[0][5];
		columnName = new String[5];
		columnName[0] = "N";
		columnName[1] = bundle.getString("dlgLoading_msg1");
		columnName[2] = "Ampl";
		columnName[3] = "Inc";
		columnName[4] = "Func";

		loadCaseTabModel = new DTableModel(0, 5);
		loadCaseTabModel.setDataVector(cells, columnName);

		tableLoadCase = new JTable(loadCaseTabModel);
		tableLoadCase.setVisible(true);
		tableLoadCase.setRowHeight(20);
		tableLoadCase.setRowSelectionAllowed(true);
		tableLoadCase.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

		tableLoadCase.addMouseListener(new java.awt.event.MouseAdapter() {
			public void mouseClicked(java.awt.event.MouseEvent evt) {
				modifyLoadCase();
			}
		});

		this.setTableColumnsSize();
		this.setDimensionComponent(tableLoadCase, dimTable);

		JScrollPane scrollPanel = new JScrollPane(tableLoadCase);
		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
		scrollPanel.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
		this.setDimensionComponent(scrollPanel, dimLoadCaseScrollPanel);

		combPanel1a.add(scrollPanel);

		this.updateLoadCaseTable();

		loadCasePanel.add(combPanel1a);

		return loadCasePanel;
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

	/** Updates the name of the loadings. */
//	private void updateLoadingList() {
//		ArrayList<MeshLoading> loadingList = meshModel.getLoadingList();
//		if (!loadingList.isEmpty()) {
//			int nL = loadingList.size();
//			Object[] newLine = new Object[3];
//			
//			for (int i = 0; i < nL; i++) {
//				newLine[0] = loadingList.get(i).getLabel();
//				newLine[1] = "";
//				newLine[2] = "";
//				this.loadingTabModel.addRow(newLine);
//			}
//			this.setDimensionComponent(tableLoading, new Dimension(255, nL * 20));
//		}
//	}

// ****************************************************************************

	/** Updates the name of the combinations. 
	 * @return combNames
	 */
	private String[] updateCombinationList() {
		ArrayList<MeshLoadCombination> combList = meshModel.getLoadCombinationsList();

		int nc = combList.size();
		String[] combNames = new String[nc];

		for (int i = 0; i < nc; i++) {
			combNames[i] = combList.get(i).getLabel();
		}

		return combNames;
	}

// ****************************************************************************

	/** 
	 * Updates the name of the load cases by combination. 
	 */
	private void updateLoadCaseTable() {
		if (!meshModel.getLoadCombinationsList().isEmpty()) {
			MeshLoadCombination currentComb = meshModel.getLoadCombinationsList().get(this.combIndex);
			int nlc = currentComb.getNumberOfLoadCases();
			Object[][] cells = new Object[nlc][5];

			for (int i = 0; i < nlc; i++) {
				MeshLoadCase loadCase = currentComb.getLoadCasesList().get(i);

				ScalarFunction sf = loadCase.getScalarFunction();
				String sfName = bundle.getString("dlgLoading_msg25");

				if (sf instanceof ConstantFunction) {
					sfName = bundle.getString("dlgLoading_msg25");
				} else if (sf instanceof HarmonicFunction) {
					sfName = bundle.getString("dlgLoading_msg26");
				} else if (sf instanceof RampFunction) {
					sfName = bundle.getString("dlgLoading_msg27");
				}

				cells[i][0] = i + 1;
				cells[i][1] = loadCase.getLabel();
				cells[i][2] = sf.getAmplitude();
				cells[i][3] = loadCase.isIncremental();
				cells[i][4] = sfName;
			}
			loadCaseTabModel = new DTableModel(nlc, 5);
			loadCaseTabModel.setDataVector(cells, columnName);
			tableLoadCase.setModel(loadCaseTabModel);
			this.setDimensionComponent(tableLoadCase, new Dimension(w - 45, nlc * 20));
			this.setTableColumnsSize();
			tableLoadCase.repaint();
		} else {
			Object[][] cells = new Object[0][5];
			loadCaseTabModel = new DTableModel(0, 5);
			loadCaseTabModel.setDataVector(cells, columnName);
			tableLoadCase.setModel(loadCaseTabModel);
			this.setTableColumnsSize();
			tableLoadCase.repaint();
		}
	}

// ****************************************************************************

	/** 
	 * Updates the visibility and colors of all loadings. 
	 */
	private void updateLoadingState() {	

		ArrayList<MeshLoading> loadingList = meshModel.getLoadingList();
		if (!loadingList.isEmpty()) {
			for (int i = 0; i < loadingList.size(); i++) {
				MeshLoading currentLoading = loadingList.get(i);
				currentLoading.setIsVisible((Boolean) this.tableLoading.getModel().getValueAt(i, 1));
				currentLoading.setColor((Color) this.tableLoading.getModel().getValueAt(i, 2));
			}
		}
		intFrame.getController().composeOnlyLoads();
		intFrame.getView().getDrawingArea().repaint();
	}

// ****************************************************************************

	/** Adds a new loading to a FEM Model. */
	private void addLoading() {
		
		String label = this.txtfLoadingName.getText();

		if (!label.equalsIgnoreCase(bundle.getString("dlgLoading_msg5"))) {

			int nL = tableLoading.getRowCount() + 1;
			Object[] newLine = new Object[3];
			newLine[0] = label;
			newLine[1] = Boolean.TRUE;
			newLine[2] = Color.GREEN;
			this.loadingTabModel.addRow(newLine);
			this.setDimensionComponent(tableLoading, new Dimension(260, nL * 20));
			
			MeshLoading newLoading = new MeshLoading();
			newLoading.setLabel(label);
			
			meshModel.getLoadingList().add(newLoading);
			meshModel.setIsModified(true);
			intFrame.setTitle("<+>  " + meshModel.getName() + " - " + intFrame.getName());
    		intFrame.setFemModel(null);
    		intFrame.updateMenuAndToolBarModel();
			
			btnRemoveLoading.setEnabled(true);
			btnAddComb.setEnabled(true);
		} else {
			String msg = bundle.getString("dlgLoading_msg37");
			frame.getStatusBar().addText(msg);
			JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
		}
	}	

// ****************************************************************************

	/** Removes a loading from the FEM Model. */
	private void removeLoading() {
		int loadingIndex = tableLoading.getSelectedRow();
		
		if (loadingIndex >= 0) {
			String loadingLabel = meshModel.getLoadingList().get(loadingIndex).getLabel();

			int value;
			value = JOptionPane.showConfirmDialog(this, bundle.getString("dlgLoading_msg4") + loadingLabel, bundle.getString("dlgAlertMsg1"), JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
			if (value == JOptionPane.YES_OPTION) {
				meshModel.getLoadingList().remove(loadingIndex);
				meshModel.setIsModified(true);
				intFrame.setTitle("<+>  " + meshModel.getName() + " - " + intFrame.getName());
	    		intFrame.setFemModel(null);
	    		intFrame.updateMenuAndToolBarModel();
				
				loadingTabModel.removeRow(loadingIndex);

				ArrayList<MeshLoadCombination> loadCombList = meshModel.getLoadCombinationsList();
				if (!loadCombList.isEmpty()) {
					for (int i = 0; i < loadCombList.size(); i++) {
						combIndex = i;
						MeshLoadCombination loadComb = loadCombList.get(i);
						MeshLoadCase lc = loadComb.getLoadCase(loadingLabel);
						loadComb.getLoadCasesList().remove(lc);
						this.updateLoadCaseTable();
					}
				}
			}

			if (meshModel.getLoadingList().isEmpty()) {
				this.btnRemoveLoading.setEnabled(false);
				this.btnAddComb.setEnabled(false);
				this.btnModifyComb.setEnabled(false);
				this.btnRemoveComb.setEnabled(false);

				meshModel.getLoadCombinationsList().clear();

				combinationList.setListData(this.updateCombinationList());
				combinationList.repaint();
				this.updateLoadCaseTable();
			}
		}
	}

// ****************************************************************************

	/** Adds a new combination to a FEM Model. */
	private void addCombination() {
		ArrayList<MeshLoadCombination> combList = meshModel.getLoadCombinationsList();

		ArrayList<String> labelList = new ArrayList<String>();
		for (int i = 0; i < combList.size(); i++) {
			labelList.add(combList.get(i).getLabel());
		}

		AddCombinationDialog dlg = new AddCombinationDialog(frame, meshModel, labelList, null);

		if (dlg.getOptionButton() == 0) {
			combinationList.setListData(this.updateCombinationList());
			combinationList.repaint();
			combinationList.setSelectedIndex(0);
			combinationList.setSelectedValue(dlg.getLoadCombName(), true);
			combIndex = combinationList.getSelectedIndex();

			this.btnModifyComb.setEnabled(true);
			this.btnRemoveComb.setEnabled(true);

			meshModel.setIsModified(true);
			intFrame.setTitle("<+>  " + meshModel.getName() + " - " + intFrame.getName());
    		intFrame.setFemModel(null);
    		intFrame.updateMenuAndToolBarModel();
		}
	}

// ****************************************************************************

	/** Removes a combination from the FEM Model. */
	private void removeCombination() {
		if (combinationList.getSelectedValues().length != 0) {
			String loadingLabel = meshModel.getLoadCombinationsList().get(combIndex).getLabel();

			int value;
			value = JOptionPane.showConfirmDialog(this, bundle.getString("dlgLoading_msg19") + loadingLabel, bundle.getString("dlgAlertMsg1"), JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
			if (value == JOptionPane.YES_OPTION) {
				meshModel.getLoadCombinationsList().remove(combIndex);
				combinationList.setListData(this.updateCombinationList());
				combinationList.repaint();
				combinationList.setSelectedIndex(0);
				this.updateLoadCaseTable();
				meshModel.setIsModified(true);
				intFrame.setTitle("<+>  " + meshModel.getName() + " - " + intFrame.getName());
	    		intFrame.setFemModel(null);
	    		intFrame.updateMenuAndToolBarModel();
			}

			if (meshModel.getLoadCombinationsList().isEmpty()) {
				this.updateLoadCaseTable();
				this.btnModifyComb.setEnabled(false);
				this.btnRemoveComb.setEnabled(false);
			}
		}
	}

// ****************************************************************************

	/** Modifies the selected combination. */
	private void modifyCombination() {
		ArrayList<MeshLoadCombination> combList = meshModel.getLoadCombinationsList();

		ArrayList<String> labelList = new ArrayList<String>();
		for (int i = 0; i < combList.size(); i++) {
			labelList.add(combList.get(i).getLabel());
		}

		MeshLoadCombination currentComb = meshModel.getLoadCombinationsList().get(combIndex);
		AddCombinationDialog dlg = new AddCombinationDialog(frame, meshModel, labelList, currentComb);

		if (dlg.getOptionButton() == 0) {
			combinationList.setListData(this.updateCombinationList());
			combinationList.repaint();
			combinationList.setSelectedValue(dlg.getLoadCombName(), true);
			combIndex = combinationList.getSelectedIndex();
			meshModel.setIsModified(true);
			intFrame.setTitle("<+>  " + meshModel.getName() + " - " + intFrame.getName());
    		intFrame.setFemModel(null);
    		intFrame.updateMenuAndToolBarModel();
		}
	}

// ****************************************************************************

	/** Modifies the selected load case. */
	private void modifyLoadCase() {
		loadCaseIndex = tableLoadCase.getSelectedRow();
		if (loadCaseIndex >= 0) {
			MeshLoadCombination currentComb = meshModel.getLoadCombinationsList().get(combIndex);
			MeshLoadCase currentLoadCase = currentComb.getLoadCasesList().get(loadCaseIndex);
			ModifyLoadCaseDialog dlg = new ModifyLoadCaseDialog(this, frame, currentComb, currentLoadCase);

			if (dlg.getOptionButton() == 0) {
				this.updateLoadCaseTable();
				meshModel.setIsModified(true);
				intFrame.setTitle("<+>  " + meshModel.getName() + " - " + intFrame.getName());
	    		intFrame.setFemModel(null);
	    		intFrame.updateMenuAndToolBarModel();
			}
		}
	}
	
// ****************************************************************************
	
	/**
	 * This method verifies if the model already has a loading.
	 * If not, the "Self weight" loading is added.
	 */
	private void verifyExistentLoadings() {
		ArrayList<MeshLoading> loadingList = this.meshModel.getLoadingList();
		
		if (loadingList.isEmpty()) {
			this.txtfLoadingName.setText(bundle.getString("dlgLoading_msg6"));
			this.addLoading();
			
			ArrayList<MeshLoadCombination> combList = this.meshModel.getLoadCombinationsList();
			if (combList.isEmpty()) {
				MeshLoadCombination newLoadComb = new MeshLoadCombination();
				newLoadComb.setLabel("PP");
				
				MeshLoadCase loadCase = new MeshLoadCase();
				loadCase.setLabel(bundle.getString("dlgLoading_msg6"));
				loadCase.setIsIncremental(false);
				
				ScalarFunction function = new ConstantFunction();
				function.setLabel(bundle.getString("dlgLoading_msg25"));
				function.setAmplitude(1.0);
				
				loadCase.setScalarFunction(function);
				newLoadComb.add(loadCase);
				
				meshModel.getLoadCombinationsList().add(newLoadComb);
				
				combinationList.setListData(this.updateCombinationList());
				combinationList.repaint();
				combinationList.setSelectedIndex(0);
				combinationList.setSelectedValue(newLoadComb.getLabel(), true);
				combIndex = combinationList.getSelectedIndex();

				this.btnModifyComb.setEnabled(true);
				this.btnRemoveComb.setEnabled(true);

				meshModel.setIsModified(true);
				intFrame.setTitle("<+>  " + meshModel.getName() + " - " + intFrame.getName());
	    		intFrame.setFemModel(null);
	    		intFrame.updateMenuAndToolBarModel();
			}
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

		if (e.getSource() == this.cmbLoadType) {
			if (cmbLoadType.getSelectedIndex() == 0) {
				txtfLoadingName.setText(null);
			} else {
				txtfLoadingName.setText(cmbLoadType.getSelectedItem().toString());
			}
		} else if (e.getSource() == btnAddLoading) {
			this.addLoading();
		} else if (e.getSource() == btnRemoveLoading) {
			this.removeLoading();
		} else if (e.getSource() == btnAddComb) {
			this.addCombination();
		} else if (e.getSource() == btnRemoveComb) {
			this.removeCombination();
		} else if (e.getSource() == btnModifyComb) {
			this.modifyCombination();
		} else if (e.getSource() == btnUpdate) {
			this.updateLoadingState();			
		} else {
			this.updateLoadingState();
			this.setVisible(false);
			this.dispose();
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

	/** Sets the size of all columns table. */
	private void setTableColumnsSize() {
		tableLoadCase.getColumnModel().getColumn(0).setPreferredWidth(30);
		tableLoadCase.getColumnModel().getColumn(1).setPreferredWidth(185);
		tableLoadCase.getColumnModel().getColumn(2).setPreferredWidth(40);
		tableLoadCase.getColumnModel().getColumn(3).setPreferredWidth(30);
		tableLoadCase.getColumnModel().getColumn(4).setPreferredWidth(70);
	}	

// ****************************************************************************	
//  Inner Class DTableModel
// ****************************************************************************	

	/** This class represents a table model. */
	private class DTableModel extends DefaultTableModel {

		private static final long	serialVersionUID	= 1L;

		/**
		 * Default constructor.
		 * @param nRows The number of table rows
		 * @param nColumns The number of table columns
		 */
		public DTableModel(int nRows, int nColumns) {
			super.setRowCount(nRows);
			super.setColumnCount(nColumns);
		}

		/** {@inheritDoc} */
		public Class< ? > getColumnClass(int c) {
			Object obj = super.getValueAt(0, c);
			return obj.getClass();
		}

		/** {@inheritDoc} */
		public boolean isCellEditable(int row, int col) {
			return false;
		}
	}
	
// ****************************************************************************	
//  Inner Class LoadingTabModel
// ****************************************************************************	

	/** This class represents a loading table model. */
	private class LoadingTabModel extends DefaultTableModel {

		private static final long	serialVersionUID	= 1L;

		/**
		 * Default constructor.
		 * @param nRows The number of table rows
		 * @param nColumns The number of table columns
		 */
		public LoadingTabModel(int nRows, int nColumns) {
			super.setRowCount(nRows);
			super.setColumnCount(nColumns);
		}

		/** {@inheritDoc} */
		public Class< ? > getColumnClass(int c) {
			Object obj = super.getValueAt(0, c);
			return obj.getClass();
		}

		/** {@inheritDoc} */
		public boolean isCellEditable(int row, int col) {
			return col == 1 || col == 2;
		}
	}	
	
// ****************************************************************************
}
