package br.ufmg.dees.insane.ui.rich.meshJOGL.isoparametricMapping.coordinates;

/**
 * @author gabriel
 * 
 */

public class Csi3Mesh {
	private Csi3[] mesh = null;
	private Csi3Element[] elementList = null;
	private int nPoints = 0;
	private int divisions = 0;
	private int nElements = 0;

	/**
	 * @return
	 */
	public Csi3[] getMesh() {
		return mesh;
	}

	/**
	 * @param m
	 */
	public void setMesh(Csi3[] m) {
		this.mesh = m;
	}

	/**
	 * @return
	 */
	public Csi3Element[] getElementList() {
		return elementList;
	}

	/**
	 * @param l
	 */
	public void setElementList(Csi3Element[] l) {
		this.elementList = l;
	}

	/**
	 * @return
	 */
	public int getnPoints() {
		return nPoints;
	}

	/**
	 * @param nPoints
	 */
	public void setnPoints(int nPoints) {
		this.nPoints = nPoints;
	}

	/**
	 * @return
	 */
	public int getDivisions() {
		return divisions;
	}

	/**
	 * @param divisions
	 */
	public void setDivisions(int divisions) {
		this.divisions = divisions;
	}

	/**
	 * @return
	 */
	public int getnElements() {
		return nElements;
	}

	/**
	 * @param nElements
	 */
	public void setnElements(int nElements) {
		this.nElements = nElements;
	}

	/**
	 * @param p
	 * @return
	 */
	public Csi3 getPoint(int p) {
		return this.mesh[p];
	}

	/**
	 * @param e
	 * @return
	 */
	public Csi3Element getElement(int e) {
		return this.elementList[e];
	}

	/**
	 * @param n
	 * @param p
	 */
	public void setPoint(int n, Csi3 p) {
		this.mesh[n] = p;
	}

	/**
	 * @param n
	 * @param e
	 */
	public void setElement(int n, Csi3Element e) {
		this.elementList[n] = e;
	}

	/**
	 * @param d
	 * @param p
	 */
	public Csi3Mesh(int d, int p) {
		super();
		this.mesh = new Csi3[p + 1];
		this.nPoints = p;
		this.divisions = d;
	}

	/**
	 * 
	 */
	public Csi3Mesh() {
		super();
		this.mesh = new Csi3[0];
		this.nPoints = 0;
		this.divisions = 0;
	}

	/**
	 * @param n
	 */
	public void createMesh(int n) {
		this.mesh = new Csi3[n + 1];
	}

	/**
	 * @param n
	 */
	public void createElementList(int n) {
		this.elementList = new Csi3Element[n + 1];
	}

	/**
	 * @param d
	 */
	public void generateMesh(int d) {
		int n = (int) ((d + 2) * (d + 1)) / 2;
		this.createMesh(n);
		int el = d * d;
		this.createElementList(el);
		this.setnElements(el);
		this.setDivisions(d);
		this.setnPoints(n);

		double auxD = (double) d;
		int cont = 1;

		for (int i = 1; i <= d + 1; i++) {

			double csi3 = (i - 1) / auxD;

			for (int j = 1; j <= d + 2 - i; j++) {

				double csi2 = (j - 1) / auxD;
				double csi1 = 1 - (csi2 + csi3);

				Csi3 p = new Csi3(csi1, csi2, csi3, cont);
				this.setPoint(cont, p);

				cont += 1;

			}
		}

		cont = 0;
		int contp = 0;
		int conte = 1;

		for (int i = 1; i < d + 2; i++) {

			for (int j = 1; j < d + 2 - i; j++) {

				int nElement = conte;
				Csi3Element e = new Csi3Element(3, nElement);
				e.createKnotList(3);
				e.setKnot(1, this.getPoint(contp + 1));
				e.setKnot(2, this.getPoint(contp + 2));
				e.setKnot(3, this.getPoint(contp + d + 3 - i));
				this.setElement(nElement, e);
				conte += 1;

				if (j != d + 1 - i) {
					int nElement2 = conte;
					Csi3Element e2 = new Csi3Element(3, nElement2);
					e2.createKnotList(3);
					e2.setKnot(1, this.getPoint(contp + 2));
					e2.setKnot(2, this.getPoint(contp + d + 4 - i));
					e2.setKnot(3, this.getPoint(contp + d + 3 - i));
					this.setElement(nElement2, e2);
					conte += 1;
				}

				if (j == d + 1 - i) {
					contp += 2;
				} else {
					contp += 1;
				}

			}

			cont += 2 * (d - i) - 1;

		}

	}

}

