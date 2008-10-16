package br.ufmg.dees.insane.ui.rich.crossSection.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceCrossSection;
import br.ufmg.dees.insane.ui.rich.crossSection.view.dialog.DiscretizeCrossSectionDialog;

public class DiscretizeCrossSectionCommand implements Command {

	InternalInterfaceCrossSection parent;

	/**
	 * 
	 */
	public DiscretizeCrossSectionCommand(InternalInterfaceCrossSection parent) {
		this.parent = parent;

	}

	/**
	 * 	
	 */
	public void execute() {
		DiscretizeCrossSectionDialog dlg = new DiscretizeCrossSectionDialog(parent, false);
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
