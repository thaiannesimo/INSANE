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

package br.ufmg.dees.insane.assembler.bemdiagonalevaluation;

import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.integration.BemRegularIntegrator;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * A auxiliary class to assemble the diagonal terms of the first BIE using the indirect formulation.
 * @author Filipe Emanuel.
 * @since July 2012.
 */
public class DiagonalTermsIndirectCpvElasticity extends DiagonalTermsIndirectCpv {

  @Override
  public String contributionForBoundaryDiagonalTermsDueToProblem(BemNode ccp, BemElement bemElement, HashMap<String, IMatrix> coefficients, ArrayList<BemElement> nbnElements) {

    boolean singular = bemElement.containNodeAsIncidence(ccp);
//--------------------------------    
//    if (bemElement.coincidesWithAnElementIncidence(ccp)) {
//      singular = true;
//    }
    
    if (singular) {

      BemProblemDriver pd = (BemProblemDriver) bemElement.getProblemDriver();

      HashMap<String, int[]> integrations = new HashMap<String, int[]>();
      integrations.put(BemElement.FIRST_BIE + BemElement.SECOND_KERNEL, new int[] { pd.getFirstBieSecondFundSol(), BemRegularIntegrator.SHAPE_KERNEL });

      BemRegularIntegrator.integrate(coefficients, integrations, bemElement, ccp, 12, pd.getFundamentalSolution());

      cancelStronglySingularContribution(bemElement, ccp, coefficients, BemElement.FIRST_BIE + BemElement.SECOND_KERNEL);

    }

    return BemElement.FIRST_BIE + BemElement.SECOND_KERNEL;

  }

}
