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
        cv.put(this.INC_VOL_DAMAGE_MULTIPLIER, new Double(0.0));
        cv.put(this.INC_DEV_DAMAGE_MULTIPLIER, new Double(0.0));
        cv.put(this.INC_SHEAR_DAMAGE_MULTIPLIER, new Double(0.0));
        cv.put(this.dFdkv, new Double(0.0));	// verificar a dimensao dessas variaveis
        cv.put(this.dFdkd, new Double(0.0));
        cv.put(this.dFdkt, new Double(0.0));
        cv.put(this.VOL_ENERGY, new Double(0.0)); // verificar a dimensao dessas variaveis
        cv.put(this.DEV_ENERGY, new Double(0.0));
        cv.put(this.SHEAR_ENERGY, new Double(0.0));
        cv.put(this.MICROPLANES, new Microplane());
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
    	cv.put(this.INC_VOL_DAMAGE_MULTIPLIER, 0.0);
    	cv.put(this.INC_DEV_DAMAGE_MULTIPLIER, 0.0);
    	cv.put(this.INC_SHEAR_DAMAGE_MULTIPLIER, 0.0);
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
        return 16;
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
    public double volLoadFunction(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> mp, double dv){
       double fv = this.getEvSec(((Microplane)(mp.get(this.MICROPLANES))).getVolDef(e, am, mat), mat) - dv;
       return fv;
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel#devLoadFunction(br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, double)
     */
    public double devLoadFunction(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> mp, double dd){
       double fd = this.getEdSec(((Microplane)(mp.get(this.MICROPLANES))).getDevDef(e, am, mat), mat) - dd;
       return fd;
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel#shearLoadFunction(br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, double)
     */
    public double shearLoadFunction(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> mp, double dt){
       double fs = this.getEtSec(((Microplane)(mp.get(this.MICROPLANES))).getTanDef(e, am, mat), mat) - dt;
       return fs;
    } 
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel#volInitialStress(br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
     */
    protected double volInitialStress(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> mp){
    	return ((Microplane)(mp.get(this.MICROPLANES))).getVolDef(e, am, mat) * this.getEvo(mat) ;
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel#devInitialStress(br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
     */
    protected double devInitialStress(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> mp){
    	return ((Microplane)(mp.get(this.MICROPLANES))).getDevDef(e, am, mat) * this.getEdo(mat);
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel#shearInitialStress(br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
     */
    protected IVector shearInitialStress(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> mp){
    	IVector shearInitialStress = new IVector(3);
    	shearInitialStress.scale(this.getEvo(mat),((Microplane)(mp.get(this.MICROPLANES))).getTanDef(e, am, mat));
    	return shearInitialStress;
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
    public double shearDamageGrad(IVector es, Material mat) {
    	double shearGrad = 0.0;
    	double  gama = Math.sqrt(es.getElement(0) * es.getElement(0) + es.getElement(1) * es.getElement(1) + es.getElement(2) * es.getElement(2));     
    	double A = Math.pow(gama/mat.getMaterialValues(((Kuhl)(mat)).a3).doubleValue(),mat.getMaterialValues(((Kuhl)(mat)).p3).doubleValue());
    	shearGrad = Math.exp(-A)* Math.pow(1.0/mat.getMaterialValues(((Kuhl)(mat)).a3).doubleValue(),mat.getMaterialValues(((Kuhl)(mat)).p3).doubleValue()) * Math.pow(gama,mat.getMaterialValues(((Kuhl)(mat)).p3).doubleValue()-1.0) * mat.getMaterialValues(((Kuhl)(mat)).p3).doubleValue();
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
    	return mat.getMaterialValues(((Kuhl)(mat)).No).doubleValue() * this.getEvo(mat);
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel#getEto(br.ufmg.dees.insane.materialMedia.material.Material)
     */
    public double getEto(Material mat){
    	return (this.getEvo(mat)/3.0) * (5.0 * (1.0 - 2.0 * mat.getMaterialValues(((Kuhl)(mat)).POISSON).doubleValue()))/(1.0 + mat.getMaterialValues(((Kuhl)(mat)).POISSON).doubleValue()) - 2.0 * mat.getMaterialValues(((Kuhl)(mat)).No).doubleValue();
    }
    
    /** Returns the volumetric tangent module.
     * @return The volumetric tangent module.
     */
    public double getEvTan(double ev,Material mat){
    	double EvTan=0.0;        
    	// tension
    	if ( ev >= 0 )
    	{
    		double A = Math.pow(ev/mat.getMaterialValues(((Kuhl)(mat)).a1).doubleValue(),mat.getMaterialValues(((Kuhl)(mat)).p1).doubleValue());
    		EvTan = this.getEvo(mat) * (Math.exp(-A) - Math.exp(-A) * A * mat.getMaterialValues(((Kuhl)(mat)).p1).doubleValue()); 
    	} 
    	// compression
    	if ( ev < 0 )
    	{
    		double A1 = Math.pow(1-ev/mat.getMaterialValues(((Kuhl)(mat)).a).doubleValue(),-mat.getMaterialValues(((Kuhl)(mat)).p).doubleValue());
    		double A2 = Math.pow(1-ev/mat.getMaterialValues(((Kuhl)(mat)).a).doubleValue(),-mat.getMaterialValues(((Kuhl)(mat)).p).doubleValue()-1.0);
    		double B1 = Math.pow(-ev/mat.getMaterialValues(((Kuhl)(mat)).b).doubleValue(),mat.getMaterialValues(((Kuhl)(mat)).q).doubleValue());
    		double B2 = Math.pow(-ev/mat.getMaterialValues(((Kuhl)(mat)).b).doubleValue(),mat.getMaterialValues(((Kuhl)(mat)).q).doubleValue()-1.0);
    		EvTan = this.getEvo(mat) * (A1 - B1 +  mat.getMaterialValues(((Kuhl)(mat)).p).doubleValue() * ev/mat.getMaterialValues(((Kuhl)(mat)).a).doubleValue() * A2 + mat.getMaterialValues(((Kuhl)(mat)).q).doubleValue() * ev/mat.getMaterialValues(((Kuhl)(mat)).b).doubleValue() * B2); 
    	} 
    return EvTan;
    }
    
    /** Returns the deviatoric tangent module.
     * @return The deviatoric tangent module.
     */
	public double getEdTan(double ed, Material mat) {
        double EdTan=0.0;        
        	// tension
        	if ( ed >= 0 )
        	{
        		double A = Math.pow(ed/mat.getMaterialValues(((Kuhl)(mat)).a1).doubleValue(),mat.getMaterialValues(((Kuhl)(mat)).p1).doubleValue());
        		EdTan = this.getEdo(mat) * (Math.exp(-A) - Math.exp(-A) * A * mat.getMaterialValues(((Kuhl)(mat)).p1).doubleValue()); 
        	} 
        	// compression
        	if ( ed < 0 )
        	{
        		double A = Math.pow(ed/mat.getMaterialValues(((Kuhl)(mat)).a2).doubleValue(),mat.getMaterialValues(((Kuhl)(mat)).p2).doubleValue());
        		EdTan = this.getEdo(mat) * (Math.exp(-A) - Math.exp(-A) * A * mat.getMaterialValues(((Kuhl)(mat)).p2).doubleValue());  
        	} 
        return EdTan;
    }
	/** Returns the tangential tangent module.
     * @return The tangential tangent module.
     */
	public double getEtTan(IVector es, Material mat) {
		double EtTan=0.0;
		double  gama = Math.sqrt(es.getElement(0) * es.getElement(0) + es.getElement(1) * es.getElement(1) + es.getElement(2) * es.getElement(2));     
		double A = Math.pow(gama/mat.getMaterialValues(((Kuhl)(mat)).a3).doubleValue(),mat.getMaterialValues(((Kuhl)(mat)).p3).doubleValue());
		EtTan = this.getEto(mat) * (Math.exp(-A) - Math.exp(-A) * A * mat.getMaterialValues(((Kuhl)(mat)).p3).doubleValue()); 	
        return EtTan;
    }
	/** Returns the volumetric secant module.
     * @return The volumetric secant module.
     */
	public double getEvSec(double ev, Material mat) {
        double EvSec=0.0;        
        	// tension
        	if ( ev >= 0 )
        	{
        		double A = Math.pow(ev/mat.getMaterialValues(((Kuhl)(mat)).a1).doubleValue(),mat.getMaterialValues(((Kuhl)(mat)).p1).doubleValue());
        		EvSec = this.getEvo(mat) * Math.exp(-A); 
        	} 
        	// compression
        	if ( ev < 0 )
        	{
        		double A1 = Math.pow(1-ev/mat.getMaterialValues(((Kuhl)(mat)).a).doubleValue(),-mat.getMaterialValues(((Kuhl)(mat)).p).doubleValue());
        		double B1 = Math.pow(-ev/mat.getMaterialValues(((Kuhl)(mat)).b).doubleValue(),mat.getMaterialValues(((Kuhl)(mat)).q).doubleValue());
        		EvSec = this.getEvo(mat) * (A1 - B1); 
        	} 
        return EvSec;
    }
	/** Returns the deviatoric secant module.
     * @return The deviatoric secant module.
     */
	public double getEdSec(double ed, Material mat) {
        double EdSec=0.0;        
        	// tension
        	if ( ed >= 0 )
        	{
        		double A = Math.pow(ed/mat.getMaterialValues(((Kuhl)(mat)).a1).doubleValue(),mat.getMaterialValues(((Kuhl)(mat)).p1).doubleValue());
        		EdSec = this.getEdo(mat) * Math.exp(-A); 
        	} 
        	// compression
        	if ( ed < 0 )
        	{
        		double A = Math.pow(ed/mat.getMaterialValues(((Kuhl)(mat)).a2).doubleValue(),mat.getMaterialValues(((Kuhl)(mat)).p2).doubleValue());
        		EdSec = this.getEdo(mat) * Math.exp(-A);  
        	} 
        return EdSec;
    }
	/** Returns the tangential secant module.
     * @return The tangential secant module.
     */
	public double getEtSec(IVector es, Material mat) {
		double EtSec=0.0;
		double  gama = Math.sqrt(es.getElement(0) * es.getElement(0) + es.getElement(1) * es.getElement(1) + es.getElement(2) * es.getElement(2));     
		double A = Math.pow(gama/mat.getMaterialValues(((Kuhl)(mat)).a3).doubleValue(),mat.getMaterialValues(((Kuhl)(mat)).p3).doubleValue());
		EtSec = this.getEto(mat) * Math.exp(-A); 	
        return EtSec;
    }
	/** Returns the volumetric unloading module.
     * @return The volumetric unloading module.
     */
	public double getEvUnl(double ev, Material mat) {
        double EvUnl=0.0;        
        	// tension
        	if ( ev >= 0 )
        	{
        		EvUnl = this.getEvSec(ev, mat); 
        	} 
        	// compression
        	if ( ev < 0 )
        	{
        		EvUnl = this.getEvo(mat); 
        	} 
        return EvUnl;
    }
	/** Returns the deviatoric unloading module.
     * @return The deviatoric unloading module.
     */
	public double getEdUnl(double ed, Material mat) {
        double EdUnl=0.0;        
        	// tension
        	if ( ed >= 0 )
        	{
        		EdUnl = this.getEdSec(ed, mat);
        	} 
        	// compression
        	if ( ed < 0 )
        	{
        		EdUnl = this.getEdo(mat);
        	} 
        return EdUnl;
    }
	/** Returns the tangential unloading module.
     * @return The tangential unloading module.
     */
	public double getEtUnl(IVector es, Material mat) {
		double EtUnl=0.0;
		EtUnl = this.getEto(mat);
        return EtUnl;
    }
    
    

}
