/**
 * 
 */
package br.ufmg.dees.insane.assembler;

import static org.junit.Assert.assertEquals;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PlaneStressPhaseFieldStaggeredSolver;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.PhaseFieldPhysicallyNonLinear;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import org.junit.Before;
import org.junit.Test;

/**
 * This class is a test of the PhaseFieldFemAssembler.
 * @author Hugo Mouro Leão
 * @since June, 2020
 *
 */
public class PhaseFieldAssemblerTest {
  
  
  private PhaseFieldFemAssembler assembler;
  private Model model;

  /**
   * @throws java.lang.Exception
   */
  @Before
  public void setUp() throws Exception {
    this.assembler = new PhaseFieldFemAssembler();
    this.model = new FemModel();
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    spv.addPointValue("PF");
        
    //Node 1
    Node node = new Node(new IPoint3d(0,0,0));
    node.setLabel("1");
    node.setNodeValues(Node.DOF_LABELS, spv);
    BooleanPointValues bpv = new BooleanPointValues();
    bpv.addPointValue(true);
    bpv.addPointValue(true);
    bpv.addPointValue(true);
    node.setNodeValues(Node.RESTRAINTS, bpv);
    DoublePointValues dpv = new DoublePointValues();
    dpv.addPointValue(0.0);
    dpv.addPointValue(0.05);
    node.setNodeValues(Node.STATE_VARIABLE, dpv);
    dpv = new DoublePointValues();
    dpv.addPointValue(0.0);
    dpv.addPointValue(0.05);
    dpv.addPointValue(-0.03);
    node.setNodeValues(Node.PRE_STATE_VARIABLE, dpv);
    model.add(node);
    
    //Node 2
    node = new Node(new IPoint3d(1,0,0));
    node.setLabel("2");
    node.setNodeValues(Node.DOF_LABELS, spv);
    bpv = new BooleanPointValues();
    bpv.addPointValue(false);
    bpv.addPointValue(true);
    bpv.addPointValue(false);
    node.setNodeValues(Node.RESTRAINTS, bpv);
    dpv = new DoublePointValues();
    dpv.addPointValue(-0.2);
    dpv.addPointValue(-0.25);
    node.setNodeValues(Node.STATE_VARIABLE, dpv);
    dpv = new DoublePointValues();
    dpv.addPointValue(-0.2);
    dpv.addPointValue(-0.25);
    dpv.addPointValue(0.42);
    node.setNodeValues(Node.PRE_STATE_VARIABLE, dpv);
    model.add(node);
    
    //Node 3
    node = new Node(new IPoint3d(1,1,0));
    node.setLabel("3");
    node.setNodeValues(Node.DOF_LABELS, spv);
    bpv = new BooleanPointValues();
    bpv.addPointValue(false);
    bpv.addPointValue(false);
    bpv.addPointValue(false);
    node.setNodeValues(Node.RESTRAINTS, bpv);
    dpv = new DoublePointValues();
    dpv.addPointValue(0.56);
    dpv.addPointValue(0.98);
    node.setNodeValues(Node.STATE_VARIABLE, dpv);
    dpv = new DoublePointValues();
    dpv.addPointValue(0.56);
    dpv.addPointValue(0.98);
    dpv.addPointValue(-0.2);
    node.setNodeValues(Node.PRE_STATE_VARIABLE, dpv);
    model.add(node);
    
    //Node 4
    node = new Node(new IPoint3d(0,1,0));
    node.setLabel("4");
    node.setNodeValues(Node.DOF_LABELS, spv);
    bpv = new BooleanPointValues();
    bpv.addPointValue(true);
    bpv.addPointValue(false);
    bpv.addPointValue(true);
    node.setNodeValues(Node.RESTRAINTS, bpv);
    dpv = new DoublePointValues();
    dpv.addPointValue(0.7);
    dpv.addPointValue(0.86);
    node.setNodeValues(Node.STATE_VARIABLE, dpv);
    dpv = new DoublePointValues();
    dpv.addPointValue(0.7);
    dpv.addPointValue(0.86);
    dpv.addPointValue(0.45);
    node.setNodeValues(Node.PRE_STATE_VARIABLE, dpv);
    model.add(node);
    assembler.setModel(model);
    PhaseFieldPhysicallyNonLinear pd = new PhaseFieldPhysicallyNonLinear();
    model.setProblemDriver(pd);
    assembler.initAditionalKeys();
    assembler.numberEquations();;
    
    
    //Add state variables for tests
    //This has to be done because method initAditionalKeys set it as zero
    //Node 1
    node = model.getNode("1");
    dpv = new DoublePointValues();
    dpv.addPointValue(-0.03);
    node.setNodeValues(Node.ADDITIONAL_STATE_VARIABLE, dpv);
    
    //Node 2
    node = model.getNode("2");
    dpv = new DoublePointValues();
    dpv.addPointValue(0.42);
    node.setNodeValues(Node.ADDITIONAL_STATE_VARIABLE, dpv);
    
    //Node 3
    node = model.getNode("3");
    dpv = new DoublePointValues();
    dpv.addPointValue(-0.2);
    node.setNodeValues(Node.ADDITIONAL_STATE_VARIABLE, dpv);
    
    //Node 4
    node = model.getNode("4");
    dpv = new DoublePointValues();
    dpv.addPointValue(0.45);
    node.setNodeValues(Node.ADDITIONAL_STATE_VARIABLE, dpv);
    
    
    
    Element elm = Element.createInstance("ParametricElement.Quadrilateral");
    elm.setLabel("element");
    elm.addNode(model.getNode("1"));
    elm.addNode(model.getNode("2"));
    elm.addNode(model.getNode("3"));
    elm.addNode(model.getNode("4"));
    
    AnalysisModel am = AnalysisModel.createInstance("PlaneStressPhaseFieldStaggeredSolver");
    model.setGlobalAnalysisModel(am);
    elm.setAnalysisModel(am);
    elm.setGlobalAnalysisModel(am);
    elm.setDofLabels();
    elm.setElementGlobalIndexes();
    model.add(elm);
    model.getElement("element").setDofLabels();
    
  }

  /**
   * Test method for {@link br.ufmg.dees.insane.assembler.PhaseFieldFemAssembler#numberEquations()}.
   */
  @Test
  public void testNumberEquations() {
    //Verifying equations of node 1
    Node node = model.getNode("1");
    IntPointValues equations = (IntPointValues) node.getNodeValues("EQUATIONS");
    IntPointValues adEquations = (IntPointValues) node.getNodeValues("ADDITIONAL_EQUATIONS");
    assertEquals(equations.getIntPointValue(0), -1, 0.0);
    assertEquals(equations.getIntPointValue(1), -2, 0.0);
    assertEquals(adEquations.getIntPointValue(0), -1, 0.0);

    
    //Verifying equations of node 2
    node = model.getNode("2");
    equations = (IntPointValues) node.getNodeValues("EQUATIONS");
    adEquations = (IntPointValues) node.getNodeValues("ADDITIONAL_EQUATIONS");
    assertEquals(equations.getIntPointValue(0), 1, 0.0);
    assertEquals(equations.getIntPointValue(1), -3, 0.0);
    assertEquals(adEquations.getIntPointValue(0), 1, 0.0);

    //Verifying equations of node 3
    node = model.getNode("3");
    equations = (IntPointValues) node.getNodeValues("EQUATIONS");
    adEquations = (IntPointValues) node.getNodeValues("ADDITIONAL_EQUATIONS");
    assertEquals(equations.getIntPointValue(0), 2, 0.0);
    assertEquals(equations.getIntPointValue(1), 3, 0.0);
    assertEquals(adEquations.getIntPointValue(0), 2, 0.0);
    
    //Verifying equations of node 4
    node = model.getNode("4");
    equations = (IntPointValues) node.getNodeValues("EQUATIONS");
    adEquations = (IntPointValues) node.getNodeValues("ADDITIONAL_EQUATIONS");
    assertEquals(equations.getIntPointValue(0), -4, 0.0);
    assertEquals(equations.getIntPointValue(1), 4, 0.0);
    assertEquals(adEquations.getIntPointValue(0), -2, 0.0);

    
    //Verifying the size of vectors
    assertEquals(4, assembler.getSizeOfXu(), 0.0);
    assertEquals(4, assembler.getSizeOfXp(), 0.0);
    assertEquals(2, assembler.getSizeOfXufi(), 0.0);
    assertEquals(2, assembler.getSizeOfXpfi(), 0.0);
    
  }
  
  /**
   * Test method for {@link br.ufmg.dees.insane.assembler.PhaseFieldFemAssembler#getElementEquations()}.
   */
  @Test
  public void testGetElementEquations() {
    int[] equation = assembler.getElementEquations(model.getElement("element"));
    
    assertEquals(-1, equation[0], 0.0);
    assertEquals(-2, equation[1], 0.0);
    assertEquals(1, equation[2], 0.0);
    assertEquals(-3, equation[3], 0.0);
    assertEquals(2, equation[4], 0.0);
    assertEquals(3, equation[5], 0.0);
    assertEquals(-4, equation[6], 0.0);
    assertEquals(4, equation[7], 0.0); 
  }
  
  /**
   * Test method for {@link br.ufmg.dees.insane.assembler.PhaseFieldFemAssembler#getPFElementEquations()}.
   */
  @Test
  public void testGetPFElementEquations() {
    int[] equation = assembler.getPfElementEquations(model.getElement("element"));
    
    assertEquals(-1, equation[0], 0.0);
    assertEquals(1, equation[1], 0.0);
    assertEquals(2, equation[2], 0.0);
    assertEquals(-2, equation[3], 0.0);
  }
  
  /**
   * Test method for {@link br.ufmg.dees.insane.assembler.PhaseFieldFemAssembler#getXu()}.
   */
  @Test
  public void testGetXu() {
   IVector Xu = assembler.getXu();
   
   assertEquals(-0.2, Xu.getElement(0), 0.0);
   assertEquals(0.56, Xu.getElement(1), 0.0);
   assertEquals(0.98, Xu.getElement(2), 0.0);
   assertEquals(0.86, Xu.getElement(3), 0.0);
 
    
  }
  
  /**
   * Test method for {@link br.ufmg.dees.insane.assembler.PhaseFieldFemAssembler#getXufi()}.
   */
  @Test
  public void testGetXufi() {
    IVector Xufi = assembler.getXufi();
    assertEquals(0.42, Xufi.getElement(0), 0.0);
    assertEquals(-0.2, Xufi.getElement(1), 0.0);
  }
  
  /**
   * Test method for {@link br.ufmg.dees.insane.assembler.PhaseFieldFemAssembler#getXp()}.
   */
  @Test
  public void testGetXp() {
    IVector Xp = assembler.getXp();
    assertEquals(0.0, Xp.getElement(0), 0.0);
    assertEquals(0.05, Xp.getElement(1), 0.0);
    assertEquals(-0.25, Xp.getElement(2), 0.0);
    assertEquals(0.7, Xp.getElement(3), 0.0);
  }
  
  /**
   * Test method for {@link br.ufmg.dees.insane.assembler.PhaseFieldFemAssembler#getXpfi()}.
   */
  @Test
  public void testGetXpfi() {
    IVector Xpfi = assembler.getXpfi();
    assertEquals(-0.03, Xpfi.getElement(0), 0.0);
    assertEquals(0.45, Xpfi.getElement(1), 0.0);
  }


}
