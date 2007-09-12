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

/** A class representing LinearPlasticIsotropicTest
 * @author CENOURA!!!
 * @since 16/06/2005
 */
public class LinearPlasticIsotropicTest extends TestCase {

	private Material mat; 
    private IMatrix ep; 

	/*
	 * @see TestCase#setUp()
	 */
	protected void setUp() {
		  mat = new LinearPlasticIsotropic(10,5,.2,5,6);
	}

	/*
     * Class under test for IMatrix getPs()
     */
    public void testGetPs0() throws Exception{
        IMatrix Ps = new IMatrix(6,6);
        Ps.setElement(0,0,10);
        Ps.setElement(0,1,.2);
        Ps.setElement(0,2,.2);
        Ps.setElement(1,0,.2);
        Ps.setElement(1,1,10);
        Ps.setElement(1,2,.2);
        Ps.setElement(2,0,.2);
        Ps.setElement(2,1,.2);
        Ps.setElement(2,2,10);
        Ps.setElement(3,3,5);
        Ps.setElement(4,4,5);
        Ps.setElement(5,5,5);
        Ps.setElement(3,4,6);
        Ps.setElement(3,5,6);
        Ps.setElement(4,3,6);
        Ps.setElement(4,5,6);
        Ps.setElement(5,3,6);
        Ps.setElement(5,4,6);
        assertEquals(mat.getPs(),Ps);
    }
    
    /*
     * Class under test for IMatrix getPt()
     */
    public void testGetPt0() throws Exception{
        IMatrix Ps = new IMatrix(6,6);
        Ps.setElement(0,0,10);
        Ps.setElement(0,1,.2);
        Ps.setElement(0,2,.2);
        Ps.setElement(1,0,.2);
        Ps.setElement(1,1,10);
        Ps.setElement(1,2,.2);
        Ps.setElement(2,0,.2);
        Ps.setElement(2,1,.2);
        Ps.setElement(2,2,10);
        Ps.setElement(3,3,5);
        Ps.setElement(4,4,5);
        Ps.setElement(5,5,5);
        Ps.setElement(3,4,6);
        Ps.setElement(3,5,6);
        Ps.setElement(4,3,6);
        Ps.setElement(4,5,6);
        Ps.setElement(5,3,6);
        Ps.setElement(5,4,6);
        assertEquals(mat.getPt(),Ps);
    }
	
	/*
	 * Class under test for IMatrix getPs(e < lim)
	 */
	public void testGetPsPosLin() throws Exception {
		ep = new IMatrix (6,6);
	    ep.setElement(0,0,0.1);
	    ep.setElement(0,1,0.1);
	    ep.setElement(0,2,0.1);
	    ep.setElement(1,0,0.1);
	    ep.setElement(1,1,0.1);
	    ep.setElement(1,2,0.1);
	    ep.setElement(2,0,0.1);
	    ep.setElement(2,1,0.1);
	    ep.setElement(2,2,0.1);
	    ep.setElement(3,3,0.1);
	    ep.setElement(4,4,0.1);
	    ep.setElement(5,5,0.1);
	    IMatrix Ps = new IMatrix(6,6);
        Ps.setElement(0,0,10);
        Ps.setElement(0,1,.2);
        Ps.setElement(0,2,.2);
        Ps.setElement(1,0,.2);
        Ps.setElement(1,1,10);
        Ps.setElement(1,2,.2);
        Ps.setElement(2,0,.2);
        Ps.setElement(2,1,.2);
        Ps.setElement(2,2,10);
        Ps.setElement(3,3,5);
        Ps.setElement(4,4,5);
        Ps.setElement(5,5,5);
        Ps.setElement(3,4,6);
        Ps.setElement(3,5,6);
        Ps.setElement(4,3,6);
        Ps.setElement(4,5,6);
        Ps.setElement(5,3,6);
        Ps.setElement(5,4,6);;
        assertEquals(mat.getPs(ep),Ps);
	}

	/*
	 * Class under test for IMatrix getPs(e > lim)
	 */
	public void testGetPsPosConst() throws Exception {
		ep = new IMatrix (6,6);
	    ep.setElement(0,0,1);
	    ep.setElement(0,1,1);
	    ep.setElement(0,2,1);
	    ep.setElement(1,0,1);
	    ep.setElement(1,1,1);
	    ep.setElement(1,2,1);
	    ep.setElement(2,0,1);
	    ep.setElement(2,1,1);
	    ep.setElement(2,2,1);
	    ep.setElement(3,3,1);
	    ep.setElement(4,4,1);
	    ep.setElement(5,5,1);
	    IMatrix Ps = new IMatrix(6,6);
        Ps.setElement(0,0,5);
        Ps.setElement(0,1,.2);
        Ps.setElement(0,2,.2);
        Ps.setElement(1,0,.2);
        Ps.setElement(1,1,5);
        Ps.setElement(1,2,.2);
        Ps.setElement(2,0,.2);
        Ps.setElement(2,1,.2);
        Ps.setElement(2,2,5);
        Ps.setElement(3,3,5);
        Ps.setElement(4,4,5);
        Ps.setElement(5,5,5);
        Ps.setElement(3,4,6);
        Ps.setElement(3,5,6);
        Ps.setElement(4,3,6);
        Ps.setElement(4,5,6);
        Ps.setElement(5,3,6);
        Ps.setElement(5,4,6);
        assertEquals(mat.getPs(ep),Ps);
	}

	/*
	 * Class under test for IMatrix getPs(e < lim)
	 */
	public void testGetPsNegLin() throws Exception {
		ep = new IMatrix (6,6);
	    ep.setElement(0,0,0.1);
	    ep.setElement(0,1,0.1);
	    ep.setElement(0,2,0.1);
	    ep.setElement(1,0,0.1);
	    ep.setElement(1,1,0.1);
	    ep.setElement(1,2,0.1);
	    ep.setElement(2,0,0.1);
	    ep.setElement(2,1,0.1);
	    ep.setElement(2,2,0.1);
	    ep.setElement(3,3,0.1);
	    ep.setElement(4,4,0.1);
	    ep.setElement(5,5,0.1);
	    ep.negate();
	    IMatrix Ps = new IMatrix(6,6);
        Ps.setElement(0,0,10);
        Ps.setElement(0,1,.2);
        Ps.setElement(0,2,.2);
        Ps.setElement(1,0,.2);
        Ps.setElement(1,1,10);
        Ps.setElement(1,2,.2);
        Ps.setElement(2,0,.2);
        Ps.setElement(2,1,.2);
        Ps.setElement(2,2,10);
        Ps.setElement(3,3,5);
        Ps.setElement(4,4,5);
        Ps.setElement(5,5,5);
        Ps.setElement(3,4,6);
        Ps.setElement(3,5,6);
        Ps.setElement(4,3,6);
        Ps.setElement(4,5,6);
        Ps.setElement(5,3,6);
        Ps.setElement(5,4,6);
        assertEquals(mat.getPs(ep),Ps);
	}

	/*
	 * Class under test for IMatrix getPs(e > lim)
	 */
	public void testGetPsNegConst() throws Exception {
		ep = new IMatrix (6,6);
	    ep.setElement(0,0,1);
	    ep.setElement(0,1,1);
	    ep.setElement(0,2,1);
	    ep.setElement(1,0,1);
	    ep.setElement(1,1,1);
	    ep.setElement(1,2,1);
	    ep.setElement(2,0,1);
	    ep.setElement(2,1,1);
	    ep.setElement(2,2,1);
	    ep.setElement(3,3,1);
	    ep.setElement(4,4,1);
	    ep.setElement(5,5,1);
	    ep.negate();
	    IMatrix Ps = new IMatrix(6,6);
        Ps.setElement(0,0,5);
        Ps.setElement(0,1,.2);
        Ps.setElement(0,2,.2);
        Ps.setElement(1,0,.2);
        Ps.setElement(1,1,5);
        Ps.setElement(1,2,.2);
        Ps.setElement(2,0,.2);
        Ps.setElement(2,1,.2);
        Ps.setElement(2,2,5);
        Ps.setElement(3,3,5);
        Ps.setElement(4,4,5);
        Ps.setElement(5,5,5);
        Ps.setElement(3,4,6);
        Ps.setElement(3,5,6);
        Ps.setElement(4,3,6);
        Ps.setElement(4,5,6);
        Ps.setElement(5,3,6);
        Ps.setElement(5,4,6);
        assertEquals(mat.getPs(ep),Ps);
	}

	/*
	 * Class under test for IMatrix getPs(e < lim)
	 */
	public void testGetPtPosLin() throws Exception {
		ep = new IMatrix (6,6);
	    ep.setElement(0,0,0.1);
	    ep.setElement(0,1,0.1);
	    ep.setElement(0,2,0.1);
	    ep.setElement(1,0,0.1);
	    ep.setElement(1,1,0.1);
	    ep.setElement(1,2,0.1);
	    ep.setElement(2,0,0.1);
	    ep.setElement(2,1,0.1);
	    ep.setElement(2,2,0.1);
	    ep.setElement(3,3,0.1);
	    ep.setElement(4,4,0.1);
	    ep.setElement(5,5,0.1);
	    IMatrix Ps = new IMatrix(6,6);
        Ps.setElement(0,0,10);
        Ps.setElement(0,1,.2);
        Ps.setElement(0,2,.2);
        Ps.setElement(1,0,.2);
        Ps.setElement(1,1,10);
        Ps.setElement(1,2,.2);
        Ps.setElement(2,0,.2);
        Ps.setElement(2,1,.2);
        Ps.setElement(2,2,10);
        Ps.setElement(3,3,5);
        Ps.setElement(4,4,5);
        Ps.setElement(5,5,5);
        Ps.setElement(3,4,6);
        Ps.setElement(3,5,6);
        Ps.setElement(4,3,6);
        Ps.setElement(4,5,6);
        Ps.setElement(5,3,6);
        Ps.setElement(5,4,6);
        assertEquals(mat.getPt(ep),Ps);
	}

	/*
	 * Class under test for IMatrix getPs(e > lim)
	 */
	public void testGetPtPosConst()throws Exception {
		ep = new IMatrix (6,6);
	    ep.setElement(0,0,1);
	    ep.setElement(0,1,1);
	    ep.setElement(0,2,1);
	    ep.setElement(1,0,1);
	    ep.setElement(1,1,1);
	    ep.setElement(1,2,1);
	    ep.setElement(2,0,1);
	    ep.setElement(2,1,1);
	    ep.setElement(2,2,1);
	    ep.setElement(3,3,1);
	    ep.setElement(4,4,1);
	    ep.setElement(5,5,1);
	    IMatrix Ps = new IMatrix(6,6);
        Ps.setElement(0,0,0.0001);
        Ps.setElement(0,1,.2);
        Ps.setElement(0,2,.2);
        Ps.setElement(1,0,.2);
        Ps.setElement(1,1,0.0001);
        Ps.setElement(1,2,.2);
        Ps.setElement(2,0,.2);
        Ps.setElement(2,1,.2);
        Ps.setElement(2,2,0.0001);
        Ps.setElement(3,3,5);
        Ps.setElement(4,4,5);
        Ps.setElement(5,5,5);
        Ps.setElement(3,4,6);
        Ps.setElement(3,5,6);
        Ps.setElement(4,3,6);
        Ps.setElement(4,5,6);
        Ps.setElement(5,3,6);
        Ps.setElement(5,4,6);
        assertEquals(mat.getPt(ep),Ps);
	}

	/*
	 * Class under test for IMatrix getPs(e < lim)
	 */
	public void testGetPtNegLin() throws Exception {
		ep = new IMatrix (6,6);
	    ep.setElement(0,0,0.1);
	    ep.setElement(0,1,0.1);
	    ep.setElement(0,2,0.1);
	    ep.setElement(1,0,0.1);
	    ep.setElement(1,1,0.1);
	    ep.setElement(1,2,0.1);
	    ep.setElement(2,0,0.1);
	    ep.setElement(2,1,0.1);
	    ep.setElement(2,2,0.1);
	    ep.setElement(3,3,0.1);
	    ep.setElement(4,4,0.1);
	    ep.setElement(5,5,0.1);
	    ep.negate();
	    IMatrix Ps = new IMatrix(6,6);
        Ps.setElement(0,0,10);
        Ps.setElement(0,1,.2);
        Ps.setElement(0,2,.2);
        Ps.setElement(1,0,.2);
        Ps.setElement(1,1,10);
        Ps.setElement(1,2,.2);
        Ps.setElement(2,0,.2);
        Ps.setElement(2,1,.2);
        Ps.setElement(2,2,10);
        Ps.setElement(3,3,5);
        Ps.setElement(4,4,5);
        Ps.setElement(5,5,5);
        Ps.setElement(3,4,6);
        Ps.setElement(3,5,6);
        Ps.setElement(4,3,6);
        Ps.setElement(4,5,6);
        Ps.setElement(5,3,6);
        Ps.setElement(5,4,6);
        assertEquals(mat.getPt(ep),Ps);
	}

	/*
	 * Class under test for IMatrix getPs(e > lim)
	 */
	public void testGetPtNegConst()throws Exception {
		ep = new IMatrix (6,6);
	    ep.setElement(0,0,1);
	    ep.setElement(0,1,1);
	    ep.setElement(0,2,1);
	    ep.setElement(1,0,1);
	    ep.setElement(1,1,1);
	    ep.setElement(1,2,1);
	    ep.setElement(2,0,1);
	    ep.setElement(2,1,1);
	    ep.setElement(2,2,1);
	    ep.setElement(3,3,1);
	    ep.setElement(4,4,1);
	    ep.setElement(5,5,1);
	    ep.negate();
	    IMatrix Ps = new IMatrix(6,6);
        Ps.setElement(0,0,0.0001);
        Ps.setElement(0,1,.2);
        Ps.setElement(0,2,.2);
        Ps.setElement(1,0,.2);
        Ps.setElement(1,1,0.0001);
        Ps.setElement(1,2,.2);
        Ps.setElement(2,0,.2);
        Ps.setElement(2,1,.2);
        Ps.setElement(2,2,0.0001);
        Ps.setElement(3,3,5);
        Ps.setElement(4,4,5);
        Ps.setElement(5,5,5);
        Ps.setElement(3,4,6);
        Ps.setElement(3,5,6);
        Ps.setElement(4,3,6);
        Ps.setElement(4,5,6);
        Ps.setElement(5,3,6);
        Ps.setElement(5,4,6);
        assertEquals(mat.getPt(ep),Ps);
	}
	
	 /*
     * Class under test for IMatrix getUnload()
     */
    public void testGetUnload() throws Exception{
        IMatrix Resp = new IMatrix(6,6);
        Resp.setElement(0,0,10);
        Resp.setElement(1,1,10);
        Resp.setElement(2,2,10);
        Resp.setElement(3,3,5);
        Resp.setElement(4,4,5);
        Resp.setElement(5,5,5);
        Resp.setElement(3,4,6);
        Resp.setElement(3,5,6);
        Resp.setElement(4,3,6);
        Resp.setElement(4,5,6);
        Resp.setElement(5,3,6);
        Resp.setElement(5,4,6);
        assertEquals(Resp, mat.getUnload());
    }
}