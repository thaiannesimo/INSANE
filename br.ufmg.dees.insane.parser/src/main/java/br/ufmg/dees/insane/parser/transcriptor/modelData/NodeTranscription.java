package br.ufmg.dees.insane.parser.transcriptor.modelData;

/**
 * A class that represents the node model in ANSYS.
 * @author Igor Silva & Samuel Penna
 * @since 14/12/2011
 */

public class NodeTranscription {

	private double x;
	private double y;
	private double z;
	private String id;
	private boolean[] restr;
	private boolean[] restrGL;
	private EnrichedTranscription enr;
	private ElementTranscription[] elem;
	private double fEscalar;
	private int gL;
	private double cargaX;
	private double cargaY;
	private double cargaZ;

	public NodeTranscription(double x, double y, double z, String id, boolean[] rest, EnrichedTranscription enr, 
			double fEscalar, int gL, double cargaX, double cargaY, double cargaZ) {
		super();
		this.x = x;
		this.y = y;
		this.z = z;
		this.id = id;
		this.restr = rest;
		this.enr = enr;
		this.fEscalar = fEscalar;
		this.gL = gL;
		this.cargaX = cargaX;
		this.cargaY = cargaY;
		this.cargaZ = cargaZ;

	}

	public NodeTranscription(double x, double y, double z, String id, int gL, EnrichedTranscription enr) {
		super();
		this.x = x;
		this.y = y;
		this.z = z;
		this.id = id;
		this.restr = new boolean[gL + enr.getnG()*gL];
		for (int i = 0; i < restr.length; i++) {
			restr[i] = false;
		}
		this.enr = enr;
		this.gL = gL;
		this.restrGL = new boolean[gL];
		this.cargaX = 0.0;
		this.cargaY = 0.0;
		this.cargaZ = 0.0;

	}

	public NodeTranscription(double x, double y, double z, String id, int gL) {
		super();
		this.x = x;
		this.y = y;
		this.z = z;
		this.id = id;
		this.restr = new boolean[gL];
		for (int i = 0; i < restr.length; i++) {
			restr[i] = false;
		}
		this.gL = gL;
		this.restrGL = new boolean[gL];
		this.cargaX = 0.0;
		this.cargaY = 0.0;
		this.cargaZ = 0.0;

	}

	public NodeTranscription() {
		super();
	}

	public double getX() {
		return x;
	}

	public void setX(double x) {
		this.x = x;
	}

	public double getY() {
		return y;
	}

	public void setY(double y) {
		this.y = y;
	}

	public double getZ() {
		return z;
	}

	public void setZ(double z) {
		this.z = z;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public boolean[] getRestr() {
		return restr;
	}

	public void setRestr(boolean[] restr) {
		this.restr = restr;
	}

	public EnrichedTranscription getEnr() {
		return enr;
	}

	public void setEnr(EnrichedTranscription enr) {
		this.enr = enr;
	}

	public ElementTranscription[] getElem() {
		return elem;
	}

	public void setElem(ElementTranscription[] elem) {
		this.elem = elem;
	}

	public double getfEscalar() {
		return fEscalar;
	}

	public void setfEscalar(double fEscalar) {
		this.fEscalar = fEscalar;
	}

	public int getgL() {
		return gL;
	}

	public void setgL(int gL) {
		this.gL = gL;
	}

	public boolean[] getRestrGL() {
		return restrGL;
	}

	public void setRestrGL(boolean[] restrGL) {
		this.restrGL = restrGL;
	}

	public double getCargaX() {
		return cargaX;
	}

	public void setCargaX(double cargaX) {
		this.cargaX = cargaX;
	}

	public double getCargaY() {
		return cargaY;
	}

	public void setCargaY(double cargaY) {
		this.cargaY = cargaY;
	}

	public double getCargaZ() {
		return cargaZ;
	}

	public void setCargaZ(double cargaZ) {
		this.cargaZ = cargaZ;
	}

	public String grauLibGFEM(){
		String s = "";

		int gL = this.getgL();

		if (gL == 1) {
			s += "Dx ";
		}
		else
			if (gL == 2) {
				s += "Dx Dy ";
			}
			else
				if (gL == 3) {
					s += "Dx Dy Dz ";
				}

		String[] e = new String[enr.getnG()*gL];
		for (int i = 0; i < enr.getnG()*gL; i++) {
			int cont = i + 1;
			e[i] = "e"+cont+"";
		}

		for (int i = 0; i < e.length - 1; i++) {
			s += e[i]+" ";
		}
		for (int i = e.length - 1; i < e.length; i++) {
			s += e[i]+"";
		}

		return s;
	}

	public String grauLibFEM(){
		String s = "";

		int gL = this.getgL();

		if (gL == 1) {
			s += "Dx";
		}
		else
			if (gL == 2) {
				s += "Dx Dy";
			}
			else
				if (gL == 3) {
					s += "Dx Dy Dz";
				}

		return s;
	}

	public String printRestricao(){
		String s = "";

		for (int i = 0; i < this.getRestr().length - 1; i++) {
			s += this.getRestr()[i]+" ";
		}
		for (int i = this.getRestr().length - 1; i < this.getRestr().length; i++) {
			s += this.getRestr()[i]+"";
		}

		return s;
	}

	public String printCoord(){
		String s = "";

		s += ""+this.getX()+" "+this.getY()+" "+this.getZ()+"";

		return s;
	}

	public String printCarregamentoElemento(){
		String s = "";

		if (this.getgL() == 1) {
			s += ""+this.getCargaX()+"";
		}
		else
			if (this.getgL() == 2) {
				s += ""+this.getCargaX()+" "+this.getCargaY()+"";
			}
			else
				if (this.getgL() == 3) {
					s += ""+this.getCargaX()+" "+this.getCargaY()+" "+this.getCargaZ()+"";
				}		

		return s;
	}

	public String printCarregamentoNodal(){
		String s = "";

		if (this.getEnr() == null || this.getEnr().getId().equalsIgnoreCase("Tipo 0")) {
			if (this.getgL() == 1) {
				s += ""+this.getCargaX()+"";
			}
			else
				if (this.getgL() == 2) {
					s += ""+this.getCargaX()+" "+this.getCargaY()+"";
				}
				else
					if (this.getgL() == 3) {
						s += ""+this.getCargaX()+" "+this.getCargaY()+" "+this.getCargaZ()+"";
					}
		}

		else {
			double[] zero = new double[this.getgL()*this.getEnr().getnG()];
			for (int i = 0; i < zero.length; i++) {
				zero[i] = 0.0;
			}

			if (this.getgL() == 1) {
				s += ""+this.getCargaX()+" ";
				for (int i = 0; i < zero.length - 1; i++) {
					s += zero[i]+" ";
				}
				for (int i = zero.length - 1; i < zero.length; i++) {
					s += zero[i]+"";
				}

			}

			else
				if (this.getgL() == 2) {
					s += ""+this.getCargaX()+" "+this.getCargaY()+" ";
					for (int i = 0; i < zero.length - 1; i++) {
						s += zero[i]+" ";
					}
					for (int i = zero.length - 1; i < zero.length; i++) {
						s += zero[i]+"";
					}

				}

				else
					if (this.getgL() == 3) {
						s += ""+this.getCargaX()+" "+this.getCargaY()+" "+this.getCargaZ()+" ";
						for (int i = 0; i < zero.length - 1; i++) {
							s += zero[i]+" ";
						}
						for (int i = zero.length - 1; i < zero.length; i++) {
							s += zero[i]+"";
						}					
					}
		}

		return s;
	}
	
	public void fatorEscalar(){
		
		double dist = 0;
		ElementTranscription[] el = this.getElem();
		for (int i = 0; i < el.length; i++) {
			NodeTranscription[] inc = el[i].getInc();
			for (int j = 0; j < inc.length; j++) {
				double xQuad = Math.pow(this.getX() - inc[j].getX(), 2);
				double yQuad = Math.pow(this.getY() - inc[j].getY(), 2);
				double zQuad = Math.pow(this.getZ() - inc[j].getZ(), 2);
				double distTemp = Math.pow(xQuad + yQuad + zQuad, 0.5);
				
				if (distTemp > dist) {
					dist = distTemp;
				}
			}
		}
		this.setfEscalar(dist);
	}

}
