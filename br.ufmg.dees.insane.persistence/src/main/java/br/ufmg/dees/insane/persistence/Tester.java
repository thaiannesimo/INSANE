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
package br.ufmg.dees.insane.persistence;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.IVector;

/** A class representing Solver
 * @author CENOURA!!!
 * @since 14/08/2005
 */
public class Tester {

	private PersistenceAsXML p;
    
    public Tester(String arg) {
    	p = new PersistenceAsXML();
        p.fillInsaneFromFile(arg+".xml");
        Assembler a = new FemAssembler();
        a.setModel(p.getModel());
        p.getModel().addObserver(p);
        p.getSolution().setLabel(arg);
        p.getSolution().setAssembler(a);
        try {
			p.getSolution().execute();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
    }
    
    public IVector getDisplacementVector(Integer i){
    	IVector resp = new IVector(6);
    	for (int j = 0; j < 6; j++) {
    		resp.setElement(j, p.getModel().getNode(i.toString()).getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j));
		}
    	return resp;
    }
    
    public IVector getReactionsVector(Integer i){
    	IVector resp = new IVector(6);
    	for (int j = 0; j < 6; j++) {
    		resp.setElement(j, p.getModel().getNode(i.toString()).getNodeValues("UNKNOWN_DUAL_VARIABLE").getDoublePointValue(j));
		}
    	return resp;
    }
    
    public IVector getForceVector(Integer i){
    	IVector resp = new IVector(6);
    	for (int j = 0; j < 6; j++) {
    		resp.setElement(j, p.getModel().getNode(i.toString()).getNodeValues("DUAL_VARIABLE").getDoublePointValue(j));
		}
    	return resp;
    }
}