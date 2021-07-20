package br.ufmg.dees.insane.ui.rich.solution.observers;

import br.ufmg.dees.insane.solution.StaticEquilibriumPath;

import java.util.Observable;
import java.util.Observer;

public class ElementErosionObserver implements Observer {

  
  
  public ElementErosionObserver() {
    
  }
  
  @Override
  public void update(Observable o, Object arg) {
    
    StaticEquilibriumPath sol = (StaticEquilibriumPath)o;
    int step = sol.getCurrentStep();
    
    int stepFlag = sol.getAssembler().getModel().getFlagStep();
    if(step == stepFlag) {
      sol.getAssembler().getModel().setFlag(true);
    }
    
    System.out.println("Solução atualizada: passo " + step);
    
    
    
  }

}
