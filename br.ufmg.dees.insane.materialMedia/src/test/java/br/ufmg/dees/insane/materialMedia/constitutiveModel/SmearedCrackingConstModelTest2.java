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
package br.ufmg.dees.insane.materialMedia.constitutiveModel;
import junit.framework.TestCase;

import java.util.HashMap;
import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.PlaneStress;
import br.ufmg.dees.insane.materialMedia.material.BilinearDamage;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.SmearedCrackingConstModel;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;


/** A class representing SmearedCrackingConstModelTest
 * @author Carvalho, Alda Carolina
 * @since 01/10/2007
 */

public class SmearedCrackingConstModelTest2 extends TestCase {


	private IVector e;
	private IMatrix Te;
	private Material mat; 
	private AnalysisModel am;
	private SmearedCrackingConstModel cm;
	private HashMap<Object, Object> ep; //cv
	private HashMap<Object, Object> pr; //previous


	/*
	 * @see TestCase#setUp()
	 */

	@Override
	protected void setUp() throws Exception {

		am = new PlaneStress();

		mat = new BilinearDamage();
		mat.setMaterialValues("E0",20000.0);
		mat.setMaterialValues("Es",-5000.0);
		mat.setMaterialValues("POISSON",0.2);
		mat.setMaterialValues("BETA",0.05);
		mat.setMaterialValues("Fc",20.0);
		mat.setMaterialValues("Ft",2.0);
		mat.setMaterialValues("gf",0.04);

		cm = new SmearedCrackingConstModel();
		ep = new HashMap<Object, Object>(2);
		pr = new HashMap<Object, Object>(2);
		
		cm.init(pr, ep, am, mat);
		
		e = new IVector (3);
		e.setElement(0,-0.002);
		e.setElement(1,0.001);
		e.setElement(2,0);
		
		ep.put("LOCAL_STRAINS", e);
		pr.put("LOCAL_STRAINS", e);
		
		Te = new IMatrix (3,3);
		Te.setElement(0,0,0.8);
		Te.setElement(0,1,-0.6);
		Te.setElement(0,2,0);
		
		Te.setElement(1,0,0.6);
		Te.setElement(1,1,0.8);
		Te.setElement(1,2,0);
		
		Te.setElement(2,0,0);
		Te.setElement(2,1,0);
		Te.setElement(2,2,1);

		ep.put("LOCAL_DIRECTIONS", Te);
		pr.put("LOCAL_DIRECTIONS", Te);
	}

	
/*
	
	 * Class under test for IMatrix mountC()
	*/

	public void testMountC() throws Exception {
		IMatrix resp = new IMatrix(3,3);
		resp.setZero();
		resp.setElement(0,0,20833.3333);
		resp.setElement(0,1,4166.6666);
		resp.setElement(0,2,0.00);
		resp.setElement(1,0,4166.6666);
		resp.setElement(1,1,20833.3333);
		resp.setElement(1,2,0.00);
		resp.setElement(2,0,0.00);
		resp.setElement(2,1,0.00);
		resp.setElement(2,2,8333.3333);
		for(int i=0; i<3; i++) {
			for(int j=0; j<3; j++) {
				assertEquals("error", resp.getElement(i,j), cm.mountC(am, mat,ep).getElement(i,j), 0.0001);
			}
		}
	}
	
	/**
	 Class under test for IMatrix mountCs()
	*/

	public void testMountCs() throws Exception {
		IMatrix resp = new IMatrix(3,3);
		resp.setZero();
		resp.setElement(0,0,4800.0432);
		resp.setElement(0,1,-3599.9499);
		resp.setElement(0,2,0.00);
		resp.setElement(1,0,-3599.9499);
		resp.setElement(1,1,2700.0568);
		resp.setElement(1,2,0.00);
		resp.setElement(2,0,0.00);
		resp.setElement(2,1,0.00);
		resp.setElement(2,2,8333.3333);
		for(int i=0; i<3; i++) {
			for(int j=0; j<3; j++) {
				assertEquals("error", resp.getElement(i,j), cm.mountCs(am, mat,ep).getElement(i,j), 0.001);
			}
		}

	}
	
	/*
	 * Clas under test for IMatrix mountCt()
	 /*
	  */
	 
	  

	public void testMountCt() throws Exception {
		IMatrix resp = new IMatrix(3,3);
		resp.setZero();
		resp.setElement(0,0,-3215.680);
		resp.setElement(0,1,2376.759);
		resp.setElement(0,2,0.00);
		resp.setElement(1,0,2376.7594);
		resp.setElement(1,1,-1834.44);
		resp.setElement(1,2,0.00);
		resp.setElement(2,0,0.00);
		resp.setElement(2,1,0.00);
		resp.setElement(2,2,8333.333);
	
		for(int i=0; i<3; i++) {
			for(int j=0; j<3; j++) {
				assertEquals("error", resp.getElement(i,j), cm.mountCt(am, mat,ep).getElement(i,j), 0.01);
			}
		}

	}

	/*
	 * Class under test for IVector mountDualInternalVariableVector()
	*/

	//public void testMountDualInternalVariableVector() throws Exception {
	//	IVector resp = new IVector(3);
	//	resp.setElement(0, -13.20000);
	//	resp.setElement(1, 9.89999);
	//	resp.setElement(2, 0.00);
		
	//	for(int i=0; i<3; i++) {
			//	assertEquals("error", resp.getElement(i), cm.mountDualInternalVariableVector(e,am,mat,ep,pr).getElement(i), 0.0001);
		//}
	//}


	


	
}





	


