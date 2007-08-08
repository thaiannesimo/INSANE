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

/** A class representing DoublePointValuesTest
 * @author Marcos, Samir
 * @since 19/08/2005
 */
public class DoublePointValuesTest extends TestCase {
    
    DoublePointValues dpv;
    ArrayList<Double> d;
    ArrayList<Integer> k;

    /*
     * @see TestCase#setUp()
     */
    protected void setUp() throws Exception {
        dpv = new DoublePointValues();
        d = new ArrayList<Double>();
        d.add(0,1.0);
        d.add(1,2.0);
        d.add(2,3.0);
        d.add(3,4.0);
        d.add(4,5.0);
        d.add(5,6.0);
        k = new ArrayList<Integer>();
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
        dpv.setPointValueAsDouble(d);
        ArrayList<Double> aux = dpv.getDoublePointValue();
        assertEquals(dpv.getDoublePointValue(), aux);
    }

    /*
     * Class under test for ArrayList getIntPointValue()
     */
    public void testGetIntPointValue() {
    	for(int j=0; j<k.size(); j++){
    		dpv.addPointValue(k.get(j));
    	}
        for(int i=0; i<6; i++) {
        	assertEquals("error",dpv.getIntPointValue(i), k.get(i), 0.001);
        }
    }

    /*
     * Class under test for ArrayList getBooleanPointValue()
     */
    public void testGetBooleanPointValue() {
        assertEquals(dpv.getBooleanPointValue(), null);
    }

    /*
     * Class under test for double getDoublePointValue(int)
     */
    public void testGetDoublePointValueint() {
        dpv.setPointValueAsDouble(d);
        for(int i=0; i<6; i++) {
            assertEquals("error", dpv.getDoublePointValue(i), d.get(i), 0.001);
            }
    }

    /*
     * Class under test for int getIntPointValue(int)
     */
    public void testGetIntPointValueint() {
    	for(int j=0; j<k.size(); j++) {
    		dpv.addPointValue(k.get(j));
    	}
        for(int i=0; i<6; i++) {
            assertEquals("error", dpv.getIntPointValue(i), k.get(i), 0.001);
            }
    }

    /*
     * Class under test for boolean getBooleanPointValue(int)
     */
    public void testGetBooleanPointValueint() {
        for(int i=0; i<6; i++) {
            assertEquals(dpv.getBooleanPointValue(i), false);
            }
    }

    /*
     * Class under test for void setPointValueAsDouble(ArrayList)
     */
    public void testSetPointValueAsDoubledoubleArray() {
        dpv.setPointValueAsDouble(d);
        assertEquals("error", dpv.getDoublePointValue(0), 1.0, 0.1);
        assertEquals("error", dpv.getDoublePointValue(1), 2.0, 0.1);
        assertEquals("error", dpv.getDoublePointValue(2), 3.0, 0.1);
        assertEquals("error", dpv.getDoublePointValue(3), 4.0, 0.1);
        assertEquals("error", dpv.getDoublePointValue(4), 5.0, 0.1);
        assertEquals("error", dpv.getDoublePointValue(5), 6.0, 0.1);
    }

    /*
     * Class under test for void setPointValueAsInt(ArrayList)
     */
    public void testSetPointValueAsIntintArray() {
    	for(int i=0; i<k.size(); i++){
    		dpv.addPointValue(k.get(i));
    	}
        assertEquals("error", dpv.getDoublePointValue(0), 1.0, 0.1);
        assertEquals("error", dpv.getDoublePointValue(1), 2.0, 0.1);
        assertEquals("error", dpv.getDoublePointValue(2), 3.0, 0.1);
        assertEquals("error", dpv.getDoublePointValue(3), 4.0, 0.1);
        assertEquals("error", dpv.getDoublePointValue(4), 5.0, 0.1);
        assertEquals("error", dpv.getDoublePointValue(5), 6.0, 0.1);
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
    	for(int i=0; i<6; i++)
    		dpv.addPointValue(0);
        dpv.setPointValueAsDouble(3, 4.0);
        assertEquals("error", dpv.getDoublePointValue(3), 4.0, 0.1);
    }

    /*
     * Class under test for void setPointValueAsInt(int, int)
     */
    public void testSetPointValueAsIntintint() {
    	for(int i=0; i<6; i++)
    		dpv.addPointValue(0);
    	dpv.setPointValueAsInt(3, 4);
        assertEquals("error", dpv.getDoublePointValue(3), 4, 0.1);
    }

    /*
     * Class under test for void setPointValueAsBoolean(int, boolean)
     */
    public void testSetPointValueAsBooleanintboolean() {
        //TODO Implement setPointValueAsBoolean().
    }
    
    /*
     * Class under test for void addPointValueAsDouble(int, double)
     */
    public void testAddDoublePointValueintdouble() {
        dpv.setPointValueAsDouble(d);
        dpv.addDoublePointValue(3, 4.0);
        assertEquals("error", dpv.getDoublePointValue(3), 4.0, 0.1);
    }
}
