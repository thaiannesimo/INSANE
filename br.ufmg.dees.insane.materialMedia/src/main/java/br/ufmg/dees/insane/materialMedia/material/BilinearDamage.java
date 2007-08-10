package br.ufmg.dees.insane.materialMedia.material;

import java.io.Serializable;
import java.util.HashMap;

import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/** A class representing material BilinearDamage
* @author Alda Carolina L.S.Carvalho
* @since 01/05/2007
*/
public class BilinearDamage implements Material, Serializable {
    
	private static final long serialVersionUID = 1L;

	/** The label of this Material.*/
    protected String label;
    
    /** The zero value of this Material.*/
    private static final double zero = 0.0001; 

    /** The values of this Material. */
    private HashMap<String, Double> materialValues;
    
    /** The keys for the Map. */
    
    /** The modulus of elasticity 1 of this Material.*/
	public final String E0 = "E0";
	
    /** The modulus of elasticity 1 of this Material.*/
	public final String E1 = "E1";
	
	/** The modulus of elasticity 2 of this Material.*/
	public final String E2 = "E2";
	
	/** The modulus of Poisson of this Material.*/
	public final String POISSON = "ni";
	
	/** The isotropic hardening modulus of this Material.*/
	public final String BETA = "BETA";
    public final String Fc = "Fc";
    public final String ec = "ec";
    public final String Ft = "Ft";
    public final String et = "et";
    
    /**Constructs a BilinearDamage Material .*/
    public BilinearDamage()
	{
		label = "BilinearDamage";
		this.materialValues = new HashMap<String, Double>(8);
	}
    
    /**Constructs a BilinearDamage Material and sets its type to "CarreiraIngraffea", its elasticity modulus to E, its poisson ratio to ni and its beta to beta.*/
	public BilinearDamage(double E0,double E1, double E2, double ni, double Fc,double ec,
			                 double Ft,double et,double BETA)
	{
		label = "BlinearDamage";
		this.materialValues = new HashMap<String, Double>(8);
		this.setMaterialValues(this.E0, E0);
		this.setMaterialValues(this.E1, E1);
		this.setMaterialValues(this.E2,E2);
		this.setMaterialValues(this.POISSON, ni);
		this.setMaterialValues(this.BETA,BETA);
		this.setMaterialValues(this.ec,ec);
		this.setMaterialValues(this.Fc,Fc);
		this.setMaterialValues(this.Ft,Ft);
		this.setMaterialValues(this.et,et);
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
          return (Double)materialValues.get(key);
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
    
    /** The ShearModulus (G0)*/
    
    protected double getShearModulus(){
        double shearModulus = this.getMaterialValues(this.E0).doubleValue() / 2*(1 + this.getMaterialValues(this.POISSON).doubleValue());
        return shearModulus;
    }
    
    /** The ShearModulus (G12)*/
    
    protected double getShear12Modulus(){
        double shear12Modulus = 1/this.getShear21Modulus();
        return shear12Modulus;
    }
    
   /** The ShearModulus (G21) 
    * G21>= Beta*G0 
    * */
    
    protected double getShear21Modulus(){
        double shear21Modulus = this.getMaterialValues(this.E0).doubleValue()*this.getMaterialValues(this.E1).doubleValue()*
        this.getMaterialValues(this.E2).doubleValue()/this.getMaterialValues(this.E0).doubleValue()*this.getMaterialValues(this.E1).doubleValue()+
        this.getMaterialValues(this.E0).doubleValue()*this.getMaterialValues(this.E2).doubleValue()+ 2*this.getMaterialValues(this.POISSON).doubleValue()*
        this.getMaterialValues(this.E1).doubleValue()* this.getMaterialValues(this.E2).doubleValue();
       
        double G21 = shear21Modulus;
        double G0 = this.getShearModulus();
      if
      (G21>=this.getMaterialValues(this.BETA)*getShearModulus())
        {
    	  return G21;
        }
      else
      {
    	  return G0;
      }
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt()
     */
    public IMatrix getPt() {
        IMatrix Pt = new IMatrix(6,6);
        Pt.setElement(0,0,this.getMaterialValues(this.E1).doubleValue());
        Pt.setElement(0,1,this.getMaterialValues(this.POISSON).doubleValue());
        Pt.setElement(0,2,this.getMaterialValues(this.POISSON).doubleValue());
        Pt.setElement(1,0,this.getMaterialValues(this.POISSON).doubleValue());
        Pt.setElement(1,1,this.getMaterialValues(this.E2).doubleValue());
        Pt.setElement(1,2,this.getMaterialValues(this.POISSON).doubleValue());
        Pt.setElement(2,0,this.getMaterialValues(this.POISSON).doubleValue());
        Pt.setElement(2,1,this.getMaterialValues(this.POISSON).doubleValue());
        Pt.setElement(2,2,0);
        Pt.setElement(3,3,this.getShear12Modulus()*this.getMaterialValues(this.BETA));
        Pt.setElement(4,4,this.getShear21Modulus()*this.getMaterialValues(this.BETA));
        Pt.setElement(5,5,0);
        return Pt;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt(br.ufmg.dees.insane.util.IMatrix)
     */
    public IMatrix getPt(IMatrix e) {
        IMatrix Pt = new IMatrix(6,6);
        Pt.setElement(0,0,getPt11(e.getElement(0,0)));
        Pt.setElement(0,1,getPt12(e.getElement(0,1)));
        Pt.setElement(0,2,getPt13(e.getElement(0,2)));
        Pt.setElement(1,0,getPt21(e.getElement(1,0)));
        Pt.setElement(1,1,getPt22(e.getElement(1,1)));
        Pt.setElement(1,2,getPt23(e.getElement(1,2)));
        Pt.setElement(2,0,getPt31(e.getElement(2,0)));
        Pt.setElement(2,1,getPt32(e.getElement(2,1)));
        Pt.setElement(2,2,getPt33(e.getElement(2,2)));
        Pt.setElement(3,3,getPt44(e.getElement(0,1)));
        Pt.setElement(4,4,getPt55(e.getElement(0,2)));
        Pt.setElement(5,5,getPt66(e.getElement(1,2)));
        return Pt;
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt11(double)
     */
    private double getPt11(double e11) {
        double fc = this.getMaterialValues(this.Fc).doubleValue();
        double ec = this.getMaterialValues(this.ec).doubleValue();
        double E0 = this.getMaterialValues(this.E0).doubleValue();
        double ft = this.getMaterialValues(this.Ft).doubleValue();
        double et = this.getMaterialValues(this.et).doubleValue();
        
        double kc = 1.0/(1.0-(fc/(E0*ec)));
        double deltaE=(et- (ft/E0));
        double gf = ft*(deltaE)/2;
        double ecr=et+2*(gf/ft);
        
        double x = 0;
        if(e11>0){
            x=-ft/(ecr-et);
            if(x==0) x=zero;
            }
        if(e11<=0){
            x=E0*(1+(1-kc)*Math.pow(e11/ec,kc)*(E0*(ec/fc)-1))/Math.pow((1+Math.pow(e11/ec,kc)*(E0*(ec/fc)-1)), 2);
            if(x==0) x=zero;
            }
        return x;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt12(double)
     */
    private double getPt12(double e12) {
        return this.getMaterialValues(this.POISSON).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt13(double)
     */
    private double getPt13(double e13) {
        return this.getMaterialValues(this.POISSON).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt14(double)
     */
    public double getPt14(double e14) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt21(double)
     */
    private double getPt21(double e21) {
        return this.getMaterialValues(this.POISSON).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt22(double)
     */
    private double getPt22(double e22) {
        double fc = this.getMaterialValues(this.Fc).doubleValue();
        double ec = this.getMaterialValues(this.ec).doubleValue();
        double E0 = this.getMaterialValues(this.E0).doubleValue();
        double ft = this.getMaterialValues(this.Ft).doubleValue();
        double et = this.getMaterialValues(this.et).doubleValue();
        double kc = 1.0/(1.0-(fc/(E0*ec)));
        double deltaE=(et- (ft/E0));
        double gf = ft*(deltaE)/2;
        double ecr=et+2*(gf/ft);
        double x = 0;
        if(e22>0){
            x=-ft/(ecr-et);
            if(x==0) x=zero;
            }
        if(e22<=0){
            x=E0*(1+(1-kc)*Math.pow(e22/ec,kc)*(E0*(ec/fc)-1))/Math.pow((1+Math.pow(e22/ec,kc)*(E0*(ec/fc)-1)), 2);
            if(x==0) x=zero;
            }
        return x;
    }
   

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt23(double)
     */
    private double getPt23(double e23) {
        return this.getMaterialValues(this.POISSON).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt31(double)
     */
    private double getPt31(double e31) {
        return this.getMaterialValues(this.POISSON).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt32(double)
     */
    private double getPt32(double e32) {
        return this.getMaterialValues(this.POISSON).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt33(double)
     */
    private double getPt33(double e33) {
        double fc = this.getMaterialValues(this.Fc).doubleValue();
        double ec = this.getMaterialValues(this.ec).doubleValue();
        double E0 = this.getMaterialValues(this.E0).doubleValue();
        double ft = this.getMaterialValues(this.Ft).doubleValue();
        double et = this.getMaterialValues(this.et).doubleValue();
        double kc = 1.0/(1.0-(fc/(E0*ec)));
        double deltaE=(et- (ft/E0));
        double gf = ft*(deltaE)/2;
        double ecr=et+2*(gf/ft);
        double x = 0;
        if(e33>0){
            x=-ft/(ecr-et);
            if(x==0) x=zero;
            }
        if(e33<=0){
            x=E0*(1+(1-kc)*Math.pow(e33/ec,kc)*(E0*(ec/fc)-1))/Math.pow((1+Math.pow(e33/ec,kc)*(E0*(ec/fc)-1)), 2);
            if(x==0) x=zero;
            }
        return x;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt44(double)
     */
    private double getPt44(double e44) {
        return this.getMaterialValues(this.E0).doubleValue()/(2.0*(1+this.getMaterialValues(this.POISSON).doubleValue()));
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt55(double)
     */
    private double getPt55(double e55) {
        return this.getMaterialValues(this.E0).doubleValue()/(2.0*(1+this.getMaterialValues(this.POISSON).doubleValue()));
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt66(double)
     */
    private double getPt66(double e66) {
        return this.getMaterialValues(this.E0).doubleValue()/(2.0*(1+this.getMaterialValues(this.POISSON).doubleValue()));
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs()
     */
    public IMatrix getPs() {
        IMatrix Ps = new IMatrix(6,6);
        Ps.setElement(0,0,this.getMaterialValues(this.E1).doubleValue());
        Ps.setElement(0,1,this.getMaterialValues(this.POISSON).doubleValue());
        Ps.setElement(0,2,this.getMaterialValues(this.POISSON).doubleValue());
        Ps.setElement(1,0,this.getMaterialValues(this.POISSON).doubleValue());
        Ps.setElement(1,1,this.getMaterialValues(this.E2).doubleValue());
        Ps.setElement(1,2,this.getMaterialValues(this.POISSON).doubleValue());
        Ps.setElement(2,0,this.getMaterialValues(this.POISSON).doubleValue());
        Ps.setElement(2,1,this.getMaterialValues(this.POISSON).doubleValue());
        Ps.setElement(2,2,0);
        Ps.setElement(3,3,this.getShear12Modulus()*this.getMaterialValues(this.BETA));
        Ps.setElement(4,4,this.getShear21Modulus()*this.getMaterialValues(this.BETA));
        Ps.setElement(5,5,0);
        return Ps;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs(br.ufmg.dees.insane.util.IMatrix)
     */
    public IMatrix getPs(IMatrix e) {
        IMatrix Ps = new IMatrix(6,6);
        Ps.setElement(0,0,getPs11(e.getElement(0,0)));
        Ps.setElement(0,1,getPs12(e.getElement(0,1)));
        Ps.setElement(0,2,getPs13(e.getElement(0,2)));
        Ps.setElement(1,0,getPs21(e.getElement(1,0)));
        Ps.setElement(1,1,getPs22(e.getElement(1,1)));
        Ps.setElement(1,2,getPs23(e.getElement(1,2)));
        Ps.setElement(2,0,getPs31(e.getElement(2,0)));
        Ps.setElement(2,1,getPs32(e.getElement(2,1)));
        Ps.setElement(2,2,getPs33(e.getElement(2,2)));
        Ps.setElement(3,3,getPs44(e.getElement(0,1)));
        Ps.setElement(4,4,getPt55(e.getElement(0,2)));
        Ps.setElement(5,5,getPt66(e.getElement(1,2)));
        return Ps;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs11(double)
     */
    private double getPs11(double e11) {
        double fc = this.getMaterialValues(this.Fc).doubleValue();
        double ec = this.getMaterialValues(this.ec).doubleValue();
        double E0 = this.getMaterialValues(this.E0).doubleValue();
        double ft = this.getMaterialValues(this.Ft).doubleValue();
        double et = this.getMaterialValues(this.et).doubleValue();
        
        double kc = 1.0/(1.0-(fc/(E0*ec)));
        double deltaE=(et- (ft/E0));
        double gf = ft*(deltaE)/2;
        double ecr=et+2*(gf/ft);
        
        double x = 0;
        if(e11>0){
            x=((ft/(E0*(ecr-et)))*(ecr-e11)/e11)*E0*e11;
            if(x==0) x=zero;
            }
        if(e11==0){
            x=E0;
            }
        if(e11<0){
            x=(e11*E0)/(1+(Math.pow(e11/ec, kc))*((E0*ec)/fc)-1);
            if(x==0) x=zero;
            }
        return x;
    }


    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs12(double)
     */
    private double getPs12(double e12) {
        return this.getMaterialValues(this.POISSON).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs13(double)
     */
    private double getPs13(double e13) {
        return this.getMaterialValues(this.POISSON).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs21(double)
     */
    private double getPs21(double e21) {
        return this.getMaterialValues(this.POISSON).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs22(double)
     */
    private double getPs22(double e22) {
        double fc = this.getMaterialValues(this.Fc).doubleValue();
        double ec = this.getMaterialValues(this.ec).doubleValue();
        double E0 = this.getMaterialValues(this.E0).doubleValue();
        double ft = this.getMaterialValues(this.Ft).doubleValue();
        double et = this.getMaterialValues(this.et).doubleValue();
        
        double kc = 1.0/(1.0-(fc/(E0*ec)));
        double deltaE=(et- (ft/E0));
        double gf = ft*(deltaE)/2;
        double ecr=et+2*(gf/ft);
        
        double x = 0;
        if(e22>0){
            x=((ft/(E0*(ecr-et)))*(ecr-e22)/e22)*E0*e22;
            if(x==0) x=zero;
            }
        if(e22==0){
            x=E0;
            }
        if(e22<0){
            x=(e22*E0)/(1+(Math.pow(e22/ec, kc))*((E0*ec)/fc)-1);
            if(x==0) x=zero;
            }
        return x;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs23(double)
     */
    private double getPs23(double e23) {
        return this.getMaterialValues(this.POISSON).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs31(double)
     */
    private double getPs31(double e31) {
        return this.getMaterialValues(this.POISSON).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs32(double)
     */
    private double getPs32(double e32) {
        return this.getMaterialValues(this.POISSON).doubleValue();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs33(double)
     */
    private double getPs33(double e33) {
        double fc = this.getMaterialValues(this.Fc).doubleValue();
        double ec = this.getMaterialValues(this.ec).doubleValue();
        double E0 = this.getMaterialValues(this.E0).doubleValue();
        double ft = this.getMaterialValues(this.Ft).doubleValue();
        double et = this.getMaterialValues(this.et).doubleValue();
      
        double kc = 1.0/(1.0-(fc/(E0*ec)));
        double deltaE=(et- (ft/E0));
        double gf = ft*(deltaE)/2;
        double ecr=et+2*(gf/ft);
        
        double x = 0;
        if(e33>0){
            x=((ft/(E0*(ecr-et)))*(ecr-e33)/e33)*E0*e33;
            if(x==0) x=zero;
            }
        if(e33==0){
            x=E0;
            }
        if(e33<0){
            x=(e33*E0)/(1+(Math.pow(e33/ec, kc))*((E0*ec)/fc)-1);
            if(x==0) x=zero;
            }
        return x;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs44(double)
     */
    private double getPs44(double e44) {
        return this.getMaterialValues(this.E0).doubleValue()/(2.0*(1+this.getMaterialValues(this.POISSON).doubleValue()));
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getUnload(br.ufmg.dees.insane.util.IMatrix)
     */
    public IMatrix getUnload(IMatrix e) {
        return this.getUnload();
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getUnload()
     */
    public IMatrix getUnload() {
        IMatrix Unload = new IMatrix(6,6);
        Unload.setElement(0,0,this.getMaterialValues(this.E1).doubleValue());
        Unload.setElement(1,1,this.getMaterialValues(this.E2).doubleValue());
        Unload.setElement(2,2,0);
        Unload.setElement(3,3,this.getShear12Modulus()*this.getMaterialValues(this.BETA));
        Unload.setElement(4,4,this.getShear21Modulus()*this.getMaterialValues(this.BETA));
        Unload.setElement(5,5,0);
        return Unload;
    }
	 
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getMaterialValues()
     */
    public HashMap<String, Double> getMaterialValues() {
        return this.materialValues;
    }
    
	@Override
	public IMatrix getTangComposedProperties(double kv, double kd, IVector kt) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getSecComposedProperties(double kv, double kd, IVector kt) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getUnlComposedProperties(double kv, double kd, IVector kt) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public double devDamageGrad(double ed) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public double shearDamageGrad(IVector es) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public double volDamageGrad(double ev) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public double getEdo() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public double getEto() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public double getEvo() {
		// TODO Auto-generated method stub
		return 0;
	}

}