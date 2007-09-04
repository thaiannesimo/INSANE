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
package br.ufmg.dees.insane.util.numericalIntegration;

import junit.framework.TestCase;


/** A class representing a GaussPointTest
 * @author jamile
 * 29/08/2005
 */
public class GaussPointTest extends TestCase {
    
    GaussPoint gp;

    /*
     * @see TestCase#setUp()
     */
    protected void setUp() throws Exception {
        gp = new GaussPoint();
    }

    /*
     * Class under test for GetCoord()
     */
    public void testGetCoord() {
        assertEquals("ERROR!!", 0.0, gp.getCoord(0,0), 0.0000000001);
        assertEquals("ERROR!!", 0.9324695142, gp.getCoord(5,3), 0.0000000001);
        assertEquals("ERROR!!", 0.1834346425, gp.getCoord(7,7), 0.0000000001);
        
    }
    
    /*
     * Class under test for GetCoord()
     */

    public void testGetWeight() {
        assertEquals("ERROR!!", 2.0, gp.getWeight(0,0), 0.0000000001);
        assertEquals("ERROR!!", 0.1713244924, gp.getWeight(5,3), 0.0000000001);
        assertEquals("ERROR!!", 0.3626837834, gp.getWeight(7,7), 0.0000000001);
    }

}
