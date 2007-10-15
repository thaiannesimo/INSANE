/*
 * Created on 05/07/2005
 *
 * TODO To change the template for this generated file go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
package br.ufmg.dees.insane.xyplot.xyplot_view.command;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

import javax.swing.JInternalFrame;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.INotePad;
import br.ufmg.dees.insane.xyplot.xyplot_model.Axis;
import br.ufmg.dees.insane.xyplot.xyplot_model.ISequence;
import br.ufmg.dees.insane.xyplot.xyplot_model.XYPlot;
import br.ufmg.dees.insane.xyplot.xyplot_view.InternalInterfaceXYPlot;


/**
 * @author  Samuel Silva Penna  TODO To change the template for this generated type comment go to  Window - Preferences - Java - Code Style - Code Templates
 */
public class ListDataCommand implements Command{

	private InternalInterfaceXYPlot intFrame;

//	*****************************************************************************

	/** Creates new BoundaryCommand */
	public ListDataCommand(JInternalFrame parent) {
		this.intFrame = (InternalInterfaceXYPlot)parent;
	}

//	*****************************************************************************

	public void execute() {
		Thread r = new Thread() {
			public void run(){
				intFrame = ((InternalInterfaceXYPlot)(intFrame.getOwner()).getDesktop().getSelectedFrame());
				INotePad window = new INotePad();
				window.setCurrentThread(this);
				window.getTextArea().setText(getData(intFrame.getModel()));
				window.setVisible(true);
				window.load();
			}
		};
		r.start();
	}

	private String getData(XYPlot xyPlot){
		DecimalFormat numberFormat = new DecimalFormat();
		numberFormat.setDecimalSeparatorAlwaysShown(false);
		numberFormat.setGroupingUsed(true);
		numberFormat.setMaximumFractionDigits(15);
		numberFormat.setMinimumFractionDigits(15);
		DecimalFormatSymbols fsym = new DecimalFormatSymbols();
		fsym.setDecimalSeparator('.');
		numberFormat.setDecimalFormatSymbols(fsym);
		
		String data = "";
		data +="---------------------------------------------------------------------------------------------------------------------------\n";
		data += "Graphic Data: "+xyPlot.getTitle()+"\n";
		data += "No. Sequences: "+(xyPlot.getSequencesList()).size()+"\n";
		for(int i = 0;i<xyPlot.getSequencesList().size();i++){
			data +="---------------------------------------------------------------------------------------------------------------------------\n";
			ISequence seq = xyPlot.getSequencesList().get(i);
			data += "Sequence: "+seq.getLabel()+"\n";

			Axis axisX = xyPlot.getAxisList().get(0);
			Axis axisY = xyPlot.getAxisList().get(1);

			data +="---------------------------------------------------------------------------------------------------------------------------\n";
			data += "Point"+"\t"+axisX.getLabel()+"\t\t"+axisY.getLabel()+"\n";
			data +="---------------------------------------------------------------------------------------------------------------------------\n";
			
			for(int j = 0;j<seq.getPointsList().size();j++){
				String x = numberFormat.format(seq.getPointsList().get(j).x);
				String y = numberFormat.format(seq.getPointsList().get(j).y);
				data += (j+1)+"\t"+x+"\t\t"+y+"\n";
			}
			data +="\n\n";
		}
		return data;
	}

	public void undo() {
	}

	public void redo() {
	}

//	*****************************************************************************
}
