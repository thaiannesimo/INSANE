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
import br.ufmg.dees.insane.materialMedia.material.MicroplaneMaterial;
import br.ufmg.dees.insane.materialMedia.materialPoint.MicroplaneMaterialPoint;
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
    @SuppressWarnings("unchecked")
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    	try {
			this.check(am);
			this.check(mat);
		} catch (AnalysisModelNotValid e) {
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
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#init(java.util.HashMap, java.util.HashMap, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material)
     */
    public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel am, Material mat) {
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
       double fv = this.volDamage(var,ev, mat) - dv;
       return fv;
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel#devLoadFunction(br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, double)
     */
    @Override
	public double devLoadFunction(double var, double ed, Material mat, double dd){
       double fd = this.devDamage(var, ed, mat) - dd;
       return fd;
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel#shearLoadFunction(br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, double)
     */
    @Override
	public double shearLoadFunction(double var, Material mat, double dt){
       double fs = this.tanDamage(var,mat) - dt;
       return fs;
    }
    
    @Override
	public double volDamage(double var, double ev, Material mat){
    	double dv = 0.0;
    	// tension
    	if ( ev >= 0 )
    	{
    		double A = Math.pow(var/mat.getMaterialValues(MicroplaneMaterial.a1).doubleValue(),mat.getMaterialValues(MicroplaneMaterial.p1).doubleValue());
    		dv = 1.0 -  Math.exp(-A); 
    	} 
    	// compression
    	if ( ev < 0 )
    	{
    		double A1 = Math.pow(1-var/mat.getMaterialValues(MicroplaneMaterial.a).doubleValue(),-mat.getMaterialValues(MicroplaneMaterial.p).doubleValue());
    		double B1 = Math.pow(-var/mat.getMaterialValues(MicroplaneMaterial.b).doubleValue(),mat.getMaterialValues(MicroplaneMaterial.q).doubleValue());
    		dv = 1.0 - (A1 - B1); 
    	}
    	return dv;
    }
    
    
    @Override
	public double devDamage(double var, double ed, Material mat){
    	double dd = 0.0;
    	// tension
    	if ( ed >= 0 )
    	{
    		double A = Math.pow(var/mat.getMaterialValues(MicroplaneMaterial.a1).doubleValue(),mat.getMaterialValues(MicroplaneMaterial.p1).doubleValue());
    		dd = 1.0 -  Math.exp(-A); 
    	} 
    	// compression
    	if ( ed < 0 )
    	{
    		double A = Math.pow(var/mat.getMaterialValues(MicroplaneMaterial.a2).doubleValue(),mat.getMaterialValues(MicroplaneMaterial.p2).doubleValue());
    		dd = 1.0 -  Math.exp(-A); 
    	}
    	return dd;
    }
    
    
    @Override
	public double tanDamage(double var, Material mat){
    	double dt = 0.0;
    	double A = Math.pow(var/mat.getMaterialValues(MicroplaneMaterial.a3).doubleValue(),mat.getMaterialValues(MicroplaneMaterial.p3).doubleValue());
    	dt = 1.0 -  Math.exp(-A); 
    	return dt;
    }
    
    @Override
	public void volEnergy(double ev, Material mat, HashMap<Object, Object> mp){
    	double Yv = 0.5 * ev * this.getEvo(mat) * ev;
    	mp.put(MicroplaneConstModel.VOL_ENERGY, Yv);
    }
    @Override
	public void devEnergy(double ed, Material mat, HashMap<Object, Object> mp){
    	double Yd = 0.5 * ed * this.getEdo(mat) * ed;
    	mp.put(MicroplaneConstModel.DEV_ENERGY, Yd);
    }
    @Override
	public void tanEnergy(IVector es, Material mat, HashMap<Object, Object> mp){
    	IVector aux = new IVector(3);
    	aux.setElement(0,es.getElement(0) * this.getEto(mat).getElement(0, 0) + es.getElement(1) * this.getEto(mat).getElement(0, 1) + es.getElement(2) * this.getEto(mat).getElement(0, 2));
    	aux.setElement(1,es.getElement(0) * this.getEto(mat).getElement(1, 0) + es.getElement(1) * this.getEto(mat).getElement(1, 1) + es.getElement(2) * this.getEto(mat).getElement(1, 2));
    	aux.setElement(2,es.getElement(0) * this.getEto(mat).getElement(2, 0) + es.getElement(1) * this.getEto(mat).getElement(2, 1) + es.getElement(2) * this.getEto(mat).getElement(2, 2));
    	double Yt = 0.5 * aux.dot(es);
    	mp.put(MicroplaneConstModel.SHEAR_ENERGY, Yt);
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel#volDamageGrad(double, br.ufmg.dees.insane.materialMedia.material.Material)
     */
    @Override
	public double volDamageGrad(double ev, Material mat) {
        double volGrad=0.0;        
    	// tension
    	if ( ev >= 0 )
    	{
    		double A = Math.pow(ev/mat.getMaterialValues(MicroplaneMaterial.a1).doubleValue(),mat.getMaterialValues(MicroplaneMaterial.p1).doubleValue());
    		volGrad = Math.exp(-A)* Math.pow(1.0/mat.getMaterialValues(MicroplaneMaterial.a1).doubleValue(),mat.getMaterialValues(MicroplaneMaterial.p1).doubleValue()) * Math.pow(ev,mat.getMaterialValues(MicroplaneMaterial.p1).doubleValue()-1.0) * mat.getMaterialValues(MicroplaneMaterial.p1).doubleValue(); 
    	} 
    	// compression
    	if ( ev < 0 )
    	{
    		double A2 = Math.pow(1-ev/mat.getMaterialValues(MicroplaneMaterial.a).doubleValue(),-mat.getMaterialValues(MicroplaneMaterial.p).doubleValue()-1.0);
    		double B2 = Math.pow(-ev/mat.getMaterialValues(MicroplaneMaterial.b).doubleValue(),mat.getMaterialValues(MicroplaneMaterial.q).doubleValue()-1.0);
    		volGrad = (A2 * mat.getMaterialValues(MicroplaneMaterial.p).doubleValue()/mat.getMaterialValues(MicroplaneMaterial.a).doubleValue()) - (B2 * mat.getMaterialValues(MicroplaneMaterial.q).doubleValue()/mat.getMaterialValues(MicroplaneMaterial.b).doubleValue());
    	} 
    return volGrad;
}
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel#devDamageGrad(double, br.ufmg.dees.insane.materialMedia.material.Material)
     */
    @Override
	public double devDamageGrad(double ed, Material mat) {
    	double devGrad=0.0;        
    	// tension
    	if ( ed >= 0 )
    	{
    		double A = Math.pow(ed/mat.getMaterialValues(MicroplaneMaterial.a1).doubleValue(),mat.getMaterialValues(MicroplaneMaterial.p1).doubleValue());
    		devGrad = Math.exp(-A)* Math.pow(1.0/mat.getMaterialValues(MicroplaneMaterial.a1).doubleValue(),mat.getMaterialValues(MicroplaneMaterial.p1).doubleValue()) * Math.pow(ed,mat.getMaterialValues(MicroplaneMaterial.p1).doubleValue()-1.0) * mat.getMaterialValues(MicroplaneMaterial.p1).doubleValue(); 
    	} 
    	// compression
    	if ( ed < 0 )
    	{
    		double A = Math.pow(ed/mat.getMaterialValues(MicroplaneMaterial.a2).doubleValue(),mat.getMaterialValues(MicroplaneMaterial.p2).doubleValue());
    		devGrad = Math.exp(-A)* Math.pow(1.0/mat.getMaterialValues(MicroplaneMaterial.a2).doubleValue(),mat.getMaterialValues(MicroplaneMaterial.p2).doubleValue()) * Math.pow(ed,mat.getMaterialValues(MicroplaneMaterial.p2).doubleValue()-1.0) * mat.getMaterialValues(MicroplaneMaterial.p2).doubleValue(); 
    	} 
    	return devGrad;
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel#shearDamageGrad(br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.materialMedia.material.Material)
     */
    @Override
	public double shearDamageGrad(double es, Material mat) {
    	double shearGrad = 0.0;
    	double A = Math.pow(es/mat.getMaterialValues(MicroplaneMaterial.a3).doubleValue(),mat.getMaterialValues(MicroplaneMaterial.p3).doubleValue());
    	shearGrad = Math.exp(-A)* Math.pow(1.0/mat.getMaterialValues(MicroplaneMaterial.a3).doubleValue(),mat.getMaterialValues(MicroplaneMaterial.p3).doubleValue()) * Math.pow(es,mat.getMaterialValues(MicroplaneMaterial.p3).doubleValue()-1.0) * mat.getMaterialValues(MicroplaneMaterial.p3).doubleValue();
		return shearGrad;
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel#getEvo(br.ufmg.dees.insane.materialMedia.material.Material)
     */
    @Override
	public double getEvo(Material mat){
    	return (mat.getMaterialValues(Material.ELASTICITY).doubleValue()/(1.0 - 2.0 * mat.getMaterialValues(Material.POISSON).doubleValue()));
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel#getEdo(br.ufmg.dees.insane.materialMedia.material.Material)
     */
    @Override
	public double getEdo(Material mat){
    	return (mat.getMaterialValues(Material.ELASTICITY).doubleValue()/(1.0 + mat.getMaterialValues(Material.POISSON).doubleValue()));
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel#getEto(br.ufmg.dees.insane.materialMedia.material.Material)
     */
    @Override
	public IMatrix getEto(Material mat){
    	IMatrix Eto = new IMatrix(3,3);
    	Eto.setZero();
    	Eto.setElement(0, 0, mat.getMaterialValues(Material.ELASTICITY).doubleValue()/(1.0 + mat.getMaterialValues(Material.POISSON).doubleValue()));
    	Eto.setElement(1, 1, mat.getMaterialValues(Material.ELASTICITY).doubleValue()/(1.0 + mat.getMaterialValues(Material.POISSON).doubleValue()));
    	Eto.setElement(2, 2, mat.getMaterialValues(Material.ELASTICITY).doubleValue()/(1.0 + mat.getMaterialValues(Material.POISSON).doubleValue()));
    	return Eto;
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel#getVolDef(br.ufmg.dees.insane.util.IVector,br.ufmg.dees.insane.analysisModel.AnalysisModel,br.ufmg.dees.insane.materialMedia.material.Material)
     */
    public double getVolDef(IVector e, AnalysisModel am, Material mat ){
    	IMatrix def = am.getInternalVariablesTensor(e, mat.getPs());
    	return (def.getElement(0,0)+ def.getElement(1,1)+ def.getElement(2,2))/3.0;   	
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel#getDevDef(br.ufmg.dees.insane.util.IVector,br.ufmg.dees.insane.analysisModel.AnalysisModel,br.ufmg.dees.insane.materialMedia.material.Material)
     */
    public double getDevDef(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> mp ){
    	IMatrix def = am.getInternalVariablesTensor(e, mat.getPs());
    	double dn  =   def.getElement(0,0)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n1*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n1  +   def.getElement(0,1)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n1*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n2  +   def.getElement(0,2)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n1*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n3  +
    	def.getElement(1,0)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n2*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n1  +   def.getElement(1,1)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n2*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n2  +   def.getElement(1,2)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n2*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n3  +
        def.getElement(2,0)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n3*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n1  + def.getElement(2,1)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n3*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n2  + def.getElement(2,2)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n3*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n3;
    	return (dn - this.getVolDef(e, am, mat));    	
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel#getTanDef(br.ufmg.dees.insane.util.IVector,br.ufmg.dees.insane.analysisModel.AnalysisModel,br.ufmg.dees.insane.materialMedia.material.Material)
     */
    public IVector getTanDef(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> mp ){
    	IVector TanDef = new IVector(3);
    	IMatrix def = am.getInternalVariablesTensor(e, mat.getPs());
    	double dn  =   def.getElement(0,0)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n1*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n1  +   def.getElement(0,1)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n1*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n2  +   def.getElement(0,2)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n1*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n3  +
    	def.getElement(1,0)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n2*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n1  +   def.getElement(1,1)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n2*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n2  +   def.getElement(1,2)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n2*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n3  +
        def.getElement(2,0)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n3*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n1  + def.getElement(2,1)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n3*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n2  + def.getElement(2,2)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n3*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n3;
    	TanDef.setElement(0, (def.getElement(0,0)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n1  +   def.getElement(0,1)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n2  +   def.getElement(0,2)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n3)-dn*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n1); 
    	TanDef.setElement(1, (def.getElement(1,0)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n1  +   def.getElement(1,1)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n2  +   def.getElement(1,2)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n3)-dn*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n2);
    	TanDef.setElement(2, (def.getElement(2,0)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n1  + def.getElement(2,1)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n2  + def.getElement(2,2)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n3)-dn*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n3);
    	return TanDef;    	
    }

}
