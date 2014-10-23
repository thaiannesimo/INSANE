package br.ufmg.dees.insane.ui.rich.meshJOGL.isoparametricMapping.coordinates;

/**
 * @author gabriel
 * 
 */
public class CsiEtaElement {

	private CsiEta knotList[] = null;
	private int id = 0;
	private int nKnots = 0;

	/**
	 * @return
	 */
	public CsiEta[] getKnotList() {
		return knotList;
	}

	/**
	 * @param k
	 */
	public void setKnotList(CsiEta[] k) {
		this.knotList = k;
	}

	/**
	 * @return
	 */
	public int getId() {
		return id;
	}

	/**
	 * @param i
	 */
	public void setId(int i) {
		this.id = i;
	}

	/**
	 * @return
	 */
	public int getnKnots() {
		return nKnots;
	}

	/**
	 * @param n
	 */
	public void setnKnots(int n) {
		this.nKnots = n;
	}

	/**
	 * @param k
	 * @return
	 */
	public CsiEta getKnot(int k) {
		return this.knotList[k];
	}

	/**
	 * @param n
	 * @param p
	 */
	public void setKnot(int n, CsiEta p) {
		this.knotList[n] = p;
	}

	/**
	 * @param k
	 * @param id
	 */
	public CsiEtaElement(int k, int id) {
		super();
		this.knotList = new CsiEta[k + 1];
		this.nKnots = k;
		this.id = id;
	}

	/**
	 * @param n
	 */
	public void createKnotList(int n) {
		this.knotList = new CsiEta[n + 1];
	}

}
