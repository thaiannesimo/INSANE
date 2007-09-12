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

    /*
     * @see TestCase#setUp()
     */
    protected void setUp() throws Exception {
        mat = new ConcreteIzzudin2002();
        mat.setMaterialValues("Fc",20.0);
        mat.setMaterialValues("Ec0",0.002);
        mat.setMaterialValues("SHEAR_FACTOR",6.0);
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
        resp1.setElement(3,3,8333.3333333333333);
        resp1.setElement(4,4,8333.3333333333333);
        resp1.setElement(5,5,8333.3333333333333);
        resp1.setElement(0,1,0.2);
        resp1.setElement(0,2,0.2);
        resp1.setElement(1,2,0.2);
        resp1.setElement(1,0,0.2);
        resp1.setElement(2,0,0.2);
        resp1.setElement(2,1,0.2);
        resp1.setElement(3,4,6);
        resp1.setElement(3,5,6);
        resp1.setElement(4,3,6);
        resp1.setElement(4,5,6);
        resp1.setElement(5,3,6);
        resp1.setElement(5,4,6);
        assertEquals(resp1,mat.getPt());
    }

    /*
     * Class under test for IMatrix getPt(IMatrix)(1)
     */
    public void testGetPtIMatrix1() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,10000.0);
        resp1.setElement(1,1,10000.0);
        resp1.setElement(2,2,10000.0);
        resp1.setElement(3,3,8333.3333333333333);
        resp1.setElement(4,4,8333.3333333333333);
        resp1.setElement(5,5,8333.3333333333333);
        resp1.setElement(0,1,0.2);
        resp1.setElement(0,2,0.2);
        resp1.setElement(1,2,0.2);
        resp1.setElement(1,0,0.2);
        resp1.setElement(2,0,0.2);
        resp1.setElement(2,1,0.2);
        resp1.setElement(3,4,6);
        resp1.setElement(3,5,6);
        resp1.setElement(4,3,6);
        resp1.setElement(4,5,6);
        resp1.setElement(5,3,6);
        resp1.setElement(5,4,6);
        assertEquals(resp1,mat.getPt(ep1));
    }

    /*
     * Class under test for IMatrix getPt(IMatrix)(2)
     */
    public void testGetPtIMatrix2() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,0.0001);
        resp1.setElement(1,1,0.0001);
        resp1.setElement(2,2,0.0001);
        resp1.setElement(3,3,8333.3333333333333);
        resp1.setElement(4,4,8333.3333333333333);
        resp1.setElement(5,5,8333.3333333333333);
        resp1.setElement(0,1,0.2);
        resp1.setElement(0,2,0.2);
        resp1.setElement(1,2,0.2);
        resp1.setElement(1,0,0.2);
        resp1.setElement(2,0,0.2);
        resp1.setElement(2,1,0.2);
        resp1.setElement(3,4,6);
        resp1.setElement(3,5,6);
        resp1.setElement(4,3,6);
        resp1.setElement(4,5,6);
        resp1.setElement(5,3,6);
        resp1.setElement(5,4,6);
        assertEquals(resp1,mat.getPt(ep2));
    }

    /*
     * Class under test for IMatrix getPt(IMatrix)(0)
     */
    public void testGetPtIMatrix0() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,20000);
        resp1.setElement(1,1,20000);
        resp1.setElement(2,2,20000);
        resp1.setElement(3,3,8333.3333333333333);
        resp1.setElement(4,4,8333.3333333333333);
        resp1.setElement(5,5,8333.3333333333333);
        resp1.setElement(0,1,0.2);
        resp1.setElement(0,2,0.2);
        resp1.setElement(1,2,0.2);
        resp1.setElement(1,0,0.2);
        resp1.setElement(2,0,0.2);
        resp1.setElement(2,1,0.2);
        resp1.setElement(3,4,6);
        resp1.setElement(3,5,6);
        resp1.setElement(4,3,6);
        resp1.setElement(4,5,6);
        resp1.setElement(5,3,6);
        resp1.setElement(5,4,6);
        assertEquals(resp1,mat.getPt(ep0));
    }

    /*
     * Class under test for IMatrix getPs()
     */
    public void testGetPs() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,20000);
        resp1.setElement(1,1,20000);
        resp1.setElement(2,2,20000);
        resp1.setElement(3,3,8333.3333333333333);
        resp1.setElement(4,4,8333.3333333333333);
        resp1.setElement(5,5,8333.3333333333333);
        resp1.setElement(0,1,0.2);
        resp1.setElement(0,2,0.2);
        resp1.setElement(1,2,0.2);
        resp1.setElement(1,0,0.2);
        resp1.setElement(2,0,0.2);
        resp1.setElement(2,1,0.2);
        resp1.setElement(3,4,6);
        resp1.setElement(3,5,6);
        resp1.setElement(4,3,6);
        resp1.setElement(4,5,6);
        resp1.setElement(5,3,6);
        resp1.setElement(5,4,6);
        assertEquals(resp1,mat.getPs());
    }

    /*
     * Class under test for IMatrix getPs(IMatrix)(1)
     */
    public void testGetPsIMatrix1() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,15000.0);
        resp1.setElement(1,1,15000.0);
        resp1.setElement(2,2,15000.0);
        resp1.setElement(3,3,8333.3333333333333);
        resp1.setElement(4,4,8333.3333333333333);
        resp1.setElement(5,5,8333.3333333333333);
        resp1.setElement(0,1,0.2);
        resp1.setElement(0,2,0.2);
        resp1.setElement(1,2,0.2);
        resp1.setElement(1,0,0.2);
        resp1.setElement(2,0,0.2);
        resp1.setElement(2,1,0.2);
        resp1.setElement(3,4,6);
        resp1.setElement(3,5,6);
        resp1.setElement(4,3,6);
        resp1.setElement(4,5,6);
        resp1.setElement(5,3,6);
        resp1.setElement(5,4,6);
        assertEquals(resp1,mat.getPs(ep1));
    }

    /*
     * Class under test for IMatrix getPs(IMatrix)(2)
     */
    public void testGetPsIMatrix2() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,6666.6666666666666);
        resp1.setElement(1,1,6666.6666666666666);
        resp1.setElement(2,2,6666.6666666666666);
        resp1.setElement(3,3,8333.3333333333333);
        resp1.setElement(4,4,8333.3333333333333);
        resp1.setElement(5,5,8333.3333333333333);
        resp1.setElement(0,1,0.2);
        resp1.setElement(0,2,0.2);
        resp1.setElement(1,2,0.2);
        resp1.setElement(1,0,0.2);
        resp1.setElement(2,0,0.2);
        resp1.setElement(2,1,0.2);
        resp1.setElement(3,4,6);
        resp1.setElement(3,5,6);
        resp1.setElement(4,3,6);
        resp1.setElement(4,5,6);
        resp1.setElement(5,3,6);
        resp1.setElement(5,4,6);
        assertEquals(resp1,mat.getPs(ep2));
    }

    /*
     * Class under test for IMatrix getPs(IMatrix)(0)
     */
    public void testGetPsIMatrix0() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,20000);
        resp1.setElement(1,1,20000);
        resp1.setElement(2,2,20000);
        resp1.setElement(3,3,8333.3333333333333);
        resp1.setElement(4,4,8333.3333333333333);
        resp1.setElement(5,5,8333.3333333333333);
        resp1.setElement(0,1,0.2);
        resp1.setElement(0,2,0.2);
        resp1.setElement(1,2,0.2);
        resp1.setElement(1,0,0.2);
        resp1.setElement(2,0,0.2);
        resp1.setElement(2,1,0.2);
        resp1.setElement(3,4,6);
        resp1.setElement(3,5,6);
        resp1.setElement(4,3,6);
        resp1.setElement(4,5,6);
        resp1.setElement(5,3,6);
        resp1.setElement(5,4,6);
        assertEquals(resp1,mat.getPs(ep0));
    }
    
    
    /*
     * Class under test for IMatrix getUnload()
     */
    public void testGetUnload() {
        IMatrix Resp = new IMatrix(6,6);
        Resp.setElement(0,0,20000);
        Resp.setElement(1,1,20000);
        Resp.setElement(2,2,20000);
        Resp.setElement(3,3,8333.3333333333333);
        Resp.setElement(4,4,8333.3333333333333);
        Resp.setElement(5,5,8333.3333333333333);
        Resp.setElement(3,4,6);
        Resp.setElement(3,5,6);
        Resp.setElement(4,3,6);
        Resp.setElement(4,5,6);
        Resp.setElement(5,3,6);
        Resp.setElement(5,4,6);
        assertEquals(Resp,mat.getUnload());
    }
}