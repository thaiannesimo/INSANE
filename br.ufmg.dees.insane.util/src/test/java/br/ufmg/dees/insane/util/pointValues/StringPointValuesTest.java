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
 * @author Samir
 * @since 07/08/2006
 */
public class StringPointValuesTest extends TestCase {
    
    StringPointValues spv;
    ArrayList<String> s;
    ArrayList<Boolean> b;
    
    /*
     * @see TestCase#setUp()
     */
    protected void setUp() throws Exception {
        spv = new StringPointValues();
        s = new ArrayList<String>(6);
        s.add("a");
        s.add("b");
        s.add("c");
        s.add("d");
        s.add("e");
        s.add("f");
        b = new ArrayList<Boolean>(6);
        b.add(true);
        b.add(true);
        b.add(false);
        b.add(true);
        b.add(false);
        b.add(false);
    }

    /*
     * Class under test for ArrayList getDoublePointValue()
     */
    public void testGetDoublePointValue() {
       assertEquals(spv.getDoublePointValue(), null);
    }

    /*
     * Class under test for ArrayList getIntPointValue()
     */
    public void testGetIntPointValue() {
       assertEquals(spv.getIntPointValue(), null);
    }

    /*
     * Class under test for ArrayList getBooleanPointValue()
     */
    public void testGetBooleanPointValue() {
        assertEquals(spv.getIntPointValue(), null);
    }

    /*
     * Class under test for ArrayList getStringPointValue()
     */
    public void testGetStringPointValue() {
       spv.setPointValueAsBoolean(b);
       ArrayList<Boolean> aux = spv.getBooleanPointValue();
       assertEquals(spv.getBooleanPointValue(), aux);
    }

    /*
     * Class under test for double getDoublePointValue(int)
     */
    public void testGetDoublePointValueint() {
        for(int i=0; i<6; i++) {
        assertEquals("error", spv.getDoublePointValue(i), 0.0, 0.001);
        }
    }

    /*
     * Class under test for int getIntPointValue(int)
     */
    public void testGetIntPointValueint() {
        for(int i=0; i<6; i++) {
            assertEquals("error", spv.getIntPointValue(i), 0, 0);
            }
    }

    /*
     * Class under test for boolean getBooleanPointValue(int)
     */
    public void testGetBooleanPointValueint() {
        for(int i=0; i<6; i++) {
            assertEquals(spv.getBooleanPointValue(i), false);
        }
    }

    /*
     * Class under test for String getStringPointValue(int)
     */
    public void testGetStringPointValueint() {
    	for(int i=0; i<s.size(); i++){
    		spv.addPointValue(s.get(i));
    	}
        for(int i=0; i<6; i++) {
            assertEquals(spv.getStringPointValue(i), s.get(i));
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
        //TODO Implement setPointValueAsBoolean().
    }

    /*
     * Class under test for void setPointValueAsString(ArrayList)
     */
    public void testSetPointValueAsStringStringArray() {
    	for(int i=0; i<s.size(); i++){
    		spv.addPointValue(s.get(i));
    	}
        assertEquals(spv.getStringPointValue(0), "a");
        assertEquals(spv.getStringPointValue(1), "b");
        assertEquals(spv.getStringPointValue(2), "c");
        assertEquals(spv.getStringPointValue(3), "d");
        assertEquals(spv.getStringPointValue(4), "e");
        assertEquals(spv.getStringPointValue(5), "f");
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
    }

    /*
     * Class under test for void setPointValueAsBoolean(int, boolean)
     */
    public void testSetPointValueAsBooleanintboolean() {
    }

    /*
     * Class under test for void setPointValueAsString(int, String)
     */
    public void testSetPointValueAsStringintString() {
    	for(int i=0; i<6; i++)
    		spv.addPointValue("");
        spv.setPointValueAsString(3, "test");
        assertEquals(spv.getStringPointValue(3), "test");
    }

}
