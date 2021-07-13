package br.ufmg.dees.insane.ui.rich.solution.observers;

import java.util.Observable;
import java.util.Observer;

import br.ufmg.dees.insane.solution.StaticEquilibriumPath;

public class ElementErosionObserver implements Observer {

  
  
  public ElementErosionObserver() {
    
  }
  
  @Override
  public void update(Observable o, Object arg) {
    
    StaticEquilibriumPath sol = (StaticEquilibriumPath)o;
    int step = sol.getCurrentStep();
    
    if(step==10) {
      //sol.getAssembler().getModel().setFlag(true);
    }
    
    System.out.println("Solução atualizada: passo "+step);
    
    
    
  }

}
