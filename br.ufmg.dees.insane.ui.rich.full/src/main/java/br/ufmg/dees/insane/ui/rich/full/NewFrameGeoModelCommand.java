package br.ufmg.dees.insane.ui.rich.full;

import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.ui.rich.attributes.InternalInterfaceAttributes;

public class NewFrameGeoModelCommand implements Command{
	
	
	private final InsaneInterface frame;
	private ResourceBundle bundle;
	
	/**
	 * This constructor receives frame.
	 * 
	 * @param owner The owner InsaneInterface
	 */
	public NewFrameGeoModelCommand(InsaneInterface owner) {
		this.frame = owner;
	}

	public void execute() {
		
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
		NewFrameGeoModelDialog dlg = new NewFrameGeoModelDialog(this.frame);
		
	}

	public void redo() {
		// TODO Auto-generated method stub
		
	}

	public void undo() {
		// TODO Auto-generated method stub
		
	}

}
