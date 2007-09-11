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

public class CarreiraIngraffeaTest extends TestCase {

    private Material mat; 
    private String error;
    private IMatrix ep;
    
    /*
     * @see TestCase#setUp()
     */
    protected void setUp() throws Exception {
        mat = new CarreiraIngraffea();
        mat.setMaterialValues("E0",20000.0);
        mat.setMaterialValues("EpsilonC",0.002);
        mat.setMaterialValues("POISSON",0.2);
        mat.setMaterialValues("BETA",0.05);
        mat.setMaterialValues("Fc",20.0);
        mat.setMaterialValues("Ft",2.0);
        mat.setMaterialValues("gf",0.04);
        
        // Deformation tensor
        ep = new IMatrix (6,6);
        ep.setElement(0,0,-0.002);
        ep.setElement(0,1,0.000);
        ep.setElement(0,2,0.000);
        ep.setElement(1,0,0.000);
        ep.setElement(1,1,0.001);
        ep.setElement(1,2,0.000);
        ep.setElement(2,0,0.000);
        ep.setElement(2,1,0.000);
        ep.setElement(2,2,0.4);
        ep.setElement(3,3,0.000);
        ep.setElement(4,4,0.000);
        ep.setElement(5,5,0.000);
    }
    
    /*
     * Class under test for IMatrix getPt()
     */
    
    public void testGetPt() throws Exception{
    	IMatrix resp= new IMatrix(6,6);
    	resp.setElement(0,0,20000.0);
    	resp.setElement(1,1,20000.0);
    	resp.setElement(2,2,20000.0);
    	resp.setElement(3,3,8333.333);
    	resp.setElement(4,4,8333.333);
    	resp.setElement(5,5,8333.333);
    	resp.setElement(0,1,0.2);
    	resp.setElement(0,2,0.2);
    	resp.setElement(1,2,0.2);
    	resp.setElement(1,0,0.2);
    	resp.setElement(2,0,0.2);
    	resp.setElement(2,1,0.2);
    	for (int i = 0; i < 6; i++) {
			for (int j = 0; j < 6; j++) {
				assertEquals(error, resp.getElement(i, j), mat.getPt().getElement(i, j), 0.001);
			}
		}
    }
    /*
     * Class under test for IMatrix getPs()
     */
    
    public void testGetPs() throws Exception{
    	IMatrix resp= new IMatrix(6,6);
    	resp.setElement(0,0,20000.0);
    	resp.setElement(1,1,20000.0);
    	resp.setElement(2,2,20000.0);
    	resp.setElement(3,3,8333.333);
    	resp.setElement(4,4,8333.333);
    	resp.setElement(5,5,8333.333);
    	resp.setElement(0,1,0.2);
    	resp.setElement(0,2,0.2);
    	resp.setElement(1,2,0.2);
    	resp.setElement(1,0,0.2);
    	resp.setElement(2,0,0.2);
    	resp.setElement(2,1,0.2);
    	for (int i = 0; i < 6; i++) {
			for (int j = 0; j < 6; j++) {
				assertEquals(error, resp.getElement(i, j), mat.getPs().getElement(i, j), 0.001);
			}
		}
    }
    /*
     * Class under test for IMatrix getPt(ep1)
     */
    
    public void testGetPt2() {
        IMatrix resp= new IMatrix(6,6);
        resp.setElement(0,0,20000.0);
        resp.setElement(1,1,50.0);
        resp.setElement(2,2,50.0);
        resp.setElement(3,3,8333.333);
        resp.setElement(4,4,8333.333);
        resp.setElement(5,5,8333.333);
        resp.setElement(0,1,0.2);
        resp.setElement(0,2,0.2);
        resp.setElement(1,2,0.2);
        resp.setElement(1,0,0.2);
        resp.setElement(2,0,0.2);
        resp.setElement(2,1,0.2);
        for (int i = 0; i < 6; i++) {
			for (int j = 0; j < 6; j++) {
				assertEquals(error, resp.getElement(i, j), mat.getPt(this.ep).getElement(i, j), 0.001);
			}
		}
     }
    
    /*
     * Class under test for IMatrix getPs(ep1)
     */
    
    public void testGetPs2() {
        IMatrix resp= new IMatrix(6,6);
        resp.setElement(0,0,20000.0);
        resp.setElement(1,1,0.09559);
        resp.setElement(2,2,5.178e-13);
        resp.setElement(3,3,8333.333);
        resp.setElement(4,4,8333.333);
        resp.setElement(5,5,8333.333);
        resp.setElement(0,1,0.2);
        resp.setElement(0,2,0.2);
        resp.setElement(1,2,0.2);
        resp.setElement(1,0,0.2);
        resp.setElement(2,0,0.2);
        resp.setElement(2,1,0.2);
        for (int i = 0; i < 6; i++) {
			for (int j = 0; j < 6; j++) {
				assertEquals(error, resp.getElement(i, j), mat.getPs(this.ep).getElement(i, j), 0.001);
			}
		}
     }
    
}
