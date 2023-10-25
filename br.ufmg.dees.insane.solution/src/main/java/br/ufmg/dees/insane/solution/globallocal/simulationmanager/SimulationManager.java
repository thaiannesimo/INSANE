package br.ufmg.dees.insane.solution.globallocal.simulationmanager;

import br.ufmg.dees.insane.util.notifications.OutputEvent;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Observable;
import java.util.Observer;

// "Classe temporária criada para organizar a arquiterura do código.
// Quando mudarmos para o outro branch, utilizaremos aquela que estamos
// criando." - HM
public class SimulationManager extends Observable implements Observer, PropertyChangeListener {

	protected OutputEvent event = new OutputEvent();

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		// TODO Auto-generated method stub
	}

	// Observer Pattern -> adds observable to event
	@Override
	public void update(Observable arg0, Object arg1) {
		event.setValue(arg1, arg0);
	}

	// Observable Pattern -> sends event to Persistence
	/**
	 * Sends a message to the observers and then erase it.
	 */
	protected void sendMessage() {
		this.setChanged();
		this.hasChanged();

		// Karla doutorado
		 this.notifyObservers(event);

		//System.out.println("Não está gerando arquivo de saida");

		// Karla doutorado
		event.clear();
	}

}
