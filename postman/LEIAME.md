# Como rodar a coleção LabReserva

1. No Postman: Import, selecione `LabReserva.postman_collection.json` e `LabReserva.postman_environment.json`.
2. Escolha o ambiente **LabReserva** (canto superior direito) e confira o `baseUrl`.
3. Recrie o banco: `mysql -u root -p < schema.sql` (a coleção espera os dados de teste originais).
4. Com o Tomcat rodando, abra a coleção, clique em **Run**, deixe todas as requisições marcadas, na ordem original, e clique em **Run LabReserva**.

A ordem importa: a sessão é guardada em cookie e cada pasta continua de onde a anterior parou (admin, aluno, professor, admin, sem login).
Os testes (aba Tests) cobrem os status 200, 201, 204, 400, 401, 403, 404, 409 e 422.
