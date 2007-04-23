package br.ufmg.dees.insane.model.xfemModel.crackGrowthDirectionLaw;

import java.util.ArrayList;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.PlaneStress;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.CohesiveCrackConstModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.model.femModel.elementNode.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.xfemModel.xfemElement.XFEMElement;
import br.ufmg.dees.insane.model.xfemModel.xfemElement.XFEMElementT6;
import br.ufmg.dees.insane.model.xfemModel.xfemElementNode.XFEMElementNode;
import br.ufmg.dees.insane.shape.T6;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.numericalIntegration.IntegrationOrder;
import junit.framework.TestCase;

public class NonLocalPrincipalStressDirectionTest extends TestCase {
	
	ArrayList<XFEMElement> elements;
	XFEMElement tipElement;
	IPoint3d crackTipPoint;
	IMatrix weightedStress;
	IVector normalDirection;
	double declineL;

	protected void setUp() throws Exception { 
		super.setUp();
		
		IPoint3d n1 = new IPoint3d(0.0, 4.0, 0.0);
		IPoint3d n2 = new IPoint3d(2.0, 4.0, 0.0);
		IPoint3d n3 = new IPoint3d(4.0, 4.0, 0.0);
		IPoint3d n4 = new IPoint3d(1.0, 3.0, 0.0);
		IPoint3d n5 = new IPoint3d(3.0, 3.0, 0.0);
		IPoint3d n6 = new IPoint3d(0.0, 2.0, 0.0);
		IPoint3d n7 = new IPoint3d(2.0, 2.0, 0.0);
		IPoint3d n8 = new IPoint3d(4.0, 2.0, 0.0);
		IPoint3d n9 = new IPoint3d(1.0, 1.0, 0.0);
		IPoint3d n10 = new IPoint3d(3.0, 1.0, 0.0);
		IPoint3d n11 = new IPoint3d(0.0, 0.0, 0.0);
		IPoint3d n12 = new IPoint3d(2.0, 0.0, 0.0);
		IPoint3d n13 = new IPoint3d(4.0, 0.0, 0.0);
		
		Node nod1 = new Node();
		Node nod2 = new Node();
		Node nod3 = new Node();
		Node nod4 = new Node();
		Node nod5 = new Node();
		Node nod6 = new Node();
		Node nod7 = new Node();
		Node nod8 = new Node();
		Node nod9 = new Node();
		Node nod10 = new Node();
		Node nod11 = new Node();
		Node nod12 = new Node();
		Node nod13 = new Node();

		nod1.setPoint(n1); nod1.setLabel("Node 1");
		nod2.setPoint(n2); nod2.setLabel("Node 2");
		nod3.setPoint(n3); nod3.setLabel("Node 3");
		nod4.setPoint(n4); nod4.setLabel("Node 4");
		nod5.setPoint(n5); nod5.setLabel("Node 5");
		nod6.setPoint(n6); nod6.setLabel("Node 6");
		nod7.setPoint(n7); nod7.setLabel("Node 7");
		nod8.setPoint(n8); nod8.setLabel("Node 8");
		nod9.setPoint(n9); nod9.setLabel("Node 9");
		nod10.setPoint(n10); nod10.setLabel("Node 10");
		nod11.setPoint(n11); nod11.setLabel("Node 11");
		nod12.setPoint(n12); nod12.setLabel("Node 12");
		nod13.setPoint(n13); nod13.setLabel("Node 13");
		
		ElementNode node1 = new XFEMElementNode();
		ElementNode node2 = new XFEMElementNode();
		ElementNode node3 = new XFEMElementNode();
		ElementNode node4 = new XFEMElementNode();
		ElementNode node5 = new XFEMElementNode();
		ElementNode node6 = new XFEMElementNode();
		ElementNode node7 = new XFEMElementNode();
		ElementNode node8 = new XFEMElementNode();
		ElementNode node9 = new XFEMElementNode();
		ElementNode node10 = new XFEMElementNode();
		ElementNode node11 = new XFEMElementNode();
		ElementNode node12 = new XFEMElementNode();
		ElementNode node13 = new XFEMElementNode();

		node1.setNode(nod1);
		node2.setNode(nod2);
		node3.setNode(nod3);
		node4.setNode(nod4);
		node5.setNode(nod5);
		node6.setNode(nod6);
		node7.setNode(nod7);
		node8.setNode(nod8);
		node9.setNode(nod9);
		node10.setNode(nod10);
		node11.setNode(nod11);
		node12.setNode(nod12);
		node13.setNode(nod13);
	
		T6 shapeElem = new T6();
		
		ArrayList<ElementNode> incidence1 = new ArrayList<ElementNode>();
		incidence1.add(node1);
		incidence1.add(node4);
		incidence1.add(node7);
		incidence1.add(node5);
		incidence1.add(node3);
		incidence1.add(node2);
		ArrayList<ElementNode> incidence2 = new ArrayList<ElementNode>();
		incidence2.add(node1);
		incidence2.add(node6);
		incidence2.add(node11);
		incidence2.add(node9);
		incidence2.add(node7);
		incidence2.add(node4);
		ArrayList<ElementNode> incidence3 = new ArrayList<ElementNode>();
		incidence3.add(node3);
		incidence3.add(node5);
		incidence3.add(node7);
		incidence3.add(node10);
		incidence3.add(node13);
		incidence3.add(node8);
		ArrayList<ElementNode> incidence4 = new ArrayList<ElementNode>();
		incidence4.add(node11);
		incidence4.add(node12);
		incidence4.add(node13);
		incidence4.add(node10);
		incidence4.add(node7);
		incidence4.add(node9);
		
		AnalysisModel anlMod = new PlaneStress();
		
		ConstitutiveModel cstMod = new CohesiveCrackConstModel();
		
		IntegrationOrder iOrder = new IntegrationOrder(3,0,0);
		
		Degeneration dg1 = new PrescribedDegeneration();
		Degeneration dg2 = new PrescribedDegeneration();
		Degeneration dg3 = new PrescribedDegeneration();
		
		XFEMElement element1 = new XFEMElementT6();
		element1.setLabel("Element 1");
		element1.setShape(shapeElem);
		element1.setIncidence(incidence1);
		element1.setCCWIncidence();
		element1.setAnalysisModel(anlMod);
		element1.setConstitutiveModel(cstMod);
		element1.setIntegrationOrder(iOrder);
		element1.addDegeneration(dg1);
		element1.addDegeneration(dg2);
		element1.addDegeneration(dg3);
		element1.initDegenerations();
		XFEMElement element2 = new XFEMElementT6();
		element2.setLabel("Element 2");
		element2.setShape(shapeElem);
		element2.setIncidence(incidence2);
		element2.setCCWIncidence();
		element2.setAnalysisModel(anlMod);
		element2.setConstitutiveModel(cstMod);
		element2.setIntegrationOrder(iOrder);
		element2.addDegeneration(dg1);
		element2.addDegeneration(dg2);
		element2.addDegeneration(dg3);
		element2.initDegenerations();
		XFEMElement element3 = new XFEMElementT6();
		element3.setLabel("Element 3");
		element3.setShape(shapeElem);
		element3.setIncidence(incidence3);
		element3.setCCWIncidence();
		element3.setAnalysisModel(anlMod);
		element3.setConstitutiveModel(cstMod);
		element3.setIntegrationOrder(iOrder);
		element3.addDegeneration(dg1);
		element3.addDegeneration(dg2);
		element3.addDegeneration(dg3);
		element3.initDegenerations();
		XFEMElement element4 = new XFEMElementT6();
		element4.setLabel("Element 4");
		element4.setShape(shapeElem);
		element4.setIncidence(incidence4);
		element4.setCCWIncidence();
		element4.setAnalysisModel(anlMod);
		element4.setConstitutiveModel(cstMod);
		element4.setIntegrationOrder(iOrder);
		element4.addDegeneration(dg1);
		element4.addDegeneration(dg2);
		element4.addDegeneration(dg3);
		element4.initDegenerations();
		
		
		double[] sVecElem1Point1 = new double[3];  
		sVecElem1Point1[0] = -5.815E02;
		sVecElem1Point1[1] = -2.618E03;
		sVecElem1Point1[2] = 1.121E03;
		IVector stressVecElem1Point1 = new IVector(sVecElem1Point1);
		
		double[] sVecElem1Point2 = new double[3];
		sVecElem1Point2[0] = -1.295E03;
		sVecElem1Point2[1] = -3.761E03;
		sVecElem1Point2[2] = 7.228E-13;
		IVector stressVecElem1Point2 = new IVector(sVecElem1Point2);

		double[] sVecElem1Point3 = new double[3];
		sVecElem1Point3[0] = -5.815E02;
		sVecElem1Point3[1] = -2.618E03;
		sVecElem1Point3[2] = -1.121E03;
		IVector stressVecElem1Point3 = new IVector(sVecElem1Point3);
		
		ArrayList<IVector> sigmasEl1 = new ArrayList<IVector>();
		sigmasEl1.add(0,stressVecElem1Point1);
		sigmasEl1.add(1,stressVecElem1Point2);
		sigmasEl1.add(2,stressVecElem1Point3);
		
		element1.setStress(sigmasEl1);

		double[] sVecElem2Point1 = new double[3];  
		sVecElem2Point1[0] = -1.603E03;
		sVecElem2Point1[1] = -3.697E02;
		sVecElem2Point1[2] = -7.124E02;
		IVector stressVecElem2Point1 = new IVector(sVecElem2Point1);

		double[] sVecElem2Point2 = new double[3];
		sVecElem2Point2[0] = 3.059E02;
		sVecElem2Point2[1] = -3.925E03;
		sVecElem2Point2[2] = -1.339E03;
		IVector stressVecElem2Point2 = new IVector(sVecElem2Point2);
		
		double[] sVecElem2Point3 = new double[3]; 
		sVecElem2Point3[0] = 7.546E02;
		sVecElem2Point3[1] = -4.709E03;
		sVecElem2Point3[2] = -9.484E02;
		IVector stressVecElem2Point3 = new IVector(sVecElem2Point3);
		
		ArrayList<IVector> sigmasEl2 = new ArrayList<IVector>();
		sigmasEl2.add(0,stressVecElem2Point1);
		sigmasEl2.add(1,stressVecElem2Point2);
		sigmasEl2.add(2,stressVecElem2Point3);
		
		element2.setStress(sigmasEl2);

		double[] sVecElem3Point1 = new double[3]; 
		sVecElem3Point1[0] = 3.059E02;
		sVecElem3Point1[1] = -3.925E03;
		sVecElem3Point1[2] = 1.339E03;
		IVector stressVecElem3Point1 = new IVector(sVecElem3Point1);
		
		double[] sVecElem3Point2 = new double[3];   
		sVecElem3Point2[0] = -1.603E03;
		sVecElem3Point2[1] = -3.697E02;
		sVecElem3Point2[2] = 7.124E02;
		IVector stressVecElem3Point2 = new IVector(sVecElem3Point2);
		
		double[] sVecElem3Point3 = new double[3]; 
		sVecElem3Point3[0] = 7.546E02;
		sVecElem3Point3[1] = -4.709E03;
		sVecElem3Point3[2] = 9.484E02;
		IVector stressVecElem3Point3 = new IVector(sVecElem3Point3);
		
		ArrayList<IVector> sigmasEl3 = new ArrayList<IVector>();
		sigmasEl3.add(0,stressVecElem3Point1);
		sigmasEl3.add(1,stressVecElem3Point2);
		sigmasEl3.add(2,stressVecElem3Point3);
		
		element3.setStress(sigmasEl3);
		
		double[] sVecElem4Point1 = new double[3];  
		sVecElem4Point1[0] = 2.756E02;
		sVecElem4Point1[1] = -9.572E02;
		sVecElem4Point1[2] = 2.039E03;
		IVector stressVecElem4Point1 = new IVector(sVecElem4Point1);
		
		double[] sVecElem4Point2 = new double[3]; 
		sVecElem4Point2[0] = 2.756E02;
		sVecElem4Point2[1] = -9.572E02;
		sVecElem4Point2[2] = -2.039E03;
		IVector stressVecElem4Point2 = new IVector(sVecElem4Point2);
		
		double[] sVecElem4Point3 = new double[3]; 
		sVecElem4Point3[0] = 2.991E03;
		sVecElem4Point3[1] = -1.082E03;
		sVecElem4Point3[2] = -1.807E-12;
		IVector stressVecElem4Point3 = new IVector(sVecElem4Point3);
		
		ArrayList<IVector> sigmasEl4 = new ArrayList<IVector>();
		sigmasEl4.add(0,stressVecElem4Point1);
		sigmasEl4.add(1,stressVecElem4Point2);
		sigmasEl4.add(2,stressVecElem4Point3);
		
		element4.setStress(sigmasEl4);
		
		elements = new ArrayList<XFEMElement>();
		elements.add(0,element1);
		elements.add(1,element2);
		elements.add(2,element3);
		elements.add(3,element4);
		
		tipElement = element4;
		crackTipPoint = new IPoint3d(2.0,0.0,0.0);
		declineL = 0.1;
	}

	/*
	 * Test method for 'br.ufmg.dees.insane.model.xfemModel.crackGrowthDirectionLaw.NonLocalPrincipalStressDirection.getWeightedAverageOfStresses(List<XFEMElement>, IPoint3d)'
	 */
	public void testGetWeightedAverageOfStresses() {
		
	}

	/*
	 * Test method for 'br.ufmg.dees.insane.model.xfemModel.crackGrowthDirectionLaw.NonLocalPrincipalStressDirection.getWeightedGaussFunction(IVector, IPoint3d, double)'
	 */
	public void testGetWeightedGaussFunction() {

	}

	protected void tearDown() throws Exception {
		System.out.println("WEIGHTED AVERAGE OF STRESS");
		System.out.println(weightedStress);
		System.out.println("PRINCIPAL DIRECTIONS");
		System.out.println(normalDirection);
	}

}
