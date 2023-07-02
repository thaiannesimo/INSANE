/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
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

package br.ufmg.dees.insane.persistence;

import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.IsotropicConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.degeneration.BemDegenerationForCsda;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.VonMises;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawExponentialForCsda;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.Bem3dCellWithEmbeddedDiscont;
import br.ufmg.dees.insane.model.bemmodel.element.BemConstantElement;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.element.BemElementWithEmbeddedDiscont;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.iterativestrategy.DisplacementControl;
import br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Serializable;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Observable;
import java.util.Observer;

import org.hamcrest.core.IsInstanceOf;

/**
* A class representing persistence using txt files.
* 
* @author Alisson, Ramon, Rodrigo.
* @since June 2022.
*/
@SuppressWarnings("deprecation")
public class PersistenceAsBem extends Observable implements Persistence, Observer, Serializable {

 private static final long serialVersionUID = 1L;
 private PersistenceAsXml persistence;
 
  /**
   * Constructor.
   */
  public PersistenceAsBem(PersistenceAsXml p) {
    this.persistence = p;
    this.persistence.setId("local");
    this.persistence.setPath(p.getPath());
    this.persistence.setSubPath(p.getSubPath());
  }
  
  @Override
  public void fillInsaneFromFile(String file) throws Exception {
    // TODO Auto-generated method stub
    
  }
  @Override
  public void fillFileFromModelOutputData() throws Exception {
    // TODO Auto-generated method stub
    
  }
  @Override
  public void update(Observable o, Object arg) {

    File newdirPath = new File(this.persistence.getPath());
    if (newdirPath.mkdir()) {
      // TODO
    }
    File newdir0 = new File(newdirPath.getAbsolutePath() + File.separator + "RESULTS");
    if (newdir0.mkdir()) {
      // TODO
    }
    File newdir1;
    newdir1 = new File(newdir0.getAbsolutePath() + File.separator + this.persistence.getSubPath());
    if (newdir1.mkdir()) {
      // TODO
    }
    File newdir2 = new File(newdir1 + File.separator + "OutputPerStep");
    if (newdir2.mkdir()) {
      // TODO
    }
    File newdir3 = new File(newdir1 + File.separator + "NodalResults");
    if (newdir3.mkdir()) {
      // TODO
    }

    // rps
//    if (((StaticEquilibriumPath) persistence.getSolution()).getCurrentStep() == 0) {
//      System.out.println("*** PersistenceAsBem:update ***");
//      System.out.println("newdirPath: " + this.persistence.getPath());
//      System.out.println("newdir0   : " + newdirPath.getAbsolutePath() + File.separator + "RESULTS");
//      System.out.println("newdir1   : " + newdir0.getAbsolutePath() + File.separator + this.persistence.getSubPath());
//      System.out.println("newdir2   : " + newdir1 + File.separator + "OutputPerStep");
//      System.out.println("newdir3   : " + newdir1 + File.separator + "NodalResults");
//    }
    // rps
    //String fsep = System.getProperty("file.separator");
    //fsep = fsep.concat(fsep);

    if (this.persistence.getSolution() instanceof StaticEquilibriumPath) {

      String label = ((StaticEquilibriumPath)this.persistence.getSolution()).getNumMaxSteps() + "_" + ((StaticEquilibriumPath)this.persistence.getSolution()).getCurrentStep();
      this.persistence.getModel().setLabel(label);
      int step = ((StaticEquilibriumPath)this.persistence.getSolution()).getCurrentStep();
      writeTestSolution(step, newdir2);
      writeNodalResults(newdir3, step, ((StaticEquilibriumPath)this.persistence.getSolution()).getStep().getLoadFactorTotal());
            
//      Solution solution = (StaticEquilibriumPath)this.persistence.getSolution();
//      Model model = this.persistence.getModel();
//      String path = this.persistence.getPath();
//      CompactOutput.writeTestSolution(model, solution, path);

    }
    
  } //--end update

   
  
  
  public void writeTestSolution(int step, File newdir2) {
  
    String name = this.persistence.getSubPath() + "_step" + step;
    String fsep = System.getProperty("file.separator");
    fsep = fsep.concat(fsep);

    try {
      File file = new File(newdir2 + fsep, name + ".txt");
      if (file.exists()) {
        (file).delete();
      }
      
      FileWriter fstream;
      fstream = new FileWriter(file);
      BufferedWriter out = new BufferedWriter(fstream);

      out.write("------------------------------------------------------------------------------------------------\n\n");
      out.write(printModelInfo(this.persistence.getModel(), this.persistence.getSubPath(), true));
      out.write("\n\n------------------------------------------------------------------------------------------------");
      if (step == 0) {
        out.write(printCoordinates(this.persistence.getModel(), true));
        out.write(printElementsNodesNumbers(this.persistence.getModel(), true));        
      } else {
        out.write(printStateVariables(this.persistence.getModel(), true)); 
      }
//      out.write(printPreviousVariable(model, Degeneration.IVAR, SolverPreDefinedModel.getWrite()));
//      out.write(printPreviousVariable(model, Degeneration.DIVAR, SolverPreDefinedModel.getWrite()));

      out.close();

    } catch (IOException e) {
      throw new UnsupportedOperationException("Exception.");
    }
  }
  
  
  public void writeNodalResults(File newdir3, int currentStep, double loadFactorTotal) {

    writeDiscontElemFile(this.persistence.getModel(), newdir3, currentStep, loadFactorTotal);
    writeActiveDiscontElemFile(this.persistence.getModel(), newdir3, currentStep, loadFactorTotal);
    
    IterativeStrategy[] itS = ((StaticEquilibriumPath) persistence.solution).getIterativeStrategy();
    String nodeControlLabel = "";
    if (itS[0] instanceof DisplacementControl) {
      nodeControlLabel = ((DisplacementControl) itS[0]).getNodeControl();
    }
    
    DecimalFormat fmt = new DecimalFormat("0.0000000000E00");
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator('.');
    fmt.setDecimalFormatSymbols(fsym);
    String fsep = System.getProperty("file.separator");
    fsep = fsep.concat(fsep);
    BemModel bm = (BemModel) this.persistence.getModel();
    
    for (Node n : this.persistence.getModel().getNodesList()) {
      BemNode bnode = (BemNode) n;
      boolean printResult = false;
      if (bm.getPrintNodalResultList().contains(n.getLabel()) || bnode.getLabel().equals(nodeControlLabel)   ) {
        printResult = true;
      }
            
      //**************************************************************************** limita saída a nós de interesse
//      if (n.getLabel().equals(nodeControlLabel) || n.getLabel().equals("1434")) { 
      if (printResult) {
        
        int numberOfDoF = n.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue().size();
        int numberOfIntVar = 0;
        int numberOfDualIntVar = 0;

        String stateVar = "";
        String ivar = "";
        String divar = "";
        //String discontNormal = "";
        //String displJump = "";
        //String gradPhi = "";

        // Write displacements values:

        for (int i = 0; i < numberOfDoF; i++) {
          double dispComp = n.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue().get(i);
          stateVar += fmt.format(dispComp) + " \t";
        }
        BemNode bn = (BemNode) n;

        // Write strain values:

        if (bn.getDgn().getRepresentation().getConstitutiveVariables().containsKey(Degeneration.IVAR)) {
          if (bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.IVAR) instanceof IVector) {
            IVector v = (IVector) bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.IVAR);
            numberOfIntVar = v.getSize();
            for (int i = 0; i < v.getSize(); i++) {
              ivar += fmt.format(v.getElement(i)) + " \t";
            }
          }
          if (bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.IVAR) instanceof Tensor) {
            IMatrix m = ((Tensor) bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.IVAR))
                .getTensor();
            for (int i = 0; i < m.getNumRow(); i++) {
              for (int j = 0; j < m.getNumCol(); j++) {
                ivar += fmt.format(m.getElement(i, j)) + " \t";
              }
            }
          }
        }

        // Write stress values:

        if (bn.getDgn().getRepresentation().getConstitutiveVariables().containsKey(Degeneration.DIVAR)) {
          if (bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.DIVAR) instanceof IVector) {
            IVector v = (IVector) bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.DIVAR);
            numberOfDualIntVar = v.getSize();
            for (int i = 0; i < v.getSize(); i++) {
              divar += fmt.format(v.getElement(i)) + "  ";
            }
          }
          if (bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.DIVAR) instanceof Tensor) {
            IMatrix m = ((Tensor) bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.DIVAR))
                .getTensor();
            for (int i = 0; i < m.getNumRow(); i++) {
              for (int j = 0; j < m.getNumCol(); j++) {
                divar += fmt.format(m.getElement(i, j)) + "  ";
              }
            }
          }
        }

        try {
          File file = new File(newdir3, "node" + n.getLabel() + ".txt");
          if (file.exists() && currentStep == 0) {
            file.delete();
          }

          if (currentStep == 0) {

            FileWriter fstream = new FileWriter(file);
            BufferedWriter out = new BufferedWriter(fstream);
            out.write("\nN O D E    " + n.getLabel() + "  -  (" + n.getX() + ";  " + n.getY() + ";  " + n.getZ() +")  - "+ this.persistence.getSubPath() +"\n\n");

            out.write(" Step, Load Factor, State Variables, Internal Variables and Dual Internal Variables:" + "\n\n\n");
            String spaces21 = "                     ";
            String spaces22 = "                      ";
            
            if (numberOfDoF == 2 && numberOfIntVar == 3 && numberOfDualIntVar == 3) {
            out.write(" " + "Step" + "    " + "LF" + spaces22 + "U1" + spaces22 + "U2" + spaces22 + "E11" + spaces21
                + "E22" + spaces21 + "E12" + spaces21 + "S11" + spaces21 + "S22" + spaces21 + "S12" + spaces21 + "\n");
            }
            if (numberOfDoF == 3 && numberOfIntVar == 6 && numberOfDualIntVar == 6) {
              out.write(" " + "Step" + "    " + "LF" + spaces22 + "U1" + spaces22 + "U2" + spaces22 + "U3" 
                + spaces22 + "E11" + spaces21 + "E22" + spaces21 + "E33" + spaces21 + "E12" + spaces21 + "E13" + spaces21 + "E23" + spaces21
                + "S11" + spaces21 + "S22" + spaces21 + "S33" + spaces21 + "S12" + spaces21 + "S13" + spaces21 + "S23" + spaces21 + "\n");
            }
            out.close();
          }

          FileWriter fstream = new FileWriter(file, true);
          BufferedWriter out = new BufferedWriter(fstream);
          String s = " " + currentStep + " \t" + fmt.format(loadFactorTotal) + " \t" + stateVar + ivar + divar;

          out.write(s + "\n");
          out.close();

        } catch (IOException e) {
          throw new UnsupportedOperationException("Exception.");
        }
                
      } //--- write only some node results
      
    }
  }
  
  
  /**
   * printModelInfo.
   * @param model A BemModel.
   * @param subPath A String.
   * @param print A boolean.
   * @return A string to be printed.
   */
  public static String printModelInfo(Model model, String subPath, boolean print) {
    String s = "";
    if (print) {
      s += "MODEL OVERVIEW: " + subPath + "\n" + model.toString();
      Material m = model.getMaterialsList().get(0);
      s += "\n\nMaterial: " + m.getClass().getSimpleName() + "\n";
      if (m.getMaterialValues().containsKey(Material.CONDUCTIVITY)) {
        s += "C: " + m.getMaterialValues(Material.CONDUCTIVITY) + "\t";
      }
      if (m.getMaterialValues().containsKey(Material.ELASTICITY)) {
        s += "E: " + m.getMaterialValues(Material.ELASTICITY) + "\t";
      }
      if (m.getMaterialValues().containsKey(Material.POISSON)) {
        s += "nu: " + m.getMaterialValues(Material.POISSON) + "\t";
      }
      if (m.getMaterialValues().containsKey(VonMises.YIELDING)) {
        s += "Y: " + m.getMaterialValues(VonMises.YIELDING) + "\t";
      }
      if (m.getMaterialValues().containsKey(VonMises.HARDENING_MODULUS)) {
        s += "H: " + m.getMaterialValues(VonMises.HARDENING_MODULUS) + "\t";
      }
    }
    return s;
  }

    
  /**
  * printCoordinates.
  * @param model A BemModel.
  * @param print A boolean.
  * @return A string to be printed.
  */
  public static String printCoordinates(Model model, boolean print) {
   String s = "";
   if (print) {
     s += "\n\nNODE INFORMATION\n";
     for (Node n : model.getNodesList()) {
       s += printCompactNodeInfo(n, print);
     }

     if (((BemModel) model).getGeometricNodesList().size() != 0) {
       s += "\n\nGeometric Nodes:\n";
       for (Node n : ((BemModel) model).getGeometricNodesList()) {
         s += printCompactNodeInfo(n, print);
       }
     }

     s += "\n\n------------------------------------------------------------------------------------------------";
   }
   return s;
  }

  
  /**
   * printCompactNodeInfo.
   * @param node A BemNode.
   * @param print A boolean.
   * @return A string to be printed.
   */
  public static String printCompactNodeInfo(Node node, boolean print) {
    
    DecimalFormat fmt = new DecimalFormat("0.00000000");
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator('.');
    fmt.setDecimalFormatSymbols(fsym);
    String fsep = System.getProperty("file.separator");
    fsep = fsep.concat(fsep);
 
    String s = "";
    if (print) {
      s += "\n";
      s += node.getLabel();
      BemNode bn = ((BemNode) node);
      if (!bn.isInternal()) {
        if (node.getNodeValues().containsKey(Node.RESTRAINTS)) {
          ArrayList <Boolean> bpv = node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue();
          for (int i = 0; i < bpv.size(); i++) {
            s += "\t" + bpv.get(i);
          }
        }
      } else {
        if (node.getNodeValues().containsKey(Node.DOF_LABELS)) {
          int size = node.getNodeValues(Node.DOF_LABELS).getSize();
          for (int i = 0; i < size; i++) {
            s += "\t" + "(int)";
          }
        }
      }

      for (int i = 0; i < node.getCoords().length; i++) {
        s += "\t" + fmt.format(node.getCoords()[i]);
      }
    }
    return s;
  }

  /**
   * printElementsNodesNumbers.
   * @param model A BemModel.
   * @param print A boolean.
   * @return A string to be printed.
   */
  public static String printElementsNodesNumbers(Model model, boolean print) {
    String s = "";
    if (print) {
      s += "\n\nELEMENT INFORMATION:";
      for (Element e : model.getElementsList()) {
        s += printCompactElementInfo(e, print);
      }
      s += "\n\n------------------------------------------------------------------------------------------------";
    }
    return s;
  }
  
  /**
   * printCompactElementInfo.
   * @param element A BemElement.
   * @param print A boolean.
   * @return A string to be printed.
   */
  public static String printCompactElementInfo(Element element, boolean print) {
    String s = "";
    if (print) {
      s += "\n\n";
      s += element.getLabel();

      BemElement be = ((BemElement) element);
      if (be.isActive()) {
        s += " >> Active";
      } else {
        s += " >> Inactive";
      }
      s += " >> " + element.getShape().getClass().getSimpleName();
      if (element.getElementValues().containsKey(Element.LAMBDA)
          && element.getElementValues(Element.LAMBDA) != null) {
        s += " >> lambda = ";
        double[] lb = (double[]) element.getElementValues(Element.LAMBDA);
        for (int j = 0; j < lb.length; j++) {
          s += " " + lb[j];
        }
      }
      if (be.isInternal()) {
        s += " >> Internal";
      }
//      if (be.getFieldLabel() != null) {
//        s += " >> Field label: " + be.getFieldLabel();
//      }
      if (!be.isInternal()) {
        for (int i = 0; i < element.getIncidence().size(); i++) {
          s += "\n" + element.getIncidence().get(i).getNode().getLabel();
          if (element.getIncidence().get(i).getElementNodeValues().containsKey(ElementNode.TRACTION_PRESCRIBED)) {
            ArrayList<Boolean> bpv = element.getIncidence().get(i).getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue();
            for (int j = 0; j < bpv.size(); j++) {
              s += "\t" + bpv.get(j);
            }
          }
          if (element.getIncidence().get(i).getElementNodeValues().containsKey(ElementNode.DUAL_VARIABLE)) {
            ArrayList<Double> array = element.getIncidence().get(i).getElementNodeValues(ElementNode.DUAL_VARIABLE).getDoublePointValue();
            for (int j = 0; j < array.size(); j++) {
              s += "\t" + array.get(j);
            }
          }
        }
      } else {
        s += "\n";
        for (int i = 0; i < element.getIncidence().size(); i++) {
          s += element.getIncidence().get(i).getNode().getLabel() + " ";
        }
        if (element instanceof BemConstantElement) {
          s += "(Collocation Point); ";
          for (int i = 0; i < ((BemConstantElement) element).getGeometricIncidences().size(); i++) {
            s += ((BemConstantElement) element).getGeometricIncidences().get(i).getNode().getLabel() + " ";
          }
          s += "(Geometric Nodes) ";
        }
      }
    }
    return s;
  }
  
  /**
   * printStateVariables.
   * @param model A BemModel.
   * @param print A boolean.
   * @return A string to be printed.
   */
  public static String printStateVariables(Model model, boolean print) {
    String s = "";
    if (print) {
      s += "\n\nNODAL STATE VARIABLE\n";
      for (Node n : model.getNodesList()) {
        s += "\n" + n.getLabel() + "\t";
        for (int i = 0; i < n.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue().size(); i++) {
          s += n.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue().get(i) + "\t";
        }
      }

      if (((BemModel) model).getGeometricNodesList().size() != 0) {
        s += "\n\nGeometric Nodes extrapolated values:\n";
        for (Node n : ((BemModel) model).getGeometricNodesList()) {
          s += "\n" + n.getLabel() + "\t";
          for (int i = 0; i < n.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue().size(); i++) {
            s += n.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue().get(i) + "\t";
          }
        }
      }

      s += "\n\n------------------------------------------------------------------------------------------------";
    }
    return s;
  }
  
  
  /**
   * A method to write discontinuity tracking parameters.
   * 
   * @param model A BemModel.
   * @param path A string.
   * @param currentStep An integer.
   * @param loadFactorTotal A double.
   */
//  private static void writeDiscontElemFile(Model model, String path, int currentStep, double loadFactorTotal) {
  private void writeDiscontElemFile(Model model, File newdir3, int currentStep, double loadFactorTotal) {
    
    DecimalFormat fmt = new DecimalFormat("0.000000E00");
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator('.');
    fmt.setDecimalFormatSymbols(fsym);
    String fsep = System.getProperty("file.separator");
    fsep = fsep.concat(fsep);
    DecimalFormat fmt2 = new DecimalFormat("0.000");
    fmt2.setDecimalFormatSymbols(fsym);
    
    
    try {
//      (new File(SolverPreDefinedModel.MAIN_FOLDER + "RESULTS" + fsep + path + fsep)).mkdirs();
//      File file = new File(SolverPreDefinedModel.MAIN_FOLDER + "RESULTS" + fsep + path + fsep, "Discontinuity_track.txt");
      File file = new File(newdir3 + fsep, "Discontinuity_track.txt");
      if (file.exists() && currentStep == 0) {
        file.delete();
      }

      FileWriter fstream = new FileWriter(file, true);
      BufferedWriter out = new BufferedWriter(fstream);
      
      if (currentStep == 0) {
        out.write("\n *******************************  ACTIVE CELLS WITH EMBEDDED DISCONTINUITY  ******************************************");
        out.write("\n ===================================================================================================================== \n\n");
      }
      out.write(" ********  STEP:  " + currentStep + ";    LF: " + fmt.format(loadFactorTotal) + " ********\n");

//      for (int i = 0; i < model.getElementsList().size(); i++) {
//        Element elem = model.getElementsList().get(i);
        
      for (int i = 0; i < ((BemModel) model).getCellsList().size(); i++) {
        Element elem = ((BemModel) model).getCellsList().get(i);        
       
        if ((((BemElement) elem).isActive() && elem instanceof BemElementWithEmbeddedDiscont) || (((BemElement) elem).isActive() && elem instanceof Bem3dCellWithEmbeddedDiscont)) {

          out.write("\n\n  ****** CELL:  " + elem.getLabel() + "    \t" + " node:");
          for (int j = 0; j < elem.getIncidence().size(); j++) {
            out.write("  " + elem.getIncidence().get(j).getLabel() + " (" + fmt2.format(elem.getIncidence().get(j).getNode().getX())
                + ",   " + fmt2.format(elem.getIncidence().get(j).getNode().getY()));
            if (elem instanceof Bem3dCellWithEmbeddedDiscont) {
              out.write(",   " + fmt2.format(elem.getIncidence().get(j).getNode().getZ()));
            }
            out.write(")\n");
          }

          
          if (((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getDiscontActiveStatus()) {
//            out.write("   Geometric Incidences:\n");
//            for (int j = 0; j < ((BemConstantElement) elem).getGeometricIncidences().size(); j++) {
//              if (j == 0) {
//                out.write(" \t [" + ((BemConstantElement) elem).getGeometricIncidences().get(j).getLabel() + "]");
//              } else {
//                out.write("-[" + ((BemConstantElement) elem).getGeometricIncidences().get(j).getLabel() + "]");
//              }
//            }
//            out.write(")\n");
            
            out.write("   Geometric Incidences: ");
            for (int j = 0; j < ((BemConstantElement) elem).getGeometricIncidences().size(); j++) {
              if (j == 0) {
                out.write("( " + ((BemConstantElement) elem).getGeometricIncidences().get(j).getLabel());
              } else {
                out.write("|" + ((BemConstantElement) elem).getGeometricIncidences().get(j).getLabel());
              }
            }
            out.write(" )\n");
            
          }

          out.write("   Discontinuity activated =   >>>  "
              + ((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getDiscontActiveStatus() + "   <<<  ;");
          BemNode bn = (BemNode) elem.getIncidence().get(0).getNode();
          IVector damg = (IVector) bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.DAMAGE_VALUES);
          out.write("   Damage D(r) =  " + fmt.format(damg.getElement(0)) + "\n");
          
          String ivar = "";
          String divar = "";
//          if (elem instanceof Bem3dCellWithEmbeddedDiscont) {
//            out.write("   Stress:" + "\t" + "S11" + "          " + "S22" + "           " + "S33" + "            " 
//                + "S12" + "           " + "S13" + "            " + "S23" + "\n");
//            if (bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.DIVAR) instanceof IVector) {
//              IVector v = (IVector) bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.DIVAR);
//              for (int ii = 0; ii < v.getSize(); ii++) {
//                divar += fmt.format(v.getElement(ii)) + "   ";
//              }
//              out.write("          " + divar);
//            }
//          }
          if (elem instanceof Bem3dCellWithEmbeddedDiscont) {
            out.write("          " + "\t" + "*11" + "          " + "*22" + "            " + "*33" + "             " 
                + "*12" + "           " + "*13" + "            " + "*23" + "\n");
            if (bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.IVAR) instanceof IVector) {
              IVector v = (IVector) bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.IVAR);
              for (int ii = 0; ii < v.getSize(); ii++) {
                ivar += fmt.format(v.getElement(ii)) + "   ";
              }
              out.write("   strain: " + ivar+ "\n");
            }
            if (bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.DIVAR) instanceof IVector) {
              IVector v = (IVector) bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.DIVAR);
              for (int ii = 0; ii < v.getSize(); ii++) {
                divar += fmt.format(v.getElement(ii)) + "   ";
              }
              out.write("   stress: " + divar);
            }
          }
          if (elem instanceof BemElementWithEmbeddedDiscont) {
            out.write("   Stress:" + "\t" + "S11" + "             " + "S22" + "             " + "S12" + "\n");
            if (bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.DIVAR) instanceof IVector) {
              IVector v = (IVector) bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.DIVAR);
              for (int ii = 0; ii < v.getSize(); ii++) {
                divar += fmt.format(v.getElement(ii)) + "   ";
              }
              out.write("          " + divar);
            }
          }
          
          if (((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getDiscontActiveStatus()) {
            out.write("\n   Discontinuity normal dir = "
                + fmt.format(((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getDiscontinuityNormalVector().getElement(0))
                + " \t" + fmt.format(((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getDiscontinuityNormalVector().getElement(1)));
            if (elem instanceof Bem3dCellWithEmbeddedDiscont) {
              out.write(" \t" + fmt.format(((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getDiscontinuityNormalVector().getElement(2)));
            }

            if (elem instanceof BemElementWithEmbeddedDiscont) {
              out.write("\n   Initial discont. edge =");
              for (int j = 0; j < ((BemElementWithEmbeddedDiscont) elem).getGeomIncOfDiscontInitialEdge().size(); j++) {
                out.write("   " + ((BemElementWithEmbeddedDiscont) elem).getGeomIncOfDiscontInitialEdge().get(j).getLabel());
              }
            }
//            } else if (elem instanceof Bem3dCellWithEmbeddedDiscont) {
//              out.write("\n   Initial discont. face =");
//              for (int j = 0; j < ((Bem3dCellWithEmbeddedDiscont) elem).getGeomIncOfDiscontInitialFace().size(); j++) {
//                out.write("  " + ((Bem3dCellWithEmbeddedDiscont) elem).getGeomIncOfDiscontInitialFace().get(j).getLabel());
//              }
//            }

            if (elem instanceof BemElementWithEmbeddedDiscont) {
              out.write("\n   Final discont. edge =");
              for (int j = 0; j < ((BemElementWithEmbeddedDiscont) elem).getGeomIncOfDiscontFinalEdge().size(); j++) {
                out.write("   " + ((BemElementWithEmbeddedDiscont) elem).getGeomIncOfDiscontFinalEdge().get(j).getLabel());
              }
            }
//            } else if (elem instanceof Bem3dCellWithEmbeddedDiscont) {
//              out.write(" \t" + "   Final discont. face =");
//              for (int j = 0; j < ((Bem3dCellWithEmbeddedDiscont) elem).getGeomIncOfDiscontFinalFace().size(); j++) {
//                out.write("  " + ((Bem3dCellWithEmbeddedDiscont) elem).getGeomIncOfDiscontFinalFace().get(j).getLabel());
//              }
//            }
                
            if (elem instanceof BemElementWithEmbeddedDiscont) {
              out.write("\n   Affected incidences =");
              for (int j = 0; j < ((BemElementWithEmbeddedDiscont) elem).getGeomIncAffectedByDispJump().size(); j++) {
                out.write("   " + ((BemElementWithEmbeddedDiscont) elem).getGeomIncAffectedByDispJump().get(j).getLabel());
              }  
//            } else if (elem instanceof Bem3dCellWithEmbeddedDiscont) {
//              out.write("\n   Affected incidences =");
//              for (int j = 0; j < ((Bem3dCellWithEmbeddedDiscont) elem).getGeomIncAffectedByDispJump().size(); j++) {
//                out.write("  " + ((Bem3dCellWithEmbeddedDiscont) elem).getGeomIncAffectedByDispJump().get(j).getLabel());
//              }
            }

            out.write("\n   Geometric Grad vector = "
                + fmt.format(((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn())
                    .getGeometricGradientVector().getElement(0))
                + " \t" + fmt.format(((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn())
                    .getGeometricGradientVector().getElement(1)));
            if (elem instanceof Bem3dCellWithEmbeddedDiscont) {
              out.write(" \t" + fmt.format(((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn())
                  .getGeometricGradientVector().getElement(2)));
            }
          
            out.write("\n   Displacement jump vector = " + fmt.format(((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn())
                    .getDisplacementJumpVector().getElement(0)) + " \t" + fmt.format(((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn())
                    .getDisplacementJumpVector().getElement(1)));
            if (elem instanceof Bem3dCellWithEmbeddedDiscont) {
              out.write(" \t" + fmt.format(((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getDisplacementJumpVector().getElement(2)) + "\n");
            }
          }
        }
      }

      out.write("\n==================================================================================================================\n\n");
      out.close();

    } catch (IOException e) {
      throw new UnsupportedOperationException("Exception.");
    }
  }
  
  
  private void writeActiveDiscontElemFile(Model model, File newdir3, int currentStep, double loadFactorTotal) {
    
    DecimalFormat fmt = new DecimalFormat("0.000000E00");
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator('.');
    fmt.setDecimalFormatSymbols(fsym);
    String fsep = System.getProperty("file.separator");
    fsep = fsep.concat(fsep);
    DecimalFormat fmt2 = new DecimalFormat("0.000");
    fmt2.setDecimalFormatSymbols(fsym);
    DecimalFormat fmt4 = new DecimalFormat("0.0000");
    fmt4.setDecimalFormatSymbols(fsym);    
    
    String name = this.persistence.getSubPath();
    
    try {
      File file = new File(newdir3 + fsep, name + ".txt");
      if (file.exists() && currentStep == 0) {
        file.delete();
      }

      FileWriter fstream = new FileWriter(file, true);
      BufferedWriter out = new BufferedWriter(fstream);
      
      if (currentStep == 0) {
        out.write("\n ******************************   ONLY CELLS IN POST ELASTIC REGIME   *****************************************");
        out.write("\n ===================================================================================================================== \n\n");
      }
      out.write(" ********  STEP:  " + currentStep + ";    LF: " + fmt.format(loadFactorTotal) + " ********\n");

      for (int i = 0; i < ((BemModel) model).getCellsList().size(); i++) {

        Element elem = ((BemModel) model).getCellsList().get(i);

        if (elem instanceof Bem3dCellWithEmbeddedDiscont) {
          double dam = (double) elem.getDegenerations().get(0).getRepresentation().getConstitutiveVariables(IsotropicConstitutiveModelFilter.SDAMAGE);
          if (dam != 0.0 && !((DamageLawExponentialForCsda) ((BemModel) model).getMaterialsList().get(0).getDamageLaw()).getDirectStrongDiscontRegime()) {
            // damage != 0 => inelastic or weak or strong disc.
            ((DamageLawExponentialForCsda) ((BemModel) model).getMaterialsList().get(0).getDamageLaw()).getDirectStrongDiscontRegime();
            if (((DamageLawExponentialForCsda) ((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getMaterial().getDamageLaw()).getStrongDiscontRegime()) {
              out.write("\n  ****** CELL:  " + elem.getLabel() + " -> Bifurcation achieved >>> Strong Discont. Regime  |");
            } else if (((DamageLawExponentialForCsda) ((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getMaterial().getDamageLaw()).getBifurcationRegime()) {
              out.write("\n  ****** CELL:  " + elem.getLabel() + " -> Bifurcation achieved >>> Weak Discont. Regime  |");
            } else {
              IVector damg = (IVector) elem.getDegenerations().get(0).getRepresentation().getConstitutiveVariables(Degeneration.DAMAGE_VALUES);
              out.write("\n  ****** CELL:  " + elem.getLabel() + " -> Inelastic Regime,  damage =" + fmt.format(damg.getElement(0)) + "\n");
            }
          }
          if (dam != 0.0 && ((DamageLawExponentialForCsda) ((BemModel) model).getMaterialsList().get(0).getDamageLaw()).getDirectStrongDiscontRegime()) {
            out.write("\n  ****** CELL:  " + elem.getLabel() + " -> Direct Strong Discont. Regime  |");            
          }
        }
        
        if (((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getDiscontActiveStatus() && elem instanceof Bem3dCellWithEmbeddedDiscont) {

//          out.write("  ****** CELL:  " + elem.getLabel() + "    \t" + " node:");
          out.write(" Node:");
          for (int j = 0; j < elem.getIncidence().size(); j++) {
            out.write("  " + elem.getIncidence().get(j).getLabel() + " (" + fmt2.format(elem.getIncidence().get(j).getNode().getX())
                + ",  " + fmt2.format(elem.getIncidence().get(j).getNode().getY()) + ",  " + fmt2.format(elem.getIncidence().get(j).getNode().getZ()));
            out.write(")\n");
          }
          
          if (((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getDiscontActiveStatus()) {
//            out.write("   Geometric Incidences:\n");
//            for (int j = 0; j < ((BemConstantElement) elem).getGeometricIncidences().size(); j++) {
//              if (j == 0) {
//                out.write(" \t [" + ((BemConstantElement) elem).getGeometricIncidences().get(j).getLabel() + "]");
//              } else {
//                out.write(" - [" + ((BemConstantElement) elem).getGeometricIncidences().get(j).getLabel() + "]");
//              }
//            }
//            out.write(")\n");
            out.write("   Geometric Incidences: ");
            for (int j = 0; j < ((BemConstantElement) elem).getGeometricIncidences().size(); j++) {
              if (j == 0) {
                out.write("( " + ((BemConstantElement) elem).getGeometricIncidences().get(j).getLabel());
              } else {
                out.write("|" + ((BemConstantElement) elem).getGeometricIncidences().get(j).getLabel());
              }
            }
            out.write(" )\n");
            
            
          
          }

          out.write("   Discontinuity activated =   >>>  "
              + ((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getDiscontActiveStatus() + "   <<<  ;");
          BemNode bn = (BemNode) elem.getIncidence().get(0).getNode();
          IVector damg = (IVector) bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.DAMAGE_VALUES);
          out.write("   Damage D(r) =  " + fmt.format(damg.getElement(0)) + "\n");
          
          String divar = "";
          String ivar = "";
//          if (elem instanceof Bem3dCellWithEmbeddedDiscont) {
//            out.write("   Stress:" + "\t" + "S11" + "          " + "S22" + "           " + "S33" + "            " 
//                + "S12" + "           " + "S13" + "            " + "S23" + "\n");
//            if (bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.DIVAR) instanceof IVector) {
//              IVector v = (IVector) bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.DIVAR);
//              for (int ii = 0; ii < v.getSize(); ii++) {
//                divar += fmt.format(v.getElement(ii)) + "   ";
//              }
//              out.write("          " + divar);
//            }
//          }
          if (elem instanceof Bem3dCellWithEmbeddedDiscont) {
            out.write("          " + "\t" + "*11" + "          " + "*22" + "            " + "*33" + "             " 
                + "*12" + "           " + "*13" + "            " + "*23" + "\n");
            if (bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.IVAR) instanceof IVector) {
              IVector v = (IVector) bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.IVAR);
              for (int ii = 0; ii < v.getSize(); ii++) {
                ivar += fmt.format(v.getElement(ii)) + "   ";
              }
              out.write("   strain: " + ivar+ "\n");
            }
            if (bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.DIVAR) instanceof IVector) {
              IVector v = (IVector) bn.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.DIVAR);
              for (int ii = 0; ii < v.getSize(); ii++) {
                divar += fmt.format(v.getElement(ii)) + "   ";
              }
              out.write("   stress: " + divar);
            }
          }
          
          if (((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getDiscontActiveStatus()) {
            out.write("\n   Discontinuity normal dir = "
                + fmt4.format(((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getDiscontinuityNormalVector().getElement(0))
                + "   " + fmt4.format(((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getDiscontinuityNormalVector().getElement(1))
                + "   " + fmt4.format(((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getDiscontinuityNormalVector().getElement(2)));
            }
          IVector normalV = new IVector(3);
          normalV.addElement(0, ((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getDiscontinuityNormalVector().getElement(0));
          normalV.addElement(1, ((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getDiscontinuityNormalVector().getElement(1));
          normalV.addElement(2, ((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getDiscontinuityNormalVector().getElement(2));

          
          IVector dirPrincipStressV = new IVector(3);
          dirPrincipStressV.addElement(0, (((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getDirPrincipalStress().getElement(0) ));
          dirPrincipStressV.addElement(1, (((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getDirPrincipalStress().getElement(1)));
          dirPrincipStressV.addElement(2, (((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getDirPrincipalStress().getElement(2)));
          double angle = normalV.dot(dirPrincipStressV);
          angle = Math.abs(angle/(normalV.norm() * dirPrincipStressV.norm()));
          angle = Math.acos(angle);
          angle = Math.toDegrees(angle);
          if (((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getDiscontActiveStatus()) {
            out.write("\n   Princip. Stress direction= "
                + fmt4.format(((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getDirPrincipalStress().getElement(0))
                + "   " + fmt4.format(((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getDirPrincipalStress().getElement(1))
                + "   " + fmt4.format(((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getDirPrincipalStress().getElement(2))
                + "    ==> Angle with Normal = " + fmt2.format(angle) + "°");
          }

          
          IVector dirBifucationV = new IVector(3);
          dirBifucationV.addElement(0, (((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getDirBifucation().getElement(0) ));
          dirBifucationV.addElement(1, (((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getDirBifucation().getElement(1)));
          dirBifucationV.addElement(2, (((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getDirBifucation().getElement(2)));
          angle = normalV.dot(dirBifucationV);
          angle = Math.abs(angle/(normalV.norm() * dirBifucationV.norm()));
          angle = Math.acos(angle);
          angle = Math.toDegrees(angle);
          if (((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getDiscontActiveStatus()) {
            out.write("\n   Bifurcation    direction = "
                + fmt4.format(((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getDirBifucation().getElement(0))
                + "   " + fmt4.format(((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getDirBifucation().getElement(1))
                + "   " + fmt4.format(((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getDirBifucation().getElement(2))
                + "    ==> Angle with Normal = " + fmt2.format(angle) + "°");
          }

          
          IVector gradPhiV = new IVector(3);
          gradPhiV.addElement(0, (((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getGeometricGradientVector().getElement(0)));
          gradPhiV.addElement(1, (((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getGeometricGradientVector().getElement(1)));
          gradPhiV.addElement(2, (((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getGeometricGradientVector().getElement(2)));
          angle = normalV.dot(gradPhiV);
          angle = Math.abs(angle/(normalV.norm() * gradPhiV.norm()));
          angle = Math.acos(angle);
          angle = Math.toDegrees(angle);
          if (((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getDiscontActiveStatus()) {
            out.write("\n   Geometric Gradient vector= "
                + fmt4.format(((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getGeometricGradientVector().getElement(0))
                + "   " + fmt4.format(((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getGeometricGradientVector().getElement(1))
                + "   " + fmt4.format(((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getGeometricGradientVector().getElement(2))
                + "    ==> Angle Normal-Grad = " + fmt2.format(angle) + "°");
          }
          
                
          if (elem instanceof Bem3dCellWithEmbeddedDiscont) {
            out.write("\n   Affected incidences =");
            for (int j = 0; j < ((Bem3dCellWithEmbeddedDiscont) elem).getGeomIncAffectedByDispJump().size(); j++) {
              out.write("   " + ((Bem3dCellWithEmbeddedDiscont) elem).getGeomIncAffectedByDispJump().get(j).getLabel());
            }
          }

//          out.write("\n   Geometric Grad vector = " + fmt4.format(((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn())
//                    .getGeometricGradientVector().getElement(0))
//                + " \t" + fmt4.format(((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn())
//                    .getGeometricGradientVector().getElement(1))
//                + " \t" + fmt4.format(((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn())
//                  .getGeometricGradientVector().getElement(2)));
          
          out.write("\n   Displacement jump vector = " + fmt.format(((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn())
                    .getDisplacementJumpVector().getElement(0)) + " \t" + fmt.format(((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn())
                    .getDisplacementJumpVector().getElement(1)) + " \t" + fmt.format(((BemDegenerationForCsda) ((BemNode) elem.getIncidence().get(0).getNode()).getDgn()).getDisplacementJumpVector().getElement(2)) + "\n");
        
        }
      }

      out.write("\n======================================================================================================================\n\n");
      out.close();

    } catch (IOException e) {
      throw new UnsupportedOperationException("Exception.");
    }
  }

  
  
  
}
