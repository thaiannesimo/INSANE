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
package br.ufmg.dees.insane.ui.rich.geo.view.dialog;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultCellEditor;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;

import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;

/**
 * A dialog to read the beam's dimension. <br>
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 25/10/2007
 * @version 26/10/2007
 */
public class BeamGeneratorDialog extends JDialog implements ActionListener {

// -----------------------------------------------------------------------------
// Fields
// -----------------------------------------------------------------------------

	private static final long	serialVersionUID	= 1L;
	public static final int		OK_OPTION			= 0;
	public static final int		CANCEL_OPTION		= 1;
	private JButton				btnOk, btnCancel;
	private JButton				btnAdd, btnRemove;
	private int					optionButton		= CANCEL_OPTION;
	private Container			container;
	private ResourceBundle		bundle;
	private int					w;
	private DTableModel			beanTabModel;
	private JTable				tableBeam;
	private JTextField			txtfXx, txtfYy, txtfZz;
	private ArrayList<Double>	comprVaos;
	private double				xini, yini, zini;

// -----------------------------------------------------------------------------
// Constructor
// -----------------------------------------------------------------------------

	/**
	 * Default constructor.
	 * @param intFrame The InternalInterfaceGeo
	 */
	public BeamGeneratorDialog(InternalInterfaceGeo intFrame) {
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		this.w = 300;
		this.setTitle(bundle.getString("dlgBeanGenerator_msg0"));
		this.setDimensionComponent(this, new Dimension(w, 390));
		init();
		this.setLocationRelativeTo(intFrame.getOwner());
		this.setResizable(false);
		this.setModal(true);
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
		this.setDimensionComponent(mainPanel, new Dimension(w, 320));
		mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));

		mainPanel.add(getImagePanel());
		mainPanel.add(getBeanPanel());

		return mainPanel;
	}

// ****************************************************************************

	/**
	 * @return imagePanel
	 */
	public JPanel getImagePanel() {
		Dimension dimPanel = new Dimension(w, 130);
		Dimension dimPanel1a = new Dimension(w - 20, 100);

		JPanel imagePanel = new JPanel();
		imagePanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
		imagePanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgBeanGenerator_msg1")));
		this.setDimensionComponent(imagePanel, dimPanel);

		JPanel panel1a = new JPanel();
		panel1a.setLayout(new GridLayout(1, 1, 2, 2));
		panel1a.setBorder(BorderFactory.createLoweredBevelBorder());
		panel1a.setBackground(Color.BLACK);
		this.setDimensionComponent(panel1a, dimPanel1a);
		panel1a.add(new JLabel(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/VigaCont.gif"))));

		imagePanel.add(panel1a);

		return imagePanel;
	}

// ****************************************************************************

	/**
	 * @return beanPanel
	 */
	private JPanel getBeanPanel() {
		Dimension dimBeanPanel1 = new Dimension(w, 190);

		Dimension dimBeanScrollPanel = new Dimension(125, 160);
		Dimension dimTable = new Dimension(100, 160);

		Dimension dimBeanPanel1a = new Dimension(135, 160);
		Dimension dimBeanButtons = new Dimension(135, 25);

		Dimension dimPanelLine = new Dimension(135, 25);
		Dimension dimLbl = new Dimension(75, 20);
		Dimension dimTxtf = new Dimension(60, 20);

		JPanel beanPanel = new JPanel();
		beanPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 0));
		beanPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgBeanGenerator_msg2")));
		this.setDimensionComponent(beanPanel, dimBeanPanel1);

		// ----------------------------------------------------------------------

		String[] columnName = { "L", bundle.getString("dlgBeanGenerator_msg5") };
		Object[][] cells = new Object[0][2];

		beanTabModel = new DTableModel(0, 2);
		beanTabModel.setDataVector(cells, columnName);

		tableBeam = new JTable(beanTabModel);
		tableBeam.setVisible(true);
		tableBeam.setRowHeight(25);
		tableBeam.setRowSelectionAllowed(true);
		tableBeam.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
		tableBeam.getColumnModel().getColumn(0).setPreferredWidth(30);
		tableBeam.getColumnModel().getColumn(1).setPreferredWidth(70);
		this.setDimensionComponent(tableBeam, dimTable);

		JTextField txtfBay = new JTextField("");
		TableColumnModel columnModel = tableBeam.getColumnModel();
		columnModel.getColumn(1).setCellEditor(new DefaultCellEditor(txtfBay));

		JScrollPane scrollPanel = new JScrollPane(tableBeam);

		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
		scrollPanel.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
		this.setDimensionComponent(scrollPanel, dimBeanScrollPanel);

		// ----------------------------------------------------------------------

		JPanel beanPanel1a = new JPanel();
		beanPanel1a.setLayout(new BoxLayout(beanPanel1a, BoxLayout.Y_AXIS));
		this.setDimensionComponent(beanPanel1a, dimBeanPanel1a);

		btnAdd = new JButton(bundle.getString("dlgBeanGenerator_msg3"));
		this.setDimensionComponent(btnAdd, dimBeanButtons);
		btnAdd.addActionListener(this);

		btnRemove = new JButton(bundle.getString("dlgBeanGenerator_msg4"));
		this.setDimensionComponent(btnRemove, dimBeanButtons);
		btnRemove.addActionListener(this);

		// ----------------------------------------------------------------------

		JLabel lblX = new JLabel(" X_ini = ");
		this.setDimensionComponent(lblX, dimLbl);

		txtfXx = new JTextField("3.0");
		this.setDimensionComponent(txtfXx, dimTxtf);

		JLabel lblY = new JLabel(" Y_ini = ");
		this.setDimensionComponent(lblY, dimLbl);

		txtfYy = new JTextField("5.0");
		this.setDimensionComponent(txtfYy, dimTxtf);

		JLabel lblZ = new JLabel(" Z_ini = ");
		this.setDimensionComponent(lblZ, dimLbl);

		txtfZz = new JTextField("0.0");
		this.setDimensionComponent(txtfZz, dimTxtf);

		FlowLayout flow1;
		flow1 = new FlowLayout();
		flow1.setAlignment(FlowLayout.LEFT);
		flow1.setVgap(0);
		flow1.setHgap(0);

		JPanel panelL1 = new JPanel();
		this.setDimensionComponent(panelL1, dimPanelLine);
		panelL1.setLayout(flow1);
		panelL1.add(lblX);
		panelL1.add(txtfXx);

		JPanel panelL2 = new JPanel();
		this.setDimensionComponent(panelL2, dimPanelLine);
		panelL2.setLayout(flow1);
		panelL2.add(lblY);
		panelL2.add(txtfYy);

		JPanel panelL3 = new JPanel();
		this.setDimensionComponent(panelL3, dimPanelLine);
		panelL3.setLayout(flow1);
		panelL3.add(lblZ);
		panelL3.add(txtfZz);

		JPanel panelL4 = new JPanel();
		this.setDimensionComponent(panelL4, dimPanelLine);
		panelL4.setLayout(flow1);
		panelL4.add(btnAdd);

		JPanel panelL5 = new JPanel();
		this.setDimensionComponent(panelL5, dimPanelLine);
		panelL5.setLayout(flow1);
		panelL5.add(btnRemove);

		// ----------------------------------------------------------------------

		beanPanel1a.add(panelL4);
		beanPanel1a.add(this.includeSpace());
		beanPanel1a.add(panelL5);
		beanPanel1a.add(this.includeSpace());
		beanPanel1a.add(this.includeSpace());
		beanPanel1a.add(panelL1);
		beanPanel1a.add(panelL2);
		beanPanel1a.add(panelL3);

		// ----------------------------------------------------------------------

		beanPanel.add(scrollPanel);
		beanPanel.add(beanPanel1a);

		return beanPanel;
	}

// ****************************************************************************

	
	/**
	 * @return panelButtons
	 */
	private JPanel getButtonsPanel() {
		Dimension dimButtons = new Dimension(85, 25);

		JPanel panelButtons = new JPanel();
		this.setDimensionComponent(panelButtons, new Dimension(w, 35));
		panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 3));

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

	/** 
	 * Returns the option_button.
	 * @return optionButton
	 */
	public int getOptionButton() {
		return this.optionButton;
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) {

		if (e.getSource() == btnOk) {
			TableColumnModel columnModel = tableBeam.getColumnModel();
			columnModel.getColumn(1).getCellEditor().stopCellEditing();

			comprVaos = new ArrayList<Double>();

			int nVaos = this.tableBeam.getRowCount();
			try {
				for (int i = 0; i < nVaos; i++) {
					double compr = Double.parseDouble((String) tableBeam.getModel().getValueAt(i, 1));
					comprVaos.add(compr);
				}
				xini = Double.valueOf(txtfXx.getText());
				yini = Double.valueOf(txtfYy.getText());
				zini = Double.valueOf(txtfZz.getText());

				this.setVisible(false);
				this.optionButton = OK_OPTION;
			} catch (Exception ex) {
				Toolkit.getDefaultToolkit().beep();
				String msg = bundle.getString("dlgAlertMsg2");
				JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
				this.setVisible(true);
			}
		} else if (e.getSource() == btnAdd) {
			this.addBay();
		} else if (e.getSource() == btnRemove) {
			this.removeBay();
		} else {
			this.setVisible(false);
			this.optionButton = CANCEL_OPTION;
			this.dispose();
		}
	}

// ****************************************************************************

	/** Adds a new line at load cases table. */
	private void addBay() {
		Object[] newLine = new Object[2];
		newLine[0] = tableBeam.getRowCount() + 1;
		newLine[1] = "0.0";
		this.beanTabModel.addRow(newLine);
	}

// ****************************************************************************

	/** Removes the selected line at load cases table. */
	private void removeBay() {
		TableColumnModel columnModel = tableBeam.getColumnModel();
		columnModel.getColumn(1).getCellEditor().stopCellEditing();

		int sel = tableBeam.getSelectedRow();

		if (sel >= 0) {
			beanTabModel.removeRow(sel);

			for (int i = 0; i < tableBeam.getRowCount(); i++) {
				beanTabModel.setValueAt(i + 1, i, 0);
			}
		}
	}

// ****************************************************************************

	/**
	 * @return the comprVaos
	 */
	public ArrayList<Double> getComprVaos() {
		return comprVaos;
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

	/** The main method to test this dialog. 
	 * @param args String[]
	 */
	public static void main(String[] args) {
		new BeamGeneratorDialog(null);
	}
	
	/**
	 * @return the xini
	 */
	public double getXini() {
		return xini;
	}

	/**
	 * @param xini the xini to set
	 */
	public void setXini(double xini) {
		this.xini = xini;
	}

	/**
	 * @return the yini
	 */
	public double getYini() {
		return yini;
	}

	/**
	 * @param yini the yini to set
	 */
	public void setYini(double yini) {
		this.yini = yini;
	}

	/**
	 * @return the zini
	 */
	public double getZini() {
		return zini;
	}

	/**
	 * @param zini the zini to set
	 */
	public void setZini(double zini) {
		this.zini = zini;
	}
	

// ****************************************************************************

	/** This class represents a table model. */
	private class DTableModel extends DefaultTableModel {

		private static final long	serialVersionUID	= 1L;

		/**
		 * 
		 * Default constructor.
		 * @param nRows the number of rows
		 * @param nColumns The number of Columns
		 */
		public DTableModel(int nRows, int nColumns) {
			super.setRowCount(nRows);
			super.setColumnCount(nColumns);
		}

		/**
		 * {@inheritDoc}
		 */
		public boolean isCellEditable(int row, int col) {
			if (col == 0) {
				return false;
			}
			return true;

		}
	}
} // end

