package br.ufmg.dees.insane.ui.rich.learn.util.funcao;

/** 
* Uma classe representando a funcao F(x)=1/x-tan(x)
* 
* @author Camara, Luciana 
* @version 1.0 
* @since 26/04/05 */

public class funcaoA implements Funcao{
     
	/**Um construtor da classe polinomio sem parametros	 */
  public funcaoA() {}
  
    /** Calcula o valor da funcao F(x)=1/x-tan(x)
	 * @param z (em radianos) valor do ponto a ser calculada a função
	 * @return o valor da função para x=z	 */
	public double calculaValor(double z) {
	  double fx=1/z-Math.tan(z);
	  return fx;		
	} // fim de calculaValor
	
	/** Retorna uma String formatada da função
	 * @return uma String formatada da função F(x)=1/x-tan(x) */
	@Override
	public String toString() {	  
	  String res = "F(x)= 1/x-tan(x)";	       
	  return res;
  } // fim de toString

	/** @param z valor do ponto a ser calculada a 1a.derivada da função
	 * @return o valor da 1a. derivada da função para x=z	 
	 * 1a.deriv=-x^-2-(1/cosx)^2 */
	public double calculaDerivada1(double z) {
	  double valor=1/Math.cos(z);
	  valor=-Math.pow(valor,2);
	  return -Math.pow(z,-2)-valor;
	}
	
}// fim de funcaoA