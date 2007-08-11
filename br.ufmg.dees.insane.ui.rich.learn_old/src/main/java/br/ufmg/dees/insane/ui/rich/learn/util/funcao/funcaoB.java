package br.ufmg.dees.insane.ui.rich.learn.util.funcao;
/** 
* Uma classe representando a funcao F(x)=1/x-2^x
* 
* @author Camara, Luciana 
* @version 1.0 
* @since 26/04/05 */

public class funcaoB implements Funcao{

     
	/**Um construtor da classe polinomio sem parametros	 */
  public funcaoB() {}
  
    /** Calcula o valor da funcao F(x)=1/x-2^x
	 * @param z valor do ponto a ser calculada a função
	 * @return o valor da função para x=z	 */
	public double calculaValor(double z) {
	  double fx=1/z-Math.pow(2,z);
	  return fx;		
	} // fim de calculaValor
	
	/** @param z valor do ponto a ser calculada a 1a.derivada da função
	 * @return o valor da 1a. derivada da função para x=z	 
	 * 1a.deriv=-x^-2-(2^x)(ln2) */
	public double calculaDerivada1(double z) {
	  double valor=Math.log(2);
	  valor=Math.pow(2,z)*valor;
	  return -Math.pow(z,-2)-valor;
	}

	/** Retorna uma String formatada da função
	 * @return uma String formatada da função F(x)=1/x-2^x */
	@Override
	public String toString() {	  
	  String res = "F(x)= 1/x - 2^x";	       
	  return res;
  } // fim de toString
	
}// fim de funcaoB