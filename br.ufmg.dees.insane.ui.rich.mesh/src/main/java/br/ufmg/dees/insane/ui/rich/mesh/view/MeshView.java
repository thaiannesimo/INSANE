package br.ufmg.dees.insane.ui.rich.mesh.view;

import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.ui.rich.mesh.controller.PrepMeshController;

/**
 * This class makes the view for the pre-processor.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since october 2006
 * @version 01/08/2007
 */
public class MeshView extends IView{
	
	private InternalInterfaceMesh parent;
	
//  ****************************************************************************
	
	public MeshView(InternalInterfaceMesh parent)
	{
	    this.parent = parent;
		super.setViewState(new MeshViewState());
		super.setDrawingArea(new DrawingArea((IView)this));
		super.setController(new PrepMeshController((IView)this));
	}
	
//  ****************************************************************************
    
    public void setCoord(String x, String y)
    {
    		parent.setCoord(x, y); 
    }

//  ****************************************************************************    
}  // end of this class
