package br.ufmg.dees.insane.materialMedia.material;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.LinearElasticConstModel;



public class ThermalMaterial extends Material implements Serializable{
	
	private static final long serialVersionUID = 1L;
	

	

	public ThermalMaterial(){
		this.setLabel("Thermal");
		this.setMaterialValues(new HashMap<String, Double>(4));
		double conductivity = 1.0;
		double density = 1.0;
		double specificHeat = 1.0;
		double emissivity = 1.0;

		this.setMaterialValues(Material.CONDUCTIVITY, conductivity);
		this.setMaterialValues(Material.DENSITY, density);
		this.setMaterialValues(Material.SPECIFC_HEAT, specificHeat);
		this.setMaterialValues(Material.EMISSIVITY, emissivity);
				
	}
	
	public ArrayList<ConstitutiveModel> getConstitutiveModels() {
		ArrayList<ConstitutiveModel> al = new ArrayList<ConstitutiveModel>();
		al.add(new LinearElasticConstModel());
		return al;		
	}
	
	public boolean isCombinable(ConstitutiveModel a) {
		if (a instanceof LinearElasticConstModel) {
			return true;
		}
		return false;
	}

	@Override
	public boolean isCombinable(ConstitutiveModel constModel, AnalysisModel am) {
		// TODO Auto-generated method stub
		return false;
	}
	
	
}
