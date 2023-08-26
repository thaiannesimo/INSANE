package br.ufmg.dees.insane.ui.rich.solution;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.*;

import java.util.Scanner;

public class TesteDataBase {
  
  public static void main(String[] args) {
    
    Scanner scanner = new Scanner(System.in);
    System.out.println("Digite o endereço onde deseja persistir os dados (ex: jdbc:h2:./database/test):");
    String endereco = scanner.nextLine();

    Session session = HibernateConfig.getSessionFactory(endereco).openSession();
    Transaction transaction = session.beginTransaction();

    Pessoa pessoa = new Pessoa();
    pessoa.setNome("João");
    session.save(pessoa);

    transaction.commit();
    session.close();
    System.out.println("Dados persistidos com sucesso!");
}

}
