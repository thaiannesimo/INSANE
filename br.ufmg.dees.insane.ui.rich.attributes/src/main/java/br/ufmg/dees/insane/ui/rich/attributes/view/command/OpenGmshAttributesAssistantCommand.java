package br.ufmg.dees.insane.ui.rich.attributes.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.parser.transcriptor.TranscriptionGmshToMesh;
import br.ufmg.dees.insane.ui.rich.attributes.InternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.attributes.view.dialog.GmshAttributesAssistantDialog;

/**
 * A command for opening the Attributes Assistent for 
 * @author rgoll
 *
 */
public class OpenGmshAttributesAssistantCommand implements Command {
  
  private InternalInterfaceAttributes intFrame;
  private TranscriptionGmshToMesh transcriptor;

  
  /**
   * @param parent
   * @param transcriptor 
   */
  public OpenGmshAttributesAssistantCommand(InternalInterfaceAttributes parent, TranscriptionGmshToMesh transcriptor) {
    this.intFrame = parent;
    this.transcriptor = transcriptor;
  }

  @Override
  public void execute() {
    GmshAttributesAssistantDialog anDialog = new GmshAttributesAssistantDialog(intFrame, transcriptor);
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
