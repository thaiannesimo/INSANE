/*
 * > /*
 >  * INSANE - Interactive Structural Analysis Environment
 >  *
 >  * Copyright (C) 2003-2004
 >  * Universidade Federal de Minas Gerais
 >  * Escola de Engenharia
 >  * Departamento de Engenharia de Estruturas
 >  *
 >  * Author's email :     insane@dees.ufmg.br
 >  * Author's Website :   http://www.dees.ufmg.br/insane
 >  *
 >  * This program is free software; you can redistribute it and/or
 >  * modify it under the terms of the GNU General Public License
 >  * as published by the Free Software Foundation; either version 2
 >  * of the License, or any later version.
 >  *
 >  * This program is distributed in the hope that it will be useful,
 >  * but WITHOUT ANY WARRANTY; without even the implied warranty of
 >  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 >  * GNU General Public License for more details.
 >  *
 >  * You should have received a copy of the GNU General Public License
 >  * along with this program; if not, write to the Free Software
 >  * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-
 > 1307, USA.
 *
 */

package br.ufmg.dees.insane.ui.rich.postp.postp_view.command;

import java.util.ArrayList;

import javax.swing.JInternalFrame;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.model.postp.GeoPostpModel;
import br.ufmg.dees.insane.model.postp.PostpModel;
import br.ufmg.dees.insane.model.postp.StepPostp;
import br.ufmg.dees.insane.persistence.PostpPersistence.PostpPersistenceAsXML;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.InterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.PostpViewState;

/**
 *
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since January 2004
 */
public class SetStepCommand implements Command {
	
	private InterfacePostp parent;
	private PostpModel postpModel = new PostpModel();
	private StepPostp stepPostp = new StepPostp();
	private ArrayList steps;
	
//	*****************************************************************************
	
	/** Creates new GridCommand */
	public SetStepCommand(JInternalFrame parent) {
		this.parent = (InterfacePostp)parent;
	}
	
	/** Creates new GridCommand */
	public SetStepCommand() {
		
	}
	
//	*****************************************************************************
	
	public void execute() {
		
		if(((PostpViewState)this.parent.getView().getViewState()).getLoadViewState().isOnMemoryOpt()){
			if(this.parent.getDesktop().getSetStepField().getValue()<=0){
				StepPostp current = ((StepPostp)(this.parent.getPostpModel().getStepList().get(0)));
				this.parent.setStep(current);
				this.parent.getDesktop().getSetStepField().setValue(1);
				this.parent.getDesktop().getCurrentStepField().setValue(1);
			}else if(this.parent.getDesktop().getSetStepField().getValue()<=this.parent.getPostpModel().getStepList().size()){
				StepPostp current = ((StepPostp)(this.parent.getPostpModel().getStepList().get((int)(this.parent.getDesktop().getSetStepField().getValue()-1))));
				this.parent.setStep(current);
				this.parent.getDesktop().getCurrentStepField().setValue(this.parent.getDesktop().getSetStepField().getValue());
			}else if(this.parent.getDesktop().getSetStepField().getValue()>this.parent.getPostpModel().getStepList().size()){
				StepPostp current = ((StepPostp)(this.parent.getPostpModel().getStepList().get((int)(this.parent.getPostpModel().getStepList().size()-1))));
				this.parent.setStep(current);
				this.parent.getDesktop().getSetStepField().setValue(this.parent.getPostpModel().getStepList().size());
				this.parent.getDesktop().getCurrentStepField().setValue(this.parent.getPostpModel().getStepList().size());
			}
		}else if(((PostpViewState)this.parent.getView().getViewState()).getLoadViewState().isOnDiskOpt()){
			steps =((PostpViewState)this.parent.getView().getViewState()).getLoadViewState().getStepLoaded();
			int currentStep = (int)this.parent.getDesktop().getSetStepField().getValue();
			if(currentStep<=0){
				currentStep = 1;
				PostpPersistenceAsXML p = new PostpPersistenceAsXML();
				p.fillInsaneFromFile((String)steps.get(currentStep-1));
				stepPostp = new StepPostp();
				stepPostp.addGeoPostpModel((GeoPostpModel)p.getStep().getGeoPostpModelList().get(0));
				stepPostp.addGeoPostpModel((GeoPostpModel)p.getStep().getGeoPostpModelList().get(1));
				postpModel = new PostpModel();
				postpModel.addStep(stepPostp);
				parent.setStep((StepPostp)postpModel.getStepList().get(0));
				parent.setPostpModel(postpModel);
				parent.toFront();
				this.parent.getDesktop().getCurrentStepField().setValue(currentStep);
				this.parent.getDesktop().getSetStepField().setValue(currentStep);
			}else if(currentStep<=steps.size()){
				PostpPersistenceAsXML p = new PostpPersistenceAsXML();
				p.fillInsaneFromFile((String)steps.get(currentStep-1));
				stepPostp = new StepPostp();
				stepPostp.addGeoPostpModel((GeoPostpModel)p.getStep().getGeoPostpModelList().get(0));
				stepPostp.addGeoPostpModel((GeoPostpModel)p.getStep().getGeoPostpModelList().get(1));
				postpModel = new PostpModel();
				postpModel.addStep(stepPostp);
				parent.setStep((StepPostp)postpModel.getStepList().get(0));
				parent.setPostpModel(postpModel);
				parent.toFront();
				this.parent.getDesktop().getCurrentStepField().setValue(currentStep);
			}else if(currentStep>steps.size()){
				currentStep = steps.size();
				PostpPersistenceAsXML p = new PostpPersistenceAsXML();
				p.fillInsaneFromFile((String)steps.get(currentStep-1));
				stepPostp = new StepPostp();
				stepPostp.addGeoPostpModel((GeoPostpModel)p.getStep().getGeoPostpModelList().get(0));
				stepPostp.addGeoPostpModel((GeoPostpModel)p.getStep().getGeoPostpModelList().get(1));
				postpModel = new PostpModel();
				postpModel.addStep(stepPostp);
				parent.setStep((StepPostp)postpModel.getStepList().get(0));
				parent.setPostpModel(postpModel);
				parent.toFront();
				this.parent.getDesktop().getCurrentStepField().setValue(currentStep);
				this.parent.getDesktop().getSetStepField().setValue(currentStep);
			}
		}
		
		this.parent.getView().getDrawingArea().repaint();
		
	}
	
//	*****************************************************************************
	
	public void undo() {
	}
	
//	*****************************************************************************
	
	public void redo() {
	}
	
	public InterfacePostp getParent() {
		return parent;
	}
	
	public void setParent(InterfacePostp parent) {
		this.parent = parent;
	}
	
//	*****************************************************************************
}
