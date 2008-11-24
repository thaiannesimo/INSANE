/**
 * 
 */
package br.ufmg.dees.insane.ui.rich.crossSection.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceCrossSection;
import br.ufmg.dees.insane.ui.rich.crossSection.controller.CrossSectionController;

/**
 * @author Débora Cordeiro
 *
 */
public class FitLimitsCommand implements Command {
	
	private InternalInterfaceCrossSection intFrame;
	
	
	/**
	 * The constructor.
	 * @param intFrame the intFrame the InternalInterfaceCrossSection
	 */
	public FitLimitsCommand(InternalInterfaceCrossSection intFrame) {
		this.intFrame = intFrame;
	}


	/**
	 * Calls the constroler's fit method.
	 */
	public void execute() {
		
		((CrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).fit();
		
	}
	

	
	public void redo() {
		// TODO Auto-generated method stub
		
	}


	
	public void undo() {
		// TODO Auto-generated method stub
		
	}

}
