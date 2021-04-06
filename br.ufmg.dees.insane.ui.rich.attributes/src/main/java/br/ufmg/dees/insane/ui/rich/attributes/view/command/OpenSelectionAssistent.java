package br.ufmg.dees.insane.ui.rich.attributes.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.parser.transcriptor.TranscriptionGmshToMesh;
import br.ufmg.dees.insane.ui.rich.attributes.InternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.attributes.view.dialog.SelectionAssistent;

public class OpenSelectionAssistent implements Command {
  
  private InternalInterfaceAttributes intFrame;
  private TranscriptionGmshToMesh transcriptor;

  /**
   * @param intFrame
   * @param transcriptor
   */
  public OpenSelectionAssistent(InternalInterfaceAttributes intFrame, TranscriptionGmshToMesh transcriptor) {
    this.intFrame = intFrame;
    this.transcriptor = transcriptor;
  }

  @Override
  public void execute() {
    SelectionAssistent anDialog = new SelectionAssistent(intFrame, transcriptor);
    anDialog.setVisible(true);
    
  }

  @Override
  public void undo() {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void redo() {
    // TODO Auto-generated method stub
    
  }

}
