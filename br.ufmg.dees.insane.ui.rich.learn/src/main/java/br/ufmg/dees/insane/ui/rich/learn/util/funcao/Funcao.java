package br.ufmg.dees.insane.ui.rich.learn.util.funcao;
/**  
* Uma interface para funcoes y=f(x)
* 
* @author Camara, Luciana
* @since 26/03/05 
* @version 1.0 */
public interface Funcao {
    // uma funcao deve retornar o valor y=f(x=z)
    /** @param z valor do ponto a ser calculada a função
	 * @return o valor da função para x=z	 */
public abstract double calculaValor(double z);

/** @param z valor do ponto a ser calculada a 1a.derivada da função
 * @return o valor da 1a. derivada da função para x=z	 */
public abstract double calculaDerivada1(double z);

/** Retorna uma String formatada da função 
 * @return uma String formatada do polinomio */
public abstract String toString();
}
