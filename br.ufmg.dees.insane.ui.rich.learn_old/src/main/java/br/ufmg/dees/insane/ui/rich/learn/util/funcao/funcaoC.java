package br.ufmg.dees.insane.ui.rich.learn.util.funcao;

/** 
* Uma classe representando a funcao F(x)=tan(x)-x
* 
* @author Camara, Luciana 
* @version 1.0 
* @since 07/05/05 */

public class funcaoC implements Funcao{
     
	/**Um construtor da classe sem parametros	 */
  public funcaoC() {}
  
    /** Calcula o valor da funcao F(x)=tan(x)-x
	 * @param z (em radianos) valor do ponto a ser calculada a função
	 * @return o valor da função para x=z	 */
	public double calculaValor(double z) {
	  double fx=Math.tan(z)-z;
	  return fx;		
	} // fim de calculaValor
	
	/** @param z valor do ponto a ser calculada a 1a.derivada da função
	 * @return o valor da 1a. derivada da função para x=z	 
	 * 1a.deriv=(1/cosx)^2-1 */
	public double calculaDerivada1(double z) {
	  double valor=1/Math.cos(z);
	  valor=Math.pow(valor,2)-1;
	  return valor;
	}
	
	/** Retorna uma String formatada da função
	 * @return uma String formatada da função F(x)=1/x-tan(x) */
	@Override
	public String toString() {	  
	  String res = "F(x)=tan(x)-x";	       
	  return res;
  } // fim de toString
	
}// fim de funcaoC