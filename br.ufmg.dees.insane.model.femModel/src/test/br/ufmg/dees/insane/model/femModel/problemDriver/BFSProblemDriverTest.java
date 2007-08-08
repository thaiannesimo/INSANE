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
import br.ufmg.dees.insane.analysisModel.BFSKirchhoffPlate;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.model.femModel.element.ThinPlateElement;
import br.ufmg.dees.insane.model.femModel.elementNode.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.shape.BFS;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointValues.PointValues;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/** A test of class BFSProblemDriver.
 * @author Samir
 * @since 16/10/2006
 */
public class BFSProblemDriverTest extends TestCase {
	
	private BFSProblemDriver pd; 
	private ThinPlateElement tpe;
	private LinearElasticIsotropic mat;
	private PrescribedDegeneration pcs;
	
	private BFSKirchhoffPlate am;
	private ArrayList<StringPointValues> dl;
	
	private Node n1;
	private BooleanPointValues bpv1;
	
	private Node n2;
	private BooleanPointValues bpv2;

	private Node n3;
	private BooleanPointValues bpv3;

	private Node n4;
	private BooleanPointValues bpv4;
	
	private BFS shp;
	
	private ArrayList<ElementNode> inc;
	
	
    protected void setUp() throws Exception {
        pd = new BFSProblemDriver();
        tpe = new ThinPlateElement();
        mat = new LinearElasticIsotropic(1092000, 420000, 0.3);
        
        pcs = new PrescribedDegeneration();
        pcs.setThickness(0.1);
        pcs.setMaterial(mat);
 
        am = new BFSKirchhoffPlate();
        dl = am.getDOFLabels(4);

        n1 = new Node(new IPoint3d(0,0));
        n1.setLabel("1");
        bpv1 = new BooleanPointValues();
        bpv1.addPointValue(true);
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
        bpv2.addPointValue(false);
        n2.setNodeValues(Node.RESTRAINTS,bpv2);
        n2.setNodeValues(Node.DOF_LABELS,(PointValues)dl.get(1));

        n3 = new Node(new IPoint3d(5,5));
        n3.setLabel("3");
        bpv3 = new BooleanPointValues();
        bpv3.addPointValue(false);
        bpv3.addPointValue(true);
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
        bpv4.addPointValue(false);
        n4.setNodeValues(Node.RESTRAINTS,bpv4);
        n4.setNodeValues(Node.DOF_LABELS,(PointValues)dl.get(3));
        
        shp = new BFS();
        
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
    	IMatrix c = new IMatrix(16,16);
    	c.setZero();
    	
    	c.setElement(0,0,47.177);    c.setElement(0,1,69.143);     c.setElement(0,2,69.143);     c.setElement(0,3,70.857);
    	c.setElement(0,4,-23.177);   c.setElement(0,5,41.943);     c.setElement(0,6,-9.143);     c.setElement(0,7,17.857);
    	c.setElement(0,8,-0.823);    c.setElement(0,9,18.057);     c.setElement(0,10,18.057);    c.setElement(0,11,-35.143);
    	c.setElement(0,12,-23.177);  c.setElement(0,13,-9.143);    c.setElement(0,14,41.943);    c.setElement(0,15,17.857);

    	c.setElement(1,0,69.143);    c.setElement(1,1,192);        c.setElement(1,2,100.857);    c.setElement(1,3,166.667);
    	c.setElement(1,4,-41.943);   c.setElement(1,5,57.714);     c.setElement(1,6,-17.857);    c.setElement(1,7,22.619);
    	c.setElement(1,8,-18.057);   c.setElement(1,9,42.286);     c.setElement(1,10,35.143);    c.setElement(1,11,-55.714);
    	c.setElement(1,12,-9.143);   c.setElement(1,13,8);         c.setElement(1,14,17.857);    c.setElement(1,15,-20);
    	
    	c.setElement(2,0,69.143);    c.setElement(2,1,100.857);    c.setElement(2,2,192);        c.setElement(2,3,166.667);
    	c.setElement(2,4,-9.143);    c.setElement(2,5,17.857);     c.setElement(2,6,8);          c.setElement(2,7,-20);
    	c.setElement(2,8,-18.057);   c.setElement(2,9,35.143);     c.setElement(2,10,42.286);    c.setElement(2,11,-55.714);
    	c.setElement(2,12,-41.943);  c.setElement(2,13,-17.857);   c.setElement(2,14,57.714);    c.setElement(2,15,22.619);
    	
    	c.setElement(3,0,70.857);    c.setElement(3,1,166.667);    c.setElement(3,2,166.667);    c.setElement(3,3,279.365);
    	c.setElement(3,4,-17.857);   c.setElement(3,5,22.619);     c.setElement(3,6,20);         c.setElement(3,7,-46.032);
    	c.setElement(3,8,-35.143);   c.setElement(3,9,55.714);     c.setElement(3,10,55.714);    c.setElement(3,11,-65.873);
    	c.setElement(3,12,-17.857);  c.setElement(3,13,20);        c.setElement(3,14,22.619);    c.setElement(3,15,-46.032);

    	c.setElement(4,0,-23.177);   c.setElement(4,1,-41.943);    c.setElement(4,2,-9.143);     c.setElement(4,3,-17.857);
    	c.setElement(4,4,47.177);    c.setElement(4,5,-69.143);    c.setElement(4,6,69.143);     c.setElement(4,7,-70.857);
    	c.setElement(4,8,-23.177);   c.setElement(4,9,9.143);      c.setElement(4,10,41.943);	 c.setElement(4,11,-17.857);
    	c.setElement(4,12,-0.823);   c.setElement(4,13,-18.057);   c.setElement(4,14,18.057);    c.setElement(4,15,35.143);
    	
    	c.setElement(5,0,41.943);    c.setElement(5,1,57.714);     c.setElement(5,2,17.857);     c.setElement(5,3,22.619);
    	c.setElement(5,4,-69.143);   c.setElement(5,5,192);        c.setElement(5,6,-100.857);   c.setElement(5,7,166.667);
    	c.setElement(5,8,9.143);     c.setElement(5,9,8);          c.setElement(5,10,-17.857);	 c.setElement(5,11,-20);
    	c.setElement(5,12,18.057);   c.setElement(5,13,42.286);    c.setElement(5,14,-35.143);   c.setElement(5,15,-55.714);

    	c.setElement(6,0,-9.143);    c.setElement(6,1,-17.857);    c.setElement(6,2,8);          c.setElement(6,3,20);
    	c.setElement(6,4,69.143);    c.setElement(6,5,-100.857);   c.setElement(6,6,192);        c.setElement(6,7,-166.667);
    	c.setElement(6,8,-41.943);   c.setElement(6,9,17.857);     c.setElement(6,10,57.714);    c.setElement(6,11,-22.619);
    	c.setElement(6,12,-18.057);  c.setElement(6,13,-35.143);   c.setElement(6,14,42.286);    c.setElement(6,15,55.714);
    	
    	c.setElement(7,0,17.857);    c.setElement(7,1,22.619);     c.setElement(7,2,-20);        c.setElement(7,3,-46.032);
    	c.setElement(7,4,-70.857);   c.setElement(7,5,166.667);    c.setElement(7,6,-166.667);   c.setElement(7,7,279.365);
    	c.setElement(7,8,17.857);    c.setElement(7,9,20);         c.setElement(7,10,-22.619);   c.setElement(7,11,-46.032);
    	c.setElement(7,12,35.143);   c.setElement(7,13,55.714);    c.setElement(7,14,-55.714);   c.setElement(7,15,-65.873);
    	
    	c.setElement(8,0,-0.823);    c.setElement(8,1,-18.057);    c.setElement(8,2,-18.057);    c.setElement(8,3,-35.143);
    	c.setElement(8,4,-23.177);   c.setElement(8,5,9.143);      c.setElement(8,6,-41.943);    c.setElement(8,7,17.857);
    	c.setElement(8,8,47.177);    c.setElement(8,9,-69.143);    c.setElement(8,10,-69.143);   c.setElement(8,11,70.857);
    	c.setElement(8,12,-23.177);  c.setElement(8,13,-41.943);   c.setElement(8,14,9.143);     c.setElement(8,15,17.857);

    	c.setElement(9,0,18.057);    c.setElement(9,1,42.286);     c.setElement(9,2,35.143);     c.setElement(9,3,55.714);
    	c.setElement(9,4,9.143);     c.setElement(9,5,8);          c.setElement(9,6,17.857);     c.setElement(9,7,20);
    	c.setElement(9,8,-69.143);   c.setElement(9,9,192);        c.setElement(9,10,100.857);   c.setElement(9,11,-166.667);
    	c.setElement(9,12,41.943);   c.setElement(9,13,57.714);    c.setElement(9,14,-17.857);   c.setElement(9,15,-22.619);
    	
    	c.setElement(10,0,18.057);   c.setElement(10,1,35.143);    c.setElement(10,2,42.286);    c.setElement(10,3,55.714);
    	c.setElement(10,4,41.943);   c.setElement(10,5,-17.857);   c.setElement(10,6,57.714);    c.setElement(10,7,-22.619);
    	c.setElement(10,8,-69.143);  c.setElement(10,9,100.857);   c.setElement(10,10,192);      c.setElement(10,11,-166.667);
    	c.setElement(10,12,9.143);   c.setElement(10,13,17.857);   c.setElement(10,14,8);        c.setElement(10,15,20);

    	c.setElement(11,0,-35.143);  c.setElement(11,1,-55.714);   c.setElement(11,2,-55.714);   c.setElement(11,3,-65.873);
    	c.setElement(11,4,-17.857);  c.setElement(11,5,-20);       c.setElement(11,6,-22.619);   c.setElement(11,7,-46.032);
    	c.setElement(11,8,70.857);   c.setElement(11,9,-166.667);  c.setElement(11,10,-166.667); c.setElement(11,11,279.365);
    	c.setElement(11,12,-17.857); c.setElement(11,13,-22.619);  c.setElement(11,14,-20);      c.setElement(11,15,-46.032);
    	
    	c.setElement(12,0,-23.177);  c.setElement(12,1,-9.143);    c.setElement(12,2,-41.943);   c.setElement(12,3,-17.857);
    	c.setElement(12,4,-0.823);   c.setElement(12,5,18.057);    c.setElement(12,6,-18.057);   c.setElement(12,7,35.143);
    	c.setElement(12,8,-23.177);  c.setElement(12,9,41.943);    c.setElement(12,10,9.143);    c.setElement(12,11,-17.857);
    	c.setElement(12,12,47.177);  c.setElement(12,13,69.143);   c.setElement(12,14,-69.143);  c.setElement(12,15,-70.857);

    	c.setElement(13,0,-9.143);   c.setElement(13,1,8);         c.setElement(13,2,-17.857);   c.setElement(13,3,20);
    	c.setElement(13,4,-18.057);  c.setElement(13,5,42.286);    c.setElement(13,6,-35.143);   c.setElement(13,7,55.714);
    	c.setElement(13,8,-41.943);  c.setElement(13,9,57.714);    c.setElement(13,10,17.857);   c.setElement(13,11,-22.619);
    	c.setElement(13,12,69.143);  c.setElement(13,13,192);      c.setElement(13,14,-100.857); c.setElement(13,15,-166.667);
    	
    	c.setElement(14,0,41.943);   c.setElement(14,1,17.857);    c.setElement(14,2,57.714);    c.setElement(14,3,22.619);
    	c.setElement(14,4,18.057);   c.setElement(14,5,-35.143);   c.setElement(14,6,42.286);    c.setElement(14,7,-55.714);
    	c.setElement(14,8,9.143);    c.setElement(14,9,-17.857);   c.setElement(14,10,8);        c.setElement(14,11,-20);
    	c.setElement(14,12,-69.143); c.setElement(14,13,-100.857); c.setElement(14,14,192);      c.setElement(14,15,166.667);

    	c.setElement(15,0,17.857);   c.setElement(15,1,-20);       c.setElement(15,2,22.619);    c.setElement(15,3,-46.032);
    	c.setElement(15,4,35.143);   c.setElement(15,5,-55.714);   c.setElement(15,6,55.714);    c.setElement(15,7,-65.873);
    	c.setElement(15,8,17.857);   c.setElement(15,9,-22.619);   c.setElement(15,10,20);       c.setElement(15,11,-46.032);
    	c.setElement(15,12,-70.857); c.setElement(15,13,-166.667); c.setElement(15,14,166.667);  c.setElement(15,15,279.365);
    	
    	for (int i = 0; i < 15; i++) {
			for (int j = 0; j < 16; j++) {
		        assertEquals("error",c.getElement(i,j),pd.getC(tpe).getElement(i,j),0.001);
			}
		}
    }
}