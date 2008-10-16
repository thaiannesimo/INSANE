/*
 * Created on Apr 25, 2005
 *
 * TODO To change the template for this generated file go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
package br.ufmg.dees.insane.drawingAreaJOGL.view;

import br.ufmg.dees.insane.drawingAreaJOGL.controller.ControllerJOGL;

/**
 * @author roque TODO To change the template for this generated type comment go
 *         to Window - Preferences - Java - Code Style - Code Templates
 */
public abstract class IViewJOGL {

	private DrawingAreaJOGL drawingAreaJOGL;

	private ViewStateJOGL viewStateJOGL;

	private ControllerJOGL controllerJOGL;

	public IViewJOGL() {

	}

    
    public DrawingAreaJOGL getDrawingAreaJOGL(){
        return drawingAreaJOGL;
    }

    
    public void setDrawingAreaJOGL(DrawingAreaJOGL drawingAreaJOGL){
        this.drawingAreaJOGL = drawingAreaJOGL;
    }

    
    public ViewStateJOGL getViewStateJOGL(){
        return viewStateJOGL;
    }

    
    public void setViewStateJOGL(ViewStateJOGL viewStateJOGL){
        this.viewStateJOGL = viewStateJOGL;
    }

    
    public ControllerJOGL getControllerJOGL(){
        return controllerJOGL;
    }

    
    public void setControllerJOGL(ControllerJOGL controllerJOGL){
        this.controllerJOGL = controllerJOGL;
    }

	

	

//***************************************************************************************************
}//end of this class
