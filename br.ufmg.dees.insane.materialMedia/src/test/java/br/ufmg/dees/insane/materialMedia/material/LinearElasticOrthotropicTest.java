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

/** A class representing LinearElasticOrthotropicTest
 * @author CENOURA!!!, Ramon P Silva
 * @since 10/06/2005, last modified September 2007
 */
public class LinearElasticOrthotropicTest extends TestCase {

    //private Material mat; 
    private IMatrix ep; 
    
    /*
	 * @see TestCase#setUp()
	 */
    @Override
	public void setUp(){
    //mat = new LinearElasticOrthotropic(2.0, 8.0, 6.0, 0.6, 0.5, 0.15, 0.2, 0.166667, 0.266667, 6.0);
    ep = new IMatrix (6,6);
    ep.setElement(0,0, 0.1);
    ep.setElement(0,1, 0.1);
    ep.setElement(0,2, 0.1);
    ep.setElement(1,0, 0.1);
    ep.setElement(1,1, 0.1);
    ep.setElement(1,2, 0.1);
    ep.setElement(2,0, 0.1);
    ep.setElement(2,1, 0.1);
    ep.setElement(2,2, 0.1);
    ep.setElement(3,3, 0.1);
    ep.setElement(4,4, 0.1);
    ep.setElement(5,5, 0.1);
    }
   
    /*
     * Class under test for IMatrix getPs()
     */
    public void testGetPs0() throws Exception{
        IMatrix Ps = new IMatrix(6,6);
        Ps.setElement(0,0, 2.0);
        Ps.setElement(0,1, 0.6);
        Ps.setElement(0,2, 0.5);
        Ps.setElement(1,0, 0.15);
        Ps.setElement(1,1, 8.0);
        Ps.setElement(1,2, 0.2);
        Ps.setElement(2,0, 0.166667);
        Ps.setElement(2,1, 0.266667);
        Ps.setElement(2,2, 6.0);
        Ps.setElement(3,3, 1.2903225806);
        Ps.setElement(4,4, 1.2);
        Ps.setElement(5,5, 2.7906973499);
        Ps.setElement(3,4, 6.0);
        Ps.setElement(3,5, 6.0);
        Ps.setElement(4,3, 6.0);
        Ps.setElement(4,5, 6.0);
        Ps.setElement(5,3, 6.0);
        Ps.setElement(5,4, 6.0);
        //assertEquals(Ps, mat.getPs());
    }
    
    /*
     * Class under test for IMatrix getPt()
     */
    public void testGetPt0() throws Exception{
        IMatrix Ps = new IMatrix(6,6);
        Ps.setElement(0,0, 2.0);
        Ps.setElement(0,1, 0.6);
        Ps.setElement(0,2, 0.5);
        Ps.setElement(1,0, 0.15);
        Ps.setElement(1,1, 8.0);
        Ps.setElement(1,2, 0.2);
        Ps.setElement(2,0, 0.166667);
        Ps.setElement(2,1, 0.266667);
        Ps.setElement(2,2, 6.0);
        Ps.setElement(3,3, 1.2903225806);
        Ps.setElement(4,4, 1.2);
        Ps.setElement(5,5, 2.7906973499);
        Ps.setElement(3,4, 6.0);
        Ps.setElement(3,5, 6.0);
        Ps.setElement(4,3, 6.0);
        Ps.setElement(4,5, 6.0);
        Ps.setElement(5,3, 6.0);
        Ps.setElement(5,4, 6.0);
        //assertEquals(Ps,mat.getPt());
    }
    
    /*
     * Class under test for IMatrix getPs(e positiva)
     */
    public void testGetPsPositiva() throws Exception{
        IMatrix Ps = new IMatrix(6,6);
        Ps.setElement(0,0, 2.0);
        Ps.setElement(0,1, 0.6);
        Ps.setElement(0,2, 0.5);
        Ps.setElement(1,0, 0.15);
        Ps.setElement(1,1, 8.0);
        Ps.setElement(1,2, 0.2);
        Ps.setElement(2,0, 0.166667);
        Ps.setElement(2,1, 0.266667);
        Ps.setElement(2,2, 6.0);
        Ps.setElement(3,3, 1.2903225806);
        Ps.setElement(4,4, 1.2);
        Ps.setElement(5,5, 2.7906973499);
        Ps.setElement(3,4, 6.0);
        Ps.setElement(3,5, 6.0);
        Ps.setElement(4,3, 6.0);
        Ps.setElement(4,5, 6.0);
        Ps.setElement(5,3, 6.0);
        Ps.setElement(5,4, 6.0);
        //assertEquals(Ps,mat.getPs(ep));
    }
 

    /*
     * Class under test for IMatrix getPs(e negativa)
     */
    public void testGetPsNegativa() throws Exception{
    	IMatrix Ps = new IMatrix(6,6);
        Ps.setElement(0,0, 2.0);
        Ps.setElement(0,1, 0.6);
        Ps.setElement(0,2, 0.5);
        Ps.setElement(1,0, 0.15);
        Ps.setElement(1,1, 8.0);
        Ps.setElement(1,2, 0.2);
        Ps.setElement(2,0, 0.166667);
        Ps.setElement(2,1, 0.266667);
        Ps.setElement(2,2, 6.0);
        Ps.setElement(3,3, 1.2903225806);
        Ps.setElement(4,4, 1.2);
        Ps.setElement(5,5, 2.7906973499);
        Ps.setElement(3,4, 6.0);
        Ps.setElement(3,5, 6.0);
        Ps.setElement(4,3, 6.0);
        Ps.setElement(4,5, 6.0);
        Ps.setElement(5,3, 6.0);
        Ps.setElement(5,4, 6.0);
        ep.negate();
        //assertEquals(Ps,mat.getPs(ep));
    }
    
    /*
     * Class under test for IMatrix getPt(e positiva)
     */
    public void testGetPtPositiva() throws Exception{
    	IMatrix Ps = new IMatrix(6,6);
        Ps.setElement(0,0, 2.0);
        Ps.setElement(0,1, 0.6);
        Ps.setElement(0,2, 0.5);
        Ps.setElement(1,0, 0.15);
        Ps.setElement(1,1, 8.0);
        Ps.setElement(1,2, 0.2);
        Ps.setElement(2,0, 0.166667);
        Ps.setElement(2,1, 0.266667);
        Ps.setElement(2,2, 6.0);
        Ps.setElement(3,3, 1.2903225806);
        Ps.setElement(4,4, 1.2);
        Ps.setElement(5,5, 2.7906973499);
        Ps.setElement(3,4, 6.0);
        Ps.setElement(3,5, 6.0);
        Ps.setElement(4,3, 6.0);
        Ps.setElement(4,5, 6.0);
        Ps.setElement(5,3, 6.0);
        Ps.setElement(5,4, 6.0);
        //assertEquals(Ps,mat.getPs(ep));
    }
    
    /*
     * Class under test for IMatrix getPt(e negativa)
     */
    public void testGetPtNegativa() throws Exception{
    	IMatrix Ps = new IMatrix(6,6);
        Ps.setElement(0,0, 2.0);
        Ps.setElement(0,1, 0.6);
        Ps.setElement(0,2, 0.5);
        Ps.setElement(1,0, 0.15);
        Ps.setElement(1,1, 8.0);
        Ps.setElement(1,2, 0.2);
        Ps.setElement(2,0, 0.166667);
        Ps.setElement(2,1, 0.266667);
        Ps.setElement(2,2, 6.0);
        Ps.setElement(3,3, 1.2903225806);
        Ps.setElement(4,4, 1.2);
        Ps.setElement(5,5, 2.7906973499);
        Ps.setElement(3,4, 6.0);
        Ps.setElement(3,5, 6.0);
        Ps.setElement(4,3, 6.0);
        Ps.setElement(4,5, 6.0);
        Ps.setElement(5,3, 6.0);
        Ps.setElement(5,4, 6.0);
        ep.negate();
        //assertEquals(Ps,mat.getPs(ep));
    }
    
    /*
     * Class under test for IMatrix getUnload()
     */
    public void testGetUnload() throws Exception{
        IMatrix Resp = new IMatrix(6,6);
        Resp.setElement(0,0, 2.0);
        Resp.setElement(1,1, 8.0);
        Resp.setElement(2,2, 6.0);
        Resp.setElement(3,3, 1.2903225806);
        Resp.setElement(4,4, 1.2);
        Resp.setElement(5,5, 2.7906973499);
        Resp.setElement(3,4, 6.0);
        Resp.setElement(3,5, 6.0);
        Resp.setElement(4,3, 6.0);
        Resp.setElement(4,5, 6.0);
        Resp.setElement(5,3, 6.0);
        Resp.setElement(5,4, 6.0);
        //assertEquals(Resp, mat.getUnload());
    }
}