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

/** A class testing LinearElasticIsotropic
 * @author CENOURA!!!
 * @since 10/06/2005
 */
public class LinearElasticIsotropicTest extends TestCase {

    /**
     * @param testName
     */
//    public LinearElasticIsotropicTest(String testName) {
//        super(testName);
//        // TODO Auto-generated constructor stub
//    }
    
    private Material mat; 
    private IMatrix ep; 
    
    /*
	 * @see TestCase#setUp()
	 */
    public void setUp(){
    mat = new LinearElasticIsotropic(100,5,.2);
    ep = new IMatrix (3,3);
    ep.setElement(0,0,0.1);
    ep.setElement(0,1,0.1);
    ep.setElement(0,2,0.1);
    ep.setElement(1,0,0.1);
    ep.setElement(1,1,0.1);
    ep.setElement(1,2,0.1);
    ep.setElement(2,0,0.1);
    ep.setElement(2,1,0.1);
    ep.setElement(2,2,0.1);
    }
   
    /*
     * Class under test for IMatrix getPs()
     */
    public void testGetPs0() throws Exception{
        IMatrix Ps0 = new IMatrix(6,6);
        Ps0.setZero();
        Ps0.setElement(0,0,100);
        Ps0.setElement(0,1,.2);
        Ps0.setElement(0,2,.2);
        Ps0.setElement(1,0,.2);
        Ps0.setElement(1,1,100);
        Ps0.setElement(1,2,.2);
        Ps0.setElement(2,0,.2);
        Ps0.setElement(2,1,.2);
        Ps0.setElement(2,2,100);
        Ps0.setElement(3,3,5);
        Ps0.setElement(3,4,1);
        Ps0.setElement(3,5,1);
        Ps0.setElement(4,3,1);
        Ps0.setElement(4,4,5);
        Ps0.setElement(4,5,1);
        Ps0.setElement(5,3,1);
        Ps0.setElement(5,4,1);
        Ps0.setElement(5,5,5);
        assertEquals(Ps0, mat.getPs());
    }
    
    /*
     * Class under test for IMatrix getPt()
     */
    public void testGetPt0() throws Exception{
    	   IMatrix Pt0 = new IMatrix(6,6);
           Pt0.setZero();
           Pt0.setElement(0,0,100);
           Pt0.setElement(0,1,.2);
           Pt0.setElement(0,2,.2);
           Pt0.setElement(1,0,.2);
           Pt0.setElement(1,1,100);
           Pt0.setElement(1,2,.2);
           Pt0.setElement(2,0,.2);
           Pt0.setElement(2,1,.2);
           Pt0.setElement(2,2,100);
           Pt0.setElement(3,3,5);
           Pt0.setElement(3,4,1);
           Pt0.setElement(3,5,1);
           Pt0.setElement(4,3,1);
           Pt0.setElement(4,4,5);
           Pt0.setElement(4,5,1);
           Pt0.setElement(5,3,1);
           Pt0.setElement(5,4,1);
           Pt0.setElement(5,5,5);
           assertEquals(Pt0, mat.getPt());
    }
    
    /*
     * Class under test for IMatrix getPs(e positiva)
     */
    public void testGetPsPositiva() throws Exception{
    	   IMatrix Ps = new IMatrix(6,6);
           Ps.setZero();
           Ps.setElement(0,0,100);
           Ps.setElement(0,1,.2);
           Ps.setElement(0,2,.2);
           Ps.setElement(1,0,.2);
           Ps.setElement(1,1,100);
           Ps.setElement(1,2,.2);
           Ps.setElement(2,0,.2);
           Ps.setElement(2,1,.2);
           Ps.setElement(2,2,100);
           Ps.setElement(3,3,5);
           Ps.setElement(3,4,1);
           Ps.setElement(3,5,1);
           Ps.setElement(4,3,1);
           Ps.setElement(4,4,5);
           Ps.setElement(4,5,1);
           Ps.setElement(5,3,1);
           Ps.setElement(5,4,1);
           Ps.setElement(5,5,5);
           assertEquals(Ps, mat.getPs(ep));
    }
    
    /*
     * Class under test for IMatrix getPs(e negativa)
     */
    public void testGetPsNegativa() throws Exception{
    	IMatrix Ps = new IMatrix(6,6);
        Ps.setZero();
        Ps.setElement(0,0,100);
        Ps.setElement(0,1,.2);
        Ps.setElement(0,2,.2);
        Ps.setElement(1,0,.2);
        Ps.setElement(1,1,100);
        Ps.setElement(1,2,.2);
        Ps.setElement(2,0,.2);
        Ps.setElement(2,1,.2);
        Ps.setElement(2,2,100);
        Ps.setElement(3,3,5);
        Ps.setElement(3,4,1);
        Ps.setElement(3,5,1);
        Ps.setElement(4,3,1);
        Ps.setElement(4,4,5);
        Ps.setElement(4,5,1);
        Ps.setElement(5,3,1);
        Ps.setElement(5,4,1);
        Ps.setElement(5,5,5);
        assertEquals(Ps, mat.getPs(ep));
    }
    
    /*
     * Class under test for IMatrix getPt(e positiva)
     */
    public void testGetPtPositiva() throws Exception{
    	IMatrix Ps = new IMatrix(6,6);
        Ps.setZero();
        Ps.setElement(0,0,100);
        Ps.setElement(0,1,.2);
        Ps.setElement(0,2,.2);
        Ps.setElement(1,0,.2);
        Ps.setElement(1,1,100);
        Ps.setElement(1,2,.2);
        Ps.setElement(2,0,.2);
        Ps.setElement(2,1,.2);
        Ps.setElement(2,2,100);
        Ps.setElement(3,3,5);
        Ps.setElement(3,4,1);
        Ps.setElement(3,5,1);
        Ps.setElement(4,3,1);
        Ps.setElement(4,4,5);
        Ps.setElement(4,5,1);
        Ps.setElement(5,3,1);
        Ps.setElement(5,4,1);
        Ps.setElement(5,5,5);
        assertEquals(Ps, mat.getPs(ep));
    }
    
    /*
     * Class under test for IMatrix getPt(e negativa)
     */
    public void testGetPtNegativa() throws Exception{
        IMatrix Ps = new IMatrix(6,6);
        Ps.setZero();
        Ps.setElement(0,0,100);
        Ps.setElement(0,1,.2);
        Ps.setElement(0,2,.2);
        Ps.setElement(1,0,.2);
        Ps.setElement(1,1,100);
        Ps.setElement(1,2,.2);
        Ps.setElement(2,0,.2);
        Ps.setElement(2,1,.2);
        Ps.setElement(2,2,100);
        Ps.setElement(3,3,5);
        Ps.setElement(3,4,1);
        Ps.setElement(3,5,1);
        Ps.setElement(4,3,1);
        Ps.setElement(4,4,5);
        Ps.setElement(4,5,1);
        Ps.setElement(5,3,1);
        Ps.setElement(5,4,1);
        Ps.setElement(5,5,5);
        ep.negate();
        assertEquals(Ps, mat.getPt(ep));
    }
    
    /*
     * Class under test for IMatrix getUnload()
     */
    public void testGetUnload() throws Exception{
    	IMatrix Ps = new IMatrix(6,6);
        Ps.setZero();
        Ps.setElement(0,0,100);
        Ps.setElement(1,1,100);
        Ps.setElement(2,2,100);
        Ps.setElement(3,3,5);
        Ps.setElement(3,4,1);
        Ps.setElement(3,5,1);
        Ps.setElement(4,3,1);
        Ps.setElement(4,4,5);
        Ps.setElement(4,5,1);
        Ps.setElement(5,3,1);
        Ps.setElement(5,4,1);
        Ps.setElement(5,5,5);
        assertEquals(Ps, mat.getUnload());
    }
}
