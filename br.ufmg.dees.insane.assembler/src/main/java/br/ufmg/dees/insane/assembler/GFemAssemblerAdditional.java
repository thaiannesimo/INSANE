package br.ufmg.dees.insane.assembler;

import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

import java.util.ArrayList;
import java.util.ListIterator;

public class GFemAssemblerAdditional extends GFemAssembler {
  
  private static final long serialVersionUID = 1L;

  public GFemAssemblerAdditional() {
    super();
    // TODO Auto-generated constructor stub
  }

  @Override
  public void setXu(IVector xu) {
    Node node;
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      node = nodes.next();
      ArrayList<Double> tempStateVariable = new ArrayList<Double>();
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
          tempStateVariable.add(xu.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
        } else if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) < 0) {
          tempStateVariable.add(0.0);
        }
      }
      node.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).setPointValueAsDouble(tempStateVariable);
    }
  }
  
  @Override
  public IVector getXu() {
    IVector aux = new IVector(this.getSizeOfXu());
    aux.zero();
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    // int j = 0;
    int k;
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.ADDITIONAL_STATE_VARIABLE)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          k = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (k > 0) {
            aux.setElement(k - 1, node.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(i));
            // if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
            // aux.setElement(j,
            // node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i));
            // j++;
          }
        }
      }
    }
    return (aux);
  }
  
  @Override
  public void setXp() {
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE) && node.nodeValuesContainsKey(Node.ADDITIONAL_STATE_VARIABLE)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          double value = node.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(i) + node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(i);
          ((DoublePointValues) node.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE)).setPointValueAsDouble(i, value);
        }
      }
    }
  }
  
  @Override
  public void setNu(IVector ru) {
    Node node;
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      node = nodes.next();
      ArrayList<Double> tempStateVariable = new ArrayList<Double>();
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) < 0) {
          tempStateVariable.add(ru.getElement((-node.getNodeValues(Node.EQUATIONS).getIntPointValue(i)) - 1));
        } else if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C) && node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i) != 0) {
          double force = node.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(i) * node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i);
          tempStateVariable.add(-force);
        } else {
          tempStateVariable.add(0.0);
        }
        node.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE).setPointValueAsDouble(tempStateVariable);
      }
    }
  }

}
