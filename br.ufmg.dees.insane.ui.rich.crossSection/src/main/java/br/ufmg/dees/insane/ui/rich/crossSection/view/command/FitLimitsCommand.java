/**
 * 
 */
package br.ufmg.dees.insane.ui.rich.crossSection.view.command;

import java.util.ArrayList;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceCrossSection;
import br.ufmg.dees.insane.ui.rich.crossSection.controller.CrossSectionController;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * @author Débora Cordeiro
 *
 */
public class FitLimitsCommand implements Command{
	
	private InternalInterfaceCrossSection intFrame;
	
	
	/**
	 * @param intFrame
	 */
	public FitLimitsCommand(InternalInterfaceCrossSection intFrame) {
		this.intFrame = intFrame;
	}


	
	public void execute() {
		
		((CrossSectionController)intFrame.getViewGL().getControllerJOGL()).fit();
		
	}
	

	
	public void redo() {
		// TODO Auto-generated method stub
		
	}


	
	public void undo() {
		// TODO Auto-generated method stub
		
	}

}
