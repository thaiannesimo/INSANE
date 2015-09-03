package br.ufmg.dees.insane.materialMedia.materialLaw;

public interface MaterialLaw {

	public double getStressStrainLaw(double e);
	
	public double getDerivedStressStrainLaw(double e);
	
	public double getDamageLaw(double e);
	
	public double getDerivedDamageLaw(double e);
	
	public double getInelasticLaw(double e);
	
	public double getDerivedInelasticLaw(double e);
	
}
