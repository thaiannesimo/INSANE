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
import br.ufmg.dees.insane.materialMedia.material.Kuhl;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.IMatrix;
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
    	try {
			this.check(am);
			this.check(mat);
		} catch (AnalysisModelNotValid e) {
			e.printStackTrace();
		}catch (MaterialNotValid e) {
			e.printStackTrace();
		}
        previous.put(this.VOLUMETRIC_DAMAGE, new Double(0.0));
        previous.put(this.DEVIATORIC_DAMAGE, new Double(0.0));
        previous.put(this.SHEAR_DAMAGE, new Double(0.0));
        previous.put(this.VOL_DAMAGE_MULTIPLIER, new Double(0.0));
        previous.put(this.DEV_DAMAGE_MULTIPLIER, new Double(0.0));
        previous.put(this.SHEAR_DAMAGE_MULTIPLIER, new Double(0.0));
        cv.put(this.VOLUMETRIC_DAMAGE, new Double(0.0));
        cv.put(this.DEVIATORIC_DAMAGE, new Double(0.0));
        cv.put(this.SHEAR_DAMAGE, new Double(0.0));
        cv.put(this.VOL_DAMAGE_MULTIPLIER, new Double(0.0));
        cv.put(this.DEV_DAMAGE_MULTIPLIER, new Double(0.0));
        cv.put(this.SHEAR_DAMAGE_MULTIPLIER, new Double(0.0));
        cv.put(this.dFdkv, new Double(0.0));	
        cv.put(this.dFdkd, new Double(0.0));
        cv.put(this.dFdkt, new Double(0.0));
        cv.put(this.VOL_ENERGY, new Double(0.0)); 
        cv.put(this.DEV_ENERGY, new Double(0.0));
        cv.put(this.SHEAR_ENERGY, new Double(0.0));
        cv.put(this.MICROPLANE, new Microplane());
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#init(java.util.HashMap, java.util.HashMap, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material)
     */
    public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel am, Material mat) {
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#update(java.util.HashMap, java.util.HashMap)
     */
    public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    	previous.put(this.VOLUMETRIC_DAMAGE, cv.get(this.VOLUMETRIC_DAMAGE));
        previous.put(this.DEVIATORIC_DAMAGE, cv.get(this.DEVIATORIC_DAMAGE));
        previous.put(this.SHEAR_DAMAGE, cv.get(this.SHEAR_DAMAGE));
        previous.put(this.VOL_DAMAGE_MULTIPLIER, cv.get(this.VOL_DAMAGE_MULTIPLIER));
        previous.put(this.DEV_DAMAGE_MULTIPLIER, cv.get(this.DEV_DAMAGE_MULTIPLIER));
        previous.put(this.SHEAR_DAMAGE_MULTIPLIER, cv.get(this.SHEAR_DAMAGE_MULTIPLIER));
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
    public double volLoadFunction(double var, double ev, Material mat, double dv){
       double fv = this.volDamage(var,ev, mat) - dv;
       return fv;
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel#devLoadFunction(br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, double)
     */
    public double devLoadFunction(double var, double ed, Material mat, double dd){
       double fd = this.devDamage(var, ed, mat) - dd;
       return fd;
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel#shearLoadFunction(br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, double)
     */
    public double shearLoadFunction(double var, Material mat, double dt){
       double fs = this.tanDamage(var,mat) - dt;
       return fs;
    }
    
    public double volDamage(double var, double ev, Material mat){
    	double dv = 0.0;
    	// tension
    	if ( ev >= 0 )
    	{
    		double A = Math.pow(var/mat.getMaterialValues(((Kuhl)(mat)).a1).doubleValue(),mat.getMaterialValues(((Kuhl)(mat)).p1).doubleValue());
    		dv = 1.0 -  Math.exp(-A); 
    	} 
    	// compression
    	if ( ev < 0 )
    	{
    		double A1 = Math.pow(1-var/mat.getMaterialValues(((Kuhl)(mat)).a).doubleValue(),-mat.getMaterialValues(((Kuhl)(mat)).p).doubleValue());
    		double B1 = Math.pow(-var/mat.getMaterialValues(((Kuhl)(mat)).b).doubleValue(),mat.getMaterialValues(((Kuhl)(mat)).q).doubleValue());
    		dv = 1.0 - (A1 - B1); 
    	}
    	return dv;
    }
    
    
    public double devDamage(double var, double ed, Material mat){
    	double dd = 0.0;
    	// tension
    	if ( ed >= 0 )
    	{
    		double A = Math.pow(var/mat.getMaterialValues(((Kuhl)(mat)).a1).doubleValue(),mat.getMaterialValues(((Kuhl)(mat)).p1).doubleValue());
    		dd = 1.0 -  Math.exp(-A); 
    	} 
    	// compression
    	if ( ed < 0 )
    	{
    		double A = Math.pow(var/mat.getMaterialValues(((Kuhl)(mat)).a2).doubleValue(),mat.getMaterialValues(((Kuhl)(mat)).p2).doubleValue());
    		dd = 1.0 -  Math.exp(-A); 
    	}
    	return dd;
    }
    
    
    public double tanDamage(double var, Material mat){
    	double dt = 0.0;
    	double A = Math.pow(var/mat.getMaterialValues(((Kuhl)(mat)).a3).doubleValue(),mat.getMaterialValues(((Kuhl)(mat)).p3).doubleValue());
    	dt = 1.0 -  Math.exp(-A); 
    	return dt;
    }
    
    public void volEnergy(double ev, Material mat, HashMap<Object, Object> mp){
    	double Yv = 0.5 * ev * this.getEvo(mat) * ev;
    	mp.put(this.VOL_ENERGY, Yv);
    }
    public void devEnergy(double ed, Material mat, HashMap<Object, Object> mp){
    	double Yd = 0.5 * ed * this.getEdo(mat) * ed;
    	mp.put(this.DEV_ENERGY, Yd);
    }
    public void tanEnergy(IVector es, Material mat, HashMap<Object, Object> mp){
    	IVector aux = new IVector(2);
    	aux.setElement(0,es.getElement(0) * this.getEto(mat).getElement(0, 0) + es.getElement(1) * this.getEto(mat).getElement(1, 0));
    	aux.setElement(1,es.getElement(0) * this.getEto(mat).getElement(0, 1) + es.getElement(1) * this.getEto(mat).getElement(1, 1));
    	double Yt = 0.5 * aux.dot(es);
    	mp.put(this.SHEAR_ENERGY, Yt);
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel#volDamageGrad(double, br.ufmg.dees.insane.materialMedia.material.Material)
     */
    public double volDamageGrad(double ev, Material mat) {
        double volGrad=0.0;        
    	// tension
    	if ( ev >= 0 )
    	{
    		double A = Math.pow(ev/mat.getMaterialValues(((Kuhl)(mat)).a1).doubleValue(),mat.getMaterialValues(((Kuhl)(mat)).p1).doubleValue());
    		volGrad = Math.exp(-A)* Math.pow(1.0/mat.getMaterialValues(((Kuhl)(mat)).a1).doubleValue(),mat.getMaterialValues(((Kuhl)(mat)).p1).doubleValue()) * Math.pow(ev,mat.getMaterialValues(((Kuhl)(mat)).p1).doubleValue()-1.0) * mat.getMaterialValues(((Kuhl)(mat)).p1).doubleValue(); 
    	} 
    	// compression
    	if ( ev < 0 )
    	{
    		double A2 = Math.pow(1-ev/mat.getMaterialValues(((Kuhl)(mat)).a).doubleValue(),-mat.getMaterialValues(((Kuhl)(mat)).p).doubleValue()-1.0);
    		double B2 = Math.pow(-ev/mat.getMaterialValues(((Kuhl)(mat)).b).doubleValue(),mat.getMaterialValues(((Kuhl)(mat)).q).doubleValue()-1.0);
    		volGrad = (A2 * mat.getMaterialValues(((Kuhl)(mat)).p).doubleValue()/mat.getMaterialValues(((Kuhl)(mat)).a).doubleValue()) - (B2 * mat.getMaterialValues(((Kuhl)(mat)).q).doubleValue()/mat.getMaterialValues(((Kuhl)(mat)).b).doubleValue());
    	} 
    return volGrad;
}
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel#devDamageGrad(double, br.ufmg.dees.insane.materialMedia.material.Material)
     */
    public double devDamageGrad(double ed, Material mat) {
    	double devGrad=0.0;        
    	// tension
    	if ( ed >= 0 )
    	{
    		double A = Math.pow(ed/mat.getMaterialValues(((Kuhl)(mat)).a1).doubleValue(),mat.getMaterialValues(((Kuhl)(mat)).p1).doubleValue());
    		devGrad = Math.exp(-A)* Math.pow(1.0/mat.getMaterialValues(((Kuhl)(mat)).a1).doubleValue(),mat.getMaterialValues(((Kuhl)(mat)).p1).doubleValue()) * Math.pow(ed,mat.getMaterialValues(((Kuhl)(mat)).p1).doubleValue()-1.0) * mat.getMaterialValues(((Kuhl)(mat)).p1).doubleValue(); 
    	} 
    	// compression
    	if ( ed < 0 )
    	{
    		double A = Math.pow(ed/mat.getMaterialValues(((Kuhl)(mat)).a2).doubleValue(),mat.getMaterialValues(((Kuhl)(mat)).p2).doubleValue());
    		devGrad = Math.exp(-A)* Math.pow(1.0/mat.getMaterialValues(((Kuhl)(mat)).a2).doubleValue(),mat.getMaterialValues(((Kuhl)(mat)).p2).doubleValue()) * Math.pow(ed,mat.getMaterialValues(((Kuhl)(mat)).p2).doubleValue()-1.0) * mat.getMaterialValues(((Kuhl)(mat)).p2).doubleValue(); 
    	} 
    	return devGrad;
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel#shearDamageGrad(br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.materialMedia.material.Material)
     */
    public double shearDamageGrad(double es, Material mat) {
    	double shearGrad = 0.0;
    	double A = Math.pow(es/mat.getMaterialValues(((Kuhl)(mat)).a3).doubleValue(),mat.getMaterialValues(((Kuhl)(mat)).p3).doubleValue());
    	shearGrad = Math.exp(-A)* Math.pow(1.0/mat.getMaterialValues(((Kuhl)(mat)).a3).doubleValue(),mat.getMaterialValues(((Kuhl)(mat)).p3).doubleValue()) * Math.pow(es,mat.getMaterialValues(((Kuhl)(mat)).p3).doubleValue()-1.0) * mat.getMaterialValues(((Kuhl)(mat)).p3).doubleValue();
		return shearGrad;
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel#getEvo(br.ufmg.dees.insane.materialMedia.material.Material)
     */
    public double getEvo(Material mat){
    	return (mat.getMaterialValues(((Kuhl)(mat)).ELASTICITY).doubleValue()/(1.0 - 2.0 * mat.getMaterialValues(((Kuhl)(mat)).POISSON).doubleValue()));
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel#getEdo(br.ufmg.dees.insane.materialMedia.material.Material)
     */
    public double getEdo(Material mat){
    	return (mat.getMaterialValues(((Kuhl)(mat)).ELASTICITY).doubleValue()/(1.0 + mat.getMaterialValues(((Kuhl)(mat)).POISSON).doubleValue()));
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel#getEto(br.ufmg.dees.insane.materialMedia.material.Material)
     */
    public IMatrix getEto(Material mat){
    	IMatrix Eto = new IMatrix(2,2);
    	Eto.setZero();
    	Eto.setElement(0, 0, mat.getMaterialValues(((Kuhl)(mat)).ELASTICITY).doubleValue()/(1.0 + mat.getMaterialValues(((Kuhl)(mat)).POISSON).doubleValue()));
    	Eto.setElement(1, 1, mat.getMaterialValues(((Kuhl)(mat)).ELASTICITY).doubleValue()/(1.0 + mat.getMaterialValues(((Kuhl)(mat)).POISSON).doubleValue()));
    	return Eto;
    }

}
