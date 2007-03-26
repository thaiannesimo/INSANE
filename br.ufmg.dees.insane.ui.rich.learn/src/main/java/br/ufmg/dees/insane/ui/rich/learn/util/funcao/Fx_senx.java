package br.ufmg.dees.insane.ui.rich.learn.util.funcao;
/** 
* Uma classe representando a funcao F(x)=x-senx
* 
* @author Camara, Luciana 
* @version 1.0 
* @since 26/03/05 */

public class Fx_senx implements Funcao{

  /** valor do numero de termos a serem usados no calculo da funcao */
  protected int n;
    
	/**Um construtor da classe polinomio sem parametros	 */
  public Fx_senx() {
       this.n=10;	
  }
  
  /**Um construtor da classe polinomio com parametros	 
 * @param prec valor do numero de termos a serem usados no calculo da funcao */
	public Fx_senx(int prec) {
	    this.n=prec;
	}
  /** Calcula o valor da funcao F(x)=x-senx
	 * @param z (em radianos) valor do ponto a ser calculada a função
	 * @return o valor da função para x=z	 */
	public double calculaValor(double z) {
	  double fx=0;
	  if (Math.abs(z)>=1.9) fx=z-Math.sin(z);
	  else { // usa série de taylor truncada em n termos
	      double t=Math.pow(z,3)/6;
	      fx+=t;
	      for (int i=1;i<n;i++){
	          t=-t*Math.pow(z,2)/((2*i+2)*(2*i+3));
	          fx+=t;
	      }
	  }
		return fx;		
	} // fim de calculaValor
	
	/** @param z valor do ponto a ser calculada a 1a.derivada da função
	 * @return o valor da 1a. derivada da função para x=z	 
	 * 1a.deriv=0 -> a ser implementado */
	public double calculaDerivada1(double z) {	  
	  return 0;
	}
	
}// fim de Fx_senx