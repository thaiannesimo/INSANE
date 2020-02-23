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

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.assembler.GFemAssemblerSparse;
import br.ufmg.dees.insane.assembler.NonLocalFemAssembler;
import br.ufmg.dees.insane.assembler.XFemAssembler;
import br.ufmg.dees.insane.commons.view.Interface;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.ExponentialDamage;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.LemaitreChabocheMaterial;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawExponential;
import br.ufmg.dees.insane.model.femmodel.NonLocalFemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.xfemmodel.XFemModel;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.solution.GlobalLocal;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.solveradapter.FemSolverAdapter;
import br.ufmg.dees.insane.solution.step.StandardNewtonRaphson;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver.SolverType;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.values.ValueCombination;

import java.awt.Toolkit;
import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import com.itextpdf.text.List;

/**
 * This Class starts the solver in case of non-synchronized process.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since 14/12/2006
 */
public class SolverClass implements Runnable {

  private final PersistenceAsXml p;
  private final Interface parent;
  private boolean isSynchSolver;
  private SynchronizedSolverManager syncSolverManager;

  /**
   * Constructor method.
   * 
   * @param parent The parent interface
   * @param p PersistenceAsXML
   */
  public SolverClass(Interface parent, PersistenceAsXml p) {
    this.parent = parent;
    this.p = p;
    syncSolverManager = new SynchronizedSolverManager();
  }

  /**
   * Runs the solver.
   */
  public void run() {
    ResourceBundle bundle = ResourceBundle.getBundle("UiRichSolution", parent.getCurrentLocale());
    try {
      Assembler a = Assembler.AssemblerFactory.createInstance(p.getModel(), p.getSolution().getSolverType(), p.getSolution().getClass().getSimpleName());
   
      ArrayList<Assembler> al = new ArrayList<Assembler>();

      p.setId("Main");
      p.init();
      a.setModel(p.getModel());
      p.getModel().addObserver(p);
      if (isSynchSolver) {
        p.addObserver(syncSolverManager);
      }
      p.getSolution().setAssembler(a);

      // Reading Local Models from file (local models files may be located at
      // the same folder where Global Model is located)
      // Local Models are: Global model name + "local name read at global model
      // file "
      if (p.getSolution() instanceof GlobalLocal) {

        // directory where is located the global Model
        String globalPath = ((GlobalLocal) p.getSolution()).getGlobalPath();
        String s = globalPath.replace(".xml", "");

        for (int i = 0; i < ((GlobalLocal) p.getSolution()).getLocalPath().size(); i++) {
          String currentLocalPath = s + ((GlobalLocal) p.getSolution()).getLocalPath().get(i) + ".xml";

          File file = new File(currentLocalPath);

          PersistenceAsXml pl = new PersistenceAsXml();
          pl.setId("local");
          pl.setPath(p.getPath());
          pl.setSubPath(p.getSubPath());
          String aux2 = file.getName().replace(".xml", "");
          pl.setFileName(aux2);
          pl.fillInsaneFromFile(currentLocalPath);

          Assembler currentLocalAssembler;

          if (pl.getModel() instanceof XFemModel) {
            currentLocalAssembler = new XFemAssembler();
          } else if (pl.getModel() instanceof NonLocalFemModel) {
            currentLocalAssembler = new NonLocalFemAssembler();
          } else if (pl.getModel() instanceof GFemModel) {
            if (p.getSolution().getLocalSolverType().equals(SolverType.SuiteSparse) || p.getSolution().getLocalSolverType().equals(SolverType.BabuskaSuiteSparse)) {
              currentLocalAssembler = new GFemAssemblerSparse();
            } else {
              currentLocalAssembler = new GFemAssembler();
            }
          } else {
            currentLocalAssembler = new FemAssembler();
          }

          pl.init();
          currentLocalAssembler.setModel(pl.getModel());
          pl.getModel().addObserver(pl);

          // adding local name
          pl.getModel().setLabel(((GlobalLocal) p.getSolution()).getLocalPath().get(i));

          al.add(currentLocalAssembler);

          // adding load and restraint combination from local element
          Iterator<LoadCombination> itl = pl.getModel().getLoadCombinationsList().iterator();

          while (itl.hasNext()) {
            LoadCombination loadCombination = itl.next();
            ((GlobalLocal) p.getSolution()).addLoadCombinationList(loadCombination);
            Iterator<ValueCombination> ite;
            ValueCombination restraintCombination;

            // adding restraints (related with penalty method)
            if ((pl.getModel() instanceof GFemModel)
                && (!((GFemModel) currentLocalAssembler.getModel()).getRestraintCombinationsList().isEmpty())) {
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
        LoadCombination loadCombination = it.next();
        p.getSolution().setLoadCombination(loadCombination);

        // applying penalty method (only in GFemModel)
        if ((p.getModel() instanceof GFemModel)
            && (!((GFemModel) a.getModel()).getRestraintCombinationsList().isEmpty())) {
          Iterator<ValueCombination> ite = ((GFemModel) a.getModel()).getRestraintCombinationsList().iterator();
          ValueCombination restraintCombination = ite.next();
          p.getSolution().setRestraintCombination(restraintCombination);
        }

        try {
        	
        	/////////////////////////////////////////////////////////
        	//Modification to allow the automatic analysis of more than one 
        	//values of the damage law exponential
        	////////////////////////////////////////////////////////
        	
        	//A list of double values for the damage law exponential
        	double[] damageExp = {10, 100};

        	String initialSubPath = p.getSubPath();
        	
        	for (int i = 0; i < damageExp.length; i++) {
        		ListIterator<Material> materials = p.getModel().getMaterialsList().listIterator();
        		while (materials.hasNext()) {
        			LemaitreChabocheMaterial material = (LemaitreChabocheMaterial) materials.next();
        			((DamageLawExponential) material.getDamageLaw()).setBetha(damageExp[i]);
        		}
        		
        		p.setSubPath(initialSubPath + "-beta-" + damageExp[i]);
        		p.getSolution().execute();
        		
        		//Reset the step counter and the load factor
        		p.resetSolution();
        		
        		//Reset the model degenerations
        		ListIterator<Element> elements = p.getModel().getElementsList().listIterator();
        		while (elements.hasNext()) {
        			Element element = elements.next();
        			ListIterator<Degeneration> degenerations = element.getDegenerations().listIterator();
        			while (degenerations.hasNext()) {
        				degenerations.next().init();
        			}
        		}
        		
        		//Reset the nodes
        		ListIterator<Node> nodes = p.getModel().getNodesList().listIterator();
        		PointValues dofLabels = p.getModel().getGlobalAnalysisModel().getDofLabels();
        		while (nodes.hasNext()) {
        			Node node = nodes.next();
        			DoublePointValues stateVar = new DoublePointValues();
        			for (int j = 0; j < dofLabels.getSize(); j++) {
        			      stateVar.addPointValue(0.0);
        			    }
        			node.setNodeValues(Node.STATE_VARIABLE, stateVar);        			
        		}
        		
//        		//Create a new step
//        		StandardNewtonRaphson currentStep = (StandardNewtonRaphson) ((StaticEquilibriumPath) p.getSolution()).getStep();
//        		int numMaxIterations = currentStep.getNumMaxIterations();
//        		double tolerance = currentStep.getTolerance();
//        		
//        		
//        		StandardNewtonRaphson step = new StandardNewtonRaphson();
//        		step.setSolverAdapter(new FemSolverAdapter());
//        		step.setNumMaxIterations(300);
//        		step.setTolerance(1.0E-5);
//        		step.setConvType((byte) 1);
//        		step.setEquilibriumType((byte) 2);
//        		step.setLoadFactorMultiplier(150);
//        		step.setAssembler(a);
        		
        	}
            ////////////////////////////////////////////////////////
        	
        } catch (Exception e) {
          e.printStackTrace();
        }
      }

    } catch (Exception e) {
      Toolkit.getDefaultToolkit().beep();
      JOptionPane.showMessageDialog(null, bundle.getString("gmException") + "\n" + e.getClass(),
          bundle.getString("gmError"), JOptionPane.ERROR_MESSAGE);
    }
  }

  /**
   * .
   * @return true or false
   */
  public boolean isSynchSolver() {
    return isSynchSolver;
  }

  /**
   * .
   * @param isSynchSolver true or false
   */
  public void setSynchSolver(boolean isSynchSolver) {
    this.isSynchSolver = isSynchSolver;
  }

}
