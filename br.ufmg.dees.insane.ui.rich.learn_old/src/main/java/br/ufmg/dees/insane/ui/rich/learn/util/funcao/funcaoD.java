package br.ufmg.dees.insane.ui.rich.learn.util.funcao;

/** 
* Uma classe representando a funcao F(x)=-x^3+2x^2-x+3
* 
* @author Camara, Luciana 
* @version 1.0 
* @since 07/05/05 */

public class funcaoD implements Funcao{
     
	/**Um construtor da classe sem parametros	 */
  public funcaoD() {}
  
    /** Calcula o valor da funcao F(x)=-x^3+2x^2-x+3
	 * @param z valor do ponto a ser calculada a função
	 * @return o valor da função para x=z	 */
	public double calculaValor(double z) {
	  double fx=-Math.pow(z,3)+2*Math.pow(z,2)-z+3;
	  return fx;		
	} // fim de calculaValor
	
	/** @param z valor do ponto a ser calculada a 1a.derivada da função
	 * @return o valor da 1a. derivada da função para x=z	 
	 * 1a.deriv=-3x^2+4x-1 */
	public double calculaDerivada1(double z) {
	  double valor=-3*Math.pow(z,2)+4*z-1;
	  return valor;
	}
	
	/** Retorna uma String formatada da função
	 * @return uma String formatada da função F(x)=-x^3+2x^2-x+3 */
	@Override
	public String toString() {	  
	  String res = "F(x)=-x^3+2x^2-x+3";	       
	  return res;
  } // fim de toString
	
}// fim de funcaoC