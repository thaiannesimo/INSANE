package br.ufmg.dees.insane.ui.rich.meshJOGL.isoparametricMapping.coordinates;

/**
 * @author gabriel
 * 
 */
public class CsiEta {

	private double coordCsi = 0.0;
	private double coordEta = 0.0;
	private int id = 0;

	/**
	 * @return
	 */
	public double getCoordCsi() {
		return this.coordCsi;
	}

	/**
	 * 
	 * @param coordCsi
	 */
	public void setCoordCsi(double coordCsi) {
		this.coordCsi = coordCsi;
	}

	/**
	 * @return
	 */
	public double getCoordEta() {
		return this.coordEta;
	}

	public void setCoordEta(double coordEta) {
		this.coordEta = coordEta;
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
	 * @param coordCsi
	 * @param coordEta
	 * @param id
	 */
	public CsiEta(double coordCsi, double coordEta, int id) {
		super();
		this.coordCsi = coordCsi;
		this.coordEta = coordEta;
		this.id = id;
	}

	/**
	 * @param p
	 * @return
	 */
	public static double formFunction1(CsiEta p) {
		double csiP = p.getCoordCsi();
		double etaP = p.getCoordEta();
		double aux1 = (csiP - 1) * (etaP - 1) / 4;
		return aux1;
	}

	/**
	 * @param p
	 * @return
	 */
	public static double formFunction2(CsiEta p) {
		double csiP = p.getCoordCsi();
		double etaP = p.getCoordEta();
		double aux1 = (csiP + 1) * (etaP - 1) / -4;
		return aux1;
	}

	/**
	 * @param p
	 * @return
	 */
	public static double formFunction3(CsiEta p) {
		double csiP = p.getCoordCsi();
		double etaP = p.getCoordEta();
		double aux1 = (csiP + 1) * (etaP + 1) / 4;
		return aux1;
	}

	/**
	 * @param p
	 * @return
	 */
	public static double formFunction4(CsiEta p) {
		double csiP = p.getCoordCsi();
		double etaP = p.getCoordEta();
		double aux1 = (csiP - 1) * (etaP + 1) / -4;
		return aux1;
	}

}
