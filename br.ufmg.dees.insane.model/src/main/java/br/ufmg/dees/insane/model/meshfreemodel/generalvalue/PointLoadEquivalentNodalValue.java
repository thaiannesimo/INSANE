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

package br.ufmg.dees.insane.model.meshfreemodel.generalvalue;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class providing equivalent nodal values at the nodes of a support domain, 
 * associated to prescribed point load. 
 * @author Lapo Gori
 * @since june 2017
 *
 */
public class PointLoadEquivalentNodalValue extends MeshfreeEquivalentNodalValue {

  @Override
  public IVector getEquivalentNodalValues() {
    //Initialization of the vector 
    IVector feq = new IVector(this.getSd().getNumberOfDegreesOfFreedom());

    //The vector of domain values
    IVector domValues = this.getDomainValue().getValuesVector();

    //The support domain shape functions matrix
    IVector aux1 = (IVector) this.getSd().getDegeneration().getMeshFreeValues()
        .get(Degeneration.MESHFREE_SHAPE_FUNCTIONS); 
    IMatrix aux2 = (IMatrix) this.getSd().getDegeneration().getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS_FIRST_DERIVATIVE);
    IMatrix n = this.getSd().getAnalysisModel().getStateVariablesOperator(aux2, aux1, null);
    IMatrix nT = n.transpose3();

    feq = nT.mul(domValues);


    return feq;
  }

}
