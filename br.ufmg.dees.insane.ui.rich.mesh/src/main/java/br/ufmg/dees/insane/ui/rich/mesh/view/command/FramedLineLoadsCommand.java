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
package br.ufmg.dees.insane.ui.rich.mesh.view.command;

import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.analysis.MeshAnalysisModel;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.FramedLineLoadsDialog;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;

/** This command sets line loads to elements.
 * @author Ferreira, Reginaldo, & Pitangueira, Roque
 * @since 27/10/2007
 * @version 22/02/2008
 */
public class FramedLineLoadsCommand implements Command, Cloneable {
	
	private InternalInterfaceMesh intFrame;
	private InsaneInterface frame;
	private MeshPrepModel meshModel;
	private MeshPrepController controller;
	private DrawingArea da;
	private ArrayList<Object> selected;
	private ResourceBundle bundle;
	private PrepViewState state;
	private double lengthRef = 0;
    private ArrayList<Face> facesSelected;
    private ArrayList<Edge> elemList;
    private HalfEdgeDataStructure dataStructure;
    private ArrayList<AnalysisModel> analysisModelList;
	
//*****************************************************************************
	
	/** 
	 * Creates new SetNodeForcesCommand.
	 * @param parent the current InternalInterfaceMesh
	 */
	public FramedLineLoadsCommand(InternalInterfaceMesh parent) {
		this.intFrame = parent;
	}
	
//  ****************************************************************************
	
	/** Execute method. */
	public void execute() {
		this.frame = (InsaneInterface) intFrame.getOwner();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		this.da = this.intFrame.getView().getDrawingArea();
		this.dataStructure = (this.intFrame.getController().getMeshModel()).getDataStructure();
		this.controller = (MeshPrepController) this.intFrame.getController();
		this.meshModel = intFrame.getController().getMeshModel();
		this.selected = controller.getSelection();
		this.state = (PrepViewState) this.intFrame.getView().getViewState();
        this.facesSelected = new ArrayList<Face>();
        this.analysisModelList = new ArrayList<AnalysisModel>();

		if (!selected.isEmpty()) {
			for (int i = 0; i < selected.size(); i++) {
				Object obj = selected.get(i);
				if (obj instanceof Face) { facesSelected.add((Face) obj); }
			}
		}
		elemList = new ArrayList<Edge>();
		
		this.filterElement();
		
		if (!elemList.isEmpty()) { 
			frame.getStatusBar().addText(bundle.getString("cmdElemAttributes_msg1"));

			if (!meshModel.getLoadingList().isEmpty()) {
				state.getVertexVisualizable().setLabelOn(true);
				da.repaint();

				FramedLineLoadsDialog dlg = new FramedLineLoadsDialog(intFrame, elemList, lengthRef, analysisModelList);

				if (dlg.getOptionButton() == 0) {
					selected.clear();
					state.getVertexVisualizable().setLabelOn(false);
					intFrame.getController().composeOnlyLoads();
		        	intFrame.getView().getController().deSelectAll();
		        	da.repaint();
					frame.getStatusBar().addText(bundle.getString("cmdElemAttributes_msg2"));
		        	SelectClearCommand cmd = new SelectClearCommand(intFrame);
					cmd.execute();
				} else {
					state.getVertexVisualizable().setLabelOn(false);
		        	intFrame.getView().getController().deSelectAll();
		        	da.repaint();
				}
			} else {
				String msg = bundle.getString("dlgLoading_msg39");
				JOptionPane.showMessageDialog(null, msg,
						bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
			}
		} else {
        	String msg = bundle.getString("dlgSelectEl");
        	JOptionPane.showMessageDialog(null, msg,
            	    bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
			
        	SelectClearCommand cmd = new SelectClearCommand(intFrame);
			cmd.execute();
		}
	}
	
//  ****************************************************************************

	/**
	 * Filters the edges of each element.
	 */
	private void filterElement() {
		Vertex vStart = null;
		Vertex vEnd = null;
		
		for (int i = 0; i < facesSelected.size(); i++) {
			Face face = facesSelected.get(i);						
			String faceType = (String) face.getValue("FACETYPE");
			
			if ((faceType.equalsIgnoreCase("L2")) 
			    || (faceType.equalsIgnoreCase("L3"))  
				|| (faceType.equalsIgnoreCase("L4"))) {
			
				if (faceType.equalsIgnoreCase("L2")) {
					vStart = dataStructure.getVerticesFace(face).get(0);
					vEnd   = dataStructure.getVerticesFace(face).get(1);
				} else if (faceType.equalsIgnoreCase("L3")) { 
					vStart = dataStructure.getVerticesFace(face).get(0);
					vEnd   = dataStructure.getVerticesFace(face).get(2);
				} else if (faceType.equalsIgnoreCase("L4"))  {
					vStart = dataStructure.getVerticesFace(face).get(0);
					vEnd   = dataStructure.getVerticesFace(face).get(3);
				}

				MeshAnalysisModel mam = new MeshAnalysisModel(bundle);
				mam.makeAnalysis((String) face.getValue("ANALYSISMODEL"));
				AnalysisModel anModel = mam.getAnalysisModel();
				
				analysisModelList.add(anModel);
				
				Edge auxEdge = new Edge(vStart, vEnd);
				auxEdge.setId(face.getId());

				// Filter the edges with the same length.
				if (i == 0) {
					lengthRef = auxEdge.getVStart().getCoords().distance(auxEdge.getVEnd().getCoords());
					elemList.add(auxEdge);
				} else {
					double lenghtI = auxEdge.getVStart().getCoords().distance(auxEdge.getVEnd().getCoords());
					if (lenghtI == lengthRef) { elemList.add(auxEdge); }
				}
			}
		}
	}

//  ****************************************************************************
	
	/** Impossible to undo - not implemented. */
	public void undo() {
	}
	
//  ****************************************************************************
	
	/** Impossible to redo - not implemented. */
	public void redo() {
	}
	
//  ****************************************************************************
	
	/** {@inheritDoc} */
	public Object clone() {
		try {
			FramedLineLoadsCommand cmd = (FramedLineLoadsCommand) super.clone();
			return cmd;
		} catch (CloneNotSupportedException e) {
			throw new Error("Clonning ERROR - This should never happen!");
		}
	}
	
//  ****************************************************************************
}
