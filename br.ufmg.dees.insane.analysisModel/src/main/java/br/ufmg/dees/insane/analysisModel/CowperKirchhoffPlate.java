/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2005
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
* 
* Author's email :    insane@dees.ufmg.br
* Author's website :  http://www.dees.ufmg.br/insane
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
package br.ufmg.dees.insane.analysisModel;

import java.io.Serializable;
import java.util.ArrayList;

import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/** A class representing analysis model referring to the
 *  triagular plate-bending element conforming of 
 *  three nodes developed by Cowper, Kosko, Lindberg and Olson, 
 *  called Cowper triangle.
 * @author Samir
 * @since 08/11/2006
 */
public class CowperKirchhoffPlate extends KirchhoffPlate implements Serializable {
	
	private static final long serialVersionUID = 1L;

	public CowperKirchhoffPlate(){
	}

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getType()
     */
    @Override
	public String getLabel() {
        return "CowperKirchhoffPlate";
    }

    /* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getGeometricOperator(br.ufmg.dees.insane.util.IVector)
	 */
    public IMatrix getGeometricOperator(IVector n1) {
    	IMatrix n = new IMatrix(3, 9);
    	n.setZero();
    	if(n1.getSize()==18){
			n.setElement(0,0,n1.getElement(0));
			n.setElement(1,1,n1.getElement(0));
			n.setElement(2,2,n1.getElement(0));
			n.setElement(0,3,n1.getElement(6));
			n.setElement(1,4,n1.getElement(6));
			n.setElement(2,5,n1.getElement(6));
			n.setElement(0,6,n1.getElement(12));
			n.setElement(1,7,n1.getElement(12));
			n.setElement(2,8,n1.getElement(12));
    	} else {
			n.setElement(0,0,n1.getElement(0));
			n.setElement(1,1,n1.getElement(0));
			n.setElement(2,2,n1.getElement(0));
			n.setElement(0,3,n1.getElement(1));
			n.setElement(1,4,n1.getElement(1));
			n.setElement(2,5,n1.getElement(1));
			n.setElement(0,6,n1.getElement(2));
			n.setElement(1,7,n1.getElement(2));
			n.setElement(2,8,n1.getElement(2));
    	}
		return n;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getTransformationMatrix(br.ufmg.dees.insane.util.IMatrix, br.ufmg.dees.insane.util.IMatrix)
     */
	@Override
	public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
    	IMatrix transf = new IMatrix(18,18);
    	transf.setIdentity();
        return transf;
	}

    /* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getDOFLabels(int)
	 */
    public ArrayList<StringPointValues> getDOFLabels(int n){
		ArrayList<StringPointValues> al = new ArrayList<StringPointValues>();
		StringPointValues spv = new StringPointValues();
	    spv.addPointValue("Dz");
	    spv.addPointValue("Rx");
	    spv.addPointValue("Ry");
	    spv.addPointValue("Wxx");
	    spv.addPointValue("Wxy");
	    spv.addPointValue("Wyy");
		for(int i=0; i<n; i++) {
			al.add(i,spv);
		}
		return al;
	}

	public IMatrix getPMatrix() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix expandTensor(IMatrix a) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix reducedTensor(IMatrix a) {
		// TODO Auto-generated method stub
		return null;
	}
}
