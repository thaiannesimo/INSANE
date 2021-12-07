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
package br.ufmg.dees.insane.assembler;

import java.util.Iterator;
import java.util.ListIterator;

import br.ufmg.dees.insane.materialmedia.constitutivemodel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal.NonLocalApproach;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class NonLocalFemAssemblerSparseDiscreteCrack extends NonLocalFemAssemblerSparce {

  /**
   * 
   */
  private static final long serialVersionUID = 1L;

  public void update() throws Exception {
    super.update();
    this.numberEquations();
    this.setSparseDs();
  }
  
  public void updateLocalVariables() throws Exception {
    // atualiza as deformacoes, contudo, estas nao sao necessariamente as variaveis nao locais.
    super.updateLocalVariables();
    
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      Iterator<ElementNode> it = element.getIncidence().iterator();
      while (it.hasNext()) {
        ElementNode elmNode = it.next();
        Degeneration dgn = (PrescribedDegeneration)elmNode.getElementNodeValues().get(Node.NODAL_DEGENERATION);
        IVector intVar = element.getPointInternalVariables(dgn);
        // dgn.getRepresentation().setConstitutiveVariables(Degeneration.STRAINS_FOR_NON_LOCAL_VARIABLE,intVar);
        UnifiedConstitutiveModel cm = (UnifiedConstitutiveModel) dgn.getRepresentation().getCm();
        UnifiedConstitutiveModelFilter filter = (UnifiedConstitutiveModelFilter) cm.getFilter();
        ((NonLocalApproach) filter).updateLocalVariables(intVar, this.getModel().getGlobalAnalysisModel(), dgn.getMaterial(), dgn.getRepresentation().getConstitutiveVariables(),
            dgn.getRepresentation().getPreviousVariables());
      }
    }
    
    
    
  }
  
  
}
