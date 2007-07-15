/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2004
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
*
* Author's email : insane@dees.ufmg.br
* Author's Website : http://www.dees.ufmg.br/insane
*
* This program is free software; you can redistribute it and/or
* modify it under the terms of the GNU General Public License
* as published by the Free Software Foundation; either version 2
* of the License, or any later version.
*
* This program is distributed in the hope that it will be useful,
* but WITHOUT ANY WARRANTY; without even the implied warranty of
* MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
* GNU General Public License for more details.
*
* You should have received a copy of the GNU General Public License
* along with this program; if not, write to the Free Software
* Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA 02111-1307, USA.
*
*/
package br.ufmg.dees.insane.model.xfemModel.enrichmentFunction;

import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.xfemModel.geometryEntity.PiecewiseLinear;
import br.ufmg.dees.insane.model.xfemModel.xfemElement.XFEMElement;
import br.ufmg.dees.insane.model.xfemModel.xfemElementNode.XFEMElementNode;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * @author Kelson Wolff 
 *
 */
public class DiscontinuousFunction extends EnrichmentFunction {
	
	/**
	 * Comment for <code>serialVersionUID</code>
	 */
	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	public DiscontinuousFunction() {
		super();
		// TODO Auto-generated constructor stub
	}

	@Override
	public double evaluateYourSelfAt(XFEMElement e, Degeneration gp) {
		// TODO Auto-generated method stub
        double[] naturalCoords = gp.getRepresentation().getNaturalcoords().toDouble();
        IPoint3d gpPointNatural = new IPoint3d(naturalCoords[0],naturalCoords[1]);
        IPoint3d gpPointCartesian = e.naturalCoordsToCartesianCoords(gpPointNatural);
        int gpPosition = ((PiecewiseLinear)this.getActiveEnrItem().getMyGeometry()).getPositionComparedTo(gpPointCartesian);
        if(gpPosition == 1)
        	return 1.0;
        else if(gpPosition == -1)
        	return 0.0;
        else
        	return 0.0;
	}

	@Override
	public double evaluateYourSelfAt(XFEMElement e, XFEMElementNode n) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public IMatrix evaluateYourGradAt(Degeneration gp) {
		// TODO Auto-generated method stub
		IMatrix answer = new IMatrix(2,1);
		answer.setZero();
		return answer;
	}

}
