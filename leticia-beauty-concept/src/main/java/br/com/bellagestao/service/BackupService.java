package br.com.bellagestao.service;

import br.com.bellagestao.config.DatabaseConfig;
import br.com.bellagestao.model.NegocioException;
import br.com.bellagestao.repository.BackupRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

/**
 * Cópia de segurança dos dados (requisito da proposta de extensão).
 * H2 (padrão): arquivo .zip gerado pelo próprio banco.
 * PostgreSQL (opcional): arquivo .backup gerado pelo pg_dump.
 * Mantém só os 30 backups mais recentes.
 */
public class BackupService {

    private static final Logger LOG = LoggerFactory.getLogger(BackupService.class);
    public static final int MAXIMO_BACKUPS = 30;
    private static final DateTimeFormatter CARIMBO = DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmmss");

    private final BackupRepository repositorio = new BackupRepository();

    public Path getPastaBackups() {
        return DatabaseConfig.getPastaSistema().resolve("backups");
    }

    public Path fazerBackup() {
        try {
            Files.createDirectories(getPastaBackups());
        } catch (IOException e) {
            throw new NegocioException("Não foi possível criar a pasta de backups: " + getPastaBackups());
        }
        String nome = "bellagestao-" + LocalDateTime.now().format(CARIMBO);
        Path destino;
        if (DatabaseConfig.isH2()) {
            destino = getPastaBackups().resolve(nome + ".zip");
            repositorio.gerarBackupH2(destino);
        } else {
            destino = getPastaBackups().resolve(nome + ".backup");
            backupPostgres(destino);
        }
        aplicarRetencao();
        LOG.info("Backup gerado: {}", destino);
        return destino;
    }

    /** Backups existentes, do mais recente para o mais antigo. */
    public List<Path> listarBackups() {
        if (!Files.isDirectory(getPastaBackups())) {
            return List.of();
        }
        try (Stream<Path> arquivos = Files.list(getPastaBackups())) {
            return arquivos
                    .filter(p -> p.getFileName().toString().startsWith("bellagestao-"))
                    .sorted(Comparator.comparing(BackupService::dataModificacao).reversed())
                    .toList();
        } catch (IOException e) {
            throw new NegocioException("Não foi possível listar os backups: " + e.getMessage());
        }
    }

    /** Restaura um .zip do H2. Antes, guarda uma cópia do estado atual por segurança. */
    public void restaurar(Path arquivoZip) {
        if (!DatabaseConfig.isH2()) {
            throw new NegocioException("No PostgreSQL, restaure pelo pgAdmin 4 (botão direito no banco > Restore).");
        }
        if (arquivoZip == null || !Files.isRegularFile(arquivoZip)
                || !arquivoZip.getFileName().toString().toLowerCase().endsWith(".zip")) {
            throw new NegocioException("Selecione um arquivo de backup (.zip) válido.");
        }
        Path copiaAtual = fazerBackup();
        LOG.info("Cópia do estado atual antes de restaurar: {}", copiaAtual);

        Path banco = caminhoArquivoH2();
        repositorio.restaurarBackupH2(arquivoZip, banco.getParent(), banco.getFileName().toString());
        LOG.info("Backup restaurado: {}", arquivoZip);
    }

    /** Apaga os backups mais antigos, mantendo os MAXIMO_BACKUPS mais recentes. */
    private void aplicarRetencao() {
        List<Path> backups = listarBackups();
        for (int i = MAXIMO_BACKUPS; i < backups.size(); i++) {
            try {
                Files.deleteIfExists(backups.get(i));
            } catch (IOException e) {
                LOG.warn("Não foi possível apagar backup antigo {}", backups.get(i), e);
            }
        }
    }

    /** jdbc:h2:file:/home/x/.bellagestao/dados/bellagestao;AUTO_SERVER=TRUE -> /home/x/.bellagestao/dados/bellagestao */
    private Path caminhoArquivoH2() {
        String url = DatabaseConfig.getUrl();
        String semPrefixo = url.replaceFirst("^jdbc:h2:(file:)?", "");
        int fim = semPrefixo.indexOf(';');
        return Path.of(fim >= 0 ? semPrefixo.substring(0, fim) : semPrefixo);
    }

    private void backupPostgres(Path destino) {
        URI uri = URI.create(DatabaseConfig.getUrl().substring("jdbc:".length()));
        String host = uri.getHost() == null ? "localhost" : uri.getHost();
        int porta = uri.getPort() == -1 ? 5432 : uri.getPort();
        String banco = uri.getPath().replaceFirst("^/", "");

        ProcessBuilder pb = new ProcessBuilder(DatabaseConfig.getCaminhoPgDump(),
                "-h", host, "-p", String.valueOf(porta), "-U", DatabaseConfig.getUsuario(),
                "-F", "c", "-f", destino.toString(), banco);
        pb.environment().put("PGPASSWORD", DatabaseConfig.getSenha());
        pb.redirectErrorStream(true);
        try {
            Process processo = pb.start();
            String saida = new String(processo.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            if (!processo.waitFor(5, TimeUnit.MINUTES) || processo.exitValue() != 0) {
                throw new NegocioException("O pg_dump não conseguiu gerar o backup:\n" + saida);
            }
        } catch (IOException e) {
            throw new NegocioException("Não foi possível executar o pg_dump. Configure backup.pgdump em database.properties.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new NegocioException("Backup interrompido.");
        }
    }

    private static long dataModificacao(Path p) {
        try {
            return Files.getLastModifiedTime(p).toMillis();
        } catch (IOException e) {
            return 0;
        }
    }
}
