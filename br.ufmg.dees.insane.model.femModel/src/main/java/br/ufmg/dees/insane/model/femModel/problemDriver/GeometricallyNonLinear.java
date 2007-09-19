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
package br.ufmg.dees.insane.model.femModel.problemDriver;

import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.util.IMatrix;

/** 
 * A class defining a parametric geometrically non-linear solid mech problem driver
 *
 * @author Flavio, Fonseca, Roque Pitangueira
 * @since September 2005
 */
public class GeometricallyNonLinear extends Parametric {

	private static final long serialVersionUID = 1L;

	@Override
	public IMatrix getIncrementalA(Element e) {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
	public IMatrix getIncrementalB(Element e) {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
	public IMatrix getIncrementalC(Element e) {
        // TODO Auto-generated method stub
        return null;
    }
    
    @Override
	public IMatrix getTotalA(Element e) {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
	public IMatrix getTotalB(Element e) {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
	public IMatrix getTotalC(Element e) {
        // TODO Auto-generated method stub
        return null;
    }

}