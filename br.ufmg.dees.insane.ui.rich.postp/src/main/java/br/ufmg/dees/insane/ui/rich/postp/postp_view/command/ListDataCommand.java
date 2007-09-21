/*
 * Created on 05/07/2005
 *
 * TODO To change the template for this generated file go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
package br.ufmg.dees.insane.ui.rich.postp.postp_view.command;

import java.text.DecimalFormat;

import javax.swing.JInternalFrame;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.INotePad;
import br.ufmg.dees.insane.model.postp.GeoPostpModel;
import br.ufmg.dees.insane.model.postp.PointModel;
import br.ufmg.dees.insane.model.postp.PostpModel;
import br.ufmg.dees.insane.model.postp.StepPostp;
import br.ufmg.dees.insane.ui.rich.postp.InternalInterfacePostp;
import br.ufmg.dees.insane.xyplot.xyplot_model.Axis;
import br.ufmg.dees.insane.xyplot.xyplot_model.ISequence;
import br.ufmg.dees.insane.xyplot.xyplot_model.XYPlot;
import br.ufmg.dees.insane.xyplot.xyplot_view.InternalInterfaceXYPlot;


/**
 * @author  Samuel Silva Penna  TODO To change the template for this generated type comment go to  Window - Preferences - Java - Code Style - Code Templates
 */
public class ListDataCommand implements Command{

	private InternalInterfacePostp intFrame;

//	*****************************************************************************

	/** Creates new BoundaryCommand */
	public ListDataCommand(JInternalFrame parent) {
		this.intFrame = (InternalInterfacePostp)parent;
	}

//	*****************************************************************************

	public void execute() {
		Thread r = new Thread() {
			public void run(){
				intFrame = ((InternalInterfacePostp)(intFrame.getOwner()).getDesktop().getSelectedFrame());
				INotePad window = new INotePad();
				window.setCurrentThread(this);
				window.getTextArea().setText(getData(intFrame.getPostpModel()));
				window.setVisible(true);
				window.load();
			}
		};
		r.start();
	}

	private String getData(PostpModel model){
		DecimalFormat numberFormat = new DecimalFormat();
		numberFormat.setDecimalSeparatorAlwaysShown(false);
		numberFormat.setGroupingUsed(true);
		numberFormat.setMaximumFractionDigits(15);
		numberFormat.setMinimumFractionDigits(15);
		
		String data = "";
		data +="-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------\n";
		data += "Model: "+model.getLabel()+"\n";
		data += "No. steps: "+(model.getStepList()).size()+"\n";
		for(int i = 0;i<model.getStepList().size();i++){
		    data +="-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------\n";
			StepPostp step = model.getStepList().get(i);
			data += "Step: "+(i+1)+"\n";

			data +="-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------\n";
			data += "Node"+"\t"+"coord X           "+"\t\t"+"coord Y           "+"\t\t"+"coord Z           "+"\t\t"+"State Variable X  "+"\t\t"+"State Variable Y  "+"\t\t"+"State Variable Z  "+"\n";
			data +="-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------\n";
			
			for(int j = 0;j<((GeoPostpModel)step.getGeoPostpModelList().get(0)).getPoints().size();j++){
			    
			    	PointModel p = ((GeoPostpModel)step.getGeoPostpModelList().get(0)).getPoints().get(j);
			    
				String x = numberFormat.format(p.getX());
				String y = numberFormat.format(p.getY());
				String z = numberFormat.format(p.getZ());
				
				String stvX;
				String stvY;
				String stvZ;
				
				if(p.getValues().containsKey("Displacement-Dx")){
				    stvX = numberFormat.format(p.getValue("Displacement-Dx"));
				}else{
				    stvX = numberFormat.format(0.0);
				}
				if(p.getValues().containsKey("Displacement-Dy")){
				    stvY = numberFormat.format(p.getValue("Displacement-Dy"));
				}else{
				    stvY = numberFormat.format(0.0);
				}
				    
				if(p.getValues().containsKey("Displacement-Dz")){
				    stvZ = numberFormat.format(p.getValue("Displacement-Dz"));
				}else{
				    stvZ = numberFormat.format(0.0);
				}
				
				
				
				data += p.getLabel()+"\t"+x+"\t\t"+y+"\t\t"+z+"\t\t"+stvX+"\t\t"+stvY+"\t\t"+stvZ+"\n";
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
