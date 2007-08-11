package br.ufmg.dees.insane.ui.rich.learn.util.funcao;

/** 
* Uma classe representando a funcao 
* F(x)=2*x^4+24x^3+61x^2-16x+1
* 
* @author Camara, Luciana 
* @version 1.0 
* @since 07/05/05 */

public class funcaoE implements Funcao{
     
	/**Um construtor da classe sem parametros	 */
  public funcaoE() {}
  
    /** Calcula o valor da funcao F(x)=2*x^4+24x^3+61x^2-16x+1
	 * @param z valor do ponto a ser calculada a função
	 * @return o valor da função para x=z	 */
	public double calculaValor(double z) {
	  double fx=2*Math.pow(z,4)+24*Math.pow(z,3);
	  fx+=61*Math.pow(z,2)-16*z+1;
	  return fx;		
	} // fim de calculaValor
	
	/** @param z valor do ponto a ser calculada a 1a.derivada da função
	 * @return o valor da 1a. derivada da função para x=z	 
	 * 1a.deriv=8x^3+72x^2+122x-16 */
	public double calculaDerivada1(double z) {
	  double valor=8*Math.pow(z,3)+72*Math.pow(z,2)+122*z-16;
	  return valor;
	}
	
	/** Retorna uma String formatada da função
	 * @return uma String formatada da função F(x)=2*x^4+24x^3+61x^2-16x+1 */
	@Override
	public String toString() {	  
	  String res = "F(x)=2*x^4+24x^3+61x^2-16x+1";	       
	  return res;
  } // fim de toString
	
}// fim de funcaoE