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
package br.ufmg.dees.insane.model.femModel.node;

import java.util.ArrayList;

import junit.framework.TestCase;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;

/** A class representing NodeTest
 * @author Marcos Fonseca
 * @since 17/08/2005
 */
public class NodeTest extends TestCase {
    
    Node n;
    BooleanPointValues bpv;
    ArrayList<Boolean> b;
    
    /*
     * @see TestCase#setUp()
     */
    @Override
	protected void setUp() throws Exception {
        bpv = new BooleanPointValues();
        n = new Node();
        b = new ArrayList<Boolean>(6);
        b.add(0,true);
        b.add(1,true);
        b.add(2,false);
        b.add(3,true);
        b.add(4,false);
        b.add(5,false);
    }

    public void testSetNodeValues() {
        //TODO Implement setNodeValues().
    }
    
    public void testPutNodeValues() {
    	for(int i=0; i<b.size(); i++)
    		bpv.addPointValue(b.get(i));
        n.getNodeValues().put(Node.RESTRAINTS, bpv);
        assertEquals(bpv.getBooleanPointValue(0), n.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(0));
    }

}
