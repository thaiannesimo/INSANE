package br.ufmg.dees.insane.commons.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InternalInterface;

//*****************************************************************************

/**
 * @author Fernandez, Luiz Henrique
 * @version 07/07/2007
 */
public class ZoomWheelCommand implements Command {

	private InternalInterface parent;
	
//*****************************************************************************
	
	/** Creates new ZoomWheelCommand */
    public ZoomWheelCommand(InternalInterface parent)
    {
        this.parent = parent;
    }
    
// *****************************************************************************
    
	public void execute() {
		int wheelRotantion = parent.getView().getDrawingArea().getWheelRotantion();
		if ( wheelRotantion == 1){
			Command zoomOut = new ZoomOutCommand(parent);
			zoomOut.execute();
		}
		else {
			Command zoomIn = new ZoomInCommand(parent);
			zoomIn.execute();
		}
	}

//*****************************************************************************
	
	public void redo() {
		// TODO Auto-generated method stub

	}

//*****************************************************************************
	
	public void undo() {
		// TODO Auto-generated method stub

	}
//*****************************************************************************
}
//*****************************************************************************