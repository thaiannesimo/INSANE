package br.ufmg.dees.insane.ui.rich.attributes.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.parser.transcriptor.TranscriptionGmshToMesh;
import br.ufmg.dees.insane.ui.rich.attributes.InternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.attributes.view.dialog.AttributesAssistentDialog;


public class OpenAttributesAssistentCommand implements Command {
  
  private InternalInterfaceAttributes intFrame;
  private TranscriptionGmshToMesh transcriptor;

  
  /**
   * @param parent
   * @param transcriptor 
   */
  public OpenAttributesAssistentCommand(InternalInterfaceAttributes parent, TranscriptionGmshToMesh transcriptor) {
    this.intFrame = parent;
    this.transcriptor = transcriptor;
  }

  @Override
  public void execute() {
    AttributesAssistentDialog anDialog = new AttributesAssistentDialog(intFrame, transcriptor);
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
