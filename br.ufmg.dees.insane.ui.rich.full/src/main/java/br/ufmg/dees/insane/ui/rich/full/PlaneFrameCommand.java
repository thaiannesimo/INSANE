package br.ufmg.dees.insane.ui.rich.full;

import java.io.File;

import javax.swing.JFileChooser;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.dialogs.DrawBuildedUpFrameDialog;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.ui.rich.attributes.GeneralInternalInterfaceAttributes;

public class PlaneFrameCommand implements Command{
	
	private InsaneInterface frame;
	
	/**
	 * @param parent the parent insane interface
	 */
	public PlaneFrameCommand(InsaneInterface parent) {
		this.frame = parent;
	}
	
	/**
	 * The execute method.
	 */
	public void execute() {
		JFileChooser fileChooser = new JFileChooser();
		fileChooser.setSelectedFile(new File("Model"));
		fileChooser.showDialog(frame, null);

		String modelName = fileChooser.getSelectedFile().getName();
		String path = fileChooser.getSelectedFile().getParent();

		GeneralInternalInterfaceAttributes intFrame = new GeneralInternalInterfaceAttributes();
		intFrame.setPath(path);
		intFrame.setModelName(modelName);
		intFrame.setOwner(frame);
		Combinable comb = Combinable.getInstance("Framed Static Linear Analysis");
		comb.setAnalysisModel("PlaneFrame");
		intFrame.setCombinable(comb);
		DrawBuildedUpFrameDialog dlg = new DrawBuildedUpFrameDialog(intFrame, false);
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
