package br.ufmg.dees.insane.model.femmodel.element;

import static org.junit.Assert.assertEquals;

import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.Q4;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;

import org.junit.Before;
import org.junit.Test;

public class QuadrilateralTest {
  
  private Element e1, e2, e3, e4, e5, e6;
 
  /**
   * Set up the data.
   */
  @Before
  public void setup() {
    Node n1 = new Node(new IPoint3d(0, 0, 0));
    n1.setLabel("1");
    Node n2 = new Node(new IPoint3d(3.3333333333333, 0.0, 0.0));
    n2.setLabel("2");
    Node n3 = new Node(new IPoint3d(6.6666666666667, 0.0, 0.0));
    n3.setLabel("3");
    Node n4 = new Node(new IPoint3d(10.0, 0.0, 0.0));
    n4.setLabel("4");
    Node n5 = new Node(new IPoint3d(0.0, 3.0, 0.0));
    n5.setLabel("5");
    Node n6 = new Node(new IPoint3d(3.3333333333333, 3.0, 0.0));
    n6.setLabel("6");
    Node n7 = new Node(new IPoint3d(6.6666666666667, 3.0, 0.0));
    n7.setLabel("7");
    Node n8 = new Node(new IPoint3d(10.0, 3.0, 0.0));
    n8.setLabel("8");
    Node n9 = new Node(new IPoint3d(0.0, 6.0, 0.0));
    n9.setLabel("9");
    Node n10 = new Node(new IPoint3d(3.3333333333333, 6.0, 0.0));
    n10.setLabel("10");
    Node n11 = new Node(new IPoint3d(6.6666666666667, 6.0, 0.0));
    n11.setLabel("11");
    Node n12 = new Node(new IPoint3d(10.0, 6.0, 0.0));
    n12.setLabel("12");
    
    e1 = new Quadrilateral();
    e1.setLabel("1");
    e1.addNode(n1);
    e1.addNode(n2);
    e1.addNode(n6);
    e1.addNode(n5);
    e1.setShape(new Q4());
    
    e2 = new Quadrilateral();
    e2.setLabel("2");
    e2.addNode(n2);
    e2.addNode(n3);
    e2.addNode(n7);
    e2.addNode(n6);
    e2.setShape(new Q4());
    
    e3 = new Quadrilateral();
    e3.setLabel("3");
    e3.addNode(n3);
    e3.addNode(n4);
    e3.addNode(n8);
    e3.addNode(n7);
    e3.setShape(new Q4());
    
    e4 = new Quadrilateral();
    e4.setLabel("4");
    e4.addNode(n5);
    e4.addNode(n6);
    e4.addNode(n10);
    e4.addNode(n9);
    e4.setShape(new Q4());
    
    e5 = new Quadrilateral();
    e5.setLabel("5");
    e5.addNode(n6);
    e5.addNode(n7);
    e5.addNode(n11);
    e5.addNode(n10);
    e5.setShape(new Q4());
    
    e6 = new Quadrilateral();
    e6.setLabel("6");
    e6.addNode(n7);
    e6.addNode(n8);
    e6.addNode(n12);
    e6.addNode(n11);
    e6.setShape(new Q4());
  }
  
  @Test
  public void testExtrapolatesToNodes() {
    //    ArrayList<INaturalCoords> natCoords, ArrayList<Double> value
    
    double csi1 = 1 / Math.sqrt(3);
    
    // informations of element #1
    ArrayList<INaturalCoords> listNC = new ArrayList<INaturalCoords>();

    INaturalCoords ncP1 = new INaturalCoords();
    ncP1.setCsi1(-csi1);
    ncP1.setCsi2(-csi1);
    listNC.add(ncP1);

    INaturalCoords ncP2 = new INaturalCoords();
    ncP2.setCsi1(csi1);
    ncP2.setCsi2(-csi1);
    listNC.add(ncP2);
    
    INaturalCoords ncP3 = new INaturalCoords();
    ncP3.setCsi1(csi1);
    ncP3.setCsi2(csi1);
    listNC.add(ncP3);
    
    INaturalCoords ncP4 = new INaturalCoords();
    ncP4.setCsi1(-csi1);
    ncP4.setCsi2(csi1);
    listNC.add(ncP4);
    
    ArrayList<Double> stressE1 = new ArrayList<Double>();
    stressE1.add(52.59);
    stressE1.add(55.59);
    stressE1.add(20.13);
    stressE1.add(18.84);
    
    IVector vE1 = new IVector(4);
    vE1.addElement(0, 63.61618460684288);
    vE1.addElement(1, 69.89643358907811);
    vE1.addElement(2, 7.393815393157125);
    vE1.addElement(3, 6.243566410921888);
    
    assertEquals(vE1, e1.extrapolatesToNodes(listNC, stressE1));
    
    ArrayList<Double> stressE2 = new ArrayList<Double>();
    stressE2.add(37.10);
    stressE2.add(34.59);
    stressE2.add(19.35);
    stressE2.add(21.20);
    
    IVector vE2 = new IVector(4);
    vE2.addElement(0, 43.926950917173784);
    vE2.addElement(1, 39.161080156673634);
    vE2.addElement(2, 13.183049082826217);
    vE2.addElement(3, 15.968919843326365);
    
    assertEquals(vE2, e2.extrapolatesToNodes(listNC, stressE2));

    ArrayList<Double> stressE3 = new ArrayList<Double>();
    stressE3.add(14.90);
    stressE3.add(14.93);
    stressE3.add(12.74);
    stressE3.add(13.99);
    
    IVector vE3 = new IVector(4);
    vE3.addElement(0, 15.050614872174387);
    vE3.addElement(1, 15.914063879557373);
    vE3.addElement(2, 11.309385127825616);
    vE3.addElement(3, 14.285936120442626);
    
    assertEquals(vE3, e3.extrapolatesToNodes(listNC, stressE3));

    ArrayList<Double> stressE4 = new ArrayList<Double>();
    stressE4.add(19.90);
    stressE4.add(21.16);
    stressE4.add(54.98);
    stressE4.add(52.09);
    
    IVector vE4 = new IVector(4);
    vE4.addElement(0, 7.874828835241896);
    vE4.addElement(1, 9.023834260947321);
    vE4.addElement(2, 68.63517116475809);
    vE4.addElement(3, 62.59616573905268);
    
    assertEquals(vE4, e4.extrapolatesToNodes(listNC, stressE4));

    ArrayList<Double> stressE5 = new ArrayList<Double>();
    stressE5.add(14.82);
    stressE5.add(13.89);
    stressE5.add(33.47);
    stressE5.add(37.37);
    
    IVector vE5 = new IVector(4);
    vE5.addElement(0, 6.508626219420222);
    vE5.addElement(1, 6.780723519141382);
    vE5.addElement(2, 38.81137378057978);
    vE5.addElement(3, 47.449276480858614);
    
    assertEquals(vE5, e5.extrapolatesToNodes(listNC, stressE5));

    ArrayList<Double> stressE6 = new ArrayList<Double>();
    stressE6.add(16.45);
    stressE6.add(30.96);
    stressE6.add(38.40);
    stressE6.add(21.88);
    
    IVector vE6 = new IVector(4);
    vE6.addElement(0, 9.420742386931575);
    vE6.addElement(1, 33.278510666362706);
    vE6.addElement(2, 47.43925761306842);
    vE6.addElement(3, 17.5514893336373);
    
    assertEquals(vE6, e6.extrapolatesToNodes(listNC, stressE6));
  }
}
