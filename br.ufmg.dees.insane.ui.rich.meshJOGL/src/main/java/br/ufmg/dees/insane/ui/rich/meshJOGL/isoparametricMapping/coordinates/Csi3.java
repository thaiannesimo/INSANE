package br.ufmg.dees.insane.ui.rich.meshJOGL.isoparametricMapping.coordinates;

/**
 * @author gabriel
 *
 */
public class Csi3 {
	
	private double csi1 = 0.0;
	private double csi2 = 0.0;
	private double csi3 = 0.0;
	private int id = 0;
	

	
	/**
	 * @return
	 */
	public double getCsi1() {
		return this.csi1;
	}

	/**
	 * @param csi1
	 */
	public void setCsi1(double csi1) {
		this.csi1 = csi1;
	}

	/**
	 * @return
	 */
	public double getCsi2() {
		return this.csi2;
	}

	/**
	 * @param csi2
	 */
	public void setCsi2(double csi2) {
		this.csi2 = csi2;
	}
	
	/**
	 * @return
	 */
	public double getCsi3() {
		return this.csi3;
	}
	
	/**
	 * @param csi3
	 */
	public void setCsi3(double csi3) {
		this.csi3 = csi3;
	}

	/**
	 * @return
	 */
	public int getId() {
		return this.id;
	}

	/**
	 * @param id
	 */
	public void setId(int id) {
		this.id = id;
	}

	

	/**
	 * @param csi1
	 * @param csi2
	 * @param csi3
	 * @param id
	 */
	public Csi3(double csi1, double csi2, double csi3, int id) {
		super();
		this.csi1 = csi1;
		this.csi2 = csi2;
		this.csi3 = csi3;
		this.id = id;
	}


	/**
	 * @param p
	 * @return
	 */
	public static double formFunction1(Csi3 p) {
		double csi1 = p.getCsi1();
		return csi1;
	}

	/**
	 * @param p
	 * @return
	 */
	public static double formFunction2(Csi3 p) {
		double csi2 = p.getCsi2();
		return csi2;
	}

	/**
	 * @param p
	 * @return
	 */
	public static double formFunction3(Csi3 p) {
		double csi3 = p.getCsi3();
		return csi3;
	}

	
}
