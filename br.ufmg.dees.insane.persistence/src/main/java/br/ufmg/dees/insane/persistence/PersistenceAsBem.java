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

package br.ufmg.dees.insane.persistence;

import br.ufmg.dees.insane.solution.StaticEquilibriumPath;

import java.io.Serializable;
import java.util.Observable;
import java.util.Observer;

/**
* A class representing persistence using txt files.
* 
* @author Alisson, Ramon, Rodrigo.
* @since June 2022.
*/
public class PersistenceAsBem extends Observable implements Persistence, Observer, Serializable {

 private static final long serialVersionUID = 1L;
 private PersistenceAsXml persistence;
 
  /**
   * Constructor.
   */
  public PersistenceAsBem(PersistenceAsXml p) {
    this.persistence = p;
    this.persistence.setId("local");
    this.persistence.setPath(p.getPath());
    this.persistence.setSubPath(p.getSubPath());
  }
  
  @Override
  public void fillInsaneFromFile(String file) throws Exception {
    // TODO Auto-generated method stub
    
  }
  @Override
  public void fillFileFromModelOutputData() throws Exception {
    // TODO Auto-generated method stub
    
  }
  @Override
  public void update(Observable o, Object arg) {
    System.out.println("*** PersistenceAsBem::update ***\n" + "Current error: " + ((StaticEquilibriumPath) persistence.getSolution()).getStep().getCurrentError() + "\n");
    
    // Veja BemAnalysis.update()
    // Veja predefinedmodels.output
    //
    // Implementar metodos de bemmodel.output de acordo com predefinedmodels.output
    // Muitas informacoes que BemAnalysis usa nao estao disponiveis no XML
    //
    
//    String label = modelId2;
//    String path = subPath;
//    String fsep = System.getProperty("file.separator");
//    fsep = fsep.concat(fsep);
//    
//    if (solution instanceof StaticEquilibriumPath) {
//      if (((StaticEquilibriumPath) solution).getCurrentStep() != ((StaticEquilibriumPath) solution).getNumMaxSteps()) {
//        label = ((StaticEquilibriumPath) solution).getNumMaxSteps() + "_" + ((StaticEquilibriumPath) solution).getCurrentStep();
//        path = subPath + fsep + modelId2 + fsep + "compactOutputPerStep";
//      }
//    }
//
//    // print("-------------------------------------Printing compact output.\n");
//    model.setLabel(label);
//    float seconds = (System.currentTimeMillis() - currentStartingTime) / 1000F;
//    CompactOutput.writeTestSolution(model, solution, path, seconds);
//
//    // Nodes results prints:
//    if (solution instanceof StaticEquilibriumPath) {
//      CompactOutput.writeNodalResults(model, solution, subPath + fsep + modelId2 + fsep + "nodalResults", ((StaticEquilibriumPath) solution).getCurrentStep(),
//          ((StaticEquilibriumPath) solution).getStep().getLoadFactorTotal());
//    }
//
//    // Summary results for linear elastic analysis:
//    if (solution instanceof BemSteadyState) {
//      CompactOutput.writeMaxMinMeanResults(model, solution, subPath + fsep + modelId2);
//    }
    
  }

}
