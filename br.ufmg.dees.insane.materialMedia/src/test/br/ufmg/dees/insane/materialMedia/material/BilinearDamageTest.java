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
import br.ufmg.dees.insane.analysisModel.ReissnerMindlinPlate;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.IMatrix;

public class BilinearDamageTest extends TestCase {

    private Material mat; 
    private String error;
    private IMatrix ep1;
    
    /*
     * @see TestCase#setUp()
     */
    protected void setUp() throws Exception {
        mat = new BilinearDamage();
        
        mat.setMaterialValues("E0",20000.0);
        mat.setMaterialValues("Es",-5000.0);
        mat.setMaterialValues("POISSON",0.2);
        mat.setMaterialValues("BETA",0.05);
        mat.setMaterialValues("Fc",20.0);
        mat.setMaterialValues("Ft",2.0);
        mat.setMaterialValues("gf",0.04);
        
        // Matrix de deformação 1
        ep1 = new IMatrix (6,6);
        ep1.setElement(0,0,0.000);
        ep1.setElement(0,1,0.000);
        ep1.setElement(0,2,0.000);
        ep1.setElement(1,0,0.000);
        ep1.setElement(1,1,0.000);
        ep1.setElement(1,2,0.000);
        ep1.setElement(2,0,0.000);
        ep1.setElement(2,1,0.000);
        ep1.setElement(2,2,0.000);
        ep1.setElement(3,3,0.000);
        ep1.setElement(4,4,0.000);
        ep1.setElement(5,5,0.000);
        
    }
    
    /*
     * Class under test for IMatrix getPt()
     */
    
    public void testGetPt() throws Exception{
    	 IMatrix resp1= new IMatrix(6,6);
    	    resp1.setElement(0,0,20000.0);
    	    resp1.setElement(1,1,20000.0);
    	    resp1.setElement(2,2,20000.0);
    	    resp1.setElement(3,3,8333.33);
    	    resp1.setElement(4,4,8333.33);
    	    resp1.setElement(5,5,8333.33);
    	    resp1.setElement(0,1,0.2);
    	    resp1.setElement(0,2,0.2);
    	    resp1.setElement(1,2,0.2);
    	    resp1.setElement(1,0,0.2);
    	    resp1.setElement(2,0,0.2);
    	    resp1.setElement(2,1,0.2);
    	    assertEquals(error, resp1.getElement(0,0), mat.getPt();
    	    
    }
    /*
     * Class under test for IMatrix getPs()
     */
    
    public void testGetPs() throws Exception{
    IMatrix resp1= new IMatrix(6,6);
    resp1.setElement(0,0,20000.0);
    resp1.setElement(1,1,20000.0);
    resp1.setElement(2,2,20000.0);
    resp1.setElement(3,3,8333.33);
    resp1.setElement(4,4,8333.33);
    resp1.setElement(5,5,8333.33);
    resp1.setElement(0,1,0.2);
    resp1.setElement(0,2,0.2);
    resp1.setElement(1,2,0.2);
    resp1.setElement(1,0,0.2);
    resp1.setElement(2,0,0.2);
    resp1.setElement(2,1,0.2);
    assertEquals(error, resp1.getElement(0,0), mat.getPs();
    
    }
    /*
     * Class under test for IMatrix getPt(ep1)
     */
    
    public void testGetPt(ep1) {
        IMatrix resp1= new IMatrix(6,6);
        Etan = 
        resp1.setElement(0,0,E1);
        resp1.setElement(1,1,E2);
        resp1.setElement(2,2,E3);
        resp1.setElement(3,3,G12);
        resp1.setElement(4,4,G13);
        resp1.setElement(5,5,G23);
        resp1.setElement(0,1,0.2);
        resp1.setElement(0,2,0.2);
        resp1.setElement(1,2,0.2);
        resp1.setElement(1,0,0.2);
        resp1.setElement(2,0,0.2);
        resp1.setElement(2,1,0.2);
        assertEquals(Etan, mat.getPt(ep1));
       
     }
    
    /*
     * Class under test for IMatrix getPs(ep1)
     */
    
    public void testGetPs(ep1) {
        IMatrix resp1= new IMatrix(6,6);
        Esec = 
        resp1.setElement(0,0,E1);
        resp1.setElement(1,1,E2);
        resp1.setElement(2,2,E3);
        resp1.setElement(3,3,G12);
        resp1.setElement(4,4,G13);
        resp1.setElement(5,5,G23);
        resp1.setElement(0,1,POISSON);
        resp1.setElement(0,2,POISSON);
        resp1.setElement(1,2,POISSON);
        resp1.setElement(1,0,POISSON);
        resp1.setElement(2,0,POISSON);
        resp1.setElement(2,1,POISSON);
        assertEquals(Esec , mat.getPs(ep1));
       
     }
    
    /*
     * Class under test for IMatrix getUnload()
     */
    
    //Retorna Ps
    
    public void testGetUnload() throws Exception{
        IMatrix Resp = new IMatrix(6,6);
        getPs = 
        Resp.setElement(0,0,20000.0);
        Resp.setElement(1,1,20000.0);
        Resp.setElement(2,2,20000.0);
        Resp.setElement(3,3,8333.33);
        Resp.setElement(4,4,8333.33);
        Resp.setElement(5,5,8333.33);
        assertEquals(getPt, mat.getPt();
    }
    
    /*
     * Class under test for IMatrix getUnload(ep1)
     */
    
    //Retorna Ps(ep1)
    
    public void testGetUnload(ep1) throws Exception{
        IMatrix Resp = new IMatrix(6,6);
        getPs(ep1)=
        Resp.setElement(0,0,E1);
        Resp.setElement(1,1,E2);
        Resp.setElement(2,2,E3);
        Resp.setElement(3,3,G12);
        Resp.setElement(4,4,G13);
        Resp.setElement(5,5,G23);
        assertEquals(getPs(ep1),mat.getPs(ep1);
    }
            
    /*
     * Class under test for Get Gij
     */
    
    //G12
    
    public void testGetG (double E1,double E2){
    	double Eo = 20000.0;
		double nu = 0.2;
		double G12 = Eo*E1*E1/(Eo*E1+Eo*E2+2*nu*E1*E2);
		double Go = 8333.3;
		double b = 0.05;
    	assertEquals(G12 , mat.getG(E1,E2));
    	
    }
    
}
