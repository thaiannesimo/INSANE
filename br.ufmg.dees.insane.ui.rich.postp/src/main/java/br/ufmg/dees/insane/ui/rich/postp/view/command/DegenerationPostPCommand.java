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
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.postp.PointModel;
import br.ufmg.dees.insane.model.postp.PostpModel;
import br.ufmg.dees.insane.model.postp.StepPostp;
import br.ufmg.dees.insane.parser.HalfEdgeToGeoPostModel;
import br.ufmg.dees.insane.parser.combinations.FramedStaticLinearAnalysis;
import br.ufmg.dees.insane.parser.combinations.FramedStaticPhisicallyNonLinearAnalysis;
import br.ufmg.dees.insane.ui.rich.postp.InternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.controller.PostpController;
import br.ufmg.dees.insane.ui.rich.postp.view.dialog.CrossSectionPostPDialog;

/**
 * 
 * @author Samuel Penna, Roque Pitangueira, Debora Cordeiro
 * @see br.ufmg.dees.insane.commons.command.Command
 * @since march 2010.
 */
public class DegenerationPostPCommand implements Command {

	private InternalInterfacePostp intFrame;
	private Double distanceX = null;
	/**
	 * The Constructor method for this class.
	 * @param parent The parent interface.
	 */
	public DegenerationPostPCommand(InternalInterfacePostp parent) {
		this.intFrame = parent;
	}

	/** {@inheritDoc} */
	public void execute() {
		if (intFrame.getCombinable() instanceof FramedStaticLinearAnalysis) {
			ArrayList<Object> aux = this.intFrame.getView().getController().getSelection();
			Face selection = new Face();
			for (int i = 0; i < aux.size(); i++) {
				if (aux.get(i) instanceof Face) {
					selection = ((Face) aux.get(i));
				} else {
					selection = null;
				}
			}		
			
			HalfEdgeDataStructure model  = ((PostpController) this.intFrame.getView().getController()).getModelFemMesh();
			Face temp = model.getFace(selection.getId());
			
			CrossSectionPostPDialog dlg = new CrossSectionPostPDialog(temp, this.intFrame, false);
			dlg.setVisible(true);	
		} else if (intFrame.getCombinable() instanceof FramedStaticPhisicallyNonLinearAnalysis){
			
//			ArrayList<Object> aux = this.intFrame.getView().getController().getSelection();
//            PointModel selection = new PointModel();
//			for (int i = 0; i < aux.size(); i++) {
//				if (aux.get(i) instanceof PointModel) {
//					selection = ((PointModel) aux.get(i));
//				} else {
//					selection = null;
//				}
//			}
			
			ArrayList<Object> aux = this.intFrame.getView().getController().getSelection();
            Vertex selection = new Vertex();
			for (int i = 0; i < aux.size(); i++) {
				if (aux.get(i) instanceof Vertex) {
					selection = ((Vertex) aux.get(i));
				} else {
					selection = null;
				}
			}
			
			PointModel temp = intFrame.getModel().getGeoPostpModel("IPGeoPostp").getPointModel(selection.getId());
			
			HalfEdgeToGeoPostModel parser = new HalfEdgeToGeoPostModel((HalfEdgeDataStructure)temp.getValue("CrossSection"));
			StepPostp step = new StepPostp();
			step.addGeoPostpModel(parser.getGeoPostpModel());

			PostpModel postpModel = new PostpModel();
			postpModel.addStep(step);
			postpModel.setLabel("CrossSection");
			
			InternalInterfacePostp newintFrame = new InternalInterfacePostp();
			newintFrame.validate();
			newintFrame.setPostpModel(postpModel);
			newintFrame.setModel(step);
			newintFrame.setTitle(postpModel.getLabel());
			intFrame.getOwner().addInternalFrame(newintFrame);
			newintFrame.toFront();
			
			((PostpController) (newintFrame).getView().getController()).compose();
			(newintFrame).getView().getDrawingArea().repaint();
			
		}
		
		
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

	/**
	 * @return the distanceX
	 */
	public double getDistanceX() {
		return distanceX;
	}

	/**
	 * @param distanceX the distanceX to set
	 */
	public void setDistanceX(double distanceX) {
		this.distanceX = distanceX;
	}
	

}
