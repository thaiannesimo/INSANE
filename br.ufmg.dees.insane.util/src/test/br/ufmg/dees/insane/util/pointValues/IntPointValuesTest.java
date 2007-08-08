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

/** A class representing IntPointValuesTest
 * @author Marcos, Samir
 * @since 19/08/2005
 */
public class IntPointValuesTest extends TestCase {
    
    IntPointValues ipv;
    ArrayList<Double> d;
    ArrayList<Integer> k;

    /*
     * @see TestCase#setUp()
     */
    protected void setUp() throws Exception {
        ipv = new IntPointValues();
        d = new ArrayList<Double>(6);
        d.add(0,1.0);
        d.add(1,2.0);
        d.add(2,3.0);
        d.add(3,4.0);
        d.add(4,5.0);
        d.add(5,6.0);
        k = new ArrayList<Integer>(6);
        k.add(0,1);
        k.add(1,2);
        k.add(2,3);
        k.add(3,4);
        k.add(4,5);
        k.add(5,6);
    }

    /*
     * Class under test for ArrayList getDoublePointValue()
     */
    public void testGetDoublePointValue() {
    	for(int j=0; j<d.size(); j++){
    		ipv.addPointValue(d.get(j));
    	}
        ArrayList<Double> aux = d;
        for(int i=0; i<6; i++) {
        assertEquals("error", ipv.getDoublePointValue(i), aux.get(i), 0.1);
        }
    }

    /*
     * Class under test for ArrayList getIntPointValue()
     */
    public void testGetIntPointValue() {
        ipv.setPointValueAsInt(k);
        ArrayList<Integer> aux = ipv.getIntPointValue();
        assertEquals(ipv.getIntPointValue(), aux);
    }

    /*
     * Class under test for ArrayList getBooleanPointValue()
     */
    public void testGetBooleanPointValue() {
        assertEquals(ipv.getBooleanPointValue(), null);
    }

    /*
     * Class under test for double getDoublePointValue(int)
     */
    public void testGetDoublePointValueint() {
    	for(int j=0; j<d.size(); j++){
    		ipv.addPointValue(d.get(j));
    	}
        for(int i=0; i<6; i++) {
            assertEquals("error", ipv.getDoublePointValue(i), d.get(i), 0.001);
            }
    }

    /*
     * Class under test for int getIntPointValue(int)
     */
    public void testGetIntPointValueint() {
        ipv.setPointValueAsInt(k);
        for(int i=0; i<6; i++) {
            assertEquals("error", ipv.getIntPointValue(i), k.get(i), 0.001);
            }
    }

    /*
     * Class under test for boolean getBooleanPointValue(int)
     */
    public void testGetBooleanPointValueint() {
        //TODO Implement getBooleanPointValue().
    }

    /*
     * Class under test for void setPointValueAsDouble(ArrayList)
     */
    public void testSetPointValueAsDoubledoubleArray() {
    	for(int i=0; i<d.size(); i++){
    		ipv.addPointValue(d.get(i));
    	}
        assertEquals("error", ipv.getIntPointValue(0), 1.0, 0.1);
        assertEquals("error", ipv.getIntPointValue(1), 2.0, 0.1);
        assertEquals("error", ipv.getIntPointValue(2), 3.0, 0.1);
        assertEquals("error", ipv.getIntPointValue(3), 4.0, 0.1);
        assertEquals("error", ipv.getIntPointValue(4), 5.0, 0.1);
        assertEquals("error", ipv.getIntPointValue(5), 6.0, 0.1);
    }

    /*
     * Class under test for void setPointValueAsInt(ArrayList)
     */
    public void testSetPointValueAsIntintArray() {
        ipv.setPointValueAsInt(k);
        assertEquals("error", ipv.getIntPointValue(0), 1.0, 0.1);
        assertEquals("error", ipv.getIntPointValue(1), 2.0, 0.1);
        assertEquals("error", ipv.getIntPointValue(2), 3.0, 0.1);
        assertEquals("error", ipv.getIntPointValue(3), 4.0, 0.1);
        assertEquals("error", ipv.getIntPointValue(4), 5.0, 0.1);
        assertEquals("error", ipv.getIntPointValue(5), 6.0, 0.1);
    }

    /*
     * Class under test for void setPointValueAsBoolean(ArrayList)
     */
    public void testSetPointValueAsBooleanbooleanArray() {
        //TODO Implement setPointValueAsBoolean().
    }

    /*
     * Class under test for void setPointValueAsDouble(int, double)
     */
    public void testSetPointValueAsDoubleintdouble() {
    	for(int i=0; i<6; i++){
    		ipv.addPointValue(0.0);
    	}
        ipv.setPointValueAsDouble(3, 4.0);
        assertEquals("error", ipv.getIntPointValue(3), 4.0, 0.1);
    }

    /*
     * Class under test for void setPointValueAsInt(int, int)
     */
    public void testSetPointValueAsIntintint() {
    	for(int i=0; i<6; i++){
    		ipv.addPointValue(0.0);
    	}
    	ipv.setPointValueAsInt(3, 4);
        assertEquals("error", ipv.getIntPointValue(3), 4, 0.1);
    }

    /*
     * Class under test for void setPointValueAsBoolean(int, boolean)
     */
    public void testSetPointValueAsBooleanintboolean() {
        //TODO Implement setPointValueAsBoolean().
    }
}
