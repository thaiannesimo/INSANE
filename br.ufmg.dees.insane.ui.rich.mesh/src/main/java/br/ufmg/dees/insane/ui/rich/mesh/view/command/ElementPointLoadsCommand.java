/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2005
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
* 
* Author's email :    insane@dees.ufmg.br
* Author's website :  http://www.dees.ufmg.br/insane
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
import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.ElementPointLoadsDialog;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;

/** This command sets forces to selected frame element.
 * @author Ferreira, Reginaldo, & Pitangueira, Roque
 * @since 27/10/2007
 * @version 27/10/2007
 */
public class ElementPointLoadsCommand implements Command, Cloneable {
	
	private InternalInterfaceMesh intFrame;
	private InsaneInterface frame;
	private MeshPrepModel meshModel;
	private MeshPrepController controller;
	private DrawingArea da;
	private ArrayList<Object> selected;
	private ResourceBundle bundle;
	private PrepViewState state;
	private double lenght_Ref = 0;
    private ArrayList<Face> facesSelected;
    private HalfEdgeDataStructure dataStructure;
	
//*****************************************************************************
	
	/** Creates new SetNodeForcesCommand */
	public ElementPointLoadsCommand(InternalInterfaceMesh parent) 
	{
		this.intFrame = parent;
	}
	
//  ****************************************************************************
	
	/** Execute method. */
	public void execute() 
	{
		this.frame = (InsaneInterface)intFrame.getOwner();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		this.da = this.intFrame.getView().getDrawingArea();
		this.dataStructure = (this.intFrame.getController().getMeshModel()).getDataStructure();
		this.controller = (MeshPrepController)this.intFrame.getController();
		this.meshModel = intFrame.getController().getMeshModel();
		this.selected = controller.getSelection();
		this.state = (PrepViewState)this.intFrame.getView().getViewState();
        this.facesSelected = new ArrayList<Face>();
		
		ArrayList<Edge> framedElemList = new ArrayList<Edge>();
		
		if (!selected.isEmpty())
		{
			for (int i=0; i<selected.size(); i++)
			{
				Object obj = selected.get(i);
				if (obj instanceof Face) { facesSelected.add((Face)obj); }
			}
			
			for (int i=0; i<facesSelected.size(); i++)
			{
				Face face = facesSelected.get(i);						
				String faceType = (String)face.getValue("FACETYPE");
				
				if (faceType.equalsIgnoreCase("L2"))
				{ 
					LinkedList<Edge> edgesFaceList = dataStructure.getEdgesFace(face);
					Edge el = edgesFaceList.get(0);
					
					if (i==0)
					{
				    	lenght_Ref = el.getVStart().getCoords().distance(el.getVEnd().getCoords());
						framedElemList.add(el);
					}
					else
					{
				    	double lenght_i = el.getVStart().getCoords().distance(el.getVEnd().getCoords());
				    	if (lenght_i == lenght_Ref) { framedElemList.add(el); }
					}
				}
			}
		}
		if (!framedElemList.isEmpty())
		{
			frame.getStatusBar().addText(bundle.getString("cmdElemAttributes_msg1"));

			if (!meshModel.getLoadingList().isEmpty())
			{
				state.getVertexVisualizable().setLabelOn(true);
				state.getVertexVisualizable().setCoordsOn(true);
				da.repaint();

				ElementPointLoadsDialog dlg = new ElementPointLoadsDialog(intFrame, framedElemList, lenght_Ref);

				if (dlg.getOptionButton() == 1) // Btn_Fechar
				{
					state.getVertexVisualizable().setLabelOn(false);
					state.getVertexVisualizable().setCoordsOn(false);
					controller.getMeshModel().update();
					frame.getStatusBar().addText(bundle.getString("cmdElemAttributes_msg2"));
		        	SelectClearCommand cmd = new SelectClearCommand(intFrame);
					cmd.execute();
				}
			}
			else
			{
				String msg = bundle.getString("dlgLoading_msg39");
				JOptionPane.showMessageDialog(null, msg,
						bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
			}
		}
		else
		{
        	String msg = bundle.getString("dlgSelectFramedEl");
        	JOptionPane.showMessageDialog(null, msg,
            	    bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
        	SelectClearCommand cmd = new SelectClearCommand(intFrame);
			cmd.execute();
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
	
	/** Clone method. */
	public Object clone() {
		try {
			ElementPointLoadsCommand cmd = (ElementPointLoadsCommand)super.clone();
			return cmd;
		}catch (CloneNotSupportedException e) {
			throw new Error("Clonning ERROR - This should never happen!");
		}
	}
	
//  ****************************************************************************
}
