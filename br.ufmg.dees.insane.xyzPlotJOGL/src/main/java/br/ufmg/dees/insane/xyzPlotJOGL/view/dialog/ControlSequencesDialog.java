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

package br.ufmg.dees.insane.xyzPlotJOGL.view.dialog;

import java.awt.BorderLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;

import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import br.ufmg.dees.insane.util.plotModel.ISequence;
import br.ufmg.dees.insane.util.plotModel.PlotModel;
import br.ufmg.dees.insane.xyzPlotJOGL.view.InternalInterfaceXYZPlotJOGL;
import br.ufmg.dees.insane.xyzPlotJOGL.view.XYZPlotViewJOGL;


/** This JFrame controls which the sequence(s) of a PlotModel is/are to be displayed. 
 * @author Samuel Penna, Filipe Emanuel.
 * @since October 2012. */
public class ControlSequencesDialog extends JFrame {

	private static final long serialVersionUID = 1L;

	private InternalInterfaceXYZPlotJOGL intFrame;
	private ArrayList<ISequence> originalSeqs;

	/** The constructor of this class.
	 * @param intFrame a InternalInterfaceXYZPlotJOGL. */
	public ControlSequencesDialog(InternalInterfaceXYZPlotJOGL intFrame) {
		this.intFrame = intFrame;
		this.originalSeqs = intFrame.getModel().getSequencesList();
		init();
	}

	/** */
	private void init() {

		this.setLocationRelativeTo(intFrame);
		final PlotModel model = intFrame.getModel();
		int size = model.getSequencesList().size();

		Object[] columnNames = { "Models Sequences" };
		Object[][] rowData = new Object[size][1];
		for (int i = 0; i < size; i++) {
			rowData[i][0] = " " + model.getSequencesList().get(i).getLabel();
		}

		final JTable table = new JTable(rowData, columnNames) {
			private static final long serialVersionUID = 1L;
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}			
		};

		table.setShowGrid(false);
		table.setRowHeight(table.getRowHeight() + 10);

		JScrollPane scrollPane = new JScrollPane(table);
		this.add(scrollPane, BorderLayout.CENTER);

		this.setSize(400, 400);

		table.setCellSelectionEnabled(true);
		ListSelectionModel lineSelectionModel = table.getSelectionModel();
		lineSelectionModel.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);		
		lineSelectionModel.addListSelectionListener(new ListSelectionListener() {
			public void valueChanged(ListSelectionEvent e) {
				if (!e.getValueIsAdjusting()) {

					int[] selectedRow = table.getSelectedRows();

					ArrayList<ISequence> currentSeqs = new ArrayList<ISequence>();

					for (int i = 0; i < selectedRow.length; i++) {
						currentSeqs.add(originalSeqs.get(selectedRow[i]));
					}

					model.setSequencesList(currentSeqs);					
					((XYZPlotViewJOGL) intFrame.getView()).getDrawingAreaJOGL().display();

				}
			}
		});

		this.setDefaultCloseOperation(HIDE_ON_CLOSE);
		this.addWindowListener(new WindowAdapter() {
			public void windowClosing(WindowEvent evt) {
				model.setSequencesList(originalSeqs);
				System.out.println("OUT: ");
				System.exit(0);
			}
		});

	}


}
