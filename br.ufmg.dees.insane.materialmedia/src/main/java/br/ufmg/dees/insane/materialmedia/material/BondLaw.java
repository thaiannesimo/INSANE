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

package br.ufmg.dees.insane.materialmedia.material;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * A interface representing bond law.
 * 
 * @author Saulo Silvestre de Catro
 * @since Junho 2012
 */
public abstract class BondLaw implements Serializable {
  
  private static final long serialVersionUID = 1L;  
  
  /* The values of this InelasticLaw. */
  private HashMap<String, Double> bondLawValues;
  
  public static final String DESCRIPTION = "DESCRIPTION";
  
  /* The keys for the Map. */
  public static final String e = "e"; 
  public static final String ft = "ft";
  public static final String gf = "gf";
  public static final String we = "we";
  public static final String wc = "wc";
  public static final String fck = "fck";
  public static final String lambda = "lambda";
  public static final String ni = "ni";
  public static final String d = "d";
  public static final String alfa = "alfa";
  public static final String alfa1 = "alfa1";
  public static final String alfa2 = "alfa2";
  public static final String alfa3 = "alfa3";
  public static final String alfa4 = "alfa4";
  public static final String fct = "fct";
  public static final String sf = "sf";
  public static final String s1 = "s1";
  public static final String s2 = "s2";
  public static final String s3 = "s3";
  public static final String tmax = "tmax";
  public static final String tf = "tf";
  public static final String t1 = "t1";
  
  /**
   * Returns the label of the law.
   * 
   * @return label
   */
  public abstract String getLabel();

  /**
   * Set the String to label.
   * 
   * @param label the label to set
   */
  public abstract void setLabel(String label);

  /**
   * Returns the value of tangent modulus for a given slip.
   * 
   * @param s slip
   * @return Tangent modulus
   */
  public abstract double getTangentModulus(double s);

  /**
   * Returns the value of secant modulus for a given slip.
   * 
   * @param slip slip
   * @return Secant modulus
   */
  public abstract double getSecantModulus(double slip);

  /**
   * Returns the value of stress for a given slip.
   * 
   * @param slip slip
   * @return Stress
   */
  public abstract double getStress(double slip);
  
  /**
   * Return the description of the instance of Bond Law.
   * 
   * @param instance The instance of the Bond Law whose the descripton is required
   * 
   * @return The description of the instance of Bond Law
   */
  public static String getDescription(BondLaw instance) {
    String description = null;
    if (instance instanceof LinearBondLaw) {
      description = LinearBondLaw.DESCRIPTION;
    }
    if (instance instanceof CohesiveLawHillerborgES) {
      description = CohesiveLawHillerborgES.DESCRIPTION;
    }
    if (instance instanceof CohesiveLawHillerborgLS) {
      description = CohesiveLawHillerborgLS.DESCRIPTION;
    }
    if (instance instanceof CohesiveLawXu) {
      description = CohesiveLawXu.DESCRIPTION;
    }
    if (instance instanceof DoerrBondLaw) {
      description = DoerrBondLaw.DESCRIPTION;
    }
    if (instance instanceof EligehausenBondLaw) {
      description = EligehausenBondLaw.DESCRIPTION;
    }
    if (instance instanceof HawkinsBondLaw) {
      description = HawkinsBondLaw.DESCRIPTION;
    }
    return description;
  }

  /**
   * Returns a list with description of all instanciable Bond Law.
   * 
   * @return A list with description of all instanciable Bond Law.
   */
  public static ArrayList<String> getInstanciables() {
    ArrayList<String> instanciables = new ArrayList<String>();
    instanciables.add(LinearBondLaw.DESCRIPTION);
    instanciables.add(CohesiveLawHillerborgES.DESCRIPTION);
    instanciables.add(CohesiveLawHillerborgLS.DESCRIPTION);
    instanciables.add(CohesiveLawXu.DESCRIPTION);
    instanciables.add(DoerrBondLaw.DESCRIPTION);
    instanciables.add(EligehausenBondLaw.DESCRIPTION);
    instanciables.add(HawkinsBondLaw.DESCRIPTION);
    return instanciables;
  }  

  /**
   * Return the parameters of the instance of BondLaw according with its description.
   * 
   * @param description The string description of the bondLaw whose the parameters are required
   * 
   * @return A HashMap with the parameters of the instance of Bond Law according with its description
   */
  public static HashMap<String, Double> getParameters(String description) {
    HashMap<String, Double> parametersDefault = new HashMap<String, Double>();
    HashMap<String, Double> parameters = new HashMap<String, Double>();
    ArrayList<String> keys = new ArrayList<String>();

    if (LinearBondLaw.DESCRIPTION.equals(description)) {
      parametersDefault = LinearBondLaw.getParametersDefault();
    }
    if (CohesiveLawHillerborgES.DESCRIPTION.equals(description)) {
      parametersDefault = CohesiveLawHillerborgES.getParametersDefault();
    }
    if (CohesiveLawHillerborgLS.DESCRIPTION.equals(description)) {
      parametersDefault = CohesiveLawHillerborgLS.getParametersDefault();
    }
    if (CohesiveLawXu.DESCRIPTION.equals(description)) {
      parametersDefault = CohesiveLawXu.getParametersDefault();
    }
    if (DoerrBondLaw.DESCRIPTION.equals(description)) {
      parametersDefault = DoerrBondLaw.getParametersDefault();
    }
    if (EligehausenBondLaw.DESCRIPTION.equals(description)) {
      parametersDefault = EligehausenBondLaw.getParametersDefault();
    }
    if (HawkinsBondLaw.DESCRIPTION.equals(description)) {
      parametersDefault = HawkinsBondLaw.getParametersDefault();
    }

    keys.addAll(parametersDefault.keySet());

    for (int i = 0; i < keys.size(); i++) {
      parameters.put(keys.get(i), parametersDefault.get(keys.get(i)));
    }

    return parameters;
  } 

  /**
   * Creates a instance of Bond Law according with its description.
   * 
   * @param description The string description of the Bond Law to be created
   * @param parameters The parameters of the Bond Law to be created
   * 
   * @return A instance of Bond Law according with its description
   */
  public static BondLaw createInstance(String description, HashMap<String, Double> parameters) {
    BondLaw bondLaw = null;
    if (LinearBondLaw.DESCRIPTION.equals(description)) {
      bondLaw = new LinearBondLaw(parameters);
    }
    if (CohesiveLawHillerborgES.DESCRIPTION.equals(description)) {
      bondLaw = new CohesiveLawHillerborgES(parameters);
    }
    if (CohesiveLawHillerborgLS.DESCRIPTION.equals(description)) {
      bondLaw = new CohesiveLawHillerborgLS(parameters);
    }
    if (CohesiveLawXu.DESCRIPTION.equals(description)) {
      bondLaw = new CohesiveLawXu(parameters);
    }
    if (DoerrBondLaw.DESCRIPTION.equals(description)) {
      bondLaw = new DoerrBondLaw(parameters);
    }
    if (EligehausenBondLaw.DESCRIPTION.equals(description)) {
      bondLaw = new EligehausenBondLaw(parameters);
    }
    if (HawkinsBondLaw.DESCRIPTION.equals(description)) {
      bondLaw = new HawkinsBondLaw(parameters);
    }
    return bondLaw;
  }  

  /**
   * @return the bondLawValues
   */
  public HashMap<String, Double> getBondLawValues() {
    return bondLawValues;
  }

  /**
   * @param bondLawValues the bondLawValues to set
   */
  public void setBondLawValues(HashMap<String, Double> bondLawValues) {
    this.bondLawValues = bondLawValues;
  }

}
