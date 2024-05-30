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

package br.ufmg.dees.insane.model.datamodel;

import br.ufmg.dees.insane.model.datamodel.physicalmodel.PhysicalModel;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomainStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.topology.NodalDistributionStrategy;
import br.ufmg.dees.insane.util.map.IHashMap;

/**
 * A class representing a data model, i.e., an object containing a 
 * set of informations used to set and solve a discrete model. This 
 * object should contain a physical model, composed by a geometry and 
 * a set of attributes (loadings, restraints, materials, etc.), a solution, 
 * and a set of parameters that should be used to set the discrete model 
 * from the geometry.
 * 
 * @author Lapo Gori
 * @since june 2017
 *
 */
public class DataModel {
  
  /**
   * The physical model of this data model.
   */
  private PhysicalModel physicalModel;
  
  /**
   * The strategy for nodes distribution.
   */
  private NodalDistributionStrategy nodalDistribution;
  
  /**
   * The strategy for the integration domains creation.
   */
  private IntegrationDomainStrategy integrationDomainsStrategy;
  
  /**
   * A map representing a set of parameters for the model construction.
   */
  private IHashMap<String, Object> discreteModelParameters;
  
  /**
   * A map defining the correspondence between the geometric elements 
   * of the physical model (edges, faces, etc) and is attributes, like as 
   * materials, constitutive models, degenerations, etc.
   */
  private IHashMap<String, Object> facesAttributes;
  
  public static final String MODEL = "Model";
  public static final String DOMAIN = "Domain";
  public static final String SHAPE_FUNCTIONS_LIST = "ShapeFunctionsList";
  public static final String SHAPE_FUNCTION = "ShapeFunction";
  public static final String BASIS_FUNCTIONS = "BasisFunctions";
  public static final String SUPPORT_NODES_SCHEME = "SupportNodesScheme";
  public static final String SUPPORT_NODES_SCHEMES_LIST = "SupportNodesSchemesList";
  public static final String INFLUENCE_DOMAINS_LIST = "InfluenceDomainsList";
  public static final String RESTRAINTS_IMPOSITION_METHOD = "RestraintsImpositionMethod";
  public static final String RESTRAINTS_INTEGRATION_ORDER = "RestraintsIntegrationOrder";
  public static final String LOADINGS_INTEGRATION_ORDER = "LoadingsIntegrationOrder";
  public static final String ANALYSIS_MODEL = "AnalysisModel";
  public static final String CONSTITUTIVE_MODEL = "ConstituiveModel";
  public static final String DEGENERATION = "Degeneration";
  public static final String PROBLEM_DRIVER = "ProblemDriver";
  public static final String GLOBAL_ANALYSIS_MODEL = "GlobalAnalysisModel";
  public static final String SOLUTION = "Solution";
  
  /**
   * Construct a data model and initialize its maps.
   */
  public DataModel() {
    this.discreteModelParameters = new IHashMap<>();
    this.facesAttributes = new IHashMap<>();
  }

  /**
   * Returns the physical model.
   * @return the physical model
   */
  public PhysicalModel getPhysicalModel() {
    return physicalModel;
  }

  /**
   * Set the physical model.
   * @param physicalModel the physical model to set
   */
  public void setPhysicalModel(PhysicalModel physicalModel) {
    this.physicalModel = physicalModel;
  }
  
  /**
   * Returns the strategy for nodes distribution.
   * @return the strategy for nodes distribution
   */
  public NodalDistributionStrategy getNodalDistribution() {
    return nodalDistribution;
  }

  /**
   * Set the strategy for nodes distribution.
   * @param nodalDistribution the strategy for nodes distribution to set
   */
  public void setNodalDistribution(NodalDistributionStrategy nodalDistribution) {
    this.nodalDistribution = nodalDistribution;
  }

  /**
   * Returns the strategy for integration domains generation.
   * @return the strategy for integration domains generation
   */
  public IntegrationDomainStrategy getIntegrationDomainsStrategy() {
    return integrationDomainsStrategy;
  }

  /**
   * Set the strategy for integration domains generation.
   * @param integrationDomainsStrategy the strategy to set
   */
  public void setIntegrationDomainsStrategy(IntegrationDomainStrategy integrationDomainsStrategy) {
    this.integrationDomainsStrategy = integrationDomainsStrategy;
  }
  
  /**
   * Return the map of meshfree parameters.
   * @return the map of meshfree parameters
   */
  public IHashMap<String, Object> getDiscreteModelParameters() {
    return discreteModelParameters;
  }

  /**
   * Set the map of meshfree parameters.
   * @param parameters the map of meshfree parameters to set
   */
  public void setDiscreteModelParameters(IHashMap<String, Object> parameters) {
    this.discreteModelParameters = parameters;
  }
  
  /**
   * Add a meshfree parameter to the map.
   * @param key the key
   * @param parameter the parameter
   */
  public void addDiscreteModelParameters(String key, Object parameter) {
    this.discreteModelParameters.put(key, parameter);
  }
    
  /**
   * Returns the map of the properties association.
   * @return the map of the properties association
   */
  public IHashMap<String, Object> getFacesAttributes() {
    return facesAttributes;
  }

  /**
   * Set the map of the properties association.
   * @param facesAttributes the map of the properties association to set
   */
  public void setFacesAttributes(IHashMap<String, Object> facesAttributes) {
    this.facesAttributes = facesAttributes;
  }
  
  /**
   * Add a properties association. 
   * @param key the key for the geometric element
   * @param obj the properties associated
   */
  public void addFaceAttribute(String key, Object obj) {
    this.facesAttributes.put(key, obj);
  }

}
