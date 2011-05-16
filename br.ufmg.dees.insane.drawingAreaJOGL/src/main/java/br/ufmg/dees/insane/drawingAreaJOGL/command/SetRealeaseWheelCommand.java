package br.ufmg.dees.insane.drawingAreaJOGL.command;

//import br.ufmg.dees.insane.commons.command.SetWheelMoveMouseB2Command;
//import br.ufmg.dees.insane.commons.command.ZoomWheelCommand;

import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.command.Command;

import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;

public class SetRealeaseWheelCommand implements Command{

	private InternalInterface intFrame;
	private Command cmd;

	/** Creates new SetWhellReleaseMouseCommand.
	 * @param parent The parent InternalInterface
	 */
	public SetRealeaseWheelCommand(InternalInterface parent, Command cmd) {
		this.intFrame = parent;  
		this.cmd = cmd;
	} 

	/** The execute method.<br> */
	public void execute() {
		
		((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().setMouseWheelReleasedCmd(cmd);
		((IViewJOGL) intFrame.getView()).getViewStateJOGL().setInAction(false);
		((IViewJOGL) intFrame.getView()).getControllerJOGL().compose();
		((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().display();
		
		
    	//intFrame.getView().getDrawingArea().setCursor();
		//intFrame.getView().getDrawingArea().setWheelCommand(new ZoomWheelCommand(intFrame));
		//intFrame.getView().getDrawingArea().setMouseWheelDraggedCmd(new SetWheelMoveMouseB2Command(intFrame));
	}

	/** Impossible to undo - not implemented. */
	public void undo() { }

	/** Impossible to redo - not implemented. */
	public void redo() { }

	
	
}