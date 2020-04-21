/**
 * 
 */
package br.ufmg.dees.insane.assembler;

import static org.junit.Assert.*;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;

import org.junit.Before;
import org.junit.Test;

/**
 * @author Hugo Mouro Leão.
 *
 */
public class PhaseFieldTest {
  
  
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
    model.add(node);
    assembler.setModel(model);
    assembler.numberEquations();
  }

  /**
   * Test method for {@link br.ufmg.dees.insane.assembler.PhaseFieldFemAssembler#numberEquations()}.
   */
  @Test
  public void testNumberEquations() {
    //Verifying equations of node 1
    Node node = model.getNode("1");
    IntPointValues ipv = (IntPointValues) node.getNodeValues("EQUATIONS");
    ArrayList<Integer> eq = new ArrayList<Integer>();
    eq.add(-1);
    eq.add(-2);
    eq.add(-5);
    
    for (int i = 0; i < ipv.getSize(); i++) {
      int num = ipv.getPointValue().get(i);
      if (!(num == eq.get(i))) {
        System.out.println("ERRO!");
      }
    }
    
    //Verifying equations of node 2
    node = model.getNode("2");
    ipv = (IntPointValues) node.getNodeValues("EQUATIONS");
    eq = new ArrayList<Integer>();
    eq.add(1);
    eq.add(-3);
    eq.add(5);
    
    for (int i = 0; i < ipv.getSize(); i++) {
      int num = ipv.getPointValue().get(i);
      assertEquals(eq.get(i), num, 0.0);
    }
    
    //Verifying equations of node 3
    node = model.getNode("3");
    ipv = (IntPointValues) node.getNodeValues("EQUATIONS");
    eq = new ArrayList<Integer>();
    eq.add(2);
    eq.add(3);
    eq.add(6);
    
    for (int i = 0; i < ipv.getSize(); i++) {
      int num = ipv.getPointValue().get(i);
      assertEquals(eq.get(i), num, 0.0);
    }
    
    //Verifying equations of node 4
    node = model.getNode("4");
    ipv = (IntPointValues) node.getNodeValues("EQUATIONS");
    eq = new ArrayList<Integer>();
    eq.add(-4);
    eq.add(4);
    eq.add(-6);
    
    for (int i = 0; i < ipv.getSize(); i++) {
      int num = ipv.getPointValue().get(i);
      assertEquals(eq.get(i), num, 0.0);
    }
        
    //Verifying the last displacement equations
    assertEquals(-4, assembler.getLastDispNegativeEquations(), 0.0);
    assertEquals(4, assembler.getLastDispPositiveEquations(), 0.0);
    
  }

}
