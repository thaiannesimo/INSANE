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
package br.ufmg.dees.insane.util.pointValues;

import java.util.ArrayList;

import junit.framework.TestCase;

/** A class representing BooleanPointValuesTest
 * @author Marcos, Samir
 * @since 17/08/2005
 */
public class BooleanPointValuesTest extends TestCase {
    
    BooleanPointValues bpv;
    ArrayList<Boolean> b;

    /*
     * @see TestCase#setUp()
     */
    protected void setUp() throws Exception {
        bpv = new BooleanPointValues();
        b = new ArrayList<Boolean>(6);
        b.add(true);
        b.add(true);
        b.add(true);
        b.add(false);
        b.add(false);
        b.add(false);
    }

    /*
     * Class under test for ArrayList getDoublePointValue()
     */
    public void testGetDoublePointValue() {
       assertEquals(bpv.getDoublePointValue(), null);
    }

    /*
     * Class under test for ArrayList getIntPointValue()
     */
    public void testGetIntPointValue() {
       assertEquals(bpv.getIntPointValue(), null);
    }

    /*
     * Class under test for ArrayList getBooleanPointValue()
     */
    public void testGetBooleanPointValue() {
       bpv.setPointValueAsBoolean(b);
       ArrayList<Boolean> aux = bpv.getBooleanPointValue();
       assertEquals(bpv.getBooleanPointValue(), aux);
    }

    /*
     * Class under test for double getDoublePointValue(int)
     */
    public void testGetDoublePointValueint() {
        for(int i=0; i<6; i++) {
        assertEquals("error", bpv.getDoublePointValue(i), 0, 0.001);
        }
    }

    /*
     * Class under test for int getIntPointValue(int)
     */
    public void testGetIntPointValueint() {
        for(int i=0; i<6; i++) {
            assertEquals("error", bpv.getIntPointValue(i), 0, 0);
            }
    }

    /*
     * Class under test for boolean getBooleanPointValue(int)
     */
    public void testGetBooleanPointValueint() {
    	for(int j=0; j<b.size(); j++){
    		bpv.addPointValue(b.get(j));
    	}
        for(int i=0; i<6; i++) {
            assertEquals((boolean)bpv.getBooleanPointValue(i), (boolean)b.get(i));
        }
    }

    /*
     * Class under test for void setPointValueAsDouble(ArrayList)
     */
    public void testSetPointValueAsDoubledoubleArray() {
        //TODO Implement setPointValueAsDouble().
    }

    /*
     * Class under test for void setPointValueAsInt(ArrayList)
     */
    public void testSetPointValueAsIntintArray() {
        //TODO Implement setPointValueAsInt().
    }

    /*
     * Class under test for void setPointValueAsBoolean(ArrayList)
     */
    public void testSetPointValueAsBooleanbooleanArray() {
    	for(int i=0; i<b.size(); i++){
    		bpv.addPointValue(b.get(i));
    	}
        assertEquals(bpv.getBooleanPointValue(0), true);
        assertEquals(bpv.getBooleanPointValue(1), true);
        assertEquals(bpv.getBooleanPointValue(2), true);
        assertEquals(bpv.getBooleanPointValue(3), false);
        assertEquals(bpv.getBooleanPointValue(4), false);
        assertEquals(bpv.getBooleanPointValue(5), false);
    }

    /*
     * Class under test for void setPointValueAsDouble(int, double)
     */
    public void testSetPointValueAsDoubleintdouble() {
    }

    /*
     * Class under test for void setPointValueAsInt(int, int)
     */
    public void testSetPointValueAsIntintint() {
    	for(int i=0; i<6; i++){
    		bpv.addPointValue(false);
    	}
        assertEquals(bpv.getBooleanPointValue(1), false);
        assertEquals(bpv.getBooleanPointValue(2), false);
        assertEquals(bpv.getBooleanPointValue(3), false);
        assertEquals(bpv.getBooleanPointValue(4), false);
        assertEquals(bpv.getBooleanPointValue(5), false);
    }

    /*
     * Class under test for void setPointValueAsBoolean(int, boolean)
     */
    public void testSetPointValueAsBooleanintboolean() {
    	for(int i=0; i<6; i++)
    		bpv.addPointValue(false);
        bpv.setPointValueAsBoolean(3, true);
        assertEquals(bpv.getBooleanPointValue(3), true);
    }

}
