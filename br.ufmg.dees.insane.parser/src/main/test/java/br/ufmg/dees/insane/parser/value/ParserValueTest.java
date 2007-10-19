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
package br.ufmg.dees.insane.parser.value;

import java.util.ArrayList;

import junit.framework.TestCase;
import br.ufmg.dees.insane.model.femModel.load.PointLoad;
import br.ufmg.dees.insane.model.femModel.shape.L2;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.parser.parserValues.ParserValue;
import br.ufmg.dees.insane.util.IPoint3d;

/** A class representing NodeTest
 * @author CENOURA!!!
 * @since 17/08/2005
 */
public class ParserValueTest extends TestCase {
    
  
    @Override
    protected void setUp() throws Exception {
       
    }

    public void testComputeCoords() {
        ArrayList<PointLoad> pointLoads = new ArrayList<PointLoad>();
        
        PointLoad p1 = new PointLoad();
        p1.setCoord(-1.0,0,0);
        pointLoads.add(p1);
        
        PointLoad p2 = new PointLoad();
        p2.setCoord(1.0,0,0);
        pointLoads.add(p2);
        
        Shape l2 = new L2();
        
        ParserValue parser = new ParserValue();
        
        ArrayList<IPoint3d> pointsResult = parser.computeCoords(l2,pointLoads);
        
        assertEquals(-1.0, pointsResult.get(0).x,0.000001);
        assertEquals(-0.8, pointsResult.get(1).x,0.000001);
        assertEquals(-0.6, pointsResult.get(2).x,0.000001);
        assertEquals(-0.4, pointsResult.get(3).x,0.000001);
        assertEquals(-0.2, pointsResult.get(4).x,0.000001);
        assertEquals(-0.0, pointsResult.get(5).x,0.000001);
        assertEquals(0.2, pointsResult.get(6).x,0.000001);
        assertEquals(0.4, pointsResult.get(7).x,0.000001);
        assertEquals(0.6, pointsResult.get(8).x,0.000001);
        assertEquals(0.8, pointsResult.get(9).x,0.000001);
        assertEquals(1.0, pointsResult.get(10).x,0.000001);
        
    }

}
