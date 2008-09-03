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

import java.awt.Dimension;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ScrollPaneConstants;
import javax.swing.table.AbstractTableModel;

import br.ufmg.dees.insane.commons.view.Interface;

/**
 * The class with the main method.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since november 2006
 */
public class TableNosDialog extends DesktopSimpleDialog {

	private static final long serialVersionUID = 1L;

	//	****************************************************************************  	
	public TableNosDialog(Interface parent) {
		super(parent, "Coordinates of the nodes");

		// makes the table
		JTable table = new JTable(new TableNode());
		table.setRowHeight(25);
		table.setColumnSelectionAllowed(true);
		table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
		for (int i = 0; i < 20; i++) {
			table.setValueAt((i + 1), i, 0);
			for (int j = 1; j < 4; j++)
				table.setValueAt(0.0, i, j);
		}

		JScrollPane scroller = new JScrollPane(table, ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		scroller.setPreferredSize(new Dimension(325, 240));
		scroller.setBorder(BorderFactory.createEtchedBorder());

		JPanel centralPane = new JPanel();
		centralPane.setLayout(new FlowLayout(FlowLayout.CENTER));
		centralPane.add(scroller);

		setPane(centralPane);

		this.setSize(340, 320);
		this.setLocationRelativeTo(parent);
		this.setVisible(true);
		this.setResizable(false);
	}

	public static void main(String[] args) {
		new TableNosDialog(null);
	}

	//	****************************************************************************  

	private class TableNode extends AbstractTableModel {

		private static final long serialVersionUID = 1L;

		private String[] columnNames = { "No", " X ", " Y ", " Z " };

		private Object[][] linesName = new Object[20][4];

		public int getColumnCount() {
			return columnNames.length;
		}

		public int getRowCount() {
			return linesName.length;
		}

		public String getColumnName(int col) {
			return columnNames[col];
		}

		public Object getValueAt(int row, int col) {
			return linesName[row][col];
		}

		public Class<?> getColumnClass(int c) {
			return getValueAt(0, c).getClass();
		}

		public boolean isCellEditable(int row, int col) {
			if (col < 2) {
				return false;
			} else {
				return true;
			}
		}

		public void setValueAt(Object value, int row, int col) {
			linesName[row][col] = value;
			fireTableCellUpdated(row, col);
		}

	}

	//	****************************************************************************   
}//end of this class

