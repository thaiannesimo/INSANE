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

package br.ufmg.dees.insane.persistence.heds;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.solution.DynamicEquilibriumPath;
import br.ufmg.dees.insane.solution.DynamicNonLinearSolution;
import br.ufmg.dees.insane.solution.iterativestrategy.DisplacementControl;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.HashMap;
import java.util.Iterator;
import java.util.StringTokenizer;

import javax.xml.namespace.QName;

import org.apache.axiom.om.OMElement;

/**
 * FillHedsFromSolutionData class.
 * @author Samuel Silva Penna
 */
public class FillHedsFromSolutionData {

  /**
   * This method fill the solution.
   * @param root The axiom element
   * @param ns The name space
   * @param heModel data structure.
   * @throws Exception The exception.
   */
  @SuppressWarnings("unchecked")
  public static void fillSolutionFromFile(HalfEdgeDataStructure heModel, OMElement root, String ns) throws Exception {

    try {
      // Read "<Solution ...>"
      OMElement solElement = root.getFirstChildWithName(new QName(ns, "Solution"));
      String text = solElement.getAttributeValue(new QName(null, "class")).trim();
      heModel.setValue("Solution", text);

      // Read "<NumMaxSteps ...>"
      OMElement xmlElement = solElement.getFirstChildWithName(new QName(ns, "NumMaxSteps"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        heModel.setValue("NumMaxSteps", Integer.parseInt(text));
      }

      // Read "<PrintSteps ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "PrintSteps"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        heModel.setValue("PrintSteps", Integer.parseInt(text));
      }

      // Read "<StepNumber ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "StepNumber"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        heModel.setValue("StepNumber", Integer.parseInt(text));
      }

      // Read "<FinalLoadFactor ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "FinalLoadFactor"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        heModel.setValue("FinalLoadFactor", Double.parseDouble(text));
      }
      
   // Read "<ConditionNumber ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "ConditionNumber"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        heModel.setValue("ConditionNumber", Double.parseDouble(text));
      }

      // Read "<LoadingPath ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "LoadingPath"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        StringTokenizer stk = new StringTokenizer(text, " ");
        int cont = stk.countTokens();
        String[] loadingPath = new String[cont];
        for (int i = 0; i < cont; i++) {
          loadingPath[i] = stk.nextToken();
        }
        heModel.setValue("LoadingPath", loadingPath);
      }

      // Read "<CurrentPath ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "CurrentPath"));
      if (!(xmlElement == null)) {
        String aux = xmlElement.getAttributeValue(new QName(null, "elmLabel"));
        heModel.setValue("CurrentPath-Element", aux.trim());
        aux = xmlElement.getAttributeValue(new QName(null, "loadingCoord"));
        heModel.setValue("CurrentPath-LoadingCoord", Double.parseDouble(aux.trim()));
      }

      // Read "<ElementSectionsList ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "ElementSectionsList"));
      if (!(xmlElement == null)) {
        Iterator<OMElement> elementSectionsListIter = xmlElement.getChildElements();
        HashMap<String, String[]> sectionsMap = new HashMap<String, String[]>();
        while (elementSectionsListIter.hasNext()) {
          OMElement isNode = elementSectionsListIter.next();
          if (!(isNode == null) && (isNode.getLocalName().trim().equals("ElementSections"))) {
            String elementLabel = isNode.getAttributeValue(new QName(null, "elmLabel"));
            OMElement positionElement = isNode.getFirstChildWithName(new QName(ns, "PositionSections"));
            text = positionElement.getText().trim();
            StringTokenizer stk = new StringTokenizer(text, " ");
            int cont = stk.countTokens();
            String[] sections = new String[cont];
            for (int i = 0; i < cont; i++) {
              sections[i] = stk.nextToken();
            }
            sectionsMap.put(elementLabel, sections);
            heModel.setValue("InfluenceLineSections", sectionsMap);
          }
        }
      }

      // Read "<Step ...>"
      OMElement stepElement = solElement.getFirstChildWithName(new QName(ns, "Step"));
      if (!(stepElement == null)) {
        text = stepElement.getAttributeValue(new QName(null, "class")).trim();
        heModel.setValue("Step", text);

        xmlElement = stepElement.getFirstChildWithName(new QName(ns, "NumMaxIterations"));
        if (!(xmlElement == null)) {
          text = xmlElement.getText().trim();
          heModel.setValue("NumMaxIterations", Integer.parseInt(text));
        }

        // Read "<Tolerance ...>"
        xmlElement = stepElement.getFirstChildWithName(new QName(ns, "Tolerance"));
        if (!(xmlElement == null)) {
          text = xmlElement.getText().trim();
          heModel.setValue("Tolerance", Double.parseDouble(text));
        }

        // Read "<ConvergenceType ...>"
        xmlElement = stepElement.getFirstChildWithName(new QName(ns, "ConvergenceType"));
        if (!(xmlElement == null)) {
          text = xmlElement.getText().trim();
          heModel.setValue("ConvergenceType", Byte.parseByte(text));
        }

        xmlElement = stepElement.getFirstChildWithName(new QName(ns, "DisplacementMax"));
        if (!(xmlElement == null)) {
          text = xmlElement.getText().trim();
          heModel.setValue("DisplacementMax", Double.parseDouble(text));
        }
      }

      // Read "<ToleranceControl ...>"
      OMElement toleranceControlElement = solElement.getFirstChildWithName(new QName(ns, "ToleranceControl"));
      if (!(toleranceControlElement == null)) {
        heModel.setValue("ToleranceControl", true);

        // Read "<IncrementalFactor ...>"
        xmlElement = toleranceControlElement.getFirstChildWithName(new QName(ns, "IncrementalFactor"));
        if (!(xmlElement == null)) {
          text = xmlElement.getText().trim();
          heModel.setValue("IncrementalFactor", Double.parseDouble(text));
        }

        // Read "<IterationControl ...>"
        xmlElement = toleranceControlElement.getFirstChildWithName(new QName(ns, "IterationControl"));
        if (!(xmlElement == null)) {
          text = xmlElement.getText().trim();
          heModel.setValue("IterationControl", Integer.parseInt(text));
        }

        // Read "<ToleranceLimit ...>"
        xmlElement = toleranceControlElement.getFirstChildWithName(new QName(ns, "ToleranceLimit"));
        if (!(xmlElement == null)) {
          text = xmlElement.getText().trim();
          heModel.setValue("IterationControl", Double.parseDouble(text));
        }
      }

      // Read "<IterativeStrategyList ...>"
      OMElement iterStragListElement = solElement.getFirstChildWithName(new QName(ns, "IterativeStrategyList"));
      if (!(iterStragListElement == null)) {
        // read each IterativeStrategy
        Iterator<OMElement> iterStragListIter = iterStragListElement.getChildElements();
        while (iterStragListIter.hasNext()) {
          OMElement isNode = iterStragListIter.next();
          if (!(isNode == null) && (isNode.getLocalName().trim().equals("IterativeStrategy"))) {
            String isClass = (isNode.getAttributeValue(new QName(null, "class"))).trim();
            String isLoadFactor = (isNode.getAttributeValue(new QName(null, "LoadFactor"))).trim();
            heModel.setValue("LoadFactor", Double.parseDouble(isLoadFactor));
            heModel.setValue("IterativeStrategy", isClass);

            // Read "<NodeControl ...>"
            xmlElement = isNode.getFirstChildWithName(new QName(ns, "NodeControl"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue("NodeControl", text);
            }

            // Read "<DirectionControl ...>"
            xmlElement = isNode.getFirstChildWithName(new QName(ns, "DirectionControl"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              try {
                heModel.setValue("DirectionControl", Integer.parseInt(text));
              } catch (NumberFormatException e) {
                text = text.toLowerCase();
                if (text.equals("x")) {
                  heModel.setValue("DirectionControl", DisplacementControl.DIRECTION_X);
                } else if (text.equals("y")) {
                  heModel.setValue("DirectionControl", DisplacementControl.DIRECTION_Y);
                } else if (text.equals("z")) {
                  heModel.setValue("DirectionControl", DisplacementControl.DIRECTION_Z);
                } else {
                  throw new Exception("Invalid Direction Control");
                }
              }
            }

          } // end of if
        } // enf of while (iterStragListIter.hasNext())
      } // end of if (!(iterStragListElement==null)){

      // Read "<ModalProblem ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "ModalProblem"));
      if (!(xmlElement == null)) {
        if ((xmlElement.getAttributeValue(new QName(null, "type"))).trim().equals("InverseIteration")) {
          heModel.setValue("ModalProblem", "InverseIteration");
        } else if ((xmlElement.getAttributeValue(new QName(null, "type"))).trim().equals("SubspaceIteration")) {
          heModel.setValue("ModalProblem", "SubspaceIteration");
        } else {
          throw new Exception("Invalid IterationType Class");
        }
        // Read "<NumberOfModes ...>"
        OMElement xmlNumberOfModes = xmlElement.getFirstChildWithName(new QName(ns, "NumberOfModes"));
        if (!(xmlNumberOfModes == null)) {
          text = xmlNumberOfModes.getText().trim();
          heModel.setValue("NumberOfModes", Integer.parseInt(text));
        }
        // Read "<Precision ...>"
        xmlNumberOfModes = xmlElement.getFirstChildWithName(new QName(ns, "Precision"));
        if (!(xmlNumberOfModes == null)) {
          text = xmlNumberOfModes.getText().trim();
          heModel.setValue("Precision", Double.parseDouble(text));
        }
      }

      // Read "<StepStartTime ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "StepStartTime"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        heModel.setValue("StepStartTime", Double.parseDouble(text));
      }

      // Read "<StepEndTime ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "StepEndTime"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        heModel.setValue("StepEndTime", Double.parseDouble(text));
      }

      // Read "<EndTime ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "EndTime"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        heModel.setValue("EndTime", Double.parseDouble(text));
      }

      // Read "<TimeStepLength ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "TimeStepLength"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        heModel.setValue("TimeStepLength", Double.parseDouble(text));
      }

      // Read "<HilberFactor ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "HilberFactor"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        heModel.setValue("HilberFactor", Double.parseDouble(text));
      }

      // Read "<NewmarkFactor ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "NewmarkFactor"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        heModel.setValue("NewmarkFactor", Double.parseDouble(text));
      }

      // Read "<NumericalDampingFactor ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "NumericalDampingFactor"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        heModel.setValue("NumericalDampingFactor", Double.parseDouble(text));
      }

      // Read "<ThetaFactor ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "ThetaFactor"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        heModel.setValue("ThetaFactor", Double.parseDouble(text));
      }

      // Read "<IterationMethod ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "IterationMethod"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText();
        if (text.equals(DynamicNonLinearSolution.STANDARD_NEWTON_RAPHSON)) {
          heModel.setValue("IterationMethod", DynamicNonLinearSolution.STANDARD_NEWTON_RAPHSON);
        } else if (text.equals(DynamicNonLinearSolution.MODIFIED_NEWTON_RAPHSON)) {
          heModel.setValue("IterationMethod", DynamicNonLinearSolution.MODIFIED_NEWTON_RAPHSON);
        }
      }

      // Read "<NumMaxIterations ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "NumMaxIterations"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        heModel.setValue("NumMaxIterations", Integer.parseInt(text));
      }

      // Read "<Tolerance ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "Tolerance"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        heModel.setValue("Tolerance", Double.parseDouble(text));
      }

      // Read "<ConvergenceType ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "ConvergenceType"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        heModel.setValue("ConvergenceType", Byte.parseByte(text));
      }

      // Read "<DampingType ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "DampingType"));
      if (!(xmlElement == null)) {
        text = xmlElement.getAttributeValue(new QName(null, "type")).trim();
        if (text.equals(DynamicEquilibriumPath.MATERIAL_DAMPING)) {
          heModel.setValue("DampingType", DynamicEquilibriumPath.MATERIAL_DAMPING);
        } else if (text.equals(DynamicEquilibriumPath.PRESCRIBED_DAMPING)) {
          heModel.setValue("DampingType", DynamicEquilibriumPath.PRESCRIBED_DAMPING);
          // Read "<ModalDampingVector ...>"
          OMElement xmlModalDamping = xmlElement.getFirstChildWithName(new QName(ns, "ModalDampingVector"));
          if (!(xmlModalDamping == null)) {
            text = xmlModalDamping.getText().trim();
            StringTokenizer stk = new StringTokenizer(text, " ");
            int cont = stk.countTokens();
            IVector modalDamping = new IVector(cont);
            for (int i = 0; i < cont; i++) {
              modalDamping.setElement(i, Double.parseDouble(stk.nextToken()));
            }
            heModel.setValue("DampingType", "ModalDampingVector");
            heModel.setValue("ModalDampingVector", modalDamping);
          }
        } else if (text.equals(DynamicEquilibriumPath.RAYLEIGH_DAMPING)) {
          heModel.setValue("DampingType", DynamicEquilibriumPath.RAYLEIGH_DAMPING);

          // Read "<RayleighCoefficients ...>"
          OMElement xmlRayleighCoeff = xmlElement.getFirstChildWithName(new QName(ns, "RayleighCoefficients"));
          if (!(xmlRayleighCoeff == null)) {
            text = xmlRayleighCoeff.getText().trim();
            StringTokenizer stk = new StringTokenizer(text, " ");
            heModel.setValue("RayleighCoefficients-A", Double.parseDouble(stk.nextToken()));
            heModel.setValue("RayleighCoefficients-B", Double.parseDouble(stk.nextToken()));
          }
        } else {
          throw new Exception("Invalid Damping Type");
        }
      }
    } catch (Exception e) {
      System.out.println("Error loading Solution from file!");
    }
  }

}
