package br.ufmg.dees.insane.ui.rich.learn.util.funcao;

import java.text.DecimalFormat;

/** Created on 14/03/2005
* 
* Uma classe representando um polinomio
* 
* @author Camara, Luciana 
* @version 1.0 */
 
public class Polinomio implements Funcao{

	/** A ordem do polinomio (deve ser maior que zero) */
	protected int ordem;
	
	/** Lista de Coeficientes do polinomio */
	protected double[] coeficientes;
	
	/**Um construtor da classe polinomio sem parametros	 */
	public Polinomio() {
		this.ordem=1;
		double[] c={1,1};
		this.coeficientes= c;      	
	}
    
	/**Um construtor da classe polinomio com parametros
	 * @param ord ordem do polinomio
	 * @param coef matriz de double com os coeficientes 
	 * @throws Exception */
	public Polinomio(int ord, double[]coef) throws Exception{
		if (ord>0){
			this.ordem=ord;
			this.coeficientes= new double[coef.length];
			for (int i=0;i<coef.length;i++) {
				this.coeficientes[i]=coef[i];
			}
		}
		else throw new Exception("Valor invalido da ordem do polinomio!");    	   		      	
	}
    
	/** Retorna os coeficientes do polinomio
	 * @return Retorna os coeficientes do polinomio  */
	public double[] getCoeficientes() {
		return coeficientes;
	} // fim de getCoeficientes
	
	 /** Atribui valores aos coeficientes
	 * @param coef matriz de coeficientes do polinomio	 */
	public void setCoeficientes(double[] coef) {
		this.coeficientes=new double[coef.length];
		for (int i=0;i<coef.length;i++){
		this.coeficientes[i] = coef[i];
		}
	}// fim de setCoeficientes
	
	/** Retorna a ordem do polinomio
	 * @return Retorna a ordem do polinomio 	 */
	public int getOrdem() {
		return ordem;
	} // fim de getOrdem
	
	/** Atribui a ordem do polinomio
	 * @param ordem ordem a ser atribuida ao polinomio
	 * a ordem deve ser maior que zero e positiva
	 * @throws Exception 	 */	
	public void setOrdem(int ordem)throws Exception{
		if (ordem >0)	this.ordem = ordem;
		else throw new Exception("Valor invalido para a ordem do polinomio");
	} // fim de setOrdem
	
	/** Calcula o valor do polinomio no ponto z pelo algoritmo de Horner
	 * @param z valor do ponto a ser calculada a função
	 * @return o valor da função para x=z	 */
	public double calculaValorHorner(double z) {
		//inicializa matriz de coeficientes b
		double[] b = new double[this.ordem+1];		
		b[this.ordem]=this.coeficientes[this.ordem];
		for (int k=this.ordem-1;k>-1;k--){
			b[k]=this.coeficientes[k]+z*b[k+1];		
		}
		return b[0];		
	} // fim de calculaValorHorner
	
	/** Calcula o valor do polinomio no ponto z 
	 * @param z valor do ponto a ser calculada a função
	 * @return o valor da função para x=z	 */
	public double calculaValor(double z) {
		double result=this.getCoeficientes()[0];
		for (int i=1;i<this.getOrdem()+1;i++) 
		    result+=this.getCoeficientes()[i]*Math.pow(z,i);
		return result;		
	} // fim de calculaValor
	
	/** Retorna uma String formatada do polinomio
	 * Ex: P(x)= 1x^2 + 2x +3
	 * @return uma String formatada do polinomio */
	@Override
	public String toString() {
	  DecimalFormat f3 = new DecimalFormat("0.0#");
	  String res = "P(x)= ";
	  for (int k = this.getCoeficientes().length - 1; k > 1; k--) {
	    res += f3.format(this.getCoeficientes()[k]) + "x^" + k + " ";
	    if (this.getCoeficientes()[k - 1] >= 0)
	      res += "+ ";
	  }
	  res += f3.format(this.getCoeficientes()[1]) + "x ";
	  if (this.getCoeficientes()[0] >= 0)
	    res += "+ ";
	  res += f3.format(this.getCoeficientes()[0]);      
	  return res;
  } // fim de toString
	
	/** @param z valor do ponto a ser calculada a 1a.derivada da função
	 * @return o valor da 1a. derivada da função para x=z	 
	 * 1a.deriv=0 -> a ser implementado */
	public double calculaDerivada1(double z) {	  
	  return 0;
	}
	
}// fim de Polinomio