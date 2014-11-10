package br.ufmg.dees.insane.ui.rich.meshJOGL.isoparametricMapping.coordinates;

/**
 * @author gabriel
 * 
 */
public class CsiEtaMesh {

	private CsiEta[] mesh = null;
	private CsiEtaElement[] elementList = null;
	private int nPoints = 0;
	private int hzDivisions = 0;
	private int vtDivisions = 0;
	private int nElements = 0;

	/**
	 * @return
	 */
	public CsiEta[] getMesh() {
		return mesh;
	}

	/**
	 * @param m
	 */
	public void setMesh(CsiEta[] m) {
		this.mesh = m;
	}

	/**
	 * @return
	 */
	public CsiEtaElement[] getElementList() {
		return elementList;
	}

	/**
	 * @param l
	 */
	public void setElementList(CsiEtaElement[] l) {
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
	public int getHzDivisions() {
		return hzDivisions;
	}

	/**
	 * @param hzDivisions
	 */
	public void setHzDivisions(int hzDivisions) {
		this.hzDivisions = hzDivisions;
	}

	/**
	 * @return
	 */
	public int getVtDivisions() {
		return vtDivisions;
	}

	/**
	 * @param vtDivisions
	 */
	public void setVtDivisions(int vtDivisions) {
		this.vtDivisions = vtDivisions;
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
	public CsiEta getPoint(int p) {
		return this.mesh[p];
	}

	/**
	 * @param e
	 * @return
	 */
	public CsiEtaElement getElement(int e) {
		return this.elementList[e];
	}

	/**
	 * @param n
	 * @param p
	 */
	public void setPoint(int n, CsiEta p) {
		this.mesh[n] = p;
	}

	/**
	 * @param n
	 * @param e
	 */
	public void setElement(int n, CsiEtaElement e) {
		this.elementList[n] = e;
	}

	/**
	 * @param h
	 * @param v
	 * @param p
	 */
	public CsiEtaMesh(int h, int v, int p) {
		super();
		this.mesh = new CsiEta[p + 1];
		this.nPoints = p;
		this.hzDivisions = h;
		this.vtDivisions = v;
	}

	/**
	 * 
	 */
	public CsiEtaMesh() {
		super();
		this.mesh = new CsiEta[0];
		this.nPoints = 0;
		this.hzDivisions = 0;
		this.vtDivisions = 0;
	}

	/**
	 * @param n
	 */
	public void createMesh(int n) {
		this.mesh = new CsiEta[n + 1];
	}

	/**
	 * @param n
	 */
	public void createElementList(int n) {
		this.elementList = new CsiEtaElement[n + 1];
	}

	/**
	 * @param h 
	 * @param v 
	 */
	public void generateMesh(int h, int v) {
		int n = (h + 1) * (v + 1);
		this.createMesh(n);
		this.createElementList(h * v);
		this.setHzDivisions(h);
		this.setVtDivisions(v);
		this.setnPoints(n);
		setnElements(h * v);

		double auxH = (double) h;
		double auxV = (double) v;
		int cont = 1;

		for (int i = 1; i < v + 2; i++) {

			double auxi = (double) i - 1;
			double eta = -1 + auxi * (2 / auxV);

			for (int j = 1; j < h + 2; j++) {

				double auxj = (double) j - 1;
				double csi = -1 + auxj * (2 / auxH);
				this.setPoint(cont, new CsiEta(csi, eta, cont));
				cont += 1;

			}
		}

		for (int i = 1; i < v + 1; i++) {
			for (int j = 1; j < h + 1; j++) {

				int nElement = (i - 1) * h + j;

				CsiEtaElement e = new CsiEtaElement(12, nElement);

				e.setKnot(1, this.getPoint(nElement + i - 1));
				e.setKnot(4, this.getPoint(nElement + i));
				e.setKnot(7, this.getPoint(nElement + i + h + 1));
				e.setKnot(10, this.getPoint(nElement + i + h));

				e.setKnot(2, new CsiEta(e.getKnot(1).getCoordCsi() + (2 / (3*auxH)), e.getKnot(1).getCoordEta(), cont));	cont += 1;
				e.setKnot(3, new CsiEta(e.getKnot(1).getCoordCsi() + (4 / (3*auxH)), e.getKnot(1).getCoordEta(), cont));	cont += 1;
				e.setKnot(5, new CsiEta(e.getKnot(4).getCoordCsi(), e.getKnot(4).getCoordEta() + (2 / (3*auxV)), cont));	cont += 1;
				e.setKnot(6, new CsiEta(e.getKnot(4).getCoordCsi(), e.getKnot(4).getCoordEta() + (4 / (3*auxV)), cont));	cont += 1;
				e.setKnot(8, new CsiEta(e.getKnot(7).getCoordCsi() - (2 / (3*auxH)), e.getKnot(7).getCoordEta(), cont));	cont += 1;
				e.setKnot(9, new CsiEta(e.getKnot(7).getCoordCsi() - (4 / (3*auxH)), e.getKnot(7).getCoordEta(), cont));	cont += 1;
				e.setKnot(11, new CsiEta(e.getKnot(10).getCoordCsi(), e.getKnot(10).getCoordEta() - (2 / (3*auxV)), cont));	cont += 1;
				e.setKnot(12, new CsiEta(e.getKnot(10).getCoordCsi(), e.getKnot(10).getCoordEta() - (4 / (3*auxV)), cont));	cont += 1;

				this.setElement(nElement, e);

			}
		}
	}

}
