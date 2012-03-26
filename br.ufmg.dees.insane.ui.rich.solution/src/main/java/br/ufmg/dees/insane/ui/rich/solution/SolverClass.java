/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */
package br.ufmg.dees.insane.ui.rich.solution;

import java.awt.Toolkit;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.BemAssembler;
import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.assembler.MfreeAssembler;
import br.ufmg.dees.insane.assembler.NonLocalFemAssembler;
import br.ufmg.dees.insane.assembler.XFemAssembler;
import br.ufmg.dees.insane.commons.view.Interface;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.femModel.NonLocalFemModel;
import br.ufmg.dees.insane.model.gfemModel.model.GFemModel;
import br.ufmg.dees.insane.model.mfreeModel.MfreeModel;
import br.ufmg.dees.insane.model.xfemModel.XFemModel;
import br.ufmg.dees.insane.persistence.PersistenceAsInsane;
import br.ufmg.dees.insane.persistence.PersistenceAsXML;
import br.ufmg.dees.insane.solution.GlobalLocal;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.values.ValueCombination;

/**
 * This Class starts the solver in case of non-synchronized process.
 * @author Samuel Penna, Roque Pitangueira
 * @since 14/12/2006
 */
public class SolverClass implements Runnable {
	private final PersistenceAsXML p;
	//private PersistenceAsXML pl;
//	private final PersistenceAsInsane o;
	private boolean isXML = true;
	private boolean isBinObj = true;
	private final Interface parent;

	/**
	 * Constructor method.
	 * @param parent The parent interface
	 * @param p PersistenceAsXML
	 * @param o PersistenceAsInsane
	 */
	public SolverClass(Interface parent, PersistenceAsXML p, PersistenceAsInsane o) {
		this.parent = parent;
		this.p = p;
		//this.o = o;
	}

	/**
	 * Runs the solver.
	 */
	public void run() {
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichSolution", parent.getCurrentLocale());
		try {
			// Thread.sleep(500);
			Assembler a;
			//Assembler al;
			ArrayList<Assembler> al = new ArrayList<Assembler>();
			if (p.getModel() instanceof XFemModel) {
				a = new XFemAssembler();
			} else if (p.getModel() instanceof NonLocalFemModel) {
				a = new NonLocalFemAssembler();
			} else if (p.getModel() instanceof GFemModel) {
				a = new GFemAssembler();
			} else if (p.getModel() instanceof MfreeModel) {
				a = new MfreeAssembler();
			} else if (p.getModel() instanceof BemModel) {
				a = new BemAssembler();
			} else {
				a = new FemAssembler();
			}
	
			p.init();
			a.setModel(p.getModel());
			p.getModel().addObserver(p);
			// p.getModel().addObserver(o);
			p.getSolution().setAssembler(a);
			// o.setModel(p.getModel());
			// o.setSolution(p.getSolution());
						
			//Reading Local Models from file (local models files may be located at the same folder where Global Model is located)
			//Local Models are: Global model name + "local name read at global model file "
			if (p.getSolution() instanceof GlobalLocal) {
				
				// directory where is located the global Model
				String globalPath = ((GlobalLocal) p.getSolution()).getGlobalPath();
				
				String s = new String();
				for (int i = 0; i < globalPath.length() - 4; i++) { 
					s = s + globalPath.charAt(i);
				}
				
				for (int i = 0; i < ((GlobalLocal) p.getSolution()).getLocalPath().size(); i++) {
					String currentLocalPath = s + ((GlobalLocal) p.getSolution()).getLocalPath().get(i) + ".xml";			
					
					PersistenceAsXML pl = new PersistenceAsXML();
					pl.fillInsaneFromFile(currentLocalPath);
				
					Assembler currentLocalAssembler;
				
					if (pl.getModel() instanceof XFemModel) {
						currentLocalAssembler = new XFemAssembler();
					} else if (pl.getModel() instanceof NonLocalFemModel) {
						currentLocalAssembler = new NonLocalFemAssembler();
					} else if (pl.getModel() instanceof GFemModel) {
						currentLocalAssembler = new GFemAssembler();
					} else {
						currentLocalAssembler = new FemAssembler();
					}
				
					pl.init();
					currentLocalAssembler.setModel(pl.getModel());
					pl.getModel().addObserver(pl);
					
					//adding local name
					pl.getModel().setLabel(((GlobalLocal) p.getSolution()).getLocalPath().get(i));
				
					al.add(currentLocalAssembler);
					
					//adding load and restraint combination from local element
					Iterator<LoadCombination> itl = pl.getModel().getLoadCombinationsList().iterator();
					
					while (itl.hasNext()) {
						LoadCombination loadCombination = itl.next();		
						((GlobalLocal) p.getSolution()).addLoadCombinationList(loadCombination);
						Iterator<ValueCombination> ite;
						ValueCombination restraintCombination;
						
						//adding restraints (related with penalty method)
						if ((pl.getModel() instanceof GFemModel) && (((GFemModel) currentLocalAssembler.getModel()).getRestraintCombinationsList().isEmpty() == false)) { 
							ite = ((GFemModel) currentLocalAssembler.getModel()).getRestraintCombinationsList().iterator();
							restraintCombination = ite.next();
						} else {
							restraintCombination = null;
						}
						((GlobalLocal) p.getSolution()).addRestraintCombinationList(restraintCombination);
					}
					// finish adding load and restraint
				}
				((GlobalLocal) p.getSolution()).setLocalAssemblerList(al);
			}
			
			Iterator<LoadCombination> it = p.getModel().getLoadCombinationsList().iterator();
				
			while (it.hasNext()) {
//				a.assignInitialState();
				LoadCombination loadCombination = it.next();
				p.getSolution().setLoadCombination(loadCombination);
				
				// applying penalty method (only in GFemModel)
				if ((p.getModel() instanceof GFemModel) && (((GFemModel) a.getModel()).getRestraintCombinationsList().isEmpty() == false)) { 
					Iterator<ValueCombination> ite = ((GFemModel) a.getModel()).getRestraintCombinationsList().iterator();
					ValueCombination restraintCombination = ite.next();
					p.getSolution().setRestraintCombination(restraintCombination);
				}
				
				try {
					p.getSolution().execute();
				} catch (Exception e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}

		} catch (Exception e) {
			Toolkit.getDefaultToolkit().beep();
			JOptionPane.showMessageDialog(null, bundle.getString("gmException") + "\n" + e.getClass(), bundle.getString("gmError"), JOptionPane.ERROR_MESSAGE);
		}
	}

	/**
	 * The method return the isBinObj.
	 * @return Returns The isBinObj.
	 */
	public boolean isBinObj() {
		return isBinObj;
	}

	/**
	 * The method set the field isBinObj from the parameter isBinObj.
	 * @param isBinObj The isBinObj to set.
	 */
	public void setBinObj(boolean isBinObj) {
		this.isBinObj = isBinObj;
	}

	/**
	 * The method return the isXML.
	 * @return Returns The isXML.
	 */
	public boolean isXML() {
		return isXML;
	}

	/**
	 * The method set the field isXML from the parameter isXML.
	 * @param isXML The isXML to set.
	 */
	public void setXML(boolean isXML) {
		this.isXML = isXML;
	}
	
}
