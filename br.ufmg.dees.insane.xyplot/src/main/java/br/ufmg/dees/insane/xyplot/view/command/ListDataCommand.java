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
package br.ufmg.dees.insane.xyplot.view.command;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

import javax.swing.JInternalFrame;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InternalNotepad;
import br.ufmg.dees.insane.util.plotModel.Axis;
import br.ufmg.dees.insane.util.plotModel.ISequence;
import br.ufmg.dees.insane.util.plotModel.PlotModel;
import br.ufmg.dees.insane.xyplot.view.InternalInterfaceXYPlot;
import br.ufmg.dees.insane.xyplot.view.XYPlotViewState;

/**
 * List data command.
 * @author Samuel Silva Penna
 */
public class ListDataCommand implements Command {

	private InternalInterfaceXYPlot intFrame;

	/** 
	 * Creates new BoundaryCommand.
	 * @param parent parent interface
	 */
	public ListDataCommand(JInternalFrame parent) {
		this.intFrame = (InternalInterfaceXYPlot) parent;
	}

	/** {@inheritDoc} */
	@Override
	public void execute() {
		Thread r = new Thread() {
			@Override
			public void run() {
				intFrame = (InternalInterfaceXYPlot) intFrame.getOwner().getDesktop().getSelectedFrame();
				InternalNotepad window = new InternalNotepad();
				window.setParentModelTitle(intFrame.getModel().getParentModelTitle());
				window.setCurrentThread(this);
				window.getTextArea().setText(getData(intFrame.getModel()));
				window.setVisible(true);
				intFrame.getOwner().addInternalFrame(window);
				window.load();
			}
		};
		r.start();
	}

	/**
	 * Returns data.
	 * @param xyPlot XYPlot
	 * @return a string containing data
	 */
	private String getData(PlotModel xyPlot) {
		DecimalFormat numberFormat = new DecimalFormat();
		numberFormat.setDecimalSeparatorAlwaysShown(false);
		numberFormat.setGroupingUsed(true);
		numberFormat.setMaximumFractionDigits(15);
		numberFormat.setMinimumFractionDigits(15);
		DecimalFormatSymbols fsym = new DecimalFormatSymbols();
		fsym.setDecimalSeparator(((XYPlotViewState) this.intFrame.getView().getViewState()).getDecimalSeparator());
		numberFormat.setDecimalFormatSymbols(fsym);

		String data = "";
		data += "---------------------------------------------------------------------------------------------------------------------------\n";
		data += "Graphic Data: " + xyPlot.getTitle() + "\n";
		data += "No. Sequences: " + (xyPlot.getSequencesList()).size() + "\n";
		for (int i = 0; i < xyPlot.getSequencesList().size(); i++) {
			data += "---------------------------------------------------------------------------------------------------------------------------\n";
			ISequence seq = xyPlot.getSequencesList().get(i);
			data += "Sequence: " + seq.getLabel() + "\n";

			Axis axisX = xyPlot.getAxisList().get(0);
			Axis axisY = xyPlot.getAxisList().get(1);

			data += "---------------------------------------------------------------------------------------------------------------------------\n";
			data += "Point" + "\t" + axisX.getLabel() + "\t\t" + axisY.getLabel() + "\n";
			data += "---------------------------------------------------------------------------------------------------------------------------\n";

			for (int j = 0; j < seq.getPointsList().size(); j++) {
				String x = numberFormat.format(seq.getPointsList().get(j).getX());
				String y = numberFormat.format(seq.getPointsList().get(j).getY());
				data += (j + 1) + "\t" + x + "\t\t" + y + "\n";
			}
			data += "\n\n";
		}
		return data;
	}

	/** {@inheritDoc} */
	@Override
	public void undo() {
	}

	/** {@inheritDoc} */
	@Override
	public void redo() {
	}

}
