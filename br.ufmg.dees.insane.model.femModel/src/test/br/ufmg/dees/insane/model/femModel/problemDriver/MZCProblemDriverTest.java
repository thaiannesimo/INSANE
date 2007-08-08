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
import br.ufmg.dees.insane.analysisModel.MZCKirchhoffPlate;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.model.femModel.element.ThinPlateElement;
import br.ufmg.dees.insane.model.femModel.elementNode.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.shape.MZC;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointValues.PointValues;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/** A test of class MZCProblemDriver.
 * @author Samir
 * @since 16/10/2006
 */
public class MZCProblemDriverTest extends TestCase {
	
	private MZCProblemDriver pd; 
	private ThinPlateElement tpe;
	private LinearElasticIsotropic mat;
	private PrescribedDegeneration pcs;
	
	private MZCKirchhoffPlate am;
	private ArrayList<StringPointValues> dl;
	
	private Node n1;
	private BooleanPointValues bpv1;
	
	private Node n2;
	private BooleanPointValues bpv2;

	private Node n3;
	private BooleanPointValues bpv3;

	private Node n4;
	private BooleanPointValues bpv4;
	
	private MZC shp;
	
	private ArrayList<ElementNode> inc;
	
	
    protected void setUp() throws Exception {
        pd = new MZCProblemDriver();
        tpe = new ThinPlateElement();
        mat = new LinearElasticIsotropic(1092000, 420000, 0.3);
        
        pcs = new PrescribedDegeneration();
        pcs.setThickness(0.1);
        pcs.setMaterial(mat);
 
        am = new MZCKirchhoffPlate();
        dl = am.getDOFLabels(4);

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

        n4 = new Node(new IPoint3d(0,5));
        n4.setLabel("4");
        bpv4 = new BooleanPointValues();
        bpv4.addPointValue(true);
        bpv4.addPointValue(false);
        bpv4.addPointValue(true);
        n4.setNodeValues(Node.RESTRAINTS,bpv4);
        n4.setNodeValues(Node.DOF_LABELS,(PointValues)dl.get(3));
        
        shp = new MZC();
        
        inc = new ArrayList<ElementNode>();
        inc.add(0, new ElementNode(n1));
        inc.add(1, new ElementNode(n2));
        inc.add(2, new ElementNode(n3));
        inc.add(3, new ElementNode(n4));
        
        tpe.addNode(n1);
        tpe.addNode(n2);
        tpe.addNode(n3);
        tpe.addNode(n4);
        
        tpe.setAnalysisModel(am);
        tpe.setShape(shp);
        tpe.setIncidence(inc);
        tpe.addDegeneration(pcs);
    }
    
    public void testGetC() {
    	IMatrix c = new IMatrix(12,12);
    	c.setZero();
    	
    	c.setElement(0,0,42.24);  c.setElement(0,1,48.8);   c.setElement(0,2,48.8);   c.setElement(0,3,-18.24);
    	c.setElement(0,4,42.8);   c.setElement(0,5,11.2);   c.setElement(0,6,-5.76);  c.setElement(0,7,17.2);
    	c.setElement(0,8,17.2);   c.setElement(0,9,-18.24); c.setElement(0,10,11.2);  c.setElement(0,11,42.8);

    	c.setElement(1,0,48.8);   c.setElement(1,1,152);    c.setElement(1,2,30);     c.setElement(1,3,-42.8);
    	c.setElement(1,4,62);     c.setElement(1,5,0);      c.setElement(1,6,-17.2);  c.setElement(1,7,38);
    	c.setElement(1,8,0);      c.setElement(1,9,11.2);   c.setElement(1,10,48);	  c.setElement(1,11,0);
    	
    	c.setElement(2,0,48.8);   c.setElement(2,1,30);     c.setElement(2,2,152);    c.setElement(2,3,11.2);
    	c.setElement(2,4,0);      c.setElement(2,5,48);     c.setElement(2,6,-17.2);  c.setElement(2,7,0);
    	c.setElement(2,8,38);     c.setElement(2,9,-42.8);  c.setElement(2,10,0);	  c.setElement(2,11,62);
    	
    	c.setElement(3,0,-18.24); c.setElement(3,1,-42.8);  c.setElement(3,2,11.2);   c.setElement(3,3,42.24);
    	c.setElement(3,4,-48.8);  c.setElement(3,5,48.8);   c.setElement(3,6,-18.24); c.setElement(3,7,-11.2);
    	c.setElement(3,8,42.8);   c.setElement(3,9,-5.76);  c.setElement(3,10,-17.2); c.setElement(3,11,17.2);

    	c.setElement(4,0,42.8);   c.setElement(4,1,62);     c.setElement(4,2,0);      c.setElement(4,3,-48.8);
    	c.setElement(4,4,152);    c.setElement(4,5,-30);    c.setElement(4,6,-11.2);  c.setElement(4,7,48);
    	c.setElement(4,8,0);      c.setElement(4,9,17.2);   c.setElement(4,10,38);	  c.setElement(4,11,0);
    	
    	c.setElement(5,0,11.2);   c.setElement(5,1,0);      c.setElement(5,2,48);     c.setElement(5,3,48.8);
    	c.setElement(5,4,-30);    c.setElement(5,5,152);    c.setElement(5,6,-42.8);  c.setElement(5,7,0);
    	c.setElement(5,8,62);     c.setElement(5,9,-17.2);  c.setElement(5,10,0);	  c.setElement(5,11,38);

    	c.setElement(6,0,-5.76);  c.setElement(6,1,-17.2);  c.setElement(6,2,-17.2);  c.setElement(6,3,-18.24);
    	c.setElement(6,4,-11.2);  c.setElement(6,5,-42.8);  c.setElement(6,6,42.24);  c.setElement(6,7,-48.8);
    	c.setElement(6,8,-48.8);  c.setElement(6,9,-18.24); c.setElement(6,10,-42.8); c.setElement(6,11,-11.2);
    	
    	c.setElement(7,0,17.2);   c.setElement(7,1,38);     c.setElement(7,2,0);      c.setElement(7,3,-11.2);
    	c.setElement(7,4,48);     c.setElement(7,5,0);      c.setElement(7,6,-48.8);  c.setElement(7,7,152);
    	c.setElement(7,8,30);     c.setElement(7,9,42.8);   c.setElement(7,10,62);	  c.setElement(7,11,0);
    	
    	c.setElement(8,0,17.2);   c.setElement(8,1,0);      c.setElement(8,2,38);     c.setElement(8,3,42.8);
    	c.setElement(8,4,0);      c.setElement(8,5,62);     c.setElement(8,6,-48.8);  c.setElement(8,7,30);
    	c.setElement(8,8,152);    c.setElement(8,9,-11.2);  c.setElement(8,10,0);	  c.setElement(8,11,48);

    	c.setElement(9,0,-18.24); c.setElement(9,1,11.2);   c.setElement(9,2,-42.8);  c.setElement(9,3,-5.76);
    	c.setElement(9,4,17.2);   c.setElement(9,5,-17.2);  c.setElement(9,6,-18.24); c.setElement(9,7,42.8);
    	c.setElement(9,8,-11.2);  c.setElement(9,9,42.24);  c.setElement(9,10,48.8);  c.setElement(9,11,-48.8);
    	
    	c.setElement(10,0,11.2);  c.setElement(10,1,48);    c.setElement(10,2,0);     c.setElement(10,3,-17.2);
    	c.setElement(10,4,38);    c.setElement(10,5,0);     c.setElement(10,6,-42.8); c.setElement(10,7,62);
    	c.setElement(10,8,0);     c.setElement(10,9,48.8);  c.setElement(10,10,152);  c.setElement(10,11,-30);

    	c.setElement(11,0,42.8);  c.setElement(11,1,0);     c.setElement(11,2,62);    c.setElement(11,3,17.2);
    	c.setElement(11,4,0);     c.setElement(11,5,38);    c.setElement(11,6,-11.2); c.setElement(11,7,0);
    	c.setElement(11,8,48);    c.setElement(11,9,-48.8); c.setElement(11,10,-30);  c.setElement(11,11,152);
    	
    	for (int i = 0; i < 12; i++) {
			for (int j = 0; j < 12; j++) {
		        assertEquals("error",c.getElement(i,j),pd.getC(tpe).getElement(i,j),0.00000001);
			}
		}
    }
}