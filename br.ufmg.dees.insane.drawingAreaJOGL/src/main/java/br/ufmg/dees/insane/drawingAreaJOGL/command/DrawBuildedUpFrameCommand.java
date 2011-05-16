package br.ufmg.dees.insane.drawingAreaJOGL.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.view.dialog.DrawBuildedUpFrameDialog;

public class DrawBuildedUpFrameCommand implements Command{
	
	private InternalInterface parent;

	/**
	 * @param parent the parent internal interface
	 */
	public DrawBuildedUpFrameCommand(InternalInterface parent) {
		this.parent = parent;
	
	}

	/**
	 * 	The execute method.
	 */
	public void execute() {
		DrawBuildedUpFrameDialog dlg = new DrawBuildedUpFrameDialog(parent, false);
		dlg.setVisible(true);
	}

	/**
	 * Impossible to undo - not implemented.
	 */
	public void undo() {
		
	}

	/**
	 * Impossible to redo - not implemented.
	 */
	public void redo() {
	}
	

}
