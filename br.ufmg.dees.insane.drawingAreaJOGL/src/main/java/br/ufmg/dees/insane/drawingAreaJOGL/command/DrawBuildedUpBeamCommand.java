package br.ufmg.dees.insane.drawingAreaJOGL.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.view.dialog.DrawBuildedUpBeamDialog;
import br.ufmg.dees.insane.drawingAreaJOGL.view.dialog.DrawBuildedUpFrameDialog;

public class DrawBuildedUpBeamCommand implements Command{

	private InternalInterface intFrame;
	private InsaneInterface frame;
	private boolean owner = false;
	private DrawBuildedUpBeamDialog dlg;

	/**
	 * @param parent the parent internal interface
	 */
	public DrawBuildedUpBeamCommand(InternalInterface parent) {
		this.intFrame = parent;
	
	}

	/**
	 * @param parent the parent insane interface
	 */
	public DrawBuildedUpBeamCommand(InsaneInterface parent) {
		this.frame = parent;
		owner = true;
		
	}
	
	/**
	 * 	The execute method.
	 */
	public void execute() {
		if (!owner){
			this.dlg = new DrawBuildedUpBeamDialog(intFrame, false);
		} else {
			this.dlg = new DrawBuildedUpBeamDialog(frame, false);
		}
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

	public DrawBuildedUpBeamDialog getDlg() {
		return dlg;
	}
	
}
