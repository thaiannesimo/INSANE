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

public class ConcreteCarreiraTest extends TestCase {

    private Material mat; 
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
    protected void setUp(){
        error="BURRO!!!";
        mat = new ConcreteCarreira();
        mat.setMaterialValues("Fc",20.0);
        mat.setMaterialValues("Ft",2.0);
        mat.setMaterialValues("ec",0.002);
        mat.setMaterialValues("et",0.001);
        mat.setMaterialValues("E0",20000.0);
        ep1 = new IMatrix (6,6);
        ep1.setElement(0,0,0.002);
        ep1.setElement(0,1,0.002);
        ep1.setElement(0,2,0.002);
        ep1.setElement(1,0,0.002);
        ep1.setElement(1,1,0.002);
        ep1.setElement(1,2,0.002);
        ep1.setElement(2,0,0.002);
        ep1.setElement(2,1,0.002);
        ep1.setElement(2,2,0.002);
        ep1.setElement(3,3,0.002);
        ep1.setElement(4,4,0.002);
        ep1.setElement(5,5,0.002);
        ep2 = new IMatrix (6,6);
        ep2.setElement(0,0,0.001);
        ep2.setElement(0,1,0.001);
        ep2.setElement(0,2,0.001);
        ep2.setElement(1,0,0.001);
        ep2.setElement(1,1,0.001);
        ep2.setElement(1,2,0.001);
        ep2.setElement(2,0,0.001);
        ep2.setElement(2,1,0.001);
        ep2.setElement(2,2,0.001);
        ep2.setElement(3,3,0.001);
        ep2.setElement(4,4,0.001);
        ep2.setElement(5,5,0.001);
        ep3 = new IMatrix (6,6);
        ep3.setElement(0,0,0.00004);
        ep3.setElement(0,1,0.00004);
        ep3.setElement(0,2,0.00004);
        ep3.setElement(1,0,0.00004);
        ep3.setElement(1,1,0.00004);
        ep3.setElement(1,2,0.00004);
        ep3.setElement(2,0,0.00004);
        ep3.setElement(2,1,0.00004);
        ep3.setElement(2,2,0.00004);
        ep3.setElement(3,3,0.00004);
        ep3.setElement(4,4,0.00004);
        ep3.setElement(5,5,0.00004);
        ep4 = new IMatrix (6,6);
        ep4.setElement(0,0,-0.001);
        ep4.setElement(0,1,-0.001);
        ep4.setElement(0,2,-0.001);
        ep4.setElement(1,0,-0.001);
        ep4.setElement(1,1,-0.001);
        ep4.setElement(1,2,-0.001);
        ep4.setElement(2,0,-0.001);
        ep4.setElement(2,1,-0.001);
        ep4.setElement(2,2,-0.001);
        ep4.setElement(3,3,-0.001);
        ep4.setElement(4,4,-0.001);
        ep4.setElement(5,5,-0.001);
        ep5 = new IMatrix (6,6);
        ep5.setElement(0,0,-0.003);
        ep5.setElement(0,1,-0.003);
        ep5.setElement(0,2,-0.003);
        ep5.setElement(1,0,-0.003);
        ep5.setElement(1,1,-0.003);
        ep5.setElement(1,2,-0.003);
        ep5.setElement(2,0,-0.003);
        ep5.setElement(2,1,-0.003);
        ep5.setElement(2,2,-0.003);
        ep5.setElement(3,3,-0.003);
        ep5.setElement(4,4,-0.003);
        ep5.setElement(5,5,-0.003);
        ep6 = new IMatrix (6,6);
        ep6.setElement(0,0,-0.004);
        ep6.setElement(0,1,-0.004);
        ep6.setElement(0,2,-0.004);
        ep6.setElement(1,0,-0.004);
        ep6.setElement(1,1,-0.004);
        ep6.setElement(1,2,-0.004);
        ep6.setElement(2,0,-0.004);
        ep6.setElement(2,1,-0.004);
        ep6.setElement(2,2,-0.004);
        ep6.setElement(3,3,-0.004);
        ep6.setElement(4,4,-0.004);
        ep6.setElement(5,5,-0.004);
    }

    /*
     * Class under test for IMatrix getPs()
     */
    public void testGetPs0() throws Exception{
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
     * Class under test for IMatrix getPt()
     */
    public void testGetPt0() throws Exception{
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
    
//    /*
//     * Class under test for IMatrix getPs11(1)
//     */
//    public void testGetPs111() {
//       assertEquals(error,978.4221087, mat.getPs11(ep1.getElement(0,0)), 0.0001);
//    }
//    
//    /*
//     * Class under test for IMatrix getPs44(1)
//     */
//    public void testGetPs441() throws Exception{
//       assertEquals(error,8333.3333, mat.getPs44(ep1.getElement(3,3)), 0.0001);
//    }
//    /*
//     * Class under test for IMatrix getPt11(1)
//     */
//    public void testGetPt111() {
//       assertEquals(error,-55.52969, mat.getPt11(ep1.getElement(0,0)), 0.0001);
//    }
//    
//    /*
//     * Class under test for IMatrix getPt44(1)
//     */
//    public void testGetPt441() throws Exception{
//       assertEquals(error,8333.3333, mat.getPt44(ep1.getElement(3,3)), 0.0001);
//    }
    
    /*
     * Class under test for IMatrix getPs(1)
     */
    public void testGetPs1() {
       IMatrix resp1= new IMatrix(6,6);
       resp1.setElement(0,0,978.42211);
       resp1.setElement(1,1,978.42211);
       resp1.setElement(2,2,978.42211);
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
    
    /*
     * Class under test for IMatrix getPt(1)
     */
    public void testGetPt1() {
       IMatrix resp1= new IMatrix(6,6);
       resp1.setElement(0,0,-55.52969);
       resp1.setElement(1,1,-55.52969);
       resp1.setElement(2,2,-55.52969);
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
    
//    /*
//     * Class under test for IMatrix getPs11(2)
//     */
//    public void testGetPs112() {
//       assertEquals(error,2000, mat.getPs11(ep2.getElement(0,0)), 0.0001);
//    }
//    
//    /*
//     * Class under test for IMatrix getPs44(2)
//     */
//    public void testGetPs442() throws Exception{
//       assertEquals(error,8333.3333, mat.getPs44(ep2.getElement(3,3)), 0.0001);
//    }
//    /*
//     * Class under test for IMatrix getPt11(2)
//     */
//    public void testGetPt112() {
//      assertEquals(error,0.0001, mat.getPt11(ep2.getElement(0,0)), 0.00001);
//    }
//    
//    /*
//     * Class under test for IMatrix getPt44(2)
//     */
//    public void testGetPt442() throws Exception{
//       assertEquals(error,8333.3333, mat.getPt44(ep2.getElement(3,3)), 0.0001);
//    }
    
    /*
     * Class under test for IMatrix getPs(2)
     */
    public void testGetPs2() {
       IMatrix resp1= new IMatrix(6,6);
       resp1.setElement(0,0,2000);
       resp1.setElement(1,1,2000);
       resp1.setElement(2,2,2000);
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
    
    /*
     * Class under test for IMatrix getPt(2)
     */
    public void testGetPt2() {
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
       assertEquals(error, resp1.getElement(0,0), mat.getPt(ep2).getElement(0,0),0.00001);
       assertEquals(error, resp1.getElement(1,1), mat.getPt(ep2).getElement(1,1),0.00001);
       assertEquals(error, resp1.getElement(2,2), mat.getPt(ep2).getElement(2,2),0.00001);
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
    
//    /*
//     * Class under test for IMatrix getPs11(3)
//     */
//    public void testGetPs113() {
//       assertEquals(error,15977.58430, mat.getPs11(ep3.getElement(0,0)), 0.0001);
//    }
//    
//    /*
//     * Class under test for IMatrix getPs44(3)
//     */
//    public void testGetPs443() throws Exception{
//       assertEquals(error,8333.3333, mat.getPs44(ep3.getElement(3,3)), 0.0001);
//    }
//    /*
//     * Class under test for IMatrix getPt11(3)
//     */
//    public void testGetPt113() {
//      assertEquals(error,12407.11286, mat.getPt11(ep3.getElement(0,0)), 0.0001);
//    }
//    
//    /*
//     * Class under test for IMatrix getPt44(3)
//     */
//    public void testGetPt443() throws Exception{
//       assertEquals(error,8333.3333, mat.getPt44(ep3.getElement(3,3)), 0.0001);
//    }
    
    /*
     * Class under test for IMatrix getPs(3)
     */
    public void testGetPs3() {
       IMatrix resp1= new IMatrix(6,6);
       resp1.setElement(0,0,15977.58430);
       resp1.setElement(1,1,15977.58430);
       resp1.setElement(2,2,15977.58430);
       resp1.setElement(3,3,8333.3333);
       resp1.setElement(4,4,8333.3333);
       resp1.setElement(5,5,8333.3333);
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
    
    /*
     * Class under test for IMatrix getPt(3)
     */
    public void testGetPt3() {
       IMatrix resp1= new IMatrix(6,6);
       resp1.setElement(0,0,12407.11286);
       resp1.setElement(1,1,12407.11286);
       resp1.setElement(2,2,12407.11286);
       resp1.setElement(3,3,8333.3333);
       resp1.setElement(4,4,8333.3333);
       resp1.setElement(5,5,8333.3333);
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
    
//    /*
//     * Class under test for IMatrix getPs11(4)
//     */
//    public void testGetPs114() {
//       assertEquals(error,16000.0, mat.getPs11(ep4.getElement(0,0)), 0.0001);
//    }
//    
//    /*
//     * Class under test for IMatrix getPs44(4)
//     */
//    public void testGetPs444() throws Exception{
//       assertEquals(error,8333.3333, mat.getPs44(ep4.getElement(3,3)), 0.0001);
//    }
//    /*
//     * Class under test for IMatrix getPt11(4)
//     */
//    public void testGetPt114() {
//      assertEquals(error,9600.0, mat.getPt11(ep4.getElement(0,0)), 0.0001);
//    }
//    
//    /*
//     * Class under test for IMatrix getPt44(4)
//     */
//    public void testGetPt444() throws Exception{
//       assertEquals(error,8333.3333, mat.getPt44(ep4.getElement(3,3)), 0.0001);
//    }
    
    /*
     * Class under test for IMatrix getPs(4)
     */
    public void testGetPs4() {
       IMatrix resp1= new IMatrix(6,6);
       resp1.setElement(0,0,16000.0);
       resp1.setElement(1,1,16000.0);
       resp1.setElement(2,2,16000.0);
       resp1.setElement(3,3,8333.3333);
       resp1.setElement(4,4,8333.3333);
       resp1.setElement(5,5,8333.3333);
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
    
    /*
     * Class under test for IMatrix getPt(4)
     */
    public void testGetPt4() {
       IMatrix resp1= new IMatrix(6,6);
       resp1.setElement(0,0,9600.0);
       resp1.setElement(1,1,9600.0);
       resp1.setElement(2,2,9600.0);
       resp1.setElement(3,3,8333.3333);
       resp1.setElement(4,4,8333.3333);
       resp1.setElement(5,5,8333.3333);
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
    
//    /*
//     * Class under test for IMatrix getPs11(5)
//     */
//    public void testGetPs115() {
//       assertEquals(error,6153.84615, mat.getPs11(ep5.getElement(0,0)), 0.0001);
//    }
//    
//    /*
//     * Class under test for IMatrix getPs44(5)
//     */
//    public void testGetPs445() throws Exception{
//       assertEquals(error,8333.3333, mat.getPs44(ep5.getElement(3,3)), 0.0001);
//    }
//    /*
//     * Class under test for IMatrix getPt11(5)
//     */
//    public void testGetPt115() {
//      assertEquals(error,-2366.86391, mat.getPt11(ep5.getElement(0,0)), 0.0001);
//    }
//    
//    /*
//     * Class under test for IMatrix getPt44(5)
//     */
//    public void testGetPt445() throws Exception{
//       assertEquals(error,8333.3333, mat.getPt44(ep5.getElement(3,3)), 0.0001);
//    }
    
    /*
     * Class under test for IMatrix getPs(5)
     */
    public void testGetPs5() {
       IMatrix resp1= new IMatrix(6,6);
       resp1.setElement(0,0,6153.84615);
       resp1.setElement(1,1,6153.84615);
       resp1.setElement(2,2,6153.84615);
       resp1.setElement(3,3,8333.3333);
       resp1.setElement(4,4,8333.3333);
       resp1.setElement(5,5,8333.3333);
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
    
    /*
     * Class under test for IMatrix getPt(5)
     */
    public void testGetPt5() {
       IMatrix resp1= new IMatrix(6,6);
       resp1.setElement(0,0,-2366.86391);
       resp1.setElement(1,1,-2366.86391);
       resp1.setElement(2,2,-2366.86391);
       resp1.setElement(3,3,8333.3333);
       resp1.setElement(4,4,8333.3333);
       resp1.setElement(5,5,8333.3333);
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
    
//    /*
//     * Class under test for IMatrix getPs11(6)
//     */
//    public void testGetPs116() {
//       assertEquals(error,4000.0, mat.getPs11(ep6.getElement(0,0)), 0);
//    }
//    
//    /*
//     * Class under test for IMatrix getPs44(6)
//     */
//    public void testGetPs446() throws Exception{
//       assertEquals(error,8333.3333, mat.getPs44(ep6.getElement(3,3)), 0.0001);
//    }
//    /*
//     * Class under test for IMatrix getPt11(6)
//     */
//    public void testGetPt116() {
//       assertEquals(error,-2400.0, mat.getPt11(ep6.getElement(0,0)), 0);
//    }
//    
//    /*
//     * Class under test for IMatrix getPt44(6)
//     */
//    public void testGetPt446() throws Exception{
//       assertEquals(error,8333.3333, mat.getPt44(ep6.getElement(3,3)), 0.0001);
//    }
    
    /*
     * Class under test for IMatrix getPs(6)
     */
    public void testGetPs6() {
       IMatrix resp1= new IMatrix(6,6);
       resp1.setElement(0,0,4000.0);
       resp1.setElement(1,1,4000.0);
       resp1.setElement(2,2,4000.0);
       resp1.setElement(3,3,8333.3333);
       resp1.setElement(4,4,8333.3333);
       resp1.setElement(5,5,8333.3333);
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
    
    /*
     * Class under test for IMatrix getPt(6)
     */
    public void testGetPt6() {
       IMatrix resp1= new IMatrix(6,6);
       resp1.setElement(0,0,-2400.0);
       resp1.setElement(1,1,-2400.0);
       resp1.setElement(2,2,-2400.0);
       resp1.setElement(3,3,8333.3333);
       resp1.setElement(4,4,8333.3333);
       resp1.setElement(5,5,8333.3333);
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
    
    /*
     * Class under test for IMatrix getUnload()
     */
    public void testGetUnload() throws Exception{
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
