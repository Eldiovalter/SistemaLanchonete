SistemaLanchonete - JavaFX (MVC) com Maven + MySQL (XAMPP)
========================================================

Instruções rápidas:
1. Instale XAMPP e ative o MySQL (MariaDB) service.
2. No phpMyAdmin, crie um banco chamado: lanchonete_db
   (ou execute o script sql/create_db.sql incluído).
3. Usuário/senha MySQL usados por padrão no projeto:
   - user: root
   - password: (vazio)
   Se você usa senha, edite src/main/resources/db.properties.
4. Importar o projeto no IntelliJ como Maven project.
5. Ajuste Project SDK para JDK 25 em File -> Project Structure.
6. No pom.xml, confirme <javafx.platform> para seu SO (win-x64, linux-x64, macos-x64).
7. Recarregue Maven (Maven tool window -> Reload All).
8. Rodar: mvn javafx:run  (ou Run Main.java com VM options apontando para seu JavaFX SDK)

Observações:
- Credenciais iniciais criadas automaticamente ao primeiro start (via script SQL):
  admin / 123  (ADMIN)
  func / 123   (FUNCIONARIO)
  cliente / 123 (CLIENTE)

- O projeto suporta:
  - cadastro/edicao de produtos (doces, salgados, bebidas) com imagem (path)
  - controle de estoque por número (quantidade)
  - ao adicionar um item ao pedido pelo Cardápio, o estoque é reduzido automaticamente
  - reservas de mesas simples (tabela reservations)
  - tela de pagamento (marca status do pedido: Aguardando -> Preparando -> Entregue)
  - histórico de pedidos

- Arquivo de configuração de banco: src/main/resources/db.properties