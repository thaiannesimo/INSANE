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

package br.ufmg.dees.insane.model.femModel.problemDriver;

import java.util.ArrayList;

import junit.framework.TestCase;
import br.ufmg.dees.insane.analysisModel.CKZKirchhoffPlate;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.model.femModel.element.ThinPlateElement;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.shape.CKZ;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointValues.PointValues;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/** A test of class CKZProblemDriver.
 * @author Samir
 * @since 16/10/2006
 */
public class CKZProblemDriverTest extends TestCase {
	
	private CKZProblemDriver pd; 
	private ThinPlateElement tpe;
	private LinearElasticIsotropic mat;
	private PrescribedDegeneration pcs;
	
	private CKZKirchhoffPlate am;
	private ArrayList<StringPointValues> dl;
	
	private Node n1;
	private BooleanPointValues bpv1;
	
	private Node n2;
	private BooleanPointValues bpv2;

	private Node n3;
	private BooleanPointValues bpv3;

	private CKZ shp;
	
    protected void setUp() throws Exception {
        pd = new CKZProblemDriver();
        tpe = new ThinPlateElement();
        mat = new LinearElasticIsotropic(1092000, 420000, 0.3);
        
        pcs = new PrescribedDegeneration();
        pcs.setThickness(0.1);
        pcs.setMaterial(mat);
 
        am = new CKZKirchhoffPlate();
        dl = am.getDOFLabels(3);

        n1 = new Node(new IPoint3d(0,0));
        n1.setLabel("1");
        bpv1 = new BooleanPointValues();
        bpv1.addPointValue(true);
        bpv1.addPointValue(true);
        bpv1.addPointValue(true);
        n1.setNodeValues(Node.RESTRAINTS,bpv1);
        n1.setNodeValues(Node.DOF_LABELS,(PointValues)dl.get(0));
        
        n2 = new Node(new IPoint3d(5,0));
        n2.setLabel("2");
        bpv2 = new BooleanPointValues();
        bpv2.addPointValue(true);
        bpv2.addPointValue(true);
        bpv2.addPointValue(false);
        n2.setNodeValues(Node.RESTRAINTS,bpv2);
        n2.setNodeValues(Node.DOF_LABELS,(PointValues)dl.get(1));

        n3 = new Node(new IPoint3d(5,5));
        n3.setLabel("3");
        bpv3 = new BooleanPointValues();
        bpv3.addPointValue(false);
        bpv3.addPointValue(true);
        bpv3.addPointValue(true);
        n3.setNodeValues(Node.RESTRAINTS,bpv3);
        n3.setNodeValues(Node.DOF_LABELS,(PointValues)dl.get(2));

        shp = new CKZ();
        
        tpe.addNode(n1);
        tpe.addNode(n2);
        tpe.addNode(n3);
        
        tpe.setAnalysisModel(am);
        tpe.setShape(shp);
        tpe.addDegeneration(pcs);
    }
    
    public void testGetC() {
    	IMatrix c = new IMatrix(9,9);
    	c.setZero();
    	
    	c.setElement(0,0,24);      c.setElement(0,1,57.333);  c.setElement(0,2,5.333);
    	c.setElement(0,3,-24);	   c.setElement(0,4,48);      c.setElement(0,5,6);
    	c.setElement(0,6,0);       c.setElement(0,7,14.667);  c.setElement(0,8,-11.333);

    	c.setElement(1,0,57.333);  c.setElement(1,1,186.667); c.setElement(1,2,1.667);
    	c.setElement(1,3,-68.667); c.setElement(1,4,75);      c.setElement(1,5,13.333);
    	c.setElement(1,6,11.333);  c.setElement(1,7,25);   	  c.setElement(1,8,-71.667);
    	
    	c.setElement(2,0,5.333);   c.setElement(2,1,1.667);   c.setElement(2,2,43.333);
    	c.setElement(2,3,9.333);   c.setElement(2,4,16.667);  c.setElement(2,5,5);
    	c.setElement(2,6,-14.667); c.setElement(2,7,8.333);   c.setElement(2,8,25);
    	
    	c.setElement(3,0,-24);     c.setElement(3,1,-68.667); c.setElement(3,2,9.333);
    	c.setElement(3,3,48); 	   c.setElement(3,4,-42);     c.setElement(3,5,42);
    	c.setElement(3,6,-24);     c.setElement(3,7,-9.333);  c.setElement(3,8,68.667);

    	c.setElement(4,0,48);      c.setElement(4,1,75);      c.setElement(4,2,16.667);
    	c.setElement(4,3,-42);     c.setElement(4,4,160);     c.setElement(4,5,0);
    	c.setElement(4,6,-6);      c.setElement(4,7,5);   	  c.setElement(4,8,13.333);
    	
    	c.setElement(5,0,6);       c.setElement(5,1,13.333);  c.setElement(5,2,5);
    	c.setElement(5,3,42); 	   c.setElement(5,4,0);       c.setElement(5,5,160);
    	c.setElement(5,6,-48);     c.setElement(5,7,16.667);  c.setElement(5,8,75);

    	c.setElement(6,0,0);       c.setElement(6,1,11.333);  c.setElement(6,2,-14.667);
    	c.setElement(6,3,-24); 	   c.setElement(6,4,-6);      c.setElement(6,5,-48);
    	c.setElement(6,6,24);      c.setElement(6,7,-5.333);  c.setElement(6,8,-57.333);
    	
    	c.setElement(7,0,14.667);  c.setElement(7,1,25);      c.setElement(7,2,8.333);
    	c.setElement(7,3,-9.333);  c.setElement(7,4,5);       c.setElement(7,5,16.667);
    	c.setElement(7,6,-5.333);  c.setElement(7,7,43.333);  c.setElement(7,8,1.667);
    	
    	c.setElement(8,0,-11.333); c.setElement(8,1,-71.667); c.setElement(8,2,25);
    	c.setElement(8,3,68.667);  c.setElement(8,4,13.333);  c.setElement(8,5,75);
    	c.setElement(8,6,-57.333); c.setElement(8,7,1.667);   c.setElement(8,8,186.667);
    	    	
    	for (int i = 0; i < 9; i++) {
			for (int j = 0; j < 9; j++) {
		        assertEquals("error",c.getElement(i,j),pd.getC(tpe).getElement(i,j),0.001);
			}
		}
    }
}