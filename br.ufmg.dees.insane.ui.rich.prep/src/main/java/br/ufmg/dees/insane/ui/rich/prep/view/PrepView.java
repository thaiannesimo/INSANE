package br.ufmg.dees.insane.ui.rich.prep.view;

import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepGeoController;

/**
 * This class makes the view for the pre-processor.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since october 2006
 * @version 01/08/2007
 */
public class PrepView extends IView{
	
	private InternalInterfacePrep parent;
	
//  ****************************************************************************
	
	public PrepView(InternalInterfacePrep parent)
	{
	    this.parent = parent;
		super.setViewState(new PrepViewState());
		super.setDrawingArea(new DrawingArea((IView)this));
		super.setController(new PrepGeoController((IView)this));
	}
	
//  ****************************************************************************
    
    public void setCoord(String x, String y)
    {
    		parent.setCoord(x, y); 
    }

//  ****************************************************************************    
}  // end of this class
