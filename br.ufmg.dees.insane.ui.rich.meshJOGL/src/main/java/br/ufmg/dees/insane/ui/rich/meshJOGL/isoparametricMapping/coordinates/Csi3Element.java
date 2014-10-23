package br.ufmg.dees.insane.ui.rich.meshJOGL.isoparametricMapping.coordinates;

/**
 * @author gabriel
 * 
 */
public class Csi3Element {

	private Csi3 knotList[] = null;
	private int id = 0;
	private int nKnots = 0;

	/**
	 * @return
	 */
	public Csi3[] getKnotList() {
		return knotList;
	}

	/**
	 * @param k
	 */
	public void setKnotList(Csi3[] k) {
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
	public Csi3 getKnot(int k) {
		return this.knotList[k];
	}

	/**
	 * @param n
	 * @param p
	 */
	public void setKnot(int n, Csi3 p) {
		this.knotList[n] = p;
	}

	/**
	 * @param k
	 * @param id
	 */
	public Csi3Element(int k, int id) {
		super();
		this.knotList = new Csi3[k + 1];
		this.nKnots = k;
		this.id = id;
	}

	/**
	 * @param n
	 */
	public void createKnotList(int n) {
		this.knotList = new Csi3[n + 1];
	}

}

