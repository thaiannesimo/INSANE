package br.ufmg.dees.insane.drawingAreaJOGL.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.view.dialog.DrawBuildedUpFrameDialog;

public class DrawBuildedUpFrameCommand implements Command{
	
	private InternalInterface intFrame;
	private InsaneInterface frame;
	private boolean owner = false;
	private DrawBuildedUpFrameDialog dlg;
	
	/**
	 * @param parent the parent internal interface
	 */
	public DrawBuildedUpFrameCommand(InternalInterface parent) {
		this.intFrame = parent;
	
	}

	/**
	 * @param parent the parent insane interface
	 */
	public DrawBuildedUpFrameCommand(InsaneInterface parent) {
		this.frame = parent;
		owner = true;
		
	}
	
	/**
	 * 	The execute method.
	 */
	public void execute() {
		if (!owner){
			this.dlg = new DrawBuildedUpFrameDialog(intFrame, false);
		} else {
			this.dlg = new DrawBuildedUpFrameDialog(frame, false);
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

	public DrawBuildedUpFrameDialog getDlg() {
		return dlg;
	}

	

}
