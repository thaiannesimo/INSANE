 /* Created on 08/05/2005  */
package br.ufmg.dees.insane.ui.rich.learn.util.solucao;

import br.ufmg.dees.insane.ui.rich.learn.util.funcao.Funcao;
import br.ufmg.dees.insane.ui.rich.learn.util.util.NotacaoCientifica;

/** Classe que obtem a raiz de uma funcao a partir de um valor dado
 * de x, pelo metodo de Newton
 *  
 * @author Camara, Luciana
 * @since 08/05/05 
 * @version 1.0 */

public class Newton {
  
  /** Metodo que obtem a raiz de uma funcao a partir de um valor dado
   * @param f Funcao da qual se quer obter a raiz      
   * @param xa Valor de x inicial
   * @param conv Instancia da classe convergencia para controle
   * @return o valor da raiz no intervalo (se existir)     
   * @throws Exception em caso de divisao por zero*/
  public static double getRaiz 
  (Funcao f,double xa,Convergencia conv) throws Exception {
    try {    
      double erro=conv.getErro();
      double y=f.calculaValor(xa);
      double yl=f.calculaDerivada1(xa);
      double x=xa-y/yl;  // se yl for zero, lança exceção
      double yn=f.calculaValor(x);      
      conv.setFy(yn);
      erro=yn-y;
      conv.setErro(erro);      
      conv.setPasso(conv.getPasso()+1);
      conv.addLogtxt("Passo= "+conv.getPasso()+"   xi= ");
      conv.addLogtxt(NotacaoCientifica.norma(xa,5));
      conv.addLogtxt("   f(xi)= "+NotacaoCientifica.norma(y,3));
      conv.addLogtxt("   f1(xi)= "+NotacaoCientifica.norma(yl,3));
      conv.addLogtxt("   x= ");
      conv.addLogtxt(NotacaoCientifica.norma(x,5));
      conv.addLogtxt("   f(x)= "+NotacaoCientifica.norma(yn,3));
      conv.addLogtxt("   erro= ");
      conv.addLogtxt(NotacaoCientifica.norma(Math.abs(erro),3)+"\n");
      while(!conv.AnaliseConvergencia()){
        x=getRaiz(f,x,conv);
      }            
      return x;
    }
    catch (Exception e) {
      throw new Exception
      ("Derivada no ponto igual a zero! Divisão por zero!\n\nEscolha outro ponto inicial.");
    }
  }// fim de getRaiz()
  
}// fim de Newton
