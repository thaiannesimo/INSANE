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
package br.ufmg.dees.insane.materialMedia.material;

import junit.framework.TestCase;
import br.ufmg.dees.insane.util.IMatrix;

/** A class representing ConcreteSun1993Test
 * @author CENOURA!!!
 * @since 12/12/2005
 */
public class ConcreteSun1993Test extends TestCase {
    
    private Material mat;
    private IMatrix ep0;
    private IMatrix ep1;
    private IMatrix ep2;
    private IMatrix ep3;
    private IMatrix ep4;
    private IMatrix ep5;
    private IMatrix ep6;
    private String error;

    /*
     * @see TestCase#setUp()
     */
    protected void setUp() throws Exception {
        error="BURRO!!!";
        mat = new ConcreteSun1993();
        mat.setMaterialValues("Fc",20.0);
        ep2 = new IMatrix (6,6);
        ep2.setElement(0,0,-0.003);
        ep2.setElement(0,1,-0.003);
        ep2.setElement(0,2,-0.003);
        ep2.setElement(1,0,-0.003);
        ep2.setElement(1,1,-0.003);
        ep2.setElement(1,2,-0.003);
        ep2.setElement(2,0,-0.003);
        ep2.setElement(2,1,-0.003);
        ep2.setElement(2,2,-0.003);
        ep2.setElement(3,3,-0.003);
        ep2.setElement(4,4,-0.003);
        ep2.setElement(5,5,-0.003);
        ep1 = new IMatrix (6,6);
        ep1.setElement(0,0,-0.001);
        ep1.setElement(0,1,-0.001);
        ep1.setElement(0,2,-0.001);
        ep1.setElement(1,0,-0.001);
        ep1.setElement(1,1,-0.001);
        ep1.setElement(1,2,-0.001);
        ep1.setElement(2,0,-0.001);
        ep1.setElement(2,1,-0.001);
        ep1.setElement(2,2,-0.001);
        ep1.setElement(3,3,-0.001);
        ep1.setElement(4,4,-0.001);
        ep1.setElement(5,5,-0.001);
        ep0 = new IMatrix (6,6);
        ep0.setElement(0,0,0.0);
        ep0.setElement(0,1,0.0);
        ep0.setElement(0,2,0.0);
        ep0.setElement(1,0,0.0);
        ep0.setElement(1,1,0.0);
        ep0.setElement(1,2,0.0);
        ep0.setElement(2,0,0.0);
        ep0.setElement(2,1,0.0);
        ep0.setElement(2,2,0.0);
        ep0.setElement(3,3,0.0);
        ep0.setElement(4,4,0.0);
        ep0.setElement(5,5,0.0);
        ep3 = new IMatrix (6,6);
        ep3.setElement(0,0,-0.006);
        ep3.setElement(0,1,-0.006);
        ep3.setElement(0,2,-0.006);
        ep3.setElement(1,0,-0.006);
        ep3.setElement(1,1,-0.006);
        ep3.setElement(1,2,-0.006);
        ep3.setElement(2,0,-0.006);
        ep3.setElement(2,1,-0.006);
        ep3.setElement(2,2,-0.006);
        ep3.setElement(3,3,-0.006);
        ep3.setElement(4,4,-0.006);
        ep3.setElement(5,5,-0.006);
        ep4 = new IMatrix (6,6);
        ep4.setElement(0,0,0.0001);
        ep4.setElement(0,1,0.0001);
        ep4.setElement(0,2,0.0001);
        ep4.setElement(1,0,0.0001);
        ep4.setElement(1,1,0.0001);
        ep4.setElement(1,2,0.0001);
        ep4.setElement(2,0,0.0001);
        ep4.setElement(2,1,0.0001);
        ep4.setElement(2,2,0.0001);
        ep4.setElement(3,3,0.0001);
        ep4.setElement(4,4,0.0001);
        ep4.setElement(5,5,0.0001);
        ep5 = new IMatrix (6,6);
        ep5.setElement(0,0,0.0003);
        ep5.setElement(0,1,0.0003);
        ep5.setElement(0,2,0.0003);
        ep5.setElement(1,0,0.0003);
        ep5.setElement(1,1,0.0003);
        ep5.setElement(1,2,0.0003);
        ep5.setElement(2,0,0.0003);
        ep5.setElement(2,1,0.0003);
        ep5.setElement(2,2,0.0003);
        ep5.setElement(3,3,0.0003);
        ep5.setElement(4,4,0.0003);
        ep5.setElement(5,5,0.0003);
        ep6 = new IMatrix (6,6);
        ep6.setElement(0,0,0.002);
        ep6.setElement(0,1,0.002);
        ep6.setElement(0,2,0.002);
        ep6.setElement(1,0,0.002);
        ep6.setElement(1,1,0.002);
        ep6.setElement(1,2,0.002);
        ep6.setElement(2,0,0.002);
        ep6.setElement(2,1,0.002);
        ep6.setElement(2,2,0.002);
        ep6.setElement(3,3,0.002);
        ep6.setElement(4,4,0.002);
        ep6.setElement(5,5,0.002);
    }
    
    /*
     * Class under test for IMatrix getPt()
     */
    public void testGetPt() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,16000);
        resp1.setElement(1,1,16000);
        resp1.setElement(2,2,16000);
        resp1.setElement(3,3,6666.6667);
        resp1.setElement(4,4,6666.6667);
        resp1.setElement(5,5,6666.6667);
        resp1.setElement(0,1,0.2);
        resp1.setElement(0,2,0.2);
        resp1.setElement(1,2,0.2);
        resp1.setElement(1,0,0.2);
        resp1.setElement(2,0,0.2);
        resp1.setElement(2,1,0.2);
        assertEquals(error, resp1.getElement(0,0), mat.getPt().getElement(0,0),0.0001);
        assertEquals(error, resp1.getElement(1,1), mat.getPt().getElement(1,1),0.0001);
        assertEquals(error, resp1.getElement(2,2), mat.getPt().getElement(2,2),0.0001);
        assertEquals(error, resp1.getElement(3,3), mat.getPt().getElement(3,3),0.0001);
        assertEquals(error, resp1.getElement(4,4), mat.getPt().getElement(4,4),0.0001);
        assertEquals(error, resp1.getElement(5,5), mat.getPt().getElement(5,5),0.0001);
        assertEquals(error, resp1.getElement(0,1), mat.getPt().getElement(0,1),0.0001);
        assertEquals(error, resp1.getElement(0,2), mat.getPt().getElement(0,2),0.0001);
        assertEquals(error, resp1.getElement(1,2), mat.getPt().getElement(1,2),0.0001);
        assertEquals(error, resp1.getElement(1,0), mat.getPt().getElement(1,0),0.0001);
        assertEquals(error, resp1.getElement(2,0), mat.getPt().getElement(2,0),0.0001);
        assertEquals(error, resp1.getElement(2,1), mat.getPt().getElement(2,1),0.0001);
    }

    /*
     * Class under test for IMatrix getPt(IMatrix)(1)
     */
    public void testGetPtIMatrix1() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,9600.0);
        resp1.setElement(1,1,9600.0);
        resp1.setElement(2,2,9600.0);
        resp1.setElement(3,3,6666.6667);
        resp1.setElement(4,4,6666.6667);
        resp1.setElement(5,5,6666.6667);
        resp1.setElement(0,1,0.2);
        resp1.setElement(0,2,0.2);
        resp1.setElement(1,2,0.2);
        resp1.setElement(1,0,0.2);
        resp1.setElement(2,0,0.2);
        resp1.setElement(2,1,0.2);
        assertEquals(error, resp1.getElement(0,0), mat.getPt(ep1).getElement(0,0),0.0001);
        assertEquals(error, resp1.getElement(1,1), mat.getPt(ep1).getElement(1,1),0.0001);
        assertEquals(error, resp1.getElement(2,2), mat.getPt(ep1).getElement(2,2),0.0001);
        assertEquals(error, resp1.getElement(3,3), mat.getPt(ep1).getElement(3,3),0.0001);
        assertEquals(error, resp1.getElement(4,4), mat.getPt(ep1).getElement(4,4),0.0001);
        assertEquals(error, resp1.getElement(5,5), mat.getPt(ep1).getElement(5,5),0.0001);
        assertEquals(error, resp1.getElement(0,1), mat.getPt(ep1).getElement(0,1),0.0001);
        assertEquals(error, resp1.getElement(0,2), mat.getPt(ep1).getElement(0,2),0.0001);
        assertEquals(error, resp1.getElement(1,2), mat.getPt(ep1).getElement(1,2),0.0001);
        assertEquals(error, resp1.getElement(1,0), mat.getPt(ep1).getElement(1,0),0.0001);
        assertEquals(error, resp1.getElement(2,0), mat.getPt(ep1).getElement(2,0),0.0001);
        assertEquals(error, resp1.getElement(2,1), mat.getPt(ep1).getElement(2,1),0.0001);
    }
    
//    public void testGetPt111() {
//        assertEquals(error,9600, mat.getPt11(ep1.getElement(0,0)), 0.0001);
//    }
//
//    public void testGetPt441() {
//        assertEquals(error,6666.6667, mat.getPt44(ep1.getElement(3,3)), 0.0001);
//    }
    
    /*
     * Class under test for IMatrix getPt(IMatrix)(2)
     */
    public void testGetPtIMatrix2() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,-3.0);
        resp1.setElement(1,1,-3.0);
        resp1.setElement(2,2,-3.0);
        resp1.setElement(3,3,6666.6667);
        resp1.setElement(4,4,6666.6667);
        resp1.setElement(5,5,6666.6667);
        resp1.setElement(0,1,0.2);
        resp1.setElement(0,2,0.2);
        resp1.setElement(1,2,0.2);
        resp1.setElement(1,0,0.2);
        resp1.setElement(2,0,0.2);
        resp1.setElement(2,1,0.2);
        assertEquals(error, resp1.getElement(0,0), mat.getPt(ep2).getElement(0,0),0.0001);
        assertEquals(error, resp1.getElement(1,1), mat.getPt(ep2).getElement(1,1),0.0001);
        assertEquals(error, resp1.getElement(2,2), mat.getPt(ep2).getElement(2,2),0.0001);
        assertEquals(error, resp1.getElement(3,3), mat.getPt(ep2).getElement(3,3),0.0001);
        assertEquals(error, resp1.getElement(4,4), mat.getPt(ep2).getElement(4,4),0.0001);
        assertEquals(error, resp1.getElement(5,5), mat.getPt(ep2).getElement(5,5),0.0001);
        assertEquals(error, resp1.getElement(0,1), mat.getPt(ep2).getElement(0,1),0.0001);
        assertEquals(error, resp1.getElement(0,2), mat.getPt(ep2).getElement(0,2),0.0001);
        assertEquals(error, resp1.getElement(1,2), mat.getPt(ep2).getElement(1,2),0.0001);
        assertEquals(error, resp1.getElement(1,0), mat.getPt(ep2).getElement(1,0),0.0001);
        assertEquals(error, resp1.getElement(2,0), mat.getPt(ep2).getElement(2,0),0.0001);
        assertEquals(error, resp1.getElement(2,1), mat.getPt(ep2).getElement(2,1),0.0001);
    }
    
//    public void testGetPt112() {
//        assertEquals(error,-3.0, mat.getPt11(ep2.getElement(0,0)), 0.0001);
//    }
//
//    public void testGetPt442() {
//        assertEquals(error,6666.6667, mat.getPt44(ep2.getElement(3,3)), 0.0001);
//    }
    
    /*
     * Class under test for IMatrix getPt(IMatrix)(3)
     */
    public void testGetPtIMatrix3() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,0.0001);
        resp1.setElement(1,1,0.0001);
        resp1.setElement(2,2,0.0001);
        resp1.setElement(3,3,6666.6667);
        resp1.setElement(4,4,6666.6667);
        resp1.setElement(5,5,6666.6667);
        resp1.setElement(0,1,0.2);
        resp1.setElement(0,2,0.2);
        resp1.setElement(1,2,0.2);
        resp1.setElement(1,0,0.2);
        resp1.setElement(2,0,0.2);
        resp1.setElement(2,1,0.2);
        assertEquals(error, resp1.getElement(0,0), mat.getPt(ep3).getElement(0,0),0.0001);
        assertEquals(error, resp1.getElement(1,1), mat.getPt(ep3).getElement(1,1),0.0001);
        assertEquals(error, resp1.getElement(2,2), mat.getPt(ep3).getElement(2,2),0.0001);
        assertEquals(error, resp1.getElement(3,3), mat.getPt(ep3).getElement(3,3),0.0001);
        assertEquals(error, resp1.getElement(4,4), mat.getPt(ep3).getElement(4,4),0.0001);
        assertEquals(error, resp1.getElement(5,5), mat.getPt(ep3).getElement(5,5),0.0001);
        assertEquals(error, resp1.getElement(0,1), mat.getPt(ep3).getElement(0,1),0.0001);
        assertEquals(error, resp1.getElement(0,2), mat.getPt(ep3).getElement(0,2),0.0001);
        assertEquals(error, resp1.getElement(1,2), mat.getPt(ep3).getElement(1,2),0.0001);
        assertEquals(error, resp1.getElement(1,0), mat.getPt(ep3).getElement(1,0),0.0001);
        assertEquals(error, resp1.getElement(2,0), mat.getPt(ep3).getElement(2,0),0.0001);
        assertEquals(error, resp1.getElement(2,1), mat.getPt(ep3).getElement(2,1),0.0001);
    }
    
//    public void testGetPt113() {
//        assertEquals(error,0.0001, mat.getPt11(ep3.getElement(0,0)), 0.0001);
//    }
//
//    public void testGetPt443() {
//        assertEquals(error,6666.6667, mat.getPt44(ep3.getElement(3,3)), 0.0001);
//    }
    
    /*
     * Class under test for IMatrix getPt(IMatrix)(4)
     */
    public void testGetPtIMatrix4() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,16000);
        resp1.setElement(1,1,16000);
        resp1.setElement(2,2,16000);
        resp1.setElement(3,3,6666.6667);
        resp1.setElement(4,4,6666.6667);
        resp1.setElement(5,5,6666.6667);
        resp1.setElement(0,1,0.2);
        resp1.setElement(0,2,0.2);
        resp1.setElement(1,2,0.2);
        resp1.setElement(1,0,0.2);
        resp1.setElement(2,0,0.2);
        resp1.setElement(2,1,0.2);
        assertEquals(error, resp1.getElement(0,0), mat.getPt(ep4).getElement(0,0),0.0001);
        assertEquals(error, resp1.getElement(1,1), mat.getPt(ep4).getElement(1,1),0.0001);
        assertEquals(error, resp1.getElement(2,2), mat.getPt(ep4).getElement(2,2),0.0001);
        assertEquals(error, resp1.getElement(3,3), mat.getPt(ep4).getElement(3,3),0.0001);
        assertEquals(error, resp1.getElement(4,4), mat.getPt(ep4).getElement(4,4),0.0001);
        assertEquals(error, resp1.getElement(5,5), mat.getPt(ep4).getElement(5,5),0.0001);
        assertEquals(error, resp1.getElement(0,1), mat.getPt(ep4).getElement(0,1),0.0001);
        assertEquals(error, resp1.getElement(0,2), mat.getPt(ep4).getElement(0,2),0.0001);
        assertEquals(error, resp1.getElement(1,2), mat.getPt(ep4).getElement(1,2),0.0001);
        assertEquals(error, resp1.getElement(1,0), mat.getPt(ep4).getElement(1,0),0.0001);
        assertEquals(error, resp1.getElement(2,0), mat.getPt(ep4).getElement(2,0),0.0001);
        assertEquals(error, resp1.getElement(2,1), mat.getPt(ep4).getElement(2,1),0.0001);
    }
    
//    public void testGetPt114() {
//        assertEquals(error,16000, mat.getPt11(ep4.getElement(0,0)), 0.0001);
//    }
//
//    public void testGetPt444() {
//        assertEquals(error,6666.6667, mat.getPt44(ep4.getElement(3,3)), 0.0001);
//    }
    
    /*
     * Class under test for IMatrix getPt(IMatrix)(5)
     */
    public void testGetPtIMatrix5() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,-4975.72528);
        resp1.setElement(1,1,-4975.72528);
        resp1.setElement(2,2,-4975.72528);
        resp1.setElement(3,3,6666.6667);
        resp1.setElement(4,4,6666.6667);
        resp1.setElement(5,5,6666.6667);
        resp1.setElement(0,1,0.2);
        resp1.setElement(0,2,0.2);
        resp1.setElement(1,2,0.2);
        resp1.setElement(1,0,0.2);
        resp1.setElement(2,0,0.2);
        resp1.setElement(2,1,0.2);
        assertEquals(error, resp1.getElement(0,0), mat.getPt(ep5).getElement(0,0),0.0001);
        assertEquals(error, resp1.getElement(1,1), mat.getPt(ep5).getElement(1,1),0.0001);
        assertEquals(error, resp1.getElement(2,2), mat.getPt(ep5).getElement(2,2),0.0001);
        assertEquals(error, resp1.getElement(3,3), mat.getPt(ep5).getElement(3,3),0.0001);
        assertEquals(error, resp1.getElement(4,4), mat.getPt(ep5).getElement(4,4),0.0001);
        assertEquals(error, resp1.getElement(5,5), mat.getPt(ep5).getElement(5,5),0.0001);
        assertEquals(error, resp1.getElement(0,1), mat.getPt(ep5).getElement(0,1),0.0001);
        assertEquals(error, resp1.getElement(0,2), mat.getPt(ep5).getElement(0,2),0.0001);
        assertEquals(error, resp1.getElement(1,2), mat.getPt(ep5).getElement(1,2),0.0001);
        assertEquals(error, resp1.getElement(1,0), mat.getPt(ep5).getElement(1,0),0.0001);
        assertEquals(error, resp1.getElement(2,0), mat.getPt(ep5).getElement(2,0),0.0001);
        assertEquals(error, resp1.getElement(2,1), mat.getPt(ep5).getElement(2,1),0.0001);
    }
    
//    public void testGetPt115() {
//        assertEquals(error,-4975.72528, mat.getPt11(ep5.getElement(0,0)), 0.0001);
//    }
//
//    public void testGetPt445() {
//        assertEquals(error,6666.6667, mat.getPt44(ep5.getElement(3,3)), 0.0001);
//    }
    
    /*
     * Class under test for IMatrix getPt(IMatrix)(6)
     */
    public void testGetPtIMatrix6() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,0.0001);
        resp1.setElement(1,1,0.0001);
        resp1.setElement(2,2,0.0001);
        resp1.setElement(3,3,6666.6667);
        resp1.setElement(4,4,6666.6667);
        resp1.setElement(5,5,6666.6667);
        resp1.setElement(0,1,0.2);
        resp1.setElement(0,2,0.2);
        resp1.setElement(1,2,0.2);
        resp1.setElement(1,0,0.2);
        resp1.setElement(2,0,0.2);
        resp1.setElement(2,1,0.2);
        assertEquals(error, resp1.getElement(0,0), mat.getPt(ep6).getElement(0,0),0.0001);
        assertEquals(error, resp1.getElement(1,1), mat.getPt(ep6).getElement(1,1),0.0001);
        assertEquals(error, resp1.getElement(2,2), mat.getPt(ep6).getElement(2,2),0.0001);
        assertEquals(error, resp1.getElement(3,3), mat.getPt(ep6).getElement(3,3),0.0001);
        assertEquals(error, resp1.getElement(4,4), mat.getPt(ep6).getElement(4,4),0.0001);
        assertEquals(error, resp1.getElement(5,5), mat.getPt(ep6).getElement(5,5),0.0001);
        assertEquals(error, resp1.getElement(0,1), mat.getPt(ep6).getElement(0,1),0.0001);
        assertEquals(error, resp1.getElement(0,2), mat.getPt(ep6).getElement(0,2),0.0001);
        assertEquals(error, resp1.getElement(1,2), mat.getPt(ep6).getElement(1,2),0.0001);
        assertEquals(error, resp1.getElement(1,0), mat.getPt(ep6).getElement(1,0),0.0001);
        assertEquals(error, resp1.getElement(2,0), mat.getPt(ep6).getElement(2,0),0.0001);
        assertEquals(error, resp1.getElement(2,1), mat.getPt(ep6).getElement(2,1),0.0001);
    }
    
//    public void testGetPt116() {
//        assertEquals(error,0.0001, mat.getPt11(ep6.getElement(0,0)), 0.0001);
//    }
//
//    public void testGetPt446() {
//        assertEquals(error,6666.6667, mat.getPt44(ep6.getElement(3,3)), 0.0001);
//    }
    
    /*
     * Class under test for IMatrix getPt()(0)
     */
    public void testGetPt0() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,16000);
        resp1.setElement(1,1,16000);
        resp1.setElement(2,2,16000);
        resp1.setElement(3,3,6666.6667);
        resp1.setElement(4,4,6666.6667);
        resp1.setElement(5,5,6666.6667);
        resp1.setElement(0,1,0.2);
        resp1.setElement(0,2,0.2);
        resp1.setElement(1,2,0.2);
        resp1.setElement(1,0,0.2);
        resp1.setElement(2,0,0.2);
        resp1.setElement(2,1,0.2);
        assertEquals(error, resp1.getElement(0,0), mat.getPt(ep0).getElement(0,0),0.0001);
        assertEquals(error, resp1.getElement(1,1), mat.getPt(ep0).getElement(1,1),0.0001);
        assertEquals(error, resp1.getElement(2,2), mat.getPt(ep0).getElement(2,2),0.0001);
        assertEquals(error, resp1.getElement(3,3), mat.getPt(ep0).getElement(3,3),0.0001);
        assertEquals(error, resp1.getElement(4,4), mat.getPt(ep0).getElement(4,4),0.0001);
        assertEquals(error, resp1.getElement(5,5), mat.getPt(ep0).getElement(5,5),0.0001);
        assertEquals(error, resp1.getElement(0,1), mat.getPt(ep0).getElement(0,1),0.0001);
        assertEquals(error, resp1.getElement(0,2), mat.getPt(ep0).getElement(0,2),0.0001);
        assertEquals(error, resp1.getElement(1,2), mat.getPt(ep0).getElement(1,2),0.0001);
        assertEquals(error, resp1.getElement(1,0), mat.getPt(ep0).getElement(1,0),0.0001);
        assertEquals(error, resp1.getElement(2,0), mat.getPt(ep0).getElement(2,0),0.0001);
        assertEquals(error, resp1.getElement(2,1), mat.getPt(ep0).getElement(2,1),0.0001);
    }
    
    /*
     * Class under test for IMatrix getPs()
     */
    public void testGetPs() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,16000);
        resp1.setElement(1,1,16000);
        resp1.setElement(2,2,16000);
        resp1.setElement(3,3,6666.6667);
        resp1.setElement(4,4,6666.6667);
        resp1.setElement(5,5,6666.6667);
        resp1.setElement(0,1,0.2);
        resp1.setElement(0,2,0.2);
        resp1.setElement(1,2,0.2);
        resp1.setElement(1,0,0.2);
        resp1.setElement(2,0,0.2);
        resp1.setElement(2,1,0.2);
        assertEquals(error, resp1.getElement(0,0), mat.getPs().getElement(0,0),0.0001);
        assertEquals(error, resp1.getElement(1,1), mat.getPs().getElement(1,1),0.0001);
        assertEquals(error, resp1.getElement(2,2), mat.getPs().getElement(2,2),0.0001);
        assertEquals(error, resp1.getElement(3,3), mat.getPs().getElement(3,3),0.0001);
        assertEquals(error, resp1.getElement(4,4), mat.getPs().getElement(4,4),0.0001);
        assertEquals(error, resp1.getElement(5,5), mat.getPs().getElement(5,5),0.0001);
        assertEquals(error, resp1.getElement(0,1), mat.getPs().getElement(0,1),0.0001);
        assertEquals(error, resp1.getElement(0,2), mat.getPs().getElement(0,2),0.0001);
        assertEquals(error, resp1.getElement(1,2), mat.getPs().getElement(1,2),0.0001);
        assertEquals(error, resp1.getElement(1,0), mat.getPs().getElement(1,0),0.0001);
        assertEquals(error, resp1.getElement(2,0), mat.getPs().getElement(2,0),0.0001);
        assertEquals(error, resp1.getElement(2,1), mat.getPs().getElement(2,1),0.0001);
    }

    /*
     * Class under test for IMatrix getPs(IMatrix)(1)
     */
    public void testGetPsIMatrix1() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,12800.0);
        resp1.setElement(1,1,12800.0);
        resp1.setElement(2,2,12800.0);
        resp1.setElement(3,3,6666.6667);
        resp1.setElement(4,4,6666.6667);
        resp1.setElement(5,5,6666.6667);
        resp1.setElement(0,1,0.2);
        resp1.setElement(0,2,0.2);
        resp1.setElement(1,2,0.2);
        resp1.setElement(1,0,0.2);
        resp1.setElement(2,0,0.2);
        resp1.setElement(2,1,0.2);
        assertEquals(error, resp1.getElement(0,0), mat.getPs(ep1).getElement(0,0),0.0001);
        assertEquals(error, resp1.getElement(1,1), mat.getPs(ep1).getElement(1,1),0.0001);
        assertEquals(error, resp1.getElement(2,2), mat.getPs(ep1).getElement(2,2),0.0001);
        assertEquals(error, resp1.getElement(3,3), mat.getPs(ep1).getElement(3,3),0.0001);
        assertEquals(error, resp1.getElement(4,4), mat.getPs(ep1).getElement(4,4),0.0001);
        assertEquals(error, resp1.getElement(5,5), mat.getPs(ep1).getElement(5,5),0.0001);
        assertEquals(error, resp1.getElement(0,1), mat.getPs(ep1).getElement(0,1),0.0001);
        assertEquals(error, resp1.getElement(0,2), mat.getPs(ep1).getElement(0,2),0.0001);
        assertEquals(error, resp1.getElement(1,2), mat.getPs(ep1).getElement(1,2),0.0001);
        assertEquals(error, resp1.getElement(1,0), mat.getPs(ep1).getElement(1,0),0.0001);
        assertEquals(error, resp1.getElement(2,0), mat.getPs(ep1).getElement(2,0),0.0001);
        assertEquals(error, resp1.getElement(2,1), mat.getPs(ep1).getElement(2,1),0.0001);
    }
    
//    public void testGetPs111() {
//        assertEquals(error,12800, mat.getPs11(ep1.getElement(0,0)), 0.0001);
//    }
//
//    public void testGetPs441() {
//        assertEquals(error,6666.6667, mat.getPs44(ep1.getElement(3,3)), 0.0001);
//    }
    
    /*
     * Class under test for IMatrix getPs(IMatrix)(2)
     */
    public void testGetPsIMatrix2() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,6466.6666);
        resp1.setElement(1,1,6466.6666);
        resp1.setElement(2,2,6466.6666);
        resp1.setElement(3,3,6666.6667);
        resp1.setElement(4,4,6666.6667);
        resp1.setElement(5,5,6666.6667);
        resp1.setElement(0,1,0.2);
        resp1.setElement(0,2,0.2);
        resp1.setElement(1,2,0.2);
        resp1.setElement(1,0,0.2);
        resp1.setElement(2,0,0.2);
        resp1.setElement(2,1,0.2);
        assertEquals(error, resp1.getElement(0,0), mat.getPs(ep2).getElement(0,0),0.0001);
        assertEquals(error, resp1.getElement(1,1), mat.getPs(ep2).getElement(1,1),0.0001);
        assertEquals(error, resp1.getElement(2,2), mat.getPs(ep2).getElement(2,2),0.0001);
        assertEquals(error, resp1.getElement(3,3), mat.getPs(ep2).getElement(3,3),0.0001);
        assertEquals(error, resp1.getElement(4,4), mat.getPs(ep2).getElement(4,4),0.0001);
        assertEquals(error, resp1.getElement(5,5), mat.getPs(ep2).getElement(5,5),0.0001);
        assertEquals(error, resp1.getElement(0,1), mat.getPs(ep2).getElement(0,1),0.0001);
        assertEquals(error, resp1.getElement(0,2), mat.getPs(ep2).getElement(0,2),0.0001);
        assertEquals(error, resp1.getElement(1,2), mat.getPs(ep2).getElement(1,2),0.0001);
        assertEquals(error, resp1.getElement(1,0), mat.getPs(ep2).getElement(1,0),0.0001);
        assertEquals(error, resp1.getElement(2,0), mat.getPs(ep2).getElement(2,0),0.0001);
        assertEquals(error, resp1.getElement(2,1), mat.getPs(ep2).getElement(2,1),0.0001);
    }
    
//    public void testGetPs112() {
//        assertEquals(error,6466.6666, mat.getPs11(ep2.getElement(0,0)), 0.0001);
//    }
//
//    public void testGetPs442() {
//        assertEquals(error,6666.6667, mat.getPs44(ep2.getElement(3,3)), 0.0001);
//    }
    
    /*
     * Class under test for IMatrix getPs(IMatrix)(3)
     */
    public void testGetPsIMatrix3() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,0.0001);
        resp1.setElement(1,1,0.0001);
        resp1.setElement(2,2,0.0001);
        resp1.setElement(3,3,6666.6667);
        resp1.setElement(4,4,6666.6667);
        resp1.setElement(5,5,6666.6667);
        resp1.setElement(0,1,0.2);
        resp1.setElement(0,2,0.2);
        resp1.setElement(1,2,0.2);
        resp1.setElement(1,0,0.2);
        resp1.setElement(2,0,0.2);
        resp1.setElement(2,1,0.2);
        assertEquals(error, resp1.getElement(0,0), mat.getPs(ep3).getElement(0,0),0.0001);
        assertEquals(error, resp1.getElement(1,1), mat.getPs(ep3).getElement(1,1),0.0001);
        assertEquals(error, resp1.getElement(2,2), mat.getPs(ep3).getElement(2,2),0.0001);
        assertEquals(error, resp1.getElement(3,3), mat.getPs(ep3).getElement(3,3),0.0001);
        assertEquals(error, resp1.getElement(4,4), mat.getPs(ep3).getElement(4,4),0.0001);
        assertEquals(error, resp1.getElement(5,5), mat.getPs(ep3).getElement(5,5),0.0001);
        assertEquals(error, resp1.getElement(0,1), mat.getPs(ep3).getElement(0,1),0.0001);
        assertEquals(error, resp1.getElement(0,2), mat.getPs(ep3).getElement(0,2),0.0001);
        assertEquals(error, resp1.getElement(1,2), mat.getPs(ep3).getElement(1,2),0.0001);
        assertEquals(error, resp1.getElement(1,0), mat.getPs(ep3).getElement(1,0),0.0001);
        assertEquals(error, resp1.getElement(2,0), mat.getPs(ep3).getElement(2,0),0.0001);
        assertEquals(error, resp1.getElement(2,1), mat.getPs(ep3).getElement(2,1),0.0001);
    }
    
//    public void testGetPs113() {
//        assertEquals(error,0.0001, mat.getPs11(ep3.getElement(0,0)), 0.0001);
//    }
//
//    public void testGetPs443() {
//        assertEquals(error,6666.6667, mat.getPs44(ep3.getElement(3,3)), 0.0001);
//    }
    
    /*
     * Class under test for IMatrix getPs(IMatrix)(4)
     */
    public void testGetPsIMatrix4() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,16000);
        resp1.setElement(1,1,16000);
        resp1.setElement(2,2,16000);
        resp1.setElement(3,3,6666.6667);
        resp1.setElement(4,4,6666.6667);
        resp1.setElement(5,5,6666.6667);
        resp1.setElement(0,1,0.2);
        resp1.setElement(0,2,0.2);
        resp1.setElement(1,2,0.2);
        resp1.setElement(1,0,0.2);
        resp1.setElement(2,0,0.2);
        resp1.setElement(2,1,0.2);
        assertEquals(error, resp1.getElement(0,0), mat.getPs(ep4).getElement(0,0),0.0001);
        assertEquals(error, resp1.getElement(1,1), mat.getPs(ep4).getElement(1,1),0.0001);
        assertEquals(error, resp1.getElement(2,2), mat.getPs(ep4).getElement(2,2),0.0001);
        assertEquals(error, resp1.getElement(3,3), mat.getPs(ep4).getElement(3,3),0.0001);
        assertEquals(error, resp1.getElement(4,4), mat.getPs(ep4).getElement(4,4),0.0001);
        assertEquals(error, resp1.getElement(5,5), mat.getPs(ep4).getElement(5,5),0.0001);
        assertEquals(error, resp1.getElement(0,1), mat.getPs(ep4).getElement(0,1),0.0001);
        assertEquals(error, resp1.getElement(0,2), mat.getPs(ep4).getElement(0,2),0.0001);
        assertEquals(error, resp1.getElement(1,2), mat.getPs(ep4).getElement(1,2),0.0001);
        assertEquals(error, resp1.getElement(1,0), mat.getPs(ep4).getElement(1,0),0.0001);
        assertEquals(error, resp1.getElement(2,0), mat.getPs(ep4).getElement(2,0),0.0001);
        assertEquals(error, resp1.getElement(2,1), mat.getPs(ep4).getElement(2,1),0.0001);
    }
    
//    public void testGetPs114() {
//        assertEquals(error,16000, mat.getPs11(ep4.getElement(0,0)), 0.0001);
//    }
//
//    public void testGetPs444() {
//        assertEquals(error,6666.6667, mat.getPs44(ep4.getElement(3,3)), 0.0001);
//    }
    
    /*
     * Class under test for IMatrix getPs(IMatrix)(5)
     */
    public void testGetPsIMatrix5() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,7327.818156);
        resp1.setElement(1,1,7327.818156);
        resp1.setElement(2,2,7327.818156);
        resp1.setElement(3,3,6666.6667);
        resp1.setElement(4,4,6666.6667);
        resp1.setElement(5,5,6666.6667);
        resp1.setElement(0,1,0.2);
        resp1.setElement(0,2,0.2);
        resp1.setElement(1,2,0.2);
        resp1.setElement(1,0,0.2);
        resp1.setElement(2,0,0.2);
        resp1.setElement(2,1,0.2);
        assertEquals(error, resp1.getElement(0,0), mat.getPs(ep5).getElement(0,0),0.0001);
        assertEquals(error, resp1.getElement(1,1), mat.getPs(ep5).getElement(1,1),0.0001);
        assertEquals(error, resp1.getElement(2,2), mat.getPs(ep5).getElement(2,2),0.0001);
        assertEquals(error, resp1.getElement(3,3), mat.getPs(ep5).getElement(3,3),0.0001);
        assertEquals(error, resp1.getElement(4,4), mat.getPs(ep5).getElement(4,4),0.0001);
        assertEquals(error, resp1.getElement(5,5), mat.getPs(ep5).getElement(5,5),0.0001);
        assertEquals(error, resp1.getElement(0,1), mat.getPs(ep5).getElement(0,1),0.0001);
        assertEquals(error, resp1.getElement(0,2), mat.getPs(ep5).getElement(0,2),0.0001);
        assertEquals(error, resp1.getElement(1,2), mat.getPs(ep5).getElement(1,2),0.0001);
        assertEquals(error, resp1.getElement(1,0), mat.getPs(ep5).getElement(1,0),0.0001);
        assertEquals(error, resp1.getElement(2,0), mat.getPs(ep5).getElement(2,0),0.0001);
        assertEquals(error, resp1.getElement(2,1), mat.getPs(ep5).getElement(2,1),0.0001);
    }
    
//    public void testGetPs115() {
//        assertEquals(error,7327.818156, mat.getPs11(ep5.getElement(0,0)), 0.0001);
//    }
//
//    public void testGetPs445() {
//        assertEquals(error,6666.6667, mat.getPs44(ep5.getElement(3,3)), 0.0001);
//    }
    
    /*
     * Class under test for IMatrix getPs(IMatrix)(6)
     */
    public void testGetPsIMatrix6() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,0.0001);
        resp1.setElement(1,1,0.0001);
        resp1.setElement(2,2,0.0001);
        resp1.setElement(3,3,6666.6667);
        resp1.setElement(4,4,6666.6667);
        resp1.setElement(5,5,6666.6667);
        resp1.setElement(0,1,0.2);
        resp1.setElement(0,2,0.2);
        resp1.setElement(1,2,0.2);
        resp1.setElement(1,0,0.2);
        resp1.setElement(2,0,0.2);
        resp1.setElement(2,1,0.2);
        assertEquals(error, resp1.getElement(0,0), mat.getPs(ep6).getElement(0,0),0.0001);
        assertEquals(error, resp1.getElement(1,1), mat.getPs(ep6).getElement(1,1),0.0001);
        assertEquals(error, resp1.getElement(2,2), mat.getPs(ep6).getElement(2,2),0.0001);
        assertEquals(error, resp1.getElement(3,3), mat.getPs(ep6).getElement(3,3),0.0001);
        assertEquals(error, resp1.getElement(4,4), mat.getPs(ep6).getElement(4,4),0.0001);
        assertEquals(error, resp1.getElement(5,5), mat.getPs(ep6).getElement(5,5),0.0001);
        assertEquals(error, resp1.getElement(0,1), mat.getPs(ep6).getElement(0,1),0.0001);
        assertEquals(error, resp1.getElement(0,2), mat.getPs(ep6).getElement(0,2),0.0001);
        assertEquals(error, resp1.getElement(1,2), mat.getPs(ep6).getElement(1,2),0.0001);
        assertEquals(error, resp1.getElement(1,0), mat.getPs(ep6).getElement(1,0),0.0001);
        assertEquals(error, resp1.getElement(2,0), mat.getPs(ep6).getElement(2,0),0.0001);
        assertEquals(error, resp1.getElement(2,1), mat.getPs(ep6).getElement(2,1),0.0001);
    }
    
//    public void testGetPs116() {
//        assertEquals(error,0.0001, mat.getPs11(ep6.getElement(0,0)), 0.0001);
//    }
//
//    public void testGetPs446() {
//        assertEquals(error,6666.6667, mat.getPs44(ep6.getElement(3,3)), 0.0001);
//    }
    
    /*
     * Class under test for IMatrix getPs()(0)
     */
    public void testGetPs0() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,16000);
        resp1.setElement(1,1,16000);
        resp1.setElement(2,2,16000);
        resp1.setElement(3,3,6666.6667);
        resp1.setElement(4,4,6666.6667);
        resp1.setElement(5,5,6666.6667);
        resp1.setElement(0,1,0.2);
        resp1.setElement(0,2,0.2);
        resp1.setElement(1,2,0.2);
        resp1.setElement(1,0,0.2);
        resp1.setElement(2,0,0.2);
        resp1.setElement(2,1,0.2);
        assertEquals(error, resp1.getElement(0,0), mat.getPs(ep0).getElement(0,0),0.0001);
        assertEquals(error, resp1.getElement(1,1), mat.getPs(ep0).getElement(1,1),0.0001);
        assertEquals(error, resp1.getElement(2,2), mat.getPs(ep0).getElement(2,2),0.0001);
        assertEquals(error, resp1.getElement(3,3), mat.getPs(ep0).getElement(3,3),0.0001);
        assertEquals(error, resp1.getElement(4,4), mat.getPs(ep0).getElement(4,4),0.0001);
        assertEquals(error, resp1.getElement(5,5), mat.getPs(ep0).getElement(5,5),0.0001);
        assertEquals(error, resp1.getElement(0,1), mat.getPs(ep0).getElement(0,1),0.0001);
        assertEquals(error, resp1.getElement(0,2), mat.getPs(ep0).getElement(0,2),0.0001);
        assertEquals(error, resp1.getElement(1,2), mat.getPs(ep0).getElement(1,2),0.0001);
        assertEquals(error, resp1.getElement(1,0), mat.getPs(ep0).getElement(1,0),0.0001);
        assertEquals(error, resp1.getElement(2,0), mat.getPs(ep0).getElement(2,0),0.0001);
        assertEquals(error, resp1.getElement(2,1), mat.getPs(ep0).getElement(2,1),0.0001);
    }
    
    

}
