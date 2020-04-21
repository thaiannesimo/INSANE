package br.ufmg.dees.insane.assembler;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;

import junit.framework.TestCase;

public class PhaseFieldTest extends TestCase{
  
  private PhaseFieldFemAssembler assembler;
  private Model model;


  public PhaseFieldTest() {
    this.assembler = new PhaseFieldFemAssembler();
    this.model = new FemModel();
    
  }
  
  public void testNumberEquation() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    spv.addPointValue("PF");
        
    //Nó 1
    Node node = new Node(new IPoint3d(0,0,0));
    node.setLabel("1");
    node.setNodeValues(Node.DOF_LABELS, spv);
    BooleanPointValues bpv = new BooleanPointValues();
    bpv.addPointValue(true);
    bpv.addPointValue(true);
    bpv.addPointValue(true);
    node.setNodeValues(Node.RESTRAINTS, bpv);
    model.add(node);
    
    //Nó 2
    node = new Node(new IPoint3d(1,0,0));
    node.setLabel("2");
    node.setNodeValues(Node.DOF_LABELS, spv);
    bpv = new BooleanPointValues();
    bpv.addPointValue(false);
    bpv.addPointValue(true);
    bpv.addPointValue(false);
    node.setNodeValues(Node.RESTRAINTS, bpv);
    model.add(node);
    
    //Nó 3
    node = new Node(new IPoint3d(1,1,0));
    node.setLabel("3");
    node.setNodeValues(Node.DOF_LABELS, spv);
    bpv = new BooleanPointValues();
    bpv.addPointValue(false);
    bpv.addPointValue(false);
    bpv.addPointValue(false);
    node.setNodeValues(Node.RESTRAINTS, bpv);
    model.add(node);
    
    //Nó 4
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
    
    model = assembler.getModel();
    
    
    //Testando numeração de equações para nó 1
    node = model.getNode("1");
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
    
    //Testando numeração de equações para nó 2
    node = model.getNode("2");
    ipv = (IntPointValues) node.getNodeValues("EQUATIONS");
    eq = new ArrayList<Integer>();
    eq.add(1);
    eq.add(-3);
    eq.add(5);
    
    for (int i = 0; i < ipv.getSize(); i++) {
      int num = ipv.getPointValue().get(i);
      if (!(num == eq.get(i))) {
        System.out.println("ERROR in numbering equations!");
      }
    }
    
    //Testando numeração de equações para nó 3
    node = model.getNode("3");
    ipv = (IntPointValues) node.getNodeValues("EQUATIONS");
    eq = new ArrayList<Integer>();
    eq.add(2);
    eq.add(3);
    eq.add(6);
    
    for (int i = 0; i < ipv.getSize(); i++) {
      int num = ipv.getPointValue().get(i);
      if (!(num == eq.get(i))) {
        System.out.println("ERROR in numbering equations!");
      }
    }
    
    //Testando numeração de equações para nó 4
    node = model.getNode("4");
    ipv = (IntPointValues) node.getNodeValues("EQUATIONS");
    eq = new ArrayList<Integer>();
    eq.add(-4);
    eq.add(4);
    eq.add(-6);
    
    for (int i = 0; i < ipv.getSize(); i++) {
      int num = ipv.getPointValue().get(i);
      if (!(num == eq.get(i))) {
        System.out.println("ERROR in numbering equations!");
      }
    }
        
    
    System.out.println("ok!");
    
    
  }
  
    

}
