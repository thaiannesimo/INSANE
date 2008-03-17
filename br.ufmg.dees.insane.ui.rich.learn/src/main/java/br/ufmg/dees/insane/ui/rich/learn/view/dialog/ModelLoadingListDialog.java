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

package br.ufmg.dees.insane.ui.rich.learn.view.dialog;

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
import javax.swing.JDialog;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femModel.load.LoadCase;
import br.ufmg.dees.insane.model.femModel.load.LoadCombination;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.scalarFunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarFunction.HarmonicFunction;
import br.ufmg.dees.insane.util.scalarFunction.RampFunction;
import br.ufmg.dees.insane.util.scalarFunction.ScalarFunction;
import br.ufmg.dees.insane.util.scalarFunction.StepFunction;

/**
 * ModelLoadingListDialog is a class that displays a dialog.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */
public class ModelLoadingListDialog extends JDialog implements ActionListener {

	private static final long		serialVersionUID	= 1L;
	public static final int			OK_OPTION			= 0;
	public static final int			CANCEL_OPTION		= 1;
	private JButton					btnClose;
	private JList					combinationList;
	private InternalInterfaceLearn	intFrame;
	private InsaneInterface			frame;
	private int						w;
	private Container				container;
	private NumberFormat			nf;
	private ResourceBundle			bundle;
	private Model					model;
	private int						combIndex			= 0;
	private int						loadCaseIndex		= 0;
	private JTable					tableLoadCase;
	private DTableModel				loadCaseTabModel;
	private String[]				columnName;

	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public ModelLoadingListDialog(InternalInterfaceLearn parent) {
		this.intFrame = parent;
		this.frame = (InsaneInterface) intFrame.getOwner();
		this.model = intFrame.getLearnModel().getAssembler().getModel();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
		this.w = 440;
		this.setTitle(bundle.getString("dlgLoading_msg0"));
		this.setDimensionComponent(this, new Dimension(w, 370));
	}

	/** Initializes the components of the dialog. */
	public void init() {
		nf = (DecimalFormat) NumberFormat.getNumberInstance(Locale.UK);
		nf.setMaximumFractionDigits(3);
		nf.setMinimumFractionDigits(3);

		container = getContentPane();
		container.add(BorderLayout.NORTH, getMainPanel());
		container.add(BorderLayout.SOUTH, getButtonsPanel());
		
		this.setLocationRelativeTo(frame);
		this.setResizable(false);
		//this.setModal(true);
		this.validate();
		this.setVisible(true);
	}

	/** 
	 * Return the main panel.
	 * @return mainPanel The main panel
	 */
	private JPanel getMainPanel() {
		JPanel mainPanel = new JPanel();
		this.setDimensionComponent(mainPanel, new Dimension(w, 300));
		mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));

		mainPanel.add(getCombinationPanel());
		mainPanel.add(getLoadCasePanel());

		return mainPanel;
	}

	/** 
	 * Return the combination panel.
	 * @return combinationPanel The combination panel
	 */
	private JPanel getCombinationPanel() {
		Dimension dimCombPanel1 = new Dimension(w, 150);

		Dimension dimCombPanel1a = new Dimension(w - 20, 120);
		Dimension dimCombScrollPanel = new Dimension(w - 20, 120);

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

		combinationPanel.add(combPanel1a);

		return combinationPanel;
	}

	/** 
	 * Return the combination panel.
	 * @return loadCasePanel The load cases panel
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

	/**
	 * Teturn the buttons panel.
	 * @return panelButtons The panel buttons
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

	/** 
	 * Updates the name of the combinations.
	 * @return combNames The combination names.
	 */
	private String[] updateCombinationList() {
		ArrayList<LoadCombination> combList = model.getLoadCombinationsList();

		int nc = combList.size();
		String[] combNames = new String[nc];

		for (int i = 0; i < nc; i++) {
			combNames[i] = combList.get(i).getLabel();
		}

		return combNames;
	}

	/** Updates the name of the load cases by combination. */
	private void updateLoadCaseTable() {
		if (!model.getLoadCombinationsList().isEmpty()) {
			LoadCombination currentComb = model.getLoadCombinationsList().get(this.combIndex);
			int nlc = currentComb.getNumberOfLoadCases();
			Object[][] cells = new Object[nlc][5];

			for (int i = 0; i < nlc; i++) {
				LoadCase loadCase = currentComb.getLoadCasesList().get(i);

				ScalarFunction sf = loadCase.getScalarFunction();
				String sfName = bundle.getString("dlgLoading_msg25");

				if (sf instanceof ConstantFunction) {
					sfName = bundle.getString("dlgLoading_msg25");
				} else if (sf instanceof HarmonicFunction) {
					sfName = bundle.getString("dlgLoading_msg26");
				} else if (sf instanceof RampFunction) {
					sfName = bundle.getString("dlgLoading_msg27");
				} else if (sf instanceof StepFunction) {
					sfName = bundle.getString("dlgLoading_msg28");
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


	/** Modifies the selected load case. */
	private void modifyLoadCase() {
		loadCaseIndex = tableLoadCase.getSelectedRow();
		if (loadCaseIndex >= 0) {
			LoadCombination currentComb = model.getLoadCombinationsList().get(combIndex);
			LoadCase currentLoadCase = currentComb.getLoadCasesList().get(loadCaseIndex);
			ModifyLoadCaseDialog dlg = new ModifyLoadCaseDialog(this, frame, currentComb, currentLoadCase);
			dlg.init();
		}
	}

	/** 
	 * Sets the dimensions for the components.
	 * @param comp The component
	 * @param dim The dimension
	 */
	private void setDimensionComponent(Component comp, Dimension dim) {
		comp.setSize(dim);
		comp.setPreferredSize(dim);
		comp.setMinimumSize(dim);
		comp.setMaximumSize(dim);
	}

	/** Sets the size of all columns table. */
	private void setTableColumnsSize() {
		tableLoadCase.getColumnModel().getColumn(0).setPreferredWidth(30);
		tableLoadCase.getColumnModel().getColumn(1).setPreferredWidth(185);
		tableLoadCase.getColumnModel().getColumn(2).setPreferredWidth(40);
		tableLoadCase.getColumnModel().getColumn(3).setPreferredWidth(30);
		tableLoadCase.getColumnModel().getColumn(4).setPreferredWidth(70);
	}	

//	****************************************************************************	
//	Inner Class DTableModel
//	****************************************************************************	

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

	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == this.btnClose) {
			this.setVisible(false);
			this.dispose();
		}
	}	
}
