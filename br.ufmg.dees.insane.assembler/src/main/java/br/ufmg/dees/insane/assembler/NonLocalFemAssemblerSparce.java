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

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal.NonLocalApproach;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.femmodel.ContinuousDiscontinuousApproach;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

import java.util.HashMap;
import java.util.Iterator;
import java.util.ListIterator;

/**
 * NonLocalFemAssemblerSparce.
 * @author Samuel Silva Penna
 * @since October 2010, (13/10/2010)
 * @see FemAssembler
 */
public class NonLocalFemAssemblerSparce extends FemAssemblerSparse {

  private static final long serialVersionUID = 1L;

  @Override
  public IVector getFp() throws Exception {
    this.updateLocalVariables();
    IVector efv = super.getFp();
    return efv;
  }

  /**
   * Updates local variables.
   * @throws Exception e
   */
  public void updateLocalVariables() throws Exception {
    // atualiza as deformacoes, contudo, estas nao sao necessariamente as variaveis nao locais.
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      Iterator<Degeneration> it = element.getDegenerations().iterator();
      while (it.hasNext()) {
        Degeneration dgn = it.next();
        IVector intVar = element.getPointInternalVariables(dgn);
        // dgn.getRepresentation().setConstitutiveVariables(Degeneration.STRAINS_FOR_NON_LOCAL_VARIABLE,intVar);
        UnifiedConstitutiveModel cm = (UnifiedConstitutiveModel) dgn.getRepresentation().getCm();
        UnifiedConstitutiveModelFilter filter = (UnifiedConstitutiveModelFilter) cm.getFilter();
        ((NonLocalApproach) filter).updateLocalVariables(intVar, this.getModel().getGlobalAnalysisModel(), dgn.getMaterial(), dgn.getRepresentation().getConstitutiveVariables(),
            dgn.getRepresentation().getPreviousVariables());
      }
    }
    if(this.getModel() instanceof ContinuousDiscontinuousApproach) {
      if (((ContinuousDiscontinuousApproach) this.getModel()).getCrackCriterion() == 2) {
        this.updateLocalVariablesNodalDegenerations();
      }
    }

  }
  
  public void updateLocalVariablesNodalDegenerations() throws Exception {
 // atualiza as deformacoes, contudo, estas nao sao necessariamente as variaveis nao locais.
 //super.updateLocalVariables();
//percorrendo agora as degenerações nodais.
 ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
 while (elements.hasNext()) {
 Element element = elements.next();
 Iterator<ElementNode> incidence = element.getIncidence().iterator();
 //int i = 0;
  while (incidence.hasNext()) {
 ElementNode elmNode = incidence.next();
 Node node = elmNode.getNode();
 Degeneration dgn = (PrescribedDegeneration)elmNode.getElementNodeValues().get(Node.NODAL_DEGENERATION);
 IVector intVar = element.getPointInternalVariables(dgn);
 // dgn.getRepresentation().setConstitutiveVariables(Degeneration.STRAINS_FOR_NON_LOCAL_VARIABLE,intVar);
 UnifiedConstitutiveModel cm = (UnifiedConstitutiveModel) dgn.getRepresentation().getCm();
 UnifiedConstitutiveModelFilter filter = (UnifiedConstitutiveModelFilter) cm.getFilter();
 ((NonLocalApproach) filter).updateLocalVariables(intVar, this.getModel().getGlobalAnalysisModel(), dgn.getMaterial(), dgn.getRepresentation().getConstitutiveVariables(),
 dgn.getRepresentation().getPreviousVariables());
 filter.updateConstitutivesVariables(intVar, this.getModel().getGlobalAnalysisModel(), dgn.getMaterial(), dgn.getRepresentation().getConstitutiveVariables(),
 dgn.getRepresentation().getPreviousVariables());
 double damageCrack = (Double) dgn.getRepresentation().getConstitutiveVariables().get(UnifiedConstitutiveModelFilter.DAMAGE_CRACK);
 node.getNodeValues(Node.NODAL_DAMAGE_CRACK).addPointValue(damageCrack);
 //node.getNodeValues(Node.NODAL_DAMAGE_CRACK).setPointValueAsDouble(i, damageCrack);
 double damageAverage = this.damageAverage((DoublePointValues) elmNode.getNode().getNodeValues(Node.NODAL_DAMAGE_CRACK));
 node.setNodeValues(Node.DAMAGE_AVERAGE, damageAverage);
 //fazer a média aqui mesmo e atribuir ao nó o Dano
 //elmNode.getNode().nodalDamages.add(damageCrack);
 //elmNode.getNode().nodalDamages.add((Double) dgn.getRepresentation().getConstitutiveVariables().get(UnifiedConstitutiveModelFilter.DAMAGE_CRACK));
 //this.damageAverage(elmNode.getNode().nodalDamages);
 //i = i + 1;
 }
 
 }
 }
  
  public double damageAverage(DoublePointValues damageList) {//transferir para o manager
    int size = damageList.getSize();
    double damageAverage = 0.0;
    for(int i=0; i<size; i++) {
      damageAverage = damageAverage + damageList.getDoublePointValue(i);
    }
    damageAverage = damageAverage / size;   
    return damageAverage;
  }

  /**
   * Compute the non local variables.
   * @param e IVector.
   * @param am AnalysisModel
   * @param mat Material
   * @param cv Constitutive variables.
   * @param previous Constitutive variables.
   * @return return a vector.
   */
  public IVector computeNonLocalVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Compute the non local variables.
   * @throws Exception e
   */
  public void updateNonLocalVariables() throws Exception {
    throw new UnsupportedOperationException("Operation not supported");
  }

}
