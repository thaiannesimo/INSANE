/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2005
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
* 
* Author's email :    insane@dees.ufmg.br
* Author's website :  http://www.dees.ufmg.br/insane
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
package br.ufmg.dees.insane.materialMedia.constitutiveModel;

import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.MicroplaneDamageMaterial;
import br.ufmg.dees.insane.util.IVector;

public class KuhlMicrConstModel extends MicroplaneConstModel {
	
	private static final long serialVersionUID = 1L;
	
	/* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#getLabel()
     */
    public String getLabel() {
        return "KuhlMicrConstModel";
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#init(java.util.HashMap, java.util.HashMap, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material)
     */
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    	
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#init(java.util.HashMap, java.util.HashMap, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material)
     */
	@SuppressWarnings("unchecked")
    public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel am, Material mat) {
    	try {
			this.check(am);
			this.check(mat);
		} catch (ContinuousPointModelNotValid e) {
			e.printStackTrace();
		}catch (MaterialNotValid e) {
			e.printStackTrace();
		}
        previous.put(MicroplaneConstModel.VOLUMETRIC_DAMAGE, new Double(0.0));
        previous.put(MicroplaneConstModel.DEVIATORIC_DAMAGE, new Double(0.0));
        previous.put(MicroplaneConstModel.SHEAR_DAMAGE, new Double(0.0));
        previous.put(MicroplaneConstModel.VOL_DAMAGE_MULTIPLIER, new Double(0.0));
        previous.put(MicroplaneConstModel.DEV_DAMAGE_MULTIPLIER, new Double(0.0));
        previous.put(MicroplaneConstModel.SHEAR_DAMAGE_MULTIPLIER, new Double(0.0));
        cv.put(MicroplaneConstModel.STRAINS, new IVector(5));
        cv.put(MicroplaneConstModel.NORMAL, new IVector(3));
        cv.put(MicroplaneConstModel.VOLUMETRIC_DAMAGE, new Double(0.0));
        cv.put(MicroplaneConstModel.DEVIATORIC_DAMAGE, new Double(0.0));
        cv.put(MicroplaneConstModel.SHEAR_DAMAGE, new Double(0.0));
        cv.put(MicroplaneConstModel.VOL_DAMAGE_MULTIPLIER, new Double(0.0));
        cv.put(MicroplaneConstModel.DEV_DAMAGE_MULTIPLIER, new Double(0.0));
        cv.put(MicroplaneConstModel.SHEAR_DAMAGE_MULTIPLIER, new Double(0.0));
        cv.put(MicroplaneConstModel.dFdkv, new Double(0.0));	
        cv.put(MicroplaneConstModel.dFdkd, new Double(0.0));
        cv.put(MicroplaneConstModel.dFdkt, new Double(0.0));
        cv.put(MicroplaneConstModel.VOL_ENERGY, new Double(0.0)); 
        cv.put(MicroplaneConstModel.DEV_ENERGY, new Double(0.0));
        cv.put(MicroplaneConstModel.SHEAR_ENERGY, new Double(0.0));
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#update(java.util.HashMap, java.util.HashMap)
     */
    public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    	previous.put(MicroplaneConstModel.VOLUMETRIC_DAMAGE, cv.get(MicroplaneConstModel.VOLUMETRIC_DAMAGE));
        previous.put(MicroplaneConstModel.DEVIATORIC_DAMAGE, cv.get(MicroplaneConstModel.DEVIATORIC_DAMAGE));
        previous.put(MicroplaneConstModel.SHEAR_DAMAGE, cv.get(MicroplaneConstModel.SHEAR_DAMAGE));
        previous.put(MicroplaneConstModel.VOL_DAMAGE_MULTIPLIER, cv.get(MicroplaneConstModel.VOL_DAMAGE_MULTIPLIER));
        previous.put(MicroplaneConstModel.DEV_DAMAGE_MULTIPLIER, cv.get(MicroplaneConstModel.DEV_DAMAGE_MULTIPLIER));
        previous.put(MicroplaneConstModel.SHEAR_DAMAGE_MULTIPLIER, cv.get(MicroplaneConstModel.SHEAR_DAMAGE_MULTIPLIER));
    }    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#getNumberOfVariables()
     */
    public int getNumberOfVariables() {
        return 13;
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#getNumberOfPreviousVariables()
     */
    public int getNumberOfPreviousVariables(){
        return 6;
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel#volLoadFunction(br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, double)
     */
    @Override
	public double volLoadFunction(double var, double ev, Material mat, double dv){
       double fv = ((MicroplaneDamageMaterial)mat).volDamage(var,ev) - dv;
       return fv;
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel#devLoadFunction(br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, double)
     */
    @Override
	public double devLoadFunction(double var, double ed, Material mat, double dd){
       double fd = ((MicroplaneDamageMaterial)mat).devDamage(var, ed) - dd;
       return fd;
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel#shearLoadFunction(br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, double)
     */
    @Override
	public double shearLoadFunction(double var, Material mat, double dt){
       double fs = ((MicroplaneDamageMaterial)mat).tanDamage(var) - dt;
       return fs;
    }
    
    
    
    
}
