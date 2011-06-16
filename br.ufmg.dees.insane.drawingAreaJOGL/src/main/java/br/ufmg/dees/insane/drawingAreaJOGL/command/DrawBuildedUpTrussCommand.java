package br.ufmg.dees.insane.drawingAreaJOGL.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.view.dialog.DrawBuildedUpFrameDialog;
import br.ufmg.dees.insane.drawingAreaJOGL.view.dialog.DrawBuildedUpTrussDialog;

public class DrawBuildedUpTrussCommand implements Command{



	private InternalInterface intFrame;
	private InsaneInterface frame;
	private boolean owner = false;
	private DrawBuildedUpTrussDialog dlg;

	
	/**
	 * @param parent the parent internal interface
	 */
	public DrawBuildedUpTrussCommand(InternalInterface parent) {
		this.intFrame = parent;
	
	}

	/**
	 * @param parent the parent insane interface
	 */
	public DrawBuildedUpTrussCommand(InsaneInterface parent) {
		this.frame = parent;
		this.owner = true;
		
	}
	
	
	/**
	 * 	The execute method.
	 */
	public void execute() {
		if (!owner){
			this.dlg = new DrawBuildedUpTrussDialog(intFrame, false);
		} else {
			this.dlg = new DrawBuildedUpTrussDialog(frame, false);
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

	public DrawBuildedUpTrussDialog getDlg() {
		return dlg;
	}
	
	
	
}
