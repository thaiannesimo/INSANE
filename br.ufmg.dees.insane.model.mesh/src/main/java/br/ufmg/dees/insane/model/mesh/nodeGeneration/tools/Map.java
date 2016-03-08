package br.ufmg.dees.insane.model.mesh.nodeGeneration.tools;

public class Map {

	private Sector[][] map;
	private double globalxIni;
	private double globalyIni;
	private int nx;
	private int ny;
	private double size;
	private boolean isNodalDistanceConstant;
	
	
	/**
	 * @param globalxIni The x coordinate of the base point
	 * @param globalyIni The y coordinate of the base point
	 * @param nx The number of sector rows
	 * @param ny The number of sector columns
	 * @param size The size of each sector
	 * @param isNodalDistanceConstant Tells is the nodal distance is constant
	 */
	public Map(double globalxIni, double globalyIni, int nx, int ny, double size, boolean isNodalDistanceConstant) {
		super();
		this.globalxIni = globalxIni;
		this.globalyIni = globalyIni;
		this.nx = nx;
		this.ny = ny;
		this.size = size;
		this.isNodalDistanceConstant = isNodalDistanceConstant;
	}


	/**
	 * @return the map
	 */
	public Sector[][] getMap() {
		return map;
	}


	/**
	 * @param map The map
	 */
	public void setMap(Sector[][] map) {
		this.map = map;
	}


	/**
	 * @return the globalxIni
	 */
	public double getGlobalxIni() {
		return globalxIni;
	}


	/**
	 * @param globalxIni The globalxIni
	 */
	public void setGlobalxIni(double globalxIni) {
		this.globalxIni = globalxIni;
	}


	/**
	 * @return the globalyIni
	 */
	public double getGlobalyIni() {
		return globalyIni;
	}


	/**
	 * @param globalyIni The globalyIni
	 */
	public void setGlobalyIni(double globalyIni) {
		this.globalyIni = globalyIni;
	}


	/**
	 * @return the nx
	 */
	public int getNx() {
		return nx;
	}


	/**
	 * @param nx The nx
	 */
	public void setNx(int nx) {
		this.nx = nx;
	}


	/**
	 * @return the ny
	 */
	public int getNy() {
		return ny;
	}


	/**
	 * @param ny The ny
	 */
	public void setNy(int ny) {
		this.ny = ny;
	}


	/**
	 * @return the size
	 */
	public double getSize() {
		return size;
	}


	public void setSize(double size) {
		this.size = size;
	}


	public boolean isNodalDistanceConstant() {
		return isNodalDistanceConstant;
	}


	public void setNodalDistanceConstant(boolean isNodalDistanceConstant) {
		this.isNodalDistanceConstant = isNodalDistanceConstant;
	}

	






}
