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

package br.ufmg.dees.insane.materialmedia.degeneration;

import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.materialpoint.MaterialPoint;
import br.ufmg.dees.insane.util.geometricproperties.GeometricProperties;
import br.ufmg.dees.insane.util.geometricproperties.IGeometricPoint;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class representing a prescribed degenaration that can store
 * information regarding both the termal and the mechanical analysis
 * in a thermomechanical analysis.
 * @author Guilherme Botelho, Rodrigo Peixoto, Roque Pitangueira
 * @since November 2017
 */
public class ThermoMechanicalDegeneration extends MultiphysicsDegeneration {
  
  private static final long serialVersionUID = 1L;
  
  //Keys to change the active behavior
  public static boolean THERMAL = true;
  public static boolean MECHANICAL = false;
  
  private boolean activePhysics;
  
  //Inner references to both degenerations
  private PrescribedDegeneration thermalDegeneration;
  private PrescribedDegeneration mechanicalDegeneration;
  
  /**
   * The empty constructor.
   */
  public ThermoMechanicalDegeneration() {
    super();
    this.activePhysics = THERMAL;
  }

//  /**
//   * The complete constructor.
//   */
//  public ThermoMecDegeneration(PrescribedDegeneration thermalDegeneration,
//      PrescribedDegeneration mechanicalDegeneration) {
//    super();
//    this.thermalDegeneration = thermalDegeneration;
//    this.mechanicalDegeneration = mechanicalDegeneration;
//    this.activePhysics = THERMAL;
//  }  
  
  /**
   * Set the mechanical degeneration of this degeneration object.
   * @param am The mechanical degeneration.
   */
  public void setMechanicalDegeneration(Degeneration degen) {
    this.mechanicalDegeneration = (PrescribedDegeneration)degen;
  }

  /**
   *  Set the thermal degeneration of this degeneration object.
   *@param am The thermal degeneration.
   */
  public void setThermalDegeneration(Degeneration degen) {
    this.thermalDegeneration = (PrescribedDegeneration)degen;
  }

  /**
   * Get the thermal degeneration of this degeneration object.
   */
  public Degeneration getThermalDegeneration() {
    return thermalDegeneration;
  }

  /**
   * Get the mechanical analysis model of this analysis model object.
   */
  public Degeneration getMechanicalDegeneration() {
    return mechanicalDegeneration;
  }
  
  /**
   * Inform the user whether the active physics is the thermal or not.
   */
  public boolean isActivePhysicsThermal() {
    if (activePhysics == THERMAL) {
      return true;
    } else {
      return false;
    }
  }

  /**
   * Inform the user the active physics as a String.
   * @return The active physics.
   */
  public String getActivePhysics() {
    if (activePhysics == THERMAL) {
      return "THERMAL";
    } else {
      return "MECHANICAL";
    }
  }

  /**
   * Set the active physics. Use one of the static variables of this class as the parameter.
   * @param activePhysics The physics to be activated. 
   */
  public void setActivePhysics(boolean activePhysics) {
    this.activePhysics = activePhysics;
  }
  
  public double getArea() {
    if (activePhysics == THERMAL) {
      return thermalDegeneration.getArea();
    } else {
      return mechanicalDegeneration.getArea();
    }
  }

  public void setArea(double a) {
    if (activePhysics == THERMAL) {
      thermalDegeneration.setArea(a);
    } else {
      mechanicalDegeneration.setArea(a);
    }
  }

  public double getIx() {
    if (activePhysics == THERMAL) {
      return thermalDegeneration.getIx();
    } else {
      return mechanicalDegeneration.getIx();
    }
  }

  public void setIx(double a) {
    if (activePhysics == THERMAL) {
      thermalDegeneration.setIx(a);
    } else {
      mechanicalDegeneration.setIx(a);
    }
  }

  public double getIy() {
    if (activePhysics == THERMAL) {
      return thermalDegeneration.getIy();
    } else {
      return mechanicalDegeneration.getIy();
    }
  }

  public void setIy(double a) {
    if (activePhysics == THERMAL) {
      thermalDegeneration.setIy(a);
    } else {
      mechanicalDegeneration.setIy(a);
    }
  }

  public double getIz() {
    if (activePhysics == THERMAL) {
      return thermalDegeneration.getIz();
    } else {
      return mechanicalDegeneration.getIz();
    }
  }

  public void setIz(double a) {
    if (activePhysics == THERMAL) {
      thermalDegeneration.setIz(a);
    } else {
      mechanicalDegeneration.setIz(a);
    }
  }

  public double getHeight() {
    if (activePhysics == THERMAL) {
      return thermalDegeneration.getHeight();
    } else {
      return mechanicalDegeneration.getHeight();
    }
  }

  public void setHeight(double a) {
    if (activePhysics == THERMAL) {
      thermalDegeneration.setHeight(a);
    } else {
      mechanicalDegeneration.setHeight(a);
    }
  }

  public double getFormFactorY() {
    if (activePhysics == THERMAL) {
      return thermalDegeneration.getFormFactorY();
    } else {
      return mechanicalDegeneration.getFormFactorY();
    }
  }

  public void setFormFactorY(double a) {
    if (activePhysics == THERMAL) {
      thermalDegeneration.setFormFactorY(a);
    } else {
      mechanicalDegeneration.setFormFactorY(a);
    }
  }

  public double getFormFactorZ() {
    if (activePhysics == THERMAL) {
      return thermalDegeneration.getFormFactorZ();
    } else {
      return mechanicalDegeneration.getFormFactorZ();
    }
  }

  public void setFormFactorZ(double a) {
    if (activePhysics == THERMAL) {
      thermalDegeneration.setFormFactorZ(a);
    } else {
      mechanicalDegeneration.setFormFactorZ(a);
    }
  }


  public Material getMaterial() {
    if (activePhysics == THERMAL) {
      return thermalDegeneration.getMaterial();
    } else {
      return mechanicalDegeneration.getMaterial();
    }
  }

  public void setMaterial(Material a) {
    if (activePhysics == THERMAL) {
      thermalDegeneration.setMaterial(a);
    } else {
      mechanicalDegeneration.setMaterial(a);
    }
  }

  public double getThickness() {
    if (activePhysics == THERMAL) {
      return thermalDegeneration.getThickness();
    } else {
      return mechanicalDegeneration.getThickness();
    }
  }

  public void setThickness(double thickness) {
    if (activePhysics == THERMAL) {
      thermalDegeneration.setThickness(thickness);
    } else {
      mechanicalDegeneration.setThickness(thickness);
    }
  }

  @Override
  public IVector mountDualInternalVariableVector(IVector v) throws Exception {
    if (activePhysics == THERMAL) {
      return thermalDegeneration.mountDualInternalVariableVector(v);
    } else {
      return mechanicalDegeneration.mountDualInternalVariableVector(v);
    }
  }

  @Override
  public IMatrix mountC() throws Exception {
    if (activePhysics == THERMAL) {
      return thermalDegeneration.mountC();
    } else {
      return mechanicalDegeneration.mountC();
    }
  }

  @Override
  public IMatrix mountCs() throws Exception {
    if (activePhysics == THERMAL) {
      return thermalDegeneration.mountCs();
    } else {
      return mechanicalDegeneration.mountCs();
    }
  }

  @Override
  public IMatrix mountCt() throws Exception {
    if (activePhysics == THERMAL) {
      return thermalDegeneration.mountCt();
    } else {
      return mechanicalDegeneration.mountCt();
    }
  }

  @Override
  public IMatrix internalVariableOperatorModifier(IMatrix b) {
    if (activePhysics == THERMAL) {
      return thermalDegeneration.internalVariableOperatorModifier(b);
    } else {
      return mechanicalDegeneration.internalVariableOperatorModifier(b);
    }
  }

  @Override
  public IMatrix nonLinearInternalVariableOperatorModifier(IMatrix b) {
    if (activePhysics == THERMAL) {
      return thermalDegeneration.nonLinearInternalVariableOperatorModifier(b);
    } else {
      return mechanicalDegeneration.nonLinearInternalVariableOperatorModifier(b);
    }
  }

  @Override
  public GeometricProperties getGeometricProperties() {
    if (activePhysics == THERMAL) {
      return thermalDegeneration.getGeometricProperties();
    } else {
      return mechanicalDegeneration.getGeometricProperties();
    }
  }

  @Override
  public Object clone() throws CloneNotSupportedException {
    ThermoMechanicalDegeneration tmg = new ThermoMechanicalDegeneration();
    tmg.setLabel(this.getLabel());
    tmg.setOriginalLabel(this.getOriginalLabel());
    tmg.setActivePhysics(this.activePhysics);
    PrescribedDegeneration thermalCloned = (PrescribedDegeneration)(thermalDegeneration.clone());
    PrescribedDegeneration mechanicalCloned = (PrescribedDegeneration)(mechanicalDegeneration.clone());
    tmg.setThermalDegeneration(thermalCloned);
    tmg.setMechanicalDegeneration(mechanicalCloned);
    return tmg;
  }

  @Override
  public void init() {
    if (activePhysics == THERMAL) {
      thermalDegeneration.init();
    } else {
      mechanicalDegeneration.init();
    }
  }

  @Override
  public void update() {
    if (activePhysics == THERMAL) {
      thermalDegeneration.init();
    } else {
      mechanicalDegeneration.init();
    }
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (activePhysics == THERMAL) {
      return thermalDegeneration.isCombinable(am);
    } else {
      return mechanicalDegeneration.isCombinable(am);
    }
  }

  @Override
  public HashMap<String, Double> getDegenerationValues() {
    if (thermalDegeneration == null && mechanicalDegeneration == null) {
      return super.getDegenerationValues();
    } else {
      if (activePhysics == THERMAL) {
        return thermalDegeneration.getDegenerationValues();
      } else {
        return mechanicalDegeneration.getDegenerationValues();
      }
    }
  }

  @Override
  public HashMap<String, Double> getDegenerationValues(AnalysisModel am) {
    if (thermalDegeneration == null && mechanicalDegeneration == null) {
      return super.getDegenerationValues(am);
    } else {
      if (activePhysics == THERMAL) {
        return thermalDegeneration.getDegenerationValues(am);
      } else {
        return mechanicalDegeneration.getDegenerationValues(am);
      }
    }
  }

  @Override
  public void setDegenerationValues(String key, double d) {
    if (thermalDegeneration == null && mechanicalDegeneration == null) {
      super.setDegenerationValues(key, d);
    } else {
      if (activePhysics == THERMAL) {
        thermalDegeneration.setDegenerationValues(key, d);
      } else {
        mechanicalDegeneration.setDegenerationValues(key, d);
      }
    }
  }

  public void setDegenerationValues(HashMap<String, Double> map) {
    if (thermalDegeneration == null && mechanicalDegeneration == null) {
      super.setDegenerationValues(map);
    } else {
      if (activePhysics == THERMAL) {
        thermalDegeneration.setDegenerationValues(map);
      } else {
        mechanicalDegeneration.setDegenerationValues(map);
      }
    }
  }

  public void setDegenerationValues2(HashMap<String, Double> map) {
    if (thermalDegeneration == null && mechanicalDegeneration == null) {
      super.setDegenerationValues2(map);
    } else {    
      if (activePhysics == THERMAL) {
        thermalDegeneration.setDegenerationValues(map);
      } else {
        mechanicalDegeneration.setDegenerationValues(map);
      }
    }
  }

  public void setDegenerationValues2(String s, Double value) {
    if (thermalDegeneration == null && mechanicalDegeneration == null) {
      super.setDegenerationValues2(s, value);
    } else { 
      if (activePhysics == THERMAL) {
        thermalDegeneration.setDegenerationValues(s, value);
      } else {
        mechanicalDegeneration.setDegenerationValues(s, value);
      }
    }
  }

//  @Override
//  public String getOriginalLabel() {
//    if (activePhysics == THERMAL) {
//      return thermalDegeneration.getOriginalLabel();
//    } else {
//      return mechanicalDegeneration.getOriginalLabel();
//    }
//  }

//  @Override
//  public void setOriginalLabel(String a) {
//    if (activePhysics == THERMAL) {
//      thermalDegeneration.setOriginalLabel(a);
//    } else {
//      mechanicalDegeneration.setOriginalLabel(a);
//    }
//  }

  @Override
  public Representation getRepresentation() {
    if (activePhysics == THERMAL) {
      return thermalDegeneration.getRepresentation();
    } else {
      return mechanicalDegeneration.getRepresentation();
    }
  }

  @Override
  public void setRepresentation(Representation representation) {
    if (activePhysics == THERMAL) {
      thermalDegeneration.setRepresentation(representation);
    } else {
      mechanicalDegeneration.setRepresentation(representation);
    }
  }

  @Override
  public void add(MaterialPoint mp) {
    if (activePhysics == THERMAL) {
      thermalDegeneration.add(mp);
    } else {
      mechanicalDegeneration.add(mp);
    }
  }

  @Override
  public void remove(int i) {
    if (activePhysics == THERMAL) {
      thermalDegeneration.remove(i);
    } else {
      mechanicalDegeneration.remove(i);
    }
  }

  @Override
  public int getNumberOfPoints() {
    if (activePhysics == THERMAL) {
      return thermalDegeneration.getNumberOfPoints();
    } else {
      return mechanicalDegeneration.getNumberOfPoints();
    }
  }

  @Override
  public ArrayList<MaterialPoint> getMaterialPoints() {
    if (activePhysics == THERMAL) {
      return thermalDegeneration.getMaterialPoints();
    } else {
      return mechanicalDegeneration.getMaterialPoints();
    }
  }

  @Override
  public MaterialPoint getMaterialPoint(String label) {
    if (activePhysics == THERMAL) {
      return thermalDegeneration.getMaterialPoint(label);
    } else {
      return mechanicalDegeneration.getMaterialPoint(label);
    }
  }

  @Override
  public MaterialPoint getMaterialPoint(int i) {
    if (activePhysics == THERMAL) {
      return thermalDegeneration.getMaterialPoint(i);
    } else {
      return mechanicalDegeneration.getMaterialPoint(i);
    }
  }

  @Override
  public ArrayList<IGeometricPoint> getGeometricPoints() {
    if (activePhysics == THERMAL) {
      return thermalDegeneration.getGeometricPoints();
    } else {
      return mechanicalDegeneration.getGeometricPoints();
    }
  }

  @Override
  public IVector getMpInternalVariables(String mplabel, IVector dgintvar) {
    if (activePhysics == THERMAL) {
      return thermalDegeneration.getMpInternalVariables(mplabel, dgintvar);
    } else {
      return mechanicalDegeneration.getMpInternalVariables(mplabel, dgintvar);
    }
  }

  @Override
  public IVector getMpInternalVariables(String mplabel, IVector dgintvar, MaterialPoint mp) {
    if (activePhysics == THERMAL) {
      return thermalDegeneration.getMpInternalVariables(mplabel, dgintvar, mp);
    } else {
      return mechanicalDegeneration.getMpInternalVariables(mplabel, dgintvar, mp);
    }
  }

  @Override
  public IVector getMpDualInternalVariables(String mplabel, IVector mpintvar) throws Exception {
    if (activePhysics == THERMAL) {
      return thermalDegeneration.getMpDualInternalVariables(mplabel, mpintvar);
    } else {
      return mechanicalDegeneration.getMpDualInternalVariables(mplabel, mpintvar);
    }
  }

  @Override
  public void setMaterialPoints(ArrayList<MaterialPoint> materialPoints) {
    if (activePhysics == THERMAL) {
      thermalDegeneration.setMaterialPoints(materialPoints);
    } else {
      mechanicalDegeneration.setMaterialPoints(materialPoints);
    }
  }

  @Override
  public void setIterationEnd() {
    if (activePhysics == THERMAL) {
      thermalDegeneration.setIterationEnd();
    } else {
      mechanicalDegeneration.setIterationEnd();
    }
  }

  @Override
  public boolean isSymmetricMicroplanes() {
    if (activePhysics == THERMAL) {
      return thermalDegeneration.isSymmetricMicroplanes();
    } else {
      return mechanicalDegeneration.isSymmetricMicroplanes();
    }
  }

  @Override
  public HashMap<String, Object> getMeshFreeValues() {
    if (activePhysics == THERMAL) {
      return thermalDegeneration.getMeshFreeValues();
    } else {
      return mechanicalDegeneration.getMeshFreeValues();
    }
  }

  @Override
  public void setMeshFreeValues(String key, Object o) {
    if (activePhysics == THERMAL) {
      thermalDegeneration.setMeshFreeValues(key, o);
    } else {
      mechanicalDegeneration.setMeshFreeValues(key, o);
    }
  }

  @Override
  public void setMeshFreeValues(HashMap<String, Object> map) {
    if (activePhysics == THERMAL) {
      thermalDegeneration.setMeshFreeValues(map);
    } else {
      mechanicalDegeneration.setMeshFreeValues(map);
    }
  }

  @Override
  public String getPhaseOfThisDgn() {
    if (activePhysics == THERMAL) {
      return thermalDegeneration.getPhaseOfThisDgn();
    } else {
      return mechanicalDegeneration.getPhaseOfThisDgn();
    }
  }

  @Override
  public void setPhaseOfThisDgn(String phaseOfThisDgn) {
    if (activePhysics == THERMAL) {
      thermalDegeneration.setPhaseOfThisDgn(phaseOfThisDgn);
    } else {
      mechanicalDegeneration.setPhaseOfThisDgn(phaseOfThisDgn);
    }
  }
}
