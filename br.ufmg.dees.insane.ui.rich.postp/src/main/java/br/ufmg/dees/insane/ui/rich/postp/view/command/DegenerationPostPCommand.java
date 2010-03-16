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
package br.ufmg.dees.insane.ui.rich.postp.view.command;

import java.util.ArrayList;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.postp.PostpModel;
import br.ufmg.dees.insane.model.postp.StepPostp;
import br.ufmg.dees.insane.parser.HalfEdgeToGeoPostModel;
import br.ufmg.dees.insane.parser.combinations.FramedStaticLinearAnalysis;
import br.ufmg.dees.insane.persistence.StepModel;
import br.ufmg.dees.insane.ui.rich.postp.CrossSectionEfforts;
import br.ufmg.dees.insane.ui.rich.postp.DegenerationPostP;
import br.ufmg.dees.insane.ui.rich.postp.InternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.controller.PostpController;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;

/**
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @see br.ufmg.dees.insane.commons.command.Command
 * @since march 2010.
 */
public class DegenerationPostPCommand implements Command {

	private InternalInterfacePostp intFrame;
	
	/**
	 * The Constructor method for this class.
	 * @param parent The parent interface.
	 */
	public DegenerationPostPCommand(InternalInterfacePostp parent) {
		this.intFrame = parent;
	}

	/** {@inheritDoc} */
	
	public void execute() {
		
		
		ArrayList<Object> aux = this.intFrame.getView().getController().getSelection();
		Face selection = new Face();
		for (int i = 0; i < aux.size(); i++) {
			if (aux.get(i) instanceof Face) {
				selection = ((Face) aux.get(i));
			} else {
				selection = null;
			}
		}
		
		HalfEdgeDataStructure model  = ((PostpController)this.intFrame.getView().getController()).getModelFemMesh();
		Face temp = model.getFace(selection.getId());
		
		CrossSectionEfforts cse = new CrossSectionEfforts(temp,3.0);
		double[] efforts = cse.getEfforts();
		
		
		double n = efforts[0];
		double vy = efforts[1];
		double vz = efforts[2];
		double t = efforts[3];
		double my = efforts[4];
		double mz = efforts[5];
		
		String key = (String)temp.getValue("DEGENERATION");
		
		DegenerationPostP dgPP = new DegenerationPostP(n, vy, vz, t, my, mz);
		dgPP.setDataStructure(((FramedStaticLinearAnalysis)((InternalInterface)this.intFrame).getCombinable())
				.getDegenerationsDataStructureMap().get(key));
		
		dgPP.calculeStress();
		
		HalfEdgeDataStructure crossSection = dgPP.getDataStructure();
			
		HalfEdgeToGeoPostModel parser = new HalfEdgeToGeoPostModel(crossSection);
		StepPostp step = new StepPostp();
		step.addGeoPostpModel(parser.getGeoPostpModel());

		PostpModel postpModel = new PostpModel();
		postpModel.addStep(step);
		postpModel.setLabel("CrossSection");
		
		InternalInterfacePostp intFrame = new InternalInterfacePostp();
		intFrame.validate();
		intFrame.setPostpModel(postpModel);
		intFrame.setModel(step);
		intFrame.setTitle(postpModel.getLabel());
		this.intFrame.getOwner().addInternalFrame(intFrame);
		intFrame.toFront();
		
		//PostpViewState state = (PostpViewState) (intFrame).getView().getViewState();
		
		//setting the contours configurations (on/off)
//		state.getElementsPlotContoursViewState().setIsOn(true);
//		state.getElementsPlotContoursViewState().setContourOnOff(false);
//		state.getElementsPlotContoursViewState().setDiscontinuosContourOnOff(true);
//		state.getNodalsPlotContoursViewState().setIsOn(false);
//		state.getNodalsPlotContoursViewState().setContourOnOff(false);
//		state.getNodalsPlotContoursViewState().setContourMeshStateOnOff(false);
		
//		state.getElementsPlotContoursViewState().setKeyValue(this.textField1.getText());
//		((PostpController) intFrame.getView().getController()).setKey(this.textField1.getText());
//		
//		this.state.setFracDigits(this.precision.getSelectedIndex());
//		state.getScaleColorsViewState().setScaleContoursOnOff(true);
		// ((PostpController)(this.intFrame).getView().getController()).width
		// = 2;
		((PostpController) (this.intFrame).getView().getController()).compose();
		(intFrame).getView().getDrawingArea().repaint();
		
		
	}
	
	

	/** {@inheritDoc} */
	
	public void undo() {
	
	}

	/** {@inheritDoc} */
	
	public void redo() {
	
	}

	/**The method return the getParent.
	 * @return the parent
	 */
	public InternalInterfacePostp getParent() {
		return intFrame;
	}

	/**The method sets the InternalInterfacePostp.
	 * @param parent the parent to set
	 */
	public void setParent(InternalInterfacePostp parent) {
		this.intFrame = parent;
	}

}
