package br.ufmg.dees.insane.model.xfemModel.xfemElement;

import java.util.ArrayList;
import java.util.ListIterator;

import junit.framework.TestCase;
import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.PlaneStress;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.CohesiveCrackConstModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.model.femModel.elementNode.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.xfemModel.xfemElementNode.XFEMElementNode;
import br.ufmg.dees.insane.shape.T6;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.numericalIntegration.IntegrationOrder;

public class XFEMElementT6Test extends TestCase { 

	protected XFEMElementT6 element;
	protected String getccwNodeLabels;
	protected String getccwNodeLabelsTested;
	protected String setccwNodeLabels;
	protected String setccwNodeLabelsTested;
	protected String InitialIncidence;
	protected double myArea;

	protected void setUp() throws Exception {
		
		IPoint3d n1 = new IPoint3d(0.0, 0.0, 0.0);
		IPoint3d n2 = new IPoint3d(2.0, 0.0, 0.0);
		IPoint3d n3 = new IPoint3d(4.0, 0.0, 0.0);
		IPoint3d n4 = new IPoint3d(3.0, 2.0, 0.0);
		IPoint3d n5 = new IPoint3d(2.0, 4.0, 0.0);
		IPoint3d n6 = new IPoint3d(1.0, 2.0, 0.0);
		
		Node nod1 = new Node();
		Node nod2 = new Node();
		Node nod3 = new Node();
		Node nod4 = new Node();
		Node nod5 = new Node();
		Node nod6 = new Node();

		nod1.setPoint(n1); nod1.setLabel("Node 1");
		nod2.setPoint(n2); nod2.setLabel("Node 2");
		nod3.setPoint(n3); nod3.setLabel("Node 3");
		nod4.setPoint(n4); nod4.setLabel("Node 4");
		nod5.setPoint(n5); nod5.setLabel("Node 5");
		nod6.setPoint(n6); nod6.setLabel("Node 6");
		
		ElementNode node1 = new XFEMElementNode();
		ElementNode node2 = new XFEMElementNode();
		ElementNode node3 = new XFEMElementNode();
		ElementNode node4 = new XFEMElementNode();
		ElementNode node5 = new XFEMElementNode();
		ElementNode node6 = new XFEMElementNode();

		node1.setNode(nod1);
		node2.setNode(nod2);
		node3.setNode(nod3);
		node4.setNode(nod4);
		node5.setNode(nod5);
		node6.setNode(nod6);
	
		T6 shapeElem = new T6();
		
		ArrayList<ElementNode> incidence = new ArrayList<ElementNode>();
		incidence.add(node3);
		incidence.add(node6);
		incidence.add(node2);
		incidence.add(node1);
		incidence.add(node4);
		incidence.add(node5);
		
		AnalysisModel anlMod = new PlaneStress();
		
		ConstitutiveModel cstMod = new CohesiveCrackConstModel();
		
		IntegrationOrder iOrder = new IntegrationOrder(3,0,0);
		
		Degeneration dg1 = new PrescribedDegeneration();
		Degeneration dg2 = new PrescribedDegeneration();
		Degeneration dg3 = new PrescribedDegeneration();
		
		element = new XFEMElementT6();
		element.setLabel("Element T6");
		element.setShape(shapeElem);
		element.setIncidence(incidence);
		element.setAnalysisModel(anlMod);
		element.setConstitutiveModel(cstMod);
		element.setIntegrationOrder(iOrder);
		element.addDegeneration(dg1);
		element.addDegeneration(dg2);
		element.addDegeneration(dg3);
		element.initDegenerations();

		InitialIncidence = "";
		ArrayList<ElementNode> incidenceOut = element.getIncidence();
		ListIterator<ElementNode> nodes = incidenceOut.listIterator();
		while(nodes.hasNext()){
			ElementNode node = nodes.next();
			InitialIncidence += node.getLabel()+" ";
		}
		
		getccwNodeLabels = "Node 1 Node 2 Node 3 Node 4 Node 5 Node 6 ";
		
		setccwNodeLabels = "Node 1 Node 2 Node 3 Node 4 Node 5 Node 6 ";
		
		myArea = 8.0;
	}

	/*
	 * Test method for 'br.ufmg.dees.insane.model.femModel.element.XFEMElementT6.getCCWIncidence()'
	 */
	public void testGetCCWIncidence() {
		
		getccwNodeLabelsTested = "";
		ArrayList<ElementNode> ccwIncidence = element.getCCWIncidence();
		ListIterator<ElementNode> nodes = ccwIncidence.listIterator();
		while(nodes.hasNext()){
			ElementNode node = nodes.next();
			getccwNodeLabelsTested += node.getLabel()+" ";
		}
		assertEquals("TEST CCW GET INCIDENCE FAILED",getccwNodeLabels,getccwNodeLabelsTested);
	}
	
	/*
	 * Test method for 'br.ufmg.dees.insane.model.femModel.element.XFEMElementT6.setCCWIncidence()'
	 */
	public void testSetCCWIncidence(){
		
		element.setCCWIncidence();
		setccwNodeLabelsTested = "";
		ArrayList<ElementNode> incidence = element.getIncidence();
		ListIterator<ElementNode> nodes = incidence.listIterator();
		while(nodes.hasNext()){
			ElementNode node = nodes.next();
			setccwNodeLabelsTested += node.getLabel()+" ";
		}
		assertEquals("TEST CCW SET INCIDENCE FAILED",setccwNodeLabels,setccwNodeLabelsTested);
	}
	
	/*
	 * Test method for 'br.ufmg.dees.insane.model.femModel.element.XFEMElementT6.getCCWNodalCoordsDouble()'
	 */
	public void testGetNodalCoordsDouble(){
		
		double[][] a = new double[6][3]; 
		a[0][0] = 4.0;			a[0][1] = 0.0;			a[0][2] = 0.0;
		a[1][0] = 1.0;			a[1][1] = 2.0;			a[1][2] = 0.0;
		a[2][0] = 2.0;			a[2][1] = 0.0;			a[2][2] = 0.0;
		a[3][0] = 0.0;			a[3][1] = 0.0;			a[3][2] = 0.0;
		a[4][0] = 3.0;			a[4][1] = 2.0;			a[4][2] = 0.0;
		a[5][0] = 2.0;			a[5][1] = 4.0;			a[5][2] = 0.0;
	
		double[][] aTested = new double[6][3];
		aTested = element.getNodalCoordsDouble();
		for(int i=0; i<6; i++){
			for(int j=0; j<3; j++){
				assertEquals("TEST GET NODAL COORDS FAILED",a[i][j],aTested[i][j]);
			}
		}
	}
	
	/*
	 * Test method for 'br.ufmg.dees.insane.model.femModel.element.XFEMElementT6.getCCWFacesIncidenceString()'
	 */
	public void testGetFacesIncidenceString(){
		
		String[][] a = new String[3][3];
		a[0][0] = "Node 3";			a[0][1] = "Node 6";			a[0][2] = "Node 2";
		a[1][0] = "Node 2";			a[1][1] = "Node 1";			a[1][2] = "Node 4";
		a[2][0] = "Node 4";			a[2][1] = "Node 5";			a[2][2] = "Node 3";
		
		String[][] aTested = new String[3][3];
		aTested = element.getFacesIncidenceArray();
		for(int i=0; i<3; i++){
			for(int j=0; j<3; j++){
				assertEquals("TEST GET FACES INCID FAILED",a[i][j],aTested[i][j]);
			}
		}
	}
	
	/*
	 * Test method for 'br.ufmg.dees.insane.model.femModel.element.XFEMElementT6.getMyArea()'
	 */
	public void testGetMyArea(){
		
		double myAreaTested = element.getMyArea();
		
		assertEquals("TEST MY AREA FAILED",myArea,myAreaTested);
	}
	
	protected void tearDown() throws Exception {
		
		System.out.println("\n========= TEST GET CCW INCIDENCE ============");
		
		System.out.println("INITIAL INCIDENCE = " + InitialIncidence);
		
		System.out.println("FINAL INCIDENCE = " + getccwNodeLabelsTested);
		
		System.out.println("=============================================");
		
		System.out.println("\n========= TEST SET CCW INCIDENCE ============");
		
		System.out.println("INITIAL INCIDENCE = " + InitialIncidence);
		
		String nodeLabels = "";
		ArrayList<ElementNode> incidenceOut = element.getIncidence();
		ListIterator<ElementNode> nodes = incidenceOut.listIterator();
		while(nodes.hasNext()){
			ElementNode node = nodes.next();
			nodeLabels += node.getLabel()+" ";
		}
		System.out.println("FINAL INCIDENCE = " + nodeLabels);
		
		System.out.println("\n============ TEST GET MY AREA ===============");
		
		System.out.println("SETTED AREA = " + myArea);
		
		System.out.println("GETTED AREA = " + element.getMyArea());
		
		System.out.println("=============================================");
	}

}
