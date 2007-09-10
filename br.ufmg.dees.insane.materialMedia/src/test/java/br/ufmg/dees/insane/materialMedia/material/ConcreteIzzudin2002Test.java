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

/** A class representing ConcreteIzzudin2002Test
 * @author CENOURA!!!
 * @since 07/12/2005
 */
public class ConcreteIzzudin2002Test extends TestCase {
    
    private Material mat;
    private IMatrix ep0;
    private IMatrix ep1;
    private IMatrix ep2;
    private String error;

    /*
     * @see TestCase#setUp()
     */
    protected void setUp() throws Exception {
        error="BURRO!!!";
        mat = new ConcreteIzzudin2002();
        mat.setMaterialValues("Fc",20.0);
        mat.setMaterialValues("Ec0",0.002);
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
    }

    /*
     * Class under test for IMatrix getPt()
     */
    public void testGetPt() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,20000);
        resp1.setElement(1,1,20000);
        resp1.setElement(2,2,20000);
        resp1.setElement(3,3,8333.3333);
        resp1.setElement(4,4,8333.3333);
        resp1.setElement(5,5,8333.3333);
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
        resp1.setElement(0,0,10000.0);
        resp1.setElement(1,1,10000.0);
        resp1.setElement(2,2,10000.0);
        resp1.setElement(3,3,8333.3333);
        resp1.setElement(4,4,8333.3333);
        resp1.setElement(5,5,8333.3333);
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
//        assertEquals(error,10000, mat.getPt11(ep1.getElement(0,0)), 0.0001);
//    }
//
//    public void testGetPt441() {
//        assertEquals(error,8333.3333, mat.getPt44(ep1.getElement(3,3)), 0.0001);
//    }
    
    /*
     * Class under test for IMatrix getPt(IMatrix)(2)
     */
    public void testGetPtIMatrix2() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,0.0001);
        resp1.setElement(1,1,0.0001);
        resp1.setElement(2,2,0.0001);
        resp1.setElement(3,3,8333.3333);
        resp1.setElement(4,4,8333.3333);
        resp1.setElement(5,5,8333.3333);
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
//        assertEquals(error,0.0001, mat.getPt11(ep2.getElement(0,0)), 0);
//    }
//
//    public void testGetPt442() {
//        assertEquals(error,8333.3333, mat.getPt44(ep2.getElement(3,3)), 0.0001);
//    }
    
    /*
     * Class under test for IMatrix getPt(IMatrix)(0)
     */
    public void testGetPtIMatrix0() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,20000);
        resp1.setElement(1,1,20000);
        resp1.setElement(2,2,20000);
        resp1.setElement(3,3,8333.3333);
        resp1.setElement(4,4,8333.3333);
        resp1.setElement(5,5,8333.3333);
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
        resp1.setElement(0,0,20000);
        resp1.setElement(1,1,20000);
        resp1.setElement(2,2,20000);
        resp1.setElement(3,3,8333.3333);
        resp1.setElement(4,4,8333.3333);
        resp1.setElement(5,5,8333.3333);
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
        resp1.setElement(0,0,15000.0);
        resp1.setElement(1,1,15000.0);
        resp1.setElement(2,2,15000.0);
        resp1.setElement(3,3,8333.3333);
        resp1.setElement(4,4,8333.3333);
        resp1.setElement(5,5,8333.3333);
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
//        assertEquals(error,15000, mat.getPs11(ep1.getElement(0,0)), 0.0001);
//    }
//
//    public void testGetPs441() {
//        assertEquals(error,8333.3333, mat.getPs44(ep1.getElement(3,3)), 0.0001);
//    }
    
    /*
     * Class under test for IMatrix getPs(IMatrix)(2)
     */
    public void testGetPsIMatrix2() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,6666.6666);
        resp1.setElement(1,1,6666.6666);
        resp1.setElement(2,2,6666.6666);
        resp1.setElement(3,3,8333.3333);
        resp1.setElement(4,4,8333.3333);
        resp1.setElement(5,5,8333.3333);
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
//        assertEquals(error,6666.6666, mat.getPs11(ep2.getElement(0,0)), 0.0001);
//    }
//
//    public void testGetPs442() {
//        assertEquals(error,8333.3333, mat.getPs44(ep2.getElement(3,3)), 0.0001);
//    }

    /*
     * Class under test for IMatrix getPs(IMatrix)(0)
     */
    public void testGetPsIMatrix0() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,20000);
        resp1.setElement(1,1,20000);
        resp1.setElement(2,2,20000);
        resp1.setElement(3,3,8333.3333);
        resp1.setElement(4,4,8333.3333);
        resp1.setElement(5,5,8333.3333);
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
    
    
    /*
     * Class under test for IMatrix getUnload()
     */
    public void testGetUnload() {
        IMatrix Resp = new IMatrix(6,6);
        Resp.setElement(0,0,20000);
        Resp.setElement(1,1,20000);
        Resp.setElement(2,2,20000);
        Resp.setElement(3,3,8333.3333);
        Resp.setElement(4,4,8333.3333);
        Resp.setElement(5,5,8333.3333);
        assertEquals(error, Resp.getElement(0,0), mat.getUnload().getElement(0,0),0.0001);
        assertEquals(error, Resp.getElement(1,1), mat.getUnload().getElement(1,1),0.0001);
        assertEquals(error, Resp.getElement(2,2), mat.getUnload().getElement(2,2),0.0001);
        assertEquals(error, Resp.getElement(3,3), mat.getUnload().getElement(3,3),0.0001);
        assertEquals(error, Resp.getElement(4,4), mat.getUnload().getElement(4,4),0.0001);
        assertEquals(error, Resp.getElement(5,5), mat.getUnload().getElement(5,5),0.0001);
    }

}
