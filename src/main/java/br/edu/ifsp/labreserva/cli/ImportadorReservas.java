package br.edu.ifsp.labreserva.cli;

import br.edu.ifsp.labreserva.dao.ConnectionFactory;
import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.model.enums.Perfil;
import br.edu.ifsp.labreserva.service.AplicacaoException;
import br.edu.ifsp.labreserva.service.AuthService;
import br.edu.ifsp.labreserva.service.AuthServiceImpl;
import br.edu.ifsp.labreserva.service.LaboratorioService;
import br.edu.ifsp.labreserva.service.LaboratorioServiceImpl;
import br.edu.ifsp.labreserva.service.ReservaService;
import br.edu.ifsp.labreserva.service.ReservaServiceImpl;

import java.io.Console;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * L05: importa reservas do semestre a partir de um CSV, FORA do Tomcat.
 *
 * Uso: ImportadorReservas arquivo.csv email-admin [senha]
 * Se a senha não for informada, é lida da variável LABRESERVA_SENHA ou digitada (sem eco).
 *
 * Formato (separador ponto e vírgula, sem aspas; linhas em branco e iniciadas por # são ignoradas):
 *   laboratorio;data;hora_inicio;hora_fim;participantes;finalidade
 *   LAB-01;2027-03-08;08:00;10:00;25;Aula de Banco de Dados
 *
 * Cada linha passa pela MESMA operação de serviço da web (ReservaService.reservar), então todas as
 * regras (horário, conflito, capacidade, antecedência) valem aqui também. Uma linha com erro é
 * informada e o programa continua com as demais.
 */
public final class ImportadorReservas {

    private ImportadorReservas() {
    }

    public static void main(String[] args) {
        if (args.length < 2) {
            System.err.println("Uso: ImportadorReservas arquivo.csv email-admin [senha]");
            System.exit(2);
        }
        Path arquivo = Path.of(args[0]);
        ConnectionFactory.usar(ConexaoCli.criar());   // N02: sem JNDI fora do Tomcat
        String senha = args.length > 2 ? args[2] : lerSenha();

        Usuario admin;
        try {
            AuthService auth = new AuthServiceImpl();
            admin = auth.autenticar(args[1], senha);
        } catch (AplicacaoException e) {
            System.err.println("Falha na autenticação: " + e.getMessage());
            System.exit(1);
            return;
        }
        if (admin.getPerfil() != Perfil.ADMIN) {
            System.err.println("Somente um administrador pode importar reservas.");
            System.exit(1);
        }

        List<String> linhas;
        try {
            linhas = Files.readAllLines(arquivo, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Não foi possível ler o arquivo " + arquivo + ": " + e.getMessage());
            System.exit(2);
            return;
        }

        int[] totais = executar(linhas, admin, new ReservaServiceImpl(), new LaboratorioServiceImpl());
        System.out.printf("%nResumo: %d importada(s), %d com erro.%n", totais[0], totais[1]);
        System.exit(totais[1] == 0 ? 0 : 1);
    }

    /** Processa as linhas e devolve {importadas, comErro}. Nunca interrompe por causa de uma linha. */
    static int[] executar(List<String> linhas, Usuario admin, ReservaService reservas, LaboratorioService laboratorios) {
        Map<String, Laboratorio> porCodigo = new HashMap<>();
        for (Laboratorio lab : laboratorios.listar()) {
            porCodigo.put(lab.getCodigo().toUpperCase(), lab);
        }
        int ok = 0;
        int erro = 0;
        for (int i = 0; i < linhas.size(); i++) {
            String linha = linhas.get(i).trim();
            if (linha.isEmpty() || linha.startsWith("#") || (i == 0 && linha.toLowerCase().startsWith("laboratorio"))) {
                continue;
            }
            int numero = i + 1;
            try {
                Reserva pedido = lerLinha(linha, porCodigo);
                Reserva criada = reservas.reservar(admin, pedido);
                System.out.printf("Linha %d: OK (reserva %d, %s)%n", numero, criada.getId(), criada.getStatus());
                ok++;
            } catch (AplicacaoException | IllegalArgumentException e) {
                System.out.printf("Linha %d: ERRO - %s%n", numero, e.getMessage());
                erro++;
            } catch (RuntimeException e) {
                System.out.printf("Linha %d: ERRO inesperado - %s%n", numero, e);
                erro++;
            }
        }
        return new int[]{ok, erro};
    }

    /** Converte uma linha do CSV em reserva; formato inválido vira IllegalArgumentException. */
    static Reserva lerLinha(String linha, Map<String, Laboratorio> porCodigo) {
        String[] campos = linha.split(";", 6);
        if (campos.length < 6) {
            throw new IllegalArgumentException(
                    "esperados 6 campos (laboratorio;data;hora_inicio;hora_fim;participantes;finalidade).");
        }
        Laboratorio lab = porCodigo.get(campos[0].trim().toUpperCase());
        if (lab == null) {
            throw new IllegalArgumentException("laboratório '" + campos[0].trim() + "' não encontrado.");
        }
        Reserva reserva = new Reserva();
        reserva.setLaboratorioId(lab.getId());
        try {
            reserva.setData(LocalDate.parse(campos[1].trim()));
            reserva.setHoraInicio(LocalTime.parse(campos[2].trim()));
            reserva.setHoraFim(LocalTime.parse(campos[3].trim()));
            reserva.setParticipantes(Integer.parseInt(campos[4].trim()));
        } catch (DateTimeParseException | NumberFormatException e) {
            throw new IllegalArgumentException("data, hora ou número de participantes inválido.");
        }
        reserva.setFinalidade(campos[5].trim());
        return reserva;
    }

    private static String lerSenha() {
        String ambiente = System.getenv("LABRESERVA_SENHA");
        if (ambiente != null && !ambiente.isEmpty()) {
            return ambiente;
        }
        Console console = System.console();
        if (console == null) {
            System.err.println("Informe a senha como 3º argumento ou na variável LABRESERVA_SENHA.");
            System.exit(2);
        }
        char[] digitada = console.readPassword("Senha do administrador: ");
        return new String(digitada);
    }
}
