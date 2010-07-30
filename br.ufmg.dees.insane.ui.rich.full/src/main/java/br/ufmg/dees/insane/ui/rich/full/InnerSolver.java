package br.ufmg.dees.insane.ui.rich.full;

import java.util.Iterator;

import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.persistence.PersistenceAsXML;
import br.ufmg.dees.insane.util.loads.LoadCombination;

class InnerSolver extends Thread{
	PersistenceAsXML pXML;
	FemAssembler a;
	InternalInterface intFrame;

	public InnerSolver(PersistenceAsXML pXML, FemAssembler a, InternalInterface intFrame) {
		this.pXML = pXML;
		this.a = a;
		this.intFrame = intFrame;
	}

	public void run() {

		try {
			Iterator<LoadCombination> it = pXML.getModel().getLoadCombinationsList().iterator();
			while (it.hasNext()) {
				a.assignInitialState();
				LoadCombination loadCombination = it.next();
				pXML.getSolution().setLoadCombination(loadCombination);
				pXML.setData(intFrame.getCombinable().getDegenerationsDataStructureMap());
				
				try {
					pXML.getSolution().execute();
				} catch (Exception e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}

		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
}
}