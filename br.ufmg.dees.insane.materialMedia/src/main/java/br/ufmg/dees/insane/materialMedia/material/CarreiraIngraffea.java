package br.ufmg.dees.insane.materialMedia.material;

import java.io.Serializable;
import java.util.HashMap;

import br.ufmg.dees.insane.util.IMatrix;

/** A class representing material CarreiraIngraffea
* @author Alda Carolina L.S.Carvalho
* @since 01/05/2007
*/
public class CarreiraIngraffea implements Material, Serializable {
    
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
        
    
    /**Constructs a CarreiraIngraffea Material .*/
    public CarreiraIngraffea()
	{
		label = "CarreiraIngraffea";
		this.materialValues = new HashMap<String, Double>(8);
	}
    
    /**Constructs a CarreiraIngraffea Material and sets its type to "CarreiraIngraffea", its elasticity modulus to E, its poisson ratio to ni and its beta to beta.*/
	public CarreiraIngraffea(double E0,double E1, double E2, double ni, double Fc,double ec,
			                 double Ft,double et,double BETA)
	{
		label = "CarreiraIngraffea";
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
        double kt = ft/gf;
        
        double x = 0;
        if(e11>0){
            x=(-kt*ft)*Math.exp(-kt*(e11-et));
            if(x==0) x=zero;
            }
        if(e11<=0){
            x=((fc*kc)/(ec*(kc-1)+Math.pow(e11/ec, kc)))-((fc*Math.pow(ec,2*kc-1)/kc*Math.pow(e11, 2*(kc-1))*e11 ));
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
    private double getPt14(double e14) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt15(double)
     */
    private double getPt15(double e15) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt16(double)
     */
    private double getPt16(double e16) {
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
        double kt = ft/gf; 
        
        double x = 0;
        if(e22>0){
            x=(-kt*ft)*Math.exp(-kt*(e22-et));
            if(x==0) x=zero;
            }
        if(e22<=0){
            x=((fc*kc)/(ec*(kc-1)+Math.pow(e22/ec, kc)))-((fc*Math.pow(ec,2*kc-1)/kc*Math.pow(e22, 2*(kc-1))*e22 ));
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
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt24(double)
     */
    private double getPt24(double e24) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt25(double)
     */
    private double getPt25(double e25) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt26(double)
     */
    private double getPt26(double e26) {
        return zero;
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
        double kt = ft/gf; 
        
        double x = 0;
        if(e33>0){
            x=(-kt*ft)*Math.exp(-kt*(e33-et));
            if(x==0) x=zero;
            }
        if(e33<=0){
            x=((fc*kc)/(ec*(kc-1)+Math.pow(e33/ec, kc)))-((fc*Math.pow(ec,2*kc-1)/kc*Math.pow(e33, 2*(kc-1))*e33 ));
            if(x==0) x=zero;
            }
        return x;
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt34(double)
     */
    private double getPt34(double e34) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt35(double)
     */
    private double getPt35(double e35) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt36(double)
     */
    private double getPt36(double e36) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt41(double)
     */
    private double getPt41(double e41) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt42(double)
     */
    private double getPt42(double e42) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt43(double)
     */
    private double getPt43(double e43) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt44(double)
     */
    private double getPt44(double e44) {
        return this.getMaterialValues(this.E0).doubleValue()/(2.0*(1+this.getMaterialValues(this.POISSON).doubleValue()));
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt45(double)
     */
    private double getPt45(double e45) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt46(double)
     */
    private double getPt46(double e46) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt51(double)
     */
    private double getPt51(double e51) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt52(double)
     */
    private double getPt52(double e52) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt53(double)
     */
    private double getPt53(double e53) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt54(double)
     */
    private double getPt54(double e54) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt55(double)
     */
    private double getPt55(double e55) {
        return this.getMaterialValues(this.E0).doubleValue()/(2.0*(1+this.getMaterialValues(this.POISSON).doubleValue()));
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt56(double)
     */
    private double getPt56(double e56) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt61(double)
     */
    private double getPt61(double e61) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt62(double)
     */
    private double getPt62(double e62) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt63(double)
     */
    private double getPt63(double e63) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt64(double)
     */
    private double getPt64(double e64) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt65(double)
     */
    private double getPt65(double e65) {
        return zero;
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
        double deltaE=((ft/E0)-et);
        double gf = ft*(deltaE)/2;
        double kt = ft/gf;
        
        double x = 0;
        if(e11>0){
            x=(ft*(Math.exp(-kt*(e11-et))/e11));
            if(x==0) x=zero;
            }
        if(e11==0){
            x=E0;
            }
        if(e11<0){
            x=(fc*((kc*(e11/ec))/((kc-1)+Math.pow((e11/ec),kc)))/-e11);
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
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs14(double)
     */
    private double getPs14(double e14) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs15(double)
     */
    private double getPs15(double e15) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs16(double)
     */
    private double getPs16(double e16) {
        return zero;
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
        double deltaE=((ft/E0)-et);
        double gf = ft*(deltaE)/2;
        double kt = ft/gf;
               
        double x = 0;
        if(e22>0){
            x=(ft*(Math.exp(-kt*(e22-et))/e22));
            if(x==0) x=zero;
            }
        if(e22==0){
            x=E0;
            }
        if(e22<0){
            x=(fc*((kc*(e22/ec))/((kc-1)+Math.pow((e22/ec),kc)))/-e22);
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
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs24(double)
     */
    private double getPs24(double e24) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs25(double)
     */
    private double getPs25(double e25) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs26(double)
     */
    private double getPs26(double e26) {
        return zero;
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
        double deltaE=((ft/E0)-et);
        double gf = ft*(deltaE)/2;
        double kt = ft/gf;
        
        double x = 0;
        if(e33>0){
            x=(ft*(Math.exp(-kt*(e33-et))/e33));
            if(x==0) x=zero;
            }
        if(e33==0){
            x=E0;
            }
        if(e33<0){
            x=(fc*((kc*(e33/ec))/((kc-1)+Math.pow((e33/ec),kc)))/-e33);
            if(x==0) x=zero;
            }
        return x;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs34(double)
     */
    private double getPs34(double e34) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs35(double)
     */
    private double getPs35(double e35) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs36(double)
     */
    private double getPs36(double e36) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs41(double)
     */
    private double getPs41(double e41) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs42(double)
     */
    private double getPs42(double e42) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs43(double)
     */
    private double getPs43(double e43) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs44(double)
     */
    private double getPs44(double e44) {
        return this.getMaterialValues(this.E0).doubleValue()/(2.0*(1+this.getMaterialValues(this.POISSON).doubleValue()));
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs45(double)
     */
    private double getPs45(double e45) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs46(double)
     */
    private double getPs46(double e46) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs51(double)
     */
    private double getPs51(double e51) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs52(double)
     */
    private double getPs52(double e52) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs53(double)
     */
    private double getPs53(double e53) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs54(double)
     */
    private double getPs54(double e54) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs55(double)
     */
    private double getPs55(double e55) {
        return this.getMaterialValues(this.E0).doubleValue()/(2.0*(1+this.getMaterialValues(this.POISSON).doubleValue()));
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs56(double)
     */
    private double getPs56(double e56) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs61(double)
     */
    private double getPs61(double e61) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs62(double)
     */
    private double getPs62(double e62) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs63(double)
     */
    private double getPs63(double e63) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs64(double)
     */
    private double getPs64(double e64) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs65(double)
     */
    private double getPs65(double e65) {
        return zero;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs66(double)
     */
    private double getPs66(double e66) {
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
    public HashMap getMaterialValues() {
        return this.materialValues;
    }

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPsDev(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPsDev(IMatrix e) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPsShear(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPsShear(IMatrix e) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPsVol(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPsVol(IMatrix e) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPtDev(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPtDev(IMatrix e) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPtShear(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPtShear(IMatrix e) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPtVol(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPtVol(IMatrix e) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPuDev(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPuDev(IMatrix e) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPuShear(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPuShear(IMatrix e) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPuVol(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPuVol(IMatrix e) {
		// TODO Auto-generated method stub
		return null;
	}

//    /* (non-Javadoc)
//	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getColor()
//	 */
//	public Color getColor() {
//		// TODO Auto-generated method stub
//		return null;
//	}
//
//	/* (non-Javadoc)
//	 * @see br.ufmg.dees.insane.materialMedia.material.Material#setColor(java.awt.Color)
//	 */
//	public void setColor(Color color) {
//		// TODO Auto-generated method stub
//		
//	}
    
   


}


    

