package br.ufmg.dees.insane.materialMedia.material;

import java.io.Serializable;
import java.util.HashMap;

import br.ufmg.dees.insane.util.IMatrix;

/** 
 * A class representing material CarreiraIngraffea
<<<<<<< .mine
 * @author Carvalho,Alda Carolina 
 * @since 01/05/2007
=======
 * @author Alda Carolina Carvalho, Flavio Fonseca
 * @since 01/05/2007, last modified September 2007
>>>>>>> .r446
 */
public class CarreiraIngraffea implements Concrete, Serializable {

	private static final long serialVersionUID = 1L;

	/** The label of this Material.*/
	protected String label;

	/** The zero value of this Material.*/
	private final double zero = 0.0001; 

	/** The values of this Material. */
	private final HashMap<String, Double> materialValues;

	/**
	 * Constructs a CarreiraIngraffea Material.
	 */
	public CarreiraIngraffea() {
		label = "CarreiraIngraffea";
		this.materialValues = new HashMap<String, Double>(7);
	}

	/**
	 * Constructs a BilinearDamage Material and sets its type to "CarreiraIngraffea",
	 * its elasticity modulus to E, its poisson ratio to ni and its beta to beta.
	 */
	public CarreiraIngraffea(double E0,double Es, double nu, double fc,double ec, double ft,double gf,double b) {
		label = "CarreiraIngraffea";
		this.materialValues = new HashMap<String, Double>(7);
		this.setMaterialValues(Concrete.E0, E0);
		this.setMaterialValues(Material.POISSON, nu);
		this.setMaterialValues(Concrete.Fc,fc);
		this.setMaterialValues(Concrete.Ft,ft);
		this.setMaterialValues(Concrete.gf,gf);
		this.setMaterialValues(Concrete.BETA,b);
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getLabel()
	 */
	public String getLabel() {
		return label;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#setLabel(java.lang.String)
	 */
	public void setLabel(String m) {
		this.label = m;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getMaterialValues(java.lang.String)
	 */
	public Double getMaterialValues(String key) {
		return materialValues.get(key);
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#materialValuesContainsKey(java.lang.String)
	 */
	public boolean materialValuesContainsKey(String key) {
		return materialValues.containsKey(key);
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#setMaterialValues(java.lang.String, double)
	 */
	public void setMaterialValues(String key, double d) {
		Double od = new Double(d);
		materialValues.put(key, od);
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt()
	 */
	public IMatrix getPt() {
		IMatrix Pt = new IMatrix(6,6);
		Pt.setElement(0,0,this.getMaterialValues(Concrete.E0).doubleValue());
		Pt.setElement(0,1,this.getMaterialValues(Material.POISSON).doubleValue());
		Pt.setElement(0,2,this.getMaterialValues(Material.POISSON).doubleValue());
		Pt.setElement(1,0,this.getMaterialValues(Material.POISSON).doubleValue());
		Pt.setElement(1,1,this.getMaterialValues(Concrete.E0).doubleValue());
		Pt.setElement(1,2,this.getMaterialValues(Material.POISSON).doubleValue());
		Pt.setElement(2,0,this.getMaterialValues(Material.POISSON).doubleValue());
		Pt.setElement(2,1,this.getMaterialValues(Material.POISSON).doubleValue());
		Pt.setElement(2,2,this.getMaterialValues(Concrete.E0).doubleValue());
		double go = this.getMaterialValues(Concrete.E0).doubleValue()/(2*(1+this.getMaterialValues(Material.POISSON).doubleValue()));
		Pt.setElement(3,3,go);
		Pt.setElement(4,4,go);
		Pt.setElement(5,5,go);
		return Pt;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPt(IMatrix e) {
		IMatrix Pt = new IMatrix(6,6);
		double Eo = this.getMaterialValues(Concrete.E0).doubleValue();
		double E1 = this.getPt(e.getElement(0,0));
		double E2 = this.getPt(e.getElement(1,1));
		double E3 = this.getPt(e.getElement(2,2));
		Pt.setElement(0,0,E1);
		Pt.setElement(0,1,this.getMaterialValues(Material.POISSON)*(E2/Eo));
		Pt.setElement(0,2,this.getMaterialValues(Material.POISSON)*(E3/Eo));

		Pt.setElement(1,0,this.getMaterialValues(Material.POISSON)*(E1/Eo));
		Pt.setElement(1,1,E2);
		Pt.setElement(1,2,this.getMaterialValues(Material.POISSON)*(E3/Eo));

		Pt.setElement(2,0,this.getMaterialValues(Material.POISSON)*(E1/Eo));
		Pt.setElement(2,1,this.getMaterialValues(Material.POISSON)*(E2/Eo));
		Pt.setElement(2,2,E3);

		Pt.setElement(3,3,getG(E1, E2));
		Pt.setElement(4,4,getG(E1, E3));
		Pt.setElement(5,5,getG(E2, E3));
		return Pt;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs()
	 */
	public IMatrix getPs() {
		return this.getPt();
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPs(IMatrix e) {
		IMatrix Ps = new IMatrix(6,6);
		double Eo = this.getMaterialValues(Concrete.E0).doubleValue();
		double E1 = this.getPs(e.getElement(0,0));
		double E2 = this.getPs(e.getElement(1,1));
		double E3 = this.getPs(e.getElement(2,2));
		Ps.setElement(0,0,E1);
		Ps.setElement(0,1,this.getMaterialValues(Material.POISSON)*(E2/Eo));
		Ps.setElement(0,2,this.getMaterialValues(Material.POISSON)*(E3/Eo));

		Ps.setElement(1,0,this.getMaterialValues(Material.POISSON)*(E1/Eo));
		Ps.setElement(1,1,E2);
		Ps.setElement(1,2,this.getMaterialValues(Material.POISSON)*(E3/Eo));

		Ps.setElement(2,0,this.getMaterialValues(Material.POISSON)*(E1/Eo));
		Ps.setElement(2,1,this.getMaterialValues(Material.POISSON)*(E2/Eo));
		Ps.setElement(2,2,E3);

		Ps.setElement(3,3,getG(E1, E2));
		Ps.setElement(4,4,getG(E1, E3));
		Ps.setElement(5,5,getG(E2, E3));
		return Ps;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getUnload(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getUnload(IMatrix e) {
		return this.getPs(e);
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getUnload()
	 */
	public IMatrix getUnload() {
		return this.getPs();
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getMaterialValues()
	 */
	public HashMap<String, Double> getMaterialValues() {
		return this.materialValues;
	}

	/**
	 * @param Ei The longitudinal modulus in i direction
	 * @param Ej The longitudinal modulus in i direction
	 * @return the Shear modulus in i-j plane
	 */
	private double getG(double Ei, double Ej){
		double Eo = this.getMaterialValues(Concrete.E0).doubleValue();
		double nu = this.getMaterialValues(Material.POISSON);
		double Gij = Eo*Ei*Ej/(Eo*Ei+Eo*Ej+2*nu*Ei*Ej);
		double Go = this.getMaterialValues(Concrete.E0).doubleValue()/(2*(1+this.getMaterialValues(Material.POISSON).doubleValue()));
		double b = this.getMaterialValues(Concrete.BETA);
		if
		(Gij>=b*Go){
			return Gij;
		}
		else{
			return Go;
		}
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt11(double)
	 */
	private double getPt(double e) {
		double fc = this.getMaterialValues(Concrete.Fc).doubleValue();
		double E0 = this.getMaterialValues(Concrete.E0).doubleValue();
		double ft = this.getMaterialValues(Concrete.Ft).doubleValue();
		double EpsilonC = this.getMaterialValues(Concrete.EpsilonC).doubleValue();
		double gf = this.getMaterialValues(Concrete.gf).doubleValue();

		double Etan = this.zero;
		//Tension
		if(e > 0){
			double epsilon = ft/E0;
			if(e < epsilon){
				Etan = E0;
			}
			else{
				Etan = ft/gf;
			}
		}
		//compression

		else{

			if(Math.abs(e) <= EpsilonC){
				Etan = E0;
			}
			else{
				Etan = (1/(1-(fc/EpsilonC*E0))) ;
			}
		}
		return Etan;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs11(double)
	 */
	private double getPs(double e) {
		double fc = this.getMaterialValues(Concrete.Fc).doubleValue();
		double E0 = this.getMaterialValues(Concrete.E0).doubleValue();
		double ft = this.getMaterialValues(Concrete.Ft).doubleValue();
		double EpsilonC = this.getMaterialValues(Concrete.EpsilonC).doubleValue();
		double gf = this.getMaterialValues(Concrete.gf).doubleValue();
		double Esec = this.zero;

		//Tension
		if(e > 0){
			double epsilon = ft/E0;
			if(e < epsilon){
				Esec = E0;
			}
			else{
				double k = ft/gf;
				Esec = (ft/(E0*e))*Math.exp(k*(epsilon-e));
			}
		}

		//Compression
		else{

			if(Math.abs(e) <= EpsilonC){
				Esec = E0;
			}
			else{
				double k= (1/(1-(fc/EpsilonC*E0)));
				Esec = 1/(1+(Math.pow(Math.abs(e)/EpsilonC,k)*((E0*EpsilonC)/fc)-1));
			}
		}
		return Esec;
	}

}