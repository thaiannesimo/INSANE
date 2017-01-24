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
import br.ufmg.dees.insane.assembler.bemdiagonalevaluation.BemImplicitAdapterMukherjee;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal.NonLocalApproach;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.HashMap;
import java.util.ListIterator;

/**
 * Implicit BEM assembler for non-local constitutive models.
 * @author Rodrigo Peixoto
 * @since January 2017, (24/01/2017)
 * @see BemImplicit
 */
public class NonLocalBemImplicit extends BemImplicit {

  @Override
  public IVector getFp() throws Exception {
    this.updateLocalVariables();
    IVector efv = super.getFp();
    return efv;
  }
  
  /**
   * Updates local variables.
   * 
   * @throws Exception 
   *
   */
  public void updateLocalVariables() throws Exception {

    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      
      BemNode bn = (BemNode) nodes.next();
      UnifiedConstitutiveModel cm = (UnifiedConstitutiveModel) bn.getDgn()
          .getRepresentation().getCm();
      UnifiedConstitutiveModelFilter filter = (UnifiedConstitutiveModelFilter) cm.getFilter();
      IVector strtain = (IVector) bn.getDgn().getRepresentation()
          .getConstitutiveVariables(Degeneration.IVAR);
      ((NonLocalApproach) filter).updateLocalVariables(strtain, 
          this.getModel().getGlobalAnalysisModel(), bn.getDgn().getMaterial(), 
          bn.getDgn().getRepresentation().getConstitutiveVariables(), 
          bn.getDgn().getRepresentation().getPreviousVariables());

    }
    
  }

  /**
   * Compute the non local variables.
   * 
   * @param strain IVector.
   * @param am AnalysisModel
   * @param mat Material
   * @param cv Constitutive variables.
   * @param previous Constitutive variables.
   * @return return a vector.
   */
  public IVector computeNonLocalVariables(IVector strain, AnalysisModel am, Material mat, 
      HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Compute the non local variables.
   * 
   * @throws Exception e
   */
  public void updateNonLocalVariables() throws Exception {
    throw new UnsupportedOperationException("Operation not supported");
  }

}
