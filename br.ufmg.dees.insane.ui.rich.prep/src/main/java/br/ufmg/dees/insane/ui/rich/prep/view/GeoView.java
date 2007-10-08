package br.ufmg.dees.insane.ui.rich.prep.view;

import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.model.prep.view.PrepViewState;
import br.ufmg.dees.insane.ui.rich.prep.controller.GeoPrepController;

/**
 * This class makes the view for the pre-processor.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since october 2006
 * @version 01/08/2007
 */
public class GeoView extends IView{
	
	private InternalInterfacePrep parent;
	
//  ****************************************************************************
	
	public GeoView(InternalInterfacePrep parent)
	{
	    this.parent = parent;
		super.setViewState(new PrepViewState());
		super.setDrawingArea(new DrawingArea(this));
		super.setController(new GeoPrepController(this));
	}
	
//  ****************************************************************************
    
    @Override
	public void setCoord(String x, String y)
    {
    		parent.setCoord(x, y); 
    }

//  ****************************************************************************    
}  // end of this class
