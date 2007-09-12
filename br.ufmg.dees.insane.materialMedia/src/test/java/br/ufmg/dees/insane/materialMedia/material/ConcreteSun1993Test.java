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

import br.ufmg.dees.insane.util.IMatrix;
import junit.framework.TestCase;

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

    /*
     * @see TestCase#setUp()
     */
    protected void setUp() throws Exception {
        mat = new ConcreteSun1993();
        mat.setMaterialValues("Fc",20.0);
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
        resp1.setElement(3,3,6666.6666666666666);
        resp1.setElement(4,4,6666.6666666666666);
        resp1.setElement(5,5,6666.6666666666666);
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
        resp1.setElement(0,0,9600.0);
        resp1.setElement(1,1,9600.0);
        resp1.setElement(2,2,9600.0);
        resp1.setElement(3,3,6666.6666666666666);
        resp1.setElement(4,4,6666.6666666666666);
        resp1.setElement(5,5,6666.6666666666666);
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
        resp1.setElement(0,0,-3.0);
        resp1.setElement(1,1,-3.0);
        resp1.setElement(2,2,-3.0);
        resp1.setElement(3,3,6666.6666666666666);
        resp1.setElement(4,4,6666.6666666666666);
        resp1.setElement(5,5,6666.6666666666666);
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
     * Class under test for IMatrix getPt(IMatrix)(3)
     */
    public void testGetPtIMatrix3() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,0.0001);
        resp1.setElement(1,1,0.0001);
        resp1.setElement(2,2,0.0001);
        resp1.setElement(3,3,6666.6666666666666);
        resp1.setElement(4,4,6666.6666666666666);
        resp1.setElement(5,5,6666.6666666666666);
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
        assertEquals(resp1,mat.getPt(ep3));
    }
    
    /*
     * Class under test for IMatrix getPt(IMatrix)(4)
     */
    public void testGetPtIMatrix4() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,16000);
        resp1.setElement(1,1,16000);
        resp1.setElement(2,2,16000);
        resp1.setElement(3,3,6666.6666666666666);
        resp1.setElement(4,4,6666.6666666666666);
        resp1.setElement(5,5,6666.6666666666666);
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
        assertEquals(resp1,mat.getPt(ep4));
    }
    
    /*
     * Class under test for IMatrix getPt(IMatrix)(5)
     */
    public void testGetPtIMatrix5() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,-4975.725280899373);
        resp1.setElement(1,1,-4975.725280899373);
        resp1.setElement(2,2,-4975.725280899373);
        resp1.setElement(3,3,6666.6666666666666);
        resp1.setElement(4,4,6666.6666666666666);
        resp1.setElement(5,5,6666.6666666666666);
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
        assertEquals(resp1,mat.getPt(ep5));
    }
    
    /*
     * Class under test for IMatrix getPt(IMatrix)(6)
     */
    public void testGetPtIMatrix6() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,0.0001);
        resp1.setElement(1,1,0.0001);
        resp1.setElement(2,2,0.0001);
        resp1.setElement(3,3,6666.6666666666666);
        resp1.setElement(4,4,6666.6666666666666);
        resp1.setElement(5,5,6666.6666666666666);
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
        assertEquals(resp1,mat.getPt(ep6));
    }
    
    /*
     * Class under test for IMatrix getPt()(0)
     */
    public void testGetPt0() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,16000);
        resp1.setElement(1,1,16000);
        resp1.setElement(2,2,16000);
        resp1.setElement(3,3,6666.6666666666666);
        resp1.setElement(4,4,6666.6666666666666);
        resp1.setElement(5,5,6666.6666666666666);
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
        resp1.setElement(0,0,16000);
        resp1.setElement(1,1,16000);
        resp1.setElement(2,2,16000);
        resp1.setElement(3,3,6666.6666666666666);
        resp1.setElement(4,4,6666.6666666666666);
        resp1.setElement(5,5,6666.6666666666666);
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
        resp1.setElement(0,0,12800.0);
        resp1.setElement(1,1,12800.0);
        resp1.setElement(2,2,12800.0);
        resp1.setElement(3,3,6666.6666666666666);
        resp1.setElement(4,4,6666.6666666666666);
        resp1.setElement(5,5,6666.6666666666666);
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
        resp1.setElement(0,0,6466.666666666666);
        resp1.setElement(1,1,6466.666666666666);
        resp1.setElement(2,2,6466.666666666666);
        resp1.setElement(3,3,6666.6666666666666);
        resp1.setElement(4,4,6666.6666666666666);
        resp1.setElement(5,5,6666.6666666666666);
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
     * Class under test for IMatrix getPs(IMatrix)(3)
     */
    public void testGetPsIMatrix3() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,0.0001);
        resp1.setElement(1,1,0.0001);
        resp1.setElement(2,2,0.0001);
        resp1.setElement(3,3,6666.6666666666666);
        resp1.setElement(4,4,6666.6666666666666);
        resp1.setElement(5,5,6666.6666666666666);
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
        assertEquals(resp1,mat.getPs(ep3));
    }
    
    /*
     * Class under test for IMatrix getPs(IMatrix)(4)
     */
    public void testGetPsIMatrix4() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,16000);
        resp1.setElement(1,1,16000);
        resp1.setElement(2,2,16000);
        resp1.setElement(3,3,6666.6666666666666);
        resp1.setElement(4,4,6666.6666666666666);
        resp1.setElement(5,5,6666.6666666666666);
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
        assertEquals(resp1,mat.getPs(ep4));
    }
    
    /*
     * Class under test for IMatrix getPs(IMatrix)(5)
     */
    public void testGetPsIMatrix5() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,7327.818156427637);
        resp1.setElement(1,1,7327.818156427637);
        resp1.setElement(2,2,7327.818156427637);
        resp1.setElement(3,3,6666.6666666666666);
        resp1.setElement(4,4,6666.6666666666666);
        resp1.setElement(5,5,6666.6666666666666);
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
        assertEquals(resp1,mat.getPs(ep5));
    }
    
    /*
     * Class under test for IMatrix getPs(IMatrix)(6)
     */
    public void testGetPsIMatrix6() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,0.0001);
        resp1.setElement(1,1,0.0001);
        resp1.setElement(2,2,0.0001);
        resp1.setElement(3,3,6666.6666666666666);
        resp1.setElement(4,4,6666.6666666666666);
        resp1.setElement(5,5,6666.6666666666666);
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
        assertEquals(resp1,mat.getPs(ep6));
    }
    
    /*
     * Class under test for IMatrix getPs()(0)
     */
    public void testGetPs0() {
        IMatrix resp1= new IMatrix(6,6);
        resp1.setElement(0,0,16000);
        resp1.setElement(1,1,16000);
        resp1.setElement(2,2,16000);
        resp1.setElement(3,3,6666.6666666666666);
        resp1.setElement(4,4,6666.6666666666666);
        resp1.setElement(5,5,6666.6666666666666);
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
    public void testGetUnload() throws Exception{
        IMatrix Resp = new IMatrix(6,6);
        Resp.setElement(0,0,16000);
        Resp.setElement(1,1,16000);
        Resp.setElement(2,2,16000);
        Resp.setElement(3,3,6666.6666666666666);
        Resp.setElement(4,4,6666.6666666666666);
        Resp.setElement(5,5,6666.6666666666666);
        Resp.setElement(3,4,6);
        Resp.setElement(3,5,6);
        Resp.setElement(4,3,6);
        Resp.setElement(4,5,6);
        Resp.setElement(5,3,6);
        Resp.setElement(5,4,6);
        assertEquals(Resp,mat.getUnload());
}
}