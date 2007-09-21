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

import junit.framework.TestCase;

/** A test of class MZCProblemDriver.
 * @author Samir
 * @since 16/10/2006
 */
public class ReissnerMindlinThinPlateTest extends TestCase {
/*	
	private ReissnerMindlinThinPlate pd; 
	private ParametricElement tpe;
	private LinearElasticIsotropic mat;
	private Degeneration dg;
	private Representation rp;

	private AnalysisModel am;
	private ArrayList dl;
	
	private Node n1;   private Node n2;   private Node n3;
	private Node n4;   private Node n5;   private Node n6;
	private Node n7;   private Node n8;   private Node n9;

	private BooleanPointValues bpv1;   private BooleanPointValues bpv2;   private BooleanPointValues bpv3;
	private BooleanPointValues bpv4;   private BooleanPointValues bpv5;   private BooleanPointValues bpv6;
	private BooleanPointValues bpv7;   private BooleanPointValues bpv8;   private BooleanPointValues bpv9;
	
	private MaterialPoint mp1;  private MaterialPoint mp2;  private MaterialPoint mp3;  private MaterialPoint mp4;
	private OnePointConstModel opm;
	private ContinuousPointModel cpm;
	
	private Q9H shp;
	
	private ArrayList inc;
*/	

	
	@Override
	protected void setUp() throws Exception {
/*        pd = new ReissnerMindlinThinPlate();
        mat = new LinearElasticIsotropic(1092000, 420000, 0.3);
        tpe = new Quadrilateral();
        cpm = new ReissnerMindlinPlatePoint();
        
        dg = new Thickness();
        rp = new Representation();
        opm = new OnePointConstModel();
        mp1 = new MaterialPoint();
        mp2 = new MaterialPoint();
        mp3 = new MaterialPoint();
        mp4 = new MaterialPoint();

        mp1.setMaterial(mat);
        mp1.setAnalysisModel(cpm);
        mp1.setCm(opm);
        mp1.setPoint(0,0.0375);
        mp1.setArea(0.025);
        
        mp2.setMaterial(mat);
        mp2.setAnalysisModel(cpm);
        mp2.setCm(opm);
        mp2.setPoint(0,0.0125);
        mp2.setArea(0.025);
        
        mp3.setMaterial(mat);
        mp3.setAnalysisModel(cpm);
        mp3.setCm(opm);
        mp3.setPoint(0,-0.0125);
        mp3.setArea(0.025);
        
        mp4.setMaterial(mat);
        mp4.setAnalysisModel(cpm);
        mp4.setCm(opm);
        mp4.setPoint(0,-0.0375);
        mp4.setArea(0.025);
        
        rp.setAnalysisModel(cpm);
        rp.setCm(opm);
        
        dg.add(mp1);   dg.add(mp2);   dg.add(mp3);   dg.add(mp4);
        dg.setRepresentation(rp);
        
        am = new Heterosis();
        dl = am.getDOFLabels(9);

        n1 = new Node(new IPoint3d(0,0));
        n1.setLabel("1");
        bpv1 = new BooleanPointValues();
        bpv1.addPointValue(false);
        bpv1.addPointValue(true);
        bpv1.addPointValue(true);
        n1.setNodeValues(n1.RESTRAINTS,bpv1);
        n1.setNodeValues(n1.DOF_LABELS,(PointValues)dl.get(0));
        
        n2 = new Node(new IPoint3d(2.5,0));
        n2.setLabel("2");
        bpv2 = new BooleanPointValues();
        bpv2.addPointValue(false);
        bpv2.addPointValue(false);
        bpv2.addPointValue(true);
        n2.setNodeValues(n2.RESTRAINTS,bpv2);
        n2.setNodeValues(n2.DOF_LABELS,(PointValues)dl.get(1));

        n3 = new Node(new IPoint3d(5,0));
        n3.setLabel("3");
        bpv3 = new BooleanPointValues();
        bpv3.addPointValue(true);
        bpv3.addPointValue(false);
        bpv3.addPointValue(true);
        n3.setNodeValues(n3.RESTRAINTS,bpv3);
        n3.setNodeValues(n3.DOF_LABELS,(PointValues)dl.get(2));

        n4 = new Node(new IPoint3d(5,2.5));
        n4.setLabel("4");
        bpv4 = new BooleanPointValues();
        bpv4.addPointValue(true);
        bpv4.addPointValue(false);
        bpv4.addPointValue(true);
        n4.setNodeValues(n4.RESTRAINTS,bpv4);
        n4.setNodeValues(n4.DOF_LABELS,(PointValues)dl.get(3));
        
        n5 = new Node(new IPoint3d(5,5));
        n5.setLabel("5");
        bpv5 = new BooleanPointValues();
        bpv5.addPointValue(true);
        bpv5.addPointValue(true);
        bpv5.addPointValue(true);
        n5.setNodeValues(n5.RESTRAINTS,bpv5);
        n5.setNodeValues(n5.DOF_LABELS,(PointValues)dl.get(4));
        
        n6 = new Node(new IPoint3d(2.5,5));
        n6.setLabel("6");
        bpv6 = new BooleanPointValues();
        bpv6.addPointValue(true);
        bpv6.addPointValue(true);
        bpv6.addPointValue(false);
        n6.setNodeValues(n6.RESTRAINTS,bpv6);
        n6.setNodeValues(n6.DOF_LABELS,(PointValues)dl.get(5));

        n7 = new Node(new IPoint3d(0,5));
        n7.setLabel("7");
        bpv7 = new BooleanPointValues();
        bpv7.addPointValue(true);
        bpv7.addPointValue(true);
        bpv7.addPointValue(false);
        n7.setNodeValues(n7.RESTRAINTS,bpv7);
        n7.setNodeValues(n7.DOF_LABELS,(PointValues)dl.get(6));

        n8 = new Node(new IPoint3d(0,2.5));
        n8.setLabel("8");
        bpv8 = new BooleanPointValues();
        bpv8.addPointValue(false);
        bpv8.addPointValue(true);
        bpv8.addPointValue(false);
        n8.setNodeValues(n8.RESTRAINTS,bpv8);
        n8.setNodeValues(n8.DOF_LABELS,(PointValues)dl.get(7));

        n9 = new Node(new IPoint3d(2.5,2.5));
        n9.setLabel("9");
        bpv9 = new BooleanPointValues();
        bpv9.addPointValue(false);
        bpv9.addPointValue(false);
        n9.setNodeValues(n9.RESTRAINTS,bpv9);
        n9.setNodeValues(n9.DOF_LABELS,(PointValues)dl.get(8));

        shp = new Q9H();
        
        inc = new ArrayList();
        inc.add(0,n1);    inc.add(1,n2);    inc.add(2,n3);
        inc.add(3,n4);    inc.add(0,n5);    inc.add(1,n6);
        inc.add(2,n7);    inc.add(3,n8);    inc.add(3,n9);

        tpe.addNode(n1);   tpe.addNode(n2);   tpe.addNode(n3);
        tpe.addNode(n4);   tpe.addNode(n5);   tpe.addNode(n6);
        tpe.addNode(n7);   tpe.addNode(n8);   tpe.addNode(n9);
        
        tpe.setAnalysisModel(am);
        tpe.setIncidence(inc);
        tpe.setShape(shp);
        tpe.setIntegrationOrder(new IntegrationOrder(3,3,0));
        tpe.addDegeneration(dg);
*/
    }

	

    public void testGetC() {
/*    	IMatrix c = new IMatrix(26,26);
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
    	IMatrix C = pd.getC(tpe);
    	assertEquals(c,C);
    	*/
    	//assertEquals(0,0);
    }

}